package IGoByJake.forlornfossil.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** What someone smells of, for a nose that sees it: a colour of their own, always the same one, made from their name. */
public final class Scent {
    private Scent() {
    }

    public static int of(Entity e) {
        int h = e.getName().getString().hashCode();
        h ^= h >>> 15;
        h *= 0x2C1B3C6D;
        h ^= h >>> 12;
        h *= 0x297A2D39;
        h ^= h >>> 15;
        float hue = (h & 0xFFFF) / 65536F;
        return Mth.hsvToRgb(hue, 0.62F + 0.2F * (h >>> 16 & 0xFF) / 255F, 1);
    }

    /** A little of it, on its way from someone to a nose. The whole way is an arc that comes up off them and runs in to it; call every tick. */
    public static void drifts(Entity from, Vec3 nose, int tick, int strength) {
        Vec3 a = from.getBoundingBox().getCenter(), d = nose.subtract(a), side = new Vec3(-d.z, 0, d.x).normalize();
        double far = d.length();
        int colour = of(from), ways = 3;
        for (int i = 0; i < strength; i++) {
            double p = ((tick * 0.045 + i / (double) strength) % 1 + from.level().random.nextDouble() * 0.05) % 1, q = p + 0.03;
            Vec3 at = along(a, nose, side, far, p, i % ways, tick), next = along(a, nose, side, far, q, i % ways, tick), v = next.subtract(at).scale(0.8);
            if (from.level() instanceof net.minecraft.server.level.ServerLevel l) l.sendParticles(new Mote(colour, (float) (2.6 - 1.2 * p), 9), at.x, at.y, at.z, 0, v.x, v.y, v.z, 1);
        }
    }

    private static Vec3 along(Vec3 a, Vec3 b, Vec3 side, double far, double p, int way, int tick) {
        double arc = Math.sin(Math.PI * p), wave = Math.sin(p * 9 + way * 2.1 + tick * 0.05) * arc * 0.55;
        return a.lerp(b, p * p * (3 - 2 * p)).add(side.scale(wave)).add(0, arc * (0.5 + far * 0.09) + 0.3 * Math.cos(p * 7 + way * 2.1) * arc, 0);
    }
}
