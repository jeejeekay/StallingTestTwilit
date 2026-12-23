package IGoByJake.forlornfossil.mars;

import IGoByJake.forlornfossil.ForlornFossil;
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
import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.entity.Ray;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

/**
 * The Gustwright: a weaver bird as big as a cart that builds with wind instead of grass.
 * <p>
 * It ties storms into knots and hangs them about its ground. As long as a knot hangs there it has what is in it: spears
 * to throw, walls to send at you, a nest nothing gets through. Cut a knot down, or better, hold a glass bottle to it:
 * the storm goes in and is yours to throw. When its last knot goes it comes undone and falls out of the sky.
 */
public class Gustwright extends Quarry {
    private static final EntityDataAccessor<Boolean> NEST = SynchedEntityData.defineId(Gustwright.class, EntityDataSerializers.BOOLEAN);
    /** What is tied into a knot: its state. */
    public static final int SPEARS = 1, WALLS = 2, NESTS = 3;
    public static final double ARENA = 21;

    public final Wings body = new Wings(Wings.Build.WEAVER);
    private final Wings.Frame frame = new Wings.Frame(Wings.Build.WEAVER);
    private Vec3 aim = Vec3.ZERO;
    private int tied;
    private double nest, nestO;

    public Gustwright(EntityType<? extends Gustwright> type, Level level) {
        super(type, level, 0xF6B45C);
        barColour(BossEvent.BossBarColor.YELLOW);
        body.landing = this::foot;
    }

    public static AttributeSupplier.Builder attributes() {
        return PhasedBoss.attributes().add(Attributes.MAX_HEALTH, 340).add(Attributes.ARMOR, 3);
    }

    // ------------------------------------------------------------------ body

    @Override
    protected BossPart[] createParts() {
        return new BossPart[]{new BossPart(this, 1.2F, 1.1F), new BossPart(this, 1.6F, 1.6F), new BossPart(this, 1.5F, 1.4F)};
    }

    @Override
    protected void placeParts(BossPart[] parts) {
        if (body.now.wing[0][2] == null) return;
        parts[0].middle(body.now.head.add(body.now.headWay.scale(0.3)));
        parts[1].middle(body.now.chest);
        parts[2].middle(body.now.hips);
    }

    @Override
    protected void live(String move, int stage, double t, double n) {
        WeaverBody.pose(body, move, stage, t, n, asleep(), side(), tickCount);
        nestO = nest;
        nest = Mth.lerp(0.12, nest, nested() ? 1 : 0);
        body.tick(position(), getYRot(), Mth.wrapDegrees(yHeadRot - getYRot()), this::ground);
    }

    @Override
    public void draw(float partial, float age, Pieces.Sink out) {
        if (!body.ready()) return;
        frame.between(body.before, body.now, partial);
        WeaverBody.place(frame, age, asleep() ? 0.1 : 0.8, Mth.lerp(partial, nestO, nest), out);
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
        entityData.set(NEST, false);
        tied = 0;
    }

    // ------------------------------------------------------------------ knots

    public boolean nested() {
        return entityData.get(NEST);
    }

    public int knots(int kind) {
        return (int) props(Prop.Kind.KNOT).stream().filter(p -> kind == 0 || p.state() == kind).count();
    }

    @Override
    public void broken(Prop prop, @Nullable LivingEntity by) {
        if (prop.kind() != Prop.Kind.KNOT || asleep() || dying()) return;
        flare(prop.middle(), 24, 0.9, 0.5);
        if (nested() && knots(NESTS) == 0) {
            entityData.set(NEST, false);
            say(SoundEvents.FIRE_EXTINGUISH, 3F, 0.6F);
        }
        if (by != null && knots(0) == 0 && tied > 0) startMove(unravel);
    }

    // ------------------------------------------------------------------ the fight

