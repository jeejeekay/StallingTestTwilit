package IGoByJake.forlornfossil.venus;

import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.world.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** A round pit in the Toxic Caves with smooth walls and a flat lid, because something runs over all of it. Drums of something stand about in it. They do not like to be knocked. */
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

    /** Where the drums stand, and how many on top of each other. */
    private static final Vec3[] DRUMS = new Vec3[9];

    static {
        for (int i = 0; i < DRUMS.length; i++) {
            double a = Math.PI * 2 * (i + 0.25) / DRUMS.length, r = i % 3 == 1 ? 9.5 : i % 3 == 2 ? 14 : 18;
            DRUMS[i] = new Vec3(Math.round(Math.cos(a) * r), i % 3 == 0 ? 2 : 1, Math.round(Math.sin(a) * r));
        }
    }

    public static BlockState drum() {
        return other("alexscaves:waste_drum", Blocks.YELLOW_TERRACOTTA);
    }

    /** The floor where acid has been over it. */
    static BlockState wet() {
        return other("alexscaves:acidic_radrock", Blocks.LIME_TERRACOTTA);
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
            if (y < -1 || r > WALL + 1) return rock(x, y, z);
            return r % 7 < 1 ? other("alexscaves:radrock_chiseled", Blocks.CHISELED_DEEPSLATE) : other("alexscaves:radrock_bricks", Blocks.MUD_BRICKS);
        }
        if (y >= ROOF || r > WALL + 0.4 && !door) return y > ROOF + 3 ? null : y >= ROOF && r < WALL && Math.floorMod(x, 7) == 0 && Math.floorMod(z, 7) == 0 ? other("alexscaves:radon_lamp_lime", Blocks.VERDANT_FROGLIGHT) : rock(x, y, z);
        if (!door) for (Vec3 d : DRUMS) if (x == (int) d.x && z == (int) d.z && y < d.y) return drum();
        return lit(x, y, z, 5, 15);
    }
}
