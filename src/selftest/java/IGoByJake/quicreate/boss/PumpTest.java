package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.heat.VoidHeatPumpBlock;
import IGoByJake.quicreate.heat.VoidHeatPumpBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.ForgeRegistries;
import org.antarcticgardens.cna.content.heat.HeatBlockEntity;

/** Build-only: heat through Void Heat Pumps, from one dimension to another; none made, none lost, and an end to it when they are full. */
final class PumpTest {
    private static final BlockPos AT = new BlockPos(8, 100, 9400);
    private static ServerLevel far;
    private static float before;

    private PumpTest() {
    }

    private static Block block(String id) {
        return ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation(id));
    }

    private static HeatBlockEntity heat(Level l, BlockPos p) {
        return (HeatBlockEntity) l.getBlockEntity(p);
    }

    private static void pump(ServerLevel l, BlockPos p, net.minecraft.world.item.Item one) {
        l.setBlock(p, block("quicreate:void_heat_pump").defaultBlockState().setValue(VoidHeatPumpBlock.FACING, Direction.NORTH), 3);
        VoidHeatPumpBlockEntity b = (VoidHeatPumpBlockEntity) l.getBlockEntity(p);
        b.link().setFrequency(true, new ItemStack(one));
        b.link().setFrequency(false, new ItemStack(Items.STICK));
    }

    private static void pipe(ServerLevel l, BlockPos p, float h) {
        l.setBlock(p, block("create_new_age:heat_pipe").defaultBlockState(), 3);
        heat(l, p).setHeat(h);
    }

    private static String how() {
        StringBuilder s = new StringBuilder("store " + Math.round(heat(SelfTest.level, AT).getHeat()));
        for (int i = 1; i <= 2; i++) s.append(", pipe ").append(Math.round(heat(SelfTest.level, AT.north(i)).getHeat()));
        for (int i = 1; i <= 2; i++) s.append(", far pipe ").append(far.getBlockEntity(AT.north(i)) == null ? "none" : Math.round(heat(far, AT.north(i)).getHeat()));
        return s.toString();
    }

    static void steps() {
        SelfTest.step("pump: both ends", 100, () -> {
            far = SelfTest.level.getServer().getLevel(Level.NETHER);
            for (ServerLevel l : new ServerLevel[]{SelfTest.level, far}) for (int z = -1; z <= 1; z++) {
                l.setChunkForced(new ChunkPos(AT).x, new ChunkPos(AT).z + z, true);
                l.getChunk(new ChunkPos(AT).x, new ChunkPos(AT).z + z);
            }
        }, () -> SelfTest.waited > 40);
        SelfTest.step("pump: heat crosses over", 200, () -> {
            for (ServerLevel l : new ServerLevel[]{SelfTest.level, far}) for (int x = -3; x <= 3; x++) for (int y = -2; y <= 2; y++) for (int z = -4; z <= 4; z++) l.setBlock(AT.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);
            pump(SelfTest.level, AT, Items.DIAMOND);
            pump(far, AT, Items.DIAMOND);
            pump(far, AT.east(3), Items.EMERALD);
            pipe(SelfTest.level, AT.north(), 3000);
            pipe(SelfTest.level, AT.north(2), 3000);
            pipe(far, AT.north(), 0);
            pipe(far, AT.north(2), 0);
        }, () -> {
            if (SelfTest.waited < 199) return false;
            float sum = heat(SelfTest.level, AT).getHeat();
            for (int i = 1; i <= 2; i++) sum += heat(SelfTest.level, AT.north(i)).getHeat() + heat(far, AT.north(i)).getHeat();
            SelfTest.check("pump: heat arrives in the other dimension", heat(far, AT.north(2)).getHeat() > 800, how());
            SelfTest.check("pump: none made, none lost but what pipes lose", sum <= 6000 && sum > 5940, sum + " of 6000; " + how());
            SelfTest.check("pump: another frequency stays cold", heat(far, AT.east(3)).getHeat() == 0, "");
            return true;
        });
        SelfTest.step("pump: a pipe between two of one frequency", 200, () -> {
            pump(SelfTest.level, AT.north(3), Items.DIAMOND);      // its slots to the south, so this one only has the pipe west of it
            pump(SelfTest.level, AT.offset(1, 0, -1), Items.DIAMOND);
            pump(SelfTest.level, AT.offset(-1, 0, -1), Items.DIAMOND);
            before = heat(SelfTest.level, AT).getHeat();
            for (int i = 1; i <= 2; i++) before += heat(SelfTest.level, AT.north(i)).getHeat() + heat(far, AT.north(i)).getHeat();
        }, () -> {
            if (SelfTest.waited < 199) return false;
            float sum = heat(SelfTest.level, AT).getHeat();
            for (int i = 1; i <= 2; i++) sum += heat(SelfTest.level, AT.north(i)).getHeat() + heat(far, AT.north(i)).getHeat();
            SelfTest.check("pump: several on one pipe make no heat", sum <= before && sum > before - 60, before + " before, " + sum + " after");
            for (BlockPos p : new BlockPos[]{AT.north(3), AT.offset(1, 0, -1), AT.offset(-1, 0, -1)}) SelfTest.level.removeBlock(p, false);
            for (int i = 1; i <= 2; i++) far.removeBlock(AT.north(i), false);
            return true;
        });
        SelfTest.step("pump: fills up", 1200, () -> { }, () -> {
            HeatBlockEntity p = heat(SelfTest.level, AT.north(2));
            if (SelfTest.waited < 1000) {
                if (p.getHeat() < 9700) p.setHeat(9700);       // whatever there is in front of it gives all it can, and stays below what melts
                return false;
            }
            if (SelfTest.waited == 1000) before = heat(SelfTest.level, AT).getHeat() + heat(SelfTest.level, AT.north()).getHeat() + p.getHeat();
            if (SelfTest.waited < 1199) return false;
            float store = heat(SelfTest.level, AT).getHeat(), sum = store + heat(SelfTest.level, AT.north()).getHeat() + p.getHeat();
            SelfTest.check("pump: full at 9,000, and holds no more", store > 8500 && store <= VoidHeatPumpBlockEntity.FULL + 1, how());
            SelfTest.check("pump: full, it swallows nothing", before - sum < 30, before + " before, " + sum + " ten seconds later");
            SelfTest.check("pump: pipes back up, pump unharmed", SelfTest.level.getBlockState(AT).is(block("quicreate:void_heat_pump")), how());
            return true;
        });
        SelfTest.step("pump: drawn from again", 400, () -> pipe(far, AT.north(), 0), () -> {
            HeatBlockEntity p = heat(far, AT.north());
            if (SelfTest.waited == 1) before = heat(SelfTest.level, AT).getHeat();
            if (SelfTest.waited < 399) {
                if (SelfTest.waited > 1) p.setHeat(0);       // somebody uses all of it there
                return false;
            }
            SelfTest.check("pump: used at the other end, it empties, and so do the pipes", heat(SelfTest.level, AT).getHeat() < 2000 && heat(SelfTest.level, AT.north(2)).getHeat() < 3000, before + " at first; " + how());
            return true;
        });
    }
}
