package IGoByJake.forlornfossil.venus;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.boss.Act;
import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.boss.BossPart;
import IGoByJake.forlornfossil.boss.BossPhase;
import IGoByJake.forlornfossil.boss.LairMove;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.boss.Quarry;
import IGoByJake.forlornfossil.entity.Critter;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.entity.Shot;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

/**
 * The Sporestag: whatever it was, the fungus has had it for so long that it wears the forest on its head.
 * <p>
 * Where it runs, toadstools come up out of its hoofprints. They are its larder and its powder magazine: it grazes among
 * them to heal, and it can call them all to burst. They are also the only way up to its crown, the great cap between the
 * antlers, where it can really be hurt: bounce, strike the crown three times from the air, and it goes down.
 */
public class Sporestag extends Quarry {
    private static final EntityDataAccessor<Integer> CAPS = SynchedEntityData.defineId(Sporestag.class, EntityDataSerializers.INT);
    public static final double ARENA = 21;
    private static final int HEAD = 0, CROWN = 1, MOST = 13;
    /** Blows to the crown from the air that bring it down; or this much hurt done to it from anywhere. */
    private static final int KNOCKS = 3;
    private static final float ENOUGH = 70;

    public final Gait body = new Gait(Gait.Build.STAG);
    private final Gait.Frame frame = new Gait.Frame(Gait.Build.STAG);
    private int knocks, passes, planted;
    private float crowned;
    private double ripe, ripeO;

    public Sporestag(EntityType<? extends Sporestag> type, Level level) {
        super(type, level, 0xFF9A3A);
        barColour(BossEvent.BossBarColor.YELLOW);
        body.landing = this::foot;
    }

    public static AttributeSupplier.Builder attributes() {
        return PhasedBoss.attributes().add(Attributes.MAX_HEALTH, 400).add(Attributes.ARMOR, 4);
    }

    // ------------------------------------------------------------------ body

    @Override
    protected BossPart[] createParts() {
        return new BossPart[]{new BossPart(this, 1.1F, 1.1F), new BossPart(this, 2.6F, 1.9F), new BossPart(this, 1.8F, 1.9F), new BossPart(this, 1.7F, 1.7F)};
    }

    @Override
    protected void placeParts(BossPart[] parts) {
        parts[HEAD].middle(body.now.head);
        parts[CROWN].middle(StagBody.crown(body.now));
        parts[2].middle(body.now.chest);
        parts[3].middle(body.now.hips);
    }

    @Override
    protected void live(String move, int stage, double t, double n) {
        StagBody.pose(body, move, stage, t, n, asleep(), side(), tickCount);
        body.tick(position(), getYRot(), Mth.wrapDegrees(yHeadRot - getYRot()), this::ground);
        ripeO = ripe;
        ripe = Mth.lerp(0.15, ripe, move.equals("ripen") && stage < 2 ? 1 : 0);
        if (level().isClientSide && !asleep() && random.nextInt(4) == 0) {
            Vec3 c = StagBody.crown(body.now);
            level().addParticle(light(), c.x + (random.nextDouble() - 0.5) * 2.4, c.y - 0.4, c.z + (random.nextDouble() - 0.5) * 2.4, 0, -0.03, 0);
        }
    }

    @Override
    public void draw(float partial, float age, Pieces.Sink out) {
        if (!body.ready()) return;
        frame.between(body.before, body.now, partial);
        StagBody.place(frame, age, asleep() ? 0.1 : 0.75, caps(), Mth.lerp(partial, ripeO, ripe), out);
    }

    @Override
    protected SoundEvent footfall() {
        return SoundEvents.HORSE_STEP;
    }

    @Override
    protected double heavy() {
        return 1.4;
    }

    @Override
    protected int turnWeight() {
        return 6;
    }

    @Override
    protected double arena() {
        return ARENA;
    }

    @Override
    protected double wakesAt() {
        return 8;
    }

    @Override
    protected BossMove<?> waking() {
        return wake;
    }

    @Override
    protected BossMove<?> dies() {
        return death;
    }

    public int caps() {
        return entityData.get(CAPS);
    }

    @Override
    protected void settled() {
        entityData.set(CAPS, 3);
        knocks = 0;
        crowned = 0;
    }

    // ------------------------------------------------------------------ toadstools

