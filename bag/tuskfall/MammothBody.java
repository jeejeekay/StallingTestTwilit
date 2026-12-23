package IGoByJake.forlornfossil.glacio;

import IGoByJake.forlornfossil.body.Beast;
import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** How Tuskfall holds itself, and where its pieces go; the trunk is a chain with a mind of its own. The same on both sides. */
public final class MammothBody {
    public static final Beast PIECES = new Beast(Gait.Build.MAMMOTH, 3, 0.95, 1, 1.35, 0.1, 0.75, 0.55, 0.35, 0.7);
    public static final int TRUNK = 7;
    private static final double LINK = 0.52;
    public static final int CUT_ONE = 6, CUT_TWO = 20;

    /** The trunk, simulated: it hangs, swings late, and goes where it is told to. */
    public final Vec3[] trunk = new Vec3[TRUNK + 1], trunkO = new Vec3[TRUNK + 1];
    /** What the move wants of its tip, from the middle of the head: left, up, forward; null = let it hang. How hard it goes there. */
    private Vec3 tip;
    private double grip;

    private static Vec3 v(double x, double y, double z) {
        return new Vec3(x, y, z);
    }

    public void pose(Gait g, String move, int stage, double t, double n, boolean asleep, int side, double age) {
        Gait.Cues c = g.cues;
        c.rest();
        tip = v(0.25 * Math.sin(age * 0.05), -2.6, 1.5 + 0.25 * Math.sin(age * 0.037));
        grip = 0.1;
        double p = Mth.clamp(t / Math.max(1, n), 0, 1), in = stage == 0 ? Gait.ease(p) : stage == 1 ? 1 : 1 - Gait.ease(p);
        c.head = v(0.08 * Math.sin(age * 0.045), 0.28 + 0.03 * Math.sin(age * 0.08), 1.28);
        c.nod = -10;
        c.lash = 0.6 * Math.sin(age * 0.12);
        if (asleep) {
            bed(c, 1);
            tip = v(0.9, -1.1, 1.9);
            return;
        }
        switch (move) {
            case "wake" -> {
                if (stage == 0) {
                    bed(c, 1 - in);
                    c.roll = 2.5 * Math.sin(t * 0.7) * p;
                } else trumpet(c, stage == 1 ? 1 : in, age);
            }
            case "trumpet", "blizzard" -> trumpet(c, in, age);
            case "sweep" -> {
                double a = stage == 0 ? Gait.ease(t / 14) : stage == 1 ? cut(t) : -in;
                c.head = v(side * 0.6 * a, mix(0.28, -0.4, in), 1.3);
                c.glance = -side * 50 * a;
                c.tilt = side * 24 * a;
                c.nod = -10 - 14 * in;
                c.fore = 1 - 0.12 * in;
                c.snap = stage == 1 ? 1.7 : 1;
                tip = v(-side * 0.8 * a, -1.2, 0.9);
                grip = 0.25;
            }
            case "gore" -> {
                double up = stage == 1 ? Gait.ease(t / 6) : stage == 2 ? 1 : 0;
                c.head = v(0, stage == 0 ? mix(0.28, -0.85, in) : mix(-0.85, 0.7, up) * (stage == 2 ? in : 1), 1.3);
                c.nod = stage == 0 ? -10 - 30 * in : mix(-40, 24, up) * (stage == 2 ? in : 1);
                c.fore = stage == 0 ? 1 - 0.16 * in : 1.06;
                c.snap = stage == 1 ? 1.8 : 1;
                tip = v(0, -0.4, 0.6);
                grip = 0.3;
            }
            case "charge", "stampede" -> {
                c.head = v(0, mix(0.28, -0.35, in), 1.35);
                c.nod = -10 - 16 * in;
                tip = v(0, -0.5, 0.8);
                grip = 0.3;
                if (stage == 0 && move.equals("charge")) c.paw[(int) (t / 12) % 2] = Math.max(0, Math.sin(t / 12 * Math.PI)) * 0.4;
            }
            case "stomp" -> {
                c.rear = stage == 0 ? 0.62 * in : stage == 1 ? Math.max(0, 0.62 - t * 0.16) : 0;
                c.head = v(0, stage == 0 ? 0.6 * in + 0.28 : 0.1, 1.2);
                c.nod = stage == 0 ? 16 * in : -20 * in;
                c.jaw = 0.5 * in;
                c.fore = stage == 1 ? 0.85 : 1;
                c.snap = stage == 1 ? 1.9 : 1;
                tip = v(0, 1.8 * in - 1, 1.8);
                grip = 0.25;
            }
            case "heave" -> {                                       // over the shoulder, and let fly
                double q = stage == 1 ? Math.sin(Math.min(1, (t % HEAVE) / HEAVE) * Math.PI * 2) : 0;
                c.head = v(0, 0.35 + 0.2 * q, 1.2);
                c.nod = 12 * in + 14 * q;
                tip = stage == 1 ? v(0, 1.3 + q, 1.2 - 1.6 * Math.max(0, q) + 1.5 * Math.max(0, -q)) : v(0, mix(-2.6, 1.3, in), mix(1.5, 1.2, in));
                grip = 0.42;
            }
            case "grab" -> {
                double q = stage == 1 ? Gait.ease(t / 7) : 0;
                c.head = v(0, 0.1, 1.3 + 0.2 * q);
                c.nod = -12 * in;
                tip = stage == 0 ? v(0, -1.6, 0.9) : stage == 1 ? v(0, -2.3 + 0.4 * q, 1.4 + 2.6 * q) : v(0, -1.4, 1.6);
                grip = stage == 1 ? 0.6 : 0.3;
            }
            case "hold" -> {
                c.head = v(0, 0.55, 1.2);
                c.nod = 14 * in;
                tip = stage == 1 ? v(0.5 * Math.sin(t * 0.5), 1.7 + 0.4 * Math.sin(t * 0.31), 1.8) : v(0, -1.8, 2.4);
                grip = stage == 2 ? 0.7 : 0.4;
            }
            case "meet" -> {
                double q = stage == 0 ? 0 : in;
                c.head = v(0.1 * Math.sin(age * 0.06), mix(0.28, -0.55, q), 1.35);
                c.nod = -10 - 8 * q;
                tip = v(0.3 * Math.sin(age * 0.09), -1.7 - 0.2 * Math.sin(age * 0.13), 2.7);
                grip = 0.12 + 0.12 * q;
            }
            case "shed" -> {
                c.roll = 11 * Math.sin(age * 0.9) * in;
                c.tilt = 14 * Math.sin(age * 0.9 + 1) * in;
                c.head = v(0.25 * Math.sin(age * 0.9) * in, 0.2, 1.25);
                c.fore = c.hind = 1 - 0.06 * in;
            }
            case "stuck" -> {
                double w = Math.sin(t * 0.45) * (stage == 1 ? 1 : 0);
                c.head = v(0.12 * w, mix(0.28, -0.7, in), 1.45);
                c.nod = -34 * in;
                c.tilt = 7 * w;
                c.fore = 1 - 0.14 * in;
                c.hind = 1 - 0.1 * in + 0.05 * w;
                tip = v(0.7 * w, -1.2, 0.5);
                grip = 0.2;
            }
            case "daze" -> {
                double w = Math.sin(age * 0.12) * in;
                c.fore = 1 - 0.58 * in;
                c.hind = 1 - 0.28 * in;
                c.head = v(0.25 * w, mix(0.28, -0.75, in), 1.35);
                c.tilt = 18 * w;
                c.nod = -10;
                c.jaw = 0.4 * in;
                tip = v(1.1 * w, -1.7, 2.1);
            }
            case "death" -> {
                double d = stage == 0 ? 0.45 * in : 1;
                c.fore = 1 - 0.7 * d;
                c.hind = 1 - 0.66 * d;
                c.roll = side * 24 * d;
                c.head = v(0, mix(0.28, -1.1, d), 1.3);
                c.tilt = side * 26 * d;
                c.jaw = 0.4;
                tip = v(-side * 0.6, -0.9, 2.2);
            }
            default -> {
            }
        }
    }

