package IGoByJake.forlornfossil.mars;

import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.body.Strider;
import IGoByJake.forlornfossil.body.Turning;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** How the Hoodoo Strider holds itself in every move, and where its pieces go. Plain maths; arm 0 is its neck. */
final class StriderBody {
    private StriderBody() {
    }

    static void pose(Strider s, String move, int stage, double t, double n, boolean asleep, int side, double age) {
        Strider.Cues c = s.cues;
        c.rest();
        double p = n <= 1 ? 1 : t / n, in = Gait.ease(p * 1.3), out = 1 - Gait.ease(p);
        // walking: the neck in an S, pumping with every step
        c.hand[0] = new Vec3(0, 2.3, 1.5 + 0.25 * Math.sin(age * 0.17));
        if (asleep) {                                            // folded down on itself: one more rock among the rocks
            c.height = 0.3;
            c.hand[0] = new Vec3(0.3, 0.7, -0.6);
            c.nod = -30;
            c.glance = 150;
            return;
        }
        switch (move) {
            case "wake" -> {
                double k = stage == 0 ? 0.3 + 0.25 * in : stage == 1 ? Mth.lerp(in, 0.55, 1.04) : 1;
                c.height = k;
                c.hand[0] = stage == 0 ? new Vec3(0.3, 0.8 + in, -0.4) : new Vec3(0, 2.6 + (stage == 2 ? 0.8 * out : 0), 1);
                c.glance = stage == 0 ? 150 * (1 - in) : 0;
                c.nod = stage == 2 ? 40 * out : 0;
                c.jaw = stage == 2 ? 0.9 * out : 0;
            }
            case "stab", "jab" -> {                                       // drawn back, still; then all of it at once
                boolean down = stage == 1 && t < 5 || stage == 2;
                c.pitch = stage == 0 ? 12 * in : down ? -40 * (stage == 2 ? out : 1) : -12;
                c.height = stage == 0 ? 0.96 : down ? Mth.lerp(stage == 2 ? p : 0, 0.74, 1) : 0.88;
                c.hand[0] = stage == 0 ? new Vec3(0, 1.5 + 0.6 * in, 0.7 - 1.1 * in) : down ? new Vec3(0, -1.6 * (stage == 2 ? out : 1), 3.4) : new Vec3(0, 1.3, 0.6);
                c.nod = stage == 0 ? -25 : -66;
                c.jaw = 0;
                c.snap = stage == 1 ? 3 : 1;
                c.handSnap = stage == 1 ? 5 : 1.3;
            }
            case "stuck" -> {
                double heave = Math.sin(t * 0.9) * (stage == 1 ? 1 : 0.2);
                c.pitch = -42 + 4 * heave;
                c.height = 0.72 + 0.03 * heave;
                c.hand[0] = new Vec3(0.15 * heave, -1.7, 3.3);
                c.nod = -70;
                c.handSnap = 4;
                c.roll = 5 * heave;
            }
            case "stomp", "dance" -> {
                int leg = side > 0 ? 0 : 1;
                if (move.equals("dance") && stage == 1) leg = (int) (t / 16) % 2;
                double u = move.equals("dance") && stage == 1 ? t % 16 : stage == 0 ? t : 99, up = Gait.ease(u / (move.equals("dance") ? 9 : 16));
                boolean high = stage == 0 || move.equals("dance") && stage == 1 && u < 11;
                if (high) c.foot[leg] = new Vec3((leg == 0 ? 0.3 : -0.3) * up, -7 * s.tall + (move.equals("dance") ? 3.2 : 4.4) * s.tall * up, 2.4 * up * s.tall);
                c.shift = new Vec3((leg == 0 ? -0.5 : 0.5) * (high ? up : 0), 0, 0);
                c.roll = (leg == 0 ? 9 : -9) * (high ? up : 0);
                c.hand[0] = new Vec3(leg == 0 ? -0.5 : 0.5, 2.5, 1.2);
                c.nod = -20;
                c.snap = high ? 1.2 : 2.6;
            }
            case "sweep" -> {
                int leg = side > 0 ? 0 : 1;
                double a = stage == 0 ? -1.1 * in : stage == 1 ? -1.1 + 2.5 * Gait.ease(t / 9) : 1.4 * out;
                if (stage < 2) c.foot[leg] = new Vec3(Math.sin(a) * 4.2 * -side * s.tall, -6.4 * s.tall, Math.cos(a) * 4.4 * s.tall);
                c.twist = -28 * a * side;
                c.roll = 10 * side;
                c.hand[0] = new Vec3(0, 2, -0.4);
                c.snap = 2.2;
            }
            case "fling" -> {
                double u = stage == 0 ? 0 : t % 22, dip = stage == 0 ? in : stage == 1 ? 1 - Gait.ease((u - 2) / 6) + Gait.ease((u - 15) / 6) : 0;
                c.pitch = -36 * dip + (stage == 1 && u > 4 && u < 14 ? 14 : 0);
                c.height = 1 - 0.24 * dip;
                c.hand[0] = new Vec3(0, Mth.lerp(dip, 2.9, -1.6), Mth.lerp(dip, 0.7, 3));
                c.nod = Mth.lerp(dip, 38, -60);
                c.jaw = 0.5;
                c.handSnap = 3;
                c.snap = 1.8;
            }
            case "gust" -> {
                double beat = stage == 1 ? Math.sin(t * 0.55) : 0;
                c.pitch = stage == 0 ? 16 * in : 10 + 8 * beat;
                c.height = 1.03;
                c.hand[0] = new Vec3(0, 1.8, -0.2);
                c.nod = 8;
                c.jaw = stage == 1 ? 0.7 : 0;
            }
            case "leap" -> {
                if (stage == 0) c.height = 1 - 0.4 * in;
                c.air = stage == 1;
                c.pitch = stage == 1 ? 14 * Math.cos(Math.PI * p) : 0;
                if (stage == 2) c.height = 0.66 + 0.34 * p;
                c.hand[0] = new Vec3(0, stage == 1 ? 2.6 : 1.4, 1.6);
                c.snap = 1.8;
            }
            case "wail" -> {
                c.pitch = 18 * (stage == 2 ? out : in);
                c.hand[0] = new Vec3(0.2 * Math.sin(age * 0.9), 3.6, 0.5);
                c.nod = 72 * (stage == 2 ? out : in);
                c.jaw = stage == 1 ? 1 : 0.2;
                c.handSnap = 2;
            }
            case "harry" -> {
                double u = t % 9;
                c.height = 0.9;
                c.pitch = -14;
                boolean peck = stage == 1 && u < 3;
                c.hand[0] = peck ? new Vec3(0, -0.9, 3.5) : new Vec3(0, 1.5, 1);
                c.nod = peck ? -48 : -8;
                c.handSnap = 5;
            }
            case "topple", "death" -> {
                double k = stage == 0 ? Gait.ease(p) : stage == 1 ? 1 : move.equals("death") ? 1 : out, thrash = stage == 1 && move.equals("topple") ? Math.sin(age * 0.55) : 0;
                c.height = Mth.lerp(k, 1, 0.24 / Math.max(0.4, s.tall));
                c.roll = 24 * side * k + 5 * thrash;
                c.pitch = -14 * k;
                c.hand[0] = new Vec3(0.8 * side * k + 0.5 * thrash, Mth.lerp(k, 2.3, -0.35 + 0.25 * thrash), Mth.lerp(k, 1.5, 3.2));
                c.nod = -10 * k + 12 * thrash;
                c.tilt = 30 * side * k;
                c.jaw = 0.25 + 0.3 * Math.max(0, thrash);
                c.snap = stage == 0 ? 2 : 1;
            }
            default -> {
            }
        }
    }

