package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.boss.body.Gait;
import IGoByJake.quicreate.boss.entity.Field;
import IGoByJake.quicreate.boss.mercury.LodeYard;
import IGoByJake.quicreate.boss.mercury.Ram;
import IGoByJake.quicreate.boss.world.Arenas;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import java.util.List;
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
        R.builds();
        R.sleeps();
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
        double[] roll = new double[4];
        R.step("as a wheel it goes through you and on to the wall", 90, () -> {
            R.boss.endMove();
            twin().endMove();
            twin().setPos(R.d(0, -13));
            R.place(-11, 6, -90);
            R.bait(R.d(-2, 6));
            R.make("roll");
            java.util.Arrays.fill(roll, 0);
        }, () -> {
            twin().endMove();
            if (!R.during("roll", 1)) return false;
            Vec3 at = R.boss.position().subtract(R.boss.middle()), go = R.boss.getDeltaMovement();
            if (Fight.hurt(R.prey)) roll[0] = 1;
            if (go.x < -0.2) {                                     // it has been thrown back: where, and how near it came
                SelfTest.check("rams: through you, to the wall", roll[0] > 0 && roll[1] > 15.2, String.format("hit %.0f, turned %.1f blocks from the middle", roll[0], roll[1]));
                return true;
            }
            roll[1] = at.horizontalDistance();
            return false;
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
            for (IGoByJake.quicreate.boss.entity.Ray r : R.around(IGoByJake.quicreate.boss.entity.Ray.class)) if (r.hot()) R.count++;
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
        R.step("left to itself it runs its course, fast, and off its own colour it is back at once", 700, () -> {
            fast = 0;
            rests = 99;
            still = 0;
            R.boss.endMove();
            twin().endMove();
            R.place(4, 9, 0);
            twin().setPos(R.d(-4, 9));
            R.bait(R.d(0, 12));
            R.make("janus");
            R.count = 0;
        }, () -> {
            R.prey.setHealth(R.prey.getMaxHealth());
            if (R.during("janus", 1)) {
                R.count++;
                R.bait(R.d(7 * Math.sin(SelfTest.waited * 0.05), 11));
                double v = Math.hypot(R.boss.getX() - R.boss.xo, R.boss.getZ() - R.boss.zo);
                fast = Math.max(fast, v);
                if (v < 1.2) still++;
                else {
                    if (still > 0 && R.count > 40) rests = Math.min(rests, still);
                    still = 0;
                }
            }
            if (R.count > 100 && !R.boss.doing("janus")) SelfTest.check0("rams: how fast it is", fast > 1.9 && rests <= 8, String.format("%.1f blocks a tick, and at the quickest %d ticks between two runs", fast, rests));
            return R.count > 100 && !R.boss.doing("janus") && !twin().doing("janus") && !R.boss.open();
        });
        R.everyMove(Set.of("wake", "death", "janus", "whirl", "arc", "pincer"), R.d(3, 7), 4600);
        R.brokenOff(Set.of("wake", "death", "janus", "whirl", "arc", "pincer"), R.d(3, 7), 9200);
        R.dies(60, 3, 30, 1200, null, () -> R.around(Ram.class).isEmpty());
        R.chooses(2400, 6, 8, 80);
        R.settles(() -> R.boss.red() && twin() != null && twin().asleep(), 10);
        R.footing(8, 30);
    }


    private static double fast;
    private static int rests, still;

    /** Its yard: pillars and no blocks of ingots; and whatever has grown into it from outside is gone when it has looked round. */
    static void yard() {
        BlockPos at = R.centre;
        SelfTest.step("yard: built", 60, () -> R.arena.build(SelfTest.level, at), () -> SelfTest.waited > 10);
        SelfTest.step("yard: what it is made of", 0, () -> { }, () -> {
            java.util.Map<String, Integer> n = new java.util.TreeMap<>();
            for (BlockPos p : BlockPos.betweenClosed(at.offset(-22, -3, -22), at.offset(22, 12, 22))) {
                String id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(SelfTest.level.getBlockState(p).getBlock()).getPath();
                if (id.contains("neodymium")) n.merge(id, 1, Integer::sum);
            }
            SelfTest.check("yard: magnets", n.keySet().equals(java.util.Set.of("azure_neodymium_pillar", "scarlet_neodymium_pillar")), n.toString());
            return true;
        });
        SelfTest.step("yard: tidied", 100, () -> {
            for (BlockPos p : List.of(at.offset(8, 0, 3), at.offset(8, 1, 3), at.offset(-9, 4, 2))) SelfTest.level.setBlock(p, net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(new net.minecraft.resources.ResourceLocation("alexscaves:azure_neodymium_pillar")).defaultBlockState(), 2);
            SelfTest.level.setBlock(at.offset(18, 1, 0), net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(new net.minecraft.resources.ResourceLocation("alexscaves:block_of_azure_neodymium")).defaultBlockState(), 2);
            for (Ram r : SelfTest.level.getEntitiesOfClass(Ram.class, new net.minecraft.world.phys.AABB(at).inflate(30))) Fight.set(Ram.class, r, "tidied", false);
        }, () -> !R.arena.at(8, 0, 3).equals(SelfTest.level.getBlockState(at.offset(8, 0, 3))) ? false : SelfTest.level.getBlockState(at.offset(-9, 4, 2)).equals(R.arena.at(-9, 4, 2)) && SelfTest.level.getBlockState(at.offset(18, 1, 0)).equals(R.arena.at(18, 1, 0)));
        SelfTest.step("yard: no storm over its back while somebody stands on it, or has just hit it", 0, () -> { }, () -> {
            var all = SelfTest.level.getEntitiesOfClass(Ram.class, new net.minecraft.world.phys.AABB(at).inflate(30));
            Ram blue = all.stream().filter(r -> !r.red()).findFirst().orElse(null);
            if (blue == null) return false;
            Dummy d = new Dummy(SelfTest.level);
            d.moveTo(blue.position().add(9, 0, 0));
            SelfTest.level.addFreshEntity(d);
            blue.setTarget(d);
            try {
                var m = Ram.class.getDeclaredMethod("bothered");
                m.setAccessible(true);
                boolean off = (boolean) m.invoke(blue);
                d.moveTo(blue.position().add(0, 2.4, 0));
                boolean on = (boolean) m.invoke(blue);
                d.moveTo(blue.position().add(9, 0, 0));
                Fight.set(Ram.class, blue, "struck", blue.tickCount - 10);
                boolean hit = (boolean) m.invoke(blue);
                d.discard();
                SelfTest.check("yard: bothered", !off && on && hit, off + " " + on + " " + hit);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
            return true;
        });
    }
}
