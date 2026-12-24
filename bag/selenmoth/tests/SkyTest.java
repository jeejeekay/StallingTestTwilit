package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.block.MothLampBlock;
import IGoByJake.forlornfossil.entity.Critter;
import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.entity.Shot;
import IGoByJake.forlornfossil.moon.Selenmoth;
import IGoByJake.forlornfossil.world.Arenas;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

/** Build-only: the Moon's moth. */
public final class SkyTest {
    public static final Fight<Selenmoth> M = new Fight<>("selenmoth", Selenmoth.class, Arenas.GARDEN, 3208);

    private SkyTest() {
    }

    private static void light(boolean on) {
        MothLampBlock.light(SelfTest.level, M.boss.lamp(), on);
    }

    /** Is the eighth step gone? */
    private static boolean bitten() {
        return SelfTest.level.getBlockState(net.minecraft.core.BlockPos.containing(M.boss.step(8.2).subtract(0, 0.7, 0))).isAir();
    }

    static void selenmoth() {
        M.builds("lamp_garden");
        M.generates("lamp_garden");
        M.step("the stair can be walked, half a block at a time, from the grass to the lamp", 0, () -> { }, () -> {
            double y = M.centre.getY();
            for (double s = -0.4; s <= 21.8; s += 0.05) {
                Vec3 at = M.boss.step(s);
                double floor = M.boss.ground(at.x, at.z, y + 0.1);
                if (floor - y > 0.6 || floor < y - 0.6) {
                    SelfTest.check("selenmoth: step " + s, false, at + " " + floor + " after " + y);
                    return false;
                }
                y = floor;
            }
            return y > M.centre.getY() + 21.4 && SelfTest.level.getBlockState(M.boss.lamp()).is(ForlornFossil.MOTH_LAMP.get());
        });
        M.step("wakes and takes off", 160, () -> M.bait(M.d(2, 11)), () -> !M.boss.asleep() && M.boss.move() == null && M.boss.aloft());
        M.step("knows who is on the stairs, and where", 0, () -> { }, () -> {
            Vec3 at = M.boss.step(7);
            M.bait(at);
            boolean on = M.boss.climber() == 7;
            M.bait(M.d(0, 14));
            return on && M.boss.climber() == -1;
        });
        M.step("the lamp brings her to the top of the spire", 300, () -> light(true), () -> {
            M.bait(M.d(0, 14));
            if (M.boss.move() != null) M.boss.endMove();
            return M.boss.drinks() && M.boss.position().distanceTo(Vec3.atBottomCenterOf(M.boss.lamp())) < 5;
        });
        M.step("put it out under her and she is helpless", 60, () -> M.count = 0, () -> {
            M.bait(M.d(0, 14));
            if (++M.count == 30) light(false);
            return M.during("daze", 1) && M.boss.open();
        });
        M.step("then she takes half as much again", 0, () -> { }, () -> {
            M.was = M.boss.getHealth();
            M.blow(10);
            return M.was - M.boss.getHealth() > 12;
        });
        M.step("the lamp is cold for a while", 0, () -> { }, () -> M.boss.cold());
        M.step("orbs come round in an arc", 80, () -> {
            M.boss.endMove();
            M.bait(M.d(0, 14));
            M.make("motes");
        }, () -> M.around(Shot.class).stream().filter(s -> s.kind() == Shot.Kind.MOTE).count() >= 2);
        for (String how : new String[]{"beams", "eclipse", "strafe", "lattice", "moons"}) M.step("light: " + how, 170, () -> {
            M.boss.endMove();
            M.boss.moveTo(M.d(3, 13).add(0, 7, 0));
            M.bait(M.d(0, 15));
            M.make(how);
        }, () -> {
            M.prey.setPos(M.d(0, 15));
            return Fight.hurt(M.prey) && !M.around(IGoByJake.forlornfossil.entity.Ray.class).isEmpty();
        });
        M.step("the crag stops it", 60, () -> {
            M.boss.endMove();
            M.boss.moveTo(M.d(0, -13).add(0, 4, 0));
            M.bait(M.d(0, 9));
            M.make("beams");
            M.count = 0;
        }, () -> {
            M.boss.setPos(M.d(0, -13).add(0, 4, 0));
            M.prey.setPos(M.d(0, 9));
            return ++M.count > 50 && !Fight.hurt(M.prey);
        });
        M.step("and her wings send you away", 40, () -> {
            M.boss.endMove();
            M.boss.moveTo(M.d(0, 13).add(0, 0.5, 0));
            M.bait(M.d(0, 16));
            M.make("flick");
        }, () -> M.during("flick", 1) && M.prey.getDeltaMovement().horizontalDistance() > 0.9 && !Fight.hurt(M.prey));
        M.step("takes a bite out of the stairs above you", 90, () -> {
            M.boss.endMove();
            M.bait(M.boss.step(5));
            M.make("gnaw");
        }, () -> {
            M.prey.setPos(M.boss.step(5));
            return bitten();
        });
        M.step("which grows back", 460, () -> M.bait(M.d(0, 14)), () -> {
            M.prey.setHealth(M.prey.getMaxHealth());
            return !bitten();
        });
        M.step("lays eggs about the garden", 140, () -> {
            M.boss.endMove();
            M.make("lay");
        }, () -> M.boss.props(Prop.Kind.EGG).size() >= 4);
        M.step("an arrow breaks one, and nothing comes out", 40, () -> {
            M.boss.endMove();
            Prop egg = M.boss.props(Prop.Kind.EGG).get(M.boss.props(Prop.Kind.EGG).size() - 1);
            M.count = M.boss.props(Prop.Kind.EGG).size();
            Vec3 out = egg.position().subtract(M.d(0, 0)).multiply(1, 0, 1).normalize(), from = egg.position().add(out.scale(2.2)).add(0, 0.4, 0);
            Arrow a = new Arrow(SelfTest.level, from.x, from.y, from.z);
            a.setOwner(M.prey);
            a.setNoGravity(true);
            a.setDeltaMovement(out.scale(-1.6));
            SelfTest.level.addFreshEntity(a);
        }, () -> M.boss.props(Prop.Kind.EGG).size() < M.count && M.around(Critter.class).isEmpty());
        M.step("left alone each hatches one", 420, () -> M.count = M.boss.props(Prop.Kind.EGG).size(), () -> {
            if (M.boss.move() != null) M.boss.endMove();
            return M.boss.props(Prop.Kind.EGG).isEmpty() && M.around(Critter.class).size() >= Math.max(1, M.count - 1);
        });
        M.everyMove(Set.of("wake", "death"), M.d(3, 11), 4600);
        M.dies(60, 3, 30, 1200, Fight.trophy("moonlit_antenna"), () -> M.around(Prop.class).isEmpty() && M.around(Critter.class).isEmpty());
        M.chooses(2000, 5, 4, 80);
        M.step("on the stairs she has other things to do", 2600, () -> {
            M.boss.setHealth(M.boss.getMaxHealth());
            M.moves.clear();
        }, () -> {
            M.bait(M.boss.step(7));
            return M.moves.contains("rake") && M.moves.contains("gust") && M.moves.contains("gnaw");
        });
        M.settles(() -> !M.boss.lit() && !M.boss.cold(), 15);
    }
}
