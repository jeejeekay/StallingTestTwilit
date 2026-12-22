package IGoByJake.forlornfossil.cairnfang;

import IGoByJake.forlornfossil.ForlornFossil;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * One of its stone swords, thrown. It turns end over end, stands in the ground for a while and flies home; break it
 * while it stands and the beast has lost that fang for good.
 */
public class ThrownFang extends Entity {
    public static final int FLYING = 0, STUCK = 1, HOME = 2;
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(ThrownFang.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CRACKS = SynchedEntityData.defineId(ThrownFang.class, EntityDataSerializers.INT);
    private static final int STANDS = 150;
    private static final float TOUGH = 26;
    @Nullable
    private Cairnfang boss;
    private int bit, since;
    private float hurt;
    /** For drawing: how far it has turned over. */
    public float spin, spinO;

    public ThrownFang(EntityType<? extends ThrownFang> type, Level level) {
        super(type, level);
    }

    static ThrownFang fling(Cairnfang boss, int bit, Vec3 from, Vec3 at) {
        ThrownFang f = new ThrownFang(ForlornFossil.THROWN_FANG.get(), boss.level());
        f.boss = boss;
        f.bit = bit;
        f.setPos(from);
        Vec3 d = at.subtract(from);
        double ticks = Math.max(6, d.horizontalDistance() / 1.05);
        f.setDeltaMovement(d.x / ticks, d.y / ticks + 0.03 * ticks, d.z / ticks);
        f.setYRot((float) Gait.yawOf(d));
        boss.level().addFreshEntity(f);
        return f;
    }

    public int state() {
        return entityData.get(STATE);
    }

    public int cracks() {
        return entityData.get(CRACKS);
    }

    @Override
    public void tick() {
        super.tick();
        since++;
        spinO = spin;
        if (state() != STUCK) spin += 0.75F;
        if (level().isClientSide) {
            if (tickCount % 3 == 0) level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getRandomX(0.5), getY() + 0.4 + random.nextDouble() * 1.2, getRandomZ(0.5), 0, 0.03, 0);
            return;
        }
        if (boss == null || !boss.isAlive() || boss.asleep()) {
            discard();
            return;
        }
        switch (state()) {
            case FLYING -> {
                setDeltaMovement(getDeltaMovement().add(0, -0.06, 0));
                move(MoverType.SELF, getDeltaMovement());
                cut(9);
                if (since % 4 == 0) playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.6F);
                if (onGround() || horizontalCollision || since > 60) {
                    entityData.set(STATE, STUCK);
                    since = 0;
                    setDeltaMovement(Vec3.ZERO);
                    playSound(SoundEvents.ANVIL_LAND, 1.5F, 0.7F);
                    playSound(SoundEvents.TRIDENT_HIT_GROUND, 2F, 0.6F);
                    chips(30);
                }
            }
            case STUCK -> {
                move(MoverType.SELF, new Vec3(0, -0.3, 0));
                if (since > STANDS) {
                    entityData.set(STATE, HOME);
                    since = 0;
                    noPhysics = true;
                }
            }
            default -> {
                Vec3 d = boss.gait.now.head.subtract(position());
                double far = d.length();
                setPos(position().add(d.scale(Math.min(1, 0.9 / Math.max(0.01, far)))));
                cut(7);
                if (far < 1.4) {
                    boss.fangBack(bit);
                    playSound(SoundEvents.ANVIL_PLACE, 1.4F, 1.1F);
                    discard();
                }
            }
        }
    }

    private void cut(float damage) {
        for (LivingEntity e : boss.challengers()) if (e.getBoundingBox().intersects(getBoundingBox().inflate(0.35))) boss.strike(e, damage, getDeltaMovement().multiply(0.6, 0, 0.6).add(0, 0.35, 0));
    }

    private void chips(int n) {
        if (level() instanceof ServerLevel l) l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()), getX(), getY() + 0.6, getZ(), n, 0.3, 0.4, 0.3, 0.1);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isRemoved() || state() != STUCK || source.getEntity() instanceof Cairnfang || source.getEntity() instanceof Cairnling) return false;
        hurt += amount;
        entityData.set(CRACKS, Math.min(3, (int) (hurt / TOUGH * 4)));
        chips(12);
        playSound(SoundEvents.STONE_BREAK, 2F, 0.8F);
        if (hurt >= TOUGH) {
            chips(60);
            playSound(SoundEvents.SHIELD_BREAK, 2.5F, 0.5F);
            if (boss != null) boss.fangBroken(bit);
            discard();
        }
        return true;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved() && state() == STUCK;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(STATE, FLYING);
        entityData.define(CRACKS, 0);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
