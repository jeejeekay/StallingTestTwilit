package IGoByJake.forlornfossil.entity;

import IGoByJake.forlornfossil.ForlornFossil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A thrown gear that rattles where it lands. Anything that hunts by sound goes for it. */
public class ClatterGear extends ThrowableItemProjectile {
    private static final int RINGS_FOR = 80;
    private int ringing = -1;

    public ClatterGear(EntityType<? extends ClatterGear> type, Level level) {
        super(type, level);
    }

    public ClatterGear(LivingEntity thrower, Level level) {
        super(ForlornFossil.CLATTER_GEAR_ENTITY.get(), thrower, level);
    }

    public boolean ringing() {
        return ringing >= 0;
    }

    @Override
    protected Item getDefaultItem() {
        return ForlornFossil.CLATTER_GEAR.get();
    }

    @Override
    public void tick() {
        if (ringing < 0) {
            super.tick();
            return;
        }
        baseTick();
        if (ringing % 7 == 0) {
            playSound(SoundEvents.CHAIN_HIT, 2F, 1.2F + random.nextFloat() * 0.5F);
            if (level() instanceof ServerLevel l) l.sendParticles(ParticleTypes.NOTE, getX(), getY() + 0.5, getZ(), 1, 0.2, 0.1, 0.2, 1);
        }
        if (++ringing > RINGS_FOR) discard();
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (level().isClientSide || ringing >= 0) return;
        ringing = 0;
        setNoGravity(true);
        setDeltaMovement(Vec3.ZERO);
        hasImpulse = true;
    }
}
