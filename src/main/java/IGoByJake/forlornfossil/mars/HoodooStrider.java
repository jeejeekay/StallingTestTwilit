package IGoByJake.forlornfossil.mars;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.body.Strider;
import IGoByJake.forlornfossil.boss.Act;
import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.boss.BossPart;
import IGoByJake.forlornfossil.boss.BossPhase;
import IGoByJake.forlornfossil.boss.LairMove;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.boss.Quarry;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.entity.Harm;
import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.entity.Shot;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

/**
 * The Hoodoo Strider: a heron that has walked the canyon so long that its legs have turned to stacked rock.
 * <p>
 * Standing, it is out of reach. What can be reached are its stilts: break one and it comes down, head and all. Every
 * third of its health it gets up on shorter legs, which makes it easier to reach and much faster. The drums that broke
 * off stay lying about: cover for you, and something to throw for it. It also stabs too deep when it is impatient.
 */
public class HoodooStrider extends Quarry {
    private static final EntityDataAccessor<Float> TALL = SynchedEntityData.defineId(HoodooStrider.class, EntityDataSerializers.FLOAT);
    public static final double ARENA = 21;
    static final double[] TALLS = {1, 0.66, 0.42};
    /** What one stilt can take. */
    private static final float STILT = 34;
    private static final int HEAD = 0, TRUNK = 1;

    public final Strider body = new Strider(Strider.Build.HERON);
    private final Strider.Frame frame = new Strider.Frame(Strider.Build.HERON);
    private final float[] worn = new float[2];
    private Vec3 spot = Vec3.ZERO;
    private int stabs;
    private double spread, spreadO;

    public HoodooStrider(EntityType<? extends HoodooStrider> type, Level level) {
        super(type, level, 0xE8804A);
        barColour(BossEvent.BossBarColor.RED);
        body.landing = this::foot;
    }

    public static AttributeSupplier.Builder attributes() {
        return PhasedBoss.attributes().add(Attributes.MAX_HEALTH, 420).add(Attributes.ARMOR, 5);
    }

    // ------------------------------------------------------------------ body

    @Override
    protected BossPart[] createParts() {
        return new BossPart[]{new BossPart(this, 1.3F, 1.2F), new BossPart(this, 2.6F, 2.0F), new BossPart(this, 1.2F, 2.6F), new BossPart(this, 1.2F, 2.6F)};
    }

    @Override
    protected void placeParts(BossPart[] parts) {
        if (body.now.hand[0] == null) return;
        parts[HEAD].middle(body.now.hand[0].add(body.now.headWay.scale(0.5)));
        parts[TRUNK].middle(body.now.body);
        for (int i = 0; i < 2; i++) parts[2 + i].middle(body.now.foot[i].lerp(body.now.knee[i], 0.3));
    }

    @Override
    protected void live(String move, int stage, double t, double n) {
        body.tall = entityData.get(TALL);
        StriderBody.pose(body, move, stage, t, n, asleep(), side(), tickCount);
        spreadO = spread;
        spread = Mth.lerp(0.2, spread, move.equals("gust") || move.equals("leap") && stage == 1 || move.equals("wail") && stage == 1 || move.equals("wake") && stage == 2 ? 1 : move.equals("topple") ? 0.5 : pace() > 0.4 ? 0.25 : 0);
        body.tick(position(), getYRot(), Mth.wrapDegrees(yHeadRot - getYRot()), this::ground);
    }

    @Override
    public void draw(float partial, float age, Pieces.Sink out) {
        if (!body.ready()) return;
        frame.between(body.before, body.now, partial);
        StriderBody.place(frame, entityData.get(TALL), Mth.lerp(partial, spreadO, spread), Math.sin(age * 0.55), age, asleep() ? 0.05 : open() ? 1 : 0.7, out);
    }

    @Override
    protected SoundEvent footfall() {
        return SoundEvents.DEEPSLATE_STEP;
    }

    @Override
    protected double heavy() {
        return 2;
    }

