package IGoByJake.forlornfossil;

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
        M.place(0, 0, 0);
        M.bait(prey);
        M.boss.feels(prey, M.prey);
        M.boss.setHealth(M.boss.getMaxHealth());
        if (M.boss.phaseIndex() != 0) M.boss.setPhase(0);
        Fight.set(DireMole.class, M.boss, "marked", null);           // it has nobody's scent any more
        M.boss.endMove();
        return true;
    }

    static void mole() {
        M.builds("sunken_shrine");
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
        M.step("there is only the eye in its star, and nothing in the air", 60, () -> { }, () -> M.boss.nose().distanceTo(M.boss.body.now.head) < 3 && !M.boss.clouded());
        M.step("a blow anywhere else leaves it that", 0, () -> {
            M.place(0, 0, 0);
            M.bait(M.round(180, 4));
        }, () -> {
            M.blow(12);
            return M.boss.scented();
        });
        M.step("a blow to the eye ends it", 20, () -> { }, () -> {
            Vec3 n = M.boss.nose();
            M.bait(n.add(1.2, -M.prey.getEyeHeight(), 0));
            M.blow(12);
            return !M.boss.scented() && M.boss.doing("stunned");
        });
        M.step("and it cannot smell for a good while", 60, () -> { }, () -> {
            M.bait(M.d(0, 12));
            if (M.boss.move() != null) M.boss.endMove();
            return SelfTest.waited > 50 && M.boss.numb() && !M.boss.doing("smell");
        });
        M.step("everyone has a colour of their own, always the same", 0, () -> { }, () -> {
            M.prey.setShiftKeyDown(false);
            return Scent.of(M.prey) == Scent.of(M.prey) && Scent.of(M.prey) != Scent.of(M.boss);
        });
        M.step("over on its hands", 60, () -> {
            fresh(M.d(0, 9));
            M.make("stunned");
        }, () -> M.during("stunned", 1) && M.boss.open() && M.boss.dizzy() != null);
        M.step("dazed it takes far more", 0, () -> M.bait(M.round(90, 4)), () -> {
            M.was = M.boss.getHealth();
            M.blow(10);
            return M.was - M.boss.getHealth() > 11;
        });
        M.step("it goes under, and nothing reaches it there", 90, () -> {
            fresh(M.d(0, 13));
            net.minecraft.world.entity.LivingEntity it = M.prey;
            Fight.set(DireMole.class, M.boss, "marked", it);      // it knows whom it is after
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
        M.step("without the dark overhead you keep your own eyes", 160, () -> {
            fresh(M.d(0, 12));
            net.minecraft.world.entity.LivingEntity p = M.prey;
            Fight.set(DireMole.class, M.boss, "marked", p);
            M.make("bore");
        }, () -> {
            if (M.boss.spied() != -1) SelfTest.check("dire mole: looked at from the roof", false, "");
            return M.boss.doing("grab") && M.boss.spied() == -1;
        });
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
        M.step("claps whoever hangs in the air down again", 60, () -> {
            fresh(M.d(0, 3.5));
            M.bait(M.d(0, 3.5).add(0, 3.6, 0));
            M.boss.feels(M.d(0, 3.5), M.prey);
            M.make("clap");
        }, () -> Fight.hurt(M.prey) && M.prey.getDeltaMovement().y < -0.8);
        M.step("but not whoever stands on the floor", 60, () -> {
            fresh(M.d(0, 3.5));
            M.make("clap");
        }, () -> {
            if (M.boss.doing("clap") && Fight.hurt(M.prey) && M.count != -7) SelfTest.check("dire mole: hurt on the floor", false, M.boss.stage() + " " + M.boss.stageTicks() + " " + M.prey.getHealth() + " " + M.prey.getLastDamageSource());
            if (Fight.hurt(M.prey)) M.count = -7;
            return M.during("clap", 2) && !Fight.hurt(M.prey);
        });
        M.step("throws off whoever crowds it, and it does not hurt", 40, () -> {
            fresh(M.d(0, 4));
            M.make("cuff");
        }, () -> M.during("cuff", 1) && M.prey.getDeltaMovement().horizontalDistance() > 0.45 && !Fight.hurt(M.prey));
        for (String magic : new String[]{"maelstrom"}) M.step("with the eye open: " + magic, 200, () -> {
            fresh(M.d(0, 9));
            Fight.set(DireMole.class, M.boss, "marked", M.prey);
            M.make(magic);
        }, () -> M.boss.doing(magic) && Fight.hurt(M.prey));
        M.step("they come up to fight for it", 80, () -> {
            fresh(M.d(0, 12));
            M.boss.endMove();
            M.make("call");
        }, () -> flock().size() >= 2 && flock().stream().noneMatch(net.minecraft.world.entity.Mob::isNoAi));
        M.step("they come up and kneel, and nobody gets near", 90, () -> {
            fresh(M.d(0, 4));
            flock().forEach(net.minecraft.world.entity.Entity::discard);
            M.boss.endMove();
            M.make("rite");
            M.count = 0;
        }, () -> {
            M.count = Math.max(M.count, flock().size());
            return M.during("rite", 1) && M.boss.stageTicks() > 10 && M.count == 3 && flock().stream().allMatch(net.minecraft.world.entity.Mob::isNoAi) && M.prey.getDeltaMovement().horizontalDistance() > 0.5;
        });
        M.step("kill them in time and nothing comes of it", 40, () -> flock().forEach(net.minecraft.world.entity.LivingEntity::kill), () -> !M.boss.doing("rite") && !M.boss.clouded());
        M.step("or else the dark comes down, and they get up", 160, () -> {
            fresh(M.d(0, 14));
            M.boss.endMove();
            M.make("rite");
        }, () -> M.boss.clouded() && !M.boss.doing("rite") && flock().size() == 3 && flock().stream().noneMatch(net.minecraft.world.entity.Mob::isNoAi));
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
        M.step("with your scent and the dark overhead you are looked at from the roof", 120, () -> {
            net.minecraft.world.entity.LivingEntity p = M.prey;
            Fight.set(DireMole.class, M.boss, "marked", p);
            M.boss.endMove();
            M.make("bore");
        }, () -> M.during("bore", 1) && M.boss.spied() == M.prey.getId() && M.boss.eyeInRoof().y > M.centre.getY() + 10);
        M.step("and not any longer than that", 260, () -> { }, () -> !M.boss.doing("bore") && !M.boss.doing("grab") && M.boss.spied() == -1);
        M.step("a blow to the nose leaves the storm where it is", 40, () -> M.place(0, 0, 0), () -> {
            if (M.boss.move() != null && !M.boss.doing("stunned")) M.boss.endMove();
            Vec3 n = M.boss.nose();
            M.bait(n.add(1.2, -M.prey.getEyeHeight(), 0));
            if (M.boss.scented()) M.blow(12);
            return !M.boss.scented() && M.boss.clouded();
        });
        M.step("a blow to the eye of the storm ends the storm, and the mole goes on", 60, () -> M.boss.endMove(), () -> {
            if (M.boss.move() != null) M.boss.endMove();
            if (SelfTest.waited < 20) return false;
            Vec3 n = M.boss.eye();
            M.bait(n.add(1.2, -M.prey.getEyeHeight(), 0));
            M.blow(12);
            return !M.boss.clouded() && !M.boss.doing("stunned") && M.boss.roams();
        });
        M.step("(back to the start)", 0, () -> {
            M.boss.setHealth(M.boss.getMaxHealth());
            M.boss.setPhase(0);
        }, () -> true);
        M.everyMove(Set.of("wake", "death"), M.d(3, 7), 4600);
        M.brokenOff(Set.of("wake", "death"), M.d(3, 7), 9200);
        M.dies(60, 3, 26, 1200, Fight.trophy("star_nose"), () -> M.around(Shot.class).isEmpty() && flock().isEmpty());
        M.chooses(2600, 9, 8, 80);
        M.settles(() -> flock().isEmpty(), 2);
    }
}
