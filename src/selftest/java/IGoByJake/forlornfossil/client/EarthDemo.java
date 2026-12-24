package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.EarthTest;
import IGoByJake.forlornfossil.earth.Driftback;
import IGoByJake.forlornfossil.earth.Wreckhermit;
import net.minecraft.world.phys.Vec3;

/** Build-only: the bosses of the Earth's seas, for the camera. */
final class EarthDemo {
    private EarthDemo() {
    }

    static void driftback() {
        Stage<Driftback> s = new Stage<>("turtle", EarthTest.D);
        s.open(s.d(16, 14, 24), s.d(-20, 7, 22), s.d(-13, 6, 11), 8);
        Vec3 far = s.d(-22, 13, 20), mid = s.d(0, 2, 3);
        s.then("04_whole_0", 40, p -> Demo.look(p, s.d(22, 26, 30), s.d(0, 0, 0)));
        s.act("10_idle", 0, "", null, s.d(3, 0, 5), s.d(-14, 7, 4), s.d(2, 3, 14), 40, 24, 3);
        s.act("11_snap", 0, "snap", null, s.d(1, 0, 4), s.d(-12, 5, 0), s.d(1, 2.5, 7), 20, 5, 7);
        s.act("12_slam", 0, "slam", null, s.d(6, 0, 7), s.d(-9, 6, -4), s.d(4, 1, 5), 22, 7, 13);
        s.act("12_clap", 0, "clap", null, s.d(1, 0, 4), s.d(-8, 8, -8), s.d(0, 1, 4), 20, 5, 7);
        s.act("12_rake", 0, "rake", null, s.d(5, 0, 5), s.d(-8, 9, -6), s.d(4, 0.5, 5), 20, 6, 8);
        s.act("13_pound", 0, "pound", null, s.d(0, 0, -4), s.d(-11, 7, 5), s.d(0, 2, -5), 20, 5, 7);
        s.act("13_lash", 0, "lash", null, s.d(0, 0, -7), s.d(-6, 7, 9), s.d(0, 1, -11), 24, 6, 6);
        s.act("14_daze", 0, "daze", null, s.d(3, 0, -2), s.d(-7, 5, -5), s.d(0, 1.4, 5), 14, 9, 5);
        s.act("15_jet", 0, "jet", null, s.d(0, 0, 0), s.d(-11, 7, -7), s.d(0, 1, 7), 26, 5, 9);
        s.act("16_tide", 1, "tide", null, s.d(0, 0, -6.5), s.d(-15, 9, -9), mid, 40, 5, 10);
        s.act("16_flood", 1, "flood", null, s.d(3, 0, -4), s.d(-15, 7, -8), s.d(0, 4, 3), 50, 22, 4);
        s.act("17_roll", 1, "roll", null, s.d(0, 0, 2), far, mid, 50, 16, 4);
        s.act("19_drum", 2, "drum", null, s.d(0, 0, 0), s.d(-16, 12, -14), mid, 28, 12, 5);
        s.act("20_breach", 2, "breach", null, s.d(3, 0, 4), far, mid, 40, 10, 6);
        s.act("22_death", 2, "death", null, s.d(0, 0, 0), s.d(-11, 7, 0), s.d(1, 2, 9), 34, 24, 4);
    }

