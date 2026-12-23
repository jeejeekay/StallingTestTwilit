package IGoByJake.forlornfossil.cairnfang;

import IGoByJake.forlornfossil.boss.BossMove;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** Everything Cairnfang does, and how it picks. What it still wears decides what it can do. */
final class FangMoves {
    private final Cairnfang boss;
    final Move wake, leap, rake, charge, lodged, furrow, snapside, howl, scatter, gnaw, hurl, crosscut, stagger, shed, death;
    private int scattered = -1000;

    FangMoves(Cairnfang boss) {
        this.boss = boss;
        wake = new Wake();
        leap = new Leap();
        rake = new Rake();
        charge = new Charge();
        lodged = new Lodged();
        furrow = new Furrow();
        snapside = new SnapSide();
        howl = new Howl();
        scatter = new Scatter();
        gnaw = new Gnaw();
        hurl = new Hurl();
        crosscut = new Crosscut();
        stagger = new Stagger();
        shed = new Shed();
        death = new Death();
    }

    List<BossMove<?>> all() {
        return List.of(wake, leap, rake, charge, lodged, furrow, snapside, howl, scatter, gnaw, hurl, crosscut, stagger, shed, death);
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
        add(can, rake, far < 6.2 && before ? 7 : far < 12 ? 3 : 0);
        add(can, snapside, far < 4.6 && !before && boss.has(gap < 0 ? Hide.LEFT : Hide.RIGHT) ? 8 : 0);
        add(can, leap, legs && far > 5 && far < 16 ? 5 : 0);
        add(can, charge, shoulders && far > 6 ? 4 : 0);
        add(can, crosscut, phase == 2 || phase == 1 && !shoulders ? 5 : 0);
        add(can, furrow, legs ? 3 : 6);
        add(can, howl, boss.has(Hide.MANE) && (boss.embers() > 0 || loose > 3) ? 5 : 0);
        add(can, scatter, phase >= 1 && boss.worn() >= 4 && boss.tickCount - scattered > 600 ? 9 : 0);
        add(can, gnaw, phase >= 1 && boss.embers() > 0 && boss.worn() <= 6 ? 7 : 0);
        add(can, hurl, phase == 2 && boss.fangs() == 3 && far > 5 ? 8 : 0);
        return can.isEmpty() ? null : can.get(boss.getRandom().nextInt(can.size()));
    }

    private void add(List<BossMove<?>> to, BossMove<?> move, int times) {
        if (move.id.equals(boss.lastMove())) times /= 3;
        for (int i = 0; i < times; i++) to.add(move);
    }

    abstract class Move extends BossMove<Cairnfang> {
        Move(String id, int windup, int active, int recover) {
            super(FangMoves.this.boss, id, windup, active, recover);
        }

        @Override
        public void start() {
            boss.pain = 0;
        }

        @Override
        public int rest() {
            return 30 - 7 * boss.phaseIndex();
        }

        Vec3 prey() {
            LivingEntity e = boss.nearest();
            return e == null ? boss.position().add(boss.forward().scale(5)) : e.position();
        }

        /** Hits everyone in front of its shoulders within reach. True if a raised shield met it. */
        boolean cut(double reach, double cone, float damage, double push) {
            Vec3 from = boss.gait.now.chest;
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(from).multiply(1, 0, 1);
                double far = d.length();
                if (far > reach || Math.abs(e.getY() - boss.getY()) > 3 || far > 1 && d.scale(1 / far).dot(boss.forward()) < cone) continue;
                if (e.isBlocking() && e.getViewVector(1).multiply(1, 0, 1).normalize().dot(d.scale(-1 / Math.max(0.1, far))) > 0.3) return true;
                boss.strike(e, damage, d.scale(push / Math.max(0.5, far)).add(0, 0.35, 0));
            }
            return false;
        }

