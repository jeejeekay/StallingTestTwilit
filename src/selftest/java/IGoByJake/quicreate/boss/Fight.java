package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.boss.body.Gait;
import IGoByJake.quicreate.boss.core.BeastBoss;
import IGoByJake.quicreate.boss.core.LairBoss;
import IGoByJake.quicreate.boss.core.BossMove;
import IGoByJake.quicreate.boss.core.PhasedBoss;
import IGoByJake.quicreate.boss.world.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.BooleanSupplier;

import static IGoByJake.quicreate.boss.SelfTest.check;

/** Build-only: a fight with one boss in its own arena, a {@link Dummy} standing in for the player, and the checks every boss has to pass. */
public class Fight<T extends PhasedBoss> {
    /** The one whose checks are running now: watched every tick. */
    static Fight<?> now;
    public final String name;
    public final Class<T> kind;
    public final Arena arena;
    public final BlockPos centre;
    public T boss;
    public Dummy prey;
    public final Set<String> moves = new TreeSet<>();
    final Joints joints = new Joints();
    public double slid, bent, travelled, turned, twirl, highest;
    public int steps;
    /** Its walking body, for those that have one; {@link #footing} looks at it. */
    public java.util.function.Supplier<Gait> gait = () -> null;
    public float was;
    public int count;
    private final Vec3[] paw = new Vec3[Gait.LEGS];
    private final boolean[] down = new boolean[Gait.LEGS];
    private Vec3 stood = Vec3.ZERO;
    private float faced;
    private int jumped;
    /** What it was at when it turned the most in one tick. */
    public String spun = "";
    private Gait walker;
    private int made;

    public Fight(String name, Class<T> kind, Arena arena, int z) {
        this.name = name;
        this.kind = kind;
        this.arena = arena;
        centre = new BlockPos(8, -30 + Math.max(0, -arena.deep - 24), z);
    }

    // ------------------------------------------------------------------ places

    public AABB room() {
        return new AABB(centre).inflate(arena.out + 14);
    }

    public Vec3 d(double x, double y, double z) {
        return Vec3.atBottomCenterOf(centre).add(x, y, z);
    }

    public Vec3 d(double x, double z) {
        return d(x, 0, z);
    }

    /** So many degrees round from its nose (to its right), so far off. */
    public Vec3 round(double degrees, double far) {
        return boss.position().add(Gait.forward(boss.getYRot() + degrees).scale(far));
    }

    // ------------------------------------------------------------------ doing things

    public void bait(Vec3 at) {
        if (prey == null || prey.isRemoved()) {
            prey = new Dummy(SelfTest.level);
            prey.moveTo(at.x, at.y, at.z);
            SelfTest.level.addFreshEntity(prey);
        }
        prey.removeAllEffects();
        prey.clearFire();
        prey.setTicksFrozen(0);
        prey.setHealth(prey.getMaxHealth());
        prey.invulnerableTime = prey.hurtTime = 0;
        prey.setDeltaMovement(Vec3.ZERO);
        prey.fallDistance = 0;
        prey.moveTo(at.x, at.y, at.z);
        if (boss != null) boss.setTarget(prey);
    }

    public void place(double x, double z, float yaw) {
        boss.endMove();
        Vec3 p = d(x, z);
        boss.moveTo(p.x, p.y, p.z);
        boss.face(yaw);
        jumped = 4;                                                  // put there by a check, not turned
        boss.setDeltaMovement(Vec3.ZERO);
    }

