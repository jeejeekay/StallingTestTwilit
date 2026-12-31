package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.boss.entity.Prop;
import IGoByJake.quicreate.boss.entity.Ray;
import IGoByJake.quicreate.boss.entity.Shot;
import IGoByJake.quicreate.boss.moon.CrescentRay;
import IGoByJake.quicreate.boss.moon.Cratershear;
import IGoByJake.quicreate.boss.moon.RayBody;
import IGoByJake.quicreate.boss.moon.ShearBody;
import IGoByJake.quicreate.boss.world.Arenas;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

/** Build-only: the boss of the Moon's craters. */
public final class MoonTest {
    public static final Fight<Cratershear> S = new Fight<>("cratershear", Cratershear.class, Arenas.CRATER, 808);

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

    private static String left() {
        return S.around(net.minecraft.world.entity.Entity.class).stream().filter(e -> e instanceof IGoByJake.quicreate.boss.entity.Field || e instanceof Ray || e instanceof Shot).map(e -> e.getClass().getSimpleName() + (e instanceof Shot s ? " " + s.kind() + " of " + s.owner() : "") + " " + e.tickCount + " ticks old").toList().toString();
    }

    /** How it goes from tick to tick, for 2 stretches of 1300 ticks: where it stands still for a moment on its way. */
    private static <T extends IGoByJake.quicreate.boss.core.LairBoss> void flows(String who, Fight<T> f, java.util.function.Function<T, Vec3> head) {
        List<Double> goes = new java.util.ArrayList<>();
        List<String> does = new java.util.ArrayList<>();
        Vec3[] was = new Vec3[1];
        for (int k = 0; k < 2; k++) {
            int phase = k;
            f.step("flow " + phase, 1400, () -> f.boss.setPhase(phase), () -> {
                double a = SelfTest.waited * 0.012;
                f.bait(f.d(Math.cos(a) * 11, Math.sin(a * 1.7) * 11));
                f.prey.setHealth(f.prey.getMaxHealth());
                f.boss.setHealth(f.boss.getMaxHealth() * (phase == 0 ? 0.95F : 0.45F));
                Vec3 now = head.apply(f.boss);
                if (was[0] != null) {
                    goes.add(now.distanceTo(was[0]));
                    does.add(f.boss.asleep() ? "asleep" : f.boss.move() == null ? "-" : f.boss.move().id + "/" + f.boss.stage().ordinal());
                }
                was[0] = now;
                return SelfTest.waited > 1300;
            });
        }
        f.step("flow: what it came to", 5, () -> {
            java.util.Map<String, Integer> stops = new java.util.TreeMap<>();
            StringBuilder e = new StringBuilder();
            int n = 0;
            for (int i = 6; i < goes.size() - 14; i++) {
                double before = (goes.get(i - 1) + goes.get(i - 2) + goes.get(i - 3)) / 3;
                if (before < 0.2 || goes.get(i) > before * 0.35) continue;
                int j = i;
                while (j < i + 9 && goes.get(j) < before * 0.35) j++;
                double after = (goes.get(j + 1) + goes.get(j + 2) + goes.get(j + 3)) / 3;
                if (j < i + 9 && after > 0.2) {
                    n++;
                    stops.merge(does.get(i - 1) + ">" + does.get(j), 1, Integer::sum);
                    if (e.length() < 900) {
                        e.append(" [").append(does.get(i - 1)).append(" ").append(does.get(j)).append(":");
                        for (int m = i - 3; m < j + 4; m++) e.append(String.format(" %.2f", goes.get(m)));
                        e.append("]");
                    }
                }
                i = j;
            }
            SelfTest.check("flow " + who, true, n + " short stops in " + goes.size() + " ticks " + stops + e);
        }, () -> true);
    }

    static void flowShear() {
        S.builds();
        flows("cratershear", S, b -> b.body.now.head());
    }

    static void flowRay() {
        R.builds();
        flows("crescent ray", R, b -> b.position());
    }

