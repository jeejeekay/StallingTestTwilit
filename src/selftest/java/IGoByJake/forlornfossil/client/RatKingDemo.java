package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.RatKingTest;
import IGoByJake.forlornfossil.rat.Hide;
import IGoByJake.forlornfossil.rat.RatKing;
import IGoByJake.forlornfossil.rat.SculkRat;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

/** Build-only: the Rat King for the camera. */
final class RatKingDemo {
    private RatKingDemo() {
    }

    private static Consumer<RatKing> wears(int bits) {
        return b -> RatKingTest.dress(b, bits);
    }

    static void script() {
        Stage<RatKing> s = new Stage<>("rat", RatKingTest.F);
        s.open(s.d(0, 7, 19), s.d(10, 9, 13), s.d(-4.5, 2.6, 6.5), 4);
        Vec3 side = s.d(-9, 2.6, 2), quarter = s.d(-6, 3.2, 8.5), mid = s.d(0, 1.3, 0.8), high = s.d(-7, 9, 9);
        Consumer<RatKing> all = wears(Hide.ALL), none = wears(0);
        s.act("10_prowl", 0, "", all, s.d(0, 0, 7), s.d(0, 10, -9), s.d(0, 0.5, 4), 20, 7, 6);
        s.act("11_bare", 0, "", none, s.d(0, 0, 9), quarter, mid, 8, 6, 2);
        s.act("12_snare", 0, "snare", all, s.d(0, 0, 9), side, mid, 14, 4, 7);
        s.act("12_side", 0, "furrow", all, s.d(0, 0, 9), side, mid, 8, 14, 3);
        s.act("13_leap", 0, "leap", all, s.d(0, 0, 10), s.d(-12, 4, 5), s.d(0, 2, 5), 18, 6, 5);
        s.act("14_rake", 0, "rake", all, s.d(0, 0, 5), s.d(-5, 4, 10), s.d(0, 1.5, 2.5), 14, 5, 4);
        s.act("18_scream", 1, "scream", wears(0b000110010010), s.d(0, 0, 12), s.d(-9, 4, 9), s.d(0, 1.5, 5), 26, 10, 3);
        s.act("22_dazed", 0, "dazed", all, s.d(0, 0, 12), s.d(-8, 6, 9), s.d(0, 1, 0), 24, 14, 5);
        s.act("23_shed", 2, "shed", all, s.d(0, 0, 12), s.d(-8, 5, 8), s.d(0, 1.4, 0), 14, 7, 7);
        s.act("24_quills", 2, "", none, s.d(0, 0, 7), s.d(-6, 4, 5), s.d(0, 1.4, 0), 24, 8, 3);
        s.act("24_volley", 2, "volley", none, s.d(0, 0, 10), s.d(-11, 9, 11), s.d(0, 0.8, 0), 20, 9, 11);
        s.act("24_rain", 2, "rain", none, s.d(0, 0, 9), s.d(-11, 7, 13), s.d(0, 2, 5), 18, 9, 10);
        s.act("24_backs", 2, "backs", none, s.d(0, 0, 9), s.d(-11, 5, 7), s.d(0, 1, 7), 14, 7, 8);
        s.act("19_lash", 0, "lash", none, s.d(2, 0, -4), s.d(-5, 6, -8), s.d(0, 1, -1), 8, 5, 4);
        s.act("20_crosscut", 1, "crosscut", wears(0b100001000001), s.d(0, 0, 7), high, s.d(0, 0.5, 3), 14, 7, 5);
        s.act("21_cuff", 1, "cuff", wears(0b001010110110), s.d(0, 0, 3), quarter, mid, 4, 3, 3);
        s.act("21_cuff", 1, "cuff", all, s.d(0, 0, -4), s.d(-7, 4, -7), s.d(0, 1, 0), 2, 3, 6);
        s.then("22_cheese_0", 30, p -> {
            BlockPos at = s.centre.offset(3, 0, 5);
            p.level().setBlockAndUpdate(at, net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation("ad_astra", "cheese_block")).defaultBlockState());
            s.boss.endMove();
            s.boss.offer(at);
            Demo.look(p, s.d(-3, 3, 11), s.d(1, 1.2, 2));
        });
        for (int i = 1; i < 7; i++) s.then("22_cheese_" + i, 24, p -> { });
        s.then("23_friend_0", 100, p -> Demo.look(p, s.boss.position().add(s.boss.forward().scale(6)).add(2.5, 2.4, 0), s.boss.position().add(0, 1.3, 0)));
        s.then("23_friend_1", 60, p -> Demo.look(p, s.boss.position().add(s.boss.forward().scale(5)).add(-3, 2.2, 0), s.boss.position().add(0, 1.3, 0)));
        s.then("24_rats", 26, p -> {
            for (int i = 0; i < 4; i++) {
                SculkRat k = ForlornFossil.SCULK_RAT.get().create(p.serverLevel());
                k.setNoAi(true);
                Vec3 at = s.d(-14 + i * 1.5, 0, 6 + i % 2);
                k.moveTo(at.x, at.y, at.z, i * 50 - 60, 0);
                k.yBodyRot = k.yHeadRot = i * 50 - 60;
                p.serverLevel().addFreshEntity(k);
            }
            Demo.look(p, s.d(-12, 1.7, 9.4), s.d(-12, 0.4, 6));
        });
    }
}
