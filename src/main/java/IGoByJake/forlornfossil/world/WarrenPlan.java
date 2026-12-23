package IGoByJake.forlornfossil.world;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.block.CairnBlock;
import IGoByJake.forlornfossil.cairnfang.Cairnfang;
import IGoByJake.forlornfossil.cairnfang.Cairnling;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;

/**
 * Cairnfang's den, as offsets from the middle of its floor: a round cave whose walls lean in to a ragged hole in the
 * roof, trodden earth, six cairns over the wolves buried there, old ribs along the wall and cold light on chains.
 * The way in is on the south side.
 */
public final class DenPlan {
    public static final int OUT = 28, DEEP = -4, TOP = 17;
    /** The six cairns: x, z. */
    public static final int[][] CAIRNS = {{13, 0}, {6, -11}, {-7, -11}, {-13, 0}, {-7, 11}, {7, 11}};
    /** Whale-size ribs against the wall: the angle they stand at, in degrees from east. */
    private static final int[] RIBS = {25, 48, 132, 155, 205, 228, 312, 335};

    private DenPlan() {
    }

    private static int roll(int x, int y, int z) {
        int h = x * 73428767 ^ y * 912931 ^ z * 42317861;
        h = (h ^ h >>> 13) * 1274126177;
        return (h >>> 16) % 100;
    }

    private static double wave(double a, double y) {
        return Math.sin(a * 5 + y * 0.35) * 0.7 + Math.sin(a * 11 - y * 0.6 + 1.3) * 0.5;
    }

    /** How far the open space reaches at this height, this way round. */
    private static double inner(double angle, int y) {
        return 22.6 - (y <= 3 ? 0 : 12.2 * Math.pow((y - 3) / 13.0, 1.7)) + wave(angle, y);
    }

    /** Null: leave what is there. */
    @Nullable
    public static BlockState at(int x, int y, int z) {
        double r = Math.sqrt(x * x + z * z), a = Math.atan2(z, x);
        if (y < DEEP || y > TOP) return null;
        int roll = roll(x, y, z);
        if (y < 0) {
            if (r > OUT - 1) return null;
            if (y < -1) return rock(roll);
            double path = Math.sin(x * 0.31 + 0.7) + Math.cos(z * 0.27) + (roll - 50) * 0.01;
            if (r > 21) return rock(roll);
            return (path > 0.9 ? Blocks.COARSE_DIRT : path > 0 ? Blocks.SOUL_SOIL : path > -0.7 ? Blocks.ROOTED_DIRT : roll < 60 ? Blocks.GRAVEL : Blocks.TUFF).defaultBlockState();
        }
        boolean gate = z > 0 && Math.abs(x) <= 2 && y <= (Math.abs(x) == 2 ? 3 : 4);
        double in = inner(a, y), out = Math.max(in + 3.4, 26.5 - y * 0.55);
        if (r > out) return gate && r < OUT ? Blocks.AIR.defaultBlockState() : null;
        if (r > in) {
            if (gate) return Blocks.AIR.defaultBlockState();
            if (y == TOP && roll < 55) return Blocks.AIR.defaultBlockState();
            if (Math.abs(x) <= 4 && z > 0 && y <= 6) return Blocks.MOSSY_COBBLESTONE.defaultBlockState();
            return rock(roll);
        }
        for (int[] c : CAIRNS) {
            BlockState s = mound(x - c[0], y, z - c[1]);
            if (s != null) return s;
        }
        for (int deg : RIBS) {                                     // ribs follow the wall up and lean in over the floor
            double b = Math.toRadians(deg), rr = inner(b, y) - 1.2 - y * 0.12;
            if (y < 11 && Math.abs(x - Math.cos(b) * rr) < 0.75 && Math.abs(z - Math.sin(b) * rr) < 0.75) return Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, net.minecraft.core.Direction.Axis.Y);
        }
        for (int i = 0; i < 9; i++) {                              // lanterns on chains
            double b = Math.PI * 2 * (i + 0.5) / 9;
            int lx = (int) Math.round(Math.cos(b) * 15.5), lz = (int) Math.round(Math.sin(b) * 15.5), low = 5 + i % 3;
            if (x == lx && z == lz && y >= low) return y == low ? Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true) : Blocks.CHAIN.defaultBlockState();
        }
        for (int i = 0; i < 14; i++) {                             // and some set down among the rubble
            double b = Math.PI * 2 * (i + 0.25) / 14;
            if (y == 0 && x == (int) Math.round(Math.cos(b) * 20) && z == (int) Math.round(Math.sin(b) * 20)) return Blocks.SOUL_LANTERN.defaultBlockState();
        }
        if (y == 0 && r > 20.6 && roll < 45 && !(z > 0 && Math.abs(x) < 4)) return (roll < 25 ? Blocks.COBBLESTONE : Blocks.MOSSY_COBBLESTONE).defaultBlockState();
        return Blocks.AIR.defaultBlockState();
    }

    /** One cairn: a heap of fieldstone with the stacked stones on top, where the ember sits. */
    @Nullable
    private static BlockState mound(int x, int y, int z) {
        int d = Math.abs(x) + Math.abs(z), far = Math.max(Math.abs(x), Math.abs(z));
        if (y == 0 && far <= 1 || y == 1 && d <= 1 - (roll(x, 7, z) < 30 && d > 0 ? 1 : 0)) return (roll(x, y, z) < 45 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE).defaultBlockState();
        return y == 2 && d == 0 ? ForlornFossil.CAIRN.get().defaultBlockState().setValue(CairnBlock.EMBER, false) : null;
    }

    private static BlockState rock(int roll) {
        return (roll < 40 ? Blocks.TUFF : roll < 62 ? Blocks.STONE : roll < 78 ? Blocks.ANDESITE : roll < 90 ? Blocks.COBBLED_DEEPSLATE : Blocks.MOSSY_COBBLESTONE).defaultBlockState();
    }

    /** Builds it round this point, gives it its own air, and lays Cairnfang to sleep in the middle. */
    public static int build(ServerLevel level, BlockPos centre) {
        level.getEntitiesOfClass(Cairnfang.class, new AABB(centre).inflate(60)).forEach(Entity::discard);
        level.getEntitiesOfClass(Cairnling.class, new AABB(centre).inflate(60)).forEach(Entity::discard);
        int set = 0;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = DEEP; y <= TOP; y++) for (int x = -OUT; x <= OUT; x++) for (int z = -OUT; z <= OUT; z++) {
            BlockState s = at(x, y, z);
            if (s != null && level.setBlock(p.setWithOffset(centre, x, y, z), s, Block.UPDATE_CLIENTS)) set++;
        }
        CrustPlan.colour(level, centre, "cairn_den");
        Cairnfang.lay(level, centre);
        return set;
    }
}
