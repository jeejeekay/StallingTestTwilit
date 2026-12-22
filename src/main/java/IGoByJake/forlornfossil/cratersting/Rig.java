package IGoByJake.forlornfossil.cratersting;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;

/**
 * The Cratersting's body as a small simulation, run on both sides every tick. Nothing here is a canned animation:
 * <ul>
 * <li>A <b>foot</b> stays exactly where it was put down until the body has moved too far from it; then it steps to
 * where it will be needed next. Neighbours never lift together, which gives a scorpion's gait of alternating fours, and
 * in a tight turn quick short steps inside and long ones outside.</li>
 * <li>The <b>body</b> hangs between the feet that are down: it sways toward them, tips with the ground, sags on a
 * broken leg and dips when a foot lands.</li>
 * <li>The <b>front leads</b> a turn, the abdomen follows, and the tail is a weight on a spring, so it swings wide.</li>
 * <li>{@link #drive()} tells the boss how hard its legs can turn it right now: strongly while they are braced, hardly
 * while they are stretched out. That is what makes it turn in heaves and not like a turntable.</li>
 * </ul>
 * Everything is in blocks, in the world. Left, up and forward are the body's own directions.
 */
public final class Rig {
    public static final int LEGS = 8, TAIL = 7;
    /** Thigh, shin and spike of a leg; upper arm, forearm. */
    public static final double FEMUR = 2.0, TIBIA = 2.05, TARSUS = 1.45, UPPER = 1.45, FORE = 1.45, RIDE = 1.95;
    /** Tail joints: the last length is the sting. */
    public static final double[] TAIL_LENGTHS = {1.3, 1.26, 1.2, 1.12, 1.05, 0.98, 1.4};
    private static final double[] HIP_F = {1.2, 0.5, -0.25, -0.95}, HIP_L = {0.85, 1.05, 1.05, 0.9}, REST_F = {3.0, 1.15, -1.0, -3.0}, REST_L = {2.75, 3.6, 3.6, 2.95};
    private static final double TAIL_LENGTH = Arrays.stream(TAIL_LENGTHS).sum();

    /** The height of the ground at a place, looking near this height. */
    public interface Ground {
        double at(double x, double z, double near);
    }

    /** A foot came down. Force is 0 to 1. */
    public interface Landing {
        void foot(int leg, Vec3 at, double force);
    }

    public static final class Leg {
        public final int index, side, row;
        public Vec3 foot = Vec3.ZERO;
        private Vec3 from = Vec3.ZERO, to = Vec3.ZERO;
        private double t = 1, length = 6, lift = 0.6, err, idle;
        public boolean down = true, broken;

        private Leg(int index) {
            this.index = index;
            side = index < 4 ? 1 : -1;
            row = index & 3;
        }
    }

    /** Every joint, for one moment. Two of these are kept, and the picture is drawn between them. */
    public static final class Frame {
        public Vec3 centre = Vec3.ZERO, left = new Vec3(1, 0, 0), up = new Vec3(0, 1, 0), forward = new Vec3(0, 0, 1);
        public final Vec3[] hip = new Vec3[LEGS], knee = new Vec3[LEGS], ankle = new Vec3[LEGS], foot = new Vec3[LEGS];
        /** Left hand 0, right hand 1. */
        public final Vec3[] shoulder = new Vec3[2], elbow = new Vec3[2], wrist = new Vec3[2], handWay = new Vec3[2];
        public final double[] grip = new double[2];
        /** From the back of the head shield to the root of the tail. */
        public final Vec3[] spine = new Vec3[4], tail = new Vec3[TAIL + 1];
        public Vec3 backLeft = left;
        public double bloom, fangs;

        private void copy(Frame f) {
            centre = f.centre;
            left = f.left;
            up = f.up;
            forward = f.forward;
            backLeft = f.backLeft;
            bloom = f.bloom;
            fangs = f.fangs;
            Vec3[][] a = lists(), b = f.lists();
            for (int i = 0; i < a.length; i++) System.arraycopy(b[i], 0, a[i], 0, a[i].length);
            System.arraycopy(f.grip, 0, grip, 0, 2);
        }

