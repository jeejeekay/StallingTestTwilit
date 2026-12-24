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
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The Moonshear: an antlion as long as a dune worm, in a crater on the Moon, that has been living on crabs. It never leaves the
 * ground altogether: it is wherever its hole is. Close by it throws you off, again and again, and steel does little to it, so you
 * keep your distance: arrows, and the little moon it makes between the points of its jaws. Strike that and it goes back to it; it
 * goes off in its own mouth, and down it comes. After the first time it has learned, and sends it back to you once.
 *
 * It is pearl white while it is calm. When it is about to strike every colour there is runs down it from the head.
 */
public class Moonshear extends Quarry {
    /** Where the move under way is aimed, from its hole. */
    private static final EntityDataAccessor<Vector3f> SPOT = SynchedEntityData.defineId(Moonshear.class, EntityDataSerializers.VECTOR3);
    public static final double ARENA = 15;
    /** What it is fed on. The crab is Cataclysm's own; where that is not there, there is none. */
    public static String meal = "cataclysm:amethyst_crab";
    private static final String MEAL = "forlornfossil.meal";
    /** How near is too near, and how long before it does it again. */
    private static final double CLOSE = 5.4;
    private static final int AGAIN = 22;

    public final ShearBody body = new ShearBody();
    private final ShearBody.Frame frame = new ShearBody.Frame();
    /** How high the sand is heaped round its hole. */
    private double heap, heapO;
    @Nullable
    private Shot orb;
    private double quick;
    /** It has had one of them back already: from now on it returns each one this often. */
    private boolean learned;
    private int returns, since, flung = -99;

    public Moonshear(EntityType<? extends Moonshear> type, Level level) {
        super(type, level, 0xDDEBFF);
        barColour(BossEvent.BossBarColor.WHITE);
        noPhysics = true;
        setNoGravity(true);
    }

    public static AttributeSupplier.Builder attributes() {
        return PhasedBoss.attributes().add(Attributes.MAX_HEALTH, 420).add(Attributes.ARMOR, 2);
    }

