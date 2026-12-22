package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.cratersting.StarMite;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class StarMiteRenderer extends MobRenderer<StarMite, StarMiteRenderer.Model> {
    static final ResourceLocation TEXTURE = ForlornFossil.id("textures/entity/star_mite.png"), GLOW = ForlornFossil.id("textures/entity/star_mite_glow.png");

    public StarMiteRenderer(EntityRendererProvider.Context context) {
        super(context, new Model(context.bakeLayer(ClientSetup.STAR_MITE)), 0.4F);
        addLayer(new GlowLayer<>(this, e -> GLOW));
    }

    @Override
    public ResourceLocation getTextureLocation(StarMite e) {
        return TEXTURE;
    }

    public static class Model extends HierarchicalModel<StarMite> {
        private final ModelPart root, body;
        private final ModelPart[] thigh = new ModelPart[5], shin = new ModelPart[5];

        Model(ModelPart root) {
            this.root = root;
            body = root.getChild("body");
            for (int i = 0; i < 5; i++) {
                thigh[i] = body.getChild("leg" + i).getChild("thigh" + i);
                shin[i] = thigh[i].getChild("shin" + i);
            }
        }

        @Override
        public ModelPart root() {
            return root;
        }

        /** Five legs, each two fifths of a step after the last: it rolls along more than it walks. */
        @Override
        public void setupAnim(StarMite e, float swing, float amount, float age, float headYaw, float headPitch) {
            root.getAllParts().forEach(ModelPart::resetPose);
            float a = Math.min(1, amount * 1.6F), s = swing * 1.3F;
            for (int i = 0; i < 5; i++) {
                float at = s + i * Mth.TWO_PI * 0.4F;
                thigh[i].yRot += Mth.sin(at) * 0.45F * a;
                thigh[i].xRot -= Math.max(0, Mth.cos(at)) * 0.5F * a - Mth.sin(age * 0.15F + i) * 0.04F;
                shin[i].xRot += Math.max(0, Mth.cos(at)) * 0.35F * a;
            }
            body.y += Mth.sin(s * 2) * 0.5F * a;
            body.yRot += Mth.sin(s * 0.5F) * 0.25F * a;
            body.xRot -= Mth.sin(attackTime * Mth.PI) * 0.8F;
        }
    }
}
