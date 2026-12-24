package IGoByJake.forlornfossil.body;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * A big flying body, simulated on both sides every tick. It banks into its turns, puts its nose where it is going, hangs
 * upright when it stands in the air; the wings beat as hard as the work asks, every joint a little later than the one
 * before it, and the tips drag. Hips, neck and tail come along on springs. On the ground it stands on two feet that stay
 * where they are put. How big and how heavy is a {@link Build}. Everything is in blocks, in the world.
 */
public final class Wings {
    /**
     * @param body  chest to hips; arm, fore and hand are the three bones of a wing
     * @param tail  how many bones in the tail, and how long each is
     * @param thigh the legs, and how wide apart the feet stand
     * @param stand how high the chest is over the ground it stands on (and over the entity in the air)
     * @param rate  how fast it beats when it has to work, in radians a tick; beat how far, in radians
     * @param lean  how far it banks; upright how far it stands up when it hovers, in degrees
     */
    public record Build(double body, double arm, double fore, double hand, double neck, int tail, double tailBone, double thigh, double shin, double feet, double stand,
                        double rate, double beat, double lean, double upright) {
        /** Hangs upright in the air under a great pair of sails, and beats them slowly. */
        public static final Build MOTH = new Build(1.3, 1.5, 2.3, 2.1, 0.62, 4, 0.44, 0.7, 0.8, 0.5, 2.0, 0.3, 0.6, 1.6, 62);
        public static final Build VULTURE = new Build(1.9, 1.5, 2.3, 2.7, 1.7, 3, 0.8, 0.9, 1.0, 0.7, 2.5, 0.24, 0.55, 2.2, 22);
        public static final Build WEAVER = new Build(1.6, 1.2, 1.7, 2.2, 0.9, 6, 0.6, 0.8, 0.9, 0.5, 2.1, 0.5, 0.8, 2.6, 34);
        public static final Build BAT = new Build(1.7, 1.7, 2.5, 2.9, 0.8, 3, 0.6, 0.8, 0.9, 0.6, 2.2, 0.38, 0.9, 2.4, 48);
    }

    /** What a move wants of the body; back to {@link #rest} every tick. */
    public static final class Cues {
        /** How hard it beats (1 = as the work asks); wings folded, 0 to 1; swept back, in degrees; held up or down, in degrees. */
        public double flap, fold, sweep;
        /** Left and right wing raised by so much, in degrees, on top of everything; brought forward by so much. */
        public final double[] raise = new double[2], reach = new double[2];
        /** Nose up and rolled over to its right, in degrees, on top of what the flight does. */
        public double pitch, roll;
        /** The head from the root of the neck: left, up, forward; and how it is turned. */
        public Vec3 head;
        public double nod, tilt, glance, jaw;
        /** Feet thrown forward, 0 to 1; standing on the ground, 0 to 1; how high it stands, 1 = tall. */
        public double claws, perch, height;
        /** Tail spread, 0 to 1, and lashed sideways; how fast poses are taken. */
        public double fan, lash, snap;

        public void rest() {
            flap = height = snap = 1;
            fold = sweep = pitch = roll = nod = tilt = glance = claws = perch = lash = 0;
            raise[0] = raise[1] = reach[0] = reach[1] = 0;
            head = new Vec3(0, 0.3, 0.85);
            jaw = 0.05;
            fan = 0.35;
        }
    }

    public static final class Frame {
        public Vec3 chest = Vec3.ZERO, hips = Vec3.ZERO, way = new Vec3(0, 0, 1), up = new Vec3(0, 1, 0), hindWay = way, hindUp = up, neck = Vec3.ZERO, head = Vec3.ZERO, headWay = way, headUp = up;
        /** Left and right: shoulder, elbow, wrist, tip. */
        public final Vec3[][] wing = new Vec3[2][4];
        public final Vec3[] hip = new Vec3[2], knee = new Vec3[2], foot = new Vec3[2], tail;
        public double jaw, fan, perch;

