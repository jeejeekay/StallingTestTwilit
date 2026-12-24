package IGoByJake.forlornfossil.moon;

import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * The Crescent Ray's body: a short trunk, two wings of five spans each that beat like a slow wave and can close round it until it is a
 * ball, and a tail that trails wherever it has been. Along the front of the wings runs the light of the moon, as much of it as the
 * moon it is just now has. It leans into its turns by itself. Plain maths only.
 */
public final class RayBody {
    public static final int SPANS = 5, TAIL = 8;
    /** How large it is drawn; one pixel of its model, in blocks; how thick it is as a ball. */
    public static final double SIZE = 1.45, PX = SIZE / 16, BALL = 2.15;
    /** The five spans: how long, how deep ahead and behind. The same numbers as in tools/bestiary.py. */
    private static final double[] LONG = {14, 14, 14, 13, 11}, DEEP = {26, 23, 19, 14, 9};
    /** How each span lies to the one before: raised, and swept back; and how far down it goes to close the ball. */
    private static final double[] RISE = {4, 6, 4, 0, -4}, SWEEP = {10, 20, 24, 24, 22}, WRAP = {26, 40, 40, 38, 36};
    /** The moons it goes through. */
    public static final int NEW = 0, CRESCENT = 1, HALF = 2, FULL = 3, ECLIPSE = 4;

    public static final class Frame {
        public Vec3 at = Vec3.ZERO, way = new Vec3(0, 0, 1), up = new Vec3(0, 1, 0);
        /** How far each span is raised, left and right, in radians. */
        public final double[][] raise = new double[2][SPANS];
        /** How bright the light along each span is. */
        public final double[][] lit = new double[2][SPANS];
        /** 0 spread, 1 a ball; swept back; mouth; 0 dark as the night, 1 bright as the moon; how much of it cannot be seen; how warm its light is; its eyes. */
        public double wrap, sweep, jaw, day, gone, warm, eyes = 1;
        public final Vec3[] tail = new Vec3[TAIL];

        double round() {
            return Mth.clamp((wrap - 0.45) / 0.45, 0, 1);
        }

        /** Its trunk: in the middle, and as a ball on the outside of it. */
        public Vec3 trunk() {
            return at.add(up.scale(24 * PX * round()));
        }

        public void between(Frame a, Frame b, double t) {
            at = a.at.lerp(b.at, t);
            way = norm(a.way.lerp(b.way, t), b.way);
            up = Pieces.square(way, norm(a.up.lerp(b.up, t), b.up));
            for (int s = 0; s < 2; s++) for (int i = 0; i < SPANS; i++) {
                raise[s][i] = Mth.lerp(t, a.raise[s][i], b.raise[s][i]);
                lit[s][i] = Mth.lerp(t, a.lit[s][i], b.lit[s][i]);
            }
            wrap = Mth.lerp(t, a.wrap, b.wrap);
            sweep = Mth.lerp(t, a.sweep, b.sweep);
            jaw = Mth.lerp(t, a.jaw, b.jaw);
            day = Mth.lerp(t, a.day, b.day);
            gone = Mth.lerp(t, a.gone, b.gone);
            warm = Mth.lerp(t, a.warm, b.warm);
            eyes = Mth.lerp(t, a.eyes, b.eyes);
            for (int i = 0; i < TAIL; i++) tail[i] = a.tail[i].lerp(b.tail[i], t);
        }
    }

    public final Frame now = new Frame(), before = new Frame();
    private boolean made;
    private Vec3 was;
    private double yawed, climb, lean, beat;
    // what the move wants
    private double wrap, sweep, jaw, day, gone, warm, eyes, flap, pace, slap, dip, snap;
    /** In degrees; not a number = as it flies. */
    private double bank, pitch;
    private double roll;
    private boolean limp;

    public boolean ready() {
        return made;
    }

    private static Vec3 norm(Vec3 a, Vec3 or) {
        return a.lengthSqr() < 1.0E-6 ? or : a.normalize();
    }

