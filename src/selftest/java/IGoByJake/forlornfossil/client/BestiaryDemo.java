package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.MarsTest;
import IGoByJake.forlornfossil.SkyTest;
import IGoByJake.forlornfossil.block.MothLampBlock;
import IGoByJake.forlornfossil.mars.Gustwright;
import IGoByJake.forlornfossil.mars.HoodooStrider;
import IGoByJake.forlornfossil.mars.Vesper;
import IGoByJake.forlornfossil.moon.Selenmoth;
import IGoByJake.forlornfossil.orbit.Perigee;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** Build-only: the later bosses for the camera. */
final class BestiaryDemo {
    private BestiaryDemo() {
    }

    static void strider() {
        Stage<HoodooStrider> s = new Stage<>("strider", MarsTest.S);
        s.open(s.d(-4, 16, 27), s.d(-3, 4, 20), s.d(-4, 3, 9), 6);
        Vec3 q = s.d(-7, 4, 14), mid = s.d(0, 5.5, 1), side = s.d(-16, 5, 3);
        s.act("10_walk", 0, "", null, s.d(0, 0, 12), q, mid, 10, 14, 4);
        s.act("11_stab", 0, "stab", null, s.d(0, 0, 6), side, s.d(0, 4.5, 3), 20, 6, 4);
        s.act("12_stomp", 0, "stomp", null, s.d(0, 0, 4), s.d(-11, 4, 9), s.d(0, 4.5, 2), 22, 8, 4);
        s.act("13_sweep", 0, "sweep", null, s.d(0, 0, 4.5), s.d(-6, 7, 13), s.d(0, 3.5, 2), 16, 4, 4);
        s.act("14_fling", 0, "fling", null, s.d(0, 0, 14), side, s.d(0, 5, 4), 20, 7, 4);
        s.act("15_gust", 0, "gust", null, s.d(0, 0, 8), q, mid, 20, 9, 3);
        s.act("16_wail", 1, "wail", null, s.d(0, 0, 9), s.d(-6, 5, 16), s.d(0, 6, 2), 28, 14, 3);
        s.act("17_topple", 0, "topple", null, s.d(0, 0, 8), s.d(-8, 5, 9), s.d(0, 2, 2), 8, 8, 3);
        s.act("18_dance", 1, "dance", null, s.d(0, 0, 8), s.d(-6, 6, 14), s.d(0, 3, 1), 20, 8, 5);
        s.act("19_leap", 2, "leap", null, s.d(0, 0, 11), side, s.d(0, 4, 5), 18, 7, 5);
        s.act("20_harry", 2, "harry", null, s.d(3, 0, 12), s.d(-5, 6, 15), s.d(0, 2, 5), 14, 7, 4);
        s.act("21_death", 2, "death", null, s.d(0, 0, 9), s.d(-7, 5, 9), s.d(0, 2, 1), 40, 30, 3);
    }