    @SuppressWarnings("unchecked")
    public static List<BossMove<?>> all(PhasedBoss boss) {
        try {
            var f = PhasedBoss.class.getDeclaredField("moves");
            f.setAccessible(true);
            boss.phase();
            return (List<BossMove<?>>) f.get(boss);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    public static void start(PhasedBoss boss, String id) {
        for (BossMove<?> m : all(boss)) if (m.id.equals(id)) {
            boss.startMove(m);
            return;
        }
        throw new IllegalStateException("no move " + id);
    }

    public void make(String id) {
        start(boss, id);
    }

    public boolean during(String id, int stage) {
        return boss.doing(id) && boss.stage().ordinal() == stage;
    }

    public boolean blow(float amount) {
        boss.invulnerableTime = 0;
        return boss.hurt(SelfTest.level.damageSources().mobAttack(prey), amount);
    }

    public <E extends Entity> List<E> around(Class<E> type) {
        return SelfTest.level.getEntitiesOfClass(type, room(), Entity::isAlive);
    }

    /** Of those with two bodies, only the one that counts. */
    public List<T> bodies() {
        return around(kind).stream().filter(b -> !(b instanceof LairBoss l) || l.leads()).toList();
    }

    public boolean dropped(Item item) {
        var all = SelfTest.level.getEntitiesOfClass(ItemEntity.class, room(), e -> boss == null || e.tickCount < 300);
        return item == null || all.stream().anyMatch(e -> e.getItem().is(item));
    }

    public void step(String what, int most, Runnable start, BooleanSupplier until) {
        SelfTest.step(name + ": " + what, most, () -> {
            now = this;
            start.run();
        }, until);
    }

    // ------------------------------------------------------------------ what every boss has to pass

    public void builds() {
        step("its arena builds, with it asleep in there", 60, () -> {
            int cx = centre.getX() >> 4, cz = centre.getZ() >> 4;
            for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
                SelfTest.level.setChunkForced(cx + x, cz + z, true);
                SelfTest.level.getChunk(cx + x, cz + z);
            }
            int n = arena.build(SelfTest.level, centre);
            check(name + ": arena blocks", n > 900, "" + n);
        }, () -> {
            List<T> all = bodies();
            if (all.isEmpty()) return false;
            boss = all.get(0);
            return SelfTest.waited > 5 && (!(boss instanceof LairBoss b) || b.asleep());
        });
    }

    /** Asleep, with a pig in its room that even bites it: only people wake it. */
    public void sleeps() {
        net.minecraft.world.entity.animal.Pig[] pig = new net.minecraft.world.entity.animal.Pig[1];
        step("a pig does not wake it", 50, () -> {
            pig[0] = net.minecraft.world.entity.EntityType.PIG.create(SelfTest.level);
            pig[0].setNoAi(true);
            pig[0].moveTo(d(3, 6));
            SelfTest.level.addFreshEntity(pig[0]);
        }, () -> {
            if (SelfTest.waited == 20) (boss.getParts() == null || boss.getParts().length == 0 ? boss : boss.getParts()[0]).hurt(SelfTest.level.damageSources().mobAttack(pig[0]), 3);
            if (!((LairBoss) boss).asleep()) SelfTest.check0(name + ": asleep beside a pig", false, "" + SelfTest.waited);
            if (SelfTest.waited < 45) return false;
            boolean ok = ((LairBoss) boss).asleep() && pig[0].getHealth() == pig[0].getMaxHealth();
            pig[0].discard();
            return ok;
        });
    }

    /** Its structure is there, and the world can put it together. */
    public void generates(String structure) {
        step("the world knows its structure", 0, () -> { }, () -> SelfTest.level.registryAccess().registryOrThrow(Registries.STRUCTURE).containsKey(structure.equals("boneyard") ? new net.minecraft.resources.ResourceLocation("cataclysm", "desert_site") : Bosses.id(structure)));
    }

    /** Starts every move it has, one after another, and lets each run out: nothing may hang or break. */
    public void everyMove(Set<String> not, Vec3 where, int most) {
        int[] at = {-1};
        step("every move runs to its end", most, () -> {
            at[0] = -1;
            Listed.check(name, boss);
            boss.endMove();
        }, () -> {
            boss.setHealth(boss.getMaxHealth() * 0.9F);
            if (boss.move() != null && SelfTest.waited > 1) {
                if (!boss.isRemoved()) prey.setHealth(prey.getMaxHealth());
                return false;
            }
            List<BossMove<?>> all = all(boss);
            do at[0]++; while (at[0] < all.size() && not.contains(all.get(at[0]).id));
            if (at[0] >= all.size()) return true;
            bait(where);
            boss.startMove(all.get(at[0]));
            return false;
        });
    }

    /**
     * Every move, broken off a moment after each of its stages has begun, the way a phase or a stun breaks it off in a real fight. Nothing may be
     * left behind by that: no flying, no walking through walls, nothing held, and it goes on fighting.
     */
    public void brokenOff(Set<String> not, Vec3 where, int most) {
        int[] at = {-1, 2, 1};                                       // which move, in which of its stages, how long it is given to come to itself
        boolean[] was = new boolean[3];
        step("every move can be broken off anywhere", most, () -> {
            at[0] = -1;
            at[1] = 2;
            at[2] = 2;
            boss.endMove();
        }, () -> {
            boss.setHealth(boss.getMaxHealth() * 0.9F);
            prey.setHealth(prey.getMaxHealth());
            List<BossMove<?>> all = all(boss);
            if (at[2] == 0) {
                BossMove<?> m = all.get(at[0]);
                if (boss.move() == m && (boss.stage().ordinal() < at[1] || boss.stageTicks() < 3)) return false;
                at[2] = 4;
            }
            boss.endMove();
            if (--at[2] > 0) return false;
            boolean aloft = boss instanceof LairBoss l && l.aloft();
            if (at[0] >= 0 && !(boss instanceof IGoByJake.quicreate.boss.venus.Toxolotl && boss.noPhysics && boss.isNoGravity()) && (boss.noPhysics != was[0] || boss.isNoGravity() != was[1] || aloft != was[2]))
                check(name + ": left hanging after " + all.get(at[0]).id + " " + BossMove.Stage.values()[at[1]], false, boss.noPhysics + " " + boss.isNoGravity() + " " + aloft);
            if (at[0] < 0 || ++at[1] > 2 || at[1] == 2 && all.get(at[0]).length(BossMove.Stage.ACTIVE) > 70) {
                do at[0]++; while (at[0] < all.size() && not.contains(all.get(at[0]).id));
                at[1] = 0;
            }
            if (at[0] >= all.size()) return true;
            bait(where);
            was[0] = boss.noPhysics;
            was[1] = boss.isNoGravity();
            was[2] = aloft;
            boss.startMove(all.get(at[0]));
            return false;
        });
    }

    /** How often each move was used, and how often somebody who keeps walking round was hit in the course of it. */
    private final java.util.Map<String, int[]> tally = new java.util.TreeMap<>();
    private String under = "";

    private String also = "";

    public void tally() {
        if (SelfTest.waited < 2) {
            tally.clear();
            under = "";
        }
        String id = boss.move() == null ? "" : boss.move().id;
        for (T b : around(kind)) if (b != boss) {                  // and the other one, if there are two
            String its = b.move() == null ? "" : b.move().id;
            if (!its.equals(also) && !its.isEmpty()) tally.computeIfAbsent("+" + its, k -> new int[2])[0]++;
            also = its;
        }
        tally.computeIfAbsent("(ticks)", k -> new int[2])[0]++;
        if (around(kind).stream().anyMatch(b -> b.move() != null)) tally.get("(ticks)")[1]++;
        if (!id.equals(under) && !id.isEmpty()) tally.computeIfAbsent(id, k -> new int[2])[0]++;
        under = id;
        if (prey == null || !hurt(prey)) return;
        tally.computeIfAbsent(id.isEmpty() ? "(after)" : id, k -> new int[2])[1]++;
        prey.setHealth(prey.getMaxHealth());
        prey.invulnerableTime = 0;
    }

    public void tells() {
        StringBuilder all = new StringBuilder();
        tally.forEach((id, n) -> all.append(id).append(' ').append(n[1]).append('/').append(n[0]).append("  "));
        check(name + ": hits per use", true, all.toString());
    }

    /** Left to itself for this long, struck now and then, moved from act to act. */
    public void chooses(int ticks, int atLeast, float blow, float keepAbove) {
        step("chooses for itself, all through the fight", ticks + 10, () -> {
            arena.build(SelfTest.level, centre);
            boss = bodies().get(0);
            moves.clear();
            turned = travelled = bent = twirl = 0;
            bait(d(0, 6));
            if (boss instanceof LairBoss b) b.rouse();
        }, () -> {
            tally();
            double a = SelfTest.waited * 0.013, r = 7 + 5 * Math.sin(SelfTest.waited * 0.021);
            bait(d(Math.cos(a) * r, Math.sin(a) * r));
            if (SelfTest.waited % 25 == 0) blow(blow);
            if (boss.getHealth() < keepAbove) boss.setHealth(keepAbove + 25);                  // it is meant to live through this one
            int each = ticks / boss.phases();
            if (SelfTest.waited % each == 0 && SelfTest.waited > 0 && boss.phaseIndex() < SelfTest.waited / each && boss.phaseIndex() + 1 < boss.phases()) boss.setPhase(boss.phaseIndex() + 1);
            return SelfTest.waited >= ticks;
        });
        step("its own choices", 0, () -> { }, () -> {
            tells();
            for (String s : joints.found()) check(name + ": joint " + s, true, "");
            check(name + ": chosen", true, String.join(" ", moves) + String.format("; %.0f degrees over %.0f blocks, back bent up to %.0f, most in one tick %.1f", turned, travelled, bent, twirl));
            return moves.size() >= atLeast && boss.position().subtract(d(0, 0)).horizontalDistance() < arena.out && boss.getY() > centre.getY() + arena.deep - 5;
        });
        reaches(700, 5);
    }

    /** While set, nobody is put on the ground who is meant to be higher up. */
    public boolean high;
    private final java.util.Map<BlockPos, net.minecraft.world.level.block.state.BlockState> tower = new java.util.LinkedHashMap<>();
    private Vec3 top = Vec3.ZERO;

    /** Somebody has piled up so many blocks here and stands on them. */
    public void piles(Vec3 at, int n) {
        BlockPos foot = BlockPos.containing(at.x, at.y + 0.01, at.z);
        for (int i = 0; i < n; i++) {
            BlockPos p = foot.above(i);
            tower.put(p, SelfTest.level.getBlockState(p));
            SelfTest.level.setBlockAndUpdate(p, net.minecraft.world.level.block.Blocks.COBBLESTONE.defaultBlockState());
        }
        top = Vec3.atBottomCenterOf(foot.above(n));
        high = true;
    }

    public Vec3 top() {
        return top;
    }

    public void clears() {
        tower.forEach((p, s) -> SelfTest.level.setBlockAndUpdate(p, s));
        tower.clear();
        high = false;
    }

    /** Four blocks up is no place to sit a fight out. */
    public void reaches(int ticks, int atLeast) {
        int[] hits = {0};
        java.util.Map<String, Integer> by = new java.util.TreeMap<>();
        step("somebody four blocks up is not left alone", ticks + 20, () -> {
            hits[0] = 0;
            by.clear();
            piles(d(5, 6), 4);
        }, () -> {
            if (prey != null && hurt(prey)) {
                hits[0]++;
                by.merge(boss.move() == null ? "(after)" : boss.move().id, 1, Integer::sum);
            }
            bait(top);
            boss.setHealth(Math.max(boss.getHealth(), boss.getMaxHealth() * 0.3F));
            if (SelfTest.waited < ticks) return false;
            clears();
            check(name + ": hits on the tower", true, by.toString());
            return hits[0] >= atLeast;
        });
    }

    public static Item item(String id) {
        return net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(id));
    }

