package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.block.CairnBlock;
import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.cairnfang.Cairnfang;
import IGoByJake.forlornfossil.cairnfang.Cairnling;
import IGoByJake.forlornfossil.cairnfang.Gait;
import IGoByJake.forlornfossil.cairnfang.Hide;
import IGoByJake.forlornfossil.cairnfang.StoneTooth;
import IGoByJake.forlornfossil.cairnfang.ThrownFang;
import IGoByJake.forlornfossil.world.DenPlan;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static IGoByJake.forlornfossil.SelfTest.check;
import static IGoByJake.forlornfossil.SelfTest.step;

/** Build-only: the fight with Cairnfang. */
public final class CairnfangTest {
    public static final BlockPos DEN = new BlockPos(8, -30, 1208);
    private static final Set<String> MOVES = new TreeSet<>();
    private static final Vec3[] PAW = new Vec3[Gait.LEGS];
    private static final boolean[] DOWN = new boolean[Gait.LEGS];
    static Cairnfang beast;
    private static IronGolem prey;
    private static double slid, bent, travelled, turned, twirl;
    private static int steps, count, jumped;
    private static float was, faced;
    private static Vec3 stood = Vec3.ZERO;

    private CairnfangTest() {
    }

    private static AABB den() {
        return new AABB(DEN).inflate(40);
    }

    private static Vec3 d(double x, double z) {
        return Vec3.atBottomCenterOf(DEN).add(x, 0, z);
    }

    /** So many degrees round from its nose (to its right), so far off. */
    private static Vec3 round(double degrees, double far) {
        return beast.position().add(Gait.forward(beast.getYRot() + degrees).scale(far));
    }

    private static void bait(Vec3 at) {
        if (prey == null || prey.isRemoved()) {
            prey = EntityType.IRON_GOLEM.create(SelfTest.level);
            prey.setNoAi(true);
            prey.moveTo(at.x, at.y, at.z);
            SelfTest.level.addFreshEntity(prey);
        }
        prey.removeAllEffects();
        prey.setHealth(prey.getMaxHealth());
        prey.invulnerableTime = 0;
        prey.setDeltaMovement(Vec3.ZERO);
        prey.moveTo(at.x, at.y, at.z);
        if (beast != null) beast.setTarget(prey);
    }

    private static void place(double x, double z, float yaw) {
        beast.endMove();
        Vec3 p = d(x, z);
        beast.moveTo(p.x, p.y, p.z);
        beast.face(yaw);
        beast.setDeltaMovement(Vec3.ZERO);
    }

