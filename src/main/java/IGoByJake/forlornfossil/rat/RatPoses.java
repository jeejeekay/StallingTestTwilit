package IGoByJake.forlornfossil.cairnfang;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Turns the move under way into what the {@link Gait} should do with the body. The same on both sides. */
public final class Stance {
    /** Ticks into a rake at which each cut lands. */
    public static final int CUT_ONE = 5, CUT_TWO = 15;
    /** One dash of the crossing cuts. */
    public static final int DASH = 20;

    private Stance() {
    }

    public static void cue(Gait gait, String move, int stage, double t, double n, int phase, boolean asleep, int fangs, double age) {
        Gait.Cues c = gait.cues;
        c.rest();
        double p = Mth.clamp(t / Math.max(1, n), 0, 1), in = stage == 0 ? Gait.ease(p) : stage == 1 ? 1 : 1 - Gait.ease(p);
        if (asleep) {
            lie(c, 1, age);
            return;
        }
        // prowling: head low, shoulders rolling
        c.head = new Vec3(Math.sin(age * 0.07) * 0.06, 0.02 + Math.sin(age * 0.09) * 0.05, 1.05);
        c.fore = 0.95;
        c.lash = Math.sin(age * 0.11) * 0.5;
        switch (move) {
            case "wake" -> {
                if (stage == 0) lie(c, 1 - Gait.ease(p), age);
                else howl(c, stage == 1 ? 1 : 1 - Gait.ease(p), age);
            }
            case "howl", "shed" -> howl(c, in, age);
            case "leap" -> {
                if (stage == 0) {
                    crouch(c, in);
                    c.lash = Math.sin(age * 0.9) * in;
                } else if (stage == 1) {
                    c.air = true;
                    c.stretch = Math.cos(p * Math.PI) * 0.4 + 0.6;
                    c.head = new Vec3(0, 0.1, 1.2);
                    c.nod = -10 - 30 * p;
                    c.jaw = 0.9;
                    c.snap = 1.6;
                } else crouch(c, 0.7 * in);
            }
            case "rake" -> {
                double turn = stage == 0 ? -72 * Gait.ease(t / 14) : stage == 1 ? rake(t) : 60 * in;
                c.glance = turn;
                c.tilt = -turn * 0.55;
                c.head = new Vec3(-turn / 72 * 0.35, stage == 1 ? -0.35 : 0.15, 1.05);
                c.nod = -14;
                c.jaw = 0.85 * in;
                c.fore = 1 - 0.16 * in;
                c.snap = stage == 1 ? 2.1 : 1.2;
                c.paw[turn < 0 ? 0 : 1] = stage == 1 ? 0.35 : 0;
            }
            case "charge" -> {
                c.fore = 1 - 0.2 * in;
                c.head = new Vec3(0, -0.45 * in, 1.15);
                c.nod = -12 * in;
                c.jaw = 0.35 * in;
                if (stage == 0) {
                    c.paw[(int) (t / 8) % 2] = Math.max(0, Math.sin(t / 8 * Math.PI)) * 0.4;
                    c.hind = 1 - 0.1 * in;
                }
            }
            case "lodged" -> {
                double tug = stage == 1 ? Math.sin(t * 0.6) : 0;
                c.head = new Vec3(Math.sin(t * 0.23) * 0.08, -0.75 * in, 1.05);
                c.nod = -40 * in;
                c.fore = 1 - (0.3 + 0.06 * tug) * in;
                c.hind = 1 + 0.1 * in * tug;
                c.tilt = Math.sin(t * 0.37) * 14 * in;
                c.jaw = 0.9 * in;
                c.lash = Math.sin(age * 0.8) * 1.4;
            }
            case "furrow" -> {
                if (stage == 0) {
                    c.head = new Vec3(0, 0.95 * in, 0.75);
                    c.nod = 42 * in;
                    c.fore = 1 + 0.18 * in;
                    c.hind = 1 - 0.16 * in;
                } else {
                    c.head = new Vec3(0, -0.8 * in, 1.0);
                    c.nod = -44 * in;
                    c.fore = 1 - 0.34 * in;
                    c.snap = t < 6 && stage == 1 ? 2.6 : 1;
                }
                c.jaw = 0.8 * in;
            }
            case "gnaw" -> {
                if (stage == 1) {
                    c.head = new Vec3(Math.sin(t * 0.5) * 0.1, -0.7 + Math.abs(Math.sin(t * 0.45)) * 0.3, 1.05);
                    c.nod = -46;
                    c.tilt = Math.sin(t * 0.5) * 20;
                    c.jaw = 0.3 + Math.abs(Math.sin(t * 0.45)) * 0.6;
                    c.fore = 0.78;
                }
            }
            case "hurl" -> {
                double turn = stage == 0 ? 88 * in : stage == 1 ? 88 - 160 * Gait.ease(p) : -72 * in;
                c.glance = turn;
                c.tilt = turn * 0.4;
                c.head = new Vec3(turn / 88 * 0.4, 0.35, 0.95);
                c.jaw = 0.9 * in;
                c.snap = stage == 1 ? 2.4 : 1.1;
            }
            case "crosscut" -> {
                double k = t % DASH;
                if (stage == 1 && k >= 7 && k < 15) {
                    c.head = new Vec3(0, -0.3, 1.25);
                    c.glance = ((int) (t / DASH) % 2 == 0 ? 1 : -1) * (40 - (k - 7) * 10);
                    c.tilt = c.glance * 0.6;
                    c.jaw = 0.8;
                    c.fore = 0.85;
                    c.snap = 1.8;
                } else if (stage == 2) pant(c, in, age);
                else crouch(c, 0.55);
            }
            case "scatter" -> {
                if (stage == 0) {
                    c.fore = 1 + Math.sin(t * 2.1) * 0.06;
                    c.hind = 1 + Math.sin(t * 2.4 + 1) * 0.06;
                    c.tilt = Math.sin(t * 1.9) * 18;
                }
            }
            case "stagger" -> {
                pant(c, in, age);
                c.tilt = Math.sin(age * 0.35) * 16 * in;
                c.fore = 1 - 0.32 * in;
            }
            case "snapside" -> c.lash = Math.sin(age) * 1.5;
            case "death" -> {
                double d = stage == 0 ? 0 : stage == 1 ? Gait.ease(p) : 1;
                if (stage == 0) howl(c, 0.7 * in, age);
                c.fore = 1 - 0.76 * d;
                c.hind = 1 - 0.8 * Math.min(1, d * 1.5);
                if (stage > 0) {
                    c.head = new Vec3(0, -0.75 * d, 1.0);
                    c.nod = -8 * d;
                    c.tilt = 24 * d;
                }
            }
            default -> {
            }
        }
        if (fangs != 3 && phase >= 1) c.tilt += fangs == 1 ? 9 : -9;              // carries its head to the heavy side
    }