    /** Ticks between one throw and the next. */
    public static final int HEAVE = 26;

    private static double cut(double t) {
        if (t < CUT_ONE + 5) return 1 - 2 * Gait.ease((t - 1) / 8);
        return -1 + 2 * Gait.ease((t - CUT_TWO + 5) / 8);
    }

    private static double mix(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private static void bed(Gait.Cues c, double k) {
        c.fore = 1 - 0.68 * k;
        c.hind = 1 - 0.66 * k;
        c.curl = k * 0.7;
        c.head = v(0.3 * k, mix(0.28, -0.7, k), 1.35);
        c.nod = -10 + 6 * k;
        c.lash = 0;
        c.jaw = 0;
    }

    private void trumpet(Gait.Cues c, double k, double age) {
        c.head = v(0, mix(0.28, 0.85, k), 1.15);
        c.nod = -10 + 34 * k;
        c.jaw = 0.8 * k;
        c.fore = 1 + 0.05 * k;
        tip = v(0.25 * Math.sin(age * 0.5) * k, mix(-2.6, 2.6, k), mix(1.5, 1.7, k));
        grip = 0.3;
    }

    /** After the body has moved: the trunk comes along. */
    public void tick(Gait.Frame f, double floor) {
        Vec3 w = f.headWay, u = f.headUp, root = Beast.onHead(f, 0, -0.32, 1.0);
        boolean fresh = trunk[0] == null || trunk[0].distanceToSqr(root) > 36;
        if (fresh) for (int i = 0; i <= TRUNK; i++) trunk[i] = root.add(0, -LINK * i, 0);
        System.arraycopy(trunk, 0, trunkO, 0, TRUNK + 1);
        Vec3 flat = w.multiply(1, 0, 1).normalize(), left = new Vec3(flat.z, 0, -flat.x), want = f.head.add(left.scale(tip.x)).add(0, tip.y, 0).add(flat.scale(tip.z));
        if (want.y < floor + 0.25) want = new Vec3(want.x, floor + 0.25, want.z);
        trunk[0] = root;
        // every link: out of the face first, then toward where the tip should be, and always a little late
        Vec3 out = w.scale(0.75).subtract(u.scale(0.5)).normalize();
        for (int i = 1; i <= TRUNK; i++) {
            double k = i / (double) TRUNK;
            Vec3 bow = root.add(out.scale(LINK * TRUNK * 0.42)), line = root.scale((1 - k) * (1 - k)).add(bow.scale(2 * k * (1 - k))).add(want.scale(k * k));
            trunk[i] = trunk[i].add(0, -0.05 * (1 - grip), 0).lerp(line, Math.min(0.92, 0.22 + grip));
        }
        for (int i = 1; i <= TRUNK; i++) {
            Vec3 d = trunk[i].subtract(trunk[i - 1]);
            double l = d.length();
            trunk[i] = trunk[i - 1].add((l < 1.0E-4 ? new Vec3(0, -1, 0) : d.scale(1 / l)).scale(Mth.clamp(l, LINK * 0.75, LINK * 1.3)));
            if (trunk[i].y < floor + 0.15) trunk[i] = new Vec3(trunk[i].x, floor + 0.15, trunk[i].z);
        }
        if (fresh) System.arraycopy(trunk, 0, trunkO, 0, TRUNK + 1);
    }

    public Vec3 tip() {
        return trunk[TRUNK];
    }

    /** Where the glacier's lumps sit: from the middle of the back, left, up, forward; the way they lean. */
    private static final double[][] ICE = {{0, 1.75, 1.2, 0}, {0.75, 1.6, 0.1, 18}, {-0.8, 1.55, -0.1, -20}, {0, 1.6, -1.2, 0}, {0.9, 1.1, 1.3, 40}, {-0.9, 1.15, 1.0, -42}};
    public static final int LUMPS = 6;

    /** Where one lump of the ice on its back is. */
    public static Vec3 lump(Gait.Frame f, int i) {
        Vec3 mid = f.chest.lerp(f.hips, 0.5), way = f.chest.subtract(f.hips).normalize(), up = f.foreUp.lerp(f.hindUp, 0.5).normalize(), l = up.cross(way).normalize();
        return mid.add(l.scale(ICE[i][0])).add(up.scale(ICE[i][1])).add(way.scale(ICE[i][2]));
    }

    /**
     * @param ice how many lumps of the glacier are left; tusks how much of them, 1 = whole
     */
    public void place(Gait.Frame f, float partial, double age, double glow, int ice, boolean broken, Pieces.Sink out) {
        PIECES.place(f, age, glow, out);
        Vec3 w = f.headWay, u = f.headUp, l = u.cross(w).normalize();
        for (int s = -1; s <= 1; s += 2) {
            String n = s > 0 ? "_l" : "_r";
            boolean stub = broken && s < 0;
            out.piece((stub ? "stub" : "tusk") + n, Beast.onHead(f, 0.42 * s, -0.5, 0.75), w, u, 1, 1, glow);
            double flap = 0.35 + 0.16 * Math.sin(age * 0.1 + s) + 0.25 * f.jaw;
            Vec3 ear = l.scale(s).add(w.scale(-flap)).add(u.scale(-0.25)).normalize();
            out.piece("ear", Beast.onHead(f, 0.72 * s, 0.35, -0.2), ear, Pieces.square(ear, u), 1, 1, glow);
        }
        out.piece("dome", f.head, w, u, 1, 1, glow);
        Vec3 up = w;
        for (int i = 0; i < TRUNK; i++) {
            Vec3 a = trunkO[i].lerp(trunk[i], partial), b = trunkO[i + 1].lerp(trunk[i + 1], partial), d = b.subtract(a);
            double len = Math.max(0.05, d.length());
            d = d.scale(1 / len);
            up = Pieces.square(d, up);
            out.piece(i == TRUNK - 1 ? "trunk_tip" : "trunk", a, d, up, 1 - 0.085 * i, len / LINK * 1.12, glow);
        }
        // long hair down its sides, swaying
        Vec3 a = f.chest, b = f.hips;
        for (int i = 0; i < 6; i++) for (int s = -1; s <= 1; s += 2) {
            double t = i / 5.0;
            Vec3 fu = f.foreUp.lerp(f.hindUp, t), way = f.foreWay.lerp(f.hindWay, t).normalize(), side = fu.cross(way).normalize().scale(s);
            Vec3 at = a.lerp(b, t).add(side.scale(1.12)).add(fu.scale(-0.35)), down = new Vec3(0, -1, 0).add(side.scale(0.12 + 0.07 * Math.sin(age * 0.08 + i * 0.9))).add(way.scale(-0.1)).normalize();
            out.piece("skirt", at, down, Pieces.square(down, side), 1, 0.85 + 0.18 * Math.sin(i * 1.9 + s), glow);
        }
        Vec3 back = f.chest.subtract(f.hips).normalize(), bu = f.foreUp.lerp(f.hindUp, 0.5).normalize();
        for (int i = 0; i < ice; i++) {
            Vec3 lean = Pieces.square(back, bu.scale(Math.cos(Math.toRadians(ICE[i][3]))).add(bu.cross(back).scale(Math.sin(Math.toRadians(ICE[i][3])))));
            out.piece("glacier" + i % 3, lump(f, i), lean, back.scale(-1), 1, 1, glow);
        }
        if (ice == 0) for (int i = 0; i < 4; i++) {                 // what was under it
            Vec3 at = lump(f, i).add(bu.scale(-0.5));
            out.piece("frostbite", at, back, bu, 1, 1, glow);
        }
    }
}
