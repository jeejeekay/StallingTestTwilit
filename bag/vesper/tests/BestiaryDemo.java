package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.MarsTest;
import IGoByJake.forlornfossil.SkyTest;
import IGoByJake.forlornfossil.block.MothLampBlock;
import IGoByJake.forlornfossil.mars.Vesper;
import IGoByJake.forlornfossil.moon.Selenmoth;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** Build-only: the later bosses for the camera. */
final class BestiaryDemo {
    private BestiaryDemo() {
    }

    static void vesper() {
        Stage<Vesper> s = new Stage<>("vesper", MarsTest.V);
        s.open(s.d(0, 9, 21), s.d(-13, 5, 8), s.d(-4, 6, 8), 5);
        Vec3 mid = s.d(0, 4, 0);
        java.util.function.Consumer<Vesper> hears = b -> {
            b.aloft(true);
            b.hears(s.d(0, 0, 7), null);
        };
        s.act("10_fly", 0, "", hears, s.d(0, 0, 7), s.d(0, 4, 19), mid, 20, 14, 4);
        s.act("11_listen", 0, "listen", hears, s.d(0, 0, 9), s.d(-10, 7, 12), s.d(0, 2.5, 0), 24, 12, 3);
        s.act("12_swoop", 0, "swoop", hears, s.d(0, 0, 7), s.d(-11, 4, 5), s.d(0, 2.5, 3), 16, 6, 5);
        s.act("13_shriek", 0, "shriek", hears, s.d(0, 0, 9), s.d(-8, 4, 8), s.d(0, 2.5, 3), 26, 8, 3);
        s.act("14_buffet", 0, "buffet", hears, s.d(0, 0, 5), s.d(-7, 4, 8), s.d(0, 2, 2), 18, 6, 4);
        s.act("15_drain", 1, "drain", hears, s.d(0, 0, 5), s.d(-7, 5, 9), s.d(0, 4, 3), 26, 16, 3);
        s.act("16_roost", 2, "roost", hears, s.d(0, 0, 9), s.d(-7, 2, 12), s.d(0, 8, 0), 50, 16, 3);
        s.act("17_swarm", 1, "swarm", hears, s.d(0, 0, 9), s.d(-6, 4, 14), s.d(0, 4, 2), 60, 24, 2);
        s.act("18_stunned", 1, "stunned", null, s.d(0, 0, 9), s.d(-5, 3, 7), s.d(0, 1, 0), 24, 14, 2);
        s.act("19_death", 2, "death", null, s.d(0, 0, 9), s.d(-5, 3, 7), s.d(0, 1, 0), 40, 30, 2);
    }

    static void selenmoth() {
        Stage<Selenmoth> s = new Stage<>("moth", SkyTest.M);
        s.open(s.d(-9, 24, 33), s.d(-3, 5, 25), s.d(-5, 3, 19), 4);
        java.util.function.Consumer<Selenmoth> up = b -> {
            b.aloft(true);
            Vec3 at = s.d(-11, 7, 5);
            b.moveTo(at.x, at.y, at.z);
        };
        Vec3 far = s.d(-21, 12, 19), spire = s.d(0, 10, 0);
        s.act("10_circles", 0, "", up, s.d(0, 0, 13), far, spire, 30, 24, 3);
        s.act("11_swoop", 0, "swoop", up, s.d(-3, 0, 14), s.d(-15, 5, 17), s.d(-4, 2, 11), 16, 7, 5);
        s.act("12_motes", 0, "motes", up, s.d(-2, 0, 15), s.d(-14, 5, 17), s.d(-7, 5, 7), 30, 14, 4);
        s.act("13_rake", 0, "rake", up, stair(s, 5), stair(s, 5).add(4, 4, 7), stair(s, 5), 18, 7, 5);
        s.act("14_gust", 0, "gust", up, stair(s, 8), stair(s, 8).add(5, 4, -6), stair(s, 8), 18, 9, 4);
        s.act("15_gnaw", 1, "gnaw", up, stair(s, 3), stair(s, 5).add(6, 4, 4), stair(s, 5), 22, 10, 4);
        s.act("16_lay", 1, "lay", up, s.d(0, 0, 13), s.d(-15, 6, 16), s.d(-2, 0, 11), 80, 10, 1);
        s.act("17_moonfall", 2, "moonfall", up, s.d(0, 0, 13), s.d(-10, 6, 18), s.d(0, 2, 12), 34, 9, 4);
        s.act("18_spiral", 2, "spiral", up, stair(s, 6), far, s.d(0, 7, 0), 26, 12, 5);
        s.act("18_clap", 1, "clap", up, s.d(0, 0, 13), s.d(-12, 6, 18), s.d(-3, 3, 10), 24, 8, 4);
        s.then("18_lit_0", 20, p -> {
            s.boss.endMove();
            Vec3 at = s.d(-14, 6, -14);
            s.boss.moveTo(at.x, at.y, at.z);
            Demo.look(p, s.d(6, 24.6, 2), s.d(0, 23.2, 0));
        });
        s.then("18_lit_1", 6, p -> MothLampBlock.light(p.level(), s.boss.lamp(), true));
        s.then("19_lamp_0", 90, p -> {
            s.boss.endMove();
            MothLampBlock.light(p.level(), s.boss.lamp(), true);
            Demo.look(p, s.d(-9, 27, 9), s.d(0, 23.5, 0));
        });
        s.then("19_lamp_1", 40, p -> { });
        s.then("20_daze_0", 30, p -> {
            MothLampBlock.light(p.level(), s.boss.lamp(), false);
            IGoByJake.forlornfossil.Fight.start(s.boss, "daze");
        });
        s.then("20_daze_1", 20, p -> { });
        s.then("20_beacon_0", 60, p -> {
            s.boss.endMove();
            s.boss.setHealth(s.boss.getMaxHealth());
            MothLampBlock.light(p.level(), s.boss.lamp(), true);
            IGoByJake.forlornfossil.Fight.start(s.boss, "beacon");
            Demo.look(p, s.d(-20, 20, 24), s.d(0, 9, 0));
        });
        for (int i = 1; i < 4; i++) s.then("20_beacon_" + i, 24, p -> { });
        s.act("21_death", 2, "death", up, s.d(0, 0, 13), s.d(-17, 6, 13), s.d(-9, 4, 4), 60, 34, 3);
    }

    /** On this step of the spire, without having to ask her. */
    private static Vec3 stair(Stage<?> s, int i) {
        double a = Math.toRadians(i * 24);
        return s.d(Math.sin(a) * 4.6, i + 0.8, Math.cos(a) * 4.6);
    }
}
