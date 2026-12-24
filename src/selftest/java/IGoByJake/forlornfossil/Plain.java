package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.moon.CrescentRay;
import IGoByJake.forlornfossil.world.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Build-only: a piece of the Moon's plains with low waves in it, and one of those rays going by. */
public final class Plain extends Arena {
    public Plain() {
        super("plain", 34, -3, 22, "still_crater");
    }

    @Override
    public BlockState at(int x, int y, int z) {
        if (x * x + z * z > out * out) return null;
        int top = x * x + z * z < 400 ? 0 : (int) Math.round(wave(x, 0, z, 9) * 1.4);
        if (y >= top) return air();
        return roll(x, y, z) < 12 ? Blocks.SMOOTH_BASALT.defaultBlockState() : other("ad_astra:moon_sand", Blocks.LIGHT_GRAY_CONCRETE_POWDER);
    }

    @Override
    public PhasedBoss lay(ServerLevelAccessor level, BlockPos centre) {
        CrescentRay ray = ForlornFossil.CRESCENT_RAY.get().create(level.getLevel());
        ray.moveTo(centre.getX() + 0.5, centre.getY() + 9, centre.getZ() + 0.5, 0, 0);
        level.addFreshEntity(ray);
        return ray;
    }
}