    @Override
    protected int turnWeight() {
        return 7;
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

    @Override
    protected void settled() {
        stand(0);
    }

    private void stand(int act) {
        entityData.set(TALL, (float) TALLS[act]);
        worn[0] = worn[1] = 0;
    }

    public double tall() {
        return entityData.get(TALL);
    }

    // ------------------------------------------------------------------ the fight

    @Override
    protected List<BossPhase<?>> createPhases() {
        return List.of(new Act<>(this, "tall", 0.67, this::choose, this::stalk, () -> stand(0)),
                new Act<>(this, "cut", 0.34, this::choose, this::stalk, () -> shorter(1)),
                new Act<>(this, "stump", -1, this::choose, this::stalk, () -> shorter(2)));
    }

    /** Goes round its prey in long slow strides; the shorter it is, the closer and quicker. */
    private void stalk() {
        int act = phaseIndex();
        prowl(prey(), 9 - 1.5 * act, 0.2 + 0.09 * act, 4 + 1.6 * act);
    }

    private BossMove<?> choose() {
        double far = prey().subtract(position()).horizontalDistance();
        int act = phaseIndex();
        may(stab, far < 9 ? 7 : 2);
        may(stomp, far < 8 ? 5 : 1);
        may(sweep, far < 5.5 ? 6 : 0);
        may(fling, far > 7 ? 6 : 1);
        may(gust, far < 6 ? 3 : 1);
        may(wail, act > 0 ? 3 : 1);
        if (act > 0) may(dance, 4);
        if (act > 1) {
            may(leap, 6);
            may(harry, 7);
        }
        return pick();
    }

    public boolean open() {
        return doing("topple") && stage() != BossMove.Stage.WINDUP || doing("stuck");
    }

    @Override
    protected float suffers(DamageSource source, float amount, @Nullable Vec3 from) {
        if (doing("wake")) return 0;
        if (open()) return amount * (struck() == HEAD || meets(source, body.now.hand[0], 1) ? 1.7F : 1.25F);
        if (struck() == HEAD || meets(source, body.now.hand[0], 0.9)) return amount;
        boolean shot = source.getDirectEntity() instanceof Projectile;
        if (struck() == TRUNK || shot && from != null && from.y > getY() + 3.4 * tall()) return amount * 0.6F;
        // it is a stilt then, the nearer one
        Vec3 at = from == null ? position() : from;
        int leg = struck() >= 2 ? struck() - 2 : body.now.foot[0].distanceToSqr(at) < body.now.foot[1].distanceToSqr(at) ? 0 : 1;
        worn[leg] += amount;
        say(SoundEvents.DEEPSLATE_BREAK, 1.4F, 0.8F);
        burst(soil(), body.now.foot[leg].lerp(body.now.knee[leg], 0.4), 14, 0.4, 0.15);
        if (worn[leg] > STILT * (1 - 0.15F * phaseIndex())) {
            side(leg == 0 ? 1 : -1);
            startMove(topple);
        }
        return amount * 0.35F;
    }

    /** Down to the next length of leg: two drums roll off and stay. */
    private void shorter(int act) {
        for (int i = 0; i < 2; i++) {
            Vec3 at = body.ready() ? body.now.foot[i] : position();
            Prop.put(this, Prop.Kind.STILT, inside(at.add(forward().scale(-2 - i)).add((i - 0.5) * 6, 0, 0), 2), random.nextInt(360));
            burst(soil(), at.add(0, 2, 0), 60, 0.8, 0.3);
        }
        stand(act);
        say(SoundEvents.GENERIC_EXPLODE, 2.5F, 0.6F);
        flare(body.now.body, 40, 1, 0.6);
        shake(true);
        side(random.nextBoolean() ? 1 : -1);
        startMove(topple);
    }

    private void quake(Vec3 at, double reach, float damage) {
        Field.ring(this, at, reach, (int) (reach * 2.2), glow, damage);
        burst(soil(), at, 50, 0.9, 0.3);
        say(SoundEvents.GENERIC_EXPLODE, 1.6F, 0.7F);
        shake(false);
    }

    private final LairMove<HoodooStrider> wake = new LairMove<>(this, "wake", 40, 44, 34, 20) {
        @Override
        public void windup(int t) {
            if (t % 9 == 0) boss.say(SoundEvents.DEEPSLATE_BREAK, 2F, 0.5F);
            boss.burst(boss.soil(), boss.position().add(0, 1.5, 0), 4, 1, 0.05);
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 3);
            if (t % 11 == 0) boss.say(SoundEvents.DEEPSLATE_STEP, 3F, 0.4F);
        }

        @Override
        public void recover(int t) {
            if (t != 3) return;
            boss.say(SoundEvents.PHANTOM_SWOOP, 4F, 0.4F);
            boss.say(SoundEvents.RAVAGER_ROAR, 2.5F, 1.5F);
            boss.flare(boss.body.now.hand[0], 40, 1.1, 0.7);
            boss.shake(true);
        }
    };

