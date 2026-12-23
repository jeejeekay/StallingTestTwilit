package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.fossil.HerdBeast;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** One of the herd at full gallop, coming up out of the dust as it starts. */
public class HerdBeastRenderer extends EntityRenderer<HerdBeast> {
    private static final ResourceLocation SKIN = LooseRenderer.texture("herd_beast"), GLOW = LooseRenderer.texture("herd_beast_glow");
    private final ModelPart root, body, head;
    /** Front left, front right, hind left, hind right. */
    private final ModelPart[] leg = new ModelPart[4], low = new ModelPart[4];

    public HerdBeastRenderer(EntityRendererProvider.Context context) {
        super(context);
        root = context.bakeLayer(ClientSetup.HERD_BEAST);
        body = root.getChild("body");
        head = body.getChild("head");
        for (int i = 0; i < 4; i++) {
            String n = (i < 2 ? "f" : "h") + (i % 2 == 0 ? "l" : "r");
            leg[i] = body.getChild("leg_" + n);
            low[i] = leg[i].getChild("low_" + n);
        }
        shadowRadius = 0.8F;
    }

    @Override
    public ResourceLocation getTextureLocation(HerdBeast e) {
        return SKIN;
    }

    @Override
    public void render(HerdBeast e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        super.render(e, yaw, partial, pose, buffers, light);
        root.getAllParts().forEach(ModelPart::resetPose);
        float s = (e.tickCount + partial) * 0.75F + e.getId();
        for (int i = 0; i < 4; i++) {
            float at = s + (i < 2 ? 0 : 2.5F) + (i % 2) * 0.5F;
            leg[i].xRot += Mth.sin(at) * 0.95F;
            low[i].xRot += (i < 2 ? 0.8F : -0.6F) * Math.max(0, Mth.cos(at));
        }
        body.xRot += Mth.sin(s + 0.8F) * 0.13F;
        body.y -= Mth.abs(Mth.sin(s)) * 2;
        head.xRot += 0.3F - Mth.sin(s + 0.8F) * 0.12F;
        pose.pushPose();
        pose.translate(0, (e.up(partial) - 1) * 1.8F, 0);
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        pose.scale(-1, -1, 1);
        pose.translate(0, -1.501F, 0);
        root.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(SKIN)), Math.max(light, LightTexture.pack(5, 0)), OverlayTexture.NO_OVERLAY);
        root.render(pose, buffers.getBuffer(RenderType.eyes(GLOW)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
