package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.client.model.CairnfangGeometry;
import IGoByJake.forlornfossil.client.model.CairnlingGeometry;
import IGoByJake.forlornfossil.client.model.CraterstingGeometry;
import IGoByJake.forlornfossil.client.model.FossilGeometry;
import IGoByJake.forlornfossil.client.model.GearTopGeometry;
import IGoByJake.forlornfossil.client.model.ShardlingGeometry;
import IGoByJake.forlornfossil.client.model.SmeltHeadGeometry;
import IGoByJake.forlornfossil.client.model.SmeltSegmentGeometry;
import IGoByJake.forlornfossil.client.model.SmeltTailGeometry;
import IGoByJake.forlornfossil.client.model.StarMiteGeometry;
import IGoByJake.forlornfossil.client.model.StarSeedGeometry;
import IGoByJake.forlornfossil.client.model.StarSpikeGeometry;
import IGoByJake.forlornfossil.client.model.StoneToothGeometry;
import IGoByJake.forlornfossil.client.model.WheelGeometry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ForlornFossil.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientSetup {
    static final ModelLayerLocation FOSSIL = layer("forlorn_fossil"), WHEEL = layer("forlorn_wheel"), TOP = layer("gear_top"), SHARDLING = layer("shardling"),
            SMELT_HEAD = layer("smeltcoil_head"), SMELT_SEGMENT = layer("smeltcoil_segment"), SMELT_TAIL = layer("smeltcoil_tail"),
            CRATERSTING = layer("cratersting"), STAR_SPIKE = layer("star_spike"), STAR_SEED = layer("star_seed"), STAR_MITE = layer("star_mite"),
            CAIRNFANG = layer("cairnfang"), CAIRNLING = layer("cairnling"), STONE_TOOTH = layer("stone_tooth");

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
        event.registerLayerDefinition(SMELT_HEAD, SmeltHeadGeometry::create);
        event.registerLayerDefinition(SMELT_SEGMENT, SmeltSegmentGeometry::create);
        event.registerLayerDefinition(SMELT_TAIL, SmeltTailGeometry::create);
        event.registerLayerDefinition(CRATERSTING, CraterstingGeometry::create);
        event.registerLayerDefinition(STAR_SPIKE, StarSpikeGeometry::create);
        event.registerLayerDefinition(STAR_SEED, StarSeedGeometry::create);
        event.registerLayerDefinition(STAR_MITE, StarMiteGeometry::create);
        event.registerLayerDefinition(CAIRNFANG, CairnfangGeometry::create);
        event.registerLayerDefinition(CAIRNLING, CairnlingGeometry::create);
        event.registerLayerDefinition(STONE_TOOTH, StoneToothGeometry::create);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ForlornFossil.FORLORN_FOSSIL.get(), FossilRenderer::new);
        event.registerEntityRenderer(ForlornFossil.GEAR_TOP.get(), GearTopRenderer::new);
        event.registerEntityRenderer(ForlornFossil.SHARDLING.get(), ShardlingRenderer::new);
        event.registerEntityRenderer(ForlornFossil.SMELTCOIL.get(), SmeltcoilRenderer::new);
        event.registerEntityRenderer(ForlornFossil.SLAG_GLOB.get(), c -> new ThrownItemRenderer<>(c, 1.6F, true));
        event.registerEntityRenderer(ForlornFossil.CRATERSTING.get(), CraterstingRenderer::new);
        event.registerEntityRenderer(ForlornFossil.STAR_SPIKE.get(), StarRenderers.Spike::new);
        event.registerEntityRenderer(ForlornFossil.STAR_SEED.get(), StarRenderers.Seed::new);
        event.registerEntityRenderer(ForlornFossil.STAR_MITE.get(), StarMiteRenderer::new);
        event.registerEntityRenderer(ForlornFossil.CAIRNFANG.get(), CairnfangRenderer::new);
        event.registerEntityRenderer(ForlornFossil.CAIRNLING.get(), CairnlingRenderer::new);
        event.registerEntityRenderer(ForlornFossil.STONE_TOOTH.get(), StoneRenderers.Tooth::new);
        event.registerEntityRenderer(ForlornFossil.THROWN_FANG.get(), StoneRenderers.Fang::new);
        event.registerEntityRenderer(ForlornFossil.CLATTER_GEAR_ENTITY.get(), ThrownItemRenderer::new);
    }

    @SubscribeEvent
    public static void particles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ForlornFossil.STREAK.get(), s -> new StreakParticle.Provider(s, 0));
        event.registerSpriteSet(ForlornFossil.STAR_STREAK.get(), s -> new StreakParticle.Provider(s, 1));
        event.registerSpriteSet(ForlornFossil.SOUL_STREAK.get(), s -> new StreakParticle.Provider(s, 2));
    }

    @SubscribeEvent
    public static void overlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("speed_gauge", new SpeedGauge());
    }
}
