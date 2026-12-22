package IGoByJake.forlornfossil.cratersting;

import IGoByJake.forlornfossil.ForlornFossil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import javax.annotation.Nullable;

/** One star of the Cratersting's constellation, lodged in the ground. A single hit breaks it, and its lines with it. */
public class StarSeed extends Entity {
    /** Nothing; a thin line to show where; the line burns. */
    public static final int QUIET = 0, DRAWN = 1, BURNING = 2;
    public static final double HEIGHT = 0.75, PULL = 0.05;
    private static final EntityDataAccessor<Integer> LINK = SynchedEntityData.defineId(StarSeed.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(StarSeed.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> LODGED = SynchedEntityData.defineId(StarSeed.class, EntityDataSerializers.BOOLEAN);
    @Nullable
    private Cratersting boss;
    private double ground;

    public StarSeed(EntityType<? extends StarSeed> type, Level level) {
        super(type, level);
        noPhysics = true;
        noCulling = true;
    }

    /** Thrown so that it comes down here after so many ticks. */
    static StarSeed fling(Cratersting boss, Vec3 at, int ticks) {
        StarSeed s = new StarSeed(ForlornFossil.STAR_SEED.get(), boss.level());
        Vec3 from = boss.rig.now.spine[1].add(0, 0.8, 0);
        s.boss = boss;
        s.ground = boss.rigGround(at);
        s.setPos(from);
        s.setDeltaMovement((at.x - from.x) / ticks, (s.ground - from.y) / ticks + PULL * (ticks + 1) / 2, (at.z - from.z) / ticks);
        boss.level().addFreshEntity(s);
        return s;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (!lodged()) level().addParticle(ForlornFossil.STAR_STREAK.get(), getX(), getY() + 0.5, getZ(), 0, 0.03, 0);
            else if (state() == BURNING && random.nextInt(3) == 0) level().addParticle(ParticleTypes.END_ROD, getX(), getY() + HEIGHT, getZ(), (random.nextDouble() - 0.5) * 0.15, 0.08, (random.nextDouble() - 0.5) * 0.15);
            return;
        }
        if (boss == null || boss.isRemoved() || tickCount > 260) {
            shatter();
            return;
        }
        if (lodged()) return;
        Vec3 go = getDeltaMovement().add(0, -PULL, 0);
        setDeltaMovement(go);
        setPos(position().add(go));
        if (go.y < 0 && getY() <= ground) {
            setPos(getX(), ground, getZ());
            setDeltaMovement(Vec3.ZERO);
            entityData.set(LODGED, true);
            boss.burst(boss.rock(), position().add(0, 0.2, 0), 20, 0.5, 0.2);
            playSound(SoundEvents.AMETHYST_CLUSTER_PLACE, 2F, 0.6F);
        }
    }

    void link(StarSeed other) {
        entityData.set(LINK, other.getId());
    }

    void state(int state) {
        entityData.set(STATE, state);
    }

    public int state() {
        return entityData.get(STATE);
    }

    public boolean lodged() {
        return entityData.get(LODGED);
    }

    /** The star at the other end of its line, if there is one and both still stand. */
    @Nullable
    public StarSeed other() {
        return state() != QUIET && lodged() && !isRemoved() && level().getEntity(entityData.get(LINK)) instanceof StarSeed s && s != this && s.lodged() && !s.isRemoved() ? s : null;
    }

    public Vec3 light() {
        return position().add(0, HEIGHT, 0);
    }

    /** Whether its burning line goes through someone. */
    boolean burns(LivingEntity e) {
        StarSeed o = state() == BURNING ? other() : null;
        if (o == null) return false;
        AABB box = e.getBoundingBox().inflate(0.2);
        return box.contains(light()) || box.clip(light(), o.light()).isPresent();
    }

    void shatter() {
        if (isRemoved()) return;
        if (boss != null) boss.glints(light(), 10, 0.45, 0.7);
        playSound(SoundEvents.AMETHYST_CLUSTER_BREAK, 2F, 1.1F);
        discard();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || !lodged() || source.getEntity() instanceof Cratersting) return false;
        shatter();
        return true;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(LINK, -1);
        entityData.define(STATE, QUIET);
        entityData.define(LODGED, false);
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
