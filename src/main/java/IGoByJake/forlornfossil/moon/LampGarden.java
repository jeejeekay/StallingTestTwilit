package IGoByJake.forlornfossil.moon;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.world.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A round garden of pale stone on the Moon. In the middle of it stands a crag of moon stone, drawn up to a point as if it
 * had grown there, with a ledge two blocks wide winding up it from the south, most of the way round again; at the top a
 * gallery between teeth of rock, and in the middle of that the lamp. Everything here is measured for someone who weighs a
 * sixth of what they are used to: the ledge comes round fifteen blocks above itself, out of reach of the best jump, and the
 * rim of the crater is too high to hop over.
 */
public final class LampGarden extends Arena {
    /** How high the gallery is; how many steps lead there, fifteen to a turn; how wide the ledge is, and how far out the gallery goes. */
    public static final int HIGH = 21, FLIGHT = 21, TURN = 15;
    public static final double LEDGE = 2.15, GALLERY = 5.3;

    public LampGarden() {
        super("garden", 29, -5, HIGH + 14, "lamp_garden");
    }

    @Override
    public PhasedBoss lay(ServerLevelAccessor level, BlockPos centre) {
        return Selenmoth.lay(level, centre);
    }

    /** How far the rock reaches at this height: broad at the foot, narrow under the gallery. */
    public static double core(double y) {
        return 5 - 1.8 * Math.pow(Math.max(0, Math.min(1, y / HIGH)), 0.8);
    }

    /** Which step of a turn lies this way, 0 to 14, counted from the south and round to the east. */
    private static int bearing(double x, double z) {
        return (int) Math.floor((Math.toDegrees(Math.atan2(x, z)) + 372) % 360 / 24);
    }

    /** Which step someone stands on who stands here. */
    public static int step(double x, double y, double z) {
        int s = bearing(x, z);
        return y - s > TURN * 0.55 && s + TURN < FLIGHT ? s + TURN : s;
    }

    private static BlockState rock(int x, int y, int z) {
        double seam = Math.abs(wave(x, y * 0.8, z, 4) - 0.25);
        if (seam < 0.02 && y > 1) return Blocks.AMETHYST_BLOCK.defaultBlockState();
        if (x * x + z * z < 64 && y > 0) {                          // a pale seam winds up the crag, twice round: seen from far off it is a lighthouse
            double turn = Math.atan2(x, z) / (Math.PI * 2) + y / 10.5 + 0.12 * wave(x, y, z, 5);
            if (turn - Math.floor(turn) < 0.3) return Blocks.CALCITE.defaultBlockState();
        }
        return roll(x, y, z) < 22 ? other("ad_astra:moon_cobblestone", Blocks.COBBLESTONE) : other("ad_astra:moon_stone", Blocks.STONE);
    }

    private static BlockState laid(int x, int y, int z) {
        return roll(x, y, z) < 25 ? other("ad_astra:cracked_moon_stone_bricks", Blocks.CRACKED_STONE_BRICKS) : other("ad_astra:moon_stone_bricks", Blocks.STONE_BRICKS);
    }

    @Override
    public BlockState at(int x, int y, int z) {
        double r = Math.sqrt(x * x + z * z), a = Math.atan2(z, x);
        if (r > out - 0.5) return null;
        if (y < 0) {
            if (r > 27 || y < -1) return y < -1 && r > 27.5 ? null : other("ad_astra:moon_stone", Blocks.STONE);
            if (r < core(0) + LEDGE + 1) return rock(x, 0, z);
            if (Math.abs(r - 14) < 0.7) return other("ad_astra:polished_moon_stone", Blocks.POLISHED_ANDESITE);
            return wave(x, 0, z, 6) > 0.35 ? other("ad_astra:moon_stone", Blocks.STONE) : other("ad_astra:moon_sand", Blocks.LIGHT_GRAY_CONCRETE_POWDER);
        }
        if (r > 24.2) {                                            // the rim of the crater
            double rim = 6.5 + 3.5 * wave(x, 0, z, 5) + (r - 24) * 1.2;
            return y < rim && !(z > 0 && Math.abs(x) < 3 && y < 5) ? rock(x, y, z) : lit(x, y, z, 6, 14);
        }
        if (r > GALLERY + 1.5) return lit(x, y, z, 6, 14);
        int b = bearing(x, z), half = (int) Math.floor((Math.toDegrees(Math.atan2(x, z)) + 372) % 360 / 12) % 2;
        double in = core(y), edge = in + LEDGE;
        boolean gap = b >= 2 && b <= 5;                            // over the last steps the gallery is open
        if (y == HIGH) {
            if (r <= in + 0.2) return other("ad_astra:chiseled_moon_stone_bricks", Blocks.CHISELED_STONE_BRICKS);
            if (b == 6 && half == 0 && r <= GALLERY) return other("ad_astra:moon_stone_brick_slab", Blocks.STONE_BRICK_SLAB);      // the last half step, onto the gallery
            return r <= GALLERY && !gap ? laid(x, y, z) : lit(x, y, z, 6, 14);
        }
        if (y > HIGH) {
            if (x == 0 && z == 0 && y == HIGH + 1) return ForlornFossil.MOTH_LAMP.get().defaultBlockState();
            int up = y - HIGH;                                     // teeth of rock round the edge, leaning out: something to hold on to
            boolean tooth = !gap && b % 4 == 1 && r > GALLERY - 1.6 + up * 0.35 && r <= GALLERY + 0.1 + up * 0.3;
            return tooth && up <= 1 + b % 2 + (b > 8 ? 1 : 0) ? rock(x, y, z) : lit(x, y, z, 6, 14);
        }
        for (int s = b; s < FLIGHT; s += TURN) {
            if (r <= in - 0.3 || r > edge) break;
            if (y == s) return half == 0 ? other("ad_astra:moon_stone_brick_slab", Blocks.STONE_BRICK_SLAB) : laid(x, y, z);       // half a block at a time: nobody has to jump
            if (y > s && y <= s + 5) return lit(x, y, z, 6, 14);    // head room
            if (y < s && y >= s - 2 - roll(x, 1, z) % 2 && r <= edge - (s - 1 - y) * 0.8) return rock(x, y, z);      // it hangs out over the drop
        }
        if (!gap && y > HIGH - 4 && r <= in + (y - HIGH + 4) * 0.75) return rock(x, y, z);         // what holds the gallery up
        double rough = in + 0.55 * wave(x * 1.4, y * 0.7, z * 1.4, 4);
        return r <= rough ? rock(x, y, z) : lit(x, y, z, 6, 14);
    }
}
