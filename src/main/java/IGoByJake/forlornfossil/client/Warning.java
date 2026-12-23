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
 * onto whatever is there: floors, steps, walls, ceilings. Which picture it uses is each player's own choice
 * (config/forlornfossil-client.toml, or /forlornwarning).
 */
public final class Warning {
    /** The pictures there are; the first is the one it comes with. */
    public static final String[] STYLES = {"cross", "ring", "fangs"};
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
        String style = ClientOptions.style();
        double grown = radius * (0.12 + 0.88 * t);
        if (radius > 1.1) paint(level, at, side, radius, buffers.getBuffer(look("edge", radius)), pose, 0.55F);      // how far it will reach
        paint(level, at, side, grown, buffers.getBuffer(look(style, radius)), pose, t > 0.82F && (int) age % 2 == 0 ? 0.75F : 1);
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
