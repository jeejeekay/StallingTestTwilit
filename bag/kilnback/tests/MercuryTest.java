package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.mercury.Kilnback;
import IGoByJake.forlornfossil.mercury.LodeYard;
import IGoByJake.forlornfossil.mercury.Ram;
import IGoByJake.forlornfossil.world.Arenas;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

/** Build-only: the bosses of Mercury. */
public final class MercuryTest {
    public static final Fight<Ram> R = new Fight<>("rams", Ram.class, Arenas.LODEYARD, 5208);
    public static final Fight<Kilnback> K = new Fight<>("kilnback", Kilnback.class, Arenas.SLAGWORKS, 5608);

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

    static void kilnback() {
        K.builds("slag_works");
        K.generates("slag_works");
        K.step("wakes, and there are five valves", 160, () -> K.bait(K.d(2, 8)), () -> !K.boss.asleep() && K.boss.move() == null && K.around(Prop.class).size() == 5);
        K.step("a few times across the room and it is a maze", 420, () -> {
            K.bait(K.d(0, 12));
            K.make("spin");
        }, () -> {
            double a = SelfTest.waited * 0.02;
            K.bait(K.d(Math.cos(a) * 9, Math.sin(a) * 9));
            return K.boss.walls() > 45 && !K.boss.doing("spin");
        });
        K.step("two high, with ways through, and it stays", 160, () -> K.count = K.boss.walls(), () -> {
            K.bait(K.d(12, 12));
            if (K.boss.move() != null) K.boss.endMove();
            return SelfTest.waited > 150 && K.boss.walls() >= K.count - 4;
        });
        K.step("the slug goes over what it built", 0, () -> { }, () -> K.boss.position().subtract(K.d(0, 0)).horizontalDistance() < Kilnback.ARENA + 1 && K.boss.getY() < K.centre.getY() + 3.1);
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
        K.step("spins faster than you run", 120, () -> {
            K.boss.endMove();
            K.bait(K.d(0, 12));
            K.make("spin");
            K.count = 0;
        }, () -> {
            Vec3 at = K.boss.position();
            if (last != null && at.distanceTo(last) > 1) K.count++;
            last = at;
            return K.count > 25;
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
