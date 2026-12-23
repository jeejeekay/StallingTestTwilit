package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.MarsTest;
import IGoByJake.forlornfossil.mars.HoodooStrider;
import net.minecraft.world.phys.Vec3;

/** Build-only: the later bosses for the camera. */
final class BestiaryDemo {
    private BestiaryDemo() {
    }

    static void strider() {
        Stage<HoodooStrider> s = new Stage<>("strider", MarsTest.S);
        s.open(s.d(-4, 16, 27), s.d(-3, 4, 20), s.d(-4, 3, 9), 6);
        Vec3 q = s.d(-7, 4, 14), mid = s.d(0, 5.5, 1), side = s.d(-16, 5, 3);
        s.act("10_walk", 0, "", null, s.d(0, 0, 12), q, mid, 10, 14, 4);
        s.act("11_stab", 0, "stab", null, s.d(0, 0, 6), side, s.d(0, 4.5, 3), 20, 6, 4);
        s.act("12_stomp", 0, "stomp", null, s.d(0, 0, 4), s.d(-11, 4, 9), s.d(0, 4.5, 2), 22, 8, 4);
        s.act("13_sweep", 0, "sweep", null, s.d(0, 0, 4.5), s.d(-6, 7, 13), s.d(0, 3.5, 2), 16, 4, 4);
        s.act("14_fling", 0, "fling", null, s.d(0, 0, 14), side, s.d(0, 5, 4), 20, 7, 4);
        s.act("15_gust", 0, "gust", null, s.d(0, 0, 8), q, mid, 20, 9, 3);
        s.act("16_wail", 1, "wail", null, s.d(0, 0, 9), s.d(-6, 5, 16), s.d(0, 6, 2), 28, 14, 3);
        s.act("17_topple", 0, "topple", null, s.d(0, 0, 8), s.d(-8, 5, 9), s.d(0, 2, 2), 8, 8, 3);
        s.act("18_dance", 1, "dance", null, s.d(0, 0, 8), s.d(-6, 6, 14), s.d(0, 3, 1), 20, 8, 5);
        s.act("19_leap", 2, "leap", null, s.d(0, 0, 11), side, s.d(0, 4, 5), 18, 7, 5);
        s.act("20_harry", 2, "harry", null, s.d(3, 0, 12), s.d(-5, 6, 15), s.d(0, 2, 5), 14, 7, 4);
        s.act("21_death", 2, "death", null, s.d(0, 0, 9), s.d(-7, 5, 9), s.d(0, 2, 1), 40, 30, 3);
    }
}
