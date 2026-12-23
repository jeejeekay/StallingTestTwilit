package IGoByJake.forlornfossil.smeltcoil;

import IGoByJake.forlornfossil.boss.BossMove;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Everything the Smeltcoil does, and in what order:
 * rise, strafe with the weld beam, dive bomb, thrash (hit it now), burrow; then a few times: stalk under the crust,
 * breach, sweep, snap, sink; and up again. From the second stretch it stitches, sends false trails and spits slag;
 * in the third it closes a ring round you.
 */
final class SmeltMoves {
    private final Smeltcoil boss;
    final Move rise, launch, circle, bomb, thrash, burrow, stalk, breach, wedged, sweep, snap, sink, stitch, constrict, overheat, death;

    SmeltMoves(Smeltcoil boss) {
        this.boss = boss;
        rise = new Rise("rise", 50, 64);
        launch = new Rise("launch", 26, 10);
        circle = new Circle();
        bomb = new Bomb();
        thrash = new Thrash();
        burrow = new Dive("burrow", 20);
        stalk = new Stalk();
        breach = new Breach();
        wedged = new Wedged();
        sweep = new Sweep();
        snap = new Snap();
        sink = new Dive("sink", 10);
        stitch = new Stitch();
        constrict = new Constrict();
        overheat = new Overheat();
        death = new Death();
    }

    List<BossMove<?>> all() {
        return List.of(rise, launch, circle, bomb, thrash, burrow, stalk, breach, wedged, sweep, snap, sink, stitch, constrict, overheat, death);
    }

    /** What comes after this one. */
    BossMove<?> after(String last) {
        int phase = boss.phaseIndex();
        return switch (last) {
            case "rise", "launch" -> circle;
            case "circle", "constrict" -> bomb;
            case "bomb" -> {
                boss.dives = 0;
                yield boss.under() ? stalk : circle;
            }
            case "thrash" -> burrow;
            case "overheat" -> boss.under() ? stalk : burrow;
            case "burrow" -> {
                boss.dives = 0;
                yield stalk;
            }
            case "stalk" -> breach;
            case "breach" -> sweep;
            case "sweep" -> {
                LivingEntity e = boss.nearest();
                yield e != null && e.position().subtract(boss.position()).horizontalDistance() < 9 ? snap : sink;
            }
            case "snap", "wedged" -> sink;
            case "sink" -> {
                boss.dives++;
                if (boss.dives < 2) yield stalk;
                if (boss.dives == 2 && phase >= 1) yield stitch;
                yield phase == 2 ? constrict : launch;
            }
            case "stitch" -> phase == 2 ? constrict : launch;
            default -> boss.under() ? launch : circle;
        };
    }

    abstract class Move extends BossMove<Smeltcoil> {
        Move(String id, int windup, int active, int recover) {
            super(SmeltMoves.this.boss, id, windup, active, recover);
        }

        @Override
        public int rest() {
            return 2;
        }

        @Nullable
        Vec3 prey() {
            LivingEntity e = boss.nearest();
            return e == null ? null : e.position();
        }

        Vec3 preyOrMiddle() {
            Vec3 p = prey();
            return p == null ? boss.middle() : p;
        }

        /** This is where it will be: the red cross grows until it is. */
        void warn(Vec3 at, double r, int ticks) {
            IGoByJake.forlornfossil.entity.Field.warn(boss, boss.at(at, 0), r, ticks);
        }

        @Override
        public void stop() {
            boss.beam(Smeltcoil.NO_BEAM, null);
            boss.lookAt = null;
        }
    }

    /** Up through the crust and into the air. The first time ends in the roar. */
    private final class Rise extends Move {
        private Vec3 at = Vec3.ZERO;

        Rise(String id, int windup, int recover) {
            super(id, windup, 34, recover);
        }

        private boolean first() {
            return id.equals("rise");
        }

