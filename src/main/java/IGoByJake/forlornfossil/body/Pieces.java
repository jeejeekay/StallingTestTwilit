package IGoByJake.forlornfossil.body;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** For bodies drawn as loose pieces: each is built round its own joint, with -z along the bone and -y its back. */
public final class Pieces {
    /** Draws one piece: its joint, the way it points, its back, how wide and how long, and how brightly it glows. A name may end in a semicolon and a colour (a plain number) to dye it. */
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

    /**
     * The floor round here, block by block, each lifted by what is said for its distance from the middle and tipped along the slope.
     * They are always the same blocks in the same places: nothing turns, nothing slides, only the ground goes up and down.
     */
    public static void lifts(Vec3 at, double from, double to, java.util.function.DoubleUnaryOperator high, Sink out) {
        int far = Mth.ceil(to), cx = Mth.floor(at.x), cz = Mth.floor(at.z);
        for (int x = -far; x <= far; x++) for (int z = -far; z <= far; z++) {
            double px = cx + x + 0.5, pz = cz + z + 0.5, dx = px - at.x, dz = pz - at.z, d = Math.sqrt(dx * dx + dz * dz);
            if (d < from || d > to) continue;
            int h = (cx + x) * 73428767 ^ (cz + z) * 42317861;
            double up = high.applyAsDouble(d) * (0.8 + (h >>> 13 & 7) / 17.5);
            if (up < 0.03) continue;
            double slope = Mth.clamp((high.applyAsDouble(d + 0.4) - high.applyAsDouble(d - 0.4)) / 0.8, -0.7, 0.7), ox = d < 0.05 ? 0 : dx / d, oz = d < 0.05 ? 0 : dz / d;
            Vec3 top = new Vec3(-ox * slope * 0.7, 1, -oz * slope * 0.7).normalize();
            out.piece("#", new Vec3(px, at.y - 0.5 + up, pz), square(top, new Vec3(0, 0, 1)), top, 0.999, 0.999, 0);
        }
    }
}