    static void gustwright() {
        Stage<Gustwright> s = new Stage<>("weaver", MarsTest.G);
        s.open(s.d(0, 15, 27), s.d(-3, 4, 18), s.d(-3, 2.4, 6), 4);
        Vec3 q = s.d(-8, 5, 13), mid = s.d(0, 4, 0);
        s.act("10_fly", 0, "", b -> b.aloft(true), s.d(0, 0, 4), s.d(0, 6, 18), mid, 20, 14, 4);
        s.act("11_weave", 0, "weave", b -> b.aloft(true), s.d(0, 0, 4), s.d(0, 10, 18), s.d(0, 1, 0), 24, 16, 4);
        s.then("12_spears_0", 24, p -> {
            s.bait.moveTo(s.d(0, 0, 9));
            IGoByJake.forlornfossil.Fight.start(s.boss, "spears");
            Demo.look(p, s.d(-9, 4, 12), s.d(0, 2.5, 3));
        });
        for (int i = 1; i < 4; i++) s.then("12_spears_" + i, 7, p -> { });
        s.act("13_wall", 1, "wall", b -> b.aloft(true), s.d(0, 0, 9), s.d(-15, 12, 12), s.d(0, 1, 0), 30, 14, 4);
        s.act("14_nest", 1, "nest", b -> {
            b.aloft(true);
            IGoByJake.forlornfossil.entity.Prop.put(b, IGoByJake.forlornfossil.entity.Prop.Kind.KNOT, s.d(-5, 1, 2), 0).state(Gustwright.NESTS);
        }, s.d(0, 0, 9), s.d(-6, 5, 12), s.d(0, 5, 0), 46, 12, 3);
        s.act("15_needle", 0, "needle", b -> b.aloft(true), s.d(0, 0, 6), s.d(-10, 4, 8), s.d(0, 4, 5), 18, 6, 4);
        s.act("16_stuck", 0, "stuck", b -> b.aloft(true), s.d(0, 0, 6), s.d(-5, 3, 5), s.d(0, 1.5, 0), 14, 8, 2);
        s.act("17_cyclone", 2, "cyclone", b -> b.aloft(true), s.d(0, 0, 13), s.d(-8, 9, 17), s.d(0, 4, 0), 50, 20, 3);
        s.act("18_unravel", 1, "unravel", null, s.d(0, 0, 9), s.d(-4, 3, 7), s.d(0, 1, 0), 24, 14, 2);
        s.act("19_death", 2, "death", null, s.d(0, 0, 9), s.d(-4, 3, 7), s.d(0, 1, 0), 40, 30, 2);
    }

    static void vesper() {
        Stage<Vesper> s = new Stage<>("vesper", MarsTest.V);
        s.open(s.d(0, 9, 21), s.d(-13, 5, 8), s.d(-4, 6, 8), 5);
        Vec3 mid = s.d(0, 4, 0);
        java.util.function.Consumer<Vesper> hears = b -> {
            b.aloft(true);
            b.hears(s.d(0, 0, 7), null);
        };
        s.act("10_fly", 0, "", hears, s.d(0, 0, 7), s.d(0, 4, 19), mid, 20, 14, 4);
        s.act("11_listen", 0, "listen", hears, s.d(0, 0, 9), s.d(-10, 7, 12), s.d(0, 2.5, 0), 24, 12, 3);
        s.act("12_swoop", 0, "swoop", hears, s.d(0, 0, 7), s.d(-11, 4, 5), s.d(0, 2.5, 3), 16, 6, 5);
        s.act("13_shriek", 0, "shriek", hears, s.d(0, 0, 9), s.d(-8, 4, 8), s.d(0, 2.5, 3), 26, 8, 3);
        s.act("14_buffet", 0, "buffet", hears, s.d(0, 0, 5), s.d(-7, 4, 8), s.d(0, 2, 2), 18, 6, 4);
        s.act("15_drain", 1, "drain", hears, s.d(0, 0, 5), s.d(-7, 5, 9), s.d(0, 4, 3), 26, 16, 3);
        s.act("16_roost", 2, "roost", hears, s.d(0, 0, 9), s.d(-7, 2, 12), s.d(0, 8, 0), 50, 16, 3);
        s.act("17_swarm", 1, "swarm", hears, s.d(0, 0, 9), s.d(-6, 4, 14), s.d(0, 4, 2), 60, 24, 2);
        s.act("18_stunned", 1, "stunned", null, s.d(0, 0, 9), s.d(-5, 3, 7), s.d(0, 1, 0), 24, 14, 2);
        s.act("19_death", 2, "death", null, s.d(0, 0, 9), s.d(-5, 3, 7), s.d(0, 1, 0), 40, 30, 2);
    }

