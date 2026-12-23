package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.cairnfang.Bones;
import IGoByJake.forlornfossil.cairnfang.Cairnfang;
import IGoByJake.forlornfossil.cairnfang.Gait;
import IGoByJake.forlornfossil.cairnfang.Hide;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The bare beast where its {@link Gait} has it, and on top of that every wolf still holding on. */
public class CairnfangRenderer extends EntityRenderer<Cairnfang> {
    static final ResourceLocation TEXTURE = ForlornFossil.id("textures/entity/cairnfang.png"), GLOW = ForlornFossil.id("textures/entity/cairnfang_glow.png");
    private final ModelPart root;
    private final CairnlingRenderer.Model wolf;
    private final Map<String, ModelPart> parts = new HashMap<>();
    private final Gait.Frame frame = new Gait.Frame();

    private record Placed(ModelPart part, Matrix4f at, Matrix3f normal, float glow) {
    }

    public CairnfangRenderer(EntityRendererProvider.Context context) {
        super(context);
        root = context.bakeLayer(ClientSetup.CAIRNFANG);
        wolf = new CairnlingRenderer.Model(context.bakeLayer(ClientSetup.CAIRNLING));
        shadowRadius = 1.8F;
    }

    @Override
    public ResourceLocation getTextureLocation(Cairnfang e) {
        return TEXTURE;
    }

    @Override
    public void render(Cairnfang e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        super.render(e, yaw, partial, pose, buffers, light);
        if (!e.gait.ready() || e.gait.before.top[0] == null) return;            // not ticked yet
        frame.between(e.gait.before, e.gait.now, partial);
        Vec3 origin = e.getPosition(partial);
        float age = e.tickCount + partial;
        double glow = e.asleep() ? 0.12 : e.open() ? 1 : 0.75;
        List<Placed> all = new ArrayList<>(48);
        Bones.place(frame, e.fangs(), age, glow, (name, at, forward, up, wide, along, g) ->
                all.add(place(parts.computeIfAbsent(name, root::getChild), at.subtract(origin), forward, up, wide, along, g)));
        int overlay = OverlayTexture.pack(OverlayTexture.u(0), OverlayTexture.v(e.hurtTime > 0)), lit = light(e);
        for (boolean glowing : new boolean[]{false, true}) {
            VertexConsumer out = buffers.getBuffer(glowing ? RenderType.eyes(GLOW) : RenderType.entityCutoutNoCull(TEXTURE));
            for (Placed p : all) draw(p, pose, out, lit, overlay, glowing);
        }
        hide(e, origin, age, pose, buffers, lit);
    }

    /** Each clings on in its own way, breathes out of step with the others, and looks about. */
    private void hide(Cairnfang e, Vec3 origin, float age, PoseStack pose, MultiBufferSource buffers, int lit) {
        boolean shaking = e.doing("scatter") && e.stage().ordinal() == 0 || e.doing("shed");
        for (boolean glowing : new boolean[]{false, true}) {
            VertexConsumer out = buffers.getBuffer(glowing ? RenderType.eyes(CairnlingRenderer.GLOW) : RenderType.entityCutoutNoCull(CairnlingRenderer.TEXTURE));
            for (int i = 0; i < Hide.SEATS; i++) {
                if ((e.bound() >> i & 1) == 0) continue;
                Hide.Seat s = Hide.seat(frame, i);
                boolean snaps = e.doing("snapside") && ((Hide.LEFT | Hide.RIGHT) >> i & 1) == 1;
                Vec3 at = s.at().add(s.out().scale(13 / 16.0 + (snaps ? 0.25 * Math.max(0, Mth.sin(age * 1.6F)) : 0)));
                if (shaking) at = at.add(s.out().scale(0.08 * Mth.sin(age * 2.6F + i)));
                wolf.cling(i, age, e.asleep(), snaps);
                draw(place(wolf.root(), at.subtract(origin), s.way(), s.out(), 1, 1, e.asleep() ? 0.1 : 0.9), pose, out, lit, OverlayTexture.NO_OVERLAY, glowing);
            }
        }
    }

    private static Placed place(ModelPart part, Vec3 at, Vec3 f, Vec3 up, double wide, double along, double glow) {
        Vec3 l = up.cross(f).normalize(), u = f.cross(l);
        // model: x to its left, y down, z behind
        Matrix3f turn = new Matrix3f((float) l.x, (float) l.y, (float) l.z, (float) -u.x, (float) -u.y, (float) -u.z, (float) -f.x, (float) -f.y, (float) -f.z);
        Matrix4f m = new Matrix4f().translation((float) at.x, (float) at.y, (float) at.z).mul(new Matrix4f(turn)).scale((float) wide, (float) wide, (float) along);
        return new Placed(part, m, turn, (float) Mth.clamp(glow, 0.05, 1));
    }

    private static void draw(Placed p, PoseStack pose, VertexConsumer out, int light, int overlay, boolean glowing) {
        pose.pushPose();
        pose.last().pose().mul(p.at);
        pose.last().normal().mul(p.normal);
        float g = glowing ? p.glow : 1;
        p.part.render(pose, out, glowing ? LightTexture.FULL_BRIGHT : light, glowing ? OverlayTexture.NO_OVERLAY : overlay, g, g, g, 1);
        pose.popPose();
    }

    /** Lit by the open air over it, never quite dark. */
    private static int light(Cairnfang e) {
        BlockPos p = e.blockPosition().above(2);
        return LightTexture.pack(Math.max(6, e.level().getBrightness(LightLayer.BLOCK, p)), e.level().getBrightness(LightLayer.SKY, p));
    }
}