    @Override
    protected List<BossPhase<?>> createPhases() {
        return List.of(new Act<>(this, "breeze", 0.67, this::choose, this::flit, () -> { }), new Act<>(this, "gale", 0.34, this::choose, this::flit, () -> startMove(weave)),
                new Act<>(this, "storm", -1, this::choose, this::flit, () -> startMove(cyclone)));
    }

    private void flit() {
        LivingEntity e = nearest();
        circle(e == null ? middle() : e.position(), 9 + 2 * Math.sin(tickCount * 0.02), 4.2 + 1.2 * Math.sin(tickCount * 0.05), 0.46, 10, prey());
    }

    private BossMove<?> choose() {
        int act = phaseIndex(), all = knots(0);
        if (all == 0) return weave;
        may(weave, all < 3 + act ? 4 : 0);
        may(spears, knots(SPEARS) > 0 ? 7 : 0);
        may(wall, knots(WALLS) > 0 ? 6 : 0);
        may(spinNest, knots(NESTS) > 0 && !nested() ? 7 : 0);
        may(needle, 5);
        may(threads, all > 1 ? 3 + act : 0);
        may(cyclone, act > 1 ? 4 : 0);
        return pick();
    }

    public boolean open() {
        return doing("unravel") && stage() != BossMove.Stage.WINDUP || doing("stuck");
    }

    @Override
    protected float suffers(DamageSource source, float amount, @Nullable Vec3 from) {
        if (doing("wake")) return 0;
        if (source.getDirectEntity() instanceof Shot s && s.kind() == Shot.Kind.GALE) {        // its own wind, thrown back at it
            if (nested()) {
                entityData.set(NEST, false);
                say(SoundEvents.FIRE_EXTINGUISH, 3F, 0.6F);
            }
            return amount * 1.5F;
        }
        if (nested()) return glances(from, body.now.chest);
        return amount * (open() ? 1.6F : 1);
    }

    @Override
    protected void wounded(DamageSource source, float amount) {
        say(SoundEvents.PARROT_HURT, 2F, 0.45F);
        burst(ParticleTypes.CLOUD, body.now.chest, 5, 0.5, 0.05);
    }

