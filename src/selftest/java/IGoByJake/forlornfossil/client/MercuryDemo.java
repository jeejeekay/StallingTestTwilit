package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.MercuryTest;
import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.mercury.Ram;
import net.minecraft.world.entity.LivingEntity;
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
            Vec3 at = s.d(9, 0, 0);
            b.other().moveTo(at.x, at.y, at.z);
        };
        s.act("10_walk", 0, "", apart, s.d(4, 0, 6), s.d(2, 6, 15), s.d(3, 1.2, 1), 30, 16, 4);
        s.act("11_charge", 0, "charge", apart, s.d(0, 0, 11), s.d(-9, 4, 6), s.d(0, 1.4, 4), 25, 5, 5);
        s.act("12_butt", 0, "butt", apart, s.d(0, 0, 3.4), s.d(-6, 3, 5), s.d(0, 1.6, 1), 12, 4, 4);
        s.act("13_hop", 0, "hop", apart, s.d(0, 0, 7), s.d(-7, 4, 9), s.d(0, 2, 2), 18, 6, 5);
        s.act("13_ricochet", 0, "charge", b -> {
            apart.accept(b);
            b.face(-30);
        }, s.d(6, 0, 12), s.d(-7, 9, 16), s.d(4, 0.5, 7), 26, 4, 9);
        s.then("13_perch_0", 40, p -> {
            s.boss.endMove();
            s.bait.moveTo(s.d(0, 0, 4));
            if (s.boss.other() instanceof Ram twin) {
                twin.endMove();
                IGoByJake.forlornfossil.Fight.start(twin, "perch");
            }
            Demo.look(p, s.d(-2, 6, 5), s.d(10, 3, 0));
        });
        for (int i = 1; i < 6; i++) s.then("13_perch_" + i, 16, p -> {
            if (s.boss.other() != null) Demo.look(p, s.d(-2, 6, 5), s.boss.other().position().add(0, 1, 0));
        });
        s.act("14_pincer", 0, "pincer", b -> {
            apart.accept(b);
            Vec3 at = s.d(-9, 0, 0);
            b.moveTo(at.x, at.y, at.z);
        }, s.d(0, 0, 0), s.d(0, 7, 14), s.d(0, 1, 0), 46, 4, 5);
        s.then("14_pincer_9", 14, p -> s.bait.moveTo(s.d(0, 0, -12)));
        s.then("16_volley_0", 26, p -> {
            s.boss.endMove();
            s.bait.moveTo(s.d(0, 0, 6));
            if (s.boss.other() instanceof Ram twin) {
                twin.endMove();
                IGoByJake.forlornfossil.Fight.start(twin, "volley");
                Demo.look(p, twin.position().add(-5, 4, 6), twin.position().add(0, 1.5, 0));
            }
        });
        for (int i = 1; i < 4; i++) s.then("16_volley_" + i, 9, p -> { });
        s.act("17_turn", 2, "turn", apart, s.d(4, 0, 9), s.d(4, 5, 12), s.d(4, 1.5, 0), 24, 9, 4);
        s.act("18_whirl", 2, "whirl", b -> {
            if (b.other() == null) return;
            b.other().endMove();
            Vec3 at = s.d(0, 0, 4);
            b.other().moveTo(at.x, at.y, at.z);
        }, s.d(3, 0, 8), s.d(-8, 7, 12), s.d(0, 1, 3), 60, 16, 4);
        s.act("19_clash", 1, "clash", apart, s.d(0, 0, 9), s.d(-5, 3, 5), s.d(0, 1, 0.5), 30, 14, 2);
        s.act("20_death", 2, "death", b -> {
            if (b.other() == null) return;
            Vec3 at = s.d(4, 0, 0);
            b.other().moveTo(at.x, at.y, at.z);
        }, s.d(0, 0, 9), s.d(0, 5, 9), s.d(2, 1, 0), 40, 28, 3);
    }
}
