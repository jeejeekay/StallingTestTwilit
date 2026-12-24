package IGoByJake.forlornfossil.venus;

import IGoByJake.forlornfossil.body.Beast;
import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** How the Radamander holds itself, and where its pieces go. The same on both sides. */
public final class NewtBody {
    public static final Beast PIECES = new Beast(Gait.Build.NEWT, 4, 0.5, 1, 0.75, 0.04, 0, 0.12, 0.35, 0.52);
    /** One half of it, against the whole. */
    public static final double HALF = 0.74;

    private NewtBody() {
    }

    public static void pose(Gait g, String move, int stage, double t, double n, boolean asleep, int side, double age) {
        Gait.Cues c = g.cues;
        c.rest();
        double k = g.build.stand() / Gait.Build.NEWT.stand(), p = Mth.clamp(t / Math.max(1, n), 0, 1), in = stage == 0 ? Gait.ease(p) : stage == 1 ? 1 : 1 - Gait.ease(p);
        c.head = new Vec3(Math.sin(age * 0.06) * 0.1, 0.06 + 0.03 * Math.sin(age * 0.1), 0.75).scale(k);
        c.lash = Math.sin(age * 0.09) * 1.1;
        c.nod = 4;
        c.jaw = 0.03;
        if (asleep) {
            flat(c, 0.55, age, k);
            c.glance = 50;
            c.swing = 38;
            c.lash = 2.4;
            return;
        }
        switch (move) {
            case "wake" -> {
                if (stage == 0) {
                    flat(c, 0.55 * (1 - in), age, k);
                    c.swing = 38 * (1 - in);
                } else gape(c, in, age, k);
            }
            case "spit" -> {
                double b = stage == 1 ? Math.sin(t % 11 / 11 * Math.PI) : 0;
                gape(c, stage == 1 ? 0.6 + 0.4 * b : in * 0.5, age, k);
                c.nod = 22 * in - 14 * b;
                c.snap = 1.5;
            }
            case "snap" -> {
                if (stage == 0) {                                   // back on its haunches, chin up, tail going
                    c.fore = 1 + 0.45 * in;
                    c.hind = 1 - 0.42 * in;
                    c.nod = 20 * in;
                    c.head = new Vec3(0, 0.16 * in, 0.75 - 0.42 * in).scale(k);
                    c.jaw = 0.9 * in;
                    c.lash = Math.sin(age * 0.9) * 2 * in;
                } else {
                    c.head = new Vec3(0, 0.08, 1).scale(k);
                    c.jaw = stage == 1 && t < 6 ? 1.1 : 0.05;
                    c.snap = 2;
                }
            }
            case "tail" -> {                                        // drawn round to one side, and then straight out behind it, for the whole of it is going round
                c.swing = side * (stage == 0 ? 40 * in : stage == 1 ? 40 * (1 - Math.min(1, t / 4)) - 12 : 0);
                c.lash = side * (stage == 0 ? 4 * in : stage == 1 ? -3 : 0);
                c.hind = 1 + 0.35 * in;
                c.fore = 1 - 0.3 * in;
                c.glance = side * 30 * in;
                c.jaw = 0.4 * in;
                c.snap = stage == 1 ? 2 : 1.2;
            }
            case "tongue" -> {
                c.head = new Vec3(0, 0.22, 0.7).scale(k);
                c.nod = 6 * in;
                c.jaw = stage == 1 ? 0.9 : 0.35 * in;
                c.fore = 1 + 0.15 * in;
                c.snap = 1.6;
            }
            case "skitter" -> {
                if (stage == 0 || stage == 1 && side < 0) {         // a spring: chest on the floor, tail right round, trembling
                    double q = stage == 0 ? in : 1;
                    c.head = new Vec3(0, -0.1, 0.75 - 0.3 * q).scale(k);
                    c.fore = 1 - 0.5 * q;
                    c.hind = 1 - 0.2 * q;
                    c.swing = 34 * q + 2 * Math.sin(t * 2.3) * q;
                    c.lash = 5 * q;
                    c.glance = -24 * q;
                    c.jaw = 0.5 * q;
                    c.snap = 1.6;
                } else if (stage == 1) {                           // straight as an arrow, legs along its sides
                    c.air = true;
                    c.stretch = 1.1;
                    c.head = new Vec3(0, 0.02, 1.05).scale(k);
                    c.nod = 0;
                    c.jaw = 0.6;
                    c.lash = 0;
                    c.snap = 2.2;
                } else {
                    c.fore = 1 - 0.4 * in;
                    c.hind = 1 - 0.3 * in;
                    c.lash = Math.sin(age * 0.8) * 3 * in;
                }
            }
            case "pulse", "meltdown", "split" -> {
                double b = move.equals("pulse") ? Math.max(0, Math.sin(t / 18 * Math.PI * 2)) : 0.5 + 0.5 * Math.sin(age * (0.4 + 0.6 * p));
                c.fore = 1 + (0.6 + 0.2 * b) * in;
                c.hind = 1 + (0.5 + 0.2 * b) * in;
                c.head = new Vec3(0, 0.34 * in, 0.7).scale(k);
                c.nod = 4 + 30 * in;
                c.jaw = 0.7 * in;
                c.lash = Math.sin(age * 1.1) * 3 * in;
            }
            case "bond" -> {
                c.fore = 1 + 0.35 * in;
                c.hind = 1 + 0.2 * in;
                c.jaw = 0.9 * in;
                c.nod = 8 * in;
            }
            case "tend" -> {
                c.head = new Vec3(0, stage == 1 ? -0.16 : 0, 0.8).scale(k);
                c.nod = stage == 1 ? -18 : 0;
                c.jaw = stage == 1 ? 0.45 : 0.05;
                c.lash = Math.sin(age * 0.3) * 2;
            }
            case "spray" -> {                                       // hangs its head down and lets go
                gape(c, in, age, k);
                c.head = new Vec3(0.12 * Math.sin(age * 0.3), 0.5 * in, 0.6).scale(k);
                c.nod = 62 * in;
                c.jaw = 1.2 * in;
                c.snap = 1.3;
            }
            case "drop" -> {
                if (stage == 0) {                                   // the front of it lets go first
                    double q = Mth.clamp((t - 24) / 22, 0, 1);
                    c.fore = 1 + 0.9 * q * (0.85 + 0.15 * Math.sin(age * 0.5));
                    c.head = new Vec3(0, 0.3 * q, 0.75).scale(k);
                    c.nod = 40 * q;
                    c.jaw = 0.8 * q;
                    c.lash = Math.sin(age * 0.7) * 3 * q;
                } else c.fore = c.hind = 1 - 0.45 * in;
            }
            case "leap" -> {
                if (stage == 0) {
                    c.fore = c.hind = 1 - 0.5 * in;
                    c.nod = 14 * in;
                    c.lash = Math.sin(age * 0.9) * 3 * in;
                    c.swing = 9 * Math.sin(t * 0.8) * in;
                }
                else if (stage == 1) {
                    c.air = true;
                    c.stretch = 1 - 1.6 * p;
                    c.nod = 26 - 60 * p;
                    c.jaw = 0.8;
                } else c.fore = c.hind = 1 - 0.35 * in;
            }
            case "belly" -> {                                       // on its back
                c.roll = side * 168 * (stage == 0 ? in : stage == 1 ? 1 : in);
                c.fore = c.hind = 0.62;
                c.head = new Vec3(Math.sin(age * 0.6) * 0.2, 0, 0.8).scale(k);
                c.lash = Math.sin(age * 0.7) * 4;
                c.jaw = 0.5;
            }
            case "puddle" -> flat(c, in, age, k);
            case "death" -> flat(c, stage == 0 ? 0.6 * in : 1, age * (stage == 0 ? 6 : 1), k);
            default -> {
            }
        }
    }

