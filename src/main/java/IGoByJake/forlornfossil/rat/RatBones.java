package IGoByJake.forlornfossil.cairnfang;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Where every piece of its model goes for a {@link Gait.Frame}. The names are those in tools/make_models.py. */
public final class Bones {
    /** How long a stone fang is. */
    public static final double LONG = 1.6;
    /** Draws one piece: its joint, the way it points, its back, how wide and how long, and how brightly it glows. */
    public interface Sink {
        void piece(String name, Vec3 at, Vec3 forward, Vec3 up, double wide, double along, double glow);
    }

    private Bones() {
    }

    /** @param fangs 1 = the left one is there, 2 = the right one */
    public static void place(Gait.Frame f, int fangs, double age, double glow, Sink out) {
        glow *= 0.85 + 0.15 * Math.sin(age * 0.16);
        out.piece("chest", f.chest, f.foreWay, f.foreUp, 1, 1, glow);
        out.piece("hips", f.hips, f.hindWay, f.hindUp, 1, 1, glow);
        // the back between them, along a curve through its middle
        Vec3 a = f.chest.add(f.foreWay.scale(-0.7)).add(f.foreUp.scale(-0.1)), b = f.hips.add(f.hindWay.scale(0.5)).add(f.hindUp.scale(-0.05)), m = f.back.scale(2).subtract(a.add(b).scale(0.5));
        for (int i = 0; i < 3; i++) {
            Vec3 p = curve(a, m, b, (i + 0.5) / 3), way = curve(a, m, b, i / 3.0).subtract(curve(a, m, b, (i + 1) / 3.0));
            double l = way.length();
            way = l < 1.0E-4 ? f.foreWay : way.scale(1 / l);
            out.piece("vertebra", p, way, square(way, f.foreUp.lerp(f.hindUp, (i + 0.5) / 3)), 1, Mth.clamp(l / 0.55, 0.7, 1.5), glow);
        }
        Vec3 throat = f.head.subtract(f.neck);
        double nl = Math.max(0.2, throat.length());
        throat = throat.scale(1 / nl);
        Vec3 nape = square(throat, f.foreUp.add(f.headUp));
        out.piece("neck", f.neck.subtract(throat.scale(0.1)), throat, nape, 1, (nl + 0.1) / 1.1, glow);
        out.piece("ruff", f.neck.add(throat.scale(0.1)), throat, nape, 1.15, 1.2, glow);
        out.piece("ruff", f.neck.add(throat.scale(nl * 0.5)), throat, nape, 0.9, 1, glow);
        Vec3 w = f.headWay, u = f.headUp, l = u.cross(w).normalize();
        out.piece("head", f.head, w, u, 1, 1, glow);
        double open = f.jaw * 0.95;
        out.piece("jaw", f.head.add(u.scale(-0.24)).add(w.scale(-0.05)), w.scale(Math.cos(open)).subtract(u.scale(Math.sin(open))), u.scale(Math.cos(open)).add(w.scale(Math.sin(open))), 1, 1, glow);
        for (int s = -1; s <= 1; s += 2) if ((fangs & (s > 0 ? 1 : 2)) != 0) {
            Vec3[] fang = fang(f, s);
            out.piece("sabre", fang[0], fang[1], l.scale(s).subtract(fang[1].scale(l.scale(s).dot(fang[1]))).normalize(), 1, 1, glow);
        }
        for (int i = 0; i < Gait.LEGS; i++) {
            boolean front = i < 2;
            Vec3 way = front ? f.foreWay : f.hindWay, flat = way.multiply(1, 0, 1).normalize();
            bone(front ? "humerus" : "thigh", f.top[i], f.bend[i], way, front ? Gait.ARM : Gait.THIGH, glow, out);
            bone(front ? "ulna" : "shin", f.bend[i], f.ankle[i], way, front ? Gait.FOREARM : Gait.SHIN, glow, out);
            if (!front) bone("hock", f.ankle[i], f.foot[i].add(0, 0.12, 0), way, 0.87, glow, out);
            // the paw hangs from the leg when it is lifted, and lies flat when it is down
            double lift = Mth.clamp((f.foot[i].y - Math.min(f.foot[i ^ 1].y, f.foot[(i + 2) % 4].y)) * 1.2, 0, 0.8);
            Vec3 toe = flat.scale(Math.cos(lift)).add(0, -Math.sin(lift), 0);
            out.piece("paw", f.foot[i], toe, square(toe, new Vec3(0, 1, 0)), 1, 1, glow);
        }
        Vec3 up = f.hindUp;
        for (int i = 0; i < Gait.TAIL; i++) {
            Vec3 d = f.tail[i + 1].subtract(f.tail[i]).normalize();
            up = square(d, up);
            out.piece(i == Gait.TAIL - 1 ? "tailtip" : "tailbone", f.tail[i], d, up, 1.15 - 0.09 * i, 1, glow);
        }
    }

    /** Root and direction of one stone fang (s = 1 left, -1 right). They swing forward as the jaw opens. */
    public static Vec3[] fang(Gait.Frame f, int s) {
        Vec3 w = f.headWay, u = f.headUp, l = u.cross(w).normalize();
        Vec3 root = f.head.add(w.scale(0.98)).add(l.scale(0.29 * s)).add(u.scale(0.02));
        double a = 1.62 - 0.85 * Mth.clamp(f.jaw, 0, 1), floor = Math.min(f.foot[0].y, f.foot[1].y) - 0.05 - Math.max(0, f.jaw - 0.2);
        Vec3 way = swung(w, u, l, a, s);
        while (a > 0.1 && root.y + way.y * LONG < floor) way = swung(w, u, l, a -= 0.12, s);          // rests on the ground, not in it
        return new Vec3[]{root, way};
    }

    private static Vec3 swung(Vec3 w, Vec3 u, Vec3 l, double a, int s) {
        return w.scale(Math.cos(a)).subtract(u.scale(Math.sin(a))).add(l.scale(0.14 * s)).normalize();
    }

    private static Vec3 curve(Vec3 a, Vec3 m, Vec3 b, double t) {
        return a.lerp(m, t).lerp(m.lerp(b, t), t);
    }

    private static Vec3 square(Vec3 way, Vec3 up) {
        Vec3 u = up.subtract(way.scale(up.dot(way)));
        return u.lengthSqr() < 1.0E-5 ? (Math.abs(way.y) < 0.9 ? square(way, new Vec3(0, 1, 0)) : square(way, new Vec3(0, 0, 1))) : u.normalize();
    }

    private static void bone(String name, Vec3 a, Vec3 b, Vec3 front, double full, double glow, Sink out) {
        Vec3 way = b.subtract(a);
        double l = way.length();
        if (l < 1.0E-4) return;
        way = way.scale(1 / l);
        out.piece(name, a, way, square(way, front), 1, l / full, glow);
    }
}
