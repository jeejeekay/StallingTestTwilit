package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.MoonTest;
import IGoByJake.forlornfossil.moon.Moonshear;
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
        s.act("17_cough", 1, "cough", b -> { }, far, s.d(-13, 6, 10), s.d(0, 3, 4), 18, 6, 6);
        s.act("18_daze", 0, "daze", b -> { }, far, s.d(-6, 4, 10), s.d(0, 1, 4), 16, 14, 3);
        s.act("19_death", 0, "death", b -> { }, far, s.d(-11, 6, 11), s.d(0, 2.4, 2), 16, 14, 8);
    }
}
