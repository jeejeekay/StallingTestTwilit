package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.entity.Ray;
import IGoByJake.forlornfossil.entity.Shot;
import IGoByJake.forlornfossil.mercury.Kilnback;
import IGoByJake.forlornfossil.mercury.Meridian;
import IGoByJake.forlornfossil.mercury.Ram;
import IGoByJake.forlornfossil.world.Arenas;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

/** Build-only: the bosses of Mercury. */
public final class MercuryTest {
    public static final Fight<Meridian> M = new Fight<>("meridian", Meridian.class, Arenas.DIAL, 4808);
    public static final Fight<Ram> R = new Fight<>("rams", Ram.class, Arenas.LODEYARD, 5208);
    public static final Fight<Kilnback> K = new Fight<>("kilnback", Kilnback.class, Arenas.SLAGWORKS, 5608);

    private MercuryTest() {
    }

    // ------------------------------------------------------------------ the mantis

    static void meridian() {
        M.builds("dial_floor");
        M.generates("dial_floor");
        M.step("wakes, and there are six mirrors", 140, () -> M.bait(M.d(2, 6)), () -> !M.boss.asleep() && M.boss.move() == null && M.around(Prop.class).size() == 6);
        M.step("plates turn a blade", 0, () -> M.bait(M.round(90, 3)), () -> {
            M.was = M.boss.getHealth();
            M.blow(10);
            return M.was - M.boss.getHealth() < 4;
        });
        M.step("a mirror sends its beam where it is turned", 0, () -> { }, () -> {
            Prop p = M.around(Prop.class).get(0);
            p.yaw(Gait.yawOf(M.d(0, 0).subtract(p.position())) + 60);
            Vec3 from = M.d(0, 4, 0), way = p.position().add(0, 1.2, 0).subtract(from).normalize();
            List<Vec3> path = M.boss.trace(from, way, 34);
            return path.size() >= 3 && path.get(2).subtract(path.get(1)).normalize().dot(p.faces()) > 0.95;
        });
        M.step("its own light bursts the plates", 160, () -> {
            Prop p = M.around(Prop.class).stream().min(Comparator.comparingDouble(q -> q.distanceToSqr(M.d(0, 13)))).orElseThrow();
            M.place(0, 0, (float) Gait.yawOf(p.position().subtract(M.d(0, 0))));
            M.bait(p.position().add(p.position().subtract(M.d(0, 0)).normalize().scale(2.6)));
            M.make("beam");
        }, () -> {
            for (Prop p : M.around(Prop.class)) p.yaw(Gait.yawOf(M.boss.position().subtract(p.position())));
            return M.boss.doing("shatter") && !M.boss.plated();
        });
        M.step("without them it bleeds", 12, () -> M.bait(M.round(90, 3)), () -> {
            if (!M.boss.open()) return false;
            M.was = M.boss.getHealth();
            M.blow(10);
            return M.was - M.boss.getHealth() > 11;
        });
        M.step("splinters can be sent back", 90, () -> {
            M.boss.endMove();
            M.place(0, 0, 0);
            M.bait(M.d(0, 9));
            M.make("volley");
            M.count = 0;
        }, () -> {
            for (Shot s : M.around(Shot.class)) if (s.owner() == M.boss && s.tickCount > 8 && M.count++ < 4) s.hurt(SelfTest.level.damageSources().mobAttack(M.prey), 5);
            return M.count > 0 && M.around(Shot.class).stream().anyMatch(s -> s.owner() == M.prey);
        });
        M.step("strike it while it waits and it answers", 60, () -> {
            M.boss.endMove();
            M.place(0, 0, 0);
            M.bait(M.d(0, 3));
            M.make("parry");
        }, () -> {
            if (M.during("parry", 1)) M.blow(8);
            return M.boss.doing("riposte") || Fight.hurt(M.prey);
        });
        M.step("the hands of the dial go round", 170, () -> {
            M.boss.endMove();
            M.bait(M.d(0, 7));
            M.make("dial");
        }, () -> M.around(Ray.class).size() >= 2 && Fight.hurt(M.prey));
        M.step("four of it, and the real one can be told by hitting it", 200, () -> {
            M.boss.endMove();
            M.boss.setPhase(2);
            M.count = 0;
        }, () -> {
            if (M.boss.imaged()) M.count++;
            if (M.count == 10) {
                M.blow(50);
                M.blow(50);
            }
            return M.count >= 10 && !M.boss.imaged() && M.boss.doing("shatter");
        });
        M.everyMove(Set.of("wake", "death"), M.d(3, 7), 5200);
        M.dies(60, 3, 40, 1200, Fight.trophy("sunlit_shard"), () -> M.around(Prop.class).isEmpty() && M.around(Ray.class).isEmpty());
        M.chooses(2000, 7, 8, 80);
        M.settles(() -> M.boss.plated() && M.around(Prop.class).isEmpty());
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
        R.step("both wake", 140, () -> R.bait(R.d(2, 7)), () -> !R.boss.asleep() && !twin().asleep() && R.boss.move() == null && R.around(Prop.class).size() == 4);
        R.step("a butt gives you its charge", 80, () -> {
            R.place(0, 0, 0);
            twin().endMove();
            R.bait(R.d(0, 3));
            R.make("butt");
        }, () -> R.boss.charge(R.prey) == 1);
        R.step("then it throws you off, and the other draws you in", 30, () -> R.count = 0, () -> {
            R.boss.endMove();
            twin().endMove();
            Vec3 at = R.boss.position().add(4, 0, 0);
            R.prey.setPos(at.x, at.y, at.z);
            twin().setPos(at.x + 40, at.y, at.z);
            R.prey.setDeltaMovement(Vec3.ZERO);
            return ++R.count > 3 && R.boss.red();
        });
        R.step("(like from like)", 6, () -> { }, () -> {
            R.boss.endMove();
            twin().endMove();
            boolean off = R.prey.getDeltaMovement().x > 0.01;
            return off;
        });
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
        R.step("a stone stops a charge", 120, () -> {
            R.boss.endMove();
            twin().endMove();
            twin().setPos(R.d(-15, -15));
            Prop p = R.around(Prop.class).get(0);
            R.place(0, 0, (float) Gait.yawOf(p.position().subtract(R.d(0, 0))));
            R.bait(p.position().add(p.position().subtract(R.d(0, 0)).normalize().scale(2)));
            R.make("charge");
        }, () -> R.boss.doing("stunned"));
        R.step("from stone to stone", 160, () -> {
            R.boss.endMove();
            R.bait(R.d(0, 5));
            R.make("rail");
            R.was = (float) R.boss.getX();
            R.count = 0;
        }, () -> {
            if (Math.abs(R.boss.getX() - R.was) > 1.2) R.count++;
            R.was = (float) R.boss.getX();
            return R.count > 5;
        });
        R.step("the poles change places", 80, () -> {
            R.boss.endMove();
            twin().endMove();
            R.make("turn");
        }, () -> !R.boss.red() && twin().red());
        R.step("horns locked, round they go", 160, () -> {
            R.boss.endMove();
            twin().endMove();
            R.around(Prop.class).forEach(net.minecraft.world.entity.Entity::discard);
            R.bait(R.d(0, 6));
            R.make("whirl");
        }, () -> R.during("whirl", 1) && twin().doing("whirl") && Fight.hurt(R.prey) && Math.abs(R.boss.distanceTo(twin()) - 5.4) < 0.6);
        R.everyMove(Set.of("wake", "death", "whirl"), R.d(3, 7), 4600);
        R.dies(60, 3, 30, 1200, Fight.trophy("twin_poles"), () -> R.around(Ram.class).isEmpty() && R.around(Prop.class).isEmpty());
        R.chooses(2400, 6, 8, 80);
        R.settles(() -> R.boss.red() && twin() != null && twin().asleep());
        R.footing(8, 16);
    }

