package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.VenusTest;
import IGoByJake.forlornfossil.venus.Halflife;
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

    static void halflife() {
        Stage<Halflife> s = new Stage<>("newt", VenusTest.H);
        s.open(s.d(0, 10, 20), s.d(-6, 3, 17), s.d(-3, 3, 6), 4);
        s.act("10_walk", 0, "", null, s.d(0, 0, 8), s.d(-6, 5, 10), s.d(0, 1, 2), 30, 16, 4);
        s.act("11_spit", 0, "spit", null, s.d(0, 0, 9), s.d(-7, 3, 8), s.d(0, 1, 3), 18, 9, 4);
        s.act("12_tongue", 0, "tongue", null, s.d(0, 0, 7), s.d(-7, 3, 6), s.d(0, 1, 3), 19, 3, 4);
        s.act("13_tail", 0, "tail", null, s.d(3, 0, -2), s.d(-5, 6, 5), s.d(0, 0.8, -1), 14, 4, 4);
        s.act("14_skitter", 0, "skitter", null, s.d(0, 0, 11), s.d(-8, 6, 10), s.d(0, 0.5, 4), 26, 8, 4);
        s.act("15_belly", 0, "belly", null, s.d(0, 0, 9), s.d(-5, 4, 5), s.d(0, 0.6, 0), 24, 12, 2);
        s.act("16_pulse", 0, "pulse", null, s.d(0, 0, 9), s.d(-8, 6, 11), s.d(0, 1, 0), 30, 8, 3);
        s.then("17_parts_0", 24, p -> {
            s.boss.setPhase(1);
            Demo.look(p, s.d(-6, 5, 9), s.d(0, 0.8, 0));
        });
        for (int i = 1; i < 4; i++) s.then("17_parts_" + i, 12, p -> { });
        s.then("18_bond_0", 90, p -> {
            s.boss.endMove();
            if (s.boss.other() != null) s.boss.other().endMove();
            IGoByJake.forlornfossil.Fight.start(s.boss, "bond");
            Demo.look(p, s.d(-3, 10, 20), s.d(0, 0.5, 0));
        });
        s.then("18_bond_1", 24, p -> { });
        s.then("19_puddle_0", 50, p -> {
            s.boss.endMove();
            if (s.boss.other() == null) return;
            s.boss.other().endMove();
            IGoByJake.forlornfossil.Fight.start(s.boss.other(), "puddle");
            Vec3 at = s.boss.other().position();
            Demo.look(p, at.add(at.x > s.d(0, 0, 0).x ? -5 : 5, 4, 5), at);
        });
        for (int i = 1; i < 4; i++) s.then("19_puddle_" + i, 20, p -> { });
        s.act("20_meltdown", 2, "meltdown", null, s.d(0, 0, 8), s.d(-9, 8, 14), s.d(0, 1, 0), 60, 30, 3);
        s.act("21_split", 2, "split", null, s.d(0, 0, 8), s.d(-5, 4, 9), s.d(0, 1, 2), 44, 14, 2);
        s.act("22_death", 2, "death", null, s.d(0, 0, 9), s.d(-5, 4, 7), s.d(0, 0.6, 0), 40, 26, 3);
    }
}
