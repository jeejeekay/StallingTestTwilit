package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.block.HoardBlock;
import IGoByJake.forlornfossil.entity.GroundSpike;
import IGoByJake.forlornfossil.rat.Hide;
import IGoByJake.forlornfossil.rat.RatKing;
import IGoByJake.forlornfossil.rat.SculkRat;
import IGoByJake.forlornfossil.world.Arenas;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;

import java.util.List;
import java.util.Set;

import static IGoByJake.forlornfossil.SelfTest.check;

/** Build-only: the Sculk Rat King, in war and in peace. */
public final class RatKingTest {
    public static final Fight<RatKing> F = new Fight<>("rat king", RatKing.class, Arenas.WARREN, 1208);
    private static final int[][] HOARDS = {{13, 0}, {6, -11}, {-7, -11}, {-13, 0}, {-7, 11}, {7, 11}};
    private static BlockPos cheese;

    private RatKingTest() {
    }

    private static List<SculkRat> loose() {
        return F.around(SculkRat.class);
    }

    private static BlockPos lit() {
        for (int[] c : HOARDS) {
            BlockPos p = F.centre.offset(c[0], 2, c[1]);
            var s = SelfTest.level.getBlockState(p);
            if (s.is(ForlornFossil.RAT_HOARD.get()) && s.getValue(HoardBlock.ECHO)) return p;
        }
        return null;
    }

    private static int standing() {
        int n = 0;
        for (int[] c : HOARDS) if (SelfTest.level.getBlockState(F.centre.offset(c[0], 2, c[1])).is(ForlornFossil.RAT_HOARD.get())) n++;
        return n;
    }

    private static void slay(SculkRat k) {
        k.invulnerableTime = 0;
        k.hurt(SelfTest.level.damageSources().mobAttack(F.prey), 100);
    }

