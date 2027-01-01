package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.boss.block.HoardBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Build-only: the Rat King's loot box: its price, that it opens once, how much comes out, and that it cannot be taken back half empty. */
final class HoardTest {
    private static final BlockPos C = new BlockPos(8, 90, 700);
    private static final int MANY = 60;

    private HoardTest() {
    }

    private static BlockPos at(int i) {
        return C.offset(i % 10 * 3, 0, i / 10 * 3);
    }

    private static List<ItemEntity> out() {
        return SelfTest.level.getEntitiesOfClass(ItemEntity.class, new AABB(C).inflate(60));
    }

    static void steps() {
        SelfTest.step("hoard: sixty of them opened, each twice", 200, () -> {
            ServerLevel l = SelfTest.level;
            HomeTest.fetch(l, C, 4);
            for (int x = -6; x < 36; x++) for (int z = -6; z < 24; z++) l.setBlock(C.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 2);
            out().forEach(ItemEntity::discard);
            BlockState shut = Bosses.RAT_HOARD.get().defaultBlockState();
            SelfTest.check("hoard: shut, it drops itself", Block.getDrops(shut, l, C, null).stream().anyMatch(s -> s.is(Bosses.RAT_HOARD.get().asItem())), "");
            SelfTest.check("hoard: begun, it drops nothing", Block.getDrops(shut.setValue(HoardBlock.LEFT, 3), l, C, null).isEmpty(), "");
            Player p = FakePlayerFactory.getMinecraft(l);
            SelfTest.check("hoard: begun, it cannot be broken", shut.setValue(HoardBlock.LEFT, 3).getDestroyProgress(p, l, C) == 0 && shut.getDestroyProgress(p, l, C) > 0, "");
            for (int i = 0; i < MANY; i++) {
                l.setBlockAndUpdate(at(i), shut);
                for (int k = 0; k < 2; k++) l.getBlockState(at(i)).use(l, p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at(i)), Direction.UP, at(i), false));
            }
        }, () -> {
            if (SelfTest.waited < 90) return false;
            Map<String, Integer> all = new TreeMap<>();
            for (ItemEntity e : out()) all.merge(ForgeRegistries.ITEMS.getKey(e.getItem().getItem()).getPath(), e.getItem().getCount(), Integer::sum);
            int gone = 0;
            for (int i = 0; i < MANY; i++) if (SelfTest.level.getBlockState(at(i)).isAir()) gone++;
            SelfTest.check("hoard: all are gone and something came out", gone == MANY && all.size() >= 10 && !all.containsKey("rat_hoard"), gone + " gone; out of " + MANY + ": " + all);
            int sold = 0;
            for (var o : IGoByJake.quicreate.boss.rat.HoardPrice.offers()) if (o.getResult().is(Bosses.RAT_HOARD.get().asItem())) sold = o.getBaseCostA().getCount();
            SelfTest.check("hoard: a stack of cheese", sold == 64, sold + "");
            out().forEach(ItemEntity::discard);
            return true;
        });
        for (String[] k : new String[][]{{"stone", "stone"}, {"dirt", "cobblestone"}, {"cobblestone", "cobblestone"}, {"iron_block", "crimsite"}}) SelfTest.step("extruder over " + k[0], 60, () -> {
            ServerLevel l = SelfTest.level;
            BlockPos p = C.offset(-4, 4, -4);
            var facing = net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
            l.setBlock(p, ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation("create_mechanical_extruder:mechanical_extruder")).defaultBlockState().setValue(facing, Direction.NORTH), 2);
            l.setBlock(p.below(), ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation(k[0])).defaultBlockState(), 2);
            l.setBlock(p.east(), Blocks.LAVA.defaultBlockState(), 2);
            l.setBlock(p.west(), Blocks.WATER.defaultBlockState(), 2);
        }, () -> {
            BlockPos p = C.offset(-4, 4, -4);
            if (!(SelfTest.level.getBlockEntity(p) instanceof com.oierbravo.createmechanicalextruder.components.extruder.ExtruderBlockEntity e) || SelfTest.waited < 5) return false;
            String made = e.getRecipe().map(r -> ForgeRegistries.ITEMS.getKey(r.getResult().getStack().getItem()).getPath()).orElse("nothing");
            SelfTest.check("extruder over " + k[0] + " makes " + k[1], made.equals(k[1]), made);
            for (BlockPos q : List.of(p.east(), p.west(), p, p.below())) SelfTest.level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            return true;
        });
        SelfTest.step("robots: what they drop", 5, () -> {
            ServerLevel l = SelfTest.level;
            for (String who : List.of("the_watcher", "the_prowler")) {
                var mob = ForgeRegistries.ENTITY_TYPES.getValue(new net.minecraft.resources.ResourceLocation("cataclysm", who)).create(l);
                var with = new net.minecraft.world.level.storage.loot.LootParams.Builder(l).withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, mob)
                        .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.ZERO).withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.DAMAGE_SOURCE, l.damageSources().generic())
                        .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.ENTITY);
                Map<String, Integer> all = new TreeMap<>();
                for (int i = 0; i < 1000; i++) for (var s : l.getServer().getLootData().getLootTable(((net.minecraft.world.entity.LivingEntity) mob).getType().getDefaultLootTable()).getRandomItems(with)) all.merge(ForgeRegistries.ITEMS.getKey(s.getItem()).toString(), s.getCount(), Integer::sum);
                SelfTest.check("robots: " + who + " drops steel and now and then a witherite nugget", all.keySet().equals(java.util.Set.of("ad_astra:steel_ingot", "quicreate:witherite_nugget")), "of a thousand: " + all);
            }
        }, () -> true);
    }
}
