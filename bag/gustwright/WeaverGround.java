package IGoByJake.forlornfossil.mars;

import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.world.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/** A dry basin with a nest in it the size of a house: woven poles all the way round, wool and straw between them, sand drifted up against the outside. */
public final class WeaverGround extends Arena {
    public WeaverGround() {
        super("nest", 28, -5, 14, "weaver_ground");
    }

    @Override
    public PhasedBoss lay(ServerLevelAccessor level, BlockPos centre) {
        return Gustwright.lay(level, centre);
    }

    @Override
    public BlockState at(int x, int y, int z) {
        double r = Math.sqrt(x * x + z * z), a = Math.atan2(z, x);
        if (r > out - 0.5) return null;
        BlockState sand = other("ad_astra:mars_sand", Blocks.RED_SAND);
        if (y < 0) {
            if (y < -1) return other("ad_astra:mars_stone", Blocks.RED_SANDSTONE);
            double woven = Math.floorMod((int) Math.round(r * 0.9 + a * 4), 6);
            if (r < 6.5) return woven < 2 ? Blocks.HAY_BLOCK.defaultBlockState() : woven < 4 ? Blocks.PACKED_MUD.defaultBlockState() : Blocks.YELLOW_TERRACOTTA.defaultBlockState();
            return wave(x, 0, z, 5) > 0.35 ? Blocks.SMOOTH_RED_SANDSTONE.defaultBlockState() : sand;
        }
        boolean gap = z > 0 && Math.abs(x) < 3;
        // the woven rim: strands that go over and under each other
        double h = 5.5 + Math.sin(a * 5) * 1.6;
        for (int k = 0; k < 4 && !gap; k++) {
            double strand = 1.2 + k * 1.5 + 0.9 * Math.sin(a * 9 + k * 1.57), ring = 22.6 + (k % 2 == 0 ? 0.8 : -0.8) * Math.cos(a * 9 + k * 1.57) + y * 0.22;
            if (Math.abs(y - strand) < 0.75 && Math.abs(r - ring) < 1.0) {
                Direction.Axis way = Math.abs(x) > Math.abs(z) ? Direction.Axis.Z : Direction.Axis.X;
                return k % 2 == 0 ? Blocks.STRIPPED_ACACIA_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, way) : k == 1 ? Blocks.HAY_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, way) : Blocks.ORANGE_WOOL.defaultBlockState();
            }
        }
        if (!gap && Math.floorMod((int) Math.round(Math.toDegrees(a)), 24) < 2 && r > 22.4 && r < 24.6 && y < h + 3) return Blocks.ACACIA_LOG.defaultBlockState();
        if (!gap && r > 24 && y < (r - 23.4) * 0.9 + wave(x, 0, z, 6)) return sand;
        if (y == 0 && r > 19.5 && roll(x, y, z) < 20 && !gap) return roll(x, 3, z) < 50 ? Blocks.HAY_BLOCK.defaultBlockState() : Blocks.WHITE_WOOL.defaultBlockState();
        return air();
    }
}
