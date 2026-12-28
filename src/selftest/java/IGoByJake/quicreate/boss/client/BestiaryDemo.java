package IGoByJake.quicreate.boss.client;

import IGoByJake.quicreate.boss.MarsTest;
import IGoByJake.quicreate.boss.mars.DireMole;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** Build-only: the later bosses for the camera. */
final class BestiaryDemo {
    private BestiaryDemo() {
    }

    static void mole() {
        Stage<DireMole> s = new Stage<>("mole", MarsTest.M);
        s.open(s.d(0, 9, 21), s.d(-13, 5, 8), s.d(-4, 2.5, 6), 6);
        Vec3 mid = s.d(0, 2.2, 0);
        java.util.function.Function<Vec3, java.util.function.Consumer<DireMole>> at = v -> b -> b.feels(v, null);
        Vec3 near = s.d(0, 0, 4.5), mid8 = s.d(0, 0, 8), far = s.d(0, 0, 12);
        s.act("10_stand", 0, "", at.apply(s.d(0, 0, 6.5)), s.d(0, 0, 6.5), s.d(-4, 3.5, 7), mid, 20, 14, 3);
        s.act("10_side", 0, "", at.apply(far), far, s.d(-9, 3, 4), s.d(0, 1.8, 4), 14, 7, 5);
        s.act("13_rake", 0, "rake", at.apply(near), near, s.d(-6, 5, 7), s.d(0, 1.5, 2), 10, 5, 5);
        s.act("14_slam", 0, "slam", at.apply(near), near, s.d(-7, 4, 6), s.d(0, 2.2, 2), 14, 7, 5);
        s.act("15_toss", 0, "toss", at.apply(s.d(0, 0, 3.4)), s.d(0, 0, 3.4), s.d(-7, 4, 6), s.d(0, 2.2, 2), 12, 5, 5);
        s.act("17_cuff", 0, "cuff", at.apply(near), near, s.d(-7, 5, 7), s.d(0, 2, 1), 5, 3, 3);
        s.act("18_bore", 0, "bore", b -> { b.endMove(); at.apply(far).accept(b); }, far, s.d(-6, 4, 8), s.d(0, 2, 2), 12, 4, 14);
        s.act("18_grab", 0, "grab", b -> {
            b.endMove();
            at.apply(near).accept(b);
            s.bait.setInvulnerable(false);
            s.bait.setHealth(s.bait.getMaxHealth());
        }, s.d(0, 0, 4), s.d(-6, 4, 7), s.d(0, 2.6, 1.5), 20, 5, 11);
        s.then("18_grab_z", 2, p -> s.bait.setInvulnerable(true));
        for (String from : new String[]{"roof", "own", "front"}) {
            s.act("18_eaten_" + from, 0, "grab", b -> {
                b.endMove();
                at.apply(near).accept(b);
                s.bait.setInvulnerable(false);
                s.bait.setHealth(s.bait.getMaxHealth());
                s.bait.setInvisible(from.equals("own"));
            }, s.d(0, 0, 4), s.d(-6, 4, 7), s.d(0, 2.6, 1.5), 22, 4, 1);
            for (int i = 0; i < 9; i++) s.then("18_eaten_" + from + "_" + i, 4, p -> {
                Vec3 e = s.bait.getEyePosition(), n = s.boss.body.now.nose();
                if (from.equals("own")) Demo.look(p, e, n);
                else if (from.equals("roof")) {
                    Vec3 way = s.bait.position().subtract(s.boss.position()).multiply(1, 0, 1).normalize();
                    Demo.look(p, s.bait.position().add(0, 1.2, 0).add(way.scale(5.2)).add(way.z * 2, 2.3, -way.x * 2), s.bait.position().add(0, 0.6, 0).lerp(s.boss.position(), 0.18));
                }
                else Demo.look(p, e.add(e.subtract(n).multiply(1, 0, 1).normalize().scale(5.5)).add(1.5, 0.8, 0), e);
            });
        }
        s.then("18_eaten_z", 2, p -> {
            s.bait.setInvulnerable(true);
            s.bait.setInvisible(false);
        });
        java.util.function.Consumer<DireMole> eyed = b -> { b.endMove(); IGoByJake.quicreate.boss.Fight.set(DireMole.class, b, "marked", s.bait); b.getEntityData().set((net.minecraft.network.syncher.EntityDataAccessor<Boolean>) IGoByJake.quicreate.boss.Fight.get(DireMole.class, null, "SEES"), true); };
        java.util.function.Consumer<DireMole> dark = b -> { eyed.accept(b); b.getEntityData().set((net.minecraft.network.syncher.EntityDataAccessor<Boolean>) IGoByJake.quicreate.boss.Fight.get(DireMole.class, null, "CLOUD"), true); };
        s.act("19_eye", 0, "", dark, mid8, s.d(-8, 1.7, 14), s.d(0, 6.5, 0), 40, 12, 4);
        s.act("19_roams", 0, "", b -> { dark.accept(b); b.getEntityData().set((net.minecraft.network.syncher.EntityDataAccessor<Boolean>) IGoByJake.quicreate.boss.Fight.get(DireMole.class, null, "ROAMS"), true); }, mid8, s.d(-8, 1.7, 14), s.d(0, 6.5, 0), 40, 50, 4);
        s.then("19_roams_z", 2, p -> s.boss.getEntityData().set((net.minecraft.network.syncher.EntityDataAccessor<Boolean>) IGoByJake.quicreate.boss.Fight.get(DireMole.class, null, "ROAMS"), false));
        s.then("19_hunter", 2, p -> IGoByJake.quicreate.boss.Fight.set(DireMole.class, s.boss, "storm", 72));
        for (int i = 0; i < 12; i++) s.then("19_hunter_" + i, 7, p -> s.boss.endMove());
        s.act("19_maelstrom", 1, "maelstrom", eyed, mid8, s.d(-13, 8, 12), s.d(0, 2, 1), 30, 16, 6);
        s.act("19_call", 1, "call", eyed, mid8, s.d(-9, 5, 16), s.d(0, 1, 6), 26, 16, 4);
        s.then("19_roof", 40, p -> Demo.look(p, s.d(2, 13, 3), s.d(0, 0, 6)));
        s.act("20_rite", 1, "rite", b -> b.endMove(), s.d(0, 0, 13), s.d(-15, 9, 17), s.d(0, 3, 2), 50, 22, 6);
        s.act("20_rite_near", 2, "rite", b -> b.endMove(), s.d(0, 0, 13), s.d(-5, 3, 12), s.d(0, 3.5, 0), 60, 20, 3);
        s.act("21_stunned", 0, "stunned", at.apply(mid8), mid8, s.d(-5, 3.5, 6), mid, 30, 14, 3);
        s.act("23_death", 0, "death", at.apply(mid8), mid8, s.d(-9, 5, 11), s.d(0, 2.5, 0), 20, 16, 7);
    }

}
