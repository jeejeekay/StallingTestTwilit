package IGoByJake.forlornfossil.mars;

import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.body.Turning;
import IGoByJake.forlornfossil.body.Wings;
import net.minecraft.world.phys.Vec3;

/** How the Gustwright holds itself, and where its pieces go. */
final class WeaverBody {
    private static final String[] WING = {"arm", "fore", "hand"};
    private static final double[] LONG = {1.2, 1.7, 2.2};

    private WeaverBody() {
    }

    static void pose(Wings w, String move, int stage, double t, double n, boolean asleep, int side, double age) {
        Wings.Cues c = w.cues;
        c.rest();
        double p = n <= 1 ? 1 : t / n, in = Gait.ease(p * 1.4), out = 1 - Gait.ease(p);
        c.head = new Vec3(0, 0.4, 0.75);
        c.tilt = 14 * Math.sin(Math.floor(age / 13) * 2.1);          // small birds look about in jerks, and so do big ones
        c.glance = 16 * Math.sin(Math.floor(age / 17) * 1.7);
        if (asleep) {
            c.perch = c.fold = 1;
            c.height = 0.5;
            c.flap = 0;
            c.head = new Vec3(0.35, 0.1, -0.2);
            c.glance = 140;
            c.nod = -20;
            c.tilt = 0;
            return;
        }
        switch (move) {
            case "wake" -> {
                c.perch = stage < 2 ? 1 : 0;
                c.fold = stage == 0 ? 1 : 1 - in;
                c.height = 0.5 + 0.5 * (stage == 0 ? in : 1);
                c.flap = stage == 0 ? 0 : 1.5;
                c.raise[0] = c.raise[1] = stage == 1 ? 30 * in : 0;
                c.jaw = stage == 2 ? 0.8 : 0;
                c.fan = 1;
            }
            case "weave" -> {                                     // needle in, needle out
                c.head = new Vec3(0.4 * Math.sin(age * 0.45), 0.1 + 0.35 * Math.cos(age * 0.9), 0.95);
                c.nod = -25 + 30 * Math.cos(age * 0.9);
                c.claws = 1;
                c.flap = 1.1;
                c.pitch = 26;
                c.tilt = 30 * Math.sin(age * 0.45);
                c.snap = 1.7;
            }
            case "spears" -> {
                double beat = stage == 1 ? (t % 8) / 8 : 0;
                c.pitch = 36;
                c.raise[0] = c.raise[1] = stage == 0 ? 50 * in : 46 - 80 * Gait.ease(beat);
                c.reach[0] = c.reach[1] = 24;
                c.flap = 0.3;
                c.fan = 1;
                c.jaw = 0.4;
                c.snap = 2.4;
            }
            case "wall", "nest" -> {                               // spins the storm up round itself
                c.roll = 28;
                c.flap = 1.7;
                c.fan = 1;
                c.pitch = 16;
                c.jaw = 0.5;
            }
            case "needle" -> {
                if (stage == 0) {
                    c.raise[0] = c.raise[1] = 52 * in;
                    c.pitch = 30 * in;
                    c.head = new Vec3(0, 0.8, 0.1);
                    c.nod = -60 * in;
                } else {
                    c.sweep = 58;
                    c.fold = 0.55;
                    c.flap = 0.05;
                    c.pitch = -48;
                    c.head = new Vec3(0, -0.1, 1);
                    c.nod = -52;
                }
                c.snap = 2.2;
            }
            case "stuck" -> {
                double heave = Math.sin(t * 0.95);
                c.perch = 0.6;
                c.height = 0.8;
                c.pitch = -40 + 7 * heave;
                c.head = new Vec3(0.1 * heave, -0.5, 0.95);
                c.nod = -70;
                c.flap = 1.2;
                c.raise[0] = c.raise[1] = 26 * heave;
                c.snap = 2;
            }
            case "threads" -> {
                c.pitch = 24;
                c.claws = 1;
                c.head = new Vec3(0, 0.8, 0.5);
                c.nod = 30;
                c.fan = 1;
            }
            case "cyclone" -> {
                c.roll = 40;
                c.flap = 1.4;
                c.fan = 1;
                c.jaw = stage == 1 ? 0.8 : 0;
            }
            case "unravel", "death" -> {
                double k = stage == 2 && move.equals("unravel") ? out : Gait.ease(t / 8 + stage), flop = Math.sin(age * 0.8);
                c.perch = k;
                c.height = 1 - 0.55 * k;
                c.flap = 0.5 * (move.equals("death") ? 1 - p : 1);
                c.raise[0] = -20 * k + 26 * Math.max(0, flop);
                c.raise[1] = -22 * k + 22 * Math.max(0, -flop);
                c.nod = -15 + 14 * flop;
                c.tilt = 40 * k;
                c.jaw = 0.5;
                c.fan = 0.2;
                c.snap = 1.8;
            }
            default -> {
            }
        }
    }