    /** @param spread how far its wings are open, 0 to 1; dust = how much of its legs is left, for each leg */
    static void place(Strider.Frame f, double tall, double spread, double beat, double age, double glow, Pieces.Sink out) {
        Vec3 l = f.left(), w = f.way, u = f.up;
        out.piece("trunk", f.body, w, u, 1, 1, glow);
        Vec3 rump = f.at(0, 0.15, -1.5);
        for (int i = -1; i <= 1; i++) {
            Vec3 way = w.scale(-1).add(l.scale(i * 0.28)).add(u.scale(-0.22 + 0.05 * Math.sin(age * 0.13 + i))).normalize();
            out.piece("plume", rump, way, Pieces.square(way, u), 1, 1, glow);
        }
        // the neck: six rings of rock along the curve through its elbow
        Vec3 a = f.root[0], m = f.elbow[0].scale(2).subtract(a.add(f.hand[0]).scale(0.5)), b = f.hand[0], up = u;
        for (int i = 0; i < 7; i++) {
            Vec3 p = Pieces.curve(a, m, b, i / 7.0), way = Pieces.curve(a, m, b, (i + 1) / 7.0).subtract(p);
            double len = way.length();
            if (len < 1.0E-3) continue;
            way = way.scale(1 / len);
            up = Pieces.square(way, up);
            out.piece("cervical", p, way, up, 1.15 - 0.07 * i, len / 0.62, glow);
        }
        out.piece("head", b, f.headWay, f.headUp, 1, 1, glow);
        double open = f.jaw * 0.5;
        out.piece("bill", b.add(f.headUp.scale(-0.16)).add(f.headWay.scale(0.35)), Turning.about(f.headWay, l, open), Turning.about(f.headUp, l, open), 1, 1, glow);
        for (int i = 0; i < f.hip.length; i++) {
            int s = i % 2 == 0 ? 1 : -1;
            Vec3 hip = f.hip[i], knee = f.knee[i], ankle = f.ankle[i], foot = f.foot[i];
            Vec3 way = knee.subtract(hip);
            double len = way.length();
            way = way.scale(1 / Math.max(0.01, len));
            out.piece("drumstick", hip, way, Pieces.square(way, w), 1, Math.min(1.1, len / 1.9), glow);
            drums(hip.add(way.scale(Math.min(len * 0.5, 1.5))), knee, i * 7, w, out, glow);
            out.piece("knee", knee, way, Pieces.square(way, w), 1, 1, glow);
            drums(knee, ankle, i * 7 + 3, w, out, glow);
            Vec3 flat = w.multiply(1, 0, 1).normalize();
            double lift = Mth.clamp((foot.y - Math.min(f.foot[0].y, f.foot[1].y)) * 0.5, 0, 1);
            Vec3 toe = flat.scale(Math.cos(lift)).add(0, -Math.sin(lift), 0);
            out.piece("claw", foot, toe, Pieces.square(toe, new Vec3(0, 1, 0)), 1, 1, glow);
            // wings: folded along its sides, or thrown open
            Vec3 root = f.at(s * 0.95, 0.55, 0.55), side = l.scale(s);
            double lift2 = spread * (0.35 + 0.75 * beat);
            Vec3 open1 = side.scale(Math.cos(lift2)).add(u.scale(Math.sin(lift2))), shut1 = w.scale(-0.95).add(side.scale(0.12)).add(u.scale(-0.16)).normalize();
            Vec3 way1 = Turning.mid(shut1, open1, spread), flat1 = Pieces.square(way1, Turning.mid(side, u, spread));
            out.piece("wing", root, way1, flat1, 1, 1, glow);
            Vec3 tip = root.add(way1.scale(2.3)), way2 = Turning.mid(shut1, open1.add(u.scale(0.5 * beat * spread)).normalize(), spread);
            out.piece("pinion", tip, way2, Pieces.square(way2, flat1), 1, 0.35 + 0.65 * spread, glow);
        }
    }

    /** Stacked rock from one joint to the next, every drum turned its own way. */
    private static void drums(Vec3 a, Vec3 b, int seed, Vec3 front, Pieces.Sink out, double glow) {
        Vec3 d = b.subtract(a);
        double len = d.length();
        if (len < 0.15) return;
        d = d.scale(1 / len);
        Vec3 up = Pieces.square(d, front);
        int n = Math.max(1, (int) Math.round(len / 0.62));
        for (int i = 0; i < n; i++) {
            double turn = (seed + i) * 2.4;
            out.piece((seed + i) % 3 == 0 ? "drum_pale" : (seed + i) % 3 == 1 ? "drum_thin" : "drum", a.add(d.scale(len * i / n)), d, Turning.about(up, d, turn), 1, len / n / 0.62, glow);
        }
    }
}
