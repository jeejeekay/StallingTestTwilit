package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.boss.BossMove;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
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
                java.util.Map<String, Runnable> all = new java.util.LinkedHashMap<>();
                all.put("smeltcoil", Demo::smeltcoil);
                all.put("moonshear", MoonDemo::moonshear);
                all.put("ray", MoonDemo::ray);
                all.put("rat", RatKingDemo::script);
                all.put("fossil", FossilDemo::script);
                all.put("mole", BestiaryDemo::mole);
                all.put("radamander", VenusDemo::radamander);
                all.put("rams", MercuryDemo::rams);
                all.put("driftback", () -> {
                    EarthDemo.driftback();
                    EarthDemo.drifting();
                });
                all.put("wreckhermit", EarthDemo::wreckhermit);
                all.put("worlds", () -> { });
                if (all.keySet().containsAll(List.of(only.split("_")))) for (String one : only.split("_")) all.get(one).run();
                else all.values().forEach(Runnable::run);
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

    static void look(ServerPlayer p, Vec3 from, Vec3 to) {
        Vec3 d = to.subtract(from);
        p.stopRiding();
        p.teleportTo(p.serverLevel(), from.x, from.y - 1.62, from.z, (float) Math.toDegrees(Math.atan2(-d.x, d.z)), (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())));
    }

    static void shot(String name, int wait, Consumer<ServerPlayer> set) {
        SHOTS.add(new Shot(name, wait, set));
    }

    private static IGoByJake.forlornfossil.smeltcoil.Smeltcoil coil;

    private static Vec3 s(double x, double y, double z) {
        return Vec3.atBottomCenterOf(new BlockPos(8, -30, 408)).add(x, y, z);
    }

    private static BossMove<?> coilMove(String id) {
        try {
            var f = IGoByJake.forlornfossil.boss.PhasedBoss.class.getDeclaredField("moves");
            f.setAccessible(true);
            for (Object o : (List<?>) f.get(coil)) if (((BossMove<?>) o).id.equals(id)) return (BossMove<?>) o;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        throw new IllegalStateException(id);
    }

    /** The test before this may have beaten what lived here: build the place again. */
    private static void again(ServerPlayer p, String arena, Vec3 at) {
        p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack().withLevel(p.serverLevel()).withPosition(at), "forlornfossil arena " + arena);
    }

    private static void smeltcoil() {
        shot("30_shelf", 120, p -> {
            p.setGameMode(GameType.SPECTATOR);
            look(p, s(0, 14, 34), s(0, 0, 0));
            if (p.serverLevel().getEntitiesOfClass(IGoByJake.forlornfossil.smeltcoil.Smeltcoil.class, AABB.ofSize(s(0, 0, 0), 80, 60, 80)).isEmpty()) again(p, "smeltcoil", s(0, 0, 0));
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
        shot("46_sweep", 30, p -> {
            coil.startMove(coilMove("sweep"));
            look(p, coil.position().add(9, 5, 9), coil.position().add(0, 1, 0));
        });
        shot("46_sweep_0", 24, p -> { });
        for (int i = 1; i < 6; i++) shot("46_sweep_" + i, 8, p -> { });
        shot("46_spurt", 18, p -> {
            coil.startMove(coilMove("spurt"));
            look(p, coil.position().add(9, 7, 9), coil.position().add(0, 3, 0));
        });
        for (int i = 1; i < 4; i++) shot("46_spurt_" + i, 4, p -> { });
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
}
