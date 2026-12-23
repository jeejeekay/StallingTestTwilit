package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.entity.Critter;
import IGoByJake.forlornfossil.entity.GroundSpike;
import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.entity.Shot;
import IGoByJake.forlornfossil.glacio.Tuskfall;
import IGoByJake.forlornfossil.world.Arenas;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

/** Build-only: the boss of Glacio. */
public final class GlacioTest {
    public static final Fight<Tuskfall> G = new Fight<>("tuskfall", Tuskfall.class, Arenas.PASS, 6008);

    private GlacioTest() {
    }

    private static List<Prop> ice() {
        return G.around(Prop.class).stream().filter(p -> p.kind() == Prop.Kind.ICE).toList();
    }

    private static void clear() {
        G.around(Critter.class).forEach(net.minecraft.world.entity.Entity::discard);
        ice().forEach(net.minecraft.world.entity.Entity::discard);
        G.boss.endMove();
    }

    static void tuskfall() {
        G.gait = () -> G.boss.body;
        G.builds("frozen_pass");
        G.generates("frozen_pass");
        G.step("wakes, and three blocks lie about", 160, () -> G.bait(G.d(2, 8)), () -> !G.boss.asleep() && G.boss.move() == null && ice().size() == 3 && ice().stream().map(Prop::state).distinct().count() == 3);
        G.step("the pale one gets up and comes for you", 60, () -> ice().stream().filter(p -> p.state() == Tuskfall.PALE).forEach(p -> p.crumble(G.prey)), () -> G.around(Critter.class).size() == 1 && !G.around(Critter.class).get(0).friendly());
        G.step("the one in the coat goes for the mammoth", 200, () -> {
            clear();
            G.boss.block(G.boss.position().add(4, 0, 0)).state(Tuskfall.COAT).crumble(G.prey);
            G.was = G.boss.getHealth();
        }, () -> {
            G.boss.endMove();
            return G.around(Critter.class).stream().anyMatch(Critter::friendly) && G.boss.getHealth() < G.was - 3;
        });
        G.step("for the calf it forgets you", 160, () -> {
            clear();
            G.boss.block(G.d(8, 0)).state(Tuskfall.CALF).crumble(G.prey);
        }, () -> G.during("meet", 1) && G.boss.open());
        G.step("and sends it off", 140, () -> { }, () -> !G.boss.doing("meet") && G.around(Critter.class).isEmpty());
        G.step("chip at the glacier and a lump comes down", 90, () -> {
            clear();
            G.count = G.boss.ice();
            for (int i = 0; i < 3; i++) {
                G.boss.boxes()[3].hurt(SelfTest.level.damageSources().mobAttack(G.prey), 9);
                G.boss.invulnerableTime = 0;
            }
        }, () -> {
            G.boss.endMove();
            return G.boss.ice() == G.count - 1 && ice().size() == 1;
        });
        G.step("throws one, and it lands with somebody in it", 120, () -> {
            clear();
            G.boss.endMove();
            G.place(0, 0, 0);
            G.bait(G.d(0, 12));
            G.count = G.boss.ice();
            G.make("heave");
        }, () -> G.boss.ice() < G.count && !ice().isEmpty() && Fight.hurt(G.prey));
        G.step("behind a block the wind does not find you", 100, () -> {
            clear();
            G.place(0, 0, 0);
            G.bait(G.d(0, 11));
            G.boss.block(G.d(0, 9));
            G.make("blizzard");
        }, () -> {
            G.prey.setPos(G.d(0, 11));
            if (G.during("blizzard", 1) && Fight.hurt(G.prey)) SelfTest.check("tuskfall: hurt behind a block", false, "");
            return G.during("blizzard", 1) && G.boss.stageTicks() > 40;
        });
        G.step("in the open it does", 100, () -> {
            clear();
            G.place(0, 0, 0);
            G.bait(G.d(0, 11));
            G.make("blizzard");
        }, () -> G.during("blizzard", 1) && Fight.hurt(G.prey));
        G.step("picks you up", 80, () -> {
            clear();
            G.place(0, 0, 0);
            G.bait(G.d(0, 5.4));
            G.make("grab");
        }, () -> G.boss.doing("hold") && Fight.hurt(G.prey));
        G.step("frost comes up in spokes", 60, () -> {
            clear();
            G.place(0, 0, 0);
            G.bait(G.d(0, 4));
            G.make("stomp");
        }, () -> G.around(GroundSpike.class).size() > 30);
        G.step("runs its tusks into the ice", 240, () -> {
            G.boss.endMove();
            G.place(0, 0, 0);
            G.bait(G.d(0, 21));
            G.make("charge");
        }, () -> G.boss.doing("stuck") && G.boss.open());
        G.step("at the last it sheds the lot, and a tusk", 60, () -> {
            G.boss.endMove();
            G.boss.setPhase(2);
        }, () -> G.boss.ice() == 0 && G.boss.broken() && G.boss.open() && G.around(Shot.class).stream().filter(s -> s.kind() == Shot.Kind.BERG).count() + ice().size() > 1);
        G.everyMove(Set.of("wake", "death", "meet", "hold"), G.d(3, 8), 5600);
        G.dies(60, 4, 34, 1200, Fight.trophy("glacier_tusk"), () -> G.around(Prop.class).isEmpty() && G.around(Critter.class).isEmpty());
        G.chooses(2400, 7, 8, 80);
        G.settles(() -> G.boss.ice() == 6 && !G.boss.broken() && G.around(Prop.class).isEmpty());
        G.footing(6, 9);
    }
}
