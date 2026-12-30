package IGoByJake.quicreate.boss;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkStatus;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** How long new land takes on each world, one stage after the other, and in whose code the time goes. */
public final class SpeedTest {
    private static final int R = 5;

    static void steps() {
        SelfTest.step("speed: the quick ways find the same land", 0, () -> { }, () -> {
            for (String w : new String[]{"moon", "mars", "venus", "mercury", "glacio"}) {
                ServerLevel l = HomeTest.world(SelfTest.level.getServer(), w);
                var gen = l.getChunkSource().getGenerator();
                var rs = l.getChunkSource().randomState();
                var r = new java.util.Random(7);
                int wrong = 0, other = 0, top = -999, low = 999, over = 0;
                for (int i = 0; i < 700; i++) {
                    int x = r.nextInt(12000) - 6000, z = r.nextInt(12000) - 6000;
                    int h = gen.getBaseHeight(x, z, net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, l, rs);
                    if (IGoByJake.quicreate.worldgen.Land.top(gen, x, z, l, rs) != h) wrong++;
                    top = Math.max(top, h);
                    low = Math.min(low, h);
                    if (i < 150) {
                        var all = gen.getBaseColumn(x, z, l, rs);
                        for (int part = -2; part < 4; part++) {
                            var some = gen.getBaseColumn(x, z, net.minecraft.world.level.LevelHeightAccessor.create(part * 32, 32), rs);
                            for (int y = part * 32; y < part * 32 + 32; y++) if ((some == null || some.getBlock(y).isAir()) != all.getBlock(y).isAir()) other++;
                        }
                    }
                    for (int y = 208; y <= 320; y += 8) if (rs.router().finalDensity().compute(new net.minecraft.world.level.levelgen.DensityFunction.SinglePointContext(x, y, z)) > 0) over++;
                }
                SelfTest.check("speed: same land on " + w, wrong == 0 && other == 0 && (over == 0 || w.equals("glacio")), wrong + " heights and " + other + " blocks differ; land from " + low + " to " + top + ", " + over + " places over 208");
            }
            return true;
        });
        for (String w : new String[]{"minecraft:overworld", "minecraft:the_nether", "ad_astra:moon", "ad_astra:mars", "ad_astra:venus", "ad_astra:mercury", "ad_astra:glacio"}) for (int part = 0; part < 2; part++) {
            int n = part;
            SelfTest.step("speed: " + w + " " + part, 0, () -> { }, () -> {
                ServerLevel l = SelfTest.level.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, new ResourceLocation(w)));
                if (l == null) return true;
                time(l, w, n == 0 ? 400 : -700, n == 0 ? 300 : 500);
                return true;
            });
        }
    }

    /** What somebody waits for who comes to a world: the ground under their feet, then everything as far as they see. First when nothing was ever made there, then far off from it. */
    static void arrive() {
        SelfTest.step("arrive: the quick biomes are the game's", 0, () -> { }, () -> {
            int wrong = 0, sum = 0;
            for (String w : new String[]{"mars", "venus", "mercury", "moon"}) {
                ServerLevel l = HomeTest.world(SelfTest.level.getServer(), w);
                var c = l.getChunk(3, 5).getPos();
                var bm = l.getBiomeManager();
                var quick = new IGoByJake.quicreate.worldgen.QuickBiomes(bm::getBiome, bm::getNoiseBiomeAtQuart, c.getMinBlockX(), c.getMinBlockZ(), l.getMinBuildHeight(), l.getHeight());
                for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) for (int y = l.getMinBuildHeight(); y < l.getMaxBuildHeight(); y++) {
                    var p = new net.minecraft.core.BlockPos(c.getMinBlockX() + x, y, c.getMinBlockZ() + z);
                    sum++;
                    if (quick.apply(p) != bm.getBiome(p)) wrong++;
                }
            }
            SelfTest.check("arrive: same biomes", wrong == 0 && IGoByJake.quicreate.worldgen.QuickBiomes.chunks > 100, wrong + " of " + sum + " differ, used for " + IGoByJake.quicreate.worldgen.QuickBiomes.chunks + " chunks");
            return true;
        });
        SelfTest.step("arrive: caves found the quick way", 0, () -> { }, () -> {
            for (String w : new String[]{"mars", "venus", "mercury"}) {
                ServerLevel l = HomeTest.world(SelfTest.level.getServer(), w);
                var gen = l.getChunkSource().getGenerator();
                var rs = l.getChunkSource().randomState();
                var r = new java.util.Random(3);
                int differ = 0, all = 0, open = 0;
                long game = 0, quick = 0;
                for (int i = 0; i < 1500; i++) {
                    int x = r.nextInt(3000) - 1500 << 2, z = r.nextInt(3000) - 1500 << 2, part = r.nextInt(3) - 1;
                    long t = System.nanoTime();
                    var c = gen.getBaseColumn(x, z, net.minecraft.world.level.LevelHeightAccessor.create(part * 32, 32), rs);
                    game += System.nanoTime() - t;
                    boolean[] a = new boolean[32];
                    t = System.nanoTime();
                    var h = IGoByJake.quicreate.worldgen.Hollows.of(gen, rs);
                    for (int y = 0; y < 32; y++) a[y] = h.air(x, part * 32 + y, z);
                    quick += System.nanoTime() - t;
                    for (int y = 0; y < 32; y++) {
                        all++;
                        boolean b = c == null || c.getBlock(part * 32 + y).isAir();
                        if (b) open++;
                        if (a[y] != b) differ++;
                    }
                }
                SelfTest.check("arrive: caves of " + w, differ < all * 0.02, differ + " of " + all + " blocks differ, " + open + " open; the game " + game / 1500000 + " us a column, this way " + quick / 1500000 + " us");
            }
            return true;
        });
        for (String w : new String[]{"ad_astra:venus", "ad_astra:mars", "ad_astra:mercury", "ad_astra:moon"}) for (int go = 0; go < 2; go++) {
            int n = go, cx = 900 + go * 700, cz = -400;
            Sampler[] s = {null, null};
            long[] t = new long[2];
            var at = new net.minecraft.world.level.ChunkPos(cx, cz);
            SelfTest.step("arrive: " + w + " " + n, 9000000, () -> {
                ServerLevel l = SelfTest.level.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, new ResourceLocation(w)));
                s[0] = new Sampler();
                s[0].start();
                t[0] = System.nanoTime();
                l.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.START, at, 11, net.minecraft.util.Unit.INSTANCE);         // somebody comes, with ten chunks of sight
                l.getChunk(cx, cz, ChunkStatus.FULL);
                double ms = (System.nanoTime() - t[0]) / 1.0E6;
                s[0].on = false;
                SelfTest.check("arrive: " + w + " " + n + " ground", true, String.format("%.0f ms until there is ground; ", ms) + s[0].says(30));
                s[1] = new Sampler();
                s[1].start();
            }, () -> {
                try {
                    Thread.sleep(15);
                } catch (InterruptedException e) {
                    return true;
                }
                ServerLevel l = SelfTest.level.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, new ResourceLocation(w)));
                int there = 0, near = 0;
                for (int x = -10; x <= 10; x++) for (int z = -10; z <= 10; z++) if (l.getChunkSource().getChunkNow(cx + x, cz + z) != null) {
                    there++;
                    if (Math.max(Math.abs(x), Math.abs(z)) <= 3) near++;
                }
                double ms = (System.nanoTime() - t[0]) / 1.0E6;
                if (near == 49 && t[1] == 0) {
                    t[1] = 1;
                    SelfTest.check("arrive: " + w + " " + n + " 7 x 7", true, String.format("%.0f ms", ms));
                }
                if (there < 441 && ms < 150000) return false;
                s[1].on = false;
                l.getChunkSource().removeRegionTicket(net.minecraft.server.level.TicketType.START, at, 11, net.minecraft.util.Unit.INSTANCE);
                SelfTest.check("arrive: " + w + " " + n + " all round", true, String.format("%d of 441 chunks after %.0f ms; ", there, ms) + s[1].says(30));
                return true;
            });
            SelfTest.step("arrive: calm again", 9000000, () -> t[1] = System.nanoTime(), () -> System.nanoTime() - t[1] > 8_000_000_000L);
        }
    }

    private static void time(ServerLevel l, String w, int cx, int cz) {
        Map<ChunkStatus, Integer> far = new LinkedHashMap<>();
        far.put(ChunkStatus.STRUCTURE_STARTS, 13);
        far.put(ChunkStatus.STRUCTURE_REFERENCES, 4);
        far.put(ChunkStatus.BIOMES, 4);
        far.put(ChunkStatus.NOISE, 4);
        far.put(ChunkStatus.SURFACE, 4);
        far.put(ChunkStatus.CARVERS, 4);
        far.put(ChunkStatus.FEATURES, 2);
        far.put(ChunkStatus.LIGHT, 1);
        far.put(ChunkStatus.FULL, 0);
        StringBuilder all = new StringBuilder();
        double sum = 0;
        for (var e : far.entrySet()) {
            int r = R + e.getValue();
            Sampler s = new Sampler();
            s.start();
            long t = System.nanoTime();
            for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) l.getChunk(cx + x, cz + z, e.getKey());
            double ms = (System.nanoTime() - t) / 1.0E6;
            s.on = false;
            try {
                s.join();
            } catch (InterruptedException x) {
                throw new IllegalStateException(x);
            }
            double each = ms / ((2 * r + 1) * (2 * r + 1));
            sum += each;
            all.append(String.format("%s %.2f, ", net.minecraft.core.registries.BuiltInRegistries.CHUNK_STATUS.getKey(e.getKey()).getPath(), each));
            if (ms > 400) {
                StringBuilder who = new StringBuilder();
                s.in.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(34).forEach(x -> who.append(x.getKey()).append(' ').append(x.getValue() * 100 / Math.max(1, s.n)).append("%, "));
                SelfTest.check("speed: " + w + " " + cx + " " + net.minecraft.core.registries.BuiltInRegistries.CHUNK_STATUS.getKey(e.getKey()).getPath() + " in", true, s.n + " samples: " + who);
            }
        }
        SelfTest.check("speed: " + w + " " + cx, true, "(" + IGoByJake.quicreate.worldgen.QuickBiomes.plain + " chunks by their own rules only) " + String.format("%.1f ms a chunk: ", sum) + all + "height " + l.getHeight());
    }

    /** Looks every few ms what all the threads that make land are doing. */
    public static final class Sampler extends Thread {
        /** Only this thread, if any is named. */
        public String only;
        public volatile boolean on = true;
        final Map<String, Integer> in = new HashMap<>();
        int n;

        public String says(int most) {
            try {
                join();
            } catch (InterruptedException x) {
                throw new IllegalStateException(x);
            }
            StringBuilder who = new StringBuilder(n + " samples: ");
            in.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(most).forEach(x -> who.append(x.getKey()).append(' ').append(x.getValue() * 100 / Math.max(1, n)).append("%, "));
            return who.toString();
        }

        @Override
        public void run() {
            while (on) {
                for (var e : Thread.getAllStackTraces().entrySet()) {
                    String who = e.getKey().getName();
                    if (only != null ? !who.equals(only) : !who.startsWith("Worker-Main") && !who.equals("Server thread") && !who.toLowerCase().contains("c2me")) continue;
                    StackTraceElement[] st = e.getValue();
                    if (st.length == 0) continue;
                    String top = st[0].getClassName() + st[0].getMethodName();
                    if (top.contains("Unsafe") || top.contains("park") || top.contains("wait") || top.contains("Sleep")) continue;
                    n++;
                    Set<String> seen = new HashSet<>();
                    for (int i = 0; i < st.length; i++) {
                        String c = st[i].getClassName();
                        c = c.replaceAll("\\$\\$Lambda.*", "");
                        if (c.startsWith("java.") || c.startsWith("jdk.") || c.contains("Worker-Main") || c.contains("BlockableEventLoop") || c.contains("DefaultDispatcher") || c.contains("SelfTest") || c.contains("SpeedTest") || c.contains("ServerChunkCache") || c.contains("ChunkMap") || c.contains("eventbus") || c.contains("MinecraftServer") || c.contains("datafixers")) continue;
                        String s = c.substring(c.lastIndexOf('.') + 1) + (c.startsWith("net.minecraft") && !c.contains("ensity") ? "" : c.startsWith("net.minecraft") ? "" : "." + st[i].getMethodName());
                        if (seen.add(s)) in.merge(s, 1, Integer::sum);
                    }
                }
                try {
                    sleep(8);
                } catch (InterruptedException x) {
                    return;
                }
            }
        }
    }
}