        /** Between two moments. */
        public void between(Frame a, Frame b, double t) {
            centre = a.centre.lerp(b.centre, t);
            forward = a.forward.lerp(b.forward, t).normalize();
            Vec3 u = a.up.lerp(b.up, t);
            left = u.cross(forward).normalize();
            up = forward.cross(left);
            backLeft = a.backLeft.lerp(b.backLeft, t).normalize();
            bloom = Mth.lerp(t, a.bloom, b.bloom);
            fangs = Mth.lerp(t, a.fangs, b.fangs);
            Vec3[][] x = lists(), p = a.lists(), q = b.lists();
            for (int i = 0; i < x.length; i++) for (int j = 0; j < x[i].length; j++) x[i][j] = p[i][j].lerp(q[i][j], t);
            for (int i = 0; i < 2; i++) grip[i] = Mth.lerp(t, a.grip[i], b.grip[i]);
        }

        private Vec3[][] lists() {
            return new Vec3[][]{hip, knee, ankle, foot, shoulder, elbow, wrist, handWay, spine, tail};
        }

        /** A point given in the body's own directions. */
        public Vec3 at(double l, double u, double f) {
            return centre.add(left.scale(l)).add(up.scale(u)).add(forward.scale(f));
        }
    }

    public final Leg[] legs = new Leg[LEGS];
    public final Frame now = new Frame(), before = new Frame();
    public final Cues cues = new Cues();
    public Landing landing = (leg, at, force) -> { };
    private boolean started;
    private Vec3 pos = Vec3.ZERO, going = Vec3.ZERO, sway = Vec3.ZERO, swaySpeed = Vec3.ZERO, tip = Vec3.ZERO, tipSpeed = Vec3.ZERO;
    private final Vec3[] hand = {Vec3.ZERO, Vec3.ZERO}, handSpeed = {Vec3.ZERO, Vec3.ZERO}, handWay = {new Vec3(0, 0, 1), new Vec3(0, 0, 1)};
    private Vec3 stingWay = new Vec3(0, -1, 0);
    private float yaw;
    private double turning, height, heightSpeed, pitch, pitchSpeed, roll, rollSpeed, front, frontSpeed, back, backSpeed, drive = 1, floor;
    private final double[] grip = {0.2, 0.2};
    private double bloom, fangs;

    public Rig() {
        for (int i = 0; i < LEGS; i++) legs[i] = new Leg(i);
    }

    // ------------------------------------------------------------------ directions

    /** Degrees, turned the way Minecraft counts yaw. */
    public static Vec3 turn(Vec3 v, double degrees) {
        double a = Math.toRadians(degrees), c = Math.cos(a), s = Math.sin(a);
        return new Vec3(v.x * c - v.z * s, v.y, v.x * s + v.z * c);
    }

    public static Vec3 forward(double yaw) {
        double a = Math.toRadians(yaw);
        return new Vec3(-Math.sin(a), 0, Math.cos(a));
    }

    public static Vec3 left(double yaw) {
        double a = Math.toRadians(yaw);
        return new Vec3(Math.cos(a), 0, Math.sin(a));
    }

    /** Where a foot would like to be, for a body standing here, facing this way. */
    private Vec3 home(Leg leg, Vec3 at, double yaw) {
        double tuck = Mth.clamp(cues.tuck - (cues.tuck > 0.999 ? 0 : cues.stagger * leg.row / 3.0), 0, 1);
        double l = Mth.lerp(tuck, REST_L[leg.row] * cues.spread, 1.55), f = Mth.lerp(tuck, REST_F[leg.row] * cues.spread, REST_F[leg.row] * 0.45);
        double way = yaw + cues.lead * (leg.row == 0 ? 1.15 : leg.row == 3 ? 0.8 : 1);
        return at.add(left(way).scale(l * leg.side)).add(forward(way).scale(f));
    }

    // ------------------------------------------------------------------ one tick

