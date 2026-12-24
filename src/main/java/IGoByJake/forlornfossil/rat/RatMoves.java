package IGoByJake.forlornfossil.rat;

import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.entity.GroundSpike;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** Everything the Rat King does, and how he picks. Who still rides on him decides what he can do. */
final class RatMoves {
    private final RatKing boss;
    final Move wake, leap, rake, charge, furrow, snapside, shriek, scatter, gnaw, scream, lash, snare, ambush, crosscut, cuff, hurl, pulse, bloom, shed, sniff, eat, death;
    private int scattered = -1000;

    RatMoves(RatKing boss) {
        this.boss = boss;
        wake = new Wake();
        leap = new Leap();
        rake = new Rake();
        charge = new Charge();
        furrow = new Furrow();
        snare = new Snare();
        ambush = new Ambush();
        snapside = new SnapSide();
        shriek = new Shriek();
        scatter = new Scatter();
        gnaw = new Gnaw();
        scream = new Scream();
        lash = new Lash();
        sniff = new Sniff();
        eat = new Eat();
        crosscut = new Crosscut();
        cuff = new Cuff();
        hurl = new Hurl();
        pulse = new Pulse();
        bloom = new Bloom();
        shed = new Shed();
        death = new Death();
    }

    List<BossMove<?>> all() {
        return List.of(wake, leap, rake, charge, furrow, snapside, shriek, scatter, gnaw, scream, lash, snare, ambush, crosscut, cuff, hurl, pulse, bloom, shed, sniff, eat, death);
    }

    @Nullable
    BossMove<?> next() {
        LivingEntity e = boss.nearest();
        if (e == null) return null;
        int phase = boss.phaseIndex(), loose = boss.kin().size();
        double far = e.position().subtract(boss.position()).horizontalDistance();
        float gap = boss.gap(e.position());
        boolean before = Math.abs(gap) < 50, legs = boss.has(Hide.HAUNCHES), shoulders = boss.has(Hide.SHOULDERS);
        List<BossMove<?>> can = new ArrayList<>();
        add(can, rake, far < 6.2 && before ? 7 : far < 10 ? 3 : 0);
        add(can, snare, far > 5 && far < 13 && Math.abs(gap) < 75 ? 7 : 0);
        add(can, ambush, far > 6 ? 5 + phase : 2);
        add(can, snapside, far < 4.6 && !before && boss.has(gap < 0 ? Hide.LEFT : Hide.RIGHT) ? 8 : 0);
        add(can, leap, legs && far > 5 && far < 16 ? 5 : 0);
        add(can, charge, shoulders && far > 6 ? 4 : 0);
        add(can, crosscut, phase == 2 || phase == 1 && !shoulders ? 5 : 0);
        add(can, furrow, far < 14 && before ? legs ? 3 : 6 : 0);
        add(can, shriek, boss.has(Hide.MANE) && (boss.echoes() > 0 || loose > 3) ? 5 : 0);
        add(can, scatter, phase >= 1 && boss.worn() >= 4 && boss.tickCount - scattered > 600 ? 9 : 0);
        add(can, gnaw, phase >= 1 && boss.echoes() > 0 && boss.worn() <= 6 ? 7 : 0);
        add(can, scream, phase >= 1 && far > 4 ? phase == 2 ? 6 : 3 : 0);
        add(can, hurl, boss.worn() >= 4 && far > 4 ? 5 : 0);
        add(can, pulse, far > 3 ? 4 + phase : 0);
        add(can, bloom, far < 8 ? 5 : 0);
        add(can, lash, Math.abs(gap) > 70 && far < 6.5 ? 9 : 0);
        return can.isEmpty() ? null : can.get(boss.getRandom().nextInt(can.size()));
    }

    private void add(List<BossMove<?>> to, BossMove<?> move, int times) {
        times *= 2.5 * boss.fresh(move.id);
        for (int i = 0; i < times; i++) to.add(move);
    }

