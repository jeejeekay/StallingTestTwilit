package IGoByJake.forlornfossil.cratersting;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.boss.BossMove;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Everything the Cratersting does, and how it chooses. It reacts to where you are: under it, beside it, behind it or
 * out of reach. From the second stretch it throws diamonds round you and leaps from one to the next; at half its health its young come
 * off its back, and it waltzes.
 */
final class StingMoves {
    private final Cratersting boss;
    final Move wake, swipe, maul, sting, hurl, pelt, pivot, scuttle, vault, guard, press, constellation, brood, waltz, collapse, rise, shed, death;
    private final List<StarSeed> seeds = new ArrayList<>();
    /** One leap from diamond to diamond, and how much of that it crouches. */
    static final int HOP = 40, CROUCH = 20;
    private boolean owes;
    private int starsAgain, broodAgain, guardAgain;

    StingMoves(Cratersting boss) {
        this.boss = boss;
        wake = new Wake();
        swipe = new Swipe();
        maul = new Maul();
        sting = new Sting();
        hurl = new Hurl();
        pelt = new Pelt();
        pivot = new Pivot();
        scuttle = new Scuttle();
        vault = new Vault();
        guard = new Guard();
        press = new Press();
        constellation = new Constellation();
        brood = new Brood();
        waltz = new Waltz();
        collapse = new Collapse();
        rise = new Rise();
        shed = new Shed();
        death = new Death();
    }

    List<BossMove<?>> all() {
        return List.of(wake, swipe, maul, sting, hurl, pelt, pivot, scuttle, vault, guard, press, constellation, brood, waltz, collapse, rise, shed, death);
    }

    /** What to do about the nearest one, from where they stand. */
    @Nullable
    BossMove<?> next() {
        LivingEntity e = boss.nearest();
        if (e == null) return null;
        String last = boss.lastMove();
        int phase = boss.phaseIndex(), now = boss.tickCount;
        if (last.equals("collapse")) return rise;
        if (owes && boss.young() > 0) return brood;
        double far = e.position().subtract(boss.position()).horizontalDistance();
        float gap = Math.abs(boss.gap(e.position()));
        if (far < 2.3 && !last.equals("press")) return press;
        if (gap > 120) return phase >= 1 && !last.equals("vault") && boss.getRandom().nextInt(100) < 25 ? vault : pivot;
        if (gap > 55) return pivot;
        if (last.equals("scuttle")) return far < 6 ? boss.getRandom().nextBoolean() ? swipe : sting : boss.getRandom().nextBoolean() ? pelt : vault;     // it came round for a reason
        List<Move> hat = new ArrayList<>();
        if (far < 6) {
            put(hat, swipe, 5);
            put(hat, maul, 3);
            put(hat, sting, 4);
            if (now > guardAgain) put(hat, guard, 3);
        } else {
            put(hat, sting, far < 9 ? 3 : 0);
            put(hat, maul, far < 8 ? 2 : 0);
            put(hat, scuttle, 3);
            put(hat, pelt, 5);
            put(hat, vault, far > 8 ? 4 : 2);
        }
        if (phase >= 1 && now > starsAgain) put(hat, constellation, 9);
        if (phase >= 1 && boss.young() > 0 && now > broodAgain) put(hat, brood, 5);
        if (phase >= 2) put(hat, waltz, 8);
        hat.removeIf(m -> m.id.equals(last));
        return hat.isEmpty() ? swipe : hat.get(boss.getRandom().nextInt(hat.size()));
    }

    private void put(List<Move> hat, Move m, int times) {
        for (int i = 0; i < Math.round(times * 2 * boss.fresh(m.id)); i++) hat.add(m);
    }

    /** Takes its stars down. */
    void clear() {
        seeds.forEach(StarSeed::shatter);
        seeds.clear();
    }

    abstract class Move extends BossMove<Cratersting> {
        /** Each blow lands on someone once. */
        final Set<LivingEntity> struck = new HashSet<>();

        Move(String id, int windup, int active, int recover) {
            super(StingMoves.this.boss, id, windup, active, recover);
        }

        @Override
        public int rest() {
            return 8 - 3 * boss.phaseIndex();
        }

        Vec3 prey() {
            LivingEntity e = boss.nearest();
            return e == null ? boss.position().add(boss.forward().scale(5)) : e.position();
        }

        /** Where they will be in so many ticks. */
        Vec3 ahead(double ticks) {
            LivingEntity e = boss.nearest();
            return e == null ? prey() : boss.inside(boss.ahead(e, ticks), 0.5);
        }

        double far() {
            return prey().subtract(boss.position()).horizontalDistance();
        }

