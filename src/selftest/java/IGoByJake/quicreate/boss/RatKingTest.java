package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.boss.entity.GroundSpike;
import IGoByJake.quicreate.boss.rat.Hide;
import IGoByJake.quicreate.boss.rat.RatKing;
import IGoByJake.quicreate.boss.rat.SculkRat;
import IGoByJake.quicreate.boss.world.Arenas;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

import static IGoByJake.quicreate.boss.SelfTest.check;

/** Build-only: the Sculk Rat King, in war and in peace. */
public final class RatKingTest {
    /** Up hill and down: whoever is put somewhere stands on the ground there. */
    public static final Fight<RatKing> F = new Fight<>("rat king", RatKing.class, Arenas.WARREN, 1208) {
        @Override
        public Vec3 d(double x, double z) {
            return on(d(x, 0, z));
        }

        @Override
        public void bait(Vec3 at) {
            super.bait(high ? at : on(at));
        }

        private Vec3 on(Vec3 p) {
            return SelfTest.level == null || !SelfTest.level.hasChunk((int) Math.floor(p.x) >> 4, (int) Math.floor(p.z) >> 4) ? p : new Vec3(p.x, IGoByJake.quicreate.boss.core.LairBoss.ground(SelfTest.level, p.x, p.z, centre.getY() + 2.4), p.z);
        }
    };
    private static BlockPos cheese;

    private RatKingTest() {
    }

    private static List<SculkRat> loose() {
        return F.around(SculkRat.class);
    }

    private static boolean lies() {
        int hills = 0, high = 0, spires = 0, roof = 0, steep = 0, junk = 0;
        for (int x = -21; x <= 21; x++) for (int z = -21; z <= 21; z++) {
            if (Math.hypot(x, z) > 21) continue;
            double y = F.d(x, z).y - F.centre.getY(), e = F.d(x + 1, z).y - F.centre.getY();
            if (y > 0.5) hills++;
            high = Math.max(high, (int) Math.round(y));
            if (Math.abs(y - e) > 1.1) steep++;
            for (int up = 0; up <= 17; up++) {
                var b = SelfTest.level.getBlockState(F.centre.offset(x, up, z));
                if (b.is(net.minecraft.world.level.block.Blocks.BUDDING_AMETHYST)) spires++;
                if (b.is(net.minecraft.world.level.block.Blocks.AMETHYST_BLOCK)) roof++;
                if (b.is(net.minecraft.world.level.block.Blocks.BARREL) || b.is(net.minecraft.world.level.block.Blocks.RAW_COPPER_BLOCK) || b.is(net.minecraft.world.level.block.Blocks.SOUL_LANTERN) || b.is(Bosses.RAT_HOARD.get())) junk++;
            }
        }
        check("rat king: hall", true, hills + " columns of hill, " + high + " high, " + steep + " steps too steep, " + spires + " budding, " + roof + " amethyst");
        return hills > 200 && high >= 2 && high <= 3 && steep < 12 && spires > 40 && roof > 300 && junk == 0 && F.d(0, 0).y == F.centre.getY();
    }

    private static void slay(SculkRat k) {
        k.invulnerableTime = 0;
        k.hurt(SelfTest.level.damageSources().mobAttack(F.prey), 100);
    }

    /** Of rats that have been running for a while: how many ticks, how far their bodies pointed from the way they went at most and in all, and the same as it was before they saw to that. */
    private static final double[] LOOKS = new double[5];
    private static final java.util.Map<Integer, Integer> RUNS = new java.util.HashMap<>();

    static void looks(SculkRat r) {
        double x = r.getX() - r.xo, z = r.getZ() - r.zo;
        int n = x * x + z * z > 0.01 && r.onGround() ? RUNS.merge(r.getId(), 1, Integer::sum) : 0;
        if (n == 0) RUNS.remove(r.getId());
        if (n < 9) return;
        float way = (float) Math.toDegrees(Math.atan2(z, x)) - 90;
        double now = Math.abs(net.minecraft.util.Mth.wrapDegrees(way - r.yBodyRot)), was = Math.abs(net.minecraft.util.Mth.wrapDegrees(way - r.getYRot()));
        LOOKS[0]++;
        LOOKS[1] = Math.max(LOOKS[1], now);
        LOOKS[2] += now;
        LOOKS[3] = Math.max(LOOKS[3], was);
        LOOKS[4] += was;
    }

