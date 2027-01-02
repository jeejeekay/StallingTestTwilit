package IGoByJake.quicreate.boss.client;

import IGoByJake.quicreate.boss.Bosses;
import IGoByJake.quicreate.boss.core.BossMove;
import IGoByJake.quicreate.boss.core.PhasedBoss;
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
@Mod.EventBusSubscriber(modid = Bosses.MODID, value = Dist.CLIENT)
public final class Demo {
    private static final List<Shot> SHOTS = new ArrayList<>();
    private static int at = -1, ticks, idle;
    private static boolean opened;
    /** Something for the boss to fight, so it doesn't go back to sleep under a spectator. */
    private static IGoByJake.quicreate.boss.Dummy bait;

    private record Shot(String name, int hold, Consumer<ServerPlayer> set) {
    }

    private Demo() {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || System.getProperty("quicreate.demo") == null) return;
        Minecraft mc = Minecraft.getInstance();
        try {
            if (mc.level == null || mc.player == null) {
                if (mc.screen != null && ++idle % 60 == 0) press(mc.screen);
                if (mc.screen instanceof net.minecraft.client.gui.screens.TitleScreen && mc.getOverlay() == null && idle > 120 && !opened) {
                    opened = true;
                    mc.createWorldOpenFlows().loadLevel(mc.screen, System.getProperty("quicreate.world", "demo"));
                }
                return;
            }
            if (mc.screen != null && !(mc.screen instanceof TrinketDemo.Tips)) mc.setScreen(null);
            MoonDemo.watches();
            MoonDemo.heads(mc);
            VenusDemo.watches();
            Perf.tick(mc);
            if (at < 0) {
                if (++ticks < 100) return;
                String only = System.getProperty("quicreate.demo");
                java.util.Map<String, Runnable> all = new java.util.LinkedHashMap<>();
                all.put("dredge", Demo::dredge);
                all.put("cratershear", MoonDemo::cratershear);
                all.put("ray", MoonDemo::ray);
                all.put("flowshear", MoonDemo::leaps);
                all.put("rat", RatKingDemo::script);
                all.put("fossil", FossilDemo::script);
                all.put("mole", BestiaryDemo::mole);
                all.put("toxolotl", VenusDemo::toxolotl);
                all.put("rams", MercuryDemo::rams);
                all.put("driftback", EarthDemo::driftback);
                all.put("wreckhermit", EarthDemo::wreckhermit);
                all.put("under", Demo::under);
                all.put("trinkets", TrinketDemo::script);
                all.put("looks", LooksDemo::script);
                all.put("intros", Demo::intros);
                all.put("echo", Demo::echo);
                all.put("hoard", Demo::hoard);
                all.put("coil", Demo::coil);
                all.put("turbine", Demo::turbine);
                all.put("pump", Demo::pump);
                all.put("chakram", ChakramDemo::script);
                all.put("snail", Demo::snail);
                all.put("mowzie", Demo::mowzie);
                all.put("roars", () -> {
                    ROARS = true;
                    intros();
                });
                if (System.getProperty("quicreate.world", "demo").equals("homes")) all = HomeDemo.all();
                if (Recorder.ON) all = RecordDemo.all();
                for (var e : all.entrySet()) if (only.equals("all") || List.of(only.split("_")).contains(e.getKey())) e.getValue().run();
                at = 0;
                ticks = 0;
            }
            Shot s = SHOTS.get(at);
            if (ticks == 0) Recorder.next();
            if (ticks == 0) mc.getSingleplayerServer().execute(() -> s.set.accept(mc.getSingleplayerServer().getPlayerList().getPlayers().get(0)));
            Recorder.tick(mc);
            if (++ticks >= s.hold || Recorder.over() && s.hold == 400) {
                MOVED.append(String.format("%s: %.2f sideways, %.2f in all; Distortion Effects %.1f, Damage Tilt %.1f%n", s.name, shook, tipped, mc.options.screenEffectScale().get(), mc.options.damageTiltStrength().get()));
                shook = tipped = 0;
                Screenshot.grab(mc.gameDirectory, s.name + ".png", mc.getMainRenderTarget(), m -> { });
                ticks = 0;
                if (++at >= SHOTS.size()) {
                    if (Recorder.ON) Recorder.write(Path.of("moves"));
                    Files.writeString(Path.of("demo-done.txt"), "ok\n" + MOVED);
                    at = 0;
                    System.setProperty("quicreate.demo.over", "true");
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

    /** The server is held up once, for so many milliseconds, as it comes to the middle of a leap; or a little in every tick. */
    static volatile int held, slow;

    @SubscribeEvent
    public static void serves(TickEvent.ServerTickEvent event) throws InterruptedException {
        if (event.phase != TickEvent.Phase.START || System.getProperty("quicreate.demo") == null) return;
        if (Recorder.ON) Recorder.serve(event.getServer().overworld());
        if (slow > 0) Thread.sleep(slow);
        if (held > 0 && MoonDemo.held instanceof IGoByJake.quicreate.boss.moon.Cratershear b && b.doing("leap") && b.stage().ordinal() == 1 && b.stageTicks() == 18) {
            Thread.sleep(held);
            held = 0;
        }
    }

    @SubscribeEvent
    public static void draws(net.minecraftforge.client.event.RenderLevelStageEvent event) {
        MoonDemo.draws(event);
    }

    private static double yaw, pitch, roll, shook, tipped;
    private static final StringBuilder MOVED = new StringBuilder();

    /** Into the result file: the log of this game is not kept. */
    @SubscribeEvent
    public static void frame(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.END) Perf.frame();
    }

    static void note(String what) {
        MOVED.append(what).append(System.lineSeparator());
    }

    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.HIGHEST)
    public static void before(net.minecraftforge.client.event.ViewportEvent.ComputeCameraAngles event) {
        yaw = event.getYaw();
        pitch = event.getPitch();
        roll = event.getRoll();
    }

    /** What the bosses do to the camera, in degrees: only the shake turns it sideways, a tilt never does. */
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void after(net.minecraftforge.client.event.ViewportEvent.ComputeCameraAngles event) {
        shook = Math.max(shook, Math.abs(event.getYaw() - yaw));
        tipped = Math.max(tipped, Math.max(Math.abs(event.getPitch() - pitch), Math.abs(event.getRoll() - roll)));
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

    /** Only how every boss begins. */
    static boolean INTROS;

    /** From how far the health bar of a boss of Mowzie's Mobs shows: near, a little away, far, from afar, near again. */
    private static void mowzie() {
        Vec3 at = new Vec3(400.5, 200, 400.5);
        shot("mowzie_0_floor", 60, p -> {
            p.setGameMode(GameType.CREATIVE);
            p.getAbilities().flying = true;
            p.onUpdateAbilities();
            look(p, at.add(20, 4, 0), at);
        });
        shot("mowzie_1_near20", 60, p -> {
            for (BlockPos b : BlockPos.betweenClosed(BlockPos.containing(at.add(-9, -1, -9)), BlockPos.containing(at.add(9, -1, 9)))) p.serverLevel().setBlockAndUpdate(b, net.minecraft.world.level.block.Blocks.SNOW_BLOCK.defaultBlockState());
            var e = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(new net.minecraft.resources.ResourceLocation("mowziesmobs:frostmaw")).create(p.level());
            e.moveTo(at.x, at.y, at.z, 0, 0);
            p.level().addFreshEntity(e);
        });
        for (int d : new int[]{40, 60, 40, 25}) shot("mowzie_" + SHOTS.size() + "_" + d, 40, p -> look(p, at.add(d, 4, 0), at));
    }

    /** How far open the rings of a sonic boom are after so many ticks. */
    private static void echo() {
        shot("echo_go", 60, p -> {
            p.setGameMode(GameType.SPECTATOR);
            look(p, s(0, 9, 34), s(0, 9, 27));
        });
        for (int k = 1; k < 15; k += 2) {
            shot("echo_" + (k < 10 ? "0" : "") + k, k, p -> p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.SONIC_BOOM, s(0, 9, 27).x, s(0, 9, 27).y, s(0, 9, 27).z, 1, 0, 0, 0, 0));
            shot("echo_z" + k, 24, p -> { });
        }
    }

    /** The Rubber Snail next to the fish mod's own two, in shallow water. */
    private static void snail() {
        BlockPos at = new BlockPos(8, 150, 408);
        Vec3 c = Vec3.atBottomCenterOf(at);
        shot("snail_side", 90, p -> {
            p.setGameMode(GameType.SPECTATOR);
            p.serverLevel().setDayTime(5000);
            for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) p.level().setBlock(at.offset(x, -1, z), net.minecraft.world.level.block.Blocks.SAND.defaultBlockState(), 3);
            int i = 0;
            for (String id : new String[]{"orefishfarm:rubber_snail", "orefishfarm:slime_snail", "orefishfarm:debris_snail"})
                p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack().withLevel(p.serverLevel()).withPosition(c.add(i++ * 1.3 - 1.3, 0, 0)).withSuppressedOutput(), "summon orefishfarm:data_fish ~ ~ ~ {NoAI:1b,Invulnerable:1b,PersistenceRequired:1b,Species:\"" + id + "\"}");
            look(p, c.add(-1.3, 1.1, -2), c.add(-0.6, 0.1, 0));
        });
        shot("snail_other", 15, p -> look(p, c.add(-3, 1.2, 1.2), c.add(-1, 0.1, 0)));
        shot("snail_hand", 25, p -> {
            p.setGameMode(GameType.CREATIVE);
            p.getInventory().setItem(0, new net.minecraft.world.item.ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("orefishfarm:rubber_snail"))));
            p.getInventory().selected = 0;
            p.teleportTo(c.x, c.y, c.z - 3);
        });
    }

    /** The Rat King's loot box, shut from two sides and as it opens. */
    private static void coil() {
        BlockPos at = new BlockPos(8, 150, 448);
        Vec3 c = Vec3.atCenterOf(at);
        var coil = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation("quicreate", "neodymium_generator_coil")).defaultBlockState();
        var axis = net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS;
        shot("coil_front", 80, p -> {
            p.setGameMode(GameType.SPECTATOR);
            p.serverLevel().setDayTime(5000);
            for (int x = -7; x <= 7; x++) for (int z = -6; z <= 6; z++) p.level().setBlock(at.offset(x, -3, z), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
            p.level().setBlock(at, coil.setValue(axis, net.minecraft.core.Direction.Axis.Z), 3);
            p.level().setBlock(at.offset(4, 0, 0), coil.setValue(axis, net.minecraft.core.Direction.Axis.X), 3);
            p.level().setBlock(at.offset(-4, 0, 0), coil.setValue(axis, net.minecraft.core.Direction.Axis.Y), 3);
            look(p, c.add(1.2, 0.8, -3.4), c);
        });
        shot("coil_back", 20, p -> look(p, c.add(-1.4, 1.2, 3.4), c));
        shot("coil_x", 20, p -> look(p, c.add(6.8, 1.2, -2), c.add(4, 0, 0)));
        shot("coil_item", 30, p -> {
            p.setGameMode(GameType.CREATIVE);
            p.getAbilities().flying = true;
            p.onUpdateAbilities();
            p.getInventory().clearContent();
            p.getInventory().setItem(p.getInventory().selected, new net.minecraft.world.item.ItemStack(coil.getBlock()));
            look(p, c.add(-5.6, 2.6, -2.6), c.add(-4, 0, 0));
        });
    }

    /** The Void Heat Pump, put down by hand, at its four heats and on a pipe. */
    private static void pump() {
        BlockPos at = new BlockPos(8, 150, 528);
        Vec3 c = Vec3.atCenterOf(at);
        var b = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation("quicreate", "void_heat_pump"));
        shot("pump_slots", 80, p -> {
            p.setGameMode(GameType.CREATIVE);
            p.getAbilities().flying = true;
            p.onUpdateAbilities();
            p.serverLevel().setDayTime(5000);
            p.getInventory().clearContent();
            for (int x = -7; x <= 7; x++) for (int z = -6; z <= 6; z++) p.level().setBlock(at.offset(x, -1, z), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
            look(p, c.add(0.9, 1.5, 2.4), c);
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(b));
            p.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(p, net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(Vec3.atBottomCenterOf(at), net.minecraft.core.Direction.UP, at.below(), false)));
            var be = (IGoByJake.quicreate.heat.VoidHeatPumpBlockEntity) p.level().getBlockEntity(at);
            be.link().setFrequency(true, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BLAZE_POWDER));
            be.link().setFrequency(false, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND));
            p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4).withSuppressedOutput(), "setblock 8 150 529 create_new_age:heat_pipe");
            p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4).withSuppressedOutput(), "setblock 8 150 530 create_new_age:heat_pipe");
            be.setHeat(be.getHeat() + 16000);
        });
        shot("pump_pipe", 30, p -> look(p, c.add(-1.9, 1.6, -1.9), c));
        shot("pump_heats", 30, p -> {
            p.setGameMode(GameType.SPECTATOR);
            for (int k = 0; k < 4; k++) {
                p.level().setBlock(at.offset(-4, 0, k * 2 - 3), b.defaultBlockState(), 3);
                var one = (IGoByJake.quicreate.heat.VoidHeatPumpBlockEntity) p.level().getBlockEntity(at.offset(-4, 0, k * 2 - 3));
                one.link().setFrequency(true, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.APPLE, k + 1));
                one.link().setFrequency(false, new net.minecraft.world.item.ItemStack(List.of(net.minecraft.world.item.Items.COAL, net.minecraft.world.item.Items.BRICK, net.minecraft.world.item.Items.BOOK, net.minecraft.world.item.Items.BOWL).get(k)));
                one.getHeat();
                one.setHeat(k * 3000);
            }
            look(p, c.add(-1.4, 1.1, 0), c.add(-4, 0, 0));
        });
        shot("pump_goggles", 40, p -> {
            p.setGameMode(GameType.CREATIVE);
            p.getAbilities().flying = true;
            p.onUpdateAbilities();
            p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new net.minecraft.world.item.ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("create", "goggles"))));
            look(p, c.add(-2.2, 0.5, 0), c);
        });
    }

    /** The Rocket Turbine: off, on fuel, on cryo fuel; its readout; in the hand. */
    private static void turbine() {
        BlockPos at = new BlockPos(8, 150, 488);
        Vec3 c = Vec3.atCenterOf(at.south());
        var turbine = (IGoByJake.quicreate.turbine.TurbineBlock) net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation("quicreate", "rocket_turbine"));
        java.util.function.BiConsumer<ServerPlayer, String> burn = (p, fuel) -> {
            p.level().removeBlock(at.north(), false);                // the shaft comes back below: what is forced here would fight with it
            for (BlockPos f : new BlockPos[]{at, at.offset(5, 0, 0)}) {
                var tag = p.level().getBlockEntity(f).saveWithoutMetadata();
                tag.putInt("Level", 18);
                tag.putInt("FuelBars", 18);
                tag.putInt("CoolingBars", 18);
                tag.putBoolean("Cryo", fuel.contains("cryo"));
                p.level().getBlockEntity(f).load(tag);
                var middle = IGoByJake.quicreate.turbine.TurbineBlock.part(f, p.level().getBlockState(f), IGoByJake.quicreate.turbine.TurbineBlock.Part.MIDDLE);
                var full = new net.minecraft.nbt.CompoundTag();
                full.put("Fuel", new net.minecraftforge.fluids.FluidStack(net.minecraftforge.registries.ForgeRegistries.FLUIDS.getValue(new net.minecraft.resources.ResourceLocation(fuel)), 1000).writeToNBT(new net.minecraft.nbt.CompoundTag()));
                p.level().getBlockEntity(middle).load(full);
                ((com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity) p.level().getBlockEntity(f)).updateGeneratedRotation();
            }
            p.level().setBlock(at.north(), net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation("create", "shaft")).defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS, net.minecraft.core.Direction.Axis.Z), 3);
        };
        shot("turbine_off", 90, p -> {
            p.setGameMode(GameType.SPECTATOR);
            p.serverLevel().setDayTime(5000);
            for (int x = -7; x <= 9; x++) for (int z = -6; z <= 8; z++) p.level().setBlock(at.offset(x, -1, z), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
            for (int k = 0; k < 2; k++) {
                var s = turbine.defaultBlockState().setValue(IGoByJake.quicreate.turbine.TurbineBlock.HORIZONTAL_FACING, k == 0 ? net.minecraft.core.Direction.NORTH : net.minecraft.core.Direction.WEST);
                BlockPos f = at.offset(5 * k, 0, 0);
                p.level().setBlock(f, s, 3);
                turbine.setPlacedBy(p.level(), f, s, p, net.minecraft.world.item.ItemStack.EMPTY);
            }
            var b = net.minecraftforge.registries.ForgeRegistries.BLOCKS;
            p.level().setBlock(at.north(), b.getValue(new net.minecraft.resources.ResourceLocation("create", "shaft")).defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS, net.minecraft.core.Direction.Axis.Z), 3);
            look(p, c.add(-2.9, 1.3, -1.9), c);
        });
        shot("turbine_fuel_side", 30, p -> {
            burn.accept(p, "ad_astra:fuel");
            look(p, c.add(-3, 1.1, 0.4), c.add(0, 0, 0.3));
        });
        shot("turbine_fuel_back", 25, p -> look(p, c.add(-2.4, 1.0, 3.2), c.add(0, 0, 0.6)));
        shot("turbine_fuel_near", 20, p -> look(p, c.add(-1.7, 0.7, 0.6), c.add(0, 0, 1)));
        shot("turbine_front", 20, p -> look(p, c.add(-1.2, 0.7, -3.3), c.add(0, 0, -0.5)));
        shot("turbine_hooked", 60, p -> {
            net.minecraft.server.MinecraftServer s = p.server;
            for (String cmd : new String[]{"setblock 8 151 489 create:fluid_pipe[up=true,down=true,north=false,south=false,east=false,west=false]", "setblock 8 152 489 create:fluid_pipe[up=true,down=true,north=false,south=false,east=false,west=false]", "setblock 8 150 491 create_new_age:heat_pipe", "setblock 8 150 492 create_new_age:heat_pipe"})
                s.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4).withSuppressedOutput(), cmd);
            look(p, c.add(-3.6, 2.2, 2.6), c.add(0, 0.2, 0.2));
        });
        shot("turbine_cryo", 30, p -> {
            burn.accept(p, "ad_astra:cryo_fuel");
            look(p, c.add(-3, 1.1, 0.4), c.add(0, 0, 0.3));
        });
        shot("turbine_west", 20, p -> look(p, Vec3.atCenterOf(at.offset(6, 0, 0)).add(0.4, 1.3, -3), Vec3.atCenterOf(at.offset(6, 0, 0))));
        shot("turbine_goggles", 50, p -> {
            p.setGameMode(GameType.CREATIVE);
            p.getAbilities().flying = true;
            p.onUpdateAbilities();
            p.getInventory().clearContent();
            p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new net.minecraft.world.item.ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("create", "goggles"))));
            p.getInventory().setItem(p.getInventory().selected, new net.minecraft.world.item.ItemStack(turbine));
            look(p, c.add(-3.2, 0.2, -0.2), c);
        });
        shot("turbine_goggles_back", 30, p -> look(p, c.add(-2.6, 0.4, 2.2), c.add(0, 0, 1)));
        shot("turbine_night", 50, p -> {
            p.setGameMode(GameType.SPECTATOR);
            p.serverLevel().setDayTime(18000);
            burn.accept(p, "ad_astra:fuel");
            look(p, c.add(-3.1, 1.3, 1.8), c.add(0, 0, 0.3));
        });
    }

    private static void hoard() {
        BlockPos at = new BlockPos(8, 150, 408);
        Vec3 c = Vec3.atBottomCenterOf(at);
        net.minecraft.world.level.block.state.BlockState box = Bosses.RAT_HOARD.get().defaultBlockState();
        shot("hoard_front", 80, p -> {
            p.setGameMode(GameType.SPECTATOR);
            p.serverLevel().setDayTime(5000);
            for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) p.level().setBlock(at.offset(x, -1, z), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
            p.level().setBlock(at, box, 3);
            p.level().setBlock(at.offset(-3, 0, 2), box.setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, net.minecraft.core.Direction.EAST), 3);
            look(p, c.add(-1.3, 1.6, -2.2), c.add(0, 0.4, 0));
        });
        shot("hoard_side", 20, p -> look(p, c.add(2.2, 1.5, -1.6), c.add(0, 0.4, 0)));
        shot("hoard_open", 24, p -> {
            look(p, c.add(-1.6, 1.9, -2.9), c.add(0, 0.6, 0));
            p.level().getBlockState(at).use(p.level(), p, net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(c, net.minecraft.core.Direction.UP, at, false));
        });
        shot("hoard_open2", 10, p -> { });
        shot("hoard_gone", 50, p -> { });
    }

    static boolean ROARS;

    /** Only there with mock/roars/roars.patch on the mod. */
    static void roar(int k) {
        try {
            PhasedBoss.class.getField("INTRO").set(null, k);
        } catch (ReflectiveOperationException e) {
            note("no mock-up of the roars in this build");
        }
    }

    private static void roars() {
        shot("roar_crab_side", 40, p -> {
            var c = new IGoByJake.quicreate.boss.entity.Critter(Bosses.CRITTER.get(), p.level());
            c.setNoAi(true);
            c.moveTo(s(0, 0, 14).x, s(0, 0, 14).y, s(0, 0, 14).z, 0, 0);
            c.setYBodyRot(0);
            p.level().addFreshEntity(c);
            look(p, s(1.9, 1, 13.2), s(0, 0.2, 14));
        });
        shot("roar_crab_top", 6, p -> look(p, s(0.6, 2.2, 13), s(0, 0.2, 14)));
        for (int v = 1; v <= 2; v++) {
            int k = v;
            shot("roar_dredge_" + v + "_go", 56, p -> {
                Demo.roar(k);
                coil.endMove();
                coil.startMove(coilMove("rise"));
                look(p, s(17, 9, 17), s(0, 9, 0));
            });
            for (int i = 0; i < 42; i++) shot(String.format("roar_dredge_%d_%02d", v, i), 2, p -> { });
        }
    }

    private static void intros() {
        INTROS = true;
        dredge();
        if (ROARS) roars();
        for (int i = 1; i <= 7; i++) shot("intro_dredge_" + i, 9, p -> { });
        MoonDemo.cratershear();
        MoonDemo.ray();
        RatKingDemo.script();
        FossilDemo.script();
        BestiaryDemo.mole();
        VenusDemo.toxolotl();
        MercuryDemo.rams();
        EarthDemo.driftback();
        EarthDemo.wreckhermit();
    }

    static void shot(String name, int wait, Consumer<ServerPlayer> set) {
        if (ROARS && !name.matches(".*_(00_place|02_asleep|03_wakes_0)|3[01]_.*|32_rising|roar_.*")) return;
        if (INTROS && !ROARS && !name.matches(".*_0[0-3]_.*|3[01]_.*|32_rising|intro_.*")) return;
        SHOTS.add(new Shot(name, wait, set));
    }

    private static IGoByJake.quicreate.boss.dredge.Dredge coil;

    private static Vec3 s(double x, double y, double z) {
        return Vec3.atBottomCenterOf(new BlockPos(8, -30, 408)).add(x, y, z);
    }

    private static BossMove<?> coilMove(String id) {
        try {
            var f = IGoByJake.quicreate.boss.core.PhasedBoss.class.getDeclaredField("moves");
            f.setAccessible(true);
            for (Object o : (List<?>) f.get(coil)) if (((BossMove<?>) o).id.equals(id)) return (BossMove<?>) o;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        throw new IllegalStateException(id);
    }

    /** The test before this may have beaten what lived here: build the place again. */
    private static void again(ServerPlayer p, String arena, Vec3 at) {
        p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack().withLevel(p.serverLevel()).withPosition(at), "quicreate arena " + arena);
    }

    /** The halls that lie underground, whole, from below: here they hang in the air. */
    private static void under() {
        String[] names = {"boneyard", "warren", "shrine", "pit", "yard"};
        IGoByJake.quicreate.boss.Fight<?>[] f = {IGoByJake.quicreate.boss.FossilTest.F, IGoByJake.quicreate.boss.RatKingTest.F, IGoByJake.quicreate.boss.MarsTest.M, IGoByJake.quicreate.boss.VenusTest.H, IGoByJake.quicreate.boss.MercuryTest.R};
        for (int i = 0; i < f.length; i++) {
            Vec3 c = Vec3.atBottomCenterOf(f[i].centre);
            var fight = f[i];
            shot("90_under_" + names[i], 200, p -> {
                fight.arena.build(p.serverLevel(), fight.centre);
                p.setGameMode(GameType.SPECTATOR);
                p.serverLevel().setDayTime(5000);
                p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, 100000, 0, false, false));
                look(p, c.add(34, -22, 38), c.add(0, -6, 0));
            });
            shot("90_under_" + names[i] + "_2", 60, p -> look(p, c.add(4, -27, 22), c.add(-2, -8, -6)));
        }
    }

    private static void dredge() {
        shot("30_shelf", 120, p -> {
            p.setGameMode(GameType.SPECTATOR);
            look(p, s(0, 14, 34), s(0, 0, 0));
            if (p.serverLevel().getEntitiesOfClass(IGoByJake.quicreate.boss.dredge.Dredge.class, AABB.ofSize(s(0, 0, 0), 80, 60, 80)).isEmpty()) again(p, "dredge", s(0, 0, 0));
        });
        shot("31_shelf_ground", 30, p -> look(p, s(-3, 1.8, 24), s(3, 1.5, 0)));
        shot("32_rising", 58, p -> {
            coil = p.serverLevel().getEntitiesOfClass(IGoByJake.quicreate.boss.dredge.Dredge.class, AABB.ofSize(s(0, 0, 0), 80, 60, 80)).get(0);
            bait = new IGoByJake.quicreate.boss.Dummy(p.level());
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
        shot("36_beam_go", 24, p -> coil.startMove(coilMove("circle")));
        for (int i = 0; i < 12; i++) shot("36_beam_" + i, 2, p -> { });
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
        shot("46_spin", 18, p -> {
            coil.startMove(coilMove("spin"));
            look(p, coil.position().add(-13, 9, -15), coil.position().add(-2, 1, -1));
        });
        for (int i = 0; i < 12; i++) shot("46_spin_" + i, 2, p -> { });
        shot("46b_ball", 40, p -> {
            coil.startMove(coilMove("launch"));
            look(p, s(2, 5, 20), s(0, 6, 0));
        });
        shot("46b_ball_0", 42, p -> coil.startMove(coilMove("ball")));
        for (int i = 1; i < 5; i++) shot("46b_ball_" + i, i == 1 ? 14 : 6, p -> look(p, coil.centre().add(coil.heading().scale(8)).add(-5, 0, 5), coil.centre()));
        for (int k = 0; k < 4; k++) for (int i = 0; i < 2; i++) {
            int n = i;
            shot("46c_stitch_" + k + i, i == 0 ? 34 : 30, p -> {
                if (n == 0) coil.startMove(coilMove("stitch"));
                look(p, bait.position().add(3, 14, 14), bait.position());
            });
        }
        shot("47_after", 26, p -> { });
        shot("48_constrict", 75, p -> {
            coil.setPhase(2);
            coil.startMove(coilMove("constrict"));
            look(p, s(-8, 15, 14), s(-7, 0, -4));
        });
        shot("48_constrict_1", 6, p -> look(p, coil.centre().add(coil.heading().scale(7)).add(0, 3, 0), coil.centre()));
        shot("48_constrict_2", 90, p -> look(p, s(-8, 15, 14), s(-7, 0, -4)));
        shot("49_death", 80, p -> {
            coil.startMove(coilMove("death"));
            look(p, s(-17, 10, 21), s(0, 5, 2));
        });
        for (int i = 1; i < 40; i++) shot(String.format("49_death_%02d", i), 6, p -> look(p, s(-12, 5, 9), s(0, 3.4, 3)));
    }
}
