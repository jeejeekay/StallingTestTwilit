package IGoByJake.forlornfossil.cairnfang;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * A big wolf's body, simulated on both sides every tick. The shoulders lead and the hips are towed behind them, so the
 * spine bends through every turn; paws stay planted until the body has left them behind, then step to where they will be
 * needed; slow it walks, faster it trots in diagonals, flat out it bounds and the back arches and stretches.
 * Everything is in blocks, in the world.
 */
public final class Gait {
    public static final int LEGS = 4, TAIL = 6;
    /** Upper and lower foreleg; thigh and shin. */
    public static final double ARM = 1.05, FOREARM = 1.1, THIGH = 1.1, SHIN = 1.1, STAND = 2.05, NECK = 1.15, TAIL_BONE = 0.52;
    private static final double SHOULDERS = 1.2, SPINE = 2.55;

    public interface Ground {
        double at(double x, double z, double near);
    }

    public interface Landing {
        void paw(int leg, Vec3 at, double force);
    }

    /** What a move wants of the body; back to {@link #rest} every tick. */
    public static final class Cues {
        /** Height of the shoulders and of the hips, 1 = standing. */
        public double fore, hind;
        /** Where the head is held, from the root of the neck: left, up, forward; and how it is turned (degrees) and tilted. */
        public Vec3 head;
        public double nod, tilt, glance, jaw;
        /** Off the ground; legs stretched out (1) or drawn up (-1). */
        public boolean air;
        public double stretch;
        /** Sideways lash of the tail, how fast poses are taken, front paw raised (0 left, 1 right). */
        public double lash, snap;
        public final double[] paw = new double[2];
        /** Curled up on the ground, 0 to 1. */
        public double curl;

        public void rest() {
            fore = hind = snap = 1;
            head = new Vec3(0, 0.25, 0.95);
            nod = tilt = glance = stretch = lash = curl = 0;
            jaw = 0.08;
            air = false;
            paw[0] = paw[1] = 0;
        }
    }

    public static final class Leg {
        public final int index, side;
        public final boolean front;
        public Vec3 foot = Vec3.ZERO;
        private Vec3 from = Vec3.ZERO, to = Vec3.ZERO, home = Vec3.ZERO, run = Vec3.ZERO;
        private double t = 1, length = 6, lift = 0.4, err, idle;
        public boolean down = true;

        private Leg(int index) {
            this.index = index;
            side = index % 2 == 0 ? 1 : -1;
            front = index < 2;
        }
    }

    /** Every joint at one moment. */
    public static final class Frame {
        public Vec3 chest = Vec3.ZERO, hips = Vec3.ZERO, foreWay = new Vec3(0, 0, 1), foreUp = new Vec3(0, 1, 0), hindWay = foreWay, hindUp = foreUp,
                back = Vec3.ZERO, neck = Vec3.ZERO, head = Vec3.ZERO, headWay = foreWay, headUp = foreUp;
        public final Vec3[] top = new Vec3[LEGS], bend = new Vec3[LEGS], ankle = new Vec3[LEGS], foot = new Vec3[LEGS], tail = new Vec3[TAIL + 1];
        public double jaw;

        public Vec3 foreLeft() {
            return foreUp.cross(foreWay).normalize();
        }

        public Vec3 hindLeft() {
            return hindUp.cross(hindWay).normalize();
        }

        void copy(Frame f) {
            between(f, f, 0);
        }

        public void between(Frame a, Frame b, double t) {
            chest = a.chest.lerp(b.chest, t);
            hips = a.hips.lerp(b.hips, t);
            back = a.back.lerp(b.back, t);
            neck = a.neck.lerp(b.neck, t);
            head = a.head.lerp(b.head, t);
            foreWay = way(a.foreWay, b.foreWay, t);
            foreUp = way(a.foreUp, b.foreUp, t);
            hindWay = way(a.hindWay, b.hindWay, t);
            hindUp = way(a.hindUp, b.hindUp, t);
            headWay = way(a.headWay, b.headWay, t);
            headUp = way(a.headUp, b.headUp, t);
            jaw = Mth.lerp(t, a.jaw, b.jaw);
            Vec3[][] x = {top, bend, ankle, foot, tail}, p = {a.top, a.bend, a.ankle, a.foot, a.tail}, q = {b.top, b.bend, b.ankle, b.foot, b.tail};
            for (int i = 0; i < x.length; i++) for (int j = 0; j < x[i].length; j++) x[i][j] = p[i][j] == null || q[i][j] == null ? q[i][j] : p[i][j].lerp(q[i][j], t);
        }

