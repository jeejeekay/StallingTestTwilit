package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.block.BoneGateBlock;
import IGoByJake.forlornfossil.block.DuskBellBlock;
import IGoByJake.forlornfossil.block.HoardBlock;
import IGoByJake.forlornfossil.block.MothLampBlock;
import IGoByJake.forlornfossil.item.Trophies;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.cratersting.Cratersting;
import IGoByJake.forlornfossil.cratersting.StarMite;
import IGoByJake.forlornfossil.cratersting.StarSeed;
import IGoByJake.forlornfossil.cratersting.StarSpike;
import IGoByJake.forlornfossil.entity.Critter;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.entity.GroundSpike;
import IGoByJake.forlornfossil.entity.Hue;
import IGoByJake.forlornfossil.entity.Mote;
import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.entity.Ray;
import IGoByJake.forlornfossil.entity.Shot;
import IGoByJake.forlornfossil.fossil.FacePiece;
import IGoByJake.forlornfossil.fossil.FossilBoss;
import IGoByJake.forlornfossil.fossil.HerdHornItem;
import IGoByJake.forlornfossil.moon.Selenmoth;
import IGoByJake.forlornfossil.mars.DireMole;
import IGoByJake.forlornfossil.venus.Radamander;
import IGoByJake.forlornfossil.mercury.Ram;
import IGoByJake.forlornfossil.earth.Driftback;
import IGoByJake.forlornfossil.earth.Wreckhermit;
import IGoByJake.forlornfossil.rat.EchoToothItem;
import IGoByJake.forlornfossil.rat.RatKing;
import IGoByJake.forlornfossil.rat.RatTrades;
import IGoByJake.forlornfossil.rat.SculkRat;
import IGoByJake.forlornfossil.smeltcoil.SlagGlob;
import IGoByJake.forlornfossil.smeltcoil.Smeltcoil;
import IGoByJake.forlornfossil.world.ArenaCommand;
import IGoByJake.forlornfossil.world.ArenaPiece;
import IGoByJake.forlornfossil.world.ArenaStructure;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

@Mod(ForlornFossil.MODID)
public final class ForlornFossil {
    public static final String MODID = "forlornfossil";

