package IGoByJake.forlornfossil.fossil;

import IGoByJake.forlornfossil.body.Gait;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Turns the move under way into what the {@link Gait} should do with the body. The same on both sides. */
public final class FossilPoses {
    /** Ticks into the active part at which things land: the bite, the scoop; and how long one thrust takes. */
    public static final int SNAP = 4, SCOOP = 4, THRUST = 20;
    /** The dive: ticks in the air, and the tick it comes back together; the death: the tick it flies apart. */
    public static final int FLIES = 24, LIES = 58, BURSTS = 58;

    private FossilPoses() {
    }

    /** How far its bones have come apart: 0 = standing, 1 = a heap. */
    public static double loose(String move, int stage, double p, boolean asleep) {
        if (asleep) return 1;
        return switch (move) {
            case "wake" -> stage == 0 ? 1 - Gait.ease(p * 1.05) : 0;
            case "dive" -> stage != 1 ? 0 : p * (LIES + 14) < FLIES + 8 ? Gait.ease((p * (LIES + 14) - FLIES + 1) / 6) : 1 - Gait.ease((p * (LIES + 14) - LIES + 4) / 9);
            case "death" -> stage == 0 ? 0 : stage == 1 ? Mth.clamp((p * (BURSTS + 86) - BURSTS) / 62, 0, 1) : 1;
            default -> 0;
        };
    }

