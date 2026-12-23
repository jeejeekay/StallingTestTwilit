package IGoByJake.forlornfossil.world;

import IGoByJake.forlornfossil.cratersting.Cratersting;
import IGoByJake.forlornfossil.cratersting.StarMite;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;

/**
 * The Cratersting's test arena, as offsets from the middle of its floor: a moon crater with a dusty bed, low humps for
 * its legs to climb over, terraces up to a broken rim, and star crystal growing round the edge. Under open sky.
 */
public final class CraterPlan {
    public static final int RADIUS = 27, OUT = RADIUS + 5, DEEP = -5;
    /** Humps: x, z, radius, height. Never more than two high, so the boss walks over them and nobody hides for ever. */
    private static final double[][] HUMPS = {{12, 5, 3.4, 2}, {-10, 10, 4.0, 2}, {-13, -7, 3.2, 1.6}, {5, -13, 3.8, 2}, {15, -9, 2.6, 1.4}, {-2, 16, 2.8, 1.4}};
    /** Amethyst: x, z, height. */
    private static final int[][] SPIRES = {{22, 9, 4}, {21, 11, 2}, {9, 23, 3}, {-16, 18, 5}, {-18, 17, 2}, {-24, -3, 3}, {-15, -19, 4}, {-13, -20, 2}, {8, -23, 5}, {10, -22, 2}, {23, -8, 3}};

    private CraterPlan() {
    }

    private static double wave(double x, double z) {
        return Math.sin(x * 0.29 + z * 0.19) + Math.sin(z * 0.33 - x * 0.14 + 1.1) + Math.sin((x - z) * 0.47 + 0.4) * 0.6;
    }

    private static int roll(int x, int y, int z) {
        int h = x * 73428767 ^ y * 912931 ^ z * 42317861;
        h = (h ^ h >>> 13) * 1274126177;
        return (h >>> 16) % 100;
    }

    /** What it sleeps in. */
    public static BlockState rock() {
        return Arena.other("ad_astra:moon_sand", Blocks.LIGHT_GRAY_CONCRETE_POWDER);
    }

    /** How high the ground stands here. */
    public static int height(int x, int z) {
        double r = Math.sqrt(x * x + z * z), h = 0;
        for (double[] m : HUMPS) {
            double d = Math.hypot(x - m[0], z - m[1]) / m[2];
            if (d < 1) h = Math.max(h, m[3] * (1 - d * d) + 0.35);
        }
        if (r > 20) h = Math.max(h, (r - 20) * 0.72 + wave(x, z) * 0.35);
        if (r > RADIUS + 1) h -= (r - RADIUS - 1) * 1.6;
        return Math.max(0, (int) Math.round(h));
    }

    @Nullable
    public static BlockState at(int x, int y, int z) {
        double r = Math.sqrt(x * x + z * z);
        if (r > OUT || y < DEEP) return null;
        int top = height(x, z);
        for (int[] s : SPIRES) {
            int d = Math.abs(x - s[0]) + Math.abs(z - s[1]);
            if (d <= 1 && y >= top && y < top + s[2] - d * 2) return Blocks.AMETHYST_BLOCK.defaultBlockState();
        }
        if (y >= top) return Blocks.AIR.defaultBlockState();
        int roll = roll(x, y, z);
        boolean dusty = y == top - 1 && (r < 19 || roll < 55) || y == -1 && roll < 60;
        if (dusty) return rock();
        if (roll < 3) return Blocks.AMETHYST_BLOCK.defaultBlockState();
        return Arena.other("ad_astra:moon_stone", Blocks.ANDESITE);
    }

    /** Builds it round this point, gives it its own black sky, and lays the Cratersting to sleep in the middle. */
    public static int build(ServerLevel level, BlockPos centre) {
        level.getEntitiesOfClass(Cratersting.class, new AABB(centre).inflate(60)).forEach(Entity::discard);
        level.getEntitiesOfClass(StarMite.class, new AABB(centre).inflate(60)).forEach(Entity::discard);
        int set = 0;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = DEEP; y <= 22; y++) for (int x = -OUT; x <= OUT; x++) for (int z = -OUT; z <= OUT; z++) {
            BlockState s = at(x, y, z);
            if (s != null && level.setBlock(p.setWithOffset(centre, x, y, z), s, Block.UPDATE_CLIENTS)) set++;
        }
        CrustPlan.colour(level, centre, "still_crater");
        Cratersting.lay(level, centre);
        return set;
    }
}
