package IGoByJake.forlornfossil.body;

import net.minecraft.world.phys.Vec3;

/** Something long and light that is held at one end: it trails, swings out in a turn, and hangs when nothing pulls at it. In the world, a tick at a time. */
public final class Ribbon {
    private final Vec3[] now, was;
    private final double bone;
    private boolean started;

    /** @param n how many lengths it has, and how long each is */
    public Ribbon(int n, double bone) {
        now = new Vec3[n + 1];
        was = new Vec3[n + 1];
        this.bone = bone;
    }

    public int lengths() {
        return now.length - 1;
    }

    /**
     * @param way   which way it would lie if it could choose, and how much it insists, 0 to 1
     * @param fall  how heavy it is
     * @param floor it does not go under this
     */
    public void tick(Vec3 root, Vec3 way, double insists, double fall, double floor) {
        way = way.normalize();
        boolean fresh = !started || now[0].distanceToSqr(root) > 100;
        started = true;
        Vec3 at = root;
        for (int i = 0; i < now.length; i++) {
            Vec3 to;
            if (fresh) to = root.add(way.scale(bone * i));
            else if (i == 0) to = root;
            else {
                Vec3 drift = now[i].subtract(was[i]).scale(0.8), free = now[i].add(drift).add(0, -fall, 0), d = free.lerp(at.add(way.scale(bone)), insists / (1 + 0.5 * i)).subtract(at);
                to = at.add((d.lengthSqr() < 1.0E-5 ? way : d.normalize()).scale(bone));
                if (to.y < floor) to = new Vec3(to.x, floor, to.z);
            }
            was[i] = fresh ? to : now[i];
            now[i] = at = to;
        }
    }

    public boolean ready() {
        return started;
    }

    public Vec3 at(int i, double partial) {
        return was[i].lerp(now[i], partial);
    }

    /** Its pieces, one to a length; the last may be another. It is flat: across is which way it is broad, where it is held. */
    public void place(String name, String tip, Vec3 root, Vec3 across, double partial, double glow, Pieces.Sink out) {
        Vec3 a = root, up = null;
        for (int i = 1; i < now.length; i++) {
            Vec3 b = at(i, partial), d = b.subtract(a);
            double l = d.length();
            if (l > 1.0E-3) {
                d = d.scale(1 / l);
                up = Pieces.square(d, up == null ? d.cross(across) : up);
                out.piece(i == now.length - 1 ? tip : name, a, d, up, 1, l / bone, glow);
            }
            a = b;
        }
    }
}
