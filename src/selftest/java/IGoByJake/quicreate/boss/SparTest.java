package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.boss.core.BossMove;
import IGoByJake.quicreate.boss.core.LairBoss;
import IGoByJake.quicreate.boss.core.PhasedBoss;
import IGoByJake.quicreate.boss.dredge.Dredge;
import IGoByJake.quicreate.boss.entity.Field;
import IGoByJake.quicreate.boss.entity.Shot;
import IGoByJake.quicreate.boss.world.CrustPlan;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Build-only: fights every boss with the gear of its place in the pack and with always the same skill, and says how long it took, how much it was
 * hurt and by what. Not a check: numbers to line the bosses up by. The fencer is a real player body: its own armour, enchantments, swing and legs.
 */
final class SparTest {
    private SparTest() {
    }

    record Gear(String name, String[] worn, int protection, String blade, int sharp, int power) { }

    static final Gear IRON = new Gear("iron", new String[]{"iron_helmet", "iron_chestplate", "iron_leggings", "iron_boots"}, 0, "iron_sword", 0, 0);
    static final Gear MOON = new Gear("space suit II", new String[]{"ad_astra:space_helmet", "ad_astra:space_suit", "ad_astra:space_pants", "ad_astra:space_boots"}, 2, "diamond_sword", 2, 2);
    static final Gear MARS = new Gear("diamond III", new String[]{"diamond_helmet", "diamond_chestplate", "diamond_leggings", "diamond_boots"}, 3, "diamond_sword", 3, 3);
    static final Gear HOT = new Gear("netherite suit III", new String[]{"ad_astra:netherite_space_helmet", "ad_astra:netherite_space_suit", "ad_astra:netherite_space_pants", "ad_astra:netherite_space_boots"}, 3, "netherite_sword", 4, 4);
    static final Gear ICE = new Gear("jet suit IV", new String[]{"ad_astra:jet_suit_helmet", "ad_astra:jet_suit", "ad_astra:jet_suit_pants", "ad_astra:jet_suit_boots"}, 4, "cataclysm:the_incinerator", 5, 5);

    static final class Fencer extends FakePlayer {
        final Random dice;
        final Gear gear;
        Mob boss;
        Vec3 middle = Vec3.ZERO;
        double room = 20, skill = 0.6, blind = 0.4;
        float harm, worst;
        int deaths, hits, swings, arrows, near;
        final Map<String, float[]> by = new TreeMap<>();
        private final Map<Integer, Integer> dull = new java.util.HashMap<>();
        /** Nobody stays on the red spire. */
        double shuns;
        boolean swims, back;
        private final Map<Integer, Integer> sees = new java.util.HashMap<>();
        private int flee, wait, draw, side = 1, sideFor, leap;
        private Vec3 away = Vec3.ZERO;
        private String was = "";
        Vec3 begins = Vec3.ZERO;
        int wet, still, lost;
        float lately;