        public Frame(Build build) {
            tail = new Vec3[build.tail + 1];
        }

        public Vec3 left() {
            return up.cross(way).normalize();
        }

        public void between(Frame a, Frame b, double t) {
            chest = a.chest.lerp(b.chest, t);
            hips = a.hips.lerp(b.hips, t);
            neck = a.neck.lerp(b.neck, t);
            head = a.head.lerp(b.head, t);
            way = Turning.mid(a.way, b.way, t);
            up = Turning.mid(a.up, b.up, t);
            hindWay = Turning.mid(a.hindWay, b.hindWay, t);
            hindUp = Turning.mid(a.hindUp, b.hindUp, t);
            headWay = Turning.mid(a.headWay, b.headWay, t);
            headUp = Turning.mid(a.headUp, b.headUp, t);
            jaw = Mth.lerp(t, a.jaw, b.jaw);
            fan = Mth.lerp(t, a.fan, b.fan);
            perch = Mth.lerp(t, a.perch, b.perch);
            for (int s = 0; s < 2; s++) Turning.mid(wing[s], a.wing[s], b.wing[s], t);
            Turning.mid(hip, a.hip, b.hip, t);
            Turning.mid(knee, a.knee, b.knee, t);
            Turning.mid(foot, a.foot, b.foot, t);
            Turning.mid(tail, a.tail, b.tail, t);
        }
    }

    public final Build build;
    public final Frame now, before;
    public final Cues cues = new Cues();
    public Gait.Landing landing = (leg, at, force) -> { };
    private boolean started;
    private Vec3 pos = Vec3.ZERO, going = Vec3.ZERO, headAt = Vec3.ZERO, headWay = new Vec3(0, 0, 1);
    private double yaw, turning, pitch, pitchV, roll, rollV, phase, effort = 1, fold, sweep, height = 1, claws, perch, fan, jaw, tilt;
    private final double[] raise = new double[2], reach = new double[2], stepT = {1, 1};
    private final Vec3[] stepFrom = new Vec3[2], stepTo = new Vec3[2], stands = new Vec3[2];
    private final Vec3[] tail;

    public Wings(Build build) {
        this.build = build;
        now = new Frame(build);
        before = new Frame(build);
        tail = new Vec3[build.tail + 1];
        cues.rest();
    }

    public boolean ready() {
        return started && before.wing[0][0] != null;
    }

    public double bank() {
        return roll;
    }

