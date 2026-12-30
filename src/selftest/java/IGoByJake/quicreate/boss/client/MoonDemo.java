package IGoByJake.quicreate.boss.client;

import IGoByJake.quicreate.boss.Fight;
import IGoByJake.quicreate.boss.MoonTest;
import IGoByJake.quicreate.boss.moon.ShearBody;
import IGoByJake.quicreate.boss.moon.CrescentRay;
import IGoByJake.quicreate.boss.moon.Cratershear;
import net.minecraft.world.phys.Vec3;

/** Build-only: the boss of the Moon's craters, for the camera. */
final class MoonDemo {
    private MoonDemo() {
    }

    private static final StringBuilder HEADS = new StringBuilder();

    /** What the client shows of its head, tick for tick. */
    static void heads(net.minecraft.client.Minecraft mc) throws java.io.IOException {
        for (var b : mc.level.getEntitiesOfClass(IGoByJake.quicreate.boss.core.PhasedBoss.class, mc.player.getBoundingBox().inflate(80))) if (b.move() != null)
            HEADS.append(b.getId()).append(' ').append(net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(b.getType()).getPath()).append(' ').append(b.tickCount).append(' ').append(b.move().id).append('/').append(b.stage().ordinal()).append(' ').append(b.stageTicks())
                    .append(' ').append(IGoByJake.quicreate.boss.Fight.get(IGoByJake.quicreate.boss.core.PhasedBoss.class, b, "heard")).append(' ').append(Demo.slow > 0 ? "slow" : "-").append('\n');
        if (++wrote % 40 == 0) java.nio.file.Files.writeString(java.nio.file.Path.of("demo-heads.txt"), HEADS);
    }

    private static int wrote;

    /** Eight leaps, one after the other. */
    static void leaps() {
        var s = new Stage<>("shearleap", IGoByJake.quicreate.boss.MoonTest.S);
        Demo.shot("shearleap_place", 140, p -> {
            p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            p.serverLevel().getEntitiesOfClass(IGoByJake.quicreate.boss.Dummy.class, s.box()).forEach(net.minecraft.world.entity.Entity::discard);
            s.arena.build(p.serverLevel(), s.centre);
            Demo.look(p, s.d(-9, 9, 15), s.d(0, 1.5, 0));
        });
        Demo.shot("shearleap_awake", 200, p -> {
            s.boss = p.serverLevel().getEntitiesOfClass(s.kind, s.box()).get(0);
            s.bait = new IGoByJake.quicreate.boss.Dummy(p.level());
            s.bait.setNoAi(true);
            s.bait.setInvulnerable(true);
            var at = s.d(0, 0, 8);
            s.bait.moveTo(at.x, at.y, at.z);
            p.level().addFreshEntity(s.bait);
            s.boss.setTarget(s.bait);
            s.boss.rouse();
        });
        for (int i = 0; i < 8; i++) {
            int k = i;
            Demo.shot("shearleap_" + i, 105, p -> {
                s.boss.endMove();
                var at = s.d(Math.sin(k) * 11, 0, Math.cos(k) * 11);
                s.bait.moveTo(at.x, at.y, at.z);
                s.bait.setHealth(s.bait.getMaxHealth());
                IGoByJake.quicreate.boss.Fight.start(s.boss, "leap");
            });
        }
    }

