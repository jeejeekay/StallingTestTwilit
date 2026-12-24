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
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The Moonshear: an antlion as long as a dune worm, in a crater on the Moon, that has been living on crabs. It never leaves the
 * ground altogether: it is wherever its hole is. Close by it throws you off, again and again, and steel does little to it, so you
 * keep your distance: arrows, and the little moon it makes between the points of its jaws. The first time it leaves them open: an
 * arrow into it and it goes off in its face, and down it comes. After that it keeps them shut over it. Strike the moon when it
 * comes for you and it goes back to it, with the same end; and after the first time it parries it once.
 *
 * It is pearl, whatever it does. The small lights along it are what to watch: before anything big every colour there is runs down
 * them, faster and faster; before anything small they flash.
 */
public class Moonshear extends Quarry {
    /** Where the move under way is aimed, from its hole. */
    private static final EntityDataAccessor<Vector3f> SPOT = SynchedEntityData.defineId(Moonshear.class, EntityDataSerializers.VECTOR3);
    /** Where its hole is, and how high above that whoever it is after stands. */
    private static final EntityDataAccessor<Float> HIGH = SynchedEntityData.defineId(Moonshear.class, EntityDataSerializers.FLOAT);
    /** The whole crater, up to the rim. */
    public static final double ARENA = 20;
    /** What it is fed on. The crab is Cataclysm's own; where that is not there, there is none. */
    public static String meal = "cataclysm:amethyst_crab";
    private static final String MEAL = "forlornfossil.meal";
    /** How near is too near, and how long before it does it again. */
    private static final double CLOSE = 5.4;
    private static final int AGAIN = 40;

