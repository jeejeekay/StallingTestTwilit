package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.boss.fossil.FacePiece;
import IGoByJake.quicreate.boss.fossil.FossilBoss;
import IGoByJake.quicreate.boss.world.Arenas;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

/** Build-only: the Captive Fossil. */
public final class FossilTest {
    public static final Fight<FossilBoss> F = new Fight<>("fossil", FossilBoss.class, Arenas.BONEYARD, 1608);

    private FossilTest() {
    }

    /** No way out to the south any more: rock where the door was. */
    private static boolean walled() {
        for (int x = -2; x <= 2; x++) for (int y = 0; y < 6; y++) for (int z = 25; z < 30; z++) if (F.arena.at(x, y, z) == null || F.arena.at(x, y, z).isAir()) return false;
        return true;
    }

    /** Rock gone from the walls, from the floor up to six high. */
    private static int gone() {
        int n = 0;
        for (int x = -30; x <= 30; x++) for (int z = -30; z <= 30; z++) for (int y = 0; y < 7; y++) {
            var s = F.arena.at(x, y, z);
            if (s != null && !s.isAir() && SelfTest.level.getBlockState(F.centre.offset(x, y, z)).isAir()) n++;
        }
        return n;
    }

    /** Choke it with an arrow from in front, straight at the amber. */
    private static void shoot() {
        Vec3 t = F.boss.throat(), from = t.add(F.boss.gait.now.headWay.multiply(1, 0, 1).normalize().scale(5));
        Arrow a = new Arrow(SelfTest.level, from.x, from.y, from.z);
        a.setOwner(F.prey);
        a.setNoGravity(true);
        a.setDeltaMovement(t.subtract(from).normalize().scale(2.2));
        SelfTest.level.addFreshEntity(a);
    }

