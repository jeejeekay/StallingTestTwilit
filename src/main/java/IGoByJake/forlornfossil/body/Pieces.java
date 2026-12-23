package IGoByJake.forlornfossil.body;

import net.minecraft.world.phys.Vec3;

/** For bodies drawn as loose pieces: each is built round its own joint, with -z along the bone and -y its back. */
public final class Pieces {
    /** Draws one piece: its joint, the way it points, its back, how wide and how long, and how brightly it glows. */
    public interface Sink {
        void piece(String name, Vec3 at, Vec3 forward, Vec3 up, double wide, double along, double glow);
    }

    private Pieces() {
    }

    public static Vec3 curve(Vec3 a, Vec3 m, Vec3 b, double t) {
        return a.lerp(m, t).lerp(m.lerp(b, t), t);
    }

    /** The nearest thing to this "up" that is square to the way it points. */
    public static Vec3 square(Vec3 way, Vec3 up) {
        Vec3 u = up.subtract(way.scale(up.dot(way)));
        return u.lengthSqr() < 1.0E-5 ? (Math.abs(way.y) < 0.9 ? square(way, new Vec3(0, 1, 0)) : square(way, new Vec3(0, 0, 1))) : u.normalize();
    }

    /** A bone from one joint to the next; full = how long the piece is as built. */
    public static void bone(String name, Vec3 a, Vec3 b, Vec3 front, double full, double wide, double glow, Sink out) {
        Vec3 way = b.subtract(a);
        double l = way.length();
        if (l < 1.0E-4) return;
        way = way.scale(1 / l);
        out.piece(name, a, way, square(way, front), wide, l / full, glow);
    }
}
