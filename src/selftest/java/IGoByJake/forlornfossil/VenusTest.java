package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.entity.Critter;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.entity.Shot;
import IGoByJake.forlornfossil.venus.Sporestag;
import IGoByJake.forlornfossil.venus.StagBody;
import IGoByJake.forlornfossil.world.Arenas;

import java.util.Set;

/** Build-only: the bosses of Venus. */
public final class VenusTest {
    public static final Fight<Sporestag> S = new Fight<>("sporestag", Sporestag.class, Arenas.GLADE, 4008);

    private VenusTest() {
    }

    static void sporestag() {
        S.gait = () -> S.boss.body;
        S.builds("crown_glade");
        S.generates("crown_glade");
        S.step("wakes and sows the first five", 140, () -> S.bait(S.d(2, 6)), () -> !S.boss.asleep() && S.boss.move() == null && S.boss.toadstools().size() >= 5);
        S.step("a toadstool throws whoever comes down on it", 60, () -> {
            Prop p = S.boss.toadstools().get(0);
            S.was = (float) p.getY();
            S.bait(p.position().add(0, 3.4, 0));
        }, () -> {
            S.boss.endMove();
            return S.prey.getDeltaMovement().y > 0.7;
        });
        S.step("hide is hard, the crown is not", 0, () -> S.bait(S.round(90, 3)), () -> {
            S.was = S.boss.getHealth();
            S.blow(10);
            float hide = S.was - S.boss.getHealth();
            S.boss.invulnerableTime = 0;
            S.boss.setHealth(S.was);
            S.prey.setPos(StagBody.crown(S.boss.body.now).add(1, 0.6, 0));
            S.prey.setOnGround(false);
            S.blow(10);
            return hide < 6 && S.was - S.boss.getHealth() > 15;
        });
        S.step("three of those from the air and it goes down", 60, () -> S.count = 0, () -> {
            if (S.count++ % 12 == 0 && !S.boss.doing("daze")) {
                S.boss.endMove();
                S.prey.setPos(StagBody.crown(S.boss.body.now).add(1, 0.6, 0));
                S.prey.setOnGround(false);
                    S.blow(4);
            }
            return S.during("daze", 1) && S.boss.open();
        });
        S.step("a charge ends in the trees", 260, () -> {
            S.boss.endMove();
            S.bait(S.d(0, 9));
            S.make("charge");
        }, () -> S.boss.doing("snagged") && S.boss.open());
        S.step("and leaves toadstools behind it", 0, () -> { }, () -> S.boss.toadstools().size() >= 3);
        S.step("throws you over its shoulder", 80, () -> {
            S.boss.endMove();
            S.bait(S.boss.position().add(S.boss.forward().scale(2.6)));
            S.make("toss");
        }, () -> S.prey.getDeltaMovement().y > 0.8);
        S.step("spores come down slowly and lie about", 160, () -> {
            S.boss.endMove();
            S.bait(S.d(0, 9));
            S.make("spores");
        }, () -> S.around(Shot.class).size() + S.around(Field.class).size() > 4 && S.around(Field.class).stream().anyMatch(f -> f.kind() == Field.POOL));
        S.step("calls, and every toadstool goes off", 120, () -> {
            S.boss.endMove();
            for (int i = 0; i < 6; i++) S.boss.plant(S.round(i * 60, 6), i % 2 == 0, 400);
            S.count = S.boss.toadstools().size();
            S.make("ripen");
        }, () -> SelfTest.waited > 70 && S.boss.toadstools().size() < 2);
        S.step("grazing heals it", 90, () -> {
            S.boss.endMove();
            for (int i = 0; i < 6; i++) S.boss.plant(S.round(i * 60, 6), false, 400);
            S.boss.setHealth(250);
            S.make("graze");
        }, () -> S.boss.getHealth() > 254);
        S.step("a good blow stops that", 6, () -> {
            S.bait(S.round(90, 3));
            S.blow(60);
        }, () -> !S.during("graze", 1));
        S.step("its young take root", 330, () -> {
            S.boss.endMove();
            S.boss.toadstools().forEach(net.minecraft.world.entity.Entity::discard);
            S.make("young");
        }, () -> {
            S.bait(S.d(0, 19));
            if (SelfTest.waited > 60 && S.boss.move() != null) S.boss.endMove();
            return S.around(Critter.class).isEmpty() && S.around(Prop.class).stream().anyMatch(p -> p.kind() == Prop.Kind.BIG_TOADSTOOL);
        });
        S.everyMove(Set.of("wake", "death"), S.d(3, 7), 5200);
        S.dies(60, 3, 26, 900, Fight.trophy("crown_cap"), () -> S.boss == null || S.boss.isRemoved() || S.around(Prop.class).isEmpty());
        S.chooses(2000, 6, 8, 80);
        S.settles(() -> S.boss.caps() == 3 && S.around(Prop.class).isEmpty());
        S.footing(14, 20);
    }
}
