package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.VenusTest;
import IGoByJake.forlornfossil.venus.Radamander;
import net.minecraft.world.phys.Vec3;

/** Build-only: the bosses of Venus, for the camera. */
final class VenusDemo {
    private VenusDemo() {
    }

    static void radamander() {
        Stage<Radamander> s = new Stage<>("newt", VenusTest.H);
        s.open(s.d(0, 10, 20), s.d(-6, 3, 17), s.d(-3, 3, 6), 4);
        s.act("10_walk", 0, "", VenusDemo::down, s.d(0, 0, 8), s.d(-6, 5, 10), s.d(0, 1, 2), 30, 16, 4);
        s.act("10_near", 0, "", VenusDemo::down, s.d(0, 0, 9), s.d(-3.6, 1.6, 4.2), s.d(0, 0.9, 0.4), 16, 9, 4);
        s.act("11_near", 0, "spit", VenusDemo::down, s.d(0, 0, 9), s.d(-3.8, 2.2, 4.6), s.d(0, 0.9, 0.6), 6, 4, 8);
        s.act("16_near", 0, "pulse", VenusDemo::down, s.d(0, 0, 9), s.d(-2.6, 1.8, 6.4), s.d(0, 1.4, 0.4), 16, 6, 6);
        s.act("11_spit", 0, "spit", VenusDemo::down, s.d(0, 0, 9), s.d(-7, 3, 8), s.d(0, 1, 3), 18, 9, 4);
        s.act("12_snap", 0, "snap", VenusDemo::down, s.d(0, 0, 6), s.d(-7, 3, 6), s.d(0, 1, 2), 12, 5, 6);
        s.act("12_tongue", 0, "tongue", VenusDemo::down, s.d(0, 0, 7), s.d(-7, 3, 6), s.d(0, 1, 3), 19, 3, 4);
        s.act("13_tail", 0, "tail", VenusDemo::down, s.d(3, 0, -2), s.d(-5, 6, 5), s.d(0, 0.8, -1), 14, 4, 4);
        s.act("14_slip", 0, "slip", VenusDemo::back, s.d(0, 0, 2), s.d(-11, 6, 3), s.d(0, 0.5, 2), 18, 4, 18);
        s.act("14_slip_front", 0, "slip", VenusDemo::back, s.d(0, 0, 4), s.d(-3, 2.6, 9), s.d(0, 0.5, 0), 20, 3, 9);
        s.act("16_pulse", 0, "pulse", VenusDemo::down, s.d(0, 0, 9), s.d(-8, 6, 11), s.d(0, 1, 0), 26, 8, 3);
        s.then("17_up_0", 60, p -> {
            s.boss.endMove();
            s.bait.moveTo(s.d(0, 0, 5));
            up(s.boss);
        });
        for (int i = 1; i < 12; i++) s.then("17_up_" + i, 14, p -> Demo.look(p, s.d(-1, 5, -1), s.boss.position()));
        s.then("18_drop_0", 16, p -> {
            s.boss.endMove();
            if (s.boss.grip() == Radamander.CEILING) IGoByJake.forlornfossil.Fight.start(s.boss, "drop");
            Demo.look(p, s.d(-10, 5, 12), s.d(0, 6, 4));
        });
        for (int i = 1; i < 8; i++) s.then("18_drop_" + i, 7, p -> { });
        s.act("19_drum", 0, "slip", VenusDemo::down, s.d(12, 0, 9), s.d(-3, 6, 13), s.d(5, 1, 6), 22, 3, 9);
        s.then("19_spray_a", 60, p -> {
            s.boss.endMove();
            s.bait.moveTo(s.d(0, 0, 5));
            up(s.boss);
        });
        for (int i = 0; i < 26; i++) s.then("19_spray_" + i, 12, p -> {
            if (s.boss.grip() == Radamander.CEILING && s.boss.move() == null) IGoByJake.forlornfossil.Fight.start(s.boss, "spray");
            Demo.look(p, s.d(-10, 4, 12), s.d(0, 6, 2));
        });
        s.then("19_split_0", 20, p -> {
            s.boss.endMove();
            s.boss.setPhase(1);
            Demo.look(p, s.boss.position().add(-6, 5, 7).multiply(1, 0, 1).add(0, s.d(0, 5, 0).y, 0), s.boss.position());
        });
        for (int i = 1; i < 6; i++) s.then("19_split_" + i, 16, p -> { });
        s.then("20_two_0", 120, p -> Demo.look(p, s.d(-13, 5, 13), s.d(2, 5, 0)));
        s.then("20_two_1", 60, p -> { });
        s.then("21_brood_0", 90, p -> s.boss.setPhase(2));
        for (int i = 1; i < 6; i++) s.then("21_brood_" + i, 20, p -> Demo.look(p, s.d(-8, 5, 10), s.d(0, 1, 2)));
        s.then("22_death_0", 40, p -> {
            s.boss.endMove();
            IGoByJake.forlornfossil.Fight.start(s.boss, "death");
            Demo.look(p, s.boss.position().add(-4, 3, 4), s.boss.position());
        });
        for (int i = 1; i < 3; i++) s.then("22_death_" + i, 24, p -> { });
    }

    /** Down with it, wherever it was. */
    /** Down on the floor, with its back to the wall and the whole pit in front of it. */
    private static void back(Radamander h) {
        down(h);
        h.setPos(h.position().add(0, 0, -11));
    }

    private static void down(Radamander h) {
        try {
            var m = Radamander.class.getDeclaredMethod("lets");
            m.setAccessible(true);
            m.invoke(h);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        IGoByJake.forlornfossil.Fight.set(Radamander.class, h, "high", false);
        IGoByJake.forlornfossil.Fight.set(Radamander.class, h, "since", 0);
    }

    /** Off the floor with it, now. */
    private static void up(Radamander h) {
        IGoByJake.forlornfossil.Fight.set(Radamander.class, h, "high", true);
    }
}
