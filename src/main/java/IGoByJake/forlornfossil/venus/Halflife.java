package IGoByJake.forlornfossil.venus;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.boss.Act;
import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.boss.BossPart;
import IGoByJake.forlornfossil.boss.BossPhase;
import IGoByJake.forlornfossil.boss.LairMove;
import IGoByJake.forlornfossil.boss.Paired;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.entity.Critter;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.entity.Harm;
import IGoByJake.forlornfossil.entity.Ray;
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
 * The Halflife: a salamander that has lain so long in what glows down there that it can no longer be cut in two for good.
 * <p>
 * Whole, it is a big quick animal with acid in it; when its rush ends in a wall it lands on its back. Hurt enough, it
 * splits. The halves share what life there is: bring one down and it runs out into a puddle, and the other comes to put
 * it back together, unless that one goes down too while the first still lies there. Do that twice and they flow into one
 * again, which is worse, because by then it is no longer stable.
 */
public class Halflife extends Paired {
    private static final EntityDataAccessor<Boolean> HALF = SynchedEntityData.defineId(Halflife.class, EntityDataSerializers.BOOLEAN);
    public static final double ARENA = 20;
    /** What one half takes before it runs out; how much of it reaches the life they share; and what going down together costs. */
    private static final float STAMINA = 55, SEEPS = 0.2F, TOGETHER = 0.155F;
    private static final double LICK = 9;

    public Gait body = new Gait(Gait.Build.NEWT);
    private Gait.Frame frame = new Gait.Frame(Gait.Build.NEWT);
    private boolean small;
    private float left = STAMINA, spill;
    private int downs, wait;
    private double swell, swellO, melt, meltO;

    public Halflife(EntityType<? extends Halflife> type, Level level) {
        super(type, level, 0x9CFF3A);
        barColour(BossEvent.BossBarColor.GREEN);
        body.landing = this::foot;
    }

    public static AttributeSupplier.Builder attributes() {
        return PhasedBoss.attributes().add(Attributes.MAX_HEALTH, 380).add(Attributes.ARMOR, 2);
    }

    // ------------------------------------------------------------------ body

    @Override
    protected BossPart[] createParts() {
        return new BossPart[]{new BossPart(this, 1.5F, 1.0F), new BossPart(this, 1.7F, 1.1F), new BossPart(this, 1.6F, 1.1F), new BossPart(this, 1.1F, 0.9F)};
    }

    @Override
    protected void placeParts(BossPart[] parts) {
        parts[0].middle(body.now.head);
        parts[1].middle(body.now.chest);
        parts[2].middle(body.now.hips);
        parts[3].middle(body.now.tail[4]);
    }

    public boolean half() {
        return entityData.get(HALF);
    }

    public double size() {
        return half() ? NewtBody.HALF : 1;
    }

    @Override
    protected void live(String move, int stage, double t, double n) {
        if (small != half()) {
            small = half();
            Gait.Build b = Gait.Build.NEWT.scaled(size());
            body = new Gait(b);
            body.landing = this::foot;
            frame = new Gait.Frame(b);
        }
        NewtBody.pose(body, move, stage, t, n, asleep(), side(), tickCount + (second() ? 40 : 0));
        body.tick(position(), getYRot(), Mth.wrapDegrees(yHeadRot - getYRot()), this::ground);
        swellO = swell;
        swell = Mth.lerp(0.14, swell, move.equals("pulse") || move.equals("meltdown") || move.equals("split") || move.equals("spit") && stage == 0 ? 1 : act() > 1 ? 0.45 : 0.1);
        meltO = melt;
        melt = Mth.lerp(0.1, melt, move.equals("puddle") && stage < 2 || move.equals("death") ? 1 : 0);
        if (level().isClientSide && !asleep() && random.nextInt(act() > 1 ? 2 : 5) == 0) {
            Vec3 at = body.now.back;
            level().addParticle(light(), at.x + (random.nextDouble() - 0.5) * 1.6, at.y + 0.4, at.z + (random.nextDouble() - 0.5) * 1.6, 0, 0.05, 0);
        }
    }

