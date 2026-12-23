package IGoByJake.forlornfossil.venus;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.body.Cling;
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
import IGoByJake.forlornfossil.entity.Mote;
import IGoByJake.forlornfossil.entity.Pack;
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

import org.joml.Quaternionf;

import javax.annotation.Nullable;
import java.util.List;


/**
 * The Halflife: a salamander that has lived in the wrong pool, and goes where it likes: over the floor, up the wall, across
 * the ceiling and down again on top of you.
 * <p>
 * It is never stunned and never stands still. What you get is time: after it has come down it stays on the floor for a
 * while. From four fifths of its health it sheds small ones as it runs; at half it comes apart, and then there are two of
 * it, one low and one high, with one life between them. Everything of its own is radioactive.
 */
public class Halflife extends Paired {
    private static final EntityDataAccessor<Boolean> HALF = SynchedEntityData.defineId(Halflife.class, EntityDataSerializers.BOOLEAN);
    /** How it is laid against whatever it clings to, and whether that is anything but the floor. */
    private static final EntityDataAccessor<Quaternionf> HELD = SynchedEntityData.defineId(Halflife.class, EntityDataSerializers.QUATERNION);
    private static final EntityDataAccessor<Integer> GRIP = SynchedEntityData.defineId(Halflife.class, EntityDataSerializers.INT);
    public static final int FLOOR = 0, WALL = 1, CEILING = 2, AIR = 3;
    public static final double ARENA = 20;
    private static final double LICK = 8;

    public Gait body = new Gait(Gait.Build.NEWT);
    private Gait.Frame frame = new Gait.Frame(Gait.Build.NEWT);
    public final Cling cling = new Cling();
    private boolean small, high;
    private int since, shed;
    /** On the wall: how far round, how far up. */
    private double round, up;
    private double swell, swellO, melt, meltO;
    private Vec3 roam = Vec3.ZERO;

    public Halflife(EntityType<? extends Halflife> type, Level level) {
        super(type, level, 0x9CFF3A);
        barColour(BossEvent.BossBarColor.GREEN);
        body.landing = this::pad;
    }

    public static AttributeSupplier.Builder attributes() {
        return PhasedBoss.attributes().add(Attributes.MAX_HEALTH, 380).add(Attributes.ARMOR, 2);
    }

    // ------------------------------------------------------------------ body

    @Override
    protected BossPart[] createParts() {
        return new BossPart[]{new BossPart(this, 1.5F, 1.3F), new BossPart(this, 1.7F, 1.4F), new BossPart(this, 1.6F, 1.4F), new BossPart(this, 1.1F, 0.9F)};
    }

    @Override
    protected void placeParts(BossPart[] parts) {
        parts[0].middle(cling.place(body.now.head));
        parts[1].middle(cling.place(body.now.chest));
        parts[2].middle(cling.place(body.now.hips));
        parts[3].middle(cling.place(body.now.tail[4]));
    }

    /** Wet feet: a mark, and hardly a sound. */
    private void pad(int leg, Vec3 at, double force) {
        if (!level().isClientSide || random.nextInt(3) != 0) return;
        Vec3 p = cling.place(at);
        level().addParticle(new Mote(glow, 1.4F, 20), p.x, p.y, p.z, 0, 0, 0);
    }

    public boolean half() {
        return entityData.get(HALF);
    }