    public void settles(BooleanSupplier also) {
        settles(also, 1.5);
    }

    public void settles(BooleanSupplier also, double near) {
        step("left alone, it goes home, heals and sleeps", 460, () -> {
            prey.discard();
            prey = null;
            boss.setTarget(null);
        }, () -> boss instanceof LairBoss b && b.asleep() && boss.getHealth() == boss.getMaxHealth() && boss.phaseIndex() == 0 && boss.position().distanceTo(d(0, 0)) < near && also.getAsBoolean());
    }

    /** Beats on it from a side that counts until it is done for, and waits for it to go. No item: nothing is looked for. */
    public void dies(double from, double far, float each, int most, Item drops, BooleanSupplier also) {
        step("it can be killed", most, () -> { }, () -> {
            if (boss.dying()) return boss.doing("death");
            bait(round(from, far));
            blow(each);
            return false;
        });
        step("it ends, leaves its prize, and its room is put right", 260, () -> { }, () -> boss.isRemoved() && dropped(drops) && also.getAsBoolean());
    }

    public void footing(double bends, double most) {
        step("it walks: feet that are down never slid, and it bends as it turns", 0, () -> { }, () -> {
            check(name + ": numbers", true, String.format("slid %.6f, %.0f degrees over %.0f blocks, %d steps, back bent up to %.0f, most in one tick %.1f (%s)", slid, turned, travelled, steps, bent, twirl, spun));
            return slid < 1.0E-6 && bent > bends && twirl < most && steps > 40;
        });
    }

