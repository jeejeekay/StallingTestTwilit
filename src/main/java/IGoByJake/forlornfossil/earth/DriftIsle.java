package IGoByJake.forlornfossil.earth;

import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.world.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/** A small green island with a beach all round it. The charts disagree about where it is. */
public final class DriftIsle extends Arena {
    /** The top of the sea, as the offset of its highest block. */
    public static final int SEA = -3;
    private static final int[][] PALMS = {{6, 3, 7, 1}, {-7, 5, 8, -1}, {-3, -8, 6, 1}, {8, -6, 7, -1}};

    public DriftIsle() {
        super("isle", 30, -12, 14, "drift_isle");
    }

    @Override
    public PhasedBoss lay(ServerLevelAccessor level, BlockPos centre) {
        return Driftback.lay(level, centre);
    }

    /** By command it may be put anywhere, so it brings a basin for its sea. */
    @Override
    public int build(ServerLevel level, BlockPos centre) {
        basin(level, centre, SEA);
        return super.build(level, centre);
    }

    /** How far out the back of it reaches at this height. */
    private static double girth(int y) {
        if (y >= 0) return -1;
        if (y == -1) return 12.8;
        if (y == -2) return 15.8;
        if (y == -3) return 18.2;
        return 18.4 * Math.sqrt(Math.max(0, 1 - Math.pow((y + 3) / 8.5, 2)));
    }

    /** What is under the grass: plates as wide as a room, with ridges between them. Null above it. */
    static BlockState shell(int x, int y, int z) {
        double r = Math.sqrt(x * x + z * z);
        if (r > girth(y)) return null;
        double near = 99, next = 99;
        for (int i = -4; i <= 4; i++) for (int j = -4; j <= 4; j++) {          // six-sided plates
            double cx = i * 6.4 + (j & 1) * 3.2, cz = j * 5.6, d = Math.hypot(x - cx, z - cz);
            if (d < near) {
                next = near;
                near = d;
            } else if (d < next) next = d;
        }
        if (next - near < 0.95) return Blocks.DARK_PRISMARINE.defaultBlockState();
        if (near < 1.2) return Blocks.PRISMARINE_BRICKS.defaultBlockState();
        double old = wave(x, 0, z, 4);
        return (old > 0.42 ? Blocks.MOSS_BLOCK : old > 0.1 ? Blocks.PRISMARINE : roll(x, y, z) < 30 ? Blocks.MOSSY_COBBLESTONE : Blocks.TUFF).defaultBlockState();
    }

    @Override
    public BlockState at(int x, int y, int z) {
        double r = Math.sqrt(x * x + z * z);
        if (r > out - 0.5) return null;
        BlockState shell = shell(x, y, z);
        boolean open = shell(x, y + 1, z) == null;
        if (shell != null) {
            if (y < SEA || !open && y < -2) return shell;
            boolean beach = r > 10.5 + 2 * wave(x, 0, z, 5);
            if (beach) return (open ? Blocks.SAND : Blocks.SANDSTONE).defaultBlockState();
            return (open ? wave(x, 0, z, 3) > 0.3 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState();
        }
        if (y <= SEA) return Blocks.WATER.defaultBlockState();
        for (int[] t : PALMS) {
            int h = t[2];
            double lean = t[3] * 2.2 * Math.pow(Math.max(0, y) / (double) h, 2);
            int px = t[0] + (int) Math.round(lean), dx = x - px, dz = z - t[1];
            if (y >= 0 && y < h && dx == 0 && dz == 0) return Blocks.JUNGLE_LOG.defaultBlockState();
            int tx = x - t[0] - (int) Math.round(t[3] * 2.2), far = Math.max(Math.abs(tx), Math.abs(dz)), near = Math.min(Math.abs(tx), Math.abs(dz));
            if ((y == h && far <= 1 || y == h && near == 0 && far <= 3 || y == h - 1 && near == 0 && far == 4 || y == h && near == far && far == 2 || y == h - 1 && near == far && far == 3))
                return Blocks.JUNGLE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        }
        if (y == 0 && r < 12.8 && open && shell(x, -1, z) != null) {
            boolean beach = r > 10.5 + 2 * wave(x, 0, z, 5);
            int n = roll(x, y, z);
            if (!beach && n < 16) return (n < 3 ? Blocks.AZALEA : n < 5 ? Blocks.POPPY : Blocks.GRASS).defaultBlockState();
        }
        return lit(x, y, z, 8, 5);
    }
}
