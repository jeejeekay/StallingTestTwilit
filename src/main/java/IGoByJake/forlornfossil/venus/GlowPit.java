package IGoByJake.forlornfossil.venus;

import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.world.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** A round pit deep down where things have been poured for a very long time: seams of light in the walls, drums, crusted rims. */
public final class GlowPit extends Arena {
    private static final int ROOF = 13;

    public GlowPit() {
        super("pit", 27, -4, ROOF + 4, "glow_pit");
    }

    @Override
    public PhasedBoss lay(ServerLevelAccessor level, BlockPos centre) {
        return Halflife.lay(level, centre);
    }

    @Override
    protected BlockState litter() {
        return Blocks.LIME_CONCRETE_POWDER.defaultBlockState();
    }

    private static BlockState rock(int x, int y, int z) {
        double seam = Math.abs(wave(x, y * 1.4, z, 7));
        if (seam < 0.045) return roll(x, y, z) < 55 ? Blocks.VERDANT_FROGLIGHT.defaultBlockState() : Blocks.LIME_TERRACOTTA.defaultBlockState();
        if (seam < 0.12) return other("alexscaves:radrock", Blocks.GREEN_TERRACOTTA);
        return roll(x, y, z) < 22 ? Blocks.TUFF.defaultBlockState() : other("alexscaves:radrock", Blocks.DEEPSLATE);
    }

    @Override
    public BlockState at(int x, int y, int z) {
        double r = Math.sqrt(x * x + z * z), wall = 22.6 + wave(x, y, z, 6) * 1.2 + (y > 7 ? -(y - 7) * 0.9 : 0), top = ROOF + wave(x, 0, z, 6) * 1.4;
        if (r > out - 0.5) return null;
        boolean door = z > 0 && Math.abs(x) < 3 && y < 5 && y >= 0;
        if (y < 0) {
            if (y < -1 || r > 23) return rock(x, y, z);
            double puddle = wave(x, 0, z, 4.5);
            if (puddle > 0.62 && r > 6) return Blocks.LIME_CONCRETE.defaultBlockState();
            if (puddle > 0.5 && r > 6) return Blocks.LIME_TERRACOTTA.defaultBlockState();
            return roll(x, y, z) < 30 ? Blocks.GRAVEL.defaultBlockState() : puddle < -0.4 ? Blocks.TUFF.defaultBlockState() : Blocks.DEAD_FIRE_CORAL_BLOCK.defaultBlockState();
        }
        if (y > top || r > wall && !door) return rock(x, y, z);
        for (int i = 0; i < 9; i++) {                               // drums, some lying down
            double a = i * 0.72 + 0.35, dx = x - Math.cos(a) * 21, dz = z - Math.sin(a) * 21;
            if (Math.abs(dx) < 0.6 && Math.abs(dz) < 0.6 && y < 1 + i % 2 && !(z > 0 && Math.abs(x) < 4)) return (i % 3 == 0 ? Blocks.YELLOW_CONCRETE : Blocks.YELLOW_TERRACOTTA).defaultBlockState();
        }
        return lit(x, y, z, 6, 7);
    }
}
