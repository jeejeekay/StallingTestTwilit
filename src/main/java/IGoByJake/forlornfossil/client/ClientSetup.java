package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.boss.LairBoss;
import IGoByJake.forlornfossil.client.model.*;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = ForlornFossil.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientSetup {
    private static final Map<ModelLayerLocation, Supplier<LayerDefinition>> LAYERS = new LinkedHashMap<>();
    static final ModelLayerLocation THINGS = layer("things", ThingsGeometry::create);
    static final ModelLayerLocation FOSSIL = layer("forlorn_fossil", FossilGeometry::create), FACE_PIECE = layer("face_piece", FacePieceGeometry::create),
            HERD_BEAST = layer("herd_beast", HerdBeastGeometry::create), RIB_SPIKE = layer("rib_spike", RibSpikeGeometry::create), FROST_SPIKE = layer("frost_spike", FrostSpikeGeometry::create);
    static final ModelLayerLocation RAT_KING = layer("rat_king", RatKingGeometry::create), SCULK_RAT = layer("sculk_rat", SculkRatGeometry::create), SCULK_SPUR = layer("sculk_spur", SculkSpurGeometry::create);
    static final ModelLayerLocation SMELT_HEAD = layer("smeltcoil_head", SmeltHeadGeometry::create), SMELT_SEGMENT = layer("smeltcoil_segment", SmeltSegmentGeometry::create), SMELT_TAIL = layer("smeltcoil_tail", SmeltTailGeometry::create);
    static final ModelLayerLocation CRATERSTING = layer("cratersting", CraterstingGeometry::create), STAR_SPIKE = layer("star_spike", StarSpikeGeometry::create),
            STAR_SEED = layer("star_seed", StarSeedGeometry::create), STAR_MITE = layer("star_mite", StarMiteGeometry::create);

    /** The ones that know where their own pieces go. */
    private static final Map<Supplier<? extends EntityType<? extends LairBoss>>, Lair> LAIRS = new LinkedHashMap<>();

    private record Lair(String name, ModelLayerLocation layer, float shadow) {
    }

    private static void lair(String name, Supplier<? extends EntityType<? extends LairBoss>> type, Supplier<LayerDefinition> make, double shadow) {
        LAIRS.put(type, new Lair(name, layer(name, make), (float) shadow));
    }

    static {
        lair("selenmoth", ForlornFossil.SELENMOTH, SelenmothGeometry::create, 2.4);
        lair("perigee", ForlornFossil.PERIGEE, PerigeeGeometry::create, 2.4);
        lair("gustwright", ForlornFossil.GUSTWRIGHT, GustwrightGeometry::create, 2.0);
        lair("vesper", ForlornFossil.VESPER, VesperGeometry::create, 2.4);
        lair("sporestag", ForlornFossil.SPORESTAG, SporestagGeometry::create, 1.6);
        lair("halflife", ForlornFossil.HALFLIFE, HalflifeGeometry::create, 1.4);
        lair("meridian", ForlornFossil.MERIDIAN, MeridianGeometry::create, 1.5);
        lair("ferrox_azur", ForlornFossil.FERROX_AZUR, FerroxAzurGeometry::create, 1.5);
        lair("kilnback", ForlornFossil.KILNBACK, KilnbackGeometry::create, 2.2);
        lair("tuskfall", ForlornFossil.TUSKFALL, TuskfallGeometry::create, 2.4);
        lair("driftback", ForlornFossil.DRIFTBACK, DriftbackGeometry::create, 0.0);
        lair("wreckhermit", ForlornFossil.WRECKHERMIT, WreckhermitGeometry::create, 2.0);
        lair("hoodoo_strider", ForlornFossil.HOODOO_STRIDER, HoodooStriderGeometry::create, 2);
    }

    private ClientSetup() {
    }

    private static ModelLayerLocation layer(String name, Supplier<LayerDefinition> make) {
        ModelLayerLocation at = new ModelLayerLocation(ForlornFossil.id(name), "main");
        LAYERS.put(at, make);
        return at;
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        LAYERS.forEach(event::registerLayerDefinition);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        LAIRS.forEach((type, l) -> event.registerEntityRenderer(type.get(), c -> new LairRenderer<>(c, l.layer, l.name, l.shadow)));
        event.registerEntityRenderer(ForlornFossil.SHOT.get(), ThingRenderers::shot);
        event.registerEntityRenderer(ForlornFossil.PROP.get(), ThingRenderers::prop);
        event.registerEntityRenderer(ForlornFossil.CRITTER.get(), ThingRenderers::critter);
        event.registerEntityRenderer(ForlornFossil.FIELD.get(), ThingRenderers.Fields::new);
        event.registerEntityRenderer(ForlornFossil.RAY.get(), ThingRenderers.Rays::new);
        event.registerEntityRenderer(ForlornFossil.FORLORN_FOSSIL.get(), FossilRenderer::new);
        event.registerEntityRenderer(ForlornFossil.FACE_PIECE.get(), FacePieceRenderer::new);
        event.registerEntityRenderer(ForlornFossil.HERD_BEAST.get(), HerdBeastRenderer::new);
        event.registerEntityRenderer(ForlornFossil.GROUND_SPIKE.get(), SpikeRenderer::new);
        event.registerEntityRenderer(ForlornFossil.RAT_KING.get(), RatKingRenderer::new);
        event.registerEntityRenderer(ForlornFossil.SCULK_RAT.get(), SculkRatRenderer::new);
        event.registerEntityRenderer(ForlornFossil.SMELTCOIL.get(), SmeltcoilRenderer::new);
        event.registerEntityRenderer(ForlornFossil.SLAG_GLOB.get(), c -> new ThrownItemRenderer<>(c, 1.6F, true));
        event.registerEntityRenderer(ForlornFossil.CRATERSTING.get(), CraterstingRenderer::new);
        event.registerEntityRenderer(ForlornFossil.STAR_SPIKE.get(), StarRenderers.Spike::new);
        event.registerEntityRenderer(ForlornFossil.STAR_SEED.get(), StarRenderers.Seed::new);
        event.registerEntityRenderer(ForlornFossil.STAR_MITE.get(), StarMiteRenderer::new);
    }

    @SubscribeEvent
    public static void particles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ForlornFossil.HUE_STREAK.get(), StreakParticle.Hued::new);
        event.registerSpriteSet(ForlornFossil.STREAK.get(), s -> new StreakParticle.Provider(s, 0));
        event.registerSpriteSet(ForlornFossil.STAR_STREAK.get(), s -> new StreakParticle.Provider(s, 1));
        event.registerSpriteSet(ForlornFossil.SOUL_STREAK.get(), s -> new StreakParticle.Provider(s, 2));
    }
}
