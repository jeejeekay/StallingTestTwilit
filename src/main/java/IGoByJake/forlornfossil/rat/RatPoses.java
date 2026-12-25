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
    /** His three leaps, how long he is in the air for each, and one bound of the last. */
    public static final int POUNCE = 0, FLOP = 1, BOUNDS = 2, HOP = 7;
    public static final int[] FLIES = {12, 21, 26};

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
            case "shed" -> shriek(c, in, age);
            case "leap" -> {
                if (side == FLOP) flop(c, stage, t, p, in, age);
                else if (stage == 0) {                             // like a cat before it goes: flat, chin on the floor, and then the hind end cannot wait
                    double low = Gait.ease(t / 8), wriggle = Gait.ease((t - 8) / 5) * (side == POUNCE ? 1 : 0.4);
                    crouch(c, 1.35 * low);
                    c.hind = 1 - 0.1 * low + 0.07 * Math.abs(Math.sin(t * 1.5)) * wriggle;
                    c.swing = Math.sin(t * 1.5) * 26 * wriggle;
                    c.roll = Math.sin(t * 1.5 + 0.6) * 9 * wriggle;
                    c.lash = Math.sin(t * 1.5 + 1) * 4.5 * wriggle;
                    c.tilt = Math.sin(t * 0.7) * 10 * low;
                    c.head = new Vec3(0, -0.45 * low, 1.1);
                    if (side == BOUNDS) c.glance = 34 * Math.sin(t * 0.55) * low;      // this way? that way?
                } else if (stage == 1) {
                    boolean hops = side == BOUNDS && t < HOP * 2;
                    double q = hops ? t % HOP / HOP : side == BOUNDS ? (t - HOP * 2) / (FLIES[BOUNDS] - HOP * 2.0) : t / FLIES[POUNCE];
                    c.air = true;
                    c.stretch = q < 0.5 ? 1.35 : 1.35 - 2.9 * Gait.ease((q - 0.5) / 0.5);      // long going up, all four feet first coming down
                    c.lash = 4 * Math.sin(q * 6);
                    c.roll = hops ? (t < HOP ? 16 : -16) * Math.sin(q * Math.PI) : 0;
                    c.swing = hops ? c.roll : 0;
                    c.head = new Vec3(0, 0.1, 1.25);
                    c.nod = -10 - 34 * q;
                    c.jaw = hops ? 0.4 : 1;
                    c.snap = 2;
                } else {                                           // lands on his hands, and his hind end comes round past him
                    double skid = 1 - Gait.ease(p);
                    crouch(c, 0.95 * skid);
                    c.fore = 1 - 0.5 * skid;
                    c.swing = 42 * Math.sin(Math.min(1, p * 2.2) * Math.PI) ;
                    c.glance = -30 * skid;
                    c.tilt = 14 * Math.sin(t * 1.3) * skid;
                    c.jaw = 0.7 * skid;
                    c.lash = -5 * skid;
                    c.snap = 1.7;
                }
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
            case "dazed" -> {                                      // sits down on it, and his head goes round
                double w = Math.sin(age * 0.17) * in;
                c.fore = 1 - 0.14 * in;
                c.hind = 1 - 0.52 * in;
                c.roll = 7 * w;
                c.head = new Vec3(0.28 * w, 0.12 * Math.cos(age * 0.17) * in, 0.95);
                c.tilt = 22 * w;
                c.nod = -14 * in + 8 * Math.cos(age * 0.17) * in;
                c.jaw = 0.4 * in;
                c.lash = w;
            }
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

    /** Up on his hind feet with his arms out, a moment to enjoy it, and then all of his weight; and then there is getting up again. */
    private static void flop(Gait.Cues c, int stage, double t, double p, double in, double age) {
        if (stage == 0) {
            double up = Gait.ease((t - 3) / 10), sink = Gait.ease((t - 18) / 5);
            c.rear = 0.95 * up * (1 - 0.35 * sink);
            c.hind = 1 - 0.3 * sink;
            c.head = new Vec3(Math.sin(t * 0.5) * 0.15 * up, 0.5 * up, 0.8);
            c.nod = 34 * up;
            c.tilt = 12 * Math.sin(t * 0.5) * up;
            c.jaw = 0.5 * up;
            c.paw[0] = c.paw[1] = 0.8 * up + 0.3 * Math.sin(t * 0.9) * up;
            c.lash = 2.5 * Math.sin(t * 0.6);
            c.snap = 1.5;
        } else if (stage == 1) {
            double q = t / FLIES[FLOP];
            c.air = true;
            c.stretch = q < 0.75 ? 1.5 : 1.7;                       // everything out to all sides, all the way down
            c.roll = 9 * Math.sin(t * 0.8);
            c.paw[0] = c.paw[1] = 0.9;
            c.head = new Vec3(0, 0.45 - 0.5 * q, 1.1);
            c.nod = 30 - 50 * q;
            c.jaw = 1.1;
            c.lash = 5 * Math.sin(t * 0.7);
            c.snap = 1.6;
        } else {
            double flat = 1 - Gait.ease((t - 8) / 6), shakes = Mth.clamp((t - 12) / 3, 0, 1) * (1 - Mth.clamp((t - 17) / 3, 0, 1));
            c.fore = 1 - 0.72 * flat;
            c.hind = 1 - 0.74 * flat;
            c.head = new Vec3(0, -0.55 * flat, 1.15);
            c.nod = -10 * flat;
            c.roll = 15 * Math.sin(age * 1.5) * shakes;             // like a wet dog
            c.tilt = 30 * Math.sin(age * 1.5 + 1) * shakes;
            c.lash = 5 * Math.sin(age * 1.5 + 2) * shakes;
            c.jaw = 0.5 * flat;
            c.snap = 2.6;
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
