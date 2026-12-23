package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.block.BoneGateBlock;
import IGoByJake.forlornfossil.fossil.FacePiece;
import IGoByJake.forlornfossil.fossil.FossilBoss;
import IGoByJake.forlornfossil.fossil.HerdBeast;
import IGoByJake.forlornfossil.world.Arenas;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

/** Build-only: the Forlorn Fossil. */
public final class FossilTest {
    public static final Fight<FossilBoss> F = new Fight<>("fossil", FossilBoss.class, Arenas.BONEYARD, 1608);

    private FossilTest() {
    }

    private static boolean open() {
        return SelfTest.level.getBlockState(F.centre.offset(0, 2, 27)).getValue(BoneGateBlock.OPEN);
    }

    /** Rock gone from the walls, from the floor up to six high. */
    private static int gone() {
        int n = 0;
        for (int x = -30; x <= 30; x++) for (int z = -30; z <= 30; z++) for (int y = 0; y < 7; y++) {
            var s = F.arena.at(x, y, z);
            if (s != null && !s.isAir() && !s.is(ForlornFossil.BONE_GATE.get()) && SelfTest.level.getBlockState(F.centre.offset(x, y, z)).isAir()) n++;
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
        F.builds("boneyard");
        F.generates("boneyard");
        F.step("a heap of bones, and it stays one while you keep back", 30, () -> F.bait(F.d(0, 16)), () -> SelfTest.waited == 29 && F.boss.asleep() && F.boss.loose(0) > 0.95 && open());
        F.step("comes together when you come close, and the gate falls", 5, () -> F.bait(F.d(2, 7)), () -> F.boss.doing("wake") && !open());
        F.step("stands up", 130, () -> { }, () -> F.boss.move() == null && F.boss.loose(0) < 0.05 && F.boss.gait.now.chest.y > F.centre.getY() + 2.2);
        F.step("with its face on, blows glance off", 0, () -> F.bait(F.round(180, 5)), () -> {
            F.boss.endMove();
            return !F.blow(50) && F.boss.getHealth() == F.boss.getMaxHealth();
        });
        for (int i = 1; i <= 3; i++) {
            int wall = i;
            String move = i == 1 ? "bite" : i == 2 ? "bellow" : "breath";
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
                return gone() > 40 * wall && Math.abs(F.boss.getHealth() - F.boss.getMaxHealth() * (1 - 0.15F * wall)) < 14;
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
        F.step("the third wall takes its face: five shards stand round the room", 160, () -> F.bait(F.d(0, 9)), () -> !F.boss.hasFace() && F.boss.phaseIndex() == 1 && F.around(FacePiece.class).stream().filter(FacePiece::stands).count() == 5);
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
            return back > 3 && amber > back * 1.6;
        });
        F.step("calls the herd out of the walls", 90, () -> {
            F.place(0, 0, 0);
            F.bait(F.d(0, 8));
            F.make("stampede");
        }, () -> F.around(HerdBeast.class).size() >= 2);
        F.step("one of the herd shatters on a shard of its face", 200, () -> { }, () -> F.around(FacePiece.class).stream().anyMatch(p -> p.cracks() > 0) || F.around(FacePiece.class).size() < 5 || SelfTest.waited > 190 && F.boss.move() == null);
        F.step("tears a shard out of the ground and throws it", 160, () -> {
            F.count = F.around(FacePiece.class).size();
            F.place(0, 0, 0);
            F.bait(F.d(0, -9));
            F.make("fling");
        }, () -> F.around(FacePiece.class).size() < F.count);
        F.step("tosses you, high", 60, () -> {
            F.place(0, 0, 0);
            F.prey.setNoAi(false);
            F.bait(F.d(0, 5));
            F.make("flip");
            F.count = 0;
        }, () -> F.prey.getY() > F.centre.getY() + 4);
        F.step("(put the prey back)", 0, () -> {
            F.prey.setNoAi(true);
            F.bait(F.d(0, 7));
        }, () -> true);
        F.everyMove(Set.of("wake", "death", "shatter"), F.d(3, 7), 4200);
        F.footing(8, 14);
        F.step("the last fifth: it hurries", 600, () -> { }, () -> {
            F.bait(F.round(180, 5));
            F.blow(24);
            return F.boss.phaseIndex() == 2;
        });
        F.dies(180, 5, 24, 700, ForlornFossil.HERD_HORN.get(), () -> gone() == 0 && open() && F.around(FacePiece.class).isEmpty());
        F.chooses(2400, 9, 14, 90);
        F.step("the walls it has broken so far", 0, () -> { }, () -> {
            check("fossil: walls", true, F.boss.cracks() + " cracks, " + gone() + " blocks gone, face " + F.boss.hasFace());
            return true;
        });
        F.settles(() -> F.boss.hasFace() && F.boss.cracks() == 0 && gone() == 0 && open());
    }

    private static void check(String name, boolean ok, String detail) {
        SelfTest.check(name, ok, detail);
    }
}