    static void looked(String who, double most) {
        SelfTest.check(who + ": the small ones point where they run", LOOKS[0] > 20 && LOOKS[2] / LOOKS[0] < most, String.format("over %.0f ticks %.0f degrees off, at most %.0f; before %.0f and %.0f", LOOKS[0], LOOKS[2] / LOOKS[0], LOOKS[1], LOOKS[4] / LOOKS[0], LOOKS[3]));
        java.util.Arrays.fill(LOOKS, 0);
        RUNS.clear();
    }

    static void steps() {
        F.builds();
        F.sleeps();
        F.generates("sculk_warren");
        F.step("he lies low, in a dip among hills, under amethyst", 20, () -> { }, () -> lies() && F.boss.gait.ready() && F.boss.gait.now.chest.y < F.centre.getY() + 1.2);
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
        F.step("behind him it goes in, nobody lets go, and then his tail comes round", 40, () -> F.bait(F.round(180, 4)), () -> {
            if (SelfTest.waited == 0) {
                unpry();
                F.was = F.boss.getHealth();
                F.blow(5);
            }
            if (SelfTest.waited == 1) check("rat king: it went in, twice as deep", F.was - F.boss.getHealth() > 6 && F.boss.worn() == 12 && loose().isEmpty(), (F.was - F.boss.getHealth()) + " " + F.boss.worn());
            return F.boss.doing("lash");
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
        F.step("a shield against his claws is only a shield", 60, () -> {
            F.boss.endMove();
            F.place(0, 0, 0);
            F.bait(F.d(0, 4.4));
            F.make("rake");
        }, () -> {
            SelfTest.shield(F.prey, F.boss.position());
            if (F.boss.doing("dazed")) check("rat king: stunned by his own claws", false, "");
            return F.during("rake", 2) && !Fight.hurt(F.prey);
        });
        F.step("his teeth come down through a shield and beat it aside", 60, () -> {
            F.boss.endMove();
            F.prey.stopUsingItem();
            F.place(0, 0, 0);
            F.bait(F.d(0, 4));
            F.make("chomp");
            F.count = 0;
        }, () -> {
            if (F.during("chomp", 0) || F.during("chomp", 1) && F.boss.stageTicks() < 4) SelfTest.shield(F.prey, F.boss.position());
            return F.during("chomp", 1) && F.boss.stageTicks() > 5 && !F.prey.isUsingItem() && !F.boss.doing("dazed");
        });
        F.step("the last jump of the Z on a shield: down he sits, and all of them come off him", 90, () -> {
            F.boss.endMove();
            F.place(0, 0, 0);
            F.bait(F.d(0, 8));
            F.make("zigzag");
        }, () -> {
            if (!F.boss.doing("dazed")) SelfTest.shield(F.prey, F.boss.position());
            return F.during("dazed", 1) && F.boss.dizzy() != null && F.boss.worn() == 0 && loose().size() == 12;
        });
        F.step("they run round him and bite nobody", 80, () -> {
            F.prey.stopUsingItem();
            F.bait(F.d(0, 5));
            F.count = 0;
        }, () -> {
            for (SculkRat k : loose()) if (k.state() == SculkRat.PANIC && k.distanceTo(F.boss) < 10 && k.getDeltaMovement().horizontalDistance() > 0.08) F.count++;
            if (Fight.hurt(F.prey)) check("rat king: bitten in a panic", false, "");
            return SelfTest.waited > 60 && F.count > 200;
        });
        F.step("two of them killed; the rest climb back on, and those two are gone for good", 900, () -> {
            loose().get(0).hurt(SelfTest.level.damageSources().mobAttack(F.prey), 100);
            slay(loose().get(1));
        }, () -> {
            F.bait(F.d(0, 15));
            if (!F.boss.doing("dazed") && SelfTest.waited % 3 == 0) F.boss.endMove();
            return !F.boss.doing("dazed") && loose().isEmpty() && F.boss.worn() == 10;
        });
        F.step("stunned, and in the middle of that a phase ends: they still come back", 260, () -> {
            loose().forEach(Entity::discard);
            wear(Hide.ALL);
            F.place(0, 0, 0);
            F.bait(F.d(0, 12));
            F.make("dazed");
            F.count = 0;
        }, () -> {
            if (F.during("dazed", 1) && F.boss.stageTicks() == 20) {
                F.make("shed");
                F.count = 1;
            }
            if (F.count == 1 && !F.boss.doing("shed") && SelfTest.waited % 3 == 0) F.boss.endMove();
            return F.count == 1 && loose().isEmpty() && F.boss.worn() == 12;
        });
        for (int k = 0; k < 4; k++) F.step("leaps onto where you stood, one way or another " + k, 80, () -> {
            F.place(0, -6, 0);
            F.bait(F.d(0, 4));
            F.was = 0;
            F.make("leap");
        }, () -> {
            F.was = Math.max(F.was, (float) (F.boss.getY() - F.centre.getY()));
            return F.during("leap", 2) && F.boss.stageTicks() > 1 && F.was > 1.8 && F.boss.position().distanceTo(F.d(0, 4)) < 3.5 && !F.boss.noPhysics && !F.boss.isNoGravity() && F.prey.getHealth() < F.prey.getMaxHealth();
        });
        F.step("rakes what is in front of it", 45, () -> {
            F.place(0, 0, 0);
            F.bait(F.d(0, 4.4));
            F.make("rake");
        }, () -> F.prey.getHealth() < F.prey.getMaxHealth());
        F.step("cuffs away whoever crowds him, and it does not hurt", 40, () -> {
            F.prey.stopUsingItem();
            F.place(0, 0, 0);
            F.bait(F.d(0, 3));
            F.make("cuff");
        }, () -> F.during("cuff", 1) && F.prey.getDeltaMovement().length() > 0.45 && !Fight.hurt(F.prey));
        F.step("tears a furrow out of the ground that comes after you", 90, () -> {
            loose().forEach(Entity::discard);
            F.place(0, 0, 0);
            F.bait(F.d(0, 8));
            F.make("furrow");
        }, () -> SelfTest.level.getEntitiesOfClass(GroundSpike.class, F.room()).size() >= 9);
        F.step("under your feet", 60, () -> { }, () -> F.prey.getHealth() < F.prey.getMaxHealth());
        F.step("and it bends", 110, () -> {
            F.boss.endMove();
            F.place(0, -8, 0);
            F.bait(F.d(0, 4));
            F.make("furrow");
        }, () -> {
            if (F.during("furrow", 1)) F.prey.setPos(F.d(-8, 2));
            for (GroundSpike g : SelfTest.level.getEntitiesOfClass(GroundSpike.class, F.prey.getBoundingBox().inflate(1.5, 4, 1.5))) if (g.tickCount < 2) check("rat king: spike by you", true, SelfTest.waited + ": " + g.position().subtract(F.prey.position()) + " " + g.getBoundingBox().getYsize() + (F.boss.move() == null ? "" : F.boss.move().id));
            return Fight.hurt(F.prey);
        });
        F.step("at four fifths he screams", 400, () -> { }, () -> {
            F.bait(F.round(180, 4));
            unpry();
            F.blow(18);
            return F.boss.phaseIndex() == 1 && F.during("shed", 1);
        });
        F.step("and every so often a blow from behind shakes one of them off", 200, () -> {
            loose().forEach(Entity::discard);
            wear(Hide.ALL);
        }, () -> {
            F.boss.setHealth(F.boss.getMaxHealth() * 0.7F);
            F.bait(F.round(180, 4));
            unpry();
            F.blow(6);
            return F.boss.worn() <= 9 && !loose().isEmpty();
        });
        F.step("at two fifths he screams again, and they stay on him", 900, () -> { }, () -> {
            F.bait(F.round(180, 4));
            unpry();
            F.blow(30);
            return F.boss.phaseIndex() == 2 && F.during("shed", 2) && F.boss.worn() > 0;
        });
        F.step("screams in one line, through anyone in it", 80, () -> {
            loose().forEach(Entity::discard);
            F.place(0, -8, 0);
            F.bait(F.d(0, 3));
            F.make("scream");
        }, () -> F.during("scream", 1) && Fight.hurt(F.prey));
        F.step("up on a tower, he screams at you up there", 400, () -> {
            F.place(0, -8, 0);
            F.boss.setHealth(F.boss.getMaxHealth());
            F.piles(F.d(0, 3), 4);
            F.boss.setPhase(0);
            F.count = 0;
        }, () -> {
            if (F.prey != null && Fight.hurt(F.prey) && F.boss.doing("scream")) F.count = 1;
            F.bait(F.d(0, 3).with(net.minecraft.core.Direction.Axis.Y, F.top().y));
            if (F.count == 0) return false;
            F.clears();
            return true;
        });
        F.step("up on his hind feet his belly shows: from in front it goes in", 60, () -> {
            F.place(0, 0, 0);
            wear(Hide.ALL);
            F.boss.setPhase(0);
            F.boss.setHealth(F.boss.getMaxHealth());
            F.bait(F.d(0, 3.4));
            F.make("chomp");
        }, () -> {
            if (!F.during("chomp", 0) || F.boss.stageTicks() < 14) return false;
            F.was = F.boss.getHealth();
            boolean front = F.blow(4) && F.was - F.boss.getHealth() > 5;
            F.bait(F.round(90, 2.6));
            F.was = F.boss.getHealth();
            boolean side = !F.blow(4) && F.boss.getHealth() == F.was;
            check("rat king: belly", front && side, "front " + front + ", not from the side " + side);
            return front && side;
        });
        F.step("on all fours it does not, however low you swing", 0, () -> {
            F.place(0, 0, 0);
            F.bait(F.round(90, 2.4));
        }, () -> {
            F.boss.endMove();
            F.was = F.boss.getHealth();
            return !F.blow(4) && F.boss.getHealth() == F.was;
        });
        F.step("lashes its tail at whoever is behind", 40, () -> {
            F.place(0, 0, 0);
            F.bait(F.d(1, -4.2));
            F.make("lash");
        }, () -> Fight.hurt(F.prey));
        F.step("he goes for the last place he heard you", 60, () -> {
            F.place(0, 0, 0);
            F.bait(F.d(0, 9));
            Fight.set(RatKing.class, F.boss, "heard", F.d(9, 0));
            F.prey.setShiftKeyDown(true);
            F.make("leap");
        }, () -> F.during("leap", 2) && F.boss.position().distanceTo(F.d(9, 0)) < 4);
        F.step("(on your feet again)", 0, () -> F.prey.setShiftKeyDown(false), () -> true);
        F.step("one side, the other side, and at you", 90, () -> {
            F.place(0, -8, 0);
            F.travelled = 0;
            F.count = 0;
            F.make("zigzag");
        }, () -> {
            if (F.prey != null && Fight.hurt(F.prey)) F.count++;            // the bait is made whole again every tick
            F.bait(F.d(0, 0));
            return F.during("zigzag", 2) && F.travelled > 12 && F.count > 0 && !F.boss.noPhysics && !F.boss.isNoGravity();
        });
        F.step("a shield stops the harm of it, and you fly all the same", 120, () -> {
            F.place(0, -8, 0);
            F.bait(F.d(0, 0));
            F.make("zigzag");
            F.count = 0;
        }, () -> {
            if (F.prey.getDeltaMovement().horizontalDistance() > 0.35) F.count = 1;
            SelfTest.shield(F.prey, F.boss.position());
            return F.count == 1 && F.boss.doing("dazed") && !Fight.hurt(F.prey);
        });
        F.step("(shield down)", 0, () -> F.prey.stopUsingItem(), () -> true);
        SculkRat[] small = new SculkRat[3];
        F.step("small ones on their own point where they run", 410, () -> {
            F.boss.endMove();
            for (int i = 0; i < 3; i++) {
                small[i] = Bosses.SCULK_RAT.get().create(SelfTest.level);
                small[i].moveTo(F.d(-4 + 4 * i, 14));
                SelfTest.level.addFreshEntity(small[i]);
            }
        }, () -> {
            F.boss.endMove();
            F.bait(F.d(8 * Math.cos(SelfTest.waited * 0.02), 9 + 5 * Math.sin(SelfTest.waited * 0.031)));
            for (SculkRat r : small) {
                r.setTarget(F.prey);
                looks(r);
            }
            if (SelfTest.waited < 400) return false;
            for (SculkRat r : small) r.discard();
            looked("rat king", 14);
            return true;
        });
        F.everyMove(Set.of("wake", "death", "shed", "sniff", "eat"), F.d(3, 7), 4200);
        F.brokenOff(Set.of("wake", "death", "shed", "sniff", "eat"), F.d(3, 7), 8400);
        F.dies(180, 4, 40, 900, null, () -> loose().isEmpty());
        F.footing(18, 30);
        F.chooses(2300, 8, 9, 80);
        F.settles(() -> F.boss.worn() == 12 && loose().isEmpty());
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
            RatKing again = Bosses.RAT_KING.get().create(SelfTest.level);
            again.readAdditionalSaveData(tag);
            return again.friend() && !again.asleep();
        });
    }

    private static net.minecraft.world.level.block.state.BlockState cheeseBlock() {
        var id = new net.minecraft.resources.ResourceLocation("ad_astra", "cheese_block");
        var b = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(id);
        check("rat king: Ad Astra's cheese is cheese to him", b != null && b.defaultBlockState().is(Bosses.RAT_KING_CHEESE), "" + b);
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
