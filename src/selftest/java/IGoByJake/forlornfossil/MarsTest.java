package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.entity.Shot;
import IGoByJake.forlornfossil.mars.HoodooStrider;
import IGoByJake.forlornfossil.world.Arenas;
import net.minecraft.world.item.Items;

import java.util.Set;

/** Build-only: the bosses of Mars. */
public final class MarsTest {
    public static final Fight<HoodooStrider> S = new Fight<>("strider", HoodooStrider.class, Arenas.CANYON, 2008);

    private MarsTest() {
    }

    static void strider() {
        S.builds("stilt_canyon");
        S.generates("stilt_canyon");
        S.step("asleep it is no higher than a boulder", 20, () -> S.bait(S.d(0, 15)), () -> SelfTest.waited > 15 && S.boss.asleep() && S.boss.body.now.body.y < S.centre.getY() + 3);
        S.step("wakes and stands up, high out of reach", 160, () -> S.bait(S.d(2, 6)), () -> !S.boss.asleep() && S.boss.move() == null && S.boss.body.now.body.y > S.centre.getY() + 5.8);
        S.step("a stilt can be struck, and in the end it breaks under it", 60, () -> {
            S.place(0, 0, 0);
            S.bait(S.d(1.5, 1.5));
            S.count = 0;
        }, () -> {
            if (S.boss.doing("topple")) return true;
            S.blow(9);
            S.count++;
            return false;
        });
        S.step("down there, blows count for more", 60, () -> { }, () -> {
            if (!S.during("topple", 1)) return false;
            S.was = S.boss.getHealth();
            S.bait(S.round(0, 4));
            S.blow(10);
            float down = S.was - S.boss.getHealth();
            SelfTest.check("strider: numbers", true, S.count + " blows to break a stilt; a blow of ten when it is down " + down);
            return down > 9;
        });
        S.step("stabs where you stood", 60, () -> {
            S.place(0, 0, 0);
            S.bait(S.d(0, 5.5));
            S.make("stab");
        }, () -> Fight.hurt(S.prey));
        S.step("stamps, and the ring reaches you", 90, () -> {
            S.place(0, 0, 0);
            S.bait(S.d(0, 7));
            S.prey.setOnGround(true);
            S.make("stomp");
        }, () -> {
            S.prey.setOnGround(true);
            return Fight.hurt(S.prey);
        });
        S.step("throws slabs", 60, () -> {
            S.place(0, 0, 0);
            S.bait(S.d(0, 12));
            S.make("fling");
        }, () -> !S.around(Shot.class).isEmpty());
        S.everyMove(Set.of("wake", "death"), S.d(3, 7), 3600);
        S.step("two thirds: up again on shorter legs, its old ones lying there", 500, () -> { }, () -> {
            S.bait(S.round(40, 2.5));
            S.blow(16);
            return S.boss.phaseIndex() == 1 && S.boss.tall() < 0.7 && S.around(Prop.class).size() >= 2;
        });
        S.step("one third: shorter still, and in a hurry", 700, () -> { }, () -> {
            S.bait(S.round(40, 2.5));
            S.blow(16);
            return S.boss.phaseIndex() == 2 && S.boss.tall() < 0.45;
        });
        S.step("when it is impatient it sticks fast", 400, () -> S.boss.endMove(), () -> {
            S.bait(S.round(90, 9));
            if (S.boss.move() == null || !S.boss.doing("stab") && !S.boss.doing("jab") && !S.boss.doing("stuck")) S.make("stab");
            return S.boss.doing("stuck") && S.boss.open();
        });
        S.dies(40, 2.5, 26, 900, Items.RED_SANDSTONE, () -> S.around(Prop.class).isEmpty());
        S.chooses(2000, 7, 9, 90);
        S.settles(() -> S.boss.tall() > 0.99 && S.around(Prop.class).isEmpty());
    }
}
