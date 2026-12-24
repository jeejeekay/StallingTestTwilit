package IGoByJake.forlornfossil.moon;

import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * The Crescent Ray's body: a short trunk, two wings of five spans each that beat like a slow wave, and a tail that trails wherever it
 * has been. Along the front of the wings runs the light of the moon, more of it the longer the fight goes on; its back is dark, and its
 * belly is the night sky, so that from below one sees stars where it is. It leans into its turns by itself. Plain maths only.
 */
public final class RayBody {
    public static final int SPANS = 5, TAIL = 8;
    /** How large it is drawn; one pixel of its model, in blocks. */
    public static final double SIZE = 1.45, PX = SIZE / 16;
    /** The five spans: how long. The same numbers as in tools/bestiary.py. */
    private static final double[] LONG = {14, 14, 14, 13, 11};
    /** How each span lies to the one before: raised, and swept back. */
    private static final double[] RISE = {4, 6, 4, 0, -4}, SWEEP = {10, 20, 24, 24, 22};
    /** How much of the light on it is lit. New: none, and it cannot be seen. */
    public static final int NEW = 0, CRESCENT = 1, HALF = 2, FULL = 3;

    public static final class Frame {
        public Vec3 at = Vec3.ZERO, way = new Vec3(0, 0, 1), up = new Vec3(0, 1, 0);
        /** How far each span is raised, left and right, in radians. */
        public final double[][] raise = new double[2][SPANS];
        /** How bright the light along each span is. */
        public final double[][] lit = new double[2][SPANS];
        /** Swept back; mouth; how bright the stars on its belly are; how much of it cannot be seen; its eyes. */
        public double sweep, jaw, sky, gone, eyes = 1;
        public final Vec3[] tail = new Vec3[TAIL];

        public void between(Frame a, Frame b, double t) {
            at = a.at.lerp(b.at, t);
            way = norm(a.way.lerp(b.way, t), b.way);
            up = Pieces.square(way, norm(a.up.lerp(b.up, t), b.up));
            for (int s = 0; s < 2; s++) for (int i = 0; i < SPANS; i++) {
                raise[s][i] = Mth.lerp(t, a.raise[s][i], b.raise[s][i]);
                lit[s][i] = Mth.lerp(t, a.lit[s][i], b.lit[s][i]);
            }
            sweep = Mth.lerp(t, a.sweep, b.sweep);
            jaw = Mth.lerp(t, a.jaw, b.jaw);
            sky = Mth.lerp(t, a.sky, b.sky);
            gone = Mth.lerp(t, a.gone, b.gone);
            eyes = Mth.lerp(t, a.eyes, b.eyes);
            for (int i = 0; i < TAIL; i++) tail[i] = a.tail[i].lerp(b.tail[i], t);
        }
    }

    public final Frame now = new Frame(), before = new Frame();
    private boolean made;
    private Vec3 was;
    private double yawed, climb, lean, beat;
    // what the move wants
    private double sweep, jaw, sky, gone, eyes, flap, pace, slap, dip, snap;
    /** In degrees; not a number = as it flies. */
    private double bank, pitch;
    private boolean limp;

    public boolean ready() {
        return made;
    }

    private static Vec3 norm(Vec3 a, Vec3 or) {
        return a.lengthSqr() < 1.0E-6 ? or : a.normalize();
    }

