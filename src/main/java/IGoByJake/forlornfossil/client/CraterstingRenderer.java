package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.cratersting.Cratersting;
import IGoByJake.forlornfossil.cratersting.Pieces;
import IGoByJake.forlornfossil.cratersting.Rig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Draws every piece where the {@link Rig} has it, between the last tick and this one. */
public class CraterstingRenderer extends EntityRenderer<Cratersting> {
    private static final ResourceLocation TEXTURE = ForlornFossil.id("textures/entity/cratersting.png"), GLOW = ForlornFossil.id("textures/entity/cratersting_glow.png");
    /** Where its young sit on its back: which plate, how far to the left, how far up, how far forward. */
    private static final double[][] SEATS = {{0, 0.6, 0.9, 0.4}, {0, -0.55, 0.95, 0.75}, {2, 0.55, 0.85, -0.1}, {2, -0.5, 0.85, 0}, {0, 0.05, 1.2, 1.15}};
    private final ModelPart root, mite;
    private final Map<String, ModelPart> parts = new HashMap<>();
    private final Rig.Frame frame = new Rig.Frame();

    private record Placed(ModelPart part, Matrix4f at, Matrix3f normal, float glow) {
    }

    public CraterstingRenderer(EntityRendererProvider.Context context) {
        super(context);
        root = context.bakeLayer(ClientSetup.CRATERSTING);
        mite = context.bakeLayer(ClientSetup.STAR_MITE);
        shadowRadius = 2.4F;
    }

    @Override
    public ResourceLocation getTextureLocation(Cratersting e) {
        return TEXTURE;
    }

    @Override
    public void render(Cratersting e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        super.render(e, yaw, partial, pose, buffers, light);
        if (e.rig.now.foot[0] == null) return;                          // not ticked yet
        frame.between(e.rig.before, e.rig.now, partial);
        Vec3 origin = e.getPosition(partial);
        List<Placed> all = new ArrayList<>(96);
        double hot = e.open() ? 1 : e.asleep() ? -0.4 : e.doing("constellation") || e.doing("shed") || e.doing("waltz") ? 0.8 : e.phaseIndex() * 0.15;
        Pieces.place(frame, e.broken(), e.tickCount + partial, hot, (name, at, forward, up, wide, along, glow) ->
                all.add(place(parts.computeIfAbsent(name, root::getChild), at.subtract(origin).add(up.scale(all.size() % 5 * 0.0015)), forward, up, wide * (1 + all.size() % 6 * 0.006), along * (1 + all.size() % 7 * 0.004), glow)));      // no two faces quite in one plane
        int overlay = OverlayTexture.pack(OverlayTexture.u(0), OverlayTexture.v(e.hurtTime > 0)), lit = light(e);
        draw(all, pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), lit, overlay, false);
        draw(all, pose, buffers.getBuffer(RenderType.eyes(GLOW)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, true);
        if (e.young() <= 0 || e.dying()) return;
        List<Placed> young = new ArrayList<>();
        for (int i = 0; i < Math.min(SEATS.length, e.young()); i++) {
            double[] s = SEATS[i];
            Vec3 f = Rig.turn(frame.forward, i * 77 + 6 * Mth.sin((e.tickCount + partial) * 0.05F + i));
            Vec3 at = frame.spine[(int) s[0]].add(frame.left.scale(s[1])).add(frame.up.scale(s[2] + 17.6 / 16)).add(frame.forward.scale(s[3]));
            young.add(place(mite, at.subtract(origin), f, frame.up, 1, 1, 0.8));
        }
        draw(young, pose, buffers.getBuffer(RenderType.entityCutoutNoCull(StarMiteRenderer.TEXTURE)), lit, overlay, false);
        draw(young, pose, buffers.getBuffer(RenderType.eyes(StarMiteRenderer.GLOW)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, true);
    }

    private static Placed place(ModelPart part, Vec3 at, Vec3 f, Vec3 up, double wide, double along, double glow) {
        Vec3 u = up.normalize(), l = u.cross(f).normalize();
        // model: x to its left, y down, z behind
        Matrix3f turn = new Matrix3f((float) l.x, (float) l.y, (float) l.z, (float) -u.x, (float) -u.y, (float) -u.z, (float) -f.x, (float) -f.y, (float) -f.z);
        Matrix4f m = new Matrix4f().translation((float) at.x, (float) at.y, (float) at.z).mul(new Matrix4f(turn)).scale((float) wide, (float) wide, (float) along);
        return new Placed(part, m, turn, (float) Mth.clamp(glow, 0.05, 1));
    }

    private static void draw(List<Placed> all, PoseStack pose, VertexConsumer out, int light, int overlay, boolean glowing) {
        for (Placed p : all) {
            pose.pushPose();
            pose.last().pose().mul(p.at);
            pose.last().normal().mul(p.normal);
            float g = glowing ? p.glow : 1;
            p.part.render(pose, out, light, overlay, g, g, g, 1);
            pose.popPose();
        }
    }

    /** Lit by the open air over it, never quite dark. */
    private static int light(Cratersting e) {
        BlockPos p = e.blockPosition().above(2);
        return LightTexture.pack(Math.max(6, e.level().getBrightness(LightLayer.BLOCK, p)), e.level().getBrightness(LightLayer.SKY, p));
    }
}
