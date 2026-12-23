package IGoByJake.forlornfossil.mercury;

import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.body.Strider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** How the Meridian holds itself, and where its pieces go. The same on both sides. */
public final class MantisBody {
    /** Ticks between the cuts of a combination, and into each at which it lands. */
    public static final int CUT = 11, LANDS = 5;

    private MantisBody() {
    }

    private static Vec3 v(double x, double y, double z) {
        return new Vec3(x, y, z);
    }

    /** Both hands alike, mirrored. */
    private static void both(Strider.Cues c, Vec3 at) {
        c.hand[0] = at;
        c.hand[1] = at.multiply(-1, 1, 1);
    }

    public static void pose(Strider s, String move, int stage, double t, double n, boolean asleep, int side, double age) {
        Strider.Cues c = s.cues;
        c.rest();
        double p = Mth.clamp(t / Math.max(1, n), 0, 1), in = stage == 0 ? Gait.ease(p) : stage == 1 ? 1 : 1 - Gait.ease(p);
        // standing: rocking a little from foot to foot, as they do, head turning on its own
        c.shift = v(0.16 * Math.sin(age * 0.09), 0.05 * Math.sin(age * 0.18), 0.05 * Math.sin(age * 0.07));
        c.head = v(0, 0.34, 0.42);
        c.tilt = 9 * Math.sin(age * 0.043) + (Math.sin(age * 0.021) > 0.6 ? 16 : 0);
        c.pitch = 0;
        if (asleep) {                                               // a thing somebody might have put there
            c.shift = Vec3.ZERO;
            c.height = 0.62;
            c.pitch = -6;
            c.head = v(0, 0.12, 0.5);
            c.nod = -46;
            c.tilt = 0;
            both(c, v(0.1, 0.35, 0.85));
            return;
        }
        int a = side > 0 ? 0 : 1, b = 1 - a;
        switch (move) {
            case "wake" -> {
                double up = stage == 0 ? in : 1;
                c.height = 0.62 + 0.5 * up * (stage == 2 ? 0.76 + 0.24 * in : 1);
                c.head = v(0, 0.12 + 0.26 * up, 0.5);
                c.nod = -46 * (1 - up) + 16 * (stage == 0 ? 0 : in);
                both(c, stage == 0 ? v(0.1, 0.35, 0.85) : v(mix(0.35, 1.9, in), mix(0.1, 1.5, in), mix(1.1, 0.4, in)));
            }
            case "reap" -> {
                int k = (int) (t / CUT);
                double q = t % CUT / CUT;
                if (stage == 0) {
                    c.hand[a] = v(mix(0.35, 1.5, in) * sg(a), mix(0.1, 1.7, in), mix(1.1, 0.2, in));
                    c.twist = -side * 20 * in;
                } else if (stage == 1) {
                    int w = k % 2 == 0 ? a : b, o = 1 - w;
                    c.hand[w] = q < 0.62 ? v(mix(1.5, -1.1, Gait.ease(q / 0.62)) * sg(w), mix(1.7, -1.5, Gait.ease(q / 0.62)), 2.3) : v(-1.1 * sg(w), -1.5, 1.8);
                    c.hand[o] = v(mix(0.6, 1.5, q) * sg(o), mix(0.4, 1.7, q), mix(0.8, 0.2, q));
                    c.twist = (w == 0 ? 1 : -1) * mix(-22, 26, Gait.ease(q * 1.4));
                    c.pitch = -14;
                    c.handSnap = 2.6;
                    c.snap = 1.7;
                }
                c.nod = -14 * in;
            }
            case "lunge" -> {
                c.height = stage == 0 ? 1 - 0.24 * in : stage == 1 ? 0.84 : 1 - 0.1 * in;
                c.pitch = (stage == 0 ? 14 : -26) * in;
                both(c, stage == 0 ? v(0.4, mix(0.1, 0.5, in), mix(1.1, 0.3, in)) : stage == 1 && t < 7 ? v(0.5, 0.2, 3) : v(0.2, 0.1, 1));
                c.shift = v(0, 0, stage == 1 ? 0.5 : -0.35 * in);
                c.handSnap = 3.2;
                c.snap = 1.8;
            }
            case "beam", "dial", "web", "glass" -> {                // stands up into its own light
                c.height = 1 + 0.16 * in;
                c.pitch = 10 * in;
                c.nod = (move.equals("beam") ? -16 : 12) * in;
                both(c, v(mix(0.35, 1.7, in), mix(0.1, 1.1 + 0.1 * Math.sin(age * 0.2), in), mix(1.1, 0.7, in)));
                c.tilt = 0;
            }
            case "volley" -> {
                double q = stage == 1 ? Math.sin(t % 12 / 12 * Math.PI) : 0;
                both(c, v(mix(0.35, 1.4 + 0.7 * q, in), mix(0.1, 0.9 - 1.1 * q, in), mix(1.1, 0.2 + 1.7 * q, in)));
                c.pitch = (8 - 22 * q) * in;
                c.handSnap = 2.4;
            }
            case "parry" -> {                                       // crossed in front of it
                both(c, v(mix(0.35, -0.55, in), mix(0.1, 0.55, in), mix(1.1, 1.35, in)));
                c.height = 1 - 0.1 * in;
                c.nod = -8 * in;
                c.tilt = 0;
                c.shift = Vec3.ZERO;
            }
            case "riposte" -> {
                both(c, stage == 0 ? v(-0.5, 0.6, 1.3) : stage == 1 ? v(2.2, 0.2, 1.7) : v(1.2, -0.4, 1.4));
                c.handSnap = 3.4;
                c.pitch = -16 * in;
                c.snap = 2;
            }
            case "vault" -> {
                if (stage == 0) c.height = 1 - 0.36 * in;
                else if (stage == 1) {
                    c.air = true;
                    c.pitch = 16 - 42 * p;
                    both(c, v(1.5, 1.4 - 1.4 * p, 0.6 + 0.8 * p));
                } else c.height = 1 - 0.34 * in;
            }
            case "mirage" -> {
                c.height = 0.92;
                both(c, v(0.9, 0.7, 0.9));
                c.nod = -10;
                c.tilt = 0;
            }
            case "shatter" -> {
                double q = Math.sin(age * 0.24) * in;
                c.height = 1 - 0.52 * in;
                c.pitch = -22 * in;
                c.roll = side * 12 * in + 3 * q;
                c.head = v(0.2 * q, 0.12, 0.6);
                c.nod = -34 * in + 5 * q;
                both(c, v(mix(0.35, 0.9, in), mix(0.1, -1.7, in), mix(1.1, 1.2, in)));
                c.jaw = 0.8 * in;
            }
            case "death" -> {
                double d = stage == 0 ? 0.5 * in : 1;
                c.height = 1 - 0.7 * d;
                c.pitch = -30 * d;
                c.roll = side * 26 * d;
                c.head = v(0.3 * d, 0.05, 0.7);
                c.nod = -40 * d;
                c.tilt = side * 40 * d;
                both(c, v(0.8, -1.4 * d, 1.5));
                c.jaw = 0.6;
            }
            default -> {
            }
        }
    }

