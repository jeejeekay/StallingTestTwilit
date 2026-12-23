package IGoByJake.forlornfossil.mercury;

import IGoByJake.forlornfossil.body.Beast;
import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** How the two rams hold themselves, and where their pieces go. The same on both sides. */
public final class RamBody {
    public static final double SIZE = 1.18;
    public static final Gait.Build BUILD = Gait.Build.RAM.scaled(SIZE);
    public static final Beast PIECES = new Beast(Gait.Build.RAM, 2, 0.62, 2, 0.5, 0.06, 0.6, 0.24, 0.1, 0.3);

    private RamBody() {
    }

    private static Vec3 h(double x, double y, double z) {
        return new Vec3(x, y, z).scale(SIZE);
    }

    public static void pose(Gait g, String move, int stage, double t, double n, boolean asleep, int side, double age) {
        Gait.Cues c = g.cues;
        c.rest();
        double p = Mth.clamp(t / Math.max(1, n), 0, 1), in = stage == 0 ? Gait.ease(p) : stage == 1 ? 1 : 1 - Gait.ease(p);
        c.head = h(Math.sin(age * 0.06) * 0.05, 0.42 + 0.02 * Math.sin(age * 0.11), 0.72);
        c.nod = -16 + 3 * Math.sin(age * 0.08);
        c.lash = Math.sin(age * 0.4) * 1.2 * Math.max(0, Math.sin(age * 0.05));
        if (asleep) {
            bed(c, 1, age);
            return;
        }
        switch (move) {
            case "wake" -> {
                if (stage == 0) bed(c, 1 - in, age);
                else {
                    c.head = h(0, 0.42 + 0.25 * in, 0.62);
                    c.nod = -16 + 40 * in;
                    c.jaw = 0.8 * in;
                    c.paw[(int) (t / 7) % 2] = Math.max(0, Math.sin(t / 7 * Math.PI)) * 0.5;
                }
            }
            case "circuit" -> {                                     // the long way round, head up, looking for its line
                c.head = h(0, 0.36, 0.8);
                c.nod = -20;
            }
            case "perched" -> {                                     // four feet on a rock the size of a table
                c.huddle = 1;
                c.head = h(0, 0.5, 0.65);
                c.nod = stage == 1 ? -30 : -10;
                c.fore = 0.97 - 0.12 * Math.max(0, p - 0.6);
                c.hind = 0.97 - 0.2 * Math.max(0, p - 0.6);
            }
            case "dash", "charge", "pincer" -> {
                c.head = h(0, mix(0.42, -0.22, in), mix(0.72, 0.95, in));
                c.nod = -16 - 34 * in;
                c.fore = 1 - 0.12 * in;
                if (stage == 0 && !move.equals("pincer")) {
                    c.paw[(int) (t / 7) % 2] = Math.max(0, Math.sin(t / 7 * Math.PI)) * 0.5;
                    c.hind = 1 - 0.2 * in;
                }
            }
            case "butt" -> {
                c.rear = stage == 0 ? 0.75 * in : stage == 1 ? Math.max(0, 0.75 - t / 5) : 0;
                c.head = h(0, stage == 0 ? 0.6 : mix(0.42, -0.4, in), stage == 0 ? 0.6 : mix(0.72, 1, in));
                c.nod = stage == 0 ? -8 : -16 - 44 * in;
                c.snap = stage == 1 ? 2 : 1.2;
                c.fore = stage == 1 ? 0.82 : 1;
            }
            case "hop" -> {
                if (stage == 0) c.fore = c.hind = 1 - 0.3 * in;
                else if (stage == 1) {
                    c.air = true;
                    c.stretch = -0.7;
                    c.head = h(0, 0.4, 0.75);
                } else c.fore = c.hind = 1 - 0.34 * in;
            }
            case "filings" -> {
                c.head = h(0, 0.42 + 0.25 * in, 0.6);
                c.nod = -16 + 30 * in;
                c.tilt = stage == 1 ? 9 * Math.sin(t * 0.5) : 0;
                c.fore = 1 + 0.06 * in;
            }
            case "well" -> {                                        // four feet planted, everything it has
                c.fore = 1 - 0.18 * in;
                c.hind = 1 - 0.14 * in;
                c.head = h(0, mix(0.42, 0.05, in) + (stage == 1 ? 0.03 * Math.sin(age * 1.7) : 0), 0.9);
                c.nod = -16 - 16 * in;
                c.jaw = 0.4 * in;
            }
            case "rail" -> {
                c.fore = c.hind = 1 - 0.26 * in;
                c.head = h(0, -0.05, 0.95);
                c.nod = -42;
                c.snap = 1.7;
                if (stage == 1 && t % RailTicks >= RailTicks - RailFlies) {
                    c.air = true;
                    c.stretch = 0.9;
                }
            }
            case "whirl" -> {
                c.head = h(0, -0.1, 1);
                c.nod = -36;
                c.fore = 0.9;
                c.snap = 1.6;
            }
            case "clash", "stunned" -> {
                double w = Math.sin(age * 0.2) * in;
                c.fore = 1 - 0.55 * in;
                c.hind = 1 - 0.4 * in;
                c.roll = side * 16 * in + 3 * w;
                c.head = h(0.18 * w, mix(0.42, -0.3, in), 0.85);
                c.tilt = 26 * w;
                c.nod = -20;
                c.jaw = 0.45 * in;
            }
            case "death" -> {
                double d = stage == 0 ? 0.5 * in : 1;
                c.fore = 1 - 0.7 * d;
                c.hind = 1 - 0.68 * d;
                c.roll = side * 40 * d;
                c.head = h(0.2 * d, mix(0.42, -0.6, d), 0.8);
                c.tilt = side * 40 * d;
                c.jaw = 0.4;
            }
            default -> {
            }
        }
    }