    /** How far it has rolled, as a ball: add to it as it goes. */
    public void rolls(double by) {
        roll += by;
    }

    /**
     * @param moon which moon it is just now; side = which wing is the lit one, for the half
     */
    public void pose(String move, int stage, double t, double n, boolean asleep, int moon, int side, double age) {
        double p = Mth.clamp(t / Math.max(1, n), 0, 1), in = stage == 0 ? Gait.ease(p) : stage == 1 ? 1 : 1 - Gait.ease(p);
        wrap = jaw = slap = dip = sweep = 0;
        day = moon == FULL ? 0.22 : 0;
        warm = moon == ECLIPSE ? 1 : 0;
        gone = moon == NEW ? 0.75 : 0;
        eyes = 1;
        flap = 15;
        pace = 0.15;
        snap = 0.2;
        bank = pitch = Double.NaN;
        limp = move.equals("daze");
        if (asleep) {                                              // one of these moons is not a moon
            wrap = day = 1;
            flap = gone = 0;
            eyes = 0;
            bank = pitch = 0;
            for (double[] l : now.lit) java.util.Arrays.fill(l, 1);
            return;
        }
        switch (move) {
            case "wake" -> {
                wrap = stage == 0 ? 1 : Math.max(0, 1 - t / 16);
                day = wrap;
                flap = stage == 0 ? 0 : 30;
                pace = 0.34;
                eyes = stage == 0 ? 0 : 1;
                if (stage == 0) bank = 7 * Math.sin(t * 1.3) * p;
                else pitch = t < 26 ? -34 : 0;
                jaw = stage == 1 && t > 22 && t < 40 ? 1 : 0;
            }
            case "wax" -> {                                        // folds, and opens as something else
                wrap = stage == 0 ? 0.55 * in : stage == 1 ? Math.max(0, 0.55 - t / 9) : 0;
                flap = 24;
                pace = 0.3;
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
                }
            }
            case "slices" -> {                                     // every time a wing comes down, one goes
                flap = 8;
                slap = stage == 1 ? 40 * Math.sin(Math.PI * 2 * ((t + 4) % 12) / 12.0) : 24 * in;
                pitch = stage == 0 ? -16 * in : -10;
                snap = 0.5;
            }
            case "loop" -> {
                flap = 4;
                slap = stage == 0 ? 52 * in : stage == 1 ? -34 : 0;
                pitch = stage == 0 ? -24 * in : 8;
                snap = 0.5;
            }
            case "scythe" -> {                                     // on edge, the lit wing down
                bank = (stage == 2 ? 86 * in : 86 * Math.min(1, stage == 0 ? p * 1.6 : 1)) * side;
                flap = 2;
                pitch = 0;
                snap = 0.35;
            }
            case "halves" -> {
                double beat = stage == 1 ? t % 24 : 0;
                flap = 4;
                bank = stage == 0 ? 0 : (beat < 17 ? -24 * Math.min(1, beat / 8) : 34) * side;
                pitch = 0;
                snap = 0.5;
            }
            case "boulder" -> {
                wrap = stage == 0 ? Gait.ease((p - 0.3) / 0.6) : stage == 1 ? 1 : 1 - Gait.ease(p * 1.5);
                day = wrap;
                flap = 12 * (1 - wrap);
                pitch = bank = 0;
                snap = 0.35;
                eyes = 1 - wrap;
            }
            case "eclipse" -> {
                flap = 6;
                pace = 0.08;
                bank = pitch = 0;
                sweep = -10 * in;
                day = 0;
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
                wrap = stage == 0 ? Math.max(0, 1 - t / 6) : 0;
                day = stage == 0 ? wrap : 0;
                flap = stage == 1 ? 3 : 0;
                pace = 0.5;
                slap = -9;
                bank = 11 * side;
                pitch = 5;
                jaw = 0.8;
                eyes = 0.3;
                snap = 0.35;
            }
            case "death" -> {                                      // full once more, and then it wanes
                wrap = stage == 0 ? Gait.ease(p * 1.2) : 1;
                day = stage == 0 ? wrap : Math.max(0, 1 - t / 40);
                flap = 0;
                bank = pitch = 0;
                eyes = 0;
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
                case ECLIPSE -> 0.8 + 0.2 * Math.sin(age * 0.5 + i * 1.7 + s * 2);
                default -> 0;
            };
            if (move.equals("death") && stage == 1) want = Mth.clamp((left ? i + 5 : 4 - i) - t / 4.5 + 1, 0, 1);
            now.lit[s][i] = made ? Mth.lerp(move.equals("wax") ? 0.12 : 0.2, now.lit[s][i], want) : want;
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
        now.wrap = Mth.lerp(fresh ? 1 : Math.max(0.3, snap), now.wrap, wrap);
        now.sweep = Mth.lerp(q, now.sweep, sweep);
        now.jaw = Mth.lerp(fresh ? 1 : 0.3, now.jaw, jaw);
        now.day = Mth.lerp(fresh ? 1 : 0.25, now.day, day);
        now.gone = Mth.lerp(fresh ? 1 : 0.14, now.gone, gone);
        now.warm = Mth.lerp(fresh ? 1 : 0.1, now.warm, warm);
        now.eyes = Mth.lerp(fresh ? 1 : 0.35, now.eyes, eyes);
        if (now.wrap < 0.35) roll = Mth.lerp(0.3, roll, Math.round(roll / (Math.PI * 2)) * (Math.PI * 2));
        // which way it points: heading, nose up or down, and over to one side
        double a = Math.toRadians(yaw), e = Math.toRadians(toPitch) + roll;
        Vec3 f = new Vec3(-Math.sin(a), 0, Math.cos(a)), l = new Vec3(f.z, 0, -f.x), up = new Vec3(0, 1, 0);
        Vec3 way = f.scale(Math.cos(e)).subtract(up.scale(Math.sin(e))), top = up.scale(Math.cos(e)).add(f.scale(Math.sin(e)));
        double b = Math.toRadians(toBank);
        top = top.scale(Math.cos(b)).add(l.scale(Math.sin(b)));       // + = its left wing goes down
        double k = fresh || now.wrap > 0.8 ? 1 : 0.2 + snap;
        now.way = norm(now.way.lerp(way, Math.min(1, k)), way);
        now.up = Pieces.square(now.way, norm(now.up.lerp(top, Math.min(1, k)), top));
        now.at = c;
        for (int s = 0; s < 2; s++) for (int i = 0; i < SPANS; i++) {
            double wave = flap * Math.sin(beat - i * 0.62) * (0.55 + 0.3 * i) * 0.75, open = RISE[i] + wave + slap * (i < 3 ? 0.42 : 0.2) + dip * 6;
            double want = Math.toRadians(Mth.lerp(now.wrap, open, -WRAP[i]));
            now.raise[s][i] = fresh ? want : Mth.lerp(Math.max(0.5, snap), now.raise[s][i], want);
        }
        // the tail goes where the rest has been; round the ball it lies along with it
        c = now.trunk();
        Vec3 root = c.subtract(now.way.scale(13 * PX)).add(now.up.scale(2 * PX));
        double step = 14 * PX;
        for (int i = 0; i < TAIL; i++) {
            Vec3 from = i == 0 ? root : now.tail[i - 1], back = i == 0 ? now.way.scale(-1) : i == 1 ? now.tail[0].subtract(root) : now.tail[i - 1].subtract(now.tail[i - 2]);
            if (fresh) now.tail[i] = from.add(back.normalize().scale(step));
            else {
                double curl = now.wrap * 0.8;
                Vec3 to = now.tail[i].add(v.scale(0.12)).add(0, limp ? -0.12 : -0.012, 0).subtract(from), stiff = norm(back, now.way.scale(-1));
                to = norm(to, stiff).lerp(stiff, 0.22 + curl * 0.6);
                if (curl > 0.1) to = to.add(now.at.subtract(from).normalize().scale(curl * 0.75));
                now.tail[i] = from.add(norm(to, stiff).scale(step * (1 - 0.45 * now.wrap)));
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
        Vec3 at = f.trunk().add(o.scale(8 * PX)).add(n.scale(Mth.lerp(f.wrap, 3, 0) * PX));
        for (int i = 0; i < SPANS; i++) {
            double a = f.raise[side][i], b = Math.toRadians((SWEEP[i] + f.sweep * (i == 0 ? 1 : 0.35)) * (1 - f.wrap));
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
        // the night on it, or the moon; and when it is a new moon, next to nothing
        String skin = ";" + mix(mix(0x3A4270, 0xECE8F4, f.day), 0x05060C, f.gone), over = ";" + mix(mix(0x2B3158, 0xDAD6E6, f.day), 0x04050A, f.gone), under = ";" + mix(mix(0x5A4C8C, 0xF4F0FA, f.day), 0x06070E, f.gone);
        int light = mix(0xEAF2FF, 0xFFD08A, f.warm);
        Vec3 w = f.way, u = f.up, l = u.cross(w).normalize(), c = f.trunk();
        out.piece("torso" + skin, c, w, u, k, k, 0);
        out.piece("belly" + under, c, w, u, k, k, 0);
        double round = f.round() * 1.22;
        if (round > 0.02) out.piece("moon" + skin, f.at, w, u, k * round, k * round, 0);                // what the wings close round
        double tuck = 1 - 0.55 * f.wrap;                           // as a ball it draws its head in
        Vec3 h = c.add(w.scale(12 * PX * tuck));
        out.piece("head" + over, h, w, u, k * tuck, k * tuck, 0);
        double open = Math.toRadians(4 + 34 * f.jaw);
        Vec3 jw = w.scale(Math.cos(open)).subtract(u.scale(Math.sin(open)));
        out.piece("jaw" + under, h.subtract(u.scale(2 * PX * tuck)), jw, u.scale(Math.cos(open)).add(w.scale(Math.sin(open))), k * tuck, k * tuck, 0);
        for (int s = 0; s < 2; s++) {
            Vec3 o = l.scale(s == 0 ? 1 : -1);
            if (f.eyes > 0.05) out.piece("eye;" + mix(0x0A0E08, 0xC9FF6A, f.eyes), h.add(o.scale(5.6 * PX * tuck)).add(w.scale(5 * PX * tuck)).subtract(u.scale(1.4 * PX)), w, u, k * tuck * (0.8 + 0.25 * f.eyes), k * tuck, Math.min(1, f.eyes));
            if (f.wrap < 0.9) {
                Vec3 lw = w.scale(0.95).add(o.scale(0.26)).normalize();
                out.piece((s == 0 ? "lobe_l" : "lobe_r") + over, h.add(o.scale(5.4 * PX)).add(w.scale(5 * PX)), lw, u, k * tuck, k * tuck * (1 - f.wrap), 0);
            }
            String n = s == 0 ? "_l" : "_r";
            int side = s;
            wing(f, s, (i, at, along, g, top) -> {
                double deep = Mth.lerp(f.wrap, 1, 27.0 / DEEP[i]), lit = f.lit[side][i] * (1 - 0.9 * f.gone);
                out.piece("wing" + i + n + (i % 2 == 0 ? skin : over), at, g, top, k, k * deep, 0);
                out.piece("rim" + i + n + ";" + mix(0x141A34, light, lit), at, g, top, k, k * deep, lit);
                if (f.wrap < 0.6) {                                 // the sky goes on over it
                    double shine = (0.35 + 0.3 * Math.sin(age * 0.09 + i * 2.1 + side * 3.3)) * (1 - f.wrap * 1.6) * (1 - f.gone * 0.8);
                    out.piece("stars" + i + n + ";" + mix(0x20284C, 0xDDE8FF, shine), at, g, top, k, k, shine);
                }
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
                out.piece("tail_blade;" + mix(0x141A34, light, lit), f.tail[i], d, Pieces.square(d, u), k * (1 - 0.6 * f.wrap), k * (1 - 0.6 * f.wrap), lit);
            }
        }
    }
}
