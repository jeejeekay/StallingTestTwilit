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
import IGoByJake.forlornfossil.entity.Shot;
import java.util.ArrayList;
import java.util.List;

/** Everything the Rat King does, and how he picks. Who still rides on him decides what he can do. */
final class RatMoves {
    private final RatKing boss;
    final Move wake, leap, rake, furrow, scream, lash, snare, crosscut, cuff, dazed, volley, rain, backs, shed, sniff, eat, death;

    RatMoves(RatKing boss) {
        this.boss = boss;
        wake = new Wake();
        leap = new Leap();
        rake = new Rake();
        furrow = new Furrow();
        snare = new Snare();
        snapside = new SnapSide();
        scream = new Scream();
        lash = new Lash();
        sniff = new Sniff();
        eat = new Eat();
        crosscut = new Crosscut();
        cuff = new Cuff();
        dazed = new Dazed();
        volley = new Volley();
        rain = new Rain();
        backs = new Backs();
        shed = new Shed();
        death = new Death();
    }

    List<BossMove<?>> all() {
        return List.of(wake, leap, rake, furrow, scream, lash, snare, crosscut, cuff, dazed, volley, rain, backs, shed, sniff, eat, death);
    }

    @Nullable
    BossMove<?> next() {
        LivingEntity e = boss.nearest();
        if (e == null) return null;
        int phase = boss.phaseIndex();
        double far = e.position().subtract(boss.position()).horizontalDistance();
        float gap = boss.gap(e.position());
        boolean before = Math.abs(gap) < 50;
        List<BossMove<?>> can = new ArrayList<>();
        add(can, rake, far < 6.2 && before ? 7 : far < 10 ? 3 : 0);
        add(can, snare, far > 5 && far < 13 && Math.abs(gap) < 75 ? 7 : 0);
        add(can, leap, far > 5 && far < 16 ? 5 : 0);
        add(can, crosscut, phase == 1 ? 6 : 0);
        add(can, volley, phase == 2 ? 8 : 0);
        add(can, rain, phase == 2 ? 7 : 0);
        add(can, backs, phase == 2 && far > 4 ? 8 : 0);
        add(can, furrow, far < 14 && before ? 4 : 0);
        add(can, scream, phase >= 1 && far > 4 ? 4 : 0);
        add(can, lash, Math.abs(gap) > 70 && far < 6.5 ? 9 : 0);
        return can.isEmpty() ? null : can.get(boss.getRandom().nextInt(can.size()));
    }

    private void add(List<BossMove<?>> to, BossMove<?> move, int times) {
        if (times > 0) times = (int) Math.max(1, times * 2.5 * boss.fresh(move.id));
        for (int i = 0; i < times; i++) to.add(move);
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
            if (t < 7) boss.turnTo(boss.preyAhead(10), 9);
            if (t == 2) boss.say(SoundEvents.WARDEN_LISTENING_ANGRY, 3F, 1.3F);
            if (t == 7) {
                way = boss.forward();
                lane(boss.position().add(way.scale(1.8)), way, REACH - 1, 1.8, 13, 3);
                boss.say(SoundEvents.SCULK_CLICKING, 3F, 0.5F);
            }
            if (t > 7) boss.turnTo(boss.position().add(way.scale(5)), 9);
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

        /** Teeth on shield: that goes right through his skull. Down he sits, and everyone who sat on him flies off. */
        void clash() {
            boss.say(SoundEvents.WARDEN_ATTACK_IMPACT, 3F, 0.6F);
            boss.say(SoundEvents.SHIELD_BLOCK, 2F, 0.5F);
            boss.burst(ParticleTypes.CRIT, boss.gait.now.head.add(boss.gait.now.headWay), 40, 0.5, 0.5);
            boss.dash(boss.forward().scale(-0.7));
            boss.startMove(dazed);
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
            boss.turnTo(boss.aim(), 6);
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
            else boss.turnTo(at, 5);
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
            if (cut(4.8, 0.25, 8, 0.7)) clash();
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
            boss.turnTo(boss.aim(), 5);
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
            boss.turnTo(boss.aim(), 4);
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
            super("sniff", 34, 900, 1);
        }

        @Override
        public void windup(int t) {
            if (boss.cheese != null) boss.lookAt = Vec3.atCenterOf(boss.cheese);
            if (t > 14 && boss.cheese != null) boss.turnTo(Vec3.atCenterOf(boss.cheese), 3);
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
            if (nose.subtract(to).horizontalDistance() > 1.1 && boss.position().subtract(to).horizontalDistance() > 2.2) boss.run(to, 0.27, 6);
            else {
                boss.turnTo(to, 3);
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

    /** Three dashes straight across, each started as the last one's slide runs out. */
    private final class Crosscut extends Move {
        Crosscut() {
            super("crosscut", 14, RatPoses.DASH * 3, 14);
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 6);
        }

        @Override
        public void active(int t) {
            int k = t % RatPoses.DASH;
            if (k < 4) boss.turnTo(t / RatPoses.DASH % 2 == 0 ? prey() : boss.preyAhead(12), 12);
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
    }

    /**
     * Up on his hind feet and round, all of him, faster than you can follow, with one swipe of his whole front at the end of it. It hurts
     * nobody and sends them all flying. That is what you get for having been behind him.
     */
    private final class Cuff extends Move {
        Cuff() {
            super("cuff", 10, 6, 7);
        }

        @Override
        public void start() {
            super.start();
            boss.side(boss.gap(prey()) > 0 ? 1 : -1);
            boss.say(SoundEvents.WARDEN_ATTACK_IMPACT, 2F, 1.3F);
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 18);
            if (t == 1) boss.say(SoundEvents.SCULK_SHRIEKER_SHRIEK, 2F, 1.6F);
            if (t > 3 && Math.abs(boss.gap(prey())) < 30) boss.nextStage();
        }

        @Override
        public void active(int t) {
            if (t != 1) return;
            boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 2.5F, 0.5F);
            boss.burst(ParticleTypes.SWEEP_ATTACK, boss.gait.now.head.add(boss.forward().scale(1.2)), 5, 1.4, 0);
            boss.echo(boss.gait.now.chest.add(0, -0.4, 0), 22, 0.9, 0.05);
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(boss.position()).multiply(1, 0, 1);
                if (d.length() < 7.5 && Math.abs(e.getY() - boss.getY()) < 4) boss.shove(e, (d.length() < 0.1 ? boss.forward() : d.normalize()).scale(1.5).add(0, 0.42, 0));
            }
        }

        @Override
        public int rest() {
            return 3;
        }
    }


