package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.GlacioTest;
import IGoByJake.forlornfossil.glacio.Tuskfall;
import net.minecraft.world.phys.Vec3;

/** Build-only: the boss of Glacio, for the camera. */
final class GlacioDemo {
    private GlacioDemo() {
    }

    static void tuskfall() {
        Stage<Tuskfall> s = new Stage<>("mammoth", GlacioTest.G);
        s.open(s.d(0, 17, 26), s.d(-6, 3, 21), s.d(-7, 4, 10), 5);
        s.keeps = true;
        Vec3 mid = s.d(0, 3, 0);
        s.act("10_walk", 0, "", null, s.d(0, 0, 9), s.d(-10, 6, 13), mid, 30, 20, 4);
        s.act("11_sweep", 1, "sweep", null, s.d(0, 0, 6), s.d(-9, 5, 9), s.d(0, 2.5, 3), 18, 5, 6);
        s.act("12_gore", 0, "gore", null, s.d(0, 0, 5), s.d(-9, 4, 7), s.d(0, 2.6, 3), 18, 4, 4);
        s.act("13_charge", 0, "charge", null, s.d(0, 0, 14), s.d(-12, 5, 9), s.d(0, 2.5, 6), 36, 9, 5);
        s.act("14_stuck", 0, "stuck", null, s.d(0, 0, 9), s.d(-8, 4, 9), s.d(0, 2, 3), 24, 14, 2);
        s.act("15_stomp", 0, "stomp", null, s.d(0, 0, 6), s.d(-11, 8, 14), s.d(0, 2, 2), 22, 7, 5);
        s.act("16_heave", 1, "heave", null, s.d(0, 0, 14), s.d(-11, 6, 13), s.d(0, 4, 5), 26, 8, 6);
        s.act("17_grab", 0, "grab", null, s.d(0, 0, 5.6), s.d(-8, 5, 9), s.d(0, 3, 4), 18, 8, 5);
        s.act("18_blizzard", 1, "blizzard", null, s.d(0, 0, 12), s.d(-10, 6, 15), s.d(0, 2.5, 4), 44, 16, 3);
        s.act("19_trumpet", 1, "trumpet", null, s.d(0, 0, 9), s.d(-11, 8, 15), mid, 30, 14, 3);
        s.act("20_shed", 1, "shed", null, s.d(0, 0, 9), s.d(-9, 6, 12), mid, 26, 12, 4);
        s.act("21_meet", 1, "", b -> b.block(s.d(-7, 0, 3)).state(Tuskfall.CALF).crumble(null), s.d(0, 0, 14), s.d(-11, 5, 10), s.d(-4, 2, 2), 90, 30, 3);
        s.act("22_daze", 2, "daze", null, s.d(0, 0, 9), s.d(-8, 5, 9), s.d(0, 2, 1), 30, 14, 2);
        s.act("23_stampede", 2, "stampede", null, s.d(0, 0, 13), s.d(-10, 11, 18), s.d(0, 1, 5), 34, 10, 5);
        s.act("24_death", 2, "death", null, s.d(0, 0, 9), s.d(-8, 5, 10), s.d(0, 1.6, 0), 44, 32, 3);
    }
}