    static void cratershear() {
        Cratershear.meal = "minecraft:ravager";                        // Cataclysm is not here; anything will do to be eaten
        S.builds();
        S.sleeps();
        S.step("something stands over it, and it lies under that and waits", 30, () -> { }, () -> SelfTest.waited > 20 && S.boss.meals().size() == 1 && S.boss.asleep() && S.boss.body.now.head().y < S.centre.getY() - 1);
        S.step("somebody comes close: it goes to where its crab is, and that is that for the crab", 110, () -> {
            S.boss.meals().get(0).setPos(S.d(-7, 5));
            Fight.set(Cratershear.class, S.boss, "stands", 999);
            S.bait(S.d(0, 8));
            low = 0;
        }, () -> {
            var all = S.boss.meals();
            if (!all.isEmpty()) low = Math.max(low, all.get(0).position().subtract(S.d(-7, 5)).horizontalDistance());
            if (!S.boss.doing("wake") || !S.during("wake", 1) || !all.isEmpty()) return false;
            SelfTest.check("cratershear: who went to whom", low < 0.05 && S.boss.position().distanceTo(S.d(-7, 5)) < 0.3, String.format("the crab %.2f blocks, its hole %.2f from where that stood", low, S.boss.position().distanceTo(S.d(-7, 5))));
            return true;
        });
        S.step("and up it comes", 40, () -> { }, () -> S.boss.body.now.head().y > S.centre.getY() + 4);
        S.step("in one piece: every bit of it the same way from the next", 60, () -> { }, () -> {
            for (int i = 1; i <= ShearBody.BONES; i++) {
                double d = S.boss.body.now.spine[i].distanceTo(S.boss.body.now.spine[i - 1]);
                if (d > ShearBody.STEP + 0.4) SelfTest.check("cratershear: pulled apart", false, i + ": " + d);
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
        S.step("its moon leaves slowly, comes in fast, and goes back faster still", 200, () -> {
            S.boss.endMove();
            S.place(0, 0, 0);
            Fight.set(Cratershear.class, S.boss, "learned", false);
            S.make("orb");
            sent = 0;
            S.count = 0;
            low = high = 0;
        }, () -> {
            S.bait(S.d(0, 14));
            Shot o = S.boss.orb();
            double v = o == null ? 0 : o.getDeltaMovement().length();
            if (o != null && S.during("orb", 1) && o.owner() == S.boss) {
                if (S.count++ == 1) low = v;
                high = v;
            }
            if (sent == 0) {
                if (play()) S.was = SelfTest.waited;
                return false;
            }
            if (!S.boss.doing("daze")) return false;
            SelfTest.check("cratershear: its moon", low > 0.35 && low < 0.55 && high > 0.9, String.format("leaves at %.2f, is there after %d ticks at %.2f, and back in its jaws %d ticks later", low, S.count, high, (int) (SelfTest.waited - S.was)));
            S.boss.endMove();
            Fight.set(Cratershear.class, S.boss, "learned", false);
            S.place(0, 0, 0);
            S.make("orb");
            return true;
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
            return S.was - S.boss.getHealth() > 9;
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
        S.step("come close and it throws you off, right across the crater, and it does not hurt", 60, () -> {
            S.place(0, 0, 0);
            S.bait(S.round(40, 3.4));
            S.make("fling");
        }, () -> {
            double far = S.prey.position().subtract(S.d(0, 0)).horizontalDistance();
            if (S.prey.onGround() && far > 6 && SelfTest.waited > 20) SelfTest.check("cratershear: how far", far > 12 && far < 16.5, String.format("%.1f blocks", far));
            return S.prey.onGround() && far > 12 && !Fight.hurt(S.prey) && SelfTest.waited > 20;
        });
        for (double high : new double[]{0, 3.4, 6.8}) S.step("nor does it help to be in the air, " + high + " blocks up", 40, () -> {
            S.boss.props(Prop.Kind.PRISM).forEach(net.minecraft.world.entity.Entity::discard);
            S.place(0, 0, 0);
            S.bait(S.d(-2.4, high, 3.2));
            S.prey.setNoGravity(true);
            S.make("fling");
            low = 99;
        }, () -> {
            boolean gone = S.prey.getDeltaMovement().horizontalDistance() > 0.3;
            Vec3 m = S.d(-2.4, high + 0.9, 3.2), head = S.boss.body.now.head();
            for (Vec3 p : S.boss.body.now.spine) low = Math.min(low, p.distanceTo(m));
            for (int i = 0; i <= 8; i++) low = Math.min(low, head.lerp(S.boss.body.now.tips(), i / 8.0).distanceTo(m));
            if (!gone) return false;
            S.prey.setNoGravity(false);
            SelfTest.check("cratershear: what throws one " + high + " blocks up is there", low < 3, String.format("the nearest of it %.1f blocks off", low));
            return !Fight.hurt(S.prey);
        });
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
            S.boss.props(Prop.Kind.PRISM).forEach(net.minecraft.world.entity.Entity::discard);
            low = 99;
        }, () -> {
            if (S.during("gate", 1)) {
                S.prey.moveTo(S.d(0, 1.6, 9));
                low = Math.min(low, S.boss.body.now.head().distanceTo(S.d(0, 1, 9)));
            }
            if (Fight.hurt(S.prey)) {
                SelfTest.check("cratershear: caught in the air by the gate", false, S.boss.stage() + " " + S.boss.stageTicks() + " " + S.boss.caging() + " " + S.boss.body.now.head().y);
                S.prey.setHealth(S.prey.getMaxHealth());
            }
            return S.during("gate", 2) && low < 4;
        });
        S.step("under the sand to you, and up", 90, () -> {
            S.place(0, 0, 0);
            S.bait(S.d(6, 9));
            S.make("erupt");
        }, () -> S.during("erupt", 1) && Fight.hurt(S.prey) && S.boss.position().distanceTo(S.d(6, 9)) < 2.5);
        S.step("at you out of the air, head first", 110, () -> {
            S.place(0, 0, 0);
            S.bait(S.d(0, 12));
            S.make("leap");
            high = 0;
        }, () -> {
            high = Math.max(high, S.boss.body.now.head().y - S.centre.getY());
            if (S.during("leap", 0)) low = S.boss.body.now.way.y;
            return Fight.hurt(S.prey) && high > 6 && S.boss.stageTicks() < 14 && low > -0.5;       // and it never looked down its own neck
        });
        S.step("then out of the ground somewhere else, and at you again", 110, () -> {
            S.bait(S.d(0, 12));
            high = 0;
        }, () -> {
            if (S.boss.stageTicks() < 26) S.bait(S.d(0, 12));
            else high = Math.max(high, S.boss.body.now.head().y - S.centre.getY());
            return Fight.hurt(S.prey) && high > 5 && S.during("leap", 1) && S.boss.position().distanceTo(S.d(0, 0)) > 5;
        });
        S.step("and it lives there now", 60, () -> { }, () -> S.boss.move() == null && S.boss.position().distanceTo(S.d(0, 12)) < 2.6);
        S.step("the Moon comes down on you", 90, () -> {
            S.place(0, 0, 0);
            S.bait(S.d(0, 12));
            S.make("spray");
        }, () -> Fight.hurt(S.prey));
        S.step("thrown off, its crystals come down round where one lands and light by themselves", 60, () -> {
            S.around(Shot.class).forEach(net.minecraft.world.entity.Entity::discard);
            S.boss.props(Prop.Kind.PRISM).forEach(net.minecraft.world.entity.Entity::discard);          // it may have done so a moment ago
            Fight.set(Cratershear.class, S.boss, "caged", -999);
            S.boss.endMove();
            S.place(0, 0, 0);
            S.bait(S.round(40, 3.4));
            S.make("fling");
        }, () -> {
            if (S.boss.props(Prop.Kind.PRISM).size() != 6 || S.around(Ray.class).size() != 6 || !S.around(Ray.class).stream().allMatch(Ray::hot)) return false;
            Vec3 mid = Vec3.ZERO;
            for (Prop p : S.boss.props(Prop.Kind.PRISM)) mid = mid.add(p.position().scale(1 / 6.0));
            low = mid.subtract(S.boss.position()).horizontalDistance();
            return mid.subtract(S.prey.position()).horizontalDistance() < 2.4;            // and they are round whoever was thrown
        });
        S.step("and meanwhile it makes its moon", 60, () -> S.bait(S.d(0, -11)), () -> {
            if (S.boss.move() != null && !S.boss.doing("orb")) S.boss.endMove();                       // it may have begun something else while one still stood close
            return S.boss.caging() && S.boss.doing("orb");
        });
        S.step("they go round, and their light throws one back in", 90, () -> { }, () -> {
            var all = List.of(S.boss.crystals());
            if (all.size() != 6) return false;
            Vec3 mid = all.get(0).position().add(all.get(1).position()).add(all.get(2).position()).scale(1 / 3.0), v = S.prey.getDeltaMovement();
            if (Fight.hurt(S.prey) && v.horizontalDistance() > 0.25) return v.dot(mid.subtract(S.prey.position())) > 0;
            S.prey.moveTo(all.get(0).position().lerp(all.get(1).position(), 0.5));
            return false;
        });
        S.step("one of them broken, and it is over, and it feels it", 260, () -> S.was = 0, () -> {
            S.bait(S.round(40, 3.4));
            if (!S.boss.caging() && !S.boss.doing("fling") && S.was == 0) {
                S.boss.endMove();
                S.make("fling");
            }
            var all = S.boss.props(Prop.Kind.PRISM);
            if (all.size() == 6 && S.around(Ray.class).size() == 6) {
                S.was = S.boss.getHealth();
                all.get(0).hurt(SelfTest.level.damageSources().mobAttack(S.prey), 8);
            }
            return S.was > 0 && S.boss.getHealth() < S.was - 8 && !S.boss.caging() && S.around(Ray.class).isEmpty();
        });
        for (String how : new String[]{"snip", "gate", "erupt", "leap", "spray"}) S.step("up on the slope one is no safer: " + how, 120, () -> {
            S.around(Shot.class).forEach(net.minecraft.world.entity.Entity::discard);
            for (Prop c : S.boss.crystals()) c.discard();
            Fight.set(Cratershear.class, S.boss, "caged", S.boss.tickCount + 200);
            boolean near = how.equals("snip");
            S.place(0, near ? 7 : 2, 0);
            S.bait(S.boss.floor(S.d(0, 19)));
            S.make(how);
        }, () -> Fight.hurt(S.prey) && S.prey.getY() > S.centre.getY() + 0.9);
        for (double[] at : new double[][]{{0, 12}, {8, -6}, {-15, 3}, {3, 19}}) S.step("where it dives is where the mark is, both times, for somebody at " + (int) at[0] + " " + (int) at[1], 110, () -> {
            S.place(0, 0, 0);
            S.bait(S.boss.floor(S.d(at[0], at[1])));
            S.make("leap");
            low = high = -1;
        }, () -> {
            if (S.boss.stageTicks() < 26 || S.during("leap", 0)) S.bait(S.boss.floor(S.d(at[0], at[1])));
            if (!S.during("leap", 1)) return S.during("leap", 2);
            Vec3 to = S.boss.position().add(S.boss.spot()), now = S.boss.body.now.head(), before = S.boss.body.before.head();
            if (before.y > to.y + 0.9 && now.y <= to.y + 0.9) {          // here it goes in
                double off = before.lerp(now, (before.y - to.y - 0.9) / Math.max(0.01, before.y - now.y)).subtract(to).horizontalDistance();
                if (S.boss.stageTicks() < ShearBody.GONE) low = off;
                else high = off;
            }
            if (high >= 0) SelfTest.check("cratershear: dives off its mark, " + (int) at[0] + " " + (int) at[1], low >= 0 && low < 1.5 && high < 1.5, String.format("%.1f and %.1f blocks", low, high));
            return high >= 0;
        });
        S.step("out on the slope while it lies there: nothing comes up under one", 130, () -> {
            S.place(0, 0, 0);
            S.bait(S.boss.floor(S.d(0, 18)));
            S.make("daze");
            low = 0;
        }, () -> {
            if (!S.boss.doing("daze")) return low == 0 && SelfTest.waited > 60;
            S.boss.setHealth(S.boss.getMaxHealth());
            S.bait(S.boss.floor(S.d(0, 18)));
            if (!S.around(IGoByJake.quicreate.boss.entity.Field.class).isEmpty()) low++;
            return false;
        });
        S.step("awake it still does not let one stay there, but never while it is on its way itself", 900, () -> {
            S.place(0, 0, 0);
            S.bait(S.boss.floor(S.d(0, 17.2)));
            S.count = 0;
            low = high = 0;
        }, () -> {
            var marks = (java.util.Map<?, ?>) Fight.get(IGoByJake.quicreate.boss.core.PhasedBoss.class, S.boss, "marks");
            boolean marked = !marks.isEmpty();
            if (marked && S.count == 0) low++;
            if (marked && S.boss.move() != null && S.boss.stage() != IGoByJake.quicreate.boss.core.BossMove.Stage.RECOVER) high++;
            S.count = marked ? 1 : 0;
            S.prey.setHealth(S.prey.getMaxHealth());
            if (S.prey.position().subtract(S.d(0, 0)).horizontalDistance() < 16.7 && !marked) S.bait(S.boss.floor(S.d(0, 17.2)));
            if (SelfTest.waited < 890) return false;
            SelfTest.check("cratershear: marks under those on the slope", low >= 1 && high == 0, (int) low + " of them, " + (int) high + " ticks of that in the middle of an attack");
            return true;
        });
        String[] cut = {"snip", "gate", "erupt", "leap", "spray", "fling", "orb"};
        int[] n = {0, 0};
        S.step("struck down in the middle of anything, nothing of that goes on", 5600, () -> n[0] = n[1] = 0, () -> {
            if (n[0] >= cut.length * 5) return true;
            S.boss.setHealth(S.boss.getMaxHealth());
            if (n[1] == 0) {
                S.around(Shot.class).forEach(net.minecraft.world.entity.Entity::discard);
                Fight.set(Cratershear.class, S.boss, "orb", null);
                Fight.set(Cratershear.class, S.boss, "caged", -999);
                S.boss.endMove();
                S.place(0, 0, 0);
                S.bait(cut[n[0] / 5].equals("fling") ? S.round(40, 3.4) : S.d(0, 10));
                S.make(cut[n[0] / 5]);
            }
            int when = 9 + n[0] % 5 * 13;
            if (++n[1] == when) {
                S.make("daze");
                S.prey.setHealth(S.prey.getMaxHealth());
            }
            if (n[1] > when) {
                int left = S.around(IGoByJake.quicreate.boss.entity.Field.class).size() + S.around(Ray.class).size() + S.around(Shot.class).size();
                if (!S.boss.doing("daze") || left > 0 || S.boss.caging() || Fight.hurt(S.prey)) {
                    SelfTest.check("cratershear: goes on while it lies there", false, cut[n[0] / 5] + " " + when + ", " + (n[1] - when) + " ticks into it: " + (S.boss.move() == null ? "" : S.boss.move().id) + ", " + left + " things " + left() + ", hurt " + Fight.hurt(S.prey));
                    n[1] = 999;
                }
            }
            if (n[1] > when + 45) {
                n[0]++;
                n[1] = 0;
            }
            return false;
        });
        S.step("never two moons at once, and nothing of its own while it lies there, left to itself for a while", 1510, () -> {
            S.place(0, 0, 0);
            low = high = 0;
        }, () -> {
            double a = SelfTest.waited * 0.013;
            S.bait(S.d(Math.cos(a) * 9, Math.sin(a) * 9));
            S.boss.setHealth(S.boss.getMaxHealth() * 0.5F);
            S.prey.setHealth(S.prey.getMaxHealth());
            play();
            long moons = S.around(Shot.class).stream().filter(s -> s.kind() == Shot.Kind.MOON).count();
            low = Math.max(low, moons);
            if (S.boss.doing("daze") && S.boss.stageTicks() > 1) high = Math.max(high, S.around(Ray.class).size() + S.around(IGoByJake.quicreate.boss.entity.Field.class).size());
            if (SelfTest.waited < 1500) return false;
            SelfTest.check("cratershear: moons at once", low == 1 && high == 0, (int) low + ", and " + (int) high + " things of its own while stunned");
            return true;
        });
        S.everyMove(Set.of("wake", "death"), S.d(3, 9), 1600);
        S.brokenOff(Set.of("wake", "death"), S.d(3, 9), 3200);
        S.dies(60, 7, 40, 900, null, () -> S.around(Shot.class).isEmpty());
        S.step("it drops two shear edges, in one heap", 0, () -> { }, () -> {
            var all = SelfTest.level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, S.room(), e -> e.getItem().is(Bosses.SHEAR_EDGE.get()));
            SelfTest.check("cratershear: shear edges", all.size() == 1 && all.get(0).getItem().getCount() == 2, all.stream().map(e -> e.getItem() + " at " + e.position()).toList().toString());
            return true;
        });
        S.chooses(3400, 7, 8, 200);
        S.settles(() -> S.boss.meals().size() == 1);
    }

    // ------------------------------------------------------------------ the Crescent Ray

    public static final Fight<CrescentRay> R = new Fight<>("crescent ray", CrescentRay.class, new Plain(), 808 + 3600 * 2);

    /** At its usual height, with somebody there; and then this. */
    private static void sky(Vec3 prey, String move) {
        R.boss.endMove();
        R.place(0, -6, 0);
        R.boss.setPos(R.d(0, 4, -6));
        R.around(Shot.class).forEach(net.minecraft.world.entity.Entity::discard);
        R.bait(prey);
        R.make(move);
    }

    private static net.minecraft.world.damagesource.DamageSource shot() {
        var a = net.minecraft.world.entity.EntityType.ARROW.create(SelfTest.level);
        a.setOwner(R.prey);
        a.setPos(R.prey.getEyePosition());
        return SelfTest.level.damageSources().arrow(a, R.prey);
    }

    private static net.minecraft.world.entity.animal.Cat cat;
    private static IGoByJake.quicreate.boss.moon.Mirage struck;
    private static final java.util.Map<Integer, double[]> last = new java.util.HashMap<>();

    static void ray() {
        R.builds();
        R.step("goes its own way, high up", 90, () -> R.was = 0, () -> SelfTest.waited > 70 && R.boss.asleep() && R.boss.getY() > R.centre.getY() + 6 && R.boss.position().subtract(R.d(0, 0)).horizontalDistance() > 5);
        R.step("and does nothing to whoever is right under it", 60, () -> R.bait(new Vec3(R.boss.getX(), R.centre.getY(), R.boss.getZ())), () -> {
            R.bait(new Vec3(R.boss.getX(), R.centre.getY(), R.boss.getZ()));
            return R.boss.asleep() && SelfTest.waited > 50;
        });
        R.step("until somebody shoots at it", 20, () -> R.boss.hurt(shot(), 1), () -> !R.boss.asleep() && R.boss.doing("wake"));
        R.step("it has no room: all of it goes on round you", 120, () -> R.bait(R.d(12, 0)), () -> {
            R.boss.endMove();
            return R.boss.middle().distanceTo(R.d(12, 0)) < 1.5 && SelfTest.waited > 100 && R.boss.position().distanceTo(R.prey.position()) < 19 && R.boss.getY() > R.centre.getY() + 6 && R.boss.getY() < R.centre.getY() + 12;
        });
        for (int k = 0; k < 8; k++) {                                      // more than once: they do not always come in the same order
            int n = k;
            R.step("there are four of it", 120, () -> {
                R.boss.setPhase(0);
                sky(n % 3 == 0 ? R.d(0, 0) : R.d(n - 6, 4), "ring");
            }, () -> R.during("ring", 1) && R.boss.images().size() == 3 && R.around(IGoByJake.quicreate.boss.moon.Mirage.class).size() == 3);
            R.step("an arrow, and one is in pieces", 5, () -> R.boss.images().get(0).hurt(shot(), 1), () -> R.boss.images().size() == 2 && R.boss.doing("ring"));
            if (n % 2 == 0) {
                R.step("an arrow for each, and none is left: that alone does not bring it down", 30, () -> List.copyOf(R.boss.images()).forEach(m -> m.hurt(shot(), 1)), () -> R.boss.images().isEmpty() && R.boss.doing("ring") && SelfTest.waited > 3);
                R.step("but now it is easy to pick out, and it falls", 5, () -> R.boss.hurt(shot(), 1), () -> R.boss.doing("daze"));
            } else {
                R.step("a blow, and it goes into the next one; it does not fall, whatever becomes of them", 700, () -> {
                    R.boss.images().get(0).hurt(SelfTest.level.damageSources().mobAttack(R.prey), 1);
                    low = 0;
                }, () -> {
                    R.prey.setHealth(R.prey.getMaxHealth());
                    if (R.boss.doing("daze")) low = 1;
                    return !R.boss.doing("ring") && low == 0;
                });
            }
        }
        for (int k = 0; k < 6; k++) {
            int broken = k % 3;
            R.step("they have all had their dives, " + broken + " broken before: too late to pick it out", 700, () -> {
                sky(R.d(0, 0), "ring");
                low = high = 0;
            }, () -> {
                R.prey.setHealth(R.prey.getMaxHealth());
                if (R.during("ring", 1) && R.boss.stageTicks() == 3) for (int i = 0; i < broken; i++) R.boss.images().get(0).hurt(shot(), 1);
                if (R.during("ring", 1) && R.boss.stageTicks() > 5 && R.boss.images().isEmpty() && high == 0) {
                    high = 1;
                    R.boss.hurt(shot(), 1);
                }
                if (R.boss.doing("daze")) low = 1;
                return !R.boss.doing("ring") && SelfTest.waited > 60 && low == 0;
            });
            R.step("(was there a moment for it?)", 0, () -> { }, () -> {
                System.out.println("[selftest] ray: hit after all of them had dived: " + high);
                return true;
            });
        }
        R.step("and once more for what follows", 200, () -> sky(R.d(0, 0), "ring"), () -> {
            if (R.during("ring", 1) && R.boss.stageTicks() == 12) R.boss.hurt(shot(), 4);
            return R.boss.doing("daze");
        });
        R.step("there it lies, where one can get at it", 60, () -> { }, () -> R.during("daze", 1) && R.boss.centre().y < R.centre.getY() + 1.6);
        R.step("and steel hurts it", 0, () -> { }, () -> {
            R.was = R.boss.getHealth();
            R.blow(10);
            return R.was - R.boss.getHealth() > 9;
        });
        R.step("or the right one is picked out of them", 120, () -> sky(R.d(0, 0), "ring"), () -> {
            if (R.during("ring", 1) && R.boss.stageTicks() == 12) R.boss.hurt(shot(), 4);
            return R.boss.doing("daze") && R.boss.images().isEmpty();
        });
        R.step("they hang far apart, and hardly any of them is there but its stars", 160, () -> {
            sky(R.d(0, 0), "ring");
            low = 99;
            high = 0;
        }, () -> {
            if (!R.during("ring", 1) || R.boss.stageTicks() < 6) return false;
            List<Vec3> all = new java.util.ArrayList<>(R.boss.images().stream().map(IGoByJake.quicreate.boss.moon.Mirage::centre).toList());
            all.add(R.boss.centre());
            for (int i = 0; i < all.size(); i++) for (int k = 0; k < i; k++) low = Math.min(low, all.get(i).distanceTo(all.get(k)));
            double near = all.stream().mapToDouble(v -> v.subtract(R.prey.position()).horizontalDistance()).min().orElse(0);
            for (var m : R.boss.images()) if (m.act() == IGoByJake.quicreate.boss.moon.Mirage.HANGS) high = Math.max(high, m.solid(1));
            SelfTest.check("crescent ray: how they hang", all.size() == 4 && low > 20 && near > 16 && high < 0.2, String.format("%d of them, the nearest two %.1f blocks from each other, %.1f from you; seen of them %.2f", all.size(), low, near, high));
            return true;
        });
        R.step("a chakram breaks one of them as an arrow does", 60, () -> {
            var it = R.boss.images().get(0);
            struck = it;
            var by = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft((net.minecraft.server.level.ServerLevel) SelfTest.level);
            Vec3 way = R.d(0, 0).subtract(it.centre()).multiply(1, 0, 1).normalize(), from = it.centre().add(way.scale(7));
            by.setHealth(20);
            by.moveTo(from.x, from.y - by.getEyeHeight(), from.z, (float) Math.toDegrees(Math.atan2(way.x, -way.z)), 0);
            by.setYHeadRot(by.getYRot());
            R.count = R.boss.images().size();
            IGoByJake.quicreate.boss.entity.Chakram.fly(by);
        }, () -> struck.isRemoved() && R.boss.images().size() == R.count - 1 && R.boss.doing("ring"));
        R.step("those that miss you are gone after it, and none stops half way", 700, () -> {
            sky(R.d(0, 0), "ring");
            R.count = 0;
            last.clear();
            low = 99;
        }, () -> {
            for (var m : R.around(IGoByJake.quicreate.boss.moon.Mirage.class)) {
                boolean dives = m.act() == IGoByJake.quicreate.boss.moon.Mirage.DIVES;
                double[] l = last.computeIfAbsent(m.getId(), k -> new double[]{m.getX(), m.getZ(), 0, 0});
                l[2] = dives && Math.hypot(m.getX() - l[0], m.getZ() - l[1]) < 0.3 ? l[2] + 1 : 0;
                l[0] = m.getX();
                l[1] = m.getZ();
                if (dives) {
                    l[3] = 1;
                    if (l[2] > 3) SelfTest.check("crescent ray: one stands still in its dive", false, m.position() + " for " + l[2] + " ticks");
                    low = Math.min(low, m.getY() - R.centre.getY());
                    if (m.position().distanceTo(R.prey.position()) < 6) R.bait(R.d(R.prey.getX() > R.d(0, 0).x + 4 ? 0 : 9, R.prey.getZ() - R.d(0, 0).z));       // out of its way
                } else if (l[3] > 0 && m.act() == IGoByJake.quicreate.boss.moon.Mirage.HANGS) SelfTest.check("crescent ray: one is back that has missed", false, "" + m.position());
            }
            if (!R.during("ring", 2)) return false;
            long missed = last.values().stream().filter(l -> l[3] > 0).count();
            SelfTest.check("crescent ray: those that missed", missed >= 2 && low > 0 && R.around(IGoByJake.quicreate.boss.moon.Mirage.class).isEmpty(), missed + " dived and none was left, " + SelfTest.waited + " ticks in all, lowest " + String.format("%.1f", low));
            return true;
        });
        R.step("left alone, they all come, one after another", 700, () -> {
            sky(R.d(0, 0), "ring");
            R.count = 0;
        }, () -> {
            if (Fight.hurt(R.prey)) {
                R.count++;
                R.bait(R.d(0, 0));
            }
            return R.count >= 3 && R.during("ring", 2);
        });
        R.step("it dives through you", 80, () -> sky(R.d(0, 5), "swoop"), () -> R.boss.doing("swoop") && Fight.hurt(R.prey));
        R.step("a shield, and it breaks its nose on it", 80, () -> {
            sky(R.d(0, 5), "swoop");
            R.was = R.boss.getHealth();
        }, () -> {
            SelfTest.shield(R.prey, R.boss.position());
            return R.boss.doing("daze") && R.boss.getHealth() < R.was - 3;
        });
        R.step("later on two reflections come with it", 60, () -> {
            R.prey.stopUsingItem();
            R.boss.setHealth(R.boss.getMaxHealth());
            R.boss.setPhase(2);
            sky(R.d(0, 5), "swoop");
        }, () -> R.during("swoop", 1) && R.boss.images().size() == 2);
        R.step("nothing to be seen; and then it comes from behind", 90, () -> {
            sky(R.d(0, 0), "hunt");
            R.prey.setYRot(0);
            R.prey.setYHeadRot(0);
            R.count = 0;
        }, () -> {
            if (R.during("hunt", 0) && R.boss.stageTicks() == 27 && R.boss.body.now.gone > 0.8) R.count = 1;
            return R.count == 1 && R.during("hunt", 1) && Fight.hurt(R.prey);
        });
        R.step("not where there is a cat", 90, () -> {
            sky(R.d(0, 0), "hunt");
            cat = net.minecraft.world.entity.EntityType.CAT.create(SelfTest.level);
            cat.setNoAi(true);
            cat.moveTo(R.d(2, 1));
            SelfTest.level.addFreshEntity(cat);
        }, () -> {
            if (R.boss.doing("hunt") || SelfTest.waited < 20) return false;
            cat.discard();
            return !Fight.hurt(R.prey);
        });
        R.step("its young come out of the dark", 60, () -> sky(R.d(0, 6), "brood"), () -> R.boss.young().size() >= 2);
        R.step("off with whoever crowds it", 40, () -> {
            R.boss.young().forEach(net.minecraft.world.entity.Entity::discard);
            sky(R.d(0, -3), "buffet");
        }, () -> R.prey.getDeltaMovement().horizontalDistance() > 0.3 && !Fight.hurt(R.prey));
        R.step("one that comes by itself comes from high up, and there is not another for a good while", 0, () -> { }, () -> {
            CrescentRay one = Bosses.CRESCENT_RAY.get().create(SelfTest.level);
            one.setPos(R.d(0, 0));
            var why = net.minecraft.world.entity.MobSpawnType.NATURAL;
            one.finalizeSpawn(SelfTest.level, SelfTest.level.getCurrentDifficultyAt(R.centre), why, null, null);
            for (int i = 0; i < 400; i++) if (CrescentRay.mayCome(Bosses.CRESCENT_RAY.get(), SelfTest.level, why, R.centre.offset(900, 0, 0), SelfTest.level.random)) return false;
            return one.getY() > R.centre.getY() + 12;
        });
        R.everyMove(Set.of("wake", "death"), R.d(3, 7), 2600);
        R.brokenOff(Set.of("wake", "death"), R.d(3, 7), 5200);
        R.dies(60, 3, 40, 900, null, () -> R.around(IGoByJake.quicreate.boss.moon.Mirage.class).isEmpty() && R.boss.young().isEmpty());
        R.chooses(3400, 6, 8, 160);
        R.settles(() -> R.boss.young().isEmpty() && R.boss.images().isEmpty(), 70);
    }
}