    @SuppressWarnings("unchecked")
    private static void make(String id) {
        try {
            var f = PhasedBoss.class.getDeclaredField("moves");
            f.setAccessible(true);
            for (BossMove<?> m : (List<BossMove<?>>) f.get(beast)) if (m.id.equals(id)) {
                beast.startMove(m);
                return;
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        throw new IllegalStateException("no move " + id);
    }

    private static boolean during(String id, int stage) {
        return beast.doing(id) && beast.stage().ordinal() == stage;
    }

    private static boolean blow(float amount) {
        beast.invulnerableTime = 0;
        return beast.hurt(SelfTest.level.damageSources().mobAttack(prey), amount);
    }

    private static List<Cairnling> loose() {
        return SelfTest.level.getEntitiesOfClass(Cairnling.class, den(), Entity::isAlive);
    }

    private static BlockPos lit() {
        for (int[] c : DenPlan.CAIRNS) {
            BlockPos p = DEN.offset(c[0], 2, c[1]);
            var s = SelfTest.level.getBlockState(p);
            if (s.is(ForlornFossil.CAIRN.get()) && s.getValue(CairnBlock.EMBER)) return p;
        }
        return null;
    }

    private static int standing() {
        int n = 0;
        for (int[] c : DenPlan.CAIRNS) if (SelfTest.level.getBlockState(DEN.offset(c[0], 2, c[1])).is(ForlornFossil.CAIRN.get())) n++;
        return n;
    }

    private static void slay(Cairnling k) {
        k.invulnerableTime = 0;
        k.hurt(SelfTest.level.damageSources().mobAttack(prey), 100);
    }

    static String state() {
        return beast == null ? "" : "; cairnfang " + beast.position() + " yaw " + beast.getYRot() + " phase " + beast.phaseIndex() + " health " + beast.getHealth() + " wears " + beast.worn() + " fangs " + beast.fangs()
                + " embers " + beast.embers() + " loose " + loose().stream().map(k -> k.seat() + ":" + k.state()).toList() + " move " + (beast.move() == null ? "none" : beast.move().id + " " + beast.stage() + " " + beast.stageTicks()) + " removed " + beast.isRemoved();
    }

    /** Every tick: paws that are down stay put; the back bends; it doesn't spin where it stands. */
    static void watch() {
        if (beast == null || beast.isRemoved()) return;
        if (beast.move() != null) MOVES.add(beast.move().id);
        if (beast.position().distanceTo(stood) > 2 || Math.abs(Mth.wrapDegrees(beast.getYRot() - faced)) > 30) jumped = 4;      // put there by a check, not walked
        else if (jumped > 0) jumped--;
        boolean moved = jumped > 0;
        for (Gait.Leg leg : beast.gait.legs) {
            int i = leg.index;
            if (PAW[i] != null && DOWN[i] && leg.down && !moved) slid = Math.max(slid, PAW[i].distanceTo(leg.foot));
            if (PAW[i] != null && !DOWN[i] && leg.down) steps++;
            PAW[i] = leg.foot;
            DOWN[i] = leg.down;
        }
        if (!moved) {
            bent = Math.max(bent, Math.abs(beast.gait.bendOfBack()));
            travelled += beast.position().subtract(stood).horizontalDistance();
            double by = Math.abs(Mth.wrapDegrees(beast.getYRot() - faced));
            turned += by;
            twirl = Math.max(twirl, by);
        }
        stood = beast.position();
        faced = beast.getYRot();
    }

    static void steps() {
        step("cairnfang: its den builds, with it asleep in a heap", 40, () -> {
            int cx = DEN.getX() >> 4, cz = DEN.getZ() >> 4;
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
                SelfTest.level.setChunkForced(cx + x, cz + z, true);
                SelfTest.level.getChunk(cx + x, cz + z);
            }
            check("cairnfang: den blocks", DenPlan.build(SelfTest.level, DEN) > 10000, "");
        }, () -> {
            List<Cairnfang> all = SelfTest.level.getEntitiesOfClass(Cairnfang.class, den());
            if (all.isEmpty()) return false;
            beast = all.get(0);
            return beast.asleep() && beast.gait.ready() && beast.gait.now.chest.y < DEN.getY() + 1.1 && standing() == 6 && SelfTest.level.getBiome(DEN.above(2)).is(ForlornFossil.id("cairn_den"));
        });
        step("cairnfang: keeps sleeping while you stay back", 30, () -> bait(d(0, 15)), () -> SelfTest.waited == 29 && beast.asleep());
        step("cairnfang: wakes when you come close", 5, () -> bait(d(2, 7)), () -> !beast.asleep() && beast.doing("wake"));
        step("cairnfang: stands up and howls", 110, () -> { }, () -> during("wake", 2) && beast.gait.now.chest.y > DEN.getY() + 1.8);
        step("cairnfang: a blow from behind lands on a wolf, not on it", 0, () -> bait(round(170, 4)), () -> {
            beast.endMove();
            was = beast.getHealth();
            return blow(8) && beast.getHealth() == was && beast.worn() == 12;
        });
        step("cairnfang: and in the end shakes that wolf off", 30, () -> { }, () -> {
            bait(round(170, 4));
            if (beast.worn() == 12) blow(8);
            return beast.worn() == 11 && loose().size() == 1 && beast.getHealth() == was;
        });
        step("cairnfang: from the front its fangs turn blows aside", 12, () -> {
            place(0, 0, 0);
            make("furrow");
            count = beast.worn();
            bait(round(0, 5));
        }, () -> SelfTest.waited > 8 && !blow(60) && beast.worn() == count);
        step("cairnfang: a killed wolf leaves its ember in a cairn", 10, () -> loose().forEach(CairnfangTest::slay), () -> beast.embers() == 1 && lit() != null);
        step("cairnfang: howls it up again", 70, () -> {
            bait(round(0, 9));
            make("howl");
        }, () -> loose().size() == 1 && beast.embers() == 0 && lit() == null);
        step("cairnfang: a loose wolf climbs back on", 700, () -> { }, () -> {
            bait(d(0, 14));
            if (SelfTest.waited % 200 == 0) place(0, 0, 0);
            return beast.worn() == 12 && loose().isEmpty();
        });
        step("cairnfang: an ember put out stays out", 30, () -> {
            bait(round(170, 4));
            for (int i = 0; i < 40 && beast.worn() == 12; i++) {
                unpry();
                blow(16);
            }
            loose().forEach(CairnfangTest::slay);
            BlockPos p = lit();
            if (p != null) SelfTest.level.getBlockState(p).attack(SelfTest.level, p, net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(SelfTest.level));
        }, () -> SelfTest.waited > 8 && beast.worn() == 11 && beast.embers() == 0 && lit() == null);
        step("cairnfang: leaps onto where you stood", 60, () -> {
            place(0, -6, 0);
            bait(d(0, 4));
            was = 0;
            make("leap");
        }, () -> {
            was = Math.max(was, (float) (beast.getY() - DEN.getY()));
            return during("leap", 2) && beast.stageTicks() > 2 && was > 1.8 && beast.position().distanceTo(d(0, 4)) < 3.5 && !beast.noPhysics && !beast.isNoGravity() && prey.getHealth() < prey.getMaxHealth();
        });
        step("cairnfang: rakes what is in front of it", 45, () -> {
            place(0, 0, 0);
            bait(d(0, 4.4));
            make("rake");
        }, () -> prey.getHealth() < prey.getMaxHealth());
        step("cairnfang: the wolves on its flank bite", 30, () -> {
            place(0, 0, 0);
            bait(d(2.0, 0.3));
            make("snapside");
        }, () -> prey.getHealth() < prey.getMaxHealth());
        step("cairnfang: charges a cairn down and is stuck in it", 110, () -> {
            place(0, 0, -90);
            bait(d(17, 0));
            count = beast.worn();
            make("charge");
        }, () -> {
            prey.setHealth(prey.getMaxHealth());
            return during("lodged", 1) && standing() == 5 && beast.worn() <= count - 2 && beast.open();
        });
        step("cairnfang: stuck, a blow from the front gets through", 0, () -> {
            bait(round(0, 5));
            count = beast.worn();
        }, () -> {
            unpry();
            return blow(20) && beast.worn() < count;
        });
        step("cairnfang: tears a row of stone out of the ground", 60, () -> {
            loose().forEach(Entity::discard);
            place(0, 0, 0);
            bait(d(0, 8));
            make("furrow");
        }, () -> SelfTest.level.getEntitiesOfClass(StoneTooth.class, den()).size() >= 9);
        step("cairnfang: the row hurts", 40, () -> { }, () -> prey.getHealth() < prey.getMaxHealth());
        step("cairnfang: where it is bare, it bleeds, and sheds at two thirds", 400, () -> { }, () -> {
            bait(round(180, 4));
            unpry();
            blow(18);
            return beast.phaseIndex() == 1 && during("shed", 1);
        });
        step("cairnfang: eats an ember and grows its hide again", 260, () -> {
            loose().forEach(CairnfangTest::slay);
            bait(d(0, 0));
            place(0, -3, 0);
            count = beast.worn();
            was = beast.getHealth();
            check("cairnfang: embers for it", beast.embers() > 0, "" + beast.embers());
            make("gnaw");
        }, () -> {
            bait(d(0, 0));
            return beast.getHealth() > was && beast.worn() > count;
        });
        step("cairnfang: hurt while it eats, it loses its meal", 260, () -> {
            check("cairnfang: another ember", beast.embers() > 0, "" + beast.embers());
            make("gnaw");
        }, () -> {
            bait(round(180, 4));
            if (during("gnaw", 1)) {
                unpry();
                blow(14);
            }
            return beast.doing("stagger") && beast.open();
        });
        step("cairnfang: scatters its whole hide as a pack", 60, () -> {
            for (int[] c : DenPlan.CAIRNS) {
                BlockPos p = DEN.offset(c[0], 2, c[1]);
                if (SelfTest.level.getBlockState(p).is(ForlornFossil.CAIRN.get())) SelfTest.level.setBlockAndUpdate(p, ForlornFossil.CAIRN.get().defaultBlockState());
            }
            loose().forEach(Entity::discard);
            wear(Hide.ALL);
            bait(d(0, 0));
            make("scatter");
        }, () -> beast.worn() == 0 && loose().size() == 12);
        step("cairnfang: and gathers it again", 520, () -> { }, () -> {
            bait(d(0, 0));
            return beast.worn() >= 9;
        });
        step("cairnfang: ran as bare bone the while", 0, () -> { }, () -> {
            check("cairnfang: turning so far", true, String.format("%.0f degrees over %.0f blocks, %d steps, back bent up to %.0f, most in one tick %.1f", turned, travelled, steps, bent, twirl));
            return bent > 18 && twirl < 19 && steps > 100;
        });
        step("cairnfang: last third", 400, () -> { }, () -> {
            bait(round(180, 4));
            unpry();
            blow(30);
            return beast.phaseIndex() == 2 && during("shed", 2);
        });
        step("cairnfang: throws a fang and it stands in the ground", 80, () -> {
            loose().forEach(Entity::discard);
            place(0, -8, 0);
            bait(d(0, 3));
            make("hurl");
        }, () -> Integer.bitCount(beast.fangs()) == 1 && fang() != null && fang().state() == ThrownFang.STUCK);
        step("cairnfang: broken there, it is gone for good", 10, () -> {
            bait(d(9, 9));
            for (int i = 0; i < 6 && fang() != null; i++) fang().hurt(SelfTest.level.damageSources().mobAttack(prey), 8);
        }, () -> beast.doing("stagger") && Integer.bitCount(beast.fangs()) == 1 && fang() == null);
        step("cairnfang: crosses four times, then has to breathe", 160, () -> {
            place(0, -8, 0);
            travelled = 0;
            make("crosscut");
        }, () -> {
            bait(d(0, 0));
            return during("crosscut", 2) && beast.open() && travelled > 12;
        });
        step("cairnfang: it can be killed", 500, () -> { }, () -> {
            bait(round(180, 4));
            unpry();
            if (!beast.dying()) blow(40);
            return beast.dying() && beast.doing("death");
        });
        step("cairnfang: lies down, leaves a fang, and the cairns stand again", 200, () -> { }, () -> beast.isRemoved() && loose().isEmpty() && standing() == 6
                && !SelfTest.level.getEntitiesOfClass(ItemEntity.class, den(), e -> e.getItem().is(ForlornFossil.STONE_FANG.get())).isEmpty());
        step("cairnfang: a paw that is down never slid", 0, () -> { }, () -> {
            check("cairnfang: worst slide", true, "" + slid);
            return slid < 1.0E-6;
        });
        step("cairnfang: moves seen", 0, () -> { }, () -> {
            check("list of the beast's moves", true, String.join(" ", MOVES));
            return MOVES.containsAll(List.of("wake", "leap", "rake", "charge", "lodged", "furrow", "snapside", "howl", "scatter", "gnaw", "hurl", "crosscut", "stagger", "shed", "death"));
        });
        step("cairnfang: chooses for itself, all through the fight", 2300, () -> {
            DenPlan.build(SelfTest.level, DEN);
            beast = SelfTest.level.getEntitiesOfClass(Cairnfang.class, den()).get(0);
            MOVES.clear();
            turned = travelled = bent = twirl = 0;
            bait(d(0, 6));
            beast.rouse();
        }, () -> {
            double a = SelfTest.waited * 0.013, r = 7 + 5 * Math.sin(SelfTest.waited * 0.021);
            bait(d(Math.cos(a) * r, Math.sin(a) * r));
            if (SelfTest.waited % 25 == 0) blow(9);
            if (beast.getHealth() < 80) beast.setHealth(110);                       // it is meant to live through this one
            if (SelfTest.waited % 60 == 0 && !loose().isEmpty()) slay(loose().get(0));
            if (SelfTest.waited == 700 || SelfTest.waited == 1400) beast.setPhase(beast.phaseIndex() + 1);
            return SelfTest.waited >= 2200;
        });
        step("cairnfang: its own choices", 0, () -> { }, () -> {
            check("chosen by the beast", true, String.join(" ", MOVES) + String.format("; %.0f degrees over %.0f blocks, back bent up to %.0f, most in one tick %.1f", turned, travelled, bent, twirl));
            return MOVES.size() >= 9 && beast.position().subtract(d(0, 0)).horizontalDistance() < Cairnfang.ARENA + 2 && beast.getY() > DEN.getY() - 0.5;
        });
        step("cairnfang: left alone, it goes home, heals and sleeps", 330, () -> {
            prey.discard();
            prey = null;
        }, () -> beast.asleep() && beast.getHealth() == beast.getMaxHealth() && beast.worn() == 12 && beast.fangs() == 3 && standing() == 6 && loose().isEmpty() && beast.position().distanceTo(d(0, 0)) < 1);
    }

    private static ThrownFang fang() {
        List<ThrownFang> all = SelfTest.level.getEntitiesOfClass(ThrownFang.class, den(), Entity::isAlive);
        return all.isEmpty() ? null : all.get(0);
    }

    private static void set(String field, Object value) {
        try {
            var f = Cairnfang.class.getDeclaredField(field);
            f.setAccessible(true);
            f.set(beast, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The next blow counts at once. */
    private static void unpry() {
        set("pryWait", 0);
    }

    @SuppressWarnings("unchecked")
    static void wear(Cairnfang b, int bits) {
        try {
            var f = Cairnfang.class.getDeclaredField("BOUND");
            f.setAccessible(true);
            b.getEntityData().set((net.minecraft.network.syncher.EntityDataAccessor<Integer>) f.get(null), bits);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void wear(int bits) {
        wear(beast, bits);
    }

    /** For the pictures. */
    public static void dress(Cairnfang b, int bits) {
        wear(b, bits);
    }
}
