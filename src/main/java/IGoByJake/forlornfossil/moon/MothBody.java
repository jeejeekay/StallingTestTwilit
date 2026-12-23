package IGoByJake.forlornfossil.moon;

import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.body.Turning;
import IGoByJake.forlornfossil.body.Wings;
import net.minecraft.world.phys.Vec3;

/** How the Selenmoth holds herself, and where her pieces go. */
final class MothBody {
    private static final String[] WING = {"fore_arm", "fore_mid", "fore_tip"};
    private static final double[] LONG = {1.6, 2.1, 2.2};

    private MothBody() {
    }

    static void pose(Wings w, String move, int stage, double t, double n, boolean asleep, boolean drinks, int side, double age) {
        Wings.Cues c = w.cues;
        c.rest();
        double p = n <= 1 ? 1 : t / n, in = Gait.ease(p * 1.4), out = 1 - Gait.ease(p);
        c.head = new Vec3(0, 0.08, 0.46);
        c.fan = 0.5;
        if (asleep) {                                            // wings laid over her like a tent
            c.perch = c.fold = 1;
            c.height = 0.52;
            c.flap = 0;
            c.nod = -35;
            c.raise[0] = c.raise[1] = -14;
            return;
        }
        if (move.isEmpty() && drinks) {
            c.flap = 0.75;
            c.head = new Vec3(0, -0.35, 0.6);
            c.nod = -38;
            c.pitch = 8;
            c.claws = 0.7;
            return;
        }
        switch (move) {
            case "wake" -> {
                c.perch = stage == 0 ? 1 : stage == 1 ? 1 - in : 0;
                c.fold = stage == 0 ? 1 - 0.3 * in : stage == 1 ? 0.7 * (1 - in) : 0;
                c.height = 0.52 + 0.48 * (stage == 0 ? in : 1);
                c.flap = stage == 0 ? 0.1 : 1.6;
                c.raise[0] = c.raise[1] = stage == 2 ? 38 * out : 0;
            }
            case "gust" -> {
                c.pitch = 24 * (stage == 2 ? out : in);
                c.flap = stage == 1 ? 2 : 0.6;
                c.raise[0] = c.raise[1] = stage == 0 ? 42 * in : 0;
                c.reach[0] = c.reach[1] = stage == 1 ? 18 : 0;
            }
            case "clap" -> {                                       // back, wide, held; and together
                double k = stage == 2 ? out : in;
                c.pitch = 30 * k;
                c.flap = 0.15;
                c.raise[0] = c.raise[1] = stage == 0 ? 20 * in : stage == 1 ? 20 - 14 * Gait.ease(t / 3) : 6 * out;
                c.reach[0] = c.reach[1] = stage == 0 ? -34 * in : stage == 1 ? -34 + 96 * Gait.ease(t / 3) : 62 * out;
                c.snap = stage == 1 ? 2.4 : 1.2;
            }
            case "orbit" -> {
                c.flap = 1.5;
                c.sweep = 12;
                c.raise[side > 0 ? 0 : 1] = 14;
            }
            case "beacon" -> {                                     // holds the light, and turns it
                double k = stage == 2 ? out : in;
                c.pitch = 30 * k;
                c.nod = -30 * k;
                c.flap = 1 - 0.6 * k;
                c.claws = k;
                c.raise[0] = c.raise[1] = 30 * k + 3 * Math.sin(age * 0.4);
                c.reach[0] = c.reach[1] = 26 * k;
            }
            case "motes", "burst" -> {                            // wings wide open, all four eyes on you
                double k = stage == 2 ? out : in;
                c.pitch = 34 * k;
                c.flap = 1 - 0.75 * k;
                c.raise[0] = c.raise[1] = 26 * k + (stage == 1 ? 4 * Math.sin(age * 1.7) : 0);
                c.reach[0] = c.reach[1] = 22 * k;
                c.snap = 1.4;
            }
            case "swoop", "rake" -> {
                if (stage == 0) {
                    c.raise[0] = c.raise[1] = 55 * in;
                    c.pitch = 26 * in;
                    c.flap = 0.5;
                } else {
                    c.sweep = stage == 1 ? 42 : 20 * out;
                    c.flap = stage == 1 ? 0.1 : 1.3;
                    c.claws = stage == 1 ? 1 : 0;
                    c.head = new Vec3(0, -0.1, 0.8);
                }
                c.snap = 1.8;
            }
            case "lay", "gnaw" -> {
                c.pitch = -18;
                c.flap = 1.2;
                c.lash = 1.2 * Math.sin(age * 0.5);
                c.claws = 1;
                c.nod = -30;
            }
            case "moonfall" -> {
                c.pitch = 40 * (stage == 2 ? out : in);
                c.nod = 60 * (stage == 2 ? out : in);
                c.flap = 0.7;
                c.raise[0] = c.raise[1] = 30 + 8 * Math.sin(age * 0.6);
            }
            case "spiral" -> {
                c.flap = 0.8;
                c.sweep = 18;
            }
            case "daze" -> {                                      // on the ground, wings all anyhow
                double k = stage == 2 ? out : Gait.ease(t / 8 + stage);
                c.perch = stage == 0 ? 0.3 * k : k;
                c.height = 1 - 0.55 * k;
                c.flap = stage == 1 ? 0.35 : 0.6;
                c.raise[0] = -26 * k + 12 * Math.sin(age * 0.5);
                c.raise[1] = -18 * k - 9 * Math.sin(age * 0.43);
                c.fold = 0.25 * k;
                c.nod = -18 * k + 12 * Math.sin(age * 0.3);
                c.tilt = 20 * Math.sin(age * 0.21) * k;
                c.snap = 1.5;
            }
            case "death" -> {
                c.pitch = stage == 0 ? 20 * in : 58;
                c.flap = stage == 0 ? 0.6 : 1.1 - 0.9 * p;
                c.raise[0] = c.raise[1] = stage == 2 ? 50 : 20;
                c.nod = 50;
            }
            default -> {
            }
        }
    }