    static void steps() {
        F.builds("sculk_warren");
        F.generates("sculk_warren");
        F.step("six hoards, and he lies low", 20, () -> { }, () -> standing() == 6 && F.boss.gait.ready() && F.boss.gait.now.chest.y < F.centre.getY() + 1.2);
        F.step("keeps sleeping while you stay back", 30, () -> F.bait(F.d(0, 15)), () -> SelfTest.waited == 29 && F.boss.asleep());
        F.step("wakes when you come close", 5, () -> F.bait(F.d(2, 7)), () -> !F.boss.asleep() && F.boss.doing("wake"));
        F.step("stands up and shrieks", 110, () -> { }, () -> F.during("wake", 2) && F.boss.gait.now.chest.y > F.centre.getY() + 1.4);
        F.step("in front and at his sides his people turn it aside", 0, () -> F.bait(F.round(80, 4)), () -> {
            F.boss.endMove();
            F.was = F.boss.getHealth();
            boolean side = F.blow(20);
            F.bait(F.round(10, 4));
            return !side && !F.blow(20) && F.boss.getHealth() == F.was && F.boss.worn() == 12;
        });
        F.step("behind him it goes in, two of them fly off, and he is round", 30, () -> F.bait(F.round(180, 4)), () -> {
            if (SelfTest.waited == 0) {
                unpry();
                F.was = F.boss.getHealth();
                F.blow(5);
            }
            if (SelfTest.waited == 1) check("rat king: it went in, twice as deep", F.was - F.boss.getHealth() > 6 && F.boss.worn() == 10 && loose().size() == 2, (F.was - F.boss.getHealth()) + " " + F.boss.worn());
            return F.during("cuff", 1) && F.prey.getDeltaMovement().horizontalDistance() > 0.45 && Math.abs(F.boss.gap(F.prey.position())) < 60;
        });
        F.step("when he comes teeth first, they turn blows aside", 60, () -> {
            F.place(0, 0, 0);
            F.count = F.boss.worn();
            F.bait(F.round(0, 5));
            F.make("rake");
        }, () -> F.during("rake", 1) && !F.blow(60) && F.boss.worn() == F.count);
        F.step("where nobody sits, a blow goes in from anywhere", 0, () -> { }, () -> {
            F.boss.endMove();
            loose().forEach(Entity::discard);
            wear(0);
            F.bait(F.round(80, 4));
            F.was = F.boss.getHealth();
            boolean in = F.blow(3) && F.boss.getHealth() < F.was;
            wear(Hide.ALL);
            return in;
        });
        F.step("a killed rat leaves its echo in a hoard", 60, () -> { }, () -> {
            if (F.boss.echoes() > 0) return F.boss.echoes() == 1 && lit() != null;
            F.boss.endMove();
            F.bait(F.round(170, 4));
            if (loose().isEmpty()) {
                unpry();
                F.blow(5);
            } else slay(loose().get(0));
            return false;
        });
        F.step("shrieks it up again", 70, () -> {
            F.bait(F.round(0, 9));
            F.make("shriek");
        }, () -> loose().size() >= 1 && F.boss.echoes() == 0 && lit() == null);
        F.step("a loose rat climbs back on", 700, () -> { }, () -> {
            F.bait(F.d(0, 14));
            if (SelfTest.waited % 200 == 0) F.place(0, 0, 0);
            if (F.boss.doing("scatter")) F.boss.endMove();             // he throws them about
            return F.boss.worn() == 12 && loose().isEmpty();
        });
        F.step("an echo stilled stays still", 30, () -> {
            F.bait(F.round(170, 4));
            for (int i = 0; i < 40 && F.boss.worn() == 12; i++) {
                unpry();
                F.blow(16);
            }
            loose().forEach(RatKingTest::slay);
            for (BlockPos p = lit(); p != null; p = lit()) SelfTest.level.getBlockState(p).attack(SelfTest.level, p, net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(SelfTest.level));
        }, () -> SelfTest.waited > 8 && F.boss.worn() == 10 && F.boss.echoes() == 0 && lit() == null);
        F.step("leaps onto where you stood", 60, () -> {
            F.place(0, -6, 0);
            F.bait(F.d(0, 4));
            F.was = 0;
            F.make("leap");
        }, () -> {
            F.was = Math.max(F.was, (float) (F.boss.getY() - F.centre.getY()));
            return F.during("leap", 2) && F.boss.stageTicks() > 2 && F.was > 1.8 && F.boss.position().distanceTo(F.d(0, 4)) < 3.5 && !F.boss.noPhysics && !F.boss.isNoGravity() && F.prey.getHealth() < F.prey.getMaxHealth();
        });
        F.step("rakes what is in front of it", 45, () -> {
            F.place(0, 0, 0);
            F.bait(F.d(0, 4.4));
            F.make("rake");
        }, () -> F.prey.getHealth() < F.prey.getMaxHealth());
        F.step("the rats on his flank bite", 30, () -> {
            F.place(0, 0, 0);
            F.bait(F.d(2.0, 0.3));
            F.make("snapside");
        }, () -> F.prey.getHealth() < F.prey.getMaxHealth());
        F.step("charges a hoard down and goes straight on", 110, () -> {
            F.place(0, 0, -90);
            F.bait(F.d(17, 0));
            F.count = F.boss.worn();
            F.make("charge");
        }, () -> {
            F.prey.setHealth(F.prey.getMaxHealth());
            return F.boss.doing("charge") && standing() == 5 && F.boss.worn() == F.count && F.boss.pace() > 0.4;
        });
        F.step("a sword held up like Quicreate's gilded one stops his teeth, and he is not stunned", 60, () -> {
            F.place(0, 0, 0);
            F.bait(F.d(0, 4.4));
            F.make("rake");
        }, () -> {
            SelfTest.shield(F.prey, F.boss.position());
            return F.boss.move() == null && !Fight.hurt(F.prey);
        });
        F.step("cuffs away whoever crowds him, and it does not hurt", 40, () -> {
            F.prey.stopUsingItem();
            F.place(0, 0, 0);
            F.bait(F.d(0, 3));
            F.make("cuff");
        }, () -> F.during("cuff", 1) && F.prey.getDeltaMovement().horizontalDistance() > 0.45 && !Fight.hurt(F.prey));
        F.step("three quick blows are enough for that", 60, () -> {
            F.boss.endMove();
            F.bait(F.round(170, 4));
            for (int i = 0; i < 4; i++) {
                unpry();
                F.blow(1);
            }
        }, () -> F.boss.doing("cuff"));
        F.step("sculk in rings, each with a gap", 80, () -> {
            F.place(0, 0, 0);
            F.bait(F.d(0, 8));
            F.make("bloom");
        }, () -> SelfTest.level.getEntitiesOfClass(GroundSpike.class, F.room()).size() >= 60);
        F.step("tears a row of sculk out of the ground", 60, () -> {
            loose().forEach(Entity::discard);
            F.place(0, 0, 0);
            F.bait(F.d(0, 8));
            F.make("furrow");
        }, () -> SelfTest.level.getEntitiesOfClass(GroundSpike.class, F.room()).size() >= 9);
        F.step("the row hurts", 40, () -> { }, () -> F.prey.getHealth() < F.prey.getMaxHealth());
        F.step("at four fifths he screams", 400, () -> { }, () -> {
            F.bait(F.round(180, 4));
            unpry();
            F.blow(18);
            return F.boss.phaseIndex() == 1 && F.during("shed", 1);
        });
        F.step("two of them come off his back, and die", 90, () -> {
            check("rat king: hoards still standing", true, "" + standing());
            for (int[] c : HOARDS) SelfTest.level.setBlockAndUpdate(F.centre.offset(c[0], 2, c[1]), ForlornFossil.RAT_HOARD.get().defaultBlockState());
            loose().forEach(Entity::discard);
            wear(Hide.ALL);
        }, () -> {
            if (SelfTest.waited % 12 == 8) check("rat king: so far", true, F.boss.worn() + " on him, " + loose().size() + " off, " + F.boss.echoes() + " echoes, " + F.boss.getHealth());
            if (F.boss.doing("shed")) return false;
            loose().forEach(RatKingTest::slay);
            if (F.boss.echoes() >= 2) return true;
            if (SelfTest.waited % 12 != 6) return false;
            F.boss.endMove();
            F.bait(F.round(180, 4));
            unpry();
            F.blow(1);
            return false;
        });
        F.step("eats an echo and grows his hide again", 260, () -> {
            F.bait(F.d(0, 0));
            F.place(0, -3, 0);
            F.count = F.boss.worn();
            F.was = F.boss.getHealth();
            check("rat king: echoes for him", F.boss.echoes() > 0, "" + F.boss.echoes());
            F.make("gnaw");
        }, () -> {
            F.bait(F.d(0, 0));
            return F.boss.getHealth() <= F.was && F.boss.worn() > F.count;
        });
        F.step("hurt while it eats, it loses its meal", 260, () -> {
            check("rat king: another echo", F.boss.echoes() > 0, "" + F.boss.echoes());
            F.make("gnaw");
        }, () -> {
            F.bait(F.round(180, 4));
            if (F.during("gnaw", 1)) {
                unpry();
                F.blow(14);
            }
            return F.boss.move() == null || !F.boss.doing("gnaw");
        });
        F.step("scatters its whole hide as a pack", 60, () -> {
            for (int[] c : HOARDS) {
                BlockPos p = F.centre.offset(c[0], 2, c[1]);
                if (SelfTest.level.getBlockState(p).is(ForlornFossil.RAT_HOARD.get())) SelfTest.level.setBlockAndUpdate(p, ForlornFossil.RAT_HOARD.get().defaultBlockState());
            }
            loose().forEach(Entity::discard);
            wear(Hide.ALL);
            F.bait(F.d(0, 0));
            F.make("scatter");
        }, () -> F.boss.worn() == 0 && loose().size() == 12);
        F.step("and gathers it again", 520, () -> { }, () -> {
            F.bait(F.d(0, 0));
            return F.boss.worn() >= 9;
        });
        F.step("ran as a bare rat the while", 0, () -> { }, () -> {
            check("rat king: turning so far", true, String.format("%.0f degrees over %.0f blocks, %d F.steps, back F.bent up to %.0f, most in one tick %.1f", F.turned, F.travelled, F.steps, F.bent, F.twirl));
            return F.bent > 18 && F.twirl < 30 && F.steps > 100;
        });
        F.step("last third", 400, () -> { }, () -> {
            F.bait(F.round(180, 4));
            unpry();
            F.blow(30);
            return F.boss.phaseIndex() == 2 && F.during("shed", 2);
        });
        F.step("screams in one line, through anyone in it", 80, () -> {
            loose().forEach(Entity::discard);
            F.place(0, -8, 0);
            F.bait(F.d(0, 3));
            F.make("scream");
        }, () -> F.during("scream", 1) && Fight.hurt(F.prey));
        F.step("but not through a hoard", 80, () -> {
            F.place(0, 0, -90);
            F.bait(F.d(17, 0));
            SelfTest.level.setBlockAndUpdate(F.centre.offset(13, 1, 0), net.minecraft.world.level.block.Blocks.SCULK.defaultBlockState());
            F.make("scream");
        }, () -> F.during("scream", 2) && !Fight.hurt(F.prey) && standing() < 6);
        F.step("lashes its tail at whoever is behind", 40, () -> {
            F.place(0, 0, 0);
            F.bait(F.d(1, -4.2));
            F.make("lash");
        }, () -> Fight.hurt(F.prey));
        F.step("a knot of tails along the ground, and whoever it winds in is under his teeth", 90, () -> {
            F.place(0, 0, 0);
            F.bait(F.d(0, 9));
            F.make("snare");
            F.count = 0;
        }, () -> {
            if (F.during("snare", 1) && F.prey.getDeltaMovement().horizontalDistance() > 0.2) F.count = 1;
            return F.count == 1 && F.boss.doing("rake");
        });
        F.step("sinks into the sculk, and comes up out of it under you", 110, () -> {
            F.place(0, -8, 0);
            F.bait(F.d(0, 5));
            F.make("ambush");
        }, () -> F.during("ambush", 1) && F.boss.stageTicks() > 45 && Fight.hurt(F.prey) && F.boss.position().distanceTo(F.d(0, 5)) < 4);
        F.step("and stands on the floor again", 40, () -> { }, () -> {
            if (F.boss.doing("ambush")) return false;
            F.boss.endMove();
            return Math.abs(F.boss.getY() - F.centre.getY()) < 1.2 && !F.boss.noPhysics;
        });
        F.step("he goes for the last place he heard you", 60, () -> {
            F.place(0, 0, 0);
            F.bait(F.d(0, 9));
            Fight.set(RatKing.class, F.boss, "heard", F.d(9, 0));
            F.prey.setShiftKeyDown(true);
            F.make("leap");
        }, () -> F.during("leap", 2) && F.boss.position().distanceTo(F.d(9, 0)) < 4);
        F.step("(on your feet again)", 0, () -> F.prey.setShiftKeyDown(false), () -> true);
        F.step("crosses three times, and every line sounds again", 160, () -> {
            F.place(0, -8, 0);
            F.travelled = 0;
            F.make("crosscut");
        }, () -> {
            F.bait(F.d(0, 0));
            return F.during("crosscut", 2) && F.travelled > 12;
        });
        F.everyMove(Set.of("wake", "death", "shed", "sniff", "eat"), F.d(3, 7), 4200);
        F.dies(180, 4, 40, 900, ForlornFossil.ECHO_TOOTH.get(), () -> loose().isEmpty() && standing() == 6);
        F.footing(18, 30);
        F.chooses(2300, 9, 9, 80);
        F.settles(() -> F.boss.worn() == 12 && standing() == 6 && loose().isEmpty());
        F.step("cheese: with a fight on, he stops at once and strolls over", 420, () -> {
            F.bait(F.d(0, 6));
            F.boss.rouse();
        }, () -> {
            if (F.boss.doing("wake") || cheese == null && F.boss.move() == null) return false;
            if (cheese == null) {
                F.blow(30);
                cheese = F.centre.offset(8, 0, -7);
                SelfTest.level.setBlockAndUpdate(cheese, net.minecraft.world.level.block.Blocks.HONEYCOMB_BLOCK.defaultBlockState());
                SelfTest.level.setBlockAndUpdate(cheese, cheeseBlock());
                net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.level.BlockEvent.EntityPlaceEvent(net.minecraftforge.common.util.BlockSnapshot.create(SelfTest.level.dimension(), SelfTest.level, cheese), SelfTest.level.getBlockState(cheese.below()), F.prey));
                check("rat king: the fight is over that very moment", F.boss.friend() && F.boss.doing("sniff"), "" + F.boss.friend());
            }
            return F.boss.doing("eat");
        });
        F.step("eats it, and is your friend", 200, () -> { }, () -> F.boss.friend() && F.boss.move() == null && SelfTest.level.getBlockState(cheese).isAir());
        F.step("nothing you do hurts him now, and he does not hurt you", 300, () -> F.prey.setHealth(F.prey.getMaxHealth()), () -> {
            if (SelfTest.waited % 40 == 0) F.blow(30);
            return SelfTest.waited > 280 && F.boss.getHealth() == F.boss.getMaxHealth() && !Fight.hurt(F.prey) && F.boss.move() == null;
        });
        F.step("he keeps shop, and wants cheese for it", 0, () -> { }, () -> {
            var all = F.boss.getOffers();
            check("rat king: trades", true, all.stream().map(o -> o.getBaseCostA() + " -> " + o.getResult()).toList().toString());
            return all.size() >= 10 && all.stream().allMatch(o -> net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(o.getBaseCostA().getItem()).toString().equals("ad_astra:cheese")) && all.stream().anyMatch(o -> o.getResult().is(net.minecraft.world.item.Items.ECHO_SHARD))
                    && all.stream().anyMatch(o -> net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(o.getResult().getItem()).getNamespace().equals("ad_astra"));
        });
        F.step("saved and loaded, he is still a friend", 0, () -> { }, () -> {
            var tag = new net.minecraft.nbt.CompoundTag();
            F.boss.addAdditionalSaveData(tag);
            RatKing again = ForlornFossil.RAT_KING.get().create(SelfTest.level);
            again.readAdditionalSaveData(tag);
            return again.friend() && !again.asleep();
        });
    }

    private static net.minecraft.world.level.block.state.BlockState cheeseBlock() {
        var id = new net.minecraft.resources.ResourceLocation("ad_astra", "cheese_block");
        var b = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(id);
        check("rat king: Ad Astra's cheese is cheese to him", b != null && b.defaultBlockState().is(ForlornFossil.RAT_KING_CHEESE), "" + b);
        return b.defaultBlockState();
    }

    /** The next blow counts at once. */
    private static void unpry() {
        Fight.set(RatKing.class, F.boss, "pryWait", 0);
    }

    @SuppressWarnings("unchecked")
    public static void dress(RatKing b, int bits) {
        b.getEntityData().set((net.minecraft.network.syncher.EntityDataAccessor<Integer>) Fight.get(RatKing.class, null, "BOUND"), bits);
    }

    private static void wear(int bits) {
        dress(F.boss, bits);
    }
}
