package IGoByJake.forlornfossil.mars;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.block.DuskBellBlock;
import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.body.Wings;
import IGoByJake.forlornfossil.boss.Act;
import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.boss.BossPart;
import IGoByJake.forlornfossil.boss.BossPhase;
import IGoByJake.forlornfossil.boss.LairMove;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.boss.Quarry;
import IGoByJake.forlornfossil.entity.Critter;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.entity.Harm;
import IGoByJake.forlornfossil.entity.Shot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.VanillaGameEvent;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Vesper: queen of the bats in the Forlorn Hollows, and stone blind.
 * <p>
 * Everything she does, she does at the last sound she heard. Footsteps, blows, shots, blocks, all of it; whoever sneaks
 * or stands still is not there. When it has been quiet too long she calls, and the call runs along the floor: stay low
 * and it passes over you. Ring one of the stone bells and she will fly straight into it.
 */
public class Vesper extends Quarry {
    private static final EntityDataAccessor<Boolean> HANGS = SynchedEntityData.defineId(Vesper.class, EntityDataSerializers.BOOLEAN);
    public static final double ARENA = 21, ROOF = 15;
    /** Ticks a sound stays in her ears. */
    private static final int REMEMBERS = 110;

    public final Wings body = new Wings(Wings.Build.BAT);
    private final Wings.Frame frame = new Wings.Frame(Wings.Build.BAT);
    @Nullable
    private Vec3 heard;
    private int heardAt = -9999;
    @Nullable
    private BlockPos bell;
    private Vec3 aim = Vec3.ZERO;
    @Nullable
    private LivingEntity held;

    public Vesper(EntityType<? extends Vesper> type, Level level) {
        super(type, level, 0xE4506C);
        barColour(BossEvent.BossBarColor.PINK);
        body.landing = this::foot;
    }

    public static AttributeSupplier.Builder attributes() {
        return PhasedBoss.attributes().add(Attributes.MAX_HEALTH, 360).add(Attributes.ARMOR, 3);
    }

    // ------------------------------------------------------------------ hearing

    /** Every sound the game itself knows of; she hears what is made in her cave by anyone who is not being careful. */
    public static void sound(VanillaGameEvent event) {
        if (event.getLevel().isClientSide) return;
        Entity by = event.getCause();
        if (by == null || by.isSpectator()) return;
        Entity who = by instanceof Projectile p && p.getOwner() != null ? p.getOwner() : by;
        if (who instanceof Quarry || by instanceof Critter) return;
        GameEvent what = event.getVanillaEvent();
        if (what == GameEvent.STEP && (by.isDiscrete() || by.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4)) return;
        for (Vesper v : event.getLevel().getEntitiesOfClass(Vesper.class, by.getBoundingBox().inflate(44))) if (!v.asleep()) v.hears(event.getEventPosition(), null);
    }

    /** Something made a noise there; a bell drowns out everything else. */
    public void hears(Vec3 at, @Nullable BlockPos bell) {
        if (asleep() || dying() || at.subtract(middle()).horizontalDistance() > ARENA + 8) return;
        heard = at;
        heardAt = tickCount;
        if (bell == null || open() || doing("wake") || doing("ring") || !(level().getBlockState(bell).getBlock() instanceof DuskBellBlock)) return;
        this.bell = bell;
        startMove(ring);
    }

    public boolean deaf() {
        return heard == null || tickCount - heardAt > REMEMBERS;
    }

    /** Never where someone is; only where someone was heard. */
    @Override
    public Vec3 prey() {
        return heard == null ? middle() : heard;
    }

    /** Only her shots and bats need a body to go after; she has none to give them unless they are loud. */
    @Override
    @Nullable
    public LivingEntity mark() {
        LivingEntity e = nearest();
        return e == null || deaf() || e.position().distanceTo(prey()) > 5 ? null : e;
    }

    // ------------------------------------------------------------------ body

    @Override
    protected BossPart[] createParts() {
        return new BossPart[]{new BossPart(this, 1.3F, 1.2F), new BossPart(this, 1.8F, 1.7F), new BossPart(this, 1.6F, 1.5F), new BossPart(this, 2.2F, 1.0F), new BossPart(this, 2.2F, 1.0F)};
    }

    @Override
    protected void placeParts(BossPart[] parts) {
        if (body.now.wing[0][2] == null) return;
        parts[0].middle(body.now.head);
        parts[1].middle(body.now.chest);
        parts[2].middle(body.now.hips);
        for (int s = 0; s < 2; s++) parts[3 + s].middle(body.now.wing[s][1].lerp(body.now.wing[s][2], 0.5));
    }

