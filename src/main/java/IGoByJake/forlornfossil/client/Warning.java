package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.ForlornFossil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

/**
 * The one warning every boss shares: it starts small, and when it has grown to its full size the blow lands. It is painted
 * onto whatever is there: floors, steps, walls, ceilings.
 */
public final class Warning {
    private static final int[] SIZES = {32, 64, 128};
    private static final Map<String, RenderType> LOOKS = new HashMap<>();

    private Warning() {
    }

    private static RenderType look(String style, double radius) {
        int px = SIZES[0];
        for (int s : SIZES) if (Math.abs(s - radius * 32) < Math.abs(px - radius * 32)) px = s;
        return LOOKS.computeIfAbsent(style + "_" + px, n -> RenderType.textPolygonOffset(new ResourceLocation(ForlornFossil.MODID, "textures/entity/warning/" + n + ".png")));
    }

    /** @param t 0 as it appears, 1 as the blow lands */
    public static void draw(Level level, Vec3 at, Direction side, double radius, float t, float age, PoseStack pose, MultiBufferSource buffers) {
        if (t <= 0 || t > 1.001F) return;
        double grown = radius * (0.12 + 0.88 * t);
        if (radius > 1.1) paint(level, at, side, radius, buffers.getBuffer(look("edge", radius)), pose, 0.55F);      // how far it will reach
        paint(level, at, side, grown, buffers.getBuffer(look("fangs", radius)), pose, t > 0.82F && (int) age % 2 == 0 ? 0.75F : 1);
    }

    // ------------------------------------------------------------------ strips and slices

    private static final RenderType PLAIN = RenderType.textPolygonOffset(new ResourceLocation(ForlornFossil.MODID, "textures/entity/warning/plain.png"));
    private static final int RIM = 0x1A0508, RED = 0xE8262C, HOT = 0xFFE0C8;

    /** One corner after the other of a flat piece of floor; each is laid on whatever is under it. */
    private static final class Floor {
        private final Level level;
        private final Vec3 at;
        private final Matrix4f m;
        private final VertexConsumer out;
        private final BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();

        private Floor(Level level, Vec3 at, PoseStack pose, MultiBufferSource buffers) {
            this.level = level;
            this.at = at;
            this.m = pose.last().pose();
            this.out = buffers.getBuffer(PLAIN);
        }

        /** Four corners (x, z from the middle), as high as the floor is under the middle of them. */
        private void quad(double[] c, int colour, double alpha, int layer) {
            if (alpha <= 0.01) return;
            double mx = at.x + (c[0] + c[2] + c[4] + c[6]) / 4, mz = at.z + (c[1] + c[3] + c[5] + c[7]) / 4;
            double plane = face(level, p, Direction.UP, Direction.Axis.Y, Direction.Axis.X, Direction.Axis.Z, Mth.floor(mx), Mth.floor(mz), at.y, 1);
            if (Double.isNaN(plane)) return;
            float y = (float) (plane - at.y + 0.014 + layer * 0.006);
            int r = colour >> 16 & 255, g = colour >> 8 & 255, b = colour & 255, a = (int) (Mth.clamp(alpha, 0, 1) * 255);
            for (int turn = 0; turn < 2; turn++) for (int i = 0; i < 4; i++) {
                int k = (turn == 0 ? i : 3 - i) * 2;
                out.vertex(m, (float) c[k], y, (float) c[k + 1]).color(r, g, b, a).uv(0.5F, 0.5F).uv2(15728880).endVertex();
            }
        }
    }