    static void selenmoth() {
        Stage<Selenmoth> s = new Stage<>("moth", SkyTest.M);
        s.open(s.d(0, 14, 27), s.d(-3, 4, 21), s.d(-3.5, 3, 7), 4);
        java.util.function.Consumer<Selenmoth> up = b -> b.aloft(true);
        Vec3 mid = s.d(0, 4, 0);
        s.act("10_dark", 0, "", up, s.d(0, 0, 7), s.d(0, 5, 18), s.d(0, 6, 0), 30, 24, 3);
        s.then("11_lamp_0", 90, p -> {
            BlockPos lamp = null;
            for (BlockPos at : BlockPos.betweenClosed(s.centre.offset(-18, 0, 0), s.centre.offset(18, 3, 18))) if (p.level().getBlockState(at).getBlock() instanceof MothLampBlock) lamp = at.immutable();
            MothLampBlock.light(p.level(), lamp, true);
            Vec3 at = Vec3.atCenterOf(lamp);
            Demo.look(p, at.add(-5, 2.4, 4), at.add(0, 1, 0));
        });
        s.then("11_lamp_1", 40, p -> { });
        s.act("12_motes", 0, "motes", up, s.d(0, 0, 9), s.d(-6, 4, 12), mid, 30, 14, 4);
        s.act("13_dust", 0, "dust", up, s.d(0, 0, 8), s.d(-8, 5, 12), s.d(0, 2, 2), 24, 16, 3);
        s.act("14_swoop", 0, "swoop", up, s.d(0, 0, 7), s.d(-12, 4, 6), s.d(0, 3, 3), 16, 6, 5);
        s.act("15_beams", 1, "beams", up, s.d(0, 0, 12), s.d(-8, 6, 15), s.d(0, 2.5, 3), 30, 14, 4);
        s.act("16_eclipse", 1, "eclipse", up, s.d(0, 0, 9), s.d(-7, 5, 13), mid, 20, 8, 3);
        s.act("17_moonfall", 2, "moonfall", up, s.d(0, 0, 9), s.d(-9, 8, 16), s.d(0, 4, 3), 44, 10, 4);
        s.act("18_burst", 2, "burst", up, s.d(0, 0, 13), s.d(-9, 7, 14), mid, 26, 9, 4);
        s.act("19_cocoon", 1, "cocoon", up, s.d(0, 0, 9), s.d(-4, 9, 20), s.d(0, 1, 0), 40, 20, 2);
        s.act("20_daze", 1, "daze", null, s.d(0, 0, 9), s.d(-5, 4, 8), s.d(0, 1, 0), 30, 14, 2);
        s.act("21_death", 2, "death", null, s.d(0, 0, 9), s.d(-7, 5, 13), s.d(0, 5, 0), 60, 34, 3);
    }

    static void perigee() {
        Stage<Perigee> s = new Stage<>("perigee", SkyTest.P);
        s.open(s.d(-4, 17, 30), s.d(-6, 5, 17), s.d(-4, 3, 8), 5);
        java.util.function.Consumer<Perigee> up = b -> b.aloft(true);
        Vec3 mid = s.d(0, 4, 0);
        s.act("10_fly", 0, "", up, s.d(0, 0, 4), s.d(0, 7, 20), s.d(0, 4.5, 0), 20, 16, 4);
        s.act("11_flyby", 0, "flyby", up, s.d(0, 0, 4), s.d(-13, 5, 8), s.d(0, 2.5, 1), 22, 7, 5);
        s.act("12_panels", 0, "panels", up, s.d(0, 0, 7), s.d(-9, 5, 11), mid, 26, 8, 4);
        s.act("13_launch", 0, "launch", up, s.d(0, 0, 7), s.d(0, 9, 24), s.d(0, 6, 0), 60, 20, 1);
        s.then("14_downlink_0", 34, p -> IGoByJake.forlornfossil.Fight.start(s.boss, "downlink"));
        for (int i = 1; i < 4; i++) s.then("14_downlink_" + i, 12, p -> { });
        s.act("15_grab", 1, "grab", up, s.d(13, 1, 3), s.d(4, 8, 15), s.d(12, 1, 3), 34, 9, 4);
        s.act("16_well", 1, "well", up, s.d(0, 0, 9), s.d(-9, 6, 13), s.d(0, 3, 0), 50, 24, 3);
        s.act("17_reentry", 2, "reentry", up, s.d(-12, 0, 8), s.d(4, 10, 20), s.d(-8, 6, 6), 60, 9, 5);
        s.act("18_blackout", 1, "blackout", null, s.d(0, 0, 6), s.d(-5, 4, 8), s.d(0, 1, 0), 30, 14, 2);
        s.act("19_death", 2, "death", null, s.d(0, 0, 6), s.d(-5, 4, 8), s.d(0, 1, 0), 40, 32, 3);
    }
}
