package IGoByJake.quicreate.boss.client;

import IGoByJake.quicreate.boss.HomeTest;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Build-only: pictures of the places the home test has found, in the world it found them in. */
final class HomeDemo {
    private static final Map<String, BlockPos> FOUND = new LinkedHashMap<>();

    static Map<String, Runnable> all() {
        try {
            for (String line : Files.readAllLines(Path.of("saves/homes/found.txt"))) {
                String[] a = line.split(" ");
                FOUND.put(a[0], new BlockPos(Integer.parseInt(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3])));
            }
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
        Map<String, Runnable> all = new LinkedHashMap<>();
        all.put("isles", () -> {
            at("home_bank", "overworld", "Wreckhermit", new Vec3(34, 24, 40), new Vec3(0, 0, 0), new Vec3(-20, 5, 30), new Vec3(0, 1, 0), new Vec3(38, -16, 20), new Vec3(0, -9, 0));
            FOUND.keySet().stream().filter(k -> k.startsWith("isle_") && !k.contains("wreck")).toList().forEach(k -> {
                double f = k.contains("drift") ? 2 : 1;
                BlockPos p = FOUND.get(k);
                FOUND.put(k, new BlockPos(p.getX(), 63, p.getZ()));
                at("home_" + k, "overworld", k, new Vec3(13 * f, 8 * f, 14 * f), new Vec3(0, 0, 0), new Vec3(-16 * f, 2.2, 8 * f), new Vec3(0, 1, 0), new Vec3(16 * f, -9, 6 * f), new Vec3(0, -4, 0));
            });
        });
        all.put("moon", () -> {
            at("home_hole", "moon", "rat", new Vec3(12, 9, 12), new Vec3(-10, 0, -2), new Vec3(5, 2.5, 6), new Vec3(0, 0.5, 0), new Vec3(-15, 14, -2), new Vec3(-17, -20, -2));
            at("home_warren", "moon", "RatKing", new Vec3(0, 8, 19), new Vec3(0, 3, -4), new Vec3(0, 2, 41), new Vec3(0, 2, 20), new Vec3(3, 3, 44), new Vec3(0, 26, 45));
            at("home_crater", "moon", "Moonshear", new Vec3(30, 16, 26), new Vec3(0, 0, 0), new Vec3(-12, 4, 12), new Vec3(0, 1, 0), new Vec3(-3, 3, 11), new Vec3(0, 1, 0));
            for (int i = 0; i < 4; i++) Demo.shot("home_crab_" + i, 60, p -> { });
        });
        all.put("mars", () -> {
            at("home_boneyard", "mars", "FossilBoss", new Vec3(-20, 9, 14), new Vec3(6, 4, -6), new Vec3(3, 2, 20), new Vec3(-2, 18, -4), new Vec3(2, 1.6, -6), new Vec3(0, 30, 0));
            at("home_site", "mars", "FossilBoss", new Vec3(46, 78, 50), new Vec3(0, 42, 0), new Vec3(1.5, 40, 1), new Vec3(0, 20, 0));
            at("home_shrine", "mars", "DireMole", new Vec3(-18, 8, 14), new Vec3(4, 2, -4), new Vec3(2, 3, 40), new Vec3(0, 2, 20));
        });
        all.put("venus", () -> {
            at("home_crust", "venus", "Dredge", new Vec3(46, 22, 30), new Vec3(0, 0, 0), new Vec3(-20, 60, -45), new Vec3(0, 0, 0), new Vec3(0, 6, 34), new Vec3(0, 0, 0));
            at("home_breach", "venus", "breach", new Vec3(4, 5, 4), new Vec3(0, -4, 0), new Vec3(0, -2, 0), new Vec3(0.4, -20, 0));
            at("home_pit", "venus", "Toxolotl", new Vec3(-12, 6, 9), new Vec3(4, 2, -4), new Vec3(2, 3, 34), new Vec3(0, 2, 14));
        });
        all.put("mercury", () -> at("home_yard", "mercury", "Ram", new Vec3(-12, 6, 9), new Vec3(4, 2, -4), new Vec3(2, 3, 36), new Vec3(0, 2, 16)));
        all.put("sinkholes", () -> {
            for (String w : new String[]{"moon", "mars", "venus", "mercury", "glacio"}) at("home_sinkhole_" + w, w, "sinkhole_" + w, new Vec3(17, 15, 17), new Vec3(0, -6, 0), new Vec3(1, 12, 1), new Vec3(0, -30, 0));
        });
        return all;
    }

    /** Goes there, waits until it is drawn, and takes one picture for each pair of places: from, to, measured from the spot. */
    private static void at(String name, String world, String spot, Vec3... looks) {
        if (!FOUND.containsKey(spot)) return;
        for (int i = 0; i < looks.length; i += 2) {
            Vec3 from = looks[i], to = looks[i + 1];
            Demo.shot(name + "_" + i / 2, i == 0 ? 260 : 60, p -> stand(p, world, Vec3.atBottomCenterOf(FOUND.get(spot)), from, to));
        }
    }

    private static void stand(ServerPlayer p, String world, Vec3 spot, Vec3 from, Vec3 to) {
        ServerLevel l = HomeTest.world(p.server, world);
        p.setGameMode(GameType.SPECTATOR);
        l.setDayTime(5000);
        Vec3 at = spot.add(from), d = spot.add(to).subtract(at);
        p.teleportTo(l, at.x, at.y - 1.62, at.z, (float) Math.toDegrees(Math.atan2(-d.x, d.z)), (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())));
    }
}