    private static void gape(Gait.Cues c, double q, double age, double k) {
        c.head = new Vec3(0, 0.06 + 0.3 * q, 0.75).scale(k);
        c.nod = 4 + 24 * q;
        c.jaw = 0.05 + 0.95 * q;
        c.fore = 1 + 0.4 * q;
        c.lash = Math.sin(age * 0.8) * 2.4 * q;
    }

    /** Runs out like something spilt. */
    private static void flat(Gait.Cues c, double q, double age, double k) {
        c.fore = 1 - 0.62 * q;
        c.hind = 1 - 0.62 * q;
        c.curl = q;
        c.head = new Vec3(0, 0.06 - 0.3 * q + 0.02 * Math.sin(age * 0.06), 0.75).scale(k);
        c.nod = 4 - 4 * q;
        c.lash = 0;
        c.jaw = 0;
    }

    /**
     * @param size how big it is; swell how full its glands are; lick how far its tongue is out, in blocks; melt how far it has run out, 0 to 1
     */
    public static void place(Gait.Frame f, double size, double age, double glow, double swell, double lick, double melt, Pieces.Sink all) {
        Pieces.Sink out = melt < 0.01 ? all : (n, at, w, u, wide, along, g) -> all.piece(n, at, w, u, wide * (1 + 0.35 * melt), along, g);
        PIECES.place(f, size, age, glow, out);
        Vec3 w = f.headWay, u = f.headUp, l = u.cross(w).normalize();
        // gills: three fronds a side, fanning as it breathes
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 3; i++) {
            double a = 0.35 + i * 0.42 + 0.14 * Math.sin(age * 0.13 + i) + swell * 0.25;
            Vec3 way = l.scale(s * Math.cos(a)).add(u.scale(Math.sin(a))).add(w.scale(-0.55 - 0.1 * i)).normalize();
            out.piece("frond", f.head.add(l.scale(0.42 * s * size)).add(u.scale((0.02 + 0.12 * i) * size)).add(w.scale(-0.36 * size)), way, Pieces.square(way, u), size, size * (1 - 0.1 * i), glow + swell * 0.4);
        }
        // a row of glands down the back; they fill before anything bad
        Vec3 a = f.chest, b = f.hips, m = f.back.scale(2).subtract(a.add(b).scale(0.5));
        for (int i = 0; i < 6; i++) {
            double t = i / 5.0;
            Vec3 at = Pieces.curve(a, m, b, t), up = f.foreUp.lerp(f.hindUp, t).normalize(), way = f.foreWay.lerp(f.hindWay, t).normalize(), side = up.cross(way).normalize();
            double q = size * (0.75 + 0.5 * swell * (0.8 + 0.2 * Math.sin(age * 0.5 + i)) + 0.05 * Math.sin(age * 0.15 + i * 1.7));
            for (int s = -1; s <= 1; s += 2) out.piece("gland", at.add(up.scale(0.5 * size)).add(side.scale(0.24 * s * size)), way, up, q, q, Math.min(1, glow + swell));
        }
        if (lick <= 0.05) return;
        Vec3 from = f.head.add(w.scale(0.7 * size)).add(u.scale(-0.12 * size));
        int k = Math.max(1, (int) Math.round(lick));
        for (int i = 0; i < k; i++) out.piece(i == k - 1 ? "tongue_tip" : "tongue", from.add(w.scale(lick * i / k)), w, u, size, lick / k, 0.8);
    }
}
