package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.block.BoneGateBlock;
import IGoByJake.forlornfossil.block.CairnBlock;
import IGoByJake.forlornfossil.block.CogLampBlock;
import IGoByJake.forlornfossil.block.WindingAltarBlock;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.cairnfang.Cairnfang;
import IGoByJake.forlornfossil.cairnfang.Cairnling;
import IGoByJake.forlornfossil.cairnfang.StoneFangItem;
import IGoByJake.forlornfossil.cairnfang.StoneTooth;
import IGoByJake.forlornfossil.cairnfang.ThrownFang;
import IGoByJake.forlornfossil.cratersting.Cratersting;
import IGoByJake.forlornfossil.cratersting.StarMite;
import IGoByJake.forlornfossil.cratersting.StarSeed;
import IGoByJake.forlornfossil.cratersting.StarSpike;
import IGoByJake.forlornfossil.entity.ClatterGear;
import IGoByJake.forlornfossil.entity.ClatterGearItem;
import IGoByJake.forlornfossil.entity.Shardling;
import IGoByJake.forlornfossil.fossil.FossilBoss;
import IGoByJake.forlornfossil.net.Net;
import IGoByJake.forlornfossil.smeltcoil.SlagGlob;
import IGoByJake.forlornfossil.smeltcoil.Smeltcoil;
import IGoByJake.forlornfossil.top.GearTopEntity;
import IGoByJake.forlornfossil.top.GearTopItem;
import IGoByJake.forlornfossil.world.ArenaCommand;
import IGoByJake.forlornfossil.world.ArenaPiece;
import IGoByJake.forlornfossil.world.GearworksStructure;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Supplier;

@Mod(ForlornFossil.MODID)
public final class ForlornFossil {
    public static final String MODID = "forlornfossil";

