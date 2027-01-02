package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.boss.core.BossMove;
import IGoByJake.quicreate.boss.core.PhasedBoss;
import IGoByJake.quicreate.boss.dredge.SerpentBody;
import IGoByJake.quicreate.boss.dredge.Dredge;
import IGoByJake.quicreate.boss.world.CrustPlan;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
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

/** Build-only. Plays the mod on a real server: a {@link Dummy} stands in for the player. */
@Mod.EventBusSubscriber(modid = Bosses.MODID)
public final class SelfTest {
    public static final BlockPos CENTRE = new BlockPos(8, 0, 8);
    private static final List<String> LINES = new ArrayList<>();
    private static final List<Step> STEPS = new ArrayList<>();
    private static int step;
    static int waited;
    static final BlockPos SHELF = new BlockPos(8, -30, 408);
    private static Dredge coil;
    private static double worst;
    private static int beams;
    private static boolean begun, done;
    static ServerLevel level;
    private static Dummy rider;
    private static Vec3 last;
    private static final Set<String> MOVES = new HashSet<>();
    private static final Joints COIL = new Joints();

    /** How hard it pulls where each of them lives, against the Overworld's 1: their fights are played under that. */
    private static final java.util.Map<String, Double> PULLS = java.util.Map.of("cratershear", 1.622 / 9.807, "ray", 1.622 / 9.807, "rat", 1.622 / 9.807, "fossil", 3.72076 / 9.807, "mole", 3.72076 / 9.807, "rams", 3.7 / 9.807, "toxolotl", 8.87 / 9.807, "dredge", 8.87 / 9.807);
    static double pull = 1;
    /** What has hurt the stand-in, how much, when and where. */
    private static final List<String> HURT = new ArrayList<>();

    private record Step(String name, Runnable start, BooleanSupplier until, int most) {
    }

    /** Only says something when it is wrong. */
    static void check0(String what, boolean ok, String detail) {
        if (!ok && LINES.stream().noneMatch(l -> l.startsWith("FAIL " + what))) check(what, false, detail);
    }

    public static void check(String name, boolean ok, String detail) {
        LINES.add((ok ? "PASS " : "FAIL ") + name + (detail.isEmpty() ? "" : "  (" + detail + ")"));
        System.out.println("[selftest] " + LINES.get(LINES.size() - 1));
    }

