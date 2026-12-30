package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.boss.dredge.Dredge;
import IGoByJake.quicreate.boss.world.CrustPlan;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Build-only: how fast the Dredge's head goes from tick to tick, and whether it falters where one move turns into the next. */
final class FlowTest {
    private static Dredge boss;
    private static Dummy prey;
    private static Vec3 was;
    private static final List<String> AT = new ArrayList<>();
    private static final List<Double> GOES = new ArrayList<>();
    private static final List<Double> TURNS = new ArrayList<>();
    private static Vec3 way;
    private static final List<Double> OLD = new ArrayList<>(), NEW = new ArrayList<>();

    private static String share(List<Double> l) {
        return String.format("%.0f degrees off on average, over 30 in %.0f %% of ticks", l.stream().mapToDouble(d -> d).average().orElse(0), 100.0 * l.stream().filter(d -> d > 30).count() / Math.max(1, l.size()));
    }

    private FlowTest() {
    }

    static void steps(BlockPos shelf) {
        SelfTest.step("flow: the Dredge", 60, () -> {
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
                SelfTest.level.setChunkForced((shelf.getX() >> 4) + x, (shelf.getZ() >> 4) + z, true);
                SelfTest.level.getChunk((shelf.getX() >> 4) + x, (shelf.getZ() >> 4) + z);
            }
            CrustPlan.build(SelfTest.level, shelf);
        }, () -> {
            List<Dredge> all = SelfTest.level.getEntitiesOfClass(Dredge.class, new AABB(shelf).inflate(40));
            if (all.isEmpty()) return false;
            boss = all.get(0);
            return boss.asleep();
        });
        for (int p = 0; p < 3; p++) {
            int phase = p;
            SelfTest.step("flow: stretch " + (p + 1), 2700, () -> {
                if (phase > 0) boss.setPhase(phase);
            }, () -> {
                // it walks about, as one does
                double a = SelfTest.waited * 0.012;
                Vec3 at = Vec3.atBottomCenterOf(shelf).add(Math.cos(a) * 9, 0, Math.sin(a * 1.7) * 9);
                if (prey == null || prey.isRemoved()) {
                    prey = new Dummy(SelfTest.level);
                    prey.moveTo(at.x, at.y, at.z);
                    SelfTest.level.addFreshEntity(prey);
                }
                prey.setHealth(prey.getMaxHealth());
                prey.fallDistance = 0;
                prey.setDeltaMovement(Vec3.ZERO);
                prey.moveTo(at.x, at.y, at.z);
                boss.setTarget(prey);
                Vec3 now = boss.position();
                if (was != null) {
                    Vec3 v = now.subtract(was);
                    AT.add(boss.asleep() ? "asleep" : name());
                    GOES.add(v.length());
                    TURNS.add(way == null || v.lengthSqr() < 1.0E-4 || way.lengthSqr() < 1.0E-4 ? 0 : Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, v.normalize().dot(way.normalize()))))));
                    way = v;
                }
                if (was != null && boss.doing("stitch") && way != null && way.lengthSqr() > 0.01) {
                    Vec3 w = way.normalize();
                    OLD.add(Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, boss.getLookAngle().dot(w))))));
                    NEW.add(Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, boss.nose(1).dot(w))))));
                }
                was = now;
                return SelfTest.waited >= 2600;
            });
        }
        SelfTest.step("flow: what it came to", 0, () -> {
            Map<String, List<double[]>> joins = new TreeMap<>();
            int still = 0, falters = 0, all = 0;
            String example = "";
            for (int i = 12; i < AT.size() - 14; i++) {
                if (!AT.get(i).contains(" ") && GOES.get(i) < 0.03 && !AT.get(i).equals("asleep") && !AT.get(i).equals("thrash")) still++;
                String a = AT.get(i - 1).split(" ")[0], b = AT.get(i).split(" ")[0];
                if (a.equals(b) || a.equals("-")) continue;
                int k = i;
                while (k < AT.size() - 14 && AT.get(k).startsWith("-")) k++;
                b = AT.get(k).split(" ")[0];
                double before = 0, after = 0, least = 9, turn = 0;
                for (int n = 5; n <= 9; n++) before += GOES.get(i - n) / 5;
                for (int n = 5; n <= 9; n++) after += GOES.get(k + n) / 5;
                for (int n = i - 4; n <= k + 4; n++) {
                    least = Math.min(least, GOES.get(n));
                    turn = Math.max(turn, TURNS.get(n));
                }
                all++;
                boolean f = least < 0.6 * Math.min(before, after);
                if (f) falters++;
                joins.computeIfAbsent(a + ">" + b, z -> new ArrayList<>()).add(new double[]{before, least, after, k - i, f ? 1 : 0, turn});
                if (f && example.length() < 1500) {
                    StringBuilder s = new StringBuilder(a + ">" + b + ":");
                    for (int n = i - 8; n <= k + 9; n++) s.append(n == i || n == k ? " |" : " ").append(String.format("%.2f", GOES.get(n)));
                    example += s + "; ";
                }
            }
            joins.forEach((n, l) -> {
                double[] m = new double[6];
                for (double[] d : l) for (int j = 0; j < 6; j++) m[j] += d[j] / l.size();
                SelfTest.check("flow " + n, true, String.format("%d times: before %.2f, least %.2f, after %.2f, %.1f ticks between, falters %.0f %%, sharpest turn %.0f", l.size(), m[0], m[1], m[2], m[3], m[4] * 100, m[5]));
            });
            SelfTest.check("flow: its head in the stitches", !NEW.isEmpty() && NEW.stream().filter(d -> d > 30).count() * 10 < NEW.size(), "as it was: " + share(OLD) + "; now: " + share(NEW));
            SelfTest.check("flow: speeds", true, example);
            SelfTest.check("flow: no lull between two moves", falters * 10 <= all && still == 0, falters + " of " + all + " changes falter, " + still + " ticks quite still");
        }, () -> true);
    }

    private static String name() {
        for (String s : new String[]{"rise", "launch", "circle", "ball", "bomb", "thrash", "burrow", "stalk", "breach", "lash", "spin", "snap", "sink", "stitch", "constrict", "overheat", "death"}) if (boss.doing(s)) return s;
        return "-";
    }
}