    /** Every tick: feet that are down stay put; the back bends; it doesn't spin where it stands. */
    void watch() {
        if (boss == null || boss.isRemoved()) return;
        joints.look(boss);
        if (boss.move() != null) moves.add(boss.move().id);
        highest = Math.max(highest, boss.getY() - centre.getY());
        if (boss.position().distanceTo(stood) > 2 || Math.abs(Mth.wrapDegrees(boss.getYRot() - faced)) > 30) jumped = 4;      // put there by a check, not walked
        else if (jumped > 0) jumped--;
        boolean moved = jumped > 0;
        Gait body = boss instanceof BeastBoss b ? b.gait : gait.get();
        if (body != walker || body != null && body.made() != made) {                                       // another body altogether, or the same one afresh
            walker = body;
            made = body == null ? 0 : body.made();
            java.util.Arrays.fill(paw, null);
        }
        if (body != null) {
            for (Gait.Leg leg : body.legs) {
                int i = leg.index;
                if (paw[i] != null && down[i] && leg.down && !moved) slid = Math.max(slid, paw[i].distanceTo(leg.foot));
                if (paw[i] != null && !down[i] && leg.down) steps++;
                paw[i] = leg.foot;
                down[i] = leg.down;
            }
            if (!moved) bent = Math.max(bent, Math.abs(body.bendOfBack()));
        }
        if (!moved) {
            travelled += boss.position().subtract(stood).horizontalDistance();
            double by = boss.stage() == IGoByJake.quicreate.boss.core.BossMove.Stage.RECOVER && boss.stageTicks() <= 1 && boss.doing("drop") ? 0 : Math.abs(Mth.wrapDegrees(boss.getYRot() - faced));      // off the ceiling: the same way round, said anew
            turned += by;
            if (by > twirl) {
                twirl = by;
                spun = boss.move() == null ? "walking" : boss.move().id + " " + boss.stage() + " " + boss.stageTicks();
            }
        }
        stood = boss.position();
        faced = boss.getYRot();
    }

    String state() {
        return boss == null ? "" : name + " " + boss.position() + " yaw " + boss.getYRot() + " phase " + boss.phaseIndex() + " health " + boss.getHealth()
                + " move " + (boss.move() == null ? "none" : boss.move().id + " " + boss.stage() + " " + boss.stageTicks()) + " removed " + boss.isRemoved() + " prey " + (prey == null ? "none" : prey.position() + " " + prey.getHealth());
    }

    public static boolean hurt(LivingEntity e) {
        return e.getHealth() < e.getMaxHealth();
    }

    public static void set(Class<?> in, Object of, String field, Object value) {
        try {
            var f = in.getDeclaredField(field);
            f.setAccessible(true);
            f.set(of, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    public static Object get(Class<?> in, Object of, String field) {
        try {
            var f = in.getDeclaredField(field);
            f.setAccessible(true);
            return f.get(of);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
