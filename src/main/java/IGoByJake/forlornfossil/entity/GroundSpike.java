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
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/** A blade of rough stone breaking out of the ground, leaning the way the furrow runs, and sinking again. */
public class StoneTooth extends Entity {
    private static final EntityDataAccessor<Integer> WAIT = SynchedEntityData.defineId(StoneTooth.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(StoneTooth.class, EntityDataSerializers.FLOAT);
    private static final int STAYS = 16, SINKS = 8;
    @Nullable
    private LivingEntity owner;
    private Vec3 way = Vec3.ZERO;

    public StoneTooth(EntityType<? extends StoneTooth> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    static void raise(LivingEntity owner, Vec3 at, Vec3 way, int wait, float size) {
        StoneTooth s = new StoneTooth(ForlornFossil.STONE_TOOTH.get(), owner.level());
        s.owner = owner;
        s.way = way;
        s.entityData.set(WAIT, wait);
        s.entityData.set(SIZE, size);
        s.moveTo(at.x, Cairnfang.ground(owner.level(), at.x, at.z, owner.getY()), at.z, (float) Gait.yawOf(way), 0);
        owner.level().addFreshEntity(s);
    }

    public float size() {
        return entityData.get(SIZE);
    }

    /** How far out of the ground, 0 to 1 and a little over as it breaks through. */
    public float out(float partial) {
        float t = tickCount + partial - entityData.get(WAIT);
        if (t < 0) return 0;
        if (t < 3) return 1.15F * Mth.sin(t / 3 * Mth.HALF_PI);
        return t < STAYS ? 1 : Math.max(0, 1 - (t - STAYS) / SINKS);
    }

    @Override
    public void tick() {
        super.tick();
        int t = tickCount - entityData.get(WAIT);
        if (level().isClientSide) {
            if (t < 1 && t > -10) for (int i = 0; i < 2; i++) level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, level().getBlockState(blockPosition().below())), getRandomX(0.6), getY() + 0.05, getRandomZ(0.6), 0, 0.18, 0);
            return;
        }
        if (t == 1) {
            if (level() instanceof ServerLevel l) l.sendParticles(ForlornFossil.SOUL_STREAK.get(), getX(), getY() + 0.2, getZ(), 0, (random.nextDouble() - 0.5) * 0.4, 1, (random.nextDouble() - 0.5) * 0.4, 0.35);
            playSound(SoundEvents.DEEPSLATE_BREAK, 1.3F, 0.6F + random.nextFloat() * 0.3F);
            AABB box = getBoundingBox().inflate(0.15);
            Vec3 push = way.scale(0.35).add(0, 0.6, 0);
            if (owner instanceof Cairnfang boss) {
                if (boss.isAlive()) for (LivingEntity e : boss.challengers()) if (e.getBoundingBox().intersects(box)) boss.strike(e, 7, push);
            } else if (owner instanceof Player player) for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, box, e -> e != player && !e.isAlliedTo(player) && !(e instanceof OwnableEntity o && o.getOwner() == player))) {
                if (e.hurt(damageSources().playerAttack(player), 7)) e.push(push.x, push.y * 0.7, push.z);
            }
        }
        if (t > STAYS + SINKS) discard();
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(WAIT, 8);
        entityData.define(SIZE, 1F);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