    /** What a Gear Top (and the Bone Wheel) can ride along. Other mods' blocks can be added with a data pack. */
    public static final TagKey<Block> GEAR_RAILS = TagKey.create(Registries.BLOCK, id("gear_rails"));
    /** What the Smeltcoil can drill through. */
    public static final TagKey<Block> SMELTCOIL_BREAKS = TagKey.create(Registries.BLOCK, id("smeltcoil_breaks"));
    /** What falls apart when Cairnfang runs into a cairn. */
    public static final TagKey<Block> CAIRNFANG_BREAKS = TagKey.create(Registries.BLOCK, id("cairnfang_breaks"));
    /** What the fossil calls up out of the dust. One is picked at random each time. */
    public static final TagKey<EntityType<?>> MINIONS = TagKey.create(Registries.ENTITY_TYPE, id("fossil_minions"));

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, MODID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    private static final DeferredRegister<StructureType<?>> STRUCTURES = DeferredRegister.create(Registries.STRUCTURE_TYPE, MODID);
    private static final DeferredRegister<StructurePieceType> PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, MODID);

    public static final RegistryObject<Block> HOLLOWSTONE = block("hollowstone", () -> new Block(stone()));
    public static final RegistryObject<Block> HOLLOWSTONE_BRICKS = block("hollowstone_bricks", () -> new Block(stone()));
    public static final RegistryObject<Block> CRACKED_HOLLOWSTONE_BRICKS = block("cracked_hollowstone_bricks", () -> new Block(stone()));
    public static final RegistryObject<Block> CHISELED_HOLLOWSTONE = block("chiseled_hollowstone", () -> new Block(stone()));
    /** Drags at the feet of anyone walking; a Gear Top skims over it. */
    public static final RegistryObject<Block> BONE_DUST = block("bone_dust", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.SAND).strength(0.6F).sound(SoundType.SAND).speedFactor(0.6F).isValidSpawn((s, l, p, t) -> false)));
    public static final RegistryObject<Block> GEAR_RAIL = block("gear_rail", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.GOLD).strength(3.0F, 9.0F).sound(SoundType.COPPER).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistryObject<Block> COG_LAMP = block("cog_lamp", () -> new CogLampBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.GOLD).strength(2.0F, 6.0F).sound(SoundType.COPPER).lightLevel(s -> s.getValue(CogLampBlock.LIT) ? 15 : 6).isValidSpawn((s, l, p, t) -> false)));
    public static final RegistryObject<Block> BONE_GATE = block("bone_gate", () -> new BoneGateBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.SAND).strength(8.0F, 1200.0F).sound(SoundType.BONE_BLOCK).requiresCorrectToolForDrops().noOcclusion()));
    public static final RegistryObject<Block> WINDING_ALTAR = block("winding_altar", () -> new WindingAltarBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.TERRACOTTA_BROWN).strength(8.0F, 1200.0F).sound(SoundType.DEEPSLATE_BRICKS).requiresCorrectToolForDrops()));

    /** What the Smeltcoil spits over its old holes. Hard enough to stop its own drill. */
    public static final RegistryObject<Block> COOLED_SLAG = block("cooled_slag", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_BLACK).strength(3.0F, 12.0F).sound(SoundType.NETHER_BRICKS).lightLevel(s -> 4).requiresCorrectToolForDrops().isValidSpawn((s, l, p, t) -> false)));

    /** The Cratersting's crater: soft grey dust, the rock under it, and the crystal it is grown through with. */
    public static final RegistryObject<Block> REGOLITH = block("regolith", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.6F).sound(SoundType.SAND).isValidSpawn((s, l, p, t) -> false)));
    public static final RegistryObject<Block> CRATER_ROCK = block("crater_rock", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE).strength(2.0F, 6.0F).sound(SoundType.DEEPSLATE).requiresCorrectToolForDrops().isValidSpawn((s, l, p, t) -> false)));
    public static final RegistryObject<Block> STAR_CRYSTAL = block("star_crystal", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_PURPLE).strength(1.5F, 3.0F).sound(SoundType.AMETHYST).lightLevel(s -> 11).requiresCorrectToolForDrops().isValidSpawn((s, l, p, t) -> false)));

    /** Stacked stones over a dead wolf of Cairnfang's; lit while its ember is in there. */
    public static final RegistryObject<Block> CAIRN = block("cairn", () -> new CairnBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).lightLevel(s -> s.getValue(CairnBlock.EMBER) ? 9 : 0).noOcclusion().isValidSpawn((s, l, p, t) -> false)));

    /** A dart of light, drawn along the way it flies. */
    public static final RegistryObject<SimpleParticleType> STREAK = PARTICLES.register("streak", () -> new SimpleParticleType(true));
    /** The same in starlight colours. */
    public static final RegistryObject<SimpleParticleType> STAR_STREAK = PARTICLES.register("star_streak", () -> new SimpleParticleType(true));
    /** And in the colours of soul fire. */
    public static final RegistryObject<SimpleParticleType> SOUL_STREAK = PARTICLES.register("soul_streak", () -> new SimpleParticleType(true));

    public static final RegistryObject<EntityType<Cairnfang>> CAIRNFANG = ENTITIES.register("cairnfang", () ->
            EntityType.Builder.of(Cairnfang::new, MobCategory.MONSTER).sized(2.4F, 2.8F)
                    .clientTrackingRange(10).updateInterval(1).fireImmune().build("cairnfang"));
    public static final RegistryObject<EntityType<Cairnling>> CAIRNLING = ENTITIES.register("cairnling", () ->
            EntityType.Builder.of(Cairnling::new, MobCategory.MONSTER).sized(0.7F, 0.95F).clientTrackingRange(8).build("cairnling"));
    public static final RegistryObject<EntityType<StoneTooth>> STONE_TOOTH = ENTITIES.register("stone_tooth", () ->
            EntityType.Builder.<StoneTooth>of(StoneTooth::new, MobCategory.MISC).sized(0.9F, 1.8F)
                    .clientTrackingRange(6).updateInterval(20).noSave().fireImmune().build("stone_tooth"));
    public static final RegistryObject<EntityType<ThrownFang>> THROWN_FANG = ENTITIES.register("thrown_fang", () ->
            EntityType.Builder.<ThrownFang>of(ThrownFang::new, MobCategory.MISC).sized(0.7F, 1.6F)
                    .clientTrackingRange(8).updateInterval(1).noSave().fireImmune().build("thrown_fang"));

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
    public static final RegistryObject<EntityType<GearTopEntity>> GEAR_TOP = ENTITIES.register("gear_top", () ->
            EntityType.Builder.<GearTopEntity>of(GearTopEntity::new, MobCategory.MISC).sized(1.1F, 0.45F)
                    .clientTrackingRange(10).updateInterval(1).setShouldReceiveVelocityUpdates(false).build("gear_top"));
    public static final RegistryObject<EntityType<FossilBoss>> FORLORN_FOSSIL = ENTITIES.register("forlorn_fossil", () ->
            EntityType.Builder.of(FossilBoss::new, MobCategory.MONSTER).sized(3.2F, 4.2F)
                    .clientTrackingRange(10).updateInterval(1).fireImmune().build("forlorn_fossil"));
    public static final RegistryObject<EntityType<Shardling>> SHARDLING = ENTITIES.register("shardling", () ->
            EntityType.Builder.of(Shardling::new, MobCategory.MONSTER).sized(0.7F, 1.0F).clientTrackingRange(8).build("shardling"));
    public static final RegistryObject<EntityType<ClatterGear>> CLATTER_GEAR_ENTITY = ENTITIES.register("clatter_gear", () ->
            EntityType.Builder.<ClatterGear>of(ClatterGear::new, MobCategory.MISC).sized(0.3F, 0.3F)
                    .clientTrackingRange(6).updateInterval(5).build("clatter_gear"));

    public static final RegistryObject<Item> GEAR_TOP_ITEM = ITEMS.register("gear_top", () -> new GearTopItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> WINDING_KEY = ITEMS.register("winding_key", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> CLATTER_GEAR = ITEMS.register("clatter_gear", () -> new ClatterGearItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> HOLLOW_HEART = ITEMS.register("hollow_heart", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE).fireResistant()) {
        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable("item.forlornfossil.hollow_heart.tip").withStyle(ChatFormatting.GRAY));
        }
    });
    public static final RegistryObject<Item> MASK_FRAGMENT = ITEMS.register("mask_fragment", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> WELD_LENS = ITEMS.register("weld_lens", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE).fireResistant()));
    public static final RegistryObject<Item> LODESTAR_STING = ITEMS.register("lodestar_sting", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE).fireResistant()));
    public static final RegistryObject<Item> STONE_FANG = ITEMS.register("stone_fang", () -> new StoneFangItem(new Item.Properties().rarity(Rarity.RARE).fireResistant()));
    public static final RegistryObject<Item> CAIRNFANG_EGG = ITEMS.register("cairnfang_spawn_egg", () -> new ForgeSpawnEggItem(CAIRNFANG, 0x262329, 0x41CEC3, new Item.Properties()));
    public static final RegistryObject<Item> CAIRNLING_EGG = ITEMS.register("cairnling_spawn_egg", () -> new ForgeSpawnEggItem(CAIRNLING, 0x1F1D26, 0x9D918C, new Item.Properties()));
    public static final RegistryObject<Item> CRATERSTING_EGG = ITEMS.register("cratersting_spawn_egg", () -> new ForgeSpawnEggItem(CRATERSTING, 0x5B5A69, 0xA18FFF, new Item.Properties()));
    public static final RegistryObject<Item> STAR_MITE_EGG = ITEMS.register("star_mite_spawn_egg", () -> new ForgeSpawnEggItem(STAR_MITE, 0x8B8A95, 0xD94C97, new Item.Properties()));
    public static final RegistryObject<Item> SMELTCOIL_EGG = ITEMS.register("smeltcoil_spawn_egg", () -> new ForgeSpawnEggItem(SMELTCOIL, 0x353035, 0xD0261C, new Item.Properties()));
    public static final RegistryObject<Item> FOSSIL_EGG = ITEMS.register("forlorn_fossil_spawn_egg", () -> new ForgeSpawnEggItem(FORLORN_FOSSIL, 0xCDBB97, 0xF79A35, new Item.Properties()));
    public static final RegistryObject<Item> SHARDLING_EGG = ITEMS.register("shardling_spawn_egg", () -> new ForgeSpawnEggItem(SHARDLING, 0xB9A689, 0x7746B5, new Item.Properties()));

    public static final RegistryObject<StructureType<GearworksStructure>> GEARWORKS = STRUCTURES.register("gearworks", () -> () -> GearworksStructure.CODEC);
    public static final RegistryObject<StructurePieceType> ARENA_PIECE = PIECES.register("arena", () -> (StructurePieceType.ContextlessType) ArenaPiece::new);

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.forlornfossil")).icon(() -> new ItemStack(GEAR_TOP_ITEM.get()))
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
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> ArenaCommand.register(e.getDispatcher()));
        Net.register();
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(FORLORN_FOSSIL.get(), PhasedBoss.attributes().build());
        event.put(SMELTCOIL.get(), Smeltcoil.attributes().build());
        event.put(CAIRNFANG.get(), Cairnfang.attributes().build());
        event.put(CAIRNLING.get(), Cairnling.attributes().build());
        event.put(CRATERSTING.get(), Cratersting.attributes().build());
        event.put(STAR_MITE.get(), StarMite.attributes().build());
        event.put(SHARDLING.get(), Shardling.attributes().build());
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }

    private static BlockBehaviour.Properties stone() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).strength(2.5F, 9.0F).sound(SoundType.DEEPSLATE).requiresCorrectToolForDrops().isValidSpawn((s, l, p, t) -> false);
    }

    private static RegistryObject<Block> block(String name, Supplier<Block> make) {
        RegistryObject<Block> block = BLOCKS.register(name, make);
        ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }
}