    static void cratershear() {
        Cratershear.meal = "minecraft:ravager";
        Stage<Cratershear> s = new Stage<>("shear", MoonTest.S);
        s.before = b -> b.meals().get(0).setPos(s.d(7, 0, -3));
        s.wakesFrom = s.d(-4, 5, 11);
        s.wakesTo = s.d(3.5, 1.2, -1.5);
        s.open(s.d(0, 16, 26), s.d(-9, 3, 12), s.d(-5, 3.4, 6), 26);
        Vec3 mid = s.d(0, 2.6, 2), far = s.d(0, 0, 10);
        s.act("10_calm", 0, "", b -> { }, far, s.d(-7, 4, 9), mid, 14, 3, 1);
        s.act("10_face", 0, "", b -> { }, far, s.d(-3.4, 4.2, 9), s.d(0, 4, 3), 14, 3, 1);
        s.act("11_orb", 0, "orb", b -> { }, far, s.d(-12, 4, 8), s.d(0, 2.6, 5), 14, 3, 20);
        s.act("12_snip", 0, "snip", b -> { }, s.d(0, 0, 8), s.d(-9, 4, 8), s.d(0, 1.6, 4), 4, 3, 10);
        s.act("13_gate", 0, "gate", b -> { }, s.d(0, 0, 12), s.d(-10, 7, 13), s.d(0, 1, 6), 4, 4, 11);
        s.act("14_fling", 0, "fling", b -> { }, s.d(2, 0, 3), s.d(-13, 9, 14), s.d(0, 1, 5), 3, 3, 9);
        for (int i = 0; i < 24; i++) s.then("14_cage_" + i, 3, p -> { });
        s.act("15_erupt", 0, "erupt", b -> { }, s.d(4, 0, 8), s.d(-6, 5, 14), s.d(3, 1, 7), 12, 6, 9);
        s.act("16_leap", 0, "leap", b -> { }, s.d(0, 0, 13), s.d(-19, 6, 8), s.d(0, 3, 8), 3, 3, 28);
        for (int k = 0; k < 2; k++) {                              // left to itself for a minute each, against somebody who runs and hops about it: is what is seen where it is?
            int slow = k * 70;
            s.act("32_free" + k, 1, "", b -> {
                held = b;
                free = 1;
                OFF.clear();
                Demo.slow = slow;
            }, s.d(0, 0, 10), s.d(-17, 12, 17), s.d(0, 1, 2), 40, 40, 34);
            s.then("32_free_end" + k, 2, p -> {
                free = 0;
                Demo.slow = 0;
                OFF.forEach((n, v) -> Demo.note(String.format("OFF %s %s: most %.2f (%s), %.2f on average over %.0f ticks", slow > 0 ? "slow" : "smooth", n, v[0], WHEN.get(n), v[1] / v[2], v[2])));
            });
        }
        s.act("17_spray", 0, "spray", b -> { }, s.d(0, 0, 12), s.d(-15, 6, 10), s.d(0, 3, 6), 12, 6, 12);
        s.act("17_slope", 0, "snip", b -> b.setPos(b.position().add(0, 0, 7)), b19(s), s.d(-9, 6, 12), s.d(0, 3, 15), 9, 4, 5);
        s.act("17_lights", 0, "gate", b -> { }, s.d(0, 0, 12), s.d(-6, 4.4, 5), s.d(0, 3, 0), 4, 2, 9);
        s.act("18_daze", 0, "daze", b -> { }, far, s.d(-6, 4, 10), s.d(0, 1, 4), 16, 14, 3);
        s.act("19_death", 0, "death", b -> { }, far, s.d(-11, 6, 11), s.d(0, 2.4, 2), 16, 14, 8);
    }

    // ---- where a player sees it dive, against where it does

    private static String what;
    private static Vec3 one, two, last;
    private static final java.util.List<String> dives = new java.util.ArrayList<>();

    private static void told() {
        if (what != null) Demo.note("TIME " + what + ": " + (dives.isEmpty() ? "never seen to dive" : String.join("; ", dives)));
        dives.clear();
        one = two = last = null;
    }

    /** Every tick of the client. The server's own one runs in the same game, so that the two can be held against each other. */
    static void watches() {
        if (free > 0) compares();
        if (real != null) flock();
        if (what == null || net.minecraft.client.Minecraft.getInstance().level == null) return;
        Cratershear real = (Cratershear) held;
        if (real != null && real.doing("leap")) {
            if (real.stage().ordinal() == 0 && real.stageTicks() > 10) one = real.position().add(real.spot());
            if (real.stage().ordinal() == 1 && real.stageTicks() > 26) two = real.position().add(real.spot());
        }
        for (var e : net.minecraft.client.Minecraft.getInstance().level.entitiesForRendering()) if (e instanceof Cratershear seen && seen.body.ready() && seen.doing("leap") && seen.stage().ordinal() == 1) {
            Vec3 h = seen.body.now.head();
            double floor = seen.middle().y;
            if (last != null && last.y > floor + 0.9 && h.y <= floor + 0.9) {
                Vec3 to = dives.isEmpty() ? one : two;
                dives.add(to == null ? "dives before there is a mark" : String.format("dives %.1f blocks from the mark", h.subtract(to).horizontalDistance()));
            }
            last = h;
        }
    }

    static Object held;

    private static int free, lines;

    private static String say(Vec3 v) {
        return v == null ? "-" : String.format("%.1f %.1f %.1f", v.x, v.y, v.z);
    }

