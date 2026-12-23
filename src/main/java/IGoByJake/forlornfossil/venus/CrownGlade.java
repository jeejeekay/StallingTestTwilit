package IGoByJake.forlornfossil.venus;

import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.world.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** A clearing among toadstools as tall as towers, trodden round and round by the same hooves. */
public final class CrownGlade extends Arena {
    /** The trees of the place: x, z, height, how wide the cap is. */
    private static final int[][] TREES = new int[15][];

    static {
        for (int i = 0; i < TREES.length; i++) {
            double a = Math.PI * 2 * i / TREES.length + 0.12 * Math.sin(i * 3.1), r = 25 + 1.8 * Math.sin(i * 2.3);
            TREES[i] = new int[]{(int) Math.round(Math.cos(a) * r), (int) Math.round(Math.sin(a) * r), 8 + (i * 5) % 8, 4 + (i * 3) % 3};
        }
    }

    public CrownGlade() {
        super("glade", 32, -5, 19, "crown_glade");
    }

    @Override
    public PhasedBoss lay(ServerLevelAccessor level, BlockPos centre) {
        return Sporestag.lay(level, centre);
    }

    private static BlockState cap(int x, int y, int z) {
        int n = roll(x, y, z);
        return n < 10 ? Blocks.WHITE_TERRACOTTA.defaultBlockState() : other("ad_astra:strophar_cap", wave(x, y, z, 3) > 0.2 ? Blocks.ORANGE_CONCRETE_POWDER : Blocks.ORANGE_TERRACOTTA);
    }

    @Override
    public BlockState at(int x, int y, int z) {
        double r = Math.sqrt(x * x + z * z);
        if (r > out - 0.5) return null;
        if (y < 0) {
            if (y < -1) return other("ad_astra:venus_stone", Blocks.TERRACOTTA);
            double trodden = Math.abs(r - 9 - 1.4 * wave(x, 0, z, 6)), m = wave(x, 0, z, 5);
            if (trodden < 1.5) return (roll(x, y, z) < 60 ? Blocks.PODZOL : Blocks.COARSE_DIRT).defaultBlockState();
            return (m > 0.35 ? Blocks.ROOTED_DIRT : m > 0.15 && roll(x, y, z) < 60 ? Blocks.PODZOL : Blocks.MOSS_BLOCK).defaultBlockState();
        }
        boolean gap = z > 0 && Math.abs(x) < 3;
        for (int[] t : TREES) {
            double d = Math.hypot(x - t[0] - 0.6 * Math.sin(y * 0.4 + t[0]), z - t[1]), h = t[2], wide = t[3] + 0.4;
            if (gap && Math.abs(t[0]) < 4 && t[1] > 0) h += 3;     // the one over the way in stands high
            if (y <= h && d < 1.5 + (y < 2 ? 0.8 : 0) && !(gap && y < 4)) return other("ad_astra:strophar_stem", Blocks.MUSHROOM_STEM);
            double up = y - h;                                      // the cap: a dome with light on its underside
            if (up >= 0 && up < 4) {
                double edge = wide * Math.sqrt(Math.max(0, 1 - Math.pow(up / 4, 2)));
                if (up < 1) {
                    if (d < wide - 0.9) return roll(x, y, z) < 34 ? Blocks.SHROOMLIGHT.defaultBlockState() : Blocks.BROWN_MUSHROOM_BLOCK.defaultBlockState();
                    if (d < wide) return cap(x, y, z);
                } else if (d < edge) return cap(x, y, z);
            }
        }
        if (!gap && r > 25.5 + wave(x, 0, z, 5) * 1.2 && y < 1.5 + (r - 25) * 0.9 + wave(x, 2, z, 4) * 1.6) return roll(x, y, z) < 40 ? Blocks.MUDDY_MANGROVE_ROOTS.defaultBlockState() : roll(z, y, x) < 6 ? Blocks.SHROOMLIGHT.defaultBlockState() : Blocks.MOSS_BLOCK.defaultBlockState();
        if (y == 0 && r > 12 && wave(x, 0, z, 4) > 0.1) {
            int n = roll(x, y, z);
            if (n < 12) return Blocks.MOSS_CARPET.defaultBlockState();
        }
        return lit(x, y, z, 9, 6);
    }
}