    /** What he has just done here, the sculk does once more: the same place, a moment later, and nobody to be seen. */
    private void again(Vec3 at, double wide, int ticks, float damage) {
        Vec3 spot = new Vec3(at.x, boss.ground(at.x, at.z, boss.middle().y), at.z);
        IGoByJake.forlornfossil.entity.Field.warn(boss, spot, wide, ticks).ends(() -> {
            if (boss.dying() || boss.friend()) return;
            boss.level().playSound(null, spot.x, spot.y, spot.z, SoundEvents.WARDEN_SONIC_BOOM, boss.getSoundSource(), 1.6F, 1.5F);
            boss.burst(ParticleTypes.SONIC_BOOM, spot.add(0, 1, 0), 1, 0, 0);
            boss.echo(spot.add(0, 0.4, 0), 34, wide * 0.2, 0.3);
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(spot);
                if (d.horizontalDistance() < wide && Math.abs(d.y) < 2.5) boss.strike(e, damage, (d.horizontalDistance() < 0.1 ? boss.forward() : d.multiply(1, 0, 1).normalize()).scale(0.7).add(0, 0.5, 0));
            }
        });
        boss.level().playSound(null, spot.x, spot.y, spot.z, SoundEvents.SCULK_CLICKING, boss.getSoundSource(), 3F, 0.6F);
    }

    /**
     * What a rat king is, is tails. He has one of them out along the ground at you, all of them knotted into one; whoever is in its
     * way is wound in, right up to his teeth, and he does not have to run.
     */
    private final class Snare extends Move {
        private static final double REACH = 12.5;
        private Vec3 way = Vec3.ZERO;
        private boolean caught;

        Snare() {
            super("snare", 20, 14, 5);
        }

        @Override
        public void start() {
            super.start();
            caught = false;
        }

        @Override
        public void windup(int t) {
            if (t < 7) boss.turnTo(boss.preyAhead(10), 14);
            if (t == 2) boss.say(SoundEvents.WARDEN_LISTENING_ANGRY, 3F, 1.3F);
            if (t == 7) {
                way = boss.forward();
                lane(boss.position().add(way.scale(1.8)), way, REACH - 1, 1.8, 13, 3);
                boss.say(SoundEvents.SCULK_CLICKING, 3F, 0.5F);
            }
            if (t > 7) boss.turnTo(boss.position().add(way.scale(5)), 14);
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.say(SoundEvents.WARDEN_TENDRIL_CLICKS, 4F, 0.6F);
                boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 2.5F, 0.4F);
            }
            double out = REACH * (t < 5 ? (t + 1) / 5.0 : Math.max(0, 1 - (t - 5) / 8.0));
            Vec3 from = boss.position().add(way.scale(1.2)).add(0, 0.35, 0);
            for (double d = 0; d < out; d += 0.45) {
                double sway = 0.3 * Math.sin(d * 1.7 + t * 0.9);
                boss.burst(new IGoByJake.forlornfossil.entity.Mote((int) (d * 2.2) % 4 == 0 ? 0x29DFEB : 0x0D3B40, 3.4F, 3), from.add(way.scale(d)).add(way.z * sway, 0.12 * Math.sin(d * 3), -way.x * sway), 1, 0.03, 0);
            }
            if (caught || t > 8) return;
            for (LivingEntity e : boss.challengers()) {
                Vec3 to = e.position().subtract(from);
                double along = to.x * way.x + to.z * way.z;
                if (along < 0 || along > out + 0.6 || to.y > 0.8 || to.y < -1.6 || to.multiply(1, 0, 1).subtract(way.scale(along)).length() > 1.2) continue;
                if (!boss.strike(e, 3, Vec3.ZERO)) continue;
                caught = true;
                boss.sends(e, boss.position().add(way.scale(3.2)), 0.34);
                boss.say(SoundEvents.WARDEN_ATTACK_IMPACT, 3F, 1.2F);
            }
        }

        @Override
        public void recover(int t) {
            if (caught) boss.startMove(rake);
        }
    }

    /**
     * Sinks into the sculk where he stands, all of him, and it runs: a patch of it goes for you along the ground, throws up two or
     * three false ones on its way, and where it stops he comes up out of it again, teeth first.
     */
    private final class Ambush extends Move {
        private Vec3 from = Vec3.ZERO, at = Vec3.ZERO;
        private final List<Vec3> shams = new ArrayList<>();

        Ambush() {
            super("ambush", 12, 58, 8);
        }

        @Override
        public void start() {
            super.start();
            shams.clear();
        }

        @Override
        public void windup(int t) {
            if (t == 0) {
                boss.say(SoundEvents.SCULK_BLOCK_CHARGE, 4F, 0.5F);
                boss.say(SoundEvents.WARDEN_DIG, 2F, 1.2F);
            }
            boss.echo(boss.position().add(0, 0.2, 0), 10, 0.25, 0.05);
            boss.burst(boss.soil(), boss.position().add(0, 0.1, 0), 12, 1.1, 0.1);
        }

        @Override
        public void active(int t) {
            boss.held = true;
            boss.noPhysics = true;
            boss.setNoGravity(true);
            boss.setDeltaMovement(Vec3.ZERO);
            double y = boss.middle().y;
            if (t == 0) from = at = boss.position();
            if (t < 36) {                                          // under it all
                Vec3 to = (t < 22 ? prey() : boss.preyAhead(12)).subtract(at).multiply(1, 0, 1);
                double pace = Math.min(to.length(), 0.5 + 0.04 * boss.phaseIndex());
                if (to.length() > 0.1) at = boss.inside(at.add(to.normalize().scale(pace)), 1);
                boss.setPos(at.x, y - 4, at.z);
                Vec3 top = new Vec3(at.x, boss.ground(at.x, at.z, y), at.z);
                boss.echo(top.add(0, 0.1, 0), 9, 0.18, 0.05);
                boss.burst(boss.soil(), top.add(0, 0.15, 0), 9, 0.7, 0.08);
                if (t % 5 == 0) boss.say(SoundEvents.SCULK_BLOCK_SPREAD, 4F, 0.5F + t * 0.02F);
                if (t % 9 == 4 && shams.size() < 1 + boss.phaseIndex()) shams.add(boss.inside(at.add(Gait.forward(boss.getRandom().nextInt(360)).scale(4 + boss.getRandom().nextDouble() * 3)), 1));
                return;
            }
            if (t == 36) {
                at = boss.inside(boss.preyAhead(9), 1);
                warn(at, 2.8, 15);
                for (Vec3 s : shams) again(s, 2, 15, 6);            // these are only sound
                boss.say(SoundEvents.WARDEN_AGITATED, 4F, 0.9F);
                boss.face((float) Gait.yawOf(prey().subtract(from)));
            }
            double p = Math.max(0, (t - 46) / 7.0);
            boss.setPos(at.x, p <= 0 ? y - 4 : boss.ground(at.x, at.z, y) - 3 * Math.max(0, 1 - p * 1.6) + 1.5 * Math.max(0, Math.sin(Math.min(1, p) * Math.PI)), at.z);
            if (t == 50) {
                boss.say(SoundEvents.WARDEN_EMERGE, 1.4F, 1.6F);
                boss.say(SoundEvents.WARDEN_ROAR, 2.4F, 1.4F);
                boss.shake(true);
                boss.burst(boss.soil(), at.add(0, 0.4, 0), 90, 1.4, 0.35);
                boss.echo(at.add(0, 0.5, 0), 50, 0.6, 0.5);
                for (LivingEntity e : boss.challengers()) {
                    Vec3 d = e.position().subtract(at);
                    if (d.horizontalDistance() < 3 && d.y < 3) boss.strike(e, 10, (d.horizontalDistance() < 0.1 ? boss.forward() : d.multiply(1, 0, 1).normalize()).scale(0.7).add(0, 0.75, 0));
                }
            }
        }

        @Override
        public void stop() {
            boss.stopFlying();
            boss.noPhysics = false;
            if (boss.getY() < boss.middle().y - 0.5) boss.setPos(boss.getX(), boss.middle().y + 0.1, boss.getZ());
        }
    }

    abstract class Move extends BossMove<RatKing> {
        Move(String id, int windup, int active, int recover) {
            super(RatMoves.this.boss, id, windup, active, recover);
        }

        @Override
        public void start() {
            boss.pain = 0;
        }

        @Override
        public int rest() {
            return 7 - 2 * boss.phaseIndex();
        }

        Vec3 prey() {
            return boss.prey();
        }

        void warn(Vec3 at, double radius, int ticks) {
            IGoByJake.forlornfossil.entity.Field.warn(boss, new Vec3(at.x, boss.ground(at.x, at.z, boss.middle().y), at.z), radius, ticks);
        }

        /** A strip along the way it will come; it is off when the strip is full. */
        void lane(Vec3 from, Vec3 way, double far, double wide, int ticks, double speed) {
            Vec3 a = new Vec3(from.x, boss.ground(from.x, from.z, boss.middle().y), from.z);
            IGoByJake.forlornfossil.entity.Field.lane(boss, a, a.add(way.multiply(1, 0, 1).normalize().scale(far)), wide, ticks, speed);
        }

        /** Hits everyone in front of its shoulders within reach. True if a raised shield met it. */
        boolean cut(double reach, double cone, float damage, double push) {
            Vec3 from = boss.gait.now.chest;
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(from).multiply(1, 0, 1);
                double far = d.length();
                if (far > reach || Math.abs(e.getY() - boss.getY()) > 3 || far > 1 && d.scale(1 / far).dot(boss.forward()) < cone) continue;
                if (RatKing.guards(e, from)) return true;
                boss.strike(e, damage, d.scale(push / Math.max(0.5, far)).add(0, 0.35, 0));
            }
            return false;
        }

        /** Teeth on shield: he is thrown back off it, and the rats nearest lose their hold. He does not stop for it. */
        void clash() {
            boss.say(SoundEvents.WARDEN_ATTACK_IMPACT, 3F, 0.6F);
            boss.say(SoundEvents.SHIELD_BLOCK, 2F, 0.5F);
            boss.burst(ParticleTypes.CRIT, boss.gait.now.head.add(boss.gait.now.headWay), 40, 0.5, 0.5);
            boss.loosenNear(boss.gait.now.head, 2, 0.5);
            boss.endMove();
            boss.dash(boss.forward().scale(-0.9));
        }

        @Override
        public void stop() {
            boss.stopFlying();
        }
    }

    /** The heap stirs, eyes light in it one after another, he stands and shrieks. */
    private final class Wake extends Move {
        Wake() {
            super("wake", 46, 40, 12);
        }

        @Override
        public void windup(int t) {
            boss.lookAt = t > 26 ? prey() : null;
            if (t % 9 == 0) boss.say(SoundEvents.WARDEN_SNIFF, 2F, 0.45F + t * 0.004F);
            if (t % 6 == 0) boss.burst(boss.soil(), boss.position().add(0, 0.3, 0), 10, 1.3, 0.05);
        }

        @Override
        public void active(int t) {
            boss.lookAt = prey();
            if (t == 4) boss.shriek(1);
            if (t > 4 && t < 34 && t % 4 == 0) {
                boss.echo(boss.gait.now.head.add(0, 0.6, 0), 18, 0.9, 0.9);
                if (t % 8 == 0) boss.echo(boss.position().add(0, 0.3, 0), 22, 0.8, 0.05);
            }
        }
    }

    /** Coils, then clears the ground between in one bound. */
    private final class Leap extends Move {
        private Vec3 from = Vec3.ZERO, to = Vec3.ZERO;

        Leap() {
            super("leap", 22, 14, 18);
        }

        @Override
        public void windup(int t) {
            if (t < 9) {
                Vec3 d = prey().subtract(boss.position()).multiply(1, 0, 1);
                double far = Math.min(14, d.length());
                boss.aim(boss.inside(boss.position().add(d.normalize().scale(Math.max(3, far - 0.6))), 1));
            }
            boss.turnTo(boss.aim(), 9);
            boss.lookAt = boss.aim();
            if (t == 9) warn(boss.aim(), 2.9, 27);
            if (t == 4) boss.say(SoundEvents.WARDEN_SNIFF, 2.5F, 0.5F);
        }

        @Override
        public void active(int t) {
            boss.held = true;
            if (t == 0) {
                from = boss.position();
                to = boss.aim();
                boss.setNoGravity(true);
                boss.noPhysics = true;
                boss.say(SoundEvents.WARDEN_ATTACK_IMPACT, 2.5F, 0.7F);
                boss.burst(boss.soil(), from, 40, 0.8, 0.2);
            }
            double f = (t + 1) / 14.0;
            Vec3 next = from.lerp(to, f).add(0, Math.sin(f * Math.PI) * 2.6, 0);
            boss.setDeltaMovement(next.subtract(boss.position()));
        }

        @Override
        public void recover(int t) {
            if (t == 0) {
                boss.stopFlying();
                boss.setDeltaMovement(Vec3.ZERO);
                boss.crush();
                boss.burst(boss.soil(), boss.position(), 70, 1.6, 0.25);
                boss.say(SoundEvents.SCULK_CATALYST_BREAK, 4F, 0.5F);
                boss.shake(true);
                for (LivingEntity e : boss.challengers()) {
                    Vec3 d = e.position().subtract(boss.gait.now.chest).multiply(1, 0, 1);
                    if (d.length() < 2.9 && Math.abs(e.getY() - boss.getY()) < 2.5) boss.strike(e, 9, d.normalize().scale(0.9).add(0, 0.45, 0));
                }
                again(boss.position(), 3, 20, 7);
                boss.dash(boss.forward().scale(0.42));                      // slides on past
            }
            boss.lookAt = prey();
        }
    }

    /** Both claws, one way and then the other. A shield held up to it stops it dead. */
    private final class Rake extends Move {
        Rake() {
            super("rake", 44, 24, 14);
        }

        /** Runs up to them first; the cut starts once they are in reach, or not at all. */
        @Override
        public void windup(int t) {
            Vec3 at = prey();
            double far = at.subtract(boss.position()).horizontalDistance();
            if (far > 4.6) boss.run(at, 0.5, 9);
            else boss.turnTo(at, 8);
            boss.lookAt = at;
            if (t == 2) boss.say(SoundEvents.WARDEN_SNIFF, 2.5F, 0.75F);
            if (t >= 14 && far < 5.4 && Math.abs(boss.gap(at)) < 40) boss.nextStage();
            else if (t == 43 && far > 7) boss.endMove();
        }

        @Override
        public void active(int t) {
            if (t == 0) warn(boss.position().add(boss.forward().scale(3.4)), 1.8, RatPoses.CUT_TWO);
            if (t < RatPoses.CUT_TWO - 4) boss.turnTo(prey(), 3);
            if (t == 1 || t == RatPoses.CUT_TWO - 3) {
                boss.dash(boss.forward().scale(0.36));
                boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 2F, 0.45F);
            }
            if (t != RatPoses.CUT_ONE && t != RatPoses.CUT_TWO) return;
            boss.burst(ParticleTypes.SWEEP_ATTACK, boss.gait.now.head.add(boss.forward().scale(1.4)), 3, 0.7, 0);
            if (t == RatPoses.CUT_TWO) again(boss.position().add(boss.forward().scale(3.2)), 2.4, 18, 6);
            if (cut(4.8, 0.25, 8, 0.7)) clash();
        }
    }

    /** Head down and through. He cannot turn sharply at a gallop: put a hoard between you. */
    private final class Charge extends Move {
        private Vec3 to = Vec3.ZERO;

        Charge() {
            super("charge", 26, 80, 14);
        }

        @Override
        public void windup(int t) {
            if (t < 12) boss.turnTo(prey(), 9);
            else if (t > 12) boss.turnTo(to, 9);
            if (t % 8 == 4) {
                boss.say(SoundEvents.SCULK_BLOCK_STEP, 2F, 0.5F);
                boss.burst(boss.soil(), boss.gait.now.foot[(t / 8) % 2], 14, 0.3, 0.15);
            }
            if (t == 12) {
                Vec3 d = prey().subtract(boss.position()).multiply(1, 0, 1).normalize();
                to = boss.position().add(d.scale(26));               // that way, and no other
                lane(boss.position().add(d.scale(2)), d, Math.min(22, prey().distanceTo(boss.position()) + 6), 2, 14, 0.62);
            }
            if (t == 2) boss.say(SoundEvents.WARDEN_SNIFF, 3F, 0.4F);
        }

        @Override
        public void active(int t) {
            boss.run(to, 0.68, 3);
            BlockPos hoard = boss.hoardAhead(2.1);
            if (hoard != null && boss.pace() > 0.25) {
                boss.smash(hoard);                               // straight through it, and what was in it flies on ahead
                boss.loosenNear(boss.gait.now.chest, 1, 0.6);
                for (int i = -2; i <= 2; i++) {
                    Vec3 way = boss.forward().yRot(i * 0.32F);
                    for (int k = 0; k < 4; k++) GroundSpike.raise(boss, GroundSpike.SCULK, boss.gait.now.head.add(way.scale(2.5 + k * 1.5)), way, 6 + k * 2, 1.1F);
                }
            }
            AABB front = AABB.ofSize(boss.gait.now.head.add(boss.forward().scale(0.3)).add(0, -0.4, 0), 2, 2.4, 2);
            for (LivingEntity e : boss.challengers()) if (front.intersects(e.getBoundingBox())) boss.strike(e, 10, boss.forward().scale(1.1).add(0, 0.5, 0));
            boolean edge = boss.position().subtract(boss.middle()).horizontalDistance() > RatKing.ARENA - 0.8;
            if (t > 14 && edge || t > 40 && to.subtract(boss.position()).dot(boss.forward()) < 0) boss.nextStage();
        }

        @Override
        public void recover(int t) {
            boss.run(boss.position().add(boss.forward().scale(4)), 0.12, 3);
        }
    }

    /** Bites into the ground and drags; sculk answers in a line, three lines when he is hurt. */
    private final class Furrow extends Move {
        Furrow() {
            super("furrow", 20, 26, 14);
        }

        @Override
        public void windup(int t) {
            if (t < 16) boss.aim(prey());
            boss.turnTo(boss.aim(), 7);
            if (t == 3) boss.say(SoundEvents.WARDEN_SNIFF, 2.5F, 0.6F);
        }

        @Override
        public void active(int t) {
            if (t != 3) return;
            boss.shake(true);
            boss.say(SoundEvents.WARDEN_ATTACK_IMPACT, 3F, 0.5F);
            boss.say(SoundEvents.SCULK_BLOCK_BREAK, 3F, 0.5F);
            Vec3 from = boss.gait.now.head.add(boss.forward().scale(0.6));
            boss.burst(boss.soil(), new Vec3(from.x, boss.getY(), from.z), 50, 0.7, 0.25);
            int rows = boss.phaseIndex() == 0 ? 1 : 3;
            for (int r = 0; r < rows; r++) {
                Vec3 way = boss.forward().yRot((float) Math.toRadians((r - (rows - 1) / 2.0) * 24));
                for (int i = 0; i < 12; i++) {
                    Vec3 at = from.add(way.scale(1 + i * 1.25)).add(way.z * Math.sin(i * 1.9) * 0.35, 0, -way.x * Math.sin(i * 1.9) * 0.35);
                    if (at.subtract(boss.middle()).horizontalDistance() < RatKing.ARENA + 2) GroundSpike.raise(boss, GroundSpike.SCULK, at, way, 4 + i * 2, 1.05F + i * 0.05F);
                }
            }
        }
    }

    /** Someone beside it: the rats on that flank reach out and bite. */
    private final class SnapSide extends Move {
        SnapSide() {
            super("snapside", 9, 10, 8);
        }

        @Override
        public void windup(int t) {
            boss.lookAt = prey();
            if (t == 0) warn(prey(), 1.4, 11);
            if (t == 1) boss.say(SoundEvents.WARDEN_SNIFF, 2F, 0.7F);
        }

        @Override
        public void active(int t) {
            if (t % 4 != 1) return;
            boss.say(SoundEvents.WARDEN_TENDRIL_CLICKS, 3F, 1.4F);
            for (int i = 0; i < Hide.SEATS; i++) {
                if (((Hide.LEFT | Hide.RIGHT) >> i & 1) == 0 || (boss.bound() >> i & 1) == 0) continue;
                Hide.Seat s = Hide.seat(boss.gait.now, i);
                Vec3 at = s.at().add(s.out().scale(1.3));
                for (LivingEntity e : boss.challengers()) if (e.getBoundingBox().inflate(0.9, 1.2, 0.9).contains(at)) boss.strike(e, 5, s.out().multiply(1, 0, 1).scale(0.7).add(0, 0.3, 0));
            }
        }

        @Override
        public int rest() {
            return 14;
        }
    }

    /** Every echo still sounding in a hoard gets up again, and the pack goes in together. */
    private final class Shriek extends Move {
        Shriek() {
            super("shriek", 20, 40, 10);
        }

        @Override
        public void active(int t) {
            if (t == 2) boss.shriek(1.1F);
            if (t < 30 && t % 4 == 0) boss.echo(boss.gait.now.head.add(0, 0.6, 0), 14, 0.8, 0.9);
            if (t == 16) boss.raise();
            if (t == 24) boss.kin().forEach(SculkRat::dart);
        }
    }

    /** The whole hide lets go at once and hunts as a pack, while he runs among them. */
    private final class Scatter extends Move {
        Scatter() {
            super("scatter", 18, 190, 26);
        }

        @Override
        public void windup(int t) {
            if (t % 5 == 0) boss.say(SoundEvents.SCULK_CLICKING_STOP, 3F, 0.7F);
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                scattered = boss.tickCount;
                boss.shriek(1.3F);
                boss.echo(boss.gait.now.back, 40, 1, 0.4);
                for (int i = 0; i < Hide.SEATS; i++) boss.loosen(i, 0.75);
            }
            boss.prowl(prey(), 11.5, 0.46, 7);
            List<SculkRat> kin = boss.kin();
            if (t > 30 && t % 15 == 0 && !kin.isEmpty()) kin.get(boss.getRandom().nextInt(kin.size())).dart();
            if (t > 40 && kin.isEmpty()) boss.nextStage();
        }

        @Override
        public void recover(int t) {
            if (t == 0) {
                boss.say(SoundEvents.SCULK_SHRIEKER_SHRIEK, 3F, 0.7F);
                boss.kin().forEach(SculkRat::comeBack);
            }
            boss.prowl(prey(), 11, 0.14, 7);
        }
    }

    /** Goes to an echoing hoard and eats what is in it, to grow his hide again. Hurt him enough, or still the echo, and he loses his meal. */
    private final class Gnaw extends Move {
        private BlockPos at;

        Gnaw() {
            super("gnaw", 110, 56, 10);
        }

        @Override
        public void start() {
            super.start();
            at = boss.nearestEcho();
        }

        private boolean spoiled() {
            if (at != null && boss.nearestEcho() != null && boss.level().getBlockState(at).getOptionalValue(IGoByJake.forlornfossil.block.HoardBlock.ECHO).orElse(false) && boss.pain < 20) return false;
            boss.say(SoundEvents.WARDEN_AGITATED, 3F, 1.4F);
            boss.endMove();
            boss.dash(boss.forward().scale(-0.6));
            return true;
        }

        @Override
        public void windup(int t) {
            if (at == null) {
                boss.endMove();
                return;
            }
            if (spoiled()) return;
            Vec3 to = Vec3.atBottomCenterOf(at), d = to.subtract(boss.position()).multiply(1, 0, 1);
            if (d.length() < 3.6) {
                boss.turnTo(to, 8);
                if (Math.abs(boss.gap(to)) < 14) boss.nextStage();
            } else boss.run(to, 0.42, 8);
        }

        @Override
        public void active(int t) {
            if (spoiled()) return;
            if (t % 7 == 0) {
                boss.say(SoundEvents.GENERIC_EAT, 2.5F, 0.5F);
                boss.burst(ParticleTypes.SCULK_SOUL, Vec3.atCenterOf(at).add(0, 0.5, 0), 5, 0.3, 0.05);
            }
            if (t == 54) {
                boss.feast(at, 3);
                boss.echo(boss.gait.now.back, 26, 0.7, 0.7);
                boss.say(SoundEvents.SCULK_SHRIEKER_SHRIEK, 3F, 0.6F);
            }
        }
    }

    /** Everything he has heard, given back in one line. It goes through shields, but not through a hoard. */
    private final class Scream extends Move {
        Scream() {
            super("scream", 34, 10, 30);
        }

        @Override
        public void windup(int t) {
            if (t < 18) boss.aim(prey());
            if (t == 18) {
                Vec3 d = boss.aim().subtract(boss.position()).multiply(1, 0, 1).normalize();
                lane(boss.position().add(d.scale(3)), d, 19, 2.6, 17, 100);
            }
            boss.turnTo(boss.aim(), 6);
            boss.lookAt = boss.aim();
            if (t == 1) boss.say(SoundEvents.WARDEN_SONIC_CHARGE, 4F, 1.1F);
            Vec3 mouth = mouth(), way = way(mouth);
            if (t % 2 == 0) boss.burst(ParticleTypes.SCULK_CHARGE_POP, mouth.add(way.scale((t * 0.7) % 16)), 3, 0.12, 0.01);
        }

        @Override
        public void active(int t) {
            if (t != 1) return;
            Vec3 mouth = mouth(), way = way(mouth);
            boss.say(SoundEvents.WARDEN_SONIC_BOOM, 4F, 1);
            boss.shake(true);
            double reach = 24;
            var hit = boss.level().clip(new net.minecraft.world.level.ClipContext(mouth, mouth.add(way.scale(reach)), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, boss));
            if (hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS) reach = hit.getLocation().distanceTo(mouth);
            for (double d = 1; d < reach; d += 1.4) boss.burst(ParticleTypes.SONIC_BOOM, mouth.add(way.scale(d)), 1, 0, 0);
            for (LivingEntity e : boss.challengers()) {
                Vec3 to = e.position().add(0, e.getBbHeight() * 0.5, 0).subtract(mouth);
                double along = to.dot(way);
                if (along < 0 || along > reach + 0.8 || to.subtract(way.scale(along)).length() > 1.5) continue;
                e.hurt(boss.damageSources().sonicBoom(boss), 11);
                e.setDeltaMovement(way.x * 1.3, 0.4, way.z * 1.3);
                e.hurtMarked = true;
            }
            BlockPos hoard = hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK ? near(hit.getBlockPos()) : null;
            if (hoard != null) boss.smash(hoard);                  // it is good for one
        }

        @Nullable
        private BlockPos near(BlockPos p) {
            for (BlockPos q : BlockPos.betweenClosed(p.offset(-2, -1, -2), p.offset(2, 2, 2))) if (boss.level().getBlockState(q).is(IGoByJake.forlornfossil.ForlornFossil.RAT_HOARD.get())) return q.immutable();
            return null;
        }

        private Vec3 mouth() {
            return boss.gait.now.head.add(boss.gait.now.headWay.scale(1.2));
        }

        private Vec3 way(Vec3 mouth) {
            return boss.aim().add(0, 0.9, 0).subtract(mouth).normalize();
        }

        @Override
        public void recover(int t) {
            if (t == 4) boss.say(SoundEvents.WARDEN_TENDRIL_CLICKS, 3F, 0.6F);
        }
    }

    /** The tail comes round behind him, all of it. */
    private final class Lash extends Move {
        Lash() {
            super("lash", 14, 12, 8);
        }

        @Override
        public void start() {
            super.start();
            boss.side(boss.gap(prey()) > 0 ? 1 : -1);
        }

        @Override
        public void windup(int t) {
            Vec3 back = boss.gait.now.hindWay.multiply(1, 0, 1).normalize().scale(-1);
            if (t == 0) IGoByJake.forlornfossil.entity.Field.fan(boss, new Vec3(boss.gait.now.hips.x, boss.ground(boss.gait.now.hips.x, boss.gait.now.hips.z, boss.middle().y), boss.gait.now.hips.z), back, 80, 5.4, 16);
        }

        @Override
        public void active(int t) {
            if (t == 1) boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 2.5F, 0.6F);
            if (t < 2 || t > 8) return;
            if (t != 4) return;
            Vec3 back = boss.gait.now.hindWay.multiply(1, 0, 1).normalize().scale(-1), hips = boss.gait.now.hips;
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(hips).multiply(1, 0, 1);
                if (d.length() < 5.6 && (d.length() < 0.8 || d.normalize().dot(back) > 0.1) && e.getY() < boss.getY() + 1.6 && boss.strike(e, 7, Vec3.ZERO)) boss.sends(e, boss.landing(e), 0.5);
            }
        }

        @Override
        public int rest() {
            return 12;
        }
    }

    /** What was that? He stops dead, nose up, and then strolls over to it as if nothing had ever happened. */
    private final class Sniff extends Move {
        Sniff() {
            super("sniff", 44, 900, 1);
        }

        @Override
        public void windup(int t) {
            if (boss.cheese != null) boss.lookAt = Vec3.atCenterOf(boss.cheese);
            if (t > 20 && boss.cheese != null) boss.turnTo(Vec3.atCenterOf(boss.cheese), 4);
            if (t % 11 == 6) boss.say(SoundEvents.WARDEN_SNIFF, 3F, 0.5F);
        }

        @Override
        public void active(int t) {
            if (!boss.cheeseWaits()) {
                boss.endMove();
                return;
            }
            Vec3 to = Vec3.atBottomCenterOf(boss.cheese);
            boss.lookAt = to;
            if (t % 40 == 20) boss.say(SoundEvents.WARDEN_SNIFF, 2F, 0.6F);
            Vec3 nose = boss.gait.now.head.add(boss.gait.now.headWay);
            if (nose.subtract(to).horizontalDistance() > 1.1 && boss.position().subtract(to).horizontalDistance() > 2.2) boss.run(to, 0.13, 4);
            else {
                boss.turnTo(to, 5);
                if (Math.abs(boss.gap(to)) < 20 || t > 860) boss.nextStage();
            }
        }

        @Override
        public void recover(int t) {
            boss.startMove(eat);
        }
    }

    /** Sits down to it. */
    private final class Eat extends Move {
        Eat() {
            super("eat", 14, 90, 30);
        }

        @Override
        public void active(int t) {
            if (!boss.cheeseWaits()) {
                boss.endMove();
                return;
            }
            boss.lookAt = Vec3.atCenterOf(boss.cheese);
            if (t % 6 != 0) return;
            boss.say(SoundEvents.GENERIC_EAT, 2.5F, 0.6F);
            boss.burst(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, boss.level().getBlockState(boss.cheese)), Vec3.atCenterOf(boss.cheese).add(0, 0.4, 0), 10, 0.3, 0.1);
            if (t == 84) boss.eaten();
        }

        @Override
        public void recover(int t) {
            if (t == 6) boss.say(SoundEvents.PLAYER_BURP, 3F, 0.5F);
        }
    }

    /** Four dashes straight across, each started as the last one's slide runs out. Then every one of them sounds again, along the line he took. */
    private final class Crosscut extends Move {
        Crosscut() {
            super("crosscut", 14, RatPoses.DASH * 4, 46);
        }

        private final List<Vec3[]> lines = new ArrayList<>();

        @Override
        public void start() {
            super.start();
            lines.clear();
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 9);
        }

        @Override
        public void active(int t) {
            int k = t % RatPoses.DASH;
            if (k < 4) boss.turnTo(t / RatPoses.DASH % 2 == 0 ? prey() : boss.preyAhead(12), 18);
            if (k == 6) lines.add(new Vec3[]{boss.position(), boss.position()});
            if (k > 6 && !lines.isEmpty()) lines.get(lines.size() - 1)[1] = boss.position().add(boss.forward().scale(1.6));
            if (k == 4) lane(boss.position().add(boss.forward().scale(2)), boss.forward(), 7, 2.2, 4, 1);
            if (k == 7) {
                boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 2.5F, 0.5F);
                boss.say(SoundEvents.TRIDENT_RIPTIDE_1, 1.5F, 0.6F);
            }
            if (k >= 7 && k < 14) {
                boss.dash(boss.forward().scale(1.0));
                AABB front = AABB.ofSize(boss.gait.now.head.add(0, -0.5, 0), 2.4, 2.4, 2.4);
                for (LivingEntity e : boss.challengers()) {
                    if (!front.intersects(e.getBoundingBox())) continue;
                    if (RatKing.guards(e, boss.gait.now.head)) {
                        clash();
                        return;
                    }
                    boss.strike(e, 7, boss.forward().scale(0.7).add(0, 0.4, 0));
                }
                boss.echo(boss.gait.now.head, 2, 0.2, 0.3);
            }
            if (k == 14 && boss.phaseIndex() == 2) for (int i = -1; i <= 1; i++) {
                Vec3 way = boss.forward().yRot((float) Math.toRadians(i * 40));
                for (int j = 0; j < 3; j++) GroundSpike.raise(boss, GroundSpike.SCULK, boss.gait.now.head.add(way.scale(1.5 + j * 1.3)), way, 3 + j * 2, 1.1F);
            }
        }

        @Override
        public void recover(int t) {
            if (t == 2) boss.say(SoundEvents.WARDEN_TENDRIL_CLICKS, 3F, 0.5F);
            for (int i = 0; i < lines.size(); i++) {
                Vec3 a = lines.get(i)[0], d = lines.get(i)[1].subtract(a).multiply(1, 0, 1);
                double far = d.length();
                if (far < 1) continue;
                d = d.scale(1 / far);
                if (t == i * 7) lane(a, d, far, 2.4, 16, 100);
                if (t != i * 7 + 16) continue;
                boss.say(SoundEvents.WARDEN_SONIC_BOOM, 2.5F, 1.2F + i * 0.1F);
                for (double at = 0.6; at < far; at += 1.4) boss.burst(ParticleTypes.SONIC_BOOM, a.add(d.scale(at)).add(0, 1, 0), 1, 0, 0);
                for (LivingEntity e : boss.challengers()) {
                    Vec3 to = e.position().subtract(a);
                    double along = to.x * d.x + to.z * d.z;
                    if (along < -0.6 || along > far + 0.6 || Math.abs(to.y) > 3 || to.multiply(1, 0, 1).subtract(d.scale(along)).length() > 1.4) continue;
                    boss.strike(e, 7, d.scale(1.1).add(0, 0.45, 0));
                }
            }
        }
    }

    /** One swipe of his whole front, quick, round everyone who has got too close. It hurts nobody and sends them all flying. */
    private final class Cuff extends Move {
        Cuff() {
            super("cuff", 6, 6, 8);
        }

        @Override
        public void start() {
            super.start();
            boss.side(boss.gap(prey()) > 0 ? 1 : -1);
            boss.say(SoundEvents.WARDEN_ATTACK_IMPACT, 2F, 1.3F);
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 14);
        }

        @Override
        public void active(int t) {
            if (t != 1) return;
            boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 2.5F, 0.5F);
            boss.burst(ParticleTypes.SWEEP_ATTACK, boss.gait.now.head.add(boss.forward().scale(1.2)), 5, 1.4, 0);
            boss.echo(boss.gait.now.chest.add(0, -0.4, 0), 22, 0.9, 0.05);
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(boss.position()).multiply(1, 0, 1);
                if (d.length() < 6.5 && Math.abs(e.getY() - boss.getY()) < 4) boss.shove(e, (d.length() < 0.1 ? boss.forward() : d.normalize()).scale(1.5).add(0, 0.42, 0));
            }
        }

        @Override
        public int rest() {
            return 3;
        }
    }

    /** Shakes himself like a wet dog, and the rats on him let go one after another, each thrown at somebody: some where they are, some where they are going. */
    private final class Hurl extends Move {
        Hurl() {
            super("hurl", 16, 36, 10);
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 9);
            boss.lookAt = prey();
            if (t % 5 == 1) boss.say(SoundEvents.SCULK_CLICKING, 3F, 0.7F + t * 0.03F);
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 5);
            if (t % 6 != 0) return;
            Vec3 at = t / 6 % 2 == 0 ? prey() : boss.preyAhead(20);
            warn(at, 1.3, 16);
            boss.fling(at);
            boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 2F, 0.8F);
        }
    }

    /** Listens, and stamps: the sound comes up out of the ground where you are, and where you will be, over and over. It throws you high. */
    private final class Pulse extends Move {
        private final List<Vec3> at = new ArrayList<>();

        Pulse() {
            super("pulse", 14, 74, 8);
        }

        @Override
        public void start() {
            super.start();
            at.clear();
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 6);
            boss.lookAt = prey();
            int every = 11 - boss.phaseIndex();
            if (t % every == 0 && t < 58) {
                Vec3 to = boss.inside(t / every % 3 == 0 ? prey() : boss.preyAhead(t / every % 3 == 1 ? 14 : 22), 0.5);
                at.add(to);
                warn(to, 1.8, 16);
                boss.say(SoundEvents.WARDEN_HEARTBEAT, 4F, 1.2F);
                boss.echo(boss.gait.now.chest.add(0, -0.6, 0), 8, 0.6, 0.05);
            }
            if (t < 16 || (t - 16) % every != 0 || (t - 16) / every >= at.size()) return;
            Vec3 now = at.get((t - 16) / every);
            for (int i = 0; i < 4; i++) boss.burst(ParticleTypes.SONIC_BOOM, now.add(0, 0.4 + i * 1.3, 0), 1, 0, 0);
            boss.echo(now.add(0, 0.2, 0), 12, 0.3, 3);
            boss.level().playSound(null, now.x, now.y, now.z, SoundEvents.WARDEN_SONIC_BOOM, boss.getSoundSource(), 1.6F, 1.5F);
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(now);
                if (d.horizontalDistance() < 1.9 && d.y > -1.5 && d.y < 5.5) boss.strike(e, 7, d.multiply(0.15, 0, 0.15).add(0, 0.85, 0));
            }
        }
    }

    /** Rears up and comes down with both paws. Sculk breaks out in rings, further and further, each with one way through; the way through is not in the same place twice. */
    private final class Bloom extends Move {
        Bloom() {
            super("bloom", 22, 16, 14);
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 6);
            if (t == 3) boss.say(SoundEvents.WARDEN_ROAR, 1.6F, 1.5F);
        }

        @Override
        public void active(int t) {
            if (t != 2) return;
            boss.shake(true);
            boss.say(SoundEvents.WARDEN_ATTACK_IMPACT, 4F, 0.5F);
            boss.say(SoundEvents.SCULK_CATALYST_BLOOM, 4F, 0.5F);
            Vec3 m = boss.gait.now.chest;
            boss.burst(boss.soil(), new Vec3(m.x, boss.getY(), m.z), 60, 1.2, 0.3);
            Vec3 d = boss.preyAhead(20).subtract(m);
            double way = Math.atan2(d.z, d.x) + 0.7;
            for (int ring = 0; ring < 5 + boss.phaseIndex(); ring++) {
                double radius = 3 + ring * 2.6, gap = 1.7 / radius + 0.12;
                way += ring % 2 == 0 ? 1.1 : -0.8;
                int n = (int) (radius * 3.4);
                for (int i = 0; i < n; i++) {
                    double a = i * Math.PI * 2 / n;
                    if (Math.abs(net.minecraft.util.Mth.wrapDegrees((float) Math.toDegrees(a - way))) < Math.toDegrees(gap)) continue;
                    Vec3 at = m.add(Math.cos(a) * radius, 0, Math.sin(a) * radius);
                    if (at.subtract(boss.middle()).horizontalDistance() < RatKing.ARENA) GroundSpike.raise(boss, GroundSpike.SCULK, at, new Vec3(Math.cos(a), 0, Math.sin(a)), 14 + ring * 8, 0.95F);
                }
            }
        }
    }

    /** A third of him is gone: he throws off part of his hide and everyone near him. */
    private final class Shed extends Move {
        Shed() {
            super("shed", 12, 30, 8);
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.shriek(0.9F);
                boss.loosenNear(boss.gait.now.back, 4, 0.8);
                for (LivingEntity e : boss.challengers()) {
                    Vec3 d = e.position().subtract(boss.position()).multiply(1, 0, 1);
                    if (d.length() < 7) boss.strike(e, 4, d.normalize().scale(1.2).add(0, 0.4, 0));
                }
            }
            if (t % 4 == 0) boss.echo(boss.gait.now.back, 24, 1, 0.5);
        }
    }

    /** Lies down for good; the rest go quiet one by one. */
    private final class Death extends Move {
        Death() {
            super("death", 34, 70, 14);
        }

        @Override
        public void start() {
            super.start();
            boss.shriek(0.7F);
        }

        @Override
        public void active(int t) {
            if (t % 6 == 0) {
                Vec3 at = boss.seatAt(t / 6 % Hide.SEATS);
                boss.echo(at, 8, 0.3, 1.2);
                boss.burst(ParticleTypes.SCULK_SOUL, at, 4, 0.3, 0.04);
                boss.say(SoundEvents.SCULK_BLOCK_CHARGE, 3F, 0.7F);
            }
            if (t == 30) {
                boss.say(SoundEvents.SCULK_CATALYST_BREAK, 4F, 0.4F);
                boss.shake(true);
            }
        }

        @Override
        public void recover(int t) {
            if (t != 13) return;
            boss.echo(boss.gait.now.back, 50, 1.1, 0.8);
            boss.say(SoundEvents.SCULK_SHRIEKER_SHRIEK, 2.5F, 0.35F);
            boss.end();
        }
    }
}
