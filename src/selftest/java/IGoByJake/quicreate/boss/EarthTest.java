package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.boss.earth.CrabBody;
import IGoByJake.quicreate.boss.earth.DriftIsle;
import IGoByJake.quicreate.boss.earth.Driftback;
import IGoByJake.quicreate.boss.earth.TurtleBody;
import IGoByJake.quicreate.boss.earth.Wreckhermit;
import IGoByJake.quicreate.boss.entity.Critter;
import IGoByJake.quicreate.boss.entity.Field;
import IGoByJake.quicreate.boss.entity.Ray;
import IGoByJake.quicreate.boss.entity.Shot;
import IGoByJake.quicreate.boss.world.Arenas;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

/** Build-only: the bosses of the Earth's own seas. */
public final class EarthTest {
    public static final Fight<Driftback> D = new Fight<>("driftback", Driftback.class, Arenas.ISLE, 6408);
    public static final Fight<Wreckhermit> W = new Fight<>("wreckhermit", Wreckhermit.class, Arenas.SHOALS, 6808);

    private EarthTest() {
    }

    /** Hits one of its boxes. */
    private static float at(Fight<?> f, int part, float amount) {
        float was = f.boss.getHealth();
        f.boss.invulnerableTime = 0;
        f.boss.getParts()[part].hurt(SelfTest.level.damageSources().mobAttack(f.prey), amount);
        return was - f.boss.getHealth();
    }

    private static int count(net.minecraft.world.level.block.Block b) {
        int n = 0;
        for (int x = -20; x <= 20; x++) for (int z = -20; z <= 20; z++) for (int y = -3; y < 12; y++) if (SelfTest.level.getBlockState(D.centre.offset(x, y, z)).is(b)) n++;
        return n;
    }

    // ------------------------------------------------------------------ whatever has strayed in there

    private static double sum;
    private static final StringBuilder SWAY = new StringBuilder();
    private static net.minecraft.world.entity.animal.Pig pig;

    private static boolean by(net.minecraft.world.entity.LivingEntity e, Fight<?> f) {
        return e.getLastDamageSource() != null && e.getLastDamageSource().getEntity() == f.boss;
    }

    private static net.minecraft.world.entity.LivingEntity own;

    /** A pig stands beside whom this move is meant for: it is hurt as well, and what belongs to the bosses is not. Then, who is looked at how much. */
    static <T extends IGoByJake.quicreate.boss.core.LairBoss> void strays(Fight<T> f, net.minecraft.world.phys.Vec3 where, String move) {
        f.step("a pig in the way is hurt too, and one of the rats is not", 140, () -> {
            f.boss.endMove();
            f.place(0, 0, 0);
            f.bait(where);
            pig = net.minecraft.world.entity.EntityType.PIG.create(SelfTest.level);
            pig.setNoAi(true);
            pig.moveTo(where.x + 0.9, where.y, where.z);
            SelfTest.level.addFreshEntity(pig);
            own = (net.minecraft.world.entity.LivingEntity) net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(Bosses.id("sculk_rat")).create(SelfTest.level);
            ((net.minecraft.world.entity.Mob) own).setNoAi(true);
            own.moveTo(where.x - 0.9, where.y, where.z);
            SelfTest.level.addFreshEntity(own);
            f.make(move);
        }, () -> !by(own, f) && by(pig, f));
        f.step("(the rat)", 40, () -> { }, () -> SelfTest.waited >= 30 && !by(own, f));
        f.step("it looks at the pig now and then, at people most of the time", 6010, () -> {
            own.discard();
            f.boss.endMove();
            f.place(0, 0, 0);
            f.count = 0;
            f.travelled = 0;
        }, () -> {
            f.boss.endMove();
            f.bait(f.d(3, 9));
            if (!pig.isAlive() || pig.isRemoved()) {
                pig = net.minecraft.world.entity.EntityType.PIG.create(SelfTest.level);
                pig.setNoAi(true);
                SelfTest.level.addFreshEntity(pig);
            }
            pig.setHealth(pig.getMaxHealth());
            pig.moveTo(f.d(-3, 7));
            var now = f.boss.nearest();
            if (now == pig) f.count++;
            if (now == f.prey) f.travelled++;
            if (SelfTest.waited < 6000) return false;
            SelfTest.check(f.name + ": whom it is after", f.count > 15 && f.count < 1800, f.count + " ticks the pig, " + (int) f.travelled + " the other");
            pig.discard();
            return true;
        });
    }

