package IGoByJake.forlornfossil.fossil;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.entity.GroundSpike;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** Everything the Forlorn Fossil does, and how it picks: one way with its face on, another without. */
final class FossilMoves {
    private final FossilBoss boss;
    final Move wake, bite, bellow, charge, flip, toss, breath, kick, tail, flinch, rampage, crash, shatter, quake, gore, stampede, fling, wallrun, crumble, stagger, death;
    private int herdAt = -1000;

    FossilMoves(FossilBoss boss) {
        this.boss = boss;
        wake = new Wake();
        bite = new Bite();
        bellow = new Bellow();
        charge = new Charge();
        flip = new Flip();
        toss = new Catch();
        breath = new Breath();
        kick = new Kick();
        tail = new Tail();
        flinch = new Flinch();
        rampage = new Rampage();
        crash = new Crash();
        shatter = new Shatter();
        quake = new Quake();
        gore = new Gore();
        stampede = new Stampede();
        fling = new Fling();
        wallrun = new WallRun();
        crumble = new Crumble();
        stagger = new Stagger();
        death = new Death();
    }

    List<BossMove<?>> all() {
        return List.of(wake, bite, bellow, charge, flip, toss, breath, kick, tail, flinch, rampage, crash, shatter, quake, gore, stampede, fling, wallrun, crumble, stagger, death);
    }

    @Nullable
    BossMove<?> next() {
        LivingEntity e = boss.nearest();
        if (e == null) return null;
        double far = e.position().subtract(boss.position()).horizontalDistance();
        float gap = Math.abs(boss.gap(e.position()));
        boolean before = gap < 55, behind = gap > 115;
        List<BossMove<?>> can = new ArrayList<>();
        add(can, kick, behind && far < 5.5 ? 8 : 0);
        add(can, tail, gap > 60 && far < 7 ? 6 : 0);
        if (boss.hasFace()) {
            add(can, bite, before && far < 9 ? 8 : 2);
            add(can, flip, before && far < 7 ? 6 : 0);
            add(can, bellow, far > 6 ? 7 : 2);
            add(can, breath, far > 4 && far < 16 ? 4 : 0);
        } else {
            boolean last = boss.phaseIndex() == 2;
            add(can, gore, before && far < 9 ? 7 : 1);
            add(can, quake, far < 12 ? 5 : 2);
            add(can, stampede, boss.tickCount - herdAt > (last ? 260 : 420) ? 6 : 0);
            add(can, fling, far > 5 && boss.pieces().stream().anyMatch(FacePiece::stands) ? 5 : 0);
            add(can, wallrun, 4);
            add(can, crumble, last ? 6 : 0);
        }
        return can.isEmpty() ? null : can.get(boss.getRandom().nextInt(can.size()));
    }

    private void add(List<BossMove<?>> to, BossMove<?> move, int times) {
        if (move.id.equals(boss.lastMove())) times /= 3;
        for (int i = 0; i < times; i++) to.add(move);
    }

    abstract class Move extends BossMove<FossilBoss> {
        Move(String id, int windup, int active, int recover) {
            super(FossilMoves.this.boss, id, windup, active, recover);
        }

        @Override
        public void start() {
            boss.pain = 0;
        }

        @Override
        public int rest() {
            return boss.hasFace() ? 26 : 20 - 6 * boss.phaseIndex();
        }

        Vec3 prey() {
            LivingEntity e = boss.nearest();
            return e == null ? boss.position().add(boss.forward().scale(6)) : e.position();
        }

        double far() {
            return prey().subtract(boss.position()).horizontalDistance();
        }

        /** Everyone in front of its shoulders, within reach and this close to straight ahead (1 = dead ahead). */
        List<LivingEntity> ahead(double reach, double cone) {
            List<LivingEntity> all = new ArrayList<>();
            Vec3 from = boss.gait.now.chest;
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(from).multiply(1, 0, 1);
                double far = d.length();
                if (far < reach && Math.abs(e.getY() - boss.getY()) < 3.2 && (far < 1 || d.scale(1 / far).dot(boss.forward()) > cone)) all.add(e);
            }
            return all;
        }

