package IGoByJake.forlornfossil.body;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * A body on one long foot, with something heavy on its back, simulated on both sides every tick. The foot flows along
 * the way the front of it has gone, in waves; the load rides behind the turn, rocks when it starts and stops, and drags
 * at it. The front end lifts, reaches, or draws back inside. Everything is in blocks, in the world.
 */
public final class Crawler {
    /** How many points the foot has, how far apart, and how many of them are ahead of where the entity stands. */
    public static final int NODES = 8;
    private static final double APART = 0.92, AHEAD = 1.9, GRAIN = 0.3;

    /** What a move wants of it; back to {@link #rest} every tick. */
    public static final class Cues {
        /** Front end: how high it is held and how far it reaches, from the front of the foot; where it looks (degrees), how it is tilted. */
        public double rise, reach, nod, tilt, glance, jaw;
        /** Drawn into the shell, 0 to 1; how far the shell is lifted, thrown forward, and tipped (nose up, to its right). */
        public double in, lift, ahead, pitch, roll;
        /** How fast the shell turns on its own, in degrees a tick; how quickly poses are taken; how much the foot ripples. */
        public double spin, snap, wave;
        /** The eyes: out (1) or in (0). */
        public double eyes;

        public void rest() {
            rise = 1.25;
            reach = 0.85;
            nod = tilt = glance = in = lift = ahead = pitch = roll = spin = 0;
            jaw = 0.05;
            snap = wave = eyes = 1;
        }
    }

    public static final class Frame {
        public final Vec3[] foot = new Vec3[NODES], up = new Vec3[NODES], eye = new Vec3[2];
        public Vec3 neck = Vec3.ZERO, head = Vec3.ZERO, headWay = new Vec3(0, 0, 1), headUp = new Vec3(0, 1, 0), shell = Vec3.ZERO, shellWay = headWay, shellUp = headUp;
        public double jaw, in;

        public void between(Frame a, Frame b, double t) {
            Turning.mid(foot, a.foot, b.foot, t);
            Turning.mid(up, a.up, b.up, t);
            Turning.mid(eye, a.eye, b.eye, t);
            neck = a.neck.lerp(b.neck, t);
            head = a.head.lerp(b.head, t);
            shell = a.shell.lerp(b.shell, t);
            headWay = Turning.mid(a.headWay, b.headWay, t);
            headUp = Turning.mid(a.headUp, b.headUp, t);
            shellWay = Turning.mid(a.shellWay, b.shellWay, t);
            shellUp = Turning.mid(a.shellUp, b.shellUp, t);
            jaw = Mth.lerp(t, a.jaw, b.jaw);
            in = Mth.lerp(t, a.in, b.in);
        }
    }

    public final Frame now = new Frame(), before = new Frame();
    public final Cues cues = new Cues();
    /** How high the load rides over the foot. */
    public final double high;
    private final Vec3[] trail = new Vec3[40], eyeV = {Vec3.ZERO, Vec3.ZERO};
    private boolean started;
    private Vec3 pos = Vec3.ZERO, going = Vec3.ZERO, headAt = Vec3.ZERO, headWay = new Vec3(0, 0, 1), shellAt = Vec3.ZERO, shellV = Vec3.ZERO, was = Vec3.ZERO;
    private double yaw, crawl, in, rock, rockV, lean, leanV, shellYaw, shellTurn, pitch, roll, tilt, jaw;

    public Crawler(double high) {
        this.high = high;
        cues.rest();
    }

    public boolean ready() {
        return started && before.foot[0] != null;
    }

