package IGoByJake.forlornfossil.cratersting;

import IGoByJake.forlornfossil.ForlornFossil;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import javax.annotation.Nullable;

/** Star crystal breaking out of the ground: the dust jumps, then it is there, then it sinks away. */
public class StarSpike extends Entity {
    private static final EntityDataAccessor<Integer> WAIT = SynchedEntityData.defineId(StarSpike.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(StarSpike.class, EntityDataSerializers.FLOAT);
    private static final int STAYS = 14, SINKS = 7;
    @Nullable
    private Cratersting boss;

    public StarSpike(EntityType<? extends StarSpike> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    static void raise(Cratersting boss, Vec3 at, int wait, float size) {
        StarSpike s = new StarSpike(ForlornFossil.STAR_SPIKE.get(), boss.level());
        s.boss = boss;
        s.entityData.set(WAIT, Math.max(14, wait));
        s.entityData.set(SIZE, size);
        s.moveTo(at.x, boss.rigGround(at), at.z, boss.getRandom().nextFloat() * 360, 0);
        boss.level().addFreshEntity(s);
    }

    public float size() {
        return entityData.get(SIZE);
    }

    /** How far along the warning is that shows before it breaks through: 0 to 1. */
    public float warns(float partial) {
        return Math.min(1, (tickCount + partial) / Math.max(1, entityData.get(WAIT)));
    }

    /** How far out of the ground it is, 0 to 1 (a little over as it breaks through). */
    public float out(float partial) {
        float t = tickCount + partial - entityData.get(WAIT);
        if (t < 0) return 0;
        if (t < 4) return 1.15F * Mth.sin(t / 4 * Mth.HALF_PI);
        return t < STAYS ? 1 : Math.max(0, 1 - (t - STAYS) / SINKS);
    }

    @Override
    public void tick() {
        super.tick();
        int t = tickCount - entityData.get(WAIT);
        if (level().isClientSide) {
            if (t < 0 && t > -14) level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, level().getBlockState(blockPosition().below())), getRandomX(0.6), getY() + 0.05, getRandomZ(0.6), 0, 0.15, 0);
            return;
        }
        if (t == 1) {
            playSound(SoundEvents.AMETHYST_CLUSTER_PLACE, 1.2F, 0.6F + random.nextFloat() * 0.4F);
            if (boss != null && boss.isAlive()) for (LivingEntity e : boss.challengers()) {
                if (e.getBoundingBox().intersects(getBoundingBox().inflate(0.15))) boss.strike(e, 7, new Vec3(0, 0.6, 0));
            }
        }
        if (t > STAYS + SINKS) discard();
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(WAIT, 10);
        entityData.define(SIZE, 1F);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
