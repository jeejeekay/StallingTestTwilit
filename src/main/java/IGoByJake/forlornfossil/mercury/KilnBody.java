package IGoByJake.forlornfossil.mercury;

import IGoByJake.forlornfossil.body.Crawler;
import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** How the Kilnback holds itself, and where its pieces go. The same on both sides. */
public final class KilnBody {
    public static final double HIGH = 2.15;
    /** Where the three vents of the shell are, from its middle: left, up, forward; and which way they blow. */
    public static final Vec3[] VENTS = {new Vec3(1.95, 0.5, 0.35), new Vec3(-1.95, 0.5, 0.35), new Vec3(0, 1.25, -1.85)};
    /** Ticks between gobs, and between bites. */
    public static final int GOB = 13, BITE = 14;

    private KilnBody() {
    }

    public static void pose(Crawler g, String move, int stage, double t, double n, boolean asleep, boolean bare, int side, double age) {
        Crawler.Cues c = g.cues;
        c.rest();
        double p = Mth.clamp(t / Math.max(1, n), 0, 1), in = stage == 0 ? Gait.ease(p) : stage == 1 ? 1 : 1 - Gait.ease(p);
        c.glance = 9 * Math.sin(age * 0.045);
        c.rise = 1.25 + 0.08 * Math.sin(age * 0.07);
        c.nod = -4 + 4 * Math.sin(age * 0.06);
        if (bare) {                                                 // nothing to carry: low, long and quick
            c.rise = 0.85;
            c.reach = 1.25;
            c.wave = 2.2;
        }
        if (asleep) {
            shut(c, 1);
            return;
        }
        switch (move) {
            case "wake" -> {
                if (stage == 0) {
                    shut(c, 1);
                    c.roll = 3 * Math.sin(t * 0.9) * p;
                } else {
                    double q = stage == 1 ? Gait.ease(t / 12) : 1;
                    shut(c, 1 - q);
                    c.rise = mix(c.rise, 1.9, stage == 1 ? q : in);
                    c.nod = 30 * (stage == 1 ? q : in);
                    c.jaw = 0.9 * (stage == 1 ? q : in);
                }
            }
            case "spit" -> {
                double q = stage == 1 ? Math.max(0, Math.sin(t % GOB / GOB * Math.PI * 2)) : 0;
                c.rise = mix(1.25, 1.8, in) - 0.5 * q;
                c.reach = mix(0.85, 0.35, in) + 0.9 * q;
                c.nod = 34 * in - 20 * q;
                c.jaw = 0.2 + 0.8 * q;
                c.snap = 1.8;
            }
            case "slam" -> {
                c.lift = stage == 0 ? 1.7 * in : stage == 1 ? Math.max(0, 1.7 - t * 0.6) : 0;
                c.pitch = stage == 0 ? 20 * in : stage == 1 ? -8 : -8 * in;
                c.rise = stage == 0 ? 1.7 : mix(1.25, 0.3, in);
                c.reach = 0.6;
                c.eyes = 1 - 0.6 * in;
                c.snap = stage == 1 ? 2.4 : 1.1;
            }
            case "spin" -> {
                shut(c, stage == 2 ? in : Math.min(1, stage == 0 ? in * 1.4 : 1));
                c.spin = side * (stage == 0 ? 30 * in * in : stage == 1 ? 42 : 0);
                c.lift = stage == 1 ? -0.5 : -0.5 * in;
                c.roll = stage == 1 ? 7 * Math.sin(age * 0.6) : 0;
            }
            case "steam" -> {
                c.lift = 0.25 * in;
                c.rise = mix(1.25, 0.5, in);
                c.eyes = 1 - 0.7 * in;
                c.roll = stage == 1 ? 2.4 * Math.sin(age * 1.9) : 0;
            }
            case "bite" -> {
                double q = stage == 1 ? Math.sin(Math.min(1, t % BITE / 8) * Math.PI) : 0;
                c.rise = mix(1.25, 1.5, in) - 1.1 * q;
                c.reach = mix(0.85, 0.3, in) + 2.1 * q;
                c.nod = 6 * in - 16 * q;
                c.jaw = 0.3 + (q > 0.2 ? 0.8 : 0.5) * in;
                c.snap = 2.3;
            }
            case "bellows" -> {                                     // in, and out
                double q = stage == 0 ? in : stage == 1 ? 1 : in;
                c.rise = mix(1.25, 1.05, q);
                c.reach = stage == 0 ? 0.85 - 0.4 * q : 1.3;
                c.nod = 0;
                c.jaw = 1.1 * q;
                c.lift = stage == 0 ? 0.35 * Math.sin(t * 0.5) * q : 0;
                c.pitch = stage == 1 ? -5 : 6 * q;
                c.snap = 1.5;
            }
            case "slough" -> {
                c.rise = 0.5;
                c.reach = 1.5;
                c.nod = -8;
                c.jaw = 0.7 * in;
                c.wave = 3.4;
                c.snap = 1.5;
            }
            case "heart" -> {
                c.rise = mix(0.85, 2, in);
                c.reach = 0.3;
                c.nod = 40 * in;
                c.jaw = in;
                c.tilt = 7 * Math.sin(age * 0.8) * in;
            }
            case "quenched" -> {
                double q = Math.sin(age * 0.15) * in;
                c.rise = mix(1.25, -0.15, in);
                c.reach = mix(0.85, 1.5, in);
                c.nod = -8 * in;
                c.glance = 20 * q;
                c.roll = side * 11 * in;
                c.eyes = 1 - 0.65 * in;
                c.jaw = 0.4 * in;
                c.lift = -0.35 * in;
            }
            case "crack" -> {
                shut(c, stage == 0 ? in : 1 - Gait.ease(t / 10));
                c.roll = stage == 0 ? 9 * Math.sin(t * 1.3) * p : 0;
                c.lift = stage == 0 ? 0.5 * Math.abs(Math.sin(t * 0.7)) * p : 0;
            }
            case "death" -> {
                double d = stage == 0 ? 0.5 * in : 1;
                c.rise = mix(1.25, -0.25, d);
                c.reach = mix(0.85, 1.7, d);
                c.nod = -10 * d;
                c.eyes = 1 - 0.9 * d;
                c.tilt = side * 50 * d;
                c.wave = 1 - d;
                c.jaw = 0.3;
            }
            default -> {
            }
        }
    }