    /**
     * @param at   the middle of its footprint, on the ground (the entity's position)
     * @param face the way the body points
     * @param look how many degrees the head is ahead of the body
     */
    public void tick(Vec3 at, float face, float look, Ground ground) {
        if (!started || at.distanceToSqr(pos) > 64) place(at, face, ground);
        Vec3 moved = at.subtract(pos);
        going = going.lerp(moved, 0.5);
        double turned = Mth.wrapDegrees(face - yaw);
        turning = Mth.lerp(0.5, turning, turned);
        pos = at;
        yaw = face;
        before.copy(now);
        step(ground);
        body(look);
        now.bloom = bloom = Mth.lerp(0.16, bloom, cues.bloom);
        now.fangs = fangs = Mth.lerp(0.3, fangs, cues.fangs);
        pose();
    }

    /** Puts it here at once, standing. */
    public void place(Vec3 at, float face, Ground ground) {
        started = true;
        pos = at;
        yaw = face;
        going = sway = swaySpeed = tipSpeed = Vec3.ZERO;
        turning = pitch = pitchSpeed = roll = rollSpeed = heightSpeed = front = frontSpeed = back = backSpeed = 0;
        floor = at.y;
        height = RIDE * cues.height - cues.sink;
        for (Leg leg : legs) {
            Vec3 h = home(leg, at, face);
            leg.foot = new Vec3(h.x, ground.at(h.x, h.z, at.y) - cues.sink * cues.tuck, h.z);
            leg.down = true;
            leg.t = 1;
        }
        body(0);
        tip = cues.tailPinned != null ? cues.tailPinned : now.at(cues.tail.x, cues.tail.y, cues.tail.z);
        for (int i = 0; i < 2; i++) hand[i] = now.at(cues.hand[i].x, cues.hand[i].y, cues.hand[i].z);
        pose();
        before.copy(now);
    }

    /** How fast the ground runs under this foot, if the body goes on as it is going. */
    private Vec3 running(Vec3 home) {
        Vec3 r = home.subtract(pos);
        double w = Math.toRadians(turning);
        return new Vec3(going.x - r.z * w, 0, going.z + r.x * w);
    }

