package IGoByJake.forlornfossil.glacio;

import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.world.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** A hollow at the end of a glacier: cliffs of blue ice round trodden snow, and older ribs than anyone's sticking out of it. */
public final class FrozenPass extends Arena {
    public FrozenPass() {
        super("pass", 32, -4, 20, "frozen_pass");
    }

    @Override
    public PhasedBoss lay(ServerLevelAccessor level, BlockPos centre) {
        return Tuskfall.lay(level, centre);
    }

    private static BlockState ice(int x, int y, int z) {
        double seam = Math.abs(wave(x, y * 2.2, z, 8));
        if (seam < 0.03) return Blocks.SEA_LANTERN.defaultBlockState();
        return (seam < 0.16 ? Blocks.BLUE_ICE : roll(x, y, z) < 12 ? Blocks.SNOW_BLOCK : Blocks.PACKED_ICE).defaultBlockState();
    }

    @Override
    public BlockState at(int x, int y, int z) {
        double r = Math.sqrt(x * x + z * z), a = Math.atan2(z, x);
        if (r > out - 0.5) return null;
        if (y < 0) {
            if (y < -1) return other("ad_astra:permafrost", Blocks.PACKED_ICE);
            if (r > 25.5) return ice(x, y, z);
            double drift = wave(x, 0, z, 6);
            return drift < -0.42 ? other("ad_astra:permafrost", Blocks.LIGHT_BLUE_TERRACOTTA) : drift > 0.55 ? Blocks.CLAY.defaultBlockState() : Blocks.SNOW_BLOCK.defaultBlockState();
        }
        boolean gap = z > 0 && Math.abs(x) < 4;
        for (int i = 0; i < 7; i++) {                              // the ribs
            double b = Math.PI * 2 * (i + 0.35) / 7, in = 24.6 - 3.4 * Math.sin(Math.min(1, y / 11.0) * Math.PI * 0.62), dx = x - Math.cos(b) * in, dz = z - Math.sin(b) * in;
            if (!gap && y <= 8 + i % 3 * 2 && Math.hypot(dx, dz) < 1.25 - y * 0.055) return Blocks.BONE_BLOCK.defaultBlockState();
        }
        double cliff = 26 + 1.5 * wave(x, 0, z, 6) + 0.7 * Math.sin(a * 9);
        if (!gap && r > cliff - y * 0.05 && y < 7 + 5 * wave(x, 2, z, 9) + (r - 26) * 1.1) return y > 5 + 5 * wave(x, 2, z, 9) + (r - 26) * 1.1 ? Blocks.SNOW_BLOCK.defaultBlockState() : ice(x, y, z);
        if (y == 0 && r > 15 && wave(x, 0, z, 5) > 0.2) return Blocks.SNOW.defaultBlockState().setValue(net.minecraft.world.level.block.SnowLayerBlock.LAYERS, 1 + (int) Math.min(3, (wave(x, 0, z, 5) - 0.2) * 6));
        return lit(x, y, z, 8, 5);
    }
}
