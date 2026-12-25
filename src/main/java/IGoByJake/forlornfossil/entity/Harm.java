package IGoByJake.forlornfossil.entity;

import IGoByJake.forlornfossil.boss.LairBoss;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

/** Whom the things a boss leaves about may hurt, and how. The same things in a player's hands hurt what a player may hurt. */
public final class Harm {
    private Harm() {
    }

    public static List<LivingEntity> foes(@Nullable LivingEntity owner, Level level, AABB in) {
        if (owner instanceof IGoByJake.forlornfossil.boss.PhasedBoss boss) return boss.isAlive() ? boss.challengers().stream().filter(e -> e.getBoundingBox().intersects(in)).toList() : List.of();
        if (owner instanceof Player p) return level.getEntitiesOfClass(LivingEntity.class, in, e -> GroundSpike.foe(p, e));
        return List.of();
    }

    public static boolean hurt(@Nullable LivingEntity owner, LivingEntity e, float damage, Vec3 push) {
        if (owner instanceof IGoByJake.forlornfossil.boss.PhasedBoss boss) return boss.strike(e, damage, push);
        if (!(owner instanceof Player p) || !e.hurt(p.damageSources().indirectMagic(p, p), damage)) return false;
        shove(e, push);
        return true;
    }

    /** Sets something going, whatever it was doing. */
    public static void shove(Entity e, Vec3 to) {
        e.setDeltaMovement(to);
        e.hurtMarked = true;
        e.hasImpulse = true;
    }

    public static void burst(Level level, ParticleOptions type, Vec3 at, int count, double spread, double speed) {
        if (level instanceof ServerLevel l) l.sendParticles(type, at.x, at.y, at.z, count, spread, spread, spread, speed);
    }
}
