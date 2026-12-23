package IGoByJake.forlornfossil.fossil;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.entity.GroundSpike;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;

/** One of the herd that lies in the walls: bone and dust, running straight ahead until it hits something that stands. */
public class HerdBeast extends Entity {
    private static final double SPEED = 0.62;
    @Nullable
    private LivingEntity owner;
    private Vec3 way = Vec3.ZERO;
    private int runs = 70;
    private final Set<Entity> hit = new HashSet<>();

    public HerdBeast(EntityType<? extends HerdBeast> type, Level level) {
        super(type, level);
        setMaxUpStep(1.1F);
    }

    /** Sends one off from here; runs = for how many ticks. */
    static void send(LivingEntity owner, Vec3 at, Vec3 way, int runs) {
        HerdBeast b = new HerdBeast(ForlornFossil.HERD_BEAST.get(), owner.level());
        b.owner = owner;
        b.way = way.multiply(1, 0, 1).normalize();
        b.runs = runs;
        b.moveTo(at.x, at.y, at.z, (float) Gait.yawOf(b.way), 0);
        owner.level().addFreshEntity(b);
    }

    /** It comes up out of the ground in its first ticks. */
    public float up(float partial) {
        return Mth.clamp((tickCount + partial) / 6F, 0, 1);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (tickCount % 2 == 0) level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, level().getBlockState(blockPosition().below())), getRandomX(0.8), getY() + 0.1, getRandomZ(0.8), 0, 0.15, 0);
            return;
        }
        if (owner == null || owner.isRemoved() || tickCount > runs) {
            shatter();
            return;
        }
        double y = onGround() ? -0.08 : getDeltaMovement().y - 0.08;
        setDeltaMovement(way.x * SPEED, y, way.z * SPEED);
        move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
        if (tickCount % 6 == 0) playSound(SoundEvents.SKELETON_HORSE_GALLOP_WATER, 0.9F, 0.6F);
        for (FacePiece p : level().getEntitiesOfClass(FacePiece.class, getBoundingBox().inflate(0.3), FacePiece::stands)) {
            p.struck();                                          // a shard of the face stops it dead
            shatter();
            return;
        }
        Vec3 push = way.scale(0.8).add(0, 0.5, 0);
        if (owner instanceof FossilBoss boss) {
            for (LivingEntity e : boss.challengers()) if (e.getBoundingBox().intersects(getBoundingBox()) && hit.add(e)) boss.strike(e, 7, push);
        } else if (owner instanceof Player player) for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox(), e -> GroundSpike.foe(player, e))) {
            if (hit.add(e) && e.hurt(damageSources().playerAttack(player), 9)) {
                e.setDeltaMovement(push);
                e.hurtMarked = true;
            }
        }
        if (horizontalCollision && tickCount > 8) shatter();
    }

    void shatter() {
        if (level() instanceof ServerLevel l) l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()), getX(), getY() + 0.8, getZ(), 40, 0.5, 0.5, 0.5, 0.15);
        playSound(SoundEvents.SKELETON_DEATH, 1.2F, 0.6F);
        discard();
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
