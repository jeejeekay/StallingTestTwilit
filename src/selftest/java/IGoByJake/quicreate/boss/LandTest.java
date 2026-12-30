package IGoByJake.quicreate.boss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Build-only: what each feature of the planets costs and whether it ever takes; and places to look at. */
final class LandTest {
    private LandTest() {
    }

    static void features() {
        for (String planet : new String[]{"moon", "mars", "venus", "mercury", "glacio"}) SelfTest.step("features " + planet, 0, () -> {
            ServerLevel l = HomeTest.world(SelfTest.level.getServer(), planet);
            var names = l.registryAccess().registryOrThrow(Registries.PLACED_FEATURE);
            Map<String, long[]> all = new TreeMap<>();
            int chunks = 0;
            for (int[] at : new int[][]{{140, 60}, {-160, 40}, {60, -190}, {-90, -120}, {230, 210}}) {
                HomeTest.fetch(l, new BlockPos(at[0] * 16, 0, at[1] * 16), 4);
                for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
                    var c = l.getChunk(at[0] + x, at[1] + z);
                    chunks++;
                    java.util.Set<net.minecraft.world.level.biome.Biome> biomes = new java.util.LinkedHashSet<>();
                    for (var s : c.getSections()) s.getBiomes().getAll(h -> biomes.add(h.value()));
                    var r = new WorldgenRandom(new XoroshiroRandomSource(at[0] * 31L + x * 7L + z));
                    BlockPos o = new BlockPos(c.getPos().getMinBlockX(), l.getMinBuildHeight(), c.getPos().getMinBlockZ());
                    java.util.Set<Object> done = new java.util.HashSet<>();
                    for (var b : biomes) for (var step : b.getGenerationSettings().features()) for (var f : step) {
                        if (!done.add(f.value())) continue;
                        String id = String.valueOf(names.getKey(f.value()));
                        long t = System.nanoTime();
                        boolean took = f.value().placeWithBiomeCheck(l, l.getChunkSource().getGenerator(), r, o);
                        long[] n = all.computeIfAbsent(id, k -> new long[3]);
                        n[0] += System.nanoTime() - t;
                        n[1]++;
                        if (took) n[2]++;
                    }
                }
            }
            int n = chunks;
            StringBuilder dear = new StringBuilder(), never = new StringBuilder();
            all.entrySet().stream().sorted((a, b) -> Long.compare(b.getValue()[0], a.getValue()[0])).limit(16).forEach(e -> dear.append(String.format("%s %.2f ms (%d of %d); ", e.getKey(), e.getValue()[0] / 1.0E6 / n, e.getValue()[2], e.getValue()[1])));
            all.forEach((k, v) -> {
                if (v[2] == 0) never.append(k).append(" (").append(v[1]).append(") ");
            });
            SelfTest.check("features " + planet + " cost", true, String.format("%.1f ms a chunk in all; ", all.values().stream().mapToLong(v -> v[0]).sum() / 1.0E6 / n) + dear);
            SelfTest.check("features " + planet + " never took", true, never.toString());
        }, () -> true);
    }

    static void looks() {
        SelfTest.step("looks: Mercury", 200, () -> {
            ServerLevel l = HomeTest.world(SelfTest.level.getServer(), "mercury");
            BlockPos c = new BlockPos(-1700, 0, 1500);
            HomeTest.fetch(l, c, 12);
            // the highest spires
            List<BlockPos> tall = new ArrayList<>();
            for (int x = -170; x <= 170; x += 2) for (int z = -170; z <= 170; z += 2) {
                int y = l.getHeight(Heightmap.Types.WORLD_SURFACE, c.getX() + x, c.getZ() + z);
                String b = String.valueOf(ForgeRegistries.BLOCKS.getKey(l.getBlockState(new BlockPos(c.getX() + x, y - 1, c.getZ() + z)).getBlock()));
                if (y > 62 && (b.contains("mercury_") || b.contains("magma"))) tall.add(new BlockPos(c.getX() + x, y, c.getZ() + z));
            }
            tall.sort((a, b) -> b.getY() - a.getY());
            List<BlockPos> far = new ArrayList<>();
            for (BlockPos p : tall) if (far.stream().noneMatch(q -> q.distSqr(p) < 1600)) far.add(p);
            SelfTest.check("looks: spires", !far.isEmpty(), far.size() + " " + far.subList(0, Math.min(6, far.size())));
            for (int i = 0; i < Math.min(3, far.size()); i++) HomeTest.FOUND.put("spire" + i, new BlockPos(far.get(i).getX(), 45, far.get(i).getZ()));
            // rooms of the magnetic caves: how wide it is round every place one can stand
            Block galena = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("alexscaves:galena"));
            int[] wide = new int[8];
            int stands = 0;
            double best = 0;
            BlockPos view = null, spring = null;
            for (int x = -100; x <= 100; x += 3) for (int z = -100; z <= 100; z += 3) for (int y = -58; y < 0; y++) {
                BlockPos p = c.offset(x, y, z);
                if (!l.getBlockState(p).isAir() || !l.getBlockState(p.below()).isSolid() || !l.getBlockState(p.above()).isAir() || !l.getBiome(p).is(new ResourceLocation("alexscaves:magnetic_caves"))) continue;
                stands++;
                double sum = 0;
                for (int a = 0; a < 12; a++) {
                    int d = 1;
                    while (d < 60 && l.getBlockState(p.above().offset((int) Math.round(Math.cos(a * Math.PI / 6) * d), 0, (int) Math.round(Math.sin(a * Math.PI / 6) * d))).isAir()) d++;
                    sum += d / 12.0;
                }
                wide[Math.min(7, (int) (sum / 5))]++;
                var yard = l.structureManager().getStructureWithPieceAt(p, net.minecraft.tags.TagKey.create(Registries.STRUCTURE, IGoByJake.quicreate.worldgen.ShapedFeature.AVOIDED.location()));
                if (yard.isValid()) continue;
                if (sum > best && sum < 14) {
                    best = sum;
                    view = p;
                }
                if (spring == null && sum > 8) for (Direction d : Direction.Plane.HORIZONTAL) for (int k = 2; k < 12 && spring == null; k++) {
                    BlockPos w = p.above(6).relative(d, k);
                    if (l.getBlockState(w).is(galena) && l.getBlockState(w.relative(d.getOpposite())).isAir() && l.getBlockState(w.relative(d.getOpposite()).below(4)).isAir() && l.getBlockState(w.above()).isSolid() && l.getBlockState(w.below()).isSolid()) {
                        l.setBlock(w, Blocks.LAVA.defaultBlockState(), 3);
                        l.scheduleTick(w, net.minecraft.world.level.material.Fluids.LAVA, 1);
                        spring = w;
                        HomeTest.FOUND.put("spring", p);
                        HomeTest.FOUND.put("springat", w);
                    }
                }
            }
            if (view != null) HomeTest.FOUND.put("magnetic", view);
            SelfTest.check("looks: how far it is to the walls in the magnetic caves", stands > 300, stands + " places; by 5 blocks: " + java.util.Arrays.toString(wide) + "; spring " + spring);
            var light = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("alexscaves:energized_galena_neutral")).defaultBlockState().getLightEmission();
            SelfTest.check("looks: energized galena", light > 2 && light < 15, "gives light " + light);
        }, () -> SelfTest.waited > 150);
    }
}
