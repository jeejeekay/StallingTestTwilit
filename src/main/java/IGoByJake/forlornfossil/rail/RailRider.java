package IGoByJake.forlornfossil.rail;

import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;

/**
 * Something moving along a rail. Keeps a few rail sides behind and ahead and averages over them, so a round wall
 * made of square blocks is ridden as a smooth curve.
 */
public final class RailRider {
    private static final int SIZE = 10, AT = 4;
    private static final double SPREAD = 1.1;
    private final RailNode[] nodes = new RailNode[SIZE];
    /** How far from the node it is at to the next one, 0 to 1. */
    private double part;
    private int climb;

    public boolean attach(BlockGetter level, RailNode node) {
        Arrays.fill(nodes, null);
        part = 0;
        if (!RailPath.valid(level, node)) return false;
        nodes[AT] = node;
        fill(level);
        return nodes[AT + 1] != null;
    }

    private void fill(BlockGetter level) {
        for (int i = AT + 1; i < SIZE; i++) if (nodes[i] == null && nodes[i - 1] != null) nodes[i] = RailPath.next(level, nodes[i - 1], climb);
        for (int i = AT - 1; i >= 0; i--) if (nodes[i] == null && nodes[i + 1] != null) nodes[i] = RailPath.previous(level, nodes[i + 1]);
    }

    /** Moves along; false when the rail has ended (or been broken). */
    public boolean advance(BlockGetter level, double distance, int climb) {
        if (climb != this.climb) {
            this.climb = climb;
            for (int i = AT + 2; i < SIZE; i++) nodes[i] = null;
            fill(level);
        }
        if (nodes[AT] == null || !RailPath.isRail(level, nodes[AT].pos())) return false;
        while (distance > 0) {
            if (nodes[AT + 1] == null) return false;
            double length = Math.max(0.05, nodes[AT].centre().distanceTo(nodes[AT + 1].centre()));
            double left = (1 - part) * length;
            if (distance < left) {
                part += distance / length;
                return true;
            }
            distance -= left;
            part = 0;
            System.arraycopy(nodes, 1, nodes, 0, SIZE - 1);
            nodes[SIZE - 1] = nodes[SIZE - 2] == null ? null : RailPath.next(level, nodes[SIZE - 2], climb);
        }
        return true;
    }

    public void turnRound() {
        if (nodes[AT + 1] == null) return;
        RailNode[] old = nodes.clone();
        Arrays.fill(nodes, null);
        for (int i = 0; i < SIZE; i++) {
            int from = 2 * AT + 1 - i;                    // the next node becomes the one it is at
            if (from >= 0 && from < SIZE && old[from] != null) nodes[i] = old[from].turned();
        }
        part = 1 - part;
    }

    public RailNode node() {
        return nodes[AT];
    }

    /** The point on the rail's face, smoothed. */
    public Vec3 position() {
        Vec3[] c = new Vec3[SIZE];
        for (int i = AT; i < SIZE; i++) c[i] = nodes[i] != null ? nodes[i].centre() : c[i - 1].scale(2).subtract(c[i - 2] == null ? c[i - 1] : c[i - 2]);
        for (int i = AT - 1; i >= 0; i--) c[i] = nodes[i] != null ? nodes[i].centre() : c[i + 1].scale(2).subtract(c[i + 2]);
        return blend(c);
    }

    /** Away from the rail, flat. */
    public Vec3 out() {
        Vec3[] f = new Vec3[SIZE];
        for (int i = 0; i < SIZE; i++) f[i] = nodes[i] == null ? Vec3.ZERO : new Vec3(nodes[i].face().getStepX(), 0, nodes[i].face().getStepZ());
        Vec3 out = blend(f);
        return out.lengthSqr() < 1.0E-4 ? f[AT] : out.normalize();
    }

    /** The way it is going, flat. */
    public Vec3 along() {
        Vec3 o = out();
        return nodes[AT].clockwise() ? new Vec3(-o.z, 0, o.x) : new Vec3(o.z, 0, -o.x);
    }

    private Vec3 blend(Vec3[] v) {
        Vec3 sum = Vec3.ZERO;
        double total = 0;
        for (int i = 0; i < SIZE; i++) {
            double d = (i - AT - part) / SPREAD, w = Math.exp(-0.5 * d * d);
            sum = sum.add(v[i].scale(w));
            total += w;
        }
        return sum.scale(1 / total);
    }
}
