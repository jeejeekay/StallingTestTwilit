package IGoByJake.forlornfossil.moon;

import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.body.Ribbon;
import IGoByJake.forlornfossil.body.Turning;
import IGoByJake.forlornfossil.body.Wings;
import net.minecraft.world.phys.Vec3;

/** How the Selenmoth holds herself, and where her pieces go. */
final class MothBody {
    private static final String[] WING = {"fore_arm", "fore_mid", "fore_tip"};
    private static final double[] LONG = {1.5, 2.3, 2.1};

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
            case "beams", "moons" -> {                             // spread flat like a specimen on a board: all four moons on you
                double k = stage == 2 ? out : in;
                c.pitch = 14 * k;
                c.flap = 1 - 0.85 * k;
                c.raise[0] = c.raise[1] = 6 * k + (stage == 1 ? 1.5 * Math.sin(age * 1.3) : 0);
                c.reach[0] = c.reach[1] = 14 * k;
                c.claws = 0.5 * k;
                c.snap = 1.3;
            }
            case "eclipse" -> {                                    // wings up and round the moon on her brow until it is full; then flung open
                double k = stage == 2 ? out : in;
                c.pitch = 10 * k;
                c.nod = stage == 0 ? 26 * in : -16 * k;
                c.flap = 1 - 0.8 * k;
                c.raise[0] = c.raise[1] = stage == 0 ? 58 * in : 4 * k + 2 * Math.sin(age * 1.9);
                c.reach[0] = c.reach[1] = stage == 0 ? 40 * in : -10 * k;
                c.snap = stage == 1 ? 2.2 : 1;
            }
            case "lattice" -> {                                    // high up, looking straight down, wings turning like a dial
                double k = stage == 2 ? out : in;
                c.pitch = -40 * k;
                c.nod = -50 * k;
                c.flap = 1 - 0.6 * k;
                c.raise[0] = 14 * k * Math.sin(age * 0.2);
                c.raise[1] = -14 * k * Math.sin(age * 0.2);
            }
            case "strafe" -> {
                c.sweep = stage == 1 ? 24 : 0;
                c.flap = stage == 1 ? 0.35 : 1.2;
                c.nod = stage == 1 ? -40 : -10;
                c.claws = 1;
                c.snap = 1.5;
            }
            case "flick" -> {                                      // back over her shoulders; and both at once
                double k = stage == 2 ? out : 1;
                c.pitch = stage == 0 ? 20 * in : -6 * k;
                c.flap = 0.2;
                c.raise[0] = c.raise[1] = stage == 0 ? 34 * in : -12 * k;
                c.reach[0] = c.reach[1] = stage == 0 ? -44 * in : 70 * k;
                c.snap = 3;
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

    /** Where the four moons on her wings are: two great ones on the fore wings, two sickles on the hind ones. */
    static Vec3 moon(Wings.Frame f, int i) {
        int s = i % 2;
        if (i < 2) return f.wing[s][1].lerp(f.wing[s][2], 0.5).subtract(trail(f, s, 1).scale(1.1));
        Vec3[] h = hind(f, s);
        return h[0].lerp(h[1], 0.62);
    }

    /** Which way the wing's bone here has its trailing edge behind it, turned about: toward the leading edge. */
    private static Vec3 trail(Wings.Frame f, int s, int i) {
        Vec3 d = f.wing[s][i + 1].subtract(f.wing[s][i]).normalize(), up = Pieces.square(d, f.up);
        return up.cross(d).scale(s == 0 ? -1 : 1).normalize();
    }

    /** The moon she carries over her brow, between the horns. */
    static Vec3 brow(Wings.Frame f) {
        return f.head.add(f.headUp.scale(1.25)).add(f.headWay.scale(0.22));
    }

    /** A hind wing: where it is held, its knuckle, its end. It goes after the fore wing, lower and later. */
    static Vec3[] hind(Wings.Frame f, int s) {
        Vec3 out = f.left().scale(s == 0 ? 1 : -1), root = f.chest.lerp(f.hips, 0.55).add(out.scale(0.35)).add(f.up.scale(0.2));
        Vec3 lead = f.wing[s][2].subtract(f.wing[s][0]).normalize(), late = f.wing[s][3].subtract(f.wing[s][1]).normalize();
        Vec3 a = lead.scale(0.62).subtract(f.way.scale(0.86)).normalize(), b = late.scale(0.22).subtract(f.hindWay).normalize();
        Vec3 mid = root.add(a.scale(1.7));
        return new Vec3[]{root, mid, mid.add(b.scale(1.2))};
    }

    /** What trails from her wings: two from each hind wing. On both sides, though only the client looks. */
    static void trails(Wings.Frame f, Ribbon[] ribbons, double age, double floor) {
        for (int i = 0; i < ribbons.length; i++) {
            Vec3[] h = hind(f, i % 2);
            Vec3 way = h[2].subtract(h[1]).normalize(), side = f.left().scale(i % 2 == 0 ? 1 : -1);
            ribbons[i].tick(i < 2 ? h[2] : h[1].lerp(h[2], 0.35).add(side.scale(-0.5)), way.scale(0.7).add(0, -0.55, 0).add(side.scale(0.22 * Math.sin(age * 0.09 + i))), 0.16, 0.05, floor);
        }
    }

    private static void bone(String name, Vec3 a, Vec3 b, Vec3 up, double full, double glow, Pieces.Sink out) {
        Vec3 d = b.subtract(a);
        double l = d.length();
        if (l > 1.0E-3) out.piece(name, a, d.scale(1 / l), Pieces.square(d.scale(1 / l), up), 1, l / full, glow);
    }

    /** @param full how full the moon on her brow is, 0 to 1 */
    static void place(Wings.Frame f, Ribbon[] ribbons, double partial, double age, double glow, double full, Pieces.Sink out) {
        out.piece("thorax", f.chest, f.way, f.up, 1, 1, glow);
        out.piece("ruff", f.neck, Turning.mid(f.way, f.headWay, 0.45), f.up, 1, 1, glow);
        out.piece("head", f.head, f.headWay, f.headUp, 1, 1, glow);
        Vec3 hl = f.headUp.cross(f.headWay).normalize(), moon = brow(f);
        double turn = age * 0.02;
        out.piece("brow", moon, f.headWay.scale(Math.cos(turn)).add(hl.scale(Math.sin(turn))), f.headUp, 0.55 + 0.75 * full, 0.55 + 0.75 * full, Math.max(glow, full));
        for (int s = 0; s < 2; s++) {
            double side = s == 0 ? 1 : -1, sway = 0.07 * Math.sin(age * 0.11 + s * 2);
            String n = s == 0 ? "_l" : "_r";
            // two horns like the two ends of a new moon, and between them the old one
            Vec3 a = f.head.add(f.headUp.scale(0.3)).add(hl.scale(side * 0.2)).add(f.headWay.scale(0.12)), b = a.add(f.headUp.scale(0.75)).add(hl.scale(side * (0.95 + sway))).add(f.headWay.scale(0.1));
            Vec3 e = b.add(f.headUp.scale(1.15)).add(hl.scale(side * (-0.12 + 2 * sway))).add(f.headWay.scale(-0.1)), tip = e.add(f.headUp.scale(0.62)).add(hl.scale(side * (-0.62 + sway)));
            bone("horn_a" + n, a, b, f.headWay, 1.2, glow, out);
            bone("horn_b" + n, b, e, f.headWay, 1.16, glow, out);
            bone("horn_c" + n, e, tip, f.headWay, 0.88, glow, out);
            Wings.wing(f, s, WING, LONG, 1, glow, out);
            Vec3[] h = hind(f, s);
            bone("hind_a" + n, h[0], h[1], f.up, 1.7, glow, out);
            bone("hind_b" + n, h[1], h[2], f.up, 1.2, glow, out);
            // two more legs, folded on her breast
            Vec3 l = f.left(), sh = f.chest.subtract(f.up.scale(0.5)).add(l.scale(side * 0.42)).add(f.way.scale(0.2)), el = sh.subtract(f.up.scale(0.42)).add(l.scale(side * 0.3)).subtract(f.way.scale(0.35)), ha = el.subtract(f.up.scale(0.25)).subtract(l.scale(side * 0.42)).add(f.way.scale(0.62 + 0.05 * Math.sin(age * 0.17 + s)));
            bone("arm", sh, el, f.way, 0.62, glow, out);
            bone("arm", el, ha, f.way, 0.62, glow, out);
        }
        for (int i = 0; i < ribbons.length; i++) if (ribbons[i].ready()) {
            Vec3[] h = hind(f, i % 2);
            Vec3 side = f.left().scale(i % 2 == 0 ? 1 : -1);
            ribbons[i].place("ribbon", "ribbon_tip", i < 2 ? h[2] : h[1].lerp(h[2], 0.35).add(side.scale(-0.5)), f.left(), partial, glow, out);
        }
        Wings.tail(f, "ring", "ring_tip", 0.13, glow, out);
        Wings.legs(f, "leg", "leg", "tarsus", 0.75, 0.75, glow, out);
    }
}