    public static void cue(Gait gait, String move, int stage, double t, double n, int phase, boolean asleep, double side, double age) {
        Gait.Cues c = gait.cues;
        c.rest();
        double p = Mth.clamp(t / Math.max(1, n), 0, 1), in = stage == 0 ? Gait.ease(p) : stage == 1 ? 1 : 1 - Gait.ease(p);
        boolean face = phase == 0;
        // standing, the head hangs a little under the weight of the face, and comes up without it
        c.head = new Vec3(Math.sin(age * 0.05) * 0.07, (face ? -0.05 : 0.12) + Math.sin(age * 0.08) * 0.04, 1.0);
        c.nod = (face ? -6 : 2) + Math.sin(age * 0.08) * 2;
        c.lash = Math.sin(age * 0.07) * 0.5;
        c.fore = 0.97 + 0.01 * Math.sin(age * 0.08);
        c.jaw = face ? 0.04 : 0.1 + 0.05 * Math.sin(age * 0.11);
        if (asleep) return;
        switch (move) {
            case "wake" -> {
                if (stage == 0) {
                    c.fore = 0.55 + 0.45 * in;
                    c.hind = 0.6 + 0.4 * in;
                } else bellow(c, in, age);
            }
            case "bite" -> {
                if (stage == 0) {                                  // the head goes up and back and the jaw drops: there it is
                    double open = Gait.ease((t - 6) / 10);
                    c.head = new Vec3(0, 0.5 * open, 1.0 - 0.3 * open);
                    c.nod = 26 * open;
                    c.jaw = open;
                    c.tilt = Math.sin(age * 1.3) * 3 * open;
                    c.fore = 0.97 + 0.06 * open;
                } else if (stage == 1) {
                    double shut = Gait.ease((t - 1) / (SNAP - 1.0));
                    c.head = new Vec3(0, 0.5 - 0.95 * shut, 0.8 + 0.35 * shut);
                    c.nod = 26 - 40 * shut;
                    c.jaw = 1 - shut;
                    c.fore = 0.88;
                    c.snap = 2.4;
                } else {
                    c.head = new Vec3(0, -0.4 * in, 1.05);
                    c.nod = -14 * in;
                }
            }
            case "bellow" -> bellow(c, in, age);
            case "charge" -> {
                c.head = new Vec3(0, -0.45 * in, 1.1);
                c.nod = -22 * in;
                c.fore = 1 - 0.1 * in;
                if (stage == 0) c.paw[(int) (t / 6) % 2] = Math.max(0, Math.sin(t / 6 * Math.PI)) * 0.4;
                if (stage == 1) run(c, age, 5.6);
                if (stage == 2) {
                    c.tilt = Math.sin(t * 0.9) * 14 * in;
                    c.nod = 10 * in;
                }
            }
            case "flip" -> {
                double up = stage == 0 ? 0 : stage == 1 ? Gait.ease(t / SCOOP) : in;
                c.head = new Vec3(0, (stage == 0 ? -0.95 * in : -0.95 + 1.8 * up) * (stage == 2 ? in : 1), 1.05);
                c.nod = (stage == 0 ? -40 * in : -40 + 92 * up) * (stage == 2 ? in : 1);
                c.fore = stage == 0 ? 1 - 0.24 * in : 0.76 + 0.34 * up;
                c.hind = 0.96;
                c.snap = stage == 1 ? 2.6 : 1;
            }
            case "catch" -> {                                      // looks straight up with everything open
                c.head = new Vec3(Math.sin(age * 0.6) * 0.08, 0.85 * in, 0.75);
                c.nod = 66 * in;
                c.jaw = in * (0.95 + 0.08 * Math.sin(age * 1.9));
                c.fore = 1 + 0.1 * in;
                c.hind = 1 - 0.12 * in;
            }
            case "breath" -> {
                if (stage == 0) {                                  // draws the whole room in
                    c.head = new Vec3(0, 0.42 * in, 0.85);
                    c.nod = 14 * in;
                    c.jaw = 0.95 * in;
                    c.fore = 1 + 0.08 * in;
                    c.tilt = Math.sin(age * 2.2) * 2.5 * in;
                } else {
                    c.head = new Vec3(0, -0.3 * in, 1.08);
                    c.nod = -10 * in;
                    c.glance = sweep(stage, p, side);
                    c.jaw = 0.75 * in;
                    c.fore = 1 - 0.1 * in;
                }
            }
            case "kick" -> {
                double up = stage == 0 ? in * 0.25 : stage == 1 ? Math.sin(p * Math.PI) : 0;
                c.hind = 1 + 0.42 * up;
                c.kick = stage == 1 ? up : 0;
                c.fore = 1 - 0.16 * up;
                c.head = new Vec3(0, -0.45 * up, 1.0);
                c.lash = 2 * up;
                c.snap = stage == 1 ? 2.2 : 1;
            }
            case "tail" -> {
                double a = stage == 0 ? -34 * in : stage == 1 ? -34 + 78 * Gait.ease(t / 9) : 44 * in;
                c.swing = a * side;
                c.lash = (stage == 0 ? -3 * in : stage == 1 ? 5 : 1.5 * in) * side;
                c.glance = -a * side * 0.7;
                c.hind = 1 - 0.1 * in;
                c.snap = stage == 1 ? 1.7 : 1;
            }
            case "flinch" -> {
                c.rear = stage == 1 ? 0.42 * Math.sin(p * Math.PI) : 0;
                c.head = new Vec3(Math.sin(age * 1.7) * 0.25, 0.6 * in, 0.7);
                c.nod = 40 * in;
                c.tilt = Math.sin(age * 1.4) * 26 * in;
                c.jaw = (0.5 + 0.3 * Math.sin(age * 2.7)) * in;
                c.snap = 1.7;
            }
            case "rampage" -> {                                    // head down, all over the place
                c.head = new Vec3(Math.sin(age * 0.8) * 0.2, -0.3 * in, 1.1);
                c.nod = -16 * in;
                c.tilt = Math.sin(age * 0.7) * 15 * in;
                run(c, age, 5.2);
                c.lash = Math.sin(age * 0.9) * 2;
            }
            case "crash" -> {
                c.fore = 1 - 0.68 * in;                            // the front goes first, the rest piles up behind it and settles
                c.hind = stage == 0 ? 1 + 0.12 * in : 1 - 0.66 * (stage == 1 ? Gait.ease((t - 4) / 12) : in);
                c.head = new Vec3(0.1 * side * in, -in, 1.05);
                c.nod = -12 * in;
                c.tilt = 20 * side * in;
                c.roll = stage == 0 ? 0 : 13 * side * in;
                c.jaw = 0.22 * in;
                c.snap = stage == 0 ? 2.4 : 1;
            }
            case "shatter" -> {
                c.rear = stage == 1 ? 0.5 + 0.2 * Math.sin(p * Math.PI) : 0.5 * in;
                c.head = new Vec3(0, 0.75 * in, 0.75);
                c.nod = (stage == 0 ? -20 : 46) * in;
                c.tilt = Math.sin(age * 1.9) * 16 * in;
                c.jaw = stage == 0 ? 0.2 * in : 0.95 * in;
                c.snap = 1.5;
            }
            case "gore" -> {
                double k = t % THRUST, s = ((int) (t / THRUST) % 2 == 0 ? 1 : -1) * side;
                double go = stage != 1 ? -0.4 * in : k < 8 ? -0.4 - 0.35 * Gait.ease(k / 8) : k < 12 ? -0.75 : k < 15 ? -0.75 + 1.75 * Gait.ease((k - 12) / 3) : 1 - 1.4 * Gait.ease((k - 15) / 5);
                c.head = new Vec3(-0.35 * s * go, -0.45 + 0.4 * go, 0.85 + 0.25 * go);
                c.nod = -20 + 24 * go;
                c.glance = 34 * s * (stage == 1 ? 1 - 2 * Gait.ease((k - 11) / 5) : in);
                c.tilt = 30 * s * go;
                c.fore = 0.88;
                c.snap = 2.2;
            }
            case "dive" -> {
                if (stage == 0) {                                  // rears back, then runs at it with its head low
                    double back = Gait.ease(t / 10) * (1 - Gait.ease((t - 14) / 8));
                    c.hind = 1 - 0.3 * back;
                    c.rear = 0.3 * back;
                    c.head = new Vec3(0, 0.4 * back - 0.3 * (1 - back), 1.05);
                    c.nod = 26 * back - 14 * (1 - back);
                    c.jaw = 0.6 * back;
                    c.bound = t > 18 ? 6.5 : 0;
                } else if (stage == 1 && t < FLIES) {              // stretched going up, folded and nose down coming down
                    double d = t / FLIES;
                    c.air = true;
                    c.stretch = d < 0.5 ? 1 : 1 - 3.4 * (d - 0.5);
                    c.head = new Vec3(0, 0.5 - 1.1 * d, 1.05);
                    c.nod = 34 - 80 * d;
                    c.jaw = 0.7;
                    c.fore = 1.1 - 0.35 * d;
                    c.snap = 1.6;
                } else {
                    double up = stage == 1 ? Gait.ease((t - LIES) / 8) : in;
                    c.fore = 0.6 + 0.5 * up;
                    c.hind = 0.6 + 0.4 * up;
                    c.rear = 0.6 * up;
                    c.head = new Vec3(0, 0.55 * up, 0.95);
                    c.nod = 36 * up;
                    c.jaw = 0.85 * up;
                    c.snap = 1.7;
                }
            }
            case "gallop", "barrel" -> {                           // flat out, neck stretched, the whole back working
                if (move.equals("barrel") && stage == 0) {
                    c.head = new Vec3(0, -0.45 * in, 1.05);
                    c.nod = -20 * in;
                    c.paw[(int) (t / 7) % 2] = Math.max(0, Math.sin(t / 7 * Math.PI)) * 0.45;
                    return;
                }
                c.bound = 6.4;
                c.head = new Vec3(0.1 * side, -0.12 * in, 1.15);
                c.nod = (move.equals("barrel") ? -20 : -6) * in;
                c.roll = move.equals("gallop") ? -8 * side * in : 0;
                c.lash = Math.sin(age * 0.5) * 1.2;
                c.jaw = 0.4 * in;
                c.snap = 1.3;
            }
            case "tumble" -> {                                     // over on its side, legs in the air, and up again
                double q = stage == 0 ? Gait.ease(t / 9) : stage == 1 ? 1 : 1 - Gait.ease(p);
                c.fore = 1 - (stage == 0 ? 0.62 * Gait.ease(t / 5) : 0.5 * q);
                c.hind = 1 - 0.5 * q;
                c.roll = 78 * side * q;
                c.head = new Vec3(0.2 * side * q, -0.7 * q, 1.0);
                c.nod = -8 * q;
                c.tilt = 60 * side * q + Math.sin(age * 0.25) * 6 * q;
                c.jaw = 0.5 * q;
                c.lash = Math.sin(age * 0.3) * 1.5 * q;
                c.snap = 1.9;
            }
            case "shrug", "barge" -> {                                     // horns one way, hips the other
                double a = (stage == 0 ? -46 * in : stage == 1 ? -46 + 104 * Gait.ease(t / 5) : 58 * in) * side;
                c.glance = a;
                c.tilt = -a * 0.5;
                c.swing = -a * 0.7;
                c.lash = -a / 9;
                c.head = new Vec3(-a / 60 * 0.5, -0.25 * in, 1.05);
                c.nod = -14 * in;
                c.fore = 1 - 0.12 * in;
                c.jaw = 0.5 * in;
                c.snap = 2.3;
            }
            case "stamp" -> {
                double k = stage == 1 ? (t < 13 ? t : t - 13) : 0, up = stage == 0 ? Gait.ease(p) : stage == 1 ? t < 13 ? 1 - Gait.ease(t / 3) + 0.7 * Gait.ease((t - 7) / 6) : 0.7 * (1 - Gait.ease(k / 3)) : 0;
                c.rear = 0.62 * up;
                c.head = new Vec3(0, 0.5 * up - 0.3 * (1 - up) * in, 0.95);
                c.nod = 30 * up - 18 * (1 - up) * in;
                c.fore = 1 - 0.2 * (1 - up) * (stage == 1 ? 1 : 0);
                c.jaw = 0.8 * in;
                c.snap = 1.9;
            }
            case "death" -> {
                if (stage == 0) bellow(c, in, age);
                else if (stage == 1 && t < BURSTS) {               // thrown about: up, down, from side to side
                    double w = Math.sin(t * 0.42), h = Math.sin(t * 0.21);
                    c.rear = Math.max(0, h) * 0.7;
                    c.kick = Math.max(0, -h) * 0.8;
                    c.head = new Vec3(0.45 * w, 0.4 + 0.4 * h, 0.85);
                    c.nod = 30 * h + 10;
                    c.tilt = 34 * w;
                    c.swing = 30 * w;
                    c.roll = 12 * w;
                    c.lash = 5 * w;
                    c.jaw = 0.9;
                    c.snap = 2;
                } else {
                    double d = stage == 1 ? p : 1;
                    c.fore = 1 - 0.5 * Gait.ease(d * 2);
                    c.hind = 1 - 0.5 * Gait.ease(d * 2.6);
                    c.head = new Vec3(0, -0.6 * Gait.ease(d * 2), 1.0);
                    c.nod = -14;
                }
            }
            default -> {
            }
        }
    }

    /** Where the head points while it breathes out, in degrees: one way, then all the way over to the other. */
    static double sweep(int stage, double p, double side) {
        return stage == 1 ? Math.sin(p * Math.PI * 2) * 34 * side : 0;
    }

    private static void bellow(Gait.Cues c, double in, double age) {
        c.head = new Vec3(0, 0.55 * in, 1 - 0.22 * in);
        c.nod = 30 * in;
        c.jaw = in * (0.92 + 0.08 * Math.sin(age * 2.1));
        c.tilt = Math.sin(age * 0.5) * 7 * in;
        c.fore = 1 + 0.08 * in;
        c.hind = 1 - 0.08 * in;
    }

    /** At full tilt with its horns down: long low bounds, the back working, everything pushed forward. */
    private static void run(Gait.Cues c, double age, double bound) {
        c.bound = bound;
        c.head = new Vec3(c.head.x, -0.5, 1.22);
        c.nod = -26;
        c.fore = 0.86;
        c.hind = 1.04;
        c.jaw = Math.max(c.jaw, 0.35);
        c.lash = Math.sin(age * 0.6) * 1.6;
        c.snap = 1.5;
    }
}
