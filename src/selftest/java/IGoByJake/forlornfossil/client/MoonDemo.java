package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.MoonTest;
import IGoByJake.forlornfossil.moon.CrescentRay;
import IGoByJake.forlornfossil.moon.Moonshear;
import IGoByJake.forlornfossil.moon.RayBody;
import net.minecraft.world.phys.Vec3;

/** Build-only: the boss of the Moon's craters, for the camera. */
final class MoonDemo {
    private MoonDemo() {
    }

    static void moonshear() {
        Moonshear.meal = "minecraft:ravager";
        Stage<Moonshear> s = new Stage<>("shear", MoonTest.S);
        s.open(s.d(0, 16, 26), s.d(-9, 3, 12), s.d(-5, 3.4, 6), 9);
        Vec3 mid = s.d(0, 2.6, 2), far = s.d(0, 0, 10);
        s.act("10_calm", 0, "", b -> { }, far, s.d(-7, 4, 9), mid, 14, 3, 1);
        s.act("10_face", 0, "", b -> { }, far, s.d(-3.4, 4.2, 9), s.d(0, 4, 3), 14, 3, 1);
        s.act("11_orb", 0, "orb", b -> { }, far, s.d(-12, 4, 8), s.d(0, 2.6, 5), 14, 5, 8);
        s.act("12_snip", 0, "snip", b -> { }, s.d(0, 0, 8), s.d(-9, 4, 8), s.d(0, 1.6, 4), 9, 4, 5);
        s.act("13_gate", 0, "gate", b -> { }, s.d(0, 0, 12), s.d(-10, 7, 13), s.d(0, 1, 6), 12, 5, 7);
        s.act("14_fling", 0, "fling", b -> { }, s.d(2, 0, 3), s.d(-7, 7, 9), s.d(0, 1, 0), 5, 2, 7);
        s.act("15_erupt", 0, "erupt", b -> { }, s.d(4, 0, 8), s.d(-6, 5, 14), s.d(3, 1, 7), 12, 6, 9);
        s.act("16_leap", 0, "leap", b -> { }, s.d(0, 0, 13), s.d(-17, 5, 7), s.d(0, 3, 7), 16, 6, 10);
        s.act("17_blades", 0, "blades", b -> { }, s.d(0, 0, 12), s.d(-13, 9, 14), s.d(0, 1, 6), 14, 5, 12);
        s.act("17_moonfall", 0, "moonfall", b -> { }, s.d(0, 0, 12), s.d(-15, 6, 10), s.d(0, 3, 6), 12, 6, 12);
        s.act("17_prism", 1, "prism", b -> { }, far, s.d(-13, 8, 14), s.d(0, 2, 5), 22, 10, 12);
        s.act("17_slope", 0, "snip", b -> b.setPos(b.position().add(0, 0, 7)), b19(s), s.d(-9, 6, 12), s.d(0, 3, 15), 9, 4, 5);
        s.act("17_lights", 0, "gate", b -> { }, s.d(0, 0, 12), s.d(-6, 4.4, 5), s.d(0, 3, 0), 4, 2, 9);
        s.act("18_daze", 0, "daze", b -> { }, far, s.d(-6, 4, 10), s.d(0, 1, 4), 16, 14, 3);
        s.act("19_death", 0, "death", b -> { }, far, s.d(-11, 6, 11), s.d(0, 2.4, 2), 16, 14, 8);
    }

    private static Vec3 b19(Stage<Moonshear> s) {
        return s.d(0, 3, 19);
    }

    static void ray() {
        Stage<CrescentRay> s = new Stage<>("ray", MoonTest.R);
        s.open(s.d(0, 17, 28), s.d(-9, 3, 14), s.d(-5, 3.4, 6), 6);
        String[] names = {"new", "crescent", "half", "full", "eclipse"};
        for (int m = 0; m < 5; m++) s.act("10_" + names[m], 0, "wax", moon((m == 3 ? RayBody.HALF : m == 4 ? RayBody.FULL : m == 0 ? RayBody.ECLIPSE : m - 1), m == 4 ? 1 : 0), s.d(0, 0, 8), s.d(-6, 5.5, 9), s.d(0, 4.4, 0), 21, 3, 1);
        s.act("11_swoop", 0, "swoop", moon(1, 0), s.d(0, 0, 7), s.d(-11, 4, 9), s.d(0, 2.4, 4), 12, 5, 7);
        s.act("12_slices", 0, "slices", moon(1, 0), s.d(0, 0, 9), s.d(-10, 5, 13), s.d(0, 1.8, 4), 18, 5, 9);
        s.act("13_loop", 0, "loop", moon(1, 0), s.d(0, 0, 8), s.d(-9, 9, 14), s.d(0, 0.6, 4), 16, 6, 7);
        s.act("14_halves", 0, "halves", moon(2, 0), s.d(0, 0, 9), s.d(-14, 11, 14), s.d(0, 1, 0), 26, 8, 8);
        s.act("15_scythe", 0, "scythe", moon(2, 0), s.d(0, 0, 4), s.d(-15, 6, 9), s.d(0, 2.4, 0), 14, 5, 8);
        s.act("16_boulder", 0, "boulder", moon(3, 0), s.d(0, 0, 8), s.d(-12, 7, 14), s.d(0, 2, 4), 14, 6, 14);
        s.act("17_daze", 0, "daze", moon(3, 0), s.d(0, 0, 8), s.d(-6, 4, 9), s.d(0, 0.8, 0), 18, 14, 3);
        s.act("18_eclipse", 1, "eclipse", moon(4, 1), s.d(0, 0, 9), s.d(-7, 10, 15), s.d(0, 2.5, 0), 34, 16, 7);
        s.act("19_hunt", 0, "hunt", moon(0, 0), s.d(0, 0, 0), s.d(-3, 2.2, 12), s.d(0, 3.4, -6), 24, 5, 8);
        s.act("20_brood", 1, "brood", moon(0, 1), s.d(0, 0, 9), s.d(-3, 4, 8), s.d(0, 5, 0), 18, 8, 5);
        s.act("21_buffet", 0, "buffet", moon(1, 0), s.d(1, 0, 3), s.d(-8, 5, 9), s.d(0, 2.4, 0), 6, 3, 5);
        s.act("22_death", 0, "death", moon(3, 0), s.d(0, 0, 8), s.d(-3, 4, 11), s.d(0, 4, 0), 24, 9, 8);
    }

    private static java.util.function.Consumer<CrescentRay> moon(int m, int act) {
        return b -> {
            if (b.phaseIndex() != act) b.setPhase(act);
            b.endMove();
            b.moon(m);
            b.setPos(b.position().add(0, 3.4, 0));
        };
    }
}