    /** Stands dead still, then the whole neck goes. Later in the fight three in a row; the last one goes in too deep. */
    private final LairMove<HoodooStrider> stab = new LairMove<>(this, "stab", 24, 12, 16, 18) {
        @Override
        public void start() {
            super.start();
            stabs = 0;
        }

        @Override
        public void windup(int t) {
            if (t < 18) {
                spot = prey();
                boss.turnTo(spot, 5);
            }
            if (far() > 6.5 && t < 16) boss.run(prey(), 0.34, 5);
            boss.lookAt = spot;
            if (t == 12) Field.mark(boss, new Vec3(spot.x, boss.ground(spot.x, spot.z, boss.getY()), spot.z), 1.3, 13, glow, 0).follows(boss.nearest() == null ? boss : boss.nearest());
            if (t == 10) boss.say(SoundEvents.CROSSBOW_LOADING_START, 3F, 0.5F);
        }

        @Override
        public void active(int t) {
            boss.turnTo(spot, 3);
            if (t == 1) boss.say(SoundEvents.TRIDENT_THROW, 3F, 0.6F);
            if (t < 2 || t > 5) {
                if (t == 11 && boss.phaseIndex() > 0 && ++stabs < 3) {
                    spot = prey();
                    boss.startMove(again);
                }
                return;
            }
            Vec3 tip = boss.body.now.hand[0].add(boss.body.now.headWay.scale(2));
            hit(at(tip, 1.5), 11, 0.5, 0.35);
            if (t == 4) boss.burst(boss.soil(), new Vec3(tip.x, boss.getY() + 0.1, tip.z), 20, 0.3, 0.2);
        }
    };

    /** The same again, without the patience. */
    private final LairMove<HoodooStrider> again = new LairMove<>(this, "jab", 9, 12, 8, 16) {
        @Override
        public void windup(int t) {
            if (t < 6) spot = prey();
            boss.turnTo(spot, 9);
        }

        @Override
        public void active(int t) {
            if (t == 1) boss.say(SoundEvents.TRIDENT_THROW, 3F, 0.7F);
            if (t >= 2 && t <= 5 && hit(at(boss.body.now.hand[0].add(boss.body.now.headWay.scale(2)), 1.5), 9, 0.5, 0.35)) stabs = 9;     // it met something soft
            if (t < 7) return;
            if (++stabs < 3) boss.startMove(again);
            else if (stabs < 9) boss.startMove(stuck);
        }
    };

    private final LairMove<HoodooStrider> stuck = new LairMove<>(this, "stuck", 4, 56, 12, 20) {
        @Override
        public void active(int t) {
            if (t == 0) boss.say(SoundEvents.DEEPSLATE_BREAK, 3F, 0.5F);
            if (t % 14 == 6) {
                boss.say(SoundEvents.PHANTOM_HURT, 2F, 0.5F);
                boss.burst(boss.soil(), boss.body.now.hand[0].add(boss.body.now.headWay.scale(2)), 12, 0.3, 0.1);
            }
        }
    };

    /** One foot, over your head, following; then down. */
    private final LairMove<HoodooStrider> stomp = new LairMove<>(this, "stomp", 26, 8, 14, 14) {
        @Override
        public void start() {
            super.start();
            boss.side(boss.gap(prey()) > 0 ? -1 : 1);
        }

        @Override
        public void windup(int t) {
            Vec3 p = prey();
            boss.turnTo(p, 4);
            if (far() > 3) boss.run(p, 0.26, 4);
            if (t == 6 && boss.nearest() != null) Field.mark(boss, p, 1.8, 21, glow, 0).follows(boss.nearest());
        }

        @Override
        public void active(int t) {
            if (t != 1) return;
            Vec3 at = boss.inside(prey().subtract(boss.position()).horizontalDistance() < 5.5 ? prey() : boss.position().add(boss.forward().scale(3)), 0);
            hit(at(at.add(0, 0.6, 0), 1.9), 13, 0.4, 0.3);
            boss.quake(at, 9, 6);
        }
    };

    /** A whole leg, round in front, at the height of your chest. Jump it or be close in. */
    private final LairMove<HoodooStrider> sweep = new LairMove<>(this, "sweep", 18, 11, 12, 14) {
        @Override
        public void start() {
            super.start();
            boss.side(boss.gap(prey()) > 0 ? 1 : -1);
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 5);
        }

