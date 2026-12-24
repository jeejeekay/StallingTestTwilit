package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.MarsTest;
import IGoByJake.forlornfossil.SkyTest;
import IGoByJake.forlornfossil.block.MothLampBlock;
import IGoByJake.forlornfossil.mars.DireMole;
import IGoByJake.forlornfossil.moon.Selenmoth;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** Build-only: the later bosses for the camera. */
final class BestiaryDemo {
    private BestiaryDemo() {
    }

    static void mole() {
        Stage<DireMole> s = new Stage<>("mole", MarsTest.M);
        s.open(s.d(0, 9, 21), s.d(-13, 5, 8), s.d(-4, 2.5, 6), 6);
        Vec3 mid = s.d(0, 2.2, 0);
        java.util.function.Function<Vec3, java.util.function.Consumer<DireMole>> at = v -> b -> b.feels(v, null);
        Vec3 near = s.d(0, 0, 4.5), mid8 = s.d(0, 0, 8), far = s.d(0, 0, 12);
        s.act("10_stand", 0, "", at.apply(s.d(0, 0, 6.5)), s.d(0, 0, 6.5), s.d(-4, 3.5, 7), mid, 20, 14, 3);
        s.act("10_side", 0, "", at.apply(far), far, s.d(-9, 3, 4), s.d(0, 1.8, 4), 14, 7, 5);
        s.act("11_smell", 0, "smell", at.apply(mid8), mid8, s.d(-10, 5, 9), s.d(0, 3, 3), 26, 18, 3);
        s.act("12_scent", 0, "scent", at.apply(mid8), mid8, s.d(-7, 4, 8), s.d(0, 2.4, 3), 4, 5, 4);
        s.act("12_scented", 0, "", b -> { b.endMove(); IGoByJake.forlornfossil.Fight.start(b, "scent"); }, s.d(0, 0, 7), s.d(-5, 3.5, 6), s.d(0, 2.4, 2), 22, 4, 2);
        s.act("13_rake", 0, "rake", at.apply(near), near, s.d(-6, 5, 7), s.d(0, 1.5, 2), 10, 5, 5);
        s.act("14_slam", 0, "slam", at.apply(near), near, s.d(-7, 4, 6), s.d(0, 2.2, 2), 14, 7, 5);
        s.act("15_toss", 0, "toss", at.apply(s.d(0, 0, 3.4)), s.d(0, 0, 3.4), s.d(-7, 4, 6), s.d(0, 2.2, 2), 12, 5, 5);
        s.act("16_hurl", 1, "hurl", b -> { b.endMove(); at.apply(far).accept(b); }, far, s.d(-13, 6, 8), s.d(0, 2, 6), 22, 5, 8);
        s.act("16_pepper", 1, "pepper", b -> { b.endMove(); at.apply(far).accept(b); }, far, s.d(-11, 5, 8), s.d(0, 2, 5), 18, 4, 4);
        s.act("17_clap", 0, "clap", at.apply(near), s.d(0, 3, 3.5), s.d(-8, 5, 7), s.d(0, 3.4, 2), 10, 5, 4);
        s.act("17_cuff", 0, "cuff", at.apply(near), near, s.d(-7, 5, 7), s.d(0, 2, 1), 5, 3, 3);
        s.act("18_bore", 0, "bore", b -> { b.endMove(); at.apply(far).accept(b); }, far, s.d(-10, 5, 10), s.d(0, 1.5, 5), 12, 9, 10);
        java.util.function.Consumer<DireMole> eyed = b -> { b.endMove(); IGoByJake.forlornfossil.Fight.set(DireMole.class, b, "marked", s.bait); b.getEntityData().set((net.minecraft.network.syncher.EntityDataAccessor<Boolean>) IGoByJake.forlornfossil.Fight.get(DireMole.class, null, "SCENTED"), true); };
        s.act("19_gaze", 1, "gaze", eyed, mid8, s.d(-11, 7, 13), s.d(0, 1, 3), 24, 7, 8);
        s.act("19_maelstrom", 1, "maelstrom", eyed, mid8, s.d(-13, 8, 12), s.d(0, 2, 1), 30, 16, 6);
        s.act("19_trail", 1, "trail", eyed, mid8, s.d(-9, 6, 16), s.d(0, 1.5, 5), 26, 10, 6);
        s.act("19_call", 1, "call", eyed, mid8, s.d(-9, 5, 16), s.d(0, 1, 6), 26, 16, 4);
        s.then("19_roof", 40, p -> Demo.look(p, s.d(2, 13, 3), s.d(0, 0, 6)));
        s.act("20_warrens", 1, "warrens", b -> { b.endMove(); at.apply(mid8).accept(b); }, mid8, s.d(-13, 9, 15), s.d(0, 0.5, 6), 40, 24, 7);
        s.act("20_rite", 1, "rite", b -> b.endMove(), s.d(0, 0, 13), s.d(-15, 9, 17), s.d(0, 3, 2), 50, 22, 6);
        s.act("20_rite_near", 2, "rite", b -> b.endMove(), s.d(0, 0, 13), s.d(-5, 3, 12), s.d(0, 3.5, 0), 60, 20, 3);
        s.act("21_stunned", 0, "stunned", at.apply(mid8), mid8, s.d(-5, 3.5, 6), mid, 30, 14, 3);
        s.act("23_death", 0, "death", at.apply(mid8), mid8, s.d(-9, 5, 11), s.d(0, 2.5, 0), 20, 16, 7);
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
        s.act("12_beams", 0, "beams", up, s.d(-2, 0, 15), s.d(-15, 6, 19), s.d(-6, 5, 9), 26, 9, 5);
        s.act("12_beams_near", 0, "beams", up, s.d(-2, 0, 15), s.d(-3, 3, 17), s.d(-8, 6, 9), 22, 16, 3);
        s.act("12_eclipse", 0, "eclipse", up, s.d(-2, 0, 15), s.d(-16, 6, 20), s.d(-6, 5, 10), 30, 18, 5);
        s.act("12_strafe", 0, "strafe", up, s.d(-2, 0, 15), s.d(-17, 7, 21), s.d(-2, 3, 13), 26, 10, 5);
        s.act("12_lattice", 1, "lattice", up, s.d(-2, 0, 15), s.d(-19, 14, 22), s.d(0, 2, 6), 48, 16, 4);
        s.act("12_moons", 1, "moons", up, s.d(-2, 0, 15), s.d(-15, 6, 20), s.d(-3, 3, 13), 30, 14, 4);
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
