package IGoByJake.forlornfossil.world;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.block.BoneGateBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The Hollow Gearworks, block by block, as offsets from the altar in the middle of its floor. A round, domed hall:
 * two rails round the wall joined by four ramps, four pillars with rails of their own, one gate to the south.
 */
public final class ArenaPlan {
    public static final int RADIUS = 22, WALL = 4, LOW = 1, HIGH = 6, DOOR_LENGTH = 13, TOP = 19, BOTTOM = -4;
    private static final int PILLAR = 11, PILLAR_TOP = 6;
    private static Set<BlockPos> rails;

    private ArenaPlan() {
    }

    public static BoundingBox bounds(BlockPos c) {
        int out = RADIUS + WALL;
        return new BoundingBox(c.getX() - out, c.getY() + BOTTOM, c.getZ() - out, c.getX() + out, c.getY() + TOP, c.getZ() + RADIUS + DOOR_LENGTH);
    }

    static boolean inside(int x, int z) {
        return x * x + z * z <= RADIUS * RADIUS + RADIUS;
    }

    /** The wall blocks round the hall in the order a rider meets them. */
    static List<BlockPos> ring() {
        List<BlockPos> ring = new ArrayList<>();
        int x = 0, z = 0;
        while (inside(x, z)) z--;
        int sx = x, sz = z;
        Direction face = Direction.SOUTH;
        do {
            BlockPos p = new BlockPos(x, 0, z);
            if (ring.isEmpty() || !ring.get(ring.size() - 1).equals(p)) ring.add(p);
            Direction on = face.getClockWise();
            int ax = x + on.getStepX(), az = z + on.getStepZ(), ix = ax + face.getStepX(), iz = az + face.getStepZ();
            if (!inside(ix, iz)) {
                x = ix;
                z = iz;
                face = on.getOpposite();
            } else if (!inside(ax, az)) {
                x = ax;
                z = az;
            } else face = on;
        } while (x != sx || z != sz || face != Direction.SOUTH);
        return ring;
    }

    static synchronized Set<BlockPos> rails() {
        if (rails != null) return rails;
        Set<BlockPos> set = new HashSet<>();
        List<BlockPos> ring = ring();
        int n = ring.size();
        for (BlockPos p : ring) {
            set.add(p.above(LOW));
            set.add(p.above(HIGH));
        }
        for (int i = 0; i < 4; i++) {                              // two ramps climb one way round, two the other
            int start = n * (2 * i + 1) / 8, way = i % 2 == 0 ? 1 : -1;
            for (int k = 1; k < HIGH - LOW; k++) set.add(ring.get(Math.floorMod(start + way * k, n)).above(LOW + k));
        }
        for (int px = -PILLAR; px <= PILLAR; px += 2 * PILLAR) for (int pz = -PILLAR; pz <= PILLAR; pz += 2 * PILLAR)
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (x != 0 || z != 0) {
                set.add(new BlockPos(px + x, LOW, pz + z));
                set.add(new BlockPos(px + x, 4, pz + z));
            }
        return rails = set;
    }

    private static int ceiling(int x, int z) {
        double r2 = (x * x + z * z) / ((RADIUS + 0.5) * (RADIUS + 0.5));
        return 10 + (int) Math.floor(6 * Math.sqrt(Math.max(0, 1 - r2)));
    }

