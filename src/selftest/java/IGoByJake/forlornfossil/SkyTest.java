package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.block.MothLampBlock;
import IGoByJake.forlornfossil.entity.Critter;
import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.entity.Ray;
import IGoByJake.forlornfossil.entity.Shot;
import IGoByJake.forlornfossil.moon.Selenmoth;
import IGoByJake.forlornfossil.orbit.Perigee;
import IGoByJake.forlornfossil.world.Arenas;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Build-only: the bosses of the Moon and of the empty space round the Earth. */
public final class SkyTest {
    public static final Fight<Selenmoth> M = new Fight<>("selenmoth", Selenmoth.class, Arenas.GARDEN, 3208);
    public static final Fight<Perigee> P = new Fight<>("perigee", Perigee.class, Arenas.WRECKFIELD, 3608);

    private SkyTest() {
    }

    private static List<BlockPos> lamps() {
        List<BlockPos> all = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(M.centre.offset(-18, 0, -18), M.centre.offset(18, 3, 18))) if (SelfTest.level.getBlockState(p).is(ForlornFossil.MOTH_LAMP.get())) all.add(p.immutable());
        return all;
    }

    static void selenmoth() {
        M.builds("lamp_garden");
        M.generates("lamp_garden");
        M.step("wakes and takes off", 140, () -> M.bait(M.d(2, 6)), () -> !M.boss.asleep() && M.boss.move() == null && M.boss.aloft());
        M.step("with no light anywhere she is hardly there", 30, () -> { }, () -> M.boss.veiled());
        M.step("a lamp brings her to it, down where you can reach", 260, () -> {
            SelfTest.check("selenmoth: eight lamps", lamps().size() == 8, "" + lamps().size());
            MothLampBlock.light(SelfTest.level, lamps().get(0), true);
        }, () -> {
            M.bait(M.d(0, 0));
            if (M.boss.move() != null && !M.boss.doing("ambush")) M.boss.endMove();
            return M.boss.drinks() && !M.boss.veiled() && M.boss.position().distanceTo(Vec3.atBottomCenterOf(lamps().get(0))) < 3.5;
        });
        M.step("put it out under her and she drops", 160, () -> M.count = 0, () -> {
            M.bait(M.d(0, 0));
            if (M.boss.drinks() && ++M.count == 40) MothLampBlock.light(SelfTest.level, lamps().get(0), false);
            return M.during("daze", 1) && M.boss.open() && M.boss.getY() < M.centre.getY() + 1.5;
        });
        M.step("on the ground she takes half as much again", 0, () -> M.bait(M.round(90, 3)), () -> {
            M.was = M.boss.getHealth();
            M.blow(10);
            return M.was - M.boss.getHealth() > 12;
        });
        M.step("let her drink one dry and you will know it", 420, () -> {
            M.boss.endMove();
            MothLampBlock.light(SelfTest.level, lamps().get(3), true);
        }, () -> {
            M.bait(M.d(0, 0));
            if (M.boss.move() != null && !M.boss.doing("motes") && !M.boss.doing("burst")) M.boss.endMove();
            return M.boss.lights() == 0 && (M.boss.doing("motes") || M.boss.doing("burst"));
        });
        M.step("motes hang in the air and then come", 80, () -> M.make("motes"), () -> M.around(Shot.class).stream().filter(s -> s.kind() == Shot.Kind.MOTE).count() >= 4);
        M.step("one beat of her wings puts out every light", 60, () -> {
            lamps().forEach(p -> MothLampBlock.light(SelfTest.level, p, true));
            M.make("eclipse");
        }, () -> M.boss.lights() == 0);
        M.step("light breaks off an ambush", 60, () -> {
            M.boss.endMove();
            M.make("ambush");
        }, () -> {
            if (SelfTest.waited == 12) MothLampBlock.light(SelfTest.level, lamps().get(5), true);
            return SelfTest.waited > 12 && !M.boss.doing("ambush");
        });
        M.step("a cocoon left alone opens", 420, () -> {
            lamps().forEach(p -> MothLampBlock.light(SelfTest.level, p, false));
            M.boss.endMove();
            M.make("cocoon");
        }, () -> M.around(Critter.class).size() >= 3);
        M.everyMove(Set.of("wake", "death", "ambush"), M.d(3, 7), 4600);
        M.dies(60, 3, 30, 1200, Fight.trophy("moonlit_antenna"), () -> M.around(Prop.class).isEmpty() && M.around(Critter.class).isEmpty());
        M.chooses(2000, 6, 8, 80);
        M.settles(() -> lamps().stream().noneMatch(p -> SelfTest.level.getBlockState(p).getValue(MothLampBlock.LIT)) && !M.boss.veiled());
    }

    static void perigee() {
        P.builds("low_orbit");
        P.generates("low_orbit");
        P.step("wakes and takes off", 160, () -> P.bait(P.d(2, 4)), () -> !P.boss.asleep() && P.boss.move() == null && P.boss.aloft());
        P.step("puts up three satellites", 90, () -> P.make("launch"), () -> P.around(Prop.class).size() == 3);
        P.step("they burn what they see", 120, () -> P.make("downlink"), () -> P.around(Ray.class).size() >= 3 && Fight.hurt(P.prey));
        P.step("without them it blacks out", 60, () -> P.around(Prop.class).forEach(p -> p.crumble(P.prey)), () -> P.during("blackout", 1) && P.boss.open() && P.boss.getY() < P.centre.getY() + 1.5);
        P.step("tears out the raft you stand on", 100, () -> {
            P.boss.endMove();
            P.bait(P.d(13, 1, 3));
            P.make("grab");
        }, () -> P.boss.rafts() == 10 && SelfTest.level.getBlockState(P.centre.offset(13, 0, 3)).isAir());
        P.step("and throws it back", 60, () -> P.bait(P.d(0, 0)), () -> P.boss.doing("hurl") && P.around(Shot.class).stream().anyMatch(s -> s.kind() == Shot.Kind.SCRAP));
        P.step("whoever falls is caught", 5, () -> P.bait(P.d(18, -16, 18)), () -> P.prey.getY() > P.centre.getY() - 3);
        P.step("comes down burning, and is stuck there", 160, () -> {
            P.boss.endMove();
            P.bait(P.d(-12, 0, 8));
            P.make("reentry");
        }, () -> P.boss.doing("blackout") && P.boss.rafts() == 9);
        P.everyMove(Set.of("wake", "death", "grab", "reentry"), P.d(3, 4), 4200);
        P.dies(60, 3, 30, 1200, Fight.trophy("downlink"), () -> P.around(Prop.class).isEmpty() && !SelfTest.level.getBlockState(P.centre.offset(13, 0, 3)).isAir());
        P.chooses(2000, 5, 8, 80);
        P.settles(() -> P.boss.rafts() == 11 && P.around(Prop.class).isEmpty());
    }
}
