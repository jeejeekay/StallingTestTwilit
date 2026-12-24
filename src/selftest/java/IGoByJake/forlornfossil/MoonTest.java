package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.entity.Ray;
import IGoByJake.forlornfossil.entity.Shot;
import IGoByJake.forlornfossil.moon.CrescentRay;
import IGoByJake.forlornfossil.moon.Moonshear;
import IGoByJake.forlornfossil.moon.QuietMare;
import IGoByJake.forlornfossil.moon.RayBody;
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
        if (o == null || o.isRemoved() || o.owner() != S.boss || S.during("orb", 0)) return false;
        if (o.middle().distanceTo(S.prey.getBoundingBox().getCenter()) > 3.4) return false;
        boolean struck = o.hurt(SelfTest.level.damageSources().mobAttack(S.prey), 4);
        if (struck) sent++;
        return struck;
    }

    /** Between its jaws. */
    private static void arrow() {
        Vec3 at = S.boss.body.now.tips();
        var arrow = new net.minecraft.world.entity.projectile.Arrow(SelfTest.level, at.x, at.y, at.z);
        arrow.setOwner(S.prey);
        S.boss.invulnerableTime = 0;
        S.boss.hurt(SelfTest.level.damageSources().arrow(arrow, S.prey), 6);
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
        S.step("an arrow between its open jaws while it makes it, and it goes off there", 80, () -> S.was = S.boss.getHealth(), () -> {
            S.bait(S.d(0, 10));
            if (S.boss.orb() == null || S.boss.stage().ordinal() > 0) S.make("orb");
            if (S.during("orb", 0) && S.boss.stageTicks() == 20) arrow();
            return S.boss.doing("daze") && S.boss.wary() && !S.boss.learned() && S.boss.getHealth() < S.was - 18;
        });
        S.step("from then on it keeps them shut over it", 60, () -> {
            S.boss.endMove();
            S.make("orb");
        }, () -> {
            S.bait(S.d(0, 10));
            if (S.during("orb", 0) && S.boss.stageTicks() == 20) arrow();
            return S.during("orb", 0) && S.boss.stageTicks() == 44 && S.boss.orb() != null && S.boss.body.now.jaw < 0.12;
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
        S.step("the next time it has learned: it parries it once", 420, () -> {
            S.place(0, 0, 0);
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
            S.place(0, 0, 0);
            S.bait(S.round(40, 3.4));
            S.make("fling");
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
        S.step("two blades that meet where you stand", 80, () -> {
            S.place(0, 0, 0);
            S.bait(S.d(0, 11));
            S.make("blades");
        }, () -> Fight.hurt(S.prey));
        S.step("and there is room between them", 90, () -> {
            S.around(Shot.class).forEach(net.minecraft.world.entity.Entity::discard);
            S.place(0, 0, 0);
            S.bait(S.d(0, 11));
            S.make("blades");
            spared = 0;
        }, () -> {
            if (S.during("blades", 1)) S.prey.moveTo(S.d(0, 7));
            if (Fight.hurt(S.prey)) SelfTest.check("moonshear: cut between the blades", false, "");
            if (S.around(Shot.class).stream().anyMatch(x -> x.position().distanceTo(S.d(0, 11.5)) < 2)) spared++;
            return spared > 2 && S.around(Shot.class).stream().allMatch(x -> x.position().distanceTo(S.d(0, 11.5)) > 6);
        });
        S.step("the Moon comes down on you", 90, () -> {
            S.place(0, 0, 0);
            S.bait(S.d(0, 12));
            S.make("moonfall");
        }, () -> Fight.hurt(S.prey));
        S.step("three crystals, and light from one to the next", 90, () -> {
            S.around(Shot.class).forEach(net.minecraft.world.entity.Entity::discard);
            S.place(0, 0, 0);
            S.bait(S.d(0, 9));
            S.make("prism");
        }, () -> S.boss.props(Prop.Kind.PRISM).size() == 3 && S.around(Ray.class).size() == 4 && S.around(Ray.class).stream().allMatch(Ray::hot));
        S.step("they close on whoever stays between them", 70, () -> { }, () -> Fight.hurt(S.prey));
        S.step("one of them broken, and it is over", 120, () -> {
            S.boss.endMove();
            S.make("prism");
            S.was = S.boss.getHealth();
        }, () -> {
            if (S.during("prism", 1) && S.boss.stageTicks() == 70) S.boss.props(Prop.Kind.PRISM).get(0).hurt(SelfTest.level.damageSources().mobAttack(S.prey), 8);
            return S.boss.getHealth() < S.was - 8 && !S.during("prism", 1) && S.around(Ray.class).isEmpty();
        });
        for (String how : new String[]{"snip", "gate", "erupt", "leap", "blades", "moonfall"}) S.step("up on the slope one is no safer: " + how, 120, () -> {
            S.around(Shot.class).forEach(net.minecraft.world.entity.Entity::discard);
            boolean near = how.equals("snip");
            S.place(0, near ? 7 : 2, 0);
            S.bait(S.boss.floor(S.d(0, 19)));
            S.make(how);
        }, () -> Fight.hurt(S.prey) && S.prey.getY() > S.centre.getY() + 0.9);
        S.everyMove(Set.of("wake", "death"), S.d(3, 9), 1600);
        S.dies(60, 7, 40, 900, Fight.trophy("moon_pearl"), () -> S.around(Shot.class).isEmpty());
        S.chooses(3400, 7, 8, 200);
        S.settles(() -> S.boss.meals().size() == 1);
    }

    // ------------------------------------------------------------------ the Crescent Ray

    public static final Fight<CrescentRay> R = new Fight<>("crescent ray", CrescentRay.class, Arenas.MARE, 808 + 3600 * 2);

    /** In the middle of the room, at its usual height, under this moon, with somebody there; and then this. */
    private static void sky(int moon, Vec3 prey, String move) {
        R.boss.endMove();
        R.place(0, -6, 0);
        R.boss.setPos(R.d(0, 4, -6));
        R.boss.moon(moon);
        R.around(Shot.class).forEach(net.minecraft.world.entity.Entity::discard);
        R.bait(prey);
        R.make(move);
    }

    private static net.minecraft.world.entity.animal.Cat cat;
    private static int spared;

    static void ray() {
        R.builds("quiet_mare");
        R.step("a very round rock", 30, () -> R.bait(R.d(0, 14)), () -> SelfTest.waited > 20 && R.boss.asleep() && R.boss.ball() && R.boss.centre().y < R.centre.getY() + 2.2);
        R.step("which opens, and goes up", 130, () -> R.bait(R.d(0, 6)), () -> R.boss.move() == null && !R.boss.asleep() && !R.boss.ball() && R.boss.getY() > R.centre.getY() + 2.5);
        R.step("it stays where one can shoot it", 120, () -> { }, () -> {
            R.boss.endMove();
            R.bait(R.d(0, 4));
            if (R.boss.getY() > R.centre.getY() + 8) SelfTest.check("crescent ray: out of reach", false, "" + R.boss.getY());
            return SelfTest.waited > 100;
        });
        R.step("it dives through you", 60, () -> sky(RayBody.CRESCENT, R.d(0, 5), "swoop"), () -> R.boss.doing("swoop") && Fight.hurt(R.prey));
        R.step("light comes off its wings: a flat one goes under whoever jumps", 80, () -> {
            sky(RayBody.CRESCENT, R.d(0, 7), "slices");
            spared = 0;
        }, () -> {
            boolean flat = SelfTest.waited < 26;
            R.prey.moveTo(R.d(0, flat ? 1.5 : 0, 7));
            if (flat && Fight.hurt(R.prey)) SelfTest.check("crescent ray: cut in the air by a flat one", false, "");
            if (!flat && spared == 0) spared = 1;
            return spared == 1 && Fight.hurt(R.prey);
        });
        R.step("two of them come round again from behind", 90, () -> sky(RayBody.CRESCENT, R.d(0, 5), "loop"), () -> R.boss.stage().ordinal() != 0 && Fight.hurt(R.prey) && R.around(Shot.class).size() == 2);
        R.step("half: the lit side is hit", 60, () -> sky(RayBody.HALF, R.d(3, 8), "halves"), () -> R.during("halves", 1) && Fight.hurt(R.prey));
        R.step("and the dark side is not", 60, () -> {
            sky(RayBody.HALF, R.d(0, 8), "halves");
            spared = 0;
        }, () -> {
            if (R.during("halves", 1)) R.prey.moveTo(R.d(0, -6));
            if (Fight.hurt(R.prey)) SelfTest.check("crescent ray: hit on the dark side", false, "");
            return R.during("halves", 1) && R.boss.stageTicks() == 22;
        });
        R.step("a cut right across the room", 70, () -> sky(RayBody.HALF, R.d(3, 5), "scythe"), () -> R.during("scythe", 1) && Fight.hurt(R.prey));
        R.step("full: a moon comes down on you", 80, () -> sky(RayBody.FULL, R.d(0, 5), "boulder"), () -> R.during("boulder", 1) && R.boss.ball() && Fight.hurt(R.prey));
        R.step("stone all round", 0, () -> { }, () -> {
            R.was = R.boss.getHealth();
            R.blow(10);
            return R.was - R.boss.getHealth() < 4;
        });
        R.step("and it rolls after you", 90, () -> R.bait(R.d(0, -8)), () -> R.boss.ball() && Fight.hurt(R.prey));
        R.step("a stone between it and you, and it breaks open", 260, () -> {
            sky(RayBody.FULL, R.d(0, 0), "boulder");
            for (int x = -9; x <= 9; x++) for (int y = 0; y < 4; y++) SelfTest.level.setBlockAndUpdate(R.centre.offset(x, y, 8), Arenas.MARE.at(0, -1, 0));
        }, () -> {
            R.prey.setHealth(R.prey.getMaxHealth());
            R.prey.moveTo(R.d(0, R.boss.doing("boulder") && R.boss.stage().ordinal() == 1 && R.boss.stageTicks() > 8 ? 12 : 0));
            return R.boss.doing("daze") && !QuietMare.breaks(SelfTest.level.getBlockState(R.centre.offset(0, 1, 8)));
        });
        R.step("there it lies, where one can get at it", 60, () -> { }, () -> R.during("daze", 1) && !R.boss.ball() && R.boss.centre().y < R.centre.getY() + 1.4);
        R.step("and steel hurts it more", 0, () -> { }, () -> {
            R.was = R.boss.getHealth();
            R.blow(10);
            return R.was - R.boss.getHealth() > 12;
        });
        R.step("eclipse: in its shadow nothing happens", 120, () -> sky(RayBody.ECLIPSE, R.d(0, 0), "eclipse"), () -> {
            R.prey.moveTo(new Vec3(R.boss.getX(), R.centre.getY(), R.boss.getZ()));
            if (Fight.hurt(R.prey)) SelfTest.check("crescent ray: burnt in the shadow", false, "");
            return R.during("eclipse", 1) && R.boss.stageTicks() > 60;
        });
        R.step("and out of it one burns", 40, () -> R.bait(R.boss.position().subtract(R.d(0, 0)).length() > 5 ? R.d(0, 0) : R.d(0, 12)), () -> R.during("eclipse", 1) && Fight.hurt(R.prey));
        R.step("new: it comes from behind", 90, () -> {
            sky(RayBody.NEW, R.d(0, 0), "hunt");
            R.prey.setYRot(0);
            R.prey.setYHeadRot(0);
            R.count = 0;
        }, () -> {
            if (R.during("hunt", 0) && R.boss.stageTicks() == 32 && R.boss.getZ() < R.prey.getZ() - 5) R.count = 1;
            return R.count == 1 && R.during("hunt", 1) && Fight.hurt(R.prey);
        });
        R.step("not where there is a cat", 90, () -> {
            sky(RayBody.NEW, R.d(0, 0), "hunt");
            cat = net.minecraft.world.entity.EntityType.CAT.create(SelfTest.level);
            cat.setNoAi(true);
            cat.moveTo(R.d(2, 1));
            SelfTest.level.addFreshEntity(cat);
            R.count = 0;
        }, () -> {
            if (R.during("hunt", 1)) R.count = 1;
            if (R.boss.doing("hunt") || SelfTest.waited < 20) return false;
            cat.discard();
            return R.count == 0 && SelfTest.waited < 40;
        });
        R.step("its young come out of the dark", 60, () -> sky(RayBody.NEW, R.d(0, 6), "brood"), () -> R.boss.young().size() >= 2);
        R.step("off with whoever crowds it", 40, () -> {
            R.boss.young().forEach(net.minecraft.world.entity.Entity::discard);
            sky(RayBody.CRESCENT, R.d(0, -3), "buffet");
        }, () -> R.prey.getDeltaMovement().horizontalDistance() > 0.3 && !Fight.hurt(R.prey));
        R.step("the moon goes round", 1500, () -> {
            R.boss.endMove();
            R.boss.setPhase(1);
            R.count = 0;
        }, () -> {
            R.bait(R.d(0, 6));
            R.boss.setHealth(R.boss.getMaxHealth() * 0.6F);
            R.count |= 1 << R.boss.moon();
            return R.count == 31;
        });
        R.everyMove(Set.of("wake", "death"), R.d(3, 7), 2600);
        R.dies(60, 3, 40, 900, Fight.trophy("crescent"), () -> R.around(Shot.class).isEmpty() && R.boss.young().isEmpty());
        R.chooses(3400, 9, 8, 200);
        R.settles(() -> R.boss.ball() && R.boss.young().isEmpty());
    }
}