    private void step(Ground ground) {
        double strained = 0;
        int up = 0, standing = 0;
        for (Leg leg : legs) if (!leg.down) up++;
        // the ones that need it most ask first
        Leg[] order = legs.clone();
        for (Leg leg : legs) {
            Vec3 h = home(leg, pos, yaw);
            double d = flat(leg.foot.subtract(h)), room = 0.95 + 0.6 * Math.min(1, flat(running(h)) * 1.4);
            Vec3 hip = pos.add(left(yaw).scale(HIP_L[leg.row] * leg.side)).add(forward(yaw).scale(HIP_F[leg.row]));
            double reach = flat(leg.foot.subtract(hip));
            leg.err = d / room;
            if (reach > 3.7) leg.err += (reach - 3.7) * 2;                  // about to be pulled off its feet
            if (reach < 0.9) leg.err += 0.8;                               // folded up under itself
        }
        Arrays.sort(order, (a, b) -> Double.compare(b.err, a.err));
        for (Leg leg : order) {
            Vec3 h = home(leg, pos, yaw);
            if (leg.broken) {
                drag(leg, h, ground);
                continue;
            }
            if (cues.air) {                                               // off the ground: legs drawn up, paddling a little
                leg.down = false;
                leg.t = 0.5;
                Vec3 tucked = now.centre.lerp(h, 0.62).add(0, -1.05 + 0.25 * Math.sin(leg.index * 2.1 + pos.y * 3), 0);
                leg.foot = leg.foot.add(moved()).lerp(tucked, 0.45);
                leg.from = leg.foot;
                continue;
            }
            Vec3 run = running(h);
            double speed = flat(run);
            if (leg.down) {
                standing++;
                strained += Math.min(2, leg.err);
                leg.idle = leg.err > 0.3 && speed < 0.03 ? leg.idle + 1 : 0;
                boolean want = leg.err > 1 || leg.idle > 9 + leg.index % 3 * 4 && up == 0;
                if (want && (free(leg, leg.err > 1.55) && up < (speed > 0.3 ? 4 : 3) || leg.err > 2.1 && up < 6)) {
                    leg.down = false;
                    leg.t = 0;
                    leg.idle = 0;
                    leg.from = leg.foot;
                    leg.length = Mth.clamp(7.5 - speed * 8, 3, 7.5) * cues.haste;
                    leg.lift = Mth.clamp(0.45 + 0.3 * flat(leg.foot.subtract(h)), 0.5, 1.25);
                    up++;
                }
            }
            if (!leg.down) {
                double left = (1 - leg.t) * leg.length;
                if (leg.t < 0.7) {                                         // aims for where it will be needed halfway through its next stand
                    double ahead = left + Mth.clamp(0.85 / Math.max(0.05, speed), 0, 5) * Math.min(1, speed * 8);
                    Vec3 want = home(leg, pos.add(going.scale(ahead)), yaw + turning * ahead), over = want.subtract(h);
                    double far = flat(over);
                    if (far > 1.5) want = h.add(over.scale(1.5 / far));
                    for (int n = leg.index - 1; n <= leg.index + 1; n += 2) {              // not on a neighbour's toes
                        if (n < 0 || n >= LEGS || legs[n].side != leg.side) continue;
                        Vec3 off = want.subtract(legs[n].down ? legs[n].foot : legs[n].to).multiply(1, 0, 1);
                        double gap = off.length();
                        if (gap < 1.15) want = want.add((gap < 0.05 ? forward(yaw).scale(n < leg.index ? -1 : 1) : off.scale(1 / gap)).scale(1.15 - gap));
                    }
                    leg.to = new Vec3(want.x, ground.at(want.x, want.z, floor) - cues.sink * cues.tuck, want.z);
                }
                leg.t = Math.min(1, leg.t + 1 / leg.length);
                double t = leg.t, along = t < 0.85 ? ease(t / 0.85) : 1;
                double high = Math.max(leg.from.y, leg.to.y), arch = Math.sin(Math.PI * Math.min(1, t * 0.92 + 0.04));
                leg.foot = new Vec3(Mth.lerp(along, leg.from.x, leg.to.x), Mth.lerp(ease(t), leg.from.y, leg.to.y) + arch * (leg.lift + high - Math.min(leg.from.y, leg.to.y)), Mth.lerp(along, leg.from.z, leg.to.z));
                if (leg.t >= 1) {
                    leg.foot = leg.to;
                    leg.down = true;
                    up--;
                    double force = Mth.clamp(0.25 + leg.lift * 0.35 + speed * 0.5, 0, 1);
                    heightSpeed -= 0.018 + 0.03 * force;
                    rollSpeed -= leg.side * 0.35 * force;
                    landing.foot(leg.index, leg.foot, force);
                }
            }
        }
        double strain = standing == 0 ? 1.2 : strained / standing;
        double braced = Mth.clamp(1.25 - strain * 0.62, 0.3, 1.1) * Mth.clamp((standing + 1) / 5.0, 0.35, 1);
        drive = Mth.lerp(0.5, drive, braced);
    }

    private Vec3 moved() {
        return going;
    }

    /** May this leg lift? Not while the one before, behind or across from it is up. */
    private boolean free(Leg leg, boolean hurried) {
        for (Leg o : legs) {
            if (o == leg || o.down || o.broken) continue;
            if (o.side == leg.side && Math.abs(o.row - leg.row) == 1) return false;
            if (!hurried && o.side != leg.side && o.row == leg.row) return false;
        }
        return true;
    }

    /** A broken leg trails along the ground behind. */
    private void drag(Leg leg, Vec3 home, Ground ground) {
        Vec3 limp = pos.lerp(home, 0.94), d = leg.foot.subtract(limp).multiply(1, 0, 1);
        double far = d.length();
        Vec3 at = far > 0.9 ? limp.add(d.scale(0.9 / far)) : leg.foot;
        double y = ground.at(at.x, at.z, floor);
        leg.foot = new Vec3(at.x, Mth.lerp(0.4, leg.foot.y, y), at.z);
        leg.down = true;
        leg.t = 1;
        leg.idle = 0;
    }

    // ------------------------------------------------------------------ the body between its feet

