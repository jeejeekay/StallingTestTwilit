package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.client.model.FossilModel;
import IGoByJake.forlornfossil.client.model.WheelModel;
import IGoByJake.forlornfossil.fossil.FossilBoss;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LightLayer;

/** Two bodies, one boss: swaps to the wheel once it has curled up, and back when it unfolds. */
public class FossilRenderer extends MobRenderer<FossilBoss, EntityModel<FossilBoss>> {
    private static final ResourceLocation[] BODY = {tex("forlorn_fossil"), tex("forlorn_fossil_cracked1"), tex("forlorn_fossil_cracked2")},
            BODY_GLOW = {tex("forlorn_fossil_glow"), tex("forlorn_fossil_cracked1_glow"), tex("forlorn_fossil_cracked2_glow")};
    private static final ResourceLocation WHEEL = tex("forlorn_wheel"), WHEEL_GLOW = tex("forlorn_wheel_glow");
    private final FossilModel body;
    private final WheelModel wheel;

    public FossilRenderer(EntityRendererProvider.Context context) {
        super(context, new FossilModel(context.bakeLayer(ClientSetup.FOSSIL)), 2.2F);
        body = (FossilModel) model;
        wheel = new WheelModel(context.bakeLayer(ClientSetup.WHEEL));
        addLayer(new GlowLayer<>(this, e -> showsWheel(e) ? WHEEL_GLOW : BODY_GLOW[cracks(e)]));
    }

    private static ResourceLocation tex(String name) {
        return ForlornFossil.id("textures/entity/" + name + ".png");
    }

    static boolean showsWheel(FossilBoss e) {
        return e.isWheel() && !(e.doing("curl") && e.stage().ordinal() == 0) || e.doing("unfurl") && e.stage().ordinal() == 0 && e.stageProgress(0) < 0.5F;
    }

    private static int cracks(FossilBoss e) {
        return e.hasMask() ? Math.min(2, e.hits()) : 0;
    }

    @Override
    public void render(FossilBoss e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        model = showsWheel(e) ? wheel : body;
        super.render(e, yaw, partial, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(FossilBoss e) {
        return showsWheel(e) ? WHEEL : BODY[cracks(e)];
    }

    /** Lit by the floor it stands on, not by the dark up at its head; and its own heart always gives a little. */
    @Override
    protected int getBlockLightLevel(FossilBoss e, BlockPos pos) {
        int light = 8;
        for (int y = 0; y <= 3; y += 3) light = Math.max(light, e.level().getBrightness(LightLayer.BLOCK, e.blockPosition().above(y)));
        return light;
    }

    @Override
    protected float getFlipDegrees(FossilBoss e) {
        return 0;
    }
}
