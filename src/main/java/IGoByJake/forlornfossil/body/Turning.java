package IGoByJake.forlornfossil.body;

import net.minecraft.world.phys.Vec3;

/** Directions: halfway between two of them, and which way is up for something that points somewhere. */
public final class Turning {
    private Turning() {
    }

    public static Vec3 mid(Vec3 a, Vec3 b, double t) {
        Vec3 v = a.lerp(b, t);
        return v.lengthSqr() < 1.0E-6 ? b : v.normalize();
    }

    static void mid(Vec3[] to, Vec3[] a, Vec3[] b, double t) {
        for (int i = 0; i < to.length; i++) to[i] = a[i] == null || b[i] == null ? b[i] : a[i].lerp(b[i], t);
    }

    /** Upright for something pointing this way, tipped over to its right by so much. */
    public static Vec3 tilted(Vec3 way, double r) {
        Vec3 l = new Vec3(0, 1, 0).cross(way);
        l = l.lengthSqr() < 1.0E-5 ? new Vec3(1, 0, 0) : l.normalize();
        Vec3 u = way.cross(l);
        return u.scale(Math.cos(r)).subtract(l.scale(Math.sin(r))).normalize();
    }

    /** Turned about an axis. */
    public static Vec3 about(Vec3 v, Vec3 axis, double a) {
        return v.scale(Math.cos(a)).add(axis.cross(v).scale(Math.sin(a))).add(axis.scale(axis.dot(v) * (1 - Math.cos(a))));
    }
}