    /** What stands here, or null to leave what is there. */
    @Nullable
    public static BlockState at(int x, int y, int z) {
        boolean corridor = Math.abs(x) <= 1 && z > RADIUS - 1 && !inside(x, z) && z <= RADIUS + DOOR_LENGTH && y >= 2 && y <= 4;
        if (corridor) return z == RADIUS + 2 ? ForlornFossil.BONE_GATE.get().defaultBlockState().setValue(BoneGateBlock.OPEN, true) : Blocks.AIR.defaultBlockState();
        if (rails().contains(new BlockPos(x, y, z))) return ForlornFossil.GEAR_RAIL.get().defaultBlockState();
        double r = Math.sqrt(x * x + z * z);
        if (inside(x, z)) {
            int top = ceiling(x, z);
            if (y == -1 && floorLamp(Math.abs(x), Math.abs(z))) return lamp();
            if (y < 0) return y == -1 ? ForlornFossil.BONE_DUST.get().defaultBlockState() : bricks(x, y, z);
            if (x == 0 && y == 0 && z == 0) return ForlornFossil.WINDING_ALTAR.get().defaultBlockState();
            int px = Math.abs(Math.abs(x) - PILLAR), pz = Math.abs(Math.abs(z) - PILLAR);
            if (px <= 1 && pz <= 1 && y <= PILLAR_TOP) {
                if (y == PILLAR_TOP) return px + pz == 0 ? lamp() : Blocks.AIR.defaultBlockState();
                return y == 0 || y == PILLAR_TOP - 1 ? ForlornFossil.CHISELED_HOLLOWSTONE.get().defaultBlockState() : bricks(x, y, z);
            }
            if (y == 0 && Math.abs(x) <= 1 && z == RADIUS - 3) return ForlornFossil.HOLLOWSTONE_BRICKS.get().defaultBlockState();       // the step back up to the door
            if (y < top) return Blocks.AIR.defaultBlockState();
            if (y == top && (x % 7 == 0 && z % 7 == 0)) return lamp();
            return y <= top + 2 ? bricks(x, y, z) : null;
        }
        boolean passage = Math.abs(x) <= 2 && z > 0 && z <= RADIUS + DOOR_LENGTH && y >= 1 && y <= 5;
        if (r > RADIUS + WALL && !passage) return null;
        if (y > 13) return null;
        double angle = Math.toDegrees(Math.atan2(z, x));
        boolean rib = Math.abs(Math.IEEEremainder(angle, 30)) < 2.2;
        if (y == 4 && r < RADIUS + 1.8 && Math.abs(Math.IEEEremainder(angle - 15, 30)) < 1.6) return lamp();
        if (y == 8 || rib && r < RADIUS + 1.8) return ForlornFossil.CHISELED_HOLLOWSTONE.get().defaultBlockState();
        return bricks(x, y, z);
    }

    /** Two rings of lamps let into the floor. */
    private static boolean floorLamp(int x, int z) {
        return x == 7 && z == 0 || x == 0 && z == 7 || x == 5 && z == 5 || x == 16 && z == 0 || x == 0 && z == 16 || x == 15 && z == 6 || x == 6 && z == 15;
    }

    private static BlockState lamp() {
        return ForlornFossil.COG_LAMP.get().defaultBlockState();
    }

    private static BlockState bricks(int x, int y, int z) {
        int h = x * 73428767 ^ y * 912931 ^ z * 42317861;
        h = (h ^ h >>> 13) * 1274126177;
        int roll = (h >>> 16) % 100;
        return (roll < 14 ? ForlornFossil.CRACKED_HOLLOWSTONE_BRICKS : roll < 24 ? ForlornFossil.HOLLOWSTONE : ForlornFossil.HOLLOWSTONE_BRICKS).get().defaultBlockState();
    }

    /** Builds it, or only the part inside a box. Returns how many blocks were set. */
    public static int build(LevelAccessor level, BlockPos centre, @Nullable BoundingBox only) {
        BoundingBox b = bounds(centre);
        int set = 0;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = b.minX(); x <= b.maxX(); x++) for (int z = b.minZ(); z <= b.maxZ(); z++) for (int y = b.minY(); y <= b.maxY(); y++) {
            p.set(x, y, z);
            if (only != null && !only.isInside(p)) continue;
            BlockState s = at(x - centre.getX(), y - centre.getY(), z - centre.getZ());
            if (s != null && level.setBlock(p, s, Block.UPDATE_CLIENTS)) set++;
        }
        return set;
    }
}