    public List<Prop> toadstools() {
        List<Prop> all = new java.util.ArrayList<>(props(Prop.Kind.TOADSTOOL));
        all.addAll(props(Prop.Kind.BIG_TOADSTOOL));
        return all;
    }

    /** One comes up here, if there is room for it. */
    public void plant(Vec3 at, boolean big, int ticks) {
        at = floor(inside(at, 1.5));
        double room = big ? 2.6 : 1.9;
        List<Prop> all = toadstools();
        for (Prop p : all) if (p.position().distanceTo(at) < room) {
            if (!big || p.kind() == Prop.Kind.BIG_TOADSTOOL) return;
            p.discard();                                            // a big one shoulders the small ones aside
        }
        all.removeIf(net.minecraft.world.entity.Entity::isRemoved);
        if (all.size() >= MOST) all.stream().filter(p -> p.kind() == Prop.Kind.TOADSTOOL).findFirst().ifPresent(p -> p.crumble(null));
        Prop.put(this, big ? Prop.Kind.BIG_TOADSTOOL : Prop.Kind.TOADSTOOL, at, random.nextInt(360)).lives(ticks);
        say(SoundEvents.FUNGUS_PLACE, 1.2F, 0.6F);
    }

    /** Out of its hoofprints, and whatever was in its way goes under. */
    private void tread(int every) {
        for (Prop p : toadstools()) if (p.tickCount > 20 && p.position().distanceTo(position().add(forward().scale(1.4))) < 1.7) p.crumble(null);
        if (++planted % every == 0) plant(position().subtract(forward().scale(2.8)).add(Gait.left(getYRot()).scale(random.nextDouble() - 0.5)), planted % (every * 3) == 0, 420);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (asleep() || dying() || isRemoved()) return;
        for (Critter c : critters(Critter.Kind.SPORELING)) if (c.tickCount > 260) {              // left alone they take root
            plant(c.position(), true, 500);
            c.discard();
        }
    }

    // ------------------------------------------------------------------ the fight

    @Override
    protected List<BossPhase<?>> createPhases() {
        return List.of(new Act<>(this, "wary", 0.67, this::choose, this::amble, () -> { }), new Act<>(this, "rut", 0.34, this::choose, this::amble, () -> sheds(2)),
                new Act<>(this, "bloom", -1, this::choose, this::amble, () -> sheds(1)));
    }

    private void amble() {
        int act = phaseIndex();
        prowl(prey(), 8.5 - act * 0.7, 0.2 + act * 0.05, 4.5 + act);
        if (tickCount % 4 == 0 && random.nextInt(9) == 0) plant(position().subtract(forward().scale(2.6)), false, 420);
    }

    private BossMove<?> choose() {
        Vec3 to = prey().subtract(position());
        double far = to.horizontalDistance(), gap = Math.abs(gap(prey()));
        int act = phaseIndex(), n = toadstools().size();
        if (gap > 115 && far < 5) return kick;
        may(sweep, far < 6 ? 7 : 1);
        may(toss, far < 6 ? 5 : 0);
        may(charge, far > 6 ? 8 : 2);
        may(stomp, far < 8 ? 4 : 1);
        may(spores, 4);
        may(ripen, n > 5 ? 5 + act : 0);
        may(young, critters(Critter.Kind.SPORELING).size() < 3 ? 3 : 0);
        may(graze, getHealth() < getMaxHealth() * 0.85F && n > 4 && far > 7 ? 4 : 0);
        if (act > 0) may(leap, 5);
        if (act > 1) may(herd, 7);
        return pick();
    }

    /** A cap comes off the crown and takes root where it falls. */
    private void sheds(int left) {
        Vec3 c = StagBody.crown(body.now);
        entityData.set(CAPS, left);
        burst(net.minecraft.core.particles.ParticleTypes.CRIMSON_SPORE, c, 80, 1.6, 0.2);
        flare(c, 40, 1, 0.6);
        say(SoundEvents.FUNGUS_BREAK, 4F, 0.4F);
        shake(true);
        plant(position().add(forward().scale(-4)), true, 900);
        falls();
    }

    private void falls() {
        knocks = 0;
        crowned = 0;
        side(random.nextBoolean() ? 1 : -1);
        startMove(daze);
    }

    public boolean open() {
        return doing("daze") && stage() != BossMove.Stage.WINDUP || doing("snagged");
    }

