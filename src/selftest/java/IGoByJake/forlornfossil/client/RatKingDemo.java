package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.CairnfangTest;
import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.cairnfang.Cairnfang;
import IGoByJake.forlornfossil.cairnfang.Cairnling;
import IGoByJake.forlornfossil.cairnfang.Hide;
import IGoByJake.forlornfossil.world.DenPlan;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

import static IGoByJake.forlornfossil.client.Demo.look;
import static IGoByJake.forlornfossil.client.Demo.shot;

/** Build-only: pictures of the fight with Cairnfang. */
final class CairnfangDemo {
    private static Cairnfang beast;
    private static IronGolem bait;

    private CairnfangDemo() {
    }

    private static Vec3 d(double x, double y, double z) {
        return Vec3.atBottomCenterOf(CairnfangTest.DEN).add(x, y, z);
    }

    private static void make(String id) {
        try {
            var f = PhasedBoss.class.getDeclaredField("moves");
            f.setAccessible(true);
            for (Object o : (List<?>) f.get(beast)) if (((BossMove<?>) o).id.equals(id)) {
                beast.startMove((BossMove<?>) o);
                return;
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        throw new IllegalStateException(id);
    }

    /** In the middle facing south, wearing so much, its prey at this place, starting this move; then so many pictures. */
    private static void act(String name, String move, int wears, Vec3 prey, Vec3 from, Vec3 to, int first, int apart, int count) {
        shot(name + "_0", first, p -> {
            beast.endMove();
            beast.level().getEntitiesOfClass(Cairnling.class, AABB.ofSize(d(0, 0, 0), 80, 40, 80)).forEach(Entity::discard);
            beast.moveTo(d(0, 0, 0));
            beast.face(0);
            beast.setHealth(beast.getMaxHealth());
            CairnfangTest.dress(beast, wears);
            bait.moveTo(prey);
            beast.setTarget(bait);
            if (!move.isEmpty()) make(move);
            look(p, from, to);
        });
        for (int i = 1; i < count; i++) shot(name + "_" + i, apart, p -> { });
    }

    static void script() {
        shot("80_den", 120, (ServerPlayer p) -> {
            p.setGameMode(GameType.SPECTATOR);
            p.serverLevel().setDayTime(6000);
            DenPlan.build(p.serverLevel(), CairnfangTest.DEN);
            look(p, d(0, 5, 20), d(0, 1.5, 0));
        });
        shot("80b_den_above", 40, p -> look(p, d(14, 11, 12), d(-3, 0, -3)));
        shot("81_asleep", 40, p -> look(p, d(-4.5, 2.6, 6.5), d(0, 0.7, 0)));
        shot("82_waking_0", 30, p -> {
            beast = p.serverLevel().getEntitiesOfClass(Cairnfang.class, AABB.ofSize(d(0, 0, 0), 80, 60, 80)).get(0);
            bait = EntityType.IRON_GOLEM.create(p.level());
            bait.setNoAi(true);
            bait.setInvulnerable(true);
            bait.setInvisible(true);
            bait.moveTo(d(0, 0, 8));
            p.level().addFreshEntity(bait);
            beast.setTarget(bait);
            look(p, d(-5.5, 3, 8), d(0, 1.6, 1));
        });
        for (int i = 1; i < 4; i++) shot("82_waking_" + i, 14, p -> { });
        Vec3 side = d(-9, 2.6, 2), quarter = d(-6, 3.2, 8.5), mid = d(0, 1.6, 0.8), high = d(-7, 9, 9);
        act("83_prowl", "", Hide.ALL, d(0, 0, 7), d(0, 10, -9), d(0, 0.5, 4), 20, 7, 8);
        act("84_bare", "", 0, d(0, 0, 9), quarter, mid, 8, 6, 2);
        act("85_leap", "leap", Hide.ALL, d(0, 0, 10), d(-12, 4, 5), d(0, 2, 5), 18, 6, 5);
        act("86_rake", "rake", Hide.ALL, d(0, 0, 5), d(-5, 4, 10), d(0, 1.5, 2.5), 14, 4, 6);
        act("87_charge", "charge", Hide.ALL, d(-7, 0, 14), d(3, 5, 13), d(-4, 1, 6), 24, 6, 6);
        act("88_furrow", "furrow", Hide.ALL, d(0, 0, 10), d(-10, 4, 6), d(0, 1.5, 5), 17, 6, 5);
        act("89_snapside", "snapside", Hide.ALL, d(2, 0, 0), d(6, 3, 5), d(0, 1.5, 0), 12, 5, 2);
        act("90_howl", "howl", Hide.ALL, d(0, 0, 9), quarter, d(0, 2.2, 1), 34, 10, 1);
        act("91_scatter", "scatter", Hide.ALL, d(0, 0, 6), high, d(0, 0.5, 2), 16, 8, 6);
        act("92_hurl", "hurl", 0b000110010010, d(0, 0, 9), d(-9, 4, 7), d(0, 1.5, 4), 20, 5, 6);
        act("93_crosscut", "crosscut", 0b100001000001, d(0, 0, 7), high, d(0, 0.5, 3), 14, 6, 8);
        act("94_stagger", "stagger", 0b001010110110, d(0, 0, 8), quarter, mid, 26, 6, 1);
        act("95_death", "death", 0b000000100010, d(0, 0, 9), quarter, d(0, 1.2, 1), 40, 24, 3);
        shot("96_wolves", 26, p -> {
            for (int i = 0; i < 4; i++) {
                Cairnling k = IGoByJake.forlornfossil.ForlornFossil.CAIRNLING.get().create(p.serverLevel());
                k.setNoAi(true);
                k.moveTo(d(-14 + i * 1.5, 0, 6 + i % 2).x, d(0, 0, 0).y, d(0, 0, 6 + i % 2).z, i * 50 - 60, 0);
                k.yBodyRot = k.yHeadRot = i * 50 - 60;
                p.serverLevel().addFreshEntity(k);
            }
            look(p, d(-12, 1.9, 10), d(-12, 0.5, 6));
        });
    }
}