    /**
     * @param moon which moon it is just now; side = which wing is the lit one, for the half
     */
    public void pose(String move, int stage, double t, double n, boolean asleep, int moon, int side, double age) {
        double p = Mth.clamp(t / Math.max(1, n), 0, 1), in = stage == 0 ? Gait.ease(p) : stage == 1 ? 1 : 1 - Gait.ease(p);
        jaw = slap = dip = sweep = 0;
        sky = 0.45;
        gone = moon == NEW ? 0.75 : 0;
        eyes = 1;
        flap = 15;
        pace = 0.15;
        snap = 0.2;
        bank = pitch = Double.NaN;
        limp = move.equals("daze");
        if (asleep) {                                              // flat on the floor of the sea under a little dust, as dark as it is
            flap = 0.6;
            pace = 0.05;
            slap = -14;
            gone = 0.35;
            eyes = sky = 0;
            bank = pitch = 0;
            limp = true;
            for (double[] l : now.lit) java.util.Arrays.fill(l, 0.02);
            return;
        }
        switch (move) {
            case "wake" -> {
                flap = stage == 0 ? 1 + 5 * p : 30;
                slap = stage == 0 ? -14 : 0;
                pace = stage == 0 ? 0.9 : 0.34;
                eyes = stage == 0 ? p * 0.5 : 1;
                if (stage == 0) bank = 4 * Math.sin(t * 1.3) * p;
                pitch = stage == 0 ? 0 : t < 26 ? -34 : 0;
                jaw = stage == 1 && t > 22 && t < 40 ? 1 : 0;
            }
            case "swoop", "hunt" -> {
                boolean dark = move.equals("hunt");
                sweep = stage == 1 ? 26 : 8 * in;
                flap = stage == 1 ? 3 : dark ? 5 : 22;
                pace = stage == 0 ? 0.24 : 0.15;
                jaw = stage == 1 || !dark && t > 8 || dark && stage == 0 && t > 28 ? 0.9 : 0;
                if (dark) {
                    gone = stage == 0 ? t < 28 ? 1 : 0.55 : 0.3;
                    eyes = stage == 0 && t < 28 ? 0 : 1.6;
                    sky = 0.3;                                     // a few stars too many: that is all there is to see of it
                }
            }
            case "slices" -> {                                     // every time a wing comes down, one goes
                flap = 8;
                slap = stage == 1 ? 40 * Math.sin(Math.PI * 2 * ((t + 4) % 16) / 16.0) : 24 * in;
                pitch = stage == 0 ? -16 * in : -10;
                snap = 0.5;
            }
            case "loop" -> {
                flap = 4;
                slap = stage == 0 ? 52 * in : stage == 1 ? -34 : 0;
                pitch = stage == 0 ? -24 * in : 8;
                snap = 0.5;
            }
            case "scythe" -> {                                     // on edge, one wing down
                bank = (stage == 2 ? 86 * in : 86 * Math.min(1, stage == 0 ? p * 1.6 : 1)) * side;
                flap = 2;
                pitch = 0;
                snap = 0.35;
            }
            case "starfall" -> {                                   // hangs over you with its belly showing, and shakes them loose
                flap = stage == 1 ? 10 : 5;
                pace = stage == 1 ? 0.9 : 0.1;
                bank = 0;
                pitch = -58 * in;
                sky = stage == 0 ? 0.45 + 0.75 * in : 1.2 - 0.5 * p;
                sweep = -8 * in;
                snap = 0.35;
            }
            case "clap" -> {                                       // comes down low with its wings straight up, brings them together under it, and lies there
                double q = stage == 1 ? t : 99;
                slap = stage == 0 ? 74 * in : q < 4 ? -52 : stage == 1 ? -16 : 0;
                flap = 2;
                pitch = stage == 0 ? -26 * in : 0;
                bank = 0;
                snap = 0.6;
                jaw = stage == 1 && t > 5 ? 0.35 + 0.2 * Math.sin(t * 0.4) : 0;          // out of breath
            }
            case "brood" -> {
                dip = 1;
                flap = 26;
                pace = 0.5;
                jaw = stage == 1 ? 1 : 0;
                gone = 0.3;
            }
            case "buffet" -> {
                slap = stage == 0 ? 58 * in : stage == 1 ? -44 : 0;
                flap = 2;
                pitch = stage == 0 ? -34 * in : -20;
                bank = 0;
                snap = 0.6;
            }
            case "daze" -> {
                flap = stage == 1 ? 3 : 0;
                pace = 0.5;
                slap = -9;
                bank = 11 * side;
                pitch = stage == 0 ? 30 : 5;
                jaw = 0.8;
                eyes = 0.3;
                snap = 0.35;
            }
            case "death" -> {                                      // up once more, all of it lit; then it comes down, and its stars go home
                flap = stage == 0 ? 20 : 3;
                pace = stage == 0 ? 0.3 : 0.1;
                pitch = stage == 0 ? -40 * in : 0;
                bank = stage == 0 ? 0 : 16 * Math.sin(t * 0.12) * Math.max(0, 1 - t / 30);
                slap = stage == 0 ? 0 : -12;
                sky = stage == 0 ? 1.2 : Math.max(0, 1.2 - t / 30);
                eyes = stage == 0 ? 1 : Math.max(0, 1 - t / 20);
                gone = stage == 0 ? 0 : 0.7 * p;
                limp = stage == 1;
            }
            default -> {
            }
        }
        for (int s = 0; s < 2; s++) for (int i = 0; i < SPANS; i++) {
            boolean left = s == 0;
            double want = switch (moon) {
                case CRESCENT -> i < 1 ? 0.12 : i < 2 ? 0.45 : 1;
                case HALF -> left == side > 0 ? 1 : 0.02;
                case FULL -> 1;
                default -> 0;
            };
            if (move.equals("death") && stage == 0) want = 1;
            if (move.equals("death") && stage == 1) want = Mth.clamp((left ? i + 5 : 4 - i) - t / 4.5 + 1, 0, 1);
            now.lit[s][i] = made ? Mth.lerp(0.2, now.lit[s][i], want) : want;
        }
    }

