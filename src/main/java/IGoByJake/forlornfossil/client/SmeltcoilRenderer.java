package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.boss.BossMove.Stage;
import IGoByJake.forlornfossil.smeltcoil.SerpentBody;
import IGoByJake.forlornfossil.smeltcoil.Smeltcoil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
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
import org.joml.Matrix4f;

/** Draws the head, every segment along the body, and the weld beam. */
public class SmeltcoilRenderer extends EntityRenderer<Smeltcoil> {
    private static final ResourceLocation HEAD = tex("head"), HEAD_GLOW = tex("head_glow"), SEGMENT = tex("segment"), SEGMENT_GLOW = tex("segment_glow"),
            TAIL = tex("tail"), TAIL_GLOW = tex("tail_glow");
    private final ModelPart head, segment, tail;
    private final ModelPart[] petals = new ModelPart[3], fins = new ModelPart[2];

    public SmeltcoilRenderer(EntityRendererProvider.Context context) {
        super(context);
        head = context.bakeLayer(ClientSetup.SMELT_HEAD);
        segment = context.bakeLayer(ClientSetup.SMELT_SEGMENT);
        tail = context.bakeLayer(ClientSetup.SMELT_TAIL);
        ModelPart h = head.getChild("head");
        for (int i = 0; i < 3; i++) petals[i] = h.getChild("arm" + i).getChild("petal" + i);
        fins[0] = h.getChild("fin_l");
        fins[1] = h.getChild("fin_r");
        shadowRadius = 0;
    }

    private static ResourceLocation tex(String name) {
        return ForlornFossil.id("textures/entity/smeltcoil_" + name + ".png");
    }

    @Override
    public ResourceLocation getTextureLocation(Smeltcoil e) {
        return HEAD;
    }

    @Override
    public void render(Smeltcoil e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (!e.body.ready()) return;
        Vec3 origin = e.getPosition(partial), centre = origin.add(0, 1, 0);
        int overlay = OverlayTexture.pack(OverlayTexture.u(0), OverlayTexture.v(e.hurtTime > 0));
        int shown = SerpentBody.SEGMENTS;                               // dying: it goes off from the tail
        if (e.doing("death") && e.stage() != Stage.WINDUP) shown = e.stage() == Stage.RECOVER ? 0 : (int) Math.ceil(SerpentBody.SEGMENTS * (1 - e.stageProgress(partial)));
        float age = e.tickCount + partial;
        for (int i = 0; i < shown; i++) {
            Vec3 at = e.body.at(i, partial), way = e.body.heading(i, centre, partial);
            boolean last = i == SerpentBody.SEGMENTS - 1;
            float size = last ? 1.1F : 1.32F - 0.36F * i / SerpentBody.SEGMENTS;         // tapers
            float heat = 0.65F + 0.35F * Mth.sin(age * 0.35F - i * 0.8F);                // a pulse of heat running down it
            piece(e, last ? tail : segment, last ? TAIL : SEGMENT, last ? TAIL_GLOW : SEGMENT_GLOW, pose, buffers, at.subtract(origin), at,
                    (float) Math.toDegrees(Math.atan2(-way.x, way.z)), (float) -Math.asin(Mth.clamp(way.y, -1, 1)), size, overlay, heat);
        }
        float jaw = jaw(e, partial, age);
        for (int i = 0; i < 3; i++) petals[i].xRot = petals[i].getInitialPose().xRot - jaw * 1.15F;
        for (int i = 0; i < 2; i++) fins[i].zRot = fins[i].getInitialPose().zRot + (i == 0 ? 1 : -1) * (jaw * 0.25F + Mth.sin(age * 0.2F) * 0.06F);
        head.getChild("head").zRot = drilling(e) ? age * 0.9F : 0;
        piece(e, head, HEAD, HEAD_GLOW, pose, buffers, centre.subtract(origin), centre,
                Mth.rotLerp(partial, e.yRotO, e.getYRot()), Mth.lerp(partial, e.xRotO, e.getXRot()) * Mth.DEG_TO_RAD, 1.3F, overlay, 0.8F + 0.2F * Mth.sin(age * 0.5F));
        int beam = e.beam();
        if (beam != Smeltcoil.NO_BEAM) {
            Vec3 mouth = centre.add(e.getViewVector(partial).scale(1.5));
            for (int i = 0; i < (beam == Smeltcoil.FIRING_TWIN ? 2 : 1); i++) {
                Vec3 end = e.beamEnd(centre, i == 1);
                beam(pose, buffers, (i == 0 ? mouth : centre).subtract(origin), end.subtract(origin), age, beam == Smeltcoil.AIMING);
            }
        }
    }

    /** The petals close to a point and spin when it is going through something. */
    private static boolean drilling(Smeltcoil e) {
        return e.doing("bomb") && e.stage() == Stage.ACTIVE || (e.doing("breach") || e.doing("rise") || e.doing("launch") || e.doing("burrow") || e.doing("sink")) && e.stage() == Stage.ACTIVE || e.doing("stitch");
    }