    private static double rake(double t) {
        if (t < CUT_ONE + 3) return -72 + 144 * Gait.ease(t / (CUT_ONE + 3));
        return t < CUT_TWO - 4 ? 72 : 72 - 144 * Gait.ease((t - CUT_TWO + 4) / 8);
    }

    /** Asleep it is a heap: everyone tucked in, noses under tails. */
    private static void lie(Gait.Cues c, double in, double age) {
        double breath = Math.sin(age * 0.045) * 0.02;
        c.fore = 1 - (0.72 - breath) * in;
        c.hind = 1 - (0.74 - breath) * in;
        c.curl = in;
        c.glance = 88 * in;
        c.head = new Vec3(0.55 * in, -0.1 * in + 0.1, 1 - 0.35 * in);
        c.nod = -20 * in;
        c.jaw = 0;
        c.lash = 1.6 * in;
    }

    private static void howl(Gait.Cues c, double in, double age) {
        c.head = new Vec3(0, 0.2 + 0.75 * in, 1 - 0.3 * in);
        c.nod = 58 * in;
        c.jaw = (0.75 + 0.1 * Math.sin(age * 1.7)) * in;
        c.fore = 1 + 0.12 * in;
        c.hind = 1 - 0.2 * in;
        c.tilt = Math.sin(age * 0.2) * 5 * in;
    }

    private static void crouch(Gait.Cues c, double in) {
        c.fore = 1 - 0.38 * in;
        c.hind = 1 - 0.24 * in;
        c.head = new Vec3(0, -0.15 * in, 1.05);
        c.jaw = 0.25 * in;
    }

    private static void pant(Gait.Cues c, double in, double age) {
        c.head = new Vec3(Math.sin(age * 0.13) * 0.12, -0.5 * in, 1.0);
        c.nod = -26 * in;
        c.jaw = (0.45 + 0.2 * Math.sin(age * 0.7)) * in;
        c.fore = 1 - 0.2 * in + 0.03 * Math.sin(age * 0.7);
    }
}
