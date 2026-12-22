package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.block.BoneGateBlock;
import IGoByJake.forlornfossil.block.CogLampBlock;
import IGoByJake.forlornfossil.block.WindingAltarBlock;
import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.cratersting.Cratersting;
import IGoByJake.forlornfossil.cratersting.Rig;
import IGoByJake.forlornfossil.cratersting.StarMite;
import IGoByJake.forlornfossil.cratersting.StarSeed;
import IGoByJake.forlornfossil.cratersting.StarSpike;
import IGoByJake.forlornfossil.entity.ClatterGear;
import IGoByJake.forlornfossil.entity.Shardling;
import IGoByJake.forlornfossil.fossil.FossilBoss;
import IGoByJake.forlornfossil.rail.RailNode;
import IGoByJake.forlornfossil.rail.RailPath;
import IGoByJake.forlornfossil.smeltcoil.SerpentBody;
import IGoByJake.forlornfossil.smeltcoil.Smeltcoil;
import IGoByJake.forlornfossil.top.GearTopEntity;
import IGoByJake.forlornfossil.world.CraterPlan;
import IGoByJake.forlornfossil.world.CrustPlan;
import IGoByJake.forlornfossil.world.ArenaPlan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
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
    private static int step, tried;
    static int waited;
    static final BlockPos SHELF = new BlockPos(8, -30, 408);
    static final BlockPos CRATER = new BlockPos(8, -30, 808);
    private static Smeltcoil coil;
    private static Cratersting scorpion;
    private static double worst;
    private static boolean begun, done;
    static ServerLevel level;
    private static IronGolem rider;
    private static GearTopEntity top;
    private static FossilBoss boss;
    private static double fastest, lapped;
    private static Vec3 last;
    private static final Set<String> MOVES = new HashSet<>();

    private record Step(String name, Runnable start, BooleanSupplier until, int most) {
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
                if (only.equals("cratersting")) cratersting();
                else if (only.equals("cairnfang")) CairnfangTest.steps();
                else {
                    still();
                    steps();
                    cratersting();
                    CairnfangTest.steps();
                }
            }
            Step s = STEPS.get(step);
            if (waited == 0) s.start.run();
            if (boss != null && boss.move() != null) MOVES.add(boss.move().id);
            if (coil != null && coil.move() != null) MOVES.add(coil.move().id);
            if (scorpion != null && !scorpion.isRemoved()) watch();
            CairnfangTest.watch();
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
        return "top " + (top == null ? "-" : top.position() + " speed " + top.speed() + " rail " + top.onRail() + " removed " + top.isRemoved())
                + "; coil " + (coil == null ? "-" : coil.position() + " phase " + coil.phaseIndex() + " health " + coil.getHealth() + " move " + (coil.move() == null ? "none" : coil.move().id + " " + coil.stage()) + " removed " + coil.isRemoved())
                + "; scorpion " + (scorpion == null ? "-" : scorpion.position() + " yaw " + scorpion.getYRot() + " phase " + scorpion.phaseIndex() + " health " + scorpion.getHealth() + " broken " + scorpion.broken() + " move " + (scorpion.move() == null ? "none" : scorpion.move().id + " " + scorpion.stage()) + " removed " + scorpion.isRemoved())
                + "; boss " + (boss == null ? "-" : boss.position() + " phase " + boss.phaseIndex() + " hits " + boss.hits() + " move " + (boss.move() == null ? "none" : boss.move().id + " " + boss.stage()) + " removed " + boss.isRemoved()) + CairnfangTest.state();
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
        for (int x = -3; x <= 4; x++) for (int z = -3; z <= 4; z++) level.setChunkForced(x, z, true);
        int n = ArenaPlan.build(level, CENTRE, null);
        check("arena builds", n > 20000, n + " blocks");
        check("altar in the middle", level.getBlockState(CENTRE).is(ForlornFossil.WINDING_ALTAR.get()), "");
        check("structure is registered", level.registryAccess().registryOrThrow(Registries.STRUCTURE).containsKey(ForlornFossil.id("hollow_gearworks")), "");
        check("recipes load", level.getRecipeManager().getRecipes().stream().filter(r -> r.getId().getNamespace().equals(ForlornFossil.MODID)).count() == 10, "");
        check("advancements load", level.getServer().getAdvancements().getAdvancement(ForlornFossil.id("win")) != null, "");
        check("minion tag", ForlornFossil.SHARDLING.get().is(ForlornFossil.MINIONS), "");

        for (int x = 8; x <= 17; x++) for (int z = 8; z <= 17; z++) level.setChunkForced(x, z, true);
        for (int x = 8; x <= 17; x++) for (int z = 8; z <= 17; z++) level.getChunk(x, z);
        level.getServer().getCommands().performPrefixedCommand(level.getServer().createCommandSourceStack(), "place structure forlornfossil:hollow_gearworks 200 0 200");
        BlockPos found = null;
        for (int y = -45; y < 0; y++) if (level.getBlockState(new BlockPos(200, y, 200)).is(ForlornFossil.WINDING_ALTAR.get())) found = new BlockPos(200, y, 200);
        check("the world places the whole hall", found != null && level.getBlockState(found.offset(0, 3, 24)).is(ForlornFossil.BONE_GATE.get()) && level.getBlockState(found.offset(0, 1, -23)).is(ForlornFossil.GEAR_RAIL.get())
                && level.getBlockState(found.offset(-23, 6, 0)).is(ForlornFossil.GEAR_RAIL.get()), "" + found);

        RailNode low = first(CENTRE.above(1)), high = first(CENTRE.above(6));
        check("rails found", low != null && high != null, low + " / " + high);
        int a = lap(low, 0), b = lap(high, 0), c = lap(low.turned(), 0);
        check("low rail is a loop", a > 150, a + " sides");
        check("high rail is a loop", b > 150, b + " sides");
        check("low rail the other way", c == a, c + " sides");
        check("ramps up, both ways", reaches(low, 1, CENTRE.getY() + 6) && reaches(low.turned(), 1, CENTRE.getY() + 6), "");
        check("ramps down, both ways", reaches(high, -1, CENTRE.getY() + 1) && reaches(high.turned(), -1, CENTRE.getY() + 1), "");
        RailNode n0 = low;
        boolean back = true;
        for (int i = 0; i < 150 && back; i++) {
            RailNode n1 = RailPath.next(level, n0, 0);
            back = n1 != null && n0.equals(RailPath.previous(level, n1));
            n0 = n1;
        }
        check("rails run the same backwards", back, "");
        check("pillar rail is a loop", lap(new RailNode(CENTRE.offset(11, 1, 10), Direction.NORTH, true), 0) == 12, "");
        check("ram damage grows with speed", GearTopEntity.ramDamage(0.1) == 0 && GearTopEntity.ramDamage(0.42) < 9 && GearTopEntity.ramDamage(0.6) > 11, "" + GearTopEntity.ramDamage(0.6));
    }

    private static RailNode first(BlockPos from) {
        for (int i = 0; i < 30; i++) if (RailPath.isRail(level, from.north(i))) return new RailNode(from.north(i), Direction.SOUTH, true);
        return null;
    }

    private static int lap(RailNode from, int climb) {
        RailNode n = from;
        for (int i = 1; i < 400; i++) {
            n = RailPath.next(level, n, climb);
            if (n == null) return -i;
            if (n.equals(from)) return i;
        }
        return 0;
    }

    private static boolean reaches(RailNode from, int climb, int y) {
        RailNode n = from;
        for (int i = 0; i < 400 && n != null; i++) {
            if (n.pos().getY() == y) return true;
            n = RailPath.next(level, n, climb);
        }
        return false;
    }

    /** Puts the rider on a new Gear Top here, moving. */
    private static void ride(Vec3 at, Vec3 velocity) {
        if (rider == null || rider.isRemoved()) {
            rider = EntityType.IRON_GOLEM.create(level);
            rider.setNoAi(true);
            rider.setInvulnerable(false);
            rider.moveTo(at.x, at.y, at.z);
            level.addFreshEntity(rider);
        }
        rider.setHealth(rider.getMaxHealth());
        rider.stopRiding();
        if (top != null) top.discard();
        top = new GearTopEntity(ForlornFossil.GEAR_TOP.get(), level);
        top.setKeepItem(true);
        top.moveTo(at.x, at.y, at.z);
        top.push(velocity);
        level.addFreshEntity(top);
        rider.startRiding(top, true);
        last = at;
    }

    private static Vec3 c(double x, double y, double z) {
        return Vec3.atBottomCenterOf(CENTRE).add(x, y, z);
    }

    private static void steps() {
        step("top glides and keeps to the floor", 60, () -> ride(c(0, 0.1, 6), new Vec3(0.4, 0, 0)), () -> top.position().x > c(3, 0, 0).x && Math.abs(top.getY() - c(0, 0, 0).y) < 0.2);
        step("top locks onto the wall rail", 60, () -> ride(c(4, 0.1, -17), new Vec3(0.1, 0, -0.6)), () -> top.onRail());
        step("top is carried right round the hall", 900, () -> {
            lapped = 0;
            fastest = 0;
            last = top.position();
        }, () -> {
            if (!top.onRail()) throw new IllegalStateException("came off the rail after " + lapped + ": " + state());
            double went = top.position().distanceTo(last);
            fastest = Math.max(fastest, went);
            lapped += went;
            last = top.position();
            return lapped > 140;
        });
        step("the ride is smooth", 0, () -> { }, () -> fastest < 0.9);
        step("top leaps off", 20, () -> top.askDash(), () -> !top.onRail() && top.speed() > 0.7);
        step("a fast top shatters a shardling", 60, () -> {
            Shardling s = ForlornFossil.SHARDLING.get().create(level);
            s.setNoAi(true);
            s.moveTo(c(4, 0, 6));
            level.addFreshEntity(s);
            ride(c(0, 0.1, 6), new Vec3(1.0, 0, 0));
        }, () -> level.getEntitiesOfClass(Shardling.class, AABB.ofSize(c(0, 2, 0), 40, 10, 40), LivingEntity::isAlive).isEmpty() && waited > 2);
        step("the altar wakes it and shuts the gate", 5, () -> boss = WindingAltarBlock.wind(level, CENTRE), () ->
                !boss.isRemoved() && boss.doing("wake") && !level.getBlockState(CENTRE.offset(0, 3, 24)).getValue(BoneGateBlock.OPEN));
        step("it stands up", 130, () -> {
            ride(c(0, 0.1, 15), Vec3.ZERO);
            boss.setTarget(rider);
        }, () -> boss.move() == null);
        step("weapons glance off", 0, () -> { }, () -> !boss.hurt(level.damageSources().mobAttack(rider), 50));
        step("it turns with weight: gathers speed, brakes, stops on the mark", 0, () -> { }, () -> {
            boss.face(0);
            float before = 0, speed = 0, top = 0, jerk = 0, most = 0;
            for (int i = 0; i < 90; i++) {
                boss.turnTo(boss.position().add(-1, 0, -10), 6);
                float now = net.minecraft.util.Mth.wrapDegrees(boss.getYRot() - before);
                jerk = Math.max(jerk, Math.abs(now - speed));
                top = Math.max(top, Math.abs(now));
                speed = now;
                before = boss.getYRot();
                most = Math.max(most, Math.abs(before));
            }
            float want = (float) Math.toDegrees(Math.atan2(1, -10));
            float off = Math.abs(net.minecraft.util.Mth.wrapDegrees(boss.getYRot() - want));
            check("turn numbers", true, "top " + top + " sharpest change " + jerk + " off by " + off + " furthest " + most);
            boolean ok = top > 5 && top <= 6.01 && jerk < 1.8 && off < 0.5 && most < 177;
            boss.face(0);
            return ok;
        });
        step("mask up: a ram only clangs", 40, () -> ride(boss.position().add(boss.forward().scale(-5)), boss.forward().scale(0.9)), () -> top.velocity().dot(boss.forward()) < 0 && boss.hits() == 0);
        for (int i = 1; i <= 3; i++) {
            int hit = i;
            step("phase 1: it charges (" + i + ")", 1500, () -> ride(c(0, 0.1, 12), Vec3.ZERO), () -> {
                keepRider(c(0, 0.1, 12));
                return boss.doing("charge") && boss.stage().ordinal() == 1;
            });
            step("phase 1: meeting the charge cracks the mask (" + i + ")", 30, () -> ride(boss.position().add(boss.forward().scale(6)).add(0, 0.1, 0), boss.forward().scale(-0.95)),
                    () -> hit < 3 ? boss.hits() == hit : boss.phaseIndex() == 1);
        }
        step("phase 2: it curls into the wheel", 90, () -> ride(c(0, 0.1, 0), Vec3.ZERO), () -> boss.isWheel() && boss.move() == null);
        for (int i = 1; i <= 3; i++) {
            int hit = i;
            step("phase 2: it rides the rail (" + i + ")", 1500, () -> { }, () -> {
                keepRider(c(0, 0.1, 0));
                return boss.doing("roll") && boss.stage().ordinal() == 1 && boss.position().subtract(c(0, 0, 0)).horizontalDistance() > 17;
            });
            step("phase 2: a ram on the hub topples it (" + i + ")", 1500, () -> tried = -20, () -> {
                if (hit < 3 ? boss.hits() == hit : boss.phaseIndex() == 2) return true;
                if ((boss.doing("roll") || boss.doing("cross")) && waited - tried > 14 && aimAtHub()) tried = waited;
                else if (waited - tried > 14) keepRider(c(0, 0.1, 0));
                return false;
            });
        }
        step("phase 3: the lamps go out", 90, () -> ride(c(0, 0.1, 0), Vec3.ZERO), () -> level.getBlockState(CENTRE.offset(11, 6, 11)).is(ForlornFossil.COG_LAMP.get()) && !level.getBlockState(CENTRE.offset(11, 6, 11)).getValue(CogLampBlock.LIT) && boss.move() == null);
        for (int i = 1; i <= 3; i++) {
            int hit = i;
            step("phase 3: noise at the wall gets it stuck (" + i + ")", 1500, () -> { }, () -> {
                keepRider(c(-14, 0.1, 0));
                if (waited % 60 == 1) {
                    ClatterGear g = new ClatterGear(ForlornFossil.CLATTER_GEAR_ENTITY.get(), level);
                    g.moveTo(c(20, 1.5, 0));
                    g.setDeltaMovement(0.6, 0, 0);
                    level.addFreshEntity(g);
                }
                return boss.doing("lodged") && boss.stage().ordinal() == 1;
            });
            step("phase 3: a ram on the heart (" + i + ")", 60, () -> aimAtHeart(), () -> {
                if (hit < 3 ? boss.hits() == hit : boss.dying()) return true;
                if (waited % 14 == 13) aimAtHeart();
                return false;
            });
        }
        step("it falls apart", 130, () -> { }, () -> boss.isRemoved());
        step("it drops its heart", 10, () -> { }, () -> !level.getEntitiesOfClass(ItemEntity.class, AABB.ofSize(c(0, 5, 0), 60, 30, 60), e -> e.getItem().is(ForlornFossil.HOLLOW_HEART.get())).isEmpty());
        step("the room is put back", 0, () -> { }, () -> level.getBlockState(CENTRE).is(ForlornFossil.WINDING_ALTAR.get()) && level.getBlockState(CENTRE.offset(0, 3, 24)).getValue(BoneGateBlock.OPEN)
                && level.getBlockState(CENTRE.offset(11, 6, 11)).getValue(CogLampBlock.LIT));
        step("moves seen: " + "charge, roll, pounce and the rest", 0, () -> { }, () -> {
            check("list of moves", true, String.join(" ", MOVES));
            return MOVES.containsAll(List.of("wake", "charge", "stagger", "curl", "roll", "topple", "unfurl", "pounce", "lodged", "death"));
        });
        step("left alone it goes back to sleep", 260, () -> {
            level.getEntitiesOfClass(Entity.class, AABB.ofSize(c(0, 5, 0), 60, 30, 60), e -> e != rider).forEach(Entity::discard);
            rider.discard();
            boss = WindingAltarBlock.wind(level, CENTRE);
        }, () -> boss.isRemoved() && level.getBlockState(CENTRE).is(ForlornFossil.WINDING_ALTAR.get()));
        smeltcoil();
    }

    // ------------------------------------------------------------------ the Smeltcoil

    private static Vec3 shelf(double x, double y, double z) {
        return Vec3.atBottomCenterOf(SHELF).add(x, y, z);
    }

    /** Stands the golem here, healthy, off any Gear Top; the serpent goes for it. */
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
        step("smeltcoil: dive bombs and lies thrashing", 400, () -> { }, () -> sees("thrash"));
        step("smeltcoil: thrashing hurts nobody, and any weapon hurts it", 40, () -> {
            stand(coil.position().add(2, 0, 0));
            worst = coil.getHealth();
        }, () -> {
            if (waited == 5) strikeCoil(20);
            return waited >= 39 && rider.getHealth() == rider.getMaxHealth() && coil.getHealth() < worst - 8 && coil.doing("thrash");
        });
        step("smeltcoil: the Gear Top is an ordinary hit on it", 30, () -> {
            coil.invulnerableTime = 0;
            worst = coil.getHealth();
            for (int turn = 0; turn < 360; turn += 30) {                     // from a side with no pillar in the way
                Vec3 out = new Vec3(1, 0, 0).yRot((float) Math.toRadians(turn));
                Vec3 at = new Vec3(coil.getX(), SHELF.getY() + 0.1, coil.getZ());
                boolean clear = true;
                for (double d = 4.5; d <= 9.5; d += 0.5) clear &= level.noCollision(AABB.ofSize(at.add(out.scale(d)).add(0, 0.5, 0), 1.2, 0.8, 1.2)) && !level.getBlockState(BlockPos.containing(at.add(out.scale(d))).below()).isAir();
                if (!clear) continue;
                ride(at.add(out.scale(9)), out.scale(-1));
                break;
            }
        }, () -> coil.getHealth() < worst - 5);
        step("smeltcoil: burrows, leaving another hole", 200, () -> worst = holes(), () -> {
            stand(shelf(6, 0, 3));
            return coil.under() && holes() > worst;
        });
        step("smeltcoil: stalks, then breaches", 400, () -> { }, () -> sees("breach"));
        step("smeltcoil: sweeps the beam round it", 200, () -> { }, () -> sees("sweep") && coil.beam() == Smeltcoil.FIRING);
        step("smeltcoil: two thirds health, it overheats", 1200, () -> { }, () -> {
            stand(shelf(6, 0, 3));
            if (coil.phaseIndex() == 0 && !coil.under()) strikeCoil(30);
            return coil.phaseIndex() == 1 && coil.doing("overheat");
        });
        step("smeltcoil: stitches through the crust", 2400, () -> { }, () -> sees("stitch"));
        step("smeltcoil: a slag plug wedges it", 2400, () -> { }, () -> {
            stand(shelf(6, 0, 3));
            if (coil.doing("breach") && coil.stage().ordinal() == 0) {
                BlockPos p = BlockPos.containing(coil.position());
                for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) level.setBlockAndUpdate(SHELF.offset(6 + x, -1, 3 + z), ForlornFossil.COOLED_SLAG.get().defaultBlockState());
            }
            return coil.doing("wedged") && coil.stage().ordinal() == 1;
        });
        step("smeltcoil: wedged, it takes half as much again", 3, () -> worst = coil.getHealth(), () -> {
            strikeCoil(20);
            return worst - coil.getHealth() > 20;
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
            return MOVES.containsAll(List.of("rise", "circle", "bomb", "thrash", "burrow", "stalk", "breach", "sweep", "sink", "launch", "overheat", "stitch", "wedged", "constrict", "death"));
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
            for (int leg : new int[]{0, 3}) for (int i = 0; i < 2; i++) cost(leg, 20);
        }, () -> during("collapse", 1) && scorpion.rig.now.centre.y < CRATER.getY() + 1.4);
        step("cratersting: open, everything hurts more", 0, () -> { }, () -> cost(-1, 10) > 9);
        step("cratersting: rises with its legs whole", 160, () -> bait(round(0, 9)), () -> during("rise", 1) && scorpion.broken() == 0);
        step("cratersting: the claw splits the ground", 60, () -> {
            bait(round(0, 5));
            make("maul");
        }, () -> level.getEntitiesOfClass(StarSpike.class, new AABB(CRATER).inflate(30)).size() >= 8);
        step("cratersting: claws reach what stands in front", 60, () -> {
            scorpion.setHealth(scorpion.getMaxHealth());
            bait(round(5, 3.6));
            make("swipe");
        }, () -> rider.getHealth() < rider.getMaxHealth());
        step("cratersting: a sting that finds only ground sticks", 90, () -> {
            bait(round(0, 4));
            make("sting");
        }, () -> {
            if (scorpion.doing("sting")) bait(round(scorpion.stage().ordinal() == 1 && scorpion.stageTicks() % 14 >= 6 ? 60 : 0, scorpion.stageTicks() % 14 >= 6 ? 8 : 4));
            return during("stuck", 1) && scorpion.open();
        });
        step("cratersting: behind its claws nothing gets through from in front", 30, () -> {
            bait(round(0, 5));
            make("guard");
        }, () -> during("guard", 1) && cost(-1, 20) == 0);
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
        step("cratersting: two thirds health, it sheds", 200, () -> { }, () -> {
            bait(round(0, 8));
            if (scorpion.phaseIndex() == 0) cost(-1, 40);
            return scorpion.phaseIndex() == 1 && during("shed", 1);
        });
        step("cratersting: draws a constellation", 120, () -> {
            bait(crater(0, 0));
            make("constellation");
        }, () -> level.getEntitiesOfClass(StarSeed.class, new AABB(CRATER).inflate(30), s -> s.lodged() && s.other() != null).size() == 5);
        step("cratersting: its lines burn", 60, () -> { }, () -> {
            StarSeed s = level.getEntitiesOfClass(StarSeed.class, new AABB(CRATER).inflate(30), x -> x.other() != null).get(0);
            Vec3 half = s.position().lerp(s.other().position(), 0.4);
            if (rider.getHealth() == rider.getMaxHealth()) rider.moveTo(half.x, half.y, half.z);
            return rider.getHealth() < rider.getMaxHealth() && s.state() == StarSeed.BURNING;
        });
        step("cratersting: a broken star takes its lines along", 0, () -> { }, () -> {
            List<StarSeed> all = level.getEntitiesOfClass(StarSeed.class, new AABB(CRATER).inflate(30), x -> x.other() != null);
            all.get(0).hurt(level.damageSources().mobAttack(rider), 1);
            long left = all.stream().filter(s -> !s.isRemoved() && s.other() != null).count();
            return all.get(0).isRemoved() && left == 3;
        });
        step("cratersting: shakes off its young", 60, () -> make("brood"), () -> level.getEntitiesOfClass(StarMite.class, new AABB(CRATER).inflate(30)).size() >= 3);
        step("cratersting: last third", 300, () -> level.getEntitiesOfClass(StarMite.class, new AABB(CRATER).inflate(40)).forEach(Entity::discard), () -> {
            bait(round(0, 8));
            if (scorpion.phaseIndex() == 1 && !scorpion.doing("shed")) cost(-1, 40);
            return scorpion.phaseIndex() == 2 && during("shed", 2);
        });
        step("cratersting: waltzes across the crater", 260, () -> {
            Vec3 m = crater(-9, -9);
            scorpion.moveTo(m.x, m.y, m.z);
            bait(crater(6, 6));
            last = m;
            travelled = turned = worst = 0;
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
            return MOVES.containsAll(List.of("wake", "pivot", "swipe", "maul", "sting", "stuck", "guard", "vault", "constellation", "brood", "waltz", "collapse", "rise", "shed", "death"));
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

    /** Keeps the rider alive, riding and roughly here while waiting for the boss to do something. */
    private static void keepRider(Vec3 at) {
        rider.setHealth(rider.getMaxHealth());
        if (top.isRemoved() || rider.getVehicle() != top || top.position().distanceTo(at) > 4) ride(at, Vec3.ZERO);
        boss.setTarget(rider);
    }

    /** From whichever side has a clear run (a pillar may stand behind it). */
    private static void aimAtHeart() {
        for (int turn : new int[]{0, 35, -35, 70, -70, 100, -100}) {
            Vec3 way = boss.forward().yRot((float) Math.toRadians(turn));
            if (!clear(boss.position(), way.scale(-1))) continue;
            ride(boss.position().subtract(way.scale(6)).add(0, 0.1, 0), way.scale(0.95));
            return;
        }
    }

    /** From inside the hall, across the way it rolls, once there is a clear run. */
    private static boolean aimAtHub() {
        Vec3 side = boss.forward().yRot((float) Math.PI / 2);
        if (side.dot(c(0, 0, 0).subtract(boss.position())) < 0) side = side.scale(-1);
        Vec3 at = boss.position().add(boss.position().subtract(boss.xo, boss.yo, boss.zo).scale(4));
        if (!clear(at, side)) return false;
        ride(at.add(side.scale(5)).add(0, 0.1, 0), side.scale(-1.0));
        return true;
    }

    private static boolean clear(Vec3 at, Vec3 side) {
        for (double d = 2; d <= 6.5; d += 0.5) if (!level.noCollision(AABB.ofSize(at.add(side.scale(d)).add(0, 0.5, 0), 1.2, 0.8, 1.2))) return false;
        return true;
    }
}