    public final ShearBody body = new ShearBody();
    private final ShearBody.Frame frame = new ShearBody.Frame();
    /** How high the sand is heaped round its hole. */
    private double heap, heapO;
    @Nullable
    private Shot orb;
    private double quick;
    /** It has had one of them back already: from now on it returns each one this often. */
    private boolean learned;
    /** It has had one shot out of its jaws: from now on it keeps them shut. */
    private boolean wary, parried;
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
        entityData.define(HIGH, 0F);
    }

    public final Vec3 spot() {
        return new Vec3(entityData.get(SPOT));
    }

    /** Aims at this place, on the ground there. */
    private void spot(Vec3 at) {
        entityData.set(SPOT, floor(at).subtract(position()).toVector3f());
    }

    /** The floor and the slope round it. The spires that stand on them are not ground. */
    @Override
    public double ground(double x, double z, double near) {
        double base = home == null ? getY() : home.getY();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = Mth.floor(base) + 8, low = Mth.floor(base) - 6; y >= low; y--) {
            BlockState s = level().getBlockState(p.set(Mth.floor(x), y, Mth.floor(z)));
            if (s.isAir() || s.is(Blocks.AMETHYST_BLOCK) && level().getBlockState(p.below()).is(Blocks.AMETHYST_BLOCK)) continue;
            VoxelShape shape = s.getCollisionShape(level(), p);
            if (!shape.isEmpty()) return y + shape.max(Direction.Axis.Y);
        }
        return near;
    }

    /** A direction, along the floor. */
    private Vec3 flat(Vec3 d) {
        Vec3 f = d.multiply(1, 0, 1);
        return f.lengthSqr() < 0.01 ? forward() : f.normalize();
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
        body.floor = (x, z) -> ground(getX() + x, getZ() + z, getY()) - getY();
        body.pose(move, stage, t, n, asleep(), spot(), forward().scale(8).add(0, entityData.get(HIGH), 0), side(), tickCount);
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
        return 13.5;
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
        learned = wary = false;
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
        if (tickCount % 2 == 0) {
            Vec3 to = prey().subtract(position());
            entityData.set(HIGH, (float) Mth.clamp(to.y * 8 / Math.max(5, to.horizontalDistance()), -5, 8));
        }
        if (move() == null || doing("orb") || doing("watch") || doing("blades") || doing("moonfall") || doing("wake") || stage() == BossMove.Stage.RECOVER && !doing("fling")) turnTo(prey(), 9);
        crowds();
    }

    /** Somebody has come too close, and it is doing nothing that matters: off with them. */
    private void crowds() {
        if (tickCount < flung + AGAIN || !(move() == null || doing("watch") || doing("blades") || doing("moonfall") || doing("orb") && stage() != BossMove.Stage.WINDUP || stage() == BossMove.Stage.RECOVER && !doing("daze") && !move().whole() && !doing("fling"))) return;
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
        if (orb.owner() == this) {                                 // it hangs a little as it comes to you: time to strike it
            LivingEntity e = nearest();
            Vec3 v = orb.getDeltaMovement();
            if (e != null && v.lengthSqr() > 0.01 && !(doing("orb") && stage() == BossMove.Stage.WINDUP)) orb.steer(v.normalize().scale(quick * Mth.clamp(orb.middle().distanceTo(e.getBoundingBox().getCenter()) / 7, 0.55, 1)));
            return;
        }
        Vec3 to = body.now.mouth().subtract(orb.middle());
        double far = to.length();
        if (far > 0.1) orb.steer(to.scale(quick / far));
        if (doing("bat") && !parried) {
            if (far < 3 || stage() == BossMove.Stage.ACTIVE && stageTicks() >= 3) parries();
        } else if (returns > 0 && !doing("daze") && far < quick * 6 + 3) {
            returns--;
            startMove(bat);
        } else if (far < 1.7) home();
    }

    /** Off the flat of its jaws, without a stop. */
    private void parries() {
        parried = true;
        quick = 0.62 + 0.05 * act();
        LivingEntity e = nearest();
        orb.turned(this, (e == null ? forward() : e.getBoundingBox().getCenter().subtract(orb.middle()).normalize()).scale(quick));
        orb.homes(e, 3);
        burst(new Mote(0xFFFFFF, 3.4F, 7, Mote.STAR), orb.middle(), 8, 0.3, 0.25);
        burst(new Mote(0x9BF2EA, 2.6F, 14, Mote.SHARD), orb.middle(), 16, 0.3, 0.35);
        say(SoundEvents.SHIELD_BLOCK, 4F, 0.7F);
        say(SoundEvents.AMETHYST_BLOCK_RESONATE, 4F, 1.7F);
        shake(false);
    }

    /** An arrow has gone into it before it was done, right between its open jaws. It will not leave them open again. */
    private void chokes(@Nullable LivingEntity by) {
        if (orb == null) return;
        Vec3 at = orb.middle();
        Shot was = orb;
        orb = null;
        was.end(null);
        wary = true;
        goesOff(at, by);
    }

    /** What it has between its jaws goes off, and down it comes. */
    private void goesOff(Vec3 at, @Nullable LivingEntity by) {
        burst(new Mote(0xDDEBFF, 5F, 14), at, 30, 0.5, 0.5);
        burst(new Mote(0x9BF2EA, 3F, 20, Mote.SHARD), at, 26, 0.5, 0.5);
        burst(ParticleTypes.FLASH, at, 1, 0, 0);
        burst(ParticleTypes.EXPLOSION, at, 3, 0.6, 0);
        say(SoundEvents.GENERIC_EXPLODE, 3F, 1.3F);
        shake(true);
        if (dying()) return;
        take(getMaxHealth() * 0.05F, by);
        if (!dying() && !isRemoved()) startMove(daze);
    }

    /** Someone has struck it: back it goes. */
    @Override
    public boolean returned(Shot shot, LivingEntity by) {
        if (shot != orb) return false;
        if (shot.owner() != this) return true;
        if (doing("orb") && stage() == BossMove.Stage.WINDUP) {    // still in the making
            if (side() > 0 && stageTicks() > 8) chokes(by);
            return true;
        }
        quick = Math.min(1.1, quick * 1.5);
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
        learned = true;
        goesOff(at, by);
    }

    // ------------------------------------------------------------------ being hurt

    /** Arrows do what they do anywhere; steel does half of it, until it lies there. */
    @Override
    protected float suffers(DamageSource source, float amount, @Nullable Vec3 from) {
        if (doing("wake")) return 0;
        if (doing("daze")) return amount * 1.6F;
        if (!shot(source)) return amount * 0.5F;
        if (doing("orb") && stage() == BossMove.Stage.WINDUP && side() > 0 && stageTicks() > 8 && orb != null && meets(source, orb.middle(), 1.5)) {
            chokes(source.getEntity() instanceof LivingEntity l ? l : null);
            return amount;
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
        leads("fling", "moonfall", "blades", "gate", "orb");
        leads("gate", "snip", "leap");
        leads("snip", "gate", "blades");
        leads("erupt", "blades", "moonfall");
        leads("leap", "snip", "fling");
        leads("blades", "snip", "erupt");
        leads("moonfall", "gate", "erupt");
        leads("prism", "snip", "gate");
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
        may(erupt, 2.5);
        may(leap, 2.5);
        may(blades, 3);
        may(moonfall, 3);
        may(prism, act() > 0 ? 3 : 0);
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
            learned = wary = false;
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
                boss.say(SoundEvents.AMETHYST_CLUSTER_BREAK, 3F, 0.7F);
                boss.burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.AMETHYST_BLOCK.defaultBlockState()), boss.body.now.mouth(), 24, 0.5, 0.2);
                boss.burst(new Mote(0xC89CFF, 3.4F, 26, Mote.SHARD), boss.body.now.tips(), 16, 0.4, 0.3);
            }
            if (t > 8 && t < 36 && t % 2 == 0) {                   // crumbs, all the way down
                boss.burst(new Mote(t % 4 == 0 ? 0xE6D2FF : 0x8A5CD0, 2.4F, 28, t % 4 == 0 ? Mote.SHARD : Mote.GRAIN), boss.body.now.mouth(), 7, 0.6, 0.1);
            }
            if (t == 38) {
                boss.say(SoundEvents.RAVAGER_ROAR, 4F, 0.5F);
                boss.say(SoundEvents.AMETHYST_BLOCK_RESONATE, 4F, 0.5F);
                boss.shake(true);
            }
        }
    };

    /** The one that matters: a little moon between the points of its jaws, and then at you. */
    private final LairMove<Moonshear> ball = new LairMove<>(this, "orb", 46, 100, 8, 6) {
        private boolean off;

        @Override
        public void start() {
            super.start();
            since = 0;
            off = false;
            boss.side(wary ? -1 : 1);                              // open, or shut
        }

        @Override
        public void windup(int t) {
            if (t == 4) {
                orb = Shot.fire(boss, Shot.Kind.MOON, boss.body.now.tips(), Vec3.ZERO, 8).waits(44).lives(170).lands((s, on) -> {
                    if (on == boss) home();
                    else if (off && s.owner() == boss) Field.ring(boss, boss.floor(s.position()), 4, 9, glow, 4);
                });
                quick = 0.6 + 0.05 * act();
                returns = learned ? 1 : 0;
            }
            if (t % 6 == 4) boss.say(SoundEvents.AMETHYST_BLOCK_CHIME, 4F, 0.5F + t * 0.03F);
            if (orb == null || orb.isRemoved()) return;
            Vec3 at = boss.side() > 0 ? boss.body.now.tips() : boss.body.now.mouth().lerp(boss.body.now.tips(), 0.4);
            orb.setPos(at.x, at.y - orb.getBbHeight() / 2, at.z);
            if (t % 9 == 0 && boss.side() > 0) boss.burst(new Mote(0xFFFFFF, 3F, 8, Mote.STAR), at, 3, 0.5, 0.05);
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
                orb.homes(boss.nearest(), 2.6);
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
    private final LairMove<Moonshear> bat = new LairMove<>(this, "bat", 4, 6, 1, 0) {
        @Override
        public void start() {
            super.start();
            parried = false;
            boss.side(boss.random.nextBoolean() ? 1 : -1);
        }

        @Override
        public void active(int t) {
            if (t == 0) boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 4F, 0.6F);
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
                boss.spot(boss.position().add(d.length() < 5 ? (d.lengthSqr() < 0.1 ? boss.forward() : d.normalize()).scale(5) : d.length() > 14 ? d.normalize().scale(14) : d));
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
                for (LivingEntity e : at(at.add(0, 0.9, 0), 2.3)) bitten |= boss.strike(e, 10, away(e, 0.8, 0.4));
            }

            @Override
            public void recover(int t) {
                if (t != 1) return;
                again = !again && act() > 0 && !bitten && far() > CLOSE && far() < 14;
                if (again) boss.startMove(this);                   // missed: once more
            }
        };
        m.suits(CLOSE, 15, 0, 180);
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
                double b = from.dot(way), far = -b + Math.sqrt(Math.max(0, b * b - from.lengthSqr() + 19 * 19));
                boss.spot(boss.position().add(way.scale(Mth.clamp(far, 7, 19))));
            }

            @Override
            public void windup(int t) {
                if (t < 5) aims();
                boss.turnTo(boss.position().add(boss.spot()), 16);
                if (t == 5) {
                    Vec3 way = boss.flat(boss.spot());
                    lane(boss.position(), boss.position().add(boss.spot()).add(way.scale(3)), 7.4, 15, 1.4);
                    boss.say(SoundEvents.SHEEP_SHEAR, 4F, 0.4F);
                }
            }

            @Override
            public void active(int t) {
                if (t == 0) boss.say(SoundEvents.RAVAGER_ROAR, 3F, 0.7F);
                Vec3 h = boss.body.now.head(), way = boss.flat(boss.spot()), left = new Vec3(way.z, 0, -way.x);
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
                    if (on < -1.4 || on > 4.2 || off > 3.7 || e.getY() > h.y + 0.15 || e.getY() < h.y - 3 || cut.contains(e)) continue;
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
                    goes = goes.lerp(d.length() < 0.3 ? Vec3.ZERO : d.normalize().scale(Math.min(2, d.length() * 0.4)), 0.45);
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
                to = boss.floor(boss.inside(boss.position().add(way.scale(Mth.clamp(d.length(), 9, 24))), 2.5));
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

    /**
     * Two blades of light off the crossed edges of its jaws. They go out wide on either side of you, along the ground and up the slope,
     * meet where you are going, and come home the same way round. Between them is a good place; over them is another.
     */
    private final LairMove<Moonshear> blades = blade();

    private LairMove<Moonshear> blade() {
        LairMove<Moonshear> m = new LairMove<>(this, "blades", 22, 14, 8, 6) {
            private static final double PACE = 0.72, OUT = 0.62;
            private Vec3 way = Vec3.ZERO;
            private double far;

            @Override
            public void start() {
                super.start();
                boss.side(boss.random.nextBoolean() ? 1 : -1);
            }

            @Override
            public void windup(int t) {
                if (t == 2) boss.say(SoundEvents.GRINDSTONE_USE, 3F, 0.8F);
                if (t > 4 && t % 3 == 0) boss.burst(new Mote(0x9BF2EA, 2.4F, 10, Mote.STAR), boss.body.now.tips(), 3, 0.4, 0.15);
                if (t != 7) return;
                Vec3 d = boss.ahead(26).subtract(boss.position()).multiply(1, 0, 1);
                way = boss.flat(d);
                far = Mth.clamp(d.length() + 0.5, 8, 21);
                for (int s = -1; s <= 1; s += 2) {                 // the way out, in short straight pieces
                    Vec3 at = boss.position().add(way.scale(2)), go = way.yRot((float) (s * Math.asin(0.5 / OUT)));
                    double turn = -s * 2 * Math.asin(0.5 / OUT) / 5, step = 2 * far * OUT * Math.sin(Math.abs(turn) / 2);
                    go = go.yRot((float) (turn / 2));
                    for (int i = 0; i < 5; i++) {
                        Vec3 on = at.add(go.scale(step));
                        lane(at, on, 2, 15 + (int) (i * step / PACE), PACE);
                        at = on;
                        go = go.yRot((float) turn);
                    }
                }
            }

            @Override
            public void active(int t) {
                if (t != 1) return;
                boss.say(SoundEvents.SHEEP_SHEAR, 5F, 0.5F);
                boss.say(SoundEvents.TRIDENT_THROW, 4F, 0.6F);
                double r = far * OUT;
                for (int s = -1; s <= 1; s += 2) {
                    Vec3 go = way.yRot((float) (s * Math.asin(0.5 / OUT))).scale(PACE), from = boss.floor(boss.position().add(way.scale(2))).add(0, 0.9, 0);
                    Shot.fire(boss, Shot.Kind.GLAIVE, from, go, 7).hugs(0.75).curves(-s * PACE / r).pierces().lives((int) (Math.PI * 2 * r / PACE));
                }
            }
        };
        m.suits(6, 99, 0, 180);
        return m;
    }

    /**
     * Its jaws into the ground like a shovel, and up over its back with them: one lump of the Moon after another, each a little further
     * along the way you are going. The last is the largest, and the floor carries it on.
     */
    private final LairMove<Moonshear> moonfall = falls();

    private LairMove<Moonshear> falls() {
        LairMove<Moonshear> m = new LairMove<>(this, "moonfall", 24, 34, 8, 8) {
            private int lumps() {
                return 4;
            }

            @Override
            public void windup(int t) {
                if (t == 5) boss.say(SoundEvents.SNIFFER_DIGGING, 4F, 0.5F);
                if (t > 4 && t < 16 && t % 2 == 0) boss.sand(boss.floor(boss.body.now.tips()), 16);
                if (t == 17) boss.say(SoundEvents.RAVAGER_ROAR, 3F, 0.8F);
            }

            @Override
            public void active(int t) {
                if (t % 6 != 1 || t / 6 > lumps()) return;
                boolean last = t / 6 == lumps();
                Vec3 from = boss.body.now.tips(), aim = boss.prey();
                int flies = (int) Math.max(18, aim.subtract(from).horizontalDistance() / 0.7);
                Vec3 to = boss.floor(boss.ahead(flies * (last ? 0.9 : 0.65 + 0.1 * boss.random.nextInt(5))));
                float big = last ? 2.1F : 1.25F;
                double wide = last ? 3 : 2.1;
                warn(to, wide, flies);
                Vec3 way = Shot.lob(Shot.Kind.CLOD, from, to, to.subtract(from).horizontalDistance() / flies);
                Shot.fire(boss, Shot.Kind.CLOD, from, way, 0).pierces().big(big).lands((s, on) -> {
                    Vec3 at = boss.floor(s.middle());
                    boss.sand(at, last ? 90 : 40);
                    boss.burst(new Mote(0xDDEBFF, 3F, 18, Mote.SHARD), at.add(0, 0.4, 0), last ? 26 : 12, wide * 0.3, 0.35);
                    boss.level().playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE, boss.getSoundSource(), last ? 3F : 1.8F, last ? 0.6F : 1F);
                    for (LivingEntity e : near(at.add(0, 1, 0), wide, -1)) boss.strike(e, last ? 9 : 7, e.position().subtract(at).multiply(1, 0, 1).normalize().scale(0.7).add(0, 0.45, 0));
                    if (last) boss.quake(at, 9, 5);
                    else boss.ripples(at, 3);
                });
                boss.say(SoundEvents.LLAMA_SPIT, 4F, 0.5F);
                boss.sand(from, 14);
            }
        };
        m.suits(6, 99, 0, 180);
        return m;
    }

    /**
     * Three crystals out of its throat, round where you stand; then its light into the first of them, and from one to the next, and they
     * draw together. Over the light, or break a crystal: then it all runs back up into its face.
     */
    private final LairMove<Moonshear> prism = prisms();

    private LairMove<Moonshear> prisms() {
        LairMove<Moonshear> m = new LairMove<>(this, "prism", 20, 112, 10, 8) {
            private static final int LIT = 40, CLOSES = 62, SHUT = 104;
            private final Prop[] all = new Prop[3];
            private final Vec3[] stand = new Vec3[3];
            private Vec3 mid = Vec3.ZERO;

            @Override
            public void start() {
                super.start();
                java.util.Arrays.fill(all, null);
                boss.say(SoundEvents.AMETHYST_BLOCK_CHIME, 4F, 0.5F);
            }

            @Override
            public void windup(int t) {
                if (t % 6 == 3) boss.say(SoundEvents.CAMEL_EAT, 4F, 0.4F);
            }

            private boolean stands() {
                for (Prop p : all) if (p == null || p.isRemoved()) return false;
                return boss.move() == this && !boss.dying();
            }

            private Vec3 lamp(int i) {
                return all[i].position().add(0, 0.8, 0);
            }

            private void leg(int from, int to, int warn, int live) {
                IGoByJake.forlornfossil.entity.Ray.cast(boss, () -> !stands() ? null : new Vec3[]{from < 0 ? boss.body.now.tips() : lamp(from), lamp(to)}, 0.4, warn, live, 0x9BF2EA, 5).through();
            }

            @Override
            public void active(int t) {
                if (t == 0) {
                    mid = boss.inside(boss.ahead(20), 7);
                    double a = boss.random.nextDouble() * Math.PI * 2;
                    for (int i = 0; i < 3; i++) stand[i] = boss.floor(boss.inside(mid.add(Math.cos(a + i * Math.PI * 2 / 3) * 6.5, 0, Math.sin(a + i * Math.PI * 2 / 3) * 6.5), 0.5));
                    boss.spot(stand[0]);
                }
                if (t < 18 && t % 6 == 1) {
                    int i = t / 6;
                    Vec3 from = boss.body.now.tips();
                    warn(stand[i], 1.3, 16);
                    Shot.fire(boss, Shot.Kind.CRYSTAL, from, Shot.lob(Shot.Kind.CRYSTAL, from, stand[i], stand[i].subtract(from).horizontalDistance() / 16), 4).pierces().big(1.8F);
                    boss.say(SoundEvents.LLAMA_SPIT, 4F, 0.6F);
                    boss.burst(new Mote(0x9BF2EA, 2.6F, 14, Mote.SHARD), from, 10, 0.3, 0.25);
                }
                for (int i = 0; i < 3; i++) if (t == i * 6 + 17) {
                    boss.around(stand[i]);
                    all[i] = Prop.put(boss, Prop.Kind.PRISM, stand[i], boss.random.nextInt(360)).floats();
                    boss.burst(new Mote(0x9BF2EA, 3F, 18, Mote.SHARD), stand[i].add(0, 0.5, 0), 16, 0.4, 0.3);
                }
                if (t < LIT) {
                    boss.turnTo(boss.position().add(boss.spot()), 9);
                    return;
                }
                if (!stands()) {                                    // somebody has broken one
                    boss.nextStage();
                    return;
                }
                if (t == LIT) {
                    leg(-1, 0, 8, SHUT - LIT - 8);
                    leg(0, 1, 14, SHUT - LIT - 14);
                    leg(1, 2, 20, SHUT - LIT - 20);
                    leg(2, 0, 26, SHUT - LIT - 26);
                    boss.say(SoundEvents.BEACON_ACTIVATE, 4F, 1.4F);
                }
                if (t % 8 == 0) boss.say(SoundEvents.AMETHYST_BLOCK_RESONATE, 4F, 0.7F + (t - LIT) * 0.012F);
                if (t > CLOSES && t < SHUT) for (int i = 0; i < 3; i++) {
                    Vec3 p = boss.floor(stand[i].lerp(mid, part(t - CLOSES, SHUT - CLOSES) * 0.86));
                    all[i].setPos(p.x, p.y, p.z);
                    if (t % 4 == 0) boss.sand(p, 5);
                }
                boss.spot(all[0].position());
                boss.turnTo(all[0].position(), 5);
                if (t == SHUT) {
                    for (Prop p : all) p.crumble(null);
                    boss.nextStage();
                }
            }

            @Override
            public void stop() {
                for (Prop p : all) if (p != null && !p.isRemoved()) p.crumble(null);
            }
        };
        m.suits(6, 99, 0, 180);
        return m;
    }

    /** Whatever of its own already stands there makes way. */
    private void around(Vec3 at) {
        for (Prop p : props(Prop.Kind.PRISM)) if (p.position().distanceTo(at) < 1) p.discard();
    }

    @Override
    public void broken(Prop prop, @Nullable LivingEntity by) {
        if (by == null || !doing("prism")) return;
        burst(new Mote(0x9BF2EA, 3.4F, 16, Mote.SHARD), body.now.tips(), 24, 0.5, 0.4);
        burst(ParticleTypes.FLASH, body.now.tips(), 1, 0, 0);
        say(SoundEvents.RAVAGER_HURT, 4F, 0.6F);
        take(getMaxHealth() * 0.025F, by);
        waits(16);
    }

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

    /** For checks: does it keep its jaws shut? */
    public boolean wary() {
        return wary;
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