    static void steps() {
        F.builds();
        F.sleeps();
        F.generates("boneyard");
        F.step("a heap of bones, and it stays one while you keep back", 30, () -> F.bait(F.d(0, 16)), () -> SelfTest.waited == 29 && F.boss.asleep() && F.boss.loose(0) > 0.95 && walled());
        F.step("comes together when you come close, and there is no door", 5, () -> F.bait(F.d(2, 7)), () -> F.boss.doing("wake") && walled());
        F.step("stands up", 130, () -> { }, () -> F.boss.move() == null && F.boss.loose(0) < 0.05 && F.boss.gait.now.chest.y > F.centre.getY() + 2.2);
        F.step("with its face on, a blow does half and an arrow nothing", 0, () -> F.bait(F.round(180, 5)), () -> {
            F.boss.endMove();
            F.blow(20);
            float left = F.boss.getMaxHealth() - F.boss.getHealth();
            F.boss.setHealth(F.boss.getMaxHealth());
            Arrow a = new Arrow(SelfTest.level, F.boss.getX(), F.boss.getY() + 2, F.boss.getZ() - 3);
            a.setOwner(F.prey);
            F.boss.invulnerableTime = 0;
            boolean shot = F.boss.hurt(SelfTest.level.damageSources().arrow(a, F.prey), 10);
            check("fossil: through its armour", true, left + " of 20, arrow " + shot);
            return left > 3 && left < 13 && !shot && F.boss.getHealth() == F.boss.getMaxHealth();
        });
        for (int i = 1; i <= 2; i++) {
            int wall = i;
            String move = i == 1 ? "bite" : "bellow";
            F.step(move + " opens its mouth on the amber", 60, () -> {
                F.place(0, 0, wall * 90 - 60);
                F.bait(F.round(0, 7));
                F.make(move);
            }, () -> F.boss.gapes());
            F.step(i == 2 ? "a sword stroke at the amber makes it bolt" : "an arrow in the amber makes it bolt (" + i + ")", 40, () -> {
                F.was = F.boss.getHealth();
                if (wall == 2) {
                    F.bait(F.boss.throat().add(F.boss.gait.now.headWay.scale(2.2)).multiply(1, 0, 1).add(0, F.centre.getY(), 0));
                    F.blow(6);
                } else shoot();
            }, () -> F.boss.doing("flinch") || F.boss.doing("rampage"));
            F.step("it breaks its face on a wall (" + i + ")", 260, () -> F.bait(F.d(0, 0)), () -> F.boss.cracks() == wall && F.boss.doing("crash"));
            F.step("and leaves a hole there (" + i + ")", 0, () -> { }, () -> {
                check("fossil: hole " + wall, true, gone() + " blocks, health " + F.boss.getHealth());
                return gone() > 40 * wall && Math.abs(F.boss.getHealth() - F.boss.getMaxHealth() * (1 - 0.14F * wall)) < 14;
            });
            F.step(wall == 1 ? "lying there it can be worn down a little" : "gets up again (" + i + ")", 160, () -> F.was = F.boss.getHealth(), () -> {
                if (wall == 1) {
                    F.bait(F.round(180, 4));
                    F.blow(8);
                    return F.boss.getHealth() < F.was;
                }
                return !F.boss.doing("crash");
            });
        }
        F.step("the second wall takes its face, in five pieces", 160, () -> F.bait(F.d(0, 9)), () -> F.around(FacePiece.class).size() == 5);
        F.step("which break where they come down", 60, () -> { }, () -> F.around(FacePiece.class).isEmpty() && !F.boss.hasFace());
        F.step("and it takes to the wall at a gallop, with the floor coming up in spikes", 200, () -> F.bait(F.d(0, 4)), () -> {
            F.bait(F.d(0, 4));
            return F.boss.phaseIndex() == 1 && F.during("gallop", 1) && F.boss.pace() > 0.6 && F.boss.position().subtract(F.d(0, 0)).horizontalDistance() > 14 && F.around(IGoByJake.quicreate.boss.entity.GroundSpike.class).size() > 20;
        });
        F.step("the middle is no place to stand", 60, () -> F.bait(F.d(0, 4)), () -> Fight.hurt(F.prey));
        F.step("out by the wall there are none, but there is it", 200, () -> F.bait(F.d(18.8, 0)), () -> {
            for (var spike : F.around(IGoByJake.quicreate.boss.entity.GroundSpike.class)) if (spike.position().subtract(F.d(0, 0)).horizontalDistance() > 17.6) return false;
            return Fight.hurt(F.prey) && F.boss.distanceTo(F.prey) < 6;
        });
        F.step("struck in the amber on the run, down it goes", 40, () -> { }, () -> {
            if (F.during("gallop", 1)) {
                F.bait(F.boss.throat().add(F.boss.gait.now.foreWay.scale(1.8)).multiply(1, 0, 1).add(0, F.boss.getY(), 0));
                F.blow(6);
            } else if (!F.boss.doing("tumble")) F.make("gallop");
            return F.boss.doing("tumble");
        });
        F.step("on its side, wide open", 40, () -> { }, () -> F.during("tumble", 1) && F.boss.open() && F.boss.gait.now.foreUp.y < 0.6);
        F.step("a pillar it runs into is gone, all of it", 200, () -> {
            F.place(0, 0, (float) IGoByJake.quicreate.boss.body.Gait.yawOf(new net.minecraft.world.phys.Vec3(9, 0, 9)));
            F.boss.breach(F.d(8, 1.5, 8));
        }, () -> {
            for (int y = 0; y < 15; y++) if (!SelfTest.level.getBlockState(F.centre.offset(9, y, 9)).isAir() && !SelfTest.level.getBlockState(F.centre.offset(9, y, 9)).is(net.minecraft.world.level.block.Blocks.LIGHT)) return false;
            return true;
        });
        F.step("now it bleeds, most of all at the amber", 200, () -> { }, () -> {
            if (F.boss.move() != null) return false;
            F.bait(F.round(180, 5));
            float a = F.boss.getHealth();
            F.blow(10);
            float back = a - F.boss.getHealth();
            F.bait(F.boss.throat().add(F.boss.gait.now.foreWay.scale(1.8)).multiply(1, 0, 1).add(0, F.boss.getY(), 0));
            a = F.boss.getHealth();
            F.blow(10);
            float amber = a - F.boss.getHealth();
            check("fossil: a blow of ten", true, "behind " + back + ", at the amber " + amber);
            return back > 3 && Math.abs(amber - back) < 1.5;
        });
        F.step("tosses you, high", 60, () -> {
            F.place(0, 0, 0);
            F.bait(F.d(0, 5));
            F.make("flip");
            F.count = 0;
        }, () -> {
            if (F.during("flip", 1)) F.prey.setNoAi(false);           // it stands still until the horns are under it
            return F.prey.getY() > F.centre.getY() + 4;
        });
        for (double pull : new double[]{1, 3.72076 / 9.807}) {
            double was = 3.72076 / 9.807;
            float[] had = new float[3];
            F.step(String.format("tosses you and has you in its jaws again before you land, where it pulls %.2f", pull), 160, () -> {
                SelfTest.pull = pull;
                F.prey.setNoAi(true);
                F.place(0, 0, 0);
                F.bait(F.d(0, 5));
                F.make("flip");
                F.count = 0;
                had[0] = 0;
                had[2] = 0;
            }, () -> {
                if (F.during("flip", 1)) F.prey.setNoAi(false);
                if (F.boss.doing("catch") && had[0] == 0) had[0] = F.prey.getHealth();
                if (had[0] > 0 && had[2] == 0) had[1]++;
                if (had[0] > 0 && F.prey.getHealth() < had[0] - 3 && !F.prey.onGround()) had[2] = had[0] - F.prey.getHealth();
                boolean over = had[0] > 0 && !F.boss.doing("catch");
                if (over || SelfTest.waited > 155) {
                    check("fossil: the catch, where it pulls " + String.format("%.2f", pull), had[2] > 0, String.format("%.0f ticks after the toss, for %.1f, at %.1f above the ground", had[1], had[2], F.prey.getY() - F.centre.getY()));
                    SelfTest.pull = was;
                }
                return over && had[2] > 0;
            });
        }
        F.step("(put the prey back)", 0, () -> {
            F.prey.setNoAi(true);
            F.bait(F.d(0, 7));
        }, () -> true);
        F.step("dives, and comes down as a heap of bones", 200, () -> {
            F.place(0, -10, 0);
            F.bait(F.d(0, 8));
            F.make("dive");
            F.count = 0;
        }, () -> {
            if (F.boss.getY() > F.centre.getY() + 4) F.count = 1;
            return F.count == 1 && F.boss.getY() < F.centre.getY() + 1 && F.boss.loose(0) > 0.6 && F.around(IGoByJake.quicreate.boss.entity.GroundSpike.class).size() > 6;
        });
        F.step("and jumps out of it, whole", 300, () -> { }, () -> !F.boss.doing("dive") && F.boss.loose(0) < 0.1);
        F.step("shrugs off whoever stands at it, and it does not hurt", 40, () -> {
            F.place(0, 0, 0);
            F.bait(F.round(120, 4));
            F.make("shrug");
        }, () -> F.during("shrug", 1) && F.prey.getDeltaMovement().horizontalDistance() > 0.45 && !Fight.hurt(F.prey));
        F.step("stamps, and the ring reaches you", 60, () -> {
            F.place(0, 0, 0);
            F.bait(F.d(0, 10));
            F.make("stamp");
        }, () -> {
            F.prey.setOnGround(true);
            return Fight.hurt(F.prey);
        });
        F.step("its breath throws you off, and bones come up where it passes", 100, () -> {
            F.place(0, 0, 0);
            F.bait(F.d(0, 8));
            F.make("breath");
        }, () -> Fight.hurt(F.prey) && F.around(IGoByJake.quicreate.boss.entity.GroundSpike.class).size() > 3);
        F.everyMove(Set.of("wake", "death", "shatter", "gallop"), F.d(3, 7), 3400);
        F.brokenOff(Set.of("wake", "death", "shatter", "gallop"), F.d(3, 7), 6800);
        F.footing(8, 14);
        F.step("the last third: it hurries", 600, () -> { }, () -> {
            F.bait(F.round(180, 5));
            F.blow(24);
            return F.boss.phaseIndex() == 2;
        });
        F.dies(180, 5, 24, 700, Fight.item("cataclysm:vitality_ankh"), () -> gone() == 0 && walled() && F.around(FacePiece.class).isEmpty());
        F.chooses(2400, 9, 14, 90);
        F.step("the walls it has broken so far", 0, () -> { }, () -> {
            check("fossil: walls", true, F.boss.cracks() + " cracks, " + gone() + " blocks gone, face " + F.boss.hasFace());
            return true;
        });
        F.settles(() -> F.boss.hasFace() && F.boss.cracks() == 0 && gone() == 0 && walled());
    }

    private static void check(String name, boolean ok, String detail) {
        SelfTest.check(name, ok, detail);
    }
}