    /** Two rails and an arrow at the end; the light runs along it, and when it gets there, so does the boss. */
    static void lane(IGoByJake.forlornfossil.entity.Field e, float partial, PoseStack pose, MultiBufferSource buffers) {
        org.joml.Vector3f s = e.shape();
        double l = Math.hypot(s.x, s.z), age = e.tickCount + partial, ticks = e.life() - s.y, half = e.reach();
        if (l < 0.5) return;
        double fx = s.x / l, fz = s.z / l, fills = Mth.clamp(age / Math.max(1, ticks), 0, 1), gone = s.y <= 0 ? 0 : Mth.clamp((age - ticks) / s.y, 0, 1) * l, seen = Math.min(1, age / 3), front = fills * l;
        Floor floor = new Floor(e.level(), e.getPosition(partial), pose, buffers);
        double step = 0.5;
        for (double a = Math.floor(gone / step) * step; a < l - 0.01; a += step) {
            double b = Math.min(l, a + step), from = Math.max(a, gone);
            if (from >= b) continue;
            strip(floor, fx, fz, from, b, -half - 0.09, -half + 0.2, RIM, 0.75 * seen, 0);
            strip(floor, fx, fz, from, b, half - 0.2, half + 0.09, RIM, 0.75 * seen, 0);
            strip(floor, fx, fz, from, b, -half, -half + 0.12, RED, seen, 1);
            strip(floor, fx, fz, from, b, half - 0.12, half, RED, seen, 1);
            boolean lit = b <= front + 0.01;
            for (double w = -half + 0.2; w < half - 0.2; w += 1) strip(floor, fx, fz, from, b, w, Math.min(half - 0.2, w + 1), RED, (lit ? 0.36 : 0.12) * seen, 0);
            if (fills < 1 && front >= a && front < b) for (double w = -half + 0.2; w < half - 0.2; w += 1) strip(floor, fx, fz, a, b, w, Math.min(half - 0.2, w + 1), HOT, 0.85, 2);
        }
        double head = half + 0.5;                                   // the arrow it ends in
        for (double w = 0; w < head; w += 0.5) for (int side = -1; side <= 1; side += 2) {
            double w1 = Math.min(head, w + 0.5), out0 = l + (head - w) * 0.8, out1 = l + (head - w1) * 0.8;
            floor.quad(corners(fx, fz, l, side * w, out0, side * w, out1, side * w1, l, side * w1), RED, 0.8 * seen, 1);
        }
    }

    private static double[] corners(double fx, double fz, double... at) {
        double[] c = new double[8];
        for (int i = 0; i < 4; i++) {
            c[i * 2] = fx * at[i * 2] - fz * at[i * 2 + 1];
            c[i * 2 + 1] = fz * at[i * 2] + fx * at[i * 2 + 1];
        }
        return c;
    }

    private static void strip(Floor floor, double fx, double fz, double a, double b, double left, double right, int colour, double alpha, int layer) {
        floor.quad(corners(fx, fz, a, left, b, left, b, right, a, right), colour, alpha, layer);
    }

    /** A slice: its rim and its two sides, and the red runs out from the middle to the rim. */
    static void fan(IGoByJake.forlornfossil.entity.Field e, float partial, PoseStack pose, MultiBufferSource buffers) {
        org.joml.Vector3f s = e.shape();
        double r = e.reach(), t = e.done(partial), seen = Math.min(1, (e.tickCount + partial) / 3), way = s.x, half = s.y;
        Floor floor = new Floor(e.level(), e.getPosition(partial), pose, buffers);
        int cuts = Math.max(4, Math.min(56, (int) Math.ceil(half * 2 * r / 0.9)));
        boolean round = half > Math.PI * 0.98;
        double step = Math.max(0.8, r / 14);
        for (int i = 0; i < cuts; i++) {
            double a = way - half + 2 * half * i / cuts, b = way - half + 2 * half * (i + 1) / cuts;
            for (double q = 0; q < r - 0.01; q += step) {
                double z = Math.min(r, q + step);
                floor.quad(polar(a, b, q, z), RED, (z <= r * t + 0.4 ? 0.36 : 0.12) * seen, 0);
            }
            floor.quad(polar(a, b, r - 0.24, r + 0.09), RIM, 0.75 * seen, 1);
            floor.quad(polar(a, b, r - 0.12, r), RED, seen, 2);
            if (t < 1) floor.quad(polar(a, b, Math.max(0, r * t - 0.18), r * t), HOT, 0.8, 2);
        }
        if (!round) for (int side = -1; side <= 1; side += 2) {
            double a = way + side * half, fx = Math.cos(a), fz = Math.sin(a);
            for (double q = 0; q < r; q += 0.5) {
                strip(floor, fx, fz, q, Math.min(r, q + 0.5), -0.15, 0.15, RIM, 0.75 * seen, 1);
                strip(floor, fx, fz, q, Math.min(r, q + 0.5), -0.06, 0.06, RED, seen, 2);
            }
        }
    }

