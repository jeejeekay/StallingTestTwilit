package IGoByJake.forlornfossil.earth;

import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * What can be seen of the Driftback round the edge of its own shell: a neck as long as a ship's mast with a head on it, four
 * flippers and a tail, each a chain or a pair of bones that is pulled where a move wants it and comes along late. All
 * places are from the middle of the deck, its head end toward +z.
 */
public final class TurtleBody {
    public static final int NECK = 10, TAIL = 9;
    /** Everything in here is worked out for a shell of this RIM; it stands so much smaller than that in the world. */
    public static final double SIZE = 0.74;
    /** How far out the edge of the shell is, how low the sea lies, and how long a neck bone and a tail bone are. */
    public static final double RIM = 17, SEA = -2.4, VERTEBRA = 1.95, BONE = 1.75;
    /** Its flippers are a good deal larger than the rest of it asks for. */
    private static final double FIN = 1.15, UPPER = 5 * FIN, PADDLE = 9.5 * FIN;
    private static final Vec3 NAPE = new Vec3(0, -2.6, RIM - 1.5), RUMP = new Vec3(0, -2.4, -RIM + 1);
    private static final Vec3[] SHOULDER = new Vec3[4];

    static {
        for (int i = 0; i < 4; i++) {
            double a = Math.toRadians(i < 2 ? 42 : 140) * (i % 2 == 0 ? 1 : -1);
            SHOULDER[i] = new Vec3(Math.sin(a) * (RIM - 0.8), -2.7, Math.cos(a) * (RIM - 0.8));
        }
    }

    public static Vec3 nape() {
        return NAPE.scale(SIZE);
    }

    public static Vec3 rump() {
        return RUMP.scale(SIZE);
    }

    public static final class Frame {
        public final Vec3[] neck = new Vec3[NECK + 1], tail = new Vec3[TAIL + 1], tip = new Vec3[4], elbow = new Vec3[4], hinge = new Vec3[4];
        public Vec3 headWay = new Vec3(0, 0, 1), headUp = new Vec3(0, 1, 0);
        public double jaw, shown;

        public Vec3 head() {
            return neck[NECK];
        }

        public void between(Frame a, Frame b, double t) {
            Vec3[][] x = {neck, tail, tip, elbow, hinge}, p = {a.neck, a.tail, a.tip, a.elbow, a.hinge}, q = {b.neck, b.tail, b.tip, b.elbow, b.hinge};
            for (int i = 0; i < x.length; i++) for (int j = 0; j < x[i].length; j++) x[i][j] = p[i][j].lerp(q[i][j], t);
            headWay = a.headWay.lerp(b.headWay, t).normalize();
            headUp = a.headUp.lerp(b.headUp, t).normalize();
            jaw = Mth.lerp(t, a.jaw, b.jaw);
            shown = Mth.lerp(t, a.shown, b.shown);
        }
    }

    public final Frame now = new Frame(), before = new Frame();
    private Vec3 headAt, headV = Vec3.ZERO, headWay = new Vec3(0, 0, 1);
    private final Vec3[] tipV = {Vec3.ZERO, Vec3.ZERO, Vec3.ZERO, Vec3.ZERO};
    private double tailTurn, tailV, tailHigh = -3;
    // what the move wants
    private Vec3 want, look;
    private double jaw, snap, tilt, sweep, high, tailSnap;
    private final Vec3[] tips = new Vec3[4];
    private final double[] haste = new double[4];

    public boolean ready() {
        return before.neck[0] != null;
    }

    private static Vec3 v(double x, double y, double z) {
        return new Vec3(x, y, z);
    }

    private static double mix(double a, double b, double t) {
        return a + (b - a) * t;
    }

    /** How far round the jet has gone at this tick, from -1 to 1 and back to -1. */
    public static double sweeps(double t) {
        return t < JET ? mix(-1, 1, Gait.ease(t / JET)) : t < JET + 10 ? 1 : mix(1, -1, Gait.ease((t - JET - 10) / JET));
    }