        @Override
        public void active(int t) {
            if (t == 1) boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 3F, 0.4F);
            int leg = boss.side() > 0 ? 0 : 1;
            for (LivingEntity e : at(boss.body.now.foot[leg].add(0, 0.7, 0), 1.5)) boss.strike(e, 9, away(e, 1.1, 0.35));
        }
    };

    /** Picks up what it finds and throws it: slabs out of the ground, or its own old legs. */
    private final LairMove<HoodooStrider> fling = new LairMove<>(this, "fling", 20, 66, 12, 16) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 4);
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 5);
            if (t % 22 != 6) return;
            Vec3 from = boss.body.now.hand[0].add(boss.body.now.headWay.scale(1.4));
            LivingEntity e = boss.nearest();
            Vec3 to = e == null ? prey() : e.position().add(e.getDeltaMovement().multiply(9, 0, 9));
            Prop drum = boss.props(Prop.Kind.STILT).stream().min((a, b) -> Double.compare(a.distanceToSqr(boss), b.distanceToSqr(boss))).orElse(null);
            boolean own = drum != null && drum.distanceTo(boss) < 9;
            if (own) drum.discard();
            boss.say(SoundEvents.TRIDENT_THROW, 3F, 0.5F);
            Shot.fire(boss, Shot.Kind.SLAB, from, Shot.lob(Shot.Kind.SLAB, from, to, 0.75), own ? 14 : 9).big(own ? 1.5F : 1).lands((s, on) -> boss.quake(s.position(), own ? 7 : 4, own ? 7 : 4));
        }
    };

    /** Opens its ragged wings and leans on the air: everyone goes backward, and dust devils stay. */
    private final LairMove<HoodooStrider> gust = new LairMove<>(this, "gust", 16, 34, 10, 16) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 5);
        }

        @Override
        public void active(int t) {
            if (t % 11 == 2) boss.say(SoundEvents.ENDER_DRAGON_FLAP, 4F, 0.6F);
            for (LivingEntity e : near(boss.position().add(0, 1, 0), 15, 0.35)) {
                Vec3 d = away(e, 0.13, e.onGround() ? 0.02 : 0);
                e.setDeltaMovement(e.getDeltaMovement().add(d));
                e.hurtMarked = true;
            }
            Vec3 at = boss.position().add(boss.forward().yRot((boss.random.nextFloat() - 0.5F) * 1.6F).scale(2 + boss.random.nextDouble() * 8)).add(0, 1, 0);
            boss.burst(ParticleTypes.CLOUD, at, 3, 0.4, 0.15);
            if (t != 14 && t != 26) return;
            Vec3 way = boss.forward().yRot(t == 14 ? 0.5F : -0.5F);
            devil(boss.position().add(way.scale(4)), way);
        }
    };

    /** A dust devil: it wanders off, and lifts whoever it takes. */
    private void devil(Vec3 at, Vec3 way) {
        Field.column(this, at, 1.5, 7, 130, 0xD98A54).drifts(way.scale(0.11)).touches(1, e -> {
            if (e.getY() - getY() < 6) Harm.shove(e, e.getDeltaMovement().multiply(0.8, 0, 0.8).add(0, 0.34, 0));
            e.fallDistance = 0;
            if (tickCount % 20 == 0) strike(e, 2, Vec3.ZERO);
        });
    }

    /** From one leg to the other, faster than something that size should: jump every ring. */
    private final LairMove<HoodooStrider> dance = new LairMove<>(this, "dance", 14, 80, 16, 24) {
        @Override
        public void active(int t) {
            boss.turnTo(prey(), 3);
            boss.run(prey(), 0.14, 3);
            if (t % 16 != 12) return;
            Vec3 foot = boss.body.now.foot[(t / 16) % 2];
            boss.quake(new Vec3(foot.x, boss.getY(), foot.z), 11, 6);
        }
    };

    /** Throws its head back and wails until the canyon answers: rock comes down where people stand. */
    private final LairMove<HoodooStrider> wail = new LairMove<>(this, "wail", 18, 54, 14, 20) {
        @Override
        public void active(int t) {
            if (t == 0) {
                boss.say(SoundEvents.PHANTOM_AMBIENT, 4F, 0.4F);
                boss.say(SoundEvents.RAVAGER_ROAR, 3F, 1.6F);
                boss.flare(boss.body.now.hand[0], 30, 0.9, 0.9);
            }
            if (t % 7 != 0) return;
            LivingEntity e = boss.nearest();
            Vec3 at = boss.inside(t % 14 == 0 && e != null ? e.position() : boss.middle().add((boss.random.nextDouble() - 0.5) * 34, 0, (boss.random.nextDouble() - 0.5) * 34), 1);
            at = new Vec3(at.x, boss.ground(at.x, at.z, boss.getY()), at.z);
            Field.mark(boss, at, 1.7, 26, glow, 0);
            Shot.fire(boss, Shot.Kind.SLAB, at.add(0, 18, 0), new Vec3(0, -0.25, 0), 10).lands((s, on) -> boss.burst(boss.soil(), s.position(), 26, 0.6, 0.2));
        }
    };

    private final LairMove<HoodooStrider> leap = new LairMove<>(this, "leap", 16, 26, 18, 14) {
        private Vec3 from = Vec3.ZERO, to = Vec3.ZERO;

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 6);
            if (t != 14) return;
            from = boss.position();
            to = boss.inside(prey(), 1);
            Field.mark(boss, new Vec3(to.x, boss.getY(), to.z), 2.8, 28, glow, 0);
            boss.say(SoundEvents.ENDER_DRAGON_FLAP, 4F, 0.5F);
        }

        @Override
        public void active(int t) {
            boss.held = true;
            boss.setNoGravity(true);
            double p = (t + 1) / 26.0;
            Vec3 at = from.lerp(to, p);
            boss.setPos(at.x, Mth.lerp(p, from.y, boss.middle().y) + 8 * Math.sin(Math.PI * p), at.z);
            boss.setDeltaMovement(Vec3.ZERO);
        }

        @Override
        public void recover(int t) {
            boss.setNoGravity(false);
            if (t != 0) return;
            hit(near(boss.position().add(0, 1, 0), 3, -1), 13, 0.9, 0.5);
            boss.quake(boss.position(), 12, 7);
        }

        @Override
        public void stop() {
            boss.setNoGravity(false);
        }
    };

    /** On stumps it can really run. */
    private final LairMove<HoodooStrider> harry = new LairMove<>(this, "harry", 8, 81, 14, 16) {
        @Override
        public void active(int t) {
            boss.lookAt = prey();
            boss.run(prey().add(prey().subtract(boss.position()).normalize().scale(1.5)), 0.52, 7);
            if (t % 9 == 1) {
                boss.say(SoundEvents.PLAYER_ATTACK_STRONG, 2F, 0.8F);
                hit(at(boss.body.now.hand[0].add(boss.body.now.headWay.scale(1.4)), 1.4), 6, 0.4, 0.15);
            }
        }
    };

    /** Down with all of it. The head is right there. */
    private final LairMove<HoodooStrider> topple = new LairMove<>(this, "topple", 12, 84, 24, 16) {
        @Override
        public void windup(int t) {
            if (t == 0) {
                boss.say(SoundEvents.DEEPSLATE_BREAK, 4F, 0.4F);
                boss.say(SoundEvents.PHANTOM_DEATH, 3F, 0.5F);
            }
        }

        @Override
        public void active(int t) {
            if (t == 0) boss.quake(boss.body.now.body, 7, 5);
            if (t % 20 == 10) boss.say(SoundEvents.PHANTOM_HURT, 2F, 0.5F);
            if (boss.pain > boss.getMaxHealth() * 0.17F && t > 30) boss.nextStage();
        }

        @Override
        public void recover(int t) {
            if (t == 0) worn[0] = worn[1] = 0;
        }
    };

    private final LairMove<HoodooStrider> death = new LairMove<>(this, "death", 30, 70, 10, 0) {
        @Override
        public void windup(int t) {
            if (t % 6 == 0) boss.say(SoundEvents.DEEPSLATE_BREAK, 3F, 0.5F);
        }

        @Override
        public void active(int t) {
            if (t % 8 == 0) boss.burst(boss.soil(), boss.body.now.body, 40, 1.4, 0.1);
            if (t == 10) boss.say(SoundEvents.PHANTOM_DEATH, 4F, 0.4F);
        }

        @Override
        public void recover(int t) {
            if (t != 8) return;
            boss.flare(boss.body.now.body, 70, 1.2, 0.9);
            boss.burst(boss.soil(), boss.body.now.body, 200, 1.6, 0.4);
            boss.say(SoundEvents.GENERIC_EXPLODE, 3F, 0.5F);
            boss.end();
        }
    };

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TALL, 1F);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        stand(Mth.clamp(phaseIndex(), 0, 2));
    }

    /** Laying one, for the arena. */
    static HoodooStrider lay(net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.core.BlockPos home) {
        return lay(ForlornFossil.HOODOO_STRIDER.get(), level, home);
    }
}
