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
        R.step("one spire, and a wall all round", 0, () -> { }, () -> LodeYard.pole(Vec3.ZERO) == 1 && LodeYard.pole(new Vec3(8, 0, 0)) == 0 && LodeYard.pole(new Vec3(0, 0, LodeYard.WALL)) == -1);
        R.step("off the wall it is the other way round at once, and on its way back", 200, () -> {
            R.boss.endMove();
            twin().endMove();
            twin().setPos(R.d(0, -13));
            R.place(-15, 6, -90);
            R.bait(R.d(0, 6));
            R.make("dash");
            R.was = 0;
            R.count = 0;
        }, () -> {
            twin().endMove();
            R.prey.setHealth(R.prey.getMaxHealth());
            float now = R.boss.getYRot(), by = Math.abs(net.minecraft.util.Mth.wrapDegrees(now - R.was));
            if (R.during("dash", 1) && by > 120) R.count++;
            R.was = now;
            return R.count >= 1 && !R.boss.open();
        });
        R.step("and straight through you", 60, () -> {
            R.boss.endMove();
            R.place(-15, 6, -90);
            R.bait(R.d(0, 6));
            R.make("dash");
        }, () -> Fight.hurt(R.prey) && R.during("dash", 1));
        R.step("both at it at once, they run into each other", 200, () -> {
            R.boss.endMove();
            twin().endMove();
            R.place(-12, 7, -90);
            twin().setPos(R.d(12, 7));
            R.bait(R.d(0, 7));
            R.make("dash");
            Fight.start(twin(), "dash");
        }, () -> {
            R.prey.setPos(R.d(0, 7).add(0, 6, 0));
            return R.boss.doing("clash") && twin().doing("clash");
        });
        for (String how : new String[]{"roll", "hammer", "storm", "volley", "pull"}) R.step("it is only iron, and can be put together otherwise: " + how, 220, () -> {
            R.boss.endMove();
            twin().endMove();
            twin().setPos(R.d(0, -13));
            R.place(-8, 8, -90);
            R.bait(how.equals("pull") ? R.d(-4, 8) : R.d(2, 8));
            R.make(how);
        }, () -> {
            twin().endMove();
            return Fight.hurt(R.prey);
        });
        R.step("nobody stands at it", 40, () -> {
            R.boss.endMove();
            twin().endMove();
            R.place(8, 0, 0);
            R.bait(R.d(8, 3));
            R.make("repel");
        }, () -> R.during("repel", 1) && R.prey.getDeltaMovement().horizontalDistance() > 0.45 && !Fight.hurt(R.prey));
        R.step("a line of sparks between them", 620, () -> {
            R.boss.endMove();
            twin().endMove();
            R.place(-12, 3, 0);
            twin().setPos(R.d(12, -3));
            R.bait(R.d(0, 8));
            R.make("arc");
            R.count = 0;
        }, () -> {
            for (IGoByJake.forlornfossil.entity.Ray r : R.around(IGoByJake.forlornfossil.entity.Ray.class)) if (r.hot()) R.count++;
            if (R.boss.move() != null && !R.boss.doing("arc") && R.count > 0) {           // it can go over a head all the way round: once more, then
                SelfTest.check("rams: over, and nobody was touched", true, R.count + " ticks of light");
                R.count = 0;
                R.boss.endMove();
                twin().endMove();
                R.make("arc");
            }
            return R.during("arc", 1) && twin().doing("arc") && Fight.hurt(R.prey);
        });
        R.step("they run on the wall, and the line leans", 280, () -> {
            R.boss.endMove();
            twin().endMove();
            R.place(-12, 3, 0);
            twin().setPos(R.d(12, -3));
            R.bait(R.d(0, 5));
            R.make("arc");
            R.count = 0;
        }, () -> {
            R.prey.invulnerableTime = 20;
            R.prey.setHealth(R.prey.getMaxHealth());
            double far = R.boss.position().subtract(R.boss.middle()).horizontalDistance(), other = twin().position().subtract(R.boss.middle()).horizontalDistance();
            if (R.during("arc", 1) && far > LodeYard.WALL && other > LodeYard.WALL && Math.abs(R.boss.getY() - twin().getY()) > 3) R.count++;
            return R.count > 10 && !R.boss.doing("arc") && R.boss.position().subtract(R.boss.middle()).horizontalDistance() < LodeYard.WALL - 1.5;
        });
        R.step("shoot the light in the middle of the storm, and down he comes", 160, () -> {
            R.boss.endMove();
            twin().endMove();
            R.place(-8, 5, 0);
            twin().setPos(R.d(8, 0));
            R.bait(R.d(0, 10));
            Fight.start(twin(), "storm");
            R.was = R.boss.getHealth();
        }, () -> {
            R.boss.endMove();
            if (twin().doing("storm") && twin().stage().ordinal() == 1 && twin().stageTicks() == 60) {
                var o = twin().brews(0);
                var arrow = new net.minecraft.world.entity.projectile.Arrow(SelfTest.level, o.at().x + 4, o.at().y, o.at().z);
                arrow.setOwner(R.prey);
                arrow.setDeltaMovement(-1.5, 0, 0);
                SelfTest.level.addFreshEntity(arrow);
            }
            return twin().doing("dazed") && twin().open();
        });
        R.step("nobody sits on top of the spire", 80, () -> R.bait(LodeYard.top(R.d(0, 0))), () -> {
            R.boss.endMove();
            twin().endMove();
            return Fight.hurt(R.prey);
        });
        R.step("Ferrox takes the spire for a perch, and from there everyone goes to the wall", 200, () -> {
            R.boss.endMove();
            twin().endMove();
            R.place(7, 0, 0);
            R.bait(R.d(-5, -2));
            R.make("perch");
        }, () -> {
            twin().endMove();
            R.prey.setHealth(R.prey.getMaxHealth());
            return R.boss.getY() > R.centre.getY() + LodeYard.TALL - 0.6 && R.prey.getDeltaMovement().horizontalDistance() > 0.25;
        });
        R.step("and comes after them, into the blue, which holds it", 90, () -> { }, () -> {
            twin().endMove();
            R.prey.setPos(R.d(0, 11).add(0, 8, 0));
            return R.boss.doing("dazed") && LodeYard.pole(R.boss.position().add(R.boss.forward().scale(2)).subtract(R.boss.middle())) == -1;
        });
        R.step("horns locked, round they go", 200, () -> {
            R.boss.endMove();
            twin().endMove();
            R.place(4, 9, 0);
            twin().setPos(R.d(-4, 9));
            R.bait(R.d(0, 12));
            R.make("whirl");
        }, () -> R.during("whirl", 1) && twin().doing("whirl") && Fight.hurt(R.prey) && R.boss.distanceTo(twin()) < 7);
        R.step("tail to tail they are one, with a head at either end, and it runs you down", 200, () -> {
            R.boss.endMove();
            twin().endMove();
            R.place(4, 9, 0);
            twin().setPos(R.d(-4, 9));
            R.bait(R.d(0, 12));
            R.make("janus");
        }, () -> R.during("janus", 1) && twin().doing("janus") && Fight.hurt(R.prey) && R.boss.distanceTo(twin()) < 2.6 && R.boss.forward().dot(twin().forward()) < -0.95);
        R.step("from wall to wall, and never the same end first; the red one sticks, and the light shows", 260, () -> R.count = 0, () -> {
            R.prey.setHealth(R.prey.getMaxHealth());
            if (R.boss.brews(0) != null && R.boss.brews(0).size() > 1) R.count++;
            return R.count > 3 && R.boss.doing("janus") && LodeYard.pole(R.boss.position().add(R.boss.forward().scale(3)).subtract(R.boss.middle())) == -1;
        });
        R.step("shoot that, and there are two of them, flat on the floor", 40, () -> {
            var o = R.boss.brews(0);
            var arrow = new net.minecraft.world.entity.projectile.Arrow(SelfTest.level, o.at().x, o.at().y + 4, o.at().z);
            arrow.setOwner(R.prey);
            arrow.setDeltaMovement(0, -1.5, 0);
            SelfTest.level.addFreshEntity(arrow);
        }, () -> R.boss.doing("clash") && twin().doing("clash"));
        R.step("left to itself it runs its course, and they go their own ways", 700, () -> {
            R.boss.endMove();
            twin().endMove();
            R.place(4, 9, 0);
            twin().setPos(R.d(-4, 9));
            R.bait(R.d(0, 12));
            R.make("janus");
            R.count = 0;
        }, () -> {
            R.prey.setHealth(R.prey.getMaxHealth());
            if (R.during("janus", 1)) R.count++;
            return R.count > 100 && !R.boss.doing("janus") && !twin().doing("janus") && !R.boss.open();
        });
        R.everyMove(Set.of("wake", "death", "janus", "whirl", "arc", "pincer"), R.d(3, 7), 4600);
        R.brokenOff(Set.of("wake", "death", "janus", "whirl", "arc", "pincer"), R.d(3, 7), 9200);
        R.dies(60, 3, 30, 1200, Fight.trophy("twin_poles"), () -> R.around(Ram.class).isEmpty());
        R.chooses(2400, 6, 8, 80);
        R.settles(() -> R.boss.red() && twin() != null && twin().asleep(), 10);
        R.footing(8, 30);
    }

}