    /** Up there it is soft. Everything else about it is bark and old leather. */
    @Override
    protected float suffers(DamageSource source, float amount, @Nullable Vec3 from) {
        if (doing("wake")) return 0;
        boolean crown = struck() == CROWN || meets(source, StagBody.crown(body.now), 1.2);
        if (!crown) return amount * (open() ? 1.15F : struck() == HEAD ? 0.8F : 0.5F);
        flare(StagBody.crown(body.now), 14, 0.6, 0.5);
        say(SoundEvents.SHROOMLIGHT_BREAK, 2F, 0.7F);
        if (!open()) {
            crowned += amount;
            if (source.getDirectEntity() instanceof LivingEntity by && !by.onGround() && by.getY() > getY() + 1.5) knocks++;
            if (knocks >= KNOCKS || crowned > ENOUGH) falls();
        }
        return amount * (open() ? 1.7F : source.getDirectEntity() instanceof LivingEntity ? 2.2F : 1.2F);
    }

    @Override
    protected void wounded(DamageSource source, float amount) {
        say(SoundEvents.GOAT_HURT, 1.6F, 0.5F);
        burst(net.minecraft.core.particles.ParticleTypes.CRIMSON_SPORE, body.now.chest, 6, 0.6, 0.05);
    }

    private void sicken(LivingEntity e) {
        e.addEffect(new MobEffectInstance(MobEffects.POISON, 50, 0, false, true));
    }

    private Vec3 brow() {
        return body.now.head.add(body.now.headWay.scale(1.1)).add(body.now.headUp.scale(0.5));
    }

