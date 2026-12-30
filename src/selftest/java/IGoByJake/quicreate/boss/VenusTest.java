package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.boss.entity.Critter;
import IGoByJake.quicreate.boss.entity.Field;
import IGoByJake.quicreate.boss.entity.Prop;
import IGoByJake.quicreate.boss.entity.Shot;
import IGoByJake.quicreate.boss.entity.Ray;
import IGoByJake.quicreate.boss.venus.GlowPit;
import IGoByJake.quicreate.boss.venus.Toxolotl;
import net.minecraft.world.phys.Vec3;
import IGoByJake.quicreate.boss.world.Arenas;

import java.util.Set;

/** Build-only: the bosses of Venus. */
public final class VenusTest {
    public static final Fight<Toxolotl> H = new Fight<>("toxolotl", Toxolotl.class, Arenas.PIT, 4408);

    private VenusTest() {
    }

    private static Critter young;
    private static double far, round;
    private static Vec3 tip;
    private static int right, wrong;

    private static Toxolotl mate() {
        return (Toxolotl) H.boss.other();
    }

    private static Vec3 climbed;
    private static double most;
    private static int onWall;

    static void toxolotl() {
        H.gait = () -> H.boss.body;
        H.builds();
        H.sleeps();
        H.generates("glow_pit");
        H.step("little ones that burst before its gate, and not one in its room", 40, () -> {
            for (net.minecraft.core.BlockPos p : net.minecraft.core.BlockPos.betweenClosed(H.centre.offset(-16, -1, 23), H.centre.offset(16, -1, 48))) SelfTest.level.setBlockAndUpdate(p, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
            H.count = H.boss.scatters(SelfTest.level, 5);
        }, () -> {
            if (SelfTest.waited < 30) return false;
            var all = SelfTest.level.getEntitiesOfClass(IGoByJake.quicreate.boss.entity.Critter.class, H.boss.getBoundingBox().inflate(60));
            double near = all.stream().mapToDouble(c -> c.getZ() - H.boss.middle().z).min().orElse(-1);
            SelfTest.check("toxolotl: before its gate", H.count >= 3 && all.size() == H.count && near > 18, all.size() + " of " + H.count + ", the nearest " + near + " south of the middle");
            if (!all.isEmpty()) all.get(0).hurt(SelfTest.level.damageSources().generic(), 3);
            return true;
        });
        H.step("one that is hit goes off out there, and it sleeps on", 80, () -> { }, () -> {
            if (SelfTest.waited < 50) return false;
            var all = SelfTest.level.getEntitiesOfClass(IGoByJake.quicreate.boss.entity.Critter.class, H.boss.getBoundingBox().inflate(60));
            boolean ok = all.size() == H.count - 1 && H.boss.asleep();
            all.forEach(net.minecraft.world.entity.Entity::discard);
            return ok;
        });
        H.step("wakes, in one piece", 140, () -> H.bait(H.d(2, 6)), () -> !H.boss.asleep() && H.boss.move() == null && H.boss.other() == null);
        H.step("it leaves the floor for the wall by itself", 900, () -> { }, () -> {
            H.bait(H.d(0, 6));
            Vec3 now = H.boss.position();
            if (H.boss.move() != null) climbed = null;
            if (climbed != null && now.distanceTo(climbed) > most) most = now.distanceTo(climbed);
            climbed = now;
            if (H.boss.grip() == Toxolotl.WALL) onWall++;
            if (H.boss.grip() != Toxolotl.WALL || H.boss.getY() < H.centre.getY() + 2) return false;
            Vec3 tail = H.boss.cling.place(H.boss.body.now.tail[8]), chest = H.boss.cling.place(H.boss.body.now.chest);
            SelfTest.check("toxolotl: runs up without a jump, bent over the edge", most < 0.9 && tail.y < H.centre.getY() + 1.6 && tail.y > H.centre.getY() - 0.4 && chest.y > H.centre.getY() + 2, String.format("%.2f blocks in one tick at most, %d ticks round the edge, chest at %.1f, tail at %.1f", most, onWall, chest.y - H.centre.getY(), tail.y - H.centre.getY()));
            return true;
        });
        H.step("and the wall for the ceiling", 1600, () -> { }, () -> {
            H.bait(H.d(0, 6));
            return H.boss.grip() == Toxolotl.CEILING;
        });
        H.step("up there it hangs by its feet", 20, () -> { }, () -> {
            H.bait(H.d(0, 6));
            Vec3 chest = H.boss.cling.place(H.boss.body.now.chest), feet = H.boss.cling.place(H.boss.body.now.foot[0]);
            return SelfTest.waited > 16 && (H.boss.grip() != Toxolotl.CEILING || chest.y < feet.y && Math.abs(feet.y - H.centre.getY() - GlowPit.ROOF) < 0.8);
        });
        H.step("lets go right over you", 260, () -> {
            H.boss.endMove();
            H.bait(H.d(0, 6));
            if (H.boss.grip() == Toxolotl.CEILING) H.make("drop");
        }, () -> {
            if (H.boss.grip() == Toxolotl.CEILING && H.boss.move() == null) H.make("drop");
            return Fight.hurt(H.prey) && H.boss.grip() == Toxolotl.FLOOR;
        });
        H.step("and lands on its feet where it fell", 5, () -> { }, () -> Math.abs(H.boss.getY() - H.centre.getY()) < 1 && !H.boss.noPhysics && H.boss.distanceTo(H.prey) < 5);
        H.step("everything of its own is radioactive", 0, () -> { }, () -> H.prey.hasEffect(IGoByJake.quicreate.boss.entity.Pack.effect("alexscaves:irradiated", net.minecraft.world.effect.MobEffects.WITHER)));
        H.step("its tail goes right round, and there is no standing beside it", 60, () -> {
            H.boss.endMove();
            H.place(0, 0, 0);
            H.bait(H.d(3.4, 1));
            H.around(Field.class).forEach(net.minecraft.world.entity.Entity::discard);
            H.prey.removeAllEffects();
            H.prey.setHealth(H.prey.getMaxHealth());
            H.make("tail");
            H.count = 0;
        }, () -> {
            if (!Fight.hurt(H.prey)) return false;
            double near = 99;
            for (Vec3 b : H.boss.body.now.tail) near = Math.min(near, b.subtract(H.prey.position()).horizontalDistance());
            SelfTest.check("toxolotl: it is its tail that hits", (H.boss.doing("tail") || H.boss.doing("flail")) && near < 3.2, String.format("%.1f blocks from it, in %s %s", near, H.boss.move() == null ? "nothing" : H.boss.move().id, H.boss.stage()));
            return true;
        });
        H.step("its tail comes round twice, the other way the second time, and nobody out of its reach is hit", 120, () -> {
            H.boss.endMove();
            H.place(0, 0, 0);
            H.bait(H.d(0, 9.5));
            H.prey.setHealth(H.prey.getMaxHealth());
            H.make("tail");
            H.count = 0;
            far = round = 0;
            tip = null;
            H.prey.removeAllEffects();
            H.was = 0;
        }, () -> {
            H.bait(H.boss.position().add(0, 0, 7.4));
            if (H.during("tail", 1) && H.boss.stageTicks() == 3) {
                H.count++;
                H.was = H.boss.side();
            }
            if (H.during("flail", 1) && H.boss.stageTicks() == 3) H.count += H.boss.side() == -H.was ? 10 : 100;
            Vec3[] b = H.boss.body.now.tail;
            if (H.during("tail", 1) || H.during("flail", 1)) {
                Vec3 now = b[b.length - 1].subtract(H.boss.position());
                far = Math.max(far, now.horizontalDistance());
                if (tip != null && H.boss.stageTicks() > 1) round += Math.abs(net.minecraft.util.Mth.wrapDegrees(Math.toDegrees(Math.atan2(now.z, now.x) - Math.atan2(tip.z, tip.x))));
                tip = now;
            }
            if (H.boss.doing("tail") || H.boss.doing("flail")) return false;
            SelfTest.check("toxolotl: its flail", H.count == 11 && round > 560 && H.prey.getHealth() == H.prey.getMaxHealth() && far < IGoByJake.quicreate.boss.venus.NewtBody.FLAIL + 0.6 && far > IGoByJake.quicreate.boss.venus.NewtBody.FLAIL - 1.5, H.count + " (1 and 10), its tail goes " + (int) round + " degrees in all and reaches " + String.format("%.1f", far) + " blocks");
            return true;
        });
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
        H.step("it slips into the waste: that goes up, and it lies on its back", 90, () -> {
            H.boss.endMove();
            H.around(Field.class).forEach(net.minecraft.world.entity.Entity::discard);
            H.place(0, 0, -54);
            H.bait(H.d(12, 9));
            H.make("slip");
        }, () -> H.boss.doing("stunned") && SelfTest.level.getBlockState(H.centre.offset(8, 0, 6)).isAir());
        H.step("lying beside a heap of waste it neither thinks of slipping nor sets it off", 60, () -> {
            H.boss.endMove();
            H.boss.moveTo(H.d(0, 0).x, H.d(0, 0).y, H.d(0, 0).z);
            for (int i = 0; i < 2; i++) SelfTest.level.setBlockAndUpdate(H.centre.offset(2, i, 0), IGoByJake.quicreate.boss.venus.GlowPit.waste());
            H.bait(H.d(0, 9));
            H.make("slip");
        }, () -> {
            if (SelfTest.waited < 26) return false;
            boolean there = SelfTest.level.getBlockState(H.centre.offset(2, 0, 0)).is(IGoByJake.quicreate.boss.venus.GlowPit.waste().getBlock());
            for (int i = 0; i < 2; i++) SelfTest.level.setBlockAndUpdate(H.centre.offset(2, i, 0), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
            H.boss.endMove();
            return there;
        });
        H.step("waste somebody has put back goes up like any other", 90, () -> {
            H.boss.endMove();
            H.around(Field.class).forEach(net.minecraft.world.entity.Entity::discard);
            SelfTest.level.setBlockAndUpdate(H.centre.offset(8, 0, 6), IGoByJake.quicreate.boss.venus.GlowPit.waste());
            H.place(0, 0, -54);
            H.bait(H.d(12, 9));
            H.make("slip");
        }, () -> H.boss.doing("stunned") && SelfTest.level.getBlockState(H.centre.offset(8, 0, 6)).isAir());
        H.step("from two thirds on there are two of it", 160, () -> H.boss.setPhase(1), () -> H.boss.half() && mate() != null && mate().half() && !mate().leads() && H.bodies().size() == 1);
        H.step("and one bar for the two of them", 0, () -> { }, () -> {
            try {
                var f = IGoByJake.quicreate.boss.core.PhasedBoss.class.getDeclaredField("bar");
                f.setAccessible(true);
                var show = IGoByJake.quicreate.boss.core.PhasedBoss.class.getDeclaredMethod("showBar", boolean.class);
                show.setAccessible(true);
                show.invoke(H.boss, true);
                show.invoke(mate(), true);                         // as it is asked to when somebody comes to see it
                return ((net.minecraft.server.level.ServerBossEvent) f.get(H.boss)).isVisible() && !((net.minecraft.server.level.ServerBossEvent) f.get(mate())).isVisible();
            } catch (ReflectiveOperationException e) {
                return false;
            }
        });
        H.step("and a blow to either is a blow to both", 60, () -> { }, () -> {
            if (H.boss.doing("split") || mate().doing("split")) return false;
            H.was = H.boss.getHealth();
            mate().invulnerableTime = 0;
            mate().hurt(SelfTest.level.damageSources().mobAttack(H.prey), 10);
            return H.was - H.boss.getHealth() > 4;
        });
        H.step("one high, one low", 900, () -> { }, () -> {
            H.bait(H.d(0, 4));
            return (H.boss.grip() == Toxolotl.FLOOR) != (mate().grip() == Toxolotl.FLOOR);
        });
        H.step("in the last third it sheds young ones", 500, () -> H.boss.setPhase(2), () -> {
            H.bait(H.d(0, 6));
            return !H.around(Critter.class).isEmpty();
        });
        H.step("which look where they go", 260, () -> right = wrong = 0, () -> {
            H.bait(H.d(6 * Math.sin(SelfTest.waited * 0.06), 6 * Math.cos(SelfTest.waited * 0.06)));
            for (Critter c : H.around(Critter.class)) {
                double x = c.getX() - c.xo, z = c.getZ() - c.zo;
                if (Math.hypot(x, z) < 0.05 || c.tickCount < 20) continue;
                double off = Math.abs(net.minecraft.util.Mth.wrapDegrees(Math.toDegrees(Math.atan2(z, x)) - 90 - c.yBodyRot));
                if (off < 40) right++;
                else wrong++;
            }
            if (SelfTest.waited < 240) return false;
            SelfTest.check("toxolotl: its young look where they go", right > 40 && wrong < right * 0.12, right + " ticks they did, " + wrong + " they were more than 40 degrees off");
            return true;
        });
        H.step("and they bite", 420, () -> {
            H.boss.endMove();
            H.prey.setHealth(H.prey.getMaxHealth());
        }, () -> {
            H.bodies().forEach(b -> ((Toxolotl) b).endMove());
            if (mate() != null) mate().endMove();
            if (Fight.hurt(H.prey)) return true;
            H.bait(H.d(0, 6));
            return false;
        });
        H.step("struck, however lightly, one bounces away and goes off", 60, () -> {
            H.around(Critter.class).stream().skip(1).forEach(net.minecraft.world.entity.Entity::discard);
            young = H.around(Critter.class).get(0);
            right = wrong = 0;
            young.hurt(SelfTest.level.damageSources().mobAttack(H.prey), 1);
            H.count = young.isAlive() ? 1 : 0;
        }, () -> H.count == 1 && young.isRemoved() && H.around(Field.class).stream().anyMatch(f -> f.kind() == Field.POOL));
        H.everyMove(Set.of("wake", "death", "split", "drop", "spray", "cross"), H.d(3, 7), 4200);
        H.brokenOff(Set.of("wake", "death", "split", "drop", "spray", "cross"), H.d(3, 7), 8400);
        H.dies(60, 3, 26, 900, null, () -> H.around(Toxolotl.class).isEmpty());
        H.chooses(3400, 7, 8, 200);
        H.settles(() -> !H.boss.half() && H.around(Toxolotl.class).size() == 1);
        H.footing(12, 31);
        H.step("a loose one: half the size, alone, on the floor", 200, () -> {
            H.bodies().forEach(net.minecraft.world.entity.Entity::discard);
            H.boss = Bosses.YOUNG_TOXOLOTL.get().create(SelfTest.level);
            Vec3 at = H.d(0, 0);
            H.boss.moveTo(at.x, at.y, at.z);
            SelfTest.level.addFreshEntity(H.boss);
            H.bait(H.d(0, 6));
        }, () -> {
            H.bait(H.d(0, 6));
            return SelfTest.waited > 60 && !H.boss.asleep() && H.boss.half() && H.boss.other() == null && H.boss.grip() == Toxolotl.FLOOR && H.boss.move() != null && !H.boss.doing("wake");
        });
        H.step("and dies like any other animal", 200, () -> { }, () -> {
            if (!H.boss.isRemoved() && !H.boss.dying()) H.blow(20);
            return H.boss.isRemoved();
        });
    }
}