    private static float jaw(Smeltcoil e, float partial, float age) {
        if (e.asleep() || drilling(e)) return 0;
        if (e.beam() != Smeltcoil.NO_BEAM) return e.beam() == Smeltcoil.AIMING ? 0.45F : 0.8F + Mth.sin(age * 3) * 0.05F;
        float p = e.stageProgress(partial);
        if (e.doing("rise") && e.stage() == Stage.RECOVER) return p > 0.2F && p < 0.75F ? 1 + Mth.sin(age * 2.2F) * 0.08F : 0.2F;
        if (e.doing("overheat") || e.doing("death")) return 0.9F + Mth.sin(age * 2.2F) * 0.1F;
        if (e.doing("snap")) return e.stage() == Stage.WINDUP ? p * 1.1F : e.stage() == Stage.ACTIVE ? Math.max(0, 1.1F - p * 2.2F) : 0;
        if (e.doing("thrash") || e.doing("wedged")) return 0.35F + Mth.sin(age * 0.8F) * 0.3F;
        return 0.14F + Mth.sin(age * 0.12F) * 0.08F;
    }

    private void piece(Smeltcoil e, ModelPart model, ResourceLocation texture, ResourceLocation glow, PoseStack pose, MultiBufferSource buffers, Vec3 offset, Vec3 at,
                       float yaw, float pitch, float size, int overlay, float heat) {
        pose.pushPose();
        pose.translate(offset.x, offset.y, offset.z);
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        pose.scale(-size, -size, size);
        pose.mulPose(Axis.XP.rotation(pitch));
        BlockPos p = BlockPos.containing(at);
        int light = LightTexture.pack(Math.max(7, e.level().getBrightness(LightLayer.BLOCK, p)), e.level().getBrightness(LightLayer.SKY, p));
        model.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light, overlay);
        model.render(pose, buffers.getBuffer(RenderType.eyes(glow)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, heat, heat, heat, 1);
        pose.popPose();
    }

    // ------------------------------------------------------------------ the weld beam

    /** Aiming: a hair-thin flickering line. Firing: a white core with two hot strands twisting round it. */
    private static void beam(PoseStack pose, MultiBufferSource buffers, Vec3 from, Vec3 to, float age, boolean aiming) {
        VertexConsumer out = buffers.getBuffer(RenderType.lightning());
        Matrix4f m = pose.last().pose();
        Vec3 way = to.subtract(from);
        double length = way.length();
        if (length < 0.1) return;
        way = way.scale(1 / length);
        Vec3 a = way.cross(Math.abs(way.y) > 0.95 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize(), b = way.cross(a);
        if (aiming) {
            rod(out, m, from, to, a, b, 0.025, 1F, 0.75F, 0.35F, 0.35F + 0.3F * Mth.sin(age * 2.5F));
            return;
        }
        double throb = 1 + Math.sin(age * 2.9) * 0.12;
        rod(out, m, from, to, a, b, 0.10 * throb, 1F, 0.98F, 0.9F, 0.95F);
        rod(out, m, from, to, a, b, 0.24 * throb, 1F, 0.62F, 0.2F, 0.35F);
        int steps = Math.max(4, (int) (length * 1.6));
        for (int strand = 0; strand < 2; strand++) {
            Vec3 last = null;
            for (int i = 0; i <= steps; i++) {
                double f = i / (double) steps, turn = f * length * 1.5 - age * 1.1 + strand * Math.PI, r = 0.34 * Math.min(1, Math.min(f, 1 - f) * 8 + 0.15);
                Vec3 p = from.add(way.scale(length * f)).add(a.scale(Math.cos(turn) * r)).add(b.scale(Math.sin(turn) * r));
                if (last != null) rod(out, m, last, p, a, b, 0.045, strand == 0 ? 1F : 0.55F, strand == 0 ? 0.7F : 0.95F, strand == 0 ? 0.25F : 0.8F, 0.8F);
                last = p;
            }
        }
        for (int i = 0; i < 3; i++) {                                   // a flare where it bites
            double s = 0.5 + i * 0.35 + Math.sin(age * 2 + i) * 0.1;
            rod(out, m, to.subtract(way.scale(0.15)), to, a, b, s, 1F, 0.7F, 0.3F, 0.4F - i * 0.1F);
        }
    }

    /** A bar of light: two crossed flat strips, both sides drawn. */
    private static void rod(VertexConsumer out, Matrix4f m, Vec3 from, Vec3 to, Vec3 a, Vec3 b, double width, float red, float green, float blue, float alpha) {
        for (Vec3 side : new Vec3[]{a.scale(width), b.scale(width)}) {
            Vec3[] p = {from.subtract(side), from.add(side), to.add(side), to.subtract(side)};
            for (int i = 0; i < 4; i++) out.vertex(m, (float) p[i].x, (float) p[i].y, (float) p[i].z).color(red, green, blue, alpha).endVertex();
            for (int i = 3; i >= 0; i--) out.vertex(m, (float) p[i].x, (float) p[i].y, (float) p[i].z).color(red, green, blue, alpha).endVertex();
        }
    }
}
