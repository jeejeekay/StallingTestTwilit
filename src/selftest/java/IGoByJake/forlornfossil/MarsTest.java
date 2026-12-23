package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.block.DuskBellBlock;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.entity.Scent;
import IGoByJake.forlornfossil.entity.Shot;
import IGoByJake.forlornfossil.mars.DireMole;
import IGoByJake.forlornfossil.world.Arenas;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

/** Build-only: the bosses of Mars. */
public final class MarsTest {
    public static final Fight<DireMole> M = new Fight<>("dire mole", DireMole.class, Arenas.BELLS, 2808);
    private static double deepest;

    private MarsTest() {
    }

    private static BlockPos bell(boolean dull) {
        for (BlockPos p : BlockPos.betweenClosed(M.centre.offset(-18, 0, -18), M.centre.offset(18, 3, 18))) {
            var s = SelfTest.level.getBlockState(p);
            if (s.is(ForlornFossil.DUSK_BELL.get()) && s.getValue(DuskBellBlock.DULL) == dull) return p.immutable();
        }
        return null;
    }

    private static java.util.List<net.minecraft.world.entity.Mob> flock() {
        return SelfTest.level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, net.minecraft.world.phys.AABB.ofSize(M.d(0, 0), 60, 40, 60), e -> e.isAlive() && net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(e.getType()).getPath().equals("underzealot"));
    }

    private static boolean fresh(Vec3 prey) {
        M.around(Shot.class).forEach(net.minecraft.world.entity.Entity::discard);
        M.around(Field.class).forEach(net.minecraft.world.entity.Entity::discard);
        M.place(0, 0, 0);
        M.bait(prey);
        M.boss.feels(prey, M.prey);
        M.boss.setHealth(M.boss.getMaxHealth());
        return true;
    }

    static void mole() {
        M.builds("bell_cave");
        M.generates("bell_cave");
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
            SelfTest.check("dire mole: hands", true, M.count + " ticks in the ground of " + SelfTest.waited * 2);
            return M.count > 90 && M.count < 298;
        });
        M.step("in the silence it does not know where you are", 200, () -> fresh(M.d(5, 5)), () -> {
            M.bait(M.d(0, 12));
            if (M.boss.move() != null) M.boss.endMove();
            return M.boss.lost();
        });
        M.step("so it smells for you, and nobody hides from that", 160, () -> {
            M.prey.setShiftKeyDown(true);
            M.make("smell");
        }, () -> M.boss.doing("scent") && M.boss.marked() == M.prey);
        M.step("and what comes after goes to you", 60, () -> { }, () -> M.boss.move() != null && !M.boss.doing("scent") && !M.boss.doing("smell") && M.boss.prey().distanceTo(M.prey.position()) < 1);
        M.step("it keeps the scent, wherever you go", 200, () -> M.count = 0, () -> {
            M.bait(M.d(10 * Math.sin(SelfTest.waited * 0.05), 10 * Math.cos(SelfTest.waited * 0.05)));
            M.prey.setHealth(M.prey.getMaxHealth());
            if (M.boss.move() != null) M.boss.endMove();
            return SelfTest.waited > 150 && M.boss.scented() && !M.boss.lost() && M.boss.body.now.sniff > 0.6 && M.boss.prey().distanceTo(M.prey.position()) < 0.5;
        });
        M.step("a blow anywhere else leaves it that", 0, () -> {
            M.place(0, 0, 0);
            M.bait(M.round(180, 4));
        }, () -> {
            M.blow(12);
            return M.boss.scented();
        });
        M.step("a blow to the eye ends it", 20, () -> { }, () -> {
            Vec3 n = M.boss.body.now.nose();
            M.bait(n.add(M.boss.body.now.headWay.scale(1.2)).add(0, -M.prey.getEyeHeight(), 0));
            M.blow(12);
            return !M.boss.scented() && M.boss.doing("recoil");
        });
        M.step("and it cannot smell for a good while", 60, () -> { }, () -> {
            M.bait(M.d(0, 12));
            if (M.boss.move() != null && !M.boss.doing("recoil")) M.boss.endMove();
            return SelfTest.waited > 50 && M.boss.numb() && !M.boss.doing("smell");
        });
        M.step("everyone has a colour of their own, always the same", 0, () -> { }, () -> {
            M.prey.setShiftKeyDown(false);
            return Scent.of(M.prey) == Scent.of(M.prey) && Scent.of(M.prey) != Scent.of(M.boss);
        });
        M.step("a bell is only a noise while it is not smelling", 40, () -> {
            fresh(M.d(0, 9));
            M.boss.rung(bell(false));
        }, () -> !M.boss.open() && bell(true) == null && SelfTest.waited > 5);
        M.step("a bell while it smells undoes it", 60, () -> {
            fresh(M.d(0, 9));
            M.make("smell");
        }, () -> {
            if (M.during("smell", 1) && M.boss.stageTicks() == 5) DuskBellBlock.ring(SelfTest.level, bell(false));
            return M.during("stunned", 1) && M.boss.open() && bell(true) != null;
        });
        M.step("dazed it takes far more", 0, () -> M.bait(M.round(90, 4)), () -> {
            M.was = M.boss.getHealth();
            M.blow(10);
            return M.was - M.boss.getHealth() > 11;
        });
        M.step("the same bell has nothing left in it", 10, () -> {
            fresh(M.d(0, 9));
            M.make("smell");
            DuskBellBlock.ring(SelfTest.level, bell(true));
        }, () -> SelfTest.waited > 4 && M.boss.doing("smell"));
        M.step("it goes under, and nothing reaches it there", 90, () -> {
            fresh(M.d(0, 13));
            M.make("bore");
        }, () -> {
            if (!M.during("bore", 1) || M.boss.stageTicks() < 6) return false;
            M.was = M.boss.getHealth();
            M.blow(10);
            return M.boss.under() && !M.boss.isPickable() && M.boss.getHealth() == M.was && M.boss.body.now.head.y < M.centre.getY();
        });
        M.step("and comes up under you", 160, () -> M.prey.setHealth(M.prey.getMaxHealth()), () -> M.boss.doing("erupt") && Fight.hurt(M.prey));
        M.step("a bell while it tunnels brings it up dazed", 120, () -> {
            fresh(M.d(0, 14));
            M.make("bore");
        }, () -> {
            if (M.during("bore", 1) && M.boss.stageTicks() == 4) DuskBellBlock.ring(SelfTest.level, bell(false));
            return M.during("stunned", 1) && M.boss.stageTicks() > 8 && !M.boss.under();
        });
        M.step("throws earth, each lump somewhere else, and it stays lying", 120, () -> {
            fresh(M.d(0, 10));
            M.make("shovel");
            M.count = 0;
        }, () -> {
            M.count = Math.max(M.count, M.around(Shot.class).size());
            int lying = 0;
            for (BlockPos p : BlockPos.betweenClosed(M.centre.offset(-15, 0, -15), M.centre.offset(15, 0, 15))) if (SelfTest.level.getBlockState(p).is(Blocks.COARSE_DIRT)) lying++;
            return M.count >= 3 && lying >= 2;
        });
        M.step("heaves the floor at you", 90, () -> {
            fresh(M.d(0, 10));
            M.make("heave");
        }, () -> M.during("heave", 1) && Fight.hurt(M.prey) && M.prey.getDeltaMovement().y >= 0);
        M.step("but not if you are off the ground", 90, () -> {
            fresh(M.d(0, 10));
            M.bait(M.d(0, 10).add(0, 1.3, 0));
            M.boss.feels(M.d(0, 10), M.prey);
            M.make("heave");
        }, () -> M.during("heave", 2) && !Fight.hurt(M.prey));
        M.step("four heaps, and they all come up", 330, () -> {
            fresh(M.d(0, 8));
            M.boss.setPhase(1);
            M.boss.endMove();
            M.boss.feels(M.d(0, 8), M.prey);
            M.make("warrens");
            M.count = 0;
        }, () -> {
            M.count = Math.max(M.count, (int) M.around(Field.class).stream().filter(f -> f.kind() == Field.HEAP).count());
            return M.count == 3 && M.during("erupt", 1);
        });
        M.step("they come up and kneel, and it is answered", 200, () -> {
            fresh(M.d(0, 14));
            M.boss.endMove();
            M.make("rite");
            M.count = 0;
        }, () -> {
            M.count = Math.max(M.count, flock().size());
            if (M.boss.stageTicks() == 40 && M.during("rite", 1)) SelfTest.check("dire mole: they pray", flock().stream().allMatch(net.minecraft.world.entity.Mob::isNoAi), M.count + " of them");
            return M.during("rite", 1) && M.boss.stageTicks() > 60 && M.count == 4 && Fight.hurt(M.prey);
        });
        M.step("kill them and it is alone with you", 40, () -> flock().forEach(net.minecraft.world.entity.LivingEntity::kill), () -> M.during("stunned", 1) && M.boss.open() && !M.boss.scented());
        M.step("a bell ends it too, and they are gone", 200, () -> {
            fresh(M.d(0, 14));
            M.boss.endMove();
            M.make("rite");
        }, () -> {
            if (M.during("rite", 1) && M.boss.stageTicks() == 30) DuskBellBlock.ring(SelfTest.level, bell(false));
            return M.during("stunned", 1) && flock().isEmpty();
        });
        M.step("(back to the start)", 0, () -> {
            M.boss.setHealth(M.boss.getMaxHealth());
            M.boss.setPhase(0);
        }, () -> true);
        M.everyMove(Set.of("wake", "death"), M.d(3, 7), 4600);
        M.dies(60, 3, 26, 1200, Fight.trophy("star_nose"), () -> M.around(Shot.class).isEmpty() && bell(true) == null && flock().isEmpty());
        M.chooses(2600, 9, 8, 80);
        M.settles(() -> bell(true) == null, 2);
    }
}
