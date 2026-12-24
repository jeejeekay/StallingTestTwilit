package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.cratersting.StarSeed;
import IGoByJake.forlornfossil.cratersting.StarSpike;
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

/** The crystals: spikes out of the ground, and the diamonds it leaps to. */
public final class StarRenderers {
    private StarRenderers() {
    }

    private static void model(ModelPart part, ResourceLocation texture, ResourceLocation glow, PoseStack pose, MultiBufferSource buffers, int light, float bright) {
        part.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light, OverlayTexture.NO_OVERLAY);
        part.render(pose, buffers.getBuffer(RenderType.eyes(glow)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, bright, bright, bright, 1);
    }

    public static class Spike extends EntityRenderer<StarSpike> {
        private static final ResourceLocation TEXTURE = ForlornFossil.id("textures/entity/star_spike.png"), GLOW = ForlornFossil.id("textures/entity/star_spike_glow.png");
        private final ModelPart root;

        public Spike(EntityRendererProvider.Context context) {
            super(context);
            root = context.bakeLayer(ClientSetup.STAR_SPIKE);
        }

        @Override
        public ResourceLocation getTextureLocation(StarSpike e) {
            return TEXTURE;
        }

        @Override
        public void render(StarSpike e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
            float out = e.out(partial), size = e.size();
            if (e.warns(partial) < 1) Warning.draw(e.level(), e.getPosition(partial), net.minecraft.core.Direction.UP, 0.5 * Math.max(1, size), e.warns(partial), e.tickCount, pose, buffers);
            if (out <= 0) return;
            pose.pushPose();
            pose.translate(0, (out - 1) * 1.6F * size, 0);
            pose.mulPose(Axis.YP.rotationDegrees(-e.getYRot()));
            pose.scale(-size, -size, size);
            pose.translate(0, -1.5F, 0);
            model(root, TEXTURE, GLOW, pose, buffers, light, 0.9F);
            pose.popPose();
        }
    }

    public static class Seed extends EntityRenderer<StarSeed> {
        private static final ResourceLocation TEXTURE = ForlornFossil.id("textures/entity/star_seed.png"), GLOW = ForlornFossil.id("textures/entity/star_seed_glow.png");
        private final ModelPart root;

        public Seed(EntityRendererProvider.Context context) {
            super(context);
            root = context.bakeLayer(ClientSetup.STAR_SEED);
        }

        @Override
        public ResourceLocation getTextureLocation(StarSeed e) {
            return TEXTURE;
        }

        @Override
        public void render(StarSeed e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
            float age = e.tickCount + partial;
            pose.pushPose();
            pose.translate(0, StarSeed.HEIGHT, 0);
            if (!e.lodged()) pose.mulPose(Axis.of(new org.joml.Vector3f(0.6F, 0.7F, 0.3F).normalize()).rotation(age * 0.7F));     // tumbling
            else pose.mulPose(Axis.YP.rotation(age * 0.05F + e.getId()));
            pose.scale(-1.2F, -1.2F, 1.2F);
            pose.translate(0, -0.75F, 0);
            model(root, TEXTURE, GLOW, pose, buffers, light, e.state() == StarSeed.BURNING ? 1 : 0.65F + 0.25F * Mth.sin(age * 0.3F));
            pose.popPose();
        }
    }
}
