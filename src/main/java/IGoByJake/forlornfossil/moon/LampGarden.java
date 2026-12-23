package IGoByJake.forlornfossil.moon;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.world.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** A crater somebody once made a garden in: eight lamps on posts, pale crystal for flowers, broken arches round the rim, and something white asleep in the middle. */
public final class LampGarden extends Arena {
    public LampGarden() {
        super("garden", 28, -5, 16, "lamp_garden");
    }

    @Override
    public PhasedBoss lay(ServerLevelAccessor level, BlockPos centre) {
        return Selenmoth.lay(level, centre);
    }

    private static BlockState stone(int x, int y, int z) {
        return roll(x, y, z) < 26 ? other("ad_astra:moon_cobblestone", Blocks.COBBLESTONE) : other("ad_astra:moon_stone", Blocks.ANDESITE);
    }

    @Override
    public BlockState at(int x, int y, int z) {
        double r = Math.sqrt(x * x + z * z), a = Math.atan2(z, x);
        if (r > out - 0.5) return null;
        if (y < 0) {
            if (y < -1 || r > 24.5) return stone(x, y, z);
            boolean path = Math.abs(r - 14) < 1.2 || Math.abs(Math.sin(a * 4)) * r < 0.75;
            if (path) return roll(x, y, z) < 75 ? other("ad_astra:polished_moon_stone", Blocks.POLISHED_ANDESITE) : stone(x, y, z);
            return other("ad_astra:moon_sand", Blocks.LIGHT_GRAY_CONCRETE_POWDER);
        }
        for (int i = 0; i < 8; i++) {                              // the lamps, on posts
            double b = Math.PI * (i + 0.5) / 4;
            int px = (int) Math.round(Math.cos(b) * 14), pz = (int) Math.round(Math.sin(b) * 14);
            if (x == px && z == pz && y <= 1) return y == 0 ? Blocks.POLISHED_DIORITE.defaultBlockState() : ForlornFossil.MOTH_LAMP.get().defaultBlockState();
        }
        for (int i = 0; i < 12; i++) {                             // arches round the rim, some of them down
            double b = Math.PI * 2 * i / 12, dx = x - Math.cos(b) * 22.5, dz = z - Math.sin(b) * 22.5, along = -dx * Math.sin(b) + dz * Math.cos(b), across = dx * Math.cos(b) + dz * Math.sin(b);
            if (Math.abs(across) > 0.8 || i == 3) continue;
            int whole = roll(i, 3, 5) < 60 ? 9 : 3 + i % 4;
            double curve = Math.hypot(along / 3.4, (y - 3) / 5.0);
            if (y <= whole && (y < 3 ? Math.abs(Math.abs(along) - 3.2) < 0.8 : curve > 0.8 && curve < 1.12)) return roll(x, y, z) < 30 ? Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState() : Blocks.SMOOTH_QUARTZ.defaultBlockState();
        }
        boolean gap = z > 0 && Math.abs(x) < 3;
        if (!gap && r > 25 + wave(x, 0, z, 6) && y < (r - 24) * 1.6 + wave(x, 1, z, 5)) return stone(x, y, z);
        if (y == 0 && r > 5 && !(Math.abs(r - 14) < 1.6) && wave(x, 0, z, 4) > 0.45 && roll(x, y, z) < 26) return roll(x, 2, z) < 50 ? Blocks.AMETHYST_CLUSTER.defaultBlockState() : Blocks.MEDIUM_AMETHYST_BUD.defaultBlockState();
        return lit(x, y, z, 7, 4);
    }
}
