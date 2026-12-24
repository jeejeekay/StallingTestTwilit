package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.entity.Shot;
import IGoByJake.forlornfossil.moon.Moonshear;
import IGoByJake.forlornfossil.moon.ShearBody;
import IGoByJake.forlornfossil.world.Arenas;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

/** Build-only: the boss of the Moon's craters. */
public final class MoonTest {
    public static final Fight<Moonshear> S = new Fight<>("moonshear", Moonshear.class, Arenas.CRATER, 808);

    private MoonTest() {
    }

    private static int sent;
    private static double low, high;

    /** Waits for the orb to come close, and strikes it. */
    private static boolean play() {
        Shot o = S.boss.orb();
        if (o == null || o.isRemoved() || o.owner() != S.boss || !(S.boss.doing("orb") && S.boss.stage().ordinal() == 1 || S.boss.doing("watch"))) return false;
        if (o.middle().distanceTo(S.prey.getBoundingBox().getCenter()) > 3.4) return false;
        boolean struck = o.hurt(SelfTest.level.damageSources().mobAttack(S.prey), 4);
        if (struck) sent++;
        return struck;
    }

    static void moonshear() {
        Moonshear.meal = "minecraft:ravager";                        // Cataclysm is not here; anything will do to be eaten
        S.builds("still_crater");
        S.step("something stands over it, and it lies under that and waits", 30, () -> { }, () -> SelfTest.waited > 20 && S.boss.meals().size() == 1 && S.boss.asleep() && S.boss.body.now.head().y < S.centre.getY() - 1);
        S.step("somebody comes close, and that is that for the crab", 90, () -> S.bait(S.d(0, 8)), () -> S.boss.doing("wake") && S.during("wake", 1) && S.boss.meals().isEmpty());
        S.step("and up it comes", 40, () -> { }, () -> S.boss.body.now.head().y > S.centre.getY() + 4);
        S.step("in one piece: every bit of it the same way from the next", 60, () -> { }, () -> {
            for (int i = 1; i <= ShearBody.BONES; i++) {
                double d = S.boss.body.now.spine[i].distanceTo(S.boss.body.now.spine[i - 1]);
                if (d > ShearBody.STEP + 0.05) SelfTest.check("moonshear: pulled apart", false, i + ": " + d);
            }
            return SelfTest.waited > 50;
        });
        S.step("the orb is the first thing it does", 200, () -> { }, () -> {
            S.bait(S.d(0, 10));
            return S.during("orb", 1) && S.boss.orb() != null;
        });
        S.step("sent back, it goes off in its mouth, and down it comes", 240, () -> {
            sent = 0;
            S.was = S.boss.getHealth();
        }, () -> {
            S.bait(S.d(0, 10));
            play();
            return sent == 1 && S.boss.doing("daze") && S.boss.learned() && S.boss.getHealth() < S.was - 15;
        });
        S.step("its head lies on the floor where one can get at it", 60, () -> { }, () -> S.during("daze", 1) && S.boss.body.now.head().y < S.centre.getY() + 1.7);
        S.step("and there steel hurts it", 0, () -> { }, () -> {
            S.was = S.boss.getHealth();
            S.blow(10);
            return S.was - S.boss.getHealth() > 13;
        });
        S.step("the next time it has learned: it sends it back once", 420, () -> {
            S.boss.endMove();
            S.bait(S.d(0, 10));
            S.make("orb");
            sent = 0;
        }, () -> {
            S.bait(S.d(0, 10));
            if (play() && sent == 1) S.count = 0;
            if (S.boss.doing("bat")) S.count = 1;
            return sent == 2 && S.count == 1 && S.boss.doing("daze");
        });
        S.step("awake, steel does it half as much", 0, () -> S.boss.endMove(), () -> {
            S.was = S.boss.getHealth();
            S.blow(10);
            return S.was - S.boss.getHealth() < 6;
        });
        S.step("come close and it throws you off, and it does not hurt", 60, () -> {
            S.boss.endMove();
            S.bait(S.round(40, 3.4));
        }, () -> S.prey.getDeltaMovement().horizontalDistance() > 0.4 && !Fight.hurt(S.prey));
        for (double[] at : new double[][]{{0, 8}, {-7, 6}, {9, -5}}) S.step("it closes on where you stand, " + (int) at[0] + " " + (int) at[1], 40, () -> {
            S.place(0, 0, 0);
            S.bait(S.d(at[0], at[1]));
            S.make("snip");
        }, () -> S.during("snip", 1) && Fight.hurt(S.prey));
        S.step("the gate comes along the floor", 60, () -> {
            S.place(0, 0, 0);
            S.bait(S.d(2, 11));
            S.make("gate");
        }, () -> S.during("gate", 1) && Fight.hurt(S.prey));
        S.step("and one who jumps is spared", 60, () -> {
            S.place(0, 0, 0);
            S.bait(S.d(0, 9));
            S.make("gate");
            low = 99;
        }, () -> {
            if (S.during("gate", 1)) {
                S.prey.moveTo(S.d(0, 1.6, 9));
                low = Math.min(low, S.boss.body.now.head().distanceTo(S.d(0, 1, 9)));
            }
            if (Fight.hurt(S.prey)) SelfTest.check("moonshear: caught in the air by the gate", false, "");
            return S.during("gate", 2) && low < 4;
        });
        S.step("under the sand to you, and up", 90, () -> {
            S.place(0, 0, 0);
            S.bait(S.d(6, 9));
            S.make("erupt");
        }, () -> S.during("erupt", 1) && Fight.hurt(S.prey) && S.boss.position().distanceTo(S.d(6, 9)) < 2.5);
        S.step("from hole to hole", 110, () -> {
            S.place(0, 0, 0);
            S.bait(S.d(0, 12));
            S.make("leap");
            high = 0;
        }, () -> {
            high = Math.max(high, S.boss.body.now.head().y - S.centre.getY());
            return Fight.hurt(S.prey) && high > 5.5;
        });
        S.step("and it lives there now", 60, () -> { }, () -> S.boss.move() == null && S.boss.position().distanceTo(S.d(0, 12)) < 2);
        S.step("crystals", 90, () -> {
            S.place(0, 0, 0);
            S.bait(S.d(0, 9));
            S.make("cough");
        }, () -> Fight.hurt(S.prey));
        S.step("an arrow into the orb while it makes it, and it is gone", 60, () -> {
            S.place(0, 0, 0);
            S.bait(S.d(0, 10));
            S.make("orb");
            S.was = S.boss.getHealth();
        }, () -> {
            if (S.during("orb", 0) && S.boss.stageTicks() == 20) {
                Vec3 at = S.boss.body.now.tips();
                var arrow = new net.minecraft.world.entity.projectile.Arrow(SelfTest.level, at.x, at.y, at.z);
                arrow.setOwner(S.prey);
                S.boss.invulnerableTime = 0;
                S.boss.hurt(SelfTest.level.damageSources().arrow(arrow, S.prey), 6);
            }
            return S.boss.orb() == null && S.boss.getHealth() < S.was - 12 && !S.boss.doing("daze");
        });
        S.everyMove(Set.of("wake", "death"), S.d(3, 9), 1600);
        S.dies(60, 7, 40, 900, Fight.trophy("moon_pearl"), () -> S.around(Shot.class).isEmpty());
        S.chooses(3400, 7, 8, 200);
        S.settles(() -> S.boss.meals().size() == 1);
    }
}
