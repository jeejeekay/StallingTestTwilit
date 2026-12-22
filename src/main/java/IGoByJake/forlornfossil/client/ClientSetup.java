package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.client.model.FossilGeometry;
import IGoByJake.forlornfossil.client.model.GearTopGeometry;
import IGoByJake.forlornfossil.client.model.ShardlingGeometry;
import IGoByJake.forlornfossil.client.model.WheelGeometry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ForlornFossil.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientSetup {
    static final ModelLayerLocation FOSSIL = layer("forlorn_fossil"), WHEEL = layer("forlorn_wheel"), TOP = layer("gear_top"), SHARDLING = layer("shardling");

    private ClientSetup() {
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(ForlornFossil.id(name), "main");
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(FOSSIL, FossilGeometry::create);
        event.registerLayerDefinition(WHEEL, WheelGeometry::create);
        event.registerLayerDefinition(TOP, GearTopGeometry::create);
        event.registerLayerDefinition(SHARDLING, ShardlingGeometry::create);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ForlornFossil.FORLORN_FOSSIL.get(), FossilRenderer::new);
        event.registerEntityRenderer(ForlornFossil.GEAR_TOP.get(), GearTopRenderer::new);
        event.registerEntityRenderer(ForlornFossil.SHARDLING.get(), ShardlingRenderer::new);
        event.registerEntityRenderer(ForlornFossil.CLATTER_GEAR_ENTITY.get(), ThrownItemRenderer::new);
    }

    @SubscribeEvent
    public static void overlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("speed_gauge", new SpeedGauge());
    }
}
