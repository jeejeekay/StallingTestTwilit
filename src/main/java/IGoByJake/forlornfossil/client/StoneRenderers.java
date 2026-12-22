package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.cairnfang.StoneTooth;
import IGoByJake.forlornfossil.cairnfang.ThrownFang;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** The stone it fights with: teeth out of the ground, and a fang it has thrown. */
public final class StoneRenderers {
    private StoneRenderers() {
    }

    public static class Tooth extends EntityRenderer<StoneTooth> {
        private static final ResourceLocation TEXTURE = ForlornFossil.id("textures/entity/stone_tooth.png");
        private final ModelPart root;

        public Tooth(EntityRendererProvider.Context context) {
            super(context);
            root = context.bakeLayer(ClientSetup.STONE_TOOTH);
        }

        @Override
        public ResourceLocation getTextureLocation(StoneTooth e) {
            return TEXTURE;
        }

        @Override
        public void render(StoneTooth e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
            float out = e.out(partial), size = e.size();
            if (out <= 0) return;
            pose.pushPose();
            pose.translate(0, (out - 1) * 1.75F * size, 0);
            pose.mulPose(Axis.YP.rotationDegrees(180 - e.getYRot() + (e.getId() * 37 % 40 - 20)));
            pose.scale(-size, -size, size);
            pose.translate(0, -1.5F, 0);
            root.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
    }

    public static class Fang extends EntityRenderer<ThrownFang> {
        private final ModelPart fang;

        public Fang(EntityRendererProvider.Context context) {
            super(context);
            fang = context.bakeLayer(ClientSetup.CAIRNFANG).getChild("sabre");
        }

        @Override
        public ResourceLocation getTextureLocation(ThrownFang e) {
            return CairnfangRenderer.TEXTURE;
        }

        /** In the air it turns end over end about its middle; landed, it stands point down, leaning, and shivers as it cracks. */
        @Override
        public void render(ThrownFang e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
            boolean stuck = e.state() == ThrownFang.STUCK;
            float age = e.tickCount + partial, shiver = stuck ? e.cracks() * 1.2F * Mth.sin(age * 2.1F) : 0;
            pose.pushPose();
            pose.translate(0, stuck ? 0.75 : 0.8, 0);
            pose.mulPose(Axis.YP.rotationDegrees(180 - e.getYRot()));
            pose.scale(-1, -1, 1);
            pose.mulPose(Axis.XP.rotation(stuck ? 1.3F : Mth.lerp(partial, e.spinO, e.spin)));
            pose.mulPose(Axis.ZP.rotationDegrees(shiver));
            pose.scale(1.15F, 1.15F, 1.15F);
            pose.translate(0, 0, 0.78);
            fang.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(CairnfangRenderer.TEXTURE)), light, OverlayTexture.pack(OverlayTexture.u(e.cracks() * 0.12F), OverlayTexture.v(false)));
            pose.popPose();
        }
    }
}
