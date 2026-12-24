package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.entity.Field;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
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

    // ------------------------------------------------------------------ rails and an arrow

    private static final int RIM = 0x1A0508, DEEP = 0x7C1218, RED = 0xE8262C, PALE = 0xFF7A5E, HOT = 0xFFE8D4;
    private static final double X = 1 / 16.0;
    private static final Map<Field, Track> TRACKS = new HashMap<>();
    private static int names;

    /** What a strip or a slice looks like: along it, across it, how wide and how long. Everything in blocks. */
    private record Shape(boolean curved, double x, double z, double way, double half, double length, double mid, int turns) {
        static Shape lane(double x, double z, double dx, double dz, double half) {
            return new Shape(false, x, z, Math.atan2(dz, dx), half, Math.hypot(dx, dz), 1, 1);
        }

        /** Between a small ring round its middle and its full reach. With no turn to it, along is outward and across is round. */
        static Shape fan(double x, double z, double way, double half, double reach, int turns) {
            double in = Math.min(1.2, reach * 0.15), mid = (in + reach) / 2;
            return turns == 0 ? new Shape(true, x, z, way, half, reach, 1, 0) : new Shape(true, x, z, way - turns * half, (reach - in) / 2, 2 * half * mid, mid, turns);
        }

        double wide() {
            return curved ? (turns == 0 ? length : mid + half) + 0.7 : length + half + 4;
        }

        /** The colour of one pixel of the floor, dark and then lit; its place in the order in which they light up goes into at[0]. Not a pixel of it: 0. */
        long paint(double px, double pz, boolean even, boolean thin, double[] at) {
            double s, d, m = 1, dx = px - x, dz = pz - z, o = 1.25 * X;
            if (!curved) {
                double c = Math.cos(way), n = Math.sin(way);
                s = dx * c + dz * n;
                d = dz * c - dx * n;
            } else {
                double r = Math.hypot(dx, dz);
                if (turns == 0) {
                    if (r > length + o) return 0;
                    double off = Math.abs(Mth.wrapDegrees(Math.toDegrees(Math.atan2(dz, dx) - way))), side = half > 3.1 ? 99 : (half - Math.toRadians(off)) * r;
                    at[0] = r;
                    return body(Math.min(length - r, side), o, even, thin);
                }
                if (r > mid + half + 0.7) return 0;
                double a = (Math.atan2(dz, dx) - way) * turns;
                a -= Math.floor((a + 0.3) / (Math.PI * 2)) * Math.PI * 2;
                s = a * mid;
                d = r - mid;
                m = r / mid;
            }
            boolean head = turns != 0 && length < Math.PI * 2 * mid - 2.5 || !curved;
            double w = half + (curved && d < 0 ? 0.25 : 0.5), u = 1 - Math.abs(d) / w, lead = head ? curved ? Math.min(4.5, 1.6 + half * 0.4) : Math.min(2.6, 1.2 + half * 0.45) : 0, notch = lead * 0.47;
            double front = length + lead * u, back = length + notch * u, kf = m / Math.hypot(1, lead * m / w), kb = m / Math.hypot(1, notch * m / w);
            if (head && u > -X && s >= back - o / kb) {
                double h = Math.min((front - s) * kf, (s - back) * kb);
                at[0] = length + 0.01;
                if (h < -o) return 0;
                return h < 0 ? both(RIM, 255) : both((front - s) * kf < 2 * X ? PALE : RED, 255);
            }
            at[0] = s - notch * u;
            double in = Math.min(half - Math.abs(d), s * m);
            if (!head) in = Math.min(in, (length - s) * m);
            return s > back ? 0 : body(in, o, even, thin);
        }

        private static long body(double in, double o, boolean even, boolean thin) {
            if (in < -o) return 0;
            if (in < 0) return both(RIM, 255);
            if (in < X) return both(PALE, 255);
            if (in < 3 * X) return both(RED, 255);
            if (in < 3 * X + o) return both(RIM, 255);
            return (long) (thin ? abgr(RED, 128) : abgr(RIM, 62)) << 32 | abgr(even ? RED : DEEP, even ? 200 : 150) & 0xFFFFFFFFL;
        }

        private static long both(int colour, int alpha) {
            return (long) abgr(colour, alpha) << 32 | abgr(colour, alpha) & 0xFFFFFFFFL;
        }
    }

    private static int abgr(int c, int a) {
        return a << 24 | (c & 255) << 16 | (c >> 8 & 255) << 8 | c >> 16 & 255;
    }

    /** All the pixels of one of them, in the order in which they light up. Worked out beside the game, once. */
    private record Plan(int x0, int z0, int blocks, int[] pixel, int[] dark, int[] lit, int[] starts, double first, boolean[] used) {
        static Plan of(Shape s) {
            double w = s.wide();
            int x0 = Mth.floor(s.x - w), z0 = Mth.floor(s.z - w), n = Math.max(Mth.floor(s.x + w) - x0, Mth.floor(s.z + w) - z0) + 1, side = n * 16, count = 0;
            double first = -4;
            int slots = (int) Math.ceil((s.length + 10) * 16);
            int[] pixel = new int[1024], dark = new int[1024], lit = new int[1024], slot = new int[1024], many = new int[slots + 1];
            boolean[] used = new boolean[n * n];
            double[] at = new double[1];
            for (int j = 0; j < side; j++) for (int i = 0; i < side; i++) {
                long c = s.paint(x0 + (i + 0.5) / 16, z0 + (j + 0.5) / 16, (i + j) % 2 == 0, (i + j) % 2 == 0 && i % 2 == 0, at);
                if (c == 0) continue;
                if (count == pixel.length) {
                    int more = count * 2;
                    pixel = java.util.Arrays.copyOf(pixel, more);
                    dark = java.util.Arrays.copyOf(dark, more);
                    lit = java.util.Arrays.copyOf(lit, more);
                    slot = java.util.Arrays.copyOf(slot, more);
                }
                pixel[count] = j * side + i;
                dark[count] = (int) (c >> 32);
                lit[count] = (int) c;
                many[(slot[count++] = Mth.clamp((int) ((at[0] - first) * 16), 0, slots - 1)) + 1]++;
                used[j / 16 * n + i / 16] = true;
            }
            for (int k = 0; k < slots; k++) many[k + 1] += many[k];
            int[] next = many.clone(), p = new int[count], d = new int[count], l = new int[count];
            for (int k = 0; k < count; k++) {
                int to = next[slot[k]]++;
                p[to] = pixel[k];
                d[to] = dark[k];
                l[to] = lit[k];
            }
            return new Plan(x0, z0, n, p, d, l, many, first, used);
        }

        /** The first pixel that lies this far along or farther. */
        int from(double at) {
            return starts[Mth.clamp((int) ((at - first) * 16), 0, starts.length - 1)];
        }
    }

    /** One of them as it lies there now. */
    private static final class Track {
        private final Shape shape;
        private final java.util.concurrent.CompletableFuture<Plan> planned;
        private Plan plan;
        private DynamicTexture texture;
        private ResourceLocation name;
        private RenderType look;
        private int gone, lit, hot;
        private double[] high;
        private int measured = -99;

        private Track(Shape shape) {
            this.shape = shape;
            planned = java.util.concurrent.CompletableFuture.supplyAsync(() -> Plan.of(shape), net.minecraft.Util.backgroundExecutor());
        }

        private boolean ready() {
            if (plan != null) return true;
            if (!planned.isDone() || planned.isCompletedExceptionally()) return false;
            plan = planned.join();
            texture = new DynamicTexture(plan.blocks * 16, plan.blocks * 16, true);
            name = new ResourceLocation(ForlornFossil.MODID, "track_" + names++ % 4096);
            Minecraft.getInstance().getTextureManager().register(name, texture);
            look = RenderType.textPolygonOffset(name);
            for (int i = 0; i < plan.pixel.length; i++) put(i, plan.dark[i]);
            texture.upload();
            return true;
        }

        private void put(int i, int colour) {
            NativeImage image = texture.getPixels();
            if (image != null) image.setPixelRGBA(plan.pixel[i] % (plan.blocks * 16), plan.pixel[i] / (plan.blocks * 16), colour);
        }

        /** Lit as far as this, and wiped away as far as that. Only the pixels in between are touched. */
        private void moves(double front, double wiped, boolean arrived) {
            int l = arrived ? plan.pixel.length : plan.from(front - 0.1), h = arrived ? l : Math.max(l, plan.from(front + 0.1)), g = wiped <= 0 ? 0 : plan.from(wiped);
            if (l <= lit && h <= hot && g <= gone) return;
            for (int i = lit; i < l; i++) put(i, plan.lit[i]);
            for (int i = Math.max(l, hot); i < h; i++) if ((plan.dark[i] >>> 24) < 255) put(i, abgr(HOT, 255));
            for (int i = gone; i < g; i++) put(i, 0);
            lit = Math.max(l, lit);
            hot = Math.max(h, hot);
            gone = Math.max(g, gone);
            texture.upload();
        }

        private void draw(Field e, Vec3 at, float alpha, PoseStack pose, MultiBufferSource buffers) {
            int n = plan.blocks;
            if (high == null || e.tickCount - measured > 4) {
                high = new double[n * n];
                measured = e.tickCount;
                BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
                for (int j = 0; j < n; j++) for (int i = 0; i < n; i++)
                    high[j * n + i] = plan.used[j * n + i] ? face(e.level(), p, Direction.UP, Direction.Axis.Y, Direction.Axis.X, Direction.Axis.Z, plan.x0 + i, plan.z0 + j, at.y, 1) : Double.NaN;
            }
            VertexConsumer out = buffers.getBuffer(look);
            Matrix4f m = pose.last().pose();
            int a = (int) (alpha * 255);
            for (int j = 0; j < n; j++) for (int i = 0; i < n; i++) {
                double h = high[j * n + i];
                if (Double.isNaN(h)) continue;
                float x = (float) (plan.x0 + i - at.x), z = (float) (plan.z0 + j - at.z), y = (float) (h - at.y + 0.014), u = i / (float) n, v = j / (float) n, w = 1F / n;
                for (int turn = 0; turn < 2; turn++) for (int c = 0; c < 4; c++) {
                    int k = turn == 0 ? c : 3 - c, dx = k > 1 ? 1 : 0, dz = k == 1 || k == 2 ? 1 : 0;
                    out.vertex(m, x + dx, y, z + dz).color(255, 255, 255, a).uv(u + dx * w, v + dz * w).uv2(15728880).endVertex();
                }
            }
        }

        private void close() {
            if (name != null) Minecraft.getInstance().getTextureManager().release(name);
        }
    }

    private static Track track(Field e, Shape shape) {
        Track t = TRACKS.get(e);
        if (t != null && t.shape.equals(shape)) return t;
        if (t != null) t.close();
        TRACKS.put(e, t = new Track(shape));
        return t;
    }

    /** Once a tick: what is no longer there needs no picture. */
    public static void tidy() {
        if (TRACKS.isEmpty()) return;
        TRACKS.entrySet().removeIf(t -> {
            if (!t.getKey().isRemoved() && t.getKey().level() == Minecraft.getInstance().level) return false;
            t.getValue().close();
            return true;
        });
    }

    private static float shown(double done, double age) {
        return (float) (Math.min(1, age / 3) * (done > 0.82 && done < 1 && (int) age % 2 == 0 ? 0.72 : 1));
    }

    /** Two rails and an arrow at the end; the light runs along it, and when it gets there, so does the boss. */
    static void lane(Field e, float partial, PoseStack pose, MultiBufferSource buffers) {
        org.joml.Vector3f s = e.shape();
        double l = Math.hypot(s.x, s.z), age = e.tickCount + partial, ticks = e.life() - s.y, done = Mth.clamp(age / Math.max(1, ticks), 0, 1);
        if (l < 0.5) return;
        Track t = track(e, Shape.lane(e.getX(), e.getZ(), s.x, s.z, e.reach()));
        if (!t.ready()) return;
        t.moves(done * (l + 1) - 1, s.y <= 0 ? 0 : Mth.clamp((age - ticks) / s.y, 0, 1) * l, done >= 1);
        t.draw(e, e.getPosition(partial), shown(done, age), pose, buffers);
    }

    /** The same bent round, for a sweep. One that comes from everywhere at once has no arrow and fills from the middle out. */
    static void fan(Field e, float partial, PoseStack pose, MultiBufferSource buffers) {
        org.joml.Vector3f s = e.shape();
        double age = e.tickCount + partial, done = e.done(partial);
        Track t = track(e, Shape.fan(e.getX(), e.getZ(), s.x, s.y, e.reach(), (int) s.z));
        if (!t.ready()) return;
        t.moves(done * (t.shape.length + (s.z == 0 ? 0 : 1.5)) - (s.z == 0 ? 0 : 1.5), 0, done >= 1);
        t.draw(e, e.getPosition(partial), shown(done, age), pose, buffers);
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