        @Override
        public void start() {
            if (first()) at = boss.middle();
            else {                                                 // somewhere they are not
                Vec3 away = boss.middle().subtract(preyOrMiddle()).multiply(1, 0, 1);
                at = boss.inside(boss.middle().add((away.lengthSqr() < 1 ? new Vec3(1, 0, 0) : away.normalize()).scale(11)));
            }
        }

        @Override
        public void windup(int t) {
            double a = t * 0.3, r = 5 * (1 - t / (double) length(Stage.WINDUP));
            boss.swim(at.add(Math.cos(a) * r, -7, Math.sin(a) * r), 0.7, 16, 0);
            boss.wake(at, 1 + t / 12, true);
            if (t == 0) warn(at, 2.4, length(Stage.WINDUP) + 5);
            if (first() && t % 10 == 0) {
                boss.say(SoundEvents.BASALT_BREAK, 3F, 0.5F + t * 0.006F);
                boss.shake(false);
            }
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                Vec3 c = boss.centre();
                boss.glide(new Vec3(Mth.lerp(0.7, c.x, at.x), Math.min(c.y, boss.floor() - 5), Mth.lerp(0.7, c.z, at.z)));
                boss.pace(0.8);
            }
            boss.swim(at.add(0, 11, 0), 0.95, 24, 0);
            if (boss.centre().y > boss.floor() + 8.5) boss.nextStage();
        }