    @Override
    protected void live(String move, int stage, double t, double n) {
        VesperBody.pose(body, move, stage, t, n, asleep(), hangs(), side(), tickCount);
        body.tick(position(), getYRot(), Mth.wrapDegrees(yHeadRot - getYRot()), this::ground);
    }

    @Override
    public void draw(float partial, float age, Pieces.Sink out) {
        if (!body.ready()) return;
        frame.between(body.before, body.now, partial);
        VesperBody.place(frame, age, asleep() ? 0.1 : 0.7, Math.pow(Math.max(0, Math.sin(age * (phaseIndex() + 2) * 0.09)), 6), out);
    }

    private boolean hangs() {
        return entityData.get(HANGS);
    }

    @Override
    protected double arena() {
        return ARENA;
    }

    @Override
    protected double wakesAt() {
        return 14;                                               // she hangs ten up
    }

    @Override
    protected BossMove<?> waking() {
        return wake;
    }

    @Override
    protected BossMove<?> dies() {
        return death;
    }

    /** Asleep she hangs over the middle of her cave, not on its floor. */
    @Override
    public void tick() {
        if (!level().isClientSide && asleep() && home != null && !isRemoved()) {
            setNoGravity(true);
            noPhysics = true;
            setDeltaMovement(Vec3.ZERO);
            Vec3 m = middle();
            setPos(m.x, m.y + ROOF - 4.6, m.z);
        }
        super.tick();
    }

    @Override
    protected void settled() {
        heard = null;
        held = null;
        entityData.set(HANGS, false);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (move() != null) entityData.set(HANGS, false);
    }

    // ------------------------------------------------------------------ the fight

    @Override
    protected List<BossPhase<?>> createPhases() {
        return List.of(new Act<>(this, "dusk", 0.8, this::choose, this::range, () -> { }), new Act<>(this, "night", 0.5, this::choose, this::range, () -> startMove(swarm)),
                new Act<>(this, "blood", -1, this::choose, this::range, () -> startMove(roost)));
    }

    /** Round the cave under the roof, toward what she last heard; in the silence she goes and hangs up again. */
    private void range() {
        if (deaf() && tickCount - heardAt > REMEMBERS + 60) {
            Vec3 perch = middle().add(0, ROOF - 4.6, 0);
            if (position().distanceTo(perch) > 1.2) wing(perch, 0.4, 8, null);
            else {
                hover(perch);
                entityData.set(HANGS, true);
            }
            return;
        }
        entityData.set(HANGS, false);
        circle(deaf() ? middle() : prey(), 9, 4.5, 0.36 + 0.05 * phaseIndex(), 7, prey());
    }

    private BossMove<?> choose() {
        int act = phaseIndex();
        if (deaf()) return listen;
        double far = prey().subtract(position()).horizontalDistance();
        may(swoop, 8);
        may(shriek, far < 15 ? 6 : 2);
        may(buffet, far < 8 ? 5 : 0);
        may(drain, act > 0 ? 5 : 2);
        may(swarm, critters(Critter.Kind.BATLING).isEmpty() ? 2 + act * 2 : 0);
        may(roost, 2 + act * 2);
        may(listen, 1);
        return pick();
    }

    public boolean open() {
        return doing("stunned") && stage() != BossMove.Stage.WINDUP;
    }

    @Override
    protected float suffers(DamageSource source, float amount, @Nullable Vec3 from) {
        if (doing("wake")) return 0;
        if (source.getEntity() != null) hears(source.getEntity().position(), null);        // that she felt
        return amount * (open() ? 1.7F : 1);
    }

    @Override
    protected void wounded(DamageSource source, float amount) {
        if (tickCount % 4 == 0) say(SoundEvents.PHANTOM_HURT, 1F, 0.4F);
        if (held != null && pain > 8) endMove();
    }

    private final LairMove<Vesper> wake = new LairMove<>(this, "wake", 26, 26, 34, 16) {
        @Override
        public void start() {
            super.start();
            boss.aloft(true);
        }

        @Override
        public void windup(int t) {
            boss.hover(boss.middle().add(0, ROOF - 4.6, 0));
        }

        @Override
        public void active(int t) {
            boss.wing(boss.middle().add(0, 5, 0), 0.5, 10, boss.middle().add(0, 0, 8));
        }

        @Override
        public void recover(int t) {
            boss.hover(boss.middle().add(0, 5, 0));
            if (t != 5) return;
            boss.say(SoundEvents.WARDEN_ROAR, 3F, 1.1F);
            boss.flare(boss.body.now.head, 50, 1.1, 0.4);
            boss.shake(true);
            LivingEntity e = boss.nearest();
            if (e != null) boss.hears(e.position(), null);
        }
    };