        Vec3 toPrey() {
            Vec3 d = prey().subtract(boss.position()).multiply(1, 0, 1);
            return d.lengthSqr() < 0.01 ? boss.forward() : d.normalize();
        }

        /** Hits everyone within a flat distance of a point on the ground. */
        boolean pound(Vec3 at, double r, float damage, double push, double lift) {
            boolean any = false;
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(at);
                if (Math.hypot(d.x, d.z) < r && d.y > -1.5 && d.y < 2) any |= blow(e, damage, out(d).scale(push).add(0, lift, 0));
            }
            return any;
        }

        boolean blow(LivingEntity e, float damage, Vec3 push) {
            return struck.add(e) && boss.strike(e, damage, push);
        }

        /** Whatever the tail runs into while it is moving fast. Low enough to jump. */
        void lash(float damage) {
            Rig.Frame f = boss.rig.now, b = boss.rig.before;
            for (LivingEntity e : boss.challengers()) {
                Vec3 at = e.position().add(0, 0.5, 0);
                for (int i = 2; i < Rig.TAIL; i++) {
                    Vec3 p = nearest(f.tail[i], f.tail[i + 1], at), was = b.tail[i].lerp(b.tail[i + 1], 0.5), moved = f.tail[i].lerp(f.tail[i + 1], 0.5).subtract(was);
                    if (p.y > e.getBoundingBox().maxY + 0.3 || p.y < e.getY() - 0.7 || Math.hypot(p.x - at.x, p.z - at.z) > 1.15 || Rig.flat(moved) < 0.28) continue;
                    blow(e, damage, out(moved).scale(1.1).add(0, 0.4, 0));
                    break;
                }
            }
        }

        /** Spikes break out in a line. */
        void furrow(Vec3 from, Vec3 way, int count, double gap, int wait) {
            for (int i = 1; i <= count; i++) spike(from.add(way.scale(i * gap)), wait + (int) (i * 1.4), 1 + i * 0.05F);
        }

        void ring(Vec3 at, double r, int count, int wait) {
            double turn = boss.getRandom().nextDouble() * 6;
            for (int i = 0; i < count; i++) {
                double a = turn + Math.PI * 2 * i / count;
                spike(at.add(Math.cos(a) * r, 0, Math.sin(a) * r), wait, 1.1F);
            }
        }

        void spike(Vec3 at, int wait, float size) {
            if (at.subtract(boss.middle()).horizontalDistance() < Cratersting.ARENA + 4) StarSpike.raise(boss, at, wait, size);
        }

        /** Shows where something is about to come down: the red cross grows for so many ticks. */
        void warn(Vec3 at, double r, int ticks) {
            IGoByJake.forlornfossil.entity.Field.warn(boss, new Vec3(at.x, boss.rigGround(at), at.z), r, ticks);
        }

