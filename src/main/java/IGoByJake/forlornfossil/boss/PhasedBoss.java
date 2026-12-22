package IGoByJake.forlornfossil.boss;

import IGoByJake.forlornfossil.top.GearTopEntity;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * A boss made of phases, where each phase is beaten by a number of hits on a weak point rather than by wearing down
 * health. Weapons glance off; the key item is the way in. See docs/MAKING-A-BOSS.md.
 */
public abstract class PhasedBoss extends Monster {
    /** Entity events (sent to clients) that shake the screen: small and big. */
    public static final byte SHAKE = 70, BIG_SHAKE = 71;

    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(PhasedBoss.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HITS = SynchedEntityData.defineId(PhasedBoss.class, EntityDataSerializers.INT);
    /** serial << 12 | stage << 8 | move index + 1; the serial makes the same move twice in a row look new. */
    private static final EntityDataAccessor<Integer> MOVE = SynchedEntityData.defineId(PhasedBoss.class, EntityDataSerializers.INT);

    private List<BossPhase<?>> phases;
    private List<BossMove<?>> moves;
    private final ServerBossEvent bar = new ServerBossEvent(getDisplayName(), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10);

    @Nullable
    private BossMove<?> move;
    private BossMove.Stage stage = BossMove.Stage.WINDUP;
    private int stageTick, serial, rest = 20;
    private boolean entered, dying, letHurt;
    private String lastMove = "";
    /** Client: when the current stage began. */
    private int seenAt;
    // turning: speed in degrees a tick, how far the head is ahead of the body
    private float turnSpeed, headLead;
    private double pace;
    private boolean turned;
    // client: where it was facing, for the parts that trail behind
    private static final int TRAIL = 40;
    private final float[] yawTrail = new float[TRAIL];
    private int trailAt;
    private boolean trailFilled;
    private float rate, rateO, turnedAll, turnedAllO;

    protected PhasedBoss(EntityType<? extends PhasedBoss> type, Level level) {
        super(type, level);
        setMaxUpStep(1.1F);
        lookControl = new LookControl(this) {
            @Override
            public void tick() {                                   // the head is turned with the body, in turnTo
            }
        };
        setPersistenceRequired();
        xpReward = 250;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 100).add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.FOLLOW_RANGE, 48).add(Attributes.ATTACK_DAMAGE, 8).add(Attributes.ARMOR, 10);
    }

    // ------------------------------------------------------------------ what a boss is made of

    /** The phases in order. Called once. */
    protected abstract List<BossPhase<?>> createPhases();

    /** Moves outside any phase's own list: waking, staggering, changing shape, dying. Called once. */
    protected abstract List<BossMove<?>> createScripted();

    /** Everyone taking part. */
    public abstract List<LivingEntity> challengers();

    /** The last hit has landed. Play a death scene and then call {@link #finish()}. */
    protected abstract void beaten();

    /** True for bosses with real health: any weapon hurts them, and phases end at {@link BossPhase#until()}. */
    public boolean woundable() {
        return false;
    }

    /** True while nothing can hurt a woundable boss (out of reach, asleep). */
    protected boolean sheltered() {
        return false;
    }

    /** Whether this box touches the boss anywhere (long bosses are more than their bounding box). */
    public boolean touches(AABB box) {
        return getBoundingBox().intersects(box);
    }

    // ------------------------------------------------------------------ phases and moves

    private void build() {
        if (phases != null) return;
        phases = createPhases();
        moves = new ArrayList<>(createScripted());
        phases.forEach(p -> moves.addAll(p.moves()));
    }

    public final BossPhase<?> phase() {
        build();
        return phases.get(Mth.clamp(entityData.get(PHASE), 0, phases.size() - 1));
    }

    public final int phaseIndex() {
        return entityData.get(PHASE);
    }

    public final int hits() {
        return entityData.get(HITS);
    }

    public final boolean dying() {
        return dying;
    }

    /** The move under way, on either side; null between moves. */
    @Nullable
    public final BossMove<?> move() {
        if (!level().isClientSide) return move;
        build();
        int i = (entityData.get(MOVE) & 0xFF) - 1;
        return i < 0 || i >= moves.size() ? null : moves.get(i);
    }

    public final boolean doing(String id) {
        BossMove<?> m = move();
        return m != null && m.id.equals(id);
    }

    public final BossMove.Stage stage() {
        return level().isClientSide ? BossMove.Stage.values()[entityData.get(MOVE) >> 8 & 3] : stage;
    }

    /** Client: how far through the current stage it is, 0 to 1. */
    public final float stageProgress(float partial) {
        BossMove<?> m = move();
        return m == null ? 0 : Mth.clamp((tickCount - seenAt + partial) / Math.max(1, m.length(stage())), 0, 1);
    }

    /** Ticks into the current stage, on either side. */
    public final int stageTicks() {
        return level().isClientSide ? tickCount - seenAt : Math.max(0, stageTick - 1);
    }

    public final void startMove(BossMove<?> next) {
        if (move != null) move.stop();
        move = next;
        lastMove = next.id;
        stage = BossMove.Stage.WINDUP;
        stageTick = 0;
        serial++;
        next.start();
        if (move == next) sync();
    }

    /** The move under way, or the one before if there is none. */
    public final String lastMove() {
        return lastMove;
    }

    public final void nextStage() {
        if (move == null) return;
        if (stage == BossMove.Stage.RECOVER) {
            endMove();
            return;
        }
        stage = BossMove.Stage.values()[stage.ordinal() + 1];
        stageTick = 0;
        sync();
    }

    public final void endMove() {
        if (move == null) return;
        BossMove<?> old = move;
        rest = old.rest();
        move = null;
        old.stop();
        if (move == null) sync();
    }

    private void sync() {
        entityData.set(MOVE, move == null ? 0 : (serial & 0x7FFF) << 12 | stage.ordinal() << 8 | moves.indexOf(move) + 1);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (MOVE.equals(key)) seenAt = tickCount;
    }

    /** Jumps to a phase (also used by /forlornfossil phase). */
    public final void setPhase(int index) {
        build();
        phase().exit();
        entityData.set(PHASE, index);
        entityData.set(HITS, 0);
        phase().enter();
        entered = true;
        showProgress();
    }

    @Override
    protected void customServerAiStep() {
        think();
        if (!isRemoved()) settleTurn();
    }

    private void think() {
        build();
        if (!entered) {
            entered = true;
            phase().enter();
            showProgress();
        }
        BossPhase<?> phase = phase();
        phase.tick();
        if (isRemoved()) return;
        if (move == null) {
            phase.idle();
            if (!dying && --rest <= 0 && !challengers().isEmpty()) pick(phase);
            return;
        }
        BossMove<?> now = move;
        BossMove.Stage at = stage;
        int t = stageTick++, before = serial;
        if (t < now.length(at)) {
            switch (at) {
                case WINDUP -> now.windup(t);
                case ACTIVE -> now.active(t);
                case RECOVER -> now.recover(t);
            }
        }
        if (move == now && stage == at && serial == before && stageTick >= now.length(at)) nextStage();
    }

    private void pick(BossPhase<?> phase) {
        BossMove<?> chosen = phase.choose();
        if (chosen != null) {
            startMove(chosen);
            return;
        }
        int total = 0;
        for (BossMove<?> m : phase.moves()) total += m.weight();
        if (total <= 0) {
            rest = 5;
            return;
        }
        int roll = random.nextInt(total);
        for (BossMove<?> m : phase.moves()) {
            roll -= m.weight();
            if (roll < 0) {
                startMove(m);
                return;
            }
        }
    }

    // ------------------------------------------------------------------ being hit

    /** A Gear Top came near: works out what it touched and what that does. */
    public final RamResult rammedBy(GearTopEntity top, LivingEntity rider) {
        if (dying || !isAlive()) return RamResult.MISS;
        AABB box = top.getBoundingBox().inflate(0.2);
        for (RamZone zone : phase().zones()) {
            if (!zone.box(this).intersects(box)) continue;
            RamResult result = phase().rammed(zone, top);
            if (result == RamResult.HIT) hitBy(rider);
            else if (result == RamResult.CLANG) playSound(SoundEvents.ANVIL_LAND, 0.8F, 0.7F);
            if (result != RamResult.MISS) return result;
        }
        return RamResult.MISS;
    }

    private void hitBy(LivingEntity rider) {
        int hits = hits() + 1;
        entityData.set(HITS, hits);
        letHurt = true;                                        // the small wound is for the red flash and to know who did it
        invulnerableTime = 0;
        hurt(rider instanceof Player p ? damageSources().playerAttack(p) : damageSources().mobAttack(rider), 0.01F);
        letHurt = false;
        setHealth(getMaxHealth());
        level().broadcastEntityEvent(this, BIG_SHAKE);
        BossPhase<?> phase = phase();
        phase.onHit(hits);
        if (hits >= phase.hitsNeeded) {
            if (phaseIndex() + 1 < phases.size()) setPhase(phaseIndex() + 1);
            else {
                dying = true;
                beaten();
            }
        }
        showProgress();
    }

    protected final void showProgress() {
        if (woundable()) {
            bar.setProgress(Mth.clamp(getHealth() / getMaxHealth(), 0, 1));
            bar.setName(getDisplayName());
            return;
        }
        int all = 0, done = 0;
        for (int i = 0; i < phases.size(); i++) {
            all += phases.get(i).hitsNeeded;
            if (i < phaseIndex()) done += phases.get(i).hitsNeeded;
        }
        bar.setProgress(Mth.clamp(1 - (done + hits()) / (float) all, 0, 1));
        bar.setName(getDisplayName());
    }

    protected final void barColour(BossEvent.BossBarColor colour) {
        bar.setColor(colour);
    }

    protected final void showBar(boolean shown) {
        bar.setVisible(shown);
    }

    /** Ends it for real: drops, experience, advancements. */
    protected final void finish() {
        letHurt = true;
        LivingEntity by = getKillCredit();
        invulnerableTime = 0;
        hurt(by instanceof Player p ? damageSources().playerAttack(p) : damageSources().generic(), Float.MAX_VALUE);
        letHurt = false;
        if (isAlive()) kill();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (letHurt || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(source, amount);
        if (woundable()) return !level().isClientSide && wound(source, amount);
        if (!level().isClientSide && source.getEntity() != null && amount > 0) {
            playSound(SoundEvents.SHIELD_BLOCK, 0.7F, 0.6F);     // weapons glance off old bone
        }
        return false;
    }

    private boolean wound(DamageSource source, float amount) {
        if (dying || sheltered() || source.getEntity() == this || !super.hurt(source, amount)) return false;
        while (!dying && phaseIndex() + 1 < phases.size() && getHealth() <= getMaxHealth() * phase().until()) setPhase(phaseIndex() + 1);
        showProgress();
        return true;
    }

    /** A blow that would kill a woundable boss starts its death scene instead. */
    @Override
    public void die(DamageSource source) {
        if (woundable() && !dying && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            setHealth(1);
            dying = true;
            beaten();
            return;
        }
        super.die(source);
    }

    @Override
    protected void tickDeath() {
        if (!level().isClientSide && !isRemoved()) {
            level().broadcastEntityEvent(this, (byte) 60);
            remove(RemovalReason.KILLED);
        }
    }

    // ------------------------------------------------------------------ helpers for moves

    public final Vec3 forward() {
        return Vec3.directionFromRotation(0, getYRot());
    }

    // ---- turning with weight

    /** Ticks it takes to get up to full turning speed. More = heavier. */
    protected int turnWeight() {
        return 7;
    }

    /**
     * Call every tick while it should turn to something. The body gathers speed, brakes in time to stop on the mark
     * and follows through if it is told to stop early; the head gets there first. {@code most} is the top speed in
     * degrees a tick. The model shows the rest (see {@link #yawAgo} and {@link #turnRate}).
     */
    public final void turnTo(Vec3 at, float most) {
        double dx = at.x - getX(), dz = at.z - getZ();
        if (dx * dx + dz * dz < 0.01) return;
        float gap = Mth.wrapDegrees((float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90F - getYRot());
        float gain = most / turnWeight();
        if (Math.abs(gap) < gain && Math.abs(turnSpeed) <= gain * 2) turnSpeed = gap;
        else turnSpeed = Mth.approach(turnSpeed, Math.signum(gap) * Math.min(most, (float) Math.sqrt(1.6F * gain * Math.abs(gap))), gain);
        headLead = Mth.approach(headLead, Mth.clamp(gap, -60, 60), 9);
        turned = true;
        swing(turnSpeed);
    }

    private void swing(float by) {
        setYRot(getYRot() + by);
        yBodyRot = getYRot();
        yHeadRot = getYRot() + headLead;
    }

    /** Puts it facing this way at once. For placing it, not for moves: it has no weight. */
    public final void face(float yaw) {
        turnSpeed = 0;
        headLead = 0;
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
    }

    /** Walks the way it faces, easing into and out of the pace, and slowing while it still has far to turn. */
    public final void stride(double speed) {
        double turning = 1 - Math.min(0.75, Math.abs(turnSpeed) / 6);
        pace = Mth.lerp(0.14, pace, speed * turning);
        go(forward().scale(pace));
    }

    private void settleTurn() {
        if (!turned) {
            turnSpeed *= 0.72F;
            if (Math.abs(turnSpeed) < 0.05F) turnSpeed = 0;
            headLead = Mth.approach(headLead, 0, 6);
            swing(turnSpeed);
        }
        turned = false;
    }

    /** Client: how far round it was this many ticks ago, compared with now, in degrees. Parts that trail use this. */
    public final float yawAgo(float ticks, float partial) {
        float back = Mth.clamp(ticks + 1 - partial, 0, TRAIL - 2);
        int whole = (int) back;
        float then = Mth.lerp(back - whole, trail(whole), trail(whole + 1)), now = Mth.lerp(partial, trail(1), trail(0));
        return then - now;
    }

    private float trail(int back) {
        return yawTrail[Math.floorMod(trailAt - back, TRAIL)];
    }

    /** Client: degrees a tick, smoothed. Positive turns to its right. */
    public final float turnRate(float partial) {
        return Mth.lerp(partial, rateO, rate);
    }

    /** Client: every degree it has ever turned, for feet that step while turning. */
    public final float turnedInAll(float partial) {
        return Mth.lerp(partial, turnedAllO, turnedAll);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) return;
        float last = trail(0), by = trailFilled ? Mth.wrapDegrees(getYRot() - last) : 0;
        if (!trailFilled) {
            java.util.Arrays.fill(yawTrail, getYRot());
            trailFilled = true;
        }
        float now = trail(0) + by;                                 // kept unwrapped, so it never jumps at 180
        trailAt = (trailAt + 1) % TRAIL;
        yawTrail[trailAt] = now;
        rateO = rate;
        rate = Mth.lerp(0.35F, rate, by);
        turnedAllO = turnedAll;
        turnedAll += Math.abs(rate);
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                yBodyRot = getYRot();                              // no vanilla body swivel
            }
        };
    }

    public final void go(Vec3 flat) {
        setDeltaMovement(flat.x, getDeltaMovement().y, flat.z);
    }

    @Nullable
    public final LivingEntity nearest() {
        LivingEntity best = null;
        for (LivingEntity e : challengers()) if (best == null || e.distanceToSqr(this) < best.distanceToSqr(this)) best = e;
        return best;
    }

    /** Hurts a challenger and throws them (with their Gear Top, if they are on one). */
    public final boolean strike(LivingEntity who, float damage, Vec3 push) {
        if (!who.hurt(damageSources().mobAttack(this), damage)) return false;
        if (who.getVehicle() instanceof GearTopEntity top) top.knock(push);
        else {
            who.setDeltaMovement(push);
            who.hurtMarked = true;
        }
        return true;
    }

    public final void burst(ParticleOptions type, Vec3 at, int count, double spread, double speed) {
        if (level() instanceof ServerLevel l) l.sendParticles(type, at.x, at.y, at.z, count, spread, spread * 0.5, spread, speed);
    }

    public final void say(SoundEvent sound, float volume, float pitch) {
        level().playSound(null, blockPosition(), sound, getSoundSource(), volume, pitch);
    }

    public final void shake(boolean big) {
        level().broadcastEntityEvent(this, big ? BIG_SHAKE : SHAKE);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == SHAKE || id == BIG_SHAKE) IGoByJake.forlornfossil.client.Shake.add(id == SHAKE ? 0.35F : 1F);
        else super.handleEntityEvent(id);
    }

    // ------------------------------------------------------------------ the rest

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(PHASE, 0);
        entityData.define(HITS, 0);
        entityData.define(MOVE, 0);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Phase", phaseIndex());
        tag.putInt("Hits", hits());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(PHASE, tag.getInt("Phase"));
        entityData.set(HITS, tag.getInt("Hits"));
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bar.removePlayer(player);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    @Override
    protected boolean canRide(Entity vehicle) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushEntities() {
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(5);
    }
}