    /** Sits there and does not know which way is up. All of them have come off him, and run round him in a panic: they bite nobody. When it is over they climb back on, those that are left. */
    private final class Dazed extends Move {
        Dazed() {
            super("dazed", 8, RatKing.STUN, 14);
        }

        @Override
        public void start() {
            super.start();
            boss.say(SoundEvents.WARDEN_HURT, 4F, 0.6F);
            boss.throwsOff(0.6);
        }

        @Override
        public void active(int t) {
            if (t % 26 == 6) boss.say(SoundEvents.WARDEN_SNIFF, 3F, 0.6F);
            if (boss.comesRound()) boss.nextStage();
        }

        @Override
        public void recover(int t) {
            if (t == 0) boss.kin().forEach(SculkRat::comeBack);
        }
    }

    /** Where a quill has stuck it stays, until all of them are called home at once: they point at him before they go. */
    private void plants(Vec3 at, int stays) {
        Vec3 from = new Vec3(at.x, boss.ground(at.x, at.z, at.y) + 0.55, at.z), way = boss.position().add(0, 1.1, 0).subtract(from);
        double far = way.length();
        if (far < 1 || stays < 4 || boss.dying()) return;
        Shot.fire(boss, Shot.Kind.QUILL, from, way.scale(1.05 / far), 6).waits(stays).lives((int) (far / 1.05) + 2).pierces();
    }

    private void rattles(int t) {
        if (t % 3 == 0) boss.say(SoundEvents.AMETHYST_BLOCK_CHIME, 3F, 0.6F + t * 0.03F);
        if (t % 4 == 0) boss.say(SoundEvents.WARDEN_TENDRIL_CLICKS, 3F, 1.4F);
    }

    /** All his quills on end, rattling; and then off they go, all round, twice, the second lot through the gaps of the first. They stick where they fall. And then they come back. */
    private final class Volley extends Move {
        private static final int HOME = 60;

        Volley() {
            super("volley", 26, 84, 8);
        }

        @Override
        public void windup(int t) {
            rattles(t);
            if (t < 20) boss.turnTo(prey(), 5);
        }

        @Override
        public void active(int t) {
            if (t == HOME - 14) boss.say(SoundEvents.WARDEN_SONIC_CHARGE, 4F, 1.7F);
            if (t == HOME) {
                boss.say(SoundEvents.TRIDENT_RETURN, 5F, 0.6F);
                boss.say(SoundEvents.AMETHYST_BLOCK_RESONATE, 4F, 0.7F);
            }
            if (t != 0 && t != 13) return;
            boss.say(SoundEvents.TRIDENT_THROW, 4F, 0.7F);
            boss.say(SoundEvents.CROSSBOW_SHOOT, 4F, 0.6F);
            int many = 14;
            for (int i = 0; i < many; i++) {
                Vec3 way = Gait.forward(boss.getYRot() + (i + (t == 0 ? 0 : 0.5)) * 360.0 / many);
                Shot.fire(boss, Shot.Kind.QUILL, boss.gait.now.back.add(way.scale(0.9)), way.scale(0.82).add(0, 0.1 + 0.04 * (i % 3), 0), 6).lives(60).lands((s, on) -> {
                    if (on == null) plants(s.position(), HOME - boss.stageTicks());
                });
            }
        }
    }

