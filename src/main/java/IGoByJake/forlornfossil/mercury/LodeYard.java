package IGoByJake.forlornfossil.mercury;

import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.world.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** A hall in the galena, half of it drawn to the north and half to the south, with field lines worn into the floor. */
public final class LodeYard extends Arena {
    private static final int ROOF = 15;

    public LodeYard() {
        super("lodeyard", 28, -4, ROOF + 4, "lode_yard");
    }

    @Override
    public PhasedBoss lay(ServerLevelAccessor level, BlockPos centre) {
        return Ram.lay(level, centre);
    }

    @Override
    protected BlockState litter() {
        return Blocks.RAW_IRON_BLOCK.defaultBlockState();
    }

    private static BlockState galena(int x, int y, int z) {
        return roll(x, y, z) < 14 ? Blocks.TUFF.defaultBlockState() : other("alexscaves:galena", Blocks.DEEPSLATE);
    }

    private static BlockState pole(int x) {
        return x < 0 ? other("alexscaves:block_of_scarlet_neodymium", Blocks.RED_CONCRETE) : other("alexscaves:block_of_azure_neodymium", Blocks.BLUE_CONCRETE);
    }

    @Override
    public BlockState at(int x, int y, int z) {
        double r = Math.sqrt(x * x + z * z), wall = 23.4 + wave(x, y, z, 6) * 1.1 + (y > 8 ? -(y - 8) * 0.8 : 0), top = ROOF + wave(x, 0, z, 7) * 1.5;
        if (r > out - 0.5) return null;
        boolean door = z > 0 && Math.abs(x) < 3 && y < 5 && y >= 0;
        if (y < 0) {
            if (y < -1 || r > 23.5) return galena(x, y, z);
            if (r < 2.6) return Blocks.IRON_BLOCK.defaultBlockState();
            // the lines of a field between two poles
            double a = Math.atan2(z, x + 13), b = Math.atan2(z, 13 - x), line = Math.floorMod((int) Math.round((a + b) * 8.5), 3);
            if (Math.hypot(Math.abs(x) - 13, z) < 2.4) return pole(x);
            if (line == 0 && roll(x, y, z) < 92) return (x < 0 ? Blocks.RED_TERRACOTTA : Blocks.BLUE_TERRACOTTA).defaultBlockState();
            return roll(x, y, z) < 20 ? Blocks.POLISHED_DEEPSLATE.defaultBlockState() : galena(x, y, z);
        }
        if (y > top || r > wall && !door) {
            double seam = Math.abs(wave(x, y, z, 6));
            if (seam < 0.05 && r < wall + 1.5) return roll(x, y, z) < 30 ? (x < 0 ? Blocks.OCHRE_FROGLIGHT : Blocks.PEARLESCENT_FROGLIGHT).defaultBlockState() : pole(x);
            return galena(x, y, z);
        }
        for (int i = 0; i < 10; i++) {                             // spars of the stuff growing toward the middle
            double b = Math.PI * 2 * (i + 0.5) / 10, dx = x - Math.cos(b) * (22 - y * 0.35), dz = z - Math.sin(b) * (22 - y * 0.35);
            if (Math.hypot(dx, dz) < 1.3 - y * 0.1 && y < 4 + i % 3 * 2 && !door) return pole(x);
        }
        return lit(x, y, z, 6, 10);
    }
}
