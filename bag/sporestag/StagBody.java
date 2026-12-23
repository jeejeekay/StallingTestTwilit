package IGoByJake.forlornfossil.venus;

import IGoByJake.forlornfossil.body.Beast;
import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** How the Sporestag holds itself, and where its pieces go. The same on both sides. */
public final class StagBody {
    public static final Beast PIECES = new Beast(Gait.Build.STAG, 3, 0.5, 3, 0.62, 0.16, 0.95, 0.26, 0.1, 0.45);
    /** Ticks into a sweep at which each cut lands. */
    public static final int CUT_ONE = 5, CUT_TWO = 17;

    private StagBody() {
    }

    public static void pose(Gait g, String move, int stage, double t, double n, boolean asleep, int side, double age) {
        Gait.Cues c = g.cues;
        c.rest();
        double p = Mth.clamp(t / Math.max(1, n), 0, 1), in = stage == 0 ? Gait.ease(p) : stage == 1 ? 1 : 1 - Gait.ease(p);
        // standing: neck high, ears going, weight from foot to foot
        c.head = new Vec3(Math.sin(age * 0.05) * 0.1, 1.45 + 0.04 * Math.sin(age * 0.1), 1.05);
        c.nod = -14 + 3 * Math.sin(age * 0.07);
        if (asleep) {
            bed(c, 1, age);
            return;
        }
        switch (move) {
            case "wake" -> {
                if (stage == 0) bed(c, 1 - Gait.ease(p), age);
                else bellow(c, stage == 1 ? 1 : 1 - Gait.ease(p), age);
            }
            case "spores", "young" -> {
                bellow(c, in * 0.6, age);
                if (stage == 1) {                                   // shakes the whole crown
                    c.head = c.head.add(Math.sin(t * 0.9) * 0.45, 0, 0);
                    c.tilt = Math.sin(t * 0.9 + 0.6) * 26;
                    c.snap = 1.6;
                }
            }
            case "ripen" -> bellow(c, in, age);
            case "sweep" -> {
                double a = stage == 0 ? Gait.ease(t / 13) : stage == 1 ? cut(t) : in * -1;
                c.head = new Vec3(side * 0.9 * a, mix(1.45, 0.05, in), mix(1.05, 1.5, in));
                c.glance = -side * 62 * a;
                c.tilt = side * 38 * a;
                c.nod = -14 - 24 * in;
                c.fore = 1 - 0.2 * in;
                c.snap = stage == 1 ? 1.9 : 1.1;
            }
            case "toss" -> {
                double up = stage == 1 ? Gait.ease(t / 5) : stage == 2 ? 1 : 0;
                c.head = new Vec3(0, stage == 0 ? mix(1.45, -0.95, in) : mix(-0.95, 1.7, up) * (stage == 2 ? 1 : 1), stage == 0 ? mix(1.05, 1.55, in) : mix(1.55, 0.7, up));
                c.nod = stage == 0 ? -14 - 40 * in : mix(-54, 34, up) * (stage == 2 ? in : 1);
                c.fore = stage == 0 ? 1 - 0.28 * in : 1 + 0.12 * up * in;
                c.rear = stage == 1 ? 0.25 * up : 0;
                c.snap = stage == 1 ? 2 : 1.1;
            }
            case "charge", "herd" -> {
                double low = move.equals("herd") && stage == 1 ? 0.45 : 1;
                c.head = new Vec3(0, mix(1.45, 0.15, in * low), mix(1.05, 1.6, in * low));
                c.nod = -14 - 34 * in * low;
                c.fore = 1 - 0.1 * in;
                if (stage == 0) {
                    c.paw[(int) (t / 9) % 2] = Math.max(0, Math.sin(t / 9 * Math.PI)) * 0.45;
                    c.hind = 1 - 0.08 * in;
                }
            }
            case "snagged" -> {
                double tug = Math.sin(t * 0.55) * (stage == 1 ? 1 : 0);
                c.head = new Vec3(tug * 0.22, -0.25 * in + 1.45 * (1 - in), 1.5);
                c.nod = -46 * in;
                c.tilt = tug * 16;
                c.hind = 1 - 0.12 * in + 0.06 * tug;
                c.fore = 1 - 0.18 * in;
            }
            case "stomp" -> {
                c.rear = stage == 0 ? in : stage == 1 ? Math.max(0, 1 - t / 4) : 0;
                c.head = new Vec3(0, stage == 0 ? 1.5 : mix(0.5, 1.45, 1 - in), 1.1);
                c.nod = stage == 0 ? 12 * in : -30 * in;
                c.jaw = 0.6 * in;
                c.fore = stage == 1 ? 0.8 : 1;
                c.snap = stage == 1 ? 1.8 : 1.1;
            }
            case "kick" -> {
                c.kick = stage == 0 ? 0 : stage == 1 ? Math.max(0, Math.sin(Math.min(1, t / 9) * Math.PI)) : 0;
                c.fore = 1 - 0.22 * in;
                c.hind = stage == 0 ? 1 - 0.15 * in : 1.12;
                c.head = new Vec3(0, mix(1.45, 0.5, in), 1.3);
                c.glance = side * 55 * in;
                c.snap = 1.7;
            }
            case "leap" -> {
                if (stage == 0) {
                    c.fore = c.hind = 1 - 0.34 * in;
                    c.head = new Vec3(0, mix(1.45, 0.8, in), 1.3);
                } else if (stage == 1) {
                    c.air = true;
                    c.stretch = Math.cos(p * Math.PI);
                    c.head = new Vec3(0, 1.1 - 0.4 * p, 1.4);
                    c.nod = 6 - 30 * p;
                    c.snap = 1.5;
                } else c.fore = c.hind = 1 - 0.3 * in;
            }
            case "graze" -> {
                c.head = new Vec3(0, mix(1.45, -1.75, in), mix(1.05, 1.05, in));
                c.nod = -14 - 46 * in;
                c.fore = 1 - 0.16 * in;
                c.jaw = stage == 1 ? 0.25 + 0.25 * Math.sin(age * 0.8) : 0.08;
            }
            case "daze" -> {
                double s = Math.sin(age * 0.13) * in;
                c.fore = 1 - 0.62 * in;
                c.hind = 1 - 0.42 * in;
                c.roll = side * 14 * in;
                c.head = new Vec3(0.35 * s, mix(1.45, -0.7, in), 1.4);
                c.nod = -14 - 16 * in;
                c.tilt = 24 * s;
                c.jaw = 0.5 * in;
            }
            case "death" -> {
                double d = stage == 0 ? 0.55 * in : 1;
                c.fore = 1 - 0.74 * d;
                c.hind = 1 - 0.7 * d;
                c.roll = side * 34 * d;
                c.head = new Vec3(0.5 * d, mix(1.45, -1.4, d), 1.35);
                c.nod = -14 - 20 * d;
                c.tilt = side * 40 * d;
                c.jaw = 0.4;
            }
            default -> {
            }
        }
    }