        private static Vec3 way(Vec3 a, Vec3 b, double t) {
            Vec3 v = a.lerp(b, t);
            return v.lengthSqr() < 1.0E-6 ? b : v.normalize();
        }
    }

    public final Leg[] legs = new Leg[LEGS];
    public final Frame now = new Frame(), before = new Frame();
    public final Cues cues = new Cues();
    public Landing landing = (leg, at, force) -> { };
    private boolean started;
    private Vec3 pos = Vec3.ZERO, going = Vec3.ZERO, hipSpot = Vec3.ZERO, headAt = Vec3.ZERO, headWay = new Vec3(0, 0, 1);
    private double yaw, turning, foreY, foreV, hindY, hindV, lean, leanV, bound, gallop, jaw, tilt, floorFore, floorHind;
    private final Vec3[] tail = new Vec3[TAIL + 1];

    public Gait() {
        for (int i = 0; i < LEGS; i++) legs[i] = new Leg(i);
        cues.rest();
    }

    public static Vec3 forward(double yaw) {
        double a = Math.toRadians(yaw);
        return new Vec3(-Math.sin(a), 0, Math.cos(a));
    }

    public static Vec3 left(double yaw) {
        double a = Math.toRadians(yaw);
        return new Vec3(Math.cos(a), 0, Math.sin(a));
    }

    public static double flat(Vec3 v) {
        return Math.sqrt(v.x * v.x + v.z * v.z);
    }

    public static double ease(double t) {
        t = Mth.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }

    public boolean ready() {
        return started;
    }

    /** How sharply the back is bent, in degrees: + when the head end has gone right. */
    public double bendOfBack() {
        return Mth.wrapDegrees(yaw - yawOf(now.hindWay));
    }

    public static double yawOf(Vec3 v) {
        return Math.toDegrees(Math.atan2(-v.x, v.z));
    }

    public double floor() {
        return floorFore;
    }

    // ------------------------------------------------------------------ one tick

    public void tick(Vec3 at, float face, float look, Ground ground) {
        boolean fresh = !started || at.distanceToSqr(pos) > 100;
        if (fresh) {
            started = true;
            pos = at;
            yaw = face;
            going = Vec3.ZERO;
            hipSpot = at.add(forward(face).scale(SHOULDERS - SPINE));
            foreY = hindY = STAND;
            foreV = hindV = lean = leanV = 0;
            floorFore = floorHind = at.y;
            for (int i = 0; i <= TAIL; i++) tail[i] = hipSpot.add(forward(face).scale(-TAIL_BONE * i)).add(0, STAND, 0);
        }
        Vec3 moved = at.subtract(pos);
        going = going.lerp(moved, 0.5);
        turning = Mth.lerp(0.5, turning, Mth.wrapDegrees(face - yaw));
        pos = at;
        yaw = face;
        Vec3 f = forward(yaw), chest = at.add(f.scale(SHOULDERS));
        // the hips are towed: they go where the shoulders went, and swing in line again when it stands
        Vec3 tow = chest.subtract(hipSpot).multiply(1, 0, 1);
        tow = tow.lengthSqr() < 0.01 ? f : tow.normalize();
        double behind = Mth.wrapDegrees(yawOf(tow) - yaw), most = 58;
        behind = Mth.clamp(behind, -most, most) * (0.965 - 0.08 * Math.min(1, flat(going) * 0.5));
        tow = forward(yaw + behind);
        hipSpot = new Vec3(chest.x - tow.x * SPINE, at.y, chest.z - tow.z * SPINE);
        double hipYaw = yaw + behind, speed = flat(going);
        for (Leg leg : legs) {
            double y = leg.front ? yaw : hipYaw;
            Vec3 h = (leg.front ? chest : hipSpot).add(left(y).scale(leg.side * Mth.lerp(cues.curl, 0.62, 0.95))).add(forward(y).scale((leg.front ? 0.12 : -0.08) + cues.curl * (leg.front ? 0.5 : 0.7)));
            leg.run = fresh ? Vec3.ZERO : leg.run.lerp(h.subtract(leg.home).multiply(1, 0, 1), 0.5);
            leg.home = h;
            if (fresh) {
                leg.foot = new Vec3(h.x, ground.at(h.x, h.z, at.y), h.z);
                leg.down = true;
                leg.t = 1;
            }
        }
        if (!fresh) before.copy(now);
        step(ground, speed);
        gallop = Mth.lerp(0.15, gallop, cues.air ? 0 : Mth.clamp((speed - 0.3) * 4, 0, 1));
        bound += speed * 1.15;
        body(f, chest, hipYaw, speed);
        pose(look, speed);
        if (fresh) before.copy(now);
    }

