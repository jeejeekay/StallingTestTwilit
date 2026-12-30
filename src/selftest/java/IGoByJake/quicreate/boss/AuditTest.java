package IGoByJake.quicreate.boss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** Build-only: looks over the land of every planet for what does not belong: fluid beside a hole, lumps in the air, the Overworld's blocks, how hollow it is. */
final class AuditTest {
    private AuditTest() {
    }

    static void steps() {
        for (String planet : new String[]{"mercury", "venus"}) for (int a = 0; a < 3; a++) {
            int n = a;
            BlockPos c = new BlockPos(new int[]{1200, -1700, 300}[a], 0, new int[]{900, 1500, -2100}[a]);
            SelfTest.step("audit " + planet + " " + n + " made", 200, () -> HomeTest.fetch(HomeTest.world(SelfTest.level.getServer(), planet), c, 8), () -> SelfTest.waited > 20);
            SelfTest.step("audit " + planet + " " + n, 0, () -> { look(planet, n, c); HomeTest.leave(HomeTest.world(SelfTest.level.getServer(), planet), c, 8); }, () -> true);
        }
    }

    /** Where one block of the Overworld lies, and whether the roofs of the caves follow the edge of their biome. */
    private static void roofs(String planet, int n, BlockPos c) {
        ServerLevel l = HomeTest.world(SelfTest.level.getServer(), planet);
        Map<String, Integer> stone = new TreeMap<>();
        int roofs = 0, edge = 0, r = 104;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(), q = new BlockPos.MutableBlockPos();
        Map<Integer, Integer> heights = new TreeMap<>();
        for (int x = c.getX() - r; x <= c.getX() + r; x++) for (int z = c.getZ() - r; z <= c.getZ() + r; z++) {
            int top = l.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
            for (int y = l.getMinBuildHeight(); y < top; y++) {
                BlockState b = l.getBlockState(p.set(x, y, z));
                if (b.is(net.minecraft.world.level.block.Blocks.STONE)) stone.merge(l.getBiome(p).unwrapKey().map(k -> k.location().getPath()).orElse("") + " y" + Math.floorDiv(y, 16) * 16 + (IGoByJake.quicreate.caves.ChasmField.inside(l, x, z) > -8 ? " chasm" : ""), 1, Integer::sum);
                if (y > 1 && b.canOcclude()) {
                    boolean high = true;
                    for (int d = 1; d <= 12 && high; d++) high = l.getBlockState(q.set(x, y - d, z)).isAir();
                    if (!high) continue;
                    roofs++;
                    heights.merge(Math.floorDiv(y, 4) * 4, 1, Integer::sum);
                    if (!l.getBiome(p).is(l.getBiome(q.set(x, y - 2, z)).unwrapKey().orElseThrow()) || !l.getBiome(q.set(x, y + 2, z)).is(l.getBiome(p).unwrapKey().orElseThrow())) edge++;
                }
            }
        }
        StringBuilder built = new StringBuilder();
        var names = l.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE);
        for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) for (var e : l.getChunk((c.getX() >> 4) + x, (c.getZ() >> 4) + z).getAllStarts().entrySet()) if (e.getValue().isValid()) built.append(' ').append(names.getKey(e.getKey()).getPath());
        SelfTest.check("audit " + planet + " " + n + " stone lies", true, stone + "; buildings" + built);
        SelfTest.check("audit " + planet + " " + n + " roofs", true, edge + " of " + roofs + " roof blocks of high caves lie on the edge of a biome; heights " + heights);
    }

    /** Every pool or stream of lava that runs: how much, how high, in which biome, and what is round where it comes from. */
    private static void lava(String planet, int n, BlockPos c) {
        ServerLevel l = HomeTest.world(SelfTest.level.getServer(), planet);
        Map<String, Integer> runs = new TreeMap<>(), springs = new TreeMap<>();
        StringBuilder at = new StringBuilder();
        int r = 104, all = 0;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(), q = new BlockPos.MutableBlockPos();
        for (int x = c.getX() - r; x <= c.getX() + r; x++) for (int z = c.getZ() - r; z <= c.getZ() + r; z++) for (int y = l.getMinBuildHeight(); y < 110; y++) {
            BlockState b = l.getBlockState(p.set(x, y, z));
            if (!b.is(net.minecraft.world.level.block.Blocks.LAVA)) continue;
            String biome = l.getBiome(p).unwrapKey().map(k -> k.location().getPath()).orElse("") + " y" + Math.floorDiv(y, 16) * 16;
            if (!b.getFluidState().isSource()) {
                all++;
                runs.merge(biome, 1, Integer::sum);
                continue;
            }
            int beside = 0, sources = 0;
            String rock = "";
            for (Direction d : Direction.values()) {
                BlockState o = l.getBlockState(q.setWithOffset(p, d));
                if (o.is(net.minecraft.world.level.block.Blocks.LAVA)) {
                    if (o.getFluidState().isSource()) sources++;
                    else beside++;
                } else if (!o.isAir()) rock = BuiltInRegistries.BLOCK.getKey(o.getBlock()).getPath();
            }
            if (beside == 0) continue;
            springs.merge((sources == 0 ? "spring " : "pool ") + biome + " " + rock, 1, Integer::sum);
            if (at.length() < 300) at.append(' ').append(x).append(' ').append(y).append(' ').append(z);
        }
        SelfTest.check("audit " + planet + " " + n + " running lava", true, all + " blocks " + runs + "; out of " + springs + ";" + at);
    }

    private static void look(String planet, int n, BlockPos c) {
        ServerLevel l = HomeTest.world(SelfTest.level.getServer(), planet);
        int r = 104, low = l.getMinBuildHeight();
        Map<String, Integer> leaks = new TreeMap<>(), first = new TreeMap<>(), strange = new TreeMap<>(), falls = new TreeMap<>();
        Map<String, String> where = new TreeMap<>();
        long[] hollow = new long[24], all = new long[24];
        int open = 0, thin = 0;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(), q = new BlockPos.MutableBlockPos();
        Set<Long> seen = new HashSet<>();
        int lumps = 0, lumpBlocks = 0;
        String lumpAt = "";
        for (int x = c.getX() - r; x <= c.getX() + r; x++) for (int z = c.getZ() - r; z <= c.getZ() + r; z++) {
            int top = l.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
            for (int y = low; y < top + 1; y++) {
                BlockState b = l.getBlockState(p.set(x, y, z));
                int band = Math.min(23, (y - low) / 16);
                all[band]++;
                if (b.isAir()) {
                    hollow[band]++;
                    continue;
                }
                String id = BuiltInRegistries.BLOCK.getKey(b.getBlock()).toString();
                if (b.getBlock() instanceof LiquidBlock) {
                    if (!b.getFluidState().isSource()) falls.merge(id, 1, Integer::sum);
                    else for (Direction d : Direction.values()) if (d != Direction.UP && l.getBlockState(q.setWithOffset(p, d)).isAir()) {
                        leaks.merge(id, 1, Integer::sum);
                        where.putIfAbsent(id, x + " " + y + " " + z);
                        break;
                    }
                }
                if (id.startsWith("minecraft:") && !id.contains("air")) strange.merge(id.substring(10), 1, Integer::sum);
            }
            // lumps: from the top down, what hangs in the air over the ground and is small
            for (int y = top; y > low + 8; y--) {
                if (l.getBlockState(p.set(x, y, z)).isAir() || !l.getBlockState(q.set(x, y - 1, z)).isAir() || !b(l, p)) continue;
                if (seen.contains(p.asLong())) continue;
                int size = size(l, p.immutable(), seen);
                if (size > 0) {
                    lumps++;
                    lumpBlocks += size;
                    if (lumpAt.length() < 160) lumpAt += " " + x + " " + y + " " + z + " (" + size + " " + BuiltInRegistries.BLOCK.getKey(l.getBlockState(p).getBlock()).getPath() + ")";
                }
            }
        }
        StringBuilder h = new StringBuilder();
        for (int i = 0; i < 24; i++) if (all[i] > 0) h.append(low + i * 16).append(": ").append(Math.round(100.0 * hollow[i] / all[i])).append("% ");
        String odd = strange.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(34).map(e -> e.getKey() + " " + e.getValue()).toList().toString();
        SelfTest.check("audit " + planet + " " + n + " hollow", true, h.toString());
        SelfTest.check("audit " + planet + " " + n + " fluid beside a hole", true, leaks + " first " + where + "; running " + falls);
        SelfTest.check("audit " + planet + " " + n + " lumps in the air", true, lumps + " of " + lumpBlocks + " blocks:" + lumpAt);
        SelfTest.check("audit " + planet + " " + n + " vanilla blocks", true, odd);
        HomeTest.leave(l, c, 8);
    }

    private static boolean b(ServerLevel l, BlockPos p) {
        return l.getBlockState(p).isCollisionShapeFullBlock(l, p);
    }

    /** How large the thing is that this is part of, 0 if it is larger than 400 blocks or held by something. */
    private static int size(ServerLevel l, BlockPos from, Set<Long> seen) {
        ArrayDeque<BlockPos> next = new ArrayDeque<>();
        Set<Long> mine = new HashSet<>();
        next.add(from);
        mine.add(from.asLong());
        while (!next.isEmpty()) {
            BlockPos p = next.poll();
            for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) {
                BlockPos o = p.offset(dx, dy, dz);
                if (mine.contains(o.asLong()) || l.getBlockState(o).isAir()) continue;
                if (mine.size() > 400) {
                    seen.addAll(mine);
                    return 0;
                }
                mine.add(o.asLong());
                next.add(o);
            }
        }
        seen.addAll(mine);
        return mine.size();
    }
}