    private void body(float look) {
        double lift = 0, fore = 0, aft = 0, port = 0, star = 0, n = 0;
        Vec3 held = Vec3.ZERO, rest = Vec3.ZERO;
        for (Leg leg : legs) {
            double y = leg.down ? leg.foot.y : Math.min(leg.from.y, leg.to.y);
            if (leg.broken) y -= 0.75;
            if (cues.tuck > 0) y = Math.max(y, pos.y);
            lift += y / LEGS;
            if (leg.row < 2) fore += y / 4;
            else aft += y / 4;
            if (leg.side > 0) port += y / 4;
            else star += y / 4;
            if (leg.down && !leg.broken) {
                held = held.add(leg.foot);
                rest = rest.add(home(leg, pos, yaw));
                n++;
            }
        }
        floor = cues.air ? pos.y : Mth.lerp(0.35, floor, lift);
        double wantHeight = RIDE * cues.height - cues.sink;
        heightSpeed = heightSpeed * 0.62 + (wantHeight - height) * 0.17 * cues.snap;
        height += heightSpeed;
        Vec3 pull = n == 0 || cues.air ? Vec3.ZERO : held.subtract(rest).scale(0.42 / n).multiply(1, 0, 1);
        if (pull.length() > 0.55) pull = pull.normalize().scale(0.55);
        pull = pull.add(left(yaw).scale(cues.shift.x)).add(forward(yaw).scale(cues.shift.z));
        swaySpeed = swaySpeed.scale(0.6).add(pull.subtract(sway).scale(0.16 * cues.snap));
        sway = sway.add(swaySpeed);
        // tips with the ground, leans into the turn, squats back when it sets off
        double ahead = going.dot(forward(yaw)), side = going.dot(left(yaw));
        double wantPitch = Mth.clamp(Math.toDegrees(Math.atan2(fore - aft, 4.4)) * 0.8, -24, 24) + cues.pitch - ahead * 9;
        double wantRoll = Mth.clamp(Math.toDegrees(Math.atan2(port - star, 6)) * 0.8, -20, 20) + cues.roll + Mth.clamp(turning * 1.5, -11, 11) + side * 10;
        pitchSpeed = pitchSpeed * 0.6 + (wantPitch - pitch) * 0.16 * cues.snap;
        pitch += pitchSpeed;
        rollSpeed = rollSpeed * 0.6 + (wantRoll - roll) * 0.16 * cues.snap;
        roll += rollSpeed;
        // the front goes first, the back comes after and swings past
        frontSpeed = frontSpeed * 0.55 + (Mth.clamp(look * 0.42 + turning * 1.2, -26, 26) + cues.twist - front) * 0.2;
        front += frontSpeed;
        backSpeed = backSpeed * 0.7 + (cues.bend - turning * 4.2 - back) * 0.13;
        back = Mth.clamp(back + backSpeed, -48, 48);

        Vec3 f = forward(yaw + front), l = left(yaw + front), y = new Vec3(0, 1, 0);
        double p = Math.toRadians(pitch), r = Math.toRadians(roll);
        Vec3 f1 = f.scale(Math.cos(p)).add(y.scale(Math.sin(p))), u1 = y.scale(Math.cos(p)).subtract(f.scale(Math.sin(p)));
        now.forward = f1;
        now.left = l.scale(Math.cos(r)).add(u1.scale(Math.sin(r)));
        now.up = u1.scale(Math.cos(r)).subtract(l.scale(Math.sin(r)));
        now.centre = new Vec3(pos.x + sway.x, floor + height, pos.z + sway.z);
    }