    // ------------------------------------------------------------------ body

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(SPOT, new Vector3f(0, 0, 6));
    }

    public final Vec3 spot() {
        return new Vec3(entityData.get(SPOT));
    }

    /** Aims at this place. */
    private void spot(Vec3 at) {
        entityData.set(SPOT, at.subtract(position()).multiply(1, 0, 1).toVector3f());
    }

    private static final int HEAD = 0;
    private static final int[] BITS = {1, 2, 3, 4, 5, 6, 8};

    @Override
    protected BossPart[] createParts() {
        BossPart[] all = new BossPart[BITS.length + 1];
        all[HEAD] = new BossPart(this, 2.4F, 1.5F);
        for (int i = 0; i < BITS.length; i++) all[i + 1] = new BossPart(this, 1.7F, 1.6F);
        return all;
    }

    @Override
    protected void placeParts(BossPart[] parts) {
        if (!body.ready()) return;
        parts[HEAD].middle(body.now.head().add(body.now.way.scale(0.4)));
        for (int i = 0; i < BITS.length; i++) parts[i + 1].middle(body.now.spine[BITS[i]]);
    }

    @Override
    protected void live(String move, int stage, double t, double n) {
        body.pose(move, stage, t, n, asleep(), spot(), forward().scale(8), side(), tickCount);
        body.tick(position());
        heapO = heap;
        boolean away = move.equals("erupt") && (stage == 0 && t > 14 || stage == 1 && t < ShearBody.SHOWS);
        heap = Mth.lerp(0.2, heap, asleep() ? 0.12 : away ? 0 : move.equals("wake") && stage == 0 ? 0.2 : 0.5);
        if (level().isClientSide && !asleep() && random.nextInt(3) == 0) {
            Vec3 at = body.now.spine[1 + random.nextInt(6)];
            if (at.y > getY()) level().addParticle(new Mote(0xF4F0FF, 1.3F, 16), at.x + (random.nextDouble() - 0.5) * 1.8, at.y - 0.3, at.z + (random.nextDouble() - 0.5) * 1.8, 0, -0.03, 0);
        }
    }

    @Override
    public void draw(float partial, float age, Pieces.Sink out) {
        if (!body.ready()) return;
        frame.between(body.before, body.now, partial);
        ShearBody.place(frame, age, out);
        double high = Mth.lerp(partial, heapO, heap);
        if (high > 0.05) Pieces.lifts(getPosition(partial), 0, 2.9, d -> high * Mth.clamp((2.9 - d) / 1.4, 0, 1), out);
    }

    @Override
    @Nullable
    public Vec3 dizzy() {
        return body.ready() && doing("daze") && stage() == BossMove.Stage.ACTIVE ? body.now.head().add(0, 1.5, 0) : null;
    }

    @Override
    public ParticleOptions soil() {
        return new BlockParticleOption(ParticleTypes.BLOCK, StillCrater.other("ad_astra:moon_sand", Blocks.LIGHT_GRAY_CONCRETE_POWDER));
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(18);
    }

    @Override
    protected int turnWeight() {
        return 3;
    }

    @Override
    protected double arena() {
        return ARENA;
    }

    @Override
    protected double wakesAt() {
        return 9;
    }

    /** It is out of its reach that it throws people, and into the reach of its orb. */
    @Override
    protected double likes() {
        return 11;
    }

    @Override
    protected boolean flanked() {
        return false;                                              // it has no flank: see crowds()
    }

    @Override
    protected BossMove<?> waking() {
        return wake;
    }

    @Override
    protected BossMove<?> dies() {
        return death;
    }

    // ------------------------------------------------------------------ what it lives on

    /** Puts a crab over it, that minds its own business. */
    public void serve() {
        if (!(level() instanceof net.minecraft.server.level.ServerLevel l)) return;
        meals().forEach(Mob::discard);
        Mob crab = Pack.creature(meal, l);
        if (crab == null) return;
        Vec3 at = middle();
        crab.moveTo(at.x, at.y, at.z, 200, 0);
        crab.yBodyRot = crab.yHeadRot = 200;
        crab.setNoAi(true);
        crab.setInvulnerable(true);
        crab.setPersistenceRequired();
        crab.addTag(MEAL);
        l.addFreshEntity(crab);
    }

    public List<Mob> meals() {
        return level().getEntitiesOfClass(Mob.class, AABB.ofSize(middle(), 30, 20, 30), m -> m.getTags().contains(MEAL));
    }

    @Override
    protected void settled() {
        learned = false;
        returns = since = 0;
        orb = null;
        serve();
    }

    // ------------------------------------------------------------------ ticking

    @Override
    protected void customServerAiStep() {
        setNoGravity(true);
        noPhysics = true;
        if (!asleep()) rally();
        super.customServerAiStep();
        if (isRemoved()) return;
        setDeltaMovement(Vec3.ZERO);
        if (asleep() || dying()) return;
        if (move() == null || doing("orb") || doing("watch") || doing("cough") || doing("wake") || stage() == BossMove.Stage.RECOVER && !doing("fling")) turnTo(prey(), 9);
        crowds();
    }

    /** Somebody has come too close, and it is doing nothing that matters: off with them. */
    private void crowds() {
        if (tickCount < flung + AGAIN || !(move() == null || doing("orb") || doing("watch") || doing("cough") || stage() == BossMove.Stage.RECOVER && !doing("daze") && !move().whole() && !doing("fling"))) return;
        for (LivingEntity e : challengers()) if (e.position().subtract(position()).horizontalDistance() < CLOSE && Math.abs(e.getY() - getY()) < 4) {
            startMove(fling);
            return;
        }
    }

    @Override
    @Nullable
    protected BossMove<?> makesRoom() {
        return asleep() ? null : fling;
    }

    // ------------------------------------------------------------------ the little moon

    /** While it is in the air. */
    private void rally() {
        if (orb == null) return;
        if (orb.isRemoved() || dying()) {
            orb = null;
            return;
        }
        if (orb.owner() == this) return;
        if (doing("bat") && stage() == BossMove.Stage.WINDUP) return;
        Vec3 to = body.now.mouth().subtract(orb.middle());
        double far = to.length();
        if (far > 0.1) orb.steer(to.scale(quick / far));
        if (returns > 0 && !doing("daze") && far < quick * 5 + 2.4) {
            returns--;
            startMove(bat);
        } else if (far < 1.7) home();
    }

    /** Someone has struck it: back it goes. */
    @Override
    public boolean returned(Shot shot, LivingEntity by) {
        if (shot != orb) return false;
        if (shot.owner() != this) return true;
        quick = Math.min(1.25, quick * 1.25);
        shot.turned(by, body.now.mouth().subtract(shot.middle()).normalize().scale(quick));
        burst(new Mote(0xFFFFFF, 3F, 7), shot.middle(), 14, 0.3, 0.3);
        level().playSound(null, shot.getX(), shot.getY(), shot.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, getSoundSource(), 2F, 0.7F);
        level().playSound(null, shot.getX(), shot.getY(), shot.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, getSoundSource(), 3F, 1.4F);
        return true;
    }

    /** It has it back, right between the jaws. */
    private void home() {
        if (orb == null) return;
        LivingEntity by = orb.owner();
        Vec3 at = body.now.mouth();
        Shot was = orb;
        orb = null;
        was.end(null);
        burst(new Mote(0xDDEBFF, 5F, 14), at, 40, 0.5, 0.5);
        burst(ParticleTypes.FLASH, at, 1, 0, 0);
        burst(ParticleTypes.EXPLOSION, at, 2, 0.4, 0);
        say(SoundEvents.GENERIC_EXPLODE, 3F, 1.3F);
        shake(true);
        learned = true;
        if (dying()) return;
        take(getMaxHealth() * 0.05F, by);
        if (!dying() && !isRemoved()) startMove(daze);
    }

    // ------------------------------------------------------------------ being hurt

    /** Arrows do what they do anywhere; steel does half of it, until it lies there. */
    @Override
    protected float suffers(DamageSource source, float amount, @Nullable Vec3 from) {
        if (doing("wake")) return 0;
        if (doing("daze")) return amount * 1.6F;
        if (!shot(source)) return amount * 0.5F;
        if (doing("orb") && stage() == BossMove.Stage.WINDUP && stageTicks() > 6 && orb != null && meets(source, body.now.tips(), 1.2)) {
            orb.end(null);                                          // it goes off before it is done
            orb = null;
            say(SoundEvents.RAVAGER_HURT, 3F, 0.6F);
            endMove();
            return amount + getMaxHealth() * 0.03F;
        }
        if (doing("erupt") && stage() == BossMove.Stage.ACTIVE && stageTicks() >= ShearBody.SHOWS && stageTicks() < ShearBody.UP && meets(source, body.now.mouth(), 1.6)) {
            burst(soil(), position(), 40, 0.8, 0.3);                // right down its throat: it thinks better of it
            say(SoundEvents.RAVAGER_HURT, 3F, 0.5F);
            nextStage();
            return amount * 2;
        }
        return amount;
    }

    // ------------------------------------------------------------------ the fight

    @Override
    protected List<BossPhase<?>> createPhases() {
        return List.of(new Act<>(this, "calm", 0.67, this::choose, () -> { }, () -> { }), new Act<>(this, "stirred", 0.34, this::choose, () -> { }, () -> { }), new Act<>(this, "wild", -1, this::choose, () -> { }, () -> { }));
    }

    private int act() {
        return phaseIndex();
    }

    /** It never goes long without the orb: that is what the fight is about. */
    private BossMove<?> choose() {
        boolean clear = challengers().stream().noneMatch(e -> e.position().subtract(position()).horizontalDistance() < CLOSE);
        if (!clear && tickCount >= flung + AGAIN) return fling;
        if (since >= (act() == 0 ? 2 : 3) && clear) {
            since = 0;
            return ball;
        }
        since++;
        may(snip, 3);
        may(gate, 3);
        may(erupt, 3);
        may(leap, 3);
        may(cough, act() > 0 ? 3 : 0);
        BossMove<?> m = pick();
        return m == null ? erupt : m;
    }

    private void sand(Vec3 at, int much) {
        burst(soil(), at.add(0, 0.2, 0), much, 0.8, 0.25);
    }

    private final LairMove<Moonshear> wake = new LairMove<>(this, "wake", 40, 66, 12, 6) {
        @Override
        public void start() {
            super.start();
            learned = false;
            since = 9;                                             // the orb is the first thing you see
        }

        @Override
        public void windup(int t) {                                // the floor begins to slide
            if (t % 5 == 0) {
                boss.say(SoundEvents.SAND_BREAK, 2.4F, 0.5F);
                boss.shake(false);
            }
            for (int i = 0; i < 3; i++) {
                double a = boss.random.nextDouble() * Math.PI * 2, r = 1.5 + boss.random.nextDouble() * 3.5;
                boss.burst(boss.soil(), boss.middle().add(Math.cos(a) * r, 0.1, Math.sin(a) * r), 4, 0.3, 0.05);
            }
            for (Mob m : boss.meals()) {
                m.setPos(m.getX(), m.getY() - 0.012, m.getZ());
                m.setYRot(m.getYRot() + (t % 4 < 2 ? 5 : -5));
                m.yBodyRot = m.yHeadRot = m.getYRot();
            }
        }

        @Override
        public void active(int t) {
            if (t == 3) boss.say(SoundEvents.SHEEP_SHEAR, 5F, 0.4F);
            if (t == 5) {
                Vec3 at = boss.middle().add(0, 1, 0);
                List<Mob> all = boss.meals();
                all.forEach(Mob::discard);
                if (!all.isEmpty()) {
                    boss.burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.AMETHYST_BLOCK.defaultBlockState()), at, 90, 0.9, 0.4);
                    boss.burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PURPUR_BLOCK.defaultBlockState()), at, 40, 0.8, 0.3);
                    boss.say(SoundEvents.AMETHYST_CLUSTER_BREAK, 5F, 0.6F);
                    boss.say(SoundEvents.TURTLE_EGG_CRACK, 4F, 0.4F);
                    boss.say(SoundEvents.GENERIC_EXPLODE, 2F, 1.6F);
                }
                boss.sand(boss.middle(), 80);
                boss.shake(true);
                for (LivingEntity e : near(boss.middle(), 4, -1)) boss.shove(e, away(e, 1, 0.5));
            }
            if (t > 14 && t < 34 && t % 7 == 0) {                  // and down it goes
                boss.say(SoundEvents.GENERIC_EAT, 4F, 0.4F);
                boss.burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.AMETHYST_BLOCK.defaultBlockState()), boss.body.now.mouth(), 14, 0.4, 0.15);
            }
            if (t == 38) {
                boss.say(SoundEvents.RAVAGER_ROAR, 4F, 0.5F);
                boss.say(SoundEvents.AMETHYST_BLOCK_RESONATE, 4F, 0.5F);
                boss.shake(true);
            }
        }
    };

    /** The one that matters: a little moon between the points of its jaws, and then at you. */
    private final LairMove<Moonshear> ball = new LairMove<>(this, "orb", 30, 100, 8, 6) {
        private boolean off;

        @Override
        public void start() {
            super.start();
            since = 0;
            off = false;
        }

        @Override
        public void windup(int t) {
            if (t == 4) {
                orb = Shot.fire(boss, Shot.Kind.MOON, boss.body.now.tips(), Vec3.ZERO, 9).waits(28).lives(160).lands((s, on) -> {
                    if (on == boss) home();
                    else if (off && s.owner() == boss) Field.ring(boss, boss.floor(s.position()), 5, 11, glow, 5);
                });
                quick = 0.62 + 0.08 * act();
                returns = learned ? 1 : 0;
            }
            if (t % 6 == 4) boss.say(SoundEvents.AMETHYST_BLOCK_CHIME, 4F, 0.5F + t * 0.03F);
            if (orb == null || orb.isRemoved()) return;
            Vec3 at = boss.body.now.tips();
            orb.setPos(at.x, at.y - orb.getBbHeight() / 2, at.z);
            if (boss.level() instanceof net.minecraft.server.level.ServerLevel l) for (int i = 0; i < 3; i++) {
                Vec3 o = new Vec3(boss.random.nextGaussian(), boss.random.nextGaussian(), boss.random.nextGaussian()).normalize().scale(1.9);
                l.sendParticles(new Mote(0xDDEBFF, 1.6F, 9), at.x + o.x, at.y + o.y, at.z + o.z, 0, -o.x, -o.y, -o.z, 0.12);
            }
        }

        @Override
        public void active(int t) {
            off = true;
            if (t == 0 && orb != null && !orb.isRemoved()) {
                Vec3 way = boss.ahead(8).add(0, 1, 0).subtract(orb.middle()).normalize().scale(quick);
                orb.waits(0);
                orb.steer(way);
                orb.homes(boss.nearest(), 2.4);
                boss.say(SoundEvents.SHULKER_SHOOT, 4F, 0.5F);
                boss.say(SoundEvents.AMETHYST_BLOCK_RESONATE, 4F, 0.8F);
            }
            if (t > 8 && orb == null) boss.nextStage();
        }

        @Override
        public void stop() {
            if (off || orb == null) return;                         // broken off: it is gone, but not for long
            orb.end(null);
            orb = null;
            since = 9;
        }
    };

    /** Keeps its eyes on it, after it has sent it back. */
    private final LairMove<Moonshear> watch = new LairMove<>(this, "watch", 1, 90, 6, 6) {
        @Override
        public void active(int t) {
            if (orb == null) boss.nextStage();
        }
    };

    /** It has seen that before. */
    private final LairMove<Moonshear> bat = new LairMove<>(this, "bat", 5, 6, 1, 0) {
        @Override
        public void start() {
            super.start();
            boss.side(boss.random.nextBoolean() ? 1 : -1);
        }

        @Override
        public void windup(int t) {
            if (orb == null || orb.isRemoved()) return;
            Vec3 to = boss.body.now.tips().subtract(orb.middle());
            orb.steer(to.length() < 0.8 ? Vec3.ZERO : to.normalize().scale(Math.min(quick, to.length() / Math.max(1, 5 - t))));
        }

        @Override
        public void active(int t) {
            if (t != 1 || orb == null || orb.isRemoved()) return;
            quick = Math.min(1.25, quick * 1.2);
            LivingEntity e = boss.nearest();
            orb.turned(boss, (e == null ? boss.forward() : e.getBoundingBox().getCenter().subtract(orb.middle()).normalize()).scale(quick));
            orb.homes(e, 2.8);
            boss.burst(new Mote(0xFFFFFF, 3F, 7), orb.middle(), 16, 0.3, 0.3);
            boss.say(SoundEvents.SHEEP_SHEAR, 4F, 0.6F);
            boss.say(SoundEvents.AMETHYST_BLOCK_RESONATE, 4F, 1.7F);
        }

        @Override
        public void recover(int t) {
            if (t == 0) boss.startMove(watch);
        }
    };

    private final LairMove<Moonshear> daze = new LairMove<>(this, "daze", 9, STUN - 20, 12, 4) {
        @Override
        public void start() {
            super.start();
            boss.side(boss.random.nextBoolean() ? 1 : -1);
            boss.say(SoundEvents.RAVAGER_STUNNED, 4F, 0.5F);
        }

        @Override
        public void active(int t) {
            if (t == 5) {
                boss.say(SoundEvents.GENERIC_EXPLODE, 2F, 0.6F);
                boss.sand(boss.floor(boss.body.now.head()), 60);
                boss.shake(true);
            }
            if (t > 12 && boss.comesRound()) boss.nextStage();
        }
    };

    /** Once round itself, flat along the floor: it hurts nobody, and nobody is left standing there. */
    private final LairMove<Moonshear> fling = new LairMove<>(this, "fling", 6, 10, 8, 3) {
        private final Set<LivingEntity> gone = new HashSet<>();

        @Override
        public void start() {
            super.start();
            gone.clear();
            flung = boss.tickCount;
            boss.side(boss.random.nextBoolean() ? 1 : -1);
            boss.say(SoundEvents.SNIFFER_SNIFFING, 3F, 0.5F);
        }

        @Override
        public void active(int t) {
            if (t == 0) boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 4F, 0.4F);
            if (t % 2 == 0) boss.sand(boss.floor(boss.body.now.head()), 16);
            for (LivingEntity e : near(boss.position().add(0, 1.2, 0), 7, -1)) {
                Vec3 d = e.position().subtract(boss.position());
                double at = Math.toDegrees(Math.atan2(d.x * boss.forward().z - d.z * boss.forward().x, d.x * boss.forward().x + d.z * boss.forward().z)) * boss.side();
                double head = ShearBody.sweeps(t + 1), past = head - Mth.positiveModulo(at + 60, 360) + 60;
                if (past < 0 || !gone.add(e)) continue;
                boss.shove(e, away(e, 1.3, 0.55));
            }
        }

        @Override
        public void stop() {
            flung = boss.tickCount;
        }
    };

    /** Darts out and closes on where you were going. */
    private final LairMove<Moonshear> snip = snips();

    private LairMove<Moonshear> snips() {
        LairMove<Moonshear> m = new LairMove<>(this, "snip", 14, 9, 9, 7) {
            private boolean bitten, again;

            @Override
            public void start() {
                super.start();
                bitten = false;
                aims();
            }

            private void aims() {
                Vec3 d = boss.ahead(7).subtract(boss.position()).multiply(1, 0, 1);
                boss.spot(boss.position().add(d.length() < 5 ? (d.lengthSqr() < 0.1 ? boss.forward() : d.normalize()).scale(5) : d.length() > 12 ? d.normalize().scale(12) : d));
            }

            @Override
            public void windup(int t) {
                if (t < 4) aims();
                boss.turnTo(boss.position().add(boss.spot()), 16);
                if (t == 4) warn(boss.position().add(boss.spot()), 2.3, 13);
                if (t == 2) boss.say(SoundEvents.SHEEP_SHEAR, 3F, 0.7F);
            }

            @Override
            public void active(int t) {
                if (t == 4) {
                    boss.say(SoundEvents.IRON_TRAPDOOR_CLOSE, 3F, 0.6F);
                    boss.sand(boss.floor(boss.position().add(boss.spot())), 30);
                }
                if (bitten || t < 3 || t > 6) return;
                Vec3 at = boss.position().add(boss.spot());
                for (LivingEntity e : at(at.add(0, 0.8, 0), 2.2)) bitten |= boss.strike(e, 10, away(e, 0.8, 0.4));
            }

            @Override
            public void recover(int t) {
                if (t != 1) return;
                again = !again && act() > 0 && !bitten && far() > CLOSE && far() < 12;
                if (again) boss.startMove(this);                   // missed: once more
            }
        };
        m.suits(CLOSE, 13, 0, 180);
        return m;
    }

    /** Down on the floor with its jaws spread as wide as they go, and across the room. Over it, or out of its way. */
    private final LairMove<Moonshear> gate = gates();

    private LairMove<Moonshear> gates() {
        LairMove<Moonshear> m = new LairMove<>(this, "gate", 20, 20, 11, 8) {
            private final Set<LivingEntity> cut = new HashSet<>();
            private int more;

            @Override
            public void start() {
                super.start();
                cut.clear();
                if (!boss.lastMove().equals("gate") || more <= 0) more = 1 + act() / 2;
                aims();
            }

            private void aims() {
                Vec3 d = boss.ahead(12).subtract(boss.position()).multiply(1, 0, 1), way = d.lengthSqr() < 0.1 ? boss.forward() : d.normalize(), from = boss.position().subtract(boss.middle()).multiply(1, 0, 1);
                double b = from.dot(way), far = -b + Math.sqrt(Math.max(0, b * b - from.lengthSqr() + 14 * 14));
                boss.spot(boss.position().add(way.scale(Mth.clamp(far, 7, 14.5))));
            }

            @Override
            public void windup(int t) {
                if (t < 5) aims();
                boss.turnTo(boss.position().add(boss.spot()), 16);
                if (t == 5) {
                    Vec3 way = boss.spot().normalize();
                    lane(boss.position(), boss.position().add(boss.spot()).add(way.scale(4)), 7.4, 15, 1.1);
                    boss.say(SoundEvents.SHEEP_SHEAR, 4F, 0.4F);
                }
            }

            @Override
            public void active(int t) {
                if (t == 0) boss.say(SoundEvents.RAVAGER_ROAR, 3F, 0.7F);
                Vec3 h = boss.body.now.head(), way = boss.spot().normalize(), left = new Vec3(way.z, 0, -way.x);
                if (t < 15) {
                    boss.sand(boss.floor(h.add(left.scale(3.4)).add(way.scale(2))), 9);
                    boss.sand(boss.floor(h.add(left.scale(-3.4)).add(way.scale(2))), 9);
                }
                if (t == 14) {
                    boss.say(SoundEvents.IRON_TRAPDOOR_CLOSE, 4F, 0.4F);
                    boss.shake(false);
                }
                if (t > 16) return;
                for (LivingEntity e : boss.challengers()) {
                    Vec3 d = e.position().subtract(h);
                    double on = d.dot(way), off = Math.abs(d.dot(left));
                    if (on < -1.4 || on > 4.2 || off > 3.7 || e.getY() > boss.getY() + 1.15 || cut.contains(e)) continue;
                    cut.add(e);
                    boss.strike(e, 9, way.scale(0.9).add(left.scale(Math.signum(d.dot(left)) * 0.5)).add(0, 0.45, 0));
                }
            }

            @Override
            public void recover(int t) {
                if (t == 3 && --more > 0) boss.startMove(this);
            }
        };
        m.suits(4, 99, 0, 180);
        return m;
    }

    /** Goes under, and the sand heaps up over it on its way to you. Then its two points show; and then the rest. An arrow down there stops it. */
    private final LairMove<Moonshear> erupt = erupts();

    private LairMove<Moonshear> erupts() {
        LairMove<Moonshear> m = new LairMove<>(this, "erupt", 20, 38, 10, 7) {
            @Nullable
            private Field heap;
            private Vec3 at = Vec3.ZERO, goes = Vec3.ZERO;
            private boolean snapped;

            @Override
            public void start() {
                super.start();
                snapped = false;
                heap = null;
                at = boss.position();
                goes = Vec3.ZERO;
                boss.say(SoundEvents.SNIFFER_DIGGING, 3F, 0.5F);
            }

            @Override
            public void windup(int t) {
                if (t % 3 == 0) boss.sand(boss.position(), 20);
                if (t == 14) heap = Field.heap(boss, at, 2.2, 24);
            }

            @Override
            public void active(int t) {
                if (t < 13) {                                      // it comes on, but it cannot turn on the spot either
                    Vec3 d = boss.inside(boss.ahead(8), 2).subtract(at).multiply(1, 0, 1);
                    goes = goes.lerp(d.length() < 0.3 ? Vec3.ZERO : d.normalize().scale(Math.min(1.5, d.length() * 0.4)), 0.45);
                    at = boss.floor(boss.inside(at.add(goes), 2));
                    if (heap != null && !heap.isRemoved()) heap.setPos(at.x, at.y, at.z);
                    if (t % 2 == 0) boss.sand(at, 12);
                    if (t % 4 == 0) boss.level().playSound(null, at.x, at.y, at.z, SoundEvents.SNIFFER_DIGGING, boss.getSoundSource(), 2.4F, 0.5F);
                    return;
                }
                if (t == 13) {
                    boss.setPos(at.x, at.y, at.z);
                    if (heap != null) heap.discard();
                    warn(at, 2.9, ShearBody.UP - 13);
                }
                if (t == ShearBody.SHOWS) boss.say(SoundEvents.SHEEP_SHEAR, 4F, 0.5F);
                if (t == ShearBody.UP - 1) {
                    boss.say(SoundEvents.IRON_TRAPDOOR_CLOSE, 4F, 0.5F);
                    boss.sand(at, 90);
                    boss.shake(true);
                }
                if (snapped || t < ShearBody.UP - 1 || t > ShearBody.UP + 2) return;
                List<LivingEntity> all = near(at.add(0, 1.2, 0), 2.7, -1);
                snapped = !all.isEmpty();
                for (LivingEntity e : all) if (boss.strike(e, 12, Vec3.ZERO)) boss.sends(e, boss.landing(e), 0.8);
            }

            @Override
            public void stop() {
                if (heap != null) heap.discard();
                if (boss.stage() == BossMove.Stage.WINDUP) return;
                boss.setPos(at.x, at.y, at.z);
            }
        };
        m.suits(4, 99, 0, 180);
        return m;
    }

    /** Out of this hole, through the air and into another one, over your head or on it. */
    private final LairMove<Moonshear> leap = leaps();

    private LairMove<Moonshear> leaps() {
        LairMove<Moonshear> m = new LairMove<>(this, "leap", 24, 44, 10, 8) {
            private Vec3 to = Vec3.ZERO;
            private boolean landed;

            @Override
            public void start() {
                super.start();
                landed = false;
                aims();
            }

            private void aims() {
                Vec3 d = boss.ahead(26).subtract(boss.position()).multiply(1, 0, 1), way = d.lengthSqr() < 0.1 ? boss.forward() : d.normalize();
                to = boss.floor(boss.inside(boss.position().add(way.scale(Mth.clamp(d.length(), 9, 19))), 2.5));
                boss.spot(to);
            }

            @Override
            public void windup(int t) {
                if (t < 10) aims();
                boss.turnTo(to, 16);
                if (t == 10) {
                    warn(to, 3, 14 + (int) (44 * ShearBody.strikes(boss.spot())));
                    boss.say(SoundEvents.SNIFFER_DIGGING, 3F, 0.4F);
                }
                if (t > 12) boss.sand(boss.position(), 14);
            }

            @Override
            public void active(int t) {
                if (t == 2) {
                    boss.say(SoundEvents.RAVAGER_ROAR, 3F, 0.6F);
                    boss.sand(boss.position(), 90);
                    boss.shake(false);
                }
                double on = (t + 1) / 44.0;
                if (!landed && on >= ShearBody.strikes(boss.spot())) {
                    landed = true;
                    for (LivingEntity e : near(to.add(0, 1.2, 0), 3, -1)) boss.strike(e, 12, away(e, 0.2, 0).add(e.position().subtract(to).multiply(1, 0, 1).normalize().scale(0.9)).add(0, 0.5, 0));
                    boss.quake(to, 8, 5);
                    boss.say(SoundEvents.IRON_TRAPDOOR_CLOSE, 3F, 0.4F);
                }
                if (landed) boss.sand(to, 10);
            }

            @Override
            public void recover(int t) {
                if (t == 0) boss.setPos(to.x, to.y, to.z);
            }

            @Override
            public void stop() {
                if (landed) boss.setPos(to.x, to.y, to.z);
            }
        };
        m.suits(5, 99, 0, 180);
        return m;
    }

    /** Crabs have a great deal of crystal on them, and it does not keep it down for ever. */
    private final LairMove<Moonshear> cough = new LairMove<>(this, "cough", 22, 22, 10, 8) {
        @Override
        public void windup(int t) {
            if (t % 7 == 3) boss.say(SoundEvents.CAMEL_EAT, 4F, 0.4F);
        }

        @Override
        public void active(int t) {
            if (t % 4 != 0 || t > 16 + 4 * act()) return;
            Vec3 from = boss.body.now.tips(), to = t % 8 == 0 ? boss.floor(boss.ahead(14 + boss.random.nextInt(8))) : boss.floor(boss.inside(boss.prey().add(boss.random.nextGaussian() * 4.5, 0, boss.random.nextGaussian() * 4.5), 1));
            Vec3 way = Shot.lob(Shot.Kind.CRYSTAL, from, to, 0.42);
            int flies = (int) Math.max(8, to.subtract(from).horizontalDistance() / 0.42);
            warn(to, 1.9, flies);
            Shot.fire(boss, Shot.Kind.CRYSTAL, from, way, 6).big(1.6F).lands((s, on) -> {
                boss.burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.AMETHYST_BLOCK.defaultBlockState()), s.middle(), 40, 0.6, 0.3);
                if (on == null) for (LivingEntity e : at(s.middle(), 1.9)) boss.strike(e, 6, away(e, 0.4, 0.35));
            });
            boss.say(SoundEvents.LLAMA_SPIT, 4F, 0.5F);
            boss.burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.AMETHYST_BLOCK.defaultBlockState()), from, 12, 0.3, 0.2);
        }
    };

    private final LairMove<Moonshear> death = new LairMove<>(this, "death", 64, 54, 1, 0) {
        @Override
        public void windup(int t) {
            if (t % 12 == 0) {
                boss.say(SoundEvents.RAVAGER_HURT, 4F, 0.5F - t * 0.003F);
                boss.shake(false);
            }
            boss.sand(boss.position(), 8);
        }

        @Override
        public void active(int t) {
            if (t == 7) {
                boss.say(SoundEvents.GENERIC_EXPLODE, 3F, 0.5F);
                boss.sand(boss.floor(boss.body.now.head()), 90);
                boss.shake(true);
            }
            if (t > 20 && t % 3 == 0) for (int i = 0; i < 6; i++) boss.burst(new Mote(Mth.hsvToRgb((t * 0.03F + i * 0.13F) % 1, 0.6F, 1), 2.4F, 24), boss.body.now.spine[i], 4, 0.6, 0.04);
            if (t == 53) boss.end();
        }
    };

    @Override
    protected void clear() {
        super.clear();
        orb = null;
    }

    /** For checks: does it know the trick by now? */
    public boolean learned() {
        return learned;
    }

    @Nullable
    public Shot orb() {
        return orb;
    }
}
