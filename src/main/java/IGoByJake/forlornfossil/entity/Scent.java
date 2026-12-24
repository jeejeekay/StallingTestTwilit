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

    /** How long it lies where somebody trod, and how long it takes from there to a nose. */
    public static final int LIES = 26, FLOWS = 24;

    /** One footprint of it, so many ticks old: first it lies there and glows, then it lifts off the ground and runs to the nose. Call every tick until it is LIES + FLOWS old. */
    public static void drifts(net.minecraft.server.level.ServerLevel l, Vec3 foot, int age, Vec3 nose, int colour) {
        if (age < LIES) {
            if (age % 5 == 0) l.sendParticles(new Mote(colour, 2.4F, 9), foot.x, foot.y + 0.08, foot.z, 2, 0.16, 0.01, 0.16, 0);
            if (age % 9 == 4) l.sendParticles(new Mote(colour, 1.3F, 14), foot.x, foot.y + 0.1, foot.z, 0, 0, 1, 0, 0.02);
            return;
        }
        Vec3 d = nose.subtract(foot), side = new Vec3(-d.z, 0, d.x).normalize();
        double p = (age - LIES) / (double) FLOWS, q = p + 1.0 / FLOWS;
        int way = Math.floorMod((int) (foot.x * 7 + foot.z * 13), 3);
        Vec3 at = along(foot, nose, side, p, way), v = along(foot, nose, side, q, way).subtract(at);
        l.sendParticles(new Mote(colour, (float) (2.5 - p), 7), at.x, at.y, at.z, 0, v.x, v.y, v.z, 1);
        l.sendParticles(new Mote(colour, (float) (1.7 - 0.6 * p), 5), at.x + v.x * 0.5, at.y + v.y * 0.5, at.z + v.z * 0.5, 0, v.x, v.y, v.z, 1);
    }

    /** Low over the ground nearly all the way, and up at the end. */
    private static Vec3 along(Vec3 a, Vec3 b, Vec3 side, double p, int way) {
        double e = p * p * (3 - 2 * p), up = Math.pow(p, 3);
        Vec3 flat = a.lerp(new Vec3(b.x, a.y, b.z), e).add(side.scale(Math.sin(p * 7 + way * 2.1) * Math.sin(Math.PI * p) * 0.5));
        return new Vec3(flat.x, Mth.lerp(up, a.y + 0.12 + 0.2 * Math.sin(Math.PI * p), b.y), flat.z);
    }
}
