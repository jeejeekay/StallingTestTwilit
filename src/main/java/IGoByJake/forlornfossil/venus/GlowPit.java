package IGoByJake.forlornfossil.venus;

import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.world.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** A round pit in the Toxic Caves with smooth walls and a flat lid, because something runs over all of it. Four small acid pools, a few drums. */
public final class GlowPit extends Arena {
    /** The surfaces the salamander runs on. */
    public static final double WALL = 21.4, ROOF = 12;

    public GlowPit() {
        super("pit", 27, -4, (int) ROOF + 4, "glow_pit");
    }

    @Override
    public PhasedBoss lay(ServerLevelAccessor level, BlockPos centre) {
        return Halflife.lay(level, centre);
    }

    @Override
    protected BlockState litter() {
        return other("alexscaves:radrock", Blocks.TUFF);
    }

    private static BlockState rock(int x, int y, int z) {
        double seam = Math.abs(wave(x, y * 1.4, z, 7));
        if (seam < 0.05) return other("alexscaves:sulfur", Blocks.VERDANT_FROGLIGHT);
        return other("alexscaves:radrock", Blocks.TUFF);
    }

    @Override
    public BlockState at(int x, int y, int z) {
        double r = Math.sqrt(x * x + z * z), a = Math.atan2(z, x);
        if (r > out - 0.5) return null;
        boolean door = z > 0 && Math.abs(x) < 3 && y < 5 && y >= 0;
        if (y < 0) {
            for (int i = 0; i < 4 && y == -1; i++) {                // the pools lie flush with the floor
                double b = Math.PI / 2 * i + 0.8, d = Math.hypot(x - Math.cos(b) * 12, z - Math.sin(b) * 12);
                if (d < 2.3) return other("alexscaves:acid", Blocks.LIME_STAINED_GLASS);
                if (d < 3.4) return other("alexscaves:acidic_radrock", Blocks.LIME_TERRACOTTA);
            }
            if (y < -1 || r > WALL + 1) return rock(x, y, z);
            return r % 7 < 1 ? other("alexscaves:radrock_chiseled", Blocks.CHISELED_DEEPSLATE) : other("alexscaves:radrock_bricks", Blocks.MUD_BRICKS);
        }
        if (y >= ROOF || r > WALL + 0.4 && !door) return y > ROOF + 3 ? null : y >= ROOF && r < WALL && Math.floorMod(x, 7) == 0 && Math.floorMod(z, 7) == 0 ? other("alexscaves:radon_lamp_lime", Blocks.VERDANT_FROGLIGHT) : rock(x, y, z);
        int drum = (int) Math.round(a / (Math.PI / 5));
        if (y < 1 + Math.floorMod(drum, 2) && !door && r > 17 && Math.hypot(x - Math.cos(drum * Math.PI / 5 + 0.2) * 18.5, z - Math.sin(drum * Math.PI / 5 + 0.2) * 18.5) < 0.75) return other("alexscaves:waste_drum", Blocks.YELLOW_TERRACOTTA);
        return lit(x, y, z, 5, 15);
    }
}
