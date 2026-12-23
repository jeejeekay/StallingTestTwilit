package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.entity.Critter;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.entity.Shot;
import IGoByJake.forlornfossil.entity.Ray;
import IGoByJake.forlornfossil.venus.Halflife;
import IGoByJake.forlornfossil.venus.Sporestag;
import IGoByJake.forlornfossil.venus.StagBody;
import IGoByJake.forlornfossil.world.Arenas;

import java.util.Set;

/** Build-only: the bosses of Venus. */
public final class VenusTest {
    public static final Fight<Sporestag> S = new Fight<>("sporestag", Sporestag.class, Arenas.GLADE, 4008);

    public static final Fight<Halflife> H = new Fight<>("halflife", Halflife.class, Arenas.PIT, 4408);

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
            S.bait(p.position().add(0, p.getBbHeight(), 0));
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
            if (SelfTest.waited == 320) SelfTest.check("sporestag: young", true, S.around(Critter.class).stream().map(c -> c.kind() + " " + c.tickCount).toList() + " " + S.around(Prop.class).stream().map(p -> p.kind() + " " + p.position()).toList());
            return SelfTest.waited > 60 && S.around(Critter.class).isEmpty() && S.around(Prop.class).stream().anyMatch(p -> p.kind() == Prop.Kind.BIG_TOADSTOOL);
        });
        S.everyMove(Set.of("wake", "death"), S.d(3, 7), 5200);
        S.dies(60, 3, 26, 900, Fight.trophy("crown_cap"), () -> S.boss == null || S.boss.isRemoved() || S.around(Prop.class).isEmpty());
        S.chooses(2000, 6, 8, 80);
        S.settles(() -> S.boss.caps() == 3 && S.around(Prop.class).isEmpty());
        S.footing(14, 20);
    }

    private static Halflife mate() {
        return (Halflife) H.boss.other();
    }

    /** Beats on this one half until it runs out. */
    private static void fell(Halflife h) {
        for (int i = 0; i < 12 && !h.doing("puddle"); i++) {
            h.invulnerableTime = 0;
            h.hurt(SelfTest.level.damageSources().mobAttack(H.prey), 8);
        }
    }

    static void halflife() {
        H.gait = () -> H.boss.body;
        H.builds("glow_pit");
        H.generates("glow_pit");
        H.step("wakes, in one piece", 140, () -> H.bait(H.d(2, 6)), () -> !H.boss.asleep() && H.boss.move() == null && H.boss.other() == null);
        H.step("its rush ends in the wall, on its back", 200, () -> {
            H.bait(H.d(0, 17));
            H.make("skitter");
        }, () -> {
            if (SelfTest.waited > 40) H.bait(H.d(0, 19.8));
            return H.during("belly", 1) && H.boss.open();
        });
        H.step("the tongue brings you in", 60, () -> {
            H.place(0, 0, 0);
            H.bait(H.d(0, 7));
            H.make("tongue");
        }, () -> H.prey.getDeltaMovement().z < -0.2);
        H.step("acid stays where it lands", 100, () -> {
            H.place(0, 0, 0);
            H.bait(H.d(0, 9));
            H.make("spit");
        }, () -> H.around(Field.class).stream().anyMatch(f -> f.kind() == Field.POOL) && Fight.hurt(H.prey));
        H.step("hurt enough it splits", 120, () -> H.boss.setPhase(1), () -> H.boss.half() && mate() != null && mate().half() && !mate().leads() && H.boss.move() == null && H.bodies().size() == 1);
        H.step("one half down is not enough", 0, () -> { }, () -> {
            H.was = H.boss.getHealth();
            fell(mate());
            return mate().down() && !H.boss.down() && H.was - H.boss.getHealth() < 14;
        });
        H.step("the other comes and puts it back together", 420, () -> H.bait(H.d(0, 15)), () -> {
            H.prey.setPos(H.d(0, 15));
            return !mate().doing("puddle") || mate().doing("puddle") && mate().stage().ordinal() == 2;
        });
        H.step("unless it is hurt at it", 200, () -> {
            H.boss.endMove();
            mate().endMove();
            H.count = 0;
            fell(mate());
        }, () -> {
            if (H.count > 0) return !H.boss.doing("tend") && mate().down();
            if (H.during("tend", 1)) {
                H.blow(12);
                H.blow(12);
                H.count = 1;
            }
            return false;
        });
        H.step("both at once counts", 0, () -> { }, () -> {
            H.was = H.boss.getHealth();
            fell(H.boss);
            return H.boss.down() && H.was - H.boss.getHealth() > 30 && H.boss.phaseIndex() == 1;
        });
        H.step("they come back up", 160, () -> { }, () -> !H.boss.doing("puddle") && !mate().doing("puddle"));
        H.step("tied together they go round the room", 120, () -> {
            H.boss.endMove();
            mate().endMove();
            H.bait(H.d(0, 2));
            H.make("bond");
        }, () -> mate().doing("bond") && H.around(Ray.class).size() == 1 && Fight.hurt(H.prey) && H.boss.distanceTo(mate()) > 18);
        H.step("twice, and it is one again", 60, () -> {
            H.boss.endMove();
            mate().endMove();
            fell(mate());
            fell(H.boss);
        }, () -> H.boss.phaseIndex() == 2 && !H.boss.half() && mate() == null && H.around(Halflife.class).size() == 1);
        H.step("cut now, it sheds small ones", 40, () -> {
            H.boss.endMove();
            for (int i = 0; i < 3; i++) H.blow(14);
        }, () -> !H.around(Critter.class).isEmpty());
        H.step("lets go of everything, but for one place", 260, () -> {
            H.around(Critter.class).forEach(net.minecraft.world.entity.Entity::discard);
            H.boss.endMove();
            H.bait(H.d(0, 9));
            H.make("meltdown");
        }, () -> Fight.hurt(H.prey) && H.prey.getHealth() < H.prey.getMaxHealth() - 12);
        H.everyMove(Set.of("wake", "death", "parts", "bond", "tend", "puddle"), H.d(3, 7), 4200);
        H.dies(60, 3, 26, 900, Fight.trophy("half_life"), () -> H.around(Halflife.class).isEmpty());
        H.chooses(2400, 7, 8, 80);
        H.settles(() -> !H.boss.half() && H.around(Halflife.class).size() == 1);
        H.footing(12, 24);
    }
}
