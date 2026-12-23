package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.entity.Shot;
import IGoByJake.forlornfossil.entity.Critter;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.mars.Gustwright;
import IGoByJake.forlornfossil.mars.HoodooStrider;
import IGoByJake.forlornfossil.mars.Vesper;
import IGoByJake.forlornfossil.world.Arenas;
import net.minecraft.core.BlockPos;

import java.util.Set;

/** Build-only: the bosses of Mars. */
public final class MarsTest {
    public static final Fight<HoodooStrider> S = new Fight<>("strider", HoodooStrider.class, Arenas.CANYON, 2008);

    public static final Fight<Gustwright> G = new Fight<>("gustwright", Gustwright.class, Arenas.NEST, 2408);
    public static final Fight<Vesper> V = new Fight<>("vesper", Vesper.class, Arenas.BELLS, 2808);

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
        S.dies(40, 2.5, 26, 900, Fight.trophy("stilt_drum"), () -> S.around(Prop.class).isEmpty());
        S.chooses(2000, 7, 9, 90);
        S.settles(() -> S.boss.tall() > 0.99 && S.around(Prop.class).isEmpty());
    }

    static void gustwright() {
        G.builds("weaver_ground");
        G.generates("weaver_ground");
        G.step("wakes and takes off", 120, () -> G.bait(G.d(2, 6)), () -> !G.boss.asleep() && G.boss.aloft() && G.boss.getY() > G.centre.getY() + 2);
        G.step("ties knots", 160, () -> { }, () -> G.boss.knots(0) >= 3);
        G.step("throws spears while it has a knot of them", 80, () -> {
            G.bait(G.d(0, 6));
            G.make("spears");
        }, () -> G.around(Shot.class).stream().anyMatch(s -> s.kind() == Shot.Kind.GALE));
        G.step("sends a wall of whirlwinds, with a gap in it", 60, () -> G.make("wall"), () -> G.around(Field.class).stream().filter(f -> f.kind() == Field.COLUMN).count() == 11);
        G.step("spins itself a nest nothing gets through", 80, () -> G.make("nest"), () -> {
            if (!G.boss.nested()) return false;
            G.was = G.boss.getHealth();
            G.blow(30);
            return G.boss.getHealth() == G.was;
        });
        G.step("cut that knot and the nest is gone", 10, () -> G.around(Prop.class).stream().filter(p -> p.state() == Gustwright.NESTS).forEach(p -> p.crumble(null)), () -> !G.boss.nested());
        G.step("cut them all and it falls out of the sky", 200, () -> G.around(Prop.class).forEach(p -> p.crumble(G.prey)), () -> G.during("unravel", 1) && G.boss.open() && G.boss.getY() < G.centre.getY() + 1.5);
        G.step("dives, and sticks if it misses", 160, () -> {
            G.boss.endMove();
            G.make("needle");
        }, () -> {
            if (G.during("needle", 1)) G.bait(G.d(18, 0));
            return G.boss.doing("stuck") && G.boss.open();
        });
        G.everyMove(Set.of("wake", "death"), G.d(3, 7), 4200);
        G.dies(60, 3, 26, 900, Fight.trophy("weavers_needle"), () -> G.around(Prop.class).isEmpty() && G.around(Field.class).isEmpty());
        G.chooses(2000, 6, 8, 80);
        G.settles(() -> G.around(Prop.class).isEmpty() && !G.boss.nested());
    }

    static void vesper() {
        V.builds("bell_cave");
        V.generates("bell_cave");
        V.step("sleeps under the roof", 30, () -> { }, () -> SelfTest.waited > 20 && V.boss.asleep() && V.boss.getY() > V.centre.getY() + 8);
        V.step("wakes when you come in", 140, () -> V.bait(V.d(2, 6)), () -> !V.boss.asleep() && V.boss.move() == null);
        V.step("in the silence she forgets where you are", 200, () -> V.boss.hears(V.d(5, 5), null), () -> {
            V.bait(V.d(0, 12));
            return V.boss.deaf();
        });
        V.step("and calls: the call finds whoever stands", 120, () -> V.make("listen"), () -> {
            V.prey.setOnGround(true);
            return !V.boss.deaf() && V.boss.prey().distanceTo(V.prey.position()) < 1.5;
        });
        V.step("but not who keeps low", 90, () -> {
            V.boss.hears(V.d(-9, -9), null);
            V.prey.setShiftKeyDown(true);
            V.make("listen");
        }, () -> {
            V.prey.setOnGround(true);
            return V.during("listen", 2) && V.boss.prey().distanceTo(V.prey.position()) > 8;
        });
        V.step("swoops where the noise was, not where you are", 80, () -> {
            V.prey.setShiftKeyDown(false);
            V.boss.endMove();
            V.bait(V.d(0, 14));
            V.boss.hears(V.d(-8, -4), null);
            V.make("swoop");
        }, () -> V.during("swoop", 1) && V.boss.position().subtract(V.d(-8, -4)).horizontalDistance() < 3 && !Fight.hurt(V.prey));
        V.step("a bell brings her in head first", 120, () -> {
            BlockPos bell = null;
            for (BlockPos p : BlockPos.betweenClosed(V.centre.offset(-18, 0, -18), V.centre.offset(18, 3, 18))) if (SelfTest.level.getBlockState(p).is(ForlornFossil.DUSK_BELL.get())) bell = p.immutable();
            SelfTest.check("vesper: there is a bell", bell != null, "" + bell);
            IGoByJake.forlornfossil.block.DuskBellBlock.ring(SelfTest.level, bell);
        }, () -> V.during("stunned", 1) && V.boss.open());
        V.step("lying there she takes nearly double", 0, () -> V.bait(V.round(90, 3)), () -> {
            V.was = V.boss.getHealth();
            V.blow(10);
            return V.was - V.boss.getHealth() > 12;
        });
        V.step("her daughters come", 120, () -> {
            V.boss.endMove();
            V.make("swarm");
        }, () -> V.around(Critter.class).size() >= 5);
        V.step("takes hold and drinks, till it hurts", 160, () -> {
            V.around(Critter.class).forEach(net.minecraft.world.entity.Entity::discard);
            V.boss.endMove();
            V.bait(V.d(0, 5));
            V.boss.hears(V.d(0, 5), null);
            V.make("drain");
        }, () -> V.during("drain", 1) && Fight.hurt(V.prey));
        V.everyMove(Set.of("wake", "death", "ring"), V.d(3, 7), 4600);
        V.dies(60, 3, 26, 900, Fight.trophy("dusk_ear"), () -> V.around(Critter.class).isEmpty());
        V.chooses(2000, 6, 8, 80);
        V.settles(() -> true, 12);
    }
}