    @Override
    public void draw(float partial, float age, Pieces.Sink out) {
        if (!body.ready() || small != half()) return;
        frame.between(body.before, body.now, partial);
        NewtBody.place(frame, size(), age, asleep() ? 0.25 : 0.8, Mth.lerp(partial, swellO, swell), lick(partial), Mth.lerp(partial, meltO, melt), out);
    }

    /** How far its tongue is out just now. */
    private double lick(float partial) {
        if (!doing("tongue") || stage() != BossMove.Stage.ACTIVE) return 0;
        return LICK * size() * Math.sin(Math.PI * Mth.clamp((stageTicks() + partial) / 14, 0, 1));
    }

    @Override
    protected SoundEvent footfall() {
        return SoundEvents.SLIME_SQUISH_SMALL;
    }

    @Override
    protected double heavy() {
        return 0.6;
    }

    @Override
    protected int turnWeight() {
        return half() ? 4 : 5;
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

    // ------------------------------------------------------------------ two of it

    @Override
    protected boolean two() {
        return half();
    }

    @Override
    protected void joined(Paired second) {
        if (!(second instanceof Halflife h)) return;
        h.entityData.set(HALF, true);
        h.left = STAMINA;
        h.dash(forward().yRot(1.6F).scale(0.8));
        dash(forward().yRot(-1.6F).scale(0.8));
    }

    @Nullable
    private Halflife mate() {
        return other() instanceof Halflife h ? h : null;
    }

    public boolean down() {
        return doing("puddle") && stage() != BossMove.Stage.RECOVER;
    }

    @Override
    protected void settled() {
        entityData.set(HALF, false);
        left = STAMINA;
        downs = 0;
        spill = 0;
    }

    /** Both are down at once. */
    private void together() {
        Halflife f = (Halflife) first(), m = f.mate();
        f.downs++;
        for (Halflife h : m == null ? List.of(f) : List.of(f, m)) {
            h.flare(h.position().add(0, 0.5, 0), 40, 1.2, 0.8);
            h.burst(net.minecraft.core.particles.ParticleTypes.ITEM_SLIME, h.position(), 50, 1.2, 0.2);
            h.wait = 60;
        }
        f.say(SoundEvents.SLIME_BLOCK_BREAK, 4F, 0.4F);
        f.shake(true);
        float to = f.downs > 1 ? f.getMaxHealth() * 0.33F : Math.max(f.getMaxHealth() * 0.45F, f.getHealth() - f.getMaxHealth() * TOGETHER);
        f.take(Math.max(1, f.getHealth() - to), null);
    }

    private void whole() {
        Halflife m = mate();
        if (m != null) {
            for (int i = 1; i < 7; i++) burst(light(), position().lerp(m.position(), i / 7.0).add(0, 0.4, 0), 6, 0.3, 0.05);
            m.discard();
        }
        entityData.set(HALF, false);
        startMove(split);
    }

    // ------------------------------------------------------------------ the fight

    @Override
    protected List<BossPhase<?>> createPhases() {
        return List.of(new Act<>(this, "whole", 0.67, this::choose, this::slink, () -> { }), new Act<>(this, "halves", 0.34, this::choose, this::slink, () -> {
            if (!second()) startMove(parts);
        }), new Act<>(this, "unstable", -1, this::choose, this::slink, () -> {
            if (!second()) whole();
        }));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (wait > 0) wait--;
    }

    private void slink() {
        int act = act();
        Vec3 p = prey();
        if (half() && mate() != null) {                             // one each side of you
            Vec3 across = p.subtract(mate().position()).multiply(1, 0, 1);
            if (across.length() > 1) {
                run(inside(p.add(across.normalize().scale(7)), 1.5), 0.34, 8);
                lookAt = p;
                return;
            }
        }
        prowl(p, 7, act > 1 ? 0.34 : 0.26, 8);
    }

    private BossMove<?> choose() {
        int act = act();
        double far = prey().subtract(position()).horizontalDistance();
        boolean behind = Math.abs(gap(prey())) > 80;
        Halflife m = mate();
        if (half() && m != null && m.down()) return wait > 0 ? null : tend;
        may(tail, far < 5 ? behind ? 12 : 4 : 0);
        may(snap, far < 8 && !behind ? 7 : 1);
        may(tongue, far > 4 && far < 11 && !behind ? 5 : 0);
        may(spit, far > 5 ? 5 : 2);
        may(skitter, half() ? 2 : 6);
        may(leap, half() ? 5 : 2);
        if (!half()) may(pulse, act > 1 ? 5 : 3);
        else if (!second() && m != null && m.move() == null) may(bond, 6);
        if (act > 1) {
            may(meltdown, 4);
            may(split, critters(Critter.Kind.NEWT).size() < 4 ? 4 : 0);
        }
        return pick();
    }

    public boolean open() {
        return doing("belly") && stage() != BossMove.Stage.WINDUP;
    }

    @Override
    protected float suffers(DamageSource source, float amount, @Nullable Vec3 from) {
        if (doing("wake") || doing("parts")) return 0;
        if (!half()) {
            spill += amount;
            if (act() > 1 && spill > 26) {                          // it cannot hold itself together
                spill = 0;
                if (critters(Critter.Kind.NEWT).size() < 5) Critter.spawn(this, Critter.Kind.NEWT, body.now.back, new Vec3(random.nextDouble() - 0.5, 0.35, random.nextDouble() - 0.5));
            }
            return amount * (open() ? 1.7F : 1);
        }
        if (down() || invulnerableTime > 10) return 0;
        left -= amount;
        pain += amount;
        say(SoundEvents.SLIME_SQUISH, 1.4F, 0.8F);
        burst(net.minecraft.core.particles.ParticleTypes.ITEM_SLIME, body.now.chest, 8, 0.5, 0.1);
        Halflife f = (Halflife) first();
        // what they share only ebbs so far, until they have been down together twice
        bleeds(source, Math.max(0, Math.min(amount * SEEPS, f.getHealth() - f.getMaxHealth() * 0.355F)));
        if (left <= 0 && !dying()) {
            startMove(puddle);
            Halflife m = mate();
            if (m != null && m.down()) together();
        }
        return 0;
    }

    @Override
    protected void wounded(DamageSource source, float amount) {
        say(SoundEvents.SLIME_SQUISH, 1.6F, 0.6F);
        burst(net.minecraft.core.particles.ParticleTypes.ITEM_SLIME, body.now.chest, 8, 0.5, 0.1);
    }

    private void burns(LivingEntity e) {
        e.addEffect(new MobEffectInstance(MobEffects.POISON, 40, 0, false, true));
    }

    private void pool(Vec3 at, double r, int ticks) {
        Field.pool(this, floor(at), r, ticks, glow, 0).touches(10, e -> {
            strike(e, 2, Vec3.ZERO);
            burns(e);
        });
    }

    private Vec3 mouth() {
        return body.now.head.add(body.now.headWay.scale(0.8 * size()));
    }

    private final LairMove<Halflife> wake = new LairMove<>(this, "wake", 26, 28, 14, 10) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 4);
            if (t % 8 == 2) boss.say(SoundEvents.SLIME_SQUISH, 2F, 0.4F);
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 5);
            if (t != 3) return;
            boss.say(SoundEvents.RAVAGER_ROAR, 3F, 1.7F);
            boss.say(SoundEvents.AXOLOTL_IDLE_AIR, 4F, 0.3F);
            boss.flare(mouth(), 40, 1, 0.6);
            boss.shake(true);
        }
    };

    /** Three gobs, five when it is far gone, where you are about to be. What they hit stays wet. */
    private final LairMove<Halflife> spit = new LairMove<>(this, "spit", 14, 33, 10, 14) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 8);
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 6);
            if (t % 11 != 5) return;
            LivingEntity e = boss.nearest();
            int fan = act() > 1 ? 1 : 0;
            for (int i = -fan; i <= fan; i++) {
                Vec3 to = (e == null ? prey() : e.position().add(e.getDeltaMovement().multiply(8, 0, 8))).add(boss.forward().yRot(1.57F).scale(i * 3.5));
                Shot.fire(boss, Shot.Kind.ACID, mouth(), Shot.lob(Shot.Kind.ACID, mouth(), to, 0.62), 6).big(half() ? 1 : 1.4F).lands((s, on) -> pool(s.position(), half() ? 1.5 : 2, 110));
            }
            boss.say(SoundEvents.LLAMA_SPIT, 3F, 0.5F);
        }
    };

    /** One lunge, or two, or three. */
    private final LairMove<Halflife> snap = new LairMove<>(this, "snap", 13, 13, 9, 12) {
        private int more;

        @Override
        public void start() {
            super.start();
            if (!boss.lastMove().equals("snap") || more <= 0) more = 1 + act();
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 10);
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.dash(boss.forward().scale(1.15));
                boss.say(SoundEvents.FROG_LONG_JUMP, 3F, 0.6F);
            }
            if (t < 7 && hit(at(mouth(), 1.3 * size()), half() ? 7 : 10, 0.6, 0.3)) {
                boss.say(SoundEvents.FROG_EAT, 3F, 0.5F);
                more = 0;
            }
            if (t == 12 && --more > 0) boss.startMove(this);
        }
    };

    private final LairMove<Halflife> tail = new LairMove<>(this, "tail", 13, 12, 12, 10) {
        @Override
        public void start() {
            super.start();
            boss.side(boss.gap(prey()) > 0 ? 1 : -1);
        }

        @Override
        public void active(int t) {
            if (t == 2) boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 3F, 0.6F);
            if (t < 2 || t > 8) return;
            for (int i = 3; i < 10; i += 2) hit(at(boss.body.now.tail[i], 1.0 * size()), half() ? 6 : 9, 1.3, 0.4);
        }
    };

    /** Out it goes, and back with you on the end of it. */
    private final LairMove<Halflife> tongue = new LairMove<>(this, "tongue", 16, 15, 8, 14) {
        @Nullable
        private LivingEntity caught;

        @Override
        public void windup(int t) {
            if (t < 13) boss.turnTo(prey(), 10);
            boss.lookAt = prey().add(0, 0.6, 0);
            caught = null;
            if (t == 5) boss.say(SoundEvents.FROG_AMBIENT, 4F, 0.4F);
        }

        @Override
        public void active(int t) {
            if (t == 0) boss.say(SoundEvents.FROG_TONGUE, 4F, 0.6F);
            double out = LICK * size() * Math.sin(Math.PI * Mth.clamp((t + 1) / 14.0, 0, 1));
            Vec3 from = mouth(), tip = from.add(boss.body.now.headWay.scale(out));
            if (caught == null) {
                if (t < 9) for (LivingEntity e : boss.challengers()) if (off(from, tip, e.position().add(0, e.getBbHeight() * 0.4, 0)) < 0.7 + e.getBbWidth() / 2 && boss.strike(e, 5, Vec3.ZERO)) {
                    caught = e;
                    break;
                }
            } else if (caught.isAlive()) Harm.shove(caught, tip.subtract(caught.position()).multiply(0.5, 0, 0.5).add(0, 0.08, 0));
        }

        @Override
        public void recover(int t) {
            if (t == 0 && caught != null && caught.distanceTo(boss) < 5) boss.startMove(snap);
        }
    };

    /** Low and fast and never straight, dribbling as it goes. It does not look where it is going. */
    private final LairMove<Halflife> skitter = new LairMove<>(this, "skitter", 14, 92, 10, 14) {
        private Vec3 to = Vec3.ZERO;

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 9);
            if (t == 4) boss.say(SoundEvents.AXOLOTL_ATTACK, 4F, 0.4F);
            to = prey();
        }

        @Override
        public void active(int t) {
            Vec3 d = prey().subtract(boss.position()).multiply(1, 0, 1), way = boss.forward();
            if (d.length() > 5 && t % 40 < 26) to = prey();
            else to = boss.position().add(way.scale(8));              // past you, and on
            Vec3 aim = to.subtract(boss.position()).multiply(1, 0, 1).normalize().yRot((float) Math.sin(t * 0.4) * 0.6F);
            boss.run(boss.position().add(aim.scale(8)), half() ? 0.62 : 0.7, 11);
            if (t % 9 == 4) pool(boss.position().subtract(way.scale(2.5 * size())), 1.1, 90);
            hit(at(mouth(), 1.2 * size()), half() ? 6 : 8, 1, 0.4);
            if (t > 10 && !half() && boss.position().add(way.scale(1.5)).subtract(boss.middle()).horizontalDistance() > ARENA - 0.6 && boss.position().subtract(boss.middle()).dot(way) > 0) boss.startMove(belly);
        }
    };

    private final LairMove<Halflife> belly = new LairMove<>(this, "belly", 9, 62, 14, 14) {
        @Override
        public void start() {
            super.start();
            boss.side(boss.random.nextBoolean() ? 1 : -1);
            boss.dash(boss.forward().scale(-0.7).add(0, 0, 0));
            boss.say(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 3F, 0.5F);
            boss.shake(false);
        }

        @Override
        public void active(int t) {
            if (t % 13 == 3) boss.say(SoundEvents.AXOLOTL_HURT, 3F, 0.5F);
        }
    };

    /** Lights up three times; each time it runs out along the ground. Jump. */
    private final LairMove<Halflife> pulse = new LairMove<>(this, "pulse", 20, 60, 12, 18) {
        @Override
        public void windup(int t) {
            if (t % 5 == 0) boss.say(SoundEvents.STONE_BUTTON_CLICK_ON, 3F, 1.6F + t * 0.02F);
        }

        @Override
        public void active(int t) {
            int each = act() > 1 ? 14 : 18;
            if (t % each != 4) return;
            boss.say(SoundEvents.CONDUIT_ATTACK_TARGET, 4F, 0.6F);
            boss.flare(boss.body.now.back, 24, 0.9, 0.9);
            Field.ring(boss, boss.floor(boss.position()), 14, 26, glow, 6).touches(1, Halflife.this::burns);
        }
    };

    /** Over you. The other one, if there is one, takes the other side at the same moment. */
    private final LairMove<Halflife> leap = new LairMove<>(this, "leap", 13, 18, 10, 8) {
        private Vec3 from = Vec3.ZERO, to = Vec3.ZERO;

        @Override
        public void start() {
            super.start();
            Halflife m = mate();
            if (!second() && m != null && m.move() == null) m.startMove(m.leap);
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 10);
            if (t != 12) return;
            from = boss.position();
            Vec3 d = prey().subtract(from).multiply(1, 0, 1).normalize();
            to = boss.inside(prey().add(d.scale(half() ? 2.5 : 0)), 1);
            boss.say(SoundEvents.FROG_LONG_JUMP, 4F, 0.5F);
            Field.mark(boss, boss.floor(to), half() ? 1.8 : 2.4, 19, glow, 0);
        }

        @Override
        public void active(int t) {
            boss.arc(from, to, (t + 1) / 18.0, half() ? 2.6 : 3.4);
        }

        @Override
        public void recover(int t) {
            boss.lands();
            if (t != 0) return;
            hit(near(boss.position().add(0, 0.6, 0), 2.6 * size(), -1), half() ? 7 : 10, 0.8, 0.4);
            boss.say(SoundEvents.SLIME_SQUISH, 4F, 0.4F);
            pool(boss.position(), 1.7 * size(), 90);
            if (!half()) boss.quake(boss.position(), 6, 4);
        }

        @Override
        public void stop() {
            boss.lands();
        }
    };

    // ------------------------------------------------------------------ halves

    private final LairMove<Halflife> parts = new LairMove<>(this, "parts", 34, 6, 18, 10) {
        @Override
        public void windup(int t) {
            if (t % 5 == 0) {
                boss.say(SoundEvents.SLIME_BLOCK_STEP, 3F, 0.5F + t * 0.02F);
                boss.burst(net.minecraft.core.particles.ParticleTypes.ITEM_SLIME, boss.body.now.back, 16, 0.8, 0.1);
            }
        }

        @Override
        public void active(int t) {
            if (t != 0) return;
            entityData.set(HALF, true);
            left = STAMINA;
            downs = 0;
            boss.say(SoundEvents.SLIME_BLOCK_BREAK, 4F, 0.4F);
            boss.flare(boss.position().add(0, 0.6, 0), 50, 1.2, 0.6);
            boss.shake(true);
        }
    };

    /** Runs out. Before long it gathers itself, sooner with help. */
    private final LairMove<Halflife> puddle = new LairMove<>(this, "puddle", 8, 210, 22, 6) {
        @Override
        public void windup(int t) {
            if (t != 0) return;
            boss.say(SoundEvents.SLIME_DEATH, 4F, 0.5F);
            boss.burst(net.minecraft.core.particles.ParticleTypes.ITEM_SLIME, boss.position(), 60, 1.2, 0.2);
            Field.pool(boss, boss.floor(boss.position()), 2.2, 218, glow, 0);
        }

        @Override
        public void active(int t) {
            Halflife m = mate();
            if (m != null && m.down() && t > 40 && wait <= 0) boss.nextStage();       // both down is over in a moment
            if (t % 20 == 0) boss.burst(net.minecraft.core.particles.ParticleTypes.ITEM_SLIME, boss.position(), 6, 1, 0.02);
        }

        @Override
        public void recover(int t) {
            left = STAMINA;
            if (t == 0) boss.say(SoundEvents.SLIME_SQUISH, 4F, 0.6F);
        }
    };

    /** To the other one, to pull it together. Hurt it badly enough and it lets go. */
    private final LairMove<Halflife> tend = new LairMove<>(this, "tend", 90, 46, 6, 10) {
        @Override
        public void windup(int t) {
            Halflife m = mate();
            if (m == null || !m.down()) {
                boss.endMove();
                return;
            }
            double far = boss.run(m.position(), 0.5, 10);
            boss.lookAt = m.position();
            if (far < 3.2) boss.nextStage();
        }

        @Override
        public void active(int t) {
            Halflife m = mate();
            if (m == null || !m.down()) {
                boss.endMove();
                return;
            }
            boss.turnTo(m.position(), 8);
            if (boss.pain > 20) {
                wait = 70;
                boss.say(SoundEvents.AXOLOTL_HURT, 4F, 0.4F);
                boss.endMove();
                return;
            }
            if (t == 0) Ray.cast(boss, () -> boss.doing("tend") && m.down() ? new Vec3[]{mouth(), m.position().add(0, 0.3, 0)} : null, 0.4, 60, 0, glow, 0).through();
            if (t % 9 == 0) boss.say(SoundEvents.HONEY_DRINK, 3F, 0.5F);
            if (t == 44) m.nextStage();
        }
    };

    /** Across the arena from each other, tied by a line that burns, and round they go. */
    private final LairMove<Halflife> bond = new LairMove<>(this, "bond", 44, 130, 10, 14) {
        @Override
        public void start() {
            super.start();
            Halflife m = mate();
            if (!second() && m != null) {
                m.startMove(m.bond);
                double a = boss.random.nextDouble() * 6.28;
                boss.turnAt = m.turnAt = a;
            }
        }

        private Vec3 spot(double t) {
            double a = turnAt + (second() ? Math.PI : 0) + t * 0.026;
            return boss.middle().add(Math.cos(a) * 14, 0, Math.sin(a) * 14);
        }

        @Override
        public void windup(int t) {
            if (boss.run(spot(0), 0.6, 11) < 2) boss.turnTo(boss.middle(), 9);
            if (t == 20 && !second() && mate() != null) {
                Halflife m = mate();
                Ray.cast(boss, () -> boss.doing("bond") && m.doing("bond") && !m.isRemoved() && boss.stage() != BossMove.Stage.RECOVER ? new Vec3[]{boss.position().add(0, 0.75, 0), m.position().add(0, 0.75, 0)} : null, 0.5, 26, 128, glow, 7).through().touches(Halflife.this::burns);
            }
        }

        @Override
        public void active(int t) {
            boss.run(spot(t), 0.5, 11);
            boss.lookAt = boss.middle();
            if (t % 20 == 0) boss.say(SoundEvents.CONDUIT_AMBIENT_SHORT, 4F, 1.4F);
            if (mate() == null || boss.pain > 18) boss.nextStage();                    // one of them lets go
        }
    };
    private double turnAt;

    // ------------------------------------------------------------------ and one again

    /** Comes apart at the edges: small ones run off it. */
    private final LairMove<Halflife> split = new LairMove<>(this, "split", 26, 20, 10, 18) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 4);
            if (t % 6 == 0) boss.say(SoundEvents.SLIME_BLOCK_STEP, 3F, 0.5F + t * 0.03F);
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.say(SoundEvents.SLIME_BLOCK_BREAK, 4F, 0.5F);
                boss.quake(boss.position(), 8, 5);
            }
            if (t % 6 == 1) Critter.spawn(boss, Critter.Kind.NEWT, boss.body.now.back, boss.forward().yRot(t * 1.1F).scale(0.35).add(0, 0.35, 0));
        }
    };

    /** Goes to the middle and lets it build up. Stop it, or be standing where the ground stays dark. */
    private final LairMove<Halflife> meltdown = new LairMove<>(this, "meltdown", 60, 96, 14, 26) {
        private Vec3 safe = Vec3.ZERO;

        @Override
        public void windup(int t) {
            if (boss.run(boss.middle(), 0.6, 10) < 1.5) boss.nextStage();
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                double a = boss.random.nextDouble() * 6.28;
                safe = boss.floor(boss.middle().add(Math.cos(a) * 12, 0, Math.sin(a) * 12));
                Field.pool(boss, safe, 3.2, 92, 0x5CC8FF, 0);
            }
            if (boss.pain > 34) {
                boss.say(SoundEvents.FIRE_EXTINGUISH, 4F, 0.5F);
                boss.startMove(belly);
                return;
            }
            int each = Math.max(2, 12 - t / 9);                                         // ticks, faster and faster
            if (t % each == 0) boss.say(SoundEvents.STONE_BUTTON_CLICK_ON, 4F, 1.2F + t * 0.008F);
            if (t % 8 == 0) boss.flare(boss.body.now.back, 10, 0.5 + t * 0.006, 1);
            if (t != 92) return;
            boss.say(SoundEvents.GENERIC_EXPLODE, 5F, 0.5F);
            boss.shake(true);
            for (int i = 0; i < 3; i++) boss.flare(boss.position().add(0, 0.4 + i, 0), 60, 2.2, 0.15);
            for (LivingEntity e : boss.challengers()) if (e.position().subtract(safe).horizontalDistance() > 3.4 && boss.strike(e, 17, away(e, 1.1, 0.5))) burns(e);
        }
    };

    private final LairMove<Halflife> death = new LairMove<>(this, "death", 34, 60, 10, 0) {
        @Override
        public void windup(int t) {
            if (t % 5 == 0) {
                boss.say(SoundEvents.SLIME_BLOCK_STEP, 4F, 0.4F);
                boss.burst(net.minecraft.core.particles.ParticleTypes.ITEM_SLIME, boss.body.now.back, 24, 1, 0.15);
            }
            if (t == 4) boss.say(SoundEvents.AXOLOTL_DEATH, 4F, 0.3F);
        }

        @Override
        public void active(int t) {
            if (t == 0) Field.pool(boss, boss.floor(boss.position()), 4, 66, glow, 0);
            if (t % 7 == 0) boss.flare(boss.position().add(0, 0.4, 0), 12, 0.5, 1);
        }

        @Override
        public void recover(int t) {
            if (t != 8) return;
            boss.flare(boss.position().add(0, 0.4, 0), 80, 1.3, 0.9);
            boss.say(SoundEvents.SLIME_DEATH, 5F, 0.3F);
            boss.end();
        }
    };

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(HALF, false);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(HALF, phaseIndex() == 1);
    }

    static Halflife lay(net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.core.BlockPos home) {
        return lay(ForlornFossil.HALFLIFE.get(), level, home);
    }
}
