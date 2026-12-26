package IGoByJake.quicreate.boss.client;

import IGoByJake.quicreate.boss.FossilTest;
import IGoByJake.quicreate.boss.fossil.FossilBoss;
import net.minecraft.world.phys.Vec3;

/** Build-only: the Captive Fossil for the camera. */
final class FossilDemo {
    private FossilDemo() {
    }

    static void script() {
        Stage<FossilBoss> s = new Stage<>("fossil", FossilTest.F);
        s.open(s.d(0, 9, 21), s.d(15, 6, 14), s.d(-5, 4, 8), 5);
        Vec3 front = s.d(-2.5, 2.8, 12), quarter = s.d(-4.5, 3.6, 12), side = s.d(-13, 4, 1), mid = s.d(0, 2.2, 1), high = s.d(-3, 13, 13);
        s.act("10_stand", 0, "", null, s.d(0, 0, 13), quarter, mid, 6, 20, 2);
        s.act("11_bite", 0, "bite", null, s.d(0, 0, 8), front, s.d(0, 2.4, 3), 18, 7, 4);
        s.act("12_bellow", 0, "bellow", null, s.d(0, 0, 12), s.d(-3, 1.8, 11), s.d(0, 2.8, 3), 20, 12, 2);
        s.act("13_charge", 0, "charge", null, s.d(-5, 0, 16), s.d(6, 5, 15), s.d(-2, 1.5, 6), 14, 8, 4);
        s.act("14_flip", 0, "flip", null, s.d(0, 0, 6.5), s.d(-12, 4, 5), s.d(0, 3.5, 4), 16, 5, 5);
        s.act("15_breath", 0, "breath", null, s.d(0, 0, 11), s.d(-7, 3.5, 12), s.d(0, 2, 4), 30, 14, 4);
        s.act("16_kick", 0, "kick", null, s.d(0, 0, -5), s.d(-10, 3.5, -4), s.d(0, 2, -1), 8, 5, 3);
        s.act("17_barge", 0, "barge", null, s.d(5, 0, 0), s.d(3, 4, 11), mid, 2, 2, 13);
        s.act("17_tail", 0, "tail", null, s.d(5, 0, -3), high, mid, 12, 5, 4);
        s.act("18_rampage", 0, "flinch", null, s.d(0, 0, 9), s.d(-3, 8, -12), s.d(0, 2, 12), 14, 10, 8);
        s.act("20_gore", 1, "gore", null, s.d(0, 0, 8), quarter, s.d(0, 2, 3), 26, 8, 4);
        s.act("21_gallop", 1, "gallop", null, s.d(0, 0, 4), s.d(0, 16, 1), s.d(-14, 1, 0), 60, 14, 4);
        for (int i = 0; i < 8; i++) s.then("21_gallop_side_" + i, 2, p -> Demo.look(p, s.d(0, 2.5, 0), s.boss.position().add(0, 2, 0)));
        s.act("22_barrel", 1, "barrel", null, s.d(0, 0, 11), s.d(-11, 4, 7), s.d(0, 1.6, 5), 6, 3, 14);
        s.act("22_tumble", 1, "tumble", null, s.d(0, 0, 12), s.d(-6, 4, 14), s.d(0, 1, 7), 5, 6, 8);
        s.act("23_dive", 2, "dive", b -> {
            Vec3 at = s.d(0, 0, -12);
            b.moveTo(at.x, at.y, at.z);
        }, s.d(0, 0, 8), s.d(-16, 5, -1), s.d(0, 4, -1), 6, 3, 34);
        s.act("24_shrug", 0, "shrug", null, s.d(0, 0, 5), quarter, mid, 6, 3, 3);
        s.act("24_stamp", 0, "stamp", null, s.d(0, 0, 9), quarter, mid, 16, 6, 4);
        s.act("24_charge", 0, "charge", null, s.d(0, 0, 14), s.d(-11, 3.4, 5), s.d(0, 1.6, 4), 3, 2, 26);
        s.act("25_death", 2, "death", null, s.d(0, 0, 9), s.d(-7, 5, 13), mid, 24, 14, 8);
        s.then("30_shatter_0", 20, p -> {
            s.arena.build(p.serverLevel(), s.centre);
            s.boss = p.serverLevel().getEntitiesOfClass(FossilBoss.class, new net.minecraft.world.phys.AABB(s.centre).inflate(30)).get(0);
            s.boss.setTarget(s.bait);
            s.boss.rouse();
            s.boss.endMove();
            IGoByJake.quicreate.boss.Fight.start(s.boss, "shatter");
            Demo.look(p, s.d(-3, 6, 15), s.d(0, 2, 2));
        });
        for (int i = 1; i < 6; i++) s.then("30_shatter_" + i, 12, p -> { });
    }
}