    public void tick(Vec3 at, float face, float look, Gait.Ground ground) {
        boolean fresh = !started || at.distanceToSqr(pos) > 100;
        if (fresh) {
            started = true;
            pos = at;
            yaw = face;
            going = Vec3.ZERO;
            pitchV = rollV = roll = 0;
            headAt = Vec3.ZERO;
            stands[0] = stands[1] = null;
        } else before.between(now, now, 0);
        going = going.lerp(at.subtract(pos), 0.45);
        turning = Mth.lerp(0.4, turning, Mth.wrapDegrees(face - yaw));
        pos = at;
        yaw = face;
        double k = Math.min(1, 0.22 * cues.snap), flat = Gait.flat(going);
        fold = Mth.lerp(k, fold, cues.fold);
        sweep = Mth.lerp(k, sweep, cues.sweep);
        height = Mth.lerp(k, height, cues.height);
        claws = Mth.lerp(k, claws, cues.claws);
        perch = Mth.lerp(Math.min(1, 0.16 * cues.snap), perch, cues.perch);
        fan = Mth.lerp(k, fan, cues.fan);
        jaw = Mth.lerp(0.45, jaw, cues.jaw);
        for (int s = 0; s < 2; s++) {
            raise[s] = Mth.lerp(Math.min(1, 0.3 * cues.snap), raise[s], cues.raise[s]);
            reach[s] = Mth.lerp(Math.min(1, 0.3 * cues.snap), reach[s], cues.reach[s]);
        }
        // where the nose goes: along its way when it is fast, up when it hangs in the air
        double hang = Math.max(0, 1 - flat * 2.6) * (1 - perch), climb = Math.toDegrees(Math.atan2(going.y, Math.max(0.12, flat)));
        double wantP = cues.pitch + (build.upright * hang + Mth.clamp(climb, -70, 55) * 0.75 * Math.min(1, flat * 3)) * (1 - perch), wantR = cues.roll + Mth.clamp(turning * build.lean * (1.5 + flat * 5), -62, 62) * (1 - perch);
        pitchV = pitchV * 0.62 + (wantP - pitch) * 0.11 * cues.snap;
        pitch += pitchV;
        rollV = rollV * 0.62 + (wantR - roll) * 0.1 * cues.snap;
        roll += rollV;
        // how hard the wings have to work
        double work = Mth.clamp(1.05 - flat * 1.3 + going.y * 2.4, 0.12, 1.35) * cues.flap;
        effort = Mth.lerp(0.14, effort, work);
        phase += build.rate * (0.72 + 0.4 * Math.min(1.4, effort)) * (effort < 0.05 ? 0.2 : 1);
        double beat = build.beat * effort * (1 - 0.9 * fold), heave = -Math.cos(phase) * beat * 0.16 * build.arm;

        double p = Math.toRadians(pitch), r = Math.toRadians(roll);
        Vec3 f = Gait.forward(yaw).scale(Math.cos(p)).add(0, Math.sin(p), 0), up = Turning.tilted(f, r), left = up.cross(f).normalize();
        Vec3 chest = at.add(0, build.stand * Mth.lerp(perch, 1, height) + heave * (1 - perch), 0);
        Vec3 trail = chest.subtract(now.hips), want = f;
        if (!fresh && trail.lengthSqr() > 0.01) want = Turning.mid(f, trail.normalize(), 0.45 * (1 - perch));
        now.chest = chest;
        now.way = f;
        now.up = up;
        now.hindWay = want;
        now.hindUp = Turning.tilted(want, r * 0.7);
        now.hips = chest.subtract(want.scale(build.body)).add(0, -0.12 * build.body * (1 - perch), 0);
        now.fan = fan;
        now.perch = perch;
        wings(f, up, left, beat, fresh);
        head(f, up, look, fresh);
        legs(ground, fresh, flat);
        tail(fresh);
        if (fresh) before.between(now, now, 0);
    }

    private void wings(Vec3 f, Vec3 up, Vec3 left, double beat, boolean fresh) {
        double[] spread = {8, -14, 24}, tucked = {72, -78, 84}, bone = {build.arm, build.fore, build.hand}, much = {0.8, 1.05, 1.3}, late = {0, 0.6, 1.25}, loose = {1, 0.8, 0.6};
        for (int s = 0; s < 2; s++) {
            Vec3 out = left.scale(s == 0 ? 1 : -1), at = now.chest.add(out.scale(0.3 * build.arm)).add(up.scale(0.28 * build.arm)).subtract(f.scale(0.1));
            now.wing[s][0] = at;
            for (int i = 0; i < 3; i++) {
                double lift = beat * much[i] * Math.sin(phase - late[i]) + Math.toRadians(raise[s] * (0.6 + 0.25 * i) + 7 * (1 - fold) - 12 * fold * (i == 1 ? -1 : 1));
                double back = Math.toRadians(Mth.lerp(fold, spread[i] + sweep * (i == 0 ? 0.9 : 1.1) - reach[s], tucked[i]));
                Vec3 way = out.scale(Math.cos(back)).subtract(f.scale(Math.sin(back)));
                way = way.scale(Math.cos(lift)).add(up.scale(Math.sin(lift)));
                Vec3 to = at.add(way.scale(bone[i]));
                if (!fresh && now.wing[s][i + 1] != null) {         // drags a little behind where it should be, further out more
                    Vec3 d = now.wing[s][i + 1].add(going).lerp(to, loose[i]).subtract(at);
                    to = at.add(d.normalize().scale(bone[i]));
                }
                now.wing[s][i + 1] = at = to;
            }
        }
    }