    private static void shut(Crawler.Cues c, double k) {
        c.in = k;
        c.lift = -0.75 * k;
        c.eyes = 1 - k;
        c.rise *= 1 - 0.8 * k;
    }

    private static double mix(double a, double b, double t) {
        return a + (b - a) * t;
    }

    /** One of its vents, in the world. */
    public static Vec3 vent(Crawler.Frame f, int i) {
        return onShell(f, VENTS[i]);
    }

    public static Vec3 onShell(Crawler.Frame f, Vec3 p) {
        return f.shell.add(f.shellUp.cross(f.shellWay).normalize().scale(p.x)).add(f.shellUp.scale(p.y)).add(f.shellWay.scale(p.z));
    }

    /**
     * @param lit which vents burn, a bit for each; bare without its shell; heat how hard it is working, 0 to 1
     */
    public static void place(Crawler.Frame f, double age, double glow, int lit, boolean bare, double heat, Pieces.Sink out) {
        double show = 1 - f.in;
        for (int i = 0; i < Crawler.NODES - 1; i++) {
            Vec3 a = f.foot[i], b = f.foot[i + 1], way = a.subtract(b);
            double l = way.length();
            if (l < 0.05) continue;
            way = way.scale(1 / l);
            double wide = new double[]{0.86, 1.04, 1.12, 1.12, 1.02, 0.84, 0.6}[i] * (1 + 0.03 * Math.sin(age * 0.2 - i));
            out.piece(i == 6 ? "foot_tip" : "foot", b.lerp(a, 0.5), way, f.up[i], wide, l / 0.92 * 1.1, glow);
            if (bare && i > 0 && i < 6) out.piece("scar", b.lerp(a, 0.5).add(f.up[i].scale(0.42 * wide)), way, f.up[i], wide * (1 + 0.1 * Math.sin(age * 0.3 + i)), l / 0.92, glow);
        }
        if (show > 0.08) {
            Vec3 bow = f.neck.add(0, (f.head.y - f.neck.y) * 0.75, 0);
            for (int i = 0; i < 4; i++) {
                Vec3 a = Pieces.curve(f.neck.add(0, -0.1, 0), bow, f.head, i / 4.0), b = Pieces.curve(f.neck.add(0, -0.1, 0), bow, f.head, (i + 1) / 4.0), way = b.subtract(a);
                double l = Math.max(0.05, way.length());
                way = way.scale(1 / l);
                out.piece("nape", a, way, Pieces.square(way, new Vec3(0, 1, 0).subtract(f.headWay.scale(0.8))), (1.05 - 0.07 * i) * Math.min(1, show * 1.6), l / 0.5 * 1.15, glow);
            }
            Vec3 w = f.headWay, u = f.headUp, l = u.cross(w).normalize();
            double big = Math.min(1, show * 1.5);
            out.piece("head", f.head, w, u, big, big, glow);
            double open = f.jaw * 0.6;
            out.piece("jaw", f.head.add(u.scale(-0.2 * big)), w.scale(Math.cos(open)).subtract(u.scale(Math.sin(open))), u.scale(Math.cos(open)).add(w.scale(Math.sin(open))), big, big, glow);
            for (int i = 0; i < 2; i++) {
                Vec3 root = f.head.add(u.scale(0.25)).add(l.scale(i == 0 ? 0.24 : -0.24)).add(w.scale(0.1)), way = f.eye[i].subtract(root);
                double far = way.length();
                if (far > 0.12) out.piece("stalk", root, way.scale(1 / far), Pieces.square(way.scale(1 / far), w), 1, far, glow);
                out.piece("eye", f.eye[i], w, u, big, big, glow);
                Vec3 feel = w.scale(0.9).add(l.scale(i == 0 ? 0.5 : -0.5)).add(u.scale(-0.3 + 0.15 * Math.sin(age * 0.17 + i * 2))).normalize();
                out.piece("feeler", f.head.add(w.scale(0.5)).add(l.scale(i == 0 ? 0.25 : -0.25)).add(u.scale(-0.1)), feel, Pieces.square(feel, u), big, big, glow);
            }
        }
        if (bare) {
            double beat = 1 + 0.12 * Math.max(0, Math.sin(age * (0.2 + 0.25 * heat))) + 0.2 * heat;
            out.piece("heart", f.foot[3].lerp(f.foot[4], 0.35).add(f.up[3].scale(0.85)), f.shellWay, f.shellUp, beat, beat, 1);
            return;
        }
        Vec3 w = f.shellWay, u = f.shellUp;
        out.piece("shell", f.shell, w, u, 1, 1, glow);
        out.piece("spire", f.shell, w, u, 1, 1, glow);
        for (int i = 0; i < 3; i++) {
            boolean on = (lit >> i & 1) != 0;
            Vec3 at = onShell(f, VENTS[i]), way = i == 2 ? w.scale(-0.82).add(u.scale(0.57)).normalize() : u.cross(w).normalize().scale(i == 0 ? 0.93 : -0.93).add(u.scale(0.25)).add(w.scale(0.25)).normalize();
            double puff = on ? 1 + 0.05 * Math.sin(age * 0.3 + i * 2) + 0.16 * heat : 1;
            out.piece(on ? "vent_hot" : "vent_cold", at, way, Pieces.square(way, u), puff, puff, on ? 1 : 0.2);
        }
    }
}
