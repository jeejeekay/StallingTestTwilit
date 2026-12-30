package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.caves.ChasmField;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Build-only: Glacio's abyssal chasms: open from end to end, no water beside a hole, nothing left standing, nothing hanging over them. */
final class ChasmTest {
    private static final List<BlockPos> ALL = new ArrayList<>();

    private ChasmTest() {
    }

    static void steps() {
        SelfTest.step("glacio: where the chasms are", 0, () -> {
            ServerLevel l = HomeTest.world(SelfTest.level.getServer(), "glacio");
            int in = 0, all = 0;
            Map<Long, double[]> best = new TreeMap<>();
            for (int x = -2112; x < 2112; x += 16) for (int z = -2112; z < 2112; z += 16) {
                double s = ChasmField.inside(l, x, z);
                all++;
                if (s > 0) in++;
                double[] b = best.computeIfAbsent((long) Math.floorDiv(x, 704) << 32 | Math.floorDiv(z, 704) & 0xFFFFFFFFL, c -> new double[3]);
                if (s > b[0]) {
                    b[0] = s;
                    b[1] = x;
                    b[2] = z;
                }
            }
            best.values().stream().filter(b -> b[0] > 20).forEach(b -> ALL.add(new BlockPos((int) b[1], 40, (int) b[2])));
            ALL.sort(Comparator.comparingDouble(b -> b.distSqr(BlockPos.ZERO)));
            SelfTest.check("glacio: chasms", ALL.size() > 20, ALL.size() + " in 4224 by 4224 blocks, " + String.format("%.1f %% of the land; nearest %s", 100.0 * in / all, ALL.subList(0, Math.min(4, ALL.size()))));
            var source = l.getChunkSource().getGenerator().getBiomeSource();
            var sampler = l.getChunkSource().randomState().sampler();
            int wrong = 0, seen = 0;
            for (int x = -2112; x < 2112; x += 44) for (int z = -2112; z < 2112; z += 44) for (int y : new int[]{-40, 20, 70}) {
                double s = ChasmField.inside(l, x & ~3, z & ~3);
                boolean is = source.getNoiseBiome(x >> 2, y >> 2, z >> 2, sampler).is(new ResourceLocation("alexscaves", "abyssal_chasm"));
                seen++;
                if (is != s > -ChasmField.LIP) wrong++;
            }
            SelfTest.check("glacio: the biome lies where the chasm does", wrong == 0, wrong + " of " + seen + " places wrong");
        }, () -> true);
        for (int n = 0; n < 2; n++) {
            int k = n;
            SelfTest.step("glacio: chasm " + (k + 1) + ", made", 400, () -> HomeTest.fetch(HomeTest.world(SelfTest.level.getServer(), "glacio"), ALL.get(k), 15), () -> SelfTest.waited > 100);
            SelfTest.step("glacio: chasm " + (k + 1), 0, () -> looks(k), () -> true);
        }
    }

    private static void looks(int k) {
        ServerLevel l = HomeTest.world(SelfTest.level.getServer(), "glacio");
        BlockPos c = ALL.get(k);
        int in = 0, sky = 0, wet = 0, leaks = 0, hanging = 0, deep = 0, low = 400, falls = 0;
        BlockPos rim = null, water = null;
        double rimAt = 1.0E9;
        StringBuilder where = new StringBuilder();
        Map<String, Integer> over = new TreeMap<>();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(), q = new BlockPos.MutableBlockPos();
        for (int x = c.getX() - 220; x <= c.getX() + 220; x++) for (int z = c.getZ() - 220; z <= c.getZ() + 220; z++) {
            double s = ChasmField.inside(l, x, z);
            if (s <= -4) {
                if (s > -9 && Math.hypot(x - c.getX(), z - c.getZ()) < rimAt) {
                    rimAt = Math.hypot(x - c.getX(), z - c.getZ());
                    rim = new BlockPos(x, l.getHeight(Heightmap.Types.WORLD_SURFACE, x, z), z);
                }
                continue;
            }
            if (s <= 0) continue;
            in++;
            int top = l.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, bed = l.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z) - 1;
            boolean is = s > 24;
            if (is) {
                deep++;
                if (top == 40) sky++;
                else over.merge(l.getBlockState(p.set(x, top, z)).getBlock().getDescriptionId() + (top > 40 ? " over" : " under"), 1, Integer::sum);
                if (l.getFluidState(p.set(x, 40, z)).isSource()) wet++;
                low = Math.min(low, bed);
            }
            for (int y = 41; y > -60; y--) {
                BlockState b = l.getBlockState(p.set(x, y, z));
                if (b.getFluidState().isEmpty() || !b.getFluidState().is(net.minecraft.tags.FluidTags.WATER)) continue;
                if (!b.getFluidState().isSource()) falls++;
                for (Direction d : Direction.values()) if (d != Direction.UP && l.getBlockState(q.setWithOffset(p, d)).isAir()) {
                    if (leaks++ < 6) where.append(' ').append(x).append(' ').append(y).append(' ').append(z);
                    break;
                }
            }
            for (int y = 41; y < top; y++) if (l.getBlockState(p.set(x, y, z)).isAir() && !l.getBlockState(q.set(x, y + 1, z)).isAir()) {
                hanging++;
                over.merge(l.getBlockState(q).getBlock().getDescriptionId() + " hanging", 1, Integer::sum);
            }
        }
        SelfTest.check("glacio: chasm " + (k + 1) + " is open", sky > deep * 0.985 && wet > deep * 0.985, in + " columns, of the " + deep + " in the deep " + sky + " under the sky and " + wet + " with water, floor down to " + low + ", in the way " + over);
        SelfTest.check("glacio: chasm " + (k + 1) + ", no water beside a hole", leaks < 12 && falls < 40, leaks + " blocks," + where + "; running " + falls);
        SelfTest.check("glacio: chasm " + (k + 1) + ", little hangs over it", hanging < in / 100, hanging + "");
        var names = l.registryAccess().registryOrThrow(Registries.STRUCTURE);
        Map<String, Integer> built = new TreeMap<>();
        for (int x = -14; x <= 14; x++) for (int z = -14; z <= 14; z++) {
            var chunk = l.getChunk((c.getX() >> 4) + x, (c.getZ() >> 4) + z, ChunkStatus.STRUCTURE_STARTS);
            for (var e : chunk.getAllStarts().entrySet()) if (e.getValue().isValid() && ChasmField.touches(l.getChunkSource().randomState(), e.getValue().getBoundingBox())) built.merge(names.getKey(e.getKey()).toString(), 1, Integer::sum);
        }
        SelfTest.check("glacio: chasm " + (k + 1) + ", only its own buildings", built.keySet().stream().allMatch(n -> n.contains("abyssal")), built.toString());
        double wide = 0;
        int across = 0;
        for (int a = 0; a < 180; a += 5) {
            int n = 0;
            for (int d = -130; d <= 130; d++) if (l.getFluidState(p.set(c.getX() + (int) Math.round(Math.cos(Math.toRadians(a)) * d), 40, c.getZ() + (int) Math.round(Math.sin(Math.toRadians(a)) * d))).isSource()) n++;
            across = across == 0 ? n : Math.min(across, n);
            wide = Math.max(wide, n);
        }
        SelfTest.check("glacio: chasm " + (k + 1) + ", how large", across > 40, across + " blocks of water across, " + (int) wide + " along (261 looked at)");
        HomeTest.FOUND.put("chasm" + k, new BlockPos(c.getX(), 41, c.getZ()));
        if (rim != null) HomeTest.FOUND.put("chasmrim" + k, rim);
    }
}