    // ------------------------------------------------------------------ the turtle

    /** Whatever still runs across the deck from the check before. */
    private static void calm() {
        D.around(Field.class).forEach(net.minecraft.world.entity.Entity::discard);
    }

    static void driftback() {
        D.builds();
        D.sleeps();
        D.step("until it wakes it is an island", 0, () -> { }, () -> count(Blocks.JUNGLE_LOG) > 20 && count(Blocks.GRASS_BLOCK) + count(Blocks.MOSS_BLOCK) > 150 && !D.boss.bared());
        D.step("then it shakes that off", 190, () -> D.bait(D.d(2, 6)), () -> !D.boss.asleep() && D.boss.move() == null && D.boss.bared() && count(Blocks.JUNGLE_LOG) == 0 && count(Blocks.GRASS_BLOCK) == 0 && count(Blocks.DEEPSLATE) > 60);
        D.step("the deck holds", 0, () -> { }, () -> {
            for (int x = -9; x <= 9; x++) for (int z = -9; z <= 9; z++) if (x * x + z * z < 90 && SelfTest.level.getBlockState(D.centre.offset(x, -1, z)).isAir()) return false;
            return true;
        });
        D.step("bites where you stand, and up you go", 70, () -> {
            D.bait(D.d(3, 5));
            D.make("snap");
        }, () -> D.during("snap", 1) && Fight.hurt(D.prey) && D.prey.getDeltaMovement().y > 0.9);
        D.step("not through a shield: that is a sore beak", 70, () -> {
            D.boss.endMove();
            D.bait(D.d(3, 5));
            D.make("snap");
        }, () -> {
            SelfTest.shield(D.prey, D.boss.body.now.head());
            return D.boss.doing("daze");
        });
        D.step("a flipper comes down on you, and there it lies", 90, () -> {
            D.boss.endMove();
            D.bait(D.d(TurtleBody.palm(1).x, TurtleBody.palm(1).z));
            D.prey.stopUsingItem();
            D.make("slam");
            D.count = 0;
        }, () -> {
            if (Fight.hurt(D.prey)) D.count = 1;
            return D.count == 1 && D.during("slam", 1) && D.boss.stageTicks() > 30 && D.boss.body.now.tip[D.boss.side() & 3].y < D.d(0, 1, 0).y && D.boss.body.now.fin[D.boss.side() & 3][2].y < D.d(0, 1.2, 0).y && D.boss.body.now.flat[D.boss.side() & 3] > 0.95;
        });
        D.step("soft, as long as it is there; one that is in the water nobody can hurt", 0, () -> { }, () -> {
            int i = D.boss.side() & 3;
            return at(D, 3 + i * 2, 10) > 8 && at(D, 3 + (i ^ 2) * 2, 10) == 0;
        });
        D.step("enough of that and it is done for, but its head stays up", 90, () -> { }, () -> {
            if (D.during("slam", 1)) at(D, 3 + (D.boss.side() & 3) * 2, 20);
            if (D.boss.open()) SelfTest.check("driftback: lay down for a flipper", false, "");
            return D.boss.losses() == 1 && !D.boss.doing("flinch") && !D.boss.doing("slam");
        });
        D.step("a sore beak: a tenth of its health ends that", 160, () -> {
            D.boss.endMove();
            D.bait(D.d(3, 5));
            D.make("snap");
            D.count = 0;
        }, () -> {
            if (!D.boss.doing("daze") && D.count == 0) SelfTest.shield(D.prey, D.boss.body.now.head());
            if (D.during("daze", 1) && D.boss.stageTicks() > 11) {
                D.count = 1;
                if (D.boss.dizzy() == null) SelfTest.check("driftback: no stars", false, "");
                at(D, 0, 20);
            }
            return D.count == 1 && !D.boss.open() && !D.boss.doing("daze");
        });
        D.step("the water it throws up can be jumped", 60, () -> {
            D.boss.endMove();
            D.bait(D.d(0, 0));
            D.make("slam");
        }, () -> {
            D.prey.setPos(D.d(0, 0));
            D.prey.setOnGround(true);
            return D.during("slam", 1) && Fight.hurt(D.prey);
        });
        D.step("the tail comes down the middle", 60, () -> {
            D.boss.endMove();
            D.boss.setHealth(D.boss.getMaxHealth());
            D.prey.stopUsingItem();
            D.bait(D.d(0, -5));
            D.make("pound");
        }, () -> D.during("pound", 1) && Fight.hurt(D.prey));
        for (String[] hole : new String[][]{{"pound", "0", "-5"}, {"slam", "0", "0"}, {"snap", "3", "5"}}) {
            int hx = Integer.parseInt(hole[1]), hz = Integer.parseInt(hole[2]);
            BlockState[] was = new BlockState[3];
            D.step("no hole in the deck is safe from it: " + hole[0], 80, () -> {
                D.boss.endMove();
                calm();
                for (int i = 0; i < 3; i++) {
                    BlockPos p = D.centre.offset(hx, -1 - i, hz);
                    was[i] = SelfTest.level.getBlockState(p);
                    SelfTest.level.setBlock(p, i < 2 ? Blocks.AIR.defaultBlockState() : Blocks.STONE.defaultBlockState(), 3);
                }
                D.bait(D.d(hx, -2, hz));
                D.make(hole[0]);
            }, () -> {
                if (D.prey.getDeltaMovement().y <= 0.01 && !Fight.hurt(D.prey)) {
                    D.prey.setPos(D.d(hx, -2, hz));
                    D.prey.setOnGround(true);
                }
                if (!(D.during(hole[0], 1) && Fight.hurt(D.prey))) return false;
                for (int i = 0; i < 3; i++) SelfTest.level.setBlock(D.centre.offset(hx, -1 - i, hz), was[i], 3);
                return true;
            });
        }
        D.step("it leans over you and lets it all out", 170, () -> {
            D.boss.endMove();
            D.bait(D.d(4, -3));
            D.make("flood");
        }, () -> {
            D.prey.setPos(D.d(4, -3));
            return Fight.hurt(D.prey) && D.boss.body.now.head().y > D.d(0, 5, 0).y;
        });
        D.step("an arrow into the bait on its tongue from right under it, and down it goes; from far off its beak is in the way", 170, () -> {
            D.count = 0;
            D.boss.endMove();
            D.boss.setHealth(D.boss.getMaxHealth());
            D.bait(D.d(4, -3));
            D.make("flood");
        }, () -> {
            if (!D.during("flood", 1) || D.boss.stageTicks() < 20) return D.boss.doing("daze") && D.count == 1;
            if (D.boss.stageTicks() % 4 != 0) return false;
            D.count = D.boss.stageTicks() < 48 ? 0 : 1;               // from the far end of the deck first: those end in its beak
            Vec3 on = IGoByJake.quicreate.boss.earth.TurtleBody.tongue(D.boss.body.now), from = on.add(0, -4.6, D.count == 0 ? -12 : -0.6);
            var a = new net.minecraft.world.entity.projectile.Arrow(SelfTest.level, D.prey);
            a.setPos(from.x, from.y, from.z);
            Vec3 v = on.subtract(from).normalize().scale(2.6);
            a.shoot(v.x, v.y, v.z, 2.6F, 0);
            SelfTest.level.addFreshEntity(a);
            return false;
        });
        strays(D, D.d(3, 5), "snap");
        D.step("rolls, and what the second wave brings is four crabs", 130, () -> {
            D.boss.endMove();
            D.around(IGoByJake.quicreate.boss.entity.Critter.class).forEach(net.minecraft.world.entity.Entity::discard);
            calm();
            D.bait(D.d(0, 0));
            D.make("roll");
        }, () -> {
            if (D.during("roll", 1) && D.boss.stageTicks() < 41 && !D.around(IGoByJake.quicreate.boss.entity.Critter.class).isEmpty()) SelfTest.check("driftback: the first wave brought something", false, "");
            return D.during("roll", 1) && D.around(IGoByJake.quicreate.boss.entity.Critter.class).size() == 4;
        });
        D.everyMove(Set.of("wake", "death"), D.d(3, 6), 8000);
        D.brokenOff(Set.of("wake", "death"), D.d(3, 6), 16000);
        D.step("stays where it is", 0, () -> { }, () -> D.boss.position().distanceTo(D.d(0, 0)) < 0.01);
        D.step("it can be killed", 1200, () -> { }, () -> {
            if (D.boss.dying()) return D.boss.doing("death");
            D.bait(D.d(3, 6));
            at(D, 0, 30);
            return false;
        });
        D.step("it ends, leaves its prize, and there is an island again", 260, () -> { }, () -> D.boss.isRemoved() && D.dropped(Fight.item("quicreate:oxsorption_plate")) && count(Blocks.JUNGLE_LOG) > 20);
        D.step("chooses for itself, all through the fight", 2410, () -> {
            D.arena.build(SelfTest.level, D.centre);
            D.boss = D.bodies().get(0);
            D.moves.clear();
            D.bait(D.d(0, 6));
            D.boss.rouse();
        }, () -> {
            D.tally();
            double a = SelfTest.waited * 0.013, r = 7 + 5 * Math.sin(SelfTest.waited * 0.021);
            D.bait(D.d(Math.cos(a) * r, Math.sin(a) * r));
            if (SelfTest.waited % 25 == 0) at(D, 0, 8);
            if (D.boss.getHealth() < 80) D.boss.setHealth(105);
            if (SelfTest.waited % 800 == 0 && SelfTest.waited > 0 && D.boss.phaseIndex() < SelfTest.waited / 800 && D.boss.phaseIndex() < 2) D.boss.setPhase(D.boss.phaseIndex() + 1);
            return SelfTest.waited >= 2400;
        });
        D.step("its own choices", 0, () -> { }, () -> {
            D.tells();
            SelfTest.check("driftback: chosen", true, String.join(" ", D.moves));
            return D.moves.size() >= 6;
        });
        D.settles(() -> count(Blocks.JUNGLE_LOG) > 20);
    }


