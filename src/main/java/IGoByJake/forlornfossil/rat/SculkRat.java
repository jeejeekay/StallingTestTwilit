package IGoByJake.forlornfossil.cairnfang;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

/**
 * One wolf of the hide, shaken off. Dazed at first; then it hunts with the others, circling and taking turns to dart in;
 * and when it has had enough it runs back and climbs onto its old place. Killed, its ember goes to a cairn.
 */
public class Cairnling extends Monster {
    public static final int DAZED = 0, CIRCLING = 1, DARTING = 2, RETURNING = 3;
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(Cairnling.class, EntityDataSerializers.INT);
    /** How long it stays off before it makes for the beast again. */
    private static final int STAYS_OFF = 300;
    @Nullable
    private Cairnfang boss;
    private int seat = -1, since, off;
    private double angle;

    public Cairnling(EntityType<? extends Cairnling> type, Level level) {
        super(type, level);
        xpReward = 4;
        setMaxUpStep(1.1F);
        angle = random.nextDouble() * Math.PI * 2;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 16).add(Attributes.MOVEMENT_SPEED, 0.34).add(Attributes.ATTACK_DAMAGE, 3).add(Attributes.FOLLOW_RANGE, 48);
    }

    void belongs(Cairnfang boss, int seat) {
        this.boss = boss;
        this.seat = seat;
        setPersistenceRequired();
    }

    public int seat() {
        return seat;
    }

    public boolean isOf(Cairnfang b) {
        return boss == b;
    }

    public int state() {
        return entityData.get(STATE);
    }

    void state(int s) {
        entityData.set(STATE, s);
        since = 0;
    }

    void dart() {
        if (state() == CIRCLING) state(DARTING);
    }

    void comeBack() {
        if (state() != DAZED) state(RETURNING);
    }

    @Override
    protected void registerGoals() {
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void customServerAiStep() {
        since++;
        off++;
        if (boss == null && seat >= 0 && tickCount % 20 == 1) {               // after a reload: finds its beast again
            List<Cairnfang> all = level().getEntitiesOfClass(Cairnfang.class, getBoundingBox().inflate(64));
            if (!all.isEmpty()) boss = all.get(0);
        }
        if (boss != null && boss.isRemoved()) boss = null;
        LivingEntity prey = boss == null ? getTarget() : boss.dying() ? null : boss.nearest();       // when it falls they lose heart, and go with it
        switch (state()) {
            case DAZED -> {
                if (since > 22) state(CIRCLING);
            }
            case CIRCLING -> circle(prey);
            case DARTING -> dartAt(prey);
            default -> goBack();
        }
        if (boss != null && state() == CIRCLING && off > STAYS_OFF && boss.takesBack()) state(RETURNING);
        if (boss == null && state() == CIRCLING && since > 30 + random.nextInt(50)) state(DARTING);
    }

    /** Round the prey at a distance, each at its own bearing. */
    private void circle(@Nullable LivingEntity prey) {
        if (prey == null) return;
        angle += 0.045 * (getId() % 2 == 0 ? 1 : -1);
        double r = 5.5 + (getId() % 3);
        Vec3 to = prey.position().add(Math.cos(angle) * r, 0, Math.sin(angle) * r);
        if (tickCount % 5 == 0) getNavigation().moveTo(to.x, to.y, to.z, 1.05);
        getLookControl().setLookAt(prey, 30, 30);
        if (since > 90 + getId() % 7 * 14) state(DARTING);
    }

    /** Straight in with a leap at the end, one bite, and out again. */
    private void dartAt(@Nullable LivingEntity prey) {
        if (prey == null || since > 60) {
            state(CIRCLING);
            return;
        }
        getLookControl().setLookAt(prey, 40, 40);
        double far = distanceTo(prey);
        if (tickCount % 3 == 0) getNavigation().moveTo(prey, 1.5);
        if (far < 4 && far > 1.8 && onGround()) {
            Vec3 d = prey.position().subtract(position()).multiply(1, 0, 1).normalize();
            setDeltaMovement(d.x * 0.5, 0.32, d.z * 0.5);
        }
        if (far < 1.7) {
            if (doHurtTarget(prey)) prey.addEffect(new MobEffectInstance(MobEffects.WITHER, 40, 0), this);
            state(CIRCLING);
            Vec3 d = position().subtract(prey.position()).multiply(1, 0, 1).normalize();
            setDeltaMovement(d.x * 0.45, 0.25, d.z * 0.45);
        }
    }

    private void goBack() {
        if (boss == null) {
            state(CIRCLING);
            return;
        }
        if (boss.dying()) return;
        Vec3 to = boss.seatAt(seat);
        if (tickCount % 4 == 0) getNavigation().moveTo(to.x, boss.getY(), to.z, 1.55);
        double far = position().subtract(to).horizontalDistance();
        if (far < 3 && boss.takesBack()) {
            if (far < 1.3 || since > 200) boss.take(this);
            else if (onGround()) setDeltaMovement((to.x - getX()) * 0.22, 0.42, (to.z - getZ()) * 0.22);
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!level().isClientSide && boss != null) boss.lost(this);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide && (state() == RETURNING || random.nextInt(6) == 0)) level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getRandomX(0.4), getY() + 0.6, getRandomZ(0.4), 0, 0.01, 0);
        if (level().isClientSide && state() == DAZED && tickCount % 6 == 0) level().addParticle(ParticleTypes.CRIT, getX(), getY() + 1.1, getZ(), Mth.sin(tickCount) * 0.1, 0.02, Mth.cos(tickCount) * 0.1);
    }

    @Override
    public boolean canAttack(LivingEntity e) {
        return !(e instanceof Cairnfang) && !(e instanceof Cairnling) && super.canAttack(e);
    }

    @Override
    protected void pushEntities() {
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.WITHER && super.canBeAffected(effect);
    }

    @Override
    public boolean isAlliedTo(Entity e) {
        return e instanceof Cairnfang || e instanceof Cairnling || super.isAlliedTo(e);
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WOLF_GROWL;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WOLF_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_SKELETON_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.75F;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(STATE, DAZED);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Seat", seat);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        seat = tag.contains("Seat") ? tag.getInt("Seat") : -1;
    }
}