    /** Humps his back and shoots them straight up. The crosses say where they come down. And then they come back. */
    private final class Rain extends Move {
        private static final int HOME = 66;

        Rain() {
            super("rain", 22, 90, 8);
        }

        @Override
        public void windup(int t) {
            rattles(t);
        }

        @Override
        public void active(int t) {
            if (t == HOME) boss.say(SoundEvents.TRIDENT_RETURN, 5F, 0.6F);
            if (t % 3 != 0 || t / 3 >= 10) return;
            int i = t / 3, flies = 26;
            Vec3 at = i % 3 == 0 ? boss.preyAhead(i % 2 == 0 ? 6 : flies) : boss.inside(prey().add(Gait.forward(i * 137).scale(3 + i * 0.55)), 0.6), to = new Vec3(at.x, boss.ground(at.x, at.z, boss.getY()), at.z), from = boss.gait.now.back.add(0, 0.6, 0);
            warn(to, 1.4, flies + 1);
            boss.say(SoundEvents.CROSSBOW_SHOOT, 3F, 0.7F + i * 0.03F);
            Vec3 d = to.subtract(from);
            Shot.fire(boss, Shot.Kind.QUILL, from, new Vec3(d.x / flies, d.y / flies + 0.03 * flies / 2, d.z / flies), 7).lives(60).lands((s, on) -> {
                if (on == null) plants(s.position(), HOME - boss.stageTicks());
            });
        }
    }

    /** Turns his back on you. That is not manners: it is where the quills are. Backwards, as fast as he can, and he does not see where he is going. If all he finds is the wall, he is stuck in it. */
    private final class Backs extends Move {
        private Vec3 way = Vec3.ZERO;
        private final java.util.Set<LivingEntity> met = new java.util.HashSet<>();

        Backs() {
            super("backs", 30, 34, 14);
        }

        @Override
        public void start() {
            super.start();
            met.clear();
        }

        @Override
        public void windup(int t) {
            rattles(t);
            if (t < 17) {
                Vec3 d = (t < 12 ? prey() : boss.preyAhead(10)).subtract(boss.position());
                boss.turnTo(boss.position().subtract(d), 14);
            }
            if (t != 17) return;
            way = boss.forward().scale(-1);
            lane(boss.position().add(way.scale(1.5)), way, 17, 2.8, 13, 0.95);
            boss.say(SoundEvents.RAVAGER_ROAR, 3F, 1.4F);
        }

        @Override
        public void active(int t) {
            boss.dash(way.scale(0.95));
            boss.echo(boss.gait.now.hips.add(0, -0.4, 0), 3, 0.3, 0.2);
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(boss.position());
                double on = d.x * way.x + d.z * way.z;
                if (on < -1 || on > 3 || Math.abs(d.y) > 3 || d.multiply(1, 0, 1).subtract(way.scale(on)).length() > 1.6 || !met.add(e)) continue;
                boss.strike(e, 10, way.scale(1.5).add(0, 0.55, 0));
            }
            if (t > 3 && boss.position().add(way.scale(2.2)).subtract(boss.middle()).horizontalDistance() > RatKing.ARENA - 0.6) {
                boss.say(SoundEvents.SCULK_CATALYST_BREAK, 4F, 0.5F);
                boss.say(SoundEvents.TRIDENT_HIT_GROUND, 5F, 0.5F);
                boss.burst(boss.soil(), boss.position().add(way.scale(2)).add(0, 1.2, 0), 80, 0.9, 0.3);
                boss.shake(true);
                boss.setDeltaMovement(Vec3.ZERO);
                boss.startMove(dazed);
            }
        }
    }

    /** A stretch of the fight is over: he gets up and screams at the roof, all of them do, and whoever is near goes flying. The last time he throws all of them off, for good, and what stands up where they sat are quills. */
    private final class Shed extends Move {
        Shed() {
            super("shed", 12, 34, 8);
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.shriek(0.9F);
                if (boss.phaseIndex() == 2) boss.throwsOff(1);
                for (LivingEntity e : boss.challengers()) {
                    Vec3 d = e.position().subtract(boss.position()).multiply(1, 0, 1);
                    if (d.length() < 8) boss.shove(e, d.normalize().scale(1.2).add(0, 0.6, 0));
                }
            }
            if (boss.phaseIndex() == 2 && t > 6 && t < 26 && t % 3 == 0) boss.say(SoundEvents.AMETHYST_CLUSTER_PLACE, 4F, 0.5F + t * 0.03F);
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
