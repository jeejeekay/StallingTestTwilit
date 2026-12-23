package IGoByJake.forlornfossil.fossil;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.body.Gait;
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
 * A great shard of its broken face. It flies, stands in the ground and is good cover: solid, and it stops the herd. The
 * beast knows it too, and will come and throw it at you.
 */
public class FacePiece extends Entity {
    public static final int KINDS = 5, FLYING = 0, STANDING = 1, THROWN = 2;
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(FacePiece.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(FacePiece.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CRACKS = SynchedEntityData.defineId(FacePiece.class, EntityDataSerializers.INT);
    private static final int TOUGH = 4;
    @Nullable
    private FossilBoss boss;
    private int since;
    /** For drawing: how far it has turned over. */
    public float spin, spinO;

    public FacePiece(EntityType<? extends FacePiece> type, Level level) {
        super(type, level);
    }

    static void fly(FossilBoss boss, int kind, Vec3 from, Vec3 to) {
        FacePiece p = new FacePiece(ForlornFossil.FACE_PIECE.get(), boss.level());
        p.boss = boss;
        p.entityData.set(KIND, kind);
        p.setPos(from);
        p.setYRot((float) Gait.yawOf(boss.middle().subtract(to)));     // what was the front faces the middle
        p.launch(to, 0.62);
        boss.level().addFreshEntity(p);
    }

    private void launch(Vec3 to, double speed) {
        Vec3 d = to.subtract(position());
        double ticks = Math.max(7, d.horizontalDistance() / speed);
        setDeltaMovement(d.x / ticks, d.y / ticks + 0.03 * ticks, d.z / ticks);
        setOnGround(false);
        since = 0;
    }

    /** Torn out of the ground and thrown at this place. */
    void hurl(Vec3 at) {
        setPos(position().add(0, 1.6, 0));
        entityData.set(STATE, THROWN);
        launch(at, 1.0);
    }

    public int kind() {
        return entityData.get(KIND);
    }

    public int state() {
        return entityData.get(STATE);
    }

    public int cracks() {
        return entityData.get(CRACKS);
    }

    public boolean stands() {
        return isAlive() && state() == STANDING;
    }

    boolean isOf(FossilBoss b) {
        return boss == b;
    }

    @Override
    public void tick() {
        super.tick();
        since++;
        spinO = spin;
        if (state() != STANDING) spin += state() == THROWN ? 0.6F : 0.35F;
        if (level().isClientSide) return;
        if (boss == null || boss.isRemoved() || boss.asleep()) {
            discard();
            return;
        }
        if (state() == STANDING) {
            move(MoverType.SELF, new Vec3(0, -0.3, 0));
            return;
        }
        setDeltaMovement(getDeltaMovement().add(0, -0.06, 0));
        move(MoverType.SELF, getDeltaMovement());
        for (LivingEntity e : boss.challengers()) if (e.getBoundingBox().intersects(getBoundingBox().inflate(0.3))) boss.strike(e, state() == THROWN ? 11 : 5, getDeltaMovement().multiply(0.8, 0, 0.8).add(0, 0.4, 0));
        if (!onGround() && !horizontalCollision && since < 70) return;
        if (state() == THROWN) crumble();
        else {
            entityData.set(STATE, STANDING);
            setDeltaMovement(Vec3.ZERO);
            playSound(SoundEvents.ANVIL_LAND, 1.6F, 0.5F);
            chips(30);
        }
    }

    void struck() {
        entityData.set(CRACKS, cracks() + 1);
        chips(16);
        playSound(SoundEvents.BONE_BLOCK_BREAK, 2F, 0.6F);
        if (cracks() >= TOUGH) crumble();
    }

    void crumble() {
        chips(80);
        playSound(SoundEvents.DEEPSLATE_BREAK, 2.5F, 0.6F);
        discard();
    }

    private void chips(int n) {
        if (level() instanceof ServerLevel l) l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()), getX(), getY() + 1, getZ(), n, 0.5, 0.7, 0.5, 0.12);
    }

    /** You can knock it to pieces yourself, if you would rather it had nothing to throw. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isRemoved() || !stands() || source.getEntity() instanceof FossilBoss || amount < 4) return false;
        struck();
        return true;
    }

    @Override
    public boolean canBeCollidedWith() {
        return stands();
    }

    @Override
    public boolean isPickable() {
        return !isRemoved() && stands();
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(KIND, 0);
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
