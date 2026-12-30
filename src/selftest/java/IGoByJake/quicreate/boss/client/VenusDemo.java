package IGoByJake.quicreate.boss.client;

import IGoByJake.quicreate.boss.VenusTest;
import IGoByJake.quicreate.boss.venus.Toxolotl;
import net.minecraft.world.phys.Vec3;

/** Build-only: the bosses of Venus, for the camera. */
final class VenusDemo {
    private VenusDemo() {
    }

    static void toxolotl() {
        Stage<Toxolotl> s = new Stage<>("newt", VenusTest.H);
        s.open(s.d(0, 10, 20), s.d(-6, 3, 17), s.d(-3, 3, 6), 4);
        s.act("10_walk", 0, "", VenusDemo::down, s.d(0, 0, 8), s.d(-6, 5, 10), s.d(0, 1, 2), 30, 16, 4);
        s.act("10_near", 0, "", VenusDemo::down, s.d(0, 0, 9), s.d(-3.6, 1.6, 4.2), s.d(0, 0.9, 0.4), 16, 9, 4);
        s.act("11_near", 0, "spit", VenusDemo::down, s.d(0, 0, 9), s.d(-3.8, 2.2, 4.6), s.d(0, 0.9, 0.6), 6, 4, 8);
        s.act("16_near", 0, "pulse", VenusDemo::down, s.d(0, 0, 9), s.d(-2.6, 1.8, 6.4), s.d(0, 1.4, 0.4), 16, 6, 6);
        s.act("11_spit", 0, "spit", VenusDemo::down, s.d(0, 0, 9), s.d(-7, 3, 8), s.d(0, 1, 3), 18, 9, 4);
        s.act("12_snap", 0, "snap", VenusDemo::down, s.d(0, 0, 6), s.d(-7, 3, 6), s.d(0, 1, 2), 12, 5, 6);
        s.act("13_tail", 0, "tail", b -> {
            down(b);
            flails = b;
            most = sum = 0;
            seen = 0;
        }, s.d(3, 0, 2), s.d(-6, 8.5, 6), s.d(0, 0.3, 0), 10, 3, 28);
        s.then("13_tail_end", 2, p -> {
            flails = null;
            Demo.note(String.format("OFF tail: most %.0f degrees, %.0f on average over %d ticks between where its tail is seen and where it is", most, sum / Math.max(1, seen), seen));
        });
        s.act("14_slip", 0, "slip", VenusDemo::back, s.d(0, 0, 2), s.d(-11, 6, 3), s.d(0, 0.5, 2), 18, 4, 18);
        s.act("14_slip_front", 0, "slip", VenusDemo::back, s.d(0, 0, 4), s.d(-3, 2.6, 9), s.d(0, 0.5, 0), 20, 3, 9);
        s.act("16_pulse", 0, "pulse", VenusDemo::down, s.d(0, 0, 9), s.d(-8, 6, 11), s.d(0, 1, 0), 26, 8, 3);
        s.then("17_up_0", 60, p -> {
            s.boss.endMove();
            s.bait.moveTo(s.d(0, 0, 5));
            up(s.boss);
        });
        for (int i = 0; i < 46; i++) s.then("17_up_" + (i + 10), 3, p -> {
            Vec3 b = s.boss.position(), in = b.subtract(s.d(0, 0, 0)).multiply(1, 0, 1);
            double r = Math.max(1, in.horizontalDistance());
            Demo.look(p, s.d(in.x / r * 5 - in.z / r * 6, 4, in.z / r * 5 + in.x / r * 6), b.add(0, 0.5, 0));
        });
        s.then("18_drop_0", 16, p -> {
            s.boss.endMove();
            if (s.boss.grip() == Toxolotl.CEILING) IGoByJake.quicreate.boss.Fight.start(s.boss, "drop");
            Demo.look(p, s.d(-10, 5, 12), s.d(0, 6, 4));
        });
        for (int i = 1; i < 8; i++) s.then("18_drop_" + i, 7, p -> { });
        s.act("19_drum", 0, "slip", VenusDemo::down, s.d(12, 0, 9), s.d(-3, 6, 13), s.d(5, 1, 6), 22, 3, 9);
        s.then("19_spray_a", 60, p -> {
            s.boss.endMove();
            s.bait.moveTo(s.d(0, 0, 5));
            up(s.boss);
        });
        for (int i = 0; i < 39; i++) s.then("19_spray_" + i, 12, p -> {
            Beams.jets = SPRAYS++ / 13;
            if (s.boss.grip() == Toxolotl.CEILING && s.boss.move() == null) IGoByJake.quicreate.boss.Fight.start(s.boss, "spray");
            Demo.look(p, s.d(-10, 4, 12), s.d(0, 6, 2));
        });
        s.then("19_split_0", 20, p -> {
            Beams.jets = 0;
            s.boss.endMove();
            s.boss.setPhase(1);
            Demo.look(p, s.boss.position().add(-6, 5, 7).multiply(1, 0, 1).add(0, s.d(0, 5, 0).y, 0), s.boss.position());
        });
        for (int i = 1; i < 6; i++) s.then("19_split_" + i, 16, p -> { });
        s.then("20_two_0", 120, p -> Demo.look(p, s.d(-13, 5, 13), s.d(2, 5, 0)));
        s.then("20_two_1", 60, p -> { });
        s.then("21_brood_0", 90, p -> s.boss.setPhase(2));
        for (int i = 1; i < 6; i++) s.then("21_brood_" + i, 20, p -> Demo.look(p, s.d(-8, 5, 10), s.d(0, 1, 2)));
        s.then("22_death_0", 40, p -> {
            s.boss.endMove();
            IGoByJake.quicreate.boss.Fight.start(s.boss, "death");
            Demo.look(p, s.boss.position().add(-4, 3, 4), s.boss.position());
        });
        for (int i = 1; i < 3; i++) s.then("22_death_" + i, 24, p -> { });
    }

    private static int SPRAYS;
    private static Toxolotl flails;
    private static double most, sum;
    private static int seen;

    /** Every tick of the client: how far its tail, as one sees it, is from the one that hits. */
    static void watches() {
        var level = net.minecraft.client.Minecraft.getInstance().level;
        if (flails == null || level == null || !(flails.doing("tail") || flails.doing("flail")) || flails.stage().ordinal() != 1) return;
        for (var e : level.entitiesForRendering()) if (e instanceof Toxolotl t && t.getId() == flails.getId() && t.body.ready()) {
            Vec3[] a = t.body.now.tail, b = flails.body.now.tail;
            Vec3 x = a[a.length - 1].subtract(t.position()), y = b[b.length - 1].subtract(flails.position());
            double off = Math.abs(net.minecraft.util.Mth.wrapDegrees(Math.toDegrees(Math.atan2(x.z, x.x) - Math.atan2(y.z, y.x))));
            most = Math.max(most, off);
            sum += off;
            seen++;
        }
    }

    /** Down on the floor, with its back to the wall and the whole pit in front of it. */
    private static void back(Toxolotl h) {
        down(h);
        h.setPos(h.position().add(0, 0, -11));
    }

    private static void down(Toxolotl h) {
        try {
            var m = Toxolotl.class.getDeclaredMethod("lets");
            m.setAccessible(true);
            m.invoke(h);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        IGoByJake.quicreate.boss.Fight.set(Toxolotl.class, h, "high", false);
        IGoByJake.quicreate.boss.Fight.set(Toxolotl.class, h, "since", 0);
    }

    /** Off the floor with it, now. */
    private static void up(Toxolotl h) {
        IGoByJake.quicreate.boss.Fight.set(Toxolotl.class, h, "high", true);
    }
}