    public static final int JET = 24;

    /** Which flipper is nearest to this place. */
    public static int nearest(Vec3 at) {
        at = at.scale(1 / SIZE);
        int best = 0;
        for (int i = 1; i < 4; i++) if (SHOULDER[i].distanceToSqr(at) < SHOULDER[best].distanceToSqr(at)) best = i;
        return best;
    }

    /** Where that flipper comes down. */
    public static Vec3 slap(int i) {
        return down(i).scale(SIZE);
    }

    private static Vec3 down(int i) {
        return SHOULDER[i].multiply(1, 0, 1).normalize().scale(0.8).add(0, 0.5, 0);
    }

    /** The middle of it, when it lies there. */
    public static Vec3 palm(int i) {
        return SHOULDER[i].multiply(1, 0, 1).normalize().scale(6.6 * SIZE);
    }

    /** Ticks of one slap in a round of them, and into it at which it lands. */
    public static final int SLAP = 24, LANDS = 15;
    /** While one flipper lies on the deck the others go on: when the first of them comes down, and how long to the next. */
    public static final int FIRST = 34, NEXT = 30;
    /** How long a rake is on its way from one side to the other, and how far round, in degrees. */
    public static final int RAKES = 30;
    private static final double WIDE = 52;

    /** Which one that is: one that still can, from the other side first. -1 = none is left. */
    public static int helper(int lost, int i, int k) {
        int[] all = {i ^ 1, i ^ 3, i ^ 2};
        for (int q = 0; q < 3; q++) if ((lost >> all[(k + q) % 3] & 1) == 0) return all[(k + q) % 3];
        return -1;
    }

    /** Where the end of a flipper is that lies on the deck and has swung round its shoulder as far as this (-1 to 1). */
    private static Vec3 swung(int i, double a) {
        Vec3 d = down(i).subtract(SHOULDER[i]).multiply(1, 0, 1);
        return SHOULDER[i].multiply(1, 0, 1).add(d.yRot((float) Math.toRadians(WIDE * a))).add(0, 0.35, 0);
    }

    public static Vec3 shoulder(int i) {
        return SHOULDER[i].multiply(1, 0, 1).scale(SIZE);
    }

    /** Which way a rake looks from the shoulder, and how far it reaches. */
    public static Vec3 rakes(int i) {
        return down(i).subtract(SHOULDER[i]).multiply(1, 0, 1).scale(SIZE);
    }

    /** The one whose turn it is in a round of them. */
    public static int drums(int lost, int side, int k) {
        int[] all = {side & 3, side & 3 ^ 1, side & 3 ^ 3, side & 3 ^ 2};
        for (int q = 0; q < 4; q++) if ((lost >> all[(k + q) % 4] & 1) == 0) return all[(k + q) % 4];
        return 0;
    }

    /** Where two flippers of a pair meet. */
    public static Vec3 claps(int i) {
        return new Vec3(0, 0, i < 2 ? 4 : -4.4).scale(SIZE);
    }

