package IGoByJake.quicreate.boss.client;

import IGoByJake.quicreate.boss.Bosses;
import IGoByJake.quicreate.boss.Dummy;
import IGoByJake.quicreate.boss.EarthTest;
import IGoByJake.quicreate.boss.Fight;
import IGoByJake.quicreate.boss.FossilTest;
import IGoByJake.quicreate.boss.Ghost;
import IGoByJake.quicreate.boss.MarsTest;
import IGoByJake.quicreate.boss.MercuryTest;
import IGoByJake.quicreate.boss.MoonTest;
import IGoByJake.quicreate.boss.RatKingTest;
import IGoByJake.quicreate.boss.VenusTest;
import IGoByJake.quicreate.boss.core.BossMove;
import IGoByJake.quicreate.boss.core.BossPhase;
import IGoByJake.quicreate.boss.core.LairBoss;
import IGoByJake.quicreate.boss.core.LairMove;
import IGoByJake.quicreate.boss.core.PhasedBoss;
import IGoByJake.quicreate.boss.dredge.Dredge;
import IGoByJake.quicreate.boss.mars.DireMole;
import IGoByJake.quicreate.boss.mercury.Ram;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Build-only: every boss does every move it has once, for the {@link Recorder}. */
final class RecordDemo {
    private RecordDemo() {
    }

    static Map<String, Runnable> all() {
        Map<String, Runnable> all = new LinkedHashMap<>();
        all.put("dredge", () -> run("dredge", new Stage<>("dredge", Dredge.class, new BlockPos(8, -30, 408), 26)));
        all.put("cratershear", () -> run("cratershear", new Stage<>("cratershear", MoonTest.S)));
        all.put("ray", () -> run("crescent ray", new Stage<>("crescent_ray", MoonTest.R)));
        all.put("rat", () -> run("rat king", new Stage<>("rat_king", RatKingTest.F)));
        all.put("fossil", () -> run("fossil", new Stage<>("fossil", FossilTest.F)));
        all.put("mole", () -> run("dire mole", new Stage<>("dire_mole", MarsTest.M)));
        all.put("toxolotl", () -> run("toxolotl", new Stage<>("toxolotl", VenusTest.H)));
        all.put("rams", () -> run("rams", new Stage<>("rams", MercuryTest.R)));
        all.put("driftback", () -> run("driftback", new Stage<>("driftback", EarthTest.D)));
        all.put("wreckhermit", () -> run("wreckhermit", new Stage<>("wreckhermit", EarthTest.W)));
        return all;
    }

    private static List<String> moves(String boss) {
        List<String> all = new ArrayList<>(), last = new ArrayList<>();
        try (var in = Fight.class.getResourceAsStream("/attacks.tsv")) {
            for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\\R")) {
                String[] c = line.split("\t");
                if (line.startsWith("#") || c.length < 4 || !c[0].equals(boss)) continue;
                for (String m : c[3].split(",")) if (!all.contains(m) && !last.contains(m)) (m.equals("death") ? last : all).add(m);
            }
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        all.addAll(last);
        return all;
    }

