package IGoByJake.forlornfossil.earth;

import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.body.Strider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** How the Wreckhermit holds itself, and where its pieces go. The same on both sides. */
public final class CrabBody {
    /** What it lives in: a warship's bow, a whaler, a lightship, nothing. */
    public static final int GALLEON = 0, WHALER = 1, LIGHTSHIP = 2, NAKED = 3;
    public static final String[] HULLS = {"galleon", "whaler", "lightship"};
    /** Ticks between two pinches, and into each at which it closes. */
    public static final int PINCH = 15, SHUTS = 6;
    /** How far out the anchor swings. */
    public static final double CHAIN = 7.2;

    private CrabBody() {
    }

    private static Vec3 v(double x, double y, double z) {
        return new Vec3(x, y, z);
    }

    private static double mix(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private static double sg(int hand) {
        return hand == 0 ? 1 : -1;
    }

    public static void pose(Strider s, String move, int stage, double t, double n, boolean asleep, int hull, int side, double age) {
        Strider.Cues c = s.cues;
        c.rest();
        double p = Mth.clamp(t / Math.max(1, n), 0, 1), in = stage == 0 ? Gait.ease(p) : stage == 1 ? 1 : 1 - Gait.ease(p);
        c.head = v(0, 0.25 + 0.03 * Math.sin(age * 0.13), 0.55);
        c.shift = v(0, 0.05 * Math.sin(age * 0.1), 0);
        c.jaw = 0.25 + 0.2 * Math.sin(age * 0.4);
        // the big claw carried in front, the small one busy
        c.hand[0] = v(0.75, 0.1 + 0.05 * Math.sin(age * 0.08), 1.55);
        c.hand[1] = v(-0.75 + 0.08 * Math.sin(age * 0.11), 0.2 + 0.16 * Math.max(0, Math.sin(age * 0.19)), 1.4);
        // held level, whatever the arm behind them does; only a blow lets them follow through
        if (!(stage == 1 && (move.equals("pinch") || move.equals("frenzy") || move.equals("boomerang")) || move.equals("lodged"))) c.point[0] = c.point[1] = v(0, asleep ? -0.35 : move.equals("wake") || move.equals("roar") || move.equals("horn") || move.equals("young") ? 0.9 : -0.1, 1);
        if (hull == NAKED) {
            c.height = 0.82;
            c.pitch = -5;
        }
        if (asleep) {
            shut(c, 1);
            return;
        }
        int a = side > 0 ? 0 : 1;
        switch (move) {
            case "wake" -> {
                if (stage == 0) shut(c, 1);
                else {
                    shut(c, stage == 1 ? 1 - Gait.ease(t / 14) : 0);
                    threat(c, stage == 1 ? Gait.ease((t - 8) / 12) : in, age);
                }
            }
            case "roar", "horn", "young" -> threat(c, in, age);
            case "pinch", "frenzy" -> {
                int k = (int) (t / PINCH), w = stage == 1 ? k % 2 == 0 ? a : 1 - a : a;
                double q = stage == 1 ? t % PINCH / PINCH : 0;
                if (stage == 0) {
                    c.hand[a] = v(mix(0.75, 1.5, in) * sg(a), mix(0.1, 1.5, in), mix(1.5, 0.4, in));
                    c.twist = -sg(a) * 14 * in;
                } else if (stage == 1) {
                    c.hand[w] = q < 0.2 ? v(1.4 * sg(w), 1.4, 0.5) : q < 0.62 ? v(0.1 * sg(w), -0.9, 2.8) : v(0.6 * sg(w), -0.3, 1.8);
                    c.hand[1 - w] = v(1.3 * sg(1 - w), mix(0.4, 1.4, q), 0.7);
                    c.twist = sg(w) * mix(-14, 16, Gait.ease(q * 1.8));
                    c.handSnap = 3;
                    c.snap = 1.7;
                    c.pitch = -9;
                }
                c.jaw = 1;
            }
            case "lodged" -> {                                      // deep in the sand, and it will not come
                double w = Math.sin(t * 0.5) * (stage == 1 ? 1 : 0);
                c.hand[a] = v(0.3 * sg(a), -1.5, 2.3);
                c.hand[1 - a] = v(1.2 * sg(1 - a), 0.9 + 0.4 * w, 1);
                c.height = 1 - 0.18 * in + 0.05 * w;
                c.pitch = -13 * in;
                c.roll = 4 * w;
                c.shift = v(0, 0, -0.2 * Math.max(0, w));
            }
            case "scuttle" -> {
                c.height = 1 - 0.16 * in;
                c.roll = side * 7 * in;
                both(c, v(1.35, 0.7, 0.9));
                c.snap = 1.3;
            }
            case "burrow" -> {
                double d = stage == 0 ? in : stage == 1 ? 1 : 0;
                c.height = 1 - 1.25 * d;
                both(c, v(0.8, -0.3 - 0.4 * d, 1.3 - 0.5 * d));
                c.shift = v(0.2 * Math.sin(age * 1.3) * d, 0, 0);
                c.snap = 1.4;
            }
            case "erupt" -> {
                c.height = stage == 0 ? -0.25 : stage == 1 ? 1.5 : 1 + 0.2 * in;
                c.pitch = stage == 1 ? 12 : 12 * in;
                both(c, stage == 0 ? v(0.8, 0.2, 1) : v(0.7, 2.1, 1.1));
                c.handSnap = 3;
                c.snap = 2.4;
            }
            case "froth" -> {
                c.height = 1 + 0.1 * in;
                c.pitch = 9 * in;
                c.jaw = 1.3;
                both(c, v(1.5, 0.6 + 0.2 * Math.sin(age * 0.5), 0.8));
            }
            case "broadside" -> {                                   // side on, braced
                c.height = 1 - 0.12 * in;
                double kick = stage == 1 ? Math.max(0, 1 - t % 26 / 7) : 0;
                c.roll = side * (3 * in - 11 * kick);
                c.shift = v(-side * 0.35 * kick, 0, 0);
                both(c, v(1.1, -0.5, 1.2));
            }
            case "mortar" -> {
                double kick = stage == 1 ? Math.max(0, 1 - t % 12 / 6) : 0;
                c.pitch = 15 * in + 5 * kick;
                c.height = 1 - 0.1 * in - 0.12 * kick;
                both(c, v(1, -0.6, 1.1));
            }
            case "harpoon" -> {
                double kick = stage == 1 ? Math.max(0, 1 - t / 7) : 0;
                c.height = 1 - 0.14 * in;
                c.pitch = -4 * in + 9 * kick;
                both(c, v(1.35, -0.3, 0.9));
                if (stage == 1 && t > 8) c.hand[a] = v(0.3 * sg(a), 0.7 + 0.4 * Math.sin(t * 0.9), 1.4 + 0.5 * Math.cos(t * 0.9));       // hand over hand
            }
            case "anchor" -> {
                c.hand[a] = v(1.2 * sg(a), 1.6, 0.3);
                c.hand[1 - a] = v(1.2 * sg(1 - a), -0.2, 0.9);
                c.twist = stage == 1 ? 0 : -sg(a) * 20 * in;
                c.roll = stage == 1 ? 7 * Math.sin(anchor(t)) : 0;
                c.shift = stage == 1 ? v(-0.3 * Math.cos(anchor(t)), 0, -0.3 * Math.sin(anchor(t))) : Vec3.ZERO;
            }
            case "lamp" -> {
                c.height = 1 + 0.12 * in;
                c.pitch = 7 * in;
                both(c, v(1.25, 0.5, 0.8));
            }
            case "boomerang" -> {
                c.hand[a] = stage == 0 ? v(1.7 * sg(a), 1.3 * in, 1 - 1.5 * in) : stage == 1 && t < 8 ? v(0.2 * sg(a), 0.5, 2.8) : v(1.3 * sg(a), 0.9, 0.9);
                c.twist = -sg(a) * (stage == 0 ? 30 * in : stage == 1 && t < 8 ? -30 : 0);
                c.handSnap = 2.6;
                c.snap = 1.6;
            }
            case "house" -> {
                if (stage == 0) {                                   // running for it, bare behind
                    c.height = 0.8;
                    c.pitch = -7;
                    both(c, v(1.2, 0.2, 0.7));
                    c.snap = 1.3;
                } else {
                    c.height = stage == 1 ? 0.35 : mix(1, 1.15, in);
                    c.shift = stage == 1 ? v(0.25 * Math.sin(t * 0.9), 0, 0) : Vec3.ZERO;
                    both(c, v(0.7, -0.6, 1));
                }
            }
            case "tipped" -> {
                double w = Math.sin(age * 0.3);
                c.height = 1 - 0.38 * in;
                c.roll = side * 27 * in;
                c.pitch = -6 * in;
                both(c, v(1.1 + 0.3 * w, 0.4 * w, 1.1));
                for (int i = 0; i < 6; i++) if ((i % 2 == 0) == side < 0) c.foot[i] = v((i % 2 == 0 ? 1 : -1) * 2.2, 0.3 + 0.5 * Math.sin(age * 0.6 + i * 1.7), 1.1 - 0.55 * i);
            }
            case "death" -> {
                double d = stage == 0 ? 0.4 * in : 1;
                c.height = 1 - 0.75 * d;
                c.roll = side * 12 * d;
                both(c, v(1.2, -1 * d, 1.1));
                c.jaw = 0.1;
                for (int i = 0; i < 6; i++) if (stage > 0) c.foot[i] = v((i % 2 == 0 ? 1 : -1) * 1.5, -0.3, 1 - 0.5 * i);
            }
            default -> {
            }
        }
    }

    /** How far round the anchor is, so many ticks into its swing. */
    public static double anchor(double t) {
        return t * 0.12 + t * t * 0.0022;
    }

    private static void both(Strider.Cues c, Vec3 at) {
        c.hand[0] = at;
        c.hand[1] = at.multiply(-1, 1, 1);
    }

    private static void shut(Strider.Cues c, double k) {
        c.height = mix(1, -0.1, k);
        c.head = v(0, 0.25 - 0.2 * k, mix(0.55, -0.2, k));
        c.shift = v(0, 0, -0.5 * k);
        both(c, v(mix(0.75, 0.15, k), mix(0.1, 0.05, k), mix(1.5, 0.5, k)));
    }

    private static void threat(Strider.Cues c, double k, double age) {
        if (k <= 0) return;
        c.height = Math.max(c.height, 0) + 0.2 * k;
        c.pitch = 13 * k;
        c.jaw = 1.2 * k;
        both(c, v(1.55, 1.7 * k + 0.12 * Math.sin(age * 0.6), 0.8));
    }

    /** From the middle of the hull, which sits so far up and back on it: left, up, forward. */
    public static Vec3 onHull(Strider.Frame f, double left, double up, double ahead) {
        return f.at(left, 1.5 + up, -1.7 + ahead);
    }

    public static Vec3 lantern(Strider.Frame f) {
        return onHull(f, 0, 4.1, -0.7);
    }

    public static Vec3 harpoon(Strider.Frame f) {
        return onHull(f, 0, 2.3, 1.7);
    }

    public static void place(Strider.Frame f, double age, double glow, int hull, int lost, Pieces.Sink out) {
        Vec3 w = f.way, u = f.up, l = f.left();
        double breath = 1 + 0.015 * Math.sin(age * 0.12);
        out.piece("carapace", f.body, w, u, breath, 1, glow);
        // behind: a soft coil that nobody was meant to see
        Vec3 at = f.at(0, 0.05, -1.1), way = w.scale(-1).add(u.scale(0.12)).normalize();
        for (int i = 0; i < 4; i++) {
            Vec3 q = Pieces.square(way, u);
            out.piece(i == 3 ? "coil_tip" : "coil", at, way, q, (1 - 0.15 * i) * breath, 1, glow);
            at = at.add(way.scale(0.72));
            way = way.add(l.scale(0.36 + 0.05 * Math.sin(age * 0.2 + i))).add(u.scale(0.08)).normalize();
        }
        Vec3 h = f.head, hw = f.headWay, hu = f.headUp, hl = hu.cross(hw).normalize();
        out.piece("face", h, hw, hu, 1, 1, glow);
        for (int s = -1; s <= 1; s += 2) {
            double sway = 0.12 * Math.sin(age * 0.14 + s);
            Vec3 stalk = hu.add(hl.scale(s * (0.42 + sway))).add(hw.scale(0.25)).normalize();
            out.piece("stalk", h.add(hl.scale(0.32 * s)).add(hu.scale(0.25)), stalk, Pieces.square(stalk, hw.scale(-1)), 1, 1, glow);
            Vec3 feel = hw.add(hl.scale(s * (0.5 + 0.2 * Math.sin(age * 0.1 + s)))).add(hu.scale(0.35 + 0.2 * Math.sin(age * 0.16 + s * 2))).normalize();
            out.piece("feeler", h.add(hl.scale(0.18 * s)).add(hw.scale(0.4)), feel, Pieces.square(feel, hu), 1, 1, glow);
            double chew = 0.3 + 0.35 * f.jaw * (1 + Math.sin(age * 0.7 + s));
            Vec3 m = hw.scale(0.5).subtract(hu.scale(0.7)).add(hl.scale(s * chew)).normalize();
            out.piece("palp", h.add(hl.scale(0.2 * s)).add(hw.scale(0.42)).add(hu.scale(-0.2)), m, Pieces.square(m, hw), 1, 1, glow);
        }
        for (int i = 0; i < f.hip.length; i++) {
            Strider.Leg g = Strider.Build.CRAB.legs().get(i);
            Vec3 o = f.foot[i].subtract(f.body).multiply(1, 0, 1).normalize();
            Pieces.bone("femur", f.hip[i], f.knee[i], o, g.a(), 1, glow, out);
            Pieces.bone("tibia", f.knee[i], f.ankle[i].add(0, -0.1, 0), o, g.b() + 0.1, 1, glow, out);
        }
        for (int i = 0; i < 2; i++) {
            String n = i == 0 ? "_l" : "_r";
            Pieces.bone("arm", f.root[i], f.elbow[i], u, 1.5, 1, glow, out);
            Pieces.bone("wrist", f.elbow[i], f.hand[i], u, 1.4, 1, glow, out);
            if (i == lost) continue;                                // it has thrown that one
            Vec3 d = f.point[i], up = Pieces.square(d, u);
            out.piece("claw" + n, f.hand[i], d, up, 1, 1, glow);
            double open = i == 0 ? 0.35 + 0.1 * Math.sin(age * 0.1) : 0.45 + 0.2 * Math.max(0, Math.sin(age * 0.4));
            open *= 0.4 + Math.min(1.6, Math.max(0, f.hand[i].subtract(f.root[i]).y + 0.7));
            Vec3 side = up.cross(d).normalize().scale(i == 0 ? -1 : 1), finger = d.scale(Math.cos(open)).add(side.scale(Math.sin(open)));
            out.piece("finger" + n, f.hand[i].add(d.scale(0.55)).add(side.scale(i == 0 ? 0.36 : 0.24)), finger, Pieces.square(finger, up), 1, 1, glow);
        }
        if (hull < NAKED) hull(hull, onHull(f, 0, 0, 0), w, u, glow, out);
    }

    /** Links from here to there, sagging a little. */
    public static void chain(Vec3 a, Vec3 b, double sag, Pieces.Sink out) {
        double l = a.distanceTo(b);
        int n = Math.max(1, (int) Math.round(l / 0.6));
        for (int i = 0; i < n; i++) {
            double p = i / (double) n, q = (i + 1.0) / n;
            Vec3 x = a.lerp(b, p).add(0, -sag * 4 * p * (1 - p), 0), y = a.lerp(b, q).add(0, -sag * 4 * q * (1 - q), 0), d = y.subtract(x);
            if (d.lengthSqr() < 1.0E-6) continue;
            d = d.normalize();
            out.piece("link", x, d, Pieces.square(d, new Vec3(0, 1, 0)), 1, l / n / 0.5, 0);
        }
    }

    /** One of the wrecks, worn or lying about. */
    public static void hull(int hull, Vec3 at, Vec3 way, Vec3 up, double glow, Pieces.Sink out) {
        out.piece(HULLS[hull], at, way, up, 1.35, 1.35, glow);
        out.piece(HULLS[hull] + "_rig", at, way, up, 1.35, 1.35, glow);
    }
}