    public int grip() {
        return entityData.get(GRIP);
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
            body.landing = this::pad;
            frame = new Gait.Frame(b);
        }
        boolean air = grip() == AIR;
        NewtBody.pose(body, air ? "leap" : switch (move) {
            case "rain", "scale" -> "skitter";
            case "drop", "cross" -> "leap";
            default -> move;
        }, air ? 1 : stage, t, n, asleep(), side(), tickCount + (second() ? 40 : 0));
        boolean level = grip() == FLOOR;
        if (level && Math.abs(cling.turn.w) < 0.999F && cling.flat.distanceToSqr(position()) > 0.01) body.again();         // down again: its flat world is the real one once more
        cling.tick(position(), entityData.get(HELD), level);
        double floor = cling.flat.y;
        body.tick(cling.flat, getYRot(), Mth.wrapDegrees(yHeadRot - getYRot()), level ? this::ground : (x, z, near) -> floor);
        swellO = swell;
        swell = Mth.lerp(0.14, swell, move.equals("pulse") || move.equals("split") || move.equals("spit") && stage == 0 ? 1 : act() > 1 ? 0.45 : 0.1);
        meltO = melt;
        melt = Mth.lerp(0.1, melt, move.equals("death") ? 1 : 0);
        if (level().isClientSide && !asleep() && random.nextInt(4) == 0) {
            Vec3 at = cling.place(body.now.back);
            level().addParticle(new Mote(glow, 1.6F, 18), at.x + (random.nextDouble() - 0.5) * 1.6, at.y + 0.2, at.z + (random.nextDouble() - 0.5) * 1.6, 0, -0.03, 0);
        }
    }

    @Override
    public void draw(float partial, float age, Pieces.Sink out) {
        if (!body.ready() || small != half()) return;
        frame.between(body.before, body.now, partial);
        NewtBody.place(frame, size(), age, asleep() ? 0.25 : 0.8, Mth.lerp(partial, swellO, swell), lick(partial), Mth.lerp(partial, meltO, melt), cling.onto(partial, getPosition(partial), out));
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
        h.dash(forward().yRot(1.6F).scale(0.8));
        dash(forward().yRot(-1.6F).scale(0.8));
        h.high = true;                                             // one low, one high
    }

    @Nullable
    private Halflife mate() {
        return other() instanceof Halflife h ? h : null;
    }

    @Override
    protected void settled() {
        entityData.set(HALF, false);
        lets();
        high = false;
        since = shed = 0;
    }

    // ------------------------------------------------------------------ holding on

    private void grip(int to) {
        entityData.set(GRIP, to);
        boolean off = to != FLOOR;
        noPhysics = off;
        setNoGravity(off);
    }

    /** Falls, wherever it is. */
    private void lets() {
        if (grip() != FLOOR) lands(position());
    }

    /** Down on its feet here: its heading is what it was, seen from above. */
    private void lands(Vec3 at) {
        Vec3 way = Cling.out(entityData.get(HELD), forward()).multiply(1, 0, 1);
        entityData.set(HELD, new Quaternionf());
        grip(FLOOR);
        setPos(at.x, middle().y, at.z);
        if (way.lengthSqr() > 0.01) face((float) Gait.yawOf(way));
        since = 0;
        high = false;
    }

    private Vec3 normal() {
        return switch (grip()) {
            case WALL -> new Vec3(-Math.cos(round), 0, -Math.sin(round));
            case CEILING -> new Vec3(0, -1, 0);
            default -> new Vec3(0, 1, 0);
        };
    }

    /** Where it holds on, this far round the wall and this high. */
    private Vec3 wall(double a, double h) {
        return middle().add(Math.cos(a) * GlowPit.WALL, h, Math.sin(a) * GlowPit.WALL);
    }

    /** Along whatever it is on, toward this point; over the edge from one to the next by itself. True once it is there. */
    private boolean crawl(Vec3 to, double speed) {
        Vec3 m = middle(), d;
        int on = grip();
        if (on == FLOOR) {
            Vec3 out = to.subtract(m).multiply(1, 0, 1);
            Vec3 foot = m.add((out.lengthSqr() < 1 ? forward() : out.normalize()).scale(GlowPit.WALL - 0.7));
            if (position().subtract(m).horizontalDistance() > GlowPit.WALL - 2 && position().subtract(m).normalize().dot(forward()) > 0.2) {
                Vec3 p = position().subtract(m);
                round = Math.atan2(p.z, p.x);
                up = 0.3;
                grip(WALL);
                return false;
            }
            run(foot, speed, 11);
            return false;
        }
        held = true;
        setDeltaMovement(Vec3.ZERO);
        if (on == WALL) {
            Vec3 out = to.subtract(m);
            boolean above = to.y > m.y + GlowPit.ROOF - 0.6;
            double a = Math.atan2(out.z, out.x), across = Mth.wrapDegrees(Math.toDegrees(a - round)) * Math.PI / 180 * GlowPit.WALL, rise = (above ? GlowPit.ROOF + 1 : to.y - m.y) - up;
            Vec3 side = new Vec3(-Math.sin(round), 0, Math.cos(round));
            d = side.scale(across).add(0, rise, 0);
            if (d.length() < 0.8) return true;
            Vec3 step = step(d, speed);
            round += step.dot(side) / GlowPit.WALL;
            up = Math.max(0.3, up + step.y);
            Vec3 at = wall(round, up);
            if (up > GlowPit.ROOF - 0.4) {
                grip(CEILING);
                at = m.add(Math.cos(round) * (GlowPit.WALL - 0.6), GlowPit.ROOF, Math.sin(round) * (GlowPit.WALL - 0.6));
            }
            setPos(at);
        } else {
            d = to.subtract(position()).multiply(1, 0, 1);
            if (d.length() < 0.8) return true;
            Vec3 at = position().add(step(d, speed).multiply(1, 0, 1)), out = at.subtract(m).multiply(1, 0, 1);
            if (out.length() > GlowPit.WALL - 0.5) out = out.normalize().scale(GlowPit.WALL - 0.5);
            setPos(m.x + out.x, m.y + GlowPit.ROOF, m.z + out.z);
        }
        return false;
    }

    /** One tick of walking that way on what it clings to: it turns first, and goes the way it faces. */
    private Vec3 step(Vec3 way, double speed) {
        Quaternionf q = entityData.get(HELD);
        Vec3 own = Cling.back(q, way).multiply(1, 0, 1);
        if (own.lengthSqr() < 1.0E-4) return Vec3.ZERO;
        turnTo(position().add(own.normalize().scale(4)), 13);
        double off = Math.abs(gap(position().add(own.normalize().scale(4))));
        return Cling.out(q, forward()).scale(speed * Mth.clamp(1.15 - off / 70, 0.12, 1));
    }

    @Override
    protected void customServerAiStep() {
        since++;
        if (shed > 0) shed--;
        if (grip() == FLOOR && since > (half() ? 130 : 170) && !asleep() && !dying() && (mate() == null || !mate().high)) high = true;
        super.customServerAiStep();
        if (isRemoved() || asleep()) return;
        if (grip() == WALL || grip() == CEILING) {
            held = true;
            setDeltaMovement(Vec3.ZERO);
            entityData.set(HELD, Cling.toward(entityData.get(HELD), normal(), 14));
        }
        if (act() > 0 && !dying() && shed <= 0 && critters(Critter.Kind.NEWT).size() < 3 + act()) {           // it leaves them behind as it goes
            shed = 150;
            Vec3 at = cling.place(body.now.hips);
            Critter.spawn(this, Critter.Kind.NEWT, at, new Vec3((random.nextDouble() - 0.5) * 0.3, 0.1, (random.nextDouble() - 0.5) * 0.3));
            burst(new Mote(glow, 2, 14), at, 14, 0.4, 0.15);
        }
    }

    // ------------------------------------------------------------------ the fight

    @Override
    protected List<BossPhase<?>> createPhases() {
        return List.of(new Act<>(this, "whole", 0.8, this::choose, this::slink, () -> { }), new Act<>(this, "shedding", 0.5, this::choose, this::slink, () -> high = true), new Act<>(this, "halves", -1, this::choose, this::slink, () -> {
            if (!second()) startMove(split);
        }));
    }

    /** Always going somewhere: round you on the floor, or up and over. */
    private void slink() {
        if (grip() == FLOOR && !high) {
            prowl(prey(), 7, 0.32 + 0.05 * act(), 9);
            return;
        }
        if (roam.equals(Vec3.ZERO) || tickCount % 60 == 0) {
            double a = random.nextDouble() * Math.PI * 2;
            roam = random.nextInt(3) == 0 ? wall(a, 4 + random.nextDouble() * 5) : middle().add(Math.cos(a) * 11, GlowPit.ROOF, Math.sin(a) * 11);
        }
        if (crawl(roam, 0.42 + 0.05 * act())) roam = Vec3.ZERO;
    }

    private BossMove<?> choose() {
        double far = prey().subtract(position()).horizontalDistance();
        if (grip() != FLOOR) {
            if (since < 40) return null;
            may(drop, grip() == CEILING ? 9 : 0);
            may(rain, 5);
            may(spit, 5);
            may(cross, grip() == WALL && up > 2 ? 9 : 0);
            return pick();
        }
        if (high) return null;                                     // on its way up
        boolean behind = Math.abs(gap(prey())) > 80;
        may(tail, far < 5 ? behind ? 12 : 4 : 0);
        may(snap, far < 8 && !behind ? 8 : 1);
        may(tongue, far > 4 && far < 9 && !behind ? 4 : 0);
        may(spit, far > 5 ? 4 : 1);
        may(skitter, 5);
        may(pulse, act() > 0 ? 4 : 2);
        return pick();
    }

    @Override
    protected float suffers(DamageSource source, float amount, @Nullable Vec3 from) {
        if (doing("wake") || doing("split")) return 0;
        if (!second()) return amount;
        if (invulnerableTime > 10) return 0;
        pain += amount;
        wounded(source, amount);
        bleeds(source, amount);
        return 0;
    }

    @Override
    protected void wounded(DamageSource source, float amount) {
        if (tickCount % 3 == 0) say(SoundEvents.SLIME_SQUISH, 1.2F, 0.5F);
        burst(net.minecraft.core.particles.ParticleTypes.ITEM_SLIME, cling.place(body.now.chest), 8, 0.5, 0.1);
    }

    /** What everything of its own does to you: the more often, the worse, and it lasts. */
    private void taints(LivingEntity e) {
        net.minecraft.world.effect.MobEffect sick = Pack.effect("alexscaves:irradiated", MobEffects.WITHER);
        MobEffectInstance had = e.getEffect(sick);
        e.addEffect(new MobEffectInstance(sick, 200, had == null || sick == MobEffects.WITHER ? 0 : Math.min(3, had.getAmplifier() + 1), false, true));
        e.addEffect(new MobEffectInstance(MobEffects.POISON, 40, 0, false, true));
    }

    private void pool(Vec3 at, double r, int ticks) {
        Field.pool(this, floor(at), r, ticks, glow, 0).touches(10, e -> {
            strike(e, 2, Vec3.ZERO);
            taints(e);
        });
    }

    private Vec3 mouth() {
        return cling.place(body.now.head.add(body.now.headWay.scale(0.8 * size())));
    }

    private Vec3 soon(double ticks) {
        LivingEntity e = nearest();
        return inside(e == null ? prey() : e.position().add(e.getDeltaMovement().multiply(ticks, 0, ticks)), 1);
    }

    private final LairMove<Halflife> wake = new LairMove<>(this, "wake", 26, 28, 14, 10) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 4);
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 5);
            if (t != 3) return;
            boss.say(SoundEvents.RAVAGER_ROAR, 3F, 1.3F);
            boss.burst(new Mote(glow, 2.2F, 20), mouth(), 60, 0.5, 0.4);
            boss.shake(true);
        }
    };

    /** Gobs of it, from wherever it happens to be. The crosses say where they come down; what they hit stays wet. */
    private final LairMove<Halflife> spit = new LairMove<>(this, "spit", 14, 33, 6, 10) {
        @Override
        public void windup(int t) {
            if (grip() == FLOOR) boss.turnTo(prey(), 8);
            else slink();
        }

        @Override
        public void active(int t) {
            if (grip() == FLOOR) boss.turnTo(prey(), 6);
            else slink();
            if (t % 11 != 5) return;
            Vec3 from = mouth(), at = soon(12);
            int fan = act();
            for (int i = 0; i <= fan; i++) {
                Vec3 to = boss.floor(boss.inside(at.add(i == 0 ? Vec3.ZERO : new Vec3(3.2, 0, 0).yRot(t + i * 2.1F)), 1));
                double flies = Math.max(8, to.subtract(from).horizontalDistance() / 0.62);
                warn(to, 1.4, (int) flies + 2);
                Shot.fire(boss, Shot.Kind.ACID, from, Shot.lob(Shot.Kind.ACID, from, to, 0.62), 6).big(1.3F).lands((s, on) -> {
                    if (on != null) taints(on);
                    pool(s.position(), 1.6, 100);
                });
            }
            boss.say(SoundEvents.LLAMA_SPIT, 2F, 0.5F);
        }
    };

    /** A lunge onto the cross; then another, then another. */
    private final LairMove<Halflife> snap = new LairMove<>(this, "snap", 15, 13, 5, 10) {
        private int more;

        @Override
        public void start() {
            super.start();
            if (!boss.lastMove().equals("snap") || more <= 0) more = 1 + act();
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 12);
            if (t == 2) warn(boss.position().add(prey().subtract(boss.position()).multiply(1, 0, 1).normalize().scale(Math.min(far(), 5))), 1.5, 15);
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.dash(boss.forward().scale(1.2));
                boss.say(SoundEvents.FROG_EAT, 2F, 0.5F);
            }
            if (t < 7) for (LivingEntity e : at(mouth(), 1.3 * size())) if (boss.strike(e, half() ? 7 : 10, away(e, 0.6, 0.3))) taints(e);
            if (t == 12 && --more > 0) boss.startMove(this);
        }
    };

    private final LairMove<Halflife> tail = new LairMove<>(this, "tail", 15, 12, 8, 8) {
        @Override
        public void start() {
            super.start();
            boss.side(boss.gap(prey()) > 0 ? 1 : -1);
        }

        @Override
        public void windup(int t) {
            if (t == 1) for (int i = 0; i < 3; i++) warn(boss.position().add(boss.forward().scale(-1).yRot((float) (boss.side() * (1.5 - i * 0.75))).scale(3.4 * size())), 1.2 * size(), 15 + i * 2);
        }

        @Override
        public void active(int t) {
            if (t == 2) boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 3F, 0.6F);
            if (t < 2 || t > 8) return;
            for (int i = 3; i < 10; i += 2) hit(at(cling.place(boss.body.now.tail[i]), 1.0 * size()), half() ? 6 : 9, 1.1, 0.4);
        }
    };

    /** Straight out and back. It stings, and it leaves you glowing. */
    private final LairMove<Halflife> tongue = new LairMove<>(this, "tongue", 18, 15, 6, 10) {
        private Vec3 way = Vec3.ZERO;

        @Override
        public void windup(int t) {
            if (t < 5) boss.turnTo(prey(), 12);
            if (t == 5) {
                way = prey().subtract(boss.position()).multiply(1, 0, 1).normalize();
                lane(boss.position().add(way.scale(1.8)), boss.position().add(way.scale(1.8 + LICK * size())), 1.2, 13, 1.4);
            }
            if (t > 5) boss.turnTo(boss.position().add(way.scale(5)), 12);
        }

        @Override
        public void active(int t) {
            if (t == 0) boss.say(SoundEvents.FROG_TONGUE, 3F, 0.6F);
            Vec3 from = mouth(), tip = from.add(boss.body.now.headWay.scale(LICK * size() * Math.sin(Math.PI * Mth.clamp((t + 1) / 14.0, 0, 1))));
            if (t < 9) for (LivingEntity e : boss.challengers()) if (off(from, tip, e.position().add(0, e.getBbHeight() * 0.4, 0)) < 0.6 + e.getBbWidth() / 2 && boss.strike(e, 7, way.scale(0.4).add(0, 0.2, 0))) taints(e);
        }
    };

    /** Low and fast through you and on, dribbling as it goes; and where the floor ends it goes on up the wall. */
    private final LairMove<Halflife> skitter = new LairMove<>(this, "skitter", 20, 70, 1, 4) {
        private Vec3 way = Vec3.ZERO;

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 10);
            if (t != 4) return;
            way = prey().subtract(boss.position()).multiply(1, 0, 1).normalize();
            lane(boss.position().add(way.scale(2)), prey().add(way.scale(7)), 2, 16, 0.75);
            boss.say(SoundEvents.AXOLOTL_ATTACK, 3F, 0.4F);
        }

        @Override
        public void active(int t) {
            if (grip() != FLOOR) {
                boss.nextStage();
                return;
            }
            high = true;
            Vec3 aim = way.yRot((float) Math.sin(t * 0.4) * 0.25F);
            if (boss.position().subtract(boss.middle()).horizontalDistance() > GlowPit.WALL - 2.2) boss.crawl(boss.position().add(way.scale(3)).add(0, 6, 0), 0.7);
            else boss.run(boss.position().add(aim.scale(8)), 0.76, 11);
            if (t % 9 == 4) pool(boss.position().subtract(way.scale(2.5 * size())), 1.1, 80);
            for (LivingEntity e : at(mouth(), 1.2 * size())) if (boss.strike(e, 8, away(e, 0.9, 0.4))) taints(e);
        }
    };

    /** Lights up three times; each time it runs out along the ground. Jump. */
    private final LairMove<Halflife> pulse = new LairMove<>(this, "pulse", 20, 52, 6, 12) {
        @Override
        public void windup(int t) {
            if (t == 1) warn(boss.position(), 2.4, 23);
        }

        @Override
        public void active(int t) {
            if (t % 17 != 4) return;
            boss.say(SoundEvents.CONDUIT_ATTACK_TARGET, 3F, 0.6F);
            Field.ring(boss, boss.floor(boss.position()), 13, 26, glow, 6).touches(1, Halflife.this::taints);
        }
    };

    /** From the ceiling: gets over you, lets go, and turns over as it falls. */
    private final LairMove<Halflife> drop = new LairMove<>(this, "drop", 70, 13, 10, 8) {
        private Vec3 from = Vec3.ZERO, to = Vec3.ZERO;
        private int falls = -1;

        @Override
        public void start() {
            super.start();
            falls = -1;
        }

        @Override
        public void windup(int t) {
            if (falls < 0) {
                Vec3 over = soon(4);
                boss.crawl(new Vec3(over.x, boss.middle().y + GlowPit.ROOF, over.z), 0.62);
                if (over.subtract(boss.position()).horizontalDistance() > 1.8 && t < 48) return;
                falls = t + 21;
                to = boss.floor(over);
                warn(to, 2.5 * size() + 0.3, 21 + 12);
                boss.say(SoundEvents.AXOLOTL_IDLE_AIR, 3F, 0.4F);
            } else if (t >= falls || t >= 69) boss.nextStage();
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                from = boss.position();
                boss.grip(AIR);
            }
            boss.held = true;
            boss.setDeltaMovement(Vec3.ZERO);
            double p = (t + 1) / 13.0;
            boss.entityData.set(HELD, Cling.toward(boss.entityData.get(HELD), new Vec3(0, 1, 0), 18));
            boss.setPos(Mth.lerp(p, from.x, to.x), Mth.lerp(p * p, from.y, to.y), Mth.lerp(p, from.z, to.z));
        }

        @Override
        public void recover(int t) {
            if (t != 0) return;
            boss.lands(to);
            for (LivingEntity e : near(to.add(0, 1, 0), 2.6 * size(), -1)) if (boss.strike(e, 12, away(e, 0.8, 0.5))) taints(e);
            boss.burst(net.minecraft.core.particles.ParticleTypes.ITEM_SLIME, to, 60, 1.2, 0.3);
            Field.ring(boss, to, 8, 14, glow, 5).touches(1, Halflife.this::taints);
            boss.say(SoundEvents.SLIME_BLOCK_BREAK, 3F, 0.4F);
            boss.shake(false);
        }

        @Override
        public void stop() {
            if (boss.grip() == AIR) boss.lands(boss.position());
        }
    };

    /** Across the ceiling, and it drips. */
    private final LairMove<Halflife> rain = new LairMove<>(this, "rain", 8, 84, 4, 10) {
        @Override
        public void active(int t) {
            slink();
            if (t % 6 != 0) return;
            Vec3 at = boss.floor(t % 12 == 0 ? soon(16) : boss.inside(prey().add((boss.random.nextDouble() - 0.5) * 10, 0, (boss.random.nextDouble() - 0.5) * 10), 1));
            warn(at, 1.1, 22);
            Shot.fire(boss, Shot.Kind.ACID, new Vec3(at.x, boss.middle().y + GlowPit.ROOF - 0.6, at.z), new Vec3(0, -0.02, 0), 5).lands((s, on) -> {
                if (on != null) taints(on);
                if (boss.random.nextInt(3) == 0) pool(s.position(), 1.1, 60);
            });
        }
    };

    /** Off the wall, through you, and onto the other wall. */
    private final LairMove<Halflife> cross = new LairMove<>(this, "cross", 24, 26, 2, 8) {
        private Vec3 from = Vec3.ZERO, by = Vec3.ZERO, to = Vec3.ZERO;

        @Override
        public void windup(int t) {
            boss.held = true;
            if (t != 2) return;
            from = boss.position();
            by = boss.floor(soon(6));
            Vec3 way = by.subtract(from).multiply(1, 0, 1).normalize(), m = boss.middle();
            Vec3 rel = by.subtract(m).multiply(1, 0, 1);
            double along = rel.dot(way), far = -along + Math.sqrt(Math.max(0, along * along - rel.lengthSqr() + GlowPit.WALL * GlowPit.WALL));
            to = rel.add(way.scale(far));
            warn(by, 2, 34);
            boss.say(SoundEvents.FROG_LONG_JUMP, 3F, 0.5F);
        }

        @Override
        public void active(int t) {
            if (t == 0) boss.grip(AIR);
            boss.held = true;
            boss.setDeltaMovement(Vec3.ZERO);
            double p = (t + 1) / 26.0, a = Math.atan2(to.z, to.x), high = 3;
            Vec3 end = wall(a, high), low = by.add(0, 0.5, 0), mid = low.scale(2).subtract(from.add(end).scale(0.5));          // a curve that touches the cross halfway
            Vec3 at = Pieces.curve(from, mid, end, p);
            boss.setPos(at.x, Math.max(boss.middle().y + 0.3, at.y), at.z);
            boss.entityData.set(HELD, Cling.toward(boss.entityData.get(HELD), p < 0.6 ? new Vec3(0, 1, 0) : new Vec3(-Math.cos(a), 0, -Math.sin(a)), 14));
            Vec3 own = Cling.back(boss.entityData.get(HELD), end.subtract(from));
            boss.turnTo(boss.position().add(own.multiply(1, 0, 1)), 16);
            for (LivingEntity e : boss.challengers()) if (boss.touches(e.getBoundingBox().inflate(0.2)) && boss.strike(e, 10, end.subtract(from).multiply(1, 0, 1).normalize().scale(0.9).add(0, 0.4, 0))) taints(e);
            if (t != 25) return;
            round = a;
            up = high;
            boss.grip(WALL);
            since = 0;
        }

        @Override
        public void stop() {
            if (boss.grip() == AIR) boss.lands(boss.inside(boss.position(), 1));
        }
    };

    /** It comes apart down the middle, and both of it run. */
    private final LairMove<Halflife> split = new LairMove<>(this, "split", 30, 10, 10, 10) {
        @Override
        public void start() {
            super.start();
            lets();
        }

        @Override
        public void windup(int t) {
            if (t % 6 == 0) boss.burst(new Mote(glow, 2.4F, 16), boss.body.now.back, 24, 0.8, 0.2);
            if (t == 2) boss.say(SoundEvents.SLIME_BLOCK_BREAK, 3F, 0.3F);
        }

        @Override
        public void active(int t) {
            if (t != 0) return;
            entityData.set(HALF, true);
            boss.burst(net.minecraft.core.particles.ParticleTypes.ITEM_SLIME, boss.position().add(0, 0.5, 0), 90, 1.2, 0.4);
            boss.say(SoundEvents.SLIME_DEATH, 4F, 0.4F);
            boss.shake(true);
        }
    };

    private final LairMove<Halflife> death = new LairMove<>(this, "death", 34, 60, 10, 0) {
        @Override
        public void windup(int t) {
            if (t == 0) lets();
            if (t % 8 == 0) {
                boss.say(SoundEvents.SLIME_BLOCK_STEP, 4F, 0.4F);
                boss.burst(net.minecraft.core.particles.ParticleTypes.ITEM_SLIME, boss.body.now.back, 24, 1, 0.15);
            }
            if (t == 4) boss.say(SoundEvents.AXOLOTL_DEATH, 4F, 0.3F);
        }

        @Override
        public void active(int t) {
            if (t == 0) Field.pool(boss, boss.floor(boss.position()), 4, 66, glow, 0);
            if (t % 7 == 0) boss.burst(new Mote(glow, 2.4F, 16), boss.position().add(0, 0.4, 0), 14, 0.8, 0.1);
        }

        @Override
        public void recover(int t) {
            if (t != 8) return;
            boss.burst(new Mote(glow, 2.6F, 24), boss.position().add(0, 0.6, 0), 140, 0.8, 0.5);
            boss.say(SoundEvents.SLIME_DEATH, 5F, 0.3F);
            boss.end();
        }
    };

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(HALF, false);
        entityData.define(HELD, new Quaternionf());
        entityData.define(GRIP, FLOOR);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(HALF, phaseIndex() == 2);
        setNoGravity(false);
        noPhysics = false;
    }

    static Halflife lay(net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.core.BlockPos home) {
        return lay(ForlornFossil.HALFLIFE.get(), level, home);
    }
}
