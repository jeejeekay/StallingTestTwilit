package IGoByJake.forlornfossil.mercury;

import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.world.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** A round slab of cooled slag among chimneys of the same, with five iron valves let into the floor. Someone meant to put this out. */
public final class SlagWorks extends Arena {
    public SlagWorks() {
        super("slagworks", 30, -4, 20, "slag_works");
    }

    @Override
    public PhasedBoss lay(ServerLevelAccessor level, BlockPos centre) {
        return Kilnback.lay(level, centre);
    }

    private static BlockState slag(int x, int y, int z) {
        int n = roll(x, y, z);
        return n < 9 ? Blocks.MAGMA_BLOCK.defaultBlockState() : n < 40 ? Blocks.SMOOTH_BASALT.defaultBlockState() : n < 60 ? Blocks.BLACKSTONE.defaultBlockState() : other("ad_astra:mercury_stone", Blocks.BASALT);
    }

    @Override
    public BlockState at(int x, int y, int z) {
        double r = Math.sqrt(x * x + z * z), a = Math.atan2(z, x);
        if (r > out - 0.5) return null;
        if (y < 0) {
            if (y < -1 || r > 24.5) return slag(x, y, z);
            for (int i = 0; i < 5; i++) {                          // round each valve, its pipe leading to the middle
                double b = i * Math.PI * 2 / 5 + 0.3, d = Math.hypot(x - Math.cos(b) * 11, z - Math.sin(b) * 11);
                if (d < 1.2) return Blocks.IRON_BLOCK.defaultBlockState();
                if (d < 2.4) return Blocks.OXIDIZED_CUT_COPPER.defaultBlockState();
                double along = x * Math.cos(b) + z * Math.sin(b), across = Math.abs(-x * Math.sin(b) + z * Math.cos(b));
                if (along > 0 && along < 11 && across < 0.6) return Blocks.WEATHERED_CUT_COPPER.defaultBlockState();
            }
            if (r < 3) return Blocks.OXIDIZED_COPPER.defaultBlockState();
            double crust = wave(x, 0, z, 5);
            if (Math.abs(crust) < 0.05 && r > 14) return Blocks.MAGMA_BLOCK.defaultBlockState();
            return (crust > 0.3 ? Blocks.POLISHED_BLACKSTONE : roll(x, y, z) < 34 ? Blocks.SMOOTH_BASALT : Blocks.POLISHED_BASALT).defaultBlockState();
        }
        boolean gap = z > 0 && Math.abs(x) < 3;
        for (int i = 0; i < 9; i++) {                              // the chimneys: waisted, hollow, alight at the lip
            double b = Math.PI * 2 * (i + 0.2) / 9, far = 26.4, d = Math.hypot(x - Math.cos(b) * far, z - Math.sin(b) * far);
            int tall = 8 + i * 7 % 10;
            double wide = 2.4 - 0.8 * Math.sin(Math.min(1, y / (double) tall) * Math.PI) + (y > tall - 2 ? 0.4 : 0);
            if (gap || y > tall || d > wide) continue;
            if (d < wide - 1.1 && y > tall - 2) return Blocks.SHROOMLIGHT.defaultBlockState();
            return y > tall - 2 ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : roll(x, y / 2, z) < 12 ? Blocks.MAGMA_BLOCK.defaultBlockState() : slag(x + 7, y, z);
        }
        if (!gap && r > 25 + wave(x, 0, z, 5) && y < 2 + (r - 25) * 0.9 + 2.2 * wave(x, 1, z, 6) + Math.sin(a * 7)) return slag(x, y, z);
        return lit(x, y, z, 7, 6);
    }
}