    /** One tick: c = where its middle is, yaw as the entity has it. */
    public void tick(Vec3 c, float yaw) {
        boolean fresh = !made;
        if (!fresh) before.between(now, now, 0);
        Vec3 v = was == null ? Vec3.ZERO : c.subtract(was);
        if (v.length() > 4) v = Vec3.ZERO;                          // put there, not flown
        double turned = was == null ? 0 : Mth.wrapDegrees(yaw - yawed);
        was = c;
        yawed = yaw;
        double flat = v.horizontalDistance();
        climb = Mth.lerp(0.2, climb, flat + Math.abs(v.y) < 0.02 ? 0 : -Math.toDegrees(Math.atan2(v.y, Math.max(0.12, flat))) * 0.75);
        lean = Mth.lerp(0.14, lean, Mth.clamp(turned * -7, -52, 52));
        double toBank = Double.isNaN(bank) ? lean : bank, toPitch = Double.isNaN(pitch) ? climb : pitch;
        beat += pace * (1 + Mth.clamp(v.y * 1.4, -0.7, 0.9));
        double q = fresh ? 1 : snap;
        now.sweep = Mth.lerp(q, now.sweep, sweep);
        now.jaw = Mth.lerp(fresh ? 1 : 0.3, now.jaw, jaw);
        now.sky = Mth.lerp(fresh ? 1 : 0.2, now.sky, sky);
        now.gone = Mth.lerp(fresh ? 1 : 0.14, now.gone, gone);
        now.eyes = Mth.lerp(fresh ? 1 : 0.35, now.eyes, eyes);
        // which way it points: heading, nose up or down, and over to one side
        double a = Math.toRadians(yaw), e = Math.toRadians(toPitch);
        Vec3 f = new Vec3(-Math.sin(a), 0, Math.cos(a)), l = new Vec3(f.z, 0, -f.x), up = new Vec3(0, 1, 0);
        Vec3 way = f.scale(Math.cos(e)).subtract(up.scale(Math.sin(e))), top = up.scale(Math.cos(e)).add(f.scale(Math.sin(e)));
        double b = Math.toRadians(toBank);
        top = top.scale(Math.cos(b)).add(l.scale(Math.sin(b)));       // + = its left wing goes down
        double k = fresh ? 1 : 0.2 + snap;
        now.way = norm(now.way.lerp(way, Math.min(1, k)), way);
        now.up = Pieces.square(now.way, norm(now.up.lerp(top, Math.min(1, k)), top));
        now.at = c;
        for (int s = 0; s < 2; s++) for (int i = 0; i < SPANS; i++) {
            double wave = flap * Math.sin(beat - i * 0.62) * (0.55 + 0.3 * i) * 0.75, open = RISE[i] + wave + slap * (i < 3 ? 0.42 : 0.2) + dip * 6;
            double want = Math.toRadians(open);
            now.raise[s][i] = fresh ? want : Mth.lerp(Math.max(0.5, snap), now.raise[s][i], want);
        }
        // the tail goes where the rest has been
        Vec3 root = c.subtract(now.way.scale(13 * PX)).add(now.up.scale(2 * PX));
        double step = 14 * PX;
        for (int i = 0; i < TAIL; i++) {
            Vec3 from = i == 0 ? root : now.tail[i - 1], back = i == 0 ? now.way.scale(-1) : i == 1 ? now.tail[0].subtract(root) : now.tail[i - 1].subtract(now.tail[i - 2]);
            if (fresh) now.tail[i] = from.add(back.normalize().scale(step));
            else {
                Vec3 to = now.tail[i].add(v.scale(0.12)).add(0, limp ? -0.12 : -0.012, 0).subtract(from), stiff = norm(back, now.way.scale(-1));
                to = norm(to, stiff).lerp(stiff, 0.22);
                now.tail[i] = from.add(norm(to, stiff).scale(step));
            }
        }
        made = true;
        if (fresh) before.between(now, now, 0);
    }

    // ------------------------------------------------------------------ what the fight has to know

    /** The tip of one of its wings. */
    public Vec3 tip(int s) {
        Vec3[] w = {null};
        wing(now, s, (i, at, out, fwd, top) -> w[0] = at.add(out.scale(LONG[i] * PX)));
        return w[0];
    }

    /** The middle of one of its wings. */
    public Vec3 half(int s) {
        Vec3[] w = {null};
        wing(now, s, (i, at, out, fwd, top) -> {
            if (i == 2) w[0] = at;
        });
        return w[0];
    }

    private interface Span {
        void span(int i, Vec3 at, Vec3 out, Vec3 forward, Vec3 top);
    }