        /** Stone on shield: it rings through its whole skull, and the wolves nearest lose their hold. */
        void clash() {
            boss.say(SoundEvents.ANVIL_LAND, 2.5F, 0.6F);
            boss.say(SoundEvents.SHIELD_BLOCK, 2F, 0.5F);
            boss.burst(ParticleTypes.CRIT, boss.gait.now.head.add(boss.gait.now.headWay), 40, 0.5, 0.5);
            boss.loosenNear(boss.gait.now.head, 2, 0.5);
            boss.startMove(stagger);
        }

        @Override
        public void stop() {
            boss.stopFlying();
        }
    }

    /** The heap stirs, eyes open in it one after another, it stands and howls. */
    private final class Wake extends Move {
        Wake() {
            super("wake", 46, 40, 12);
        }

        @Override
        public void windup(int t) {
            boss.lookAt = t > 26 ? prey() : null;
            if (t % 9 == 0) boss.say(SoundEvents.WOLF_GROWL, 2F, 0.45F + t * 0.004F);
            if (t % 6 == 0) boss.burst(boss.soil(), boss.position().add(0, 0.3, 0), 10, 1.3, 0.05);
        }

        @Override
        public void active(int t) {
            boss.lookAt = prey();
            if (t == 4) boss.howl(1);
            if (t > 4 && t < 34 && t % 4 == 0) {
                boss.soul(boss.gait.now.head.add(0, 0.6, 0), 18, 0.9, 0.9);
                if (t % 8 == 0) boss.soul(boss.position().add(0, 0.3, 0), 22, 0.8, 0.05);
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
            if (t < 16) {
                Vec3 d = prey().subtract(boss.position()).multiply(1, 0, 1);
                double far = Math.min(14, d.length());
                boss.aim(boss.inside(boss.position().add(d.normalize().scale(Math.max(3, far - 0.6))), 1));
            }
            boss.turnTo(boss.aim(), 9);
            boss.lookAt = boss.aim();
            if (t == 4) boss.say(SoundEvents.WOLF_GROWL, 2.5F, 0.5F);
        }

        @Override
        public void active(int t) {
            boss.held = true;
            if (t == 0) {
                from = boss.position();
                to = boss.aim();
                boss.setNoGravity(true);
                boss.noPhysics = true;
                boss.say(SoundEvents.RAVAGER_ATTACK, 2.5F, 0.7F);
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
                boss.say(SoundEvents.GENERIC_EXPLODE, 1F, 1.1F);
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

    /** Both swords, one way and then the other. A shield held up to it stops it dead. */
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
            if (t == 2) boss.say(SoundEvents.WOLF_GROWL, 2.5F, 0.75F);
            if (t >= 14 && far < 5.4 && Math.abs(boss.gap(at)) < 40) boss.nextStage();
            else if (t == 43 && far > 7) boss.endMove();
        }

        @Override
        public void active(int t) {
            if (t < Stance.CUT_TWO - 4) boss.turnTo(prey(), 3);
            if (t == 1 || t == Stance.CUT_TWO - 3) {
                boss.dash(boss.forward().scale(0.36));
                boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 2F, 0.45F);
            }
            if (t != Stance.CUT_ONE && t != Stance.CUT_TWO) return;
            boss.burst(ParticleTypes.SWEEP_ATTACK, boss.gait.now.head.add(boss.forward().scale(1.4)), 3, 0.7, 0);
            if (cut(boss.fangs() == 3 ? 5.2 : 4.4, 0.25, boss.fangs() == 3 ? 8 : 5, 0.7)) clash();
        }
    }

    /** Head down and through. It cannot turn sharply at a gallop: put a cairn between you. */
    private final class Charge extends Move {
        private Vec3 to = Vec3.ZERO;

        Charge() {
            super("charge", 26, 80, 14);
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 7);
            if (t % 8 == 4) {
                boss.say(SoundEvents.SOUL_SOIL_BREAK, 2F, 0.5F);
                boss.burst(boss.soil(), boss.gait.now.foot[(t / 8) % 2], 14, 0.3, 0.15);
            }
            if (t == 2) boss.say(SoundEvents.WOLF_GROWL, 3F, 0.4F);
        }

        @Override
        public void active(int t) {
            if (t < 34) to = prey().add(boss.forward().scale(5));
            boss.run(to, 0.68, t < 34 ? 5 : 1.5);
            BlockPos cairn = boss.cairnAhead(2.1);
            if (cairn != null && boss.pace() > 0.25) {
                boss.smash(cairn);
                boss.startMove(lodged);
                return;
            }
            AABB front = AABB.ofSize(boss.gait.now.head.add(boss.forward().scale(0.3)).add(0, -0.4, 0), 2, 2.4, 2);
            for (LivingEntity e : boss.challengers()) if (front.intersects(e.getBoundingBox())) boss.strike(e, 10, boss.forward().scale(1.1).add(0, 0.5, 0));
            boolean edge = boss.position().subtract(boss.middle()).horizontalDistance() > Cairnfang.ARENA - 0.8;
            if (t > 14 && edge || t > 40 && to.subtract(boss.position()).dot(boss.forward()) < 0) boss.nextStage();
        }

        @Override
        public void recover(int t) {
            boss.run(boss.position().add(boss.forward().scale(4)), 0.12, 3);
        }
    }

    /** Both swords deep in the stones. Everything it wears hangs loose. */
    private final class Lodged extends Move {
        Lodged() {
            super("lodged", 4, 84, 12);
        }

        @Override
        public void start() {
            super.start();
            boss.loosenNear(boss.gait.now.chest, 2, 0.6);
            boss.say(SoundEvents.ANVIL_LAND, 3F, 0.5F);
        }

        @Override
        public void active(int t) {
            if (t % 12 == 0) boss.say(SoundEvents.WOLF_WHINE, 1.5F, 0.45F);
            if (t % 7 == 0) boss.burst(ParticleTypes.CRIT, boss.gait.now.head.add(boss.gait.now.headWay), 6, 0.4, 0.2);
        }

        @Override
        public void recover(int t) {
            boss.dash(boss.forward().scale(-0.14));
        }
    }

    /** Drives its swords into the ground and tears; stone answers in a line, three lines when it is hurt. */
    private final class Furrow extends Move {
        Furrow() {
            super("furrow", 20, 26, 14);
        }

        @Override
        public void windup(int t) {
            if (t < 16) boss.aim(prey());
            boss.turnTo(boss.aim(), 7);
            if (t == 3) boss.say(SoundEvents.WOLF_GROWL, 2.5F, 0.6F);
        }

        @Override
        public void active(int t) {
            if (t != 3) return;
            boss.shake(true);
            boss.say(SoundEvents.ANVIL_LAND, 2.5F, 0.5F);
            boss.say(SoundEvents.DEEPSLATE_BREAK, 3F, 0.5F);
            Vec3 from = boss.gait.now.head.add(boss.forward().scale(0.6));
            boss.burst(boss.soil(), new Vec3(from.x, boss.getY(), from.z), 50, 0.7, 0.25);
            int rows = boss.phaseIndex() == 0 ? 1 : 3;
            for (int r = 0; r < rows; r++) {
                Vec3 way = boss.forward().yRot((float) Math.toRadians((r - (rows - 1) / 2.0) * 24));
                for (int i = 0; i < 12; i++) {
                    Vec3 at = from.add(way.scale(1 + i * 1.25)).add(way.z * Math.sin(i * 1.9) * 0.35, 0, -way.x * Math.sin(i * 1.9) * 0.35);
                    if (at.subtract(boss.middle()).horizontalDistance() < Cairnfang.ARENA + 2) StoneTooth.raise(boss, at, way, 4 + i * 2, 1.05F + i * 0.05F);
                }
            }
        }
    }

    /** Someone beside it: the wolves on that flank reach out and bite. */
    private final class SnapSide extends Move {
        SnapSide() {
            super("snapside", 9, 10, 8);
        }

        @Override
        public void windup(int t) {
            boss.lookAt = prey();
            if (t == 1) boss.say(SoundEvents.WOLF_GROWL, 2F, 0.9F);
        }

        @Override
        public void active(int t) {
            if (t % 4 != 1) return;
            boss.say(SoundEvents.WOLF_AMBIENT, 1.5F, 0.6F);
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

    /** Every ember still burning in a cairn gets up again, and the pack goes in together. */
    private final class Howl extends Move {
        Howl() {
            super("howl", 20, 40, 10);
        }

        @Override
        public void active(int t) {
            if (t == 2) boss.howl(1.1F);
            if (t < 30 && t % 4 == 0) boss.soul(boss.gait.now.head.add(0, 0.6, 0), 14, 0.8, 0.9);
            if (t == 16) boss.raise();
            if (t == 24) boss.kin().forEach(Cairnling::dart);
        }
    }

    /** The whole hide lets go at once and hunts as a pack, while bare bone runs among them. */
    private final class Scatter extends Move {
        Scatter() {
            super("scatter", 18, 190, 26);
        }

        @Override
        public void windup(int t) {
            if (t % 5 == 0) boss.say(SoundEvents.WOLF_SHAKE, 2F, 0.5F);
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                scattered = boss.tickCount;
                boss.howl(1.3F);
                boss.soul(boss.gait.now.back, 40, 1, 0.4);
                for (int i = 0; i < Hide.SEATS; i++) boss.loosen(i, 0.75);
            }
            boss.prowl(prey(), 11.5, 0.46);
            List<Cairnling> kin = boss.kin();
            if (t > 30 && t % 15 == 0 && !kin.isEmpty()) kin.get(boss.getRandom().nextInt(kin.size())).dart();
            if (t > 40 && kin.isEmpty()) boss.nextStage();
        }

        @Override
        public void recover(int t) {
            if (t == 0) {
                boss.say(SoundEvents.WOLF_HOWL, 3F, 0.7F);
                boss.kin().forEach(Cairnling::comeBack);
            }
            boss.prowl(prey(), 11, 0.14);
        }
    }

    /** Goes to a burning cairn and eats what is in it, to grow its hide again. Hurt it enough, or put the ember out. */
    private final class Gnaw extends Move {
        private BlockPos at;

        Gnaw() {
            super("gnaw", 110, 56, 10);
        }

        @Override
        public void start() {
            super.start();
            at = boss.nearestEmber();
        }

        private boolean spoiled() {
            if (at != null && boss.nearestEmber() != null && boss.level().getBlockState(at).getOptionalValue(IGoByJake.forlornfossil.block.CairnBlock.EMBER).orElse(false) && boss.pain < 20) return false;
            boss.say(SoundEvents.WOLF_WHINE, 2.5F, 0.5F);
            boss.startMove(stagger);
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
                boss.burst(ParticleTypes.SOUL, Vec3.atCenterOf(at).add(0, 0.5, 0), 5, 0.3, 0.05);
            }
            if (t == 54) {
                boss.feast(at, 3);
                boss.soul(boss.gait.now.back, 26, 0.7, 0.7);
                boss.say(SoundEvents.WOLF_HOWL, 3F, 0.6F);
            }
        }
    }

    /** Throws one of its own teeth. */
    private final class Hurl extends Move {
        Hurl() {
            super("hurl", 20, 12, 14);
        }

        @Override
        public void windup(int t) {
            if (t < 17) boss.aim(prey());
            boss.turnTo(boss.aim(), 7);
            if (t == 2) boss.say(SoundEvents.TRIDENT_THROW, 2F, 0.4F);
        }

        @Override
        public void active(int t) {
            if (t != 5) return;
            int bit = boss.getRandom().nextBoolean() ? Cairnfang.LEFT_FANG : Cairnfang.RIGHT_FANG;
            ThrownFang.fling(boss, bit, boss.dropFang(bit), boss.aim());
            boss.say(SoundEvents.TRIDENT_THROW, 3F, 0.6F);
        }
    }

    /** Four cuts straight across, each started as the last one's slide runs out. After them it has to breathe. */
    private final class Crosscut extends Move {
        Crosscut() {
            super("crosscut", 14, Stance.DASH * 4, 34);
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 9);
        }

        @Override
        public void active(int t) {
            int k = t % Stance.DASH;
            if (k < 7) boss.turnTo(prey(), 17);
            if (k == 7) {
                boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 2.5F, 0.5F);
                boss.say(SoundEvents.TRIDENT_RIPTIDE_1, 1.5F, 0.6F);
            }
            if (k >= 7 && k < 14) {
                boss.dash(boss.forward().scale(1.0));
                AABB front = AABB.ofSize(boss.gait.now.head.add(0, -0.5, 0), 2.4, 2.4, 2.4);
                for (LivingEntity e : boss.challengers()) {
                    if (!front.intersects(e.getBoundingBox())) continue;
                    if (e.isBlocking()) {
                        clash();
                        return;
                    }
                    boss.strike(e, 7, boss.forward().scale(0.7).add(0, 0.4, 0));
                }
                boss.soul(boss.gait.now.head, 2, 0.2, 0.3);
            }
            if (k == 14 && boss.phaseIndex() == 2) for (int i = -1; i <= 1; i++) {
                Vec3 way = boss.forward().yRot((float) Math.toRadians(i * 40));
                for (int j = 0; j < 3; j++) StoneTooth.raise(boss, boss.gait.now.head.add(way.scale(1.5 + j * 1.3)), way, 3 + j * 2, 1.1F);
            }
        }

        @Override
        public void recover(int t) {
            if (t == 2) boss.say(SoundEvents.WOLF_PANT, 3F, 0.5F);
        }
    }

    private final class Stagger extends Move {
        Stagger() {
            super("stagger", 5, 48, 10);
        }

        @Override
        public void active(int t) {
            if (t % 14 == 0) boss.say(SoundEvents.WOLF_WHINE, 1.5F, 0.5F);
        }
    }

    /** A third of it is gone: it throws off part of its hide and everyone near it. */
    private final class Shed extends Move {
        Shed() {
            super("shed", 12, 30, 8);
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.howl(0.9F);
                boss.loosenNear(boss.gait.now.back, 4, 0.8);
                for (LivingEntity e : boss.challengers()) {
                    Vec3 d = e.position().subtract(boss.position()).multiply(1, 0, 1);
                    if (d.length() < 7) boss.strike(e, 4, d.normalize().scale(1.2).add(0, 0.4, 0));
                }
            }
            if (t % 4 == 0) boss.soul(boss.gait.now.back, 24, 1, 0.5);
        }
    }

    /** Lies down for good; the rest of the hide goes out one by one. */
    private final class Death extends Move {
        Death() {
            super("death", 34, 70, 14);
        }

        @Override
        public void start() {
            super.start();
            boss.howl(0.7F);
        }

        @Override
        public void active(int t) {
            if (t % 6 == 0) {
                Vec3 at = boss.seatAt(t / 6 % Hide.SEATS);
                boss.soul(at, 8, 0.3, 1.2);
                boss.burst(ParticleTypes.SOUL, at, 4, 0.3, 0.04);
                boss.say(SoundEvents.SOUL_ESCAPE, 3F, 0.7F);
            }
            if (t == 30) {
                boss.say(SoundEvents.ANVIL_LAND, 1.5F, 0.4F);
                boss.shake(true);
            }
        }

        @Override
        public void recover(int t) {
            if (t != 13) return;
            boss.soul(boss.gait.now.back, 50, 1.1, 0.8);
            boss.say(SoundEvents.WOLF_HOWL, 2.5F, 0.35F);
            boss.end();
        }
    }
}
