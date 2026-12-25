package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.entity.Critter;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.entity.Shot;
import IGoByJake.forlornfossil.entity.Ray;
import IGoByJake.forlornfossil.venus.GlowPit;
import IGoByJake.forlornfossil.venus.Radamander;
import net.minecraft.world.phys.Vec3;
import IGoByJake.forlornfossil.world.Arenas;

import java.util.Set;

/** Build-only: the bosses of Venus. */
public final class VenusTest {
    public static final Fight<Radamander> H = new Fight<>("radamander", Radamander.class, Arenas.PIT, 4408);

    private VenusTest() {
    }

    private static Critter young;

    private static Radamander mate() {
        return (Radamander) H.boss.other();
    }

    static void radamander() {
        H.gait = () -> H.boss.body;
        H.builds("glow_pit");
        H.generates("glow_pit");
        H.step("wakes, in one piece", 140, () -> H.bait(H.d(2, 6)), () -> !H.boss.asleep() && H.boss.move() == null && H.boss.other() == null);
        H.step("it leaves the floor for the wall by itself", 900, () -> { }, () -> {
            H.bait(H.d(0, 6));
            return H.boss.grip() == Radamander.WALL && H.boss.getY() > H.centre.getY() + 2;
        });
        H.step("and the wall for the ceiling", 1600, () -> { }, () -> {
            H.bait(H.d(0, 6));
            return H.boss.grip() == Radamander.CEILING;
        });
        H.step("up there it hangs by its feet", 20, () -> { }, () -> {
            H.bait(H.d(0, 6));
            Vec3 chest = H.boss.cling.place(H.boss.body.now.chest), feet = H.boss.cling.place(H.boss.body.now.foot[0]);
            return SelfTest.waited > 16 && (H.boss.grip() != Radamander.CEILING || chest.y < feet.y && Math.abs(feet.y - H.centre.getY() - GlowPit.ROOF) < 0.8);
        });
        H.step("lets go right over you", 260, () -> {
            H.boss.endMove();
            H.bait(H.d(0, 6));
            if (H.boss.grip() == Radamander.CEILING) H.make("drop");
        }, () -> {
            if (H.boss.grip() == Radamander.CEILING && H.boss.move() == null) H.make("drop");
            return Fight.hurt(H.prey) && H.boss.grip() == Radamander.FLOOR;
        });
        H.step("and lands on its feet where it fell", 5, () -> { }, () -> Math.abs(H.boss.getY() - H.centre.getY()) < 1 && !H.boss.noPhysics && H.boss.distanceTo(H.prey) < 5);
        H.step("everything of its own is radioactive", 0, () -> { }, () -> H.prey.hasEffect(IGoByJake.forlornfossil.entity.Pack.effect("alexscaves:irradiated", net.minecraft.world.effect.MobEffects.WITHER)));
        H.step("the tongue comes straight at you", 80, () -> {
            H.place(0, 0, 0);
            H.bait(H.d(0, 6));
            H.make("tongue");
        }, () -> H.during("tongue", 1) && Fight.hurt(H.prey));
        H.step("its tail goes right round, and there is no standing beside it", 60, () -> {
            H.boss.endMove();
            H.place(0, 0, 0);
            H.bait(H.d(3.4, 1));
            H.make("tail");
        }, () -> H.during("tail", 1) && Fight.hurt(H.prey));
        H.step("acid stays where it lands", 100, () -> {
            H.place(0, 0, 0);
            H.bait(H.d(0, 9));
            H.make("spit");
        }, () -> H.around(Field.class).stream().anyMatch(f -> f.kind() == Field.POOL) && Fight.hurt(H.prey));
        H.step("it slips right across, over you, and where it has been is acid", 120, () -> {
            H.boss.endMove();
            H.place(0, -12, 0);
            H.bait(H.d(0, 0));
            H.count = 0;
            H.make("slip");
        }, () -> {
            if (Fight.hurt(H.prey)) H.count++;
            if (H.count == 0) H.bait(H.d(0, 0));
            return H.count > 0 && H.boss.side() == 2 && H.during("slip", 1) && H.boss.getZ() > H.d(0, 9).z && H.around(Field.class).stream().filter(f -> f.kind() == Field.POOL).count() >= 7;
        });
        H.step("the next one comes back from there", 80, () -> H.bait(H.d(0, -8)), () -> H.during("slip", 1) && H.boss.side() == 1 && H.boss.getZ() < H.d(0, 4).z);
        H.step("it slips into a drum: that goes up, and it lies on its back", 90, () -> {
            H.boss.endMove();
            H.around(Field.class).forEach(net.minecraft.world.entity.Entity::discard);
            H.place(0, 0, -54);
            H.bait(H.d(12, 9));
            H.make("slip");
        }, () -> H.boss.doing("stunned") && SelfTest.level.getBlockState(H.centre.offset(8, 0, 6)).isAir());
        H.step("a drum somebody has put back goes up like any other", 90, () -> {
            H.boss.endMove();
            H.around(Field.class).forEach(net.minecraft.world.entity.Entity::discard);
            SelfTest.level.setBlockAndUpdate(H.centre.offset(8, 0, 6), IGoByJake.forlornfossil.venus.GlowPit.drum());
            H.place(0, 0, -54);
            H.bait(H.d(12, 9));
            H.make("slip");
        }, () -> H.boss.doing("stunned") && SelfTest.level.getBlockState(H.centre.offset(8, 0, 6)).isAir());
        H.step("from two thirds on there are two of it", 160, () -> H.boss.setPhase(1), () -> H.boss.half() && mate() != null && mate().half() && !mate().leads() && H.bodies().size() == 1);
        H.step("and a blow to either is a blow to both", 60, () -> { }, () -> {
            if (H.boss.doing("split") || mate().doing("split")) return false;
            H.was = H.boss.getHealth();
            mate().invulnerableTime = 0;
            mate().hurt(SelfTest.level.damageSources().mobAttack(H.prey), 10);
            return H.was - H.boss.getHealth() > 4;
        });
        H.step("one high, one low", 900, () -> { }, () -> {
            H.bait(H.d(0, 4));
            return (H.boss.grip() == Radamander.FLOOR) != (mate().grip() == Radamander.FLOOR);
        });
        H.step("in the last third it sheds young ones", 500, () -> H.boss.setPhase(2), () -> {
            H.bait(H.d(0, 6));
            return !H.around(Critter.class).isEmpty();
        });
        H.step("and they bite", 420, () -> {
            H.boss.endMove();
            H.prey.setHealth(H.prey.getMaxHealth());
        }, () -> {
            H.bodies().forEach(b -> ((Radamander) b).endMove());
            if (mate() != null) mate().endMove();
            if (Fight.hurt(H.prey)) return true;
            H.bait(H.d(0, 6));
            return false;
        });
        H.step("struck, however lightly, one bounces away and goes off", 60, () -> {
            H.around(Critter.class).stream().skip(1).forEach(net.minecraft.world.entity.Entity::discard);
            young = H.around(Critter.class).get(0);
            young.hurt(SelfTest.level.damageSources().mobAttack(H.prey), 1);
            H.count = young.isAlive() ? 1 : 0;
        }, () -> H.count == 1 && young.isRemoved() && H.around(Field.class).stream().anyMatch(f -> f.kind() == Field.POOL));
        H.everyMove(Set.of("wake", "death", "split", "drop", "spray", "cross", "mount"), H.d(3, 7), 4200);
        H.brokenOff(Set.of("wake", "death", "split", "drop", "spray", "cross", "mount"), H.d(3, 7), 8400);
        H.dies(60, 3, 26, 900, Fight.trophy("radamander_gland"), () -> H.around(Radamander.class).isEmpty());
        H.chooses(3400, 7, 8, 200);
        H.settles(() -> !H.boss.half() && H.around(Radamander.class).size() == 1);
        H.footing(12, 31);
        H.step("a loose one: half the size, alone, on the floor", 200, () -> {
            H.bodies().forEach(net.minecraft.world.entity.Entity::discard);
            H.boss = ForlornFossil.YOUNG_RADAMANDER.get().create(SelfTest.level);
            Vec3 at = H.d(0, 0);
            H.boss.moveTo(at.x, at.y, at.z);
            SelfTest.level.addFreshEntity(H.boss);
            H.bait(H.d(0, 6));
        }, () -> {
            H.bait(H.d(0, 6));
            return SelfTest.waited > 60 && !H.boss.asleep() && H.boss.half() && H.boss.other() == null && H.boss.grip() == Radamander.FLOOR && H.boss.move() != null && !H.boss.doing("wake");
        });
        H.step("and dies like any other animal", 200, () -> { }, () -> {
            if (!H.boss.isRemoved() && !H.boss.dying()) H.blow(20);
            return H.boss.isRemoved();
        });
    }
}
