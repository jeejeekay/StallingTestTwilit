package IGoByJake.forlornfossil.mercury;

import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.world.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** A hall in the galena. Six spires of neodymium stand in it, red and blue by turns, and six plates of it are set in the wall behind the gaps. */
public final class LodeYard extends Arena {
    private static final int ROOF = 15;
    public static final int SPIRES = 6, TALL = 4;
    /** How far out the spires stand, and the wall. */
    public static final double RING = 11, WALL = 22;

    public LodeYard() {
        super("lodeyard", 28, -4, ROOF + 4, "lode_yard");
    }

    @Override
    public PhasedBoss lay(ServerLevelAccessor level, BlockPos centre) {
        return Ram.lay(level, centre);
    }

    @Override
    protected BlockState litter() {
        return other("alexscaves:metal_swarf", Blocks.RAW_IRON_BLOCK);
    }

    // ------------------------------------------------------------------ where the poles are, for those who run into them

    private static double angle(int i) {
        return Math.PI / 3 * i + Math.PI / 6;
    }

    private static Vec3 spire(int i) {
        return new Vec3(Math.round(Math.cos(angle(i)) * RING), 0, Math.round(Math.sin(angle(i)) * RING));
    }

    /** Standing on top of this one. */
    public static Vec3 top(Vec3 middle, int i) {
        return middle.add(spire(i)).add(0, TALL, 0);
    }

    /** What a spot (measured from the middle) runs into: 1 the red pole, -1 the blue, 0 neither. */
    public static int pole(Vec3 at) {
        for (int i = 0; i < SPIRES; i++) if (at.subtract(spire(i)).horizontalDistance() < 2) return i % 2 == 0 ? 1 : -1;
        return at.horizontalDistance() < WALL - 1 ? 0 : plate(Math.atan2(at.z, at.x));
    }

    /** Which way it throws you off, if you have run into it there. */
    public static Vec3 off(Vec3 at) {
        for (int i = 0; i < SPIRES; i++) {
            Vec3 d = at.subtract(spire(i)).multiply(1, 0, 1);
            if (d.length() < 4) return d.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : d.normalize();
        }
        return at.multiply(-1, 0, -1).normalize();
    }

    private static int plate(double a) {
        double part = a / (Math.PI / 3);
        int i = (int) Math.round(part);
        return Math.abs(part - i) > 0.23 ? 0 : Math.floorMod(i, 2) == 0 ? -1 : 1;
    }

    /** The nearest place to this that is not in a spire. */
    public static Vec3 beside(Vec3 middle, Vec3 at) {
        for (int i = 0; i < SPIRES; i++) {
            Vec3 s = middle.add(spire(i)), d = at.subtract(s).multiply(1, 0, 1);
            if (d.length() < 3) return new Vec3(s.x, at.y, s.z).add((d.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : d.normalize()).scale(3));
        }
        return at;
    }

    // ------------------------------------------------------------------ blocks

    private static BlockState galena(int x, int y, int z) {
        return roll(x, y / 2, z) < 10 ? other("alexscaves:packed_galena", Blocks.TUFF) : other("alexscaves:galena", Blocks.DEEPSLATE);
    }

    private static BlockState block(int colour) {
        return colour > 0 ? other("alexscaves:block_of_scarlet_neodymium", Blocks.RED_CONCRETE) : other("alexscaves:block_of_azure_neodymium", Blocks.BLUE_CONCRETE);
    }

    @Override
    public BlockState at(int x, int y, int z) {
        double r = Math.sqrt(x * x + z * z), a = Math.atan2(z, x), wall = WALL + 0.9;
        if (r > out - 0.5) return null;
        double top = ROOF - Math.pow(r / 25, 4) * 7;
        if (y > top + 4) return null;
        boolean door = z > 0 && Math.abs(x) < 3 && y < 5 && y >= 0;
        if (y < 0) {
            if (y < -1 || r > 23.5) return galena(x, y, z);
            for (int i = 0; i < SPIRES; i++) if (Math.hypot(x - spire(i).x, z - spire(i).z) < 2.7) return other("alexscaves:galena_pillar", Blocks.POLISHED_DEEPSLATE);
            return r > 20 ? galena(x, y, z) : other("alexscaves:galena_bricks", Blocks.DEEPSLATE_BRICKS);
        }
        if (y > top || r > wall && !door) {
            int p = plate(a);
            if (y <= 4 && r < wall + 1.6 && p != 0) return y == 4 ? other("alexscaves:galena_bricks", Blocks.DEEPSLATE_BRICKS) : block(p);
            return galena(x, y, z);
        }
        for (int i = 0; i < SPIRES; i++) {
            int dx = Math.abs(x - (int) spire(i).x), dz = Math.abs(z - (int) spire(i).z);
            if (y < TALL && dx + dz <= 1) return block(i % 2 == 0 ? 1 : -1);
        }
        return lit(x, y, z, 5, 15);
    }
}