    private void pose() {
        Frame b = now;
        for (Leg leg : legs) {
            int i = leg.index;
            b.hip[i] = b.at(HIP_L[leg.row] * leg.side, -0.12, HIP_F[leg.row]);
            b.foot[i] = leg.foot;
            bend(leg, b);
        }
        // spine: three plates curling round toward where the back has got to
        Vec3 at = b.at(0, 0.05, -0.75), way = b.forward.scale(-1);
        b.spine[0] = at;
        for (int i = 1; i < 4; i++) {
            Vec3 w = turn(way, back * i / 3.0).add(0, cues.hump * i / 3.0, 0).normalize();
            at = at.add(w.scale(0.72));
            b.spine[i] = at;
        }
        Vec3 aft = b.spine[3].subtract(b.spine[2]).normalize();
        b.backLeft = new Vec3(0, 1, 0).cross(aft.scale(-1)).normalize();
        // tail: the tip is a weight on a spring, the rest is the arch between
        Vec3 want = cues.tailPinned != null ? cues.tailPinned : cues.tailWorld != null ? cues.tailWorld : b.at(cues.tail.x, cues.tail.y, cues.tail.z);
        if (cues.tailPinned != null) {
            tip = tip.lerp(want, 0.85);
            tipSpeed = Vec3.ZERO;
        } else {
            tipSpeed = tipSpeed.scale(cues.tailDamp).add(want.subtract(tip).scale(cues.tailPull));
            tip = tip.add(tipSpeed);
        }
        double ground = floor + 0.12;
        if (cues.tailPinned == null && !cues.air && tip.y < ground) tip = new Vec3(tip.x, ground, tip.z);
        Vec3 sting = cues.stingWorld != null ? cues.stingWorld : b.left.scale(cues.sting.x).add(b.up.scale(cues.sting.y)).add(b.forward.scale(cues.sting.z));
        stingWay = stingWay.lerp(sting.normalize(), 0.4).normalize();
        Vec3 rise = aft.scale(0.62).add(b.up.scale(0.8 * cues.arch)).normalize();
        tail(b.spine[3], rise, tip, stingWay, b.tail);
        for (int s = 0; s < 2; s++) {
            int side = s == 0 ? 1 : -1;
            Vec3 to = cues.handWorld[s] != null ? cues.handWorld[s] : b.at(cues.hand[s].x, cues.hand[s].y, cues.hand[s].z);
            handSpeed[s] = handSpeed[s].scale(cues.handDamp).add(to.subtract(hand[s]).scale(cues.handPull));
            hand[s] = hand[s].add(handSpeed[s]);
            Vec3 shoulder = b.at(0.72 * side, -0.05, 1.55), out = b.left.scale(side).add(b.up.scale(0.55)).subtract(b.forward.scale(0.35));
            Vec3 reach = hand[s].subtract(shoulder);
            double most = (UPPER + FORE) * 0.985;
            if (reach.length() > most) hand[s] = shoulder.add(reach.normalize().scale(most));
            b.shoulder[s] = shoulder;
            b.wrist[s] = hand[s];
            b.elbow[s] = joint(shoulder, hand[s], UPPER, FORE, out);
            Vec3 c = cues.handWay[s], w = b.left.scale(c.x).add(b.up.scale(c.y)).add(b.forward.scale(c.z)).normalize();
            handWay[s] = handWay[s].lerp(w, 0.45).normalize();
            b.handWay[s] = handWay[s];
            b.grip[s] = grip[s] = Mth.lerp(0.45, grip[s], cues.grip[s]);
        }
    }

    /** Knee up and out; the last piece is a spike that stands nearly straight on the ground. */
    private void bend(Leg leg, Frame b) {
        int i = leg.index;
        Vec3 out = leg.foot.subtract(b.hip[i]).multiply(1, 0, 1);
        double far = out.length();
        out = far < 0.05 ? b.left.scale(leg.side) : out.scale(1 / far);
        double in = leg.broken ? -0.55 : Mth.clamp(0.34 + (far - 2.4) * 0.12, 0.1, 0.6);
        Vec3 ankle = leg.foot.add(out.scale(-in).add(0, leg.broken ? 0.55 : 0.94, 0).normalize().scale(TARSUS));
        Vec3 d = ankle.subtract(b.hip[i]);
        double most = (FEMUR + TIBIA) * 0.985;
        if (d.length() > most) ankle = b.hip[i].add(d.normalize().scale(most));
        b.ankle[i] = ankle;
        b.knee[i] = joint(b.hip[i], ankle, FEMUR, TIBIA, leg.broken ? out.add(0, 0.5, 0) : new Vec3(out.x * 0.3, 1, out.z * 0.3));
    }

