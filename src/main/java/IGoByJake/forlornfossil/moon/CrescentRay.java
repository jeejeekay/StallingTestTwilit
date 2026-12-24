package IGoByJake.forlornfossil.moon;

import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.boss.Act;
import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.boss.BossPart;
import IGoByJake.forlornfossil.boss.BossPhase;
import IGoByJake.forlornfossil.boss.LairMove;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.boss.Quarry;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.entity.Mote;
import IGoByJake.forlornfossil.entity.Pack;
import IGoByJake.forlornfossil.entity.Shot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The Crescent Ray: what a phantom becomes if it lives long enough. As dark as the sky, with the light of the moon along the edge of
 * its wings; and like the moon it changes. How much of it is lit is what it is about to do:
 * <ul>
 * <li><b>crescent</b>: quick. Dives, and throws the light off its wings, flat or on edge, or in two halves that come round again;</li>
 * <li><b>half</b>: one wing lit. What is on that side of it is in trouble: half the room at a time, or a cut right across it;</li>
 * <li><b>full</b>: it closes its wings and is a moon, falls on you and rolls after you. On a standing stone it breaks open;</li>
 * <li><b>eclipse</b>, later on: what little light there is burns, and the one safe place is its shadow;</li>
 * <li><b>new</b>: there is nothing to be seen of it but two eyes, and those too late. It comes from behind, and calls its young: phantoms.</li>
 * </ul>
 * And it still cannot bear cats.
 */
public class CrescentRay extends Quarry {
    private static final EntityDataAccessor<Integer> MOON = SynchedEntityData.defineId(CrescentRay.class, EntityDataSerializers.INT);
    public static final double ARENA = 17;
    /** How wide its shadow is, at first and in the end. */
    public static final double SHADOW = 4.4;
    private static final String YOUNG = "forlornfossil.young";
    /** From the bottom of its box to its middle. */
    private static final double MIDDLE = 0.8;

    public final RayBody body = new RayBody();
    private final RayBody.Frame frame = new RayBody.Frame();
    private int left = 2, fed;
    private Vec3 rolledO = Vec3.ZERO;

    public CrescentRay(EntityType<? extends CrescentRay> type, Level level) {
        super(type, level, 0xCFE2FF);
        barColour(BossEvent.BossBarColor.BLUE);
    }

    public static AttributeSupplier.Builder attributes() {
        return PhasedBoss.attributes().add(Attributes.MAX_HEALTH, 400).add(Attributes.ARMOR, 2);
    }

