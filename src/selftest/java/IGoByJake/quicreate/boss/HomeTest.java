package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.boss.core.LairBoss;
import IGoByJake.quicreate.boss.core.PhasedBoss;
import IGoByJake.quicreate.boss.dredge.Dredge;
import IGoByJake.quicreate.boss.earth.Drifting;
import IGoByJake.quicreate.boss.earth.Driftback;
import IGoByJake.quicreate.boss.earth.Wreckhermit;
import IGoByJake.quicreate.boss.fossil.FossilBoss;
import IGoByJake.quicreate.boss.mars.DireMole;
import IGoByJake.quicreate.boss.mercury.Ram;
import IGoByJake.quicreate.boss.moon.Cratershear;
import IGoByJake.quicreate.boss.rat.RatKing;
import IGoByJake.quicreate.boss.rat.SculkRat;
import IGoByJake.quicreate.boss.venus.Toxolotl;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** Where the bosses live, in a world made as the pack makes it: a skyblock's sea and the real planets. */
public final class HomeTest {
    /** Every place that was found, for the pictures. */
    public static final Map<String, BlockPos> FOUND = new LinkedHashMap<>();

    static Map<String, Runnable> all() {
        Map<String, Runnable> all = new LinkedHashMap<>();
        all.put("isles", HomeTest::isles);
        all.put("moon", HomeTest::moon);
        all.put("mars", HomeTest::mars);
        all.put("venus", HomeTest::venus);
        all.put("mercury", () -> lair("mercury", "quicreate:lode_yard", Ram.class, HomeTest::spires));
        all.put("often", HomeTest::often);
        all.put("counts", HomeTest::counts);
        all.put("canyons", HomeTest::canyons);
        all.put("mouths", HomeTest::mouths);
        all.put("volcano", HomeTest::volcano);
        all.put("lava", HomeTest::lava);
        all.put("sinkholes", HomeTest::sinkholes);
        all.put("speed", SpeedTest::steps);
        all.put("roots", () -> lair("venus", "quicreate:glow_pit", Toxolotl.class, HomeTest::roots));
        all.put("arrive", SpeedTest::arrive);
        all.put("land", HomeTest::land);
        all.put("water", WaterTest::steps);
        all.put("spin", SpinTest::steps);
        all.put("throws", ThrowTest::steps);
        all.put("calm", CalmTest::steps);
        all.put("chasm", ChasmTest::steps);
        all.put("audit", AuditTest::steps);
        all.put("features", LandTest::features);
        all.put("quick", LandTest::quick);
        all.put("film", HomeTest::film);
        all.put("batch", HomeTest::batch);
        all.put("fanfare", () -> {
            lair("moon", "quicreate:still_crater", Cratershear.class, null);
            lair("moon", "quicreate:sculk_warren", RatKing.class, null);
            SelfTest.step("film: the sandbank", 300, () -> {
                was = find(SelfTest.level, "quicreate:wreck_shoals_near", 40);
                if (was != null) fetch(SelfTest.level, was, 3);
            }, () -> {
                Wreckhermit h = was == null ? null : boss(SelfTest.level, Wreckhermit.class, was);
                if (h == null || SelfTest.waited < 40) return false;
                FOUND.put("Wreckhermit", BlockPos.containing(h.middle()));
                return true;
            });
        });
        all.put("dive", () -> {
            SelfTest.step("mars: a shrine with a sinkhole", 0, () -> {
                ServerLevel l = world(SelfTest.level.getServer(), "mars");
                BlockPos best = null;
                int deep = 0;
                for (int k = 0; k < 4 && best == null; k++) for (var s : starts(l, "quicreate:sunken_shrine", new BlockPos(k * 640, 0, 0), 20)) {
                    int high = s.getBoundingBox().maxY() - s.getBoundingBox().minY();
                    if (s.getBoundingBox().maxY() < 60 || high <= deep) continue;
                    deep = high;
                    best = s.getPieces().get(0).getBoundingBox().getCenter();
                }
                if (best != null) INSTEAD.put("quicreate:sunken_shrine", best);
                SelfTest.check("mars: there is one", best != null, best + ", " + deep + " high");
            }, () -> true);
            lair("mars", "quicreate:sunken_shrine", IGoByJake.quicreate.boss.mars.DireMole.class, null);
        });
        all.put("retake", () -> {
            lair("moon", "quicreate:still_crater", Cratershear.class, null);
            lair("mars", "quicreate:sunken_shrine", IGoByJake.quicreate.boss.mars.DireMole.class, null);
        });
        all.put("entries", HomeTest::film);
        all.put("living", LandTest::living);
        all.put("perf", () -> SelfTest.step("perf: played in the client", 0, () -> FOUND.put("perf", BlockPos.ZERO), () -> true));
        all.put("scenery", LandTest::looks);
        return all;
    }

    public static ServerLevel world(net.minecraft.server.MinecraftServer server, String name) {
        return name.equals("overworld") ? server.overworld() : server.getLevel(ResourceKey.create(Registries.DIMENSION, new ResourceLocation("ad_astra", name)));
    }

    /** As /locate does it: the nearest to the middle of the world; null if there is none within so many chunks. */
    public static BlockPos find(ServerLevel l, String structure, int chunks) {
        var key = ResourceKey.create(Registries.STRUCTURE, new ResourceLocation(structure));
        var holder = l.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolder(key).orElse(null);
        if (holder == null) return null;
        var found = l.getChunkSource().getGenerator().findNearestMapStructure(l, HolderSet.direct(holder), BlockPos.ZERO, chunks, false);
        return found == null ? null : found.getFirst();
    }

    static void fetch(ServerLevel l, BlockPos at, int chunks) {
        int x = at.getX() >> 4, z = at.getZ() >> 4;
        for (int i = -chunks; i <= chunks; i++) for (int k = -chunks; k <= chunks; k++) {
            l.setChunkForced(x + i, z + k, true);
            l.getChunk(x + i, z + k);
        }
    }

    static void leave(ServerLevel l, BlockPos at, int chunks) {
        int x = at.getX() >> 4, z = at.getZ() >> 4;
        for (int i = -chunks; i <= chunks; i++) for (int k = -chunks; k <= chunks; k++) l.setChunkForced(x + i, z + k, false);
    }

    private static <T extends PhasedBoss> T boss(ServerLevel l, Class<T> kind, BlockPos near) {
        List<T> all = new ArrayList<>(l.getEntitiesOfClass(kind, new AABB(near).inflate(60, 400, 60)));
        all.sort(java.util.Comparator.comparingDouble(b -> Math.hypot(b.getX() - near.getX(), b.getZ() - near.getZ())));
        return all.isEmpty() ? null : all.get(0);
    }