    static void wreckhermit() {
        Stage<Wreckhermit> s = new Stage<>("crab", EarthTest.W);
        s.open(s.d(4, 17, 27), s.d(-7, 3, 20), s.d(-6, 4, 8), 5);
        Vec3 mid = s.d(0, 2.2, 0);
        s.act("10_walk", 0, "", null, s.d(0, 0, 8), s.d(-9, 5, 11), mid, 30, 16, 4);
        s.act("11_pinch", 0, "pinch", null, s.d(0, 0, 6), s.d(-9, 5, 8), s.d(0, 1.6, 3), 12, 7, 12);
        s.act("11_bulwark", 0, "bulwark", null, s.d(0, 0, 7), s.d(-7, 4, 11), s.d(0, 1.6, 2), 26, 12, 7);
        s.act("12_broadside", 0, "broadside", null, s.d(0, 0, 10), s.d(-9, 6, 12), s.d(0, 2, 3), 24, 6, 7);
        s.act("13_mortar", 0, "mortar", null, s.d(0, 0, 11), s.d(-11, 7, 13), s.d(0, 3, 4), 30, 12, 5);
        s.act("14_scuttle", 0, "scuttle", null, s.d(12, 0, 0), s.d(6, 6, 14), s.d(5, 1.5, 0), 22, 6, 5);
        s.act("15_flick", 0, "flick", null, s.d(0, 0, 4), s.d(-7, 4, 8), mid, 5, 3, 3);
        s.act("15_tipped", 0, "tipped", null, s.d(0, 0, 9), s.d(-7, 4, 8), mid, 26, 12, 2);
        s.act("16_burrow", 0, "burrow", null, s.d(0, 0, 9), s.d(-9, 5, 11), s.d(0, 1, 4), 26, 12, 6);
        s.act("17_froth", 0, "froth", null, s.d(0, 0, 10), s.d(-8, 5, 10), s.d(0, 1.8, 3), 24, 14, 4);
        s.then("18_house_0", 24, p -> {
            s.boss.endMove();
            s.boss.setPhase(1);
            Demo.look(p, s.d(2, 8, 15), s.d(-6, 1, 3));
        });
        for (int i = 1; i < 6; i++) s.then("18_house_" + i, 18, p -> { });
        s.act("19_harpoon", -1, "harpoon", b -> {
            s.bait.setInvulnerable(false);
            s.bait.setHealth(s.bait.getMaxHealth());
        }, s.d(0, 0, 12), s.d(-9, 5, 11), s.d(0, 2.4, 5), 20, 3, 14);
        s.then("19_harpoon_z", 2, p -> s.bait.setInvulnerable(true));
        s.act("20_anchor", -1, "anchor", null, s.d(0, 0, 9), s.d(-11, 8, 12), s.d(0, 1.6, 0), 10, 3, 9);
        s.then("21_house2_0", 150, p -> {
            s.boss.endMove();
            s.boss.setPhase(2);
            Demo.look(p, s.d(6, 8, 9), s.d(-8, 1, -8));
        });
        s.act("22_lamp", -1, "lamp", null, s.d(6, 0, 8), s.d(-9, 11, 16), s.d(0, 2, 0), 46, 22, 4);
        s.act("23_horn", -1, "horn", null, s.d(0, 0, 8), s.d(-9, 6, 11), mid, 24, 8, 3);
        s.act("23_tower", -1, "tower", null, s.d(0, 0, 6), s.d(-10, 5, 8), s.d(0, 2, 2), 14, 4, 10);
        s.act("23_flares", -1, "flares", null, s.d(0, 0, 12), s.d(-11, 6, 14), s.d(0, 5, 4), 24, 8, 6);
        s.then("24_naked_0", 24, p -> {
            s.boss.endMove();
            s.boss.setPhase(3);
            Demo.look(p, s.d(-7, 5, 9), s.d(0, 1, 0));
        });
        s.act("25_frenzy", -1, "frenzy", null, s.d(0, 0, 6), s.d(-8, 4, 8), s.d(0, 1.2, 3), 18, 7, 5);
        s.act("26_boomerang", -1, "boomerang", null, s.d(0, 0, 11), s.d(-9, 7, 10), s.d(0, 1.4, 6), 28, 7, 7);
        s.act("26_crush", -1, "boomerang", b -> {
            s.bait.setInvulnerable(false);                         // the claw only shuts on what it can hurt
            s.bait.setHealth(s.bait.getMaxHealth());
        }, s.d(0, 0, 9), s.d(-7, 4, 10), s.d(0.5, 1.6, 4), 40, 3, 18);
        s.then("26_crush_z", 2, p -> s.bait.setInvulnerable(true));
        s.act("27_death", -1, "death", null, s.d(0, 0, 9), s.d(-6, 4, 7), s.d(0, 0.8, 0), 40, 26, 3);
    }

    /** Passing by, on a patch of sea of its own. */
    static void drifting() {
        Vec3[] at = new Vec3[1];
        Demo.shot("turtle_30_drifts_0", 120, p -> {
            var l = p.serverLevel();
            p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
            p.getAbilities().flying = true;
            p.onUpdateAbilities();
            int sea = l.getSeaLevel();
            at[0] = new Vec3(8.5, sea, 7008.5);
            for (int x = -40; x <= 40; x++) for (int z = -40; z <= 40; z++) for (int y = -9; y < 0; y++)
                l.setBlock(net.minecraft.core.BlockPos.containing(at[0].add(x, y, z)), (y == -9 || Math.max(Math.abs(x), Math.abs(z)) == 40 ? net.minecraft.world.level.block.Blocks.SAND : net.minecraft.world.level.block.Blocks.WATER).defaultBlockState(), 2 | 16);
            IGoByJake.forlornfossil.Fight.adrift(l, at[0], 40);
            Demo.look(p, at[0].add(-9, 5, 9), at[0].add(0, 0.5, 0));
        });
        Demo.shot("turtle_30_drifts_1", 30, p -> Demo.look(p, at[0].add(5, 2.2, 8), at[0].add(0, 0.6, 0)));
        Demo.shot("turtle_31_rises_0", 12, p -> {
            var t = p.serverLevel().getEntitiesOfClass(Driftback.class, new net.minecraft.world.phys.AABB(net.minecraft.core.BlockPos.containing(at[0])).inflate(40)).get(0);
            net.minecraft.world.entity.animal.IronGolem who = net.minecraft.world.entity.EntityType.IRON_GOLEM.create(p.level());
            who.setNoAi(true);
            who.moveTo(at[0].add(3, 1, 0));
            p.level().addFreshEntity(who);
            t.hurt(p.damageSources().mobAttack(who), 3);
            Demo.look(p, at[0].add(-26, 16, 26), at[0].add(0, 2, 0));
        });
        for (int i = 1; i < 6; i++) Demo.shot("turtle_31_rises_" + i, 18, p -> { });
    }
}
