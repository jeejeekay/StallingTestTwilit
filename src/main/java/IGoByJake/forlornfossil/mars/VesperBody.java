package IGoByJake.forlornfossil.mars;

import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.body.Wings;
import net.minecraft.world.phys.Vec3;

/** How Vesper holds herself, and where her pieces go. */
final class VesperBody {
    private static final String[] WING = {"arm", "fore", "hand"};
    private static final double[] LONG = {1.7, 2.5, 2.9};

    private VesperBody() {
    }

    /** @param hangs from the ceiling, 0 to 1 */
    static void pose(Wings w, String move, int stage, double t, double n, boolean asleep, boolean hangs, int side, double age) {
        Wings.Cues c = w.cues;
        c.rest();
        double p = n <= 1 ? 1 : t / n, in = Gait.ease(p * 1.4), out = 1 - Gait.ease(p);
        c.head = new Vec3(0, 0.3, 0.6);
        c.tilt = 7 * Math.sin(age * 0.07);                          // always listening
        if (asleep || hangs && move.isEmpty()) {                  // wrapped up in her own wings
            c.fold = 1;
            c.flap = 0;
            c.pitch = -178;
            c.raise[0] = c.raise[1] = -22;
            c.head = new Vec3(0, 0.1, 0.7);
            c.nod = asleep ? 60 : 20 + 12 * Math.sin(age * 0.06);
            c.glance = asleep ? 0 : 50 * Math.sin(age * 0.045);
            return;
        }
        switch (move) {
            case "wake" -> {
                c.fold = stage == 0 ? 1 - 0.4 * in : 0;
                c.flap = stage == 0 ? 0 : 1.7;
                c.pitch = stage == 0 ? -178 : stage == 1 ? -178 * (1 - in) : 26 * out;
                c.jaw = stage == 2 ? 1 : 0;
                c.snap = 1.6;
            }
            case "listen" -> {                                      // stock still in the air, ears going
                c.flap = 0.8;
                c.nod = 10 * Math.sin(age * 0.5);
                c.glance = 60 * Math.sin(age * 0.19);
                c.tilt = 26 * Math.sin(age * 0.27);
                c.jaw = stage == 1 ? 0.8 : 0.1;
                c.snap = 1.6;
            }
            case "swoop", "ring" -> {
                if (stage == 0) {
                    c.raise[0] = c.raise[1] = 46 * in;
                    c.pitch = 20 * in;
                } else {
                    c.sweep = stage == 1 ? 46 : 12;
                    c.flap = stage == 1 ? 0.12 : 1.4;
                    c.claws = 1;
                    c.jaw = 0.7;
                }
                c.snap = 1.9;
            }
            case "shriek" -> {
                double k = stage == 2 ? out : in;
                c.pitch = stage == 0 ? 30 * in : -6;
                c.head = new Vec3(0, 0.2, stage == 1 ? 0.95 : 0.4);
                c.jaw = stage == 1 ? 1 : 0.15 * k;
                c.reach[0] = c.reach[1] = 34 * k;
                c.flap = 0.6;
                c.snap = 1.7;
            }
            case "buffet" -> {
                double a = stage == 1 ? Math.sin(t * 0.7) : -in;
                c.raise[0] = c.raise[1] = 40 * -a;
                c.reach[0] = c.reach[1] = 26;
                c.flap = 0.3;
                c.pitch = 30;
                c.snap = 2.2;
            }
            case "roost" -> {
                c.pitch = stage == 2 ? -178 * out : -178 * in;
                c.fold = stage == 1 ? 1 : in * 0.8;
                c.flap = stage == 1 ? 0 : 1;
                c.jaw = stage == 1 ? 0.6 + 0.4 * Math.sin(age * 0.8) : 0;
                c.glance = 40 * Math.sin(age * 0.2);
                c.snap = 1.5;
            }
            case "drain" -> {
                c.claws = 1;
                c.jaw = stage == 1 ? 0.3 + 0.3 * Math.sin(age * 0.9) : 0.9;
                c.head = new Vec3(0, -0.45, 0.7);
                c.nod = -45;
                c.flap = 1.4;
                c.reach[0] = c.reach[1] = stage == 1 ? 60 : 0;
                c.pitch = 18;
            }
            case "swarm" -> {
                c.raise[0] = c.raise[1] = 34 * (stage == 2 ? out : in);
                c.pitch = 40;
                c.jaw = 0.6;
                c.flap = 0.6;
            }
            case "stunned", "death" -> {
                double k = stage == 2 && move.equals("stunned") ? out : Gait.ease(t / 8 + stage), twitch = Math.sin(age * 0.6);
                c.perch = k;
                c.height = 1 - 0.62 * k;
                c.fold = 0.3 * k + (move.equals("death") && stage > 0 ? 0.6 * p : 0);
                c.flap = 0.3;
                c.raise[0] = -30 * k + 8 * twitch;
                c.raise[1] = -24 * k - 9 * Math.sin(age * 0.47);
                c.nod = -20 * k + 10 * twitch;
                c.tilt = 34 * Math.sin(age * 0.3) * k;
                c.jaw = 0.4;
                c.snap = 1.6;
            }
            default -> {
            }
        }
    }

    static void place(Wings.Frame f, double age, double glow, double heartbeat, Pieces.Sink out) {
        out.piece("chest", f.chest, f.way, f.up, 1, 1, Math.min(1, glow * (0.5 + 0.7 * heartbeat)));
        Vec3 a = f.chest.subtract(f.way.scale(0.5)), d = f.hips.subtract(a);
        double l = Math.max(0.01, d.length());
        out.piece("belly", a, d.scale(1 / l), Pieces.square(d.scale(1 / l), f.hindUp), 1, l / 1.2, glow);
        Wings.neck(f, "neck", 2, 0.42, 0.08, glow, out);
        out.piece("head", f.head, f.headWay, f.headUp, 1, 1, glow);
        double open = f.jaw * 0.85;
        out.piece("jaw", f.head.subtract(f.headUp.scale(0.22)), f.headWay.scale(Math.cos(open)).subtract(f.headUp.scale(Math.sin(open))), f.headUp.scale(Math.cos(open)).add(f.headWay.scale(Math.sin(open))), 1, 1, glow);
        Vec3 hl = f.headUp.cross(f.headWay).normalize();
        for (int s = 0; s < 2; s++) {                               // ears as long as her head, never still
            double side = s == 0 ? 1 : -1, turn = 0.28 * Math.sin(age * 0.21 + s * 1.9) + 0.2 * Math.sin(age * 0.53 + s);
            Vec3 way = f.headUp.scale(0.9).add(hl.scale(side * (0.42 + 0.3 * turn))).add(f.headWay.scale(-0.12 + turn)).normalize();
            out.piece(s == 0 ? "ear_l" : "ear_r", f.head.add(f.headUp.scale(0.3)).add(hl.scale(side * 0.3)), way, Pieces.square(way, f.headWay.scale(-1)), 1, 1, glow);
            Wings.wing(f, s, WING, LONG, 1, glow, out);
            // skin between arm and flank
            Vec3 elbow = f.wing[s][1], hip = f.hips.add(f.left().scale(side * 0.4)), e = hip.subtract(elbow);
            double el = e.length();
            if (el > 0.05) out.piece(s == 0 ? "web_l" : "web_r", elbow, e.scale(1 / el), Pieces.square(e.scale(1 / el), f.up), 1, el / 2.0, glow);
        }
        Wings.tail(f, "tail", "tail_tip", 0.12, glow, out);
        Wings.legs(f, "leg", "leg", "claw", 0.85, 0.85, glow, out);
    }
}