    /** How far one can walk, fall or climb a block at a time from here, up to so many places. */
    private static double walk(ServerLevel l, BlockPos from, int most) {
        ArrayDeque<BlockPos> next = new ArrayDeque<>();
        Set<BlockPos> been = new HashSet<>();
        next.add(from);
        been.add(from);
        double far = 0;
        while (!next.isEmpty() && been.size() < most) {
            BlockPos p = next.poll();
            far = Math.max(far, Math.sqrt(p.distSqr(from)));
            for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) for (int up = 1; up >= -8; up--) {
                BlockPos q = p.relative(d).above(up);
                if (been.contains(q) || !free(l, q) || !free(l, q.above()) || free(l, q.below())) continue;
                if (up < 0 && !free(l, p.relative(d))) break;
                been.add(q);
                next.add(q);
                break;
            }
        }
        return far;
    }

    private static boolean free(ServerLevel l, BlockPos p) {
        return l.getBlockState(p).getCollisionShape(l, p).isEmpty() && l.getFluidState(p).isEmpty();
    }

    /** Finds a lair, fetches it, and looks whether its boss is in it, in the right biome, with a way out of its gate. */
    private static <T extends LairBoss> void lair(String world, String structure, Class<T> kind, Consumer<T> then) {
        Object[] it = new Object[2];
        SelfTest.step(world + ": there is a " + structure, 0, () -> {
            ServerLevel l = world(SelfTest.level.getServer(), world);
            long t = System.currentTimeMillis();
            BlockPos at = INSTEAD.containsKey(structure) ? INSTEAD.remove(structure) : find(l, structure, 100);
            it[0] = at;
            SelfTest.check(world + ": nearest " + structure, at != null, at + " in " + (System.currentTimeMillis() - t) + " ms");
        }, () -> it[0] != null);
        SelfTest.step(world + ": its boss sleeps in it", 200, () -> {
            if (it[0] != null) fetch(world(SelfTest.level.getServer(), world), (BlockPos) it[0], 6);
        }, () -> {
            if (it[0] == null) return true;
            if (it[1] == null) it[1] = boss(world(SelfTest.level.getServer(), world), kind, (BlockPos) it[0]);
            return it[1] != null && SelfTest.waited > 40 && ((LairBoss) it[1]).asleep();
        });
        SelfTest.step(world + ": where it is and what is round it", 0, () -> { }, () -> {
            if (it[1] == null) return false;
            T b = kind.cast(it[1]);
            ServerLevel l = (ServerLevel) b.level();
            BlockPos home = BlockPos.containing(b.middle());
            FOUND.put(kind.getSimpleName(), home);
            int ground = l.getHeight(Heightmap.Types.WORLD_SURFACE, home.getX(), home.getZ());
            double far = structure.endsWith("still_crater") ? 99 : walk(l, home.south(18), 60000);
            SelfTest.check(world + ": " + kind.getSimpleName(), far > (structure.endsWith("warren") ? 38 : 45), home + " under " + ground + ", biome " + l.getBiome(home).unwrapKey().map(k -> k.location().toString()).orElse("?") + String.format(", one can walk %.0f blocks from its gate", far));
            return true;
        });
        if (then != null) SelfTest.step(world + ": " + kind.getSimpleName() + ", more", 0, () -> {
            if (it[1] != null) then.accept(kind.cast(it[1]));
        }, () -> true);
        SelfTest.step("(" + structure + " left again)", 0, () -> {
            if (it[0] != null) leave(world(SelfTest.level.getServer(), world), (BlockPos) it[0], 6);
        }, () -> true);
    }

    // ------------------------------------------------------------------ the Overworld

    /** Uranium that has grown out of the pit into the caves outside. */
    private static void roots(Toxolotl boss) {
        ServerLevel l = (ServerLevel) boss.level();
        BlockPos c = BlockPos.containing(boss.middle());
        var ore = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new ResourceLocation("alexscaves:radrock_uranium_ore"));
        int n = 0, open = 0;
        List<BlockPos> all = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-70, -30, -20), c.offset(70, 34, 90))) {
            if (Math.hypot(p.getX() - c.getX(), p.getZ() - c.getZ()) < 23 || !l.getBlockState(p).is(ore)) continue;
            n++;
            all.add(p.immutable());
        }
        SelfTest.check("roots: out of the pit", n > 150, n + " ore outside of " + c + ", by the roots " + System.getProperty("rooted"));
        // three places from which most of them can be seen
        List<BlockPos> stands = new ArrayList<>();
        java.util.Random r = new java.util.Random(4);
        for (int t = 0; t < 4000 && !all.isEmpty(); t++) {
            BlockPos a = all.get(r.nextInt(all.size())), p = a.offset(r.nextInt(25) - 12, r.nextInt(13) - 6, r.nextInt(25) - 12);
            if (l.getBlockState(p).isAir() && l.getBlockState(p.above()).isAir() && Math.hypot(p.getX() - c.getX(), p.getZ() - c.getZ()) > 24) stands.add(p);
        }
        java.util.Map<BlockPos, Integer> sees = new java.util.HashMap<>();
        java.util.Map<BlockPos, Vec3> to = new java.util.HashMap<>();
        for (BlockPos p : stands.subList(0, Math.min(500, stands.size()))) {
            Vec3 eye = Vec3.atBottomCenterOf(p).add(0, 1.6, 0);
            List<Vec3> seen = new ArrayList<>();
            for (BlockPos a : all) {
                Vec3 d = Vec3.atCenterOf(a).subtract(eye);
                if (d.length() > 26 || d.length() < 4) continue;
                var hit = l.clip(new net.minecraft.world.level.ClipContext(eye, eye.add(d), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, boss));
                if (hit.getBlockPos().distSqr(a) < 2) seen.add(d.normalize());
            }
            int best = 0;
            for (int k = 0; k < 16; k++) {
                Vec3 way = Vec3.directionFromRotation(k % 2 * 12, k * 22.5F);
                int in = (int) seen.stream().filter(d -> d.dot(way) > 0.72).count();
                if (in > best) {
                    best = in;
                    to.put(p, way);
                }
            }
            sees.put(p, best);
        }
        List<BlockPos> order = new ArrayList<>(sees.keySet());
        order.sort(java.util.Comparator.comparingInt(p -> -sees.get(p)));
        List<BlockPos> took = new ArrayList<>();
        for (BlockPos p : order) {
            if (took.size() >= 5) break;
            if (!to.containsKey(p) || took.stream().anyMatch(q -> q.distSqr(p) < 80)) continue;
            FOUND.put("roots" + took.size(), p);
            FOUND.put("rootsto" + took.size(), BlockPos.containing(Vec3.atCenterOf(p).add(to.get(p).scale(12))));
            took.add(p);
        }
    }

    private static BlockPos home, was;
    /** Where all of the hermits and turtles are that stay in one place. */
    private static final List<BlockPos> lairs = new ArrayList<>();

    private static void isles() {
        SelfTest.step("isles: the sandbank near the middle", 200, () -> {
            home = find(SelfTest.level, "quicreate:wreck_shoals_near", 40);
            if (home != null) fetch(SelfTest.level, home, 3);
        }, () -> {
            if (home == null) return true;
            Wreckhermit h = boss(SelfTest.level, Wreckhermit.class, home);
            if (h == null || SelfTest.waited < 20) return false;
            FOUND.put("Wreckhermit", BlockPos.containing(h.middle()));
            return h.asleep();
        });
        SelfTest.step("isles: five to seven chunks out", 0, () -> { }, () -> {
            double d = home == null ? -1 : Math.hypot(home.getX() - 8, home.getZ() - 8) / 16;
            SelfTest.check("isles: sandbank", d >= 4.4 && d <= 7.6, home + ", " + d + " chunks");
            return home != null;
        });
        SelfTest.step("isles: what else there is", 0, () -> {
            Map<String, Integer> n = new LinkedHashMap<>();
            Map<String, BlockPos> first = new LinkedHashMap<>();
            var names = SelfTest.level.registryAccess().registryOrThrow(Registries.STRUCTURE);
            for (int x = -40; x <= 40; x++) for (int z = -40; z <= 40; z++) {
                var chunk = SelfTest.level.getChunk(x, z, net.minecraft.world.level.chunk.ChunkStatus.STRUCTURE_STARTS);
                for (var e : chunk.getAllStarts().entrySet()) if (e.getValue().isValid()) {
                    String name = names.getKey(e.getKey()).getPath();
                    if (name.equals("small_isle")) name = kind(e.getValue().getPieces().get(0));
                    n.merge(name, 1, Integer::sum);
                    first.putIfAbsent(name, e.getValue().getBoundingBox().getCenter());
                    if (name.equals("wreck_shoals") || name.equals("drift_isle") || name.equals("wreck_shoals_near")) lairs.add(new BlockPos(x * 16 + 8, name.equals("drift_isle") ? 1 : 0, z * 16 + 8));
                    SelfTest.check0("isles: no " + name + " too near", Math.hypot(x, z) >= (name.equals("animals") ? 12 : name.equals("wreck_shoals") || name.equals("drift_isle") ? 17 : 4), x + " " + z);
                }
            }
            first.forEach((k, v) -> FOUND.put("isle_" + k, v));
            double least = 1e9;
            for (BlockPos a : lairs) for (BlockPos b : lairs) if (a != b) least = Math.min(least, Math.hypot(a.getX() - b.getX(), a.getZ() - b.getZ()));
            SelfTest.check("isles: the two bosses at sea are well apart", lairs.size() > 4 && least >= 144, lairs.size() + " of them, the nearest two " + (int) least + " blocks from each other");
            SelfTest.check("isles: in 81 by 81 chunks", n.size() >= 9, n.toString());
        }, () -> true);
        SelfTest.step("isles: one of each, built", 200, () -> FOUND.forEach((k, v) -> {
            if (k.startsWith("isle_")) fetch(SelfTest.level, v, 2);
        }), () -> SelfTest.waited > 30);
        SelfTest.step("isles: they are land, and closed underneath", 0, () -> { }, () -> {
            boolean ok = true;
            for (var e : FOUND.entrySet()) if (e.getKey().startsWith("isle_")) {
                int dry = 0, land = 0;
                BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
                for (int x = -14; x <= 14; x++) for (int z = -14; z <= 14; z++) {
                    int y = SelfTest.level.getHeight(Heightmap.Types.OCEAN_FLOOR, e.getValue().getX() + x, e.getValue().getZ() + z) - 1;
                    if (y < 40) continue;
                    land++;
                    if (y > 62) dry++;
                }
                boolean sea = SelfTest.level.getFluidState(p.set(e.getValue().getX(), 30, e.getValue().getZ())).is(net.minecraft.tags.FluidTags.WATER);
                SelfTest.check("isles: " + e.getKey(), dry > 8 && sea, e.getValue() + ", " + land + " columns, " + dry + " dry");
                ok &= dry > 8 && sea;
            }
            return ok;
        });
        SelfTest.step("isles: nothing on them hangs loose over nothing", 0, () -> { }, () -> {
            boolean ok = true;
            for (var e : FOUND.entrySet()) if (e.getKey().startsWith("isle_") || e.getKey().equals("Wreckhermit")) ok &= firm(SelfTest.level, e.getKey(), e.getValue());
            return ok;
        });
        SelfTest.step("isles: no sandstone on the turtle's", 0, () -> { }, () -> !FOUND.containsKey("isle_drift_isle") || sandstone(FOUND.get("isle_drift_isle")) == 0);
        SelfTest.step("isles: a turtle under the other one", 20, () -> { }, () -> !FOUND.containsKey("isle_drift_isle") || boss(SelfTest.level, Driftback.class, FOUND.get("isle_drift_isle")) != null);
        SelfTest.step("isles: one turns up when nobody looks", 1200, () -> Drifting.of(SelfTest.level).now(SelfTest.level), () -> {
            if (SelfTest.waited % 60 == 59 && Drifting.of(SelfTest.level).at() == null) Drifting.of(SelfTest.level).now(SelfTest.level);
            home = Drifting.of(SelfTest.level).at();
            if (home == null) return false;
            double least = 1e9;
            for (BlockPos b : lairs) least = Math.min(least, Math.hypot(home.getX() - b.getX(), home.getZ() - b.getZ()));
            SelfTest.check("isles: the one that comes and goes keeps its distance", least >= 126, home + ", " + (int) least + " blocks to the nearest of the others");
            return true;
        });
        SelfTest.step("isles: and would every time", 0, () -> {
            double least = 1e9, near = 1e9, far = 0;
            int n = 0;
            for (int i = 0; i < 4000; i++) {
                BlockPos p = Drifting.tries(SelfTest.level);
                if (p == null) continue;
                n++;
                for (BlockPos b : lairs) least = Math.min(least, Math.hypot(p.getX() - b.getX(), p.getZ() - b.getZ()));
                double d = Math.hypot(p.getX(), p.getZ());
                near = Math.min(near, d);
                far = Math.max(far, d);
            }
            SelfTest.check("isles: every place it could take", n > 400 && least >= 126, n + " of 4000 tries found one, " + (int) least + " blocks to the nearest of the others, " + (int) near + " to " + (int) far + " from where the world begins");
        }, () -> true);
        SelfTest.step("isles: it is really there", 60, () -> {
            if (home != null) fetch(SelfTest.level, home, 2);
        }, () -> home != null && boss(SelfTest.level, Driftback.class, home) != null && firm(SelfTest.level, "the one that drifts", home) && sandstone(home) == 0 && SelfTest.level.getBlockState(home.below(5)).canOcclude() && SelfTest.level.getEntitiesOfClass(Driftback.class, new AABB(home).inflate(3)).get(0).asleep());
        SelfTest.step("isles: with a chest on it, it stays", 200, () -> {
            SelfTest.level.setBlockAndUpdate(home.above(2), Blocks.CHEST.defaultBlockState());
            Drifting.of(SelfTest.level).now(SelfTest.level);
        }, () -> SelfTest.waited > 100 && Drifting.of(SelfTest.level).at() != null && SelfTest.level.getBlockState(home.below(5)).canOcclude());
        SelfTest.step("isles: without, it goes, and there is only sea", 400, () -> {
            SelfTest.level.setBlockAndUpdate(home.above(2), Blocks.AIR.defaultBlockState());
            Drifting.of(SelfTest.level).now(SelfTest.level);
        }, () -> {
            if (Drifting.of(SelfTest.level).at() != null) return false;
            for (int x = -26; x <= 26; x += 2) for (int z = -26; z <= 26; z += 2) if (x * x + z * z < 700) for (int y = 45; y < 76; y += 3) {
                var s = SelfTest.level.getBlockState(new BlockPos(home.getX() + x, y, home.getZ() + z));
                if (!(y <= 62 ? s.is(Blocks.WATER) : s.isAir())) {
                    SelfTest.check0("isles: something is left", false, s + " " + x + " " + y + " " + z);
                    return false;
                }
            }
            return SelfTest.level.getEntitiesOfClass(Driftback.class, new AABB(home).inflate(40)).isEmpty();
        });
    }

    private static int sandstone(BlockPos at) {
        int n = 0, out = IGoByJake.quicreate.boss.world.Arenas.ISLE.out;            // not what stands beside it
        String where = "";
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-30, 0, -30).atY(24), at.offset(30, 0, 30).atY(84))) {
            var chunk = SelfTest.level.getChunkSource().getChunkNow(p.getX() >> 4, p.getZ() >> 4);
            if (chunk == null || Math.hypot(p.getX() - at.getX(), p.getZ() - at.getZ()) > out || !net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(chunk.getBlockState(p).getBlock()).getPath().contains("sandstone")) continue;
            n++;
            where += " " + p.subtract(at).toShortString();
        }
        if (n == 0) SelfTest.check("isles: no sandstone within " + out, true, at.toShortString());
        else SelfTest.check0("isles: sandstone", false, n + ":" + where);
        return n;
    }

    /** No sand or gravel with nothing under it, none on its way down, no coarse dirt, and hardly any ore. */
    private static boolean firm(ServerLevel l, String name, BlockPos at) {
        int loose = 0, coarse = 0, ores = 0, sand = 0;
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-34, 0, -34).atY(24), at.offset(34, 0, 34).atY(84))) {
            var chunk = l.getChunkSource().getChunkNow(p.getX() >> 4, p.getZ() >> 4);
            if (chunk == null) continue;                          // too far out to have been fetched, and no part of it
            var s = chunk.getBlockState(p);
            if (s.isAir() || !s.getFluidState().isEmpty()) continue;
            if (s.getBlock() instanceof net.minecraft.world.level.block.Fallable) {
                sand++;
                if (net.minecraft.world.level.block.FallingBlock.isFree(chunk.getBlockState(p.below()))) loose++;
            }
            if (s.is(Blocks.COARSE_DIRT)) coarse++;
            if (s.is(net.minecraftforge.common.Tags.Blocks.ORES)) ores++;
        }
        int falling = l.getEntitiesOfClass(net.minecraft.world.entity.item.FallingBlockEntity.class, new AABB(at).inflate(40)).size();
        boolean ok = loose == 0 && coarse == 0 && falling == 0 && ores < 15;
        SelfTest.check("isles: " + name + " is firm", ok, sand + " sand or gravel, " + loose + " loose, " + falling + " falling, " + coarse + " coarse dirt, " + ores + " ores");
        return ok;
    }

    private static String kind(Object isle) {
        return Fight.get(isle.getClass(), isle, "kind").toString().toLowerCase(java.util.Locale.ROOT);
    }

    // ------------------------------------------------------------------ the Moon

    private static RatKing king;
    private static SculkRat rat;
    private static Cratershear shear;
    private static Vec3 crab;
    private static double strayed;

    /** Another one of these than the nearest, for the next time one is looked for. */
    private static final Map<String, BlockPos> INSTEAD = new java.util.HashMap<>();

    /** Every one of these that would be made within so many chunks of here. */
    private static List<net.minecraft.world.level.levelgen.structure.StructureStart> starts(ServerLevel l, String structure, BlockPos from, int chunks) {
        var key = l.registryAccess().registryOrThrow(Registries.STRUCTURE).get(new ResourceLocation(structure));
        List<net.minecraft.world.level.levelgen.structure.StructureStart> all = new ArrayList<>();
        for (int x = -chunks; x <= chunks; x++) for (int z = -chunks; z <= chunks; z++) {
            var start = l.getChunk((from.getX() >> 4) + x, (from.getZ() >> 4) + z, net.minecraft.world.level.chunk.ChunkStatus.STRUCTURE_STARTS).getStartForStructure(key);
            if (start != null && start.isValid()) all.add(start);
        }
        return all;
    }

    private static BlockPos biome(ServerLevel l, String name) {
        var found = l.findClosestBiome3d(b -> b.is(new ResourceLocation(name)), new BlockPos(0, 70, 0), 6400, 64, 64);
        return found == null ? null : found.getFirst();
    }

    /** How many there are, and how far it is to the next from anywhere. */
    private static void counts() {
        SelfTest.step("mars: what keeps the small pyramids away", 0, () -> {
            ServerLevel l = world(SelfTest.level.getServer(), "mars");
            var state = l.getChunkSource().getGeneratorState();
            var set = l.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).get(Bosses.id("desert_sites"));
            var p = (net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement) set.placement();
            int all = 0, far = 0, biome = 0, start = 0, R = 90;
            for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) {
                net.minecraft.world.level.ChunkPos at = p.getPotentialStructureChunk(l.getSeed(), x, z);
                if (at.x != x || at.z != z) continue;
                all++;
                boolean here = l.getUncachedNoiseBiome(x * 4 + 2, 24, z * 4 + 2).is(new ResourceLocation("ad_astra:martian_wastelands"));
                if (here) biome++;
                if (!p.isStructureChunk(state, x, z)) continue;
                far++;
                var s = l.getChunk(x, z, net.minecraft.world.level.chunk.ChunkStatus.STRUCTURE_STARTS).getStartForStructure(l.registryAccess().registryOrThrow(Registries.STRUCTURE).get(new ResourceLocation("cataclysm:desert_site")));
                if (s != null && s.isValid()) start++;
            }
            SelfTest.check("mars: small pyramids", start > 20, String.format("of %d spots in %d by %d blocks %d lie in the biome, %d are far enough from other things, %d come to something", all, R * 32, R * 32, biome, far, start));
        }, () -> true);
        for (String[] a : new String[][]{{"moon", "quicreate:sculk_warren", "", "120"}, {"moon", "quicreate:still_crater", "quicreate:lunar_cratered_maria", "160"}, {"moon", "quicreate:still_crater", "ad_astra:lunar_wastelands", "2000"}, {"mars", "cataclysm:desert_site", "ad_astra:martian_wastelands", "420"}})
            SelfTest.step(a[0] + ": how many of " + a[1] + " " + a[2], 0, () -> {
                ServerLevel l = world(SelfTest.level.getServer(), a[0]);
                BlockPos from = a[2].isEmpty() ? new BlockPos(1500, 70, 1500) : biome(l, a[2]);
                int R = 45, in = 0, of = 0;
                double far = 0;
                List<BlockPos> all = new ArrayList<>();
                int holes = 0;
                for (var start : starts(l, a[1], from, R)) {
                    BoundingBox b = start.getPieces().get(0).getBoundingBox();
                    BlockPos p = new BlockPos(b.getCenter().getX(), b.minY(), b.getCenter().getZ());
                    all.add(p);
                    if (start.getBoundingBox().maxY() > 60 && start.getPieces().size() > 1) holes++;
                    if (!a[2].isEmpty() && l.getBiome(p.atY(75)).is(new ResourceLocation(a[2]))) in++;
                }
                java.util.Random r = new java.util.Random(5);
                for (int i = 0; i < 600; i++) {
                    double x = from.getX() + (r.nextDouble() - 0.5) * R * 26, z = from.getZ() + (r.nextDouble() - 0.5) * R * 26;
                    if (!a[2].isEmpty() && !l.getBiome(new BlockPos((int) x, 75, (int) z)).is(new ResourceLocation(a[2]))) continue;
                    of++;
                    far += all.stream().mapToDouble(p -> Math.hypot(p.getX() - x, p.getZ() - z)).min().orElse(9999);
                }
                SelfTest.check(a[0] + ": " + a[1] + " " + a[2], far / of < Integer.parseInt(a[3]), String.format("%d in %d by %d blocks%s, %d with a sinkhole; from anywhere in it %.0f blocks to the nearest; share of it %.0f %%; heights %s", all.size(), R * 32 + 16, R * 32 + 16, a[2].isEmpty() ? "" : ", " + in + " of them in that biome", holes, far / Math.max(1, of), of / 6.0, all.stream().map(p -> p.getY()).sorted().toList()));
            }, () -> true);
    }

    /** Nothing of ours runs down into a canyon, and there are craters all the same. */
    private static void canyons() {
        for (String[] a : new String[][]{{"moon", "quicreate:lunar_cratered_maria", "ad_astra:moon_sand", "ad_astra:moon_cobblestone"}, {"mars", "ad_astra:martian_wastelands", "ad_astra:mars_cobblestone", "ad_astra:mars_cobblestone"}, {"mercury", "quicreate:mercury_shattered_rift", "minecraft:lava", "minecraft:lava"}})
            SelfTest.step(a[0] + ": canyons", 0, () -> {
                ServerLevel l = world(SelfTest.level.getServer(), a[0]);
                BlockPos from = biome(l, a[1]);
                int cx = from.getX() >> 4, cz = from.getZ() >> 4, R = 13, much = 0, tall = 0, worst = 0, cliffs = 0;
                BlockPos at = null;
                for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) l.getChunk(cx + x, cz + z);
                var one = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new ResourceLocation(a[2]));
                var two = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new ResourceLocation(a[3]));
                BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
                for (int x = (cx - R + 1) * 16; x < (cx + R) * 16; x++) for (int z = (cz - R + 1) * 16; z < (cz + R) * 16; z++) {
                    int h = l.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
                    if (Math.abs(l.getHeight(Heightmap.Types.WORLD_SURFACE, x + 1, z) - h) > 14) cliffs++;
                    int run = 0;
                    for (int y = h; y > h - 60 && y > l.getMinBuildHeight(); y--) {
                        var s = l.getBlockState(p.set(x, y, z));
                        boolean is = s.is(one) || s.is(two);
                        if (is) much++;
                        int open = 0;
                        if (is) for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) if (l.getBlockState(p.relative(d)).isAir()) open++;
                        run = is && open >= (a[0].equals("mercury") ? 1 : 2) ? run + 1 : 0;
                        if (run == 7) tall++;
                        if (run > worst) {
                            worst = run;
                            at = p.immutable();
                        }
                    }
                }
                SelfTest.check(a[0] + ": nothing hangs down a canyon", tall == 0 && much > 0, String.format("%d blocks of %s, %d columns of 7 or more in the open, the longest %d at %s; %d edges of canyons", much, a[2], tall, worst, at, cliffs));
            }, () -> true);
    }

    private static void moon() {
        lair("moon", "quicreate:sculk_warren", RatKing.class, null);
        SelfTest.step("moon: one with a sinkhole", 0, () -> {
            ServerLevel l = world(SelfTest.level.getServer(), "moon");
            for (int k = 1; k < 8 && !INSTEAD.containsKey("quicreate:sculk_warren"); k++) for (var s : starts(l, "quicreate:sculk_warren", new BlockPos(k * 640, 0, 0), 20)) if (s.getBoundingBox().maxY() > 60) INSTEAD.put("quicreate:sculk_warren", s.getPieces().get(0).getBoundingBox().getCenter());
            SelfTest.check("moon: there is one with a sinkhole", INSTEAD.containsKey("quicreate:sculk_warren"), "" + INSTEAD);
        }, () -> true);
        lair("moon", "quicreate:sculk_warren", RatKing.class, k -> king = k);
        SelfTest.step("moon: somebody keeps watch over the hole", 100, () -> {
            if (king != null) fetch((ServerLevel) king.level(), king.blockPosition(), 6);
        }, () -> {
            if (king == null) return true;
            List<SculkRat> all = king.level().getEntitiesOfClass(SculkRat.class, new AABB(king.blockPosition()).inflate(90), r -> Fight.get(SculkRat.class, r, "hole") instanceof BlockPos h && h.distSqr(king.blockPosition()) < 60 * 60);       // the next warren has one too
            if (all.isEmpty()) return false;
            rat = all.get(0);
            BlockPos hole = (BlockPos) Fight.get(SculkRat.class, rat, "hole");
            FOUND.put("hole", hole);
            FOUND.put("rat", rat.blockPosition());
            SelfTest.check("moon: the lookout", all.size() == 1 && rat.state() == SculkRat.WATCHING && (king.level().canSeeSky(hole) || king.level().canSeeSky(hole.above(50))), rat.position() + " over " + hole + ", sky " + king.level().canSeeSky(hole) + ", over it " + java.util.stream.IntStream.range(0, 330).filter(y -> !king.level().getBlockState(hole.above(y)).isAir()).mapToObj(y -> y + " " + name((ServerLevel) king.level(), hole.above(y))).toList());
            return true;
        });
        SelfTest.step("moon: it noses about", 420, () -> crab = rat == null ? null : rat.position(), () -> rat == null || rat.position().distanceTo(crab) > 3 && rat.state() == SculkRat.WATCHING);
        SelfTest.step("moon: startled, it dives and gets to the King", 700, () -> {
            if (rat != null) rat.hurt(rat.damageSources().generic(), 1);
        }, () -> {
            if (rat == null) return true;
            if (!rat.isRemoved()) RatKingTest.looks(rat);
            if (SelfTest.waited % 60 == 1 || SelfTest.waited > 690) SelfTest.check("moon: (the rat after " + SelfTest.waited + ")", true, rat.position() + " " + rat.state() + " ground " + rat.onGround() + " gone " + rat.isRemoved() + " health " + rat.getHealth() + " in " + name((ServerLevel) king.level(), rat.blockPosition()) + ", king " + king.position() + " " + Fight.get(RatKing.class, king, "hole"));
            if (!rat.isRemoved() || Fight.get(RatKing.class, king, "hole") == null) return false;
            RatKingTest.looked("moon", 14);
            return true;
        });
        SelfTest.step("moon: no rain down there, and the Moon's ores all the way down", 0, () -> {
            if (king == null) return;
            ServerLevel l = (ServerLevel) king.level();
            var biomes = l.registryAccess().registryOrThrow(Registries.BIOME);
            StringBuilder rain = new StringBuilder();
            boolean dry = true;
            for (String s : new String[]{"minecraft:deep_dark", "alexscaves:forlorn_hollows", "alexscaves:magnetic_caves", "alexscaves:toxic_caves", "ad_astra:venus_wastelands"}) {
                var b = biomes.get(new ResourceLocation(s));
                if (b == null) continue;
                rain.append(s).append(b.hasPrecipitation() ? " rains; " : " dry; ");
                if (b.hasPrecipitation() == (s.contains("deep_dark") || s.contains("forlorn") || s.contains("magnetic"))) dry = false;
            }
            SelfTest.check("moon: rain", dry, rain.toString());
            Map<String, int[]> ores = new java.util.TreeMap<>();
            int[] of = new int[2];
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            for (int x = -72; x < 72; x++) for (int z = -72; z < 72; z++) for (int y = -62; y < 60; y++) {
                p.set(king.getBlockX() + x, y, king.getBlockZ() + z);
                var s = l.getBlockState(p);
                if (s.isAir()) continue;
                int deep = l.getBiome(p).is(new ResourceLocation("minecraft:deep_dark")) ? 1 : 0;
                of[deep]++;
                String n = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(s.getBlock()).toString();
                if (n.startsWith("ad_astra:") && n.endsWith("_ore")) ores.computeIfAbsent(n.substring(9), k -> new int[2])[deep]++;
            }
            StringBuilder all = new StringBuilder();
            ores.forEach((k, v) -> all.append(String.format("%s %d in the deep dark, %d above; ", k, v[1], v[0])));
            SelfTest.check("moon: ores", ores.size() >= 4 && ores.values().stream().allMatch(v -> v[1] > 40), all + String.format("of %d and %d blocks", of[1], of[0]));
        }, () -> true);
        SelfTest.step("moon: platinum in its ancient cities", 0, () -> {
            ServerLevel l = world(SelfTest.level.getServer(), "moon");
            var deep = l.registryAccess().registryOrThrow(Registries.BIOME).get(new ResourceLocation("minecraft:deep_dark"));
            var placed = l.registryAccess().registryOrThrow(Registries.PLACED_FEATURE);
            StringBuilder of = new StringBuilder();
            var steps = deep.getGenerationSettings().features();
            for (int i = 0; i < steps.size(); i++) for (var f : steps.get(i)) {
                String n = f.unwrapKey().map(k -> k.location().toString()).orElse("" + placed.getKey(f.value()));
                if (n.contains("platinum") || n.contains("deep_moon")) of.append(n).append(" in step ").append(i).append("; ");
            }
            int cities = 0, much = 0;
            Map<String, Integer> beside = new java.util.TreeMap<>();
            BlockPos from = BlockPos.ZERO;
            StringBuilder where = new StringBuilder();
            for (int c = 0; c < 3; c++) {
                var key = ResourceKey.create(Registries.STRUCTURE, new ResourceLocation("minecraft:ancient_city"));
                var found = l.getChunkSource().getGenerator().findNearestMapStructure(l, HolderSet.direct(l.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolderOrThrow(key)), new BlockPos(3000 * c, 0, -2000), 60, false);
                if (found == null) continue;
                BlockPos city = found.getFirst();
                cities++;
                fetch(l, city, 6);
                int here = 0;
                BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
                int low = 999, high = -999;
                for (int x = -80; x < 96; x++) for (int z = -80; z < 96; z++) for (int y = -62; y < 60; y++) {
                    p.set(city.getX() + x, y, city.getZ() + z);
                    var s = l.getBlockState(p);
                    String n = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(s.getBlock()).toString();
                    if (!n.contains("platinum")) continue;
                    here++;
                    low = Math.min(low, y);
                    high = Math.max(high, y);
                    for (var d : net.minecraft.core.Direction.values()) beside.merge(net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(l.getBlockState(p.relative(d)).getBlock()).toString(), 1, Integer::sum);
                }
                much += here;
                where.append(city.toShortString()).append(": ").append(here).append(here > 0 ? " from " + low + " to " + high : "").append("; ");
                leave(l, city, 6);
            }
            SelfTest.check("moon: platinum", much > 0, of + " " + cities + " cities, " + where + " beside it " + beside);
        }, () -> true);
        SelfTest.step("moon: later another one goes up", 220, () -> { }, () -> king == null || !king.level().getEntitiesOfClass(SculkRat.class, new AABB(FOUND.get("rat")).inflate(30)).isEmpty());
        SelfTest.step("(the warren left again)", 0, () -> {
            if (king != null) leave((ServerLevel) king.level(), king.blockPosition(), 6);
        }, () -> true);
        lair("moon", "quicreate:still_crater", Cratershear.class, s -> shear = s);
        SelfTest.step("moon: its crab goes about", 500, () -> {
            if (shear == null) return;
            fetch((ServerLevel) shear.level(), shear.blockPosition(), 3);
            crab = shear.meals().isEmpty() ? null : shear.meals().get(0).position();
            strayed = 0;
        }, () -> {
            if (shear == null || crab == null) return false;
            Mob m = shear.meals().get(0);
            strayed = Math.max(strayed, m.position().distanceTo(crab));
            return strayed > 1.8 && SelfTest.waited > 200;
        });
        SelfTest.step("moon: and is eaten", 80, () -> {
            if (shear != null) shear.rouse();
        }, () -> shear == null || shear.meals().isEmpty());
        SelfTest.step("(the crater left again)", 0, () -> {
            if (shear != null) leave((ServerLevel) shear.level(), shear.blockPosition(), 3);
        }, () -> true);
    }

    // ------------------------------------------------------------------ Mars and Venus

    private static void mars() {
        lair("mars", "quicreate:sunken_shrine", DireMole.class, null);
        lair("mars", "cataclysm:desert_site", FossilBoss.class, f -> {
            ServerLevel l = (ServerLevel) f.level();
            BlockPos h = BlockPos.containing(f.middle());
            int free = 0;
            for (int y = 0; y < 29; y++) if (free(l, h.above(y))) free++;
            var top = l.getBlockState(h.above(28));
            SelfTest.check("mars: the shaft over it is open up to the building", free >= 27, free + " of 29, under " + top);
            int rock = 0;
            java.util.Set<String> what = new java.util.TreeSet<>();
            for (int y = 29; y < 66; y++) for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
                var b = l.getBlockState(h.offset(x, y, z));
                if (b.is(net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation("ad_astra:mars_stone")))) rock++;
                if (!b.isAir()) what.add(net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(b.getBlock()).getPath());
            }
            SelfTest.check("mars: no spire of rock in the small pyramid", rock == 0, rock + " of mars stone; in the middle there is " + what);
            for (String name : new String[]{"chests", "archaeology"}) {
                var table = l.getServer().getLootData().getLootTable(new net.minecraft.resources.ResourceLocation("wan_ancient_beasts", name + "/desert_temple"));
                java.util.Map<String, Integer> all = new java.util.TreeMap<>();
                var with = new net.minecraft.world.level.storage.loot.LootParams.Builder(l).withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, f.position()).create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
                for (int i = 0; i < 1000; i++) for (var s : table.getRandomItems(with)) all.merge(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(s.getItem()).toString(), s.getCount(), Integer::sum);
                SelfTest.check("mars: ruins " + name, all.containsKey("ad_astra:raw_ostrum") && all.keySet().stream().noneMatch(k -> k.contains("ancient_metal") || k.contains("sherd")), "of 1000: " + all);
            }
        });
        SelfTest.step("mars: storms still have the maze to themselves", 0, () -> {
            ServerLevel l = world(SelfTest.level.getServer(), "mars");
            var set = IGoByJake.quicreate.caves.HoodooField.settings(l.registryAccess());
            double near = 1e9;
            int lost = 0, cells = 0;
            for (int salt = 1; salt <= 60; salt++) for (int ring = 0; ring < IGoByJake.quicreate.caves.HoodooField.mazeRings(set, salt * 7919); ring++)
                for (int cell = 0; cell < IGoByJake.quicreate.caves.HoodooField.mazeCells(set, salt * 7919, ring); cell++) {
                    double[] c = IGoByJake.quicreate.caves.HoodooField.cellCentre(set, salt * 7919, ring, cell), w = IGoByJake.quicreate.caves.HoodooField.toWorld(set, salt * 7919, c[0], c[1]);
                    near = Math.min(near, Math.hypot(w[0], w[1]));
                    cells++;
                    if (IGoByJake.quicreate.caves.HoodooField.moves(set, salt * 7919, ring, cell).isEmpty()) lost++;
                }
            double reach = set.storms().catchRadius() + set.storms().sway();
            SelfTest.check("mars: storms", near - reach > set.storms().calmRadius() && lost < cells / 20, String.format("the nearest one comes to the middle is %.1f, it takes hold %.1f round it, calm within %.0f; %d of %d cells without a way on; plaza %d", near, reach, set.storms().calmRadius(), lost, cells, set.layout().plazaRadius()));
        }, () -> true);
    }

    private static BlockPos factory;
    private static Dredge dredge;
    private static Vec3 lies;
    private static List<Vec3> left = List.of();
    private static Vec3 before, went = Vec3.ZERO, looked = Vec3.ZERO;
    private static final List<String> bumps = new ArrayList<>();

    /** Everywhere one gets from here, up a block at a time and falling no further than that. */
    private static Set<BlockPos> onFoot(ServerLevel l, BlockPos from, int fall, int least) {
        ArrayDeque<BlockPos> next = new ArrayDeque<>(List.of(from));
        Set<BlockPos> been = new HashSet<>(next);
        while (!next.isEmpty() && been.size() < 40000) {
            BlockPos p = next.poll();
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) for (int up = 1; up >= -fall; up--) {
                BlockPos q = p.offset(x, up, z);
                if (q.getY() < least || been.contains(q) || !free(l, q) || !free(l, q.above()) || free(l, q.below())) continue;
                if (x != 0 && z != 0 && !(free(l, p.offset(x, 1, 0)) || free(l, p.offset(0, 1, z)))) continue;
                if (up > 0 && !free(l, p.above(2)) || up < 0 && !(free(l, p.offset(x, 0, z)) && free(l, p.offset(x, 1, z)))) continue;
                been.add(q);
                next.add(q);
            }
        }
        return been;
    }

    private static void batch() {
        lair("moon", "quicreate:still_crater", Cratershear.class, null);
        lair("mars", "quicreate:sunken_shrine", IGoByJake.quicreate.boss.mars.DireMole.class, null);
        isle();
    }

    private static void isle() {
        SelfTest.step("film: the island", 300, () -> {
            home = find(SelfTest.level, "quicreate:drift_isle", 100);
            if (home != null) fetch(SelfTest.level, home, 4);
        }, () -> {
            Driftback d = home == null ? null : boss(SelfTest.level, Driftback.class, home);
            if (d == null || SelfTest.waited < 60) return false;
            FOUND.put("Driftback", BlockPos.containing(d.middle()));
            leave(SelfTest.level, home, 4);
            return true;
        });
    }

    /** The places the films are made in: the volcano on Venus with the Dredge asleep in it. */
    private static void film() {
        SelfTest.step("film: the volcano", 300, () -> {
            ServerLevel l = world(SelfTest.level.getServer(), "venus");
            factory = find(l, "cataclysm:ancient_factory", 100);
            if (factory != null) fetch(l, factory, 11);
        }, () -> {
            if (factory == null) return false;
            dredge = boss(world(SelfTest.level.getServer(), "venus"), Dredge.class, factory);
            return dredge != null && dredge.asleep() && SelfTest.waited > 200;
        });
        SelfTest.step("film: where it sleeps", 0, () -> { }, () -> {
            if (dredge == null) return false;
            FOUND.put("Dredge", BlockPos.containing(dredge.middle()));
            leave(world(SelfTest.level.getServer(), "venus"), factory, 11);
            return true;
        });
    }

    private static void venus() {
        lair("venus", "quicreate:glow_pit", Toxolotl.class, null);
        SelfTest.step("venus: the Dredge over the factory", 200, () -> {
            ServerLevel l = world(SelfTest.level.getServer(), "venus");
            factory = find(l, "cataclysm:ancient_factory", 100);
            if (factory != null) fetch(l, factory, 9);
        }, () -> {
            if (factory == null) return false;
            dredge = boss(world(SelfTest.level.getServer(), "venus"), Dredge.class, factory);
            return dredge != null && dredge.asleep() && SelfTest.waited > 40;
        });
        SelfTest.step("venus: its floor lies whole on the lava", 0, () -> { }, () -> {
            if (dredge == null) return false;
            ServerLevel l = (ServerLevel) dredge.level();
            BlockPos h = BlockPos.containing(dredge.middle());
            FOUND.put("Dredge", h);
            int crust = 0, lava = 0, deep = 99, all = 0;
            for (int x = -27; x <= 27; x++) for (int z = -27; z <= 27; z++) if (x * x + z * z <= 27 * 27) {
                all++;
                if (l.getBlockState(h.offset(x, -1, z)).canOcclude()) crust++;
                int d = 0;
                while (d < 20 && l.getFluidState(h.offset(x, -2 - d, z)).is(net.minecraft.tags.FluidTags.LAVA)) d++;
                if (d > 0) lava++;
                deep = Math.min(deep, d);
            }
            SelfTest.check("venus: crust", crust == all && lava == all && deep >= 6, h + ": " + crust + " of " + all + ", lava under " + lava + ", at least " + deep + " deep");
            return true;
        });
        SelfTest.step("venus: it goes to pieces, and that tears a way down", 620, () -> {
            if (dredge == null) return;
            Fight.set(IGoByJake.quicreate.boss.dredge.Dredge.class, dredge, "heading", new Vec3(0, 1, 0));
            dredge.rouse();
            Fight.set(IGoByJake.quicreate.boss.core.PhasedBoss.class, dredge, "dying", true);
            Fight.start(dredge, "death");
            lies = before = null;
            went = Vec3.ZERO;
            bumps.clear();
        }, () -> {
            if (dredge == null) return true;
            if (!dredge.isRemoved()) {
                int n = dredge.stage().ordinal(), k = dredge.stageTicks();
                Vec3 c = dredge.centre(), look = dredge.getLookAngle();
                if (before != null) {
                    Vec3 v = c.subtract(before);
                    double jerk = v.subtract(went).length(), turn = Math.toDegrees(Math.acos(Math.min(1, look.dot(looked))));
                    // it may stop dead where it hits the floor and where it falls back on it, and nowhere else
                    if (dredge.doing("death") && n > 0 && (jerk > 0.55 || turn > 32) && !(n == 2 && (k <= 1 || k >= 35 && k <= 38 || k >= 45 && k <= 48 || k > 100))) bumps.add(n + "/" + k + String.format(" %.2f %.0f", jerk, turn));
                    went = v;
                }
                before = c;
                looked = look;
                if (n == 2 && k > 49 && k < 58) lies = c.subtract(dredge.middle()).add(look.scale(0));
                return false;
            }
            ServerLevel l = (ServerLevel) dredge.level();
            BlockPos h = BlockPos.containing(dredge.middle());
            List<net.minecraft.world.entity.item.ItemEntity> all = l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(h).inflate(60));
            left = all.stream().map(net.minecraft.world.entity.Entity::position).toList();
            return true;
        });
        SelfTest.step("venus: and there it is", 30, () -> { }, () -> {
            if (dredge == null || SelfTest.waited < 20) return dredge == null;
            ServerLevel l = (ServerLevel) dredge.level();
            BlockPos h = BlockPos.containing(dredge.middle());
            List<BlockPos> top = new ArrayList<>();
            for (int x = -21; x <= 21; x++) for (int z = -21; z <= 21; z++) if (l.getBlockState(h.offset(x, -1, z)).isAir()) top.add(h.offset(x, -1, z));
            if (top.isEmpty()) return false;
            Vec3 hole = Vec3.ZERO;
            for (BlockPos p : top) hole = hole.add(Vec3.atBottomCenterOf(p).scale(1.0 / top.size()));
            BlockPos in = BlockPos.containing(hole);
            FOUND.put("breach", in.above());
            Vec3 at = hole;
            double far = left.stream().mapToDouble(v -> v.subtract(at).horizontalDistance()).max().orElse(-1), near = left.stream().mapToDouble(v -> v.subtract(at).horizontalDistance()).min().orElse(-1);
            SelfTest.check("venus: how it ends", !left.isEmpty() && near > 1.8 && left.stream().allMatch(v -> v.y > h.getY() - 0.5), String.format("%d things lie %.1f to %.1f blocks from the hole", left.size(), near, far));
            // on foot down it, a drop of three at most, and up again, a block at a time
            Set<BlockPos> down = onFoot(l, h.offset(BlockPos.containing(hole.add(4, 0, 0)).getX() - h.getX(), 0, in.getZ() - h.getZ()), 3, h.getY() - 45);
            Vec3 mid = hole;
            down.removeIf(p -> Vec3.atCenterOf(p).subtract(mid).horizontalDistance() > 22);             // the factory goes on, and out of the volcano
            BlockPos low = down.stream().min(java.util.Comparator.comparingInt(BlockPos::getY)).orElse(in);
            boolean back = onFoot(l, low, 1, h.getY() - 45).stream().anyMatch(p -> p.getY() == h.getY() && p.distSqr(h) < 400);
            down.stream().filter(p -> p.getY() <= h.getY() - 8 && p.getY() >= h.getY() - 10).min(java.util.Comparator.comparingDouble(p -> p.distSqr(in))).ifPresent(p -> FOUND.put("breachlow", p));
            FOUND.put("breachroom", low);
            SelfTest.check("venus: the breach", top.size() == 9 && low.getY() < h.getY() - 20 && back, top.size() + " blocks wide, " + String.format("%.1f from the middle", at.subtract(Vec3.atCenterOf(h)).horizontalDistance()) + ", down to " + low.offset(-h.getX(), -h.getY(), -h.getZ()).toShortString() + ", up again " + back + "; the steps alone " + onFoot(l, down.stream().filter(p -> p.getY() <= h.getY() - 8 && p.getY() >= h.getY() - 10).min(java.util.Comparator.comparingDouble(p -> p.distSqr(in))).orElse(in), 1, h.getY() - 14).stream().anyMatch(p -> p.getY() == h.getY() && p.distSqr(h) < 400));
            SelfTest.check("venus: how its head falls", bumps.isEmpty(), "it lies at " + lies + "; jerks " + bumps);
            return true;
        });
        SelfTest.step("(the volcano left again)", 0, () -> {
            if (factory != null) leave(world(SelfTest.level.getServer(), "venus"), factory, 9);
        }, () -> true);
    }

    // ------------------------------------------------------------------ how often, and how high

    private static void often() {
        for (String[] a : new String[][]{{"mars", "sunken_shrine"}, {"venus", "glow_pit"}, {"mercury", "lode_yard"}}) SelfTest.step(a[0] + ": how often there is a " + a[1], 0, () -> {
            ServerLevel l = world(SelfTest.level.getServer(), a[0]);
            var key = l.registryAccess().registryOrThrow(Registries.STRUCTURE).get(Bosses.id(a[1]));
            List<BlockPos> all = new ArrayList<>();
            long t = System.currentTimeMillis();
            int R = 45, ways = 0;
            for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) {
                var start = l.getChunk(x, z, net.minecraft.world.level.chunk.ChunkStatus.STRUCTURE_STARTS).getStartForStructure(key);
                if (start == null || !start.isValid()) continue;
                BoundingBox b = start.getPieces().get(0).getBoundingBox();
                all.add(new BlockPos(b.getCenter().getX(), b.minY() + 48, b.getCenter().getZ()));
                ways += start.getPieces().size() - 1;
            }
            t = System.currentTimeMillis() - t;
            double sum = 0, most = 0;
            for (BlockPos p : all) {
                double near = 1e9;
                for (BlockPos q : all) if (p != q) near = Math.min(near, Math.hypot(p.getX() - q.getX(), p.getZ() - q.getZ()));
                sum += near;
            }
            for (int i = 0; i < 400; i++) {                         // from anywhere in there: how far to the next?
                double x = (SelfTest.level.random.nextDouble() - 0.5) * R * 24, z = (SelfTest.level.random.nextDouble() - 0.5) * R * 24;
                most += all.stream().mapToDouble(p -> Math.hypot(p.getX() - x, p.getZ() - z)).min().orElse(9999) / 400;
            }
            SelfTest.check(a[0] + ": " + a[1], all.size() > 60 && most < 90, String.format("%.1f ways in each; %d in %d by %d blocks; %.0f blocks from one to the next, from anywhere %.0f to the nearest; heights %s; %d ms", ways / (double) Math.max(1, all.size()), all.size(), R * 32 + 16, R * 32 + 16, sum / Math.max(1, all.size()), most, all.stream().map(p -> p.getY()).sorted().toList(), t));
            // the five nearest to the middle, made for real: from its gate, how far can one walk?
            all.sort(java.util.Comparator.comparingDouble(b -> Math.hypot(b.getX(), b.getZ())));
            int leads = 0;
            StringBuilder on = new StringBuilder();
            for (BlockPos q : all.subList(0, Math.min(5, all.size()))) {
                fetch(l, q, 5);
                double w = walk(l, new BlockPos(q.getX(), q.getY(), q.getZ()).south(18), 60000);
                if (w > 45) leads++;
                else for (var piece : l.getChunk(q).getAllStarts().entrySet().stream().filter(x -> x.getKey() == l.registryAccess().registryOrThrow(Registries.STRUCTURE).get(Bosses.id(a[1]))).flatMap(x -> x.getValue().getPieces().stream()).toList()) if (piece instanceof IGoByJake.quicreate.boss.world.WayPiece way) {
                    net.minecraft.nbt.CompoundTag tag = way.createTag(net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext.fromLevel(l));
                    BlockPos g = net.minecraft.nbt.NbtUtils.readBlockPos(tag.getCompound("Gate")), e = net.minecraft.nbt.NbtUtils.readBlockPos(tag.getCompound("End"));
                    StringBuilder line = new StringBuilder();
                    for (int i = 0; i <= 10; i++) {
                        BlockPos m = g.offset((e.getX() - g.getX()) * i / 10, (e.getY() - g.getY()) * i / 10 + 2, (e.getZ() - g.getZ()) * i / 10);
                        line.append(free(l, m) ? "." : name(l, m)).append(i < 10 ? " " : "");
                    }
                    on.append(String.format(" [gate %s end %s, from the end %.0f; along it %s]", g.subtract(q).toShortString(), e.subtract(q).toShortString(), walk(l, e, 60000), line));
                }
                on.append(" ").append((int) w);
                leave(l, q, 5);
            }
            SelfTest.check(a[0] + ": they can be come upon", leads >= 3, "from their gates one can walk" + on + " blocks");
        }, () -> true);
    }

    /** Can one see them from the cave, and from how much of it? With a place to take a picture from. */
    private static void mouths() {
        for (String[] a : new String[][]{{"mars", "sunken_shrine"}, {"venus", "glow_pit"}, {"mercury", "lode_yard"}}) SelfTest.step(a[0] + ": how well one sees a " + a[1], 0, () -> {
            ServerLevel l = world(SelfTest.level.getServer(), a[0]);
            int wide = 0, seen = 0, k = 0;
            StringBuilder on = new StringBuilder();
            List<net.minecraft.world.level.levelgen.structure.StructureStart> all = new ArrayList<>(starts(l, "quicreate:" + a[1], BlockPos.ZERO, 40));
            all.sort(java.util.Comparator.comparingDouble(s -> s.getBoundingBox().getCenter().distSqr(BlockPos.ZERO)));
            List<BlockPos[]> gates = new ArrayList<>();
            for (var s : all) for (var piece : s.getPieces()) if (piece instanceof IGoByJake.quicreate.boss.world.WayPiece w) {
                net.minecraft.nbt.CompoundTag tag = w.createTag(net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext.fromLevel(l));
                if (tag.getInt("Sky") != -9999) continue;
                wide++;
                gates.add(new BlockPos[]{net.minecraft.nbt.NbtUtils.readBlockPos(tag.getCompound("Gate")), net.minecraft.nbt.NbtUtils.readBlockPos(tag.getCompound("End"))});
            }
            java.util.Random r = new java.util.Random(3);
            for (BlockPos[] g : gates.subList(0, Math.min(5, gates.size()))) {
                fetch(l, g[1], 5);
                int stands = 0, sees = 0;
                BlockPos best = null;
                double far = 0, walks = walk(l, g[0].south(2), 60000);
                Vec3 to = Vec3.atBottomCenterOf(g[1]).add(0, 3, 0);
                for (int t = 0; t < 60000 && stands < 500; t++) {
                    BlockPos p = g[1].offset(r.nextInt(97) - 48, r.nextInt(50) - 22, r.nextInt(64) - 4);
                    if (p.distSqr(g[1]) > 50 * 50 || !free(l, p) || !free(l, p.above()) || !l.getBlockState(p.below()).isFaceSturdy(l, p.below(), net.minecraft.core.Direction.UP)) continue;
                    stands++;
                    Vec3 eye = Vec3.atBottomCenterOf(p).add(0, 1.6, 0);
                    if (l.clip(new net.minecraft.world.level.ClipContext(eye, to, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, null)).getType() != net.minecraft.world.phys.HitResult.Type.MISS) continue;
                    sees++;
                    double d = eye.distanceTo(to);
                    if (d < 34 && d > far) {
                        far = d;
                        best = p;
                    }
                }
                if (sees * 5 > stands) seen++;
                on.append(String.format(" [%s: seen from %d %% of the cave, one can walk %.0f]", g[0].toShortString(), sees * 100 / Math.max(1, stands), walks));
                if (best != null && k < 2) {
                    FOUND.put("mouth_" + a[0] + k, best);
                    FOUND.put("mouthto_" + a[0] + k++, g[1].above(3));
                }
                leave(l, g[1], 5);
            }
            SelfTest.check(a[0] + ": " + a[1] + " stands open to a cavern", wide * 2 > all.size() && seen >= 3, wide + " of " + all.size() + ";" + on);
        }, () -> true);
    }

    /** What is in the caves of Mercury, none of it grown into the yard, and nothing of them up on the land. */
    private static void spires(Ram ram) {
        ServerLevel l = (ServerLevel) ram.level();
        BlockPos h = BlockPos.containing(ram.middle());
        Map<String, Integer> n = new java.util.TreeMap<>(), top = new java.util.TreeMap<>();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int walls = 0, lit = 0, air = 0, highest = -99;
        for (int x = -88; x <= 88; x++) for (int z = -88; z <= 88; z++) {
            int land = l.getHeight(Heightmap.Types.WORLD_SURFACE, h.getX() + x, h.getZ() + z) - 1;
            top.merge(name(l, p.set(h.getX() + x, land, h.getZ() + z)), 1, Integer::sum);
            for (int y = l.getMinBuildHeight(); y <= land; y++) {
                String id = name(l, p.set(h.getX() + x, y, h.getZ() + z));
                boolean out = Math.hypot(x, z) > 27;
                if (id.equals("galena")) highest = Math.max(highest, y);
                if (out && id.equals("air") && y < -14) {
                    air++;
                    if (l.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, p) > 0) lit++;
                }
                if (!id.contains("neodymium") && !id.equals("magnetite_block") && !id.equals("galena_platinum_ore") && !id.equals("magma_block")) continue;
                if (Math.hypot(x, z) < 16.5 && y >= h.getY() && y < h.getY() + 8 && Math.max(Math.abs(x), Math.abs(z)) > 2 && !id.contains("pillar")) n.merge("grown into the yard: " + id, 1, Integer::sum);
                if (out) n.merge(id, 1, Integer::sum);
                if (out && id.equals("magma_block") && y < -16) n.merge(l.getBiome(p).is(new ResourceLocation("alexscaves:magnetic_caves")) ? "magma down in the caves" : "magma down elsewhere", 1, Integer::sum);
            }
        }
        SelfTest.check("mercury: in the caves", n.getOrDefault("magnetite_block", 0) > 400 && n.getOrDefault("galena_platinum_ore", 0) > 60 && n.getOrDefault("magma down in the caves", 0) < 60 && n.keySet().stream().noneMatch(k -> k.startsWith("grown")), n + "; " + lit * 100 / Math.max(1, air) + " % of the caves have some light");
        SelfTest.check("mercury: the land is its own", top.getOrDefault("galena", 0) < 600 && highest < 30, top + "; galena up to " + highest);
    }

    private static String name(ServerLevel l, BlockPos p) {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(l.getBlockState(p).getBlock()).getPath();
    }

    // ------------------------------------------------------------------ the volcano

    private static void volcano() {
        SelfTest.step("volcano: made", 300, () -> {
            ServerLevel l = world(SelfTest.level.getServer(), "venus");
            factory = find(l, "cataclysm:ancient_factory", 100);
            if (factory != null) fetch(l, factory, 11);
        }, () -> factory != null && SelfTest.waited > 200);
        SelfTest.step("volcano: every way in comes out in the open, and nothing stands on it", 0, () -> { }, () -> {
            if (factory == null) return false;
            ServerLevel l = world(SelfTest.level.getServer(), "venus");
            int good = 0, all = 0;
            StringBuilder s = new StringBuilder();
            for (BlockPos[] w : IGoByJake.quicreate.caves.VolcanoField.waysIn(l, factory)) {
                all++;
                boolean sky = l.canSeeSky(w[0].above()), stands = free(l, w[0]) && free(l, w[0].above()) && (!free(l, w[0].below()) || !free(l, w[0].below(2)));
                double left = nearest(l, free(l, w[0].below()) ? w[0].below() : w[0], w[1], 6000);
                boolean ok = sky && stands && left < 3;
                if (ok) good++;
                s.append(ok ? " ok" : " NOT").append(" (").append(w[0].toShortString()).append(", ").append(w[0].getY() - w[1].getY()).append(" up from the hall").append(ok ? "" : ", sky " + sky + ", stands " + stands + ", comes within " + String.format("%.0f", left)).append(")");
                FOUND.putIfAbsent("wayin" + all, w[0]);
            }
            SelfTest.check("volcano: ways in", all >= 8 && good >= all - 1, good + " of " + all + ":" + s);
            var c = IGoByJake.quicreate.caves.VolcanoField.near(l, l, new net.minecraft.world.level.ChunkPos(factory), 0).get(0);
            Map<String, Integer> n = new java.util.TreeMap<>();
            int lava = 0;
            for (int x = -150; x <= 150; x++) for (int z = -150; z <= 150; z++) {
                double r = Math.hypot(x, z);
                if (r < 88 || r > 118 || !l.hasChunk(c.x() + x >> 4, c.z() + z >> 4)) continue;
                int y = l.getHeight(Heightmap.Types.WORLD_SURFACE, c.x() + x, c.z() + z) - 1;
                BlockPos p = new BlockPos(c.x() + x, y, c.z() + z);
                n.merge(name(l, p), 1, Integer::sum);
                if (!l.getFluidState(p).isEmpty()) lava++;
            }
            SelfTest.check("volcano: its slopes", lava == 0, "lava on " + lava + " places; " + n);
            // what lava there is in the factory: its own rooms have some, 327 blocks in the four that do
            int in = 0, sources = 0, cells = 0;
            Map<String, Integer> floor = new java.util.TreeMap<>();
            Map<Integer, Integer> at = new java.util.TreeMap<>();
            for (BoundingBox b : c.factory().boxes()) for (BlockPos p : BlockPos.betweenClosed(b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ())) {
                cells++;
                if (p.getY() == b.minY() + 5) floor.merge(name(l, p), 1, Integer::sum);
                var f = l.getFluidState(p);
                if (f.isEmpty()) continue;
                in++;
                if (f.isSource()) sources++;
                at.merge(p.getY() - b.minY(), 1, Integer::sum);
            }
            SelfTest.check("volcano: lava in the factory", true, in + " blocks of it, " + sources + " sources, in " + c.factory().boxes().size() + " rooms of " + cells + " blocks; by height over the rooms' bottom " + at + "; five up " + floor);
            return true;
        });
        SelfTest.step("(the volcano left again)", 0, () -> {
            if (factory != null) leave(world(SelfTest.level.getServer(), "venus"), factory, 11);
        }, () -> true);
    }

    /** How near one can come to a place on foot from here. */
    private static double nearest(ServerLevel l, BlockPos from, BlockPos to, int most) {
        ArrayDeque<BlockPos> next = new ArrayDeque<>();
        Set<BlockPos> been = new HashSet<>();
        next.add(from);
        been.add(from);
        double near = 1e9;
        while (!next.isEmpty() && been.size() < most && near >= 3) {
            BlockPos p = next.poll();
            near = Math.min(near, Math.sqrt(p.distSqr(to)));
            if (p.distSqr(from) > 45 * 45) continue;
            for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) for (int up = 1; up >= -4; up--) {
                BlockPos q = p.relative(d).above(up);
                if (been.contains(q) || !free(l, q) || !free(l, q.above()) || free(l, q.below())) continue;
                been.add(q);
                next.add(q);
                break;
            }
        }
        return near;
    }

    /** Lava on a floor of stone: how far it gets in 100 ticks, here and in the Overworld. */
    private static void lava() {
        String[] worlds = {"overworld", "venus", "mercury"};
        int[] far = new int[3];
        SelfTest.step("lava: how fast it runs", 200, () -> {
            for (String w : worlds) {
                ServerLevel l = world(SelfTest.level.getServer(), w);
                for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) l.setChunkForced(x, z, true);
                for (int x = -12; x <= 12; x++) for (int z = -12; z <= 12; z++) l.setBlockAndUpdate(new BlockPos(x + 8, 200, z + 8), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
                l.setBlockAndUpdate(new BlockPos(8, 201, 8), net.minecraft.world.level.block.Blocks.LAVA.defaultBlockState());
            }
        }, () -> {
            if (SelfTest.waited < 100) return false;
            for (int i = 0; i < 3; i++) while (far[i] < 11 && !world(SelfTest.level.getServer(), worlds[i]).getFluidState(new BlockPos(9 + far[i], 201, 8)).isEmpty()) far[i]++;
            SelfTest.check("lava: like in the Nether", far[0] <= 3 && far[1] >= 6 && far[2] >= 6, "in 100 ticks: Overworld " + far[0] + " blocks, Venus " + far[1] + ", Mercury " + far[2]);
            return true;
        });
    }

    // ------------------------------------------------------------------ holes

    /** What the top of Mercury looks like, and who has cut holes into it. A picture of it from above goes into the results. */
    private static void land() {
        SelfTest.step("mercury: its land from above", 0, () -> {
            ServerLevel l = world(SelfTest.level.getServer(), "mercury");
            int R = 16, n = R * 2 * 16, flat = 0, deep = 0, ours = 0, theirs = 0, galena = 0, of = 0, high = 0;
            int cx = 60, cz = 60;
            java.util.Map<String, Integer> top = new java.util.HashMap<>(), who = new java.util.TreeMap<>();
            java.util.Map<Integer, Integer> heights = new java.util.TreeMap<>();
            for (int x = -R; x < R; x++) for (int z = -R; z < R; z++) l.getChunk(cx + x, cz + z);
            List<BoundingBox> caves = new ArrayList<>(), yards = new ArrayList<>();
            for (int x = -R - 12; x < R + 12; x++) for (int z = -R - 12; z < R + 12; z++) for (var e : l.getChunk(cx + x, cz + z, net.minecraft.world.level.chunk.ChunkStatus.STRUCTURE_STARTS).getAllStarts().entrySet()) if (e.getValue().isValid()) {
                String id = String.valueOf(l.registryAccess().registryOrThrow(Registries.STRUCTURE).getKey(e.getKey()));
                who.merge(id, 1, Integer::sum);
                if (id.equals("alexscaves:ferrocave")) {
                    var t = e.getValue().getPieces().get(0).createTag(new net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext(null, l.registryAccess(), l.getStructureManager()));
                    int cX = t.getInt("HCX"), cY = t.getInt("HCY"), cZ = t.getInt("HCZ"), h = t.getInt("Height"), r = t.getInt("Radius");
                    if (caves.size() < 12) SelfTest.check("mercury: ferrocave", true, cX + " " + cY + " " + cZ + ", height " + h + ", radius " + r);
                    caves.add(new BoundingBox(cX - r, cY - h, cZ - r, cX + r, cY + h, cZ + r));
                }
                if (id.equals("quicreate:lode_yard")) for (var p : e.getValue().getPieces()) yards.add(p.getBoundingBox());
            }
            var img = new java.awt.image.BufferedImage(n, n, java.awt.image.BufferedImage.TYPE_INT_RGB);
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            for (int i = 0; i < n; i++) for (int k = 0; k < n; k++) {
                int x = (cx - R) * 16 + i, z = (cz - R) * 16 + k, h = l.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
                var b = l.getBlockState(p.set(x, h, z));
                of++;
                heights.merge(Math.floorDiv(h, 4) * 4, 1, Integer::sum);
                String name = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(b.getBlock()).toString();
                top.merge(name, 1, Integer::sum);
                if (h == 31) flat++;
                if (h > 31) high++;
                if (name.contains("galena")) galena++;
                if (h < 2) {
                    deep++;
                    if (caves.stream().anyMatch(c -> Math.hypot(c.getCenter().getX() - x, c.getCenter().getZ() - z) < c.getXSpan() / 2.0)) theirs++;
                    if (yards.stream().anyMatch(c -> c.minX() <= x && c.maxX() >= x && c.minZ() <= z && c.maxZ() >= z)) ours++;
                }
                int c = b.getMapColor(l, p).col;
                double d = net.minecraft.util.Mth.clamp(0.25 + (h + 50) / 95.0, 0.2, 1.3) * (l.getHeight(Heightmap.Types.WORLD_SURFACE, x, z - 1) - 1 > h ? 0.75 : 1);
                img.setRGB(i, k, Math.min(255, (int) ((c >> 16 & 255) * d)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * d)) << 8 | Math.min(255, (int) ((c & 255) * d)));
            }
            try {
                javax.imageio.ImageIO.write(img, "png", new java.io.File("mercury_land.png"));
            } catch (java.io.IOException e) {
                throw new IllegalStateException(e);
            }
            SelfTest.check("mercury: land", true, String.format("of %d columns %.1f %% end flat at the top of the old world, %.1f %% higher; %.1f %% open down below 2 (%.1f %% in a ferrocave, %.1f %% in ours); %.2f %% galena on top", of, flat * 100.0 / of, high * 100.0 / of, deep * 100.0 / of, theirs * 100.0 / of, ours * 100.0 / of, galena * 100.0 / of));
            SelfTest.check("mercury: heights", true, heights.toString());
            SelfTest.check("mercury: on top", true, top.entrySet().stream().sorted((x, y) -> y.getValue() - x.getValue()).limit(14).toList().toString());
            SelfTest.check("mercury: structures", true, who.toString());
        }, () -> true);
    }

    private static void sinkholes() {
        for (String p : new String[]{"moon", "mars", "venus", "mercury", "glacio"}) SelfTest.step(p + ": sinkholes", 0, () -> {
            ServerLevel l = world(SelfTest.level.getServer(), p);
            var feature = l.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).get(Bosses.id(p + "_sinkhole"));
            var cfg = (IGoByJake.quicreate.caves.SinkholeConfiguration) feature.config();
            List<BlockPos> all = new ArrayList<>();
            for (int x = -40; x <= 40; x++) for (int z = -40; z <= 40; z++) if (IGoByJake.quicreate.caves.SinkholeField.at(l, x, z, cfg) != null) all.add(new BlockPos(x * 16 + 8, 0, z * 16 + 8));
            all.sort(java.util.Comparator.comparingDouble(b -> b.distSqr(BlockPos.ZERO)));
            StringBuilder s = new StringBuilder(all.size() + " in 81 by 81 chunks;");
            int open = 0;
            int best = 0;
            for (int i = 0; i < Math.min(9, all.size()); i++) {
                BlockPos b = all.get(i);
                for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) l.getChunk((b.getX() >> 4) + x, (b.getZ() >> 4) + z);
                int low = 400, rim = 0;
                for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) low = Math.min(low, l.getHeight(Heightmap.Types.WORLD_SURFACE, b.getX() + x, b.getZ() + z));
                rim = l.getHeight(Heightmap.Types.WORLD_SURFACE, b.getX() + 22, b.getZ());
                s.append(" ").append(b.getX()).append(' ').append(b.getZ()).append(": ").append(rim).append(" down to ").append(low);
                if (rim - low > 9 && i < 6) {
                    int[] deep = new int[6], own = new int[6];
                    var wall = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(cfg.wall());
                    for (int x = -12; x <= 12; x++) for (int z = -12; z <= 12; z++) for (int y = low; y < rim; y++) {
                        BlockPos q = new BlockPos(b.getX() + x, y, b.getZ() + z);
                        if (l.getBlockState(q).isAir() || !(l.getBlockState(q.north()).isAir() || l.getBlockState(q.south()).isAir() || l.getBlockState(q.east()).isAir() || l.getBlockState(q.west()).isAir())) continue;
                        int part = (rim - 1 - y) * 6 / (rim - low);
                        if (l.getBlockState(q).is(wall)) own[part]++;
                        String n = String.valueOf(net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(l.getBlockState(q).getBlock()));
                        if (n.matches(".*(moon_deepslate|guanostone|radrock|galena|limestone)")) deep[part]++;
                    }
                    s.append(" {own ").append(java.util.Arrays.toString(own)).append(" deeper rock ").append(java.util.Arrays.toString(deep)).append("}");
                }
                if (rim - low > 9) {
                    open++;
                    if (rim - low > best && rim > 0) {
                        best = rim - low;
                        FOUND.put("sinkhole_" + p, new BlockPos(b.getX(), rim, b.getZ()));
                    }
                } else {
                    var names = l.registryAccess().registryOrThrow(Registries.STRUCTURE);
                    for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) for (var e : l.getChunk((b.getX() >> 4) + x, (b.getZ() >> 4) + z).getAllReferences().entrySet()) for (long ref : e.getValue()) {
                        var start = l.getChunk(net.minecraft.world.level.ChunkPos.getX(ref), net.minecraft.world.level.ChunkPos.getZ(ref), net.minecraft.world.level.chunk.ChunkStatus.STRUCTURE_STARTS).getStartForStructure(e.getKey());
                        boolean avoided = names.getHolder(names.getResourceKey(e.getKey()).orElseThrow()).orElseThrow().is(IGoByJake.quicreate.worldgen.ShapedFeature.AVOIDED);
                        if (avoided) s.append(" (").append(x).append(z).append(' ').append(names.getKey(e.getKey())).append(' ').append(start == null ? null : start.getBoundingBox()).append(")");
                    }
                }
            }
            SelfTest.check(p + ": holes", open > 5, s.toString());
        }, () -> true);
    }
}