    private static Object field(Object of, String name) {
        try {
            var f = of.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(of);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static float tell(Cratershear of, String name) {
        return of.getEntityData().get((net.minecraft.network.syncher.EntityDataAccessor<Float>) field(of, name));
    }

    private static String inside(IGoByJake.quicreate.boss.moon.ShearBody b) {
        return "want " + say((Vec3) field(b, "want")) + " at " + say((Vec3) field(b, "headAt")) + " v " + say((Vec3) field(b, "headV")) + String.format(" falling %.2f limp %.3f fell %s", (double) field(b, "falling"), b.now.limp, field(b, "fell") != null);
    }
    private static final java.util.Map<String, double[]> OFF = new java.util.TreeMap<>();
    private static final java.util.Map<String, String> WHEN = new java.util.HashMap<>();

    private static void off(String what, double by, String when) {
        double[] v = OFF.computeIfAbsent(what, k -> new double[3]);
        if (by > v[0]) {
            v[0] = by;
            WHEN.put(what, when);
        }
        v[1] += by;
        v[2]++;
    }

    private static IGoByJake.quicreate.boss.moon.CrescentRay real;

    /** The ray and its reflections, each against its own self on the server: all of them have to come equally late, or one can tell which it is. */
    private static void flock() {
        var level = net.minecraft.client.Minecraft.getInstance().level;
        if (level == null || real.isRemoved()) return;
        String when = real.stage() + " " + real.stageTicks();
        for (var e : level.entitiesForRendering()) {
            if (e instanceof IGoByJake.quicreate.boss.moon.CrescentRay r && r.getId() == real.getId()) off("the ray itself", r.position().distanceTo(real.position()), when);
            else if (e instanceof IGoByJake.quicreate.boss.moon.Mirage m && m.tickCount > 3) for (var o : real.images()) if (o.getId() == m.getId()) off("a reflection", m.position().distanceTo(o.position()), when);
        }
    }

    /** The worm of the client against the one of the server, and against the little moon between its jaws. */
    private static void compares() {
        var level = net.minecraft.client.Minecraft.getInstance().level;
        Cratershear real = (Cratershear) held;
        if (level == null || real == null || real.isRemoved()) return;
        Vec3 m = MoonTest.S.d(0, 0);
        net.minecraft.client.Minecraft.getInstance().getSingleplayerServer().execute(() -> {
            LivingRun.go(real, MoonTest.S.d(0, 0));
            if (real.getHealth() < real.getMaxHealth() * 0.4) real.setHealth(real.getMaxHealth() * 0.6F);
        });
        for (var e : level.entitiesForRendering()) if (e instanceof Cratershear seen && seen.getId() == real.getId() && seen.body.ready()) {
            free++;
            String when = (seen.move() == null ? "-" : seen.move().id) + " " + seen.stage() + " " + seen.stageTicks() + ", there " + (real.move() == null ? "-" : real.move().id) + " " + real.stage() + " " + real.stageTicks() + ", " + free;
            if (free < 10) return;
            off("hole", seen.position().distanceTo(real.position()), when);
            off("head in " + (real.move() == null ? "nothing" : real.move().id), seen.body.now.head().distanceTo(real.body.now.head()), when);
            off("way it faces", Math.abs(net.minecraft.util.Mth.wrapDegrees(seen.getYRot() - real.getYRot())), when);
            for (var o : level.entitiesForRendering()) if (o instanceof IGoByJake.quicreate.boss.entity.Shot s && s.kind() == IGoByJake.quicreate.boss.entity.Shot.Kind.MOON && seen.doing("orb") && seen.stage().ordinal() == 0 && seen.stageTicks() > 8)
                off("moon and jaws", s.middle().distanceTo(seen.cradle()), when);
        }
    }

    /** Runs round it, and leaps, now one way and now the other. */
    private static final class LivingRun {
        private static double a;

        static void go(Cratershear b, Vec3 mid) {
            var prey = b.getTarget();
            if (prey == null) return;
            a += 0.024 * (Math.sin(prey.tickCount * 0.011) > -0.3 ? 1 : -1.6);
            double r = 10 + 5 * Math.sin(prey.tickCount * 0.017), hop = Math.max(0, Math.sin(prey.tickCount * 0.09)) * 5;
            Vec3 to = b.floor(mid.add(Math.cos(a) * r, 0, Math.sin(a) * r));
            prey.moveTo(to.x, to.y + hop, to.z);
        }
    }

    // ---- hitboxes

    private static Cratershear boxed;

    static void boxes(Cratershear of) {
        boxed = of;
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        mc.execute(() -> mc.getEntityRenderDispatcher().setRenderHitBoxes(of != null));
    }

    /** All it can meet, as a cage of lines: as far out and as high as it reaches now (white), and as high as it did (red). */
    static void draws(net.minecraftforge.client.event.RenderLevelStageEvent event) {
        if (boxed == null || event.getStage() != net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        var mc = net.minecraft.client.Minecraft.getInstance();
        var lines = mc.renderBuffers().bufferSource();
        var out = lines.getBuffer(net.minecraft.client.renderer.RenderType.lines());
        Vec3 c = event.getCamera().getPosition(), m = boxed.position().subtract(c);
        var pose = event.getPoseStack().last();
        double r = Cratershear.SWEEPS;
        double[][] rings = {{0.05, 1, 1, 1}, {Cratershear.OVER, 1, 1, 1}, {3.7, 1, 0.25, 0.2}};
        for (double[] g : rings) for (int i = 0; i < 48; i++) line(out, pose, m.add(Math.cos(i * Math.PI / 24) * r, g[0], Math.sin(i * Math.PI / 24) * r), m.add(Math.cos((i + 1) * Math.PI / 24) * r, g[0], Math.sin((i + 1) * Math.PI / 24) * r), g);
        for (int i = 0; i < 8; i++) line(out, pose, m.add(Math.cos(i * Math.PI / 4) * r, 0.05, Math.sin(i * Math.PI / 4) * r), m.add(Math.cos(i * Math.PI / 4) * r, Cratershear.OVER, Math.sin(i * Math.PI / 4) * r), rings[0]);
        lines.endBatch(net.minecraft.client.renderer.RenderType.lines());
    }

    private static void line(com.mojang.blaze3d.vertex.VertexConsumer out, com.mojang.blaze3d.vertex.PoseStack.Pose pose, Vec3 a, Vec3 b, double[] colour) {
        Vec3 n = b.subtract(a).normalize();
        for (Vec3 p : new Vec3[]{a, b}) out.vertex(pose.pose(), (float) p.x, (float) p.y, (float) p.z).color((float) colour[1], (float) colour[2], (float) colour[3], 0.9F).normal(pose.normal(), (float) n.x, (float) n.y, (float) n.z).endVertex();
    }

    private static Vec3 b19(Stage<Cratershear> s) {
        return s.d(0, 3, 19);
    }

    static void ray() {
        Stage<CrescentRay> s = new Stage<>("ray", MoonTest.R);
        s.open(s.d(0, 17, 28), s.d(-9, 3, 14), s.d(-5, 3.4, 6), 6);
        s.act("10_side", 0, "", up(), s.d(0, 0, 8), s.d(-6, 9, 9), s.d(0, 8.4, 0), 9, 6, 7);
        s.act("10_below", 0, "", up(), s.d(0, 0, 8), s.d(-3, 0.4, 5), s.d(0, 8.4, 0), 14, 5, 2);
        s.act("11_ring", 0, "ring", b -> {
            up().accept(b);
            real = b;
            OFF.clear();
        }, s.d(0, 0, 0), s.d(-15, 10, 27), s.d(0, 7, 0), 12, 3, 28);
        s.then("11_ring_end", 2, p -> {
            real = null;
            OFF.forEach((n, v) -> Demo.note(String.format("OFF ring %s: most %.2f (%s), %.2f on average over %.0f ticks", n, v[0], WHEN.get(n), v[1] / v[2], v[2])));
        });
        s.act("11_under", 2, "ring", up(), s.d(0, 0, 0), s.d(0, 1.62, 0), s.d(0, 8, -9), 24, 3, 20);
        s.act("11_ringin", 1, "ring", up(), s.d(0, 0, 0), s.d(-1, 2.4, 2), s.d(4, 5, -8), 30, 12, 9);
        s.act("12_swoop", 0, "swoop", up(), s.d(0, 0, 7), s.d(-11, 4, 9), s.d(0, 2.4, 4), 12, 5, 8);
        s.act("12_three", 2, "swoop", up(), s.d(0, 0, 4), s.d(-13, 11, 13), s.d(0, 2, 4), 12, 5, 8);
        s.act("17_daze", 0, "daze", up(), s.d(0, 0, 8), s.d(-6, 4, 9), s.d(0, 0.8, 0), 18, 14, 3);
        s.act("19_hunt", 0, "hunt", up(), s.d(0, 0, 0), s.d(-3, 2.2, 12), s.d(0, 3.4, -6), 24, 5, 8);
        s.act("20_brood", 1, "brood", up(), s.d(0, 0, 9), s.d(-3, 4, 8), s.d(0, 5, 0), 18, 8, 5);
        s.act("22_death", 0, "death", up(), s.d(0, 0, 8), s.d(-3, 4, 11), s.d(0, 3, 0), 24, 9, 8);
    }

    private static java.util.function.Consumer<CrescentRay> up() {
        return b -> {
            b.endMove();
            b.setPos(b.position().add(0, 7.4, 0));
        };
    }
}