    // ------------------------------------------------------------------ the snail

    static void kilnback() {
        K.builds("slag_works");
        K.generates("slag_works");
        K.step("wakes, and there are five valves", 160, () -> K.bait(K.d(2, 8)), () -> !K.boss.asleep() && K.boss.move() == null && K.around(Prop.class).size() == 5);
        K.step("where it has been is a wall", 300, () -> K.bait(K.d(0, 16)), () -> {
            if (K.boss.move() != null) K.boss.endMove();
            return K.boss.walls() > 6;
        });
        K.step("three high", 0, () -> { }, () -> {
            int n = 0;
            for (int x = -22; x <= 22; x++) for (int z = -22; z <= 22; z++) if (SelfTest.level.getBlockState(K.centre.offset(x, 2, z)).is(Blocks.BASALT) || SelfTest.level.getBlockState(K.centre.offset(x, 2, z)).is(Blocks.SMOOTH_BASALT)) n++;
            return n > 5;
        });
        K.step("the shell is hard", 0, () -> K.bait(K.round(150, 3)), () -> {
            K.was = K.boss.getHealth();
            K.blow(10);
            return K.was - K.boss.getHealth() < 3;
        });
        K.step("water under a hot shell", 60, () -> {
            Prop v = K.around(Prop.class).stream().filter(p -> p.kind() == Prop.Kind.VENT).findFirst().orElseThrow();
            K.boss.endMove();
            K.boss.moveTo(v.getX(), v.getY(), v.getZ());
            v.hurt(SelfTest.level.damageSources().mobAttack(K.prey), 3);
        }, () -> K.boss.doing("quenched") && Integer.bitCount(K.boss.lit()) == 2);
        K.step("it lies open", 30, () -> K.bait(K.round(0, 4)), () -> {
            if (!K.boss.open()) return false;
            K.was = K.boss.getHealth();
            K.blow(10);
            return K.was - K.boss.getHealth() > 12;
        });
        K.step("breathes out, and a wall is in the way of it", 130, () -> {
            K.place(0, -4, 0);
            for (net.minecraft.core.BlockPos p : net.minecraft.core.BlockPos.betweenClosed(K.centre.offset(-3, 0, -4), K.centre.offset(3, 4, 8))) SelfTest.level.removeBlock(p, false);     // its own walls from before
            K.bait(K.d(0, 5));
            for (int x = -3; x <= 3; x++) for (int y = 0; y < 5; y++) SelfTest.level.setBlockAndUpdate(K.centre.offset(x, y, 3), Blocks.OBSIDIAN.defaultBlockState());
            K.make("bellows");
        }, () -> {
            if (!K.during("bellows", 1)) {                       // embers from before do not count
                K.prey.clearFire();
                K.prey.setHealth(K.prey.getMaxHealth());
            } else SelfTest.check0("kilnback: burnt behind a wall", !Fight.hurt(K.prey), K.boss.stageTicks() + " " + K.prey.getHealth() + " " + K.prey.getLastDamageSource() + " at " + K.prey.position().subtract(K.d(0, 0)) + " boss " + K.boss.position().subtract(K.d(0, 0)) + " head " + K.boss.body.now.head.subtract(K.d(0, 0)) + " " + K.around(Field.class).stream().map(f -> f.kind() + "@" + f.position().subtract(K.d(0, 0))).toList());
            return K.during("bellows", 2);
        });
        K.step("but not if there is none", 130, () -> {
            for (int x = -3; x <= 3; x++) for (int y = 0; y < 5; y++) SelfTest.level.removeBlock(K.centre.offset(x, y, 3), false);
            K.place(0, -4, 0);
            K.bait(K.d(0, 4));
            K.make("bellows");
        }, () -> K.during("bellows", 1) && Fight.hurt(K.prey));
        K.step("spins across the floor from wall to wall", 200, () -> {
            K.boss.endMove();
            K.bait(K.d(0, 12));
            K.make("spin");
            K.count = 0;
            K.was = 0;
        }, () -> {
            float z = (float) K.boss.getZ();
            if (Math.abs(z - K.was) > 0.2) K.count++;
            K.was = z;
            return K.count > 25 && K.boss.doing("spin");
        });
        K.step("the third time the shell goes", 460, () -> K.boss.endMove(), () -> {
            K.bait(K.d(0, 18));
            if (K.boss.bare()) return true;
            for (Prop v : K.around(Prop.class)) if (v.kind() == Prop.Kind.VENT && v.state() == 1 && !K.boss.doing("quenched") && !K.boss.doing("crack") && SelfTest.waited % 100 == 5) {
                K.boss.endMove();
                K.boss.moveTo(v.getX(), v.getY(), v.getZ());
                v.hurt(SelfTest.level.damageSources().mobAttack(K.prey), 3);
                break;
            }
            return false;
        });
        K.step("bare, it is quick, and leaves fire", 160, () -> {
            K.bait(K.d(0, 9));
            K.boss.endMove();
            K.make("slough");
        }, () -> K.boss.phaseIndex() == 2 && K.boss.pace() > 0.5 && K.around(Field.class).stream().filter(f -> f.kind() == Field.POOL).count() > 3);
        K.everyMove(Set.of("wake", "death"), K.d(3, 7), 5200);
        K.dies(20, 3, 34, 1200, Fight.trophy("kiln_heart"), () -> {
            int n = 0;
            for (int x = -21; x <= 21; x++) for (int z = -21; z <= 21; z++) if (x * x + z * z < 440 && SelfTest.level.getBlockState(K.centre.offset(x, 1, z)).is(Blocks.BASALT)) n++;
            return n == 0 && K.around(Prop.class).isEmpty();
        });
        K.chooses(2400, 6, 8, 80);
        K.settles(() -> !K.boss.bare() && K.boss.lit() == 7 && K.boss.walls() == 0);
    }
}