    private void step(Ground ground, double speed) {
        int up = 0;
        for (Leg leg : legs) if (!leg.down) up++;
        double n = 0, a = 0, m = 0, b = 0;
        for (int i = 0; i < LEGS; i++) {
            Leg leg = legs[i];
            Vec3 h = leg.home;
            double run = flat(leg.run);
            if (cues.air) {
                leg.down = false;
                leg.t = 0.4;
                double way = leg.front ? 1 : -1;
                Vec3 want = h.add(forward(yaw).scale(way * cues.stretch * 1.1)).add(0, 0.55 - 0.25 * cues.stretch, 0);
                leg.foot = leg.foot.add(going).lerp(want, 0.4);
                leg.from = leg.foot;
                leg.to = new Vec3(h.x, ground.at(h.x, h.z, pos.y), h.z);
                leg.length = 3;
                continue;
            }
            leg.err = flat(leg.foot.subtract(h)) / (0.4 + 0.8 * Math.min(1, run * 1.5));
            if (leg.down) {
                leg.idle = leg.err > 0.35 && run < 0.02 ? leg.idle + 1 : 0;
                Leg beside = legs[i ^ 1], along = legs[(i + 2) % 4];
                boolean fast = run > 0.42, free = (beside.down || fast) && (along.down || fast);
                if ((leg.err > 1 && free && up < (fast ? 3 : 2)) || leg.err > 2.2 || leg.idle > 8 + i * 3 && up == 0) {
                    leg.down = false;
                    leg.t = 0;
                    leg.idle = 0;
                    leg.from = leg.foot;
                    leg.length = Mth.clamp(6.5 - run * 6, 2.8, 6.5);
                    leg.lift = Mth.clamp(0.28 + run * 0.7, 0.3, 0.75);
                    up++;
                }
            }
            if (!leg.down) {
                if (leg.t < 0.75) {
                    double left = (1 - leg.t) * leg.length, stand = Math.min(4, 0.7 / Math.max(0.06, run));
                    Vec3 want = h.add(leg.run.scale(left + stand));
                    Vec3 over = want.subtract(h);
                    if (flat(over) > 1.5) want = h.add(over.scale(1.5 / flat(over)));
                    leg.to = new Vec3(want.x, ground.at(want.x, want.z, pos.y), want.z);
                }
                leg.t = Math.min(1, leg.t + 1 / leg.length);
                double e = ease(leg.t), arch = Math.sin(Math.PI * leg.t) * leg.lift;
                leg.foot = leg.from.lerp(leg.to, e).add(0, arch, 0);
                if (leg.t >= 1) {
                    leg.foot = leg.to;
                    leg.down = true;
                    up--;
                    double force = Mth.clamp(0.2 + run, 0, 1);
                    if (leg.front) foreV -= 0.02 + 0.05 * force;
                    else hindV -= 0.02 + 0.05 * force;
                    landing.paw(i, leg.foot, force);
                }
            }
        }
        for (Leg leg : legs) {
            double y = leg.down ? leg.foot.y : Math.min(leg.from.y, leg.to.y);
            if (leg.front) {
                n += y;
                a++;
            } else {
                m += y;
                b++;
            }
        }
        floorFore = cues.air ? pos.y : Mth.lerp(0.4, floorFore, n / a);
        floorHind = cues.air ? pos.y : Mth.lerp(0.4, floorHind, m / b);
    }