    /** From one side to the other, and back. */
    private static double cut(double t) {
        if (t < CUT_ONE + 4) return 1 - 2 * Gait.ease((t - 1) / 7);
        return -1 + 2 * Gait.ease((t - CUT_TWO + 4) / 7);
    }

    private static double mix(double a, double b, double t) {
        return a + (b - a) * t;
    }

    /** Lying with its legs under it, chin on the moss. */
    private static void bed(Gait.Cues c, double k, double age) {
        c.fore = 1 - 0.76 * k;
        c.hind = 1 - 0.74 * k;
        c.curl = k;
        c.head = new Vec3(0.75 * k, mix(1.45, -0.1 + 0.03 * Math.sin(age * 0.06), k), mix(1.05, 1.3, k));
        c.nod = -14 + 8 * k;
        c.glance = -34 * k;
        c.jaw = 0;
    }

    private static void bellow(Gait.Cues c, double k, double age) {
        c.head = new Vec3(0, 1.45 + 0.3 * k, 1.05 - 0.2 * k);
        c.nod = -14 + 52 * k;
        c.jaw = 0.08 + 0.85 * k;
        c.fore = 1 + 0.06 * k;
        c.tilt = Math.sin(age * 0.8) * 4 * k;
    }

    /** The middle of the crown: the great cap between the antlers. */
    public static Vec3 crown(Gait.Frame f) {
        return Beast.onHead(f, 0, 1.95, -0.55);
    }

    /** @param caps how many of the crown's caps it still has, 3 to 0; ripe how brightly they glow */
    public static void place(Gait.Frame f, double age, double glow, int caps, double ripe, Pieces.Sink out) {
        PIECES.place(f, age, glow, out);
        Vec3 w = f.headWay, u = f.headUp, l = u.cross(w).normalize();
        double flick = Math.max(0, Math.sin(age * 0.23)) * Math.max(0, Math.sin(age * 0.041)) * 0.5;
        for (int s = -1; s <= 1; s += 2) {
            String n = s > 0 ? "_l" : "_r";
            out.piece("antler" + n, Beast.onHead(f, 0.17 * s, 0.3, -0.15), w, u, 1, 1, glow);
            Vec3 ear = l.scale(s).add(w.scale(-0.35)).add(u.scale(0.25 - flick)).normalize();
            out.piece("ear", Beast.onHead(f, 0.26 * s, 0.18, -0.2), ear, Pieces.square(ear, u), 1, 1, glow);
        }
        double swell = 1 + 0.03 * Math.sin(age * 0.14) + 0.1 * ripe;
        out.piece("crown", crown(f).subtract(u.scale(0.45)), u, w.scale(-1), swell, swell, glow + ripe);
        // the lesser caps go one by one
        for (int i = 0; i < caps; i++) {
            double side = i == 0 ? 1.25 : i == 1 ? -1.25 : 0, up = i == 2 ? 2.75 : 2.1, back = i == 2 ? -1.0 : -0.5;
            out.piece("crowncap", Beast.onHead(f, side, up, back), u.add(l.scale(side * 0.22)).normalize(), w.scale(-1), swell * (i == 2 ? 0.75 : 1), swell, glow + ripe);
        }
        // moss hanging off it, swinging late
        double sway = 0.18 * Math.sin(age * 0.09);
        Vec3 down = new Vec3(0, -1, 0).add(f.foreWay.scale(-0.12 + sway * 0.3)).normalize();
        for (int i = 0; i < 4; i++) {
            Vec3 at = f.neck.lerp(f.head, 0.15 + i * 0.22).subtract(f.foreUp.scale(0.28));
            out.piece("beard", at, down, Pieces.square(down, f.foreWay), 1, 1 - 0.12 * i, glow);
        }
    }
}
