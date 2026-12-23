package IGoByJake.forlornfossil.moon;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.world.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A round garden of pale stone on the Moon. In the middle of it a spire, fifteen blocks high, with one flight of steps
 * winding once round it from the south; and at the top of that, one lamp.
 */
public final class LampGarden extends Arena {
    /** How high the platform is, how wide the core, how far out the steps go. */
    public static final int HIGH = 15;
    public static final double CORE = 2.7, STEPS = 6.4;

    public LampGarden() {
        super("garden", 27, -5, HIGH + 12, "lamp_garden");
    }

    @Override
    public PhasedBoss lay(ServerLevelAccessor level, BlockPos centre) {
        return Selenmoth.lay(level, centre);
    }

    /** Which step lies here, 0 to 14, counted from the south and round to the east. */
    public static int step(double x, double z) {
        double a = Math.toDegrees(Math.atan2(x, z));
        return (int) Math.floor(((a + 372) % 360) / 24);
    }

    private static BlockState stone(int x, int y, int z) {
        int roll = roll(x, y, z);
        return roll < 14 ? other("ad_astra:cracked_moon_stone_bricks", Blocks.CRACKED_STONE_BRICKS) : other("ad_astra:moon_stone_bricks", Blocks.STONE_BRICKS);
    }

    @Override
    public BlockState at(int x, int y, int z) {
        double r = Math.sqrt(x * x + z * z);
        if (r > out - 0.5) return null;
        if (y < 0) {
            if (r > 25 || y < -1) return y < -1 && r > 25.5 ? null : other("ad_astra:moon_stone", Blocks.STONE);
            if (r < STEPS + 1.6) return other("ad_astra:polished_moon_stone", Blocks.POLISHED_ANDESITE);
            double band = Math.abs(r - 14);
            if (band < 0.7) return other("ad_astra:polished_moon_stone", Blocks.POLISHED_ANDESITE);
            return wave(x, 0, z, 6) > 0.35 ? other("ad_astra:moon_stone", Blocks.STONE) : other("ad_astra:moon_sand", Blocks.LIGHT_GRAY_CONCRETE_POWDER);
        }
        if (r <= CORE && y <= HIGH) return y == HIGH ? other("ad_astra:chiseled_moon_stone_bricks", Blocks.CHISELED_STONE_BRICKS) : y % 5 == 4 ? Blocks.AMETHYST_BLOCK.defaultBlockState() : other("ad_astra:moon_pillar", Blocks.QUARTZ_PILLAR);
        if (x == 0 && z == 0 && y == HIGH + 1) return ForlornFossil.MOTH_LAMP.get().defaultBlockState();
        if (r <= STEPS && y <= HIGH) {
            int s = step(x, z), half = (int) Math.floor(((Math.toDegrees(Math.atan2(x, z)) + 372) % 360) / 12) % 2;
            if (y == HIGH && s < 10) return r > STEPS - 1 && s % 3 == 1 ? Blocks.AMETHYST_BLOCK.defaultBlockState() : other("ad_astra:polished_moon_stone", Blocks.POLISHED_ANDESITE);      // the platform; open over the last steps
            if (y == s) return half == 0 ? other("ad_astra:moon_stone_brick_slab", Blocks.STONE_BRICK_SLAB) : stone(x, y, z);       // half a block at a time: nobody has to jump
            if (y == s - 1) return stone(x, y, z);
        }
        if (r > 23.4 && y <= 1 + roll((int) Math.round(Math.toDegrees(Math.atan2(z, x)) / 9), 0, 0) % 3 && !(z > 0 && Math.abs(x) < 4)) return stone(x, y, z);      // what is left of a wall
        return lit(x, y, z, 7, 11);
    }
}