    /** What the Smeltcoil can drill through. */
    public static final TagKey<Block> SMELTCOIL_BREAKS = TagKey.create(Registries.BLOCK, id("smeltcoil_breaks"));
    /** What the Forlorn Fossil goes through face first. */
    public static final TagKey<Block> FOSSIL_BREAKS = TagKey.create(Registries.BLOCK, id("fossil_breaks"));
    /** What falls apart when the Rat King runs into a hoard. */
    public static final TagKey<Block> RAT_KING_BREAKS = TagKey.create(Registries.BLOCK, id("rat_king_breaks"));
    /** What he will drop everything for. */
    public static final TagKey<Block> RAT_KING_CHEESE = TagKey.create(Registries.BLOCK, id("rat_king_cheese"));

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, MODID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    private static final DeferredRegister<StructureType<?>> STRUCTURES = DeferredRegister.create(Registries.STRUCTURE_TYPE, MODID);
    private static final DeferredRegister<StructurePieceType> PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, MODID);

    public static final RegistryObject<Block> BONE_GATE = block("bone_gate", () -> new BoneGateBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.SAND).strength(8.0F, 1200.0F).sound(SoundType.BONE_BLOCK).requiresCorrectToolForDrops().noOcclusion()));
    /** Sea that does not run; only ever there while the Driftback is under. */
    public static final RegistryObject<Block> SWELL = BLOCKS.register("swell", () -> new IGoByJake.forlornfossil.block.SwellBlock(BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.WATER).replaceable().noCollission().strength(100).noLootTable().noOcclusion()));
    /** What the Selenmoth cannot leave alone, and what the dire mole cannot bear. */
    public static final RegistryObject<Block> MOTH_LAMP = block("moth_lamp", () -> new MothLampBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.QUARTZ).strength(2.0F, 6.0F).sound(SoundType.LANTERN).lightLevel(s -> s.getValue(MothLampBlock.LIT) ? 15 : 0).noOcclusion().isValidSpawn((s, l, p, t) -> false)));
    public static final RegistryObject<Block> DUSK_BELL = block("dusk_bell", () -> new DuskBellBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.TERRACOTTA_BROWN).strength(3.0F, 12.0F).sound(SoundType.AMETHYST).requiresCorrectToolForDrops().noOcclusion().isValidSpawn((s, l, p, t) -> false)));

    /** A rat's heap of treasures; it sounds, and shines a little, while the echo of a dead one is in it. */
    public static final RegistryObject<Block> RAT_HOARD = block("rat_hoard", () -> new HoardBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_BLACK).strength(1.5F, 6.0F).sound(SoundType.SCULK_CATALYST).lightLevel(s -> s.getValue(HoardBlock.ECHO) ? 9 : 0).noOcclusion().isValidSpawn((s, l, p, t) -> false)));

    /** A dart of light, drawn along the way it flies. */
    public static final RegistryObject<SimpleParticleType> STREAK = PARTICLES.register("streak", () -> new SimpleParticleType(true));
    /** The same in starlight colours. */
    public static final RegistryObject<SimpleParticleType> STAR_STREAK = PARTICLES.register("star_streak", () -> new SimpleParticleType(true));
    /** And in the colours of sculk. */
    public static final RegistryObject<SimpleParticleType> SOUL_STREAK = PARTICLES.register("soul_streak", () -> new SimpleParticleType(true));

    /** And in any colour at all. */
    public static final RegistryObject<Hue.Type> HUE_STREAK = PARTICLES.register("hue_streak", Hue.Type::new);

    /** Squares of light, for everything that is not solid. */
    public static final RegistryObject<Mote.Type> MOTE = PARTICLES.register("mote", Mote.Type::new);
    public static final RegistryObject<IGoByJake.forlornfossil.entity.Dizzy.Type> DIZZY = PARTICLES.register("dizzy", IGoByJake.forlornfossil.entity.Dizzy.Type::new);

    // what any of them may throw, set alight, plant or bring along
    public static final RegistryObject<EntityType<Shot>> SHOT = thing("shot", Shot::new, 0.6F, 0.6F, 1);
    public static final RegistryObject<EntityType<Field>> FIELD = thing("field", Field::new, 0.5F, 0.5F, 1);
    public static final RegistryObject<EntityType<Ray>> RAY = thing("ray", Ray::new, 0.5F, 0.5F, 1);
    public static final RegistryObject<EntityType<Prop>> PROP = thing("prop", Prop::new, 1.5F, 1.5F, 3);
    public static final RegistryObject<EntityType<Critter>> CRITTER = mob("critter", Critter::new, 0.7F, 0.7F);

    public static final RegistryObject<EntityType<FossilBoss>> FORLORN_FOSSIL = boss("forlorn_fossil", FossilBoss::new, 2.8F, 3.4F);
    public static final RegistryObject<EntityType<FacePiece>> FACE_PIECE = thing("face_piece", FacePiece::new, 1.5F, 2.2F, 1);
    /** Spurs of sculk and ribs. */
    public static final RegistryObject<EntityType<GroundSpike>> GROUND_SPIKE = thing("ground_spike", GroundSpike::new, 0.9F, 1.8F, 20);
    public static final RegistryObject<EntityType<RatKing>> RAT_KING = boss("rat_king", RatKing::new, 2.4F, 2.6F);
    public static final RegistryObject<EntityType<SculkRat>> SCULK_RAT = mob("sculk_rat", SculkRat::new, 0.7F, 0.9F);

    public static final RegistryObject<EntityType<Selenmoth>> SELENMOTH = boss("selenmoth", Selenmoth::new, 2.0F, 1.8F);
    public static final RegistryObject<EntityType<DireMole>> DIRE_MOLE = boss("dire_mole", DireMole::new, 2.8F, 3.4F);
    public static final RegistryObject<EntityType<Radamander>> RADAMANDER = boss("radamander", Radamander::new, 2.2F, 1.4F);
    /** The same thing, half the size, loose in the caves of Venus. */
    public static final RegistryObject<EntityType<Radamander>> YOUNG_RADAMANDER = ENTITIES.register("young_radamander", () -> EntityType.Builder.<Radamander>of(Radamander::new, MobCategory.MONSTER).sized(1.6F, 1.0F).clientTrackingRange(8).updateInterval(1).fireImmune().build("young_radamander"));
    public static final RegistryObject<EntityType<Ram>> FERROX_AZUR = boss("ferrox_azur", Ram::new, 1.3F, 1.8F);
    public static final RegistryObject<EntityType<Driftback>> DRIFTBACK = boss("driftback", Driftback::new, 1.0F, 1.0F);
    public static final RegistryObject<EntityType<Wreckhermit>> WRECKHERMIT = boss("wreckhermit", Wreckhermit::new, 2.8F, 2.6F);

    public static final RegistryObject<EntityType<Cratersting>> CRATERSTING = ENTITIES.register("cratersting", () ->
            EntityType.Builder.of(Cratersting::new, MobCategory.MONSTER).sized(3.0F, 2.8F)
                    .clientTrackingRange(10).updateInterval(1).fireImmune().build("cratersting"));
    public static final RegistryObject<EntityType<StarSpike>> STAR_SPIKE = ENTITIES.register("star_spike", () ->
            EntityType.Builder.<StarSpike>of(StarSpike::new, MobCategory.MISC).sized(0.9F, 1.5F)
                    .clientTrackingRange(6).updateInterval(20).noSave().fireImmune().build("star_spike"));
    public static final RegistryObject<EntityType<StarSeed>> STAR_SEED = ENTITIES.register("star_seed", () ->
            EntityType.Builder.<StarSeed>of(StarSeed::new, MobCategory.MISC).sized(1.0F, 1.5F)
                    .clientTrackingRange(8).updateInterval(1).noSave().fireImmune().build("star_seed"));
    public static final RegistryObject<EntityType<StarMite>> STAR_MITE = ENTITIES.register("star_mite", () ->
            EntityType.Builder.of(StarMite::new, MobCategory.MONSTER).sized(0.8F, 0.55F).clientTrackingRange(8).build("star_mite"));

    public static final RegistryObject<EntityType<Smeltcoil>> SMELTCOIL = ENTITIES.register("smeltcoil", () ->
            EntityType.Builder.of(Smeltcoil::new, MobCategory.MONSTER).sized(1.9F, 2.0F)
                    .clientTrackingRange(12).updateInterval(1).fireImmune().build("smeltcoil"));
    public static final RegistryObject<EntityType<SlagGlob>> SLAG_GLOB = ENTITIES.register("slag_glob", () ->
            EntityType.Builder.<SlagGlob>of(SlagGlob::new, MobCategory.MISC).sized(0.6F, 0.6F)
                    .clientTrackingRange(8).updateInterval(2).fireImmune().build("slag_glob"));
    public static final RegistryObject<Item> MASK_FRAGMENT = ITEMS.register("mask_fragment", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> WELD_LENS = ITEMS.register("weld_lens", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE).fireResistant()));
    public static final RegistryObject<Item> LODESTAR_STING = ITEMS.register("lodestar_sting", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE).fireResistant()));
    public static final RegistryObject<Item> HERD_HORN = ITEMS.register("herd_horn", () -> new HerdHornItem(new Item.Properties().durability(160).rarity(Rarity.RARE).fireResistant()));
    /** What the later ones leave behind: each does a little of what its owner did. */
    public static final java.util.Map<String, RegistryObject<Item>> TROPHIES = new java.util.LinkedHashMap<>();

    static {
        Trophies.all().forEach((name, make) -> TROPHIES.put(name, ITEMS.register(name, make)));
    }

    public static final RegistryObject<Item> ECHO_TOOTH = ITEMS.register("echo_tooth", () -> new EchoToothItem(new Item.Properties().rarity(Rarity.RARE).fireResistant()));
    public static final RegistryObject<Item> RAT_KING_EGG = ITEMS.register("rat_king_spawn_egg", () -> new ForgeSpawnEggItem(RAT_KING, 0x2B2730, 0x29DFEB, new Item.Properties()));
    public static final RegistryObject<Item> SCULK_RAT_EGG = ITEMS.register("sculk_rat_spawn_egg", () -> new ForgeSpawnEggItem(SCULK_RAT, 0x3A3540, 0xB07C74, new Item.Properties()));
    public static final RegistryObject<Item> SELENMOTH_EGG = egg("selenmoth", SELENMOTH, 0xC8CAE0, 0x6078C8);
    public static final RegistryObject<Item> DIRE_MOLE_EGG = egg("dire_mole", DIRE_MOLE, 0x26212C, 0xEE7C84);
    public static final RegistryObject<Item> RADAMANDER_EGG = egg("radamander", RADAMANDER, 0x17241D, 0x9CFF3A);
    public static final RegistryObject<Item> YOUNG_RADAMANDER_EGG = egg("young_radamander", YOUNG_RADAMANDER, 0x21332A, 0xC2FF78);
    public static final RegistryObject<Item> FERROX_AZUR_EGG = egg("ferrox_azur", FERROX_AZUR, 0x6E2026, 0x1C387A);
    public static final RegistryObject<Item> DRIFTBACK_EGG = egg("driftback", DRIFTBACK, 0x2D5342, 0xB2B99C);
    public static final RegistryObject<Item> WRECKHERMIT_EGG = egg("wreckhermit", WRECKHERMIT, 0x473226, 0xD06F3E);
    public static final RegistryObject<Item> CRATERSTING_EGG = ITEMS.register("cratersting_spawn_egg", () -> new ForgeSpawnEggItem(CRATERSTING, 0x5B5A69, 0xA18FFF, new Item.Properties()));
    public static final RegistryObject<Item> STAR_MITE_EGG = ITEMS.register("star_mite_spawn_egg", () -> new ForgeSpawnEggItem(STAR_MITE, 0x8B8A95, 0xD94C97, new Item.Properties()));
    public static final RegistryObject<Item> SMELTCOIL_EGG = ITEMS.register("smeltcoil_spawn_egg", () -> new ForgeSpawnEggItem(SMELTCOIL, 0x353035, 0xD0261C, new Item.Properties()));
    public static final RegistryObject<Item> FOSSIL_EGG = ITEMS.register("forlorn_fossil_spawn_egg", () -> new ForgeSpawnEggItem(FORLORN_FOSSIL, 0xCDBB97, 0xF79A35, new Item.Properties()));

    public static final RegistryObject<StructureType<ArenaStructure>> ARENA = STRUCTURES.register("arena", () -> () -> ArenaStructure.CODEC);
    public static final RegistryObject<StructurePieceType> ARENA_PIECE = PIECES.register("arena", () -> (StructurePieceType.ContextlessType) ArenaPiece::new);

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.forlornfossil")).icon(() -> new ItemStack(HERD_HORN.get()))
            .displayItems((params, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get()))).build());

    public ForlornFossil() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        PARTICLES.register(bus);
        TABS.register(bus);
        STRUCTURES.register(bus);
        PIECES.register(bus);
        bus.addListener(ForlornFossil::attributes);
        bus.addListener((net.minecraftforge.event.entity.SpawnPlacementRegisterEvent e) -> e.register(YOUNG_RADAMANDER.get(), net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND, net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, why, at, random) -> net.minecraft.world.entity.monster.Monster.checkMonsterSpawnRules(type, level, why, at, random) && !level.canSeeSky(at), net.minecraftforge.event.entity.SpawnPlacementRegisterEvent.Operation.REPLACE));
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> ArenaCommand.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener((AddReloadListenerEvent e) -> e.addListener(new RatTrades()));
        MinecraftForge.EVENT_BUS.addListener(ForlornFossil::placed);
        MinecraftForge.EVENT_BUS.addListener(DireMole::trodden);
        MinecraftForge.EVENT_BUS.addListener(IGoByJake.forlornfossil.moon.Selenmoth::falls);
        MinecraftForge.EVENT_BUS.addListener(IGoByJake.forlornfossil.earth.Drifting::tick);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(FORLORN_FOSSIL.get(), FossilBoss.attributes().build());
        event.put(RAT_KING.get(), RatKing.attributes().build());
        event.put(SELENMOTH.get(), Selenmoth.attributes().build());
        event.put(DIRE_MOLE.get(), DireMole.attributes().build());
        event.put(RADAMANDER.get(), Radamander.attributes().build());
        event.put(YOUNG_RADAMANDER.get(), Radamander.looseAttributes().build());
        event.put(FERROX_AZUR.get(), Ram.attributes().build());
        event.put(DRIFTBACK.get(), Driftback.attributes().build());
        event.put(WRECKHERMIT.get(), Wreckhermit.attributes().build());
        event.put(CRITTER.get(), Critter.attributes().build());
        event.put(SCULK_RAT.get(), SculkRat.attributes().build());
        event.put(SMELTCOIL.get(), Smeltcoil.attributes().build());
        event.put(CRATERSTING.get(), Cratersting.attributes().build());
        event.put(STAR_MITE.get(), StarMite.attributes().build());
    }

    /** Cheese, anywhere near him, and it is all over. */
    private static void placed(BlockEvent.EntityPlaceEvent event) {
        if (!event.getPlacedBlock().is(RAT_KING_CHEESE) || event.getLevel().isClientSide()) return;
        event.getLevel().getEntitiesOfClass(RatKing.class, new AABB(event.getPos()).inflate(40)).forEach(k -> k.offer(event.getPos()));
    }

    /** Gives a player one of this mod's advancements. */
    public static void award(ServerPlayer player, String name) {
        Advancement a = player.server.getAdvancements().getAdvancement(id(name));
        if (a != null) player.getAdvancements().award(a, "done");
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }

    /** Big, seen from far off, and its place sent every tick. */
    private static <T extends PhasedBoss> RegistryObject<EntityType<T>> boss(String name, EntityType.EntityFactory<T> make, float width, float height) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(make, MobCategory.MONSTER).sized(width, height).clientTrackingRange(12).updateInterval(1).fireImmune().build(name));
    }

    private static <T extends Entity> RegistryObject<EntityType<T>> mob(String name, EntityType.EntityFactory<T> make, float width, float height) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(make, MobCategory.MONSTER).sized(width, height).clientTrackingRange(8).build(name));
    }

    /** Something a boss throws, raises or leaves lying about. It is gone when the world is saved. */
    private static <T extends Entity> RegistryObject<EntityType<T>> thing(String name, EntityType.EntityFactory<T> make, float width, float height, int every) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(make, MobCategory.MISC).sized(width, height).clientTrackingRange(8).updateInterval(every).noSave().fireImmune().build(name));
    }

    private static RegistryObject<Item> egg(String name, Supplier<? extends EntityType<? extends net.minecraft.world.entity.Mob>> of, int dark, int light) {
        return ITEMS.register(name + "_spawn_egg", () -> new ForgeSpawnEggItem(of, dark, light, new Item.Properties()));
    }

    private static RegistryObject<Block> block(String name, Supplier<Block> make) {
        RegistryObject<Block> block = BLOCKS.register(name, make);
        ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }
}