    /**
     * @param spot where the move is aimed; prey where the one it is after is; side which way or which flipper; lost what of it has had enough, one bit each: four flippers, tail
     */
    public void pose(String move, int stage, double t, double n, boolean asleep, Vec3 spot, Vec3 prey, int side, int lost, double age) {
        spot = spot.scale(1 / SIZE);
        prey = prey.scale(1 / SIZE);
        double p = Mth.clamp(t / Math.max(1, n), 0, 1), in = stage == 0 ? Gait.ease(p) : stage == 1 ? 1 : 1 - Gait.ease(p);
        jaw = 0.06;
        snap = 1;
        tilt = 5 * Math.sin(age * 0.03);
        sweep = 24 * Math.sin(age * 0.025);
        high = -3.4;
        tailSnap = 1;
        for (int i = 0; i < 4; i++) {                              // sculling
            double a = age * 0.045 + i * 1.7;
            tips[i] = SHOULDER[i].add(SHOULDER[i].multiply(1, 0, 1).normalize().scale(9.5)).add(1.5 * Math.sin(a), -1.2 + 1.3 * Math.cos(a), (i < 2 ? -3.2 : 1) + 1.8 * Math.sin(a));
            haste[i] = 0.35;
        }
        Vec3 way = prey.subtract(v(0, 0, RIM)).multiply(1, 0, 1);
        double lead = Mth.clamp(prey.x * 0.7, -10, 10);
        want = v(lead + 2.4 * Math.sin(age * 0.021), 5.4 + 0.7 * Math.sin(age * 0.05), RIM + 3.2);
        look = prey.add(0, 0.8, 0);
        if (asleep) {
            want = v(0, -9, RIM + 4);
            look = v(0, -9, RIM + 14);
            sweep = 0;
            high = -9;
            for (int i = 0; i < 4; i++) tips[i] = SHOULDER[i].add(SHOULDER[i].multiply(1, 0, 1).normalize().scale(4)).add(0, -9, 0);
            return;
        }
        switch (move) {
            case "wake" -> {
                double up = stage == 0 ? 0 : 1;
                want = v(0, mix(-9, 9.5, up), RIM + 4);
                look = up > 0 ? v(0, 7, 0) : v(0, -9, RIM + 14);
                jaw = stage == 1 && t > 16 ? 1 : 0.06;
                snap = 0.6;
                high = -4;
            }
            case "snap" -> {
                Vec3 d = NAPE.subtract(spot).multiply(1, 0, 1).normalize();
                if (stage == 0) {
                    want = spot.add(d.scale(6.5)).add(0, mix(5.4, 7.2, in), 0);
                    look = spot;
                    jaw = 0.75 * in;
                    snap = 1.2;
                } else if (stage == 1) {
                    want = spot.add(d.scale(1.5)).add(0, 1.0, 0);
                    look = spot.add(d.scale(-3)).add(0, 0.2, 0);
                    jaw = t < 3 ? 1.1 : 0;
                    snap = 3.4;
                } else {                                            // chin on the deck, working itself loose
                    want = spot.add(d.scale(1.7)).add(0.25 * Math.sin(age * 0.5), 0.95 + 0.12 * Math.sin(age * 0.37), 0);
                    look = spot.add(d.scale(-4)).add(0.8 * Math.sin(age * 0.23), 0.3, 0);
                    jaw = 0.15 + 0.12 * Math.sin(age * 0.5);
                    if (p > 0.82) want = want.add(d.scale(5)).add(0, 4.4, 0);
                }
            }
            case "daze" -> {                                        // that hurt: up it goes, and down on the deck, and there it lies
                if (stage == 0) {
                    want = v(2, 13, RIM - 5);
                    look = v(6, 22, 0);
                    jaw = 1.1;
                    snap = 2.4;
                } else {
                    double k = stage == 2 ? 1 - in : 0;
                    want = v(1.5 + 0.2 * Math.sin(age * 0.1), 0.95 + 5 * k, 6.2 + 7 * k);
                    look = want.add(-3 + 0.7 * Math.sin(age * 0.08), -0.1 + k, -6);
                    jaw = 0.4 + 0.1 * Math.sin(age * 0.2);
                    tilt = -26 * (1 - k);
                    snap = stage == 1 ? 2.6 : 1;
                }
                high = -5;
            }
            case "flip", "tide" -> {                                // shoulders up, everything pressed down
                want = want.add(0, 4.2 * in, -1.5 * in);
                jaw = 0.55 * in;
                tilt = 9 * Math.sin(age * 0.5) * in;
                snap = 1.6;
                for (int i = 0; i < 4; i++) {
                    tips[i] = tips[i].add(0, mix(2.6, -3.4, in), 0);
                    haste[i] = 1.6;
                }
            }
            case "flood" -> {                                       // stretches right up over the deck and lets it all out
                want = v(spot.x * 0.55, mix(5.4, 12.5, in), mix(RIM + 3.2, Math.min(8.5, spot.z * 0.5 + 7), in));
                look = spot;
                jaw = stage == 1 ? 1.15 : 0.8 * in;
                snap = 1.5;
            }
            case "jet" -> {
                double a = stage == 0 ? -1 : stage == 1 ? sweeps(t) : -1;                // across, and back
                want = v(-side * 7 * a * 0.6, mix(5.4, 2.6, in), RIM + 1.5);
                look = v(side * 15 * a, 0.4, -4);
                jaw = 0.9 * in;
                snap = 1.6;
            }
            case "slam" -> {
                int i = side & 3;
                Vec3 o = SHOULDER[i].multiply(1, 0, 1).normalize();
                tips[i] = stage == 0 ? o.scale(mix(24, 17, in)).add(0, mix(-3, 11, in), 0) : down(i).add(o.scale(0.35 * Math.sin(age * 0.35))).add(0, 0.12 * Math.max(0, Math.sin(age * 0.5)), 0);
                haste[i] = stage == 1 ? 3.4 : stage == 0 ? 0.9 : 0.6;
                if (stage == 2) tips[i] = o.scale(22).add(0, 1, 0);
                if (stage == 1) for (int k = 0; k < 4; k++) {       // and meanwhile the others
                    double q = t - FIRST - k * NEXT;
                    int h = helper(lost, i, k);
                    if (h < 0 || q < -19 || q > 5) continue;
                    tips[h] = q < -3 ? SHOULDER[h].multiply(1, 0, 1).normalize().scale(18).add(0, 9.5, 0) : down(h);
                    haste[h] = q < -3 ? 1.3 : 3.6;
                }
                want = want.add(0, 1, 0);
            }
            case "clap" -> {                                        // a pair of them, from both sides, flat of the hand to flat of the hand
                for (int s = 0; s < 2; s++) {
                    int i = (side & 2) + s;
                    double x = s == 0 ? 1 : -1, z = i < 2 ? 4 : -4.4;
                    tips[i] = stage == 0 ? v(x * 16, mix(-1, 6.5, in), z * 1.3) : stage == 1 ? v(x * mix(16, 0.9, Mth.clamp(t / 5, 0, 1)), 0.5, z) : v(x * 20, 0, z * 1.4);
                    haste[i] = stage == 1 ? 3.6 : 1;
                }
                want = want.add(0, 1.6, 0);
                jaw = 0.4 * in;
            }
            case "rake" -> {                                        // laid on the deck at one side of itself and drawn across to the other
                int i = side & 3;
                double a = (side & 4) == 0 ? 1 : -1;
                tips[i] = stage == 0 ? swung(i, -a).add(0, 7.5 * (1 - Math.max(0, p - 0.8) * 5), 0) : swung(i, stage == 1 ? a * mix(-1, 1, Gait.ease(Mth.clamp((t - 3) / RAKES, 0, 1))) : a).add(0, stage == 2 ? 5 * (1 - in) : 0, 0);
                haste[i] = stage == 0 ? 1.6 : 3.4;
            }
            case "pound" -> {                                       // the tail, up over its own back and down the middle of it
                sweep = 180;
                high = stage == 0 ? mix(-3.4, 12, in) : stage == 1 ? 0.75 + 0.1 * Math.max(0, Math.sin(age * 0.4)) : mix(-3.4, 0.75, in);
                tailSnap = stage == 1 ? 3 : 1.6;
                want = want.add(0, 1.5, 0);
            }
            case "drum" -> {                                        // one after the other, round the deck
                int k = (int) (t / SLAP), q = (int) (t % SLAP);
                if (stage == 1) {
                    int i = drums(lost, side, k);
                    Vec3 o = SHOULDER[i].multiply(1, 0, 1).normalize();
                    tips[i] = q < LANDS - 3 ? o.scale(17).add(0, 9, 0) : down(i);
                    haste[i] = q < LANDS - 3 ? 1.5 : 3.6;
                }
                want = want.add(0, 1.5, 0);
                jaw = 0.4;
            }
            case "lash" -> {
                double a = stage == 0 ? -84 * in : stage == 1 ? mix(-84, 84, Gait.ease(t / 20)) : 84 * in;
                sweep = 180 + side * a;
                high = stage == 0 ? mix(-3.4, 3.4, in) : stage == 1 ? 0.75 : mix(-3.4, 2.4, in);
                tailSnap = stage == 1 ? 2.6 : 1.4;
            }
            case "boarders" -> {
                want = want.add(0, 1.6 * in, 0);
                jaw = 0.5 * in;
                tilt = 12 * Math.sin(age * 0.3) * in;
            }
            case "roll" -> {
                double a = stage == 1 ? Math.sin(p * Math.PI * 2) : 0;
                want = want.add(side * 6 * a, 0, 0);
                tilt = side * 24 * a;
                for (int i = 0; i < 4; i++) tips[i] = tips[i].add(0, (i % 2 == 0 ? 1 : -1) * side * 5 * a, 0);
            }
            case "breach" -> {
                double up = stage == 0 ? -2.5 * in : stage == 1 ? 5 * Math.sin(Math.min(1, t / 34) * Math.PI) : 0;
                want = want.add(0, up * 1.4, 0);
                look = v(0, 4 + up * 3, 60);
                jaw = stage == 1 ? 0.9 : 0.1;
                for (int i = 0; i < 4; i++) {
                    tips[i] = tips[i].add(0, up * 2, 0);
                    haste[i] = 1.2;
                }
            }
            case "death" -> {
                double d = stage == 0 ? 0 : 1;
                want = stage == 0 ? v(3 * Math.sin(t * 0.3), 9, RIM - 2) : v(2 * side, 0.9, 6.5);
                look = stage == 0 ? v(0, 16, -4) : want.add(side * 3, -0.1, -6);
                jaw = stage == 0 ? 1 : 0.35;
                tilt = side * 34 * d;
                high = -5 * d - 3;
                for (int i = 0; i < 4; i++) tips[i] = tips[i].add(0, -3 * d, 0);
            }
            default -> {
            }
        }
        for (int i = 0; i < 4; i++) if ((lost >> i & 1) != 0) {     // that one has had enough: it hangs in the water
            tips[i] = SHOULDER[i].add(SHOULDER[i].multiply(1, 0, 1).normalize().scale(8)).add(0.8 * Math.sin(age * 0.02 + i), -8, 0);
            haste[i] = 0.5;
        }
        if ((lost & 16) != 0) {
            high = -9;
            sweep *= 0.2;
        }
    }

