package IGoByJake.forlornfossil.cratersting;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.entity.Mote;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import javax.annotation.Nullable;

/** A diamond off the Cratersting's back, lodged in the ground: one of the places it is going to leap to. A single hit breaks it. */
public class StarSeed extends Entity {
    /** Waiting; the one it is making for. */
    public static final int QUIET = 0, BURNING = 1;
    public static final double HEIGHT = 0.75, PULL = 0.05;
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
            else if (state() == BURNING) for (int i = 0; i < 3; i++) level().addParticle(new Mote(0x6CF0E2, 2.2F, 22), getX() + (random.nextDouble() - 0.5) * 0.8, getY() + random.nextDouble(), getZ() + (random.nextDouble() - 0.5) * 0.8, 0, 0.16, 0);
            else if (random.nextInt(8) == 0) level().addParticle(ForlornFossil.STAR_STREAK.get(), getRandomX(0.6), getY() + HEIGHT, getRandomZ(0.6), 0, 0.05, 0);
            return;
        }
        if (boss == null || boss.isRemoved() || tickCount > 400) {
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

    void state(int state) {
        entityData.set(STATE, state);
    }

    public int state() {
        return entityData.get(STATE);
    }

    public boolean lodged() {
        return entityData.get(LODGED);
    }

    public Vec3 light() {
        return position().add(0, HEIGHT, 0);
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