    /** Where the two great eyes on her fore wings are. */
    static Vec3 spot(Wings.Frame f, int side) {
        return f.wing[side][1].lerp(f.wing[side][2], 0.55).subtract(f.way.scale(0.7));
    }

    static void place(Wings.Frame f, double age, double glow, Pieces.Sink out) {
        out.piece("thorax", f.chest, f.way, f.up, 1, 1, glow);
        out.piece("ruff", f.neck, Turning.mid(f.way, f.headWay, 0.4), f.up, 1, 1, glow);
        out.piece("head", f.head, f.headWay, f.headUp, 1, 1, glow);
        Vec3 hl = f.headUp.cross(f.headWay).normalize();
        for (int s = 0; s < 2; s++) {
            double side = s == 0 ? 1 : -1, sway = 0.12 * Math.sin(age * 0.13 + s * 2);
            Vec3 way = f.headWay.scale(0.75).add(f.headUp.scale(0.55 + sway)).add(hl.scale(side * 0.62)).normalize();
            out.piece(s == 0 ? "antenna_l" : "antenna_r", f.head.add(f.headUp.scale(0.32)).add(hl.scale(side * 0.22)).add(f.headWay.scale(0.25)), way, Pieces.square(way, f.headUp), 1, 1, glow);
            Wings.wing(f, s, WING, LONG, 1, glow, out);
            // the hind wing follows the fore wing, lower and later
            Vec3 lead = f.wing[s][2].subtract(f.wing[s][0]).normalize(), hind = lead.scale(0.72).subtract(f.way.scale(0.78)).normalize();
            out.piece(s == 0 ? "hind_l" : "hind_r", f.wing[s][0].subtract(f.way.scale(0.65)).subtract(f.up.scale(0.1)), hind, Pieces.square(hind, f.up), 1, 1, glow);
        }
        // the soft belly between chest and tail
        Vec3 a = f.chest.subtract(f.way.scale(0.7)), d = f.hips.subtract(a);
        double l = d.length();
        if (l > 0.01) out.piece("belly", a, d.scale(1 / l), Pieces.square(d.scale(1 / l), f.hindUp), 1, l / 1.0, glow);
        Wings.tail(f, "ring", "ring_tip", 0.17, glow, out);
        Wings.legs(f, "leg", "leg", "tarsus", 0.75, 0.75, glow, out);
    }
}