    /** One tick of it, round this middle. */
    public void tick(Vec3 c, boolean shown) {
        boolean fresh = now.neck[0] == null;
        if (!fresh) before.between(now, now, 0);
        if (fresh) headAt = want;
        double k = 0.045 * snap;                                    // a head that weighs as much as a house, on a spring
        headV = headV.scale(Mth.clamp(0.8 - 0.09 * snap, 0.4, 0.8)).add(want.subtract(headAt).scale(k));
        if (headV.length() > 0.9 * snap + 0.35) headV = headV.normalize().scale(0.9 * snap + 0.35);
        headAt = headAt.add(headV);
        Vec3 reach = headAt.subtract(NAPE);
        double most = VERTEBRA * NECK * 0.97;
        if (reach.length() > most) headAt = NAPE.add(reach.normalize().scale(most));
        Vec3 w = look.subtract(headAt);
        w = w.lengthSqr() < 0.01 ? v(0, 0, -1) : w.normalize();
        headWay = fresh ? w : headWay.lerp(w, Math.min(0.8, 0.12 * snap));
        headWay = headWay.lengthSqr() < 1.0E-3 ? w : headWay.normalize();
        // the neck: up out of the water, over, and down behind the head
        Vec3 out = v(0, 0.35, 1), back = headAt.subtract(headWay.scale(4.5)).add(0, 1.6, 0), one = NAPE.add(out.scale(Mth.clamp(9 - reach.length() * 0.2, 4, 8))).add(0, Math.max(1.2, 5 - reach.length() * 0.1), 0);
        for (int i = 0; i <= NECK; i++) {
            double q = i / (double) NECK, r = 1 - q;
            now.neck[i] = c.add(NAPE.scale(r * r * r).add(one.scale(3 * r * r * q)).add(back.scale(3 * r * q * q)).add(headAt.scale(q * q * q)).scale(SIZE));
        }
        now.headWay = headWay;
        Vec3 l = v(0, 1, 0).cross(headWay);
        l = l.lengthSqr() < 1.0E-3 ? v(1, 0, 0) : l.normalize();
        Vec3 u = headWay.cross(l).normalize();
        double a = Math.toRadians(tilt);
        now.headUp = u.scale(Math.cos(a)).add(l.scale(Math.sin(a))).normalize();
        now.jaw = fresh ? jaw : Mth.lerp(0.4, now.jaw, jaw);
        now.shown = fresh ? shown ? 1 : 0 : Mth.lerp(0.06, now.shown, shown ? 1 : 0);
        for (int i = 0; i < 4; i++) {
            Vec3 at = fresh ? tips[i] : now.tip[i].subtract(c).scale(1 / SIZE);
            tipV[i] = fresh ? Vec3.ZERO : tipV[i].scale(Mth.clamp(0.78 - 0.1 * haste[i], 0.35, 0.8)).add(tips[i].subtract(at).scale(0.09 * haste[i]));
            at = at.add(tipV[i]);
            double over = Gait.ease(Mth.clamp((RIM + 1 - at.horizontalDistance()) / 7, 0, 1));
            Vec3 s = SHOULDER[i].add(0, 4.1 * over, 0), d = at.subtract(s);      // over the rim, not through it
            if (d.length() > (UPPER + PADDLE) * 0.97) at = s.add(d.normalize().scale((UPPER + PADDLE) * 0.97));
            else if (d.length() < PADDLE - UPPER + 0.6) at = s.add(d.normalize().scale(PADDLE - UPPER + 0.6));
            now.hinge[i] = c.add(s.scale(SIZE));
            now.tip[i] = c.add(at.scale(SIZE));
            now.elbow[i] = c.add(bend(i, s, at, over).scale(SIZE));
        }
        tailV = tailV * 0.72 + Mth.wrapDegrees(sweep - tailTurn) * 0.055 * tailSnap;
        tailTurn = fresh ? sweep : tailTurn + tailV;
        tailHigh = fresh ? high : Mth.lerp(0.14 * tailSnap, tailHigh, high);
        for (int i = 0; i <= TAIL; i++) {                           // a whip: the end of it still going the old way
            double q = i / (double) TAIL, b = Math.toRadians(180 + tailTurn - tailV * 3.4 * q * q);
            now.tail[i] = c.add(RUMP.add(-Math.sin(b) * BONE * i, mix(0, tailHigh - RUMP.y, Math.min(1, q * 2.6)) + 0.25 * Math.sin(q * 5 + tailTurn * 0.06), Math.cos(b) * BONE * i).scale(SIZE));
        }
        if (fresh) before.between(now, now, 0);
    }