    // ------------------------------------------------------------------ body

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(MOON, RayBody.CRESCENT);
    }

    public final int moon() {
        return entityData.get(MOON);
    }

    public final void moon(int to) {
        entityData.set(MOON, to);
    }

    public final Vec3 centre() {
        return position().add(0, MIDDLE, 0);
    }

    @Override
    protected BossPart[] createParts() {
        return new BossPart[]{new BossPart(this, 2.0F, 1.1F), new BossPart(this, 2.0F, 1.1F), new BossPart(this, 1.8F, 0.9F), new BossPart(this, 1.8F, 0.9F), new BossPart(this, 1.2F, 1.0F), new BossPart(this, 1.2F, 0.8F)};
    }

    @Override
    protected void placeParts(BossPart[] parts) {
        if (!body.ready()) return;
        for (int s = 0; s < 2; s++) {
            Vec3 half = body.half(s), tip = body.tip(s);
            parts[s].middle(half);
            parts[2 + s].middle(half.lerp(tip, 0.62));
        }
        parts[4].middle(body.now.trunk().add(body.now.way.scale(1.7)));
        parts[5].middle(body.now.tail[3]);
    }

    /** Is it a ball just now? */
    public final boolean ball() {
        return asleep() || body.now.wrap > 0.75;
    }

    @Override
    protected void live(String move, int stage, double t, double n) {
        Vec3 by = position().subtract(rolledO).multiply(1, 0, 1);
        rolledO = position();
        if (move.equals("boulder") && stage == 1 && by.length() < 3) body.rolls(by.length() / RayBody.BALL);
        body.pose(move, stage, t, n, asleep(), moon(), side(), tickCount);
        body.tick(centre(), getYRot());
        if (!level().isClientSide || asleep()) return;
        if (move.equals("eclipse") && stage == 1) corona(t);
        else if (moon() != RayBody.NEW && random.nextInt(2) == 0) {            // light comes off the edge of its wings
            int s = moon() == RayBody.HALF ? side() > 0 ? 0 : 1 : random.nextInt(2);
            Vec3 at = body.tip(s);
            level().addParticle(new Mote(moon() == RayBody.ECLIPSE ? 0xFFD08A : 0xEAF2FF, 1.5F, 18), at.x, at.y, at.z, 0, -0.01, 0);
        }
    }

    /** Client: the edge of its shadow, and what comes down outside of it. */
    private void corona(double t) {
        double r = shadow(t), y = below() + 0.15;
        for (int i = 0; i < 26; i++) {
            double a = random.nextDouble() * Math.PI * 2;
            level().addParticle(new Mote(i % 3 == 0 ? 0xFFF4D8 : 0xFFB84A, 2.2F, 9), true, getX() + Math.cos(a) * r, y + random.nextDouble() * 0.3, getZ() + Math.sin(a) * r, -Math.sin(a) * 0.05, 0.05, Math.cos(a) * 0.05);
        }
        if (t < GRACE) return;
        for (int i = 0; i < 34; i++) {
            double a = random.nextDouble() * Math.PI * 2, d = 1.4 * ARENA * Math.sqrt(random.nextDouble()), x = getX() + Math.cos(a) * d, z = getZ() + Math.sin(a) * d;
            if (Math.hypot(x - getX(), z - getZ()) < r + 0.3) continue;
            level().addParticle(new Mote(0xFFC860, 1.8F, 12), true, x, y + 3.5, z, 0, -0.32, 0);
            if (i % 5 == 0) level().addParticle(ParticleTypes.SMALL_FLAME, x, y, z, 0, 0.02, 0);
        }
    }

    /** Client: the floor under it; it has not been told where it lives. */
    private double below() {
        BlockPos.MutableBlockPos p = blockPosition().mutable();
        for (int i = 0; i < 16; i++, p.move(0, -1, 0)) if (!level().getBlockState(p).getCollisionShape(level(), p).isEmpty()) return p.getY() + 1;
        return getY() - 7;
    }

    private static final int GRACE = 26;

    /** How far its shadow reaches, so long into the eclipse. */
    private double shadow(double t) {
        return SHADOW - 1.1 * Mth.clamp(t / 150, 0, 1);
    }

    @Override
    public void draw(float partial, float age, Pieces.Sink out) {
        if (!body.ready()) return;
        frame.between(body.before, body.now, partial);
        RayBody.place(frame, age, out);
    }

    @Override
    @Nullable
    public Vec3 dizzy() {
        return body.ready() && doing("daze") && stage() == BossMove.Stage.ACTIVE ? body.now.trunk().add(body.now.way.scale(1.4)).add(0, 1.3, 0) : null;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(12);
    }

    @Override
    protected int turnWeight() {
        return 4;
    }

    @Override
    protected double arena() {
        return ARENA;
    }

    @Override
    protected double wakesAt() {
        return 7;
    }

    @Override
    protected boolean flanked() {
        return getY() < middle().y + 3;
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
    protected void roused() {
        moon(RayBody.CRESCENT);
        left = 2;
        aloft(true);
    }

    @Override
    protected Vec3 bed() {
        return middle().add(0, RayBody.BALL - MIDDLE - 0.35, 0);
    }

    @Override
    protected void settled() {
        moon(RayBody.CRESCENT);
        setNoGravity(true);
        noPhysics = true;
    }

    // ------------------------------------------------------------------ ticking

    @Override
    protected void customServerAiStep() {
        if (asleep()) {
            setNoGravity(true);
            noPhysics = true;
        }
        super.customServerAiStep();
        if (isRemoved()) return;
        if (!asleep() && !aloft()) aloft(true);
        if (asleep()) {
            setDeltaMovement(Vec3.ZERO);
            return;
        }
        for (Mob m : young()) if (m.getTarget() == null || !m.getTarget().isAlive()) m.setTarget(nearest());
    }

    /** Its place is given to it: nothing else moves it this tick. */
    private void puts(Vec3 centre) {
        held = true;
        setDeltaMovement(Vec3.ZERO);
        setPos(centre.x, centre.y - MIDDLE, centre.z);
        wind(Vec3.ZERO);
    }

    private Vec3 over(Vec3 at, double high) {
        return new Vec3(at.x, middle().y + high - MIDDLE, at.z);
    }

    // ------------------------------------------------------------------ its young

    public List<Mob> young() {
        return level().getEntitiesOfClass(Mob.class, room(), m -> m.getTags().contains(YOUNG));
    }

    /** Is there a cat with this one? Nothing that was ever a phantom goes near one. */
    private boolean cat(LivingEntity e) {
        return e != null && !level().getEntitiesOfClass(net.minecraft.world.entity.animal.Animal.class, e.getBoundingBox().inflate(6), a -> a instanceof Cat || a instanceof Ocelot).isEmpty();
    }

    /** Veers off with a hiss. True if it had to. */
    private boolean shies() {
        if (!cat(nearest())) return false;
        say(SoundEvents.CAT_HISS, 4F, 0.5F);
        say(SoundEvents.PHANTOM_HURT, 4F, 0.6F);
        burst(ParticleTypes.POOF, centre(), 20, 1, 0.1);
        wind(prey().subtract(position()).multiply(-1, 0, -1).normalize().scale(0.6).add(0, 0.6, 0));
        return true;
    }

    @Override
    protected void clear() {
        super.clear();
        young().forEach(Mob::discard);
    }

    // ------------------------------------------------------------------ being hurt

    @Override
    protected float suffers(DamageSource source, float amount, @Nullable Vec3 from) {
        if (doing("wake") && stage() == BossMove.Stage.WINDUP) return 0;
        if (doing("daze")) return amount * 1.5F;
        if (ball()) {                                              // stone, all round
            if (shot(source)) return glances(source, centre());
            burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CALCITE.defaultBlockState()), from == null ? centre() : centre().lerp(from, 0.6), 10, 0.3, 0.1);
            return amount * 0.35F;
        }
        if (doing("hunt") && stage() == BossMove.Stage.WINDUP && stageTicks() >= SEEN && shot(source)) {
            burst(new Mote(0xC9FF6A, 3F, 10), body.now.trunk(), 20, 0.5, 0.3);        // right between the eyes, before it set off
            say(SoundEvents.PHANTOM_HURT, 4F, 0.5F);
            endMove();
            return amount * 2;
        }
        return amount;
    }

    // ------------------------------------------------------------------ the fight

    @Override
    protected List<BossPhase<?>> createPhases() {
        return List.of(new Act<>(this, "rises", 0.67, this::choose, this::soars, () -> { }), new Act<>(this, "stands", 0.34, this::choose, this::soars, () -> { }), new Act<>(this, "sets", -1, this::choose, this::soars, () -> { }));
    }

    private int act() {
        return phaseIndex();
    }

    /** Round you, never very high: it can be shot at any time, and struck when it comes down. */
    private void soars() {
        circle(prey(), 8.5, 4.2, 0.42 + 0.05 * act(), 7, null);
    }

    /** The next moon after this one. The eclipse comes only later, out of a full one. */
    private int next() {
        return switch (moon()) {
            case RayBody.CRESCENT -> RayBody.HALF;
            case RayBody.HALF -> RayBody.FULL;
            case RayBody.FULL -> act() > 0 ? RayBody.ECLIPSE : RayBody.NEW;
            case RayBody.ECLIPSE -> RayBody.NEW;
            default -> RayBody.CRESCENT;
        };
    }

    private BossMove<?> choose() {
        if (left <= 0) return wax;
        left--;
        switch (moon()) {
            case RayBody.CRESCENT -> {
                may(swoop, 2);
                may(slices, 3);
                may(loop, 3);
            }
            case RayBody.HALF -> {
                may(halves, 3);
                may(scythe, 3);
            }
            case RayBody.FULL -> may(boulder, 3);
            case RayBody.ECLIPSE -> may(eclipse, 3);
            default -> {
                may(hunt, 3);
                may(brood, young().isEmpty() && !cat(nearest()) ? 3 : 0);
            }
        }
        BossMove<?> m = pick();
        return m == null ? wax : m;
    }

    @Override
    @Nullable
    protected BossMove<?> makesRoom() {
        return asleep() || ball() || getY() > middle().y + 5 ? null : buffet;
    }

    private void shine(Vec3 at, int much, double wide) {
        burst(new Mote(moon() == RayBody.ECLIPSE ? 0xFFD08A : 0xEAF2FF, 2.6F, 12), at, much, wide, 0.12);
    }

    private final LairMove<CrescentRay> wake = new LairMove<>(this, "wake", 26, 44, 10, 6) {
        @Override
        public void windup(int t) {
            puts(boss.middle().add(0, RayBody.BALL - 0.35 + 0.01 * t, 0));
            if (t % 6 == 0) boss.say(SoundEvents.CALCITE_BREAK, 3F, 0.5F);
            if (t > 14 && t % 3 == 0) boss.burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CALCITE.defaultBlockState()), boss.centre(), 14, 1.2, 0.1);
        }

        @Override
        public void active(int t) {
            if (t == 2) {
                boss.say(SoundEvents.PHANTOM_FLAP, 5F, 0.4F);
                boss.shine(boss.centre(), 60, 1.4);
                boss.shake(false);
            }
            puts(boss.centre().add(0, t < 30 ? 0.17 : 0.02, 0));
            boss.turnTo(boss.prey(), 6);
            if (t == 24) {
                boss.say(SoundEvents.PHANTOM_AMBIENT, 6F, 0.3F);
                boss.say(SoundEvents.PHANTOM_BITE, 5F, 0.4F);
                boss.shake(true);
            }
        }
    };

    /** The moon changes. */
    private final LairMove<CrescentRay> wax = new LairMove<>(this, "wax", 9, 13, 5, 3) {
        @Override
        public void windup(int t) {
            boss.hover(over(boss.position(), 4.6));
            if (t == 2) boss.say(SoundEvents.PHANTOM_FLAP, 4F, 0.5F);
        }

        @Override
        public void active(int t) {
            boss.hover(over(boss.position(), 5));
            if (t != 0) return;
            boss.moon(next());
            left = switch (boss.moon()) {
                case RayBody.FULL, RayBody.ECLIPSE -> 1;
                case RayBody.NEW -> 1 + Math.min(1, act());
                default -> 2;
            };
            if (boss.moon() == RayBody.HALF) boss.side(boss.random.nextBoolean() ? 1 : -1);
            boss.say(SoundEvents.AMETHYST_BLOCK_RESONATE, 5F, new float[]{0.5F, 0.8F, 1F, 1.3F, 0.65F}[boss.moon()]);
            boss.say(SoundEvents.BEACON_POWER_SELECT, 2F, 0.6F);
            if (boss.moon() != RayBody.NEW) boss.shine(boss.centre(), 50, 1.6);
        }
    };

    // ---- diving at people

    /** From wherever it is, down through where you stand, and up again behind you. */
    private abstract class Dive extends LairMove<CrescentRay> {
        protected Vec3 from = Vec3.ZERO, way = Vec3.ZERO;
        protected final Set<LivingEntity> hit = new HashSet<>();
        private final float hurts;

        Dive(String id, int windup, int rest, float hurts) {
            super(CrescentRay.this, id, windup, 22, 9, rest);
            this.hurts = hurts;
        }

        @Override
        public void start() {
            super.start();
            hit.clear();
        }

        /** It is off that way, in so many ticks. */
        protected void sets(int ticks) {
            from = boss.position();
            Vec3 d = boss.ahead(ticks + 6).subtract(from).multiply(1, 0, 1);
            way = d.lengthSqr() < 0.1 ? boss.forward() : d.normalize();
            Vec3 a = boss.inside(from, 0.5), b = boss.inside(from.add(way.scale(d.length() + 9)), 0.5);
            lane(a, b, 3.6, ticks, 1.15);
        }

        @Override
        public void active(int t) {
            if (t == 0) boss.say(SoundEvents.PHANTOM_SWOOP, 5F, 0.5F);
            Vec3 e = from.add(way.scale((t + 1) * 1.15));
            double low = boss.middle().y + 1.35 - MIDDLE, down = Mth.clamp((t + 1) / 6.0, 0, 1), up = Mth.clamp((t - 13) / 9.0, 0, 1);
            boss.held = true;
            boss.setDeltaMovement(Vec3.ZERO);
            Vec3 in = boss.inside(e, -2);
            boss.setPos(in.x, Mth.lerp(up * up, Mth.lerp(down * (2 - down), from.y, low), low + 4), in.z);
            boss.wind(way.scale(0.5));
            boss.turnTo(boss.position().add(way.scale(9)), 30);
            for (LivingEntity f : at(boss.centre().add(way.scale(0.8)), 2.1)) if (hit.add(f)) {
                boss.say(SoundEvents.PHANTOM_BITE, 3F, 0.5F);
                if (boss.strike(f, hurts, way.scale(1.1).add(0, 0.5, 0))) boss.shine(f.position().add(0, 1, 0), 14, 0.4);
            }
        }

        @Override
        public void recover(int t) {
            boss.wing(boss.position().add(way.scale(6)).add(0, 1, 0), 0.5, 8, null);
        }
    }

    private final Dive swoop = new Dive("swoop", 17, 5, 9) {
        private int more;

        @Override
        public void start() {
            super.start();
            if (!boss.lastMove().equals("swoop") || more <= 0) more = 1 + act();
        }

        @Override
        public void windup(int t) {
            if (t == 0 && boss.shies()) {
                boss.endMove();
                return;
            }
            if (t < 5) boss.wing(boss.position().add(boss.position().subtract(boss.prey()).multiply(1, 0, 1).normalize().scale(4)).add(0, 0.6, 0), 0.4, 14, boss.prey());
            else boss.hover(boss.position().add(0, 0.05, 0));
            if (t == 5) sets(12);
            if (t == 6) boss.say(SoundEvents.PHANTOM_AMBIENT, 4F, 0.6F);
            boss.turnTo(t < 5 ? boss.prey() : boss.position().add(way.scale(9)), 16);
        }

        @Override
        public void recover(int t) {
            super.recover(t);
            if (t == 3 && --more > 0) boss.startMove(this);
        }
    };

    /** When its eyes open. */
    private static final int SEEN = 30;

    /** Nothing to be seen; then two eyes, behind you, and a cry. An arrow between them there, and it does not come. */
    private final Dive hunt = new Dive("hunt", 46, 6, 12) {
        @Override
        public void windup(int t) {
            LivingEntity e = boss.nearest();
            Vec3 look = e == null ? boss.forward() : e.getViewVector(1).multiply(1, 0, 1), behind = look.lengthSqr() < 0.01 ? boss.forward() : look.normalize().scale(-1);
            if (t < SEEN) {
                boss.wing(over(boss.inside(boss.prey().add(behind.scale(12)), 1), 4.4), 1.0, 26, null);
                if (t % 9 == 0) boss.level().playSound(null, boss.blockPosition(), SoundEvents.PHANTOM_FLAP, boss.getSoundSource(), 1.6F, 0.5F);
                return;
            }
            if (t == SEEN) {
                if (boss.shies()) {
                    boss.endMove();
                    return;
                }
                sets(16);
                boss.say(SoundEvents.PHANTOM_AMBIENT, 6F, 0.4F);
                boss.burst(new Mote(0xC9FF6A, 3F, 12), boss.centre().add(way.scale(1.7)), 12, 0.35, 0.02);
            }
            boss.hover(from);
            boss.turnTo(boss.position().add(way.scale(9)), 30);
        }
    };

    private final LairMove<CrescentRay> brood = new LairMove<>(this, "brood", 14, 16, 8, 6) {
        @Override
        public void windup(int t) {
            boss.hover(over(boss.position(), 5.5));
            if (t == 6) boss.say(SoundEvents.PHANTOM_AMBIENT, 6F, 0.3F);
        }

        @Override
        public void active(int t) {
            boss.hover(over(boss.position(), 5.5));
            if (t % 5 != 0 || t / 5 >= 2 + act() / 2 || !(boss.level() instanceof net.minecraft.server.level.ServerLevel l)) return;
            Mob m = Pack.creature("minecraft:phantom", l);
            if (m == null) return;
            Vec3 at = boss.body.now.tail[6];
            m.moveTo(at.x, at.y, at.z, boss.getYRot() + 180, 0);
            m.addTag(YOUNG);
            m.setPersistenceRequired();
            m.setTarget(boss.nearest());
            l.addFreshEntity(m);
            boss.burst(new Mote(0x2A3266, 3F, 16), at, 24, 0.5, 0.08);
            boss.say(SoundEvents.PHANTOM_FLAP, 3F, 1.2F);
        }
    };

    // ---- the light off its wings

    /** One with every beat: flat, over which you jump, and on edge, past which you step. A stone stops them. */
    private final LairMove<CrescentRay> slices = new LairMove<>(this, "slices", 13, 48, 6, 5) {
        private Vec3 way = Vec3.ZERO, from = Vec3.ZERO;

        @Override
        public void windup(int t) {
            keeps();
        }

        private void keeps() {
            Vec3 out = boss.position().subtract(boss.prey()).multiply(1, 0, 1);
            out = out.lengthSqr() < 0.1 ? boss.forward().scale(-1) : out.normalize();
            boss.wing(over(boss.inside(boss.prey().add(out.scale(10)), 1), 2.6), 0.45, 14, boss.prey());
            boss.turnTo(boss.prey(), 12);
        }

        @Override
        public void active(int t) {
            keeps();
            int beat = t % 12, k = t / 12;
            if (k >= 3 + Math.min(1, act())) {
                boss.nextStage();
                return;
            }
            boolean edge = k % 2 == 1;
            if (beat == 0) {
                Vec3 d = boss.ahead(14).subtract(boss.position()).multiply(1, 0, 1);
                way = d.lengthSqr() < 0.1 ? boss.forward() : d.normalize();
                from = new Vec3(boss.getX(), boss.middle().y, boss.getZ()).add(way.scale(1.5));
                for (int i = edge && act() > 0 ? -1 : 0; i <= (edge && act() > 0 ? 1 : 0); i++) {
                    Vec3 w = way.yRot(i * 0.4F);
                    lane(from, from.add(w.scale(17)), edge ? 1.3 : 5.4, 8, 0.85);
                }
            }
            if (beat != 8) return;
            for (int i = edge && act() > 0 ? -1 : 0; i <= (edge && act() > 0 ? 1 : 0); i++) {
                Shot s = Shot.fire(boss, Shot.Kind.SLICE, from.add(0, edge ? 1.6 : 0.55, 0), way.yRot(i * 0.4F).scale(0.85), 8).pierces().lives(26);
                if (edge) s.upright();
            }
            boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 4F, 0.5F);
            boss.say(SoundEvents.AMETHYST_BLOCK_CHIME, 4F, edge ? 1.3F : 0.8F);
            boss.shine(from.add(0, 1, 0), 16, 0.8);
        }
    };

    /** Two at once, one off each wing: they go round in two great circles and come back from behind. */
    private final LairMove<CrescentRay> loop = new LairMove<>(this, "loop", 17, 10, 8, 14) {
        @Override
        public void windup(int t) {
            boss.wing(over(boss.inside(boss.prey().add(boss.position().subtract(boss.prey()).multiply(1, 0, 1).normalize().scale(8.5)), 1), 2.4), 0.4, 14, boss.prey());
            boss.turnTo(boss.prey(), 14);
            if (t % 4 == 0) boss.shine(boss.body.tip(t / 4 % 2), 8, 0.3);
            if (t == 3) boss.say(SoundEvents.AMETHYST_BLOCK_RESONATE, 4F, 1.2F);
        }

        @Override
        public void active(int t) {
            boss.hover(over(boss.position(), 2.8));
            if (t != 2) return;
            Vec3 at = new Vec3(boss.getX(), boss.middle().y + 0.55, boss.getZ()), d = boss.ahead(10).subtract(at).multiply(1, 0, 1);
            double far = Mth.clamp(d.length(), 6, 13), speed = 0.7 + 0.06 * act(), bend = 2 * speed / far;       // the circles meet where you stand
            for (int s = -1; s <= 1; s += 2) Shot.fire(boss, Shot.Kind.SLICE, at, d.normalize().yRot((float) (-s * Math.PI / 2)).scale(speed), 8).pierces().big(0.8F).curves(s * bend).lives((int) (Math.PI * 2 / bend * (1 + 0.5 * act())));
            boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 5F, 0.4F);
            boss.shine(at, 30, 1);
        }
    };

    // ---- half and half

    /** The lit half of the room, and then the other. Be on the dark side. */
    private final LairMove<CrescentRay> halves = new LairMove<>(this, "halves", 20, 24 * 4, 8, 6) {
        private Vec3 way = Vec3.ZERO;
        private int beats;

        @Override
        public void start() {
            super.start();
            beats = 2 + act();
            Vec3 d = boss.prey().subtract(boss.middle()).multiply(1, 0, 1);
            way = d.lengthSqr() < 1 ? boss.forward() : d.normalize();
        }

        /** Its lit wing over the half that is meant. */
        private void hangs(int t) {
            boss.wing(over(boss.middle(), 4.4), 0.7, 40, null);
            boss.turnTo(boss.position().add(way.yRot((float) (-boss.side() * Math.PI / 2)).scale(9)), 26);
        }

        @Override
        public void windup(int t) {
            hangs(t);
            if (t == 2) boss.say(SoundEvents.PHANTOM_AMBIENT, 5F, 0.5F);
        }

        @Override
        public void active(int t) {
            int beat = t % 24, k = t / 24;
            if (k >= beats) {
                boss.nextStage();
                return;
            }
            if (beat == 0) {
                if (k > 0) way = k % 2 == 1 ? way.scale(-1) : way.yRot((float) (Math.PI / 2));
                fan(boss.middle(), way, 90, ARENA, 19);
                boss.say(SoundEvents.AMETHYST_BLOCK_RESONATE, 5F, 0.7F + 0.15F * k);
            }
            hangs(t);
            if (beat != 19) return;
            boss.say(SoundEvents.PHANTOM_FLAP, 6F, 0.4F);
            boss.say(SoundEvents.GENERIC_EXPLODE, 2F, 1.4F);
            boss.shake(false);
            for (int i = 0; i < 46; i++) {
                double a = Math.atan2(way.z, way.x) + (boss.random.nextDouble() - 0.5) * Math.PI, r = ARENA * Math.sqrt(boss.random.nextDouble());
                boss.burst(new Mote(0xEAF2FF, 3F, 14), boss.middle().add(Math.cos(a) * r, 0.6, Math.sin(a) * r), 5, 0.4, 0.1);
            }
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(boss.middle());
                if (d.x * way.x + d.z * way.z < 0.3 || d.y > 3) continue;
                boss.strike(e, 10, way.scale(0.5).add(0, 0.6, 0));
            }
        }
    };

    /** On edge, the lit wing down: a cut from one side of the room to the other, through you. */
    private final LairMove<CrescentRay> scythe = new LairMove<>(this, "scythe", 24, 26, 9, 5) {
        private static final double FAST = 1.25;
        private Vec3 a = Vec3.ZERO, way = Vec3.ZERO;
        private final Set<LivingEntity> cut = new HashSet<>();
        private int more;

        @Override
        public void start() {
            super.start();
            cut.clear();
            if (!boss.lastMove().equals("scythe") || more <= 0) more = 1 + act();
        }

        @Override
        public void windup(int t) {
            if (t < 10) {
                Vec3 out = boss.position().subtract(boss.prey()).multiply(1, 0, 1);
                a = over(boss.middle().add((out.lengthSqr() < 0.1 ? boss.forward() : out.normalize()).scale(ARENA - 1)), 5.6);
                boss.wing(a, 1.3, 26, null);
                return;
            }
            if (t == 10) {
                a = boss.position();
                Vec3 d = boss.ahead(20).subtract(a).multiply(1, 0, 1);
                way = d.lengthSqr() < 0.1 ? boss.forward() : d.normalize();
                lane(a, boss.inside(a.add(way.scale(30)), 0), 2.6, 14, FAST);
                boss.say(SoundEvents.PHANTOM_AMBIENT, 5F, 0.7F);
            }
            a = new Vec3(a.x, Mth.lerp(0.25, a.y, boss.middle().y + 5.6 - MIDDLE), a.z);
            puts(a.add(0, MIDDLE, 0));
            boss.turnTo(a.add(way.scale(9)), 30);
        }

        @Override
        public void active(int t) {
            Vec3 on = a.add(way.scale((t + 1) * FAST));
            puts(on.add(0, MIDDLE, 0));
            if (t == 0) boss.say(SoundEvents.PHANTOM_SWOOP, 6F, 0.4F);
            Vec3 low = boss.floor(on);
            boss.burst(boss.soil(), low, 12, 0.3, 0.2);
            boss.shine(low.add(0, 0.5, 0), 8, 0.3);
            Vec3 l = new Vec3(way.z, 0, -way.x);
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(on);
                double off = d.x * l.x + d.z * l.z;
                if (Math.abs(off) > 1.2 + e.getBbWidth() / 2 || Math.abs(d.x * way.x + d.z * way.z) > 1.6 || !cut.add(e)) continue;
                boss.strike(e, 11, l.scale(off >= 0 ? 0.9 : -0.9).add(0, 0.5, 0));
            }
            if (on.subtract(boss.middle()).horizontalDistance() > ARENA && on.subtract(boss.middle()).dot(way) > 0) boss.nextStage();
        }

        @Override
        public void recover(int t) {
            if (t == 0) boss.wind(way.scale(0.8));
            boss.wing(over(boss.position().add(way.scale(3)), 6), 0.7, 10, null);
            if (t == 3 && --more > 0) boss.startMove(this);
        }
    };

    // ---- the full moon

    /** Closes its wings, drops on you, and rolls. It cannot turn well: get a stone between you and it. */
    private final LairMove<CrescentRay> boulder = new LairMove<>(this, "boulder", 28, 150, 14, 8) {
        private Vec3 to = Vec3.ZERO, goes = Vec3.ZERO, from = Vec3.ZERO;
        /** Since when it has been doing what it is doing; how often it still comes down; and whether it is on the ground. */
        private int since, falls;
        private boolean down;
        private static final int UP = 24;

        @Override
        public void start() {
            super.start();
            down = false;
            since = 0;
            falls = act();
        }

        @Override
        public void windup(int t) {
            if (t < 16) {
                boss.wing(over(boss.prey(), 9), 1.0, 30, null);
                if (t == 8) boss.say(SoundEvents.CALCITE_PLACE, 5F, 0.4F);
                return;
            }
            if (t == 16) drops(boss.ahead(8), 18);
            puts(boss.centre().lerp(new Vec3(to.x, boss.middle().y + 9, to.z), 0.4));
        }

        /** Over this spot, and down on it in so many ticks. */
        private void drops(Vec3 on, int ticks) {
            to = boss.floor(boss.inside(on, 2.5));
            warn(to, 2.9, ticks);
        }

        private void lands(int t) {
            puts(new Vec3(to.x, boss.middle().y + RayBody.BALL, to.z));
            down = true;
            since = t;
            goes = Vec3.ZERO;
            for (LivingEntity e : near(to.add(0, 1.2, 0), 2.9, -1)) boss.strike(e, 13, e.position().subtract(to).multiply(1, 0, 1).normalize().add(0, 0.5, 0));
            boss.quake(to, 9, 5);
            boss.shake(true);
            boss.say(SoundEvents.CALCITE_BREAK, 5F, 0.4F);
        }

        @Override
        public void active(int t) {
            double rest = boss.middle().y + RayBody.BALL;
            Vec3 c = boss.centre();
            if (t == 0) from = new Vec3(c.x, 0, c.z);
            if (!down && since < 0) {                              // over in an arc, and once more on you
                double p = (t + since) / (double) UP;
                if (p >= 1) lands(t);
                else puts(new Vec3(Mth.lerp(p, from.x, to.x), rest + 26 * p * (1 - p), Mth.lerp(p, from.z, to.z)));
                return;
            }
            if (!down) {                                           // the first time, straight down
                double y = c.y - 0.5 - 0.42 * t;
                if (y <= rest) lands(t);
                else puts(new Vec3(Mth.lerp(0.5, c.x, to.x), y, Mth.lerp(0.5, c.z, to.z)));
                return;
            }
            if (falls > 0) {
                puts(c);
                if (t < since + 5) return;
                falls--;
                from = c;
                drops(boss.ahead(20), UP);
                down = false;
                since = -t;
                return;
            }
            rolls(t, t - since, rest);
        }

        private void rolls(int t, int since, double rest) {
            if (since < 8) {
                puts(boss.centre());
                boss.turnTo(boss.prey(), 24);
                goes = boss.forward().scale(0.05);
                return;
            }
            Vec3 d = boss.prey().subtract(boss.position()).multiply(1, 0, 1), want = d.lengthSqr() < 0.1 ? boss.forward() : d.normalize(), now = goes.normalize();
            double fast = Math.min(0.66 + 0.05 * act(), goes.length() + 0.028), off = Math.acos(Mth.clamp(now.dot(want), -1, 1)), most = Math.toRadians(3.4);
            goes = (off <= most ? want : now.yRot((float) ((now.x * want.z - now.z * want.x > 0 ? -1 : 1) * most))).scale(fast);
            Vec3 c = new Vec3(boss.getX(), rest, boss.getZ()).add(goes);
            if (boss.inside(c, 1.5).subtract(c).horizontalDistance() > 0.05) {       // along the edge of the room, not out of it
                Vec3 in = boss.inside(c, 1.5);
                goes = new Vec3(in.x - boss.getX(), 0, in.z - boss.getZ());
                if (goes.length() < 0.1) goes = boss.middle().subtract(boss.position()).multiply(1, 0, 1).normalize().scale(0.1);
                c = new Vec3(in.x, rest, in.z);
            }
            puts(c);
            boss.turnTo(boss.position().add(goes.scale(20)), 30);
            if (t % 3 == 0) boss.burst(boss.soil(), boss.floor(c), 10, 0.8, 0.1);
            if (t % 7 == 0) {
                boss.say(SoundEvents.CALCITE_STEP, 5F, 0.4F);
                boss.shake(false);
            }
            for (LivingEntity e : at(c, RayBody.BALL + 0.1)) if (e.invulnerableTime <= 0 || e.invulnerableTime < 11) boss.strike(e, 11, goes.normalize().scale(1.2).add(0, 0.5, 0));
            if (goes.length() > 0.24 && smashes(c.add(goes.normalize().scale(RayBody.BALL)))) {
                boss.startMove(daze);
                return;
            }
            if (since > 104) boss.nextStage();
        }

        @Override
        public void recover(int t) {
            boss.wing(over(boss.position(), 5), 0.5, 10, boss.prey());
        }
    };

    /** Is there a stone here? Then there was one. */
    private boolean smashes(Vec3 at) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        boolean any = false;
        int y0 = Mth.floor(middle().y);
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (level().getBlockState(p.set(Mth.floor(at.x) + x, y0 + 2, Mth.floor(at.z) + z)).isSolid()) any = true;
        if (!any) return false;
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) for (int y = 0; y < 8; y++) {
            BlockState s = level().getBlockState(p.set(Mth.floor(at.x) + x, y0 + y, Mth.floor(at.z) + z));
            if (s.isAir() || !QuietMare.breaks(s)) continue;
            if (y % 2 == 0) burst(new BlockParticleOption(ParticleTypes.BLOCK, s), Vec3.atCenterOf(p), 12, 0.4, 0.2);
            mess.quiet(level(), p.immutable(), Blocks.AIR.defaultBlockState());
        }
        say(SoundEvents.GENERIC_EXPLODE, 4F, 0.6F);
        say(SoundEvents.CALCITE_BREAK, 5F, 0.4F);
        shake(true);
        return true;
    }

    private final LairMove<CrescentRay> daze = new LairMove<>(this, "daze", 9, STUN - 20, 14, 6) {
        @Override
        public void start() {
            super.start();
            boss.side(boss.random.nextBoolean() ? 1 : -1);
            boss.say(SoundEvents.PHANTOM_HURT, 6F, 0.4F);
            boss.shine(boss.centre(), 60, 1.6);
        }

        private void lies() {
            Vec3 c = boss.centre();
            puts(new Vec3(c.x, Mth.lerp(0.3, c.y, boss.middle().y + 0.85), c.z));
        }

        @Override
        public void windup(int t) {
            lies();
        }

        @Override
        public void active(int t) {
            lies();
            if (t > 12 && boss.comesRound()) boss.nextStage();
        }

        @Override
        public void recover(int t) {
            if (t == 0) {
                boss.say(SoundEvents.PHANTOM_FLAP, 5F, 0.4F);
                left = 0;                                          // that was the full moon
            }
            boss.wing(over(boss.position(), 5), 0.5, 10, boss.prey());
        }
    };

    // ---- and what comes between

    /** It gets in front of the sun. Everywhere but in its shadow the light burns; and the shadow goes where it goes. */
    private final LairMove<CrescentRay> eclipse = new LairMove<>(this, "eclipse", 32, 170, 10, 10) {
        private Vec3 to = Vec3.ZERO;

        @Override
        public void start() {
            super.start();
            to = boss.middle();
        }

        @Override
        public void windup(int t) {
            boss.wing(over(boss.middle(), 7.5), 0.8, 20, null);
            if (t == 4) {
                boss.say(SoundEvents.AMETHYST_BLOCK_RESONATE, 6F, 0.5F);
                boss.say(SoundEvents.PHANTOM_AMBIENT, 6F, 0.3F);
            }
        }

        @Override
        public void active(int t) {
            Vec3 d = to.subtract(boss.position()).multiply(1, 0, 1);
            if (d.length() < 0.8) {
                double a = Math.atan2(boss.getZ() - boss.middle().z, boss.getX() - boss.middle().x) + 1.2 + boss.random.nextDouble() * 2.4;
                to = boss.middle().add(Math.cos(a) * 9, 0, Math.sin(a) * 9);
            }
            Vec3 c = boss.centre(), by = d.lengthSqr() < 0.01 ? Vec3.ZERO : d.normalize().scale(t < GRACE ? 0 : 0.13 + 0.03 * act());
            puts(new Vec3(c.x + by.x, Mth.lerp(0.1, c.y, boss.middle().y + 7.5), c.z + by.z));
            boss.turnTo(boss.position().add(by.scale(40)), 2);
            if (t < GRACE) return;
            if (t % 20 == 6) boss.say(SoundEvents.FIRE_AMBIENT, 4F, 0.6F);
            if (t % 10 != 0) return;
            double r = boss.shadow(t);
            for (LivingEntity e : boss.challengers()) {
                if (Math.hypot(e.getX() - boss.getX(), e.getZ() - boss.getZ()) < r + 0.2 || e.getY() > boss.getY()) continue;
                if (boss.strike(e, 3, e.getDeltaMovement())) boss.burst(ParticleTypes.FLAME, e.getBoundingBox().getCenter(), 8, 0.3, 0.03);
            }
        }
    };

    /** Off with you. */
    private final LairMove<CrescentRay> buffet = new LairMove<>(this, "buffet", 8, 6, 8, 3) {
        @Override
        public void windup(int t) {
            boss.hover(over(boss.position(), 2.6));
            boss.turnTo(boss.prey(), 20);
        }

        @Override
        public void active(int t) {
            boss.hover(over(boss.position(), 3.4));
            if (t != 1) return;
            boss.say(SoundEvents.PHANTOM_FLAP, 6F, 0.4F);
            boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 4F, 0.4F);
            for (LivingEntity e : near(new Vec3(boss.getX(), boss.middle().y + 1.2, boss.getZ()), 6.5, -1)) boss.shove(e, away(e, 1.2, 0.5));
            for (int i = 0; i < 16; i++) {
                double a = i * Math.PI / 8;
                boss.burst(ParticleTypes.CLOUD, boss.middle().add(boss.getX() - boss.middle().x + Math.cos(a) * 3, 0.4, boss.getZ() - boss.middle().z + Math.sin(a) * 3), 3, 0.4, 0.08);
            }
        }
    };

    /** Full once more; and then it wanes. */
    private final LairMove<CrescentRay> death = new LairMove<>(this, "death", 40, 48, 1, 0) {
        private Vec3 c = Vec3.ZERO;

        @Override
        public void start() {
            super.start();
            c = boss.centre();
            boss.moon(RayBody.FULL);
            boss.young().forEach(Mob::discard);
            boss.say(SoundEvents.PHANTOM_DEATH, 6F, 0.4F);
        }

        @Override
        public void windup(int t) {
            c = c.lerp(new Vec3(boss.middle().x, boss.middle().y + 5.5, boss.middle().z), 0.07);
            puts(c);
            if (t % 10 == 5) boss.shine(c, 24, 1.4);
        }

        @Override
        public void active(int t) {
            puts(c.add(0, -0.0016 * t * t, 0));
            if (t % 9 == 0) boss.say(SoundEvents.AMETHYST_BLOCK_RESONATE, 5F, 1.2F - t * 0.018F);
            boss.burst(new Mote(0xEAF2FF, 2.2F, 26), boss.centre(), 6, 1.4, 0.03);
            if (t == 47) {
                boss.burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CALCITE.defaultBlockState()), boss.centre(), 160, 1.6, 0.25);
                boss.shine(boss.centre(), 90, 1.8);
                boss.say(SoundEvents.CALCITE_BREAK, 6F, 0.4F);
                boss.say(SoundEvents.GENERIC_EXPLODE, 3F, 0.5F);
                boss.end();
            }
        }
    };
}