    private static <T extends PhasedBoss> void run(String boss, Stage<T> s) {
        Demo.shot(s.tag + "_place", 140, p -> {
            p.setGameMode(GameType.SPECTATOR);
            p.serverLevel().setDayTime(6000);
            p.serverLevel().getEntitiesOfClass(Dummy.class, s.box()).forEach(Entity::discard);
            if (s.arena != null) s.arena.build(p.serverLevel(), s.centre);
            else if (p.serverLevel().getEntitiesOfClass(s.kind, s.box()).isEmpty()) p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack().withLevel(p.serverLevel()).withPosition(s.d(0, 0, 0)), "quicreate arena dredge");
            Demo.look(p, s.d(-9, 9, 15), s.d(0, 1.5, 0));
        });
        Demo.shot(s.tag + "_awake", 170, p -> {
            s.boss = p.serverLevel().getEntitiesOfClass(s.kind, s.box(), b -> !(b instanceof LairBoss l) || l.leads()).get(0);
            s.bait = new Dummy(p.level());
            s.bait.setNoAi(true);
            s.bait.setInvulnerable(true);
            s.bait.setInvisible(true);
            Vec3 at = s.d(0, 0, 8);
            s.bait.moveTo(at.x, at.y, at.z);
            p.level().addFreshEntity(s.bait);
            s.boss.setTarget(s.bait);
            if (s.boss instanceof LairBoss b) b.rouse();
        });
        for (String move : moves(boss)) Demo.shot(s.tag + "_" + move, 400, p -> act(s, move, p.serverLevel()));
    }

    private static <T extends PhasedBoss> void act(Stage<T> s, String id, ServerLevel level) {
        T boss = s.boss;
        boss.endMove();
        level.getEntitiesOfClass(Entity.class, s.box(), e -> e != boss && e != s.bait && !(e instanceof Ghost) && !(e instanceof PhasedBoss) && Bosses.MODID.equals(ForgeRegistries.ENTITY_TYPES.getKey(e.getType()).getNamespace())).forEach(Entity::discard);
        List<?> phases = (List<?>) Fight.get(PhasedBoss.class, boss, "phases");
        int phase = boss.phaseIndex(), first = -1;
        BossMove<?> move = null;
        for (BossMove<?> m : Fight.all(boss)) if (m.id.equals(id)) move = m;
        if (move == null) {
            Demo.note("NO MOVE " + s.tag + " " + id);
            return;
        }
        for (int i = 0; i < phases.size() && first < 0; i++) for (Object m : ((BossPhase<?>) phases.get(i)).moves()) if (((BossMove<?>) m).id.equals(id)) first = i;
        if (first >= 0) phase = first;
        if (boss.phaseIndex() != phase) boss.setPhase(phase);
        boss.endMove();
        double near = 5, round = 0;
        if (move instanceof LairMove<?> l) {                                   // where somebody has to be for it to make sense
            double least = (double) Fight.get(LairMove.class, l, "least"), most = (double) Fight.get(LairMove.class, l, "most"), from = (double) Fight.get(LairMove.class, l, "from"), to = (double) Fight.get(LairMove.class, l, "to");
            near = most >= 99 ? Math.max(least + 3, 7) : least + (Math.min(most, 14) - least) * 0.6;
            round = to >= 180 && from <= 0 ? 0 : from <= 0 ? 0 : Math.min(180, (from + to) / 2);
        }
        Vec3 at = boss instanceof Ram ? s.d(0, 0, 8) : s.d(0, 0, 0);
        if (boss instanceof LairBoss) {
            boss.moveTo(at.x, at.y, at.z);
            boss.setDeltaMovement(Vec3.ZERO);
            boss.face(0);
        }
        boss.setHealth(boss.getMaxHealth() * (id.equals("death") ? 0.01F : 0.9F));
        double a = Math.toRadians(round);
        Vec3 prey = (boss instanceof LairBoss ? at : s.d(0, 0, 0)).add(Math.sin(a) * near, 0, Math.cos(a) * near);
        double y = LairBoss.ground(level, prey.x, prey.z, prey.y);
        s.bait.moveTo(prey.x, y, prey.z);
        s.bait.setDeltaMovement(Vec3.ZERO);
        s.bait.setHealth(s.bait.getMaxHealth());
        boss.setTarget(s.bait);
        if (boss instanceof DireMole m) m.feels(s.bait.position(), null);
        if (boss instanceof Ram r && r.other() != null) {
            r.other().endMove();
            Vec3 there = s.d(8, 0, 1);
            r.other().moveTo(there.x, there.y, there.z);
        }
        Fight.start(boss, id);
        Recorder.begin(s, id, id, phase, level);
    }
}