        @Override
        public void recover(int t) {
            double a = t * 0.06;
            boss.swim(at.add(Math.cos(a) * 7, 9.5, Math.sin(a) * 7), first() ? 0.24 : 0.42, 9, 0);          // one wide slow ring, never through itself
            Vec3 p = prey();
            boss.lookAt = p == null ? null : p.add(0, 1, 0);
            if (!first()) return;
            if (t == 14) boss.roar();
            if (t >= 14 && t < 44) {                               // the roar: rings and darts of light, faster and wider as it goes on
                Vec3 mouth = boss.centre().add(boss.getLookAngle().scale(1.5));
                if (t % 3 == 2) boss.streaks(mouth, 26, 1.1 + (t - 14) * 0.02, 0.5);
                if (t % 6 == 2) boss.streaks(boss.at(boss.middle(), 0.3), 30, 0.9, 0.05);
                if (t % 8 == 0) boss.shake(false);
            }
        }
    }

    /** Round overhead, weaving, stopping its aim on you every couple of seconds. The aim locks before it fires. */
    private final class Circle extends Move {
        private double angle;
        private Vec3 aim = Vec3.ZERO;

        Circle() {
            super("circle", 14, 176, 4);
        }

        @Override
        public void start() {
            Vec3 d = boss.centre().subtract(boss.middle());
            angle = Math.atan2(d.z, d.x);
        }

        private void fly() {
            angle += 0.036;
            double r = 16.5;
            boss.swim(boss.middle().add(Math.cos(angle + 0.45) * r, 9 + Math.sin(angle * 2) * 1.2, Math.sin(angle + 0.45) * r), 0.6, 9, 0.06);
            boss.leads(5);
        }

        @Override
        public void windup(int t) {
            fly();
        }

        @Override
        public void active(int t) {
            fly();
            int every = 44 - boss.phaseIndex() * 7, k = t % every;
            Vec3 p = preyOrMiddle().add(0, 0.6, 0);
            if (k == 5) {
                aim = p;
                boss.say(SoundEvents.BEACON_POWER_SELECT, 2.5F, 1.8F);
            }
            if (k >= 5 && k < 17) {
                aim = aim.lerp(p, 0.4);
                boss.beam(Smeltcoil.AIMING, aim);
                boss.lookAt = aim;
            } else if (k >= 20 && k < 34) {
                if (k == 20) boss.say(SoundEvents.WARDEN_SONIC_BOOM, 1.6F, 1.7F);
                Vec3 to = p.subtract(aim);                          // creeps after you, slower than a run
                double far = to.length();
                if (far > 0.01) aim = aim.add(to.scale(Math.min(1, (0.17 + 0.02 * boss.phaseIndex()) / far)));
                boss.beam(Smeltcoil.FIRING, new Vec3(aim.x, boss.floor(), aim.z));
                boss.lookAt = aim;
                boss.scorch(6);
            } else if (k >= 34 || k < 5) {
                boss.beam(Smeltcoil.NO_BEAM, null);
                boss.lookAt = null;
            }
        }
    }

    /**
     * Climbs, hangs with its jaws open, locks on, and comes down head first, through the crust and into the lava. Unless
     * somebody meets it: a shield held up to it, or anything shot into that open mouth, and it lands on its face instead.
     */
    private final class Bomb extends Move {
        private boolean through;

        Bomb() {
            super("bomb", 44, 70, 1);
        }

        @Override
        public void start() {
            boss.choked = false;
            through = false;
        }

        @Override
        public void windup(int t) {
            Vec3 p = boss.inside(preyOrMiddle());
            if (t < 22) boss.spot = t == 0 ? p : boss.spot.lerp(p, 0.35);
            boss.swim(boss.spot.add(boss.centre().subtract(boss.spot).multiply(1, 0, 1).normalize().scale(5)).add(0, 15, 0), 0.62, 13, 0);
            boss.lookAt = boss.spot;
            if (t == 22) {
                warn(boss.spot, 3.6, 34);
                Vec3 to = boss.at(boss.spot, 0.3);
                IGoByJake.forlornfossil.entity.Ray.cast(boss, () -> !boss.doing("bomb") || through ? null : new Vec3[]{boss.centre(), to}, 0.7, 60, 0, 0xFF3A20, 0).through();
                boss.say(SoundEvents.TRIDENT_RIPTIDE_3, 3F, 0.5F);
                boss.say(SoundEvents.IRON_TRAPDOOR_OPEN, 4F, 0.5F);
            }
            if (t > 22 && t % 2 == 0) boss.burst(ParticleTypes.FLAME, boss.centre().add(boss.getLookAngle().scale(1.4)), 5, 0.4, 0.03);       // the open mouth
        }

        /** Someone behind a shield, looking at it as it comes. */
        private boolean parried() {
            for (LivingEntity e : boss.challengers()) {
                if (!e.isBlocking() || e.position().subtract(boss.spot).horizontalDistance() > 3.8 || e.getY() > boss.floor() + 3) continue;
                Vec3 d = boss.centre().subtract(e.getEyePosition());
                if (d.lengthSqr() > 0.01 && d.normalize().dot(e.getLookAngle()) < -0.1 && d.y < 3) continue;
                e.level().broadcastEntityEvent(e, (byte) 29);
                Vec3 off = Smeltcoil.outward(e.position().subtract(boss.spot));
                IGoByJake.forlornfossil.entity.Harm.shove(e, off.scale(0.7).add(0, 0.3, 0));
                return true;
            }
            return false;
        }

        @Override
        public void active(int t) {
            boss.lookAt = null;
            Vec3 end = boss.at(boss.spot, 1.0);
            if (through) {
                if (boss.swim(boss.at(boss.spot, -9), 1.1, 30, 0) < 2 || boss.centre().y < boss.floor() - 6) boss.nextStage();
                return;
            }
            if (boss.swim(end, Math.min(1.7, 0.7 + t * 0.09), 30, 0) < 2.2 || boss.centre().y < boss.floor() + 1.2) {
                boolean met = boss.choked || parried();
                boss.drill(boss.spot, 2.6, true);
                boss.say(SoundEvents.GENERIC_EXPLODE, 3F, 0.6F);
                boss.shake(true);
                boss.burst(Smeltcoil.stone(), end, 120, 2, 0.4);
                boss.streaks(boss.at(boss.spot, 0.3), 32, 1.0, 0.15);
                if (!met) for (LivingEntity e : boss.challengers()) {
                    Vec3 d = e.position().subtract(boss.spot);
                    if (d.horizontalDistance() < 4 && Math.abs(d.y) < 3) boss.strike(e, 12, Smeltcoil.outward(d).scale(1.0).add(0, 0.5, 0));
                }
                if (met) {
                    boss.glide(end);
                    boss.say(SoundEvents.ANVIL_LAND, 3F, 0.5F);
                    boss.say(SoundEvents.SHIELD_BLOCK, 3F, 0.6F);
                    boss.startMove(thrash);
                } else through = true;
            } else if (t % 2 == 0) boss.streaks(boss.centre(), 4, 0.2, 0.8);
        }
    }

    /** Stunned, knotted up and beating about. It hurts nobody: this is the time to hit it. */
    private final class Thrash extends Move {
        private Vec3 at = Vec3.ZERO;

        Thrash() {
            super("thrash", 10, Smeltcoil.STUN, 14);
        }

        @Override
        public void start() {
            at = boss.at(boss.spot, 1.0);
        }

        private void writhe(int t, double wild) {
            boss.heading = Smeltcoil.turned(boss.heading, new Vec3(Math.cos(t * 0.31), 0.25 + Math.sin(t * 0.5) * 0.4, Math.sin(t * 0.31)), 12 * wild);
            Vec3 to = at.add(Math.sin(t * 0.29) * 0.7 * wild, Math.max(0, Math.sin(t * 0.42)) * 1.1 * wild, Math.cos(t * 0.23) * 0.7 * wild);
            boss.glide(boss.centre().lerp(to, 0.35));
        }

        @Override
        public void windup(int t) {
            writhe(t, 0.4);
        }

        @Override
        public void active(int t) {
            writhe(t, 1);
            if (boss.comesRound()) boss.nextStage();
            if (t % 7 == 0) boss.say(SoundEvents.CHAIN_FALL, 1.6F, 0.6F);
            if (t % 11 == 0) {
                boss.say(SoundEvents.IRON_GOLEM_HURT, 1.4F, 0.6F);
                boss.burst(Smeltcoil.stone(), boss.at(boss.body.at(SerpentBody.SEGMENTS - 1), 0.1), 14, 0.4, 0.2);
            }
            if (t % 5 == 0) boss.burst(ParticleTypes.LARGE_SMOKE, boss.centre(), 3, 0.5, 0.03);
        }

        @Override
        public void recover(int t) {
            boss.swim(at.add(0, 5, 0), 0.3, 18, 0);
        }
    }

    /** Rears up and goes through the crust head first, the whole length of it following through the one hole. */
    private final class Dive extends Move {
        private Vec3 over = Vec3.ZERO;

        Dive(String id, int windup) {
            super(id, windup, 60, 6);
        }

        @Override
        public void start() {
            Vec3 away = boss.position().subtract(preyOrMiddle()).multiply(1, 0, 1);
            over = boss.inside(boss.position().add((away.lengthSqr() < 0.5 ? Smeltcoil.outward(boss.heading) : away.normalize()).scale(5)));
        }

        @Override
        public void windup(int t) {
            boss.swim(boss.at(boss.position().lerp(over, 0.1), 5.5), 0.34, 14, 0);
            if (t == 0) warn(over, 2.2, length(Stage.WINDUP) + 12);
        }

        @Override
        public void active(int t) {
            if (!boss.under()) {
                Vec3 c = boss.centre();
                double flat = c.subtract(over).horizontalDistance();
                boss.swim(flat > 2 && c.y < boss.floor() + 4 && t < 30 ? boss.at(over, 5.5) : over.add(0, -8, 0), 0.8, t < 30 ? 15 : 40, 0);
            } else if (boss.swim(over.add(boss.heading.multiply(4, 0, 4)).add(0, -6.5, 0), 0.8, 14, 0) < 2 || boss.centre().y < boss.floor() - 5.5) boss.nextStage();
        }

        @Override
        public void recover(int t) {
            boss.swim(boss.centre().add(boss.heading.multiply(5, 0, 5)), 0.5, 10, 0.3);
        }
    }

    /** Hunts from below. All you see is heat coming up through the crust, closer and closer. */
    private final class Stalk extends Move {
        Stalk() {
            super("stalk", 8, 190, 1);
        }

        private void hunt(int t) {
            Vec3 p = boss.inside(preyOrMiddle());
            boss.swim(new Vec3(p.x, boss.floor() - 5.5, p.z), 0.34 + boss.phaseIndex() * 0.05, 7, 0.55);
            Vec3 c = boss.centre();
            if (t % 2 == 0) boss.wake(c, 1, t % 4 == 0);
            if (t % 14 == 0) boss.say(SoundEvents.LAVA_AMBIENT, 2.5F, 0.6F);
            if (boss.phaseIndex() >= 1 && t % 2 == 1) {             // a false trail from the other side: no embers in it
                Vec3 false_ = p.add(p.subtract(c).multiply(1, 0, 1));
                boss.wake(false_, 1, false);
            }
        }

        @Override
        public void windup(int t) {
            hunt(t);
        }

        @Override
        public void active(int t) {
            hunt(t);
            Vec3 p = boss.inside(preyOrMiddle());
            if (t > 34 && boss.centre().subtract(p).horizontalDistance() < 1.8 || t >= 188) {
                boss.spot = p;
                boss.startMove(breach);
            }
        }
    }

    /** The bite: the spot is fixed, it boils, and up it comes. Slag there stops it dead. */
    private final class Breach extends Move {
        Breach() {
            super("breach", 24, 30, 4);
        }

        @Override
        public void windup(int t) {
            boss.swim(boss.at(boss.spot, -8), 0.7, 26, 0);
            boss.wake(boss.spot, 1 + t / 6, true);
            if (t == 0) warn(boss.spot, 2.6, 29);
            if (t % 6 == 0) boss.say(SoundEvents.LAVA_POP, 3F, 0.6F + t * 0.03F);
            if (t == 18) boss.shake(false);
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.glide(boss.at(boss.spot, -5.5));
                boss.heading = new Vec3(0, 1, 0);
                boss.pace(0.9);
            }
            if (boss.under() && boss.centre().y > boss.floor() - 2.2 && boss.plugged(boss.spot)) {
                boss.startMove(wedged);
                return;
            }
            boolean was = boss.under();
            boss.swim(boss.at(boss.spot, 8), 1.05, 20, 0);
            if (was && !boss.under() && boss.phaseIndex() >= 1) spit();
            if (boss.centre().y > boss.floor() + 5) boss.nextStage();
        }

        /** Slag over a few of its old holes, and one near you. */
        private void spit() {
            List<Vec3> at = new ArrayList<>(boss.holes);
            at.removeIf(h -> h.subtract(boss.spot).horizontalDistance() < 4);
            java.util.Collections.shuffle(at);
            for (int i = 0; i < Math.min(3 + boss.phaseIndex(), at.size()); i++) SlagGlob.fling(boss, at.get(i), 28 + i * 3);
            if (prey() != null) SlagGlob.fling(boss, boss.inside(preyOrMiddle()), 30);
            boss.say(SoundEvents.FIRECHARGE_USE, 2F, 0.6F);
        }

        @Override
        public void recover(int t) {
            boss.swim(boss.at(boss.spot, 5.5), 0.2, 12, 0);
        }
    }

    /** Its drill is stuck fast in its own slag. Hits count for half as much again. */
    private final class Wedged extends Move {
        Wedged() {
            super("wedged", 5, Smeltcoil.STUN, 14);
        }

        @Override
        public void start() {
            boss.drill(boss.spot, 1.2, false);
            boss.say(SoundEvents.ANVIL_LAND, 3F, 0.5F);
            boss.say(SoundEvents.SHIELD_BREAK, 2F, 0.6F);
            boss.shake(true);
            boss.burst(Smeltcoil.stone(), boss.at(boss.spot, 0.5), 60, 0.8, 0.3);
        }

        private void stuck(int t, double wild) {
            boss.heading = new Vec3(Math.sin(t * 0.7) * 0.4 * wild, 1, Math.cos(t * 0.53) * 0.4 * wild).normalize();
            boss.glide(boss.centre().lerp(boss.at(boss.spot, 1.15 + Math.max(0, Math.sin(t * 0.5)) * 0.25 * wild), 0.5));
        }

        @Override
        public void windup(int t) {
            stuck(t, 0.3);
        }

        @Override
        public void active(int t) {
            stuck(t, 1);
            if (boss.comesRound()) boss.nextStage();
            if (t % 8 == 0) boss.say(SoundEvents.CHAIN_FALL, 1.8F, 0.5F);
            if (t % 3 == 0) boss.burst(ParticleTypes.CRIT, boss.at(boss.spot, 2.4), 4, 0.7, 0.2);
        }

        @Override
        public void recover(int t) {
            boss.swim(boss.at(boss.spot, 6), 0.4, 20, 0);
        }
    }

    /**
     * Stands up out of its hole and draws the beam round it. Right underneath is safe from the beam (not from what
     * comes next), so is far out, and so is anything with a pillar of basalt in front of it.
     */
    private final class Sweep extends Move {
        private double angle;
        private int way = 1;

        Sweep() {
            super("sweep", 20, 58, 6);
        }

        @Override
        public void start() {
            Vec3 d = preyOrMiddle().subtract(boss.position());
            way = boss.getRandom().nextBoolean() ? 1 : -1;
            angle = Math.atan2(d.z, d.x) - way * 1.1;
        }

        private Vec3 end(int t) {
            double r = 9.5 + Math.sin(t * 0.13) * 2;
            return new Vec3(boss.getX() + Math.cos(angle) * r, boss.floor() + 0.1, boss.getZ() + Math.sin(angle) * r);
        }

        private void sway(int t) {
            boss.swim(boss.at(boss.spot, 5.2).add(Math.sin(t * 0.13) * 1.2, Math.sin(t * 0.21) * 0.5, Math.cos(t * 0.13) * 1.2), 0.17, 14, 0);
        }

        @Override
        public void windup(int t) {
            sway(t);
            boss.beam(Smeltcoil.AIMING, end(0));
            boss.lookAt = end(0);
            if (t == 2) boss.say(SoundEvents.BEACON_POWER_SELECT, 3F, 1.4F);
        }

        @Override
        public void active(int t) {
            sway(t);
            if (t == 0) boss.say(SoundEvents.WARDEN_SONIC_BOOM, 2F, 1.4F);
            angle += way * (0.115 + 0.012 * boss.phaseIndex());
            boss.beam(boss.phaseIndex() >= 2 ? Smeltcoil.FIRING_TWIN : Smeltcoil.FIRING, end(t));
            boss.lookAt = end(t);
            boss.scorch(7);
        }

        @Override
        public void recover(int t) {
            boss.beam(Smeltcoil.NO_BEAM, null);
            sway(t);
        }
    }

    /** Draws back, then its three jaws close where you were standing. */
    private final class Snap extends Move {
        private Vec3 at = Vec3.ZERO;
        private boolean bitten;

        Snap() {
            super("snap", 18, 11, 16);
        }

        @Override
        public void start() {
            bitten = false;
        }

        @Override
        public void windup(int t) {
            if (t < 5) at = preyOrMiddle();
            if (t == 5) warn(at, 1.7, 17);
            Vec3 back = boss.position().subtract(at).multiply(1, 0, 1);
            boss.swim(boss.at(boss.spot, 5.5).add((back.lengthSqr() < 0.1 ? Vec3.ZERO : back.normalize()).scale(2.5)), 0.3, 16, 0);
            boss.lookAt = at.add(0, 1, 0);
            if (t == 4) boss.say(SoundEvents.RAVAGER_ROAR, 1.5F, 1.3F);
        }

        @Override
        public void active(int t) {
            Vec3 from = boss.at(boss.spot, 4), way = at.add(0, 1, 0).subtract(from);
            Vec3 to = way.length() > 9.5 ? from.add(way.normalize().scale(9.5)) : at.add(0, 1.1, 0);
            if (t == 0) boss.pace(0.8);
            boss.swim(to.y < boss.floor() + 1.1 ? boss.at(to, 1.1) : to, 1.2, 40, 0);
            boss.lookAt = null;
            if (t == 5) boss.say(SoundEvents.IRON_TRAPDOOR_CLOSE, 3F, 0.5F);
            for (LivingEntity e : boss.challengers()) {
                if (bitten || !e.getBoundingBox().intersects(boss.getBoundingBox().inflate(0.5))) continue;
                bitten = boss.strike(e, 11, Smeltcoil.outward(e.position().subtract(boss.position())).scale(1.0).add(0, 0.45, 0));
            }
        }

        @Override
        public void recover(int t) {
            boss.swim(boss.at(boss.spot, 5), 0.42, 20, 0);
        }
    }

    /** In and out of the crust like a needle, each stitch ending where you are. */
    private final class Stitch extends Move {
        private static final int HOP = 30;
        private Vec3 from = Vec3.ZERO, to = Vec3.ZERO;

        Stitch() {
            super("stitch", 16, HOP * 4, 6);
        }

        @Override
        public void windup(int t) {
            Vec3 p = boss.inside(preyOrMiddle());
            Vec3 side = boss.centre().subtract(p).multiply(1, 0, 1);
            from = boss.inside(p.add((side.lengthSqr() < 1 ? new Vec3(1, 0, 0) : side.normalize()).scale(9)));
            boss.swim(boss.at(from, -7), 0.9, 22, 0);
            boss.wake(from, 1 + t / 5, true);
        }

        @Override
        public void active(int t) {
            int k = t % HOP;
            if (k == 0) {
                if (t > 0) from = to;
                to = boss.inside(preyOrMiddle());
                if (to.subtract(from).horizontalDistance() < 6) to = boss.inside(from.add(Smeltcoil.outward(to.subtract(from)).scale(6)));
                boss.say(SoundEvents.TRIDENT_RIPTIDE_2, 2F, 0.6F);
            }
            if (k == 0) warn(to, 2.3, HOP - 4);
            double f = (k + 1.0) / HOP;
            Vec3 next = from.lerp(to, f).add(0, -6 + Math.sin(f * Math.PI) * 13, 0);
            Vec3 d = next.subtract(boss.centre());
            if (d.lengthSqr() > 1.0E-3) boss.heading = d.normalize();
            boss.glide(k < 3 ? boss.centre().lerp(next, 0.5) : next);
        }
    }

    /** Its whole length races round you in a ring that closes. There is a gap behind its tail: take it. */
    private final class Constrict extends Move {
        private double angle;
        private Vec3 at = Vec3.ZERO;

        Constrict() {
            super("constrict", 40, 150, 8);
        }

        private Vec3 ring(double r, double y) {
            return new Vec3(at.x + Math.cos(angle) * r, boss.floor() + y, at.z + Math.sin(angle) * r);
        }

        @Override
        public void start() {
            Vec3 p = boss.inside(preyOrMiddle()).subtract(boss.middle());
            at = boss.middle().add(p.length() > 9 ? p.normalize().scale(9) : p);
            Vec3 d = boss.centre().subtract(at);
            angle = Math.atan2(d.z, d.x);
        }

        @Override
        public void windup(int t) {
            if (t < 22) {
                boss.swim(ring(14, -5), 0.9, 18, 0);
                boss.wake(ring(14, 0), 2, true);
            } else {
                angle += 0.05;
                boss.swim(ring(14, 1.1), 0.8, 20, 0);
            }
        }

        @Override
        public void active(int t) {
            double r = 14 - 8.5 * t / 150.0;
            angle += 0.84 / r;
            Vec3 to = ring(r, 1.0), d = to.subtract(boss.centre());
            if (d.lengthSqr() > 1.0E-3) boss.heading = d.normalize();
            boss.glide(boss.centre().lerp(to, t < 10 ? 0.4 : 0.9));
            if (t % 5 == 0) boss.say(SoundEvents.CHAIN_STEP, 2.5F, 0.6F + t * 0.004F);
            if (t % 2 == 0) boss.burst(streak(), boss.at(boss.centre(), 0.2), 2, 0.3, 0.25);
            for (LivingEntity e : boss.challengers()) {
                if (!boss.touches(e.getBoundingBox())) continue;
                Vec3 in = Smeltcoil.outward(at.subtract(e.position()));
                boss.strike(e, 7, in.scale(0.6).add(0, 0.4, 0));
            }
        }

        @Override
        public void recover(int t) {
            boss.swim(boss.at(at, 9), 0.7, 18, 0);
        }
    }

    private static net.minecraft.core.particles.ParticleOptions streak() {
        return IGoByJake.forlornfossil.ForlornFossil.STREAK.get();
    }

    /** A stretch of the fight is over: it boils over, throwing everyone back. */
    private final class Overheat extends Move {
        private Vec3 at = Vec3.ZERO;

        Overheat() {
            super("overheat", 14, 30, 8);
        }

        @Override
        public void start() {
            at = boss.inside(boss.position());
        }

        @Override
        public void windup(int t) {
            boss.swim(boss.at(at, 6), 0.4, 20, 0);
        }

        @Override
        public void active(int t) {
            boss.swim(boss.at(at, 6).add(Math.sin(t * 0.09) * 6, 1, Math.cos(t * 0.09) * 6), 0.42, 14, 0);
            if (t == 0) {
                boss.roar();
                for (LivingEntity e : boss.challengers()) {
                    Vec3 d = e.position().subtract(at);
                    if (d.horizontalDistance() < 9) boss.strike(e, 4, Smeltcoil.outward(d).scale(1.3).add(0, 0.45, 0));
                }
            }
            if (t % 3 == 0) boss.streaks(boss.centre(), 28, 1.2, 0.5);
            if (t % 5 == 0) boss.burst(ParticleTypes.LAVA, boss.centre(), 14, 1, 0);
        }

        @Override
        public void recover(int t) {
            boss.swim(boss.at(at, 5), 0.2, 12, 0);
        }
    }

    /** Hangs in the air and goes off piece by piece, tail to head. */
    private final class Death extends Move {
        private Vec3 at = Vec3.ZERO;

        Death() {
            super("death", 40, SerpentBody.SEGMENTS * 5, 16);
        }

        @Override
        public void start() {
            at = boss.inside(boss.position());
            boss.roar();
        }

        private void hang(int t) {
            boss.swim(boss.at(at, 9).add(Math.sin(t * 0.055) * 7, 0.6 * Math.sin(t * 0.1), Math.cos(t * 0.055) * 7), 0.38, 12, 0);
        }

        @Override
        public void windup(int t) {
            hang(t);
            if (t % 6 == 0) boss.streaks(boss.centre(), 10, 0.6, 1);
        }

        @Override
        public void active(int t) {
            hang(t);
            if (t % 5 != 0) return;
            Vec3 p = boss.body.at(Math.max(0, SerpentBody.SEGMENTS - 1 - t / 5));
            boss.burst(ParticleTypes.EXPLOSION, p, 2, 0.4, 0);
            boss.burst(ParticleTypes.LAVA, p, 10, 0.4, 0);
            boss.streaks(p, 9, 0.8, 0.8);
            boss.say(SoundEvents.GENERIC_EXPLODE, 1.5F, 1.2F - t * 0.006F);
            boss.shake(false);
        }

        @Override
        public void recover(int t) {
            if (t == 0) boss.roar();
            boss.glide(boss.centre().add(0, -0.25, 0));
            if (t == 15) {
                boss.streaks(boss.centre(), 60, 1.6, 0.8);
                boss.burst(ParticleTypes.EXPLOSION_EMITTER, boss.centre(), 1, 0, 0);
                boss.say(SoundEvents.GENERIC_EXPLODE, 4F, 0.5F);
                boss.end();
            }
        }
    }
}
