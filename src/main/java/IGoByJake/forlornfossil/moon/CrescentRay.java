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
import IGoByJake.forlornfossil.entity.Prop;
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
 * The Crescent Ray: what a phantom becomes if it lives long enough. Dark above, and below it is the night sky, stars and all, so that
 * one has to look twice to see it. It sleeps flat on the floor of a dark sea of the Moon under a little dust.
 *
 * It dives at you, one line at a time and every line drawn first: a raised shield it breaks its nose on, and so it does on a
 * standing stone behind you. In between it throws the light off its wings, claps them together low over the ground and lies there out
 * of breath, puts on the night and comes from behind, and shakes the stars off its belly. Those stick in the floor, and one of them
 * struck flies back up where it came from, and brings it down.
 *
 * More of the edge of its wings is lit the longer it goes on: a crescent, a half, a full moon. And it still cannot bear cats.
 */
public class CrescentRay extends Quarry {
    private static final EntityDataAccessor<Integer> MOON = SynchedEntityData.defineId(CrescentRay.class, EntityDataSerializers.INT);
    public static final double ARENA = 17;
    private static final String YOUNG = "forlornfossil.young";
    /** From the bottom of its box to its middle. */
    private static final double MIDDLE = 0.8;

    public final RayBody body = new RayBody();
    private final RayBody.Frame frame = new RayBody.Frame();
    /** One of its stars, on the way back to it, and who sent it. */
    @Nullable
    private Shot star;
    /** What brought it down was no more than a shield: it does not take so long over it. */
    private boolean brief;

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
        parts[4].middle(body.now.at.add(body.now.way.scale(1.7)));
        parts[5].middle(body.now.tail[3]);
    }

    @Override
    protected void live(String move, int stage, double t, double n) {
        body.pose(move, stage, t, n, asleep(), moon(), side(), tickCount);
        body.tick(centre(), getYRot());
        if (!level().isClientSide || asleep()) return;
        if (moon() != RayBody.NEW && random.nextInt(2) == 0) {            // light comes off the edge of its wings
            int s = moon() == RayBody.HALF ? side() > 0 ? 0 : 1 : random.nextInt(2);
            Vec3 at = body.tip(s);
            level().addParticle(new Mote(0xEAF2FF, 1.5F, 18), at.x, at.y, at.z, 0, -0.01, 0);
        }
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
        return body.ready() && doing("daze") && stage() == BossMove.Stage.ACTIVE ? body.now.at.add(body.now.way.scale(1.4)).add(0, 1.3, 0) : null;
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

    /** Somebody who shoots at it from outside: it flies. */
    @Override
    protected double chases() {
        return 14;
    }

    @Override
    protected boolean flanked() {
        return getY() < middle().y + 1.6;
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
        star = null;
        aloft(true);
    }

    @Override
    protected Vec3 bed() {
        return middle().add(0, 0.42 - MIDDLE, 0);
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
        comes();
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
        if (doing("hunt") && stage() == BossMove.Stage.WINDUP && stageTicks() >= SEEN && shot(source)) {
            burst(new Mote(0xC9FF6A, 3F, 10), body.now.at, 20, 0.5, 0.3);        // right between the eyes, before it set off
            say(SoundEvents.PHANTOM_HURT, 4F, 0.5F);
            endMove();
            return amount * 2;
        }
        return amount;
    }

    // ------------------------------------------------------------------ the fight

    @Override
    protected List<BossPhase<?>> createPhases() {
        leads("swoop", "clap", "starfall");
        leads("clap", "slices", "buffet");
        leads("slices", "swoop", "loop");
        leads("loop", "swoop", "scythe");                          // straight through between the two of them
        leads("scythe", "starfall", "swoop");
        leads("starfall", "swoop", "scythe");
        leads("hunt", "clap", "slices");
        leads("buffet", "slices", "loop", "swoop");
        leads("brood", "hunt");
        return List.of(new Act<>(this, "crescent", 0.67, this::choose, this::soars, this::waxes), new Act<>(this, "half", 0.34, this::choose, this::soars, this::waxes), new Act<>(this, "full", -1, this::choose, this::soars, this::waxes));
    }

    private int act() {
        return phaseIndex();
    }

    /** Round you, never very high: it can be shot at any time, and struck when it comes down. */
    private void soars() {
        circle(prey(), 8.5, 4.2, 0.42 + 0.05 * act(), 7, null);
    }

    /** A little more of it is lit. */
    private void waxes() {
        moon(new int[]{RayBody.CRESCENT, RayBody.HALF, RayBody.FULL}[Mth.clamp(act(), 0, 2)]);
        if (act() == 0) return;
        side(random.nextBoolean() ? 1 : -1);
        say(SoundEvents.AMETHYST_BLOCK_RESONATE, 5F, 0.6F + 0.2F * act());
        shine(centre(), 60, 1.6);
    }

    private BossMove<?> choose() {
        may(swoop, 4);
        may(slices, 2.5);
        may(loop, 2.5);
        may(scythe, 2.5);
        may(starfall, props(Prop.Kind.STAR).isEmpty() ? 3 : 0);
        may(clap, 2);
        may(hunt, act() > 0 ? 3 : 1.5);
        may(brood, act() > 0 && young().isEmpty() && !cat(nearest()) ? 1.5 : 0);
        BossMove<?> m = pick();
        return m == null ? swoop : m;
    }

    @Override
    @Nullable
    protected BossMove<?> makesRoom() {
        return asleep() || getY() > middle().y + 5 ? null : buffet;
    }

    private void shine(Vec3 at, int much, double wide) {
        burst(new Mote(0xEAF2FF, 2.6F, 12), at, much, wide, 0.12);
    }

    private final LairMove<CrescentRay> wake = new LairMove<>(this, "wake", 30, 44, 10, 6) {
        /** The floor along its wings lets go of it. */
        private void dust(int much) {
            for (int s = 0; s < 2; s++) for (int i = 0; i <= 3; i++) boss.burst(boss.soil(), boss.floor(boss.centre().lerp(boss.body.tip(s), i / 3.0)).add(0, 0.15, 0), much, 0.5, 0.06);
        }

        @Override
        public void windup(int t) {
            puts(boss.middle().add(0, 0.42 + 0.004 * t, 0));
            if (t % 7 == 0) boss.say(SoundEvents.SAND_BREAK, 3F, 0.5F);
            if (t % 3 == 0) dust(2 + t / 6);
        }

        @Override
        public void active(int t) {
            if (t == 1) {
                boss.say(SoundEvents.PHANTOM_FLAP, 6F, 0.35F);
                dust(26);
                boss.ripples(boss.middle(), 8);
                boss.shake(true);
                for (LivingEntity e : near(boss.middle().add(0, 1, 0), 4, -1)) boss.shove(e, away(e, 1, 0.5));
            }
            puts(boss.centre().add(0, t < 30 ? 0.2 : 0.02, 0));
            boss.turnTo(boss.prey(), 6);
            if (t == 24) {
                boss.say(SoundEvents.PHANTOM_AMBIENT, 6F, 0.3F);
                boss.say(SoundEvents.PHANTOM_BITE, 5F, 0.4F);
                boss.shake(true);
            }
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
            if (t > 4 && t < 16 && smashes(boss.centre().add(way.scale(1.6)))) {       // a stone, right in its way
                falls(false);
                return;
            }
            for (LivingEntity f : at(boss.centre().add(way.scale(0.8)), 2.1)) if (hit.add(f)) {
                if (guards(f, boss.position())) {                  // nose first into a shield
                    boss.say(SoundEvents.SHIELD_BLOCK, 5F, 0.6F);
                    boss.burst(ParticleTypes.CRIT, f.getEyePosition(), 24, 0.4, 0.4);
                    f.push(way.x * 0.6, 0.15, way.z * 0.6);
                    f.hurtMarked = true;
                    boss.take(boss.getMaxHealth() * 0.015F, f);
                    if (!boss.dying()) falls(true);
                    return;
                }
                boss.say(SoundEvents.PHANTOM_BITE, 3F, 0.5F);
                if (boss.strike(f, hurts, way.scale(1.1).add(0, 0.5, 0))) boss.shine(f.position().add(0, 1, 0), 14, 0.4);
            }
        }

        @Override
        public void recover(int t) {
            boss.wing(boss.position().add(way.scale(6)).add(0, 1, 0), 0.5, 8, null);
        }
    }

    /** Down it comes. */
    private void falls(boolean shield) {
        brief = shield;
        startMove(daze);
    }

    private final Dive swoop = new Dive("swoop", 20, 5, 9) {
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
            if (t == 5) sets(15);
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
    private final Dive hunt = new Dive("hunt", 46, 6, 11) {
        @Override
        public void start() {
            super.start();
            boss.moon(RayBody.NEW);
        }

        @Override
        public void stop() {
            boss.moon(new int[]{RayBody.CRESCENT, RayBody.HALF, RayBody.FULL}[Mth.clamp(act(), 0, 2)]);
        }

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
    private final LairMove<CrescentRay> slices = new LairMove<>(this, "slices", 13, 64, 6, 5) {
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
            int beat = t % 16, k = t / 16;
            if (k >= 2 + act()) {
                boss.nextStage();
                return;
            }
            boolean edge = k % 2 == 1;
            if (beat == 0) {
                Vec3 d = boss.ahead(14).subtract(boss.position()).multiply(1, 0, 1);
                way = d.lengthSqr() < 0.1 ? boss.forward() : d.normalize();
                from = new Vec3(boss.getX(), boss.middle().y, boss.getZ()).add(way.scale(1.5));
                for (int i = edge && act() > 1 ? -1 : 0; i <= (edge && act() > 1 ? 1 : 0); i++) {
                    Vec3 w = way.yRot(i * 0.4F);
                    lane(from, from.add(w.scale(17)), edge ? 1.3 : 5.4, 12, 0.85);
                }
            }
            if (beat != 12) return;
            for (int i = edge && act() > 1 ? -1 : 0; i <= (edge && act() > 1 ? 1 : 0); i++) {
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
            for (int s = -1; s <= 1; s += 2) Shot.fire(boss, Shot.Kind.SLICE, at, d.normalize().yRot((float) (-s * Math.PI / 2)).scale(speed), 8).pierces().big(0.8F).curves(s * bend).lives((int) (Math.PI * 2 / bend));
            boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 5F, 0.4F);
            boss.shine(at, 30, 1);
        }
    };

    // ---- on edge

    /** On edge, the lit wing down: a cut from one side of the room to the other, through you. */
    private final LairMove<CrescentRay> scythe = new LairMove<>(this, "scythe", 28, 26, 9, 5) {
        private static final double FAST = 1.25;
        private Vec3 a = Vec3.ZERO, way = Vec3.ZERO;
        private final Set<LivingEntity> cut = new HashSet<>();
        private int more;

        @Override
        public void start() {
            super.start();
            cut.clear();
            if (!boss.lastMove().equals("scythe") || more <= 0) more = 1 + Math.min(1, act());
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
                Vec3 d = boss.ahead(22).subtract(a).multiply(1, 0, 1);
                way = d.lengthSqr() < 0.1 ? boss.forward() : d.normalize();
                lane(a, boss.inside(a.add(way.scale(30)), 0), 2.6, 18, FAST);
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

    // ---- the stars on it

    /**
     * It hangs over you with its belly showing, and shakes them loose: one after another where you are going. They stick in the floor and
     * burn there for a while.
     */
    private final LairMove<CrescentRay> starfall = new LairMove<>(this, "starfall", 22, 66, 10, 6) {
        private static final int FALLS = 24;

        private void hangs() {
            Vec3 out = boss.position().subtract(boss.prey()).multiply(1, 0, 1);
            boss.wing(over(boss.inside(boss.prey().add((out.lengthSqr() < 0.1 ? boss.forward().scale(-1) : out.normalize()).scale(6)), 1), 6), 0.45, 14, boss.prey());
            boss.turnTo(boss.prey(), 12);
        }

        @Override
        public void windup(int t) {
            hangs();
            if (t % 5 == 0) boss.say(SoundEvents.AMETHYST_BLOCK_CHIME, 5F, 0.7F + t * 0.03F);
            boss.burst(new Mote(0xF4F8FF, 2.2F, 10, Mote.STAR), boss.centre(), 2, 1.8, 0.02);
        }

        @Override
        public void active(int t) {
            hangs();
            if (t % 9 != 0) return;
            if (t / 9 >= 5 + act()) {
                boss.nextStage();
                return;
            }
            Vec3 from = boss.centre().add(boss.random.nextGaussian() * 1.4, -0.5, boss.random.nextGaussian() * 1.4);
            Vec3 to = boss.floor(t / 9 % 3 == 2 ? boss.inside(boss.prey().add(boss.random.nextGaussian() * 3.5, 0, boss.random.nextGaussian() * 3.5), 1) : boss.ahead(FALLS - 2));
            warn(to, 1.5, FALLS);
            Shot.fire(boss, Shot.Kind.STAR, from, Shot.lob(Shot.Kind.STAR, from, to, Math.max(0.01, to.subtract(from).horizontalDistance()) / FALLS), 0).pierces().lands((s, on) -> {
                Vec3 at = boss.floor(s.middle());
                boss.burst(new Mote(0xF4F8FF, 3.2F, 12, Mote.STAR), at.add(0, 0.6, 0), 9, 0.5, 0.2);
                boss.ripples(at, 2);
                boss.level().playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_CLUSTER_BREAK, boss.getSoundSource(), 2F, 1.3F);
                for (LivingEntity e : near(at.add(0, 1, 0), 1.5, -1)) boss.strike(e, 6, e.position().subtract(at).multiply(1, 0, 1).normalize().scale(0.4).add(0, 0.35, 0));
                if (!boss.dying() && !boss.asleep()) Prop.put(boss, Prop.Kind.STAR, at, boss.random.nextInt(360)).lives(220);
            });
            boss.say(SoundEvents.AMETHYST_BLOCK_RESONATE, 4F, 1.5F);
        }
    };

    /** Someone has struck one of them: it goes back where it came from. */
    @Override
    public boolean touched(Prop prop, LivingEntity by) {
        if (prop.kind() != Prop.Kind.STAR) return false;
        if (star != null && !star.isRemoved()) return true;
        Vec3 from = prop.middle().add(0, 0.6, 0);
        prop.discard();
        star = Shot.fire(by, Shot.Kind.STAR, from, new Vec3(0, 0.7, 0), 0).pierces().free().lives(90);
        burst(new Mote(0xFFFFFF, 3.4F, 8, Mote.STAR), from, 10, 0.4, 0.25);
        level().playSound(null, from.x, from.y, from.z, SoundEvents.PLAYER_ATTACK_CRIT, getSoundSource(), 2F, 0.7F);
        level().playSound(null, from.x, from.y, from.z, SoundEvents.AMETHYST_BLOCK_RESONATE, getSoundSource(), 4F, 1.6F);
        return true;
    }

    /** It is on its way; and there it is. */
    private void comes() {
        if (star == null) return;
        if (star.isRemoved() || dying()) {
            star = null;
            return;
        }
        Vec3 to = centre().subtract(star.middle());
        if (star.tickCount > 5) star.steer(to.normalize().scale(Math.min(1.5, 0.5 + star.tickCount * 0.07)));
        burst(new Mote(0xEAF2FF, 2.6F, 10, Mote.STAR), star.middle(), 2, 0.1, 0.02);
        if (to.length() > 2) return;
        LivingEntity by = star.owner();
        star.end(null);
        star = null;
        burst(new Mote(0xF4F8FF, 4F, 14, Mote.STAR), centre(), 16, 0.8, 0.4);
        burst(ParticleTypes.FLASH, centre(), 1, 0, 0);
        say(SoundEvents.GENERIC_EXPLODE, 3F, 1.4F);
        shake(true);
        boolean lies = doing("daze");
        take(getMaxHealth() * 0.03F, by);
        if (!dying() && !isRemoved() && !lies) falls(false);
    }

    /** Low over the ground, its wings straight up; and together. The floor carries it a long way. Then it lies there, out of breath. */
    private final LairMove<CrescentRay> clap = new LairMove<>(this, "clap", 20, 40, 8, 4) {
        @Override
        public void windup(int t) {
            Vec3 out = boss.position().subtract(boss.prey()).multiply(1, 0, 1);
            boss.wing(over(boss.inside(boss.prey().add((out.lengthSqr() < 0.1 ? boss.forward().scale(-1) : out.normalize()).scale(5)), 2), t < 12 ? 2.6 : 1.7), 0.6, 20, boss.prey());
            boss.turnTo(boss.prey(), 14);
            if (t == 4) {
                boss.say(SoundEvents.PHANTOM_AMBIENT, 5F, 0.5F);
                warn(boss.position(), 3.4, 17);
            }
        }

        @Override
        public void active(int t) {
            boss.hover(over(boss.position(), t < 4 ? 1.7 : 1.15));
            if (t == 2) {
                Vec3 on = boss.floor(boss.position());
                for (LivingEntity e : near(on.add(0, 1, 0), 3.4, -1)) if (boss.strike(e, 6, Vec3.ZERO)) boss.sends(e, boss.landing(e), 0.7);
                boss.quake(on, 13, 5);
                boss.say(SoundEvents.PHANTOM_FLAP, 6F, 0.35F);
                boss.shine(on.add(0, 0.6, 0), 50, 1.4);
                boss.shake(true);
            }
            if (t > 6 && t % 9 == 0) boss.say(SoundEvents.PHANTOM_AMBIENT, 2F, 0.4F);
        }
    };

    /** Is there a stone here? Then there was one. */
    private boolean smashes(Vec3 at) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        boolean any = false;
        int y0 = Mth.floor(middle().y);
        for (int x = 0; x <= 1; x++) for (int z = 0; z <= 1; z++) if (level().getBlockState(p.set(Mth.floor(at.x - 0.5) + x, y0 + 2, Mth.floor(at.z - 0.5) + z)).isSolid()) any = true;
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
            if (t > 12 && boss.comesRound() || brief && t > 54) boss.nextStage();
        }

        @Override
        public void recover(int t) {
            if (t == 0) boss.say(SoundEvents.PHANTOM_FLAP, 5F, 0.4F);
            boss.wing(over(boss.position(), 5), 0.5, 10, boss.prey());
        }
    };

    // ---- and the rest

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

    /** All of it lit once more; then it comes down, and its stars go home. */
    private final LairMove<CrescentRay> death = new LairMove<>(this, "death", 40, 48, 1, 0) {
        private Vec3 c = Vec3.ZERO;

        @Override
        public void start() {
            super.start();
            c = boss.centre();
            boss.moon(RayBody.FULL);
            boss.props(Prop.Kind.STAR).forEach(Prop::discard);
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
            c = new Vec3(c.x, Math.max(boss.middle().y + 0.5, c.y - 0.02 - 0.006 * t), c.z);
            puts(c);
            if (t % 9 == 0) boss.say(SoundEvents.AMETHYST_BLOCK_RESONATE, 5F, 0.8F + t * 0.015F);
            if (t == 34) {
                boss.say(SoundEvents.PHANTOM_FLAP, 5F, 0.3F);
                boss.ripples(c, 7);
            }
            if (boss.level() instanceof net.minecraft.server.level.ServerLevel l) for (int k = 0; k < 2; k++) {
                Vec3 at = boss.centre().lerp(boss.body.tip(boss.random.nextInt(2)), boss.random.nextDouble());
                l.sendParticles(new Mote(0xF4F8FF, 2.4F, 34, Mote.STAR), at.x, at.y, at.z, 0, 0, 1, 0, 0.28);
            }
            if (t == 47) {
                boss.shine(boss.centre(), 90, 1.8);
                boss.burst(new Mote(0xF4F8FF, 3.4F, 30, Mote.STAR), boss.centre(), 50, 1.8, 0.4);
                boss.say(SoundEvents.GENERIC_EXPLODE, 3F, 0.5F);
                boss.end();
            }
        }
    };
}
