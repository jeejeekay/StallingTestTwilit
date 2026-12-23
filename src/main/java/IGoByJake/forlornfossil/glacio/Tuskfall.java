package IGoByJake.forlornfossil.glacio;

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
import IGoByJake.forlornfossil.entity.GroundSpike;
import IGoByJake.forlornfossil.entity.Harm;
import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.entity.Shot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Tuskfall: a mammoth that has carried the same glacier for so long that things have been frozen into it.
 * <p>
 * It throws the ice, sheds it, and loses it to you a lump at a time, and every lump has something in it that can be seen
 * before it is let out. The pale ones get up and fight you. Whoever is in the brown coat has been waiting to hit that
 * mammoth for a very long time. And if you let out the calf, it forgets about you altogether for a while.
 * The blocks are also the only shelter there is when it calls down the wind.
 */
public class Tuskfall extends Quarry {
    /** How many lumps are left on its back; whether it has lost a tusk. */
    private static final EntityDataAccessor<Integer> ICE = SynchedEntityData.defineId(Tuskfall.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BROKEN = SynchedEntityData.defineId(Tuskfall.class, EntityDataSerializers.BOOLEAN);
    public static final double ARENA = 23;
    /** Who is in a block of ice. */
    public static final int PALE = 1, CALF = 2, COAT = 3;
    private static final int HEAD = 0, BACK = 3;
    private static final float LUMP = 18;

    public final Gait body = new Gait(Gait.Build.MAMMOTH);
    public final MammothBody shape = new MammothBody();
    private final Gait.Frame frame = new Gait.Frame(Gait.Build.MAMMOTH);
    private float chipped;
    private int next, runs;
    @Nullable
    private LivingEntity caught;
    @Nullable
    private Critter calf;

    public Tuskfall(EntityType<? extends Tuskfall> type, Level level) {
        super(type, level, 0xBFE8FF);
        barColour(BossEvent.BossBarColor.BLUE);
        body.landing = this::foot;
    }

    public static AttributeSupplier.Builder attributes() {
        return PhasedBoss.attributes().add(Attributes.MAX_HEALTH, 480).add(Attributes.ARMOR, 5);
    }

    // ------------------------------------------------------------------ body

    @Override
    protected BossPart[] createParts() {
        return new BossPart[]{new BossPart(this, 1.7F, 1.9F), new BossPart(this, 3.0F, 3.0F), new BossPart(this, 2.8F, 2.8F), new BossPart(this, 2.6F, 2.0F)};
    }

    @Override
    protected void placeParts(BossPart[] parts) {
        parts[HEAD].middle(body.now.head);
        parts[1].middle(body.now.chest);
        parts[2].middle(body.now.hips);
        parts[BACK].middle(body.now.chest.lerp(body.now.hips, 0.5).add(body.now.foreUp.scale(ice() > 0 ? 2.3 : 1.2)));
    }

    @Override
    protected void live(String move, int stage, double t, double n) {
        shape.pose(body, move, stage, t, n, asleep(), side(), tickCount);
        body.tick(position(), getYRot(), Mth.wrapDegrees(yHeadRot - getYRot()), this::ground);
        shape.tick(body.now, body.floor());
        if (!level().isClientSide || random.nextInt(3) != 0) return;
        Vec3 at = MammothBody.lump(body.now, random.nextInt(MammothBody.LUMPS));
        level().addParticle(ParticleTypes.SNOWFLAKE, at.x + random.nextDouble() - 0.5, at.y + 1, at.z + random.nextDouble() - 0.5, 0, -0.05, 0);
        if (!asleep() && tickCount % 40 < 6) {                      // breath
            Vec3 m = body.now.head.add(body.now.headWay.scale(1.2)).add(0, -0.8, 0);
            level().addParticle(ParticleTypes.CLOUD, m.x, m.y, m.z, body.now.headWay.x * 0.1, 0.02, body.now.headWay.z * 0.1);
        }
    }

    @Override
    public void draw(float partial, float age, Pieces.Sink out) {
        if (!body.ready() || shape.trunk[0] == null) return;
        frame.between(body.before, body.now, partial);
        shape.place(frame, partial, age, asleep() ? 0.2 : 0.8, ice(), broken(), out);
    }

    @Override
    protected SoundEvent footfall() {
        return SoundEvents.RAVAGER_STEP;
    }

    @Override
    protected double heavy() {
        return 2.2;
    }

    @Override
    protected int turnWeight() {
        return 11;
    }

    @Override
    protected double arena() {
        return ARENA;
    }

    @Override
    protected double wakesAt() {
        return 9;
    }

    @Override
    protected BossMove<?> waking() {
        return wake;
    }

    @Override
    protected BossMove<?> dies() {
        return death;
    }

    public int ice() {
        return entityData.get(ICE);
    }

    public boolean broken() {
        return entityData.get(BROKEN);
    }

    @Override
    protected void roused() {
        next = 0;
        for (int i = 0; i < 3; i++) {                               // three have come off already
            double a = i * 2.1 + 0.5;
            block(middle().add(Math.cos(a) * 14, 0, Math.sin(a) * 14));
        }
    }

    @Override
    protected void settled() {
        entityData.set(ICE, MammothBody.LUMPS);
        entityData.set(BROKEN, false);
        chipped = 0;
        caught = null;
        calf = null;
    }

    // ------------------------------------------------------------------ ice, and who is in it

    /** Whoever comes next: every kind turns up before one comes twice. */
    private int someone() {
        int[] order = {PALE, COAT, CALF, PALE, COAT, PALE};
        return order[next++ % order.length];
    }

    public Prop block(Vec3 at) {
        at = floor(inside(at, 1.5));
        for (Prop p : props(Prop.Kind.ICE)) if (p.position().distanceTo(at) < 2.2) p.crumble(null);
        burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()), at.add(0, 1, 0), 30, 0.8, 0.2);
        return Prop.put(this, Prop.Kind.ICE, at, random.nextInt(360)).state(someone()).lives(1500);
    }

    @Override
    public void broken(Prop prop, @Nullable LivingEntity by) {
        if (prop.kind() != Prop.Kind.ICE || asleep() || dying()) return;
        Vec3 at = prop.position();
        switch (prop.state()) {
            case PALE -> Critter.spawn(this, Critter.Kind.ICEBOUND, at, Vec3.ZERO).lives(900);
            case COAT -> Critter.spawn(this, Critter.Kind.ICEBOUND, at, Vec3.ZERO).turned().lives(700);
            case CALF -> {
                calf = Critter.spawn(this, Critter.Kind.SNOWCALF, at, Vec3.ZERO).meek().lives(900);
                say(SoundEvents.CAMEL_AMBIENT, 4F, 1.7F);
            }
            default -> {
            }
        }
    }

    @Override
    public void bitten(Critter by, float amount) {
        take(amount * 0.7F, null);
        burst(ParticleTypes.CRIT, by.position().add(0, 1, 0), 5, 0.3, 0.2);
    }

    /** One lump less up there. */
    private boolean loses(boolean falls) {
        if (ice() <= 0) return false;
        Vec3 at = MammothBody.lump(body.now, ice() - 1);
        entityData.set(ICE, ice() - 1);
        chipped = 0;
        say(SoundEvents.GLASS_BREAK, 3F, 0.5F);
        if (falls) {
            Vec3 out = at.subtract(position()).multiply(1, 0, 1), way = (out.length() < 0.5 ? Gait.left(getYRot()).scale(random.nextBoolean() ? 1 : -1) : out.normalize()).scale(0.22).add(0, 0.2, 0);
            Shot.fire(this, Shot.Kind.BERG, at, way, 8).big(1.4F).lands((s, on) -> block(s.position()));
        }
        return true;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (asleep() || dying() || isRemoved()) return;
        if (calf != null) {
            if (!calf.isAlive()) calf = null;
            else if (move() == null || doing("sweep") && stage() == BossMove.Stage.WINDUP) {
                if (calf.tickCount > 15 && calf.tickCount < 700) startMove(meet);          // however long it was busy
            }
        }
    }

    // ------------------------------------------------------------------ the fight

    @Override
    protected List<BossPhase<?>> createPhases() {
        return List.of(new Act<>(this, "laden", 0.67, this::choose, this::plod, () -> { }), new Act<>(this, "breaking", 0.34, this::choose, this::plod, () -> startMove(shed)),
                new Act<>(this, "bare", -1, this::choose, this::plod, () -> {
            snaps();
            while (loses(true)) ;
            startMove(daze);
        }));
    }

    /** A tusk goes. */
    private void snaps() {
        if (broken()) return;
        entityData.set(BROKEN, true);
        say(SoundEvents.GOAT_HORN_BREAK, 5F, 0.4F);
        burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()), body.now.head.add(body.now.headWay.scale(2)), 60, 0.6, 0.3);
    }

    private void plod() {
        int act = phaseIndex();
        prowl(prey(), 9 - act, 0.17 + 0.06 * act, 2.6 + 0.6 * act);
    }

    private BossMove<?> choose() {
        double far = prey().subtract(position()).horizontalDistance();
        boolean ahead = Math.abs(gap(prey())) < 70;
        int act = phaseIndex(), blocks = props(Prop.Kind.ICE).size();
        may(sweep, far < 7 && ahead ? 8 : 1);
        may(gore, far < 5.5 && ahead ? 5 : 0);
        may(grab, far > 3 && far < 7.5 && ahead ? 5 : 0);
        may(stomp, far < 7 ? 5 : 2);
        may(heave, far > 7 ? 7 : 2);
        may(charge, far > 7 ? 7 : 1);
        may(blizzard, blocks > 0 && act > 0 ? 5 : blocks > 1 ? 2 : 0);
        if (act > 0) may(icicles, 5);
        if (act > 1) may(stampede, 8);
        return pick();
    }

    public boolean open() {
        return (doing("daze") || doing("stuck")) && stage() != BossMove.Stage.WINDUP || doing("meet") && stage() == BossMove.Stage.ACTIVE;
    }

    @Override
    protected float suffers(DamageSource source, float amount, @Nullable Vec3 from) {
        if (doing("wake")) return 0;
        if (caught != null && source.getEntity() == caught && pain + amount > 12) lets(false);
        boolean back = struck() == BACK || from != null && from.y > getY() + 5.2;
        if (back && ice() > 0) {
            chipped += amount;
            say(SoundEvents.GLASS_HIT, 2F, 0.6F);
            if (chipped > LUMP) loses(true);
            return amount * 0.6F;
        }
        float soft = back ? 1.6F : struck() == HEAD || meets(source, body.now.head, 1) ? 0.95F : 0.6F;
        return amount * soft * (open() ? 1.45F : 1);
    }

    @Override
    protected void wounded(DamageSource source, float amount) {
        say(SoundEvents.RAVAGER_HURT, 2F, 0.6F);
    }

    private Vec3 tusks() {
        return body.now.head.add(body.now.headWay.scale(2.3)).add(body.now.headUp.scale(-1));
    }

    private final LairMove<Tuskfall> wake = new LairMove<>(this, "wake", 46, 36, 16, 14) {
        @Override
        public void windup(int t) {
            if (t % 11 == 0) {
                boss.say(SoundEvents.GLASS_BREAK, 3F, 0.4F);
                boss.burst(ParticleTypes.SNOWFLAKE, MammothBody.lump(boss.body.now, t / 11), 20, 1, 0.1);
            }
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 2.5F);
            if (t != 5) return;
            boss.say(SoundEvents.RAVAGER_ROAR, 5F, 0.5F);
            boss.say(SoundEvents.CAMEL_DEATH, 5F, 0.4F);
            boss.flare(boss.shape.tip(), 50, 1.2, 0.6);
            boss.shake(true);
        }
    };

    /** The tusks, left to right and back, with the whole neck behind them. */
    private final LairMove<Tuskfall> sweep = new LairMove<>(this, "sweep", 18, 30, 14, 14) {
        @Override
        public void start() {
            super.start();
            boss.side(boss.random.nextBoolean() ? 1 : -1);
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 4.5F);
            if (far() > 5) boss.run(prey(), 0.26, 4.5);
        }

        @Override
        public void active(int t) {
            boolean two = boss.phaseIndex() > 0;
            if (!two && t > MammothBody.CUT_ONE + 6) {
                boss.nextStage();
                return;
            }
            if (t == MammothBody.CUT_ONE - 2 || t == MammothBody.CUT_TWO - 2) boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 4F, 0.4F);
            if (t > 9 && t < 17) boss.turnTo(prey(), 5);
            if (t != MammothBody.CUT_ONE && t != MammothBody.CUT_TWO) return;
            Vec3 at = boss.position().add(boss.forward().scale(4)).add(0, 1, 0);
            hit(near(at, 3.9, -1), 12, 1.5, 0.35);
            for (Prop p : props(Prop.Kind.ICE)) if (p.position().distanceTo(at) < 3.4) p.crumble(null);
        }
    };

    private final LairMove<Tuskfall> gore = new LairMove<>(this, "gore", 20, 10, 16, 14) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 4.5F);
            if (far() > 4) boss.run(prey(), 0.26, 4.5);
        }

        @Override
        public void active(int t) {
            if (t == 1) boss.say(SoundEvents.PLAYER_ATTACK_STRONG, 4F, 0.4F);
            if (t > 4) return;
            for (LivingEntity e : near(boss.position().add(boss.forward().scale(4)).add(0, 1, 0), 2.3, -1)) if (boss.strike(e, 13, Vec3.ZERO)) Harm.shove(e, boss.forward().scale(0.5).add(0, 1.15, 0));
        }
    };

    /** Takes its time getting there. So would you with that on your back. */
    private final LairMove<Tuskfall> charge = new LairMove<>(this, "charge", 32, 92, 18, 18) {
        private Vec3 way = Vec3.ZERO;

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 4.5F);
            if (t == 4) boss.say(SoundEvents.RAVAGER_ROAR, 4F, 0.7F);
            if (t % 12 == 9) boss.burst(boss.soil(), boss.body.now.foot[0], 20, 0.5, 0.2);
            way = boss.forward();
        }

        @Override
        public void active(int t) {
            Vec3 d = prey().subtract(boss.position()).multiply(1, 0, 1).normalize();
            if (t < 24 && d.dot(way) > 0.3) way = way.lerp(d, 0.05).normalize();
            tramples(way, 0.72);
            if (!edge(way) || t < 16) return;
            if (boss.phaseIndex() < 2 || boss.random.nextInt(3) == 0) boss.startMove(stuck);
            else boss.nextStage();
        }
    };

    private boolean edge(Vec3 way) {
        Vec3 out = position().add(way.scale(3)).subtract(middle());
        return out.horizontalDistance() > ARENA - 0.6 && position().subtract(middle()).dot(way) > 0;
    }

    /** Nothing in front of it stays there. */
    private void tramples(Vec3 way, double speed) {
        run(position().add(way.scale(9)), speed, 3.5);
        Vec3 at = position().add(way.scale(3.4)).add(0, 1.2, 0);
        for (LivingEntity e : challengers()) if (e.getBoundingBox().inflate(1.7).contains(at) && strike(e, 15, way.scale(1.5).add(0, 0.55, 0))) say(SoundEvents.GOAT_RAM_IMPACT, 4F, 0.4F);
        for (Prop p : props(Prop.Kind.ICE)) if (p.position().distanceTo(position().add(way.scale(2.6))) < 2.4) p.crumble(null);
        if (tickCount % 6 == 0) burst(ParticleTypes.SNOWFLAKE, position(), 16, 1.6, 0.1);
    }

    private final LairMove<Tuskfall> stuck = new LairMove<>(this, "stuck", 6, 76, 14, 18) {
        @Override
        public void windup(int t) {
            if (t != 0) return;
            boss.say(SoundEvents.GLASS_BREAK, 5F, 0.4F);
            boss.shake(true);
            boss.burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()), tusks(), 80, 1, 0.3);
            for (int i = 0; i < 6; i++) falls(boss.floor(boss.inside(boss.position().add((boss.random.nextDouble() - 0.5) * 16, 0, (boss.random.nextDouble() - 0.5) * 16), 1)), 16 + i * 4);
        }

        @Override
        public void active(int t) {
            if (t % 14 == 6) boss.say(SoundEvents.RAVAGER_HURT, 2F, 0.5F);
        }
    };

    /** An icicle, from a long way up. */
    private void falls(Vec3 at, int warn) {
        Field.mark(this, at, 1.2, warn, glow, 0);
        Shot.fire(this, Shot.Kind.ICICLE, at.add(0, 0.9 * warn, 0), new Vec3(0, -0.9, 0), 8).big(1.5F).lands((s, on) -> burst(ParticleTypes.SNOWFLAKE, s.position(), 14, 0.5, 0.1));
    }

    /** Down with both feet, and the ground answers in spokes. */
    private final LairMove<Tuskfall> stomp = new LairMove<>(this, "stomp", 24, 8, 18, 16) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 3.5F);
            if (t == 3) boss.say(SoundEvents.RAVAGER_ROAR, 4F, 0.6F);
        }

        @Override
        public void active(int t) {
            if (t != 4) return;
            Vec3 at = boss.position().add(boss.forward().scale(2));
            hit(near(at.add(0, 1, 0), 3.2, -1), 14, 0.9, 0.5);
            boss.quake(at, 13, 7);
            int spokes = 5 + 2 * boss.phaseIndex();
            for (int i = 0; i < spokes; i++) {
                Vec3 way = boss.forward().yRot((float) (i * Math.PI * 2 / spokes));
                for (int k = 0; k < 8; k++) GroundSpike.raise(boss, GroundSpike.FROST, boss.floor(at.add(way.scale(3 + k * 1.5))), way, 4 + k * 2, 0.9F + k * 0.08F);
            }
        }
    };

    /** Takes a lump of what it carries, or of what it stands on, and throws it. Mind who is inside. */
    private final LairMove<Tuskfall> heave = new LairMove<>(this, "heave", 18, MammothBody.HEAVE * 3, 12, 16) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 4);
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 3.5F);
            int q = t % MammothBody.HEAVE;
            if (t >= MammothBody.HEAVE * (1 + boss.phaseIndex()) && q == 0) {
                boss.nextStage();
                return;
            }
            if (q == 6) boss.say(SoundEvents.GLASS_HIT, 4F, 0.4F);
            if (q != 17) return;
            boolean own = boss.ice() > 2 && loses(false);
            LivingEntity e = boss.nearest();
            Vec3 from = boss.shape.tip(), to = e == null ? prey() : e.position().add(e.getDeltaMovement().multiply(12, 0, 12));
            boss.say(SoundEvents.TRIDENT_THROW, 4F, 0.4F);
            Field.mark(boss, boss.floor(to), 2.6, 30, glow, 0);
            Shot.fire(boss, Shot.Kind.BERG, from, Shot.lob(Shot.Kind.BERG, from, to, 0.6), 12).big(1.6F).lands((s, on) -> {
                Vec3 at = boss.floor(s.position());
                hit(at(at.add(0, 1, 0), 2.8), 9, 0.8, 0.4);
                boss.say(SoundEvents.GLASS_BREAK, 4F, 0.4F);
                boss.shake(false);
                if (own) block(at);
                else boss.burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()), at, 40, 1, 0.3);
            });
        }
    };

    /** Out with the trunk. Hurt it and it lets go; otherwise you will be thrown. */
    private final LairMove<Tuskfall> grab = new LairMove<>(this, "grab", 16, 12, 10, 14) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 5);
        }

        @Override
        public void active(int t) {
            if (t == 1) boss.say(SoundEvents.FROG_TONGUE, 4F, 0.4F);
            if (t < 3 || t > 9) return;
            for (LivingEntity e : at(boss.shape.tip(), 1.35)) if (boss.strike(e, 4, Vec3.ZERO)) {
                caught = e;
                boss.startMove(hold);
                return;
            }
        }
    };

    private final LairMove<Tuskfall> hold = new LairMove<>(this, "hold", 8, 46, 8, 14) {
        private void carry() {
            LivingEntity e = caught;
            if (e == null || !e.isAlive() || e.position().distanceTo(boss.shape.tip()) > 9) {
                caught = null;
                boss.nextStage();
                return;
            }
            Vec3 to = boss.shape.tip().add(0, -e.getBbHeight() * 0.6, 0);
            Harm.shove(e, to.subtract(e.position()).scale(0.55));
            e.fallDistance = 0;
        }

        @Override
        public void windup(int t) {
            carry();
        }

        @Override
        public void active(int t) {
            if (caught == null) {
                boss.nextStage();
                return;
            }
            carry();
            boss.turnTo(boss.middle(), 3);
            if (t % 15 == 8 && caught != null) {
                boss.strike(caught, 4, Vec3.ZERO);
                boss.say(SoundEvents.RAVAGER_ATTACK, 3F, 0.6F);
            }
        }

        @Override
        public void recover(int t) {
            if (t == 3) lets(true);
        }

        @Override
        public void stop() {
            caught = null;
        }
    };

    private void lets(boolean thrown) {
        LivingEntity e = caught;
        caught = null;
        if (e == null) return;
        if (thrown) {
            say(SoundEvents.TRIDENT_THROW, 4F, 0.5F);
            Harm.shove(e, forward().scale(1.7).add(0, 0.75, 0));
        } else {
            say(SoundEvents.RAVAGER_HURT, 3F, 0.8F);
            Harm.shove(e, forward().scale(0.3).add(0, 0.2, 0));
        }
        if (doing("hold")) nextStage();
    }

    /** Calls the wind down off the mountain. Get something solid between you and it. */
    private final LairMove<Tuskfall> blizzard = new LairMove<>(this, "blizzard", 34, 120, 16, 24) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 3);
            if (t == 6) {
                boss.say(SoundEvents.RAVAGER_ROAR, 5F, 0.8F);
                boss.say(SoundEvents.CAMEL_DEATH, 5F, 0.5F);
            }
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 2);
            if (t % 12 == 0) boss.say(SoundEvents.ELYTRA_FLYING, 2F, 0.6F);
            for (int i = 0; i < 9; i++) {
                double a = boss.random.nextDouble() * 6.28;
                Vec3 at = boss.position().add(Math.cos(a) * 3, 1 + boss.random.nextDouble() * 3, Math.sin(a) * 3);
                if (boss.level() instanceof net.minecraft.server.level.ServerLevel l) l.sendParticles(i % 3 == 0 ? ParticleTypes.CLOUD : ParticleTypes.SNOWFLAKE, at.x, at.y, at.z, 0, Math.cos(a), 0.02, Math.sin(a), 1.1);
            }
            for (LivingEntity e : boss.challengers()) {
                if (sheltered(e)) continue;
                Vec3 d = away(e, 0.055, 0);
                e.setDeltaMovement(e.getDeltaMovement().add(d));
                e.hurtMarked = true;
                if (t % 12 != 6) continue;
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1, false, false));
                e.setTicksFrozen(Math.min(e.getTicksRequiredToFreeze() + 60, e.getTicksFrozen() + 70));
                boss.strike(e, 3, Vec3.ZERO);
            }
        }
    };

    /** Is there a block of ice, or anything, between it and them? */
    public boolean sheltered(LivingEntity e) {
        Vec3 a = position().add(0, 1.6, 0), b = e.position().add(0, e.getBbHeight() * 0.5, 0);
        for (Prop p : props(Prop.Kind.ICE)) if (p.getBoundingBox().inflate(0.15).clip(a, b).isPresent()) return true;
        return level().clip(new net.minecraft.world.level.ClipContext(a, b, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this)).getType() != net.minecraft.world.phys.HitResult.Type.MISS;
    }

    /** Trumpets, and everything hanging over the pass lets go. */
    private final LairMove<Tuskfall> icicles = new LairMove<>(this, "trumpet", 18, 70, 14, 18) {
        @Override
        public void active(int t) {
            if (t == 0) {
                boss.say(SoundEvents.RAVAGER_ROAR, 5F, 0.7F);
                boss.shake(false);
            }
            if (t % 5 != 0) return;
            LivingEntity e = boss.nearest();
            falls(t % 15 == 0 && e != null ? boss.floor(boss.inside(e.position().add(e.getDeltaMovement().multiply(10, 0, 10)), 1)) : boss.anywhere(ARENA - 2), 24);
        }
    };

    /** Shakes itself like a dog. Some of it comes off. */
    private final LairMove<Tuskfall> shed = new LairMove<>(this, "shed", 16, 50, 12, 14) {
        @Override
        public void active(int t) {
            if (t % 16 == 6 && boss.ice() > 2) loses(true);
            if (t % 9 == 0) boss.say(SoundEvents.GLASS_BREAK, 3F, 0.5F);
            if (t % 4 == 0) {
                Vec3 to = boss.anywhere(ARENA - 3), from = MammothBody.lump(boss.body.now, 0);
                Shot.fire(boss, Shot.Kind.ICICLE, from, Shot.lob(from, to, 0.7, 0), 6).lives(60);
            }
        }
    };

    /** Bare, and light on its feet for the first time in an age: across, round, and across again, with the frost coming up behind it. */
    private final LairMove<Tuskfall> stampede = new LairMove<>(this, "stampede", 26, 200, 18, 24) {
        private Vec3 way = Vec3.ZERO;
        private int turning;

        @Override
        public void start() {
            super.start();
            runs = 0;
            turning = 0;
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 6);
            if (t == 4) boss.say(SoundEvents.RAVAGER_ROAR, 5F, 0.9F);
            way = boss.forward();
        }

        @Override
        public void active(int t) {
            if (turning > 0) {
                turning--;
                boss.turnTo(prey(), 7);
                way = boss.forward();
                return;
            }
            Vec3 d = prey().subtract(boss.position()).multiply(1, 0, 1).normalize();
            if (d.dot(way) > 0.6) way = way.lerp(d, 0.03).normalize();
            tramples(way, 0.86);
            if (t % 3 == 0) {
                Vec3 left = Gait.left(boss.getYRot());
                for (int s = -1; s <= 1; s += 2) GroundSpike.raise(boss, GroundSpike.FROST, boss.floor(boss.position().subtract(way.scale(2)).add(left.scale(s * 1.7))), left.scale(s), 6, 1.1F);
            }
            if (!edge(way)) return;
            boss.shake(false);
            boss.say(SoundEvents.GLASS_BREAK, 4F, 0.5F);
            if (++runs > 2) boss.startMove(stuck);
            turning = 24;
        }
    };

    /** Its own calf, that it lost before the ice. */
    private final LairMove<Tuskfall> meet = new LairMove<>(this, "meet", 70, 100, 10, 10) {
        @Override
        public void windup(int t) {
            if (calf == null) {
                boss.endMove();
                return;
            }
            boss.lookAt = calf.position();
            if (boss.run(calf.position(), 0.3, 6) < 4.6) boss.nextStage();
        }

        @Override
        public void active(int t) {
            if (calf == null || !calf.isAlive()) {
                boss.nextStage();
                return;
            }
            boss.turnTo(calf.position(), 4);
            if (t % 30 == 5) {
                boss.say(SoundEvents.CAMEL_AMBIENT, 3F, 0.5F);
                boss.burst(ParticleTypes.HEART, calf.position().add(0, 1.6, 0), 3, 0.4, 0.02);
            }
            if (boss.pain > 60) boss.nextStage();                    // it will put up with a good deal for this
        }

        @Override
        public void recover(int t) {
            if (t != 4 || calf == null) return;                      // and sends it off, out of harm's way
            calf.discard();
            boss.burst(ParticleTypes.SNOWFLAKE, calf.position(), 30, 0.7, 0.05);
            calf = null;
        }
    };

    private final LairMove<Tuskfall> daze = new LairMove<>(this, "daze", 12, 96, 24, 16) {
        @Override
        public void windup(int t) {
            if (t == 0) boss.say(SoundEvents.RAVAGER_STUNNED, 5F, 0.5F);
        }

        @Override
        public void active(int t) {
            if (t == 0) boss.quake(boss.position(), 8, 4);
            if (t % 24 == 10) boss.say(SoundEvents.RAVAGER_HURT, 2F, 0.5F);
            if (boss.pain > boss.getMaxHealth() * 0.16F && t > 30) boss.nextStage();
        }
    };

    private final LairMove<Tuskfall> death = new LairMove<>(this, "death", 36, 80, 10, 0) {
        @Override
        public void windup(int t) {
            if (t == 4) boss.say(SoundEvents.CAMEL_DEATH, 5F, 0.35F);
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.say(SoundEvents.GENERIC_EXPLODE, 3F, 0.5F);
                boss.burst(boss.soil(), boss.position(), 100, 2.2, 0.2);
                boss.shake(true);
            }
            if (t % 5 == 0) boss.burst(ParticleTypes.SNOWFLAKE, boss.body.now.chest, 30, 2, 0.05);
        }

        @Override
        public void recover(int t) {
            if (t != 8) return;
            boss.flare(boss.body.now.chest, 80, 1.4, 0.8);
            boss.burst(ParticleTypes.CLOUD, boss.body.now.chest, 120, 2, 0.1);
            boss.say(SoundEvents.GLASS_BREAK, 5F, 0.3F);
            boss.end();
        }
    };

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ICE, MammothBody.LUMPS);
        entityData.define(BROKEN, false);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        int act = phaseIndex();
        entityData.set(ICE, act == 0 ? MammothBody.LUMPS : act == 1 ? 3 : 0);
        entityData.set(BROKEN, act == 2);
    }

    static Tuskfall lay(net.minecraft.world.level.ServerLevelAccessor level, BlockPos home) {
        return lay(ForlornFossil.TUSKFALL.get(), level, home);
    }
}