    /** Which side of a flipper is its back when it points this way. It hinges on the edge of the shell, so that goes round with it and never jumps. */
    private static Vec3 back(int i, Vec3 way) {
        Vec3 o = SHOULDER[i].multiply(1, 0, 1).normalize(), hinge = o.cross(v(0, 1, 0)), n = way.cross(hinge).scale(-1);
        return n.lengthSqr() < 1.0E-3 ? v(0, 1, 0) : n.normalize();
    }

    private static Vec3 bend(int i, Vec3 a, Vec3 b, double over) {
        Vec3 d = b.subtract(a);
        double l = Math.max(0.1, d.length());
        d = d.scale(1 / l);
        double along = Mth.clamp((UPPER * UPPER - PADDLE * PADDLE + l * l) / (2 * l), -UPPER, UPPER), off = Math.sqrt(Math.max(0, UPPER * UPPER - along * along));
        Vec3 n = back(i, d).scale(1 - over).add(Pieces.square(d, v(0, 1, 0)).scale(over)).add(SHOULDER[i].multiply(1, 0, 1).normalize().scale(0.05));      // across the deck its elbow is up, not in the shell
        return a.add(d.scale(along)).add(Pieces.square(d, n).scale(off));
    }

    /** How big its pieces are drawn, against how they were made. */
    private static final double BIG = 2, K = BIG * SIZE;

