package IGoByJake.forlornfossil.orbit;

import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.world.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** What is left of a space station: one great dish to land on and ten rafts of plating round it, a jump apart, with nothing underneath. */
public final class WreckField extends Arena {
    /** The rafts: x, height, z, how big. The first is the dish. */
    static final int[][] RAFTS = {{0, 0, 0, 8}, {13, 1, 3, 3}, {9, -1, 12, 3}, {-2, 1, 14, 3}, {-12, 0, 8, 4}, {-14, 2, -4, 3}, {-7, -1, -13, 3}, {4, 1, -14, 4}, {14, 0, -8, 3}, {21, 2, 11, 2}, {-21, 1, 2, 2}};

    public WreckField() {
        super("wreckfield", 27, -9, 12, "low_orbit");
    }

    @Override
    public PhasedBoss lay(ServerLevelAccessor level, BlockPos centre) {
        return Perigee.lay(level, centre);
    }

    @Override
    public BlockState at(int x, int y, int z) {
        for (int i = 0; i < RAFTS.length; i++) {
            int[] r = RAFTS[i];
            BlockState s = i == 0 ? dish(x, y, z) : raft(x - r[0], y - r[1], z - r[2], r[3], i);
            if (s != null) return s;
        }
        // a broken spar or two between them
        if (y == -3 && Math.abs(x - z * 0.6) < 0.7 && Math.abs(z) > 8 && Math.abs(z) < 19) return Blocks.CHAIN.defaultBlockState().setValue(net.minecraft.world.level.block.ChainBlock.AXIS, Direction.Axis.Z);
        return air();
    }

    private static BlockState dish(int x, int y, int z) {
        double r = Math.sqrt(x * x + z * z);
        if (r > 8.6) return null;
        if (y == -1) return r < 1.6 ? Blocks.SEA_LANTERN.defaultBlockState() : Math.abs(r - 5) < 0.6 ? other("ad_astra:steel_plating", Blocks.IRON_BLOCK) : (Math.abs(x) < 1 || Math.abs(z) < 1) ? Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState() : Blocks.SMOOTH_QUARTZ.defaultBlockState();
        if (y == 0 && r > 7.7 && roll(x, y, z) < 62) return Blocks.QUARTZ_SLAB.defaultBlockState();
        if (y < -1 && r < 8.6 + y * 1.3) return y < -5 && r < 1 ? Blocks.LIGHTNING_ROD.defaultBlockState().setValue(net.minecraft.world.level.block.LightningRodBlock.FACING, Direction.DOWN) : other("ad_astra:iron_plating", Blocks.IRON_BLOCK);
        return null;
    }

    private static BlockState raft(int x, int y, int z, int size, int seed) {
        double r = Math.max(Math.abs(x), Math.abs(z)) * 0.55 + Math.hypot(x, z) * 0.5 + wave(x + seed * 9, 0, z, 3) * 0.45;
        if (y == -1 && r < size) {
            int k = Math.floorMod(x + seed, 4) + Math.floorMod(z, 3);
            return k == 0 ? Blocks.SEA_LANTERN.defaultBlockState() : roll(x, seed, z) < 22 ? Blocks.BLUE_STAINED_GLASS.defaultBlockState() : roll(x, seed, z) < 70 ? other("ad_astra:iron_plating", Blocks.IRON_BLOCK) : other("ad_astra:steel_plating", Blocks.LIGHT_GRAY_CONCRETE);
        }
        if (y == -2 && r < size - 1) return roll(x, y, z) < 55 ? Blocks.GRAY_CONCRETE.defaultBlockState() : other("ad_astra:steel_plating", Blocks.IRON_BLOCK);
        if (y == -3 && r < size - 2) return Blocks.COPPER_BLOCK.defaultBlockState();
        if (y >= 0 && y < 2 && x == size - 1 && z == 0 && seed % 3 == 0) return Blocks.IRON_BARS.defaultBlockState();
        return null;
    }
}