    /** Where is everyone? The call goes out along the floor. Whoever it meets standing up, she has heard. */
    private final LairMove<Vesper> listen = new LairMove<>(this, "listen", 16, 60, 6, 6) {
        @Override
        public void windup(int t) {
            boss.wing(boss.middle().add(0, 4, 0), 0.6, 12, null);
        }

        @Override
        public void active(int t) {
            boss.hover(boss.middle().add(0, 4, 0));
            if (t % 20 != 0) return;
            boss.say(SoundEvents.WARDEN_TENDRIL_CLICKS, 3F, 0.5F);
            Vec3 at = new Vec3(boss.getX(), boss.middle().y, boss.getZ());
            Field.ring(boss, at, 24, 34, 0xF98A98, 0).touches(1, e -> {
                if (e.isDiscrete() || e.isInvisible()) return;
                boss.hears(e.position(), null);
                e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, false, false));
                boss.level().playSound(null, e.blockPosition(), SoundEvents.SCULK_CLICKING, boss.getSoundSource(), 1F, 0.6F);
            });
        }

        @Override
        public void recover(int t) {
            if (t == 0 && !boss.deaf()) boss.startMove(swoop);
        }
    };

    /** Straight through the sound, claws first. */
    private final LairMove<Vesper> swoop = new LairMove<>(this, "swoop", 18, 26, 12, 14) {
        @Override
        public void windup(int t) {
            Vec3 p = prey(), back = boss.position().subtract(p).multiply(1, 0, 1).normalize();
            boss.hover(boss.inside(p.add(back.scale(9)), 0).add(0, 5, 0));
            if (t < 6) aim = p;
            boss.turnTo(aim, 11);
            if (t == 6) {
                Vec3 way = aim.subtract(boss.position()).multiply(1, 0, 1).normalize();
                lane(aim.subtract(way.scale(6)), aim.add(way.scale(6)), 2.4, 14, 1.1);
            }
            if (t == 6) boss.say(SoundEvents.PHANTOM_FLAP, 3F, 0.5F);
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.say(SoundEvents.PHANTOM_SWOOP, 4F, 0.6F);
                aim = aim.add(aim.subtract(boss.position()).multiply(1, 0, 1).normalize().scale(8));
            }
            boss.wing(t < 13 ? new Vec3(aim.x, boss.middle().y - 0.5, aim.z) : aim.add(0, 8, 0), 1 + 0.1 * boss.phaseIndex(), 6.5, null);
            for (LivingEntity e : boss.challengers()) if (boss.touches(e.getBoundingBox().inflate(0.2))) boss.strike(e, 10, boss.wind().normalize().scale(1).add(0, 0.4, 0));
        }

        @Override
        public void recover(int t) {
            boss.wing(boss.middle().add(0, 6, 0), 0.4, 7, null);
        }
    };

    /** One long note, in the shape of a wedge. It goes through shields, and it hurts to stand up in it. */
    private final LairMove<Vesper> shriek = new LairMove<>(this, "shriek", 20, 30, 14, 20) {
        @Override
        public void windup(int t) {
            Vec3 p = prey(), back = boss.position().subtract(p).multiply(1, 0, 1).normalize();
            boss.hover(p.add(back.scale(7)).add(0, 1.2, 0));
            boss.turnTo(p, 9);
            if (t == 8) {
                Vec3 way = p.subtract(boss.position()).multiply(1, 0, 1).normalize();
                for (int i = -1; i <= 1; i++) lane(boss.position().add(way.scale(3)), boss.position().add(way.yRot(i * 0.36F).scale(14)), 2.4, 14, 3);
            }
            if (t == 4) boss.say(SoundEvents.WARDEN_SONIC_CHARGE, 2.5F, 1F);
        }

        @Override
        public void active(int t) {
            boss.hover(boss.position());
            boss.turnTo(prey(), 1.6F);
            Vec3 mouth = boss.body.now.head.add(boss.body.now.headWay.scale(0.6));
            if (t == 0) boss.say(SoundEvents.WARDEN_SONIC_BOOM, 2.5F, 0.8F);
            for (int i = -2; i <= 2; i++) boss.burst(new IGoByJake.forlornfossil.entity.Mote(0xF98A98, 2.4F, 10), mouth.add(boss.forward().yRot(i * 0.16F).scale(2 + t % 5 * 2.6)), 5, 0.35, 0.03);
            if (t % 7 != 3) return;
            for (LivingEntity e : near(new Vec3(boss.getX(), boss.middle().y + 1, boss.getZ()), 15, 0.86)) {
                boolean low = e.isDiscrete();
                e.hurt(boss.damageSources().sonicBoom(boss), low ? 2 : 6);
                Harm.shove(e, away(e, low ? 0.15 : 0.6, 0.1));
            }
        }
    };

    /** Both wings, four times, wherever it is loudest. */
    private final LairMove<Vesper> buffet = new LairMove<>(this, "buffet", 12, 40, 10, 14) {
        @Override
        public void windup(int t) {
            boss.wing(prey().add(0, 0.4, 0), 0.5, 14, prey());
            if (t == 1) warn(prey(), 2.4, 15);
        }

        @Override
        public void active(int t) {
            Vec3 p = prey();
            boss.wing(p.add(boss.position().subtract(p).multiply(1, 0, 1).normalize().scale(2.6)).add(0, 0.2, 0), 0.34, 14, p);
            boss.turnTo(p, 7);
            if (t % 9 != 4) return;
            boss.say(SoundEvents.ENDER_DRAGON_FLAP, 3F, 0.9F);
            for (int s = 0; s < 2; s++) hit(at(boss.body.now.wing[s][2], 2.2), 6, 0.7, 0.25);
            hit(near(boss.position().add(0, 1, 0), 3.6, 0.2), 6, 0.7, 0.25);
            boss.burst(ParticleTypes.CLOUD, boss.position().add(boss.forward().scale(2)), 12, 1.2, 0.1);
        }
    };

    /** Up to the roof: hangs there and sings the stones loose, on every place she hears. */
    private final LairMove<Vesper> roost = new LairMove<>(this, "roost", 26, 88, 18, 20) {
        @Override
        public void windup(int t) {
            boss.wing(boss.middle().add(0, ROOF - 4.6, 0), 0.9, 14, null);
        }

        @Override
        public void active(int t) {
            boss.hover(boss.middle().add(0, ROOF - 4.6, 0));
            if (t % 44 == 0) boss.say(SoundEvents.WARDEN_LISTENING, 3F, 0.6F);
            if (t % (9 - boss.phaseIndex()) != 0) return;
            Vec3 at = boss.inside(t % 2 == 0 && !boss.deaf() ? prey() : boss.middle().add((boss.random.nextDouble() - 0.5) * 34, 0, (boss.random.nextDouble() - 0.5) * 34), 1);
            at = new Vec3(at.x, boss.ground(at.x, at.z, boss.middle().y), at.z);
            warn(at, 1.4, 24);
            Shot.fire(boss, Shot.Kind.SLAB, at.add(0, ROOF - 1, 0), new Vec3(0, -0.12, 0), 9).lands((s, on) -> {
                boss.burst(boss.soil(), s.position(), 20, 0.5, 0.2);
                boss.hears(s.position(), null);                        // and so she deceives herself, now and then
            });
        }
    };

    /** Takes hold of whoever is standing in the sound, and drinks. Hurt her and she lets go. */
    private final LairMove<Vesper> drain = new LairMove<>(this, "drain", 20, 60, 14, 20) {
        @Override
        public void start() {
            super.start();
            held = null;
        }

        @Override
        public void windup(int t) {
            if (t < 6) aim = prey();
            if (t == 6) warn(aim, 1.9, 16);
            boss.wing(aim.add(0, 3.4, 0), 0.6, 14, aim);
            if (t == 8) boss.say(SoundEvents.PHANTOM_BITE, 3F, 0.6F);
        }

        @Override
        public void active(int t) {
            if (held == null) {
                boss.wing(aim.add(0, 0.4, 0), 0.7, 20, aim);
                for (LivingEntity e : at(boss.position().add(0, 0.6, 0), 1.9)) {
                    held = e;
                    boss.say(SoundEvents.PHANTOM_BITE, 3F, 0.8F);
                    break;
                }
                if (t > 12 && held == null) boss.nextStage();
                return;
            }
            boss.hover(boss.middle().add(0, 6, 0).lerp(boss.position(), 0.6));
            if (!held.isAlive() || boss.pain > 8 || t > 44) {
                boss.nextStage();
                return;
            }
            Vec3 to = boss.body.now.chest.subtract(0, 1.6, 0);
            Harm.shove(held, to.subtract(held.position()).scale(0.4));
            held.fallDistance = 0;
            if (t % 10 != 0) return;
            boss.strike(held, 3, Vec3.ZERO);
            boss.flare(held.position().add(0, 1, 0), 8, 0.2, 1);
            boss.say(SoundEvents.HONEY_DRINK, 2F, 0.5F);
        }

        @Override
        public void stop() {
            held = null;
        }
    };

    /** Calls her daughters down. They go for noise too; the quiet ones are left alone. */
    private final LairMove<Vesper> swarm = new LairMove<>(this, "swarm", 18, 30, 12, 20) {
        @Override
        public void windup(int t) {
            boss.wing(boss.middle().add(0, 6, 0), 0.5, 10, prey());
            if (t == 4) boss.say(SoundEvents.WARDEN_LISTENING_ANGRY, 3F, 0.7F);
        }

        @Override
        public void active(int t) {
            boss.hover(boss.middle().add(0, 6, 0));
            if (t % 5 == 0 && boss.critters(Critter.Kind.BATLING).size() < 6 + boss.phaseIndex() * 2)
                Critter.spawn(boss, Critter.Kind.BATLING, boss.middle().add((boss.random.nextDouble() - 0.5) * 22, ROOF - 3, (boss.random.nextDouble() - 0.5) * 22), new Vec3(0, -0.1, 0));
        }
    };

    /** That was a bell, and she never could help herself. */
    private final LairMove<Vesper> ring = new LairMove<>(this, "ring", 12, 40, 1, 0) {
        @Override
        public void windup(int t) {
            if (bell != null) boss.turnTo(Vec3.atCenterOf(bell), 18);
            boss.hover(boss.position().add(0, 0.6, 0));
            if (t == 2) boss.say(SoundEvents.PHANTOM_FLAP, 3F, 0.6F);
        }

        @Override
        public void active(int t) {
            if (bell == null) {
                boss.endMove();
                return;
            }
            Vec3 to = Vec3.atCenterOf(bell).subtract(0, 1.4, 0);
            boss.wing(to, 1.15, 16, null);
            for (LivingEntity e : boss.challengers()) if (boss.touches(e.getBoundingBox())) boss.strike(e, 9, boss.wind().normalize().scale(1).add(0, 0.4, 0));
            if (boss.position().distanceTo(to) > 1.9 && t < 39) return;
            boss.say(SoundEvents.BELL_BLOCK, 4F, 0.4F);
            boss.say(SoundEvents.ANVIL_LAND, 2F, 0.6F);
            boss.burst(boss.soil(), Vec3.atCenterOf(bell), 70, 0.6, 0.3);
            mess.set(boss.level(), bell, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());      // that one will not ring again tonight
            bell = null;
            boss.shake(true);
            boss.startMove(stunned);
        }
    };

    @Override
    @Nullable
    public Vec3 dizzy() {
        return body.ready() && doing("stunned") && stage() == BossMove.Stage.ACTIVE ? body.now.head.add(0, 1.3, 0) : null;
    }

    private final LairMove<Vesper> stunned = new LairMove<>(this, "stunned", 8, STUN, 22, 14) {
        @Override
        public void windup(int t) {
            if (t == 0) {
                boss.aloft(false);
                boss.say(SoundEvents.PHANTOM_DEATH, 3F, 0.7F);
            }
        }

        @Override
        public void active(int t) {
            if (boss.comesRound()) boss.nextStage();
        }

        @Override
        public void recover(int t) {
            if (t == 4) {
                boss.aloft(true);
                boss.wind(new Vec3(0, 0.25, 0));
            }
            if (t > 4) boss.hover(boss.position().add(0, 2.5, 0));
        }

        @Override
        public void stop() {
            if (!boss.dying()) boss.aloft(true);
        }
    };

    private final LairMove<Vesper> death = new LairMove<>(this, "death", 14, 76, 12, 0) {
        @Override
        public void windup(int t) {
            if (t == 0) {
                boss.aloft(false);
                boss.say(SoundEvents.WARDEN_DEATH, 3F, 0.8F);
            }
        }

        @Override
        public void active(int t) {
            if (t % 14 == 0) boss.say(SoundEvents.WARDEN_HEARTBEAT, 4F, 1 - t * 0.006F);
        }

        @Override
        public void recover(int t) {
            if (t != 10) return;
            boss.flare(boss.body.now.chest, 60, 0.9, 0.9);
            boss.burst(ParticleTypes.LARGE_SMOKE, boss.body.now.chest, 90, 1.4, 0.05);
            boss.say(SoundEvents.PHANTOM_DEATH, 4F, 0.4F);
            boss.end();
        }
    };

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(HANGS, false);
    }

    static Vesper lay(net.minecraft.world.level.ServerLevelAccessor level, BlockPos home) {
        return lay(ForlornFossil.VESPER.get(), level, home);
    }
}
