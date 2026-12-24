package IGoByJake.forlornfossil.mercury;

import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.world.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** A hall in the galena. One spire of red magnet stands in the middle of it, and six plates are set in the wall all round, red and blue turn about: the real thing, out of the Magnetic Caves. */
public final class LodeYard extends Arena {
    private static final int ROOF = 15;
    /** How high the spire is, how far out its foot reaches, and how far out the wall is. */
    public static final int TALL = 5;
    public static final double SPIRE = 2.6, WALL = 22;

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

    /** Standing on top of the spire. */
    public static Vec3 top(Vec3 middle) {
        return middle.add(0, TALL, 0);
    }

    /** What a spot (measured from the middle) runs into: 1 the spire, -1 the wall, 0 nothing. */
    public static int pole(Vec3 at) {
        double r = at.horizontalDistance();
        return r < SPIRE ? 1 : r < WALL - 1.2 ? 0 : -1;
    }

    /** Which way it throws you off, if you have run into it there. */
    public static Vec3 off(Vec3 at) {
        Vec3 d = at.multiply(1, 0, 1);
        return (d.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : d.normalize()).scale(d.length() < WALL / 2 ? 1 : -1);
    }

    /** Six stretches of the wall are magnet, a red one and a blue one turn about: 1, -1, or 0 for the rock between. */
    private static int plate(double a) {
        double part = a / (Math.PI / 3);
        return Math.abs(part - Math.round(part)) < 0.36 ? Math.floorMod(Math.round(part), 2) == 0 ? 1 : -1 : 0;
    }

    /** Where someone going this way from here (measured from the middle) comes to the wall; if the spire is in the way, that. */
    public static Vec3 line(Vec3 from, Vec3 way) {
        from = from.multiply(1, 0, 1);
        double along = -from.dot(way), near = from.lengthSqr() - along * along, foot = SPIRE + 0.6;
        if (along > 0 && near < foot * foot) return from.add(way.scale(Math.max(0, along - Math.sqrt(foot * foot - near))));
        return from.add(way.scale(along + Math.sqrt(Math.max(0, (WALL - 1.4) * (WALL - 1.4) - near))));
    }

    /** The nearest place to this that is not in the spire. */
    public static Vec3 beside(Vec3 middle, Vec3 at) {
        Vec3 d = at.subtract(middle).multiply(1, 0, 1);
        return d.length() > SPIRE + 1.6 ? at : middle.add((d.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : d.normalize()).scale(SPIRE + 1.6)).add(0, at.y - middle.y, 0);
    }

    // ------------------------------------------------------------------ blocks

    private static BlockState galena(int x, int y, int z) {
        return roll(x, y / 2, z) < 10 ? other("alexscaves:packed_galena", Blocks.TUFF) : other("alexscaves:galena", Blocks.DEEPSLATE);
    }

    /** What a pole is set in: galena with the light of it in the cracks. */
    private static BlockState edge(int colour) {
        return colour > 0 ? other("alexscaves:energized_galena_scarlet", Blocks.RED_TERRACOTTA) : other("alexscaves:energized_galena_azure", Blocks.BLUE_TERRACOTTA);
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
            if (r < 4.6 || r > 11 && r < 12.2) return other("alexscaves:galena_pillar", Blocks.POLISHED_DEEPSLATE);
            return r > 20 ? galena(x, y, z) : other("alexscaves:galena_bricks", Blocks.DEEPSLATE_BRICKS);
        }
        if (y > top || r > wall && !door) {
            int p = plate(a);
            if (y <= 5 && r < wall + 1.6 && p != 0) return y == 5 || y == 0 ? edge(p) : Math.floorMod((int) Math.round(a * WALL), 6) == 0 ? edge(p) : block(p);
            return galena(x, y, z);
        }
        int dx = Math.abs(x), dz = Math.abs(z);
        if (y < TALL && dx <= 1 && dz <= 1 || y < 2 && dx + dz <= 3 && Math.max(dx, dz) <= 2) return y >= TALL - 1 || dx + dz > 2 || y == 0 ? edge(1) : block(1);
        return lit(x, y, z, 4, 15);
    }
}
