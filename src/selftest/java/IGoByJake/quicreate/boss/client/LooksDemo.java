package IGoByJake.quicreate.boss.client;

import IGoByJake.quicreate.boss.Bosses;
import IGoByJake.quicreate.boss.Dummy;
import IGoByJake.quicreate.boss.entity.Hue;
import IGoByJake.quicreate.boss.entity.Mote;
import IGoByJake.quicreate.boss.entity.Ray;
import IGoByJake.quicreate.caves.CaveContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

/** Build-only: what is meant by which kind of particle, one at a time before a plain wall. */
final class LooksDemo {
    private static final BlockPos AT = new BlockPos(8, 120, 9908);
    private static Dummy who;

    private static Vec3 at(double x, double y, double z) {
        return Vec3.atBottomCenterOf(AT).add(x, y, z);
    }

    static void script() {
        Demo.shot("50_wall", 60, p -> {
            p.setGameMode(GameType.SPECTATOR);
            p.serverLevel().setDayTime(6000);
            p.serverLevel().setWeatherParameters(60000, 0, false, false);
            for (int x = -12; x <= 12; x++) for (int y = -1; y <= 9; y++) for (int z = -7; z <= 12; z++) p.serverLevel().setBlockAndUpdate(AT.offset(x, y, z), (y == -1 ? Blocks.GRAY_CONCRETE : z == -7 ? Blocks.LIGHT_GRAY_CONCRETE : Blocks.AIR).defaultBlockState());
            who = new Dummy(p.level());
            who.setNoAi(true);
            who.setInvisible(true);
            who.moveTo(at(-9, 3, 0));
            p.serverLevel().addFreshEntity(who);
            Demo.look(p, at(0, 3, 8), at(0, 2.6, 0));
        });
        kind("51_stars", 6, () -> new Mote(0xF4F8FF, 3F, 26, Mote.STAR), 0.12);
        kind("52_streaks", 3, () -> new Hue(0xFF7A2A), 0.8);
        kind("52_streaks_dredge", 3, () -> Bosses.STREAK.get(), 0.8);
        kind("52_streaks_soul", 3, () -> Bosses.SOUL_STREAK.get(), 0.8);
        kind("53_sand_gust", 9, () -> CaveContent.SAND_GUST.get(), 0.1);
        kind("53_sand_puff", 9, () -> CaveContent.SAND_PUFF.get(), 0.1);
        kind("53_sand_grit", 9, () -> CaveContent.SAND_GRIT.get(), 0.2);
        for (int k = 0; k < 4; k++) {
            int how = k;
            Demo.shot("54_beam_" + k, 34, p -> {
                Beams.jets = Math.min(2, how);
                Ray r = Ray.cast(who, () -> new Vec3[]{at(-7, 3.4, 0), at(6, 1.2, 0)}, how == 3 ? 0.9 : 1.6, 8, 900, how == 3 ? 0xFF3A14 : 0x46B4E8, 0).through();
                if (how == 3) r.and(0xFFC24A);
                else r.wet();
                Demo.look(p, at(0, 3, how == 3 ? 5 : 8), at(0, 2.3, 0));
            });
            Demo.shot("54_beam_" + k + "_b", 5, p -> { });
            Demo.shot("54_beam_" + k + "_c", 20, p -> p.serverLevel().getEntitiesOfClass(Ray.class, who.getBoundingBox().inflate(30)).forEach(net.minecraft.world.entity.Entity::discard));
        }
        Demo.shot("55_end", 5, p -> {
            Beams.jets = 0;
            who.discard();
        });
    }

    private static void kind(String name, int wait, Supplier<ParticleOptions> what, double speed) {
        Demo.shot(name, wait, p -> {
            Demo.look(p, at(0, 3, 6), at(0, 2.6, 0));
            for (int i = 0; i < 5; i++) p.serverLevel().sendParticles(p, what.get(), true, at(0, 0, 0).x + (i - 2) * 1.6, at(0, 2.8, 0).y, at(0, 0, 0).z, 9, 0.35, 0.35, 0.35, speed);
        });
        Demo.shot(name + "_end", 50, p -> { });
    }
}