    public static void place(Frame f, Vec3 c, double age, double glow, Pieces.Sink out) {
        Vec3 back = v(0, -1, 0.35);                                  // starts under water with its keel up, comes over, and so has it on top at the head
        for (int i = 0; i < NECK; i++) {
            Vec3 a = f.neck[i], d = f.neck[i + 1].subtract(a);
            double l = Math.max(0.1, d.length());
            d = d.scale(1 / l);
            back = Pieces.square(d, back);
            Vec3 up = Pieces.square(d, back.lerp(f.headUp, 0.6 * Gait.ease((i + 0.5) / NECK - 0.3)));
            out.piece("neck", a, d, up, K * (1.08 - 0.035 * i), BIG * l / VERTEBRA * 1.08, glow);
        }
        Vec3 w = f.headWay, u = f.headUp, h = f.head();
        out.piece("head", h, w, u, K, K, glow);
        double open = f.jaw * 0.62;
        Vec3 jw = w.scale(Math.cos(open)).subtract(u.scale(Math.sin(open))), ju = u.scale(Math.cos(open)).add(w.scale(Math.sin(open)));
        Vec3 hinge = h.add(u.scale(-0.62 * SIZE)).add(w.scale(-0.7 * SIZE));
        out.piece("jaw", hinge, jw, ju, K, K, glow);
        for (int i = 0; i < 4; i++) {
            Vec3 s = f.hinge[i], way = f.tip[i].subtract(f.elbow[i]).normalize(), arm = f.elbow[i].subtract(s).normalize();
            Pieces.bone("flipper_arm", s, f.elbow[i], back(i, arm), UPPER / BIG, K * FIN, glow, out);
            out.piece(i % 2 == 0 ? "flipper_l" : "flipper_r", f.elbow[i], way, Pieces.square(way, back(i, way)), K * FIN, K * FIN, glow);
        }
        for (int i = 0; i < TAIL; i++) {
            Vec3 a = f.tail[i], d = f.tail[i + 1].subtract(a);
            double l = Math.max(0.1, d.length());
            d = d.scale(1 / l);
            out.piece(i == TAIL - 1 ? "tail_tip" : "tail", a, d, Pieces.square(d, v(0, 1, 0)), K * (1 - 0.075 * i), BIG * l / BONE * 1.08, glow);
        }
        // the edge of the shell, once it has stopped pretending
        if (f.shown > 0.02) for (int i = 0; i < 18; i++) {
            double a = Math.PI * 2 * (i + 0.5) / 18, rise = Math.min(1, f.shown * 1.6 - 0.03 * (i % 6));
            if (rise <= 0) continue;
            Vec3 o = v(Math.sin(a), 0, Math.cos(a)), way = o.add(0, -0.42, 0).normalize();
            out.piece(i % 3 == 1 ? "scute_horn" : "scute", c.add(o.scale((RIM - 1.6) * SIZE)).add(0, (-1.5 - 2.4 * (1 - rise)) * SIZE, 0), way, Pieces.square(way, v(0, 1, 0)), K, K, glow);
        }
    }
}
