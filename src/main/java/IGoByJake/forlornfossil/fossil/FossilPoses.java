package IGoByJake.forlornfossil.fossil;

import IGoByJake.forlornfossil.body.Gait;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Turns the move under way into what the {@link Gait} should do with the body. The same on both sides. */
public final class FossilPoses {
    /** Ticks into the active part at which things land: the bite, the scoop, the forefeet; and how long one thrust takes. */
    public static final int SNAP = 4, SCOOP = 4, STOMP = 5, THRUST = 12;

    private FossilPoses() {
    }

    /** How far its bones have come apart: 0 = standing, 1 = a heap. */
    public static double loose(String move, int stage, double p, boolean asleep) {
        if (asleep) return 1;
        return switch (move) {
            case "wake" -> stage == 0 ? 1 - Gait.ease(p * 1.05) : 0;
            case "crumble" -> stage == 0 ? Gait.ease(p) : stage == 1 ? 1 - Gait.ease((p - 0.8) * 5) : 0;
            case "death" -> stage == 0 ? 0 : stage == 1 ? Gait.ease((p - 0.35) * 1.7) : 1;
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
                c.fore = 0.92;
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
            case "quake" -> {
                c.rear = stage == 0 ? in : stage == 1 ? 1 - Gait.ease(t / STOMP) : 0;
                c.head = new Vec3(0, stage == 0 ? 0.55 * in : -0.55 * in, 0.95);
                c.nod = stage == 0 ? 20 * in : -18 * in;
                c.jaw = stage == 0 ? 0.7 * in : 0.25;
                c.paw[0] = c.paw[1] = c.rear * (0.55 + 0.25 * Math.sin(age * 0.5));
                c.fore = stage == 0 ? 1 : 1 - 0.3 * in;
                c.snap = stage == 1 ? 2.6 : 1.1;
            }
            case "gore" -> {
                double k = t % THRUST, s = ((int) (t / THRUST) % 2 == 0 ? 1 : -1) * side;
                double go = stage != 1 ? -0.4 * in : k < 5 ? -0.4 + 1.4 * Gait.ease(k / 5) : 1 - 1.4 * Gait.ease((k - 5) / 7);
                c.head = new Vec3(-0.35 * s * go, -0.45 + 0.4 * go, 0.85 + 0.25 * go);
                c.nod = -20 + 24 * go;
                c.glance = 34 * s * (stage == 1 ? 1 - 2 * Gait.ease(k / 6) : in);
                c.tilt = 30 * s * go;
                c.fore = 0.88;
                c.snap = 2.2;
            }
            case "stampede" -> {
                bellow(c, in, age);
                c.paw[(int) (age / 9) % 2] = stage == 1 ? Math.max(0, Math.sin(age / 9 * Math.PI)) * 0.35 : 0;
            }
            case "fling" -> {
                double up = stage == 0 ? 0 : stage == 1 ? Gait.ease(t / 5) : in;
                double low = stage == 0 ? Math.min(1, t / 8) : 1;
                c.head = new Vec3(0.2 * side * up, -0.8 * low + 1.4 * up, 1.05);
                c.nod = -30 * low + 70 * up;
                c.tilt = -28 * side * up;
                c.snap = stage == 0 ? 1 : 2.5;
            }
            case "wallrun" -> {
                if (stage == 2) dizzy(c, in, age);
                else {
                    c.head = new Vec3(0.12 * side, -0.35 * in, 1.1);
                    c.nod = -14 * in;
                    c.roll = -9 * side * in;
                    c.fore = 0.93;
                    c.jaw = 0.4 * in;
                }
            }
            case "crumble" -> {
                double up = Gait.ease((p - 0.8) * 5);
                c.fore = stage == 0 ? 1 - 0.5 * in : stage == 1 ? 0.6 + 0.6 * up : 1 + 0.15 * in;
                c.rear = stage == 0 ? 0 : stage == 1 ? 0.55 * up : 0.55 * in;
                c.head = new Vec3(0, stage == 0 ? -0.5 * in : 0.5, 0.95);
                c.nod = stage == 0 ? 0 : 34 * in;
                c.jaw = stage == 0 ? 0.3 : 0.8 * in;
                c.snap = 1.6;
            }
            case "stagger" -> dizzy(c, in, age);
            case "death" -> {
                if (stage == 0) bellow(c, in * 0.8, age);
                else {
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

    private static void dizzy(Gait.Cues c, double in, double age) {
        c.head = new Vec3(Math.sin(age * 0.22) * 0.3 * in, -0.6 * in, 1.0);
        c.nod = -10 * in;
        c.tilt = Math.sin(age * 0.22 + 0.8) * 22 * in;
        c.fore = 1 - 0.42 * in + 0.03 * Math.sin(age * 0.4);
        c.hind = 1 - 0.12 * in;
        c.jaw = 0.55 * in;
    }
}
