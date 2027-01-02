package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.boss.core.BossMove;
import IGoByJake.quicreate.boss.core.LairBoss;
import IGoByJake.quicreate.boss.core.PhasedBoss;
import IGoByJake.quicreate.boss.dredge.Dredge;
import IGoByJake.quicreate.boss.world.CrustPlan;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.function.Supplier;

/** Build-only: every boss with two people in its arena, who walk about and hit it; one dies, one leaves, both leave. Whom is it after, and when does it change its mind? */
final class CrowdTest {
    /** A player who can be hit, as far as a boss can tell. */
    private static final class Somebody extends FakePlayer {
        int hits;
        float harm;
        boolean gone;

        Somebody(ServerLevel l, String name) {
            super(l, new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name));
        }

        @Override
        public boolean hurt(DamageSource source, float amount) {
            hits++;
            harm += amount;
            return true;
        }

        @Override
        public boolean isInvulnerableTo(DamageSource source) {
            return false;
        }

        @Override
        public boolean isAlive() {
            return !gone;
        }
    }

    private static Somebody a, b;
    private static PhasedBoss boss;
    private static LivingEntity was;
    private static int swaps, during, onA, onB, stretch, longest;
    private static final Map<String, Integer> WHERE = new TreeMap<>();

    static void steps() {
        one("dredge", () -> {
            BlockPos s = new BlockPos(8, -40, 12008);
            force(s);
            CrustPlan.build(SelfTest.level, s);
            return s;
        }, s -> SelfTest.level.getEntitiesOfClass(Dredge.class, new AABB(s).inflate(40)).stream().findFirst().orElse(null), 14);
        for (Fight<?> f : List.of(EarthTest.W, EarthTest.D, MoonTest.S, MoonTest.R, RatKingTest.F, FossilTest.F, MarsTest.M, VenusTest.H, MercuryTest.R)) one(f.name, () -> {
            force(f.centre);
            f.arena.build(SelfTest.level, f.centre);
            return f.centre;
        }, s -> f.bodies().stream().findFirst().orElse(null), Math.min(13, f.arena.out * 0.6));
    }

    private static void force(BlockPos at) {
        int cx = at.getX() >> 4, cz = at.getZ() >> 4;
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
            SelfTest.level.setChunkForced(cx + x, cz + z, true);
            SelfTest.level.getChunk(cx + x, cz + z);
        }
    }

    private static LivingEntity after() {
        try {
            var f = PhasedBoss.class.getDeclaredField("after");
            f.setAccessible(true);
            return (LivingEntity) f.get(boss);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void walk(Vec3 mid, double wide, int t) {
        double p = t * 0.016, q = 2.4 - t * 0.011;
        Vec3 one = mid.add(Math.cos(p) * wide, 0, Math.sin(p * 1.7) * wide), two = mid.add(Math.cos(q * 1.3) * wide, 0, Math.sin(q) * wide);
        a.moveTo(one.x, one.y, one.z);
        b.moveTo(two.x, two.y, two.z);
    }

    private static boolean asleep() {
        return boss instanceof Dredge d ? d.asleep() : ((LairBoss) boss).asleep();
    }

    private static void one(String name, Supplier<BlockPos> builds, java.util.function.Function<BlockPos, PhasedBoss> finds, double wide) {
        BlockPos[] at = new BlockPos[1];
        Vec3[] mid = new Vec3[1];
        String n = "two people, " + name + ": ";
        SelfTest.step(n + "there it is", 80, () -> {
            Fight.now = null;
            boss = null;
            at[0] = builds.get();
            mid[0] = Vec3.atBottomCenterOf(at[0]);
        }, () -> SelfTest.waited > 5 && (boss = finds.apply(at[0])) != null);
        SelfTest.step(n + "a fight", 1900, () -> {
            a = new Somebody(SelfTest.level, "anna");
            b = new Somebody(SelfTest.level, "bert");
            for (Somebody s : List.of(a, b)) {
                s.setGameMode(GameType.SURVIVAL);
                SelfTest.level.players().add(s);
            }
            walk(mid[0], wide, 0);
            if (boss instanceof Dredge d) d.rouse();
            else ((LairBoss) boss).rouse();
            was = null;
            swaps = during = onA = onB = stretch = longest = 0;
            WHERE.clear();
        }, () -> {
            int t = SelfTest.waited;
            walk(mid[0], wide, t);
            boss.setHealth(boss.getMaxHealth() * (t < 600 ? 0.97F : t < 1200 ? 0.6F : 0.3F));
            boss.invulnerableTime = 0;
            if (t % 15 == 7) boss.hurt(SelfTest.level.damageSources().playerAttack(t % 30 == 7 ? a : b), 1);
            LivingEntity now = after();
            if (now != was && was != null && now != null) {
                swaps++;
                longest = Math.max(longest, stretch);
                stretch = 0;
                if (boss.move() != null && boss.stage() != BossMove.Stage.RECOVER && (boss.stageTicks() > 2 || boss.stage() == BossMove.Stage.ACTIVE && boss.move().length(BossMove.Stage.WINDUP) > 2)) {
                    during++;
                    WHERE.merge(boss.move().id, 1, Integer::sum);
                }
            }
            stretch++;
            if (now == a) onA++;
            if (now == b) onB++;
            was = now;
            if (t < 1800) return false;
            longest = Math.max(longest, stretch);
            int all = Math.max(1, onA + onB);
            System.out.println("[crowd] " + name + String.format(": after the one %d %%, the other %d %%; changes %d, in the middle of an attack %d %s; longest on one %.0f s; hits %d and %d", onA * 100 / all, onB * 100 / all, swaps, during, WHERE, longest / 20.0, a.hits, b.hits));
            SelfTest.check(n + "both get their share", onA * 100 / all > 15 && onB * 100 / all > 15, String.format("%d %% and %d %%, hits %d and %d", onA * 100 / all, onB * 100 / all, a.hits, b.hits));
            SelfTest.check(n + "does not change its mind in the middle of an attack", during == 0, during + " of " + swaps + " " + WHERE);
            return true;
        });
        int[] wrong = new int[1];
        SelfTest.step(n + "one dies: it goes on with the other", 400, () -> {
            b.gone = true;
            wrong[0] = 0;
        }, () -> {
            walk(mid[0], wide, 1800 + SelfTest.waited);
            boss.setHealth(boss.getMaxHealth() * 0.6F);
            if (SelfTest.waited > 2 && after() == b) wrong[0]++;
            if (SelfTest.waited < 300) return false;
            SelfTest.check(n + "never after the dead one", wrong[0] == 0 && !asleep(), wrong[0] + " ticks, asleep " + asleep());
            return true;
        });
        SelfTest.step(n + "that one is back, and the first leaves the game", 500, () -> {
            b.gone = false;
            SelfTest.level.players().remove(a);
            a.hits = b.hits = 0;
        }, () -> {
            walk(mid[0], wide, 2100 + SelfTest.waited);
            boss.setHealth(boss.getMaxHealth() * 0.6F);
            if (SelfTest.waited < 300) return false;
            SelfTest.check(n + "it is after the one who is back", after() == b && !asleep(), "hits " + b.hits + ", gone one's " + a.hits);
            return true;
        });
        SelfTest.step(n + "nobody left: asleep and whole again", 700, () -> SelfTest.level.players().remove(b), () -> asleep() && boss.getHealth() == boss.getMaxHealth());
        SelfTest.step(n + "away with it", 0, () -> {
            SelfTest.level.players().remove(a);
            SelfTest.level.players().remove(b);
            boss.discard();
        }, () -> true);
    }
}
