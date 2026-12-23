package IGoByJake.forlornfossil.world;

import IGoByJake.forlornfossil.moon.LampGarden;
import IGoByJake.forlornfossil.mars.BellCave;
import IGoByJake.forlornfossil.venus.GlowPit;
import IGoByJake.forlornfossil.mercury.LodeYard;
import IGoByJake.forlornfossil.mercury.SlagWorks;
import IGoByJake.forlornfossil.earth.DriftIsle;
import IGoByJake.forlornfossil.earth.Shoals;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Every {@link Arena} there is, by name. */
public final class Arenas {
    private static final Map<String, Arena> ALL = new LinkedHashMap<>();
    public static final Arena BONEYARD = add(new BoneyardPlan()), WARREN = add(new WarrenPlan());
    public static final Arena GARDEN = add(new LampGarden());
    public static final Arena BELLS = add(new BellCave());
    public static final Arena PIT = add(new GlowPit());
    public static final Arena LODEYARD = add(new LodeYard());
    public static final Arena SLAGWORKS = add(new SlagWorks());
    public static final Arena ISLE = add(new DriftIsle());
    public static final Arena SHOALS = add(new Shoals());

    private Arenas() {
    }

    private static Arena add(Arena a) {
        ALL.put(a.id, a);
        return a;
    }

    public static Map<String, Arena> all() {
        return Collections.unmodifiableMap(ALL);
    }

    public static Arena get(String id) {
        Arena a = ALL.get(id);
        if (a == null) throw new IllegalArgumentException("No arena called " + id);
        return a;
    }
}