    // ------------------------------------------------------------------ the crab

    static void wreckhermit() {
        W.builds();
        W.sleeps();
        W.generates("wreck_shoals");
        W.step("wakes, wearing a warship", 140, () -> W.bait(W.d(2, 6)), () -> !W.boss.asleep() && W.boss.move() == null && W.boss.hull() == CrabBody.GALLEON);
        W.step("the hull is not part of it", 0, () -> W.bait(W.round(0, 12)), () -> at(W, 2, 10) == 0 && at(W, 0, 10) > 7);
        W.step("gives you all four guns: TNT, that lies there before it goes off", 120, () -> {
            W.place(0, 0, 90);
            W.bait(W.d(0, 10));
            W.make("broadside");
            W.count = 0;
        }, () -> {
            var all = W.around(net.minecraft.world.entity.item.PrimedTnt.class);
            W.count = Math.max(W.count, all.size());
            return W.count >= 4 && Fight.hurt(W.prey);
        });
        W.step("and it breaks nothing", 90, () -> W.boss.endMove(), () -> W.around(net.minecraft.world.entity.item.PrimedTnt.class).isEmpty() && SelfTest.level.getBlockState(W.centre.offset(0, -1, 10)).isSolid());
        W.step("ice water in a Z, the last stroke at you, and everything it falls on freezes", 110, () -> {
            W.boss.endMove();
            W.place(0, 0, 0);
            W.bait(W.d(1, 12));
            W.make("froth");
            W.count = 0;
            W.travelled = 0;
        }, () -> {
            if (Fight.hurt(W.prey) && W.boss.stageTicks() > 34) W.count = 1;
            if (W.prey.getTicksFrozen() > 0) W.travelled = 1;              // it thaws again while the ice is still growing
            if (W.count == 0) return false;
            int ice = 0, high = 0;
            for (int x = -12; x <= 12; x++) for (int z = -2; z <= 20; z++) for (int y = -2; y <= 1; y++) if (SelfTest.level.getBlockState(W.centre.offset(x, y, z)).is(net.minecraft.tags.BlockTags.ICE)) {
                ice++;
                if (y >= 0) high++;
            }
            if (ice > 90) SelfTest.check("wreckhermit: ice", true, ice + " blocks, " + high + " of them standing");
            return ice > 90 && high > 3 && W.travelled > 0;
        });
        for (int far : new int[]{12, 7, 12}) W.step("its head goes with its water, first two strokes, at somebody " + far + " blocks off", 110, () -> {
            W.boss.endMove();
            W.place(0, 0, 0);
            W.bait(W.d(1, far));
            W.make("froth");
            W.travelled = sum = 0;
            W.count = 0;
        }, () -> {
            if (!W.during("froth", 1) || W.boss.stageTicks() < 1) return false;
            if (W.boss.stageTicks() < 36) {
                W.travelled = Math.max(W.travelled, Math.abs(W.boss.astray));
                sum += Math.abs(W.boss.astray);
                if (W.boss.stageTicks() == 1) SWAY.setLength(0);
                SWAY.append(String.format(" %.0f", W.boss.astray * W.boss.side()));
                W.count++;
                return false;
            }
            SelfTest.check("wreckhermit: head off its water", W.travelled < 25, String.format("%.0f degrees at most, %.0f on average:", W.travelled, sum / W.count) + SWAY);
            return true;
        });
        strays(W, W.d(0, 10), "froth");
        W.step("and the ice it has put up already does not stop the next", 110, () -> {
            W.boss.endMove();
            W.place(0, 0, 0);
            W.bait(W.d(1, 12));
            W.make("froth");
        }, () -> Fight.hurt(W.prey));
        W.step("a mortar bomb is TNT too", 120, () -> {
            W.boss.endMove();
            W.place(0, 0, 0);
            W.bait(W.d(0, 11));
            W.make("mortar");
        }, () -> !W.around(net.minecraft.world.entity.item.PrimedTnt.class).isEmpty() && Fight.hurt(W.prey));
        W.step("the big claw stops arrows and blades, bare as well as in a ship", 60, () -> {
            W.boss.endMove();
            W.place(0, 0, 0);
            W.bait(W.d(0, 5));
            W.count = 0;
        }, () -> {
            if (W.boss.move() != null) W.boss.endMove();
            W.boss.setPos(W.d(0, 0));
            W.boss.face(0);
            if (SelfTest.waited < 14) return false;
            int hull = W.boss.hull();
            var sync = (net.minecraft.network.syncher.EntityDataAccessor<Integer>) Fight.get(IGoByJake.quicreate.boss.earth.Wreckhermit.class, null, "HULL");
            Vec3 hand = W.boss.body.now.hand[0].add(W.boss.body.now.point[0].scale(0.9));
            for (int h : new int[]{hull, IGoByJake.quicreate.boss.earth.CrabBody.NAKED}) {
                W.boss.getEntityData().set(sync, h);
                W.bait(hand.add(0, -2.1, 2.6));
                float had = W.boss.getHealth();
                W.boss.invulnerableTime = 0;
                var a = new net.minecraft.world.entity.projectile.Arrow(SelfTest.level, W.prey);
                Vec3 from = hand.add(0, 0.2, 3);
                a.setPos(from.x, from.y, from.z);
                a.setDeltaMovement(hand.subtract(from).normalize().scale(2));
                W.boss.hurt(SelfTest.level.damageSources().arrow(a, W.prey), 9);
                if (W.boss.getHealth() < had) SelfTest.check("wreckhermit: an arrow at the claw went in, hull " + h, false, "");
            }
            W.boss.getEntityData().set(sync, hull);
            return true;
        });
        W.step("nor is there a way in under it, only round it", 60, () -> {
            W.boss.endMove();
            W.place(0, 0, 0);
            W.bait(W.d(0, 5));
        }, () -> {
            if (W.boss.move() != null) W.boss.endMove();
            W.boss.setPos(W.d(0, 0));
            W.boss.face(0);
            if (SelfTest.waited < 14) return false;
            var who = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(SelfTest.level);
            Vec3 claw = W.boss.body.now.hand[0].add(W.boss.body.now.point[0].scale(0.9));
            boolean ok = true;
            for (double[] at : new double[][]{{claw.x, claw.z + 1.9, 0.35, 0}, {claw.x + 0.5, claw.z + 1.5, 0.7, 0}, {claw.x - 0.4, claw.z + 2.3, 0.15, 0}, {W.boss.getX() - 3.4, W.boss.getZ() + 0.2, 0.9, 1}, {W.boss.getX() + 3.4, W.boss.getZ() + 0.2, 0.9, 1}}) {
                Vec3 to = W.boss.position().add(0, at[2], 0.3);
                who.moveTo(at[0], W.d(0, 0).y, at[1]);
                Vec3 d = to.subtract(who.getEyePosition());
                who.setYRot((float) Math.toDegrees(Math.atan2(-d.x, d.z)));
                who.setXRot((float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())));
                who.yHeadRot = who.getYRot();
                W.boss.invulnerableTime = 0;
                float had = W.boss.getHealth();
                W.boss.hurt(SelfTest.level.damageSources().playerAttack(who), 9);
                boolean in = W.boss.getHealth() < had, right = in == (at[3] > 0);
                ok &= right;
                SelfTest.check("wreckhermit: a blade " + (at[3] > 0 ? "from the side" : "low in front, at " + at[2]), right, (in ? "went in" : "stopped") + String.format(", claw at %.1f over the sand", claw.y - W.boss.getY()));
                W.boss.setHealth(had);
            }
            return ok;
        });
        W.step("runs sideways into a shield, and over it goes", 160, () -> {
            W.boss.endMove();
            W.place(0, 0, 0);
            W.bait(W.d(10, 0));
            W.make("scuttle");
        }, () -> {
            SelfTest.shield(W.prey, W.boss.position());
            return W.boss.doing("tipped") && W.boss.open();
        });
        W.step("flicks away whoever stands at it, and it does not hurt", 40, () -> {
            for (BlockPos p : BlockPos.betweenClosed(W.centre.offset(-12, 0, -12), W.centre.offset(12, 3, 16))) if (SelfTest.level.getBlockState(p).is(net.minecraft.tags.BlockTags.ICE)) SelfTest.level.setBlockAndUpdate(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());      // nothing in the way
            W.prey.stopUsingItem();
            W.boss.endMove();
            W.place(0, 0, 0);
            W.bait(W.d(0, 4));
            W.make("flick");
        }, () -> W.during("flick", 1) && W.prey.getDeltaMovement().horizontalDistance() > 0.45 && !Fight.hurt(W.prey));
        W.step("each claw lands where its crosses were", 90, () -> {
            W.boss.endMove();
            W.place(0, 0, 0);
            W.bait(W.d(0, 6));
            W.make("pinch");
        }, () -> W.during("pinch", 1) && Fight.hurt(W.prey));
        W.step("behind the big claw nothing reaches it", 60, () -> {
            W.boss.endMove();
            W.place(0, 0, 0);
            W.bait(W.d(0, 7));
            W.make("bulwark");
        }, () -> W.during("bulwark", 1) && W.boss.stageTicks() > 4 && at(W, 1, 10) == 0);
        W.step("comes up under you", 160, () -> {
            W.boss.endMove();
            W.place(0, -8, 0);
            W.bait(W.d(0, 6));
            W.make("burrow");
        }, () -> W.during("erupt", 1) && Fight.hurt(W.prey) && W.prey.getDeltaMovement().y > 0.8);
        W.step("without that hull it runs for the next", 30, () -> {
            W.boss.endMove();
            W.boss.setPhase(1);
        }, () -> W.boss.naked() && W.during("house", 0));
        W.step("no softer behind than elsewhere", 0, () -> W.bait(W.round(0, 12)), () -> { float back = at(W, 2, 8); return back > 3 && back < 8.1; });
        W.step("a whaler", 200, () -> { }, () -> W.boss.hull() == CrabBody.WHALER && W.boss.move() == null);
        W.step("harpoons you, up in an arc, and down into its claw", 120, () -> {
            W.place(0, 0, 0);
            W.bait(W.d(0, 12));
            W.make("harpoon");
            W.count = 0;
        }, () -> {
            if (W.during("crush", 0) && W.boss.thrown() < 0 && W.prey.getY() > W.centre.getY() + 2.4) W.count = 1;
            return W.count == 1 && W.during("crush", 1) && W.boss.caught() == W.prey.getId() && W.prey.distanceTo(W.boss) < 8;
        });
        W.step("a shield does not stop that", 90, () -> {
            W.boss.endMove();
            W.place(0, 0, 0);
            W.bait(W.d(0, 12));
            W.make("harpoon");
            W.count = 0;
        }, () -> {
            if (W.boss.doing("crush")) W.count = 9;
            if (W.count == 0) SelfTest.shield(W.prey, W.boss.position());
            return W.count == 9 && !W.prey.isUsingItem();
        });
        W.step("nor does running across it", 200, () -> {
            W.boss.endMove();
            W.place(0, 0, 0);
            W.prey.stopUsingItem();
            W.bait(W.d(-9, 9));
            W.make("harpoon");
            W.count = 0;
        }, () -> {
            if (W.boss.doing("harpoon")) {
                double x = -9 + SelfTest.waited * 0.4;
                W.prey.setOldPosAndRot();
                W.prey.moveTo(W.d(x, 10));
                W.prey.setDeltaMovement(0.2, 0, 0);
            }
            return W.boss.doing("crush");
        });
        W.step("swings the anchor", 110, () -> {
            W.boss.endMove();
            W.place(0, 0, 0);
            W.prey.stopUsingItem();
            W.bait(W.d(0, 7));
            W.make("anchor");
        }, () -> W.during("anchor", 1) && Fight.hurt(W.prey) && W.prey.getDeltaMovement().horizontalDistance() > 0.4);
        W.step("a lightship", 260, () -> {
            W.boss.endMove();
            W.boss.setPhase(2);
        }, () -> W.boss.hull() == CrabBody.LIGHTSHIP && W.boss.move() == null);
        W.step("its lamp goes round", 160, () -> {
            W.place(0, 0, 0);
            W.bait(W.d(0, 7));
            W.make("lamp");
            W.boss.invulnerableTime = 0;
        }, () -> W.around(Ray.class).size() == 2 && Fight.hurt(W.prey));
        W.step("shoot the lantern, and it is out", 100, () -> { }, () -> {
            if (SelfTest.waited == 0) SelfTest.check("wreckhermit: the lamp is still going", W.during("lamp", 1), "");
            Vec3 l = CrabBody.lantern(W.boss.body.now), from = l.add(6, 0, 0);
            var a = new net.minecraft.world.entity.projectile.Arrow(SelfTest.level, from.x, from.y, from.z);
            a.setOwner(W.prey);
            a.setNoGravity(true);
            a.setDeltaMovement(-1.8, 0, 0);
            SelfTest.level.addFreshEntity(a);
            return W.boss.stage().ordinal() == 2 || !W.boss.doing("lamp");
        });
        W.step("the whole lighthouse comes down on you", 90, () -> {
            W.boss.endMove();
            W.place(0, 0, 0);
            W.bait(W.d(0, 5));
            W.make("tower");
        }, () -> W.during("tower", 1) && Fight.hurt(W.prey));
        W.step("lights go up, and come down where you are", 130, () -> {
            W.boss.endMove();
            W.place(0, 0, 0);
            W.bait(W.d(0, 10));
            W.make("flares");
            W.count = 0;
        }, () -> {
            W.count = Math.max(W.count, (int) W.around(Shot.class).stream().filter(s -> s.kind() == Shot.Kind.FLARE).count());
            return W.count >= 3 && Fight.hurt(W.prey);
        });
        W.step("and then nothing", 80, () -> {
            W.boss.endMove();
            W.boss.setPhase(3);
        }, () -> W.boss.naked() && W.boss.move() == null);
        W.step("throws its big claw, never the small one, and gets it back", 240, () -> {
            W.place(0, 0, 0);
            W.bait(W.d(0, 11));
            W.make("boomerang");
            W.count = 0;
        }, () -> {
            if (W.boss.thrown() == CrabBody.CUTTER) SelfTest.check("wreckhermit: threw the small claw", false, "");
            if (W.boss.thrown() == CrabBody.CRUSHER) W.count = 1;
            return W.count == 1 && Fight.hurt(W.prey) && W.boss.doing("crush") && W.boss.caught() == W.prey.getId();
        });
        W.step("whoever comes up to it meanwhile gets the long one", 240, () -> {
            W.boss.endMove();
            W.place(0, 0, 0);
            W.bait(W.d(0, 11));
            W.make("boomerang");
            W.count = 0;
        }, () -> {
            if (W.count == 0 && W.during("boomerang", 1) && W.boss.stageTicks() > 7) {
                W.count = 1;
                W.bait(W.d(0, 4));
                W.was = W.prey.getHealth();
            }
            return W.count == 1 && W.prey.getHealth() < W.was && W.boss.doing("boomerang") && W.boss.thrown() == CrabBody.CRUSHER;
        });
        W.step("throws it once more", 240, () -> {
            W.boss.endMove();
            W.place(0, 0, 0);
            W.bait(W.d(0, 11));
            W.make("boomerang");
        }, () -> W.boss.doing("crush") && W.boss.caught() == W.prey.getId());
        W.step("whoever it meets it brings home, crushes and throws away", 60, () -> {
            W.was = W.prey.getHealth();
            W.count = 0;
        }, () -> {
            if (W.during("crush", 1) && W.prey.getHealth() < W.was && W.prey.distanceTo(W.boss) < 6 && W.prey.getY() > W.centre.getY() + 0.8) W.count = 1;
            return W.count == 1 && W.boss.caught() < 0 && W.boss.thrown() < 0 && W.prey.getDeltaMovement().horizontalDistance() > 0.4;
        });
        W.step("enough blows, and it lets go", 240, () -> {
            W.place(0, 0, 0);
            W.bait(W.d(0, 11));
            W.make("boomerang");
            W.count = 0;
        }, () -> {
            if (W.count == 0 && W.boss.caught() >= 0) {
                W.count = 1;
                W.blow(60);
            }
            return W.count == 1 && W.boss.caught() < 0 && !W.boss.doing("crush");
        });
        W.everyMove(Set.of("wake", "death", "house"), W.d(3, 7), 5600);
        W.brokenOff(Set.of("wake", "death", "house"), W.d(3, 7), 11200);
        W.step("on its way to another hull", 5, () -> {
            W.boss.endMove();
            W.boss.setPhase(1);
        }, () -> W.during("house", 0));
        W.dies(60, 3, 34, 1200, Fight.item("quicreate:rocket_claw_remnant"), () -> W.around(Critter.class).isEmpty() && W.around(Field.class).isEmpty());
        W.chooses(3200, 9, 8, 60);
        W.settles(() -> W.boss.hull() == CrabBody.GALLEON);
    }
}
