package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.block.BoneGateBlock;
import IGoByJake.forlornfossil.block.HoardBlock;
import IGoByJake.forlornfossil.item.Trophies;
import IGoByJake.forlornfossil.boss.PhasedBoss;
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
import IGoByJake.forlornfossil.mars.DireMole;
import IGoByJake.forlornfossil.venus.Toxolotl;
import IGoByJake.forlornfossil.mercury.Ram;
import IGoByJake.forlornfossil.moon.CrescentRay;
import IGoByJake.forlornfossil.moon.Moonshear;
import IGoByJake.forlornfossil.earth.Driftback;
import IGoByJake.forlornfossil.earth.Wreckhermit;
import IGoByJake.forlornfossil.rat.EchoToothItem;
import IGoByJake.forlornfossil.rat.RatKing;
import IGoByJake.forlornfossil.rat.RatTrades;
import IGoByJake.forlornfossil.rat.SculkRat;
import IGoByJake.forlornfossil.dredge.SlagGlob;
import IGoByJake.forlornfossil.dredge.Dredge;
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

    /** What the Dredge can drill through. */
    public static final TagKey<Block> DREDGE_BREAKS = TagKey.create(Registries.BLOCK, id("dredge_breaks"));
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

    /** A rat's heap of treasures; it sounds, and shines a little, while the echo of a dead one is in it. */
    public static final RegistryObject<Block> RAT_HOARD = block("rat_hoard", () -> new HoardBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_BLACK).strength(1.5F, 6.0F).sound(SoundType.SCULK_CATALYST).lightLevel(s -> s.getValue(HoardBlock.ECHO) ? 9 : 0).noOcclusion().isValidSpawn((s, l, p, t) -> false)));

    /** A dart of light, drawn along the way it flies. */
    public static final RegistryObject<SimpleParticleType> STREAK = PARTICLES.register("boss_streak", () -> new SimpleParticleType(true));
    /** The same in starlight colours. */
    /** And in the colours of sculk. */
    public static final RegistryObject<SimpleParticleType> SOUL_STREAK = PARTICLES.register("boss_soul_streak", () -> new SimpleParticleType(true));

    /** And in any colour at all. */
    public static final RegistryObject<Hue.Type> HUE_STREAK = PARTICLES.register("boss_hue", Hue.Type::new);

    /** Squares of light, for everything that is not solid. */
    public static final RegistryObject<Mote.Type> MOTE = PARTICLES.register("boss_mote", Mote.Type::new);
    public static final RegistryObject<IGoByJake.forlornfossil.entity.Dizzy.Type> DIZZY = PARTICLES.register("boss_dizzy", IGoByJake.forlornfossil.entity.Dizzy.Type::new);

    // what any of them may throw, set alight, plant or bring along
    public static final RegistryObject<EntityType<Shot>> SHOT = thing("boss_shot", Shot::new, 0.6F, 0.6F, 1);
    public static final RegistryObject<EntityType<Field>> FIELD = thing("boss_mark", Field::new, 0.5F, 0.5F, 1);
    public static final RegistryObject<EntityType<Ray>> RAY = thing("boss_beam", Ray::new, 0.5F, 0.5F, 1);
    public static final RegistryObject<EntityType<Prop>> PROP = thing("boss_prop", Prop::new, 1.5F, 1.5F, 1);
    public static final RegistryObject<EntityType<Critter>> CRITTER = mob("boss_critter", Critter::new, 0.7F, 0.7F);

    public static final RegistryObject<EntityType<FossilBoss>> FORLORN_FOSSIL = boss("forlorn_fossil", FossilBoss::new, 2.8F, 3.4F);
    public static final RegistryObject<EntityType<FacePiece>> FACE_PIECE = thing("boss_shard", FacePiece::new, 1.5F, 2.2F, 1);
    /** Spurs of sculk and ribs. */
    public static final RegistryObject<EntityType<GroundSpike>> GROUND_SPIKE = thing("boss_spike", GroundSpike::new, 0.9F, 1.8F, 20);
    public static final RegistryObject<EntityType<RatKing>> RAT_KING = boss("rat_king", RatKing::new, 2.4F, 2.6F);
    public static final RegistryObject<EntityType<SculkRat>> SCULK_RAT = mob("sculk_rat", SculkRat::new, 0.7F, 0.9F);

    public static final RegistryObject<EntityType<DireMole>> DIRE_MOLE = boss("dire_mole", DireMole::new, 2.8F, 3.4F);
    public static final RegistryObject<EntityType<Toxolotl>> TOXOLOTL = boss("toxolotl", Toxolotl::new, 2.2F, 1.4F);
    /** The same thing, half the size, loose in the caves of Venus. */
    public static final RegistryObject<EntityType<Toxolotl>> YOUNG_TOXOLOTL = ENTITIES.register("young_toxolotl", () -> EntityType.Builder.<Toxolotl>of(Toxolotl::new, MobCategory.MONSTER).sized(1.6F, 1.0F).clientTrackingRange(8).updateInterval(1).fireImmune().build("young_toxolotl"));
    public static final RegistryObject<EntityType<Ram>> FERROX_AZUR = boss("ferrox_azur", Ram::new, 1.0F, 1.4F);
    public static final RegistryObject<EntityType<Moonshear>> MOONSHEAR = boss("moonshear", Moonshear::new, 1.8F, 2.0F);
    public static final RegistryObject<EntityType<CrescentRay>> CRESCENT_RAY = boss("crescent_ray", CrescentRay::new, 2.4F, 1.6F);
    /** A reflection of that. */
    public static final RegistryObject<EntityType<IGoByJake.forlornfossil.moon.Mirage>> MIRAGE = thing("crescent_reflection", IGoByJake.forlornfossil.moon.Mirage::new, 3.0F, 1.5F, 1);
    public static final RegistryObject<EntityType<Driftback>> DRIFTBACK = boss("driftback", Driftback::new, 1.0F, 1.0F);
    public static final RegistryObject<EntityType<Wreckhermit>> WRECKHERMIT = boss("wreckhermit", Wreckhermit::new, 2.8F, 2.6F);

    public static final RegistryObject<EntityType<Dredge>> DREDGE = ENTITIES.register("dredge", () ->
            EntityType.Builder.of(Dredge::new, MobCategory.MONSTER).sized(1.9F, 2.0F)
                    .clientTrackingRange(12).updateInterval(1).fireImmune().build("dredge"));
    public static final RegistryObject<EntityType<SlagGlob>> SLAG_GLOB = ENTITIES.register("boss_slag", () ->
            EntityType.Builder.<SlagGlob>of(SlagGlob::new, MobCategory.MISC).sized(0.6F, 0.6F)
                    .clientTrackingRange(8).updateInterval(2).fireImmune().build("boss_slag"));
    public static final RegistryObject<Item> HERD_HORN = ITEMS.register("herd_horn", () -> new HerdHornItem(new Item.Properties().durability(160).rarity(Rarity.RARE).fireResistant()));
    /** What the later ones leave behind: each does a little of what its owner did. */
    public static final java.util.Map<String, RegistryObject<Item>> TROPHIES = new java.util.LinkedHashMap<>();

    static {
        Trophies.all().forEach((name, make) -> TROPHIES.put(name, ITEMS.register(name, make)));
    }

    public static final RegistryObject<Item> ECHO_TOOTH = ITEMS.register("echo_tooth", () -> new EchoToothItem(new Item.Properties().rarity(Rarity.RARE).fireResistant()));
    public static final RegistryObject<Item> RAT_KING_EGG = ITEMS.register("rat_king_spawn_egg", () -> new ForgeSpawnEggItem(RAT_KING, 0x2B2730, 0x29DFEB, new Item.Properties()));
    public static final RegistryObject<Item> SCULK_RAT_EGG = ITEMS.register("sculk_rat_spawn_egg", () -> new ForgeSpawnEggItem(SCULK_RAT, 0x3A3540, 0xB07C74, new Item.Properties()));
    public static final RegistryObject<Item> DIRE_MOLE_EGG = egg("dire_mole", DIRE_MOLE, 0x26212C, 0xEE7C84);
    public static final RegistryObject<Item> TOXOLOTL_EGG = egg("toxolotl", TOXOLOTL, 0x17241D, 0x9CFF3A);
    public static final RegistryObject<Item> YOUNG_TOXOLOTL_EGG = egg("young_toxolotl", YOUNG_TOXOLOTL, 0x21332A, 0xC2FF78);
    public static final RegistryObject<Item> FERROX_AZUR_EGG = egg("ferrox_azur", FERROX_AZUR, 0x6E2026, 0x1C387A);
    public static final RegistryObject<Item> MOONSHEAR_EGG = egg("moonshear", MOONSHEAR, 0xD9D6EC, 0xE05CC8);
    public static final RegistryObject<Item> CRESCENT_RAY_EGG = egg("crescent_ray", CRESCENT_RAY, 0x232A4E, 0xEAF2FF);
    public static final RegistryObject<Item> DRIFTBACK_EGG = egg("driftback", DRIFTBACK, 0x3E4446, 0xD0C9B0);
    public static final RegistryObject<Item> WRECKHERMIT_EGG = egg("wreckhermit", WRECKHERMIT, 0x54202A, 0x657A96);
    public static final RegistryObject<Item> DREDGE_EGG = ITEMS.register("dredge_spawn_egg", () -> new ForgeSpawnEggItem(DREDGE, 0x353035, 0xD0261C, new Item.Properties()));
    public static final RegistryObject<Item> FOSSIL_EGG = ITEMS.register("forlorn_fossil_spawn_egg", () -> new ForgeSpawnEggItem(FORLORN_FOSSIL, 0xCDBB97, 0xF79A35, new Item.Properties()));

    public static final RegistryObject<StructureType<ArenaStructure>> ARENA = STRUCTURES.register("boss_arena", () -> () -> ArenaStructure.CODEC);
    public static final RegistryObject<StructurePieceType> ARENA_PIECE = PIECES.register("boss_arena", () -> (StructurePieceType.ContextlessType) ArenaPiece::new);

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
        bus.addListener((net.minecraftforge.event.entity.SpawnPlacementRegisterEvent e) -> e.register(YOUNG_TOXOLOTL.get(), net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND, net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, why, at, random) -> net.minecraft.world.entity.monster.Monster.checkMonsterSpawnRules(type, level, why, at, random) && !level.canSeeSky(at), net.minecraftforge.event.entity.SpawnPlacementRegisterEvent.Operation.REPLACE));
        bus.addListener((net.minecraftforge.event.entity.SpawnPlacementRegisterEvent e) -> e.register(CRESCENT_RAY.get(), net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND, net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING,
                CrescentRay::mayCome, net.minecraftforge.event.entity.SpawnPlacementRegisterEvent.Operation.REPLACE));
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> ArenaCommand.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener((AddReloadListenerEvent e) -> e.addListener(new RatTrades()));
        MinecraftForge.EVENT_BUS.addListener(ForlornFossil::placed);
        MinecraftForge.EVENT_BUS.addListener(DireMole::trodden);
        MinecraftForge.EVENT_BUS.addListener(IGoByJake.forlornfossil.earth.Drifting::tick);
        MinecraftForge.EVENT_BUS.addListener(IGoByJake.forlornfossil.entity.Enters::tick);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(FORLORN_FOSSIL.get(), FossilBoss.attributes().build());
        event.put(RAT_KING.get(), RatKing.attributes().build());
        event.put(DIRE_MOLE.get(), DireMole.attributes().build());
        event.put(TOXOLOTL.get(), Toxolotl.attributes().build());
        event.put(YOUNG_TOXOLOTL.get(), Toxolotl.looseAttributes().build());
        event.put(FERROX_AZUR.get(), Ram.attributes().build());
        event.put(MOONSHEAR.get(), Moonshear.attributes().build());
        event.put(CRESCENT_RAY.get(), CrescentRay.attributes().build());
        event.put(DRIFTBACK.get(), Driftback.attributes().build());
        event.put(WRECKHERMIT.get(), Wreckhermit.attributes().build());
        event.put(CRITTER.get(), Critter.attributes().build());
        event.put(SCULK_RAT.get(), SculkRat.attributes().build());
        event.put(DREDGE.get(), Dredge.attributes().build());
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