        Vec3 away(LivingEntity e, double flat, double up) {
            Vec3 d = e.position().subtract(boss.position()).multiply(1, 0, 1);
            return (d.lengthSqr() < 0.01 ? boss.forward() : d.normalize()).scale(flat).add(0, up, 0);
        }

        /** Runs into whoever is in front of it. */
        void trample(float damage, double push, double up) {
            AABB front = AABB.ofSize(boss.gait.now.chest.add(boss.forward().scale(1.9)).add(0, -1, 0), 2.7, 3.4, 2.7);
            for (LivingEntity e : boss.challengers()) if (front.intersects(e.getBoundingBox())) boss.strike(e, damage, boss.forward().scale(push).add(0, up, 0));
        }

        void dust(Vec3 at, int n, double spread) {
            boss.burst(boss.soil(), new Vec3(at.x, boss.getY() + 0.15, at.z), n, spread, 0.2);
        }

        @Override
        public void stop() {
            boss.stopFlying();
        }
    }

    // ------------------------------------------------------------------ with its face on

    /** The amber lights under the heap, and bone after bone finds its place. */
    private final class Wake extends Move {
        Wake() {
            super("wake", 64, 34, 16);
        }

        @Override
        public void windup(int t) {
            if (t % 5 == 0) boss.say(SoundEvents.BONE_BLOCK_PLACE, 2.5F, 0.45F + t * 0.006F);
            if (t % 12 == 0) boss.shake(false);
            if (t % 3 == 0) dust(boss.position(), 16, 2);
            boss.burst(ParticleTypes.SMALL_FLAME, boss.position().add(0, 0.6, 0), 3, 1, 0.02);
        }

        @Override
        public void active(int t) {
            if (t == 3) boss.roar(1);
            if (t > 2 && t < 28 && t % 4 == 0) boss.darts(ForlornFossil.STREAK.get(), boss.throat(), 20, 1, 0.8);
        }
    }

    /** Steps up, opens wide, holds it, and shuts. The holding is your chance. */
    private final class Bite extends Move {
        Bite() {
            super("bite", 26, 10, 14);
        }

        @Override
        public void windup(int t) {
            if (far() > 4.8) boss.run(prey(), t < 8 ? 0.34 : 0.24, 5.5);
            else boss.turnTo(prey(), 4.5F);
            boss.lookAt = prey();
            if (t == 6) boss.say(SoundEvents.RAVAGER_AMBIENT, 3F, 0.45F);
        }

        @Override
        public void active(int t) {
            if (t == 0) boss.dash(boss.forward().scale(0.5));
            if (t != FossilPoses.SNAP) return;
            boss.say(SoundEvents.EVOKER_FANGS_ATTACK, 3F, 0.5F);
            boss.burst(ParticleTypes.CRIT, boss.gait.now.head.add(boss.gait.now.headWay.scale(1.6)), 16, 0.4, 0.3);
            for (LivingEntity e : ahead(5.0, 0.55)) boss.strike(e, 13, away(e, 0.6, 0.25));
        }
    }

    /** Roars with everything open, and then comes. */
    private final class Bellow extends Move {
        Bellow() {
            super("bellow", 14, 32, 1);
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 5);
            boss.lookAt = prey();
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 2.5F);
            boss.lookAt = prey();
            if (t == 0) boss.roar(1.05F);
            if (t % 5 == 0) boss.darts(ForlornFossil.STREAK.get(), boss.throat(), 10, 0.6, 0.6);
            if (t % 8 == 4) dust(boss.gait.now.foot[(t / 8) % 2], 14, 0.5);
            if (t < 12) for (LivingEntity e : ahead(5.5, 0.3)) if (t % 6 == 5) boss.strike(e, 2, away(e, 0.9, 0.2));
        }

        @Override
        public void recover(int t) {
            boss.startMove(charge);
        }
    }

    /** Horns down. With its eyes open it turns off before the wall. */
    private final class Charge extends Move {
        private Vec3 to = Vec3.ZERO;

        Charge() {
            super("charge", 12, 84, 18);
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 6);
        }

        @Override
        public void active(int t) {
            if (t < 34) to = prey().add(boss.forward().scale(6));
            boss.run(to, 0.58, t < 34 ? 3.6 : 1);
            if (t % 7 == 0) boss.say(SoundEvents.RAVAGER_STEP, 2F, 0.5F);
            trample(11, 1.2, 0.55);
            boolean edge = boss.position().subtract(boss.middle()).horizontalDistance() > FossilBoss.ARENA - 4 && boss.position().subtract(boss.middle()).dot(boss.forward()) > 0;
            if (t > 14 && (edge || boss.wallAhead(4) != null) || t > 40 && to.subtract(boss.position()).dot(boss.forward()) < 0) boss.nextStage();
        }

        @Override
        public void recover(int t) {
            boss.run(boss.middle(), 0.16, 4.5);
            if (t < 8) dust(boss.position(), 12, 1);
        }
    }

    /** Horns under you, and up. */
    private final class Flip extends Move {
        Flip() {
            super("flip", 20, 12, 8);
        }

        @Override
        public void start() {
            super.start();
            boss.tossed = null;
        }

        @Override
        public void windup(int t) {
            if (far() > 4.4) boss.run(prey(), 0.32, 5.5);
            else boss.turnTo(prey(), 5);
            if (t % 5 == 0) dust(boss.gait.now.head, 8, 0.5);
            if (t == 4) boss.say(SoundEvents.RAVAGER_AMBIENT, 3F, 0.6F);
        }

        @Override
        public void active(int t) {
            if (t == 1) boss.dash(boss.forward().scale(0.45));
            if (t != FossilPoses.SCOOP - 1) return;
            boss.say(SoundEvents.GOAT_LONG_JUMP, 3F, 0.4F);
            dust(boss.gait.now.head, 40, 0.8);
            for (LivingEntity e : ahead(5.4, 0.35)) {
                boolean shield = e.isBlocking() && e.getViewVector(1).dot(boss.forward()) < -0.3;
                if (shield) {                                      // a shield sends you back instead of up
                    e.setDeltaMovement(away(e, 1.1, 0.4));
                    e.hurtMarked = true;
                    boss.say(SoundEvents.SHIELD_BLOCK, 2F, 0.6F);
                } else if (boss.strike(e, 5, boss.forward().scale(0.12).add(0, 1.3, 0))) boss.tossed = e;
            }
        }

        @Override
        public void recover(int t) {
            if (boss.tossed != null) boss.startMove(toss);
        }
    }

    /** It stands under whoever it threw with its mouth open. Strike the amber on the way down. */
    private final class Catch extends Move {
        Catch() {
            super("catch", 5, 56, 12);
        }

        @Override
        public void windup(int t) {
            follow();
        }

        @Override
        public void active(int t) {
            LivingEntity e = boss.tossed;
            if (e == null || e.isRemoved() || !e.isAlive() || t > 8 && e.onGround()) {
                boss.nextStage();
                return;
            }
            Vec3 mouth = follow();
            if (t % 9 == 0) boss.say(SoundEvents.RAVAGER_AMBIENT, 2F, 0.7F);
            if (t % 4 == 0) boss.darts(ForlornFossil.STREAK.get(), boss.throat(), 6, 0.35, 1.2);
            Vec3 d = e.position().subtract(mouth);
            if (e.getDeltaMovement().y > 0 && t < 40 || d.horizontalDistance() > 1.9 || d.y > 0.5 || d.y < -2.5) return;
            e.fallDistance = 0;
            boss.strike(e, 15, boss.forward().scale(1.1).add(0, 0.45, 0));
            boss.say(SoundEvents.EVOKER_FANGS_ATTACK, 4F, 0.4F);
            boss.shake(false);
            boss.nextStage();
        }

        private Vec3 follow() {
            Vec3 mouth = boss.gait.now.head.add(boss.gait.now.headWay.scale(0.7));
            if (boss.tossed != null) {
                Vec3 off = boss.tossed.position().subtract(mouth).multiply(1, 0, 1);
                if (off.length() > 0.5) boss.dash(off.normalize().scale(Math.min(0.24, off.length() * 0.2)));
            }
            return mouth;
        }

        @Override
        public void stop() {
            super.stop();
            boss.tossed = null;
        }
    }

    /** Draws the room in, then blows it out again, head going from side to side. Stand behind something. */
    private final class Breath extends Move {
        Breath() {
            super("breath", 40, 46, 16);
        }

        @Override
        public void start() {
            super.start();
            boss.side(boss.getRandom().nextBoolean() ? 1 : -1);
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 3);
            boss.lookAt = prey();
            if (t % 10 == 2) boss.say(SoundEvents.PHANTOM_FLAP, 4F, 0.4F);
        }

        @Override
        public void active(int t) {
            Vec3 mouth = boss.gait.now.head.add(boss.gait.now.headWay.scale(1.4)), way = boss.gait.now.headWay.multiply(1, 0, 1).normalize();
            if (t % 9 == 0) boss.say(SoundEvents.ENDER_DRAGON_FLAP, 3F, 0.5F);
            if (boss.level() instanceof net.minecraft.server.level.ServerLevel l) for (int i = 0; i < 9; i++) {
                Vec3 v = way.yRot((boss.getRandom().nextFloat() - 0.5F) * 0.5F).add(0, -0.12 + boss.getRandom().nextDouble() * 0.16, 0);
                l.sendParticles(i % 3 == 0 ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.CLOUD, mouth.x, mouth.y, mouth.z, 0, v.x, v.y, v.z, 0.7 + boss.getRandom().nextDouble() * 0.5);
            }
            if (t % 4 != 0) return;
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().add(0, 1, 0).subtract(mouth), flat = d.multiply(1, 0, 1);
                double far = flat.length();
                if (far > 15 || far > 1 && flat.scale(1 / far).dot(way) < 0.93) continue;
                if (boss.level().clip(new ClipContext(mouth, e.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, boss)).getType() != HitResult.Type.MISS) continue;
                e.invulnerableTime = 0;
                boss.strike(e, 2.5F, flat.normalize().scale(0.75).add(0, 0.18, 0));
                e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0), boss);
            }
        }
    }

    private final class Kick extends Move {
        Kick() {
            super("kick", 9, 9, 10);
        }

        @Override
        public void windup(int t) {
            if (t == 1) boss.say(SoundEvents.RAVAGER_AMBIENT, 2F, 0.8F);
        }

        @Override
        public void active(int t) {
            if (t != 4) return;
            boss.say(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 3F, 0.5F);
            Vec3 hips = boss.gait.now.hips, back = boss.gait.now.hindWay.multiply(1, 0, 1).normalize().scale(-1);
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(hips).multiply(1, 0, 1);
                if (d.length() < 4.4 && d.normalize().dot(back) > 0.4) boss.strike(e, 9, back.scale(1.3).add(0, 0.5, 0));
            }
        }

        @Override
        public int rest() {
            return 12;
        }
    }

    /** Swings its hips out and lets the tail follow. */
    private final class Tail extends Move {
        Tail() {
            super("tail", 14, 14, 12);
        }

        @Override
        public void start() {
            super.start();
            boss.side(boss.gap(prey()) > 0 ? 1 : -1);
        }

        @Override
        public void active(int t) {
            if (t == 1) boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 3F, 0.4F);
            if (t < 3 || t > 8) return;
            for (int i = 2; i < boss.gait.now.tail.length; i++) for (LivingEntity e : boss.challengers())
                if (e.getBoundingBox().inflate(0.7, 1.4, 0.7).contains(boss.gait.now.tail[i])) boss.strike(e, 8, away(e, 1.1, 0.35));
        }

        @Override
        public int rest() {
            return 14;
        }
    }

    // ------------------------------------------------------------------ the wall

    private final class Flinch extends Move {
        Flinch() {
            super("flinch", 3, 24, 1);
        }

        @Override
        public void active(int t) {
            if (t % 4 == 0) boss.darts(ForlornFossil.STREAK.get(), boss.throat(), 8, 0.7, 0.7);
            if (t % 8 == 0) boss.say(SoundEvents.RAVAGER_HURT, 3F, 0.5F);
            if (t > 8) boss.turnTo(prey(), 5);
        }

        @Override
        public void recover(int t) {
            boss.startMove(rampage);
        }
    }

    /** Blind with it. It follows you for a moment and then only goes straight, until there is a wall. */
    private final class Rampage extends Move {
        private Vec3 to = Vec3.ZERO;

        Rampage() {
            super("rampage", 5, 170, 1);
        }

        @Override
        public void active(int t) {
            if (t < 16) to = boss.position().add(prey().subtract(boss.position()).multiply(1, 0, 1).normalize().scale(60));
            boss.run(to, 0.74, t < 16 ? 4.5 : 0.8);
            if (t % 6 == 0) boss.say(SoundEvents.RAVAGER_STEP, 3F, 0.45F);
            if (t % 14 == 0) boss.say(SoundEvents.RAVAGER_HURT, 3F, 0.6F);
            if (t % 3 == 0) dust(boss.position(), 14, 0.9);
            trample(9, 1.3, 0.6);
            Vec3 wall = boss.pace() > 0.3 ? boss.wallAhead(3.4) : null;
            if (wall != null) hit(wall);
        }

        private void hit(Vec3 wall) {
            boss.breach(wall);
            boss.startMove(crash);
        }

        /** Out of road, whatever was in the way: that is a wall too. */
        @Override
        public void recover(int t) {
            hit(boss.gait.now.head.add(boss.forward().scale(2)));
        }
    }

    private final class Crash extends Move {
        Crash() {
            super("crash", 6, 92, 22);
        }

        @Override
        public void start() {
            super.start();
            boss.side(boss.getRandom().nextBoolean() ? 1 : -1);
            boss.crack();
        }

        @Override
        public void active(int t) {
            if (t == 6) {
                boss.shake(true);
                dust(boss.position(), 70, 2);
                boss.say(SoundEvents.GENERIC_EXPLODE, 1.5F, 0.7F);
            }
            if (t % 20 == 10) boss.say(SoundEvents.RAVAGER_STUNNED, 2F, 0.6F);
            if (t % 6 == 0) boss.burst(ParticleTypes.CRIT, boss.gait.now.head.add(0, 1.4, 0), 5, 0.8, 0.1);
            if (t == 40 && boss.cracks() >= FossilBoss.WALLS) boss.startMove(shatter);
        }

        @Override
        public void recover(int t) {
            boss.dash(boss.forward().scale(-0.12));
        }
    }

    /** It gets up, and its face does not. */
    private final class Shatter extends Move {
        Shatter() {
            super("shatter", 24, 34, 14);
        }

        @Override
        public void windup(int t) {
            if (t % 4 == 0) {
                boss.say(SoundEvents.BONE_BLOCK_BREAK, 2.5F, 0.4F + t * 0.02F);
                boss.burst(ParticleTypes.SMALL_FLAME, boss.gait.now.head.add(boss.gait.now.headWay), 14, 1, 0.06);
            }
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.loseFace();
                boss.roar(0.8F);
                for (LivingEntity e : boss.challengers()) if (e.distanceTo(boss) < 8) boss.strike(e, 5, away(e, 1.3, 0.5));
            }
            if (t % 4 == 0) boss.darts(ForlornFossil.STREAK.get(), boss.throat(), 18, 1, 0.8);
        }

        @Override
        public void recover(int t) {
            if (t == 12) boss.setPhase(1);
        }
    }

    // ------------------------------------------------------------------ without it

    /** Up on its hind legs and down: ribs burst out of the floor in rings, with gaps that turn from ring to ring. */
    private final class Quake extends Move {
        Quake() {
            super("quake", 26, 14, 34);
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), t < 14 ? 5 : 1);
            if (t == 2) boss.say(SoundEvents.RAVAGER_ROAR, 2F, 0.8F);
        }

        @Override
        public void active(int t) {
            if (t != FossilPoses.STOMP) return;
            Vec3 at = boss.gait.now.foot[0].lerp(boss.gait.now.foot[1], 0.5);
            boss.say(SoundEvents.GENERIC_EXPLODE, 2.5F, 0.6F);
            boss.shake(true);
            dust(at, 120, 2);
            for (LivingEntity e : boss.challengers()) if (e.position().distanceTo(at) < 3) boss.strike(e, 10, away(e, 0.9, 0.6));
            double turn = boss.getRandom().nextDouble() * 360;
            int way = boss.getRandom().nextBoolean() ? 1 : -1;
            for (int ring = 0; ring < 5; ring++) {
                double r = 3.6 + ring * 2.7;
                int n = (int) (r * 4.4);
                for (int i = 0; i < n; i++) {
                    double a = i * 360.0 / n, gap = Math.abs(Mth.wrapDegrees((a - turn - way * ring * 26) * 3)) / 3;       // three gaps
                    if (gap < 13 + 26 / r) continue;
                    Vec3 out = Gait.forward(a), p = at.add(out.scale(r));
                    if (p.subtract(boss.middle()).horizontalDistance() < FossilBoss.ARENA + 3) GroundSpike.raise(boss, GroundSpike.RIB, p, out, 3 + ring * 7, 1 + ring * 0.06F);
                }
            }
        }
    }

    /** What is left of its horns: three thrusts, each from the other side. */
    private final class Gore extends Move {
        Gore() {
            super("gore", 30, FossilPoses.THRUST * 3, 14);
        }

        @Override
        public void start() {
            super.start();
            boss.side(boss.getRandom().nextBoolean() ? 1 : -1);
        }

        @Override
        public void windup(int t) {
            if (far() > 4.8) boss.run(prey(), 0.5, 7);
            else boss.turnTo(prey(), 7);
            if (t >= 10 && far() < 5.2) boss.nextStage();
        }

        @Override
        public void active(int t) {
            int k = t % FossilPoses.THRUST;
            boss.turnTo(prey(), k < 4 ? 8 : 2);
            if (k == 2) {
                boss.dash(boss.forward().scale(0.55));
                boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 2.5F, 0.5F);
            }
            if (k == 5) for (LivingEntity e : ahead(4.9, 0.5)) boss.strike(e, 8, away(e, 0.7, 0.3));
        }
    }

    /** It calls, and out of every wall it has broken the herd comes running. */
    private final class Stampede extends Move {
        private Vec3 at = Vec3.ZERO;

        Stampede() {
            super("stampede", 26, 100, 14);
        }

        @Override
        public void start() {
            super.start();
            herdAt = boss.tickCount;
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 4);
            if (t == 4) boss.roar(0.9F);
        }

        @Override
        public void active(int t) {
            boss.lookAt = prey();
            List<Vec3> doors = new ArrayList<>();
            for (BlockPos p : boss.breaches) doors.add(Vec3.atBottomCenterOf(p));
            while (doors.size() < 2) doors.add(boss.middle().add(Gait.forward(doors.size() * 180 + 40).scale(FossilBoss.ARENA + 1)));
            int every = boss.phaseIndex() == 2 ? 13 : 18;
            int row = t / every;
            Vec3 door = doors.get(row % doors.size());
            if (t % every == 0) {
                at = prey();
                boss.level().playSound(null, BlockPos.containing(door), SoundEvents.RAVAGER_ROAR, boss.getSoundSource(), 2F, 1.2F);
            }
            Vec3 way = at.subtract(door).multiply(1, 0, 1).normalize(), left = new Vec3(way.z, 0, -way.x), from = door.add(boss.middle().subtract(door).multiply(1, 0, 1).normalize().scale(1.6));
            if (t % every < 9) boss.burst(boss.soil(), from.add(way.scale(1 + (t % every) * 2.2)), 10, 1.6, 0.05);          // the ground shakes where they will run
            if (t % every != 9) return;
            for (int i = -1; i <= 1; i++) {
                Vec3 p = from.add(left.scale(i * 2.5 + (row % 2 == 0 ? 0 : 1.25)));
                HerdBeast.send(boss, new Vec3(p.x, boss.middle().y + 0.05, p.z), way, 66);
            }
        }
    }

    /** Digs a piece of its own face out of the floor and throws it. */
    private final class Fling extends Move {
        @Nullable
        private FacePiece piece;

        Fling() {
            super("fling", 80, 12, 14);
        }

        @Override
        public void start() {
            super.start();
            piece = null;
            for (FacePiece p : boss.pieces()) if (p.stands() && (piece == null || p.distanceTo(boss) < piece.distanceTo(boss))) piece = p;
            boss.side(boss.getRandom().nextBoolean() ? 1 : -1);
        }

        @Override
        public void windup(int t) {
            if (piece == null || !piece.stands()) {
                boss.endMove();
                return;
            }
            Vec3 to = piece.position();
            if (boss.gait.now.head.subtract(to).horizontalDistance() > 2.4) boss.run(to, 0.55, 8);
            else {
                boss.turnTo(to, 8);
                if (t > 6 && Math.abs(boss.gap(to)) < 25) boss.nextStage();
            }
        }

        @Override
        public void active(int t) {
            if (t != 3 || piece == null || !piece.stands()) return;
            LivingEntity e = boss.nearest();
            piece.hurl(e == null ? prey() : e.position().add(e.getDeltaMovement().multiply(8, 0, 8)));
            boss.say(SoundEvents.GOAT_LONG_JUMP, 3F, 0.5F);
            boss.say(SoundEvents.TRIDENT_THROW, 3F, 0.5F);
        }
    }

    /** Right round the wall at a gallop, leaning in, ribs breaking out behind it. Then it has to wait for the room to stop. */
    private final class WallRun extends Move {
        WallRun() {
            super("wallrun", 34, 120, 56);
        }

        @Override
        public void start() {
            super.start();
            Vec3 out = boss.position().subtract(boss.middle());
            boss.side(out.cross(boss.forward()).y > 0 ? -1 : 1);
        }

        private void round(double speed) {
            Vec3 out = boss.position().subtract(boss.middle()).multiply(1, 0, 1);
            double a = Math.toRadians(Gait.yawOf(out.lengthSqr() < 0.1 ? boss.forward() : out)) + boss.side() * 0.42;
            boss.run(boss.middle().add(new Vec3(-Math.sin(a), 0, Math.cos(a)).scale(16.5)), speed, 8);
        }

        @Override
        public void windup(int t) {
            round(0.4);
            if (t == 2) boss.say(SoundEvents.RAVAGER_ROAR, 3F, 0.7F);
        }

        @Override
        public void active(int t) {
            round(0.72);
            trample(9, 1.1, 0.5);
            if (t % 6 == 0) boss.say(SoundEvents.RAVAGER_STEP, 3F, 0.5F);
            if (t % 7 != 0) return;
            Vec3 in = boss.middle().subtract(boss.position()).multiply(1, 0, 1).normalize();
            for (int i = 1; i <= 4; i++) GroundSpike.raise(boss, GroundSpike.RIB, boss.position().add(in.scale(0.8 + i * 2.2)), in, 4 + i * 4, 0.95F);
        }

        @Override
        public void recover(int t) {
            if (t % 16 == 0) boss.say(SoundEvents.RAVAGER_STUNNED, 2F, 0.7F);
        }
    }

    /** Lets go of itself, runs under the floor as so many bones, and comes up under you. */
    private final class Crumble extends Move {
        private static final int RISES = 48;

        Crumble() {
            super("crumble", 16, 60, 20);
        }

        @Override
        public void windup(int t) {
            if (t % 3 == 0) boss.say(SoundEvents.BONE_BLOCK_BREAK, 2F, 0.7F);
        }

        @Override
        public void active(int t) {
            if (t < RISES - 10) {
                Vec3 to = boss.inside(prey().subtract(boss.forward().scale(1.5)), 1), d = to.subtract(boss.position()).multiply(1, 0, 1);
                boss.turnTo(prey(), 6);
                boss.dash(d.length() < 0.3 ? Vec3.ZERO : d.normalize().scale(Math.min(0.42, d.length() * 0.2)));
                if (t % 2 == 0) dust(boss.position(), 18, 1.3);
                if (t % 5 == 0) boss.say(SoundEvents.SKELETON_STEP, 2.5F, 0.5F);
            } else if (t < RISES) {
                boss.dash(Vec3.ZERO);
                dust(boss.position().add(boss.forward().scale(1.5)), 30, 1.6);
                if (t % 4 == 0) boss.shake(false);
            }
            if (t != RISES) return;
            boss.roar(1.1F);
            Vec3 at = boss.position().add(boss.forward().scale(1.2));
            dust(at, 140, 2);
            for (LivingEntity e : boss.challengers()) if (e.position().subtract(at).horizontalDistance() < 3.6 && Math.abs(e.getY() - boss.getY()) < 3) boss.strike(e, 11, away(e, 0.5, 0.95));
            for (int i = 0; i < 14; i++) {
                Vec3 out = Gait.forward(i * 360.0 / 14);
                GroundSpike.raise(boss, GroundSpike.RIB, at.add(out.scale(4.4)), out, 4, 1.1F);
            }
        }
    }

    private final class Stagger extends Move {
        Stagger() {
            super("stagger", 5, 64, 12);
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.say(SoundEvents.RAVAGER_STUNNED, 3F, 0.6F);
                dust(boss.position(), 50, 1.6);
            }
            if (t % 7 == 0) boss.darts(ForlornFossil.STREAK.get(), boss.throat(), 5, 0.3, 0.6);
        }
    }

    /** One last call. Nobody comes, the amber goes out, and it is only bones. */
    private final class Death extends Move {
        Death() {
            super("death", 40, 84, 16);
        }

        @Override
        public void windup(int t) {
            if (t == 2) boss.say(SoundEvents.RAVAGER_ROAR, 4F, 0.4F);
        }

        @Override
        public void active(int t) {
            if (t > 26 && t % 4 == 0) boss.say(SoundEvents.BONE_BLOCK_FALL, 3F, 0.5F + boss.getRandom().nextFloat() * 0.4F);
            if (t % 5 == 0) boss.burst(ParticleTypes.SMALL_FLAME, boss.throat(), 6, 0.3, 0.03);
            if (t == 44) {
                boss.shake(true);
                dust(boss.position(), 120, 2.4);
            }
        }

        @Override
        public void recover(int t) {
            if (t != 14) return;
            boss.darts(ForlornFossil.STREAK.get(), boss.position().add(0, 0.8, 0), 50, 1.1, 1);
            boss.say(SoundEvents.CANDLE_EXTINGUISH, 4F, 0.5F);
            boss.end();
        }
    }
}
