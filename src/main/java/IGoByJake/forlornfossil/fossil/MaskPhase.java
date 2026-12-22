package IGoByJake.forlornfossil.fossil;

import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.boss.BossPhase;
import IGoByJake.forlornfossil.boss.RamResult;
import IGoByJake.forlornfossil.boss.RamZone;
import IGoByJake.forlornfossil.top.GearTopEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Phase 1, The Mask. It stalks with its face held high, where nothing reaches. To charge it has to lower that face to
 * the ground: that is the moment to ram it, going fast. A charge that ends in a wall leaves it dazed, face down.
 */
final class MaskPhase extends BossPhase<FossilBoss> {
    private static final RamZone LOW = new RamZone("mask", 3.2, 1.4, 3.2, 2.8), HIGH = new RamZone("raised mask", 3.0, 3.6, 2.6, 2.0),
            BODY = new RamZone("body", 0, 1.8, 3.0, 3.4);
    private final Charge charge;

    MaskPhase(FossilBoss boss) {
        super(boss, "mask", 3);
        charge = add(new Charge());
        add(new Sweep());
        add(new Stomp());
        add(new Rattle());
    }

    private boolean faceLow() {
        return boss.doing("stagger") && boss.stage() != BossMove.Stage.RECOVER || boss.doing("charge") && boss.stage() != BossMove.Stage.RECOVER;
    }

    @Override
    public void idle() {
        LivingEntity t = boss.nearest();
        if (t == null) return;
        boss.turnTo(t.position(), 5);
        double d = t.position().subtract(boss.position()).horizontalDistance();
        boss.stride(d > 9 ? 0.17 : d < 4 ? -0.08 : 0);
    }

    @Override
    public List<RamZone> zones() {
        return faceLow() ? List.of(LOW, BODY) : List.of(HIGH, BODY);
    }

    @Override
    public RamResult rammed(RamZone zone, GearTopEntity top) {
        if (zone == BODY && top.speed() < 0.3) return RamResult.MISS;
        return zone == LOW && !charge.spent && top.speed() >= GearTopEntity.RAM_SPEED ? RamResult.HIT : RamResult.CLANG;
    }

    @Override
    public void onHit(int hits) {
        charge.spent = true;
        boss.say(SoundEvents.SHIELD_BREAK, 2F, 0.5F);
        boss.burst(FossilBoss.bone(), boss.position().add(boss.forward().scale(3)).add(0, 1.8, 0), 70, 1, 0.3);
        if (hits < hitsNeeded) boss.startMove(boss.stagger);
    }

    private final class Charge extends BossMove<FossilBoss> {
        /** Its face has been cracked by this charge already. */
        boolean spent;

        Charge() {
            super(MaskPhase.this.boss, "charge", 34, 60, 18);
        }

        @Override
        public int weight() {
            return 6;
        }

        @Override
        public void start() {
            spent = false;
            boss.say(SoundEvents.RAVAGER_STUNNED, 2F, 0.6F);
        }

        @Override
        public void windup(int t) {
            LivingEntity at = boss.nearest();
            if (at != null && t < 28) boss.turnTo(at.position(), 8);        // the last moments are for getting out of the way, or not
            if (t % 9 == 4) {
                boss.say(SoundEvents.SAND_BREAK, 1.6F, 0.5F);
                boss.burst(FossilBoss.dust(), boss.position().add(0, 0.2, 0), 20, 1.2, 0.15);
            }
        }

        @Override
        public void active(int t) {
            boss.go(boss.forward().scale(Math.min(0.75, 0.3 + t * 0.06)));
            if (t % 4 == 0) {
                boss.say(SoundEvents.RAVAGER_STEP, 1.5F, 0.6F);
                boss.burst(FossilBoss.dust(), boss.position().add(0, 0.2, 0), 12, 1, 0.1);
            }
            AABB face = LOW.box(boss).inflate(0.3);
            for (LivingEntity e : boss.challengers()) {
                if (!face.intersects(e.getBoundingBox())) continue;
                // someone on a Gear Top coming the other way gets their ram in first
                if (e.getVehicle() instanceof GearTopEntity top && !spent && top.speed() >= GearTopEntity.RAM_SPEED && top.velocity().dot(boss.forward()) < 0 && top.ram(boss, e)) return;
                boss.strike(e, 10, boss.forward().scale(1.1).add(0, 0.5, 0));
            }
            if (t > 6 && boss.horizontalCollision) {
                boss.slam(0, 0);
                boss.startMove(boss.stagger);
            }
        }

        @Override
        public void recover(int t) {
            boss.go(boss.forward().scale(0.3 * (1 - t / 18.0)));
        }
    }

    /** Coils, then whips the tail round behind it. In front of its face is the safe side. */
    private final class Sweep extends BossMove<FossilBoss> {
        Sweep() {
            super(MaskPhase.this.boss, "sweep", 16, 12, 20);
        }

        @Override
        public int weight() {
            LivingEntity t = boss.nearest();
            return t != null && t.distanceTo(boss) < 7 ? 5 : 0;
        }

        @Override
        public void active(int t) {
            if (t == 0) boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 2F, 0.4F);
            if (t != 6) return;
            for (LivingEntity e : boss.challengers()) {
                if (e.position().subtract(boss.position()).horizontalDistance() < 6.5 && e.getY() - boss.getY() < 2.5
                        && e.position().subtract(boss.position()).multiply(1, 0, 1).normalize().dot(boss.forward()) < 0.5) boss.strike(e, 7, boss.away(e, 1.1, 0.4));
            }
        }
    }

    /** A ring runs out along the floor. Off the ground, or on a rail, it passes under. */
    private final class Stomp extends BossMove<FossilBoss> {
        Stomp() {
            super(MaskPhase.this.boss, "stomp", 22, 26, 12);
        }

        @Override
        public int weight() {
            return 3;
        }

        @Override
        public void active(int t) {
            if (t == 0) boss.slam(0, 0);
            double r = 2 + t * 0.85;
            for (int i = 0; i < 28; i++) {
                double a = Math.PI * 2 * i / 28;
                boss.burst(FossilBoss.dust(), boss.position().add(Math.cos(a) * r, 0.15, Math.sin(a) * r), 1, 0.15, 0.05);
            }
            for (LivingEntity e : boss.challengers()) {
                boolean low = e.getY() - boss.getY() < 0.7 && !(e.getVehicle() instanceof GearTopEntity top && top.onRail());
                Vec3 d = e.position().subtract(boss.position());
                if (low && Math.abs(d.horizontalDistance() - r) < 0.7) boss.strike(e, 6, boss.away(e, 0.5, 0.55));
            }
        }
    }

    private final class Rattle extends BossMove<FossilBoss> {
        Rattle() {
            super(MaskPhase.this.boss, "rattle", 24, 20, 10);
        }

        @Override
        public int weight() {
            return boss.minionsNear() < 3 ? 3 : 0;
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.roar();
                boss.minions(4);
            }
        }
    }
}
