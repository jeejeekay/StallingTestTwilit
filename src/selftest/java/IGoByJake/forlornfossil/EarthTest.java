package IGoByJake.forlornfossil;

import IGoByJake.forlornfossil.earth.CrabBody;
import IGoByJake.forlornfossil.earth.DriftIsle;
import IGoByJake.forlornfossil.earth.Driftback;
import IGoByJake.forlornfossil.earth.TurtleBody;
import IGoByJake.forlornfossil.earth.Wreckhermit;
import IGoByJake.forlornfossil.entity.Critter;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.entity.Ray;
import IGoByJake.forlornfossil.entity.Shot;
import IGoByJake.forlornfossil.world.Arenas;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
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

    // ------------------------------------------------------------------ the turtle

    /** Whatever still runs across the deck from the check before. */
    private static void calm() {
        D.around(Field.class).forEach(net.minecraft.world.entity.Entity::discard);
    }

    static void driftback() {
        D.builds("drift_isle");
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
            Vec3 on = IGoByJake.forlornfossil.earth.TurtleBody.tongue(D.boss.body.now), from = on.add(0, -4.6, D.count == 0 ? -12 : -0.6);
            var a = new net.minecraft.world.entity.projectile.Arrow(SelfTest.level, D.prey);
            a.setPos(from.x, from.y, from.z);
            Vec3 v = on.subtract(from).normalize().scale(2.6);
            a.shoot(v.x, v.y, v.z, 2.6F, 0);
            SelfTest.level.addFreshEntity(a);
            return false;
        });
        D.step("rolls, and what the second wave brings is four crabs", 130, () -> {
            D.boss.endMove();
            D.around(IGoByJake.forlornfossil.entity.Critter.class).forEach(net.minecraft.world.entity.Entity::discard);
            calm();
            D.bait(D.d(0, 0));
            D.make("roll");
        }, () -> {
            if (D.during("roll", 1) && D.boss.stageTicks() < 41 && !D.around(IGoByJake.forlornfossil.entity.Critter.class).isEmpty()) SelfTest.check("driftback: the first wave brought something", false, "");
            return D.during("roll", 1) && D.around(IGoByJake.forlornfossil.entity.Critter.class).size() == 4;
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
        D.step("it ends, leaves its prize, and there is an island again", 260, () -> { }, () -> D.boss.isRemoved() && D.dropped(Fight.trophy("tide_shell")) && count(Blocks.JUNGLE_LOG) > 20);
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
        D.step("at sea it only drifts by, and nothing wakes it", 200, () -> {
            D.bodies().forEach(net.minecraft.world.entity.Entity::discard);
            sea = SelfTest.level.getSeaLevel();
            for (int x = -32; x <= 32; x++) for (int z = -32; z <= 32; z++) for (int y = -14; y < 3; y++)
                SelfTest.level.setBlock(new BlockPos(D.centre.getX() + x, sea + y, D.centre.getZ() + z), y == -14 || Math.max(Math.abs(x), Math.abs(z)) == 32 && y < 0 ? Blocks.STONE.defaultBlockState() : y < 0 ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2 | 16);
            wild = Driftback.pass(SelfTest.level, new Vec3(D.centre.getX(), sea, D.centre.getZ()), 40);
            D.boss = null;
            D.bait(new Vec3(D.centre.getX() + 5, sea + 1, D.centre.getZ()));
        }, () -> SelfTest.waited > 190 && wild.adrift() && !wild.isRemoved() && Math.abs(wild.getY() - sea) < 1);
        D.step("strike it and it comes up under you", 100, () -> {
            wild.setPos(D.centre.getX() + 0.5, sea, D.centre.getZ() + 0.5);
            wild.hurt(SelfTest.level.damageSources().mobAttack(D.prey), 5);
        }, () -> !wild.adrift() && !wild.asleep() && SelfTest.level.getBlockState(new BlockPos(D.centre.getX(), sea + 1, D.centre.getZ())).is(net.minecraft.world.level.block.Blocks.AIR) == false);
        D.step("nobody left, it goes, and there is only sea", 330, () -> D.prey.discard(), () -> wild.isRemoved() && SelfTest.level.getBlockState(new BlockPos(D.centre.getX(), sea - 1, D.centre.getZ())).is(Blocks.WATER)
                && SelfTest.level.getBlockState(new BlockPos(D.centre.getX(), sea + 1, D.centre.getZ())).isAir());
        D.step("(the sea drained again)", 0, () -> {
            for (int x = -32; x <= 32; x++) for (int z = -32; z <= 32; z++) for (int y = -14; y < 3; y++) SelfTest.level.setBlock(new BlockPos(D.centre.getX() + x, sea + y, D.centre.getZ() + z), Blocks.AIR.defaultBlockState(), 2 | 16);
        }, () -> true);
    }

    private static Driftback wild;
    private static int sea;

    // ------------------------------------------------------------------ the crab

    static void wreckhermit() {
        W.builds("wreck_shoals");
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
        W.step("and the ice it has put up already does not stop the next", 110, () -> {
            W.boss.endMove();
            W.place(0, 0, 0);
            W.bait(W.d(1, 12));
            W.make("froth");
        }, () -> Fight.hurt(W.prey));
        for (int n = 0; n < 12; n++) {
            StringBuilder said = new StringBuilder();
            boolean[] was = new boolean[1];
            W.step("probe " + n, 140, () -> {
                W.boss.endMove();
                W.place(0, 0, 0);
                W.bait(W.d(1, 12));
                W.make("froth");
                W.count = 0;
            }, () -> {
                if (Fight.hurt(W.prey)) was[0] = true;
                int t = W.boss.stageTicks();
                Vec3 v = W.boss.ahead(W.prey, 14).subtract(W.prey.position());
                if (W.during("froth", 1) && (t == 3 || t == 23 || t >= 35)) {
                    for (var r : W.around(IGoByJake.forlornfossil.entity.Ray.class)) {
                        Vec3 a = r.position().subtract(W.d(0, 0)), b = r.end().subtract(W.d(0, 0));
                        said.append(String.format(" %d:%.1f/%.1f/%.1f>%.1f/%.1f/%.1f", t, a.x, a.y, a.z, b.x, b.y, b.z));
                    }
                    said.append(String.format(" p%.1f/%.1f/%.1f v%.1f %s", W.prey.position().subtract(W.d(0, 0)).x, W.prey.position().subtract(W.d(0, 0)).y, W.prey.position().subtract(W.d(0, 0)).z, v.length(), was[0] ? "HIT" : "-"));
                }
                if (W.boss.move() != null && W.boss.doing("froth") || W.count++ < 2) return false;
                SelfTest.check("probe froth", was[0], said.toString());
                return true;
            });
        }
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
            var sync = (net.minecraft.network.syncher.EntityDataAccessor<Integer>) Fight.get(IGoByJake.forlornfossil.earth.Wreckhermit.class, null, "HULL");
            Vec3 hand = W.boss.body.now.hand[0].add(W.boss.body.now.point[0].scale(0.9));
            for (int h : new int[]{hull, IGoByJake.forlornfossil.earth.CrabBody.NAKED}) {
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
        W.step("soft behind", 0, () -> W.bait(W.round(0, 12)), () -> at(W, 2, 8) > 13);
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
        W.dies(60, 3, 34, 1200, Fight.trophy("deck_gun"), () -> W.around(Critter.class).isEmpty() && W.around(Field.class).isEmpty());
        W.chooses(3200, 9, 8, 60);
        W.settles(() -> W.boss.hull() == CrabBody.GALLEON);
    }
}
