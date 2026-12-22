package IGoByJake.forlornfossil.fossil;

import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.boss.BossPhase;
import IGoByJake.forlornfossil.boss.RamResult;
import IGoByJake.forlornfossil.boss.RamZone;
import IGoByJake.forlornfossil.entity.ClatterGear;
import IGoByJake.forlornfossil.top.GearTopEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Phase 3, The Blind Heart. The lamps go out. Without a face it cannot see, only hear: gears on a rail are loud,
 * walking is quiet, sneaking is silent. It leaps at the loudest thing. A leap at the wall drives its claws into the
 * rail and leaves its heart open.
 */
final class BlindPhase extends BossPhase<FossilBoss> {
    private static final RamZone HEART = new RamZone("heart", 0.3, 1.9, 3.4, 3.4);
    /** Loud enough to be leapt at. */
    private static final double LOUD = 0.75;
    private Vec3 heard;
    private double loudness;
    private int loudFor, sinceShriek;
    private boolean spent;

    BlindPhase(FossilBoss boss) {
        super(boss, "blind", 3);
        add(new Pounce());
        add(new Swipe());
        add(new Shriek());
    }

    @Override
    public void enter() {
        if (boss.hits() == 0) boss.startMove(boss.unfurl);
        else boss.arena().lamps(false);
    }

    /** How much noise someone is making, 0 to about 1.3. */
    static double noise(LivingEntity e) {
        if (e.getVehicle() instanceof GearTopEntity top) return top.onRail() ? 0.8 + top.speed() * 0.4 : top.speed() * 0.7;
        double moved = Math.hypot(e.getX() - e.xOld, e.getZ() - e.zOld);
        return e.isCrouching() || moved < 0.02 ? 0 : e.isSprinting() ? 0.55 : 0.25;
    }

    @Override
    public void tick() {
        sinceShriek++;
        double best = 0;
        Vec3 where = null;
        for (LivingEntity e : boss.challengers()) {
            double n = noise(e) * (1 - Math.min(0.4, e.distanceTo(boss) / 100));
            if (n > best) {
                best = n;
                where = e.position();
            }
        }
        for (ClatterGear c : boss.level().getEntitiesOfClass(ClatterGear.class, AABB.ofSize(boss.centre(), 60, 30, 60))) {
            if (c.ringing() && best < 2) {
                best = 2;
                where = c.position();
            }
        }
        loudness = Math.max(best, loudness * 0.96);
        if (where != null && best > 0.1) heard = where;
        loudFor = best >= LOUD ? loudFor + 1 : Math.max(0, loudFor - 2);
    }

    @Override
    public void idle() {
        if (heard == null) return;
        boss.turnTo(heard, 6);
        if (heard.subtract(boss.position()).horizontalDistance() > 2.5) boss.stride(0.1 + 0.12 * Math.min(1, loudness));
        else if (loudness < 0.2) heard = null;            // went to look, nothing there
    }

    @Override
    public List<RamZone> zones() {
        return List.of(HEART);
    }

    @Override
    public RamResult rammed(RamZone zone, GearTopEntity top) {
        if (top.speed() < 0.3) return RamResult.MISS;
        return boss.doing("lodged") && !spent && boss.stage() != BossMove.Stage.RECOVER && top.speed() >= GearTopEntity.RAM_SPEED ? RamResult.HIT : RamResult.CLANG;
    }

    @Override
    public void onHit(int hits) {
        spent = true;
        boss.say(SoundEvents.WARDEN_HEARTBEAT, 4F, 0.6F);
        boss.say(SoundEvents.ANVIL_DESTROY, 1.4F, 0.6F);
        boss.burst(ParticleTypes.LAVA, boss.position().add(0, 2, 0), 40, 0.7, 0.1);
        if (hits < hitsNeeded) {
            boss.endMove();
            boss.roar();
            boss.minions(hits + 1);
        }
    }

    private final class Pounce extends BossMove<FossilBoss> {
        private Vec3 from, to;

        Pounce() {
            super(BlindPhase.this.boss, "pounce", 24, 16, 22);
        }

        @Override
        public int weight() {
            return heard != null && loudFor > 12 ? 40 : 0;
        }

        @Override
        public void start() {
            boss.say(SoundEvents.WARDEN_SNIFF, 3F, 0.8F);
        }

        @Override
        public void windup(int t) {
            if (heard != null) boss.turnTo(heard, 13);
            if (t == 16) boss.say(SoundEvents.CROSSBOW_LOADING_END, 2F, 0.5F);
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                from = boss.position();
                Vec3 aim = heard == null ? from.add(boss.forward().scale(6)) : heard;
                Vec3 flat = aim.subtract(boss.centre()).multiply(1, 0, 1);
                double most = 19.6;                                // as far out as its body fits
                if (flat.length() > most) flat = flat.normalize().scale(most);
                to = new Vec3(boss.centre().x + flat.x, boss.centre().y, boss.centre().z + flat.z);
                boss.setNoGravity(true);
                boss.say(SoundEvents.RAVAGER_ATTACK, 3F, 0.5F);
            }
            if (to.distanceToSqr(boss.position()) > 4) boss.turnTo(to, 14);
            double f = (t + 1) / 16.0;
            Vec3 next = from.lerp(to, f).add(0, Math.sin(f * Math.PI) * 3.5, 0);
            boss.setDeltaMovement(next.subtract(boss.position()));
        }

        @Override
        public void recover(int t) {
            if (t != 0) return;
            boss.stopRolling();
            Vec3 out = boss.position().subtract(boss.centre()).multiply(1, 0, 1);
            if (out.length() > 16.5) {
                boss.wall = boss.position().add(out.normalize().scale(10));
                for (LivingEntity e : boss.challengers()) if (e.distanceTo(boss) < 3) boss.strike(e, 8, boss.away(e, 0.9, 0.4));
                spent = false;
                loudFor = 0;
                boss.startMove(boss.lodged);
            } else boss.slam(4, 8);
        }

        @Override
        public void stop() {
            boss.stopRolling();
            loudFor = 0;
        }
    }

    private final class Swipe extends BossMove<FossilBoss> {
        Swipe() {
            super(BlindPhase.this.boss, "swipe", 12, 8, 14);
        }

        @Override
        public int weight() {
            return heard != null && heard.distanceTo(boss.position()) < 5.5 ? 8 : 0;
        }

        @Override
        public void active(int t) {
            if (t == 0) boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 2F, 0.5F);
            if (t != 3) return;
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(boss.position());
                if (d.horizontalDistance() < 5.5 && d.y < 3 && d.normalize().dot(boss.forward()) > 0.1) boss.strike(e, 8, boss.away(e, 0.9, 0.35));
            }
        }
    }

    /** Calls up noise in the dark: small things that give away where you are by chasing you. */
    private final class Shriek extends BossMove<FossilBoss> {
        Shriek() {
            super(BlindPhase.this.boss, "shriek", 20, 24, 10);
        }

        @Override
        public int weight() {
            return sinceShriek > 360 && boss.minionsNear() < 3 ? 6 : 0;
        }

        @Override
        public void active(int t) {
            if (t != 0) return;
            sinceShriek = 0;
            boss.roar();
            boss.minions(3);
        }
    }
}