    private final LairMove<Sporestag> wake = new LairMove<>(this, "wake", 34, 26, 16, 10) {
        @Override
        public void windup(int t) {
            if (t % 9 == 3) boss.say(SoundEvents.FUNGUS_STEP, 2F, 0.5F);
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 4);
            if (t != 4) return;
            boss.say(SoundEvents.RAVAGER_ROAR, 3F, 1.4F);
            boss.say(SoundEvents.GOAT_SCREAMING_AMBIENT, 4F, 0.4F);
            boss.flare(StagBody.crown(boss.body.now), 60, 1.1, 0.7);
            boss.shake(true);
            for (int i = 0; i < 5; i++) {                             // the first of them, so that there is a way up from the start
                double a = i * Math.PI * 2 / 5 + 0.4;
                plant(boss.middle().add(Math.cos(a) * 11, 0, Math.sin(a) * 11), i % 2 == 0, 900);
            }
        }
    };

    /** Lowers all of it and mows, one way and then the other. */
    private final LairMove<Sporestag> sweep = new LairMove<>(this, "sweep", 15, 25, 12, 14) {
        @Override
        public void start() {
            super.start();
            boss.side(boss.random.nextBoolean() ? 1 : -1);
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 6);
            if (far() > 4) boss.run(prey(), 0.3, 6);
        }

        @Override
        public void active(int t) {
            if (t == StagBody.CUT_ONE - 2 || t == StagBody.CUT_TWO - 2) boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 3F, 0.5F);
            if (t < StagBody.CUT_TWO - 4 && t > 8) {
                boss.turnTo(prey(), 7);
                boss.run(prey(), 0.26, 7);
            }
            if (t != StagBody.CUT_ONE && t != StagBody.CUT_TWO) return;
            Vec3 at = boss.position().add(boss.forward().scale(2.6)).add(0, 1, 0);
            hit(near(at, 3.4, -1), 10, 1.1, 0.35);
            for (Prop p : toadstools()) if (p.position().distanceTo(at) < 3) p.crumble(null);
        }
    };

    /** Gets its antlers under you and throws you over its shoulder. It is a way up like any other. */
    private final LairMove<Sporestag> toss = new LairMove<>(this, "toss", 18, 9, 14, 16) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 6);
            if (far() > 3.4) boss.run(prey(), 0.34, 6);
            if (t == 10) boss.say(SoundEvents.GOAT_PREPARE_RAM, 3F, 0.5F);
        }

        @Override
        public void active(int t) {
            if (t > 4) return;
            if (t == 1) boss.say(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 3F, 0.5F);
            for (LivingEntity e : near(boss.position().add(boss.forward().scale(2.8)).add(0, 1, 0), 2, -1))
                if (boss.strike(e, 9, Vec3.ZERO)) {
                    IGoByJake.forlornfossil.entity.Harm.shove(e, boss.forward().scale(-0.25).add(0, 1.25, 0));
                    e.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 26, 0, false, false));
                }
        }
    };

    /** Head down and through. Each pass leaves a line of toadstools; at the end of the last one its antlers go into the trees and stay there. */
    private final LairMove<Sporestag> charge = new LairMove<>(this, "charge", 24, 150, 16, 16) {
        private Vec3 way = Vec3.ZERO;
        private int since;

        @Override
        public void start() {
            super.start();
            passes = 0;
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 7);
            if (t == 4) boss.say(SoundEvents.GOAT_PREPARE_RAM, 4F, 0.4F);
            if (t % 9 == 7) boss.burst(boss.soil(), boss.body.now.foot[0], 12, 0.3, 0.1);
            way = boss.forward();
            since = 0;
        }

        @Override
        public void active(int t) {
            since++;
            Vec3 on = boss.position().add(way.scale(8));
            Vec3 to = prey().subtract(boss.position()).multiply(1, 0, 1);
            if (since < 14 && to.normalize().dot(way) > 0.5) way = way.lerp(to.normalize(), 0.07).normalize();        // it leads you a little, not much
            boss.run(on, 0.86, 6);
            tread(7);
            if (hit(at(brow(), 1.7), 13, 1.5, 0.55)) boss.say(SoundEvents.GOAT_RAM_IMPACT, 4F, 0.6F);
            if (since < 10 || boss.position().add(way.scale(2)).subtract(boss.middle()).horizontalDistance() < ARENA - 1.2 || boss.position().subtract(boss.middle()).dot(way) < 0) return;
            if (++passes > boss.phaseIndex()) boss.startMove(snagged);
            else {                                                     // round, and again
                way = to.normalize();
                since = -6;
                boss.say(SoundEvents.GOAT_PREPARE_RAM, 4F, 0.5F);
                boss.burst(boss.soil(), boss.position(), 40, 1.2, 0.2);
            }
        }
    };

    private final LairMove<Sporestag> snagged = new LairMove<>(this, "snagged", 4, 60, 12, 18) {
        @Override
        public void windup(int t) {
            if (t != 0) return;
            boss.say(SoundEvents.CROP_BREAK, 4F, 0.4F);
            boss.say(SoundEvents.FUNGUS_BREAK, 4F, 0.5F);
            boss.burst(boss.soil(), brow(), 40, 0.8, 0.2);
            boss.shake(false);
        }

        @Override
        public void active(int t) {
            if (t % 12 == 4) boss.say(SoundEvents.GOAT_SCREAMING_HURT, 2F, 0.5F);
        }
    };

    /** Up on its hind legs and down: a ring, and wherever it runs out something grows. */
    private final LairMove<Sporestag> stomp = new LairMove<>(this, "stomp", 21, 8, 16, 14) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 5);
            if (t == 3) boss.say(SoundEvents.HORSE_ANGRY, 4F, 0.5F);
        }

        @Override
        public void active(int t) {
            if (t != 3) return;
            Vec3 at = boss.position().add(boss.forward().scale(1.8));
            hit(near(at.add(0, 1, 0), 2.6, -1), 12, 0.8, 0.45);
            boss.quake(at, 10, 6);
            for (int i = 0; i < 3 + boss.phaseIndex(); i++) {
                Vec3 up = boss.floor(boss.inside(i == 0 ? prey() : boss.position().add((boss.random.nextDouble() - 0.5) * 18, 0, (boss.random.nextDouble() - 0.5) * 18), 2));
                boolean big = i % 2 == 0;
                Field.mark(boss, up, big ? 1.6 : 1.1, 22 + i * 4, glow, 4).ends(() -> plant(up, big, 420));
            }
        }
    };

    /** Shakes the crown. What comes off it takes its time coming down. */
    private final LairMove<Sporestag> spores = new LairMove<>(this, "spores", 12, 32, 10, 18) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 5);
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 3);
            if (t % (boss.phaseIndex() > 1 ? 2 : 3) != 0) return;
            if (t % 6 == 0) boss.say(SoundEvents.SHROOMLIGHT_STEP, 3F, 0.6F);
            Vec3 from = StagBody.crown(boss.body.now), to = t % 9 == 0 ? prey() : prey().add((boss.random.nextDouble() - 0.5) * 13, 0, (boss.random.nextDouble() - 0.5) * 13), d = to.subtract(from).multiply(1, 0, 1);
            Shot.fire(boss, Shot.Kind.SPORE, from, d.scale(0.04).add(0, 0.42, 0), 3).lives(150).homes(t % 9 == 0 ? boss.nearest() : null, 1.5).lands((s, on) -> {
                if (on != null) sicken(on);
                Field.pool(boss, boss.floor(s.position()), 1.6, 60, glow, 0).touches(12, Sporestag.this::sicken);
            });
        }
    };

    /** Calls to them, and every last one swells up and bursts. The fewer there are, the better for you. */
    private final LairMove<Sporestag> ripen = new LairMove<>(this, "ripen", 18, 44, 14, 24) {
        @Override
        public void active(int t) {
            if (t == 0) {
                boss.say(SoundEvents.GOAT_SCREAMING_AMBIENT, 5F, 0.35F);
                boss.shake(false);
                int i = 0;
                for (Prop p : toadstools()) {
                    double r = p.kind() == Prop.Kind.BIG_TOADSTOOL ? 3.4 : 2.5;
                    p.lives(p.tickCount + 200);
                    Field.mark(boss, p.position(), r, 32 + i++ % 5 * 3, 0xFFC04A, 0).ends(() -> {
                        if (p.isRemoved()) return;                 // someone was quicker
                        Vec3 at = p.position();
                        p.crumble(null);
                        for (LivingEntity e : at(at.add(0, 1, 0), r)) if (boss.strike(e, 9, e.position().subtract(at).multiply(1, 0, 1).normalize().scale(0.7).add(0, 0.5, 0))) sicken(e);
                        boss.flare(at.add(0, 1, 0), 24, 1, 0.8);
                        boss.say(SoundEvents.SLIME_BLOCK_BREAK, 3F, 0.5F);
                        Field.pool(boss, at, r * 0.6, 50, glow, 0).touches(12, Sporestag.this::sicken);
                    });
                }
            }
            if (t % 8 == 0) for (Prop p : toadstools()) boss.burst(boss.light(), p.middle(), 3, 0.7, 0.1);
        }
    };

    private final LairMove<Sporestag> young = new LairMove<>(this, "young", 12, 26, 10, 20) {
        @Override
        public void active(int t) {
            if (t % 7 != 2) return;
            Vec3 way = boss.forward().yRot((boss.random.nextFloat() - 0.5F) * 3).scale(0.3).add(0, 0.3, 0);
            Critter.spawn(boss, Critter.Kind.SPORELING, StagBody.crown(boss.body.now), way);
            boss.say(SoundEvents.FUNGUS_HIT, 3F, 1.2F);
        }
    };

    /** Whoever stands behind it. */
    private final LairMove<Sporestag> kick = new LairMove<>(this, "kick", 11, 11, 10, 8) {
        @Override
        public void start() {
            super.start();
            boss.side(boss.gap(prey()) > 0 ? -1 : 1);
        }

        @Override
        public void active(int t) {
            if (t != 4) return;
            Vec3 at = boss.position().subtract(boss.forward().scale(3)).add(0, 1.2, 0);
            boss.say(SoundEvents.PLAYER_ATTACK_STRONG, 3F, 0.5F);
            hit(at(at, 2.1), 11, 1.8, 0.6);
        }
    };

    /** Over your head, and a ring of them comes up round where it lands. */
    private final LairMove<Sporestag> leap = new LairMove<>(this, "leap", 16, 22, 14, 12) {
        private Vec3 from = Vec3.ZERO, to = Vec3.ZERO;

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 7);
            if (t != 15) return;
            from = boss.position();
            to = boss.inside(prey(), 2);
            Field.mark(boss, boss.floor(to), 2.6, 23, glow, 0);
            boss.say(SoundEvents.GOAT_LONG_JUMP, 4F, 0.5F);
        }

        @Override
        public void active(int t) {
            boss.arc(from, to, (t + 1) / 22.0, 4.5);
        }

        @Override
        public void recover(int t) {
            boss.lands();
            if (t == 12 && boss.phaseIndex() > 1 && boss.random.nextInt(2) == 0) boss.startMove(ripen);      // get out of the ring
            if (t != 0) return;
            hit(near(boss.position().add(0, 1, 0), 2.8, -1), 12, 0.9, 0.5);
            boss.quake(boss.position(), 8, 6);
            int n = 7;
            for (int i = 0; i < n; i++) {
                double a = i * Math.PI * 2 / n;
                Vec3 at = boss.position().add(Math.cos(a) * 5.5, 0, Math.sin(a) * 5.5);
                plant(at, false, 300);
            }
        }

        @Override
        public void stop() {
            boss.lands();
        }
    };

    /** Round and round you at a gallop, fencing you in; then it comes through the fence. */
    private final LairMove<Sporestag> herd = new LairMove<>(this, "herd", 10, 86, 1, 0) {
        private Vec3 round = Vec3.ZERO;

        @Override
        public void windup(int t) {
            round = boss.inside(prey(), 9);
            boss.turnTo(prey(), 5);
        }

        @Override
        public void active(int t) {
            Vec3 d = boss.position().subtract(round).multiply(1, 0, 1);
            double a = Math.atan2(d.z, d.x) + 0.7, r = Mth.lerp(t / 86.0, 9, 6.5);
            boss.run(round.add(Math.cos(a) * r, 0, Math.sin(a) * r), 0.74, 12);
            boss.lookAt = prey();
            if (t % 5 == 0) plant(boss.position().subtract(boss.forward().scale(2.8)), false, 340);
            hit(at(brow(), 1.4), 7, 0.9, 0.35);
        }

        @Override
        public void recover(int t) {
            boss.startMove(charge);
        }
    };

    /** Eats what it has sown, and is the better for it. The crown hangs low while it does. */
    private final LairMove<Sporestag> graze = new LairMove<>(this, "graze", 26, 100, 12, 20) {
        @Override
        public void windup(int t) {
            if (t == 6) boss.say(SoundEvents.GOAT_EAT, 3F, 0.5F);
        }

        @Override
        public void active(int t) {
            if (boss.pain > 16) {
                boss.nextStage();
                return;
            }
            if (t % 12 != 6) return;
            boss.say(SoundEvents.GOAT_EAT, 3F, 0.5F);
            for (Prop p : toadstools()) {
                Vec3 d = boss.body.now.head.subtract(p.middle());
                for (int i = 1; i < 5; i++) boss.burst(boss.light(), p.middle().add(d.scale(i / 5.0)), 1, 0.1, 0.02);
            }
            boss.heal(0.7F * toadstools().size());
            boss.showProgress();
        }
    };

    private final LairMove<Sporestag> daze = new LairMove<>(this, "daze", 12, 92, 22, 16) {
        @Override
        public void windup(int t) {
            if (t != 0) return;
            boss.say(SoundEvents.GOAT_SCREAMING_DEATH, 3F, 0.5F);
            boss.burst(boss.soil(), boss.position(), 50, 1.4, 0.2);
        }

        @Override
        public void active(int t) {
            if (t % 22 == 10) boss.say(SoundEvents.GOAT_SCREAMING_HURT, 2F, 0.4F);
            if (boss.pain > boss.getMaxHealth() * 0.17F && t > 30) boss.nextStage();
        }
    };

    private final LairMove<Sporestag> death = new LairMove<>(this, "death", 30, 74, 10, 0) {
        @Override
        public void windup(int t) {
            if (t == 2) boss.say(SoundEvents.GOAT_SCREAMING_DEATH, 5F, 0.35F);
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.say(SoundEvents.GENERIC_EXPLODE, 1.5F, 0.5F);
                boss.burst(boss.soil(), boss.position(), 60, 1.6, 0.2);
            }
            if (t % 6 == 0) boss.burst(net.minecraft.core.particles.ParticleTypes.CRIMSON_SPORE, boss.body.now.chest, 30, 1.5, 0.1);
            if (t % 18 == 9) for (Prop p : toadstools()) {
                p.crumble(null);
                break;
            }
        }

        @Override
        public void recover(int t) {
            if (t != 8) return;
            boss.flare(boss.body.now.chest, 80, 1.2, 0.9);
            boss.say(SoundEvents.FUNGUS_BREAK, 4F, 0.4F);
            boss.end();
        }
    };

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CAPS, 3);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(CAPS, 3 - Mth.clamp(phaseIndex(), 0, 2));
    }

    static Sporestag lay(net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.core.BlockPos home) {
        return lay(ForlornFossil.SPORESTAG.get(), level, home);
    }
}