    /** One leg of a run between the stones: so many ticks, the last few of them in the air. */
    public static final int RailTicks = 25, RailFlies = 9;

    private static double mix(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private static void bed(Gait.Cues c, double k, double age) {
        c.fore = 1 - 0.66 * k;
        c.hind = 1 - 0.66 * k;
        c.curl = k;
        c.head = h(0.2 * k, mix(0.42, -0.12, k) + 0.01 * Math.sin(age * 0.06), 0.8);
        c.nod = -16;
        c.glance = 26 * k;
        c.lash = 0;
        c.jaw = 0;
    }

    /** @param charge how strongly it is drawing on its horns, 0 to 1 */
    public static void place(Gait.Frame f, double age, double glow, double charge, Pieces.Sink out) {
        PIECES.place(f, SIZE, age, glow, out);
        Vec3 w = f.headWay, u = f.headUp;
        for (int s = -1; s <= 1; s += 2) out.piece(s > 0 ? "horn_l" : "horn_r", Beast.onHead(f, 0.36 * s * SIZE, 0.36 * SIZE, 0), w, u, SIZE, SIZE, glow + charge * 0.5);
        for (int s = -1; s <= 1; s += 2) {
            Vec3 ear = u.cross(w).normalize().scale(s).add(u.scale(-0.35 + 0.15 * Math.max(0, Math.sin(age * 0.2 + s)))).add(w.scale(-0.3)).normalize();
            out.piece("ear", Beast.onHead(f, 0.42 * s * SIZE, 0.02, -0.22 * SIZE), ear, Pieces.square(ear, u), SIZE, SIZE, glow);
        }
        // filings standing up along its back, and flying round it when it draws
        Vec3 a = f.chest, b = f.hips;
        for (int i = 0; i < 4; i++) {
            Vec3 at = a.lerp(b, i / 3.0).add(f.foreUp.lerp(f.hindUp, i / 3.0).scale((1.12 + 0.02 * Math.sin(age * 0.7 + i)) * SIZE)), up = f.foreUp.lerp(f.hindUp, i / 3.0).add(f.foreWay.scale(-0.4 + 0.3 * Math.sin(i * 2.3))).normalize();
            out.piece("bristle", at, up, Pieces.square(up, f.foreWay), SIZE, SIZE * (0.7 + 0.6 * charge + 0.2 * Math.sin(i * 1.7)), glow);
        }
        if (charge < 0.1) return;
        Vec3 mid = a.lerp(b, 0.4);
        for (int i = 0; i < 5; i++) {
            double r = age * 0.16 + i * Math.PI * 0.4, far = (2.3 + 0.3 * Math.sin(age * 0.1 + i * 2)) * SIZE;
            Vec3 at = mid.add(Math.cos(r) * far, 0.7 * Math.sin(age * 0.07 + i * 1.3), Math.sin(r) * far), way = new Vec3(-Math.sin(r), 0.2, Math.cos(r)).normalize();
            out.piece("bristle", at, way, new Vec3(0, 1, 0), charge * 1.2, charge * 1.2, glow);
        }
    }
}
