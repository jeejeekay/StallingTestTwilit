package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.MercuryTest;
import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.mercury.Kilnback;
import IGoByJake.forlornfossil.mercury.Meridian;
import IGoByJake.forlornfossil.mercury.Ram;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Build-only: the bosses of Mercury, for the camera. */
final class MercuryDemo {
    private MercuryDemo() {
    }

    static void meridian() {
        Stage<Meridian> s = new Stage<>("mantis", MercuryTest.M);
        s.keeps = true;
        s.open(s.d(0, 17, 25), s.d(-4, 3, 18), s.d(-4, 3, 7), 5);
        Vec3 mid = s.d(0, 2.6, 0);
        s.act("10_walk", 0, "", null, s.d(0, 0, 7), s.d(-7, 4, 9), mid, 30, 16, 4);
        s.act("11_reap", 0, "reap", null, s.d(0, 0, 4), s.d(-7, 4, 5), s.d(0, 2, 1.5), 14, 4, 6);
        s.act("12_lunge", 0, "lunge", null, s.d(0, 0, 8), s.d(-9, 3, 5), s.d(0, 2, 3), 17, 3, 4);
        s.act("13_beam", 0, "beam", null, s.d(6.5, 0, 14), s.d(-9, 8, 14), s.d(1, 2.5, 4), 46, 16, 5);
        s.act("14_glass", 0, "glass", null, s.d(0, 0, 9), s.d(-9, 6, 13), s.d(0, 2.5, 5), 34, 9, 4);
        s.act("15_volley", 1, "volley", null, s.d(0, 0, 10), s.d(-6, 4, 11), s.d(0, 2.4, 2), 22, 6, 4);
        s.act("16_parry", 1, "parry", null, s.d(0, 0, 5), s.d(-4, 3, 6), s.d(0, 2.6, 0.5), 18, 12, 2);
        s.act("17_dial", 1, "dial", null, s.d(4, 0, 9), s.d(-3, 13, 19), s.d(0, 0.5, 0), 70, 22, 4);
        s.act("18_web", 1, "web", null, s.d(4, 0, 3), s.d(-3, 15, 20), s.d(0, 0.5, 0), 54, 24, 4);
        s.act("19_mirage", 2, "mirage", null, s.d(0, 0, 0), s.d(0, 13, 21), s.d(0, 1, 0), 40, 12, 7);
        s.act("20_shatter", 0, "shatter", null, s.d(0, 0, 9), s.d(-5, 3, 6), s.d(0, 1.6, 0), 30, 14, 2);
        s.act("21_death", 2, "death", null, s.d(0, 0, 9), s.d(-5, 4, 7), s.d(0, 1.2, 0), 40, 28, 3);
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
        s.act("13_filings", 0, "filings", apart, s.d(0, 0, 10), s.d(-6, 4, 9), s.d(0, 1.8, 1), 36, 8, 4);
        s.act("14_pincer", 0, "pincer", b -> {
            apart.accept(b);
            Vec3 at = s.d(-9, 0, 0);
            b.moveTo(at.x, at.y, at.z);
        }, s.d(0, 0, 0), s.d(0, 7, 14), s.d(0, 1, 0), 46, 4, 5);
        s.then("14_pincer_9", 14, p -> s.bait.moveTo(s.d(0, 0, -12)));
        s.act("15_well", 1, "well", apart, s.d(0, 0, 8), s.d(-9, 8, 14), s.d(0, 1, 2), 40, 20, 3);
        s.act("16_rail", 1, "rail", apart, s.d(2, 0, 6), s.d(-2, 14, 20), s.d(0, 0.5, 0), 26, 9, 6);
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

    static void kilnback() {
        Stage<Kilnback> s = new Stage<>("kiln", MercuryTest.K);
        s.keeps = true;
        s.open(s.d(0, 17, 26), s.d(-6, 3, 19), s.d(-5, 4, 9), 5);
        Vec3 mid = s.d(0, 2, 0);
        s.act("10_crawl", 0, "", null, s.d(0, 0, 14), s.d(-11, 9, 13), s.d(0, 1, 3), 40, 34, 6);
        s.act("11_spit", 0, "spit", null, s.d(0, 0, 11), s.d(-9, 5, 10), s.d(0, 2, 4), 20, 9, 5);
        s.act("12_bite", 0, "bite", null, s.d(0, 0, 5), s.d(-7, 4, 6), s.d(0, 1.5, 2), 13, 4, 5);
        s.act("13_slam", 0, "slam", null, s.d(0, 0, 7), s.d(-10, 6, 11), mid, 22, 5, 5);
        s.act("14_spin", 0, "spin", null, s.d(0, 0, 10), s.d(-9, 8, 14), s.d(0, 1, 4), 22, 9, 5);
        s.act("15_steam", 0, "steam", null, s.d(5, 0, 3), s.d(-3, 9, 14), mid, 24, 12, 4);
        s.act("16_bellows", 1, "bellows", null, s.d(0, 0, 10), s.d(-9, 5, 10), s.d(0, 2, 5), 40, 14, 5);
        s.then("17_valve_0", 14, p -> {
            s.boss.endMove();
            Prop v = p.serverLevel().getEntitiesOfClass(Prop.class, s.boss.getBoundingBox().inflate(40), q -> q.kind() == Prop.Kind.VENT).stream().findFirst().orElse(null);
            if (v == null) return;
            v.state(1);
            v.hurt(p.damageSources().mobAttack((LivingEntity) s.bait), 1);
            Demo.look(p, v.position().add(-5, 4, 6), v.position().add(0, 2.5, 0));
        });
        s.then("17_valve_1", 14, p -> { });
        s.act("18_quenched", 1, "quenched", null, s.d(0, 0, 10), s.d(-7, 4, 8), mid, 30, 14, 2);
        s.act("19_crack", 1, "crack", null, s.d(0, 0, 10), s.d(-9, 6, 11), mid, 34, 8, 5);
        s.act("20_slough", 2, "slough", null, s.d(0, 0, 11), s.d(-8, 7, 12), s.d(0, 0.5, 4), 30, 10, 4);
        s.act("21_heart", 2, "heart", null, s.d(0, 0, 9), s.d(-8, 5, 10), s.d(0, 1.4, 0), 30, 12, 4);
        s.act("22_death", 2, "death", null, s.d(0, 0, 9), s.d(-5, 4, 8), s.d(0, 0.6, 0), 44, 28, 3);
    }
}
