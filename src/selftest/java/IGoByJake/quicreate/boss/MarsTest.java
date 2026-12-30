package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.boss.entity.Field;
import IGoByJake.quicreate.boss.entity.Shot;
import IGoByJake.quicreate.boss.core.BossMove;
import IGoByJake.quicreate.boss.mars.DireMole;
import IGoByJake.quicreate.boss.world.Arenas;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

/** Build-only: the bosses of Mars. */
public final class MarsTest {
    public static final Fight<DireMole> M = new Fight<>("dire mole", DireMole.class, Arenas.SHRINE, 2808);
    private static double deepest;

    private MarsTest() {
    }

    private static java.util.List<net.minecraft.world.entity.Mob> flock() {
        return SelfTest.level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, net.minecraft.world.phys.AABB.ofSize(M.d(0, 0), 60, 40, 60), e -> e.isAlive() && net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(e.getType()).getPath().equals("underzealot"));
    }

    private static boolean fresh(Vec3 prey) {
        M.around(Shot.class).forEach(net.minecraft.world.entity.Entity::discard);
        M.around(Field.class).forEach(net.minecraft.world.entity.Entity::discard);
        flock().forEach(net.minecraft.world.entity.Entity::discard);
        M.place(0, 0, 0);
        M.bait(prey);
        M.boss.feels(prey, M.prey);
        M.boss.setHealth(M.boss.getMaxHealth());
        if (M.boss.phaseIndex() != 0) M.boss.setPhase(0);
        M.boss.endMove();
        return true;
    }

    static void mole() {
        M.builds();
        M.sleeps();
        M.generates("sunken_shrine");
        M.step("sleeps in a heap in the middle", 30, () -> { }, () -> SelfTest.waited > 20 && M.boss.asleep() && M.boss.body.ready() && M.boss.body.now.rise < 0.5);
        M.step("wakes when you come in", 140, () -> M.bait(M.d(2, 6)), () -> !M.boss.asleep() && M.boss.move() == null);
        M.step("stands in the ground to its waist, upright", 30, () -> { }, () -> {
            if (M.boss.move() != null) M.boss.endMove();
            var f = M.boss.body.now;
            double y = M.centre.getY();
            return SelfTest.waited > 20 && f.base.y < y - 1 && f.head.y > y + 2 && f.chestUp.y > 0.8;
        });
        M.step("a hand that is in the ground does not slide", 160, () -> {
            fresh(M.d(0, 14));
            deepest = 0;
            M.count = 0;
        }, () -> {
            if (M.boss.move() != null) M.boss.endMove();
            M.bait(M.d(14 * Math.sin(SelfTest.waited * 0.04), 14 * Math.cos(SelfTest.waited * 0.04)));
            M.boss.feels(M.prey.position(), M.prey);
            var a = M.boss.body.before;
            var b = M.boss.body.now;
            for (int i = 0; i < 2; i++) if (a.hand[i] != null && b.hand[i] != null) {
                double d = a.hand[i].distanceTo(b.hand[i]);
                if (d < 1.0E-9) M.count++;
            }
            SelfTest.level.getServer();
            if (SelfTest.waited < 150) return false;
            if (M.count <= 30) return false;
            SelfTest.check("dire mole: hands", true, M.count + " ticks in the ground of " + SelfTest.waited * 2);
            return M.count > 30 && M.count < 298;
        });
        M.step("in the silence it does not know where you are", 200, () -> fresh(M.d(5, 5)), () -> {
            M.bait(M.d(0, 12));
            if (M.boss.move() != null) M.boss.endMove();
            return M.boss.lost();
        });
        M.step("nothing but the rite opens the eye in its star", 200, () -> M.count = 0, () -> {
            M.bait(M.d(10 * Math.sin(SelfTest.waited * 0.05), 10 * Math.cos(SelfTest.waited * 0.05)));
            M.boss.feels(M.prey.position(), M.prey);
            M.prey.setHealth(M.prey.getMaxHealth());
            if (M.boss.sees()) M.count = 1;
            return SelfTest.waited > 190 && M.count == 0;
        });
        M.step("over on its hands", 60, () -> {
            fresh(M.d(0, 9));
            M.make("stunned");
        }, () -> M.during("stunned", 1) && M.boss.open() && M.boss.dizzy() != null);
        M.step("dazed it takes no more than ever", 0, () -> M.bait(M.round(90, 4)), () -> {
            M.was = M.boss.getHealth();
            M.blow(10);
            return M.was - M.boss.getHealth() > 6 && M.was - M.boss.getHealth() < 10.1;
        });
        M.step("it goes under, and nothing reaches it there", 90, () -> {
            fresh(M.d(0, 13));
            M.make("bore");
        }, () -> {
            if (!M.during("bore", 1) || M.boss.stageTicks() < 6) return false;
            M.was = M.boss.getHealth();
            M.blow(10);
            return M.boss.under() && !M.boss.isPickable() && M.boss.getHealth() == M.was && M.boss.body.now.head.y < M.centre.getY();
        });
        M.step("and takes hold of you, and bites", 200, () -> {
            M.prey.setHealth(M.prey.getMaxHealth());
            M.count = 0;
        }, () -> {
            if (M.boss.caught() == M.prey.getId() && M.prey.getY() > M.centre.getY() + 1) M.count = 1;
            return M.count == 1 && M.prey.getHealth() < M.prey.getMaxHealth() - 9;
        });
        M.step("and then it throws you at the wall", 60, () -> { }, () -> M.boss.caught() < 0 && M.boss.doing("grab") && M.prey.getDeltaMovement().horizontalDistance() > 0.4);
        double[] eaten = new double[8];
        M.step("eaten: held where its mouth, its hitbox and everybody's eyes reach", 260, () -> {
            fresh(M.d(0, 8));
            M.make("bore");
            java.util.Arrays.fill(eaten, 0);
            eaten[4] = eaten[6] = 99;
        }, () -> {
            M.boss.feels(M.prey.position(), M.prey);
            M.prey.setHealth(M.prey.getMaxHealth());
            if (M.boss.caught() != M.prey.getId() || !M.during("grab", 1)) return eaten[0] > 25;
            int t = M.boss.stageTicks();
            if (t < 9 || t > 45) return false;
            var parts = M.boss.getParts();
            var box = M.prey.getBoundingBox();
            Vec3 eye = M.prey.getEyePosition(), way = M.prey.position().subtract(M.boss.position()).multiply(1, 0, 1).normalize(), roof = M.prey.position().add(0, 1.2, 0).add(way.scale(5.2)).add(way.z * 2, 2.3, -way.x * 2);
            double reach = 99;
            boolean mouth = false, seen = true;
            for (int i = 0; i < 6; i++) {
                var b = parts[i].getBoundingBox();
                if ((i == 3 || i == 4) && b.clip(roof, eye.add(0, 0.2, 0)).isPresent()) seen = false;
                double dx = Math.max(0, Math.max(b.minX - eye.x, eye.x - b.maxX)), dy = Math.max(0, Math.max(b.minY - eye.y, eye.y - b.maxY)), dz = Math.max(0, Math.max(b.minZ - eye.z, eye.z - b.maxZ));
                reach = Math.min(reach, Math.sqrt(dx * dx + dy * dy + dz * dz));
                if ((i == 0 || i == 5) && b.intersects(box)) mouth = true;
                if (i < 3 && b.clip(roof, eye.add(0, 0.2, 0)).isPresent()) seen = false;
            }
            eaten[0]++;
            if (reach < 2.8) eaten[1]++;
            if (seen) eaten[2]++;
            if (t % 12 <= 1 || t % 12 == 11) {
                eaten[3]++;
                if (mouth) eaten[5]++;
            }
            eaten[4] = Math.min(eaten[4], M.prey.getY() - M.centre.getY());
            eaten[6] = Math.min(eaten[6], eye.distanceTo(M.boss.body.now.nose()));
            eaten[7] = Math.max(eaten[7], M.prey.position().add(0, 0.63, 0).distanceTo(M.boss.body.now.hand[0].add(M.boss.body.now.hand[1]).scale(0.5)));
            return false;
        });
        M.step("eaten: measured", 1, () -> { }, () -> {
            String all = String.format("%.0f ticks: its hitbox in reach %.0f, seen by the eye that comes down %.0f; at the bite %.0f of %.0f ticks its mouth touches them; at least %.2f blocks up, eyes at least %.2f from its nose, at most %.2f from the middle of its hands", eaten[0], eaten[1], eaten[2], eaten[5], eaten[3], eaten[4], eaten[6], eaten[7]);
            SelfTest.check("dire mole: eaten: one can always hit back", eaten[1] == eaten[0], all);
            SelfTest.check("dire mole: eaten: the eye that comes down sees them", eaten[2] >= eaten[0] * 0.8, all);
            SelfTest.check("dire mole: eaten: its mouth reaches them at every bite", eaten[5] >= eaten[3] * 0.65 && eaten[3] > 0, all);
            return true;
        });
        M.step("without the dark overhead you keep your own eyes", 160, () -> {
            fresh(M.d(0, 12));
            M.make("bore");
        }, () -> {
            M.boss.feels(M.prey.position(), M.prey);
            if (M.boss.spied() != -1) SelfTest.check("dire mole: looked at from the roof", false, "");
            return M.boss.doing("grab") && M.boss.spied() == -1;
        });
        // who keeps going the way they went is caught; who turns round when the mark shows is not
        for (int way = 0; way < 3; way++) {
            int w = way;
            Vec3[] go = new Vec3[2];
            M.step(new String[]{"running on in a straight line does not get you out of its hands", "nor does walking off to the side when the mark shows", "turning back and running does"}[way], 260, () -> {
                fresh(M.d(0, 9));
                M.place(0, 0, 0);
                M.make("bore");
                go[0] = M.d(0, 9);
                go[1] = w == 1 ? Vec3.ZERO : new Vec3(0.26, 0, 0);
                M.count = 0;
            }, () -> {
                M.prey.setHealth(M.prey.getMaxHealth());
                if (M.boss.doing("grab") && M.boss.stage() == BossMove.Stage.WINDUP && M.boss.stageTicks() == 7) go[1] = w == 0 ? go[1] : w == 1 ? new Vec3(0.2, 0, 0) : go[1].scale(-1);
                if (M.boss.caught() < 0 && !M.during("grab", 1)) {
                    Vec3 to = go[0].add(go[1]);
                    if (to.subtract(M.d(0, 0)).horizontalDistance() > 17) go[1] = new Vec3(-go[1].x, 0, -go[1].z);
                    go[0] = go[0].add(go[1]);
                    M.bait(go[0]);
                }
                if (!M.during("grab", 1)) return false;
                M.boss.feels(M.prey.position(), M.prey);
                if (M.boss.stageTicks() < 2) return false;
                boolean has = M.boss.caught() == M.prey.getId();
                M.boss.endMove();
                SelfTest.check("dire mole: " + (w == 2 ? "one can get out of it" : "one is caught"), has == (w < 2), "way " + w + ", at " + M.prey.position().subtract(M.boss.position()));
                return true;
            });
        }
        M.step("it slows whoever its fingers touch, and does not go by", 200, () -> {
            fresh(M.d(0, 12));
            M.make("bore");
            M.count = 0;
        }, () -> {
            M.boss.feels(M.prey.position(), M.prey);
            if (M.prey.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN)) M.count = 1;
            return M.boss.caught() == M.prey.getId() && M.count == 1;
        });
        M.step("no shield keeps its hands off", 200, () -> {
            fresh(M.d(0, 8));
            M.make("bore");
        }, () -> {
            M.boss.feels(M.prey.position(), M.prey);
            if (M.boss.caught() < 0) SelfTest.shield(M.prey, M.boss.position());
            return M.boss.caught() == M.prey.getId() && !M.prey.isUsingItem();
        });
        M.step("throws off whoever crowds it, and it does not hurt", 40, () -> {
            fresh(M.d(0, 4));
            M.make("cuff");
        }, () -> M.during("cuff", 1) && M.prey.getDeltaMovement().horizontalDistance() > 0.45 && !Fight.hurt(M.prey));
        M.step("the floor goes round it, and hits", 200, () -> {
            fresh(M.d(0, 9));
            M.make("maelstrom");
        }, () -> M.boss.doing("maelstrom") && Fight.hurt(M.prey));
        double[] hang = new double[6];
        M.step("it pulls them up under its hands and lets them loose together", 90, () -> {
            fresh(M.d(0, 12));
            M.boss.endMove();
            M.boss.face((float) IGoByJake.quicreate.boss.body.Gait.yawOf(M.d(0, 12).subtract(M.boss.position())));
            M.make("call");
            java.util.Arrays.fill(hang, 0);
        }, () -> {
            var all = flock();
            if (M.during("call", 1) && M.boss.stageTicks() > 2 && M.boss.stageTicks() < 25) {
                hang[0] = Math.max(hang[0], all.size());
                if (all.size() < hang[0] || !all.stream().allMatch(net.minecraft.world.entity.Mob::isNoAi)) hang[1]++;
                for (var m : all) hang[2] = Math.max(hang[2], m.getY() - M.boss.middle().y);
                for (var m : all) hang[3] = Math.max(hang[3], m.position().subtract(M.boss.position()).horizontalDistance());
            }
            if (M.boss.doing("call")) {
                if (M.boss.stageTicks() < 5 || all.stream().anyMatch(net.minecraft.world.entity.Mob::isNoAi)) hang[5] = SelfTest.waited;
                return false;
            }
            for (var m : all) hang[4] = Math.max(hang[4], M.d(0, 0).distanceTo(m.position()));
            double off = all.stream().mapToDouble(m -> m.position().distanceTo(M.prey.position())).max().orElse(99);
            SelfTest.check("dire mole: on its strings", hang[0] >= 2 && hang[1] == 0 && hang[2] > 0.5 && hang[2] < 1.2 && hang[3] < 7 && all.size() == hang[0] && all.stream().noneMatch(m -> m.isNoAi() || m.noPhysics) && off < 6.5,
                String.format("%.0f of them, %.0f ticks wrong, %.1f high, %.1f from it at most, afterwards %d, the farthest %.1f from the prey", hang[0], hang[1], hang[2], hang[3], all.size(), off));
            return true;
        });
        M.step("and if it is broken off, none is left hanging", 60, () -> {
            fresh(M.d(0, 12));
            M.boss.endMove();
            M.make("call");
            M.count = 0;
        }, () -> {
            if (M.count == 0) {
                if (!M.during("call", 1) || M.boss.stageTicks() < 5) return false;
                M.count = flock().size();
                M.boss.endMove();
                return false;
            }
            return flock().size() == M.count && flock().stream().noneMatch(m -> m.isNoAi() || m.noPhysics || m.getY() < M.boss.middle().y - 0.3);
        });
        M.step("they come up and kneel, and nobody gets near", 90, () -> {
            fresh(M.d(0, 4));
            flock().forEach(net.minecraft.world.entity.Entity::discard);
            M.boss.endMove();
            M.make("rite");
            M.count = 0;
        }, () -> {
            M.count = Math.max(M.count, flock().size());
            return M.during("rite", 1) && M.boss.stageTicks() > 10 && M.count == 3 && flock().stream().allMatch(net.minecraft.world.entity.Mob::isNoAi) && M.prey.position().distanceTo(M.d(0, 4)) > 2;
        });
        M.step("kill them in time and nothing comes of it", 40, () -> flock().forEach(net.minecraft.world.entity.LivingEntity::kill), () -> !M.boss.doing("rite") && !M.boss.clouded() && !M.boss.sees());
        M.step("or else the dark comes down, and they get up", 160, () -> {
            fresh(M.d(0, 14));
            M.boss.endMove();
            M.make("rite");
        }, () -> M.boss.clouded() && M.boss.sees() && M.boss.marked() == M.prey && !M.boss.doing("rite") && flock().size() == 3 && flock().stream().noneMatch(net.minecraft.world.entity.Mob::isNoAi));
        M.step("the eye of the storm hangs in the middle, not over the mole", 60, () -> { }, () -> {
            if (M.boss.move() != null) M.boss.endMove();
            return SelfTest.waited > 40 && M.boss.eye().distanceTo(M.d(0, 0).add(0, 9.6, 0)) < 0.6;
        });
        M.step("something swims out of the storm, goes for you and blinds you for a second", 400, () -> M.bait(M.d(0, 12)), () -> {
            var blind = M.prey.getEffect(net.minecraft.world.effect.MobEffects.BLINDNESS);
            M.prey.setHealth(M.prey.getMaxHealth());
            M.bait(M.d(0, 12));
            if (M.boss.move() != null) M.boss.endMove();
            return blind != null && blind.getDuration() <= 20;
        });
        M.step("the storm up and its eye open, it knows where you are, whatever you do", 120, () -> M.prey.setShiftKeyDown(true), () -> {
            M.bait(M.d(10 * Math.sin(SelfTest.waited * 0.05), 10 * Math.cos(SelfTest.waited * 0.05)));
            M.prey.setHealth(M.prey.getMaxHealth());
            if (M.boss.move() != null) M.boss.endMove();
            return SelfTest.waited > 100 && M.boss.sees() && M.boss.body.now.sniff > 0.6 && M.boss.prey().distanceTo(M.prey.position()) < 0.5;
        });
        M.step("a blow anywhere else leaves it open", 20, () -> {
            M.prey.setShiftKeyDown(false);
            M.place(0, 0, 0);
            M.bait(M.round(180, 4));
        }, () -> {
            if (M.boss.move() != null) M.boss.endMove();
            M.bait(M.round(180, 4));
            if (SelfTest.waited < 8) return false;                     // until its body is where it has been put
            M.blow(12);
            return M.boss.sees();
        });
        M.step("with its eye on you and the dark overhead you are looked at from the roof", 120, () -> {
            M.boss.endMove();
            M.make("bore");
        }, () -> M.during("bore", 1) && M.boss.spied() == M.prey.getId() && M.boss.eyeInRoof().y > M.centre.getY() + 10);
        M.step("and not any longer than that", 260, () -> { }, () -> !M.boss.doing("bore") && !M.boss.doing("grab") && M.boss.spied() == -1);
        M.step("a blow to the eye in its star shuts that and stuns it, and leaves the storm where it is", 40, () -> M.place(0, 0, 0), () -> {
            if (M.boss.move() != null && !M.boss.doing("stunned")) M.boss.endMove();
            Vec3 n = M.boss.nose();
            M.bait(n.add(1.2, -M.prey.getEyeHeight(), 0));
            if (M.boss.sees()) M.blow(12);
            return !M.boss.sees() && M.boss.doing("stunned") && M.boss.clouded();
        });
        M.step("a blow to the eye of the storm ends the storm, and the mole goes on", 60, () -> M.boss.endMove(), () -> {
            if (M.boss.move() != null) M.boss.endMove();
            if (SelfTest.waited < 20) return false;
            Vec3 n = M.boss.eye();
            M.bait(n.add(1.2, -M.prey.getEyeHeight(), 0));
            M.blow(12);
            return !M.boss.clouded() && !M.boss.doing("stunned") && M.boss.roams();
        });
        double[] quick = new double[3];
        M.step("after the second time it goes about three times as fast", 200, () -> {
            M.boss.endMove();
            M.place(0, 0, 0);
        }, () -> {
            if (M.boss.move() != null) M.boss.endMove();
            M.bait(M.d(12 * Math.cos(SelfTest.waited * 0.03), 12 * Math.sin(SelfTest.waited * 0.03)));
            int now = SelfTest.waited < 90 ? 0 : 1;
            if (SelfTest.waited == 90) for (int i = 0; i < 2; i++) try {
                var clears = DireMole.class.getDeclaredMethod("clears");
                clears.setAccessible(true);
                clears.invoke(M.boss);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
            if (SelfTest.waited % 90 > 30) quick[now] += M.boss.position().subtract(M.boss.xo, M.boss.yo, M.boss.zo).horizontalDistance() / 59;       // on the whole: one single tick can still be the end of something else
            if (SelfTest.waited < 180) return false;
            SelfTest.check("dire mole: its last stage", quick[1] > quick[0] * 2.3, String.format("%.2f blocks a tick, %.2f before", quick[1], quick[0]));
            return true;
        });
        M.step("(back to the start)", 0, () -> {
            M.boss.setHealth(M.boss.getMaxHealth());
            M.boss.setPhase(0);
        }, () -> true);
        M.everyMove(Set.of("wake", "death"), M.d(3, 7), 4600);
        M.brokenOff(Set.of("wake", "death"), M.d(3, 7), 9200);
        M.dies(60, 3, 26, 1200, null, () -> M.around(Shot.class).isEmpty() && flock().isEmpty());
        M.chooses(2600, 9, 8, 80);
        M.settles(() -> flock().isEmpty(), 2);
    }
}