    private void head(Vec3 f, Vec3 up, float look, boolean fresh) {
        now.neck = now.chest.add(f.scale(0.34 * build.arm + 0.1)).add(up.scale(0.12 * build.arm));
        double hy = yaw + Mth.clamp(look + cues.glance, -100, 100);
        Vec3 out = Gait.forward(yaw + (hy - yaw) * 0.6).add(0, f.y * 0.5, 0).normalize(), side = Gait.left(yaw + (hy - yaw) * 0.6);
        Vec3 want = now.neck.add(side.scale(cues.head.x)).add(up.scale(cues.head.y * 0.5)).add(0, cues.head.y * 0.5, 0).add(out.scale(cues.head.z));
        Vec3 d = want.subtract(now.neck);
        if (d.length() > build.neck * 1.15) want = now.neck.add(d.normalize().scale(build.neck * 1.15));
        headAt = fresh || headAt.distanceToSqr(want) > 25 ? want : headAt.add(going).lerp(want, Math.min(0.9, 0.34 * cues.snap));
        double p = Math.toRadians(cues.nod);
        Vec3 w = Gait.forward(hy).scale(Math.cos(p)).add(0, Math.sin(p), 0);
        headWay = fresh ? w : Turning.mid(headWay, w, Math.min(0.9, 0.36 * cues.snap));
        tilt = Mth.lerp(Math.min(0.9, 0.35 * cues.snap), tilt, cues.tilt);
        now.head = headAt;
        now.headWay = headWay;
        now.headUp = Turning.tilted(headWay, Math.toRadians(tilt + roll * 0.35));
        now.jaw = jaw;
    }

    private void legs(Gait.Ground ground, boolean fresh, double flat) {
        Vec3 f = now.hindWay, up = now.hindUp, left = up.cross(f).normalize(), level = Gait.forward(yaw);
        for (int s = 0; s < 2; s++) {
            Vec3 out = left.scale(s == 0 ? 1 : -1);
            Vec3 hip = now.hips.add(out.scale(build.feet * 0.6)).add(f.scale(0.3 * build.body)).add(up.scale(-0.15));
            Vec3 tuck = hip.subtract(f.scale(0.75 * build.thigh)).subtract(up.scale(0.55 * build.shin));
            Vec3 grab = hip.add(f.scale(1.15 * build.shin)).subtract(up.scale(0.75 * build.thigh)).add(out.scale(0.1));
            Vec3 foot = tuck.lerp(grab, claws);
            // on the ground a foot stays where it was put until the body has left it behind
            Vec3 home = now.hips.lerp(now.chest, 0.5).add(Gait.left(yaw).scale((s == 0 ? 1 : -1) * build.feet)).add(level.scale(0.15));
            home = new Vec3(home.x, ground.at(home.x, home.z, pos.y), home.z);
            if (stands[s] == null || perch < 0.3 || fresh) {
                stands[s] = home;
                stepT[s] = 1;
            }
            if (stepT[s] >= 1 && stepT[1 - s] >= 1 && Gait.flat(stands[s].subtract(home)) > 0.45 + flat * 2) {
                stepT[s] = 0;
                stepFrom[s] = stands[s];
            }
            if (stepT[s] < 1) {
                stepTo[s] = home.add(going.multiply(4, 0, 4));
                stepT[s] = Math.min(1, stepT[s] + 0.2);
                stands[s] = stepFrom[s].lerp(stepTo[s], Gait.ease(stepT[s])).add(0, 0.35 * Math.sin(Math.PI * stepT[s]), 0);
                if (stepT[s] >= 1) landing.paw(s, stands[s], 0.5);
            }
            foot = foot.lerp(stands[s], Gait.ease(perch));
            now.hip[s] = hip;
            Vec3 d = foot.subtract(hip);
            double most = (build.thigh + build.shin) * 0.98;
            if (d.length() > most) foot = hip.add(d.normalize().scale(most));
            now.foot[s] = foot;
            now.knee[s] = Gait.joint(hip, foot, build.thigh, build.shin, f.scale(perch > 0.5 ? 1 : 0.4).subtract(up.scale(0.3)));
        }
    }