    /** The middle joint of two bones, bent toward a side. */
    static Vec3 joint(Vec3 a, Vec3 b, double one, double two, Vec3 toward) {
        Vec3 d = b.subtract(a);
        double l = Math.max(0.05, d.length());
        d = d.scale(1 / l);
        double along = Mth.clamp((one * one - two * two + l * l) / (2 * l), -one, one), off = Math.sqrt(Math.max(0, one * one - along * along));
        Vec3 side = toward.subtract(d.scale(toward.dot(d)));
        if (side.lengthSqr() < 1.0E-5) side = new Vec3(0, 1, 0);
        return a.add(d.scale(along)).add(side.normalize().scale(off));
    }

    /** A curve of the tail's own length from its root to the tip, arriving in the sting's direction. */
    private static void tail(Vec3 root, Vec3 rise, Vec3 tip, Vec3 sting, Vec3[] out) {
        Vec3 d = tip.subtract(root);
        if (d.length() > TAIL_LENGTH * 0.97) tip = root.add(d.normalize().scale(TAIL_LENGTH * 0.97));
        double low = 0.05, high = 9;
        for (int i = 0; i < 11; i++) {
            double h = (low + high) / 2;
            if (length(root, root.add(rise.scale(h)), tip.subtract(sting.scale(h * 0.8)), tip) > TAIL_LENGTH) high = h;
            else low = h;
        }
        Vec3 p1 = root.add(rise.scale(low)), p2 = tip.subtract(sting.scale(low * 0.8)), last = root;
        out[0] = root;
        int k = 1;
        double gone = 0, next = TAIL_LENGTHS[0];
        for (int i = 1; i <= 48 && k <= TAIL; i++) {
            Vec3 p = curve(root, p1, p2, tip, i / 48.0);
            double l = p.distanceTo(last);
            while (k <= TAIL && gone + l >= next - 1.0E-6) {
                out[k] = last.lerp(p, l < 1.0E-9 ? 0 : Mth.clamp((next - gone) / l, 0, 1));
                next += k < TAIL ? TAIL_LENGTHS[k] : 1;
                k++;
            }
            gone += l;
            last = p;
        }
        for (; k <= TAIL; k++) out[k] = tip;
        out[TAIL] = tip;
    }

    private static double length(Vec3 a, Vec3 b, Vec3 c, Vec3 d) {
        double l = 0;
        Vec3 last = a;
        for (int i = 1; i <= 12; i++) {
            Vec3 p = curve(a, b, c, d, i / 12.0);
            l += p.distanceTo(last);
            last = p;
        }
        return l;
    }

    private static Vec3 curve(Vec3 a, Vec3 b, Vec3 c, Vec3 d, double t) {
        double s = 1 - t, w0 = s * s * s, w1 = 3 * s * s * t, w2 = 3 * s * t * t, w3 = t * t * t;
        return new Vec3(a.x * w0 + b.x * w1 + c.x * w2 + d.x * w3, a.y * w0 + b.y * w1 + c.y * w2 + d.y * w3, a.z * w0 + b.z * w1 + c.z * w2 + d.z * w3);
    }

    // ------------------------------------------------------------------ what the boss asks

    /** How much of its turning strength the legs can give it now: about 0.2 while stretched, 1.1 while well braced. */
    public double drive() {
        return drive;
    }

    /** Feet on the ground that can carry it. */
    public int standing() {
        int n = 0;
        for (Leg leg : legs) if (leg.down && !leg.broken) n++;
        return n;
    }

    /**
     * The point it wheels round when it turns this way (1 = to its right): between its middle and the front foot on the
     * inside that is down. Never its own centre.
     */
    public Vec3 pivot(int way) {
        Leg best = null;
        for (int row = 0; row < 2 && best == null; row++) {
            Leg leg = legs[(way > 0 ? 4 : 0) + row];
            if (leg.down && !leg.broken) best = leg;
        }
        Vec3 ahead = pos.add(forward(yaw).scale(1.6));
        return best == null ? ahead : ahead.lerp(new Vec3(best.foot.x, pos.y, best.foot.z), 0.35);
    }

    public double floor() {
        return floor;
    }

    public static double flat(Vec3 v) {
        return Math.sqrt(v.x * v.x + v.z * v.z);
    }

    public static double ease(double t) {
        t = Mth.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }
}
