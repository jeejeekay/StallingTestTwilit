package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.VenusTest;
import IGoByJake.forlornfossil.venus.Sporestag;
import net.minecraft.world.phys.Vec3;

/** Build-only: the bosses of Venus, for the camera. */
final class VenusDemo {
    private VenusDemo() {
    }

    static void sporestag() {
        Stage<Sporestag> s = new Stage<>("stag", VenusTest.S);
        s.open(s.d(0, 15, 25), s.d(-4, 3, 19), s.d(-4, 3, 7), 4);
        Vec3 mid = s.d(0, 3, 0);
        java.util.function.Consumer<Sporestag> sown = b -> {
            for (int i = 0; i < 7; i++) b.plant(s.d(Math.cos(i * 0.9 + 0.3) * 7, 0, Math.sin(i * 0.9 + 0.3) * 7), i % 2 == 0, 600);
        };
        s.act("10_walk", 0, "", null, s.d(0, 0, 9), s.d(-9, 4, 9), mid, 30, 18, 4);
        s.act("11_charge", 0, "charge", null, s.d(0, 0, 11), s.d(-10, 4, 5), s.d(0, 2, 4), 26, 5, 6);
        s.act("12_snagged", 0, "snagged", null, s.d(0, 0, 9), s.d(-6, 3, 6), s.d(0, 2, 1), 24, 12, 2);
        s.act("13_sweep", 0, "sweep", null, s.d(0, 0, 4), s.d(-6, 4, 7), s.d(0, 2, 2), 14, 4, 7);
        s.act("14_toss", 0, "toss", null, s.d(0, 0, 3.4), s.d(-8, 3, 4), s.d(0, 3, 2), 17, 4, 4);
        s.act("15_stomp", 0, "stomp", null, s.d(0, 0, 5), s.d(-9, 4, 6), s.d(0, 2.5, 1), 19, 6, 5);
        s.act("16_spores", 0, "spores", null, s.d(0, 0, 9), s.d(-8, 5, 13), s.d(0, 4, 3), 30, 16, 4);
        s.act("17_ripen", 1, "ripen", sown, s.d(0, 0, 11), s.d(-9, 7, 15), s.d(0, 1.5, 0), 30, 9, 5);
        s.act("18_young", 1, "young", null, s.d(0, 0, 9), s.d(-5, 3, 9), s.d(0, 3, 2), 34, 20, 2);
        s.act("19_kick", 1, "kick", null, s.d(0, 0, -4), s.d(-7, 3, -2), s.d(0, 1.6, -1), 13, 3, 4);
        s.act("20_leap", 1, "leap", null, s.d(0, 0, 9), s.d(-11, 4, 7), s.d(0, 3, 5), 22, 7, 5);
        s.act("21_herd", 2, "herd", null, s.d(0, 0, 6), s.d(-12, 12, 17), s.d(0, 0, 4), 34, 20, 4);
        s.act("22_graze", 2, "graze", sown, s.d(0, 0, 14), s.d(-6, 3, 8), s.d(0, 1, 2), 50, 14, 2);
        s.act("23_daze", 2, "daze", null, s.d(0, 0, 9), s.d(-6, 3, 7), s.d(0, 1, 1), 30, 14, 2);
        s.act("24_death", 2, "death", null, s.d(0, 0, 9), s.d(-6, 4, 8), s.d(0, 1, 0), 40, 30, 3);
    }
}
