package IGoByJake.quicreate.boss.client;

import IGoByJake.quicreate.boss.HomeTest;
import IGoByJake.quicreate.boss.SpeedTest;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Map;
import java.util.TreeMap;

/** Build-only: what it costs to stand about on each planet, for the server and for the screen. */
final class Perf {
    private static SpeedTest.Sampler server, screen;
    private static long since, frames;
    private static int ticks;
    private static double particles;

    static void frame() {
        frames++;
    }

    static void tick(Minecraft mc) {
        if (server == null) return;
        ticks++;
        particles += Integer.parseInt(mc.particleEngine.countParticles().trim());
    }

    static void script() {
        for (String w : new String[]{"moon", "mars", "venus", "mercury", "glacio"}) for (int[] at : new int[][]{{3000, 3000}, {-3500, 2200}}) {
            measure("perf_" + w + "_" + (at[0] > 0 ? 0 : 1), w, l -> {
                l.getChunk(at[0] >> 4, at[1] >> 4);
                return new BlockPos(at[0], l.getHeight(Heightmap.Types.MOTION_BLOCKING, at[0], at[1]) + 1, at[1]);
            });
        }
    }

    /** Under the ground of Glacio, and on it. */
    static void glacio(Map<String, BlockPos> found) {
        for (String b : new String[]{"in_abyssal_chasm", "in_primordial_caves"}) if (found.containsKey(b)) measure("perf_" + b, "glacio", l -> found.get(b));
        for (int k = 0; k < 2; k++) {
            int x = 3000 + 900 * k;
            measure("perf_glacio_top_" + k, "glacio", l -> {
                l.getChunk(x >> 4, x >> 4);
                return new BlockPos(x, l.getHeight(Heightmap.Types.MOTION_BLOCKING, x, x) + 1, x);
            });
        }
    }

    private static void measure(String name, String w, java.util.function.Function<ServerLevel, BlockPos> where) {
        {
            Demo.shot(name + "_go", 1500, p -> {
                ServerLevel l = HomeTest.world(p.server, w);
                p.setGameMode(GameType.CREATIVE);
                p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 1000000, 4, false, false));
                l.setDayTime(5000);
                BlockPos at = where.apply(l);
                p.teleportTo(l, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 40, 12);
                p.getAbilities().flying = true;
                p.onUpdateAbilities();
            });
            Demo.shot(name, 400, p -> Minecraft.getInstance().execute(() -> {
                server = new SpeedTest.Sampler();
                server.only = "Server thread";
                screen = new SpeedTest.Sampler();
                screen.only = "Render thread";
                server.start();
                screen.start();
                since = System.nanoTime();
                frames = ticks = 0;
                particles = 0;
            }));
            Demo.shot(name + "_end", 4, p -> {
                server.on = screen.on = false;
                double sec = (System.nanoTime() - since) / 1.0E9;
                ServerLevel l = p.serverLevel();
                Map<String, Integer> who = new TreeMap<>();
                for (Entity e : l.getAllEntities()) who.merge(net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(e.getType()).toString(), 1, Integer::sum);
                StringBuilder all = new StringBuilder();
                who.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(14).forEach(e -> all.append(e.getKey()).append(' ').append(e.getValue()).append(", "));
                Demo.note(String.format("PERF %s: server %.1f ms a tick; %.1f frames a second; %.0f particles; fluid ticks waiting %d, block ticks %d; entities %d: %s", name, p.server.getAverageTickTime(), frames / sec, particles / Math.max(1, ticks), l.getFluidTicks().count(), l.getBlockTicks().count(), who.values().stream().mapToInt(i -> i).sum(), all));
                Demo.note("  sections: " + Minecraft.getInstance().levelRenderer.getChunkStatistics() + " | " + Minecraft.getInstance().levelRenderer.getEntityStatistics());
                Demo.note("  server: " + server.says(40));
                Demo.note("  screen: " + screen.says(40));
                server = null;
            });
        }
    }
}
