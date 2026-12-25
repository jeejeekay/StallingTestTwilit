package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.boss.BeastBoss;
import IGoByJake.forlornfossil.boss.LairBoss;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.smeltcoil.SerpentBody;
import IGoByJake.forlornfossil.smeltcoil.Smeltcoil;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Build-only: watches every piece of a body, every tick, whatever it is doing, for one that jumps. A piece jumps when it goes much farther
 * in one tick than in the ticks before and after, measured from the body it hangs on; or when it is somewhere else halfway between two ticks
 * than between where it was and where it will be, which is what a player sees as something flying off and coming back.
 */
final class Joints {
    /** Farther than this in one tick, and more than three times what it did on either side of it. */
    private static final double JUMP = 1.1, STRAYS = 0.55;

    private record Joint(Vec3 at, Vec3 way, Vec3 up) {
        Joint(Vec3 at, Vec3 way) {
            this(at, way, Vec3.ZERO);
        }
    }

    /** The worst of its kind: how far, where in the fight. */
    private record Bad(double far, String when, int times) { }

    private PhasedBoss of;
    private Vec3 stood = Vec3.ZERO;
    private Map<String, Joint> was = new HashMap<>();
    private Map<String, Double> speed = new HashMap<>(), before = new HashMap<>();
    private Map<String, String> then = new HashMap<>();
    private String move = "", last = "";
    private int still;
    private final Map<String, Bad> bad = new HashMap<>();

    private static Map<String, Joint> joints(PhasedBoss boss, float partial) {
        Map<String, Joint> all = new HashMap<>();
        Vec3 from = boss instanceof Smeltcoil ? Vec3.ZERO : boss.getPosition(partial);              // that one is as long as its way: it is measured where it is
        if (boss instanceof Smeltcoil s) for (int i = 0; i < SerpentBody.SEGMENTS; i++) all.put("segment " + i, new Joint(s.body.at(i, partial).subtract(from), Vec3.ZERO));
        else if (boss instanceof BeastBoss b) {
            if (!b.gait.ready()) return all;
            Gait.Frame f = new Gait.Frame(b.gait.build);
            f.between(b.gait.before, b.gait.now, partial);
            all.put("head", new Joint(f.head.subtract(from), f.headWay));
            all.put("chest", new Joint(f.chest.subtract(from), f.foreWay));
            all.put("hips", new Joint(f.hips.subtract(from), f.hindWay));
            for (int i = 0; i < Gait.LEGS; i++) {
                all.put("knee " + i, new Joint(f.bend[i].subtract(from), Vec3.ZERO));
                all.put("foot " + i, new Joint(f.foot[i].subtract(from), Vec3.ZERO));
            }
            for (int i = 1; i < f.tail.length; i++) all.put("tail " + i, new Joint(f.tail[i].subtract(from), Vec3.ZERO));
        } else if (boss instanceof LairBoss l) {
            Map<String, Integer> many = new HashMap<>();
            l.draw(partial, boss.tickCount - 1 + partial, (name, at, way, up, wide, along, glow) -> {
                String n = name.indexOf(';') < 0 ? name : name.substring(0, name.indexOf(';'));
                int k = many.merge(n, 1, Integer::sum);
                if (!n.equals("#")) all.put(n + " " + k, new Joint(at.subtract(from), way, up));
            });
        }
        return all;
    }

    void look(PhasedBoss boss) {
        String now = boss.move() == null ? "" : boss.move().id;
        if (!now.equals(move)) {
            last = move;
            move = now;
        }
        boolean put = boss != of || boss.position().distanceTo(stood) > 3.5;                // put there by a check
        still = put ? 6 : Math.max(0, still - 1);
        of = boss;
        stood = boss.position();
        Map<String, Joint> is = joints(boss, 1), mid = still > 0 ? Map.of() : joints(boss, 0.5F);
        String when = (last.isEmpty() ? "-" : last) + " > " + (move.isEmpty() ? "-" : move + " " + boss.stage() + " " + boss.stageTicks());
        Map<String, Double> fast = new HashMap<>();
        is.forEach((k, j) -> {
            Joint o = was.get(k);
            if (o == null || still > 0 || j.at.y < -0.6 && o.at.y < -0.6 && !(boss instanceof Smeltcoil) || k.startsWith("eye")) return;
            double d = j.at.distanceTo(o.at);
            fast.put(k, d);
            Double a = before.get(k), b = speed.get(k);
            if (a != null && b != null && b > JUMP && b > 3 * a && b > 3 * d) tell(k + " jumps", b, then.getOrDefault(k, when));
            Joint m = mid.get(k);
            if (m != null) {
                double off = m.at.distanceTo(j.at.add(o.at).scale(0.5));
                if (off > STRAYS && off > d * 0.8) tell(k + " strays between ticks", off, when);
            }
            if (j.way.lengthSqr() > 0.5 && o.way.lengthSqr() > 0.5 && j.way.dot(o.way) < -0.35) tell(k + " turns over", Math.toDegrees(Math.acos(Math.max(-1, j.way.dot(o.way)))) / 100, when);
        });
        is.forEach((k, j) -> {                                     // it points the same way and its back is suddenly its front
            Joint o = was.get(k);
            if (o != null && still <= 0 && j.up.lengthSqr() > 0.5 && o.up.lengthSqr() > 0.5 && j.at.y > -0.4 && j.way.dot(o.way) > 0.5 && j.up.dot(o.up) < -0.35) tell(k + " rolls over", Math.toDegrees(Math.acos(Math.max(-1, j.up.dot(o.up)))) / 100, when);
        });
        before = speed;
        speed = fast;
        then = new HashMap<>();
        for (String k : fast.keySet()) then.put(k, when);
        was = is;
    }

    private void tell(String what, double far, String when) {
        Bad b = bad.get(what);
        bad.put(what, b == null ? new Bad(far, when, 1) : new Bad(Math.max(b.far, far), far > b.far ? when : b.when, b.times + 1));
    }

    /** What was found, the worst first. */
    List<String> found() {
        List<Map.Entry<String, Bad>> all = new ArrayList<>(bad.entrySet());
        all.sort((a, b) -> Double.compare(b.getValue().far, a.getValue().far));
        return all.stream().filter(new java.util.function.Predicate<Map.Entry<String, Bad>>() {                 // the ten farthest, and whatever turned or rolled over
            private int seen;

            @Override
            public boolean test(Map.Entry<String, Bad> e) {
                return e.getKey().endsWith("over") || seen++ < 10;
            }
        }).limit(26).map(e -> String.format("%s %.2f x%d (%s)", e.getKey(), e.getValue().far, e.getValue().times, e.getValue().when)).toList();
    }
}