    private static double sg(int hand) {
        return hand == 0 ? 1 : -1;
    }

    private static double mix(double a, double b, double t) {
        return a + (b - a) * t;
    }

    /** The middle of the disc on its back, which all its light goes through. */
    public static Vec3 lens(Strider.Frame f, double open) {
        return f.at(0, 2.2 + 0.7 * open, -0.5 - 0.15 * open);
    }

    /** @param plated whether it has its plates; open how far the disc is up and turned to the sun, 0 to 1 */
    public static void place(Strider.Frame f, double age, double glow, boolean plated, double open, Pieces.Sink out) {
        Vec3 w = f.way, u = f.up, l = f.left();
        double breath = 1 + 0.02 * Math.sin(age * 0.11);
        Vec3 chest = f.neck.subtract(f.body).normalize(), back = Pieces.square(chest, w.scale(-1));
        out.piece("thorax", f.body, chest, back, 1, f.neck.distanceTo(f.body) / 2.28, glow);
        if (plated) out.piece("plate_thorax", f.body, chest, back, 1, f.neck.distanceTo(f.body) / 2.28, glow);
        // the abdomen: four rings in a curve, up and over behind
        Vec3 at = f.at(0, 0.05, -0.15), way = w.scale(-1).add(u.scale(-0.1)).normalize();
        for (int i = 0; i < 4; i++) {
            Vec3 q = Pieces.square(way, u);
            out.piece(i == 3 ? "ring_tip" : "ring", at, way, q, (1 - 0.09 * i) * breath, 1, glow);
            if (plated) out.piece(i == 3 ? "plate_tip" : "plate_ring", at, way, q, (1 - 0.09 * i) * breath, 1, glow);
            at = at.add(way.scale(0.82));
            way = way.add(u.scale(0.1 + 0.05 * Math.sin(age * 0.09 - i * 0.6))).normalize();
        }
        Vec3 nape = f.head.subtract(f.neck);
        double nl = Math.max(0.1, nape.length());
        out.piece("neck", f.neck, nape.scale(1 / nl), Pieces.square(nape.scale(1 / nl), w.scale(-1)), 1, nl / 0.54, glow);
        Vec3 hw = f.headWay, hu = f.headUp, hl = hu.cross(hw).normalize();
        out.piece("head", f.head, hw, hu, 1, 1, glow);
        for (int s = -1; s <= 1; s += 2) {
            double chew = 0.25 + 0.7 * f.jaw + 0.12 * Math.max(0, Math.sin(age * 0.33 + s));
            Vec3 m = hw.scale(0.45).subtract(hu.scale(0.8)).add(hl.scale(s * chew)).normalize();
            out.piece("mandible", f.head.add(hw.scale(0.3)).add(hu.scale(-0.34)).add(hl.scale(0.12 * s)), m, Pieces.square(m, hw), 1, 1, glow);
            double sway = 0.14 * Math.sin(age * 0.12 + s * 1.4);
            Vec3 feel = hu.scale(0.7).add(hw.scale(0.8 + sway)).add(hl.scale(s * 0.35)).normalize();
            out.piece("feeler", f.head.add(hu.scale(0.3)).add(hw.scale(0.1)).add(hl.scale(0.12 * s)), feel, Pieces.square(feel, hw.scale(-1)), 1, 1, glow);
        }
        for (int i = 0; i < f.hip.length; i++) {
            Vec3 o = f.foot[i].subtract(f.body).multiply(1, 0, 1).normalize();
            Strider.Leg g = Strider.Build.MANTIS.legs().get(i);
            Pieces.bone("femur", f.hip[i], f.knee[i], o, g.a(), 1, glow, out);
            Pieces.bone("tibia", f.knee[i], f.ankle[i].add(0, -0.1, 0), o, g.b() + 0.1, 1, glow, out);
        }
        for (int i = 0; i < 2; i++) {
            Vec3 o = l.scale(i == 0 ? 1 : -1);
            Pieces.bone("arm", f.root[i], f.elbow[i], o, 1.5, 1, glow, out);
            Vec3 d = f.hand[i].subtract(f.elbow[i]).normalize();
            // the blade is the forearm; its edge looks down and in
            out.piece("scythe", f.elbow[i], d, Pieces.square(d, u.add(w.scale(-0.4)).add(o.scale(0.3))), 1, f.hand[i].distanceTo(f.elbow[i]) / 1.6, glow);
        }
        // the sundial on its back
        Vec3 face = w.scale(0.55 + 0.45 * open).add(u.scale(0.85 - 0.75 * open)).normalize(), up = Pieces.square(face, u);
        double turn = age * (0.012 + 0.09 * open);
        Vec3 spun = up.scale(Math.cos(turn)).add(up.cross(face).scale(Math.sin(turn)));
        double wide = 0.8 + 0.45 * open;
        out.piece("disc", lens(f, open), face, up, wide, 1, glow);
        out.piece("disc_ring", lens(f, open), face, spun, wide, 1, glow + open);
        for (int i = 0; i < 8; i++) {
            double a = turn * -0.6 + i * Math.PI / 4;
            Vec3 ray = up.scale(Math.cos(a)).add(up.cross(face).scale(Math.sin(a)));
            out.piece(i % 2 == 0 ? "hand_long" : "hand_short", lens(f, open).add(ray.scale(0.95 * wide)), ray, face.scale(-1), 1, 0.7 + 0.5 * open, glow + open);
        }
    }
}