    private void body(Vec3 f, Vec3 chest, double hipYaw, double speed) {
        double pull = 0.2 * cues.snap, wave = gallop * 0.3;
        foreV = foreV * 0.58 + (STAND * cues.fore - foreY) * pull;
        foreY += foreV;
        hindV = hindV * 0.58 + (STAND * cues.hind - hindY) * pull;
        hindY += hindV;
        double fy = floorFore + foreY + Math.sin(bound) * wave, hy = floorHind + hindY + Math.sin(bound + 2.4) * wave;
        leanV = leanV * 0.6 + (Mth.clamp(turning * (1.2 + speed * 5), -24, 24) - lean) * 0.16;           // into the turn, more the faster
        lean += leanV;
        Vec3 c = new Vec3(chest.x, fy, chest.z), h = new Vec3(hipSpot.x, hy, hipSpot.z);
        // flat out the hips are drawn up under it and thrown back again
        h = h.add(forward(hipYaw).scale(Math.max(0, Math.cos(bound + 0.6)) * gallop * 0.4));
        Vec3 along = c.subtract(h).normalize();
        double r = Math.toRadians(lean);
        now.chest = c;
        now.hips = h;
        now.foreWay = f.scale(0.72).add(along.scale(0.28)).add(0, (c.y - h.y) * 0.12, 0).normalize();
        now.hindWay = along;
        now.foreUp = tilted(now.foreWay, r);
        now.hindUp = tilted(now.hindWay, r * 0.6);
        now.back = c.lerp(h, 0.5).add(now.foreWay.subtract(along).scale(0.55)).add(0, 0.1 + 0.22 * gallop * Math.cos(bound + 1.2) + cues.curl * 0.12, 0);
    }

    /** Upright for something pointing this way, tipped over to its right by so much. */
    private static Vec3 tilted(Vec3 way, double r) {
        Vec3 l = new Vec3(0, 1, 0).cross(way);
        l = l.lengthSqr() < 1.0E-5 ? new Vec3(1, 0, 0) : l.normalize();
        Vec3 u = way.cross(l);
        return u.scale(Math.cos(r)).subtract(l.scale(Math.sin(r))).normalize();
    }

