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

    /** The quick ways of making land against the slow ones they stand for. */
    static void quick() {
        SelfTest.step("quick: Alex's Caves' own sums", 0, () -> {
            for (String kind : new String[]{"DinoBowl", "AcidPit"}) try {
                Class<?> c = Class.forName("com.github.alexmodguy.alexscaves.server.level.structure.piece." + kind + "StructurePiece");
                var make = c.getConstructor(BlockPos.class, BlockPos.class, int.class, int.class);
                Class<?> math = Class.forName("com.github.alexmodguy.alexscaves.server.misc.ACMath");
                var noise = math.getMethod("sampleNoise3D", int.class, int.class, int.class, float.class);
                var smin = math.getMethod("smin", float.class, float.class, float.class);
                var r = new java.util.Random(5);
                int in = 0, wrong = 0, lost = 0;
                for (int i = 0; i < 400; i++) {
                    BlockPos m = new BlockPos(r.nextInt(4000) - 2000, r.nextInt(60) - 40, r.nextInt(4000) - 2000);
                    int high = 40 + r.nextInt(50), wide = 60 + r.nextInt(60);
                    BlockPos corner = m.offset((r.nextInt(16) - 8) * 16, 0, (r.nextInt(16) - 8) * 16);
                    boolean past = IGoByJake.quicreate.worldgen.QuickNoise.past(corner, m, (double) wide * wide * (kind.equals("DinoBowl") ? 1.05 : IGoByJake.quicreate.worldgen.QuickNoise.PIT) + 1);
                    Object piece = make.newInstance(corner, m, high, wide);
                    for (int k = 0; k < 300; k++) {
                        BlockPos p = corner.offset(r.nextInt(16), r.nextInt(high + 20) - high / 2 - 10, r.nextInt(16));
                        double dx = p.getX() - m.getX(), dz = p.getZ() - m.getZ(), far = dx * dx + dz * dz;
                        boolean slow;
                        if (kind.equals("DinoBowl")) {
                            float n = ((float) noise.invoke(null, p.getX(), (int) (p.getY() * 0.1F), p.getZ(), 40F) + 1) * 0.5F;
                            slow = far < (double) (float) smin.invoke(null, 1 - Math.abs(m.getY() - p.getY()) / (high * 0.5F), 1F, 0.3F) * (wide * n) * wide;
                            var f = c.getDeclaredMethod("inCircle", BlockPos.class);
                            f.setAccessible(true);
                            if ((boolean) f.invoke(piece, p) != slow) wrong++;
                        } else {
                            float w = Math.min((float) noise.invoke(null, p.getX(), p.getY(), p.getZ(), (float) wide) - 0.5F, 1) * 0.94F, h = (float) noise.invoke(null, p.getX() + 440, 0, p.getZ() - 440, 20F) * 0.5F + 0.5F;
                            slow = far <= (double) (float) smin.invoke(null, 1 - Math.abs(m.getY() - p.getY()) / (high * h), 0.7F, 0.3F) * (wide + w * wide) * wide;
                            if (1 - Math.abs(m.getY() - p.getY()) / (high * h) < 0 && w < -1) slow = false;     // both negative: a stray block far outside
                            if (slow && (far > (double) wide * wide * IGoByJake.quicreate.worldgen.QuickNoise.PIT + 1 || IGoByJake.quicreate.worldgen.QuickNoise.pastPit((int) dx, p.getY() - m.getY(), (int) dz, wide, high, h))) wrong++;
                        }
                        if (slow) in++;
                        if (slow && past) lost++;
                    }
                }
                SelfTest.check("quick: " + kind, wrong == 0 && lost == 0 && in > 2000, in + " inside of 120000, " + wrong + " differ, " + lost + " in pieces left out");
            } catch (ReflectiveOperationException e) {
                SelfTest.check("quick: " + kind, false, e.toString());
            }
        }, () -> true);
        SelfTest.step("quick: heights of new chunks", 0, () -> {
            for (String w : new String[]{"overworld", "moon", "venus", "glacio"}) {
                ServerLevel l = HomeTest.world(SelfTest.level.getServer(), w);
                int wrong = 0, all = 0;
                long game = 0, ours = 0;
                for (int x = 0; x < 9; x++) for (int z = 0; z < 9; z++) {
                    var c = l.getChunk(700 + x, -300 + z, net.minecraft.world.level.chunk.ChunkStatus.CARVERS);
                    if (!(c instanceof net.minecraft.world.level.chunk.ProtoChunk) || c instanceof net.minecraft.world.level.chunk.ImposterProtoChunk) continue;
                    var types = java.util.EnumSet.of(Heightmap.Types.MOTION_BLOCKING, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Heightmap.Types.OCEAN_FLOOR, Heightmap.Types.WORLD_SURFACE);
                    long t = System.nanoTime();
                    Heightmap.primeHeightmaps(c, types);
                    ours += System.nanoTime() - t;
                    t = System.nanoTime();
                    for (var type : types) for (int bx = 0; bx < 16; bx++) for (int bz = 0; bz < 16; bz++) {
                        int y = l.getMaxBuildHeight() - 1;
                        while (y >= l.getMinBuildHeight() && !type.isOpaque().test(c.getBlockState(new BlockPos(c.getPos().getMinBlockX() + bx, y, c.getPos().getMinBlockZ() + bz)))) y--;
                        all++;
                        if (c.getOrCreateHeightmapUnprimed(type).getFirstAvailable(bx, bz) != y + 1) wrong++;
                    }
                    game += System.nanoTime() - t;
                }
                SelfTest.check("quick: heights on " + w, wrong == 0 && all > 10000, wrong + " of " + all + " differ; " + ours / 81000 + " us a chunk");
            }
        }, () -> true);
        SelfTest.step("quick: how high land gets", 0, () -> {
            for (String w : new String[]{"mars", "venus"}) {
                ServerLevel l = HomeTest.world(SelfTest.level.getServer(), w);
                var gen = l.getChunkSource().getGenerator();
                var rs = l.getChunkSource().randomState();
                var r = new java.util.Random(11);
                int top = -99;
                java.util.TreeMap<Integer, Integer> tops = new TreeMap<>();
                for (int i = 0; i < 30000; i++) {
                    int h = IGoByJake.quicreate.worldgen.Land.top(gen, r.nextInt(60000) - 30000, r.nextInt(60000) - 30000, l, rs);
                    top = Math.max(top, h);
                    if (h > 110) tops.merge(h, 1, Integer::sum);
                }
                SelfTest.check("quick: top of " + w, true, top + " " + tops);
            }
        }, () -> true);
    }

    /** Glacio as somewhere to live: warm enough, beds that work, nights that pass; and places in it to measure. */
    static void living() {
        SelfTest.step("glacio: to live on", 0, () -> {
            var server = SelfTest.level.getServer();
            ServerLevel l = HomeTest.world(server, "glacio");
            int warm = earth.terrarium.adastra.api.systems.TemperatureApi.API.getTemperature(l);
            SelfTest.check("glacio: not cold any more", warm == 15, warm + " degrees");
            HomeTest.fetch(l, new BlockPos(500, 0, 500), 2);
            int y = l.getHeight(Heightmap.Types.MOTION_BLOCKING, 500, 500);
            for (int x = -2; x <= 3; x++) for (int z = -2; z <= 3; z++) for (int k = -1; k < 3; k++) l.setBlockAndUpdate(new BlockPos(500 + x, y + k, 500 + z), (k < 0 ? Blocks.STONE : Blocks.AIR).defaultBlockState());
            BlockPos foot = new BlockPos(500, y, 500), head = foot.relative(Direction.NORTH);
            var bed = Blocks.RED_BED.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.FACING, Direction.NORTH);
            l.setBlock(foot, bed.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.FOOT), 2);
            l.setBlock(head, bed.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD), 2);
            var who = new net.minecraftforge.common.util.FakePlayer(l, new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes("sleeper".getBytes()), "sleeper"));
            who.moveTo(501.5, y, 500.5);
            server.overworld().setDayTime(18000);
            l.updateSkyBrightness();
            var no = who.startSleepInBed(head);
            SelfTest.check("glacio: one can sleep there, and it is where one wakes up", no.left().isEmpty() && l.dimension().equals(who.getRespawnDimension()) && head.equals(who.getRespawnPosition()) && l.dimensionType().bedWorks(), no + " " + who.getRespawnDimension() + " " + who.getRespawnPosition());
            who.stopSleepInBed(true, false);
            long t = net.minecraftforge.event.ForgeEventFactory.onSleepFinished(l, 24000, l.getDayTime());
            SelfTest.check("glacio: the night is over then", t == 24000 && server.overworld().getDayTime() == 24000 && l.getDayTime() == 24000, server.overworld().getDayTime() + " " + l.getDayTime());
            for (String b : new String[]{"abyssal_chasm", "primordial_caves"}) {
                var at = l.findClosestBiome3d(h -> h.is(new ResourceLocation("alexscaves", b)), new BlockPos(2500, b.startsWith("a") ? 30 : -20, 2500), 3000, 32, 32);
                if (at == null) {
                    SelfTest.check("glacio: there is " + b, false, "");
                    continue;
                }
                BlockPos c = at.getFirst(), best = null;
                HomeTest.fetch(l, c, 3);
                search:
                for (int r = 0; r < 44; r += 4) for (int x = -r; x <= r; x += 4) for (int z = -r; z <= r; z += 4) for (int yy = 40; yy > -50; yy -= 2) {
                    BlockPos p = new BlockPos(c.getX() + x, yy, c.getZ() + z);
                    if (!l.getBiome(p).is(new ResourceLocation("alexscaves", b))) continue;
                    boolean fits = b.startsWith("a") ? l.getFluidState(p).isSource() && l.getFluidState(p.below(12)).isSource() && l.getFluidState(p.above(6)).isSource() && l.getFluidState(p.offset(8, 0, 0)).isSource() && l.getFluidState(p.offset(-8, 0, 0)).isSource()
                            : l.getBlockState(p).isAir() && l.getBlockState(p.above(8)).isAir() && l.getBlockState(p.below()).isSolid() && l.getBlockState(p.offset(9, 2, 0)).isAir();
                    if (!fits) continue;
                    best = p;
                    break search;
                }
                if (best != null) HomeTest.FOUND.put("in_" + b, best);
                SelfTest.check("glacio: a place in " + b, best != null, best + " by " + c);
            }
        }, () -> true);
    }
}
