package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.entity.Shardling;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class ShardlingRenderer extends MobRenderer<Shardling, ShardlingRenderer.Model> {
    private static final ResourceLocation TEXTURE = ForlornFossil.id("textures/entity/shardling.png"), GLOW = ForlornFossil.id("textures/entity/shardling_glow.png");

    public ShardlingRenderer(EntityRendererProvider.Context context) {
        super(context, new Model(context.bakeLayer(ClientSetup.SHARDLING)), 0.35F);
        addLayer(new GlowLayer<>(this, e -> GLOW));
    }

    @Override
    public ResourceLocation getTextureLocation(Shardling e) {
        return TEXTURE;
    }

    public static class Model extends HierarchicalModel<Shardling> {
        private final ModelPart root, body, head, jaw, tail, legL, legR, shinL, shinR, armL, armR;

        Model(ModelPart root) {
            this.root = root;
            body = root.getChild("body");
            head = body.getChild("head");
            jaw = head.getChild("jaw");
            tail = body.getChild("tail");
            legL = body.getChild("leg_l");
            legR = body.getChild("leg_r");
            shinL = legL.getChild("shin_l");
            shinR = legR.getChild("shin_r");
            armL = body.getChild("arm_l");
            armR = body.getChild("arm_r");
        }

        @Override
        public ModelPart root() {
            return root;
        }

        @Override
        public void setupAnim(Shardling e, float swing, float amount, float age, float headYaw, float headPitch) {
            root.getAllParts().forEach(ModelPart::resetPose);
            head.yRot += headYaw * Mth.DEG_TO_RAD * 0.7F;
            head.xRot += headPitch * Mth.DEG_TO_RAD * 0.7F;
            float a = Math.min(1, amount * 1.4F), s = swing * 1.1F;
            legL.xRot += Mth.sin(s) * a;
            legR.xRot -= Mth.sin(s) * a;
            shinL.xRot += Math.max(0, Mth.cos(s)) * a * 0.7F;
            shinR.xRot += Math.max(0, -Mth.cos(s)) * a * 0.7F;
            body.y += Mth.abs(Mth.sin(s)) * a;
            tail.yRot += Mth.sin(s * 0.5F + age * 0.08F) * 0.35F;
            jaw.xRot += 0.15F + Mth.sin(age * 0.9F) * 0.15F + attackTime * 0.8F;
            head.xRot -= Mth.sin(attackTime * Mth.PI) * 0.7F;
            armL.xRot += Mth.sin(age * 0.3F) * 0.15F - attackTime;
            armR.xRot -= Mth.sin(age * 0.3F) * 0.15F + attackTime;
        }
    }
}
