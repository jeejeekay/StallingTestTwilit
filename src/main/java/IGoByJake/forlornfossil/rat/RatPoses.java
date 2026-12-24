package IGoByJake.forlornfossil.rat;

import IGoByJake.forlornfossil.body.Gait;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Turns the move under way into what the {@link Gait} should do with the body. The same on both sides. */
public final class RatPoses {
    /** Ticks into a rake at which each cut lands. */
    public static final int CUT_ONE = 5, CUT_TWO = 15;
    /** One dash of the crossing cuts. */
    public static final int DASH = 20;

    private RatPoses() {
    }

    public static void cue(Gait gait, String move, int stage, double t, double n, boolean asleep, boolean friend, int side, double age) {
        Gait.Cues c = gait.cues;
        c.rest();
        double p = Mth.clamp(t / Math.max(1, n), 0, 1), in = stage == 0 ? Gait.ease(p) : stage == 1 ? 1 : 1 - Gait.ease(p);
        if (asleep) {
            lie(c, 1, age);
            return;
        }
        if (friend && move.isEmpty()) {                          // sat back on his haunches, whiskers going
            c.fore = 1.06 + 0.015 * Math.sin(age * 0.1);
            c.hind = 0.72;
            c.head = new Vec3(Math.sin(age * 0.03) * 0.12, 0.35, 0.8);
            c.nod = 4 + 5 * Math.sin(age * 0.05);
            c.tilt = 9 * Math.sin(age * 0.021);
            c.jaw = 0.05;
            c.lash = Math.sin(age * 0.04) * 0.8;
            return;
        }
        // prowling: head low, shoulders rolling
        c.head = new Vec3(Math.sin(age * 0.07) * 0.06, 0.02 + Math.sin(age * 0.09) * 0.05, 1.05);
        c.fore = 0.95;
        c.lash = Math.sin(age * 0.11) * 0.5;
        switch (move) {
            case "wake" -> {
                if (stage == 0) lie(c, 1 - Gait.ease(p), age);
                else shriek(c, stage == 1 ? 1 : 1 - Gait.ease(p), age);
            }
            case "shriek", "shed" -> shriek(c, in, age);
            case "leap" -> {
                if (stage == 0) {
                    crouch(c, 1.15 * in);
                    c.hind = 1 - 0.05 * in;
                    c.swing = Math.sin(t * 1.1) * 14 * in;            // like a cat before it goes
                    c.lash = Math.sin(t * 1.1 + 1) * 2.5 * in;
                } else if (stage == 1) {
                    c.air = true;
                    c.stretch = p < 0.55 ? 1.1 : 1.1 - 2.4 * Gait.ease((p - 0.55) / 0.45);      // long going up, all four feet first coming down
                    c.lash = 3 * Math.sin(p * 6);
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
                boolean slides = stage == 1 && side < 0;
                c.head = new Vec3(0, -0.45 * in, 1.15);
                c.nod = -12 * in;
                c.jaw = 0.5 * in;
                if (stage == 0) {                                  // rump up, hind feet scraping, swaying like a cat before it goes
                    c.fore = 1 - 0.42 * in;
                    c.hind = 1 + 0.1 * in;
                    c.swing = Math.sin(t * 0.9) * 16 * in;
                    c.lash = Math.sin(t * 0.9 + 1) * 2.5 * in;
                } else if (slides) {                               // hind end out, down on one shoulder
                    c.fore = 0.7;
                    c.hind = 0.8;
                    c.roll = 20;
                    c.swing = 42;
                    c.lash = 5;
                    c.jaw = 0.9;
                    c.snap = 2;
                } else if (stage == 1) {
                    c.bound = 4.4;
                    c.fore = 0.92;
                    c.head = new Vec3(0, -0.2, 1.25);
                    c.lash = Math.sin(age * 0.5) * 1.5;
                    c.snap = 1.6;
                }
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
            case "scream" -> {
                if (stage == 0) {                                  // fills himself up with it
                    c.head = new Vec3(0, 0.35 * in, 0.75);
                    c.nod = 18 * in;
                    c.fore = 1 + 0.14 * in;
                    c.hind = 1 - 0.14 * in;
                    c.tilt = Math.sin(age * 2.4) * 4 * in;
                    c.jaw = 0.2 * in;
                } else if (stage == 1) {
                    c.head = new Vec3(0, 0, 1.2);
                    c.jaw = 1.1;
                    c.fore = 0.9;
                    c.snap = 2.4;
                } else pant(c, in, age);
            }
            case "snare" -> {                                      // round on his hind feet, and the knot of tails goes out low past him
                c.lash = Math.sin(age * 0.9) * 2 * in;
                c.fore = 1 - 0.22 * in;
                c.jaw = 0.5 * in;
                c.snap = 1.6;
            }
            case "ambush" -> {
                c.fore = stage == 0 ? 1 - 0.6 * in : 1;
                c.hind = stage == 0 ? 1 - 0.6 * in : 1;
                c.jaw = stage == 0 ? 0.2 : 1;
                c.snap = 1.8;
            }
            case "lash" -> {
                double a = stage == 0 ? -40 * in : stage == 1 ? -40 + 90 * Gait.ease(t / 8) : 50 * in;
                c.swing = a * side;
                c.lash = (stage == 0 ? -3 * in : stage == 1 ? 6 : 1.5 * in) * side;
                c.glance = -a * side * 0.8;
                c.snap = 1.7;
            }
            case "sniff" -> {
                double nose = stage == 0 ? Gait.ease(t / 12) : 0.25;
                c.fore = stage == 0 ? 1 + 0.3 * Gait.ease((t - 6) / 12) * (1 - Gait.ease((t - 34) / 10)) : 1;
                c.head = new Vec3(0, 0.45 * nose, 0.95);
                c.nod = (24 + 9 * Math.sin(age * 1.1)) * nose;
                c.tilt = 12 * Math.sin(age * 0.12) * nose;
                c.jaw = 0.04;
                c.lash = Math.sin(age * 0.06);
            }
            case "eat" -> {
                c.fore = 1 - 0.18 * in;
                c.hind = 1 - 0.3 * in;
                c.head = new Vec3(Math.sin(age * 0.2) * 0.06, (-0.6 + 0.16 * Math.abs(Math.sin(age * 0.5))) * in, 1.0);
                c.nod = -34 * in;
                c.jaw = stage == 1 ? 0.15 + 0.35 * Math.abs(Math.sin(age * 0.5)) : 0.05;
                c.lash = Math.sin(age * 0.15) * 1.5 * in;
            }
            case "crosscut" -> {
                double k = t % DASH;
                if (stage == 1 && k >= 7 && k < 15) {
                    c.head = new Vec3(0, -0.3, 1.25);
                    c.glance = ((int) (t / DASH) % 2 == 0 ? 1 : -1) * (40 - (k - 7) * 10);
                    c.tilt = c.glance * 0.6;
                    c.roll = c.glance * 0.5;
                    c.swing = -c.glance * 0.6;
                    c.bound = 5;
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
            case "cuff" -> {                                      // the whole front goes round, one paw out
                double turn = (stage == 0 ? -80 * in : stage == 1 ? -80 + 165 * Gait.ease(t / 4) : 85 * in) * side;
                c.glance = turn;
                c.tilt = -turn * 0.4;
                c.fore = stage == 1 ? 0.9 : 1 + 0.22 * in;
                c.head = new Vec3(-turn / 80 * 0.4, -0.1, 1.05);
                c.jaw = 0.8 * in;
                c.paw[side > 0 ? 0 : 1] = stage == 2 ? 0 : 0.9 * in;
                c.rear = stage == 0 ? 0.55 * Gait.ease(t / 4) : stage == 1 ? 0.55 * (1 - Gait.ease(t / 3)) : 0;
                c.swing = stage == 0 ? 30 * in * side : 0;
                c.lash = -turn / 12;
                c.snap = 2.3;
            }
            case "bloom" -> {
                double up = stage == 0 ? Gait.ease(p) : stage == 1 ? 1 - Gait.ease(t / 3) : 0;
                c.fore = 0.95 + 0.75 * up - (stage == 0 ? 0 : 0.25 * in);
                c.hind = 1 - 0.3 * up;
                c.head = new Vec3(0, 0.6 * up - (stage == 0 ? 0 : 0.4 * in), 0.9);
                c.nod = 30 * up - (stage == 0 ? 0 : 20 * in);
                c.jaw = 0.9 * in;
                c.paw[0] = c.paw[1] = up;
                c.snap = 1.8;
            }
            case "snapside" -> c.lash = Math.sin(age) * 1.5;
            case "death" -> {
                double d = stage == 0 ? 0 : stage == 1 ? Gait.ease(p) : 1;
                if (stage == 0) shriek(c, 0.7 * in, age);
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

    private static void shriek(Gait.Cues c, double in, double age) {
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