        Fencer(ServerLevel l, Gear gear, int seed) {
            super(l, new GameProfile(UUID.nameUUIDFromBytes(("fencer" + seed).getBytes()), "fencer"));
            this.gear = gear;
            dice = new Random(seed);
            setGameMode(GameType.SURVIVAL);
            EquipmentSlot[] on = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (int i = 0; i < 4; i++) {
                ItemStack s = new ItemStack(Fight.item(gear.worn[i]));
                if (gear.protection > 0) s.enchant(Enchantments.ALL_DAMAGE_PROTECTION, gear.protection);
                setItemSlot(on[i], s);
            }
            ItemStack blade = new ItemStack(Fight.item(gear.blade));
            if (gear.sharp > 0) blade.enchant(Enchantments.SHARPNESS, gear.sharp);
            setItemInHand(InteractionHand.MAIN_HAND, blade);
            for (var f : ServerPlayer.class.getDeclaredFields()) if (f.getType() == int.class && !java.lang.reflect.Modifier.isStatic(f.getModifiers())) try {
                f.setAccessible(true);
                if (f.getInt(this) == 60) f.setInt(this, 0);              // three seconds of grace for whoever has just joined
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }

        @Override
        public boolean isInvulnerableTo(DamageSource s) {
            return false;
        }

        @Override
        public boolean hurt(DamageSource s, float amount) {
            float before = getHealth() + getAbsorptionAmount();
            int d = deaths;
            boolean met = super.hurt(s, amount);
            float lost = deaths > d ? before : before - getHealth() - getAbsorptionAmount();
            if (lost <= 0) return met;
            harm += lost;
            worst = Math.max(worst, lost);
            hits++;
            String k = (s.getEntity() == null ? s.getMsgId() : doing().isEmpty() ? s.getMsgId() : doing());
            float[] n = by.computeIfAbsent(k, x -> new float[3]);
            n[0]++;
            n[1] += lost;
            n[2] = Math.max(n[2], lost);
            return met;
        }

        @Override
        public void die(DamageSource s) {
            deaths++;
            setHealth(getMaxHealth());
            removeAllEffects();
            clearFire();
        }

        String doing() {
            if (boss instanceof PhasedBoss b) return b.move() == null ? b.lastMove() + "'" : b.move().id;
            Object o = call(boss, "getAttackState");
            if (o instanceof Integer i && i != 0) return "state " + i;
            o = call(boss, "getAnimation");
            if (o == null) return "";
            for (Class<?> c = boss.getClass(); c != null && c != Object.class; c = c.getSuperclass()) for (var f : c.getDeclaredFields()) if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) && f.getType().isInstance(o)) try {
                f.setAccessible(true);
                if (f.get(null) == o) return f.getName().startsWith("NO_") ? "" : f.getName().toLowerCase(java.util.Locale.ROOT);
            } catch (ReflectiveOperationException | RuntimeException e) {
                return "";
            }
            return "";
        }