    static void step(String name, int most, Runnable start, BooleanSupplier until) {
        STEPS.add(new Step(name, start, until, most));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || done || System.getProperty("quicreate.selftest") == null) return;
        MinecraftServer server = event.getServer();
        try {
            if (!begun) {
                begun = true;
                level = server.overworld();
                String only = System.getProperty("quicreate.selftest");
                java.util.Map<String, Runnable> all = new java.util.LinkedHashMap<>();
                all.put("dredge", SelfTest::dredge);
                all.put("crowd", CrowdTest::steps);
                all.put("cratershear", MoonTest::cratershear);
                all.put("ray", MoonTest::ray);
                all.put("flowshear", MoonTest::flowShear);
                all.put("flowray", MoonTest::flowRay);
                all.put("rat", RatKingTest::steps);
                all.put("fossil", FossilTest::steps);
                all.put("mole", MarsTest::mole);
                all.put("toxolotl", VenusTest::toxolotl);
                all.put("rams", MercuryTest::rams);
                all.put("driftback", EarthTest::driftback);
                all.put("wreckhermit", EarthTest::wreckhermit);
                all.put("pipes", PipeTest::steps);
                all.put("turbine", TurbineTest::steps);
                all.put("pump", PumpTest::steps);
                if (only.contains("sparours")) all.put("sparours", SparTest::ours);         // numbers, not checks: only when asked for
                all.put("strength", SparTest::strength);
                if (only.contains("sparsome")) all.put("sparsome", SparTest::some);
                if (only.contains("spartheirs")) all.put("spartheirs", SparTest::theirs);
                all.put("trinkets", TrinketTest::steps);
                all.put("chakram", TrinketTest::steps);
                all.put("yard", MercuryTest::yard);
                all.put("edge", TrinketTest::edge);
                all.put("book", BookTest::steps);
                all.put("flow", () -> FlowTest.steps(SHELF));
                all.put("vespers", VesperTest::steps);
                all.put("hoard", HoardTest::steps);
                all.put("snail", SnailTest::steps);
                all.put("satchel", () -> step("satchels are filled", 5, () -> IGoByJake.quicreate.satchel.SatchelTest.run(level), () -> true));
                still();
                java.util.Map<String, Runnable> homes = HomeTest.all();
                boolean planets = server.getWorldData().overworldData().getLevelName().equals("homes");             // the other world: the sea and the planets, as the pack makes them
                net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.living.LivingHurtEvent e) -> {
                    if (e.getEntity() == rider) HURT.add(String.format("%s %.1f after %d ticks at %.1f %.1f %.1f, in %s, by %s", e.getSource().getMsgId(), e.getAmount(), waited, rider.getX(), rider.getY(), rider.getZ(), level.getBlockState(rider.blockPosition()).getBlock(), e.getSource().getEntity()));
                });
                if (planets) all = homes;
                else earth.terrarium.adastra.api.events.AdAstraEvents.EntityGravityEvent.register((who, was) -> who.level() == level ? (float) pull : was);
                for (var e : all.entrySet()) if (only.equals("all") || List.of(only.split("_")).contains(e.getKey())) {
                    if (!planets) STEPS.add(new Step("(" + e.getKey() + " under the pull of its own planet)", () -> pull = PULLS.getOrDefault(e.getKey(), 1.0), () -> true, 0));
                    e.getValue().run();
                }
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
            long now = net.minecraft.Util.getMillis();                      // the real game's field names are not the ones we write in
            for (var f : MinecraftServer.class.getDeclaredFields()) if (f.getType() == long.class && !java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                f.setAccessible(true);
                long v = f.getLong(server);
                if (v > now - 1000 && v < now + 10000) f.setLong(server, now - 1);
            }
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
            if (!HomeTest.FOUND.isEmpty()) Files.write(Path.of("homes/found.txt"), HomeTest.FOUND.entrySet().stream().map(e -> e.getKey() + " " + e.getValue().getX() + " " + e.getValue().getY() + " " + e.getValue().getZ()).toList());
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
        server.halt(false);
    }

    // ------------------------------------------------------------------ the checks

    private static void still() {
check("recipes load", level.getRecipeManager().getRecipes().stream().anyMatch(r -> r.getId().getNamespace().equals(Bosses.MODID)), "");
        check("advancements load", level.getServer().getAdvancements().getAdvancement(Bosses.id("boss/win")) != null && level.getServer().getAdvancements().getAdvancement(Bosses.id("boss/cheese")) != null, "");
        survives();
        shears();
        firstRocket();
        check("Ad Astra is here", net.minecraftforge.fml.ModList.get().isLoaded("ad_astra"), "");
    }

    /** What the Cratershear leaves behind, two hundred times over. */
    private static void shears() {
        var e = Bosses.CRATERSHEAR.get().create(level);
        var table = level.getServer().getLootData().getLootTable(e.getType().getDefaultLootTable());
        java.util.Map<String, int[]> had = new java.util.TreeMap<>();
        for (int i = 0; i < 200; i++) {
            java.util.Map<String, Integer> now = new java.util.HashMap<>();
            table.getRandomItems(new net.minecraft.world.level.storage.loot.LootParams.Builder(level).withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, e)
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.ZERO).withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.DAMAGE_SOURCE, level.damageSources().generic())
                    .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.ENTITY)).forEach(s -> now.merge(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(s.getItem()).toString(), s.getCount(), Integer::sum));
            now.forEach((k, n) -> had.merge(k, new int[]{n, n, 1}, (x, y) -> new int[]{Math.min(x[0], n), Math.max(x[1], n), x[2] + 1}));
        }
        StringBuilder all = new StringBuilder();
        had.forEach((k, n) -> all.append(k).append(' ').append(n[0]).append(" to ").append(n[1]).append(", ").append(n[2]).append(" times; "));
        int[] d = had.get("minecraft:diamond"), a = had.get("minecraft:amethyst_shard"), s = had.get("quicreate:shear_edge");
        check("cratershear: what it drops", d != null && a != null && s != null && d[0] == 8 && d[1] == 12 && d[2] == 200 && a[0] == 2 && a[1] == 3 && a[2] == 200 && s[0] == 2 && s[1] == 2, all.toString());
    }

    /** Every boss and every one of its creatures can live on every planet, whether or not it does; other mods' bosses as well. */
    private static void survives() {
        List<EntityType<?>> who = new ArrayList<>();
        for (var t : net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES) if (net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(t).getNamespace().equals(Bosses.MODID)) {
            Entity e = t.create(level);
            if (e instanceof LivingEntity) who.add(t);
        }
        int ours = who.size();
        for (String s : "minecraft:phantom cataclysm:scylla cataclysm:clawdian cataclysm:ignis cataclysm:ancient_remnant cataclysm:the_leviathan cataclysm:maledictus cataclysm:netherite_monstrosity cataclysm:ender_guardian cataclysm:the_harbinger cataclysm:amethyst_crab cataclysm:koboleton cataclysm:royal_draugr mowziesmobs:frostmaw mowziesmobs:ferrous_wroughtnaut mowziesmobs:umvuthi alexscaves:underzealot alexscaves:forsaken alexscaves:tremorzilla alexscaves:magnetron".split(" ")) {
            var t = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(new net.minecraft.resources.ResourceLocation(s));
            if (net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.containsKey(new net.minecraft.resources.ResourceLocation(s))) who.add(t);
        }
        for (String list : List.of("lives_without_oxygen", "can_survive_extreme_cold", "can_survive_extreme_heat", "can_survive_in_acid_rain", "can_survive_in_space")) {
            var tag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, new net.minecraft.resources.ResourceLocation("ad_astra", list));
            List<String> not = who.stream().filter(t -> !t.is(tag)).map(t -> net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(t).toString()).toList();
            check("survival: " + list, not.isEmpty() && ours >= 13, ours + " of ours " + who.subList(0, ours).stream().map(t -> net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(t).getPath()).toList() + ", " + who.size() + " in all; not on it: " + not);
        }
    }

    /** What the two bosses at sea leave behind has to be enough for a whole rocket and suit, without a single circuit or bar of steel made. */
    private static void firstRocket() {
        java.util.Map<String, Double> needs = new java.util.TreeMap<>();
        String[] all = {"ad_astra:nasa_workbench", "ad_astra:space_helmet", "ad_astra:space_suit", "ad_astra:space_pants", "ad_astra:space_boots", "ad_astra:tier_1_rocket", "ad_astra:launch_pad", "ad_astra:fuel_refinery"};
        ways();
        StringBuilder each = new StringBuilder();
        for (String s : all) {
            java.util.Map<String, Double> one = needs(Fight.item(s), 0);
            if (one == null) one = java.util.Map.of();
            one.forEach((k, v) -> needs.merge(k, v, Double::sum));
            each.append(s, 9, s.length()).append(' ').append(one).append("; ");
        }
        double steel = needs.getOrDefault("steel", 0D), circuits = needs.getOrDefault("circuit", 0D), claws = needs.getOrDefault("claw", 0D);
        check("first rocket: nine blocks of steel, six circuits and one claw are enough", steel <= 81 && steel > 40 && circuits <= 6 && claws == 1, "steel " + steel + ", circuits " + circuits + ", claws " + claws + ": " + each + "; more than one way: " + SEVERAL);
    }

    private record Way(List<net.minecraft.world.item.crafting.Ingredient> of, int makes, String by) { }

    private static final java.util.Map<net.minecraft.world.item.Item, List<Way>> WAYS = new java.util.HashMap<>();
    private static final java.util.Map<String, java.util.Map<String, Double>> KNOWN = new java.util.HashMap<>();
    private static final Set<String> OPEN = new HashSet<>(), SEVERAL = new java.util.TreeSet<>();

    private static void ways() {
        for (var r : level.getRecipeManager().getRecipes()) {
            List<net.minecraft.world.item.crafting.Ingredient> all = r.getIngredients();
            net.minecraft.world.item.ItemStack out = r.getResultItem(level.registryAccess());
            if (r instanceof earth.terrarium.adastra.common.recipes.machines.NasaWorkbenchRecipe w) {
                all = w.ingredients();
                out = w.result();
            }
            if (!out.isEmpty() && !all.isEmpty()) WAYS.computeIfAbsent(out.getItem(), k -> new ArrayList<>()).add(new Way(all, Math.max(1, out.getCount()), r.getId().toString()));
        }
    }

    private static double dear(java.util.Map<String, Double> one) {
        return one.getOrDefault("steel", 0D) + one.getOrDefault("circuit", 0D) * 10;
    }

    /** What one of these takes, the cheapest way; with the boss's claw where there is a way with it. Null: only out of itself. */
    private static java.util.Map<String, Double> needs(net.minecraft.world.item.Item item, int depth) {
        String id = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(item).toString();
        String counts = switch (id) {
            case "ad_astra:steel_plate", "ad_astra:steel_ingot" -> "steel";
            case "create_new_age:copper_circuit" -> "circuit";
            case "quicreate:rocket_claw_remnant" -> "claw";
            default -> null;
        };
        if (counts != null) return java.util.Map.of(counts, 1.0);
        if (depth > 7 || id.startsWith("minecraft:")) return java.util.Map.of();
        if (KNOWN.containsKey(id)) return KNOWN.get(id);
        if (!OPEN.add(id)) return null;
        java.util.Map<String, Double> best = null;
        java.util.Map<String, Double> prices = new java.util.TreeMap<>();
        boolean clawed = false, any = false;
        ways:
        for (Way w : WAYS.getOrDefault(item, List.of())) {
            any = true;
            java.util.Map<String, Double> one = new java.util.TreeMap<>();
            for (var i : w.of) if (!i.isEmpty() && i.getItems().length > 0) {
                var part = needs(i.getItems()[0].getItem(), depth + 1);
                if (part == null) continue ways;
                part.forEach((k, v) -> one.merge(k, v / w.makes, Double::sum));
            }
            prices.put(w.by, dear(one));
            boolean claw = one.containsKey("claw");
            if (best == null || claw && !clawed || claw == clawed && dear(one) < dear(best)) best = one;
            clawed |= claw;
        }
        OPEN.remove(id);
        if (best == null) return any ? null : java.util.Map.of();
        KNOWN.put(id, best);
        if (new HashSet<>(prices.values()).size() > 1) SEVERAL.add(id + " " + prices);
        return best;
    }

    // ------------------------------------------------------------------ the Dredge

    private static Vec3 shelf(double x, double y, double z) {
        return Vec3.atBottomCenterOf(SHELF).add(x, y, z);
    }

    /** Stands the dummy here, healthy; the serpent goes for it. */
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
            rider = new Dummy(level);
            rider.moveTo(at.x, at.y, at.z);
            level.addFreshEntity(rider);
        }
        rider.stopRiding();
        rider.setHealth(rider.getMaxHealth());
        rider.setDeltaMovement(Vec3.ZERO);
        rider.fallDistance = 0;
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

    private static void dredge() {
        step("dredge: its shelf builds, with it asleep below", 40, () -> {
            int cx = SHELF.getX() >> 4, cz = SHELF.getZ() >> 4;
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
                level.setChunkForced(cx + x, cz + z, true);
                level.getChunk(cx + x, cz + z);
            }
            CrustPlan.build(level, SHELF);
        }, () -> {
            List<Dredge> all = level.getEntitiesOfClass(Dredge.class, new AABB(SHELF).inflate(40));
            if (all.isEmpty()) return false;
            coil = all.get(0);
            return coil.asleep() && coil.under() && holes() == 0 && level.getBlockState(SHELF.below(3)).is(net.minecraft.world.level.block.Blocks.LAVA);
        });
        step("dredge: nothing reaches it asleep", 0, () -> stand(shelf(30, 0, 0)), () -> !strikeCoil(20) && coil.asleep());
        step("dredge: stepping out over it wakes it", 5, () -> stand(shelf(8, 0, 0)), () -> !coil.asleep() && coil.doing("rise"));
        step("dredge: comes up through the crust", 120, () -> { }, () -> {
            return !coil.under() && holes() > 5 && coil.getY() > SHELF.getY() + 1;
        });
        for (int v = 0; v < 2; v++) {                               // two people there, at last: once the stand-in is the nearer one, once the other
            boolean second = v == 1;
            String which = second ? "the other player" : "the stand-in";
            double[] roar = new double[4];
            var other = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
            step("dredge: with two people there it roars at the nearer one, " + which, 260, () -> {
                Vec3 at = second ? shelf(0, 0, -7) : shelf(0, 0, -17);
                other.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                other.moveTo(at.x, at.y, at.z);
                if (!level.players().contains(other)) level.players().add(other);
                stand(second ? shelf(15, 0, 0) : shelf(8, 0, 0));
                if (second) move(coil, "rise");
            }, () -> {
                stand(second ? shelf(15, 0, 0) : shelf(8, 0, 0));
                var one = second ? other : rider;
                var far = second ? rider : other;
                boolean active = coil.doing("rise") && coil.stage() == IGoByJake.quicreate.boss.core.BossMove.Stage.ACTIVE;
                if (active && coil.stageTicks() > Dredge.ROARS + 1 && coil.stageTicks() < Dredge.SHUTS) {
                    Vec3 look = coil.getLookAngle();
                    double off = Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, look.dot(one.getEyePosition().subtract(coil.centre()).normalize())))));
                    double away = Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, look.dot(far.getEyePosition().subtract(coil.centre()).normalize())))));
                    roar[0] = Math.max(roar[0], off);
                    roar[1] = roar[2] == 0 ? away : Math.min(roar[1], away);
                    roar[2]++;
                    roar[3] = coil.getY() - SHELF.getY();
                }
                if (roar[2] < 20 || coil.doing("rise")) return false;
                level.players().remove(other);
                check("dredge: the roar goes to " + which, roar[0] < 12 && roar[1] > 40, String.format("at most %.0f degrees past the nearer one, at least %.0f from the other, over %.0f ticks, %.1f up", roar[0], roar[1], roar[2], roar[3]));
                return true;
            });
        }
        step("dredge: flies and fires", 200, () -> { }, () -> sees("circle") && coil.beam() == Dredge.FIRING);
        step("dredge: its body keeps together", 60, () -> worst = 0, () -> {
            for (int i = 1; i < SerpentBody.SEGMENTS; i++) worst = Math.max(worst, coil.body.at(i).distanceTo(coil.body.at(i - 1)));
            return waited == 60 || waited >= 59 && worst < SerpentBody.SPACING * 1.5;
        });
        step("dredge: comes down head first, and through", 500, () -> { }, () -> {
            if (coil.doing("bomb")) dived = true;
            if (coil.doing("thrash")) check("dredge: fell on its face for nothing", false, "");
            return dived && coil.under();
        });
        step("dredge: lava throws you out again", 40, () -> {
            stand(shelf(6, -2, 3));
            rider.invulnerableTime = 0;
        }, () -> {
            if (waited == 39) check("dredge: in the lava", false, rider.position() + " " + rider.getHealth() + " target " + (coil.getTarget() == rider) + " near " + coil.challengers().size());
            return rider.getY() > SHELF.getY() - 0.6 && rider.getHealth() < rider.getMaxHealth();
        });
        step("dredge: a shield held up to it on the way down, it lies there", 900, () -> { }, () -> {
            if (!coil.under() && (coil.doing("circle") || coil.doing("ball") || coil.doing("spin") || coil.doing("snap"))) SelfTest.move(coil, "bomb");
            shield(rider, coil.centre());
            return sees("thrash");
        });
        step("dredge: thrashing hurts nobody, and any weapon hurts it", 40, () -> {
            rider.stopUsingItem();
            rider.clearFire();
            Vec3 by = coil.position().add(2, 0, 0);                             // on whole ground, not over one of its holes
            for (int i = 0; i < 16; i++) {
                Vec3 v = coil.position().add(Math.cos(i * 0.785) * (2 + i / 8), 0, Math.sin(i * 0.785) * (2 + i / 8));
                boolean whole = true;
                for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
                    var under = level.getBlockState(new BlockPos((int) Math.floor(v.x) + x, SHELF.getY() - 1, (int) Math.floor(v.z) + z));
                    whole &= under.isSolid() && !under.is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK);
                }
                if (whole) {
                    by = new Vec3(v.x, SHELF.getY(), v.z);
                    break;
                }
            }
            stand(by);
            worst = coil.getHealth();
            HURT.clear();
        }, () -> {
            if (waited == 5) strikeCoil(20);
            if (waited == 39 && rider.getHealth() < rider.getMaxHealth()) check("dredge: what hurt the stand-in", true, HURT.toString());
            if (waited == 39) System.out.println("[selftest] thrash: rider " + rider.position() + " " + rider.getHealth() + " of " + rider.getMaxHealth() + ", coil " + worst + " to " + coil.getHealth());
            return waited >= 39 && HURT.stream().allMatch(h -> h.toString().startsWith("inWall")) && coil.getHealth() < worst - 8 && coil.doing("thrash");
        });
        step("dredge: burrows, leaving another hole", 200, () -> {
            worst = holes();
            dived = false;
        }, () -> {
            stand(shelf(6, 0, 3));
            dived |= holes() > worst || coil.under() && holes() > 0;         // the old ones close again meanwhile, or it takes one of them
            worst = holes();
            return coil.under() && dived;
        });
        step("dredge: stalks, then breaches", 400, () -> { }, () -> sees("breach"));
        step("dredge: stands up, turns away and sweeps back over you with a beam", 300, () -> { }, () -> {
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
        step("dredge: in the air it charges a ball and fires it, and there is a hole where it lands", 900, () -> {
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
        step("dredge: an arrow into the ball while it grows brings it down", 900, () -> {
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
        step("dredge: never through itself, once it has come to lie", 30, () -> { }, () -> {
            for (int i = 0; i < SerpentBody.SEGMENTS; i++) for (int j = i + 3; j < SerpentBody.SEGMENTS; j++) if (coil.body.at(i).distanceTo(coil.body.at(j)) < 1.1) return false;
            return true;
        });
        step("dredge: four fifths health, it overheats", 1200, () -> Listed.check("dredge", coil), () -> {
            stand(shelf(6, 0, 3));
            if (coil.phaseIndex() == 0 && !coil.under()) strikeCoil(30);
            return coil.phaseIndex() == 1 && coil.doing("overheat");
        });
        step("dredge: stitches through the crust", 2400, () -> { }, () -> sees("stitch"));
        step("dredge: with its head in the ground the rest of it can still be hurt", 600, () -> { }, () -> {
            stand(shelf(6, 0, 3));
            if (!coil.doing("stitch") || !coil.under() || coil.getParts()[3].getBoundingBox().minY < SHELF.getY() + 1) return false;
            float had = coil.getHealth();
            strikeCoil(4);
            return coil.getHealth() < had;
        });
        step("dredge: a shield stops any of its dives", 2400, () -> { }, () -> {
            if (coil.doing("stitch") || coil.doing("sink") || coil.doing("burrow")) {
                stand(coil.spot);
                shield(rider, coil.centre());
            } else rider.stopUsingItem();
            return coil.doing("thrash");
        });
        step("dredge: up again, it throws everyone off", 320, () -> rider.stopUsingItem(), () -> {
            boolean thrown = coil.doing("lash") && coil.stage().ordinal() == 1 && rider.getDeltaMovement().horizontalDistance() > 0.45;
            stand(coil.position().add(3, 0, 0));
            return thrown;
        });
        step("dredge: last third", 2400, () -> { }, () -> {
            stand(shelf(6, 0, 3));
            if (coil.phaseIndex() == 1 && !coil.under()) strikeCoil(30);
            return coil.phaseIndex() == 2;
        });
        step("dredge: closes a ring", 3000, () -> { }, () -> sees("constrict"));
        step("dredge: eats the ground round you and leaves an island", 160, () -> worst = holes(), () -> {
            stand(shelf(6, 0, 3));
            rider.invulnerableTime = 60;
            return holes() > worst + 120 && !level.getBlockState(net.minecraft.core.BlockPos.containing(rider.position()).below()).isAir();
        });
        step("dredge: it can be killed", 3000, () -> { }, () -> {
            stand(shelf(6, 0, 3));
            if (!coil.dying() && !coil.under()) strikeCoil(40);
            return coil.dying() && coil.doing("death");
        });
        step("dredge: its head falls in the middle, and then it goes to pieces, drops what it had in it, and the crust is whole", 520, () -> { }, () -> coil.isRemoved() && holes() == 0
                && !level.getEntitiesOfClass(ItemEntity.class, new AABB(SHELF).inflate(40), e -> e.getItem().is(Fight.item("cataclysm:witherite_ingot")) && e.getItem().getCount() == 3).isEmpty());
        step("dredge: moves seen", 0, () -> { }, () -> {
            check("list of its moves", true, String.join(" ", MOVES));
            for (String j : COIL.found()) check("dredge: joint " + j, true, "");
            return MOVES.containsAll(List.of("rise", "circle", "bomb", "thrash", "burrow", "stalk", "breach", "spin", "ball", "sink", "overheat", "stitch", "lash", "constrict", "death"));
        });
        step("dredge: left alone, it sleeps again and heals", 320, () -> {
            CrustPlan.build(level, SHELF);
            coil = level.getEntitiesOfClass(Dredge.class, new AABB(SHELF).inflate(40)).get(0);
            coil.rouse();
            coil.setHealth(200);
            rider.discard();
            rider = null;
        }, () -> coil.asleep() && coil.getHealth() == coil.getMaxHealth() && holes() == 0);
    }
}
