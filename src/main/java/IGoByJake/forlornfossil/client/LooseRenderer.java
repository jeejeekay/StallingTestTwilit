package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.body.Pieces;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayerLocation;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Draws something that is made of loose pieces, each put into the world on its own: no joints, no parents. The body's
 * own maths says where every piece goes. A piece is modelled with its length along -z and its back toward -y.
 */
public abstract class LooseRenderer<T extends Entity> extends EntityRenderer<T> {
    private final ModelPart root;
    private final Map<String, ModelPart> parts = new HashMap<>();
    private final ResourceLocation skin, glow;

    protected record Placed(ModelPart part, Matrix4f at, Matrix3f normal, float glow) {
    }

    protected LooseRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, String texture, float shadow) {
        super(context);
        root = context.bakeLayer(layer);
        skin = texture(texture);
        glow = texture(texture + "_glow");
        shadowRadius = shadow;
    }

    static ResourceLocation texture(String name) {
        return ForlornFossil.id("textures/entity/" + name + ".png");
    }

    /** Every piece, in world coordinates. */
    protected abstract void pieces(T e, float partial, float age, Pieces.Sink out);

    protected boolean ready(T e) {
        return true;
    }

    protected ResourceLocation glow(T e) {
        return glow;
    }

    /** Whatever else belongs to it, drawn round this origin. */
    protected void more(T e, Vec3 origin, float partial, float age, PoseStack pose, MultiBufferSource buffers, int light) {
    }

    /** For things that are partly see-through. */
    protected RenderType look(T e, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }

    @Override
    public ResourceLocation getTextureLocation(T e) {
        return skin;
    }

    @Override
    public void render(T e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        super.render(e, yaw, partial, pose, buffers, light);
        if (!ready(e)) return;
        Vec3 origin = e.getPosition(partial);
        float age = e.tickCount + partial;
        List<Placed> all = new ArrayList<>(64);
        pieces(e, partial, age, (name, at, forward, up, wide, along, g) -> all.add(put(parts.computeIfAbsent(name, root::getChild), at.subtract(origin), forward, up, wide, along, g)));
        int overlay = OverlayTexture.pack(OverlayTexture.u(0), OverlayTexture.v(e instanceof LivingEntity l && l.hurtTime > 0)), lit = light(e);
        for (boolean glowing : new boolean[]{false, true}) {
            VertexConsumer out = buffers.getBuffer(glowing ? RenderType.eyes(glow(e)) : look(e, getTextureLocation(e)));
            for (Placed p : all) draw(p, pose, out, lit, overlay, glowing);
        }
        more(e, origin, partial, age, pose, buffers, lit);
    }

    protected static Placed put(ModelPart part, Vec3 at, Vec3 f, Vec3 up, double wide, double along, double glow) {
        Vec3 l = up.cross(f).normalize(), u = f.cross(l);
        // model: x to its left, y down, z behind
        Matrix3f turn = new Matrix3f((float) l.x, (float) l.y, (float) l.z, (float) -u.x, (float) -u.y, (float) -u.z, (float) -f.x, (float) -f.y, (float) -f.z);
        Matrix4f m = new Matrix4f().translation((float) at.x, (float) at.y, (float) at.z).mul(new Matrix4f(turn)).scale((float) wide, (float) wide, (float) along);
        return new Placed(part, m, turn, (float) Mth.clamp(glow, 0.04, 1));
    }

    protected static void draw(Placed p, PoseStack pose, VertexConsumer out, int light, int overlay, boolean glowing) {
        pose.pushPose();
        pose.last().pose().mul(p.at);
        pose.last().normal().mul(p.normal);
        float g = glowing ? p.glow : 1;
        p.part.render(pose, out, glowing ? LightTexture.FULL_BRIGHT : light, glowing ? OverlayTexture.NO_OVERLAY : overlay, g, g, g, 1);
        pose.popPose();
    }

    /** Lit by the open air over it, never quite dark. */
    protected static int light(Entity e) {
        BlockPos p = e.blockPosition().above(2);
        return LightTexture.pack(Math.max(6, e.level().getBrightness(LightLayer.BLOCK, p)), e.level().getBrightness(LightLayer.SKY, p));
    }
}