        private List<Entity> parts() {
            List<Entity> all = new ArrayList<>();
            List<Mob> bodies = new ArrayList<>(List.of(boss));
            if (boss instanceof LairBoss b) for (var o : level().getEntitiesOfClass(b.getClass(), new AABB(middle, middle).inflate(room + 10))) if (o != b && o.isAlive() && !o.asleep()) bodies.add(o);
            for (Mob m : bodies) {
                var p = m.getParts();
                if (p != null) for (Entity e : p) if (e != null && e.isPickable()) all.add(e);
                if (p == null || p.length == 0 || m.isPickable()) all.add(m);
            }
            if (ForgeRegistries.ENTITY_TYPES.getKey(boss.getType()).getNamespace().equals("mowziesmobs")) all.addAll(level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(16), m -> m != boss && m.isAlive()));
            return all;
        }

        private static Vec3 on(AABB b, Vec3 p) {
            return new Vec3(Mth.clamp(p.x, b.minX, b.maxX), Mth.clamp(p.y, b.minY, b.maxY), Mth.clamp(p.z, b.minZ, b.maxZ));
        }

        private void go(Vec3 way, boolean run) {
            Vec3 w = swims ? way : way.multiply(1, 0, 1);
            if (w.lengthSqr() < 1.0E-4) {
                zza = xxa = 0;
                setSprinting(false);
                return;
            }
            if (swims) {
                setDeltaMovement(way.normalize().scale(run ? 0.26 : 0.16));
                zza = xxa = 0;
                return;
            }
            w = w.normalize();
            if (run) setYRot((float) Math.toDegrees(Math.atan2(-w.x, w.z)));
            double a = Math.toRadians(getYRot()), ahead = -Math.sin(a) * w.x + Math.cos(a) * w.z, left = Math.cos(a) * w.x + Math.sin(a) * w.z;
            zza = (float) ahead;
            xxa = (float) left;
            setSprinting(run && ahead > 0.7);
        }

        private void looks(Vec3 at) {
            Vec3 d = at.subtract(getEyePosition());
            setYRot((float) Math.toDegrees(Math.atan2(-d.x, d.z)));
            setXRot((float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())));
            yHeadRot = getYRot();
        }

        /** Is it standing in this mark, and which way is out? */
        private Vec3 out(Field f) {
            Vec3 d = position().subtract(f.position()).multiply(1, 0, 1);
            double r = f.reach() + 0.6;
            if (f.kind() == Field.MARK) return d.length() < r && Math.abs(getY() - f.getY()) < 4 ? d.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : d : null;
            if (f.kind() == Field.FAN) {
                double way = Math.atan2(d.z, d.x), off = Math.abs(Mth.wrapDegrees(Math.toDegrees(way - f.shape().x)));
                return d.length() < r && off < Math.toDegrees(f.shape().y) + 5 ? d : null;
            }
            if (f.kind() == Field.LANE) {
                Vec3 run = new Vec3(f.shape().x, 0, f.shape().z), one = run.normalize();
                double t = d.dot(one);
                Vec3 off = d.subtract(one.scale(t));
                return t > -1 && t < run.length() + 1 && off.length() < r ? off.lengthSqr() < 0.01 ? new Vec3(-one.z, 0, one.x) : off : null;
            }
            return null;
        }

        private void marks() {
            for (Field f : level().getEntitiesOfClass(Field.class, getBoundingBox().inflate(26))) {
                int k = f.kind();
                if (k == Field.RING || k == Field.RIPPLE) {
                    if (f.life() < 8) continue;
                    double now = f.reach() * f.done(0), far = f.position().subtract(position()).horizontalDistance(), pace = f.reach() / f.life(), in = (far - now) / Math.max(0.05, pace);
                    if (in > 1 && in <= 4 && onGround() && sees.computeIfAbsent(f.getId(), i -> dice.nextDouble() < skill ? 1 : 0) == 1) leap = 2;
                } else if (k == Field.MARK || k == Field.LANE || k == Field.FAN) {
                    Vec3 o = out(f);
                    if (o == null) continue;
                    int due = sees.computeIfAbsent(f.getId(), i -> dice.nextDouble() < skill + 0.15 ? tickCount + 6 + dice.nextInt(5) : Integer.MAX_VALUE);
                    if (tickCount >= due) {
                        away = o;
                        flee = Math.max(flee, 3);
                    }
                }
            }
        }

        @Override
        public void tick() {
            if (boss == null) return;
            if (invulnerableTime > 0) --invulnerableTime;
            getFoodData().setFoodLevel(19);
            getFoodData().setSaturation(0);
            jumping = false;
            if (boss.isAlive()) think();
            else go(Vec3.ZERO, false);
            if (leap > 0 && leap-- > 0 && onGround()) jumping = true;
            Vec3 from = position();
            doTick();
            doCheckFallDamage(getX() - from.x, getY() - from.y, getZ() - from.z, onGround());
            if (swims) setAirSupply(getMaxAirSupply());
            wet = swims ? 0 : isInWater() ? wet + 1 : Math.max(0, wet - 2);
            if (wet > 0) jumping = true;
            still = boss.getHealth() < lately ? 0 : still + 1;
            lately = boss.getHealth();
            if (getY() < middle.y - 14 || wet > 60) {                                          // somebody would swim back, or climb out
                teleportTo(begins.x, begins.y, begins.z);
                wet = 0;
                setAirSupply(getMaxAirSupply());
            } else if (still > 260 && boss.isAlive()) {                                         // lost its way
                still = 0;
                Vec3 d = boss.position().subtract(middle).multiply(1, 0, 1);
                if (d.length() > room - 2) d = d.normalize().scale(room - 2);
                teleportTo(middle.x + d.x, begins.y, middle.z + d.z);
                lost++;
            }
        }

        private void think() {
            marks();
            String now = doing();
            if (!now.equals(was) && !now.isEmpty() && !now.endsWith("'")) {                    // something begins: does it see it, and get out of the way?
                double far = boss.getBoundingBox().distanceToSqr(getEyePosition());
                if (far < 12 * 12 && dice.nextDouble() < (boss instanceof PhasedBoss ? blind * 0.5 : blind)) wait = 7 + dice.nextInt(5);
            }
            was = now;
            if (wait > 0 && --wait == 0) {
                Vec3 o = position().subtract(boss.position()).multiply(1, 0, 1);
                away = o.lengthSqr() < 0.1 ? new Vec3(1, 0, 0) : o.normalize().add(new Vec3(-o.z, 0, o.x).normalize().scale(side * 0.8));
                flee = 14;
            }
            Vec3 eye = getEyePosition();
            Entity best = null;
            Vec3 on = null;
            double least = 1.0E9;
            for (Entity e : parts()) {
                Vec3 p = on(e.getBoundingBox(), eye);
                double d = (dull.getOrDefault(e.getId(), 0) > tickCount ? 8 : 0) + p.subtract(eye).horizontalDistance() + Math.max(0, p.y - eye.y - 1.6) * 3 + Math.max(0, eye.y - p.y - 3) * 3;
                if (d < least) {
                    least = d;
                    best = e;
                    on = p;
                }
            }
            for (Shot s : level().getEntitiesOfClass(Shot.class, getBoundingBox().inflate(4))) if (s.kind() == Shot.Kind.MOON && getAttackStrengthScale(0.5F) > 0.6F && dice.nextDouble() < 0.5) {
                looks(s.position());
                attack(s);
                break;
            }
            if (--sideFor <= 0) {
                side = dice.nextBoolean() ? 1 : -1;
                sideFor = 30 + dice.nextInt(50);
            }
            boolean close = best != null && on.distanceTo(eye) <= 3;
            if (close) near++;
            if (close && getAttackStrengthScale(0.5F) >= 0.99F) {
                looks(on);
                float had = boss.getHealth();
                attack(best);
                if (boss.getHealth() >= had && best != boss) dull.put(best.getId(), tickCount + 90);          // that did nothing: somewhere else
                swings++;
            }
            Vec3 rim = position().subtract(middle).multiply(1, 0, 1);
            if (flee > 0) {
                flee--;
                Vec3 w = away.normalize();
                if (rim.length() > room - 3) w = w.subtract(rim.normalize().scale(1.2));
                go(w, true);
            } else if (best != null) {
                Vec3 to = swims ? on.subtract(eye) : on.subtract(position()).multiply(1, 0, 1), round = to.lengthSqr() < 0.01 ? Vec3.ZERO : new Vec3(-to.z, 0, to.x).normalize().scale(side);
                boolean high = !swims && on.y - eye.y > 2.7;
                if (to.length() > (high ? 9 : 2.2)) go(to, true);
                else {
                    looks(on);
                    go(rim.length() > room - 3 ? rim.scale(-1) : close ? round : high ? round : to, false);
                }
                if (!close && !swims && (high || to.length() > 7)) {
                    if (++draw >= 24) {
                        draw = 0;
                        shoot(best.getBoundingBox().getCenter());
                    }
                } else draw = 0;
            } else go(rim.length() > 5 ? rim.scale(-1) : new Vec3(-rim.z, 0, rim.x), false);
            if (back && flee <= 0) {                                                             // soft only from behind
                Vec3 f = Vec3.directionFromRotation(0, boss.yBodyRot), to = boss.position().subtract(f.scale(2)).subtract(position()).multiply(1, 0, 1), d = position().subtract(boss.position()).multiply(1, 0, 1);
                boolean front = d.dot(f) > 0;
                go(front ? new Vec3(-d.z, 0, d.x).normalize().scale(side * 1.4).add(d.normalize().scale(d.length() < 3 ? 0.7 : -0.4)) : to, to.length() > 1);
            }
            if (shuns > 0 && rim.length() < shuns) go(rim.lengthSqr() < 0.1 ? new Vec3(1, 0, 0) : rim, false);
            if (horizontalCollision && onGround()) jumping = true;
        }

        private void shoot(Vec3 at) {
            arrows++;
            AbstractArrow a = new Arrow(level(), this);
            Vec3 d = at.subtract(a.position());
            a.setBaseDamage(2 + (gear.power > 0 ? gear.power * 0.5 + 0.5 : 0));
            a.setCritArrow(true);
            a.pickup = AbstractArrow.Pickup.DISALLOWED;
            a.shoot(d.x, d.y + d.horizontalDistanceSqr() * 0.0028, d.z, 3, 1);
            level().addFreshEntity(a);
        }
    }

    private static Object call(Object on, String method, Object... with) {
        for (Class<?> c = on.getClass(); c != null; c = c.getSuperclass()) for (var m : c.getDeclaredMethods()) if (m.getName().equals(method) && m.getParameterCount() == with.length) try {
            m.setAccessible(true);
            return m.invoke(on, with);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
        return null;
    }

    private static Fencer who;
    private static Mob boss;
    private static int at = 14000;

    private static void force(BlockPos p) {
        int cx = p.getX() >> 4, cz = p.getZ() >> 4;
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
            SelfTest.level.setChunkForced(cx + x, cz + z, true);
            SelfTest.level.getChunk(cx + x, cz + z);
        }
    }

    /** A bare stone floor with a wall round it. */
    private static BlockPos yard(int wide) {
        BlockPos c = new BlockPos(8, -40, at += 200);
        force(c);
        for (int x = -wide; x <= wide; x++) for (int z = -wide; z <= wide; z++) {
            for (int y = -4; y < 0; y++) SelfTest.level.setBlock(c.offset(x, y, z), (y == -4 ? Blocks.BEDROCK : Blocks.STONE).defaultBlockState(), 2);
            if (Math.max(Math.abs(x), Math.abs(z)) == wide) for (int y = 0; y < 14; y++) SelfTest.level.setBlock(c.offset(x, y, z), Blocks.BEDROCK.defaultBlockState(), 2);
            SelfTest.level.setBlock(c.offset(x, 14, z), Blocks.BARRIER.defaultBlockState(), 2);
        }
        return c;
    }

    /** The same, full of water. */
    private static BlockPos sea(int wide) {
        BlockPos c = yard(wide);
        for (int x = 1 - wide; x < wide; x++) for (int z = 1 - wide; z < wide; z++) for (int y = 0; y < 14; y++) SelfTest.level.setBlock(c.offset(x, y, z), Blocks.WATER.defaultBlockState(), 2);
        return c;
    }

    private static final int MOST = 4400;

    private static void bout(String name, double pull, Gear gear, double room, int seed, Supplier<BlockPos> builds, Function<BlockPos, Mob> finds, Consumer<Mob> wakes) {
        BlockPos[] c = new BlockPos[1];
        float[] full = new float[2];
        int[] idle = {0};
        SelfTest.step("spar " + name + ": there it is", 100, () -> {
            Fight.now = null;
            boss = null;
            SelfTest.pull = pull;
            SelfTest.level.getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
            c[0] = builds.get();
        }, () -> SelfTest.waited > 5 && (boss = finds.apply(c[0])) != null);
        SelfTest.step("spar " + name, MOST + 200, () -> {
            who = new Fencer(SelfTest.level, gear, seed);
            who.middle = Vec3.atBottomCenterOf(c[0]);
            who.room = room;
            who.swims = SelfTest.level.getFluidState(c[0].above(3)).is(net.minecraft.tags.FluidTags.WATER) && !name.startsWith("driftback");
            who.back = name.startsWith("ferrous");
            who.shuns = name.startsWith("rams") ? 4.5 : 0;
            who.moveTo(who.middle.x, who.middle.y + 0.2, who.middle.z + Math.min(9, room * 0.6), 180, 0);
            who.begins = who.position();
            SelfTest.level.addNewPlayer(who);
            who.boss = boss;
            full[0] = boss.getMaxHealth();
            full[1] = boss.getHealth();
            wakes.accept(boss);
            boss.setTarget(who);
        }, () -> {
            if (boss.isAlive() && SelfTest.waited % 10 == 0) boss.setTarget(who);
            boolean over = !boss.isAlive() || boss instanceof PhasedBoss b && b.dying();
            if (!over && SelfTest.waited < MOST) return false;
            double s = SelfTest.waited / 20.0, left = Math.max(0, over ? 0 : boss.getHealth());
            StringBuilder all = new StringBuilder();
            who.by.entrySet().stream().sorted((p, q) -> Float.compare(q.getValue()[1], p.getValue()[1])).limit(14).forEach(e -> all.append(String.format("%s %dx%.1f(%.1f); ", e.getKey(), (int) e.getValue()[0], e.getValue()[1] / e.getValue()[0], e.getValue()[2])));
            SelfTest.check("SPAR " + name, true, String.format("%s | %.0f s%s | health %.0f armor %.0f | deaths %d | lost %.0f a minute, %d hits, worst %.1f | near %.0f%%, swings %d, arrows %d, lost its way %d, dealt %.1f a second | %s", gear.name, s, over ? "" : String.format(" NOT DONE, %.0f left", left), full[0], boss.getArmorValue() * 1.0,
                    who.deaths, who.harm / s * 60, who.hits, who.worst, 100.0 * who.near / Math.max(1, SelfTest.waited), who.swings, who.arrows, who.lost, (full[0] - left) / s, all));
            who.boss = null;
            who.discard();
            SelfTest.level.players().remove(who);
            boss.discard();
            for (Entity e : SelfTest.level.getEntitiesOfClass(Entity.class, new AABB(c[0]).inflate(60), e -> !(e instanceof net.minecraft.world.entity.player.Player))) e.discard();
            return true;
        });
    }

    private static void ours(double pull, Gear gear, Fight<?> f, double room) {
        for (int i = 0; i < 3; i++) bout(f.name + " " + (i + 1), pull, gear, room, 7 + i, () -> {
            force(f.centre);
            f.arena.build(SelfTest.level, f.centre);
            return f.centre;
        }, s -> f.bodies().stream().findFirst().orElse(null), b -> {
            if (b instanceof LairBoss l && l.asleep()) l.rouse();
        });
    }

    private static void theirs(double pull, Gear gear, String id, double room, Consumer<Mob> wakes) {
        for (int i = 0; i < 3; i++) bout(id.substring(id.indexOf(':') + 1) + " " + (i + 1), pull, gear, room, 7 + i, () -> id.endsWith("hullbreaker") || id.endsWith("leviathan") ? sea((int) room + 2) : yard((int) room + 2), s -> {
            if (SelfTest.waited < 8) return null;
            Mob m = (Mob) ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(id)).create(SelfTest.level);
            m.moveTo(s.getX() + 0.5, s.getY() + (SelfTest.level.getFluidState(s).isEmpty() ? 0 : 4), s.getZ() + 0.5, 0, 0);
            m.setPersistenceRequired();
            SelfTest.level.addFreshEntity(m);
            return m;
        }, wakes);
    }

    static void ours() {
        ours(1, IRON, EarthTest.D, 12);
        ours(1, IRON, EarthTest.W, 18);
        ours(0.165, MOON, MoonTest.R, 20);
        ours(0.165, MOON, MoonTest.S, 17);
        ours(0.165, MOON, RatKingTest.F, 15);
        ours(0.379, MARS, FossilTest.F, 17);
        ours(0.379, MARS, MarsTest.M, 15);
        for (int i = 0; i < 3; i++) bout("dredge " + (i + 1), 0.905, HOT, 20, 7 + i, () -> {
            BlockPos s = new BlockPos(8, -40, 12008);
            force(s);
            CrustPlan.build(SelfTest.level, s);
            return s;
        }, s -> SelfTest.level.getEntitiesOfClass(Dredge.class, new AABB(s).inflate(40)).stream().findFirst().orElse(null), b -> ((Dredge) b).rouse());
        ours(0.905, HOT, VenusTest.H, 15);
        ours(0.377, HOT, MercuryTest.R, 17);
    }

    static void theirs() {
        theirs(0.165, MOON, "cataclysm:ender_golem", 20, b -> { });
        theirs(0.165, MOON, "cataclysm:ender_guardian", 22, b -> { });
        theirs(0.379, MARS, "alexscaves:forsaken", 22, b -> { });
        theirs(0.379, MARS, "cataclysm:ancient_remnant", 26, b -> call(b, "setNecklace", true));
        theirs(0.905, HOT, "cataclysm:the_harbinger", 24, b -> call(b, "setIsAct", true));
        theirs(0.377, HOT, "alexscaves:magnetron", 18, b -> { });
        theirs(0.377, HOT, "cataclysm:netherite_monstrosity", 24, b -> call(b, "setIsAwaken", true));
        theirs(0.377, HOT, "cataclysm:ignis", 22, b -> { });
        theirs(0.905, HOT, "mowziesmobs:umvuthi", 20, b -> call(b, "setAngry", true));
        theirs(0.38, ICE, "mowziesmobs:frostmaw", 22, b -> call(b, "setActive", true));
        theirs(0.38, ICE, "mowziesmobs:ferrous_wroughtnaut", 16, b -> call(b, "setActive", true));
        theirs(0.38, ICE, "alexscaves:tremorsaurus", 20, b -> { });
        theirs(0.38, ICE, "alexscaves:luxtructosaurus", 26, b -> { });
        theirs(0.38, ICE, "alexscaves:hullbreaker", 24, b -> { });
        theirs(0.38, ICE, "cataclysm:the_leviathan", 28, b -> { });
        theirs(0.38, ICE, "cataclysm:maledictus", 22, b -> { });
        theirs(0.38, ICE, "cataclysm:scylla", 22, b -> call(b, "setAct", true));
    }

    /** Those that are being looked at again. */
    static void some() {
        theirs(0.377, HOT, "cataclysm:ignis", 22, b -> { });
        theirs(0.38, ICE, "alexscaves:hullbreaker", 24, b -> { });
        theirs(0.38, ICE, "cataclysm:the_leviathan", 28, b -> { });
        theirs(0.38, ICE, "cataclysm:maledictus", 22, b -> { });
    }

    /** Is every line of the list in the game, and the same after saving and loading? */
    static void strength() {
        SelfTest.step("strength: every line of the list counts", 5, () -> { }, () -> {
            com.google.gson.JsonObject file;
            try (var r = new java.io.InputStreamReader(SelfTest.level.getServer().getResourceManager().open(new ResourceLocation("quicreate", "boss_strength/progression.json")))) {
                file = com.google.gson.JsonParser.parseReader(r).getAsJsonObject();
            } catch (java.io.IOException e) {
                throw new IllegalStateException(e);
            }
            BlockPos c = yard(6);
            StringBuilder wrong = new StringBuilder();
            int n = 0;
            for (var e : file.getAsJsonArray("bosses")) {
                var one = e.getAsJsonObject();
                ResourceLocation id = new ResourceLocation(one.get("entity").getAsString());
                if (!ForgeRegistries.ENTITY_TYPES.containsKey(id)) {
                    wrong.append(id).append(" does not exist; ");
                    continue;
                }
                LivingEntity a = (LivingEntity) ForgeRegistries.ENTITY_TYPES.getValue(id).create(SelfTest.level);
                a.moveTo(c.getX(), c.getY(), c.getZ());
                SelfTest.level.addFreshEntity(a);
                double health = one.get("health").getAsDouble(), armor = one.get("armor").getAsDouble();
                float half = a.getMaxHealth() / 2;
                if (Math.abs(a.getMaxHealth() - health) > 0.5 || a.getHealth() != a.getMaxHealth() || a.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR) != null && Math.abs(a.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR) - armor) > 0.1)
                    wrong.append(id).append(' ').append(a.getHealth()).append(" of ").append(a.getMaxHealth()).append(", armor ").append(a.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR)).append("; ");
                a.setHealth(half);
                var tag = new net.minecraft.nbt.CompoundTag();
                a.saveWithoutId(tag);
                a.discard();
                LivingEntity b = (LivingEntity) a.getType().create(SelfTest.level);
                b.load(tag);
                b.setUUID(UUID.randomUUID());
                SelfTest.level.addFreshEntity(b);
                if (!id.getPath().equals("magnetron") && (Math.abs(b.getMaxHealth() - health) > 0.5 || Math.abs(b.getHealth() - half) > 0.5)) wrong       // that one does not save its health at all, that is how Alex made it
                    .append(id).append(" after loading ").append(b.getHealth()).append(" of ").append(b.getMaxHealth()).append("; ");
                b.discard();
                n++;
            }
            SelfTest.check("strength: " + n + " bosses as the list says, also after saving and loading", wrong.isEmpty() && n > 25, wrong.toString());
            return true;
        });
    }
}
