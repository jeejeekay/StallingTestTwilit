package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.entity.Shot;
import IGoByJake.forlornfossil.entity.Critter;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.mars.Vesper;
import IGoByJake.forlornfossil.world.Arenas;
import net.minecraft.core.BlockPos;

import java.util.Set;

/** Build-only: the bosses of Mars. */
public final class MarsTest {
    public static final Fight<Vesper> V = new Fight<>("vesper", Vesper.class, Arenas.BELLS, 2808);

    private MarsTest() {
    }

    static void vesper() {
        V.builds("bell_cave");
        V.generates("bell_cave");
        V.step("sleeps under the roof", 30, () -> { }, () -> SelfTest.waited > 20 && V.boss.asleep() && V.boss.getY() > V.centre.getY() + 8);
        V.step("wakes when you come in", 140, () -> V.bait(V.d(2, 6)), () -> !V.boss.asleep() && V.boss.move() == null);
        V.step("in the silence she forgets where you are", 200, () -> V.boss.hears(V.d(5, 5), null), () -> {
            V.bait(V.d(0, 12));
            if (V.boss.move() != null) V.boss.endMove();                                 // or she calls, and knows again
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
