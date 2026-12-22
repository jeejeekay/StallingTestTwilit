package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.cratersting.StarSeed;
import IGoByJake.forlornfossil.cratersting.StarSpike;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** The crystals: spikes out of the ground, and the stars with the lines between them. */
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
            StarSeed other = e.other();
            if (other != null) line(pose, buffers, e.light().subtract(e.getPosition(partial)), other.light().subtract(e.getPosition(partial)), age, e.state() == StarSeed.DRAWN);
        }

        /** Drawn: a hair of light. Burning: a white core in a violet sheath, with sparks running along it. */
        private static void line(PoseStack pose, MultiBufferSource buffers, Vec3 from, Vec3 to, float age, boolean thin) {
            VertexConsumer out = buffers.getBuffer(RenderType.lightning());
            Matrix4f m = pose.last().pose();
            Vec3 way = to.subtract(from);
            double length = way.length();
            if (length < 0.1) return;
            way = way.scale(1 / length);
            Vec3 a = way.cross(new Vec3(0, 1, 0)).normalize(), b = way.cross(a);
            if (thin) {
                SmeltcoilRenderer.rod(out, m, from, to, a, b, 0.03, 0.75F, 0.8F, 1F, 0.4F + 0.3F * Mth.sin(age * 1.8F));
                return;
            }
            double throb = 1 + 0.15 * Math.sin(age * 2.7);
            SmeltcoilRenderer.rod(out, m, from, to, a, b, 0.08 * throb, 1F, 1F, 1F, 0.95F);
            SmeltcoilRenderer.rod(out, m, from, to, a, b, 0.22 * throb, 0.6F, 0.45F, 1F, 0.45F);
            SmeltcoilRenderer.rod(out, m, from, to, a, b, 0.42 * throb, 1F, 0.45F, 0.8F, 0.16F);
            for (int i = 0; i < 4; i++) {
                double at = (age * 0.09 + i * 0.25) % 1 * length;
                Vec3 p = from.add(way.scale(at));
                SmeltcoilRenderer.rod(out, m, p.subtract(way.scale(0.14)), p.add(way.scale(0.14)), a, b, 0.3, 1F, 1F, 1F, 0.6F);
            }
        }
    }
}
