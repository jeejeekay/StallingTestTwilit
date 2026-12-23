package IGoByJake.forlornfossil.mars;

import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.world.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** A round of canyon floor among the hoodoos: banded stacks of rock, some of them too tall to be true, and one of them asleep. */
public final class StiltCanyon extends Arena {
    /** The stacks: x, z, height, how thick. */
    private static final int[][] STACKS = {{11, 7, 13, 2}, {-9, 11, 9, 2}, {-13, -4, 15, 2}, {4, -13, 11, 2}, {15, -7, 8, 1}, {-5, -17, 7, 1}, {17, 9, 10, 2}, {-18, 7, 12, 2}, {2, 17, 6, 1}};

    public StiltCanyon() {
        super("canyon", 29, -5, 18, "stilt_canyon");
    }

    @Override
    public PhasedBoss lay(ServerLevelAccessor level, BlockPos centre) {
        return HoodooStrider.lay(level, centre);
    }

    private static BlockState band(int x, int y, int z) {
        int k = Math.floorMod(y * 2 + (int) Math.round(wave(x, 0, z, 13) * 2.4), 13);
        if (k < 2) return Blocks.WHITE_TERRACOTTA.defaultBlockState();
        if (k < 4) return Blocks.ORANGE_TERRACOTTA.defaultBlockState();
        if (k < 7) return other("ad_astra:mars_stone", Blocks.RED_SANDSTONE);
        if (k < 9) return Blocks.SMOOTH_RED_SANDSTONE.defaultBlockState();
        return k < 11 ? other("ad_astra:conglomerate", Blocks.TERRACOTTA) : Blocks.RED_SANDSTONE.defaultBlockState();
    }

    @Override
    public BlockState at(int x, int y, int z) {
        double r = Math.sqrt(x * x + z * z);
        if (r > out - 0.5) return null;
        if (y < 0) {
            if (y < -1 || r > 24) return band(x, y, z);
            double drift = wave(x, 0, z, 6);
            return drift > -0.15 ? other("ad_astra:mars_sand", Blocks.RED_SAND) : roll(x, y, z) < 60 ? Blocks.SMOOTH_RED_SANDSTONE.defaultBlockState() : band(x, y, z);
        }
        for (int[] s : STACKS) {
            double d = Math.hypot(x - s[0], z - s[1]);
            // narrow at the waist, a hat on top
            double thick = s[3] + 0.55 + (y > s[2] - 3 ? 0.9 : y < 2 ? 0.8 : 0) + 0.45 * Math.sin(y * 1.3 + s[0]);
            if (y <= s[2] && d < thick) return band(x + s[0] * 5, y, z);
        }
        boolean gap = z > 0 && Math.abs(x + 1.5 * Math.sin(z * 0.5)) < 3;
        double rim = 24.2 + wave(x, y, z, 5) * 1.3 + y * 0.12;
        if (r > rim && !gap && y < 5.5 + wave(x, 3, z, 9) * 6 + (r - 24)) return band(x, y, z);
        if (y == 0 && r > 21 && roll(x, y, z) < 14 && !gap) return band(x, 7, z);
        return air();
    }
}
