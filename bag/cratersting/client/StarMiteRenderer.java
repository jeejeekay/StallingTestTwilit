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
        private final ModelPart root, body, head;
        private final ModelPart[] tail = new ModelPart[3];

        Model(ModelPart root) {
            this.root = root;
            body = root.getChild("body");
            head = body.getChild("head");
            tail[0] = body.getChild("tail0");
            tail[1] = tail[0].getChild("tail1");
            tail[2] = tail[1].getChild("tail2");
        }

        @Override
        public ModelPart root() {
            return root;
        }

        /** Like a silverfish, all wriggle; the tail stands up over it and comes down when it stings. */
        @Override
        public void setupAnim(StarMite e, float swing, float amount, float age, float headYaw, float headPitch) {
            root.getAllParts().forEach(ModelPart::resetPose);
            float a = 0.15F + Math.min(1, amount * 1.6F), s = age * 0.9F, sting = Mth.sin(attackTime * Mth.PI);
            head.yRot += Mth.cos(s) * 0.22F * a + headYaw * Mth.DEG_TO_RAD * 0.4F;
            body.yRot += Mth.cos(s + 0.8F) * 0.14F * a;
            for (int i = 0; i < 3; i++) {
                tail[i].yRot += Mth.cos(s + 1.6F + i * 0.7F) * 0.28F * a;
                tail[i].xRot += 0.62F + Mth.sin(age * 0.12F + i) * 0.05F + sting * (i == 0 ? 0.5F : 0.3F);
            }
        }
    }
}
