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
    final Move rise, launch, circle, bomb, thrash, burrow, stalk, breach, lash, sweep, spurt, snap, sink, stitch, constrict, overheat, death;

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
        lash = new Lash();
        sweep = new Sweep();
        spurt = new Spurt();
        snap = new Snap();
        sink = new Dive("sink", 18);
        stitch = new Stitch();
        constrict = new Constrict();
        overheat = new Overheat();
        death = new Death();
    }

    List<BossMove<?>> all() {
        return List.of(rise, launch, circle, bomb, thrash, burrow, stalk, breach, lash, sweep, spurt, snap, sink, stitch, constrict, overheat, death);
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
            case "thrash" -> lash;
            case "lash" -> burrow;
            case "overheat" -> boss.under() ? stalk : burrow;
            case "burrow" -> {
                boss.dives = 0;
                yield stalk;
            }
            case "stalk" -> breach;
            case "breach" -> boss.choked ? spurt : sweep;
            case "sweep", "spurt" -> {
                LivingEntity e = boss.nearest();
                yield e != null && e.position().subtract(boss.position()).horizontalDistance() < 9 ? snap : sink;
            }
            case "snap" -> sink;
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

        /** Where they will be in so many ticks. */
        Vec3 aheadOrMiddle(double ticks) {
            LivingEntity e = boss.nearest();
            return e == null ? boss.middle() : boss.ahead(e, ticks);
        }

        /**
         * Coming down on somebody who holds up a shield, or a sword that parries: it does not go through. It lands on its face and
         * lies there knotted up. Ask every tick of any dive. True if that was the end of the dive.
         */
        boolean parried() {
            Vec3 c = boss.centre();
            if (boss.under() || c.y > boss.floor() + 4.2 || boss.heading.y > 0.1) return false;
            for (LivingEntity e : boss.challengers()) {
                if (Math.abs(e.getY() - boss.floor()) > 3 || Math.min(e.position().subtract(c).horizontalDistance(), e.position().subtract(boss.spot).horizontalDistance()) > 3.6 || !Smeltcoil.guards(e, c)) continue;
                e.level().broadcastEntityEvent(e, (byte) 29);
                Vec3 off = Smeltcoil.outward(e.position().subtract(c));
                IGoByJake.forlornfossil.entity.Harm.shove(e, off.scale(0.7).add(0, 0.3, 0));
                boss.spot = boss.inside(boss.at(c, 0));
                boss.say(SoundEvents.ANVIL_LAND, 3F, 0.5F);
                boss.say(SoundEvents.SHIELD_BLOCK, 3F, 0.6F);
                boss.shake(true);
                boss.burst(ParticleTypes.CRIT, e.getEyePosition(), 24, 0.6, 0.5);
                boss.streaks(boss.at(boss.spot, 0.6), 32, 1.0, 0.15);
                boss.startMove(thrash);
                return true;
            }
            return false;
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
            super("circle", 10, 128, 3);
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
            Vec3 p = (t / every % 2 == 0 || k >= 20 ? preyOrMiddle() : aheadOrMiddle(16)).add(0, 0.6, 0);         // at you, then where you are going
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
     * somebody meets it with a shield: then it lands on its face instead.
     */
    private final class Bomb extends Move {
        private boolean through;

        Bomb() {
            super("bomb", 36, 70, 1);
        }

        @Override
        public void start() {
            through = false;
        }

        @Override
        public void windup(int t) {
            Vec3 p = boss.inside(aheadOrMiddle(12));
            if (t < 18) boss.spot = t == 0 ? p : boss.spot.lerp(p, 0.35);
            boss.swim(boss.spot.add(boss.centre().subtract(boss.spot).multiply(1, 0, 1).normalize().scale(5)).add(0, 15, 0), 0.62, 13, 0);
            boss.lookAt = boss.spot;
            if (t == 18) {
                warn(boss.spot, 3.6, 28);
                Vec3 to = boss.at(boss.spot, 0.3);
                IGoByJake.forlornfossil.entity.Ray.cast(boss, () -> !boss.doing("bomb") || through ? null : new Vec3[]{boss.centre(), to}, 0.7, 60, 0, 0xFF3A20, 0).through();
                boss.say(SoundEvents.TRIDENT_RIPTIDE_3, 3F, 0.5F);
                boss.say(SoundEvents.IRON_TRAPDOOR_OPEN, 4F, 0.5F);
            }
            if (t > 18 && t % 2 == 0) boss.burst(ParticleTypes.FLAME, boss.centre().add(boss.getLookAngle().scale(1.4)), 5, 0.4, 0.03);       // the open mouth
        }

        @Override
        public void active(int t) {
            boss.lookAt = null;
            if (!through && parried()) return;
            Vec3 end = boss.at(boss.spot, 1.0);
            if (through) {
                if (boss.swim(boss.at(boss.spot, -9), 1.1, 30, 0) < 2 || boss.centre().y < boss.floor() - 6) boss.nextStage();
                return;
            }
            if (boss.swim(end, Math.min(1.7, 0.7 + t * 0.09), 30, 0) < 2.2 || boss.centre().y < boss.floor() + 1.2) {
                boss.drill(boss.spot, 2.6, true);
                boss.say(SoundEvents.GENERIC_EXPLODE, 3F, 0.6F);
                boss.shake(true);
                boss.burst(Smeltcoil.stone(), end, 120, 2, 0.4);
                boss.streaks(boss.at(boss.spot, 0.3), 32, 1.0, 0.15);
                for (LivingEntity e : boss.challengers()) {
                    Vec3 d = e.position().subtract(boss.spot);
                    if (d.horizontalDistance() < 4 && Math.abs(d.y) < 3) boss.strike(e, 12, Smeltcoil.outward(d).scale(1.0).add(0, 0.5, 0));
                }
                through = true;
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

    /** Rears up and goes through the crust head first where they are about to be, the whole length of it following through the one hole. */
    private final class Dive extends Move {
        private Vec3 over = Vec3.ZERO;

        Dive(String id, int windup) {
            super(id, windup, 60, 6);
        }

        @Override
        public void start() {
            Vec3 to = aheadOrMiddle(length(Stage.WINDUP) + 6).subtract(boss.position()).multiply(1, 0, 1);
            double far = Mth.clamp(to.length(), 4, 15);                 // not into its own neck, and no further than it can reach from here
            over = boss.inside(boss.position().add((to.lengthSqr() < 0.5 ? Smeltcoil.outward(boss.heading) : to.normalize()).scale(far)));
            boss.spot = over;
        }

        @Override
        public void windup(int t) {
            boss.swim(boss.at(boss.position().lerp(over, 0.1), 7), 0.4, 14, 0);
            boss.lookAt = over;
            if (t == 0) warn(over, 2.5, length(Stage.WINDUP) + 14);
        }

        @Override
        public void active(int t) {
            boss.lookAt = null;
            if (parried()) return;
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
            if (t > 22 && boss.centre().subtract(p).horizontalDistance() < 1.8 || t >= 188) {
                boss.spot = p;
                boss.startMove(breach);
            }
        }
    }

    /** The bite: the spot is fixed, it boils, and up it comes. */
    private final class Breach extends Move {
        Breach() {
            super("breach", 22, 30, 1);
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
            boolean was = boss.under();
            boss.swim(boss.at(boss.spot, boss.choked ? 8 : 2), boss.choked ? 1.05 : 0.8, 20, 0);
            if (was && !boss.under() && boss.phaseIndex() >= 1) spit();
            if (boss.centre().y > boss.floor() + (boss.choked ? 4.4 : 0.9)) boss.nextStage();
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
            if (boss.choked) boss.swim(boss.at(boss.spot, 4.6), 0.2, 12, 0);
            else boss.glide(boss.centre().add(0, 0.05, 0));
        }
    }

    /** Its head goes round low like the end of a whip. It hurts nobody; it sends everyone near it flying. */
    private final class Lash extends Move {
        private Vec3 at = Vec3.ZERO;
        private double angle;
        private final java.util.Set<LivingEntity> gone = new java.util.HashSet<>();

        Lash() {
            super("lash", 7, 13, 5);
        }

        @Override
        public void start() {
            gone.clear();
            at = boss.inside(boss.position());
            Vec3 d = preyOrMiddle().subtract(at);
            angle = Math.atan2(d.z, d.x) - 1.9;
            boss.say(SoundEvents.CHAIN_FALL, 3F, 0.5F);
        }

        private Vec3 end(double r, double y) {
            return boss.at(at.add(Math.cos(angle) * r, 0, Math.sin(angle) * r), y);
        }

        @Override
        public void windup(int t) {
            Vec3 to = end(3, 3.4);
            boss.heading = Smeltcoil.turned(boss.heading, to.subtract(at), 24);
            boss.glide(boss.centre().lerp(to, 0.3));
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.say(SoundEvents.TRIDENT_RIPTIDE_1, 3F, 0.6F);
                boss.burst(ParticleTypes.SWEEP_ATTACK, boss.at(at, 1), 6, 2.5, 0);
            }
            angle += 0.5;
            Vec3 to = end(4.6, 1.5);
            boss.heading = new Vec3(-Math.sin(angle), 0, Math.cos(angle));
            boss.glide(boss.centre().lerp(to, 0.7));
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(at);
                if (gone.contains(e) || d.horizontalDistance() > 8 || d.y > 5) continue;
                if (t < 12 && Math.abs(Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(d.z, d.x) - angle))) > 45) continue;
                gone.add(e);
                boss.shove(e, Smeltcoil.outward(d).scale(1.55).add(0, 0.5, 0));
            }
        }

        @Override
        public void recover(int t) {
            boss.swim(boss.at(at, 6), 0.4, 24, 0);
        }
    }

    /**
     * Only its head is out, pointing straight up, and it aims at nobody. Its jaws open, and over them something forms, glows and grows.
     * Then three beams at once, a third of a circle apart, low over the floor, and all three go round together: jump. The ball they come
     * out of can be struck from the moment it is there until the last beam is out. That goes off in its face, and it never dares
     * it again: from then on it comes up differently.
     */
    private final class Sweep extends Move {
        static final int OPENS = 12, GROWN = OPENS + 30, WARNS = 16, BURNS = 40;
        private static final double TURN = Math.toRadians(135), LOW = 0.6;
        private double from, angle;
        private int way = 1;

        Sweep() {
            super("sweep", GROWN + WARNS, BURNS, 8);
        }

        @Override
        public void start() {
            boss.spot = boss.inside(boss.position());
            way = boss.getRandom().nextBoolean() ? 1 : -1;
            from = angle = boss.getRandom().nextDouble() * Math.PI * 2;
            boss.lookAt = null;
        }

        private void stands(int t, boolean firing) {
            boss.heading = Smeltcoil.turned(boss.heading, new Vec3(0, 1, 0), 22);
            boss.pace(0.1);
            boss.glide(boss.centre().lerp(boss.at(boss.spot, -0.55 + 0.06 * Math.sin(t * (firing ? 1.9 : 0.25))), 0.22));
        }

        private Vec3 end(int k) {
            double a = angle + k * Math.PI * 2 / 3;
            return boss.at(boss.spot.add(Math.cos(a) * 28, 0, Math.sin(a) * 28), LOW);
        }

        @Override
        public void windup(int t) {
            stands(t, false);
            if (t == 2) boss.say(SoundEvents.IRON_TRAPDOOR_OPEN, 4F, 0.5F);
            if (t < OPENS) return;
            Vec3 at = boss.orb();
            double big = boss.orbSize(0);
            if (t == OPENS) boss.say(SoundEvents.BEACON_ACTIVATE, 4F, 0.8F);
            if (t % 6 == 0) boss.say(SoundEvents.BEACON_POWER_SELECT, 1.6F, (float) (0.6 + big));
            if (t < GROWN && boss.level() instanceof net.minecraft.server.level.ServerLevel l) for (int i = 0; i < 4; i++) {
                Vec3 o = new Vec3(boss.getRandom().nextGaussian(), Math.abs(boss.getRandom().nextGaussian()), boss.getRandom().nextGaussian()).normalize().scale(3);
                l.sendParticles(new IGoByJake.forlornfossil.entity.Mote(0xFF9A40, 2.6F, 10, IGoByJake.forlornfossil.entity.Mote.EMBER), at.x + o.x, at.y + o.y, at.z + o.z, 0, -o.x, -o.y, -o.z, 0.11);
            }
            if (t == GROWN) {                                       // here they will start, and this way they will go
                boss.say(SoundEvents.WARDEN_SONIC_CHARGE, 4F, 1.5F);
                for (int k = 0; k < 3; k++) {
                    int n = k;
                    double a = from + k * Math.PI * 2 / 3 + way * 0.32;
                    IGoByJake.forlornfossil.entity.Ray.cast(boss, () -> !boss.doing("sweep") || boss.stage() == Stage.RECOVER ? null : new Vec3[]{boss.orb(), end(n)}, 0.55, WARNS, BURNS, 0xFF3A14, 0).and(0xFFC24A).through();
                    IGoByJake.forlornfossil.entity.Field.fan(boss, boss.at(boss.spot, 0), new Vec3(Math.cos(a), 0, Math.sin(a)), 18, 26, WARNS);
                }
            }
            if (boss.popped()) boss.chokes();
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.say(SoundEvents.WARDEN_SONIC_BOOM, 4F, 1.4F);
                boss.shake(false);
            }
            stands(t, true);
            double was = angle, p = (t + 1) / (double) BURNS;
            angle = from + way * TURN * (p * 0.75 + p * p * 0.25);         // gathers a little as it goes
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(boss.spot);
                double far = d.horizontalDistance(), wide = Math.toDegrees(Math.atan2(0.45, Math.max(1, far)));
                if (far > 28 || e.getY() > boss.floor() + 0.75 || e.getY() < boss.floor() - 1.2) continue;
                for (int k = 0; k < 3; k++) {
                    double off = Math.atan2(d.z, d.x) - k * Math.PI * 2 / 3;
                    double past = Mth.wrapDegrees(Math.toDegrees(off - was)) * way, ahead = Mth.wrapDegrees(Math.toDegrees(off - angle)) * way;
                    if (past < -wide || ahead > wide || past > 60) continue;
                    if (boss.strike(e, 10, Smeltcoil.outward(d).scale(0.7).add(0, 0.35, 0))) e.setSecondsOnFire(2);
                }
            }
            for (int k = 0; k < 3; k++) boss.burst(new IGoByJake.forlornfossil.entity.Mote(0xFFC05A, 2.6F, 12, IGoByJake.forlornfossil.entity.Mote.EMBER), boss.spot.lerp(end(k), 0.15 + boss.getRandom().nextDouble() * 0.6).add(0, 0.2, 0), 2, 0.2, 0.05);
            if (boss.popped()) boss.chokes();
        }

        @Override
        public void recover(int t) {
            stands(t, false);
        }
    }

    /** Once what it charges has gone off in its face: up it comes, everyone near is thrown back, and it spits a quick beam at one of them. No ball, no turning. */
    private final class Spurt extends Move {
        private static final int EACH = 24, LOCKS = 11, FIRES = 15;
        private Vec3 aim = Vec3.ZERO;

        Spurt() {
            super("spurt", 9, EACH * 3, 6);
        }

        private int shots() {
            return 1 + boss.phaseIndex();
        }

        private void sways(int t) {
            boss.swim(boss.at(boss.spot, 4.6).add(Math.sin(t * 0.13) * 1.6, 0, Math.cos(t * 0.13) * 1.6), 0.2, 12, 0);
        }

        @Override
        public void windup(int t) {
            sways(t);
            if (t != 0) return;
            boss.say(SoundEvents.RAVAGER_ROAR, 3F, 0.7F);
            boss.streaks(boss.at(boss.spot, 0.4), 30, 1.1, 0.12);
            boss.burst(new IGoByJake.forlornfossil.entity.Mote(0x4A4450, 4F, 16, IGoByJake.forlornfossil.entity.Mote.PUFF), boss.at(boss.spot, 0.5), 30, 1.6, 0.25);
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(boss.spot);
                if (d.horizontalDistance() < 7 && Math.abs(d.y) < 5) boss.shove(e, Smeltcoil.outward(d).scale(1.5).add(0, 0.5, 0));
            }
        }

        @Override
        public void active(int t) {
            int k = t % EACH;
            sways(t + 9);
            if (k <= LOCKS) aim = k == 0 ? preyOrMiddle() : (t / EACH % 2 == 1 ? aheadOrMiddle(FIRES - k) : preyOrMiddle());
            Vec3 at = aim.add(0, 0.7, 0);
            boss.lookAt = at;
            if (k == 2) boss.say(SoundEvents.CROSSBOW_LOADING_END, 3F, 0.6F);
            if (k >= 2 && k < FIRES) boss.beam(Smeltcoil.AIMING, at);
            else if (k >= FIRES && k < FIRES + 6) {
                if (k == FIRES) boss.say(SoundEvents.WARDEN_SONIC_BOOM, 3F, 1.7F);
                boss.beam(Smeltcoil.FIRING, boss.at(aim, 0));
                boss.scorch(9);
            } else boss.beam(Smeltcoil.NO_BEAM, null);
            if (t >= shots() * EACH - 1) boss.nextStage();
        }

        @Override
        public void recover(int t) {
            boss.beam(Smeltcoil.NO_BEAM, null);
            sways(t);
        }
    }

    /** Draws back, then its three jaws close where you were standing. */
    private final class Snap extends Move {
        private Vec3 at = Vec3.ZERO;
        private boolean bitten;

        Snap() {
            super("snap", 14, 11, 8);
        }

        @Override
        public void start() {
            bitten = false;
        }

        @Override
        public void windup(int t) {
            if (t < 5) at = preyOrMiddle();
            if (t == 5) warn(at, 1.7, 13);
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
                to = boss.inside(t / HOP % 2 == 0 ? preyOrMiddle() : aheadOrMiddle(HOP * 0.7));
                boss.spot = to;
                if (to.subtract(from).horizontalDistance() < 6) to = boss.inside(from.add(Smeltcoil.outward(to.subtract(from)).scale(6)));
                boss.say(SoundEvents.TRIDENT_RIPTIDE_2, 2F, 0.6F);
            }
            if (k == 0) warn(to, 2.3, HOP - 4);
            double f = (k + 1.0) / HOP;
            Vec3 bulge = Smeltcoil.outward(to.subtract(from)).cross(new Vec3(0, 1, 0)).scale(3.2 * Math.sin(f * Math.PI));       // to its right, so that on the way back it goes past itself
            Vec3 next = from.lerp(to, f).add(bulge).add(0, -6 + Math.sin(f * Math.PI) * 13, 0);
            Vec3 d = next.subtract(boss.centre());
            if (d.lengthSqr() > 1.0E-3) boss.heading = d.normalize();
            boss.glide(k < 3 ? boss.centre().lerp(next, 0.5) : next);
            if (k > HOP / 2) parried();
        }
    }

    /** Its whole length races round you in a ring that closes. There is a gap behind its tail: take it. */
    private final class Constrict extends Move {
        private double angle;
        private Vec3 at = Vec3.ZERO;

        Constrict() {
            super("constrict", 34, 130, 6);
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
            double r = 14 - 8.5 * t / 130.0;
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