    public void tick(Vec3 at, float face, float look, Gait.Ground ground) {
        boolean fresh = !started || at.distanceToSqr(pos) > 100;
        Vec3 f = Gait.forward(face);
        if (fresh) {
            started = true;
            pos = at;
            yaw = shellYaw = face;
            going = was = shellV = Vec3.ZERO;
            rock = rockV = lean = leanV = shellTurn = 0;
            for (int i = 0; i < trail.length; i++) trail[i] = at.subtract(f.scale(i * GRAIN));
        } else before.between(now, now, 0);
        Vec3 moved = at.subtract(pos);
        going = going.lerp(moved, 0.4);
        pos = at;
        yaw = face;
        // the way it has gone, in beads: each keeps its distance from the one before
        trail[0] = at;
        for (int i = 1; i < trail.length; i++) {
            Vec3 d = trail[i].subtract(trail[i - 1]).multiply(1, 0, 1);
            double l = d.length();
            trail[i] = trail[i - 1].add(l < 1.0E-4 ? f.scale(-GRAIN) : d.scale(GRAIN / l));
        }
        double k = Math.min(0.9, 0.22 * cues.snap), speed = Gait.flat(going);
        in = Mth.lerp(Math.min(0.9, 0.2 * cues.snap), in, cues.in);
        crawl += speed * 2.4 + 0.02;
        for (int i = 0; i < NODES; i++) {
            double back = i * APART - AHEAD;
            Vec3 p = back <= 0 ? at.add(f.scale(-back)) : along(back);
            p = p.lerp(along(0.6), in * 0.96);
            double ripple = 0.06 * cues.wave * Math.sin(crawl * 2.2 - i * 1.25) * Math.min(1, 0.25 + speed * 6), edge = i == 0 || i == NODES - 1 ? 0.6 : 1;
            now.foot[i] = new Vec3(p.x, ground.at(p.x, p.z, at.y) + (0.34 + ripple) * edge, p.z);
        }
        for (int i = 0; i < NODES; i++) {
            Vec3 way = now.foot[Math.max(0, i - 1)].subtract(now.foot[Math.min(NODES - 1, i + 1)]);
            now.up[i] = Pieces.square(way.lengthSqr() < 1.0E-4 ? f : way.normalize(), new Vec3(0, 1, 0));
        }
        // the load, on a spring behind it all
        Vec3 seat = now.foot[3].lerp(now.foot[4], 0.35), want = seat.add(0, high + cues.lift, 0).add(f.scale(cues.ahead));
        shellAt = fresh ? want : shellAt.add(shellV);
        shellV = fresh ? Vec3.ZERO : shellV.scale(0.55).add(want.subtract(shellAt).scale(0.2 + 0.1 * cues.snap));
        Vec3 push = going.subtract(was);
        was = going;
        rockV = rockV * 0.86 + (-push.dot(f) * 26 - rock) * 0.09;
        rock += rockV;
        Vec3 l = Gait.left(yaw);
        leanV = leanV * 0.84 + (push.dot(l) * 40 - lean) * 0.08;
        lean += leanV;
        Vec3 line = now.foot[2].subtract(now.foot[5]).multiply(1, 0, 1);
        double to = in > 0.6 || line.lengthSqr() < 0.05 ? yaw : Gait.yawOf(line);
        shellTurn = cues.spin != 0 ? Mth.lerp(0.12, shellTurn, cues.spin) : shellTurn * 0.8 + Mth.wrapDegrees(to - shellYaw) * (Math.abs(shellTurn) > 6 ? 0.03 : 0.09);
        shellYaw += shellTurn;
        pitch = Mth.lerp(k, pitch, cues.pitch);
        roll = Mth.lerp(k, roll, cues.roll);
        double a = Math.toRadians(pitch + rock), sway = 1.6 * Math.sin(crawl * 1.1);
        now.shell = shellAt;
        now.shellWay = Gait.forward(shellYaw).scale(Math.cos(a)).add(0, Math.sin(a), 0);
        now.shellUp = Turning.tilted(now.shellWay, Math.toRadians(roll + lean + sway));
        front(f, look, fresh, k);
        if (fresh) before.between(now, now, 0);
    }

    private Vec3 along(double back) {
        double i = Mth.clamp(back / GRAIN, 0, trail.length - 1.001);
        return trail[(int) i].lerp(trail[(int) i + 1], i % 1);
    }

    private void front(Vec3 f, float look, boolean fresh, double k) {
        now.in = in;
        now.neck = now.foot[0].lerp(now.foot[1], 0.4).add(0, 0.25, 0);
        double hy = yaw + Mth.clamp(look, -70, 70) * 0.55;
        Vec3 out = Gait.forward(hy), want = now.neck.add(0, cues.rise + 0.05 * Math.sin(crawl), 0).add(out.scale(cues.reach));
        want = want.lerp(now.shell.add(0, -high * 0.45, 0), in);
        headAt = fresh || headAt.distanceToSqr(want) > 36 ? want : headAt.add(going.scale(0.9)).lerp(want, Math.min(0.9, 0.3 * cues.snap));
        double p = Math.toRadians(cues.nod), y = yaw + Mth.clamp(look + cues.glance, -100, 100);
        Vec3 w = Gait.forward(y).scale(Math.cos(p)).add(0, Math.sin(p), 0);
        headWay = fresh ? w : Turning.mid(headWay, w, Math.min(0.9, 0.32 * cues.snap));
        tilt = Mth.lerp(k, tilt, cues.tilt);
        jaw = Mth.lerp(0.4, jaw, cues.jaw);
        now.head = headAt;
        now.headWay = headWay;
        now.headUp = Turning.tilted(headWay, Math.toRadians(tilt));
        now.jaw = jaw;
        Vec3 l = now.headUp.cross(now.headWay).normalize();
        for (int i = 0; i < 2; i++) {                                // eyes on springs
            double s = i == 0 ? 1 : -1, o = cues.eyes * (1 - in);
            Vec3 at = headAt.add(now.headUp.scale(0.3 + 1.25 * o)).add(l.scale(s * (0.28 + 0.38 * o))).add(headWay.scale(0.15 + 0.3 * o));
            if (fresh || now.eye[i] == null || now.eye[i].distanceToSqr(at) > 16) {
                now.eye[i] = at;
                eyeV[i] = Vec3.ZERO;
                continue;
            }
            eyeV[i] = eyeV[i].scale(0.7).add(at.subtract(now.eye[i]).scale(0.2));
            now.eye[i] = now.eye[i].add(eyeV[i]);
        }
    }
}
