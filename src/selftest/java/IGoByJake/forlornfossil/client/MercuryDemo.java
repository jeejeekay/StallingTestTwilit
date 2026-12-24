package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.MercuryTest;
import IGoByJake.forlornfossil.mercury.Ram;
import net.minecraft.world.phys.Vec3;

/** Build-only: the bosses of Mercury, for the camera. */
final class MercuryDemo {
    private MercuryDemo() {
    }

    static void rams() {
        Stage<Ram> s = new Stage<>("rams", MercuryTest.R);
        s.keeps = true;
        s.open(s.d(0, 11, 20), s.d(-6, 3, 17), s.d(1, 4, 9), 5);
        java.util.function.Consumer<Ram> apart = b -> {
            if (b.other() == null) return;
            b.other().endMove();
            Vec3 at = s.d(8, 0, 1);
            b.other().moveTo(at.x, at.y, at.z);
        };
        java.util.function.Consumer<Ram> beside = b -> {
            apart.accept(b);
            Vec3 at = s.d(0, 0, 8);
            b.moveTo(at.x, at.y, at.z);
        };
        s.act("10_walk", 0, "", beside, s.d(10, 0, 12), s.d(-3, 5, 19), s.d(0, 1.4, 10), 30, 9, 8);
        s.act("11_circuit", 0, "circuit", beside, s.d(6, 0, 8), s.d(0, 9, 0), s.d(0, 1, 18), 30, 1, 1);
        for (int i = 0; i < 12; i++) s.then("11_circuit_side_" + i, 2, p -> Demo.look(p, s.boss.position().multiply(0.55, 1, 0.55).add(s.d(0, 0, 0).multiply(0.45, 0, 0.45)).add(0, 2, 0), s.boss.position().add(0, 1.4, 0)));
        s.act("11_dash", 0, "dash", b -> {
            apart.accept(b);
            Vec3 at = s.d(-17, 0, 5);
            b.moveTo(at.x, at.y, at.z);
        }, s.d(0, 0, 5), s.d(-6, 7, 17), s.d(-3, 1, 5), 14, 5, 7);
        s.act("12_butt", 0, "butt", beside, s.d(0, 0, 12), s.d(-7, 4, 14), s.d(0, 1.6, 10), 12, 4, 4);
        s.act("13_hop", 0, "hop", beside, s.d(0, 0, 15), s.d(-8, 5, 17), s.d(0, 2, 11), 18, 6, 5);
        s.then("13_perch_0", 10, p -> {
            s.boss.endMove();
            s.bait.moveTo(s.d(0, 0, 11));
            s.boss.moveTo(s.d(7, 0, 0).x, s.d(7, 0, 0).y, s.d(7, 0, 0).z);
            if (s.boss.other() instanceof Ram twin) twin.endMove();
            IGoByJake.forlornfossil.Fight.start(s.boss, "perch");
            Demo.look(p, s.d(-9, 8, 12), s.d(1, 4, 1));
        });
        for (int i = 1; i < 15; i++) s.then("13_perch_" + i, 7, p -> { });
        s.act("14_pincer", 0, "pincer", b -> {
            apart.accept(b);
            Vec3 at = s.d(-9, 0, 9);
            b.moveTo(at.x, at.y, at.z);
        }, s.d(0, 0, 9), s.d(0, 7, 20), s.d(0, 1, 9), 46, 4, 5);
        s.then("14_pincer_9", 14, p -> s.bait.moveTo(s.d(0, 0, -12)));
        s.act("16_volley", 0, "volley", beside, s.d(0, 0, 17), s.d(-8, 5, 15), s.d(0, 1.5, 10), 26, 9, 4);
        s.act("17_flip", 1, "dash", b -> {
            apart.accept(b);
            Vec3 at = s.d(12, 0, 6);
            b.moveTo(at.x, at.y, at.z);
        }, s.d(17, 0, 6), s.d(12, 4, 14), s.d(17, 1.5, 6), 21, 2, 12);
        s.act("17_roll", 1, "roll", beside, s.d(3, 0, 16), s.d(-7, 4, 15), s.d(0, 1.5, 10), 12, 6, 6);
        s.act("17_storm", 1, "storm", beside, s.d(3, 0, 14), s.d(-9, 5, 18), s.d(0, 5, 2), 30, 14, 7);
        s.act("17_hammer", 1, "hammer", beside, s.d(3, 0, 14), s.d(-8, 4, 15), s.d(1, 2, 11), 22, 4, 9);
        s.act("17_noose", 1, "noose", beside, s.d(3, 0, 14), s.d(-8, 8, 18), s.d(1, 1, 12), 26, 8, 8);
        s.act("18_great", 1, "great", b -> {
            if (b.other() == null) return;
            b.other().endMove();
            Vec3 at = s.d(-4, 0, 9), me = s.d(4, 0, 9);
            b.moveTo(me.x, me.y, me.z);
            b.other().moveTo(at.x, at.y, at.z);
        }, s.d(3, 0, 15), s.d(-9, 7, 19), s.d(0, 2.5, 9), 40, 8, 9);
        s.act("17_arc", 1, "arc", b -> {
            if (b.other() == null) return;
            b.other().endMove();
            Vec3 at = s.d(-14, 0, 3), me = s.d(14, 0, -3);
            b.moveTo(me.x, me.y, me.z);
            b.other().moveTo(at.x, at.y, at.z);
        }, s.d(0, 0, 9), s.d(0, 12, 21), s.d(0, 0, 2), 70, 14, 4);
        s.act("18_whirl", 2, "whirl", b -> {
            if (b.other() == null) return;
            b.other().endMove();
            Vec3 at = s.d(-4, 0, 9), me = s.d(4, 0, 9);
            b.moveTo(me.x, me.y, me.z);
            b.other().moveTo(at.x, at.y, at.z);
        }, s.d(3, 0, 13), s.d(-9, 8, 18), s.d(0, 1, 9), 60, 16, 4);
        s.act("19_clash", 1, "clash", beside, s.d(0, 0, 15), s.d(-6, 4, 13), s.d(0, 1, 8.5), 30, 14, 2);
        s.act("20_death", 2, "death", b -> {
            if (b.other() == null) return;
            Vec3 at = s.d(5, 0, 8), me = s.d(0, 0, 8);
            b.moveTo(me.x, me.y, me.z);
            b.other().moveTo(at.x, at.y, at.z);
        }, s.d(0, 0, 15), s.d(0, 5, 17), s.d(2, 1, 8), 40, 28, 3);
    }
}