    private final LairMove<Gustwright> wake = new LairMove<>(this, "wake", 20, 16, 30, 6) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 6);
        }

        @Override
        public void recover(int t) {
            if (t == 0) {
                boss.aloft(true);
                boss.wind(new Vec3(0, 0.3, 0));
                boss.say(SoundEvents.PARROT_AMBIENT, 4F, 0.4F);
                boss.say(SoundEvents.PHANTOM_AMBIENT, 3F, 1.5F);
                boss.flare(boss.body.now.chest, 40, 1.1, 0.4);
                boss.burst(ParticleTypes.CLOUD, boss.position(), 60, 1.4, 0.2);
                boss.shake(true);
            }
            boss.hover(boss.middle().add(0, 5, 0));
        }
    };

    /** Ties one knot after another. While its bill is busy it is easy to hit. */
    private final LairMove<Gustwright> weave = new LairMove<>(this, "weave", 8, 78, 8, 12) {
        private Vec3 at = Vec3.ZERO;

        @Override
        public void active(int t) {
            if (t % 26 == 0) {
                double a = boss.random.nextDouble() * 6.28, r = 7 + boss.random.nextDouble() * 8;
                at = boss.middle().add(Math.cos(a) * r, 0, Math.sin(a) * r);
                at = new Vec3(at.x, boss.ground(at.x, at.z, boss.middle().y) + 0.7, at.z);
                if (knots(0) >= 3 + boss.phaseIndex()) {
                    boss.nextStage();
                    return;
                }
            }
            Vec3 out = at.subtract(boss.middle()).multiply(1, 0, 1).normalize();
            if (t % 26 < 10) boss.wing(at.subtract(out.scale(2.2)).add(0, 0.4, 0), 0.9, 20, at);
            else boss.hover(at.subtract(out.scale(2.2)).add(0, 0.4, 0));
            boss.turnTo(at, 14);
            if (t % 26 > 10 && t % 4 == 0) {
                boss.flare(at.add(0, 0.7, 0), 5, 0.3, 0.6);
                boss.say(SoundEvents.WOOL_PLACE, 1.6F, 1.4F);
            }
            if (t % 26 != 24) return;
            int kind = knots(SPEARS) == 0 ? SPEARS : knots(WALLS) == 0 ? WALLS : knots(NESTS) == 0 ? NESTS : 1 + boss.random.nextInt(3);
            Prop.put(boss, Prop.Kind.KNOT, at, 0).floats().state(kind);
            tied++;
            boss.say(SoundEvents.TRIDENT_RETURN, 2F, 0.7F);
        }
    };

    /** As many casts as it has spear knots, a fan each. */
    private final LairMove<Gustwright> spears = new LairMove<>(this, "spears", 18, 40, 10, 16) {
        @Override
        public void windup(int t) {
            Vec3 p = prey(), back = boss.position().subtract(p).multiply(1, 0, 1).normalize();
            boss.hover(boss.inside(p.add(back.scale(11)), 0).add(0, 3.6, 0));
            boss.turnTo(p, 9);
            if (t == 5) boss.say(SoundEvents.TRIDENT_RIPTIDE_1, 3F, 0.7F);
        }

        @Override
        public void active(int t) {
            boss.hover(boss.position());
            boss.turnTo(prey(), 6);
            if (t % 8 != 5 || t / 8 > knots(SPEARS) * 2) return;
            LivingEntity e = boss.nearest();
            Vec3 from = boss.body.now.chest, to = e == null ? prey() : e.getBoundingBox().getCenter().add(e.getDeltaMovement().multiply(5, 0, 5)), way = to.subtract(from).normalize();
            int n = 1 + boss.phaseIndex();
            for (int i = -n; i <= n; i++) Shot.fire(boss, Shot.Kind.GALE, from.add(boss.body.now.left().scale(i * 0.8)), way.yRot(-i * 0.13F).scale(1.05), 6);
            boss.say(SoundEvents.TRIDENT_THROW, 3F, 0.9F);
        }
    };

    /** A whole front of whirlwinds, right across, with one gap in it. */
    private final LairMove<Gustwright> wall = new LairMove<>(this, "wall", 26, 20, 10, 18) {
        @Override
        public void windup(int t) {
            boss.wing(boss.middle().add(0, 6, 0), 0.6, 12, prey());
            if (t % 6 == 0) boss.say(SoundEvents.ENDER_DRAGON_FLAP, 3F, 0.7F + t * 0.02F);
        }

        @Override
        public void active(int t) {
            boss.hover(boss.middle().add(0, 6, 0));
            if (t != 0 && (t != 14 || boss.phaseIndex() == 0)) return;
            Vec3 way = prey().subtract(boss.middle()).multiply(1, 0, 1);
            way = way.lengthSqr() < 1 ? boss.forward() : way.normalize();
            if (t == 14) way = way.yRot(1.57F);
            Vec3 side = new Vec3(way.z, 0, -way.x);
            int gap = boss.random.nextInt(5) - 2;
            for (int i = -6; i <= 6; i++) {
                if (i == gap || i == gap + 1) continue;
                Vec3 at = boss.middle().subtract(way.scale(19)).add(side.scale(i * 3));
                Field.column(boss, new Vec3(at.x, boss.middle().y, at.z), 1.5, 5.5, 118, glow).drifts(way.scale(0.33)).touches(6, e -> {
                    boss.strike(e, 5, Vec3.ZERO);
                    Harm.shove(e, e.getDeltaMovement().multiply(0.3, 0, 0.3).add(0, 0.75, 0));
                });
            }
            boss.say(SoundEvents.TRIDENT_RIPTIDE_3, 4F, 0.5F);
        }
    };

    /** Wraps itself in its own storm. Nothing gets in while the knot hangs. */
    private final LairMove<Gustwright> spinNest = new LairMove<>(this, "nest", 24, 8, 8, 10) {
        @Override
        public void windup(int t) {
            boss.wing(boss.middle().add(0, 5, 0), 0.4, 10, prey());
            if (t % 6 == 0) boss.say(SoundEvents.WOOL_BREAK, 2F, 0.6F + t * 0.02F);
        }

        @Override
        public void active(int t) {
            if (t != 0) return;
            boss.entityData.set(NEST, true);
            boss.say(SoundEvents.TRIDENT_RIPTIDE_2, 4F, 0.6F);
            Field.ring(boss, new Vec3(boss.getX(), boss.middle().y, boss.getZ()), 8, 14, glow, 4);
        }
    };

    /** Down on you bill first. If it misses, the bill goes into the ground. */
    private final LairMove<Gustwright> needle = new LairMove<>(this, "needle", 22, 16, 10, 16) {
        private boolean struck;

        @Override
        public void windup(int t) {
            Vec3 p = prey();
            if (t < 17) aim = p;
            boss.wing(aim.add(boss.position().subtract(aim).multiply(1, 0, 1).normalize().scale(5)).add(0, 8.5, 0), 0.7, 14, aim);
            boss.turnTo(aim, 12);
            struck = false;
            if (t == 8 && boss.nearest() != null) Field.mark(boss, aim, 1.4, 24, glow, 0).follows(boss.nearest());
            if (t == 12) boss.say(SoundEvents.PHANTOM_AMBIENT, 4F, 1.7F);
        }

        @Override
        public void active(int t) {
            if (t == 0) boss.say(SoundEvents.TRIDENT_RIPTIDE_1, 3F, 1.2F);
            Vec3 to = new Vec3(aim.x, boss.middle().y - 0.4, aim.z);
            boss.wing(to, 1.5, 30, null);
            struck |= hit(at(boss.body.now.head.add(boss.body.now.headWay.scale(1.1)), 1.5), 11, 0.8, 0.4);
            if (boss.getY() > boss.middle().y + 0.7 && t < 15) return;
            boss.burst(boss.soil(), boss.body.now.head.add(0, -0.5, 0), 40, 0.5, 0.2);
            boss.say(SoundEvents.TRIDENT_HIT_GROUND, 3F, 0.6F);
            if (struck) boss.nextStage();
            else boss.startMove(stuck);
        }

        @Override
        public void recover(int t) {
            boss.hover(boss.position().add(0, 2, 0));
        }
    };

    private final LairMove<Gustwright> stuck = new LairMove<>(this, "stuck", 2, 46, 10, 14) {
        @Override
        public void active(int t) {
            boss.hover(boss.position());
            if (t % 12 == 5) boss.say(SoundEvents.PARROT_HURT, 2F, 0.5F);
        }

        @Override
        public void recover(int t) {
            boss.hover(boss.position().add(0, 3, 0));
        }
    };

    /** Runs threads of wind from knot to knot. They sting, and slow you down. */
    private final LairMove<Gustwright> threads = new LairMove<>(this, "threads", 14, 60, 10, 16) {
        @Override
        public void windup(int t) {
            boss.wing(boss.middle().add(0, 7, 0), 0.6, 12, prey());
        }

        @Override
        public void active(int t) {
            boss.hover(boss.middle().add(0, 7, 0));
            boss.turnTo(prey(), 5);
            if (t != 0) return;
            boss.say(SoundEvents.CROSSBOW_LOADING_END, 4F, 0.5F);
            List<Prop> all = boss.props(Prop.Kind.KNOT);
            for (int i = 0; i < all.size(); i++) for (int j = i + 1; j < all.size(); j++) {
                Prop a = all.get(i), b = all.get(j);
                Ray.cast(boss, () -> a.isRemoved() || b.isRemoved() ? null : new Vec3[]{a.middle(), b.middle()}, 0.28, 24, 200, glow, 4).through()
                        .touches(e -> e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1, false, false)));
            }
        }
    };

    /** Stands in the middle and turns; everything loose comes to it. */
    private final LairMove<Gustwright> cyclone = new LairMove<>(this, "cyclone", 24, 130, 14, 26) {
        @Override
        public void windup(int t) {
            boss.wing(boss.middle().add(0, 4, 0), 0.7, 14, null);
            if (t == 20) Field.column(boss, boss.middle(), 4.5, 12, 136, glow).touches(10, e -> {
                boss.strike(e, 5, Vec3.ZERO);
                Harm.shove(e, away(e, 1.1, 0.7));
            });
        }

        @Override
        public void active(int t) {
            boss.hover(boss.middle().add(0, 4 + Math.sin(t * 0.1), 0));
            boss.turnTo(boss.position().add(boss.forward().yRot(-0.8F)), 16);
            if (t % 12 == 0) boss.say(SoundEvents.ENDER_DRAGON_FLAP, 4F, 0.5F);
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = boss.middle().subtract(e.position()).multiply(1, 0, 1);
                double far = d.length();
                if (far < 5 || far > 24) continue;
                Vec3 pull = d.scale(1 / far);
                e.push(pull.x * 0.055 - pull.z * 0.05, 0, pull.z * 0.055 + pull.x * 0.05);
                e.hurtMarked = true;
            }
            if (t % 9 != 0) return;
            double a = t * 0.24;
            for (int i = 0; i < 2; i++) Shot.fire(boss, Shot.Kind.GALE, boss.middle().add(0, 1.4, 0), new Vec3(Math.cos(a + i * Math.PI) * 0.62, 0, Math.sin(a + i * Math.PI) * 0.62), 6);
        }
    };

    /** Nothing left to hold it together. */
    private final LairMove<Gustwright> unravel = new LairMove<>(this, "unravel", 8, 104, 20, 10) {
        @Override
        public void windup(int t) {
            if (t != 0) return;
            boss.entityData.set(NEST, false);
            tied = 0;
            boss.aloft(false);
            boss.say(SoundEvents.PARROT_DEATH, 4F, 0.4F);
            boss.burst(ParticleTypes.CLOUD, boss.body.now.chest, 60, 1.2, 0.2);
        }

        @Override
        public void active(int t) {
            if (t % 15 == 7) boss.say(SoundEvents.PARROT_HURT, 2F, 0.5F);
            if (boss.pain > boss.getMaxHealth() * 0.22F && t > 40) boss.nextStage();
        }

        @Override
        public void recover(int t) {
            if (t == 4) {
                boss.aloft(true);
                boss.wind(new Vec3(0, 0.3, 0));
            }
            if (t > 4) boss.hover(boss.position().add(0, 2.5, 0));
        }

        @Override
        public void stop() {
            if (!boss.dying()) boss.aloft(true);
        }
    };

    private final LairMove<Gustwright> death = new LairMove<>(this, "death", 12, 64, 10, 0) {
        @Override
        public void windup(int t) {
            if (t != 0) return;
            boss.entityData.set(NEST, false);
            boss.aloft(false);
            boss.props(Prop.Kind.KNOT).forEach(p -> p.crumble(null));
            boss.say(SoundEvents.PARROT_DEATH, 4F, 0.35F);
        }

        @Override
        public void active(int t) {
            if (t % 7 == 0) boss.burst(ParticleTypes.CLOUD, boss.body.now.chest, 14, 1, 0.12);
        }

        @Override
        public void recover(int t) {
            if (t != 8) return;
            boss.flare(boss.body.now.chest, 90, 1.5, 0.8);
            boss.burst(ParticleTypes.CLOUD, boss.body.now.chest, 160, 1.6, 0.4);
            boss.say(SoundEvents.TRIDENT_RIPTIDE_3, 4F, 0.6F);
            boss.end();
        }
    };

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(NEST, false);
    }

    static Gustwright lay(net.minecraft.world.level.ServerLevelAccessor level, BlockPos home) {
        return lay(ForlornFossil.GUSTWRIGHT.get(), level, home);
    }
}