    private static double[] polar(double a, double b, double near, double far) {
        return new double[]{Math.cos(a) * near, Math.sin(a) * near, Math.cos(a) * far, Math.sin(a) * far, Math.cos(b) * far, Math.sin(b) * far, Math.cos(b) * near, Math.sin(b) * near};
    }

    /** Lays a square of this half width over every block face under it that looks this way. */
    private static void paint(Level level, Vec3 at, Direction side, double r, VertexConsumer out, PoseStack pose, float alpha) {
        Matrix4f m = pose.last().pose();
        Direction.Axis n = side.getAxis(), ua = n == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X, va = n == Direction.Axis.Y ? Direction.Axis.Z : Direction.Axis.Y;
        double cu = at.get(ua), cv = at.get(va), cn = at.get(n);
        int sign = side.getAxisDirection().getStep(), a = (int) (alpha * 255);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int u = Mth.floor(cu - r); u <= Mth.floor(cu + r - 1.0E-4); u++) for (int v = Mth.floor(cv - r); v <= Mth.floor(cv + r - 1.0E-4); v++) {
            double plane = face(level, p, side, n, ua, va, u, v, cn, sign);
            if (Double.isNaN(plane)) continue;
            double u0 = Math.max(u, cu - r), u1 = Math.min(u + 1, cu + r), v0 = Math.max(v, cv - r), v1 = Math.min(v + 1, cv + r), h = plane - cn + sign * 0.012;
            float tu0 = (float) ((u0 - cu + r) / (2 * r)), tu1 = (float) ((u1 - cu + r) / (2 * r)), tv0 = (float) ((v0 - cv + r) / (2 * r)), tv1 = (float) ((v1 - cv + r) / (2 * r));
            double[][] c = {{u0, v0, tu0, tv0}, {u0, v1, tu0, tv1}, {u1, v1, tu1, tv1}, {u1, v0, tu1, tv0}};
            for (int turn = 0; turn < 2; turn++) for (int i = 0; i < 4; i++) {           // seen from both sides: which one faces out depends on the axis
                double[] k = c[turn == 0 ? i : 3 - i];
                float x = 0, y = 0, z = 0;
                for (Direction.Axis axis : Direction.Axis.values()) {
                    float value = (float) (axis == n ? h : axis == ua ? k[0] - cu : k[1] - cv);
                    if (axis == Direction.Axis.X) x = value;
                    else if (axis == Direction.Axis.Y) y = value;
                    else z = value;
                }
                out.vertex(m, x, y, z).color(255, 255, 255, a).uv((float) k[2], (float) k[3]).uv2(15728880).endVertex();
            }
        }
    }

    /** Where along the normal the nearest face is that looks this way; not a number if there is none near. */
    private static double face(Level level, BlockPos.MutableBlockPos p, Direction side, Direction.Axis n, Direction.Axis ua, Direction.Axis va, int u, int v, double cn, int sign) {
        int from = Mth.floor(cn + sign * 1.2);
        boolean open = false;
        for (int i = 0; i < 5; i++) {
            int w = from - sign * i;
            p.set(n == Direction.Axis.X ? w : ua == Direction.Axis.X ? u : v, n == Direction.Axis.Y ? w : v, n == Direction.Axis.Z ? w : ua == Direction.Axis.Z ? u : v);
            BlockState s = level.getBlockState(p);
            VoxelShape shape = s.getCollisionShape(level, p);
            if (shape.isEmpty()) {
                open = true;
                continue;
            }
            if (open || i == 0) return w + (sign > 0 ? shape.max(n) : shape.min(n));
        }
        return Double.NaN;
    }

    static Level level() {
        return Minecraft.getInstance().level;
    }
}
