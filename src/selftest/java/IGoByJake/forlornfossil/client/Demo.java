package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.SelfTest;
import IGoByJake.forlornfossil.block.WindingAltarBlock;
import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.fossil.FossilBoss;
import IGoByJake.forlornfossil.top.GearTopEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Build-only: opens the self-test's world, runs through the fight's poses and takes pictures. */
@Mod.EventBusSubscriber(modid = ForlornFossil.MODID, value = Dist.CLIENT)
public final class Demo {
    private static final List<Shot> SHOTS = new ArrayList<>();
    private static int at = -1, ticks, idle;
    private static FossilBoss boss;
    /** Something for the boss to fight, so it doesn't go back to sleep under a spectator. */
    private static net.minecraft.world.entity.animal.IronGolem bait;

    private record Shot(String name, int hold, Consumer<ServerPlayer> set) {
    }

    private Demo() {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || System.getProperty("forlornfossil.demo") == null) return;
        Minecraft mc = Minecraft.getInstance();
        try {
            if (mc.level == null || mc.player == null) {
                if (mc.screen != null && ++idle % 60 == 0) press(mc.screen);
                return;
            }
            if (mc.screen != null) mc.setScreen(null);
            if (at < 0) {
                if (++ticks < 100) return;
                String only = System.getProperty("forlornfossil.demo");
                if (only.equals("cratersting")) cratersting();
                else if (only.equals("cairnfang")) CairnfangDemo.script();
                else if (only.equals("smeltcoil")) smeltcoil();
                else {
                    script();
                    cratersting();
                    CairnfangDemo.script();
                }
                at = 0;
                ticks = 0;
            }
            Shot s = SHOTS.get(at);
            if (ticks == 0) mc.getSingleplayerServer().execute(() -> s.set.accept(mc.getSingleplayerServer().getPlayerList().getPlayers().get(0)));
            if (++ticks >= s.hold) {
                Screenshot.grab(mc.gameDirectory, s.name + ".png", mc.getMainRenderTarget(), m -> { });
                ticks = 0;
                if (++at >= SHOTS.size()) {
                    Files.writeString(Path.of("demo-done.txt"), "ok");
                    at = 0;
                    System.setProperty("forlornfossil.demo.over", "true");
                    mc.stop();
                }
            }
        } catch (Throwable t) {
            t.printStackTrace();
            try {
                Files.writeString(Path.of("demo-failed.txt"), t.toString());
            } catch (java.io.IOException ignored) {
            }
            mc.stop();
        }
    }

    /** Any "are you sure" screen on the way into the world: the first button goes on. */
    private static void press(Screen screen) {
        System.out.println("[demo] screen " + screen.getClass().getName());
        for (GuiEventListener w : screen.children()) {
            if (w instanceof Button b && b.active && !(screen instanceof net.minecraft.client.gui.screens.TitleScreen)) {
                System.out.println("[demo] pressing " + ((AbstractWidget) b).getMessage().getString());
                b.onPress();
                return;
            }
        }
    }

    private static Vec3 c(double x, double y, double z) {
        return Vec3.atBottomCenterOf(SelfTest.CENTRE).add(x, y, z);
    }

    static void look(ServerPlayer p, Vec3 from, Vec3 to) {
        Vec3 d = to.subtract(from);
        p.stopRiding();
        p.teleportTo(p.serverLevel(), from.x, from.y - 1.62, from.z, (float) Math.toDegrees(Math.atan2(-d.x, d.z)), (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())));
    }

    static void shot(String name, int wait, Consumer<ServerPlayer> set) {
        SHOTS.add(new Shot(name, wait, set));
    }

    /** Boss in this phase, holding this move, seen from here (relative to it: right, up, front). */
    private static void pose(String name, int phase, String move, int wait, double right, double up, double front) {
        shot(name, wait, p -> {
            if (boss.phaseIndex() != phase) boss.setPhase(phase);
            boss.moveTo(c(0, 0, 0));
            boss.face(0);
            boss.setTarget(bait);
            BossMove<?> m = find(move);
            if (m != null) boss.startMove(m);
            boss.level().getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, AABB.ofSize(c(0, 5, 0), 60, 30, 60), e -> e != boss && e != (Object) bait).forEach(net.minecraft.world.entity.Entity::discard);
            look(p, c(-right, up, front), c(0, 2.4, 0.6));
        });
    }

    private static BossMove<?> find(String id) {
        try {
            var f = IGoByJake.forlornfossil.boss.PhasedBoss.class.getDeclaredField("moves");
            f.setAccessible(true);
            for (Object o : (List<?>) f.get(boss)) if (((BossMove<?>) o).id.equals(id)) return (BossMove<?>) o;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        return null;
    }

    private static void script() {
        shot("01_arena_from_gate", 120, p -> {
            p.setGameMode(GameType.SPECTATOR);
            p.serverLevel().setDayTime(6000);
            look(p, c(0, 5, 20), c(0, 3, 0));
        });
        shot("02_arena_from_above", 40, p -> look(p, c(-15, 11, 13), c(4, 1, -4)));
        shot("03_rails_and_ramp", 40, p -> look(p, c(4, 3, 4), c(20, 3, 9)));
        shot("04_rail_close", 40, p -> look(p, c(0, 2.2, -19.4), c(1.5, 1.4, -22.5)));
        shot("05_shardlings", 40, p -> {
            for (int i = 0; i < 3; i++) {
                var s = ForlornFossil.SHARDLING.get().create(p.serverLevel());
                s.setNoAi(true);
                s.moveTo(c(i * 1.6 - 1.6, 0, 3 - (i % 2)).x, c(0, 0, 0).y, c(0, 0, 3 - i % 2).z, i * 40 - 30, 0);
                s.yBodyRot = s.yHeadRot = i * 40 - 30;
                p.serverLevel().addFreshEntity(s);
            }
            look(p, c(0.6, 1.6, 6.2), c(0, 0.5, 2.5));
        });
        shot("06_riding_rail", 50, p -> {
            p.setGameMode(GameType.CREATIVE);
            GearTopEntity top = new GearTopEntity(ForlornFossil.GEAR_TOP.get(), p.level());
            top.setKeepItem(true);
            p.teleportTo(p.serverLevel(), c(4, 0, -17).x, c(0, 0, 0).y, c(4, 0, -17).z, -170, 10);
            top.moveTo(c(4, 0.1, -17));
            p.level().addFreshEntity(top);
            p.startRiding(top, true);
        });
        shot("07_riding_third_person", 30, p -> Minecraft.getInstance().execute(() -> {
            Minecraft.getInstance().options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
            if (Minecraft.getInstance().player.getVehicle() instanceof GearTopEntity t) t.push(new Vec3(0.25, 0, -0.7));
        }));
        shot("07b_riding_on", 60, p -> System.out.println("[demo] on the rail: server " + (p.getVehicle() instanceof GearTopEntity t && t.onRail()) + " at " + p.position()));
        shot("08_top_seen_by_others", 30, p -> {
            Minecraft.getInstance().execute(() -> Minecraft.getInstance().options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
            p.stopRiding();
            p.setGameMode(GameType.SPECTATOR);
            LivingEntity z = net.minecraft.world.entity.EntityType.SKELETON.create(p.level());
            GearTopEntity top = new GearTopEntity(ForlornFossil.GEAR_TOP.get(), p.level());
            top.setKeepItem(true);
            top.moveTo(c(4, 0.1, 6));
            z.moveTo(c(4, 0.1, 6));
            ((net.minecraft.world.entity.Mob) z).setNoAi(true);
            p.level().addFreshEntity(top);
            p.level().addFreshEntity(z);
            z.startRiding(top, true);
            look(p, c(4, 1.9, 9), c(4, 0.7, 6));
        });
        shot("09_waking", 34, p -> {
            p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Entity.class, AABB.ofSize(c(0, 5, 0), 60, 30, 60), e -> !(e instanceof ServerPlayer)).forEach(net.minecraft.world.entity.Entity::discard);
            bait = net.minecraft.world.entity.EntityType.IRON_GOLEM.create(p.level());
            bait.setNoAi(true);
            bait.setInvisible(true);
            bait.setInvulnerable(true);
            bait.moveTo(c(0, 0, 18));
            p.level().addFreshEntity(bait);
            boss = WindingAltarBlock.wind(p.serverLevel(), SelfTest.CENTRE);
            boss.setTarget(bait);
            look(p, c(-7, 3.2, 9), c(0, 2, 0));
        });
        pose("10_mask_front", 0, "wake", 75, 0, 3.4, 11);
        pose("11_mask_side", 0, "wake", 95, 11, 3.2, 1);
        pose("12_charge_lowered", 0, "charge", 30, 6, 2.6, 9);
        pose("13_charge_side", 0, "charge", 30, 11, 2.5, 1);
        pose("14_stomp", 0, "stomp", 20, 9, 3, 6);
        pose("15_sweep", 0, "sweep", 19, 7, 5, 8);
        shot("16_cracked_twice", 40, p -> {
            boss.setPhase(0);
            boss.moveTo(c(0, 0, 0));
            boss.face(0);
            ram(boss);
            ram(boss);
            look(p, c(-3, 2.6, 8.5), c(0, 1.8, 2));
        });
        shot("16b_turn_1", 9, p -> {
            boss.setPhase(0);
            boss.moveTo(c(0, 0, 0));
            boss.face(0);
            boss.endMove();
            rest(400);
            bait.moveTo(c(-6, 0, -17));
            look(p, c(-7, 8.5, 6), c(0, 1.5, 0));
        });
        shot("16c_turn_2", 8, p -> { });
        shot("16d_turn_3", 9, p -> { });
        shot("16e_turn_4", 12, p -> { });
        shot("16f_sweep_coiled", 15, p -> {
            bait.moveTo(c(0, 0, 18));
            boss.face(0);
            boss.startMove(find("sweep"));
        });
        shot("16g_sweep_whip", 7, p -> { });
        shot("16h_sweep_through", 6, p -> { });
        pose("17_curling", 1, "curl", 20, 8, 3, 7);
        pose("18_wheel", 1, "curl", 52, 8, 3, 5);
        pose("19_wheel_toppled", 1, "topple", 30, 7, 4.5, 6);
        pose("20_blind", 2, "unfurl", 74, 7, 3, 9);
        pose("21_lodged_heart_open", 2, "lodged", 30, 6, 2.6, 8);
        pose("22_pounce_ready", 2, "pounce", 22, 8, 3, 7);
        pose("23_falling_apart", 2, "death", 75, 8, 3, 8);
        smeltcoil();
    }

    private static IGoByJake.forlornfossil.smeltcoil.Smeltcoil coil;

    private static Vec3 s(double x, double y, double z) {
        return Vec3.atBottomCenterOf(new BlockPos(8, -30, 408)).add(x, y, z);
    }

    private static BossMove<?> coilMove(String id) {
        FossilBoss keep = boss;
        try {
            var f = IGoByJake.forlornfossil.boss.PhasedBoss.class.getDeclaredField("moves");
            f.setAccessible(true);
            for (Object o : (List<?>) f.get(coil)) if (((BossMove<?>) o).id.equals(id)) return (BossMove<?>) o;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        throw new IllegalStateException(id + keep);
    }

    private static void smeltcoil() {
        shot("30_shelf", 120, p -> {
            if (boss != null) boss.discard();
            p.setGameMode(GameType.SPECTATOR);
            look(p, s(0, 14, 34), s(0, 0, 0));
        });
        shot("31_shelf_ground", 30, p -> look(p, s(-3, 1.8, 24), s(3, 1.5, 0)));
        shot("32_rising", 58, p -> {
            coil = p.serverLevel().getEntitiesOfClass(IGoByJake.forlornfossil.smeltcoil.Smeltcoil.class, AABB.ofSize(s(0, 0, 0), 80, 60, 80)).get(0);
            bait = net.minecraft.world.entity.EntityType.IRON_GOLEM.create(p.level());
            bait.setNoAi(true);
            bait.setInvulnerable(true);
            bait.moveTo(s(9, 0, 5));
            p.level().addFreshEntity(bait);
            coil.setTarget(bait);
            look(p, s(-12, 4, 15), s(0, 5, 0));
        });
        shot("33_out", 14, p -> { });
        shot("34_roar", 30, p -> look(p, s(12, 5, 14), s(0, 8, 0)));
        shot("35_flying", 60, p -> look(p, s(0, 3, 24), s(0, 8, 0)));
        for (int i = 0; i < 4; i++) shot("36_beam_" + i, 14, p -> { });
        shot("37_bomb", 40, p -> {
            coil.startMove(coilMove("bomb"));
            look(p, s(-3, 4, 17), s(7, 4, 4));
        });
        shot("38_crash", 14, p -> { });
        shot("39_thrash_1", 24, p -> look(p, s(0, 5.5, 14), s(9, 0.5, 5)));
        shot("40_thrash_2", 12, p -> { });
        shot("41_thrash_3", 12, p -> { });
        shot("42_burrow", 34, p -> {
            coil.startMove(coilMove("burrow"));
            look(p, s(-6, 6, 16), s(6, 2, 2));
        });
        shot("43_burrow_2", 12, p -> { });
        shot("44_wake", 36, p -> {
            coil.startMove(coilMove("stalk"));
            bait.moveTo(s(-8, 0, -4));
            look(p, s(-1, 6, 13), s(-3, 0, 0));
        });
        shot("44b_wake", 22, p -> { });
        shot("45_breach_or_near", 34, p -> { });
        shot("46_sweep", 55, p -> { });
        shot("47_after", 26, p -> { });
        shot("48_constrict", 95, p -> {
            coil.setPhase(2);
            coil.startMove(coilMove("constrict"));
            look(p, s(-8, 15, 14), s(-7, 0, -4));
        });
        shot("49_death", 80, p -> {
            coil.startMove(coilMove("death"));
            look(p, s(-8, 6, 14), s(-5, 8, -2));
        });
    }

    private static IGoByJake.forlornfossil.cratersting.Cratersting scorpion;

    private static Vec3 k(double x, double y, double z) {
        return Vec3.atBottomCenterOf(new BlockPos(8, -30, 808)).add(x, y, z);
    }

    private static void sting(String id) {
        try {
            var f = IGoByJake.forlornfossil.boss.PhasedBoss.class.getDeclaredField("moves");
            f.setAccessible(true);
            for (Object o : (List<?>) f.get(scorpion)) if (((BossMove<?>) o).id.equals(id)) {
                scorpion.startMove((BossMove<?>) o);
                return;
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        throw new IllegalStateException(id);
    }

    /** Starts a move with it in the middle, facing south, its prey at this place; then so many pictures, so far apart. */
    private static void act(String name, String move, Vec3 prey, Vec3 from, Vec3 to, int first, int apart, int count) {
        shot(name + "_0", first, p -> {
            scorpion.endMove();
            scorpion.moveTo(k(0, 0, 0));
            scorpion.face(0);
            scorpion.setHealth(scorpion.getMaxHealth());
            bait.moveTo(prey);
            scorpion.setTarget(bait);
            sting(move);
            look(p, from, to);
        });
        for (int i = 1; i < count; i++) shot(name + "_" + i, apart, p -> { });
    }

    private static void cratersting() {
        shot("60_crater", 120, p -> {
            p.setGameMode(GameType.SPECTATOR);
            p.serverLevel().setDayTime(6000);
            look(p, k(0, 17, 33), k(0, 0, 0));
        });
        shot("61_asleep", 40, p -> look(p, k(-5, 3, 8), k(0, 0.8, 0)));
        shot("62_waking_0", 44, p -> {
            scorpion = p.serverLevel().getEntitiesOfClass(IGoByJake.forlornfossil.cratersting.Cratersting.class, AABB.ofSize(k(0, 0, 0), 80, 60, 80)).get(0);
            bait = net.minecraft.world.entity.EntityType.IRON_GOLEM.create(p.level());
            bait.setNoAi(true);
            bait.setInvulnerable(true);
            bait.setInvisible(true);
            bait.moveTo(k(0, 0, 8));
            p.level().addFreshEntity(bait);
            scorpion.setTarget(bait);
            look(p, k(-6, 3.5, 9), k(0, 1.6, 0));
        });
        for (int i = 1; i < 5; i++) shot("62_waking_" + i, 14, p -> { });
        shot("63_front", 50, p -> look(p, k(0, 2.6, 10.5), k(0, 2.2, 0)));
        Vec3 high = k(-6, 9, 8), mid = k(0, 1.2, 0);
        act("64_pivot", "pivot", k(2, 0, -8), high, mid, 8, 5, 9);
        act("65_maul", "maul", k(0, 0, 5), k(-9, 4, 6), k(0, 1.5, 4), 20, 6, 4);
        act("66_swipe", "swipe", k(0, 0, 4), k(-6, 5, 9), k(0, 1.5, 1.5), 13, 5, 4);
        act("67_sting", "sting", k(0, 0, 5), k(-10, 3.5, 3), k(0, 2.5, 0.5), 20, 6, 3);
        act("68_vault", "vault", k(0, 0, 5), k(-12, 4, 5), k(0, 2.5, 4), 16, 7, 5);
        act("69_guard", "guard", k(0, 0, 6), k(-4, 3, 9), k(0, 1.5, 1), 30, 6, 1);
        act("70_stars", "constellation", k(3, 0, 6), k(-9, 9, 15), k(0, 1, 2), 60, 28, 3);
        act("71_brood", "brood", k(0, 0, 8), k(-6, 4, 8), mid, 40, 8, 1);
        shot("72_shell_off", 60, p -> {
            scorpion.setPhase(2);
            look(p, k(-6, 6, 8), k(0, 1.5, 0));
        });
        act("73_waltz", "waltz", k(2, 0, 12), k(-10, 12, 10), k(0, 0.5, 4), 20, 8, 8);
        act("74_collapse", "collapse", k(0, 0, 9), k(-6, 6, -7), mid, 50, 6, 1);
        act("75_death", "death", k(0, 0, 9), k(-6, 5, 8), mid, 60, 26, 3);
    }

    private static void rest(int ticks) {
        try {
            var f = IGoByJake.forlornfossil.boss.PhasedBoss.class.getDeclaredField("rest");
            f.setAccessible(true);
            f.setInt(boss, ticks);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** One hit on the lowered mask, without anyone riding. */
    private static void ram(FossilBoss b) {
        try {
            var m = IGoByJake.forlornfossil.boss.PhasedBoss.class.getDeclaredMethod("hitBy", LivingEntity.class);
            m.setAccessible(true);
            m.invoke(b, b);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