        void boom(Vec3 at, boolean big) {
            boss.level().playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE, boss.getSoundSource(), big ? 2.2F : 1.2F, big ? 0.7F : 1.1F);
            boss.burst(boss.rock(), at.add(0, 0.3, 0), big ? 90 : 35, big ? 1.4 : 0.6, 0.35);
            boss.glints(at.add(0, 0.3, 0), big ? 22 : 9, 0.8, 0.35);
            boss.shake(big);
        }
    }

    private static Vec3 out(Vec3 d) {
        Vec3 f = d.multiply(1, 0, 1);
        return f.lengthSqr() < 0.001 ? new Vec3(1, 0, 0) : f.normalize();
    }

    private static Vec3 nearest(Vec3 a, Vec3 b, Vec3 p) {
        Vec3 d = b.subtract(a);
        return a.add(d.scale(Mth.clamp(p.subtract(a).dot(d) / Math.max(1.0E-6, d.lengthSqr()), 0, 1)));
    }

    // ------------------------------------------------------------------ waking

    /** The dust trembles, legs punch out of it pair by pair, and what looked like a boulder stands up. */
    private final class Wake extends Move {
        Wake() {
            super("wake", 60, 32, 18);
        }

        @Override
        public void windup(int t) {
            if (t % 9 == 0) {
                boss.shake(false);
                boss.say(SoundEvents.DEEPSLATE_BREAK, 2F, 0.5F + t * 0.006F);
            }
            boss.burst(boss.rock(), boss.position().add(0, 0.2, 0), 6 + t / 5, 1.8, 0.1);
        }

        @Override
        public void active(int t) {
            if (t == 2) {
                boom(boss.position(), true);
                pound(boss.position(), 5, 3, 1.1, 0.4);
            }
            if (t == 9) {
                boss.say(SoundEvents.WARDEN_ROAR, 3F, 1.3F);
                boss.say(SoundEvents.SPIDER_DEATH, 3F, 0.4F);
            }
            if (t >= 9 && t % 4 == 0) boss.glints(boss.position().add(0, 3, 0), 16, 1.0, 0.5);
            if (t >= 9 && t % 5 == 0) boss.say(SoundEvents.CHAIN_PLACE, 2F, 0.6F);          // claws clacking
        }
    }

    // ------------------------------------------------------------------ claws

    /** One claw, then the other, its whole front twisting into each. */
    private final class Swipe extends Move {
        Swipe() {
            super("swipe", 18, 30, 10);
        }

        @Override
        public void start() {
            boss.side(boss.gap(prey()) > 0 ? -1 : 1);
            struck.clear();
        }

        @Override
        public void windup(int t) {
            if (t < 8) {
                boss.bear(prey(), 7);
                if (far() > 4) boss.wish(toPrey().scale(0.38));
            }
            if (t == 8) warn(boss.position().add(boss.forward().scale(Mth.clamp(far(), 2.8, 4.4))), 1.9, 12);
            if (t == 2) boss.say(SoundEvents.RAVAGER_ATTACK, 1.5F, 0.6F);
        }

        @Override
        public void active(int t) {
            boolean second = t >= Poses.SECOND;
            int q = second ? t - Poses.SECOND : t, hand = (boss.side() > 0) != second ? 0 : 1;
            if (q == 0) {
                struck.clear();
                boss.dash(boss.forward().scale(Mth.clamp((far() - 3.6) * 0.28, 0.06, 0.42)));
                boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 2.2F, 0.5F);
            }
            if (!second && q > 6 && q < 11) boss.bear(ahead(8), 9);
            if (!second && q == 11) warn(boss.position().add(boss.forward().scale(Mth.clamp(far(), 2.8, 4.4))), 1.9, 8);
            if (q < 1 || q > 6) return;
            Rig.Frame f = boss.rig.now;
            Vec3 tip = f.wrist[hand].add(f.handWay[hand].scale(1.7));
            for (LivingEntity e : boss.challengers()) {                  // the whole forearm, so there is no safe spot right up against it
                Vec3 at = e.getBoundingBox().getCenter(), p = nearest(f.elbow[hand], tip, at);
                if (Math.hypot(p.x - at.x, p.z - at.z) < 1.4 && Math.abs(p.y - at.y) < 1.7) blow(e, 9, Rig.turn(boss.forward(), hand == 0 ? 60 : -60).scale(0.9).add(0, 0.35, 0));
            }
        }
    }

    /** The big claw goes up, and comes down hard enough to split the ground open in front of it. */
    private final class Maul extends Move {
        Maul() {
            super("maul", 22, 8, 20);
        }

        @Override
        public void start() {
            struck.clear();
        }

        @Override
        public void windup(int t) {
            if (t < 6) {
                boss.bear(ahead(14), 7);
                boss.aim(boss.position().add(boss.forward().scale(Mth.clamp(far(), 3.6, 5.2))).add(Rig.left(boss.getYRot()).scale(-0.6)));
            }
            if (t == 3) boss.say(SoundEvents.RAVAGER_STUNNED, 1.8F, 0.5F);
            if (t == 6) warn(boss.aim(), 2.4, 18);
        }

        @Override
        public void active(int t) {
            if (t != 2) return;
            Vec3 at = boss.aim(), way = boss.forward();
            boom(at, true);
            boss.say(SoundEvents.AMETHYST_CLUSTER_BREAK, 3F, 0.5F);
            pound(at, 2.4, 13, 0.7, 0.5);
            for (int i = boss.phaseIndex() == 0 ? 0 : -1; i <= (boss.phaseIndex() == 0 ? 0 : 1); i++) furrow(at, Rig.turn(way, i * 24), 9, 1.3, 2);
            if (boss.phaseIndex() == 2) ring(at, 3, 9, 14);
        }
    }

    // ------------------------------------------------------------------ the sting

    /** Three jabs over its own head. One where you are, one where you are going, and the last goes in deep. */
    private final class Sting extends Move {
        private boolean landed;

        Sting() {
            super("sting", 16, Poses.JAB * 3, 8);
        }

        /** As near to them as the sting can reach. */
        private void track(boolean leads) {
            Vec3 d = (leads ? ahead(11) : prey()).subtract(boss.position()).multiply(1, 0, 1);
            double l = Mth.clamp(d.length(), 2.2, 4.4);
            Vec3 way = Math.abs(boss.gap(prey())) < 45 ? out(d) : boss.forward();
            boss.aim(boss.position().add(way.scale(l)));
        }

        @Override
        public void windup(int t) {
            boss.bear(prey(), 6);
            if (far() > 4) boss.wish(toPrey().scale(0.42));
            track(false);
            if (t == 3) boss.say(SoundEvents.SPIDER_AMBIENT, 2.5F, 0.4F);
        }

        @Override
        public void active(int t) {
            int k = t % Poses.JAB;
            if (k == 0) {
                struck.clear();
                landed = false;
            }
            if (k < 4) {
                boss.bear(prey(), 5.5F);
                if (far() > 4) boss.wish(toPrey().scale(0.42));
                track(t / Poses.JAB == 1);
            }
            if (k == 4) warn(boss.aim(), 1.5, Poses.JAB_LANDS - 4);
            if (k == Poses.JAB_LANDS - 3) boss.say(SoundEvents.TRIDENT_THROW, 2.5F, 0.5F);
            if (k != Poses.JAB_LANDS) return;
            boom(boss.aim(), false);
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(boss.aim());
                if (Math.hypot(d.x, d.z) < 1.55 && Math.abs(d.y) < 2 && blow(e, 10, out(d).scale(0.5).add(0, 0.3, 0))) {
                    landed = true;
                    e.addEffect(new MobEffectInstance(MobEffects.POISON, 70, 1), boss);
                }
            }
            if (boss.phaseIndex() >= 1) ring(boss.aim(), 1.9, 5, 6);
            if (t / Poses.JAB == 2 && !landed) ring(boss.aim(), 3.2, 9, 14);           // deep in: the ground breaks up round it
        }
    }

    /** Folds up, and throws both claws and its tail out all at once. It hurts nobody, and it clears the space all round it. */
    private final class Hurl extends Move {
        Hurl() {
            super("hurl", 7, 6, 8);
        }

        @Override
        public void start() {
            boss.say(SoundEvents.SPIDER_HURT, 2.5F, 0.6F);
        }

        @Override
        public void active(int t) {
            if (t != 1) return;
            boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 3F, 0.5F);
            boss.burst(boss.rock(), boss.position().add(0, 0.3, 0), 50, 2.2, 0.3);
            boss.glints(boss.position().add(0, 0.8, 0), 26, 1.1, 0.05);
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(boss.position());
                if (d.horizontalDistance() < 7 && Math.abs(d.y) < 4) boss.shove(e, out(d).scale(1.6).add(0, 0.4, 0));
            }
        }

        @Override
        public int rest() {
            return 1;
        }
    }

    /** Stabs its tail into the ground beside it again and again, and each time a spike comes up at your feet, or just ahead of them. The last ones close a ring. */
    private final class Pelt extends Move {
        Pelt() {
            super("pelt", 12, 48, 10);
        }

        @Override
        public void start() {
            boss.aim(boss.position().add(boss.forward().scale(2.4)).add(Rig.left(boss.getYRot()).scale(boss.getRandom().nextBoolean() ? 1.9 : -1.9)));
            boss.say(SoundEvents.SPIDER_AMBIENT, 2.5F, 0.6F);
        }

        @Override
        public void windup(int t) {
            boss.bear(prey(), 6);
        }

        @Override
        public void active(int t) {
            boss.bear(prey(), 3);
            if (t % 6 != 0) return;
            boom(boss.aim(), false);
            Vec3 at = t % 12 == 0 ? prey() : ahead(16);
            if (t < 42) {
                spike(at, 14, 1.35F);
                Vec3 way = out(at.subtract(boss.position()));
                if (boss.phaseIndex() >= 1) for (int i = -1; i <= 1; i += 2) spike(at.add(Rig.turn(way, 90).scale(i * 1.7)), 18, 1.05F);
            } else ring(prey(), 2.8, 11, 16);
        }
    }

    // ------------------------------------------------------------------ turning and travelling

    /** Someone is behind it. The legs reach round first, the body coils, and it comes about in heaves, tail lashing. */
    private final class Pivot extends Move {
        Pivot() {
            super("pivot", 10, 36, 9);
        }

        @Override
        public void start() {
            struck.clear();
            boss.side(boss.gap(prey()) > 0 ? 1 : -1);
            boss.say(SoundEvents.SPIDER_HURT, 2F, 0.5F);
        }

        @Override
        public void active(int t) {
            if (t == 0) boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 2.5F, 0.4F);
            boss.bear(prey(), 11 + boss.phaseIndex());
            lash(8);
            if (t > 8 && Math.abs(boss.gap(prey())) < 8) boss.nextStage();
        }

        @Override
        public void recover(int t) {
            boss.bear(prey(), 6);
            lash(8);
        }

        @Override
        public int rest() {
            return 3;                                              // it turned round to do something about you
        }
    }

    /** Low and quick, sideways round you or in toward you. */
    private final class Scuttle extends Move {
        private int way = 1;

        Scuttle() {
            super("scuttle", 5, 24, 1);
        }

        @Override
        public void start() {
            way = boss.getRandom().nextBoolean() ? 1 : -1;
            boss.side(way);
            boss.say(SoundEvents.SPIDER_AMBIENT, 2F, 0.6F);
        }

        @Override
        public void windup(int t) {
            boss.bear(prey(), 6);
        }

        @Override
        public void active(int t) {
            double in = Mth.clamp((far() - 4.6) * 0.3, -0.6, 1);
            boss.wish(toPrey().scale(in).add(Rig.turn(toPrey(), way * 90).scale(1 - Math.abs(in) * 0.7)).normalize().scale(0.46 + 0.05 * boss.phaseIndex()));
            boss.bear(prey(), 7.5F);
            if (t % 8 == 5) spike(ahead(14), 14, 1.2F);
            if (t > 10 && Math.abs(in) < 0.1 && far() < 5.2 && boss.getRandom().nextInt(8) == 0) boss.nextStage();
        }

        @Override
        public int rest() {
            return 1;
        }
    }

    /** Drives its sting into the ground and throws its whole body over it, to land behind you. */
    private final class Vault extends Move {
        private Vec3 from = Vec3.ZERO, to = Vec3.ZERO;
        private float yaw, turn;

        Vault() {
            super("vault", 28, 22, 16);
        }

        @Override
        public void start() {
            struck.clear();
            boss.say(SoundEvents.TRIDENT_THROW, 3F, 0.4F);
            plan();
        }

        private void plan() {
            from = boss.position();
            Vec3 d = out(ahead(18).subtract(from));
            to = boss.inside(from.add(d.scale(Mth.clamp(far() + 3.4, 6, 10))), 1);
            boss.aim(from.lerp(to, 0.5));
        }

        @Override
        public void windup(int t) {
            if (t < 9) {
                boss.bear(prey(), 4);
                plan();
            }
            if (t == 9) {
                boom(boss.aim(), false);
                warn(to, 3.8, 19 + 22);
            }
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                from = boss.position();
                yaw = boss.getYRot();
                Vec3 back = prey().subtract(to);
                if (back.horizontalDistance() < 1) back = from.subtract(to);
                turn = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(back.z, back.x)) - 90 - yaw);
                boss.setNoGravity(true);
                boss.noPhysics = true;
                boss.say(SoundEvents.TRIDENT_RIPTIDE_2, 3F, 0.6F);
            }
            double q = (t + 1) / 22.0;
            Vec3 p = from.lerp(new Vec3(to.x, boss.rigGround(to), to.z), q);
            boss.held = true;
            boss.setPos(p.x, p.y + 4 * q * (1 - q) * 4.6, p.z);
            boss.setDeltaMovement(Vec3.ZERO);
            boss.swung(yaw + turn * (float) Rig.ease(q));                 // swung round by the tail it hangs from
        }

        @Override
        public void recover(int t) {
            if (t != 0) return;
            down();
            boom(boss.position(), true);
            pound(boss.position(), 4, 12, 1.0, 0.55);
            if (boss.phaseIndex() >= 1) ring(boss.position(), 5, 12, 5);
        }

        private void down() {
            boss.setNoGravity(false);
            boss.noPhysics = false;
        }

        @Override
        public void stop() {
            down();
        }
    }

    /** Claws crossed: nothing from the front gets through. It keeps its face to you as well as its legs let it. */
    private final class Guard extends Move {
        Guard() {
            super("guard", 8, 48, 12);
        }

        @Override
        public void start() {
            boss.blocked = boss.flanked = 0;
            struck.clear();
            guardAgain = boss.tickCount + 420;
            boss.say(SoundEvents.SHIELD_BLOCK, 2F, 0.5F);
        }

        @Override
        public void windup(int t) {
            boss.bear(prey(), 6);
        }

        @Override
        public void active(int t) {
            boss.bear(prey(), 4.6F + boss.phaseIndex() * 0.5F);
            boss.wish(toPrey().scale(far() < 3.8 ? -0.08 : far() > 5.5 ? 0.12 : 0));
            if (boss.flanked >= 2) boss.startMove(pivot);
            else if (boss.blocked >= 3 || t > 24 && far() < 4.6 && Math.abs(boss.gap(prey())) < 30) boss.nextStage();
        }

        @Override
        public void recover(int t) {
            if (t == 0) boss.dash(boss.forward().scale(0.45));
            if (t != 2) return;
            boss.say(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 3F, 0.5F);
            boss.burst(boss.rock(), boss.position().add(boss.forward().scale(3.5)), 30, 1, 0.3);
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(boss.position());
                if (d.horizontalDistance() < 6 && Math.abs(boss.gap(e.position())) < 50 && Math.abs(d.y) < 2.5) blow(e, 9, out(d).scale(1.5).add(0, 0.45, 0));
            }
        }
    }

    /** For anyone who thinks it is safe underneath: up on tiptoe, and down. */
    private final class Press extends Move {
        Press() {
            super("press", 18, 6, 16);
        }

        @Override
        public void start() {
            struck.clear();
            boss.say(SoundEvents.SPIDER_AMBIENT, 2.5F, 0.5F);
        }

        @Override
        public void windup(int t) {
            if (t == 0) warn(boss.position(), 3.2, 20);
        }

        @Override
        public void active(int t) {
            if (t != 2) return;
            boom(boss.position(), true);
            pound(boss.position(), 3.2, 11, 1.2, 0.4);
            if (boss.phaseIndex() >= 1) ring(boss.position(), 4.4, 11, 5);
        }
    }

    // ------------------------------------------------------------------ stars and young

    /**
     * Throws diamonds off its back that lodge in the ground round you. Then it hooks its tail into the ground and flings
     * itself at them, one after another, and each it lands on goes up in splinters. The one it is making for shines, with
     * the cross under it: break that one before it gets there and it has nothing to land on.
     */
    private final class Constellation extends Move {
        private Vec3 from = Vec3.ZERO, to = Vec3.ZERO;
        private float yaw, turn;
        @Nullable
        private StarSeed next;

        Constellation() {
            super("constellation", 34, HOP * 7, 14);
        }

        @Override
        public void start() {
            clear();
            next = null;
            starsAgain = boss.tickCount + 560;
            boss.say(SoundEvents.AMETHYST_BLOCK_CHIME, 3F, 0.5F);
        }

        @Override
        public void windup(int t) {
            boss.bear(prey(), 5);
            if (t != 6) return;
            int n = boss.phaseIndex() >= 2 ? 6 : 4;
            Vec3 c = boss.inside(prey().lerp(boss.middle(), 0.3), 7);
            double at = boss.getRandom().nextDouble() * 6;
            for (int i = 0; i < n; i++) {
                double a = at + Math.PI * 2 * i / n, r = 6.5 + (i % 2) * 1.5;
                Vec3 p = boss.inside(c.add(Math.cos(a) * r, 0, Math.sin(a) * r), 2);
                warn(p, 0.8, 26);
                seeds.add(StarSeed.fling(boss, p, 26));
            }
            boss.say(SoundEvents.FIREWORK_ROCKET_BLAST_FAR, 3F, 0.6F);
            boss.glints(boss.position().add(0, 3, 0), 24, 0.9, 1);
        }

        /** The next one, farthest first so that it crosses the crater. */
        private void aims() {
            seeds.removeIf(StarSeed::isRemoved);
            next = null;
            for (StarSeed s : seeds) if (next == null || s.distanceTo(boss) > next.distanceTo(boss)) next = s;
            if (next == null) {
                boss.nextStage();
                return;
            }
            next.state(StarSeed.BURNING);
            from = boss.position();
            to = next.position();
            boss.aim(from.lerp(to, 0.4));
            warn(to, 3.4, HOP - 1);
            boss.say(SoundEvents.TRIDENT_THROW, 3F, 0.4F);
        }

        @Override
        public void active(int t) {
            int k = t % HOP;
            if (k == 0) aims();
            if (next == null) return;
            if (k < CROUCH) {
                boss.bear(to, 7);
                if (k == 9) boom(boss.aim(), false);
                return;
            }
            if (k == CROUCH) {
                struck.clear();
                from = boss.position();
                yaw = boss.getYRot();
                Vec3 back = prey().subtract(to);
                turn = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(back.z, back.x)) - 90 - yaw);
                boss.setNoGravity(true);
                boss.noPhysics = true;
                boss.say(SoundEvents.TRIDENT_RIPTIDE_2, 3F, 0.6F);
            }
            double q = (k - CROUCH + 1.0) / (HOP - CROUCH);
            Vec3 p = from.lerp(new Vec3(to.x, boss.rigGround(to), to.z), q);
            boss.held = true;
            boss.setPos(p.x, p.y + 4 * q * (1 - q) * 4.2, p.z);
            boss.setDeltaMovement(Vec3.ZERO);
            boss.swung(yaw + turn * (float) Rig.ease(q));
            if (k != HOP - 1) return;
            down();
            boom(boss.position(), true);
            if (next.isRemoved()) {                                 // nothing there to catch it
                next = null;
                boss.fall();
                return;
            }
            next.shatter();
            pound(boss.position(), 3.6, 11, 1.0, 0.5);
            ring(boss.position(), 4.6, 9, 14);
        }

        private void down() {
            boss.setNoGravity(false);
            boss.noPhysics = false;
        }

        @Override
        public void stop() {
            down();
            clear();
        }
    }

    /** Shakes its young off its back. */
    private final class Brood extends Move {
        Brood() {
            super("brood", 14, 20, 10);
        }

        @Override
        public void start() {
            owes = false;
            broodAgain = boss.tickCount + 700;
            boss.say(SoundEvents.SPIDER_AMBIENT, 2F, 0.8F);
        }

        @Override
        public void active(int t) {
            if (t % 4 != 1 || boss.young() <= 0 || !(boss.level() instanceof ServerLevel l)) return;
            for (int i = 0; i < 2; i++) drop(l);
            boss.young(boss.young() - 1);
            boss.say(SoundEvents.AMETHYST_BLOCK_STEP, 2F, 1.2F);
        }

        private void drop(ServerLevel l) {
            StarMite mite = ForlornFossil.STAR_MITE.get().create(l);
            double a = boss.getRandom().nextDouble() * Math.PI * 2;
            Vec3 at = boss.rig.now.spine[1];
            mite.moveTo(at.x, at.y + 0.9, at.z, boss.getRandom().nextFloat() * 360, 0);
            mite.setDeltaMovement(Math.cos(a) * 0.4, 0.35, Math.sin(a) * 0.4);
            if (boss.nearest() != null) mite.setTarget(boss.nearest());
            l.addFreshEntity(mite);
        }
    }

    // ------------------------------------------------------------------ the waltz

    /**
     * Plants a claw and swings its whole weight round it, then plants the other and swings back the other way: across
     * the crater like a pair of compasses. Jump the tail, or go for the planted claw and bring it down.
     */
    private final class Waltz extends Move {
        private static final int SWING = 34, STEP = 9, BAR = SWING + STEP, SWINGS = 4;
        private Vec3 arm = Vec3.ZERO;
        private float yaw;
        private double total;

        Waltz() {
            super("waltz", 26, BAR * SWINGS - STEP, 18);
        }

        @Override
        public void start() {
            struck.clear();
            boss.tripped = 0;
            boss.side(boss.gap(prey()) > 0 ? -1 : 1);
            boss.say(SoundEvents.WARDEN_LISTENING_ANGRY, 3F, 0.7F);
        }

        private void plant() {
            boss.aim(boss.inside(boss.position().add(boss.forward().scale(3.3)).add(Rig.left(boss.getYRot()).scale(1.45 * boss.side())), 2));
        }

        private void stab() {
            boom(boss.aim(), false);
            pound(boss.aim(), 1.6, 8, 0.6, 0.4);
        }

        @Override
        public void windup(int t) {
            if (t < 11) {
                boss.bear(prey(), 6);
                plant();
            }
            if (t == 3) warn(boss.aim(), 1.6, 13);
            if (t == 16) stab();
        }

        @Override
        public void active(int t) {
            int k = t % BAR;
            if (k == 0) {
                arm = boss.position().subtract(boss.aim()).multiply(1, 0, 1);
                yaw = boss.getYRot();
                total = -boss.side() * reach();
                boss.tripped = 0;
                struck.clear();
                boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 3F, 0.35F);
                IGoByJake.forlornfossil.entity.Field.fan(boss, new Vec3(boss.aim().x, boss.rigGround(boss.aim()), boss.aim().z), Rig.turn(arm, total / 2), Math.min(180, Math.abs(Math.toDegrees(total)) / 2), arm.length() + 2, SWING - 4);
            }
            if (k < SWING) {
                double a = total * Rig.ease((k + 1.0) / SWING);
                Vec3 to = boss.aim().add(Rig.turn(arm, a));
                boss.held = true;
                boss.go(to.subtract(boss.position()));
                boss.swung((float) (yaw + a));
                lash(10);
                if (k > 3 && k < SWING - 3) pound(boss.position(), 2.1, 8, 0.9, 0.35);
            } else {
                boss.held = true;
                boss.go(Vec3.ZERO);
                if (k == SWING) {
                    boss.side(-boss.side());
                    plant();
                }
                if (k == SWING) warn(boss.aim(), 1.6, 6);
                if (k == SWING + 6) stab();
            }
        }

        /** How far round to go so that the next swing comes out nearest to them. */
        private double reach() {
            double best = 170, least = Double.MAX_VALUE;
            int s = boss.side();
            for (int a = 125; a <= 215; a += 10) {
                double y = yaw - s * a;
                Vec3 at = boss.aim().add(Rig.turn(arm, -s * a)), next = at.add(Rig.forward(y).scale(3.3)).add(Rig.left(y).scale(-1.45 * s));
                double off = next.subtract(prey()).horizontalDistance() + Math.max(0, next.subtract(boss.middle()).horizontalDistance() - Cratersting.ARENA + 3) * 3;
                if (off < least) {
                    least = off;
                    best = a;
                }
            }
            return best;
        }
    }

    // ------------------------------------------------------------------ falling, rising, changing, dying

    /** Too few legs. Down it goes, wide open. */
    private final class Collapse extends Move {
        Collapse() {
            super("collapse", 10, Cratersting.STUN, 4);
        }

        @Override
        public void start() {
            boss.say(SoundEvents.RAVAGER_STUNNED, 3F, 0.5F);
        }

        @Override
        public void windup(int t) {
            if (t == 7) boom(boss.position(), true);
        }

        @Override
        public void active(int t) {
            if (boss.comesRound()) boss.nextStage();
            if (t % 9 == 0) boss.glints(boss.rig.now.spine[1].add(0, 0.8, 0), 7, 0.4, 1.2);
            if (t % 16 == 0) boss.say(SoundEvents.WARDEN_HEARTBEAT, 3F, 1.3F);
        }

        @Override
        public int rest() {
            return 0;
        }
    }

    private final class Rise extends Move {
        Rise() {
            super("rise", 16, 8, 10);
        }

        @Override
        public void start() {
            struck.clear();
            boss.mendAll();
            boss.say(SoundEvents.AMETHYST_BLOCK_RESONATE, 3F, 0.6F);
        }

        @Override
        public void windup(int t) {
            if (t == 0) warn(boss.position(), 4.8, 17);
        }

        @Override
        public void active(int t) {
            if (t != 1) return;
            boom(boss.position(), true);
            pound(boss.position(), 4.8, 6, 1.5, 0.5);
            ring(boss.position(), 5.2, 12, 4);
        }
    }

    /** A stretch of the fight is over: rock flies off it, and more of the star shows. */
    private final class Shed extends Move {
        Shed() {
            super("shed", 16, 36, 10);
        }

        @Override
        public void start() {
            struck.clear();
            boss.mendAll();
            boss.young(3);
            owes = boss.phaseIndex() >= 2;                         // half gone: here they come
            starsAgain = broodAgain = 0;
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.say(SoundEvents.WARDEN_ROAR, 3.5F, 1.2F);
                boss.say(SoundEvents.GLASS_BREAK, 3F, 0.4F);
                pound(boss.position(), 8, 4, 1.4, 0.45);
            }
            if (t % 3 == 0) {
                boss.glints(boss.rig.now.spine[1].add(0, 1, 0), 24, 1.2, 0.6);
                boss.burst(boss.rock(), boss.rig.now.spine[1], 25, 1.2, 0.4);
            }
            if (t % 6 == 0) {
                boss.shake(false);
                double a = boss.getRandom().nextDouble() * Math.PI * 2, r = 4 + boss.getRandom().nextDouble() * 7;
                spike(boss.position().add(Math.cos(a) * r, 0, Math.sin(a) * r), 14, 1.4F);
                spike(prey(), 18, 1.2F);
            }
        }
    }

    /** The legs give out one by one. Last of all the star goes up. */
    private final class Death extends Move {
        Death() {
            super("death", 30, 84, 26);
        }

        @Override
        public void start() {
            boss.mendAll();
            boss.young(0);
            boss.say(SoundEvents.WARDEN_ROAR, 3.5F, 0.8F);
        }

        @Override
        public void windup(int t) {
            if (t % 6 == 0) boss.glints(boss.rig.now.centre, 10, 0.6, 1);
        }

        @Override
        public void active(int t) {
            boss.giveOut(t / 9);
            if (t % 9 == 0) boom(boss.rig.now.foot[t / 9 % 8], false);
            if (t % 14 == 0) boss.say(SoundEvents.WARDEN_HEARTBEAT, 3F, 1.2F - t * 0.007F);
        }

        @Override
        public void recover(int t) {
            Vec3 heart = boss.rig.now.spine[1].add(0, 0.8, 0);
            boss.glints(heart, 4, 0.2 + t * 0.03, 3);
            if (t == 2) boss.say(SoundEvents.BEACON_DEACTIVATE, 3F, 0.6F);
            if (t < 24) return;
            boss.glints(heart, 70, 1.6, 1);
            boss.burst(ParticleTypes.EXPLOSION_EMITTER, heart, 1, 0, 0);
            boss.burst(ParticleTypes.END_ROD, heart, 80, 1.2, 0.35);
            boss.say(SoundEvents.GENERIC_EXPLODE, 4F, 0.6F);
            boss.say(SoundEvents.AMETHYST_CLUSTER_BREAK, 4F, 0.5F);
            boss.end();
        }
    }
}
