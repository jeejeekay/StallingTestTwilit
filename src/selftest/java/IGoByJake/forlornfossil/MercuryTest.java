package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.entity.Prop;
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
        R.step("both wake", 140, () -> R.bait(R.d(2, 7)), () -> !R.boss.asleep() && !twin().asleep() && R.boss.move() == null);
        R.step("a butt lands, where the cross was", 80, () -> {
            R.place(0, 0, 0);
            twin().endMove();
            R.bait(R.d(0, 3));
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
            Vec3 a = R.d(-9, 0), b = R.d(9, 0);
            R.boss.moveTo(a.x, a.y, a.z);
            twin().moveTo(b.x, b.y, b.z);
            R.bait(R.d(0, 0));
            R.make("pincer");
        }, () -> {
            if (R.during("pincer", 1)) R.prey.setPos(R.d(0, 1, 14));
            else R.prey.setPos(R.d(0, 0));
            return R.boss.doing("clash") && twin().doing("clash");
        });
        R.step("and lie there", 20, () -> { }, () -> R.boss.open() && twin().open());
        R.step("its own colour throws it back, the other holds it", 0, () -> { }, () -> {
            int red = 0, blue = 0, wall = 0;
            for (int i = 0; i < LodeYard.SPIRES; i++) {
                int p = LodeYard.pole(LodeYard.top(Vec3.ZERO, i).multiply(1, 0, 1));
                if (p > 0) red++;
                if (p < 0) blue++;
                Vec3 out = new Vec3(LodeYard.WALL, 0, 0).yRot((float) (i * Math.PI / 3));
                if (LodeYard.pole(out) != 0) wall++;
            }
            SelfTest.check("rams: poles", true, red + " red, " + blue + " blue, " + wall + " in the wall");
            return red == 3 && blue == 3 && wall == 6;
        });
        R.step("a charge into the other colour ends there", 300, () -> {
            R.boss.endMove();
            twin().endMove();
            twin().setPos(R.d(-15, 0));
            R.count = -1;
            for (int i = 0; i < LodeYard.SPIRES; i++) if (LodeYard.pole(LodeYard.top(Vec3.ZERO, i).multiply(1, 0, 1)) == (R.boss.red() ? -1 : 1)) R.count = i;
            Vec3 at = LodeYard.top(R.d(0, 0), R.count).multiply(1, 0, 1).add(0, R.centre.getY(), 0), out = at.subtract(R.d(0, 0)).normalize();
            R.place(0, 0, (float) Gait.yawOf(out));
            R.bait(at.add(out.scale(3)));
            R.make("charge");
        }, () -> {
            twin().endMove();
            return R.boss.doing("stunned") && R.boss.position().subtract(LodeYard.top(R.d(0, 0), R.count)).horizontalDistance() < 5;
        });
        R.step("into its own, it comes straight back", 300, () -> {
            R.boss.endMove();
            for (int i = 0; i < LodeYard.SPIRES; i++) if (LodeYard.pole(LodeYard.top(Vec3.ZERO, i).multiply(1, 0, 1)) == (R.boss.red() ? 1 : -1)) R.count = i;
            Vec3 at = LodeYard.top(R.d(0, 0), R.count).multiply(1, 0, 1).add(0, R.centre.getY(), 0), out = at.subtract(R.d(0, 0)).normalize();
            R.place(0, 0, (float) Gait.yawOf(out));
            R.bait(at.add(out.scale(3)));
            R.make("charge");
            R.was = 0;
        }, () -> {
            twin().endMove();
            Vec3 at = LodeYard.top(R.d(0, 0), R.count);
            double far = R.boss.position().subtract(at).horizontalDistance();
            if (far < 4) R.was = 1;
            return R.was == 1 && far > 6 && !R.boss.doing("stunned");
        });
        R.step("Azur takes a spire for a perch", 200, () -> {
            R.boss.endMove();
            twin().endMove();
            R.bait(R.d(0, 5));
            Fight.start(twin(), "perch");
        }, () -> twin().getY() > R.centre.getY() + LodeYard.TALL - 0.6);
        R.step("the poles change places", 80, () -> {
            R.boss.endMove();
            twin().endMove();
            R.make("turn");
        }, () -> !R.boss.red() && twin().red());
        R.step("horns locked, round they go", 160, () -> {
            R.boss.endMove();
            twin().endMove();
            R.bait(R.d(0, 6));
            R.make("whirl");
        }, () -> R.during("whirl", 1) && twin().doing("whirl") && Fight.hurt(R.prey) && R.boss.distanceTo(twin()) < 6);
        R.everyMove(Set.of("wake", "death", "whirl"), R.d(3, 7), 4600);
        R.dies(60, 3, 30, 1200, Fight.trophy("twin_poles"), () -> R.around(Ram.class).isEmpty());
        R.chooses(2400, 6, 8, 80);
        R.settles(() -> R.boss.red() && twin() != null && twin().asleep());
        R.footing(8, 18);
    }

    // ------------------------------------------------------------------ the snail

    private static Vec3 last;
}
