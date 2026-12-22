package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.top.GearTopEntity;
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
import net.minecraft.world.phys.Vec3;

public class GearTopRenderer extends EntityRenderer<GearTopEntity> {
    private static final ResourceLocation TEXTURE = ForlornFossil.id("textures/entity/gear_top.png");
    private final ModelPart root, top;

    public GearTopRenderer(EntityRendererProvider.Context context) {
        super(context);
        root = context.bakeLayer(ClientSetup.TOP);
        top = root.getChild("top");
        shadowRadius = 0.5F;
    }

    @Override
    public void render(GearTopEntity e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        Vec3 v = e.position().subtract(e.xo, e.yo, e.zo);
        if (!e.onRail()) {                                         // leans into where it is going
            pose.mulPose(Axis.XP.rotationDegrees((float) Mth.clamp(v.z * 14, -14, 14)));
            pose.mulPose(Axis.ZP.rotationDegrees((float) Mth.clamp(-v.x * 14, -14, 14)));
        }
        pose.scale(-1, -1, 1);
        pose.translate(0, -1.5F, 0);
        top.yRot = Mth.lerp(partial, e.spinO, e.spin);
        root.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(e, yaw, partial, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(GearTopEntity e) {
        return TEXTURE;
    }
}
