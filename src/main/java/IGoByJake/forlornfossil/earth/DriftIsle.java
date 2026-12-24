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
    private static final int[][] PALMS = {{5, 2, 7, 1}, {-5, 4, 8, -1}, {-2, -6, 6, 1}};

    public DriftIsle() {
        super("isle", 27, -12, 14, "drift_isle");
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
        if (y == -1) return 10.2;
        if (y == -2) return 12.4;
        if (y == -3) return 13.8;
        return 13.9 * Math.sqrt(Math.max(0, 1 - Math.pow((y + 3) / 7.5, 2)));
    }

    /** The six-sided plate this column (from the middle) belongs to: a number that says which. */
    public static int plate(double x, double z) {
        int best = 0;
        double near = 99;
        for (int i = -4; i <= 4; i++) for (int j = -4; j <= 4; j++) {
            double d = Math.hypot(x - i * 5.2 - (j & 1) * 2.6, z - j * 4.5);
            if (d < near) {
                near = d;
                best = (i + 4) * 9 + j + 4;
            }
        }
        return best;
    }

    /** The middle of a plate. */
    public static net.minecraft.world.phys.Vec3 middle(int plate) {
        int i = plate / 9 - 4, j = plate % 9 - 4;
        return new net.minecraft.world.phys.Vec3(i * 5.2 + (j & 1) * 2.6, 0, j * 4.5);
    }

    /** Three kinds of plate, and never two of a kind side by side. */
    public static int kind(int plate) {
        int i = plate / 9 - 4, j = plate % 9 - 4;
        return Math.floorMod(i - Math.floorDiv(j, 2) - j, 3);
    }

    /** All plates that lie on the deck with more than a corner. */
    public static java.util.List<Integer> plates() {
        java.util.List<Integer> all = new java.util.ArrayList<>();
        for (int p = 0; p < 81; p++) if (middle(p).length() < 10.6) all.add(p);
        return all;
    }

    /** In the groove between two plates? */
    public static boolean seam(double x, double z) {
        double near = 99, next = 99;
        for (int i = -4; i <= 4; i++) for (int j = -4; j <= 4; j++) {
            double d = Math.hypot(x - i * 5.2 - (j & 1) * 2.6, z - j * 4.5);
            if (d < near) {
                next = near;
                near = d;
            } else if (d < next) next = d;
        }
        return next - near < 0.85;
    }

    /** What is under the grass: plates as wide as a room, with ridges between them. Null above it. */
    static BlockState shell(int x, int y, int z) {
        double r = Math.sqrt(x * x + z * z);
        if (r > girth(y)) return null;
        double near = 99, next = 99;
        for (int i = -4; i <= 4; i++) for (int j = -4; j <= 4; j++) {          // six-sided plates
            double cx = i * 5.2 + (j & 1) * 2.6, cz = j * 4.5, d = Math.hypot(x - cx, z - cz);
            if (d < near) {
                next = near;
                near = d;
            } else if (d < next) next = d;
        }
        if (next - near < 0.85) return Blocks.DARK_PRISMARINE.defaultBlockState();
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
            boolean beach = r > 8 + 1.6 * wave(x, 0, z, 5);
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
        if (y == 0 && r < 10.2 && open && shell(x, -1, z) != null) {
            boolean beach = r > 8 + 1.6 * wave(x, 0, z, 5);
            int n = roll(x, y, z);
            if (!beach && n < 16) return (n < 3 ? Blocks.AZALEA : n < 5 ? Blocks.POPPY : Blocks.GRASS).defaultBlockState();
        }
        return lit(x, y, z, 8, 5);
    }
}