    private void tail(boolean fresh) {
        Vec3 way = now.hindWay.scale(-1), left = now.hindUp.cross(now.hindWay).normalize();
        now.tail[0] = tail[0] = now.hips.add(way.scale(0.06 * build.body));
        for (int i = 1; i <= build.tail; i++) {
            way = way.add(left.scale(cues.lash * 0.22 + 0.03 * Math.sin(phase * 0.5 - i))).normalize();
            Vec3 stiff = tail[i - 1].add(way.scale(build.tailBone));
            Vec3 d = (fresh || tail[i] == null ? stiff : tail[i].add(0, -0.015, 0).lerp(stiff, 0.38)).subtract(tail[i - 1]);
            now.tail[i] = tail[i] = tail[i - 1].add((d.lengthSqr() < 1.0E-5 ? way : d.normalize()).scale(build.tailBone));
        }
    }

    /** Puts a wing's three pieces on its bones; full = how long each is as built. Their names end in _l and _r: the trailing edge is on the other side. */
    public static void wing(Frame f, int side, String[] names, double[] full, double wide, double glow, Pieces.Sink out) {
        for (int i = 0; i < 3; i++) {
            Vec3 a = f.wing[side][i], d = f.wing[side][i + 1].subtract(a);
            double l = d.length();
            if (l < 1.0E-3) continue;
            d = d.scale(1 / l);
            out.piece(names[i] + (side == 0 ? "_l" : "_r"), a, d, Pieces.square(d, f.up), wide, l / full[i], glow);
        }
    }

    /** Pieces along the neck, from its root to the head. */
    public static void neck(Frame f, String name, int n, double full, double sag, double glow, Pieces.Sink out) {
        Vec3 a = f.neck, b = f.head.subtract(f.headWay.scale(0.15)), m = a.lerp(b, 0.5).add(f.up.scale(sag)).add(f.way.scale(-sag * 0.4)), up = f.up;
        for (int i = 0; i < n; i++) {
            Vec3 p = Pieces.curve(a, m, b, i / (double) n), d = Pieces.curve(a, m, b, (i + 1.0) / n).subtract(p);
            double l = d.length();
            if (l < 1.0E-3) continue;
            d = d.scale(1 / l);
            up = Pieces.square(d, up);
            out.piece(name, p, d, up, 1 - 0.05 * i, l / full * 1.08, glow);
        }
    }

    /** Pieces along the tail; the last one may be another. */
    public static void tail(Frame f, String name, String tip, double thins, double glow, Pieces.Sink out) {
        Vec3 up = f.hindUp;
        int n = f.tail.length - 1;
        for (int i = 0; i < n; i++) {
            Vec3 d = f.tail[i + 1].subtract(f.tail[i]).normalize();
            up = Pieces.square(d, up);
            out.piece(i == n - 1 ? tip : name, f.tail[i], d, up, 1 - thins * i, 1, glow);
        }
    }

    public static void legs(Frame f, String thigh, String shin, String foot, double thighLong, double shinLong, double glow, Pieces.Sink out) {
        for (int s = 0; s < 2; s++) {
            Pieces.bone(thigh, f.hip[s], f.knee[s], f.way, thighLong, 1, glow, out);
            Pieces.bone(shin, f.knee[s], f.foot[s], f.way, shinLong, 1, glow, out);
            Vec3 toe = Turning.mid(f.foot[s].subtract(f.knee[s]).normalize().add(f.hindWay.scale(0.6)).normalize(), f.way.multiply(1, 0, 1).normalize(), f.perch);
            out.piece(foot, f.foot[s], toe, Pieces.square(toe, f.up), 1, 1, glow);
        }
    }
}
