package IGoByJake.forlornfossil.entity;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.boss.LairBoss;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/** The small fry of these fights: each boss's own young, guests and hangers-on. They come with it and go with it. */
public class Critter extends Monster {
    public enum Kind {
        CRABLET("crablet", 0.7F, 0.5F, 8, 3, 0.30, false, 6, 0xD9572E, SoundEvents.TURTLE_EGG_CRACK),
        MOTHLING("mothling", 0.6F, 0.6F, 6, 2, 0.34, true, 2, 0xDDE4FF, SoundEvents.PHANTOM_HURT),
        BATLING("batling", 0.6F, 0.6F, 6, 3, 0.42, true, 2, 0xC05A66, SoundEvents.BAT_HURT),
        NEWT("newt", 0.8F, 0.45F, 7, 0, 0.3, false, 4, 0x9CFF3A, SoundEvents.SLIME_SQUISH_SMALL);

        public final String piece;
        final float wide, high;
        final double health, bite, speed;
        final boolean flies;
        final int limbs;
        final int colour;
        final SoundEvent cry;

        Kind(String piece, float wide, float high, double health, double bite, double speed, boolean flies, int limbs, int colour, SoundEvent cry) {
            this.piece = piece;
            this.wide = wide;
            this.high = high;
            this.health = health;
            this.bite = bite;
            this.speed = speed;
            this.flies = flies;
            this.limbs = limbs;
            this.colour = colour;
            this.cry = cry;
        }
    }

    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(Critter.class, EntityDataSerializers.INT);
    /** Drawn as somebody on your side. */
    private static final EntityDataAccessor<Boolean> FRIEND = SynchedEntityData.defineId(Critter.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> BOSS = SynchedEntityData.defineId(Critter.class, EntityDataSerializers.INT);
    @Nullable
    private LairBoss boss;
    /** It has changed sides and fights its own boss. */
    private boolean turned;
    private boolean meek;
    /** Ticks until this one bursts; 0 = not about to. */
    private static final EntityDataAccessor<Integer> FUSE = SynchedEntityData.defineId(Critter.class, EntityDataSerializers.INT);
    private boolean tumbles;
    private int wait = 20, life = Integer.MAX_VALUE;

    public Critter(EntityType<? extends Critter> type, Level level) {
        super(type, level);
        xpReward = 1;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 10).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 3).add(Attributes.FOLLOW_RANGE, 40);
    }

    public static Critter spawn(LairBoss boss, Kind kind, Vec3 at, Vec3 way) {
        Critter c = ForlornFossil.CRITTER.get().create(boss.level());
        c.boss = boss;
        c.entityData.set(BOSS, boss.getId());
        c.kind(kind);
        c.moveTo(at.x, at.y, at.z, way.lengthSqr() < 0.01 ? boss.getRandom().nextFloat() * 360 : (float) Gait.yawOf(way), 0);
        c.setDeltaMovement(way);
        c.setTarget(boss.nearest());
        boss.level().addFreshEntity(c);
        return c;
    }

    public void kind(Kind k) {
        entityData.set(KIND, k.ordinal());
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(k.health);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(k.bite);
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(k.speed);
        setHealth((float) k.health);
        setNoGravity(k.flies);
    }

    public Critter lives(int ticks) {
        life = ticks;
        return this;
    }

    /** From now on it is on the other side. */
    public Critter turned() {
        turned = true;
        entityData.set(FRIEND, true);
        setTarget(boss);
        return this;
    }

    /** It wants nothing but to be with the big one. */
    public Critter meek() {
        meek = true;
        setTarget(null);
        return this;
    }

    public boolean friendly() {
        return turned;
    }

    public Kind kind() {
        return Kind.values()[Mth.clamp(entityData.get(KIND), 0, Kind.values().length - 1)];
    }

    public boolean of(LairBoss b, Kind k) {
        return boss == b && kind() == k && isAlive();
    }

    @Override
    protected void registerGoals() {
    }

    @Override
    public net.minecraft.world.entity.MobType getMobType() {
        return kind() == Kind.CRABLET || kind() == Kind.MOTHLING ? net.minecraft.world.entity.MobType.ARTHROPOD : super.getMobType();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (boss == null && entityData.get(BOSS) >= 0 || boss != null && (boss.isRemoved() || boss.asleep() || boss.dying()) || tickCount > life) {
            Harm.burst(level(), new Hue(kind().colour), position().add(0, 0.4, 0), 8, 0.3, 0.1);
            discard();
            return;
        }
        if (entityData.get(FUSE) > 0) {
            int left = entityData.get(FUSE) - 1;
            entityData.set(FUSE, left);
            getNavigation().stop();
            if (tumbles && onGround() && left > 3) setDeltaMovement(getDeltaMovement().multiply(1.5, 0, 1.5).add(0, 0.34, 0));      // and off it bounces
            if (left % 4 == 0) playSound(SoundEvents.SLIME_SQUISH_SMALL, 1.4F, 1.9F - left * 0.03F);
            if (left > 0) return;
            if (boss != null) boss.bursts(this);
            discard();
            return;
        }
        if (meek && boss != null) {
            if (distanceTo(boss) > 3.5 && tickCount % 5 == 0) getNavigation().moveTo(boss.getX(), boss.getY(), boss.getZ(), 1.15);
            getLookControl().setLookAt(boss, 30, 30);
            return;
        }
        LivingEntity e = turned ? boss : boss instanceof IGoByJake.forlornfossil.boss.Quarry q ? q.mark() : boss != null ? boss.nearest() : level().getNearestPlayer(this, 24);
        setTarget(e);
        if (e == null && kind().flies) setDeltaMovement(getDeltaMovement().scale(0.9).add(Math.cos(tickCount * 0.1 + getId()) * 0.02, 0, Math.sin(tickCount * 0.1 + getId()) * 0.02));
        if (e == null || isNoAi()) return;
        if (wait > 0) wait--;
        Vec3 to = turned && boss != null ? boss.position() : e.getBoundingBox().getCenter();
        Vec3 d = to.subtract(position().add(0, getBbHeight() / 2, 0));
        if (kind().flies) {                                       // swoops, sweeps past, comes round again
            double a = tickCount * 0.13 + getId();
            Vec3 want = wait > 0 ? d.add(Math.cos(a) * 4, 2.6 + Math.sin(a * 0.7), Math.sin(a) * 4) : d;
            setDeltaMovement(getDeltaMovement().scale(0.88).add(want.normalize().scale(kind().speed * 0.17)));
            Vec3 v = getDeltaMovement();
            if (v.horizontalDistanceSqr() > 1.0E-3) setYRot((float) Gait.yawOf(v));
            yBodyRot = yHeadRot = getYRot();
        } else {
            if (tickCount % 5 == getId() % 5) getNavigation().moveTo(to.x, e.getY(), to.z, 1);
            getLookControl().setLookAt(e, 30, 30);
        }
        boolean near = boss != null && turned ? boss.touches(getBoundingBox().inflate(0.7)) : getBoundingBox().inflate(0.35).intersects(e.getBoundingBox());
        if (kind() == Kind.NEWT && boss != null) {                 // it does not bite. It swells up
            if (wait <= 0 && distanceToSqr(e) < 2.2 * 2.2) lights(18);
            return;
        }
        if (wait > 0 || !near) return;
        wait = kind().flies ? 45 : 22;
        swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        playSound(kind().cry, 1, 1.4F);
        if (turned) {
            boss.invulnerableTime = 0;
            boss.bitten(this, (float) kind().bite);
        } else if (boss != null) boss.strike(e, (float) kind().bite, d.multiply(1, 0, 1).normalize().scale(0.3).add(0, 0.15, 0));
        else doHurtTarget(e);
    }

    private void lights(int ticks) {
        if (entityData.get(FUSE) > 0) return;
        entityData.set(FUSE, ticks);
        playSound(SoundEvents.CREEPER_PRIMED, 1, 1.6F);
    }

    public void draw(float partial, float age, Pieces.Sink out) {
        Kind k = kind();
        Vec3 at = getPosition(partial), f = Gait.forward(Mth.rotLerp(partial, yBodyRotO, yBodyRot)), up = new Vec3(0, 1, 0), l = new Vec3(f.z, 0, -f.x);
        float walk = walkAnimation.position(partial), much = Math.min(1, walkAnimation.speed(partial) * 1.4F);
        double bob = k.flies ? 0.12 * Math.sin(age * 0.5) : 0.05 * Math.abs(Math.sin(walk * 1.1)) * much, die = deathTime > 0 ? Math.min(1, (deathTime + partial) / 10) : 0;
        up = up.add(l.scale(die * 3 + (k.flies ? 0 : 0.12 * Math.sin(walk * 1.1) * much))).normalize();
        f = Pieces.square(up, f);
        Vec3 b = at.add(0, bob + (k.flies ? getBbHeight() * 0.5 : 0), 0);
        String look = k.piece;
        int fuse = entityData.get(FUSE);
        double big = fuse > 0 ? 1 + 0.6 * Math.max(0, 1 - fuse / 18.0) + 0.12 * Math.sin(age * 1.8) : 1;
        out.piece(look, b, f, up, big, fuse > 0 ? 1 / Math.sqrt(big) + 0.1 : 1, fuse > 0 ? 2 : 1);
        for (int i = 0; i < k.limbs; i++) {
            int s = i % 2 == 0 ? 1 : -1, row = i / 2, rows = k.limbs / 2;
            if (k.flies) {
                double a = 0.9 * Math.sin(age * 1.5 + getId());
                Vec3 out2 = l.scale(s * Math.cos(a)).add(up.scale(Math.sin(a)));
                out.piece(look + "_limb", b.add(l.scale(0.12 * s)), out2, Pieces.square(out2, f), 1, 1, 1);
            } else {
                double z = rows == 1 ? 0 : (row / (rows - 1.0) - 0.5) * getBbWidth() * 1.1, a = 0.8 * Math.sin(walk * 1.1 + (s + 1) * 1.57 + row * 2.2) * much;
                boolean crab = k == Kind.CRABLET;
                Vec3 hip = b.add(l.scale(s * getBbWidth() * (crab ? 0.42 : 0.26))).add(f.scale(z)).add(0, k == Kind.NEWT ? 0.2 : crab ? 0.25 : getBbHeight() * 0.42, 0);
                Vec3 way = crab || k == Kind.NEWT ? l.scale(s).add(f.scale(a)).add(0, -0.7, 0).normalize() : up.scale(-1).add(f.scale(a)).normalize();
                out.piece(look + "_limb", hip, way, Pieces.square(way, f), 1, 1, 1);
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() instanceof PhasedBoss && !turned) return false;
        if (kind() == Kind.NEWT && boss != null && !level().isClientSide && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (tumbles) return false;
            if (amount >= getHealth()) {                           // struck down, it goes rolling away, and still goes off
                tumbles = true;
                Vec3 from = source.getSourcePosition(), d = from == null ? Vec3.ZERO : position().subtract(from).multiply(1, 0, 1);
                if (source.getEntity() instanceof LivingEntity l && l.getLookAngle().horizontalDistance() > 0.2) d = l.getLookAngle().multiply(1, 0, 1);
                setDeltaMovement(d.normalize().scale(0.85).add(0, 0.42, 0));
                hasImpulse = true;
                setHealth(1);
                entityData.set(FUSE, 0);
                lights(26);
                boss.lost(this);
                return true;
            }
        }
        return super.hurt(source, amount);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (boss != null && !level().isClientSide) boss.lost(this);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return kind().cry;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return kind().cry;
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return boss == null;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.scalable(kind().wide, kind().high);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (KIND.equals(key)) refreshDimensions();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(KIND, 0);
        entityData.define(BOSS, -1);
        entityData.define(FRIEND, false);
        entityData.define(FUSE, 0);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Kind", entityData.get(KIND));
        tag.putBoolean("Fighting", boss != null);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        kind(Kind.values()[Mth.clamp(tag.getInt("Kind"), 0, Kind.values().length - 1)]);
        if (tag.getBoolean("Fighting")) life = 1;                      // its fight is over; so is it
    }
}
