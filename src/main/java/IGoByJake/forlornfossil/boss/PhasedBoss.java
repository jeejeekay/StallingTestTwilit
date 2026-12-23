package IGoByJake.forlornfossil.boss;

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
 * A boss made of phases, each with its own moves and its own rules for what hurts it. See docs/MAKING-A-BOSS.md.
 */
public abstract class PhasedBoss extends Monster {
    /** Entity events (sent to clients) that shake the screen: small and big. */
    public static final byte SHAKE = 70, BIG_SHAKE = 71;

    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(PhasedBoss.class, EntityDataSerializers.INT);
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

    /** Its health bar's colour; yellow unless it says so. */
    protected final void barColour(BossEvent.BossBarColor colour) {
        bar.setColor(colour);
    }

    // ------------------------------------------------------------------ what a boss is made of

    /** The phases in order. Called once. */
    protected abstract List<BossPhase<?>> createPhases();

    /** Moves outside any phase's own list: waking, staggering, changing shape, dying. Called once. */
    protected abstract List<BossMove<?>> createScripted();

    /** Everyone taking part. */
    public abstract List<LivingEntity> challengers();

    /** Its health has run out. Play a death scene and then call {@link #finish()}. */
    protected abstract void beaten();

    /** True while nothing can hurt it (out of reach, asleep). */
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

    /** How many phases it has. */
    public final int phases() {
        build();
        return phases.size();
    }

    public final int phaseIndex() {
        return entityData.get(PHASE);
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

    /**
     * Takes this much health away whatever armour it has, for blows the fight itself deals (running into a wall). Ends
     * the phase, or starts the death scene, like any other wound.
     */
    protected final void take(float amount, @Nullable LivingEntity by) {
        if (dying) return;
        if (by instanceof Player p) setLastHurtByPlayer(p);
        else if (by != null) setLastHurtByMob(by);
        hurtTime = hurtDuration = 10;                          // the red flash
        level().broadcastDamageEvent(this, damageSources().generic());
        setHealth(Math.max(1, getHealth() - amount));
        level().broadcastEntityEvent(this, BIG_SHAKE);
        if (getHealth() <= 1) {
            dying = true;
            beaten();
        } else passPhases();
        showProgress();
    }

    private void passPhases() {
        while (!dying && phaseIndex() + 1 < phases.size() && getHealth() <= getMaxHealth() * phase().until()) setPhase(phaseIndex() + 1);
    }

    protected final void showProgress() {
        bar.setProgress(Mth.clamp(getHealth() / getMaxHealth(), 0, 1));
        bar.setName(getDisplayName());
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

    /**
     * A sword counts what it is good against only when it meets the creature itself. These have boxes of their own, so that
     * is made up for here: bane of arthropods, smite and the like work wherever it is struck.
     */
    public final float edge(DamageSource source, float amount) {
        if (!(source.getEntity() instanceof Player p) || source.getDirectEntity() != p) return amount;
        net.minecraft.world.item.ItemStack held = p.getMainHandItem();
        float more = net.minecraft.world.item.enchantment.EnchantmentHelper.getDamageBonus(held, getMobType()) - net.minecraft.world.item.enchantment.EnchantmentHelper.getDamageBonus(held, net.minecraft.world.entity.MobType.UNDEFINED);
        return more <= 0 ? amount : amount + more * Mth.clamp(amount / (float) Math.max(1, p.getAttributeValue(Attributes.ATTACK_DAMAGE)), 0.2F, 1);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (letHurt || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(source, amount);
        return !level().isClientSide && wound(source, amount);
    }

    private boolean wound(DamageSource source, float amount) {
        if (dying || sheltered() || source.getEntity() == this || !super.hurt(source, amount)) return false;
        passPhases();
        showProgress();
        return true;
    }

    /** A blow that would kill it starts its death scene instead. */
    @Override
    public void die(DamageSource source) {
        if (!dying && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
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

    /** Hurts a challenger and throws them. */
    public final boolean strike(LivingEntity who, float damage, Vec3 push) {
        if (!who.hurt(damageSources().mobAttack(this), damage)) return false;
        who.setDeltaMovement(push);
        who.hurtMarked = true;
        return true;
    }

    public final void burst(ParticleOptions type, Vec3 at, int count, double spread, double speed) {
        if (level() instanceof ServerLevel l) l.sendParticles(type, at.x, at.y, at.z, count, spread, spread * 0.5, spread, speed);
    }

    public final void say(SoundEvent sound, float volume, float pitch) {
        level().playSound(null, blockPosition(), sound, getSoundSource(), volume, pitch);
    }

    /** Stars round its head: it is helpless, hit it. The same for every boss. Call every tick. */
    public final void stars(Vec3 head) {
        if (tickCount % 3 != 0) return;
        double a = tickCount * 0.35;
        for (int i = 0; i < 3; i++) burst(new IGoByJake.forlornfossil.entity.Mote(0xFFE066, 2.2F, 9), head.add(Math.cos(a + i * 2.1) * 0.9, 0.9, Math.sin(a + i * 2.1) * 0.9), 1, 0, 0);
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
        entityData.define(MOVE, 0);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Phase", phaseIndex());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(PHASE, tag.getInt("Phase"));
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
