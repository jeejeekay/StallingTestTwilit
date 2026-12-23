package IGoByJake.forlornfossil.orbit;

import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.body.Wings;
import net.minecraft.world.phys.Vec3;

/** How Perigee holds itself, and where its pieces go. */
final class PerigeeBody {
    private static final String[] WING = {"arm", "fore", "hand"};
    private static final double[] LONG = {1.5, 2.3, 2.7};

    private PerigeeBody() {
    }

    static void pose(Wings w, String move, int stage, double t, double n, boolean asleep, int side, double age) {
        Wings.Cues c = w.cues;
        c.rest();
        double p = n <= 1 ? 1 : t / n, in = Gait.ease(p * 1.4), out = 1 - Gait.ease(p);
        // it does not flap so much as trim itself: slow, stiff strokes, the head hung low between the shoulders
        c.flap = 0.55;
        c.head = new Vec3(0, 0.15 + 0.12 * Math.sin(age * 0.05), 1.45);
        c.nod = -14;
        if (asleep) {                                            // shut down: panels stowed, dish on its chest
            c.perch = c.fold = 1;
            c.height = 0.5;
            c.flap = 0;
            c.head = new Vec3(0.3, -0.5, 0.7);
            c.nod = -60;
            return;
        }
        switch (move) {
            case "wake" -> {
                c.perch = stage < 2 ? 1 : 0;
                c.fold = stage == 0 ? 1 : stage == 1 ? 1 - in : 0;
                c.height = 0.5 + 0.5 * (stage == 0 ? in : 1);
                c.flap = stage == 2 ? 1.3 : 0;
                c.nod = stage == 0 ? -60 + 70 * in : 10;
                c.head = new Vec3(0, 0.6 * (stage == 0 ? in : 1), 1.2);
                c.glance = stage == 1 ? 70 * Math.sin(t * 0.2) : 0;
            }
            case "flyby" -> {
                if (stage == 0) {
                    c.raise[0] = c.raise[1] = 34 * in;
                    c.pitch = 14 * in;
                } else {
                    c.sweep = stage == 1 ? 34 : 10;
                    c.flap = 0.05;
                    c.claws = 1;
                    c.head = new Vec3(0, 0, 1.7);
                }
                c.snap = 1.7;
            }
            case "panels" -> {                                    // a stroke for every salvo
                double u = stage == 1 ? (t % 14) / 14 : 0;
                c.pitch = 28;
                c.raise[0] = c.raise[1] = stage == 0 ? 44 * in : 44 - 78 * Gait.ease(u * 1.6);
                c.reach[0] = c.reach[1] = 22;
                c.flap = 0.1;
                c.snap = 2.2;
            }
            case "downlink", "launch" -> {
                double k = stage == 2 ? out : in;
                c.pitch = 34 * k;
                c.head = new Vec3(0, 1.3 * k, 0.8);
                c.nod = 64 * k;
                c.reach[0] = c.reach[1] = -18 * k;
                c.flap = 0.35;
                c.tilt = 20 * Math.sin(age * 0.12);
            }
            case "grab" -> {
                c.claws = 1;
                c.pitch = stage == 0 ? 10 : 26;
                c.head = new Vec3(0, -0.7, 1.2);
                c.nod = -62;
                c.flap = 1.7;
            }
            case "hurl" -> {
                double u = stage == 1 ? (t % 12) / 12 : 0;
                c.claws = stage == 1 ? 0.2 + 0.8 * u : 1;
                c.pitch = stage == 1 ? 40 - 50 * u : 30;
                c.flap = 1.2;
                c.snap = 2;
            }
            case "well" -> {
                double k = stage == 2 ? out : in;
                c.reach[0] = c.reach[1] = 74 * k;
                c.raise[0] = c.raise[1] = -12 * k;
                c.pitch = 20 * k;
                c.flap = 0.15;
                c.head = new Vec3(0, -0.4 * k, 0.9);
                c.nod = -50 * k;
            }
            case "reentry" -> {
                c.fold = stage == 0 ? 0 : 0.7;
                c.sweep = stage == 0 ? 20 * in : 60;
                c.flap = stage == 0 ? 1.6 : 0;
                c.pitch = stage == 0 ? 56 * in : -58;
                c.claws = stage == 1 ? 1 : 0;
                c.head = new Vec3(0, 0, 1.7);
                c.nod = stage == 0 ? 50 : -58;
                c.snap = 1.8;
            }
            case "blackout", "death" -> {
                double k = stage == 2 && move.equals("blackout") ? out : Gait.ease(t / 8 + stage), jerk = Math.sin(Math.floor(age / 3) * 1.9);
                c.perch = k;
                c.height = 1 - 0.55 * k;
                c.flap = 0;
                c.raise[0] = -24 * k + 5 * jerk;
                c.raise[1] = -30 * k - 4 * jerk;
                c.head = new Vec3(0.5 * k, -0.8 * k, 1.3);
                c.nod = -30 * k + 7 * jerk;
                c.tilt = 45 * k + 8 * jerk;
                c.snap = 1.7;
            }
            default -> {
            }
        }
    }

    static void place(Wings.Frame f, double age, double glow, double burning, Pieces.Sink out) {
        out.piece("bus", f.chest, f.way, f.up, 1, 1, glow);
        Vec3 a = f.chest.subtract(f.way.scale(0.7)), d = f.hips.subtract(a);
        double l = Math.max(0.01, d.length());
        d = d.scale(1 / l);
        out.piece("truss", a, d, Pieces.square(d, f.hindUp), 1, l / 1.2, glow);
        out.piece("engine", f.hips, f.hindWay, f.hindUp, 1, 1, burning > 0 ? 1 : glow * (0.5 + 0.5 * Math.abs(Math.sin(age * 0.07))));
        Wings.neck(f, "joint", 5, 0.4, -0.32, glow, out);
        out.piece("dish", f.head, f.headWay, f.headUp, 1, 1, glow);
        for (int s = 0; s < 2; s++) Wings.wing(f, s, WING, LONG, 1, glow, out);
        Vec3 left = f.left();
        for (int i = 0; i < 3; i++) {
            Vec3 way = f.hindWay.scale(-1).add(left.scale((i - 1) * (0.25 + 0.4 * f.fan))).normalize();
            out.piece("vane", f.tail[0], way, Pieces.square(way, f.hindUp), 1, 1, glow);
        }
        Wings.legs(f, "strut", "strut", "clamp", 0.95, 0.95, glow, out);
        for (int i = 0; i < 4; i++) {                                // bits that never came along quite as fast as the rest
            double turn = age * 0.03 + i * 1.6;
            Vec3 at = f.hips.add(Math.cos(turn) * 2.6, 0.9 * Math.sin(turn * 1.7 + i), Math.sin(turn) * 2.6), way = new Vec3(Math.cos(turn * 2.3), 0.4, Math.sin(turn * 2.1)).normalize();
            out.piece("flake", at, way, Pieces.square(way, new Vec3(0, 1, 0)), 1, 1, glow);
        }
    }
}
