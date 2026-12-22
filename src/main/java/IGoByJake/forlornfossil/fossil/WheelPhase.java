package IGoByJake.forlornfossil.fossil;

import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.boss.BossPhase;
import IGoByJake.forlornfossil.boss.RamResult;
import IGoByJake.forlornfossil.boss.RamZone;
import IGoByJake.forlornfossil.rail.RailNode;
import IGoByJake.forlornfossil.rail.RailRider;
import IGoByJake.forlornfossil.top.GearTopEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Phase 2, The Bone Wheel. The mask is gone and it has curled up round its heart. It rides the same wall rail as the
 * player, faster and faster, and cuts across the floor. Its rim crushes; its hub, seen from the side, is open.
 */
final class WheelPhase extends BossPhase<FossilBoss> {
    private static final RamZone WHEEL = new RamZone("wheel", 0, 2.4, 3.0, 4.6);
    private int noStrike;

    WheelPhase(FossilBoss boss) {
        super(boss, "wheel", 3);
        add(new RailRoll());
        add(new Cross());
    }

    @Override
    public void enter() {
        if (boss.hits() == 0) boss.startMove(boss.curl);
    }

    @Override
    public void exit() {
        boss.stopRolling();
    }

    @Override
    public void tick() {
        if (noStrike > 0) noStrike--;
    }

    @Override
    public void idle() {
        LivingEntity t = boss.nearest();
        if (t != null) boss.turnTo(t.position(), 5);
    }

    @Override
    public List<RamZone> zones() {
        return List.of(WHEEL);
    }

    @Override
    public RamResult rammed(RamZone zone, GearTopEntity top) {
        if (boss.doing("curl") || boss.doing("topple")) return top.speed() < 0.3 ? RamResult.MISS : RamResult.CLANG;
        Vec3 way = top.velocity().multiply(1, 0, 1);
        if (way.length() < 0.3) return RamResult.MISS;
        boolean side = Math.abs(way.normalize().dot(boss.forward())) < 0.75;       // forward is the way it rolls, so across it is the hub
        return side && way.length() >= GearTopEntity.RAM_SPEED ? RamResult.HIT : RamResult.CLANG;
    }

    @Override
    public void onHit(int hits) {
        boss.burst(ParticleTypes.LAVA, boss.position().add(0, 2.4, 0), 25, 0.6, 0.1);
        if (hits < hitsNeeded) boss.startMove(boss.topple);
    }

    private void crush(double speed) {
        if (noStrike > 0) return;
        for (LivingEntity e : boss.challengers()) {
            if (!boss.getBoundingBox().inflate(0.2, 0, 0.2).intersects(e.getBoundingBox())) continue;
            if (e.getVehicle() instanceof GearTopEntity top && top.ram(boss, e)) {
                if (!boss.doing("roll") && !boss.doing("cross")) return;          // toppled
                continue;
            }
            Vec3 side = boss.away(e, 0.6, 0.5);
            if (boss.strike(e, 9, boss.forward().scale(speed).add(side))) noStrike = 12;
        }
    }

    /** Along the wall's rail, after whoever is nearest. */
    private final class RailRoll extends BossMove<FossilBoss> {
        private final RailRider rail = new RailRider();
        private boolean riding;
        private double speed, angle;
        private Vec3 settle = Vec3.ZERO;

        RailRoll() {
            super(WheelPhase.this.boss, "roll", 26, 200, 24);
        }

        @Override
        public int weight() {
            return 3;
        }

        @Override
        public void windup(int t) {
            if (t % 4 == 0) boss.say(SoundEvents.CHAIN_STEP, 2F, 0.5F + t * 0.03F);
            boss.burst(FossilBoss.dust(), boss.position().add(0, 0.2, 0), 6, 0.6, 0.2);
        }

        @Override
        public void active(int t) {
            if (t == 0) begin();
            speed = Math.min(0.72, speed + 0.006);
            Vec3 to, way;
            if (riding) {
                if (!rail.advance(boss.level(), speed, 0)) {
                    boss.nextStage();
                    return;
                }
                to = rail.position().add(rail.out().scale(2.0));
                way = rail.along();
            } else {                                              // no rail in this room: a wide circle does
                angle += speed / 16;
                to = boss.centre().add(Math.cos(angle) * 16, 0, Math.sin(angle) * 16);
                way = new Vec3(-Math.sin(angle), 0, Math.cos(angle));
            }
            settle = settle.scale(0.8);
            boss.setPos(to.x + settle.x, boss.centre().y, to.z + settle.z);
            boss.face((float) Math.toDegrees(Math.atan2(-way.x, way.z)));
            if (t % 3 == 0) {
                boss.say(SoundEvents.CHAIN_STEP, 1.6F, 0.5F);
                boss.burst(ParticleTypes.ELECTRIC_SPARK, boss.position().add(0, 1.3, 0), 3, 0.8, 0.2);
            }
            crush(speed);
        }

        private void begin() {
            speed = 0.3;
            boss.noPhysics = true;
            boss.setNoGravity(true);
            boss.setDeltaMovement(Vec3.ZERO);
            RailNode node = boss.arena().wallRail(boss.position());
            LivingEntity t = boss.nearest();
            riding = node != null;
            if (riding) {
                if (t != null) {                                  // whichever way round is shorter
                    Vec3 a = boss.position().subtract(boss.centre()), b = t.position().subtract(boss.centre());
                    if (a.x * b.z - a.z * b.x < 0) node = node.turned();
                }
                riding = rail.attach(boss.level(), node) || rail.attach(boss.level(), node.turned());
            }
            if (!riding) angle = Math.atan2(boss.getZ() - boss.centre().z, boss.getX() - boss.centre().x);
            Vec3 at = riding ? rail.position().add(rail.out().scale(2.0)) : boss.centre().add(Math.cos(angle) * 16, 0, Math.sin(angle) * 16);
            settle = boss.position().subtract(at).multiply(1, 0, 1);
        }

        @Override
        public void recover(int t) {
            if (t == 0) {
                Vec3 in = boss.centre().subtract(boss.position()).multiply(1, 0, 1).normalize();
                boss.stopRolling();
                boss.go(in.scale(0.5));
            }
        }

        @Override
        public void stop() {
            boss.stopRolling();
        }
    }

    /** Straight across the floor at someone, until something stops it; then it wobbles. */
    private final class Cross extends BossMove<FossilBoss> {
        Cross() {
            super(WheelPhase.this.boss, "cross", 24, 70, 44);
        }

        @Override
        public int weight() {
            return 2;
        }

        @Override
        public void windup(int t) {
            LivingEntity at = boss.nearest();
            if (at != null && t < 18) boss.turnTo(at.position(), 9);
            boss.burst(FossilBoss.dust(), boss.position().subtract(boss.forward()).add(0, 0.2, 0), 8, 0.4, 0.25);
            if (t % 4 == 0) boss.say(SoundEvents.CHAIN_STEP, 2F, 0.6F + t * 0.04F);
        }

        @Override
        public void active(int t) {
            boss.go(boss.forward().scale(Math.min(0.85, 0.35 + t * 0.05)));
            boss.burst(FossilBoss.dust(), boss.position().add(0, 0.2, 0), 5, 0.4, 0.1);
            crush(0.85);
            if (boss.doing("cross") && t > 5 && boss.horizontalCollision) {
                boss.slam(0, 0);
                boss.nextStage();
            }
        }

        @Override
        public void recover(int t) {
            boss.go(Vec3.ZERO);
        }
    }
}