    private void pose(float look, double speed) {
        Frame b = now;
        Vec3 l = b.foreLeft();
        b.neck = b.chest.add(b.foreWay.scale(0.62)).add(b.foreUp.scale(0.3));
        double hy = yaw + Mth.clamp(look + cues.glance, -95, 95);
        // the head goes on a loose spring, out along the way it looks
        Vec3 out = forward(yaw + (hy - yaw) * 0.55), side = left(yaw + (hy - yaw) * 0.55);
        Vec3 want = b.neck.add(side.scale(cues.head.x)).add(0, cues.head.y + Math.sin(bound + 0.8) * gallop * 0.12, 0).add(out.scale(cues.head.z * (1 + 0.15 * gallop)));
        Vec3 reach = want.subtract(b.neck);
        if (reach.length() > NECK * 1.12) want = b.neck.add(reach.normalize().scale(NECK * 1.12));
        if (want.y < floorFore + 0.45) want = new Vec3(want.x, floorFore + 0.45, want.z);
        headAt = headAt.distanceToSqr(want) > 25 ? want : headAt.add(going).lerp(want, Math.min(0.9, 0.38 * cues.snap));
        double p = Math.toRadians(cues.nod);
        Vec3 w = forward(hy).scale(Math.cos(p)).add(0, Math.sin(p), 0);
        headWay = headWay.lerp(w, Math.min(0.9, 0.4 * cues.snap));
        headWay = headWay.lengthSqr() < 1.0E-4 ? w : headWay.normalize();
        tilt = Mth.lerp(Math.min(0.9, 0.4 * cues.snap), tilt, cues.tilt);
        jaw = Mth.lerp(0.45, jaw, cues.jaw);
        b.head = headAt;
        b.headWay = headWay;
        b.headUp = tilted(headWay, Math.toRadians(tilt + lean * 0.5));
        b.jaw = jaw;
        Vec3 hl = b.hindLeft();
        for (Leg leg : legs) {
            int i = leg.index;
            Vec3 foot = leg.foot;
            if (leg.front && cues.paw[i] > 0) foot = foot.lerp(b.chest.add(l.scale(leg.side * 0.55)).add(b.foreWay.scale(1.35)).add(0, -0.35, 0), cues.paw[i]);
            Vec3 top, ankle, toward;
            double one, two;
            if (leg.front) {
                top = b.chest.add(l.scale(leg.side * 0.5)).add(b.foreUp.scale(-0.12)).add(b.foreWay.scale(0.12));
                ankle = foot.add(b.foreWay.scale(-0.1)).add(0, 0.34, 0);
                toward = b.foreWay.scale(-1);
                one = ARM;
                two = FOREARM;
            } else {
                top = b.hips.add(hl.scale(leg.side * 0.46)).add(b.hindUp.scale(-0.08));
                ankle = foot.add(b.hindWay.scale(-0.42)).add(0, 0.8, 0);
                toward = b.hindWay;
                one = THIGH;
                two = SHIN;
            }
            Vec3 d = ankle.subtract(top);
            double most = (one + two) * 0.985;
            if (d.length() > most) {
                Vec3 shift = top.add(d.normalize().scale(most)).subtract(ankle);
                ankle = ankle.add(shift);
                foot = foot.add(shift);
            }
            b.top[i] = top;
            b.ankle[i] = ankle;
            b.foot[i] = foot;
            b.bend[i] = joint(top, ankle, one, two, toward);
        }
        // the tail: every piece hangs from the one before and comes along late
        Vec3 root = b.hips.add(b.hindWay.scale(-0.55)).add(b.hindUp.scale(0.22)), way = b.hindWay.scale(-1).add(0, 0.1 - cues.curl * 0.4, 0).normalize();
        b.tail[0] = tail[0] = root;
        for (int i = 1; i <= TAIL; i++) {
            way = way.add(hl.scale(cues.lash * 0.2 + Math.sin(bound * 0.7 + pos.x + pos.z - i * 0.7) * 0.04)).add(0, i < 3 ? -0.1 : 0.05 + gallop * 0.05, 0).normalize();
            Vec3 stiff = tail[i - 1].add(way.scale(TAIL_BONE)), d = tail[i].add(0, -0.02, 0).lerp(stiff, 0.3).subtract(tail[i - 1]);
            tail[i] = tail[i - 1].add((d.lengthSqr() < 1.0E-5 ? way : d.normalize()).scale(TAIL_BONE));
            if (tail[i].y < floorHind + 0.15) tail[i] = new Vec3(tail[i].x, floorHind + 0.15, tail[i].z);
            b.tail[i] = tail[i];
        }
    }

    static Vec3 joint(Vec3 a, Vec3 b, double one, double two, Vec3 toward) {
        Vec3 d = b.subtract(a);
        double l = Math.max(0.05, d.length());
        d = d.scale(1 / l);
        double along = Mth.clamp((one * one - two * two + l * l) / (2 * l), -one, one), off = Math.sqrt(Math.max(0, one * one - along * along));
        Vec3 side = toward.subtract(d.scale(toward.dot(d)));
        side = side.lengthSqr() < 1.0E-5 ? new Vec3(0, 1, 0) : side.normalize();
        return a.add(d.scale(along)).add(side.scale(off));
    }
}
