package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.mercury.LodeYard;
import IGoByJake.forlornfossil.mercury.Ram;
import IGoByJake.forlornfossil.world.Arenas;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

/** Build-only: the bosses of Mercury. */
public final class MercuryTest {
    public static final Fight<Ram> R = new Fight<>("rams", Ram.class, Arenas.LODEYARD, 5208);

    private MercuryTest() {
    }

    // ------------------------------------------------------------------ the rams

    private static Ram twin() {
        return (Ram) R.boss.other();
    }

    static void rams() {
        R.gait = () -> R.boss.body;
        R.builds("lode_yard");
        R.generates("lode_yard");
        R.step("two of them, asleep", 20, () -> { }, () -> twin() != null && twin().asleep() && R.bodies().size() == 1 && R.around(Ram.class).size() == 2);
        R.step("both wake", 140, () -> R.bait(R.d(2, 4)), () -> !R.boss.asleep() && !twin().asleep() && R.boss.move() == null);
        R.step("a butt lands, where the cross was", 80, () -> {
            R.place(8, 0, 0);
            twin().endMove();
            R.bait(R.d(8, 4.4));
            R.make("butt");
        }, () -> Fight.hurt(R.prey));
        R.step("a blow to either is a blow to both", 0, () -> twin().endMove(), () -> {
            R.was = R.boss.getHealth();
            twin().invulnerableTime = 0;
            twin().hurt(SelfTest.level.damageSources().mobAttack(R.prey), 10);
            return R.was - R.boss.getHealth() > 4;
        });
        R.step("they run together over nothing", 260, () -> {
            R.boss.endMove();
            twin().endMove();
            Vec3 a = R.d(-9, 9), b = R.d(9, 9);
            R.boss.moveTo(a.x, a.y, a.z);
            twin().moveTo(b.x, b.y, b.z);
            R.bait(R.d(0, 9));
            R.make("pincer");
        }, () -> {
            if (R.during("pincer", 1)) R.prey.setPos(R.d(0, 1, -14));
            else R.prey.setPos(R.d(0, 9));
            return R.boss.doing("clash") && twin().doing("clash");
        });
        R.step("and lie there", 20, () -> { }, () -> R.boss.open() && twin().open());
        R.step("a red spire, blue plates, and rock between", 0, () -> { }, () -> {
            int wall = 0;
            for (int i = 0; i < 6; i++) if (LodeYard.pole(new Vec3(LodeYard.WALL, 0, 0).yRot((float) (i * Math.PI / 3))) == -1 && LodeYard.pole(new Vec3(LodeYard.WALL, 0, 0).yRot((float) ((i + 0.5) * Math.PI / 3))) == 0) wall++;
            return LodeYard.pole(Vec3.ZERO) == 1 && LodeYard.pole(new Vec3(8, 0, 0)) == 0 && wall == 6;
        });
        R.step("the red one goes round until you are in its line", 260, () -> {
            R.boss.endMove();
            twin().endMove();
            R.place(-16, 0, 0);
            R.bait(R.d(7, 6));
            R.make("circuit");
        }, () -> {
            twin().endMove();
            return R.boss.doing("dash");
        });
        R.step("and goes straight through you", 60, () -> {
            R.boss.endMove();
            R.place(-17, 5, -90);
            R.bait(R.d(0, 5));
            R.make("dash");
        }, () -> Fight.hurt(R.prey) && R.during("dash", 1));
        R.step("if you are gone it sticks to the plate", 120, () -> {
            R.boss.endMove();
            R.place(-17, 5, -90);
            R.bait(R.d(0, 5));
            R.make("dash");
        }, () -> {
            twin().endMove();
            if (R.during("dash", 1)) R.prey.setPos(R.d(0, 0, -12));
            return R.boss.doing("stunned") && R.boss.position().subtract(R.d(0, 0)).x > 16;
        });
        R.step("the blue one sticks to the spire", 200, () -> {
            R.boss.endMove();
            R.place(-17, -5, 0);
            twin().endMove();
            twin().setPos(R.d(10, 0));
            R.bait(R.d(-8, 0));
            Fight.start(twin(), "charge");
        }, () -> {
            R.boss.endMove();
            return twin().doing("stunned") && twin().position().subtract(R.d(0, 0)).horizontalDistance() < 7;
        });
        R.step("but the wall throws it back", 240, () -> {
            twin().endMove();
            twin().setPos(R.d(9, 0));
            R.bait(R.d(18, 0));
            Fight.start(twin(), "charge");
            R.was = 0;
        }, () -> {
            R.boss.endMove();
            double far = twin().position().subtract(R.d(0, 0)).horizontalDistance();
            if (far > 18) R.was = 1;
            return R.was == 1 && far < 15 && !twin().doing("stunned");
        });
        R.step("nobody sits on top of the spire", 80, () -> R.bait(LodeYard.top(R.d(0, 0))), () -> {
            R.boss.endMove();
            twin().endMove();
            return Fight.hurt(R.prey);
        });
        R.step("Azur takes a spire for a perch", 200, () -> {
            R.boss.endMove();
            twin().endMove();
            twin().setPos(R.d(7, 0));
            R.bait(R.d(0, 9));
            Fight.start(twin(), "perch");
        }, () -> twin().getY() > R.centre.getY() + LodeYard.TALL - 0.6);
        R.step("the poles change places", 80, () -> {
            R.boss.endMove();
            twin().endMove();
            R.make("turn");
        }, () -> !R.boss.red() && twin().red());
        R.step("horns locked, round they go", 200, () -> {
            R.boss.endMove();
            twin().endMove();
            R.place(4, 9, 0);
            twin().setPos(R.d(-4, 9));
            R.bait(R.d(0, 12));
            R.make("whirl");
        }, () -> R.during("whirl", 1) && twin().doing("whirl") && Fight.hurt(R.prey) && R.boss.distanceTo(twin()) < 7);
        R.everyMove(Set.of("wake", "death", "whirl"), R.d(3, 7), 4600);
        R.dies(60, 3, 30, 1200, Fight.trophy("twin_poles"), () -> R.around(Ram.class).isEmpty());
        R.chooses(2400, 6, 8, 80);
        R.settles(() -> R.boss.red() && twin() != null && twin().asleep(), 10);
        R.footing(8, 26);
    }

}
