package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.smeltcoil.SerpentBody;
import IGoByJake.forlornfossil.smeltcoil.Smeltcoil;
import IGoByJake.forlornfossil.world.CrustPlan;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;

/** Build-only. Plays the mod on a real server: an iron golem stands in for the rider. */
@Mod.EventBusSubscriber(modid = ForlornFossil.MODID)
public final class SelfTest {
    public static final BlockPos CENTRE = new BlockPos(8, 0, 8);
    private static final List<String> LINES = new ArrayList<>();
    private static final List<Step> STEPS = new ArrayList<>();
    private static int step;
    static int waited;
    static final BlockPos SHELF = new BlockPos(8, -30, 408);
    private static Smeltcoil coil;
    private static double worst;
    private static int beams;
    private static boolean begun, done;
    static ServerLevel level;
    private static IronGolem rider;
    private static Vec3 last;
    private static final Set<String> MOVES = new HashSet<>();
    private static final Joints COIL = new Joints();

    private record Step(String name, Runnable start, BooleanSupplier until, int most) {
    }

    /** Only says something when it is wrong. */
    static void check0(String what, boolean ok, String detail) {
        if (!ok && LINES.stream().noneMatch(l -> l.startsWith("FAIL " + what))) check(what, false, detail);
    }

    static void check(String name, boolean ok, String detail) {
        LINES.add((ok ? "PASS " : "FAIL ") + name + (detail.isEmpty() ? "" : "  (" + detail + ")"));
        System.out.println("[selftest] " + LINES.get(LINES.size() - 1));
    }

