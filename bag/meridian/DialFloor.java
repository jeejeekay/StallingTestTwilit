package IGoByJake.forlornfossil.mercury;

import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.world.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** A sundial forty paces across, laid out by something that had no other use for the time. */
public final class DialFloor extends Arena {
    public DialFloor() {
        super("dial", 28, -4, 16, "dial_floor");
    }

    @Override
    public PhasedBoss lay(ServerLevelAccessor level, BlockPos centre) {
        return Meridian.lay(level, centre);
    }

    private static BlockState stone(int x, int y, int z) {
        return roll(x, y, z) < 22 ? other("ad_astra:mercury_cobblestone", Blocks.BLACKSTONE) : other("ad_astra:mercury_stone", Blocks.BASALT);
    }

    @Override
    public BlockState at(int x, int y, int z) {
        double r = Math.sqrt(x * x + z * z), a = Math.atan2(z, x);
        if (r > out - 0.5) return null;
        if (y < 0) {
            if (y < -1 || r > 23.5) return stone(x, y, z);
            double hour = Math.abs(Math.sin(a * 6)) / 6 * r;        // how far from the nearest hour line
            if (r < 2.4) return Blocks.GOLD_BLOCK.defaultBlockState();
            if (r < 3.6 || Math.abs(r - 8.5) < 0.6 || Math.abs(r - 20) < 0.7) return Blocks.SMOOTH_QUARTZ.defaultBlockState();
            if (r > 4.5 && r < 19.5 && hour < 0.55 && (r > 9 || Math.abs(Math.sin(a * 3)) / 3 * r < 0.6)) return (r > 17.5 ? Blocks.GOLD_BLOCK : Blocks.CUT_COPPER).defaultBlockState();
            if (r > 20.7) return roll(x, y, z) < 30 ? stone(x, y, z) : other("ad_astra:polished_mercury_stone", Blocks.POLISHED_BLACKSTONE);
            boolean dark = Math.floorMod((int) Math.floor((a + Math.PI) / (Math.PI / 6)) + (r > 8.5 ? 1 : 0), 2) == 0;
            return (dark ? Blocks.POLISHED_BLACKSTONE : Blocks.CALCITE).defaultBlockState();
        }
        boolean gap = z > 0 && Math.abs(x) < 3;
        for (int i = 0; i < 12; i++) {                             // the hours, standing
            double b = Math.PI * 2 * i / 12, dx = x - Math.cos(b) * 23.6, dz = z - Math.sin(b) * 23.6;
            double along = Math.abs(-dx * Math.sin(b) + dz * Math.cos(b)), across = Math.abs(dx * Math.cos(b) + dz * Math.sin(b));
            int tall = i % 3 == 0 ? 11 : 7;
            if (i == 5) tall = 3;
            if (gap) continue;
            if (across < 1.1 && along < 1.6 - y * 0.07 && y <= tall) return y == tall - 1 ? Blocks.GOLD_BLOCK.defaultBlockState() : y > tall - 1 || roll(x, y, z) < 12 ? Blocks.SMOOTH_QUARTZ.defaultBlockState() : other("ad_astra:polished_mercury_stone", Blocks.POLISHED_BLACKSTONE);
        }
        if (!gap && r > 25 + wave(x, 0, z, 6) && y < (r - 24.5) * 1.5 + wave(x, 1, z, 5) * 1.4) return stone(x, y, z);
        return lit(x, y, z, 7, 6);
    }
}