    static void place(Wings.Frame f, double age, double glow, double nest, Pieces.Sink out) {
        Vec3 hl = f.headUp.cross(f.headWay).normalize();
        out.piece("breast", f.chest, f.way, f.up, 1, 1, glow);
        Vec3 a = f.chest.subtract(f.way.scale(0.4)), d = f.hips.subtract(a);
        double l = Math.max(0.01, d.length());
        d = d.scale(1 / l);
        out.piece("rump", a, d, Pieces.square(d, f.hindUp), 1, l / 1.2, glow);
        Wings.neck(f, "neck", 2, 0.5, 0.05, glow, out);
        out.piece("head", f.head, f.headWay, f.headUp, 1, 1, glow);
        double open = f.jaw * 0.6;
        out.piece("bill", f.head.subtract(f.headUp.scale(0.12)).add(f.headWay.scale(0.2)), Turning.about(f.headWay, hl, open), Turning.about(f.headUp, hl, open), 1, 1, glow);
        for (int i = 0; i < 3; i++) {                               // a crest that goes up when it is angry
            Vec3 way = f.headWay.scale(-0.75).add(f.headUp.scale(0.4 + 0.5 * f.fan + 0.1 * i)).add(hl.scale(0.16 * (i - 1))).normalize();
            out.piece("crest", f.head.add(f.headUp.scale(0.3)).subtract(f.headWay.scale(0.1 * i)), way, Pieces.square(way, f.headUp), 1, 1 - 0.12 * i, glow);
        }
        for (int s = 0; s < 2; s++) Wings.wing(f, s, WING, LONG, 1, glow, out);
        Vec3 left = f.left();
        for (int i = 0; i < 5; i++) {                               // long ribbons of tail, spread like a hand
            Vec3 way = f.hindWay.scale(-1).add(left.scale((i - 2) * (0.12 + 0.36 * f.fan))).add(f.hindUp.scale(-0.1 + 0.05 * Math.sin(age * 0.2 + i))).normalize();
            out.piece(i % 2 == 0 ? "ribbon" : "ribbon_long", f.tail[0], way, Pieces.square(way, f.hindUp), 1, 1, glow);
        }
        Wings.legs(f, "leg", "shank", "claw", 0.8, 0.9, glow, out);
        if (nest <= 0.01) return;
        for (int i = 0; i < 10; i++) {                              // a nest of wind and straw turning round it
            double turn = age * (i % 2 == 0 ? 0.16 : -0.13) + i * 1.256, tip = 0.5 * Math.sin(i * 2.1 + age * 0.05), r = 2.4 * nest;
            Vec3 at = f.chest.lerp(f.hips, 0.4).add(Math.cos(turn) * r, tip * 1.8 + (i % 3 - 1) * 0.55, Math.sin(turn) * r), way = new Vec3(-Math.sin(turn), 0.25 * Math.cos(i), Math.cos(turn)).normalize();
            out.piece("twig", at, way, Pieces.square(way, new Vec3(0, 1, 0)), nest, nest, 1);
        }
    }
}
