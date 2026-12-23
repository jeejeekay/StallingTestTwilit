package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.entity.Critter;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.entity.Shot;
import IGoByJake.forlornfossil.entity.Ray;
import IGoByJake.forlornfossil.venus.GlowPit;
import IGoByJake.forlornfossil.venus.Halflife;
import net.minecraft.world.phys.Vec3;
import IGoByJake.forlornfossil.world.Arenas;

import java.util.Set;

/** Build-only: the bosses of Venus. */
public final class VenusTest {
    public static final Fight<Halflife> H = new Fight<>("halflife", Halflife.class, Arenas.PIT, 4408);

    private VenusTest() {
    }

    private static Halflife mate() {
        return (Halflife) H.boss.other();
    }

    static void halflife() {
        H.gait = () -> H.boss.body;
        H.builds("glow_pit");
        H.generates("glow_pit");
        H.step("wakes, in one piece", 140, () -> H.bait(H.d(2, 6)), () -> !H.boss.asleep() && H.boss.move() == null && H.boss.other() == null);
        H.step("it leaves the floor for the wall by itself", 900, () -> { }, () -> {
            H.bait(H.d(0, 6));
            return H.boss.grip() == Halflife.WALL && H.boss.getY() > H.centre.getY() + 2;
        });
        H.step("and the wall for the ceiling", 900, () -> { }, () -> {
            H.bait(H.d(0, 6));
            return H.boss.grip() == Halflife.CEILING;
        });
        H.step("up there it hangs by its feet", 20, () -> { }, () -> {
            H.bait(H.d(0, 6));
            Vec3 chest = H.boss.cling.place(H.boss.body.now.chest), feet = H.boss.cling.place(H.boss.body.now.foot[0]);
            return SelfTest.waited > 16 && (H.boss.grip() != Halflife.CEILING || chest.y < feet.y && Math.abs(feet.y - H.centre.getY() - GlowPit.ROOF) < 0.8);
        });
        H.step("lets go right over you", 200, () -> {
            H.boss.endMove();
            H.bait(H.d(0, 6));
            if (H.boss.grip() == Halflife.CEILING) H.make("drop");
        }, () -> {
            if (H.boss.grip() == Halflife.CEILING && H.boss.move() == null) H.make("drop");
            return Fight.hurt(H.prey) && H.boss.grip() == Halflife.FLOOR;
        });
        H.step("and lands on its feet where it fell", 5, () -> { }, () -> Math.abs(H.boss.getY() - H.centre.getY()) < 1 && !H.boss.noPhysics && H.boss.distanceTo(H.prey) < 5);
        H.step("everything of its own is radioactive", 0, () -> { }, () -> H.prey.hasEffect(IGoByJake.forlornfossil.entity.Pack.effect("alexscaves:irradiated", net.minecraft.world.effect.MobEffects.WITHER)));
        H.step("the tongue comes straight at you", 80, () -> {
            H.place(0, 0, 0);
            H.bait(H.d(0, 6));
            H.make("tongue");
        }, () -> H.during("tongue", 1) && Fight.hurt(H.prey));
        H.step("acid stays where it lands", 100, () -> {
            H.place(0, 0, 0);
            H.bait(H.d(0, 9));
            H.make("spit");
        }, () -> H.around(Field.class).stream().anyMatch(f -> f.kind() == Field.POOL) && Fight.hurt(H.prey));
        H.step("from four fifths on it sheds small ones", 200, () -> H.boss.setPhase(1), () -> !H.around(Critter.class).isEmpty());
        H.step("at half there are two of it", 120, () -> {
            H.around(Critter.class).forEach(net.minecraft.world.entity.Entity::discard);
            H.boss.setPhase(2);
        }, () -> H.boss.half() && mate() != null && mate().half() && !mate().leads() && H.bodies().size() == 1);
        H.step("and a blow to either is a blow to both", 60, () -> { }, () -> {
            if (H.boss.doing("split") || mate().doing("split")) return false;
            H.was = H.boss.getHealth();
            mate().invulnerableTime = 0;
            mate().hurt(SelfTest.level.damageSources().mobAttack(H.prey), 10);
            return H.was - H.boss.getHealth() > 4;
        });
        H.step("one high, one low", 900, () -> { }, () -> {
            H.bait(H.d(0, 4));
            return (H.boss.grip() == Halflife.FLOOR) != (mate().grip() == Halflife.FLOOR);
        });
        H.everyMove(Set.of("wake", "death", "split", "drop", "rain", "cross"), H.d(3, 7), 4200);
        H.dies(60, 3, 26, 900, Fight.trophy("half_life"), () -> H.around(Halflife.class).isEmpty());
        H.chooses(2400, 7, 8, 80);
        H.settles(() -> !H.boss.half() && H.around(Halflife.class).size() == 1);
        H.footing(12, 24);
    }
}
