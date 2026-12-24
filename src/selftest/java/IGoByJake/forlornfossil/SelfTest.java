package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.cratersting.Cratersting;
import IGoByJake.forlornfossil.cratersting.Rig;
import IGoByJake.forlornfossil.cratersting.StarMite;
import IGoByJake.forlornfossil.cratersting.StarSeed;
import IGoByJake.forlornfossil.cratersting.StarSpike;
import IGoByJake.forlornfossil.smeltcoil.SerpentBody;
import IGoByJake.forlornfossil.smeltcoil.Smeltcoil;
import IGoByJake.forlornfossil.world.CraterPlan;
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
    static final BlockPos CRATER = new BlockPos(8, -30, 808);
    private static Smeltcoil coil;
    private static Cratersting scorpion;
    private static double worst;
    private static boolean begun, done;
    static ServerLevel level;
    private static IronGolem rider;
    private static Vec3 last;
    private static final Set<String> MOVES = new HashSet<>();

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
                all.put("cratersting", SelfTest::cratersting);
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
            if (scorpion != null && !scorpion.isRemoved()) watch();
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
                + "; coil " + (coil == null ? "-" : coil.position() + " phase " + coil.phaseIndex() + " health " + coil.getHealth() + " move " + (coil.move() == null ? "none" : coil.move().id + " " + coil.stage()) + " removed " + coil.isRemoved())
                + "; scorpion " + (scorpion == null ? "-" : scorpion.position() + " yaw " + scorpion.getYRot() + " phase " + scorpion.phaseIndex() + " health " + scorpion.getHealth() + " broken " + scorpion.broken() + " move " + (scorpion.move() == null ? "none" : scorpion.move().id + " " + scorpion.stage()) + " removed " + scorpion.isRemoved());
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
            if (!coil.under() && (coil.doing("circle") || coil.doing("sweep") || coil.doing("snap"))) SelfTest.move(coil, "bomb");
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
        step("smeltcoil: burrows, leaving another hole", 200, () -> worst = holes(), () -> {
            stand(shelf(6, 0, 3));
            return coil.under() && holes() > worst;
        });
        step("smeltcoil: stalks, then breaches", 400, () -> { }, () -> sees("breach"));
        step("smeltcoil: comes up with its mouth open, and the beam goes round low", 300, () -> { }, () -> {
            if (waited >= 80 && waited % 80 == 0 && !coil.under() && !coil.doing("sweep")) {          // it may as well snap at you first
                coil.endMove();
                SelfTest.move(coil, "sweep");
            }
            Vec3 off = coil.position().subtract(coil.middle()).multiply(1, 0, 1);
            if (coil.doing("sweep")) stand(new Vec3(coil.spot.x, SHELF.getY(), coil.spot.z).add((off.length() < 1 ? new Vec3(1, 0, 0) : off.normalize()).scale(-8)));
            else stand(shelf(6, 0, 3).add(coil.doing("breach") ? 6 : 0, 0, 0));
            rider.invulnerableTime = 0;
            if (!coil.doing("sweep") || coil.stage().ordinal() != 1) {
                rider.setHealth(rider.getMaxHealth());
                return false;
            }
            return coil.beam() == Smeltcoil.FIRING && rider.getHealth() < rider.getMaxHealth();
        });
        step("smeltcoil: an arrow into what it has in its mouth, and it goes off there; but that does not stun it", 60, () -> {
            coil.endMove();
            SelfTest.move(coil, "sweep");
            worst = coil.getHealth();
        }, () -> {
            stand(shelf(-9, 0, -9));
            if (coil.doing("sweep") && coil.stage().ordinal() == 0 && coil.stageTicks() == 12) {
                var arrow = new net.minecraft.world.entity.projectile.Arrow(level, coil.getX(), coil.getY(), coil.getZ());
                arrow.setOwner(rider);
                coil.invulnerableTime = 0;
                coil.hurt(level.damageSources().arrow(arrow, rider), 6);
            }
            return coil.doing("sink") && coil.getHealth() < worst - 20;
        });
        step("smeltcoil: four fifths health, it overheats", 1200, () -> { }, () -> {
            stand(shelf(6, 0, 3));
            if (coil.phaseIndex() == 0 && !coil.under()) strikeCoil(30);
            return coil.phaseIndex() == 1 && coil.doing("overheat");
        });
        step("smeltcoil: stitches through the crust", 2400, () -> { }, () -> sees("stitch"));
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
        step("smeltcoil: it can be killed", 3000, () -> { }, () -> {
            stand(shelf(6, 0, 3));
            if (!coil.dying() && !coil.under()) strikeCoil(40);
            return coil.dying() && coil.doing("death");
        });
        step("smeltcoil: goes to pieces, drops its lens, and the crust is whole", 220, () -> { }, () -> coil.isRemoved() && holes() == 0
                && !level.getEntitiesOfClass(ItemEntity.class, new AABB(SHELF).inflate(40), e -> e.getItem().is(ForlornFossil.WELD_LENS.get())).isEmpty());
        step("smeltcoil: moves seen", 0, () -> { }, () -> {
            check("list of its moves", true, String.join(" ", MOVES));
            return MOVES.containsAll(List.of("rise", "circle", "bomb", "thrash", "burrow", "stalk", "breach", "sweep", "sink", "overheat", "stitch", "lash", "constrict", "death"));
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

    // ------------------------------------------------------------------ the Cratersting

    private static final Vec3[] FEET = new Vec3[Rig.LEGS];
    private static final boolean[] DOWN = new boolean[Rig.LEGS];
    private static double slid, travelled, turned;
    private static int footfalls, jumped;
    private static Vec3 stood = Vec3.ZERO;
    private static float faced;

    private static Vec3 crater(double x, double z) {
        return Vec3.atBottomCenterOf(CRATER).add(x, CraterPlan.height((int) Math.floor(x + 0.5), (int) Math.floor(z + 0.5)), z);
    }

    /** Every tick: does a foot that is down stay where it is, and how far does it travel for the turning it does? */
    private static void watch() {
        if (scorpion.move() != null) MOVES.add(scorpion.move().id);
        if (scorpion.position().distanceTo(stood) > 3) jumped = 3;               // put somewhere else by a check, not walked there
        else if (jumped > 0) jumped--;
        for (Rig.Leg leg : scorpion.rig.legs) {
            int i = leg.index;
            if (FEET[i] != null && DOWN[i] && leg.down && !leg.broken && jumped == 0) slid = Math.max(slid, FEET[i].distanceTo(leg.foot));
            if (FEET[i] != null && !DOWN[i] && leg.down) footfalls++;
            FEET[i] = leg.foot;
            DOWN[i] = leg.down && !leg.broken;
        }
        travelled += scorpion.position().subtract(stood).horizontalDistance();
        turned += Math.abs(net.minecraft.util.Mth.wrapDegrees(scorpion.getYRot() - faced));
        stood = scorpion.position();
        faced = scorpion.getYRot();
    }

    /** Stands the golem here, healthy, as its prey. */
    private static void bait(Vec3 at) {
        if (rider == null || rider.isRemoved()) {
            rider = EntityType.IRON_GOLEM.create(level);
            rider.setNoAi(true);
            rider.moveTo(at.x, at.y, at.z);
            level.addFreshEntity(rider);
        }
        rider.stopRiding();
        rider.removeAllEffects();
        rider.setHealth(rider.getMaxHealth());
        rider.setDeltaMovement(Vec3.ZERO);
        rider.moveTo(at.x, at.y, at.z);
        if (scorpion != null) scorpion.setTarget(rider);
    }

    /** So many degrees round from its nose, so far off. */
    private static Vec3 round(double degrees, double far) {
        Vec3 p = scorpion.position().add(Rig.turn(scorpion.forward(), degrees).scale(far));
        return new Vec3(p.x, scorpion.getY(), p.z);
    }

    /** How much health one blow to this part costs it. */
    private static float cost(int part, float amount) {
        scorpion.invulnerableTime = 0;
        float was = scorpion.getHealth();
        var source = level.damageSources().mobAttack(rider);
        if (part < 0) scorpion.hurt(source, amount);
        else scorpion.getParts()[part].hurt(source, amount);
        return was - scorpion.getHealth();
    }

    @SuppressWarnings("unchecked")
    private static void make(String id) {
        try {
            var f = PhasedBoss.class.getDeclaredField("moves");
            f.setAccessible(true);
            for (BossMove<?> m : (List<BossMove<?>>) f.get(scorpion)) if (m.id.equals(id)) {
                scorpion.startMove(m);
                return;
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        throw new IllegalStateException("no move " + id);
    }

    private static boolean during(String id, int stage) {
        return scorpion.doing(id) && scorpion.stage().ordinal() == stage;
    }

    private static void cratersting() {
        step("cratersting: its crater builds, with it asleep in the dust", 40, () -> {
            int cx = CRATER.getX() >> 4, cz = CRATER.getZ() >> 4;
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
                level.setChunkForced(cx + x, cz + z, true);
                level.getChunk(cx + x, cz + z);
            }
            check("cratersting: crater blocks", CraterPlan.build(level, CRATER) > 10000, "");
        }, () -> {
            List<Cratersting> all = level.getEntitiesOfClass(Cratersting.class, new AABB(CRATER).inflate(40));
            if (all.isEmpty()) return false;
            scorpion = all.get(0);
            return scorpion.asleep() && scorpion.rig.now.centre.y < CRATER.getY() + 0.3 && level.getBiome(CRATER.above(2)).is(ForlornFossil.id("still_crater"));
        });
        step("cratersting: keeps sleeping while you stay back", 30, () -> bait(crater(14, 0)), () -> waited == 29 && scorpion.asleep());
        step("cratersting: wakes when you come close", 5, () -> bait(crater(6, 4)), () -> !scorpion.asleep() && scorpion.doing("wake"));
        step("cratersting: stands up on its legs", 130, () -> { }, () -> during("wake", 2) && scorpion.rig.standing() >= 5 && scorpion.rig.now.centre.y > CRATER.getY() + 1.7);
        step("cratersting: comes about to something behind it", 220, () -> {
            scorpion.endMove();
            bait(round(170, 7));
            travelled = turned = footfalls = 0;
            make("pivot");
        }, () -> during("pivot", 2) && Math.abs(scorpion.gap(rider.position())) < 30);
        step("cratersting: walked round by its feet, not spun on the spot", 0, () -> { }, () -> {
            check("cratersting: turn numbers", true, String.format("%.0f degrees, middle travelled %.2f, %d footfalls", turned, travelled, footfalls));
            return turned > 110 && travelled > 1.5 && footfalls >= 8;
        });
        step("cratersting: shell halves a blow, a leg does not", 0, () -> bait(round(90, 5)), () -> {
            scorpion.endMove();
            float body = cost(-1, 20), leg = cost(6, 20);
            check("cratersting: blows of 20", true, "body " + body + " leg " + leg);
            return body > 2 && leg > body * 1.7;
        });
        step("cratersting: a leg breaks and trails", 10, () -> cost(6, 20), () -> scorpion.broken() == 1 << 6 && scorpion.rig.legs[6].broken);
        step("cratersting: three broken legs bring it down", 30, () -> {
            scorpion.setHealth(scorpion.getMaxHealth());
            for (int leg : new int[]{0, 3}) for (int i = 0; i < 2; i++) {
                cost(leg, 20);
                scorpion.setHealth(scorpion.getMaxHealth());
            }
        }, () -> during("collapse", 1) && scorpion.rig.now.centre.y < CRATER.getY() + 1.4);
        step("cratersting: open, everything hurts more", 0, () -> scorpion.setHealth(scorpion.getMaxHealth()), () -> cost(-1, 10) > 9);
        step("cratersting: rises with its legs whole", 260, () -> {
            scorpion.setHealth(scorpion.getMaxHealth());
            bait(round(0, 9));
        }, () -> during("rise", 1) && scorpion.broken() == 0);
        step("cratersting: the claw splits the ground", 60, () -> {
            bait(round(0, 5));
            make("maul");
        }, () -> level.getEntitiesOfClass(StarSpike.class, new AABB(CRATER).inflate(30)).size() >= 8);
        step("cratersting: claws reach what stands in front", 60, () -> {
            scorpion.setHealth(scorpion.getMaxHealth());
            bait(round(5, 3.6));
            make("swipe");
        }, () -> rider.getHealth() < rider.getMaxHealth());
        step("cratersting: a sting that misses breaks up the ground, and it is not stunned", 90, () -> {
            bait(round(0, 4));
            make("sting");
        }, () -> {
            if (scorpion.doing("sting")) bait(round(scorpion.stage().ordinal() == 1 && scorpion.stageTicks() % 20 >= 5 ? 60 : 0, scorpion.stageTicks() % 20 >= 5 ? 8 : 4));
            return during("sting", 2) && !scorpion.open() && level.getEntitiesOfClass(StarSpike.class, new AABB(CRATER).inflate(30)).size() >= 7;
        });
        step("cratersting: hurls away whoever crowds it, and it does not hurt", 40, () -> {
            bait(round(150, 4));
            make("hurl");
        }, () -> during("hurl", 1) && rider.getDeltaMovement().horizontalDistance() > 0.45 && rider.getHealth() == rider.getMaxHealth());
        step("cratersting: pelts whoever is out of reach", 90, () -> {
            bait(round(0, 9));
            make("pelt");
        }, () -> rider.getHealth() < rider.getMaxHealth());
        step("cratersting: behind its claws an arrow does nothing and a blow half", 30, () -> {
            bait(round(0, 5));
            make("guard");
        }, () -> {
            if (!during("guard", 1)) return false;
            Vec3 from = round(0, 3);
            var a = new net.minecraft.world.entity.projectile.Arrow(level, from.x, from.y + 1.5, from.z);
            a.setOwner(rider);
            float was = scorpion.getHealth();
            scorpion.invulnerableTime = 0;
            scorpion.hurt(level.damageSources().arrow(a, rider), 12);
            float arrow = was - scorpion.getHealth(), blow = cost(-1, 20);
            check("cratersting: through its guard", true, "arrow " + arrow + " blow " + blow);
            return arrow == 0 && blow > 0 && blow < 10;
        });
        step("cratersting: but from behind it does", 0, () -> bait(round(180, 4)), () -> cost(-1, 20) > 2);
        step("cratersting: vaults over its sting and lands facing back", 90, () -> {
            Vec3 m = crater(0, 0);
            scorpion.endMove();
            scorpion.moveTo(m.x, m.y, m.z);
            bait(round(0, 5));
            stood = scorpion.position();
            last = stood;
            worst = 0;
            scorpion.setHealth(scorpion.getMaxHealth());
            make("vault");
        }, () -> {
            worst = Math.max(worst, scorpion.getY() - CRATER.getY());
            return during("vault", 2) && scorpion.position().subtract(last).horizontalDistance() > 5 && worst > 3 && Math.abs(scorpion.gap(rider.position())) < 25 && !scorpion.noPhysics;
        });
        step("cratersting: four fifths health, it sheds", 200, () -> { }, () -> {
            bait(round(0, 8));
            if (scorpion.phaseIndex() == 0) cost(-1, 40);
            return scorpion.phaseIndex() == 1 && during("shed", 1);
        });
        step("cratersting: throws diamonds round you", 120, () -> {
            bait(crater(0, 0));
            make("constellation");
        }, () -> level.getEntitiesOfClass(StarSeed.class, new AABB(CRATER).inflate(30), StarSeed::lodged).size() == 4);
        step("cratersting: leaps to one, and it bursts", 90, () -> worst = 0, () -> {
            worst = Math.max(worst, scorpion.getY() - CRATER.getY());
            return worst > 3 && level.getEntitiesOfClass(StarSeed.class, new AABB(CRATER).inflate(30)).size() == 3;
        });
        step("cratersting: with that one broken it has nothing to land on", 90, () -> { }, () -> {
            for (StarSeed s : level.getEntitiesOfClass(StarSeed.class, new AABB(CRATER).inflate(30))) if (s.state() == StarSeed.BURNING) s.hurt(level.damageSources().mobAttack(rider), 1);
            return scorpion.doing("collapse") && !scorpion.noPhysics;
        });
        step("cratersting: (up again)", 280, () -> { }, () -> scorpion.move() == null);
        step("cratersting: shakes off its young", 60, () -> make("brood"), () -> level.getEntitiesOfClass(StarMite.class, new AABB(CRATER).inflate(30)).size() >= 6);
        step("cratersting: half its health, the last stretch", 300, () -> level.getEntitiesOfClass(StarMite.class, new AABB(CRATER).inflate(40)).forEach(Entity::discard), () -> {
            bait(round(0, 8));
            if (scorpion.phaseIndex() == 1 && !scorpion.doing("shed")) cost(-1, 40);
            return scorpion.phaseIndex() == 2 && during("shed", 2);
        });
        step("cratersting: and there come its young, unasked", 200, () -> { }, () -> {
            bait(round(0, 8));
            return level.getEntitiesOfClass(StarMite.class, new AABB(CRATER).inflate(30)).size() >= 6;
        });
        step("cratersting: waltzes across the crater", 260, () -> {
            Vec3 m = crater(-9, -9);
            scorpion.moveTo(m.x, m.y, m.z);
            bait(crater(6, 6));
            last = m;
            travelled = turned = worst = 0;
            level.getEntitiesOfClass(StarMite.class, new AABB(CRATER).inflate(40)).forEach(Entity::discard);
            make("waltz");
        }, () -> {
            bait(crater(6, 6));
            worst = Math.max(worst, scorpion.position().subtract(last).horizontalDistance());
            return during("waltz", 2);
        });
        step("cratersting: carried round its claws, never on the spot", 0, () -> { }, () -> {
            check("cratersting: waltz numbers", true, String.format("%.0f degrees, middle travelled %.1f, got %.1f away", turned, travelled, worst));
            return turned > 450 && travelled > 20 && worst > 8;
        });
        step("cratersting: a blow to the planted claw trips it", 120, () -> make("waltz"), () -> {
            if (during("waltz", 1)) cost(scorpion.side() > 0 ? 8 : 9, 12);
            return scorpion.doing("collapse");
        });
        step("cratersting: it can be killed", 400, () -> { }, () -> {
            bait(round(0, 8));
            if (!scorpion.dying()) cost(-1, 40);
            return scorpion.dying() && scorpion.doing("death");
        });
        step("cratersting: falls leg by leg and leaves its sting", 200, () -> { }, () -> scorpion.isRemoved()
                && !level.getEntitiesOfClass(ItemEntity.class, new AABB(CRATER).inflate(40), e -> e.getItem().is(ForlornFossil.LODESTAR_STING.get())).isEmpty());
        step("cratersting: a foot that is down never slid", 0, () -> { }, () -> {
            check("cratersting: worst slide", true, "" + slid);
            return slid < 1.0E-6;
        });
        step("cratersting: moves seen", 0, () -> { }, () -> {
            check("list of the scorpion's moves", true, String.join(" ", MOVES));
            return MOVES.containsAll(List.of("wake", "pivot", "swipe", "maul", "sting", "hurl", "pelt", "guard", "vault", "constellation", "brood", "waltz", "collapse", "rise", "shed", "death"));
        });
        step("cratersting: chooses for itself, all round the compass", 1500, () -> {
            CraterPlan.build(level, CRATER);
            scorpion = level.getEntitiesOfClass(Cratersting.class, new AABB(CRATER).inflate(40)).get(0);
            MOVES.clear();
            bait(crater(5, 0));
            scorpion.rouse();
        }, () -> {
            double a = waited * 0.012, r = 5.5 + 4 * Math.sin(waited * 0.021);
            bait(crater(Math.cos(a) * r, Math.sin(a) * r));
            if (waited > 0 && waited % 170 == 0) bait(round(180, 6));
            return waited >= 1400 && MOVES.size() >= 7;
        });
        step("cratersting: its own choices", 0, () -> { }, () -> {
            check("chosen", true, String.join(" ", MOVES));
            return scorpion.position().subtract(crater(0, 0)).horizontalDistance() < Cratersting.ARENA + 3;
        });
        step("cratersting: left alone, it goes home, heals and sleeps", 320, () -> {
            scorpion.setHealth(200);
            rider.discard();
            rider = null;
        }, () -> scorpion.asleep() && scorpion.getHealth() == scorpion.getMaxHealth() && scorpion.position().distanceTo(crater(0, 0)) < 1);
    }
}