    /** Goes along a wing, joint by joint. */
    private static void wing(Frame f, int side, Span what) {
        Vec3 g = f.way, n = f.up, o = n.cross(g).normalize().scale(side == 0 ? 1 : -1);
        Vec3 at = f.at.add(o.scale(8 * PX)).add(n.scale(3 * PX));
        for (int i = 0; i < SPANS; i++) {
            double a = f.raise[side][i], b = Math.toRadians(SWEEP[i] + f.sweep * (i == 0 ? 1 : 0.35));
            Vec3 o1 = o.scale(Math.cos(a)).add(n.scale(Math.sin(a))), n1 = n.scale(Math.cos(a)).subtract(o.scale(Math.sin(a)));
            Vec3 o2 = o1.scale(Math.cos(b)).subtract(g.scale(Math.sin(b))), g2 = g.scale(Math.cos(b)).add(o1.scale(Math.sin(b)));
            o = o2;
            n = n1;
            g = g2;
            what.span(i, at, o, g, n);
            at = at.add(o.scale(LONG[i] * PX));
        }
    }

    private static int mix(int a, int b, double t) {
        t = Mth.clamp(t, 0, 1);
        return (int) Mth.lerp(t, a >> 16 & 255, b >> 16 & 255) << 16 | (int) Mth.lerp(t, a >> 8 & 255, b >> 8 & 255) << 8 | (int) Mth.lerp(t, a & 255, b & 255);
    }

    public static void place(Frame f, double age, Pieces.Sink out) {
        double k = SIZE;
        String skin = ";" + mix(0x3A4270, 0x05060C, f.gone), over = ";" + mix(0x2B3158, 0x04050A, f.gone), under = ";" + mix(0x5A4C8C, 0x06070E, f.gone);
        int light = 0xEAF2FF;
        Vec3 w = f.way, u = f.up, l = u.cross(w).normalize(), c = f.at;
        double night = Mth.clamp(0.25 + f.sky, 0, 1);
        out.piece("torso" + skin, c, w, u, k, k, 0);
        out.piece("belly", c, w, u, k, k, night);
        Vec3 h = c.add(w.scale(12 * PX));
        out.piece("head" + over, h, w, u, k, k, 0);
        double open = Math.toRadians(4 + 34 * f.jaw);
        Vec3 jw = w.scale(Math.cos(open)).subtract(u.scale(Math.sin(open)));
        out.piece("jaw" + under, h.subtract(u.scale(2 * PX)), jw, u.scale(Math.cos(open)).add(w.scale(Math.sin(open))), k, k, 0);
        for (int s = 0; s < 2; s++) {
            Vec3 o = l.scale(s == 0 ? 1 : -1);
            if (f.eyes > 0.05) out.piece("eye;" + mix(0x0A0E08, 0xC9FF6A, f.eyes), h.add(o.scale(5.6 * PX)).add(w.scale(5 * PX)).subtract(u.scale(1.4 * PX)), w, u, k * (0.8 + 0.25 * f.eyes), k, Math.min(1, f.eyes));
            Vec3 lw = w.scale(0.95).add(o.scale(0.26)).normalize();
            out.piece((s == 0 ? "lobe_l" : "lobe_r") + over, h.add(o.scale(5.4 * PX)).add(w.scale(5 * PX)), lw, u, k, k, 0);
            String n = s == 0 ? "_l" : "_r";
            int side = s;
            wing(f, s, (i, at, along, g, top) -> {
                double lit = f.lit[side][i] * (1 - 0.9 * f.gone);
                out.piece("wing" + i + n + (i % 2 == 0 ? skin : over), at, g, top, k, k, 0);
                out.piece("rim" + i + n + ";" + mix(0x141A34, light, lit), at, g, top, k, k, lit);
                out.piece("night" + i + n, at, g, top, k, k, night);       // the sky, on the side that is turned to you
                double shine = Mth.clamp((0.55 + 0.45 * Math.sin(age * 0.13 + i * 2.1 + side * 3.3)) * f.sky * 1.6, 0, 1);
                out.piece("stars" + i + n + ";" + mix(0x1A2040, 0xF4F8FF, shine), at, g, top, k, k, shine);
            });
        }
        Vec3 root = c.subtract(w.scale(13 * PX)).add(u.scale(2 * PX));
        for (int i = 0; i < TAIL; i++) {
            Vec3 a = i == 0 ? root : f.tail[i - 1], d = f.tail[i].subtract(a);
            double far = d.length();
            if (far < 0.01) continue;
            d = d.scale(1 / far);
            out.piece("tail" + (i % 2 == 0 ? over : skin), a, d, Pieces.square(d, u), k * (1.15 - i * 0.1), far / (14 * PX) * k, 0);
            if (i == TAIL - 1) {
                double lit = Math.max(f.lit[0][4], f.lit[1][4]) * (1 - 0.9 * f.gone);
                out.piece("tail_blade;" + mix(0x141A34, light, lit), f.tail[i], d, Pieces.square(d, u), k, k, lit);
            }
        }
    }
}
