package IGoByJake.forlornfossil.mars;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.world.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;

/** A high round cave in the Forlorn Hollows with a floor of soft droppings, six ringing stones, and something wrapped in its own wings under the roof. */
public final class BellCave extends Arena {
    private static final int ROOF = (int) Vesper.ROOF;

    public BellCave() {
        super("bells", 28, -4, ROOF + 5, "bell_cave");
    }

    @Override
    public PhasedBoss lay(ServerLevelAccessor level, BlockPos centre) {
        return Vesper.lay(level, centre);
    }

    @Override
    protected BlockState litter() {
        return Blocks.PACKED_MUD.defaultBlockState();
    }

    private static BlockState rock(int x, int y, int z) {
        double band = wave(x, y * 1.8, z, 8);
        if (Math.abs(band - 0.3) < 0.025) return Blocks.SHROOMLIGHT.defaultBlockState();
        return band > 0.1 ? other("alexscaves:guanostone", Blocks.DRIPSTONE_BLOCK) : roll(x, y, z) < 30 ? Blocks.TUFF.defaultBlockState() : other("ad_astra:mars_stone", Blocks.BROWN_TERRACOTTA);
    }

    private static double roof(int x, int z) {
        double r = Math.sqrt(x * x + z * z);
        return ROOF + 1.2 - Math.pow(r / 25, 4) * 9 + wave(x, 0, z, 4) * 0.9;
    }

    @Override
    public BlockState at(int x, int y, int z) {
        double r = Math.sqrt(x * x + z * z), a = Math.atan2(z, x);
        if (r > out - 0.5) return null;
        if (y < 0) {
            if (y < -1 || r > 24) return rock(x, y, z);
            double soft = wave(x, 0, z, 5);
            return soft > 0.1 ? Blocks.PACKED_MUD.defaultBlockState() : soft > -0.4 ? Blocks.COARSE_DIRT.defaultBlockState() : rock(x, y, z);
        }
        boolean gate = z > 0 && Math.abs(x) <= 2 && y <= 3;
        double roof = roof(x, z);
        if (y > roof || r > 24 + wave(x, y, z, 5)) return gate ? air() : y > roof + 4 ? null : rock(x, y, z);
        for (int i = 0; i < 6; i++) {                              // the bells, each on its own stone
            double b = Math.PI * 2 * (i + 0.5) / 6;
            int px = (int) Math.round(Math.cos(b) * 15), pz = (int) Math.round(Math.sin(b) * 15);
            if (x == px && z == pz && y <= 1) return y == 0 ? Blocks.CHISELED_DEEPSLATE.defaultBlockState() : ForlornFossil.DUSK_BELL.get().defaultBlockState();
        }
        int roll = roll(x, 0, z);
        if (r > 6 && roll < 5 && y > roof - 1 - roll % 3) {
            int down = (int) Math.ceil(roof - 1 - y);
            boolean tip = y - 1 <= roof - 1 - roll % 3;
            return Blocks.POINTED_DRIPSTONE.defaultBlockState().setValue(PointedDripstoneBlock.TIP_DIRECTION, Direction.DOWN)
                    .setValue(PointedDripstoneBlock.THICKNESS, tip ? net.minecraft.world.level.block.state.properties.DripstoneThickness.TIP : down < 1 ? net.minecraft.world.level.block.state.properties.DripstoneThickness.BASE : net.minecraft.world.level.block.state.properties.DripstoneThickness.MIDDLE);
        }
        if (y == 0 && r > 20.5 && roll < 18 && !(z > 0 && Math.abs(x) < 5)) return rock(x, 3, z);
        return lit(x, y, z, 6, 9);
    }
}