    static void step(String name, int most, Runnable start, BooleanSupplier until) {
        STEPS.add(new Step(name, start, until, most));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || done || System.getProperty("forlornfossil.selftest") == null) return;
        MinecraftServer server = event.getServer();
        try {
            if (!begun) {
                begun = true;
                level = server.overworld();
                String only = System.getProperty("forlornfossil.selftest");
                java.util.Map<String, Runnable> all = new java.util.LinkedHashMap<>();
                all.put("smeltcoil", SelfTest::smeltcoil);
                all.put("moonshear", MoonTest::moonshear);
                all.put("ray", MoonTest::ray);
                all.put("rat", RatKingTest::steps);
                all.put("fossil", FossilTest::steps);
                all.put("mole", MarsTest::mole);
                all.put("radamander", VenusTest::radamander);
                all.put("rams", MercuryTest::rams);
                all.put("driftback", EarthTest::driftback);
                all.put("wreckhermit", EarthTest::wreckhermit);
                all.put("worlds", SelfTest::worlds);
                still();
                if (all.keySet().containsAll(List.of(only.split("_")))) for (String one : only.split("_")) all.get(one).run();
                else all.values().forEach(Runnable::run);
            }
            Step s = STEPS.get(step);
            if (waited == 0) s.start.run();
            if (coil != null && coil.move() != null) MOVES.add(coil.move().id);
            if (coil != null && !coil.isRemoved() && !coil.asleep() && coil.tickCount > 5) COIL.look(coil);
            if (Fight.now != null) Fight.now.watch();
            hurry(server);
            boolean ok = s.until.getAsBoolean();
            if (ok || ++waited > s.most) {
                check(s.name, ok, ok ? waited + " ticks" : state());
                waited = 0;
                step++;
            }
            if (step >= STEPS.size()) end(server);
        } catch (Throwable t) {
            t.printStackTrace();
            check("no exception", false, t + " in " + (step < STEPS.size() ? STEPS.get(step).name : "end"));
            end(server);
        }
    }

    private static String state() {
        return (Fight.now == null ? "" : Fight.now.state())
                + "; coil " + (coil == null ? "-" : coil.position() + " phase " + coil.phaseIndex() + " health " + coil.getHealth() + " move " + (coil.move() == null ? "none" : coil.move().id + " " + coil.stage()) + " removed " + coil.isRemoved());
    }

    /** A test server has better things to do than wait for the next twentieth of a second. */
    private static void hurry(MinecraftServer server) {
        try {
            var f = MinecraftServer.class.getDeclaredField("nextTickTime");
            f.setAccessible(true);
            f.setLong(server, net.minecraft.Util.getMillis() - 1);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void end(MinecraftServer server) {
        done = true;
        boolean pass = LINES.stream().noneMatch(l -> l.startsWith("FAIL"));
        LINES.add(0, "RESULT " + (pass ? "PASS" : "FAIL"));
        try {
            Files.write(Path.of("selftest.txt"), LINES);
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
        server.halt(false);
    }

    // ------------------------------------------------------------------ the checks

    private static void still() {
        check("recipes load", level.getRecipeManager().getRecipes().stream().filter(r -> r.getId().getNamespace().equals(ForlornFossil.MODID)).count() == 0, "");
        check("advancements load", level.getServer().getAdvancements().getAdvancement(ForlornFossil.id("win")) != null && level.getServer().getAdvancements().getAdvancement(ForlornFossil.id("cheese")) != null, "");
        check("Ad Astra is here", net.minecraftforge.fml.ModList.get().isLoaded("ad_astra"), "");
        placed("boneyard", 600, IGoByJake.forlornfossil.fossil.FossilBoss.class);
        placed("sculk_warren", 900, IGoByJake.forlornfossil.rat.RatKing.class);
    }

    /** Every new place, on the planet it belongs to; and that each has somewhere to be at all. */
    static void worlds() {
        STEPS.add(new Step("the planets put them together", () -> {
            var all = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE);
            for (var e : all.entrySet()) if (e.getKey().location().getNamespace().equals(ForlornFossil.MODID))
                check("somewhere for " + e.getKey().location().getPath(), e.getValue().biomes().size() > 0, e.getValue().biomes().stream().map(b -> b.unwrapKey().map(k -> k.location().toString()).orElse("?")).toList().toString());
            placed("mars", "sunken_shrine", 1400, IGoByJake.forlornfossil.mars.DireMole.class);
            placed("venus", "glow_pit", 1000, IGoByJake.forlornfossil.venus.Radamander.class);
            placed("mercury", "lode_yard", 1000, IGoByJake.forlornfossil.mercury.Ram.class);
        }, () -> true, 0));
    }

    /** Lets the real Moon put a structure together, chunk by chunk, and looks for its boss. (The test's own world is flat.) */
    static void placed(String structure, int x, Class<? extends PhasedBoss> kind) {
        placed("moon", structure, x, kind);
    }

    static void placed(String world, String structure, int x, Class<? extends PhasedBoss> kind) {
        ServerLevel moon = level.getServer().getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, new net.minecraft.resources.ResourceLocation("ad_astra", world)));
        if (moon == null) {
            check("there is a world called " + world, false, "" + level.getServer().levelKeys());
            return;
        }
        for (int cx = (x >> 4) - 4; cx <= (x >> 4) + 4; cx++) for (int cz = -4; cz <= 9; cz++) {
            moon.setChunkForced(cx, cz, true);
            moon.getChunk(cx, cz);
        }
        level.getServer().getCommands().performPrefixedCommand(level.getServer().createCommandSourceStack().withLevel(moon), "place structure forlornfossil:" + structure + " " + x + " 80 8");
        List<? extends PhasedBoss> all = moon.getEntitiesOfClass(kind, new AABB(new BlockPos(x, 60, 8)).inflate(60, 260, 60));
        String where = all.stream().map(b -> b.position() + " under " + moon.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, b.getBlockX(), b.getBlockZ())).toList().toString();
        check(world + " puts together a " + structure + ", with one boss in it", all.size() == 1, where);
        all.forEach(Entity::discard);
        for (int cx = (x >> 4) - 4; cx <= (x >> 4) + 4; cx++) for (int cz = -4; cz <= 9; cz++) moon.setChunkForced(cx, cz, false);
    }

    // ------------------------------------------------------------------ the Smeltcoil

    private static Vec3 shelf(double x, double y, double z) {
        return Vec3.atBottomCenterOf(SHELF).add(x, y, z);
    }

    /** Stands the golem here, healthy; the serpent goes for it. */
    /** Has it hold up a shield, facing this. */
    static void shield(net.minecraft.world.entity.Mob who, Vec3 from) {
        Vec3 d = from.subtract(who.position());
        float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
        who.setYRot(yaw);
        who.yHeadRot = who.yBodyRot = yaw;
        if (who.isUsingItem()) return;
        who.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SHIELD));
        who.startUsingItem(net.minecraft.world.InteractionHand.MAIN_HAND);
    }

    private static void stand(Vec3 at) {
        if (rider == null || rider.isRemoved()) {
            rider = EntityType.IRON_GOLEM.create(level);
            rider.setNoAi(true);
            rider.moveTo(at.x, at.y, at.z);
            level.addFreshEntity(rider);
        }
        rider.stopRiding();
        rider.setHealth(rider.getMaxHealth());
        rider.setDeltaMovement(Vec3.ZERO);
        rider.moveTo(at.x, at.y, at.z);
        if (coil != null) coil.setTarget(rider);
    }

    private static boolean strikeCoil(float amount) {
        coil.invulnerableTime = 0;
        return coil.getParts()[3].hurt(level.damageSources().mobAttack(rider), amount);
    }

    /** Waits for a move to be fully under way. */
    private static boolean sees(String move) {
        stand(shelf(6, 0, 3));
        return coil.doing(move) && coil.stage().ordinal() == 1;
    }

    private static int holes() {
        int n = 0;
        for (int x = -28; x <= 28; x++) for (int z = -28; z <= 28; z++) if (x * x + z * z <= 28 * 28 && level.getBlockState(SHELF.offset(x, -1, z)).isAir()) n++;
        return n;
    }

    private static boolean dived;

    private static void move(PhasedBoss boss, String id) {
        Fight.start(boss, id);
    }

    private static void smeltcoil() {
        step("smeltcoil: its shelf builds, with it asleep below", 40, () -> {
            int cx = SHELF.getX() >> 4, cz = SHELF.getZ() >> 4;
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
                level.setChunkForced(cx + x, cz + z, true);
                level.getChunk(cx + x, cz + z);
            }
            CrustPlan.build(level, SHELF);
        }, () -> {
            List<Smeltcoil> all = level.getEntitiesOfClass(Smeltcoil.class, new AABB(SHELF).inflate(40));
            if (all.isEmpty()) return false;
            coil = all.get(0);
            return coil.asleep() && coil.under() && holes() == 0 && level.getBlockState(SHELF.below(3)).is(net.minecraft.world.level.block.Blocks.LAVA)
                    && level.getBiome(SHELF.above(2)).is(ForlornFossil.id("cinder_shelf"));
        });
        step("smeltcoil: nothing reaches it asleep", 0, () -> stand(shelf(30, 0, 0)), () -> !strikeCoil(20) && coil.asleep());
        step("smeltcoil: stepping out over it wakes it", 5, () -> stand(shelf(8, 0, 0)), () -> !coil.asleep() && coil.doing("rise"));
        step("smeltcoil: comes up through the crust", 120, () -> { }, () -> !coil.under() && holes() > 5 && coil.getY() > SHELF.getY() + 6);
        step("smeltcoil: flies and fires", 200, () -> { }, () -> sees("circle") && coil.beam() == Smeltcoil.FIRING);
        step("smeltcoil: its body keeps together", 60, () -> worst = 0, () -> {
            for (int i = 1; i < SerpentBody.SEGMENTS; i++) worst = Math.max(worst, coil.body.at(i).distanceTo(coil.body.at(i - 1)));
            return waited == 60 || waited >= 59 && worst < SerpentBody.SPACING * 1.5;
        });
        step("smeltcoil: comes down head first, and through", 500, () -> { }, () -> {
            if (coil.doing("bomb")) dived = true;
            if (coil.doing("thrash")) check("smeltcoil: fell on its face for nothing", false, "");
            return dived && coil.under();
        });
        step("smeltcoil: lava throws you out again", 40, () -> {
            stand(shelf(6, -2, 3));
            rider.invulnerableTime = 0;
        }, () -> {
            if (waited == 39) check("smeltcoil: in the lava", false, rider.position() + " " + rider.getHealth() + " target " + (coil.getTarget() == rider) + " near " + coil.challengers().size());
            return rider.getY() > SHELF.getY() - 0.6 && rider.getHealth() < rider.getMaxHealth();
        });
        step("smeltcoil: a shield held up to it on the way down, it lies there", 900, () -> { }, () -> {
            if (!coil.under() && (coil.doing("circle") || coil.doing("ball") || coil.doing("spin") || coil.doing("snap"))) SelfTest.move(coil, "bomb");
            shield(rider, coil.centre());
            return sees("thrash");
        });
        step("smeltcoil: thrashing hurts nobody, and any weapon hurts it", 40, () -> {
            rider.stopUsingItem();
            stand(coil.position().add(2, 0, 0));
            worst = coil.getHealth();
        }, () -> {
            if (waited == 5) strikeCoil(20);
            return waited >= 39 && rider.getHealth() == rider.getMaxHealth() && coil.getHealth() < worst - 8 && coil.doing("thrash");
        });
        step("smeltcoil: burrows, leaving another hole", 200, () -> {
            worst = holes();
            dived = false;
        }, () -> {
            stand(shelf(6, 0, 3));
            dived |= holes() > worst || coil.under() && holes() > 0;         // the old ones close again meanwhile, or it takes one of them
            worst = holes();
            return coil.under() && dived;
        });
        step("smeltcoil: stalks, then breaches", 400, () -> { }, () -> sees("breach"));
        step("smeltcoil: stands up, turns away and sweeps back over you with a beam", 300, () -> { }, () -> {
            if (waited >= 80 && waited % 80 == 0 && !coil.under() && !coil.doing("spin")) {          // it may as well snap at you first
                coil.endMove();
                SelfTest.move(coil, "spin");
            }
            boolean cuts = coil.doing("spin") && coil.stage().ordinal() == 1;
            if (cuts && rider.getHealth() < rider.getMaxHealth()) return coil.getY() > SHELF.getY() + 1.5;          // before it is healed again
            Vec3 off = coil.middle().subtract(coil.spot).multiply(1, 0, 1);
            if (coil.doing("spin")) stand(new Vec3(coil.spot.x, SHELF.getY(), coil.spot.z).add((off.length() < 1 ? new Vec3(1, 0, 0) : off.normalize()).scale(9)));
            else stand(shelf(6, 0, 3).add(coil.doing("breach") ? 6 : 0, 0, 0));
            rider.invulnerableTime = 0;
            return false;
        });
        step("smeltcoil: in the air it charges a ball and fires it, and there is a hole where it lands", 900, () -> {
            dived = false;
            coil.endMove();
            SelfTest.move(coil, "launch");
        }, () -> {
            stand(shelf(-9, 0, -9));
            rider.invulnerableTime = 60;
            if (!dived && !coil.under() && coil.getY() > SHELF.getY() + 5 && coil.doing("circle")) {
                coil.endMove();
                dived = true;
                SelfTest.move(coil, "ball");
            }
            return dived && level.getBlockState(net.minecraft.core.BlockPos.containing(rider.position()).below()).isAir();
        });
        step("smeltcoil: an arrow into the ball while it grows brings it down", 900, () -> {
            coil.endMove();
            dived = false;
            SelfTest.move(coil, "launch");
        }, () -> {
            stand(shelf(-9, 0, -9));
            rider.invulnerableTime = 60;
            if (!dived && coil.doing("circle") && coil.stage().ordinal() == 1) {
                dived = true;
                worst = coil.getHealth();
                coil.endMove();
                SelfTest.move(coil, "ball");
            }
            if (coil.doing("ball") && coil.stage().ordinal() == 0 && coil.stageTicks() > 20 && waited % 5 == 2) {
                var arrow = new net.minecraft.world.entity.projectile.Arrow(level, coil.orb().x + 3, coil.orb().y, coil.orb().z);
                arrow.setOwner(rider);
                arrow.setDeltaMovement(-1.5, 0, 0);
                level.addFreshEntity(arrow);
            }
            return dived && coil.doing("thrash") && coil.stage().ordinal() == 1 && coil.centre().y < SHELF.getY() + 3 && coil.getHealth() < worst - 15;
        });
        step("smeltcoil: never through itself, once it has come to lie", 30, () -> { }, () -> {
            for (int i = 0; i < SerpentBody.SEGMENTS; i++) for (int j = i + 3; j < SerpentBody.SEGMENTS; j++) if (coil.body.at(i).distanceTo(coil.body.at(j)) < 1.1) return false;
            return true;
        });
        step("smeltcoil: four fifths health, it overheats", 1200, () -> Listed.check("smeltcoil", coil), () -> {
            stand(shelf(6, 0, 3));
            if (coil.phaseIndex() == 0 && !coil.under()) strikeCoil(30);
            return coil.phaseIndex() == 1 && coil.doing("overheat");
        });
        step("smeltcoil: stitches through the crust", 2400, () -> { }, () -> sees("stitch"));
        step("smeltcoil: with its head in the ground the rest of it can still be hurt", 600, () -> { }, () -> {
            stand(shelf(6, 0, 3));
            if (!coil.doing("stitch") || !coil.under() || coil.getParts()[3].getBoundingBox().minY < SHELF.getY() + 1) return false;
            float had = coil.getHealth();
            strikeCoil(4);
            return coil.getHealth() < had;
        });
        step("smeltcoil: a shield stops any of its dives", 2400, () -> { }, () -> {
            if (coil.doing("stitch") || coil.doing("sink") || coil.doing("burrow")) {
                stand(coil.spot);
                shield(rider, coil.centre());
            } else rider.stopUsingItem();
            return coil.doing("thrash");
        });
        step("smeltcoil: up again, it throws everyone off", 320, () -> rider.stopUsingItem(), () -> {
            boolean thrown = coil.doing("lash") && coil.stage().ordinal() == 1 && rider.getDeltaMovement().horizontalDistance() > 0.45;
            stand(coil.position().add(3, 0, 0));
            return thrown;
        });
        step("smeltcoil: last third", 2400, () -> { }, () -> {
            stand(shelf(6, 0, 3));
            if (coil.phaseIndex() == 1 && !coil.under()) strikeCoil(30);
            return coil.phaseIndex() == 2;
        });
        step("smeltcoil: closes a ring", 3000, () -> { }, () -> sees("constrict"));
        step("smeltcoil: eats the ground round you and leaves an island", 160, () -> worst = holes(), () -> {
            stand(shelf(6, 0, 3));
            rider.invulnerableTime = 60;
            return holes() > worst + 120 && !level.getBlockState(net.minecraft.core.BlockPos.containing(rider.position()).below()).isAir();
        });
        step("smeltcoil: it can be killed", 3000, () -> { }, () -> {
            stand(shelf(6, 0, 3));
            if (!coil.dying() && !coil.under()) strikeCoil(40);
            return coil.dying() && coil.doing("death");
        });
        step("smeltcoil: goes to pieces, drops its lens, and the crust is whole", 220, () -> { }, () -> coil.isRemoved() && holes() == 0
                && !level.getEntitiesOfClass(ItemEntity.class, new AABB(SHELF).inflate(40), e -> e.getItem().is(ForlornFossil.WELD_LENS.get())).isEmpty());
        step("smeltcoil: moves seen", 0, () -> { }, () -> {
            check("list of its moves", true, String.join(" ", MOVES));
            for (String j : COIL.found()) check("smeltcoil: joint " + j, true, "");
            return MOVES.containsAll(List.of("rise", "circle", "bomb", "thrash", "burrow", "stalk", "breach", "spin", "ball", "sink", "overheat", "stitch", "lash", "constrict", "death"));
        });
        step("smeltcoil: left alone, it sleeps again and heals", 320, () -> {
            CrustPlan.build(level, SHELF);
            coil = level.getEntitiesOfClass(Smeltcoil.class, new AABB(SHELF).inflate(40)).get(0);
            coil.rouse();
            coil.setHealth(200);
            rider.discard();
            rider = null;
        }, () -> coil.asleep() && coil.getHealth() == coil.getMaxHealth() && holes() == 0);
    }
}
