package IGoByJake.forlornfossil.moon;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.boss.Quarry;
import IGoByJake.forlornfossil.world.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

/** One of the dark seas of the Moon: a flat floor of basalt with a ring of standing stones, and in the middle of it a very round rock. */
public final class QuietMare extends Arena {
    /** The stones: which way (degrees), how far off, how high. */
    private static final int[][] STONES = {{12, 11, 6}, {64, 10, 4}, {118, 11, 5}, {163, 10, 7}, {214, 11, 4}, {262, 10, 6}, {316, 11, 5}};
    private static final int FLAT = 18;

    public QuietMare() {
        super("mare", FLAT + 6, -4, 24, "quiet_mare");
    }

    private static int stone(int x, int z) {
        for (int[] s : STONES) {
            double a = Math.toRadians(s[0]), sx = Math.cos(a) * s[1], sz = Math.sin(a) * s[1];
            double d = Math.max(Math.abs(x - sx), Math.abs(z - sz));
            if (d < 1.05) return s[2];
            if (d < 1.9 && roll(x, 3, z) < 34) return 1 + roll(x, 4, z) % 2;
        }
        return 0;
    }

    /** What a stone is made of: what it can break itself on. */
    public static boolean breaks(BlockState s) {
        return s.is(dark().getBlock()) || s.is(pale().getBlock());
    }

    private static BlockState dark() {
        return Blocks.SMOOTH_BASALT.defaultBlockState();
    }

    private static BlockState pale() {
        return other("ad_astra:moon_stone", Blocks.ANDESITE);
    }

    @Override
    @Nullable
    public BlockState at(int x, int y, int z) {
        double r = Math.sqrt(x * x + z * z);
        if (r > out) return null;
        int top = r > FLAT ? Math.max(0, (int) Math.round(Math.min(r - FLAT, 3) * 0.7 + wave(x, 0, z, 6) * 0.7)) : 0;
        if (y >= top) {
            int s = r < FLAT - 2 ? stone(x, z) : 0;
            return y < s ? pale() : air();
        }
        // the sea is dark, with pale rays across it from something that came down in the middle long ago
        double a = Math.atan2(z, x), ray = Math.abs(Math.sin(a * 4.5 + wave(x, 0, z, 9) * 0.5));
        boolean light = r > FLAT - 1 && roll(x, y, z) < 70 || r < 3.2 || ray < 0.1 + 0.9 / Math.max(3, r) && roll(x, 1, z) < 78;
        return light ? pale() : dark();
    }

    @Override
    public PhasedBoss lay(ServerLevelAccessor level, BlockPos centre) {
        return Quarry.lay(ForlornFossil.CRESCENT_RAY.get(), level, centre);
    }
}
