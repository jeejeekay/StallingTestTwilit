package IGoByJake.forlornfossil.earth;

import IGoByJake.forlornfossil.ForlornFossil;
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
import IGoByJake.forlornfossil.entity.Harm;
import IGoByJake.forlornfossil.entity.Ray;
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
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.List;

/**
 * The Driftback: a snapping turtle that has been mistaken for an island for so long that it has trees.
 * <p>
 * You fight it standing on it. The head comes over the front rim, the tail over the back one, the flippers over the sides;
 * whatever it brings aboard can be hit, and when it bites and misses, its chin is on the deck. Later it stops waiting for
 * you to fall off: it rolls, it goes under with you on its back, and in the end it jumps.
 * <p>
 * The entity itself stays in the middle of the deck and cannot be touched; all there is to hit are its boxes.
 */
public class Driftback extends Quarry {
    /** From the middle of the deck: where the move under way is aimed, and where the one it is after is. How far under it is, 0 to 1. */
    private static final EntityDataAccessor<Vector3f> SPOT = SynchedEntityData.defineId(Driftback.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Vector3f> EYES = SynchedEntityData.defineId(Driftback.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Float> SUNK = SynchedEntityData.defineId(Driftback.class, EntityDataSerializers.FLOAT);
    public static final double ARENA = 17;
    private static final int HEAD = 0, LURE = 1, NECK = 2, FLIPPER = 4, TAIL = 8, WATER = 0x7FD4E8, HIGH = 4;

    public final TurtleBody body = new TurtleBody();
    private final TurtleBody.Frame frame = new TurtleBody.Frame();
    private int stripped, sea = DriftIsle.SEA, more;
    private boolean bit;
    @Nullable
    private BossMove<?> after;

    public Driftback(EntityType<? extends Driftback> type, Level level) {
        super(type, level, 0x58E0B0);
        barColour(BossEvent.BossBarColor.GREEN);
        noPhysics = true;
        setNoGravity(true);
    }

    public static AttributeSupplier.Builder attributes() {
        return PhasedBoss.attributes().add(Attributes.MAX_HEALTH, 520).add(Attributes.ARMOR, 6);
    }

    // ------------------------------------------------------------------ body

    @Override
    protected BossPart[] createParts() {
        BossPart[] all = new BossPart[11];
        all[HEAD] = new BossPart(this, 3.2F, 2.6F);
        all[LURE] = new BossPart(this, 1.4F, 1.1F);
        all[NECK] = new BossPart(this, 2.2F, 2.2F);
        all[NECK + 1] = new BossPart(this, 2.2F, 2.2F);
        for (int i = 0; i < 4; i++) all[FLIPPER + i] = new BossPart(this, 3.0F, 1.6F);
        for (int i = 0; i < 3; i++) all[TAIL + i] = new BossPart(this, 2.0F, 1.6F);
        return all;
    }

    @Override
    protected void placeParts(BossPart[] parts) {
        TurtleBody.Frame f = body.now;
        if (f.neck[0] == null) return;
        parts[HEAD].middle(f.head().add(f.headWay.scale(0.6)));
        parts[LURE].middle(f.head().add(f.headWay.scale(1.7)).subtract(f.headUp.scale(0.5 + f.jaw * 0.7)));
        parts[NECK].middle(f.neck[7]);
        parts[NECK + 1].middle(f.neck[4]);
        for (int i = 0; i < 4; i++) parts[FLIPPER + i].middle(f.tip[i].lerp(f.elbow[i], 0.2));
        for (int i = 0; i < 3; i++) parts[TAIL + i].middle(f.tail[3 + i * 3]);
    }

    private Vec3 spot() {
        return new Vec3(entityData.get(SPOT));
    }

    private void spot(Vec3 rel) {
        entityData.set(SPOT, rel.toVector3f());
    }

    /** What the deck is tipped by just now, in degrees; + is down toward +x. */
    private double tip(int stage, double t, double n) {
        return stage != 1 ? 0 : side() * 15 * Math.sin(t / n * Math.PI * 2) * Math.min(1, t / 12);
    }

    @Override
    protected void live(String move, int stage, double t, double n) {
        body.pose(move, stage, t, n, asleep(), spot(), new Vec3(entityData.get(EYES)), side(), entityData.get(SUNK), tickCount);
        body.tick(position(), !asleep() && !(move.equals("wake") && stage == 0));
        if (level().isClientSide && !asleep() && (move.equals("roll") || move.equals("dive")))
            IGoByJake.forlornfossil.client.Shake.aboard(position(), ARENA + 3, move.equals("roll") ? tip(stage, t, n) : 3 * Math.sin(tickCount * 0.06));
    }

    @Override
    public void draw(float partial, float age, Pieces.Sink out) {
        if (!body.ready() || asleep()) return;
        frame.between(body.before, body.now, partial);
        TurtleBody.place(frame, position(), age, 0.8, out);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(42);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean touches(AABB box) {
        for (BossPart p : boxes()) if (p.getBoundingBox().intersects(box)) return true;
        return false;
    }

    @Override
    protected double arena() {
        return ARENA;
    }

    @Override
    protected double wakesAt() {
        return 11;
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
        stripped = 0;
        sea = DriftIsle.SEA;
        entityData.set(SUNK, 0F);
        after = null;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (isRemoved()) return;
        Vec3 m = middle();
        setPos(m.x, m.y, m.z);
        setDeltaMovement(Vec3.ZERO);
        setYRot(0);
        if (tickCount % 3 == 0) entityData.set(EYES, prey().subtract(m).toVector3f());
        if (asleep()) return;
        if (!doing("dive") && sea > DriftIsle.SEA && tickCount % 4 == 0) tide(sea - 1);          // whatever cut it short, the sea goes back
        for (LivingEntity e : challengers()) if (e.getY() < m.y - 24) {                          // nobody drowns in the abyss for this
            e.teleportTo(m.x, m.y + 1, m.z);
            e.fallDistance = 0;
        }
    }

    // ------------------------------------------------------------------ the deck and the sea

    private BlockPos centre() {
        return BlockPos.containing(middle());
    }

    /** Shakes off sand and trees out to this far. */
    private void strip(int to) {
        BlockPos c = centre();
        for (int x = -20; x <= 20; x++) for (int z = -20; z <= 20; z++) {
            double r = Math.sqrt(x * x + z * z);
            if (r < stripped || r >= to) continue;
            for (int y = 13; y >= DriftIsle.SEA; y--) {
                BlockPos p = c.offset(x, y, z);
                BlockState now = level().getBlockState(p), shell = DriftIsle.shell(x, y, z), want = shell != null ? shell : Blocks.AIR.defaultBlockState();
                if (now == want || shell == null && (now.isAir() || !now.getFluidState().isEmpty())) continue;
                if (shell == null && now.is(Blocks.LIGHT)) continue;
                if (random.nextInt(6) == 0) burst(new BlockParticleOption(ParticleTypes.BLOCK, now), Vec3.atCenterOf(p), 6, 0.4, 0.2);
                mess.quiet(level(), p, want);
            }
        }
        stripped = to;
    }

    /** Brings the sea to this height over the deck, sloping away outside it. */
    private void tide(int to) {
        BlockPos c = centre();
        boolean up = to > sea;
        BlockState swell = ForlornFossil.SWELL.get().defaultBlockState();
        for (int x = -27; x <= 27; x++) for (int z = -27; z <= 27; z++) {
            double r = Math.sqrt(x * x + z * z), less = Math.max(0, r - ARENA - 1) * 0.75;
            if (r > 27) continue;
            int a = Mth.floor((up ? sea : to) - less) + 1, b = Mth.floor((up ? to : sea) - less);
            for (int y = Math.max(DriftIsle.SEA + 1, a); y <= b; y++) {
                BlockPos p = c.offset(x, y, z);
                BlockState s = level().getBlockState(p);
                if (up) {
                    if (s.isAir() || s.is(Blocks.LIGHT)) mess.quiet(level(), p, swell);
                } else if (s.is(ForlornFossil.SWELL.get())) {                     // open air again, not the trees it once had
                    BlockState was = mess.was(p);
                    mess.quiet(level(), p, was != null && was.is(Blocks.LIGHT) ? was : Blocks.AIR.defaultBlockState());
                }
            }
        }
        sea = to;
    }

    public int sea() {
        return sea;
    }

    public boolean bared() {
        return stripped > 18;
    }

    // ------------------------------------------------------------------ the fight

    @Override
    protected List<BossPhase<?>> createPhases() {
        return List.of(new Act<>(this, "adrift", 0.67, this::choose, () -> { }, () -> { }), new Act<>(this, "under way", 0.34, this::choose, () -> { }, () -> falls(dive)),
                new Act<>(this, "overboard", -1, this::choose, () -> { }, () -> falls(breach)));
    }

    private void falls(BossMove<?> then) {
        after = then;
        side(random.nextBoolean() ? 1 : -1);
        startMove(daze);
    }

    private BossMove<?> choose() {
        if (after != null) {
            BossMove<?> m = after;
            after = null;
            return m;
        }
        Vec3 p = prey().subtract(middle());
        int act = phaseIndex();
        boolean ahead = p.z > -3;
        may(snap, ahead ? 10 : 0);
        may(slam, 6);
        may(lash, p.z < 1 ? 9 : 1);
        may(gape, p.z > 2 ? 4 : 1);
        may(jet, 4);
        may(spout, 4);
        may(boarders, critters(Critter.Kind.CRABLET).size() < 3 ? 3 : 0);
        if (act > 0) {
            may(roll, 5);
            may(dive, 4);
            may(drum, 5);
        }
        if (act > 1) may(breach, 6);
        return pick();
    }

    public boolean open() {
        return (doing("snap") || doing("worry")) && stage() == BossMove.Stage.RECOVER || doing("daze") && stage() != BossMove.Stage.WINDUP;
    }

    @Override
    protected float suffers(DamageSource source, float amount, @Nullable Vec3 from) {
        if (doing("wake")) return 0;
        int on = struck();
        if (doing("gape") && stage() == BossMove.Stage.ACTIVE && (on == LURE || on == HEAD)) {      // it had not thought of that
            say(SoundEvents.SLIME_ATTACK, 3F, 0.5F);
            if (pain + amount * 2.2F > 34) falls(null);
            return amount * 2.2F;
        }
        if (on == HEAD || on == LURE) return amount * (open() ? 1.35F : 0.9F);
        return amount * (on >= TAIL ? 0.4F : on >= FLIPPER ? 0.5F : 0.65F);
    }

    @Override
    protected void wounded(DamageSource source, float amount) {
        say(SoundEvents.TURTLE_HURT, 3F, 0.4F);
    }

    /** Where the one it is after stands, within reach of the head. */
    private Vec3 aim() {
        Vec3 p = prey().subtract(middle()).multiply(1, 0, 1);
        p = new Vec3(p.x, 0, Math.max(p.z, -1.5));
        Vec3 out = p.subtract(TurtleBody.NAPE).multiply(1, 0, 1);
        if (out.length() > 16.5) p = TurtleBody.NAPE.multiply(1, 0, 1).add(out.normalize().scale(16.5));
        return p.length() > 15 ? p.normalize().scale(15) : p;
    }

    private Vec3 deck(Vec3 rel) {
        return floor(middle().add(rel));
    }

    private void splash(Vec3 at, int n, double wide) {
        burst(ParticleTypes.SPLASH, at, n, wide, 0.4);
        burst(ParticleTypes.CLOUD, at, n / 8, wide * 0.6, 0.08);
        say(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 3F, 0.5F);
    }

    private final LairMove<Driftback> wake = new LairMove<>(this, "wake", 54, 64, 20, 14) {
        @Override
        public void windup(int t) {
            if (t % 12 == 0) {
                boss.say(SoundEvents.GENERIC_EXPLODE, 2F, 0.4F);
                boss.shake(t > 20);
            }
            if (t >= 14 && t % 2 == 0) strip(1 + (t - 14) / 2);
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                strip(22);
                splash(boss.middle().add(0, -2, 19), 200, 3);
            }
            if (t != 20) return;
            boss.say(SoundEvents.RAVAGER_ROAR, 6F, 0.35F);
            boss.say(SoundEvents.ELDER_GUARDIAN_CURSE, 4F, 0.5F);
            boss.shake(true);
        }
    };

    /** Rears back, and the whole neck comes down over the rim. What it bites it lets go; what it misses, it lies on. */
    private final LairMove<Driftback> snap = new LairMove<>(this, "snap", 27, 9, 64, 12) {
        @Override
        public void start() {
            super.start();
            more = boss.phaseIndex();
            bit = false;
        }

        @Override
        public void windup(int t) {
            if (t < 20) spot(aim());
            if (t == 9) {
                Field.mark(boss, deck(spot()), 2.3, 19, glow, 0);
                boss.say(SoundEvents.TURTLE_AMBIENT_LAND, 4F, 0.3F);
            }
        }

        @Override
        public void active(int t) {
            bites(t);
        }

        @Override
        public void recover(int t) {
            rests(t);
        }
    };

    /** And again, without the ceremony. */
    private final LairMove<Driftback> worry = new LairMove<>(this, "worry", 15, 9, 64, 12) {
        @Override
        public void windup(int t) {
            if (t < 10) spot(aim());
            if (t == 1) Field.mark(boss, deck(spot()), 2.3, 14, glow, 0).follows(boss.nearest() == null ? boss : boss.nearest());
        }

        @Override
        public void active(int t) {
            bites(t);
        }

        @Override
        public void recover(int t) {
            rests(t);
        }
    };

    private void bites(int t) {
        if (t == 1) say(SoundEvents.RAVAGER_ATTACK, 4F, 0.4F);
        if (t == 4) {
            say(SoundEvents.ANVIL_LAND, 3F, 0.4F);
            burst(soil(), deck(spot()).add(0, 0.2, 0), 50, 1, 0.3);
            shake(false);
        }
        if (t < 3 || t > 6 || bit) return;
        Vec3 at = middle().add(spot()).add(0, 0.8, 0);
        for (LivingEntity e : challengers()) if (e.getBoundingBox().distanceToSqr(at) < 2.1 * 2.1 && strike(e, 15, e.position().subtract(at).multiply(1, 0, 1).normalize().scale(0.9).add(0, 0.55, 0))) bit = true;
    }

    private void rests(int t) {
        if (t == 5 && more > 0) {
            more--;
            startMove(worry);
        } else if (t == 14 && bit) endMove();
        else if (t % 20 == 10) say(SoundEvents.TURTLE_SHAMBLE, 3F, 0.4F);
    }

    /** A flipper, up over the side and flat on the deck. */
    private final LairMove<Driftback> slam = new LairMove<>(this, "slam", 27, 8, 26, 12) {
        @Override
        public void start() {
            super.start();
            boss.side(TurtleBody.nearest(prey().subtract(boss.middle())));
        }

        @Override
        public void windup(int t) {
            if (t == 5) {
                splash(boss.body.now.tip[boss.side() & 3], 60, 2);
                Field.mark(boss, deck(TurtleBody.slap(boss.side() & 3)), 3.6, 25, glow, 0);
            }
        }

        @Override
        public void active(int t) {
            if (t == 3) slaps(boss.side() & 3, 14);
        }
    };

    private void slaps(int i, double reach) {
        Vec3 at = deck(TurtleBody.slap(i));
        for (LivingEntity e : challengers()) if (e.position().subtract(at).horizontalDistance() < 3.7 && Math.abs(e.getY() - at.y) < 3) strike(e, 13, e.position().subtract(at).multiply(1, 0, 1).normalize().scale(1).add(0, 0.5, 0));
        quake(at, reach, 6);
        splash(at.add(0, 0.4, 0), 80, 2.6);
        say(SoundEvents.GENERIC_BIG_FALL, 4F, 0.4F);
    }

    /** All of them in turn. Keep jumping. */
    private final LairMove<Driftback> drum = new LairMove<>(this, "drum", 16, TurtleBody.SLAP * 6, 18, 18) {
        @Override
        public void start() {
            super.start();
            boss.side(TurtleBody.nearest(prey().subtract(boss.middle())));
        }

        private int which(int k) {
            int i = boss.side() & 3;
            return new int[]{i, i ^ 1, i ^ 3, i ^ 2, i, i ^ 1}[Math.min(5, k)];
        }

        @Override
        public void active(int t) {
            int k = t / TurtleBody.SLAP, q = t % TurtleBody.SLAP;
            if (k >= 2 + 2 * boss.phaseIndex()) {
                boss.nextStage();
                return;
            }
            if (q == 1) Field.mark(boss, deck(TurtleBody.slap(which(k))), 3.6, TurtleBody.LANDS - 1, glow, 0);
            if (q == TurtleBody.LANDS) slaps(which(k), 11);
        }
    };

    /** The tail comes aboard, and goes across the back of the deck like a boom. */
    private final LairMove<Driftback> lash = new LairMove<>(this, "lash", 24, 26, 18, 12) {
        @Override
        public void start() {
            super.start();
            boss.side(boss.random.nextBoolean() ? 1 : -1);
        }

        @Override
        public void windup(int t) {
            if (t == 4) splash(boss.middle().add(TurtleBody.RUMP), 80, 2);
        }

        @Override
        public void active(int t) {
            if (t == 2) boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 5F, 0.3F);
            if (t < 3 || t > 22) return;
            Vec3[] tail = boss.body.now.tail, was = boss.body.before.tail;
            for (LivingEntity e : boss.challengers()) for (int i = 1; i < TurtleBody.TAIL; i++) {
                Vec3 p = e.position().add(0, 0.5, 0);
                if (off(tail[i], tail[i + 1], p) > 1.25 || e.getY() > boss.middle().y + 1.7) continue;
                boss.strike(e, 11, tail[i].subtract(was[i]).multiply(1, 0, 1).normalize().scale(1.3).add(0, 0.5, 0));
                break;
            }
        }
    };

    /** Lays its open mouth on the rim and draws in the sea, and the deck with it. That thing on its tongue is part of it. */
    private final LairMove<Driftback> gape = new LairMove<>(this, "gape", 24, 86, 14, 16) {
        @Override
        public void windup(int t) {
            if (t < 12) spot(new Vec3(Mth.clamp(prey().x - boss.middle().x, -9, 9), 0, 12));
            if (t == 4) boss.say(SoundEvents.TURTLE_AMBIENT_LAND, 5F, 0.25F);
        }

        @Override
        public void active(int t) {
            Vec3 m = boss.body.now.head().add(boss.body.now.headWay.scale(1.4)).add(0, -0.4, 0);
            if (t % 15 == 0) boss.say(SoundEvents.ELYTRA_FLYING, 2F, 0.4F);
            for (int i = 0; i < 4; i++) {
                Vec3 from = m.add(boss.body.now.headWay.scale(3 + boss.random.nextDouble() * 9)).add((boss.random.nextDouble() - 0.5) * 8, boss.random.nextDouble() * 1.5, 0), way = m.subtract(from).scale(0.08);
                if (boss.level() instanceof net.minecraft.server.level.ServerLevel l) l.sendParticles(ParticleTypes.CLOUD, from.x, from.y, from.z, 0, way.x, way.y, way.z, 1);
            }
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = m.subtract(e.position()).multiply(1, 0, 1);
                double far = d.length();
                if (far > 17 || Math.abs(e.getY() - boss.middle().y) > 5) continue;
                if (far < 2.3) {
                    boss.nextStage();
                    boss.say(SoundEvents.RAVAGER_ATTACK, 5F, 0.4F);
                    boss.strike(e, 17, d.normalize().scale(-1.3).add(0, 0.6, 0));
                    return;
                }
                e.setDeltaMovement(e.getDeltaMovement().add(d.normalize().scale((e.isShiftKeyDown() ? 0.035 : 0.062) * (1.25 - far / 17))));
                e.hurtMarked = true;
            }
        }
    };

    /** Half the sea, from one side of the deck to the other. */
    private final LairMove<Driftback> jet = new LairMove<>(this, "jet", 26, 62, 14, 14) {
        @Override
        public void start() {
            super.start();
            boss.side(boss.random.nextBoolean() ? 1 : -1);
        }

        @Override
        public void windup(int t) {
            if (t != 4) return;
            boss.say(SoundEvents.CONDUIT_ACTIVATE, 5F, 0.5F);
            Ray.cast(boss, () -> {
                if (!boss.doing("jet") || boss.stage() == BossMove.Stage.RECOVER) return null;
                TurtleBody.Frame f = boss.body.now;
                Vec3 a = f.head().add(f.headWay.scale(2.2)).add(0, -0.3, 0), w = f.headWay.multiply(1, 0, 1).normalize();
                return new Vec3[]{a, a.add(w.scale(30)).add(0, boss.middle().y + 0.5 - a.y, 0)};
            }, 1.1, 24, 60, WATER, 7).through().touches(e -> Harm.shove(e, boss.body.now.headWay.multiply(1, 0, 1).normalize().scale(0.9).add(0, 0.3, 0)));
        }

        @Override
        public void active(int t) {
            if (t % 7 == 0) boss.say(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 3F, 0.8F);
        }
    };

    /** It breathes out, through more holes than you had noticed. */
    private final LairMove<Driftback> spout = new LairMove<>(this, "spout", 14, 74, 12, 14) {
        @Override
        public void active(int t) {
            if (t % 24 != 0) return;
            boss.say(SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, 4F, 0.4F);
            for (int i = 0; i < 5 + 2 * boss.phaseIndex(); i++) {
                Vec3 at = i == 0 ? boss.floor(prey()) : boss.anywhere(12.5);
                Field.mark(boss, at, 1.5, 24, WATER, 5).ends(() -> {
                    splash(at, 40, 0.8);
                    Field.column(boss, at, 1.4, 6, 44, WATER).touches(1, e -> {
                        if (e.getY() < at.y + 5) Harm.shove(e, new Vec3(e.getDeltaMovement().x * 0.9, 0.46, e.getDeltaMovement().z * 0.9));
                        e.fallDistance = 0;
                    });
                });
            }
        }
    };

    private final LairMove<Driftback> boarders = new LairMove<>(this, "boarders", 12, 34, 8, 14) {
        @Override
        public void active(int t) {
            if (t % 6 != 0) return;
            double a = boss.random.nextDouble() * 6.28;
            Vec3 at = boss.floor(boss.middle().add(Math.cos(a) * 14.5, 0, Math.sin(a) * 14.5));
            Critter.spawn(boss, Critter.Kind.CRABLET, at.add(0, 0.6, 0), boss.middle().subtract(at).normalize().scale(0.3).add(0, 0.25, 0));
            boss.burst(ParticleTypes.SPLASH, at, 12, 0.4, 0.2);
        }
    };

    /** Over to one side, and over to the other, and each time some of the sea goes across. Crouch, and you can hold on. */
    private final LairMove<Driftback> roll = new LairMove<>(this, "roll", 26, 150, 20, 18) {
        @Override
        public void start() {
            super.start();
            boss.side(boss.random.nextBoolean() ? 1 : -1);
        }

        @Override
        public void windup(int t) {
            if (t % 10 == 0) boss.say(SoundEvents.TURTLE_AMBIENT_LAND, 5F, 0.25F);
        }

        @Override
        public void active(int t) {
            double tip = tip(1, t, 150);
            for (LivingEntity e : boss.challengers()) {
                if (!e.onGround() || e.position().subtract(boss.middle()).horizontalDistance() > ARENA + 1) continue;
                e.setDeltaMovement(e.getDeltaMovement().add(tip * (e.isShiftKeyDown() ? 0.0014 : 0.0058), 0, 0));
                e.hurtMarked = true;
            }
            if (t != 22 && t != 97) return;
            int from = tip > 0 ? 1 : -1, gap = boss.random.nextInt(9);          // the low side is where it comes aboard
            boss.say(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 5F, 0.4F);
            for (int i = 0; i < 9; i++) {
                if (i == gap) continue;
                double z = (i - 4) * 3.4, x = Math.sqrt(Math.max(4, 17 * 17 - z * z));
                Field.column(boss, boss.middle().add(from * x, -0.6, z), 1.7, 3.4, 96, WATER).drifts(new Vec3(-from * 0.34, 0, 0)).touches(6, e -> boss.strike(e, 6, new Vec3(-from * 0.9, 0.35, 0)));
            }
        }
    };

    /** Takes the deck down with everyone on it. Where the bubbles are there is air. */
    private final LairMove<Driftback> dive = new LairMove<>(this, "dive", 36, 200, 36, 18) {
        @Override
        public void windup(int t) {
            if (t == 0) {
                boss.say(SoundEvents.ELDER_GUARDIAN_CURSE, 4F, 0.4F);
                boss.shake(true);
            }
            if (t > 6 && t % 4 == 0 && sea < HIGH) tide(sea + 1);
            entityData.set(SUNK, (float) part(t, 36));
            if (t % 8 == 4) boss.say(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 4F, 0.4F);
        }

        @Override
        public void active(int t) {
            if (sea < HIGH && t % 4 == 0) tide(sea + 1);
            if (t == 6) for (int i = 0; i < 3; i++) {
                Vec3 at = boss.floor(boss.middle().add(new Vec3(8, 0, 0).yRot(i * 2.09F + 0.5F)));
                Field.column(boss, at, 1.7, 5, 190, 0xE6FBFF).touches(4, e -> e.setAirSupply(Math.min(e.getMaxAirSupply(), e.getAirSupply() + 40)));
            }
            if (t % 30 == 0) boss.say(SoundEvents.AMBIENT_UNDERWATER_LOOP_ADDITIONS_RARE, 4F, 0.6F);
            for (LivingEntity e : boss.challengers()) if (e.isInWater()) {        // the water goes past, and so would you
                Vec3 d = e.position().subtract(boss.middle()).multiply(1, 0, 1);
                e.setDeltaMovement(e.getDeltaMovement().add(0, 0, -0.012).add(d.length() > 13 ? d.normalize().scale(-0.05) : Vec3.ZERO));
                e.hurtMarked = true;
            }
            int q = t % 50;
            if (q < 34) spot(prey().subtract(boss.middle()));
            if (q == 26) boss.say(SoundEvents.TURTLE_AMBIENT_LAND, 5F, 0.4F);
            if (q >= 36 && q <= 43) for (LivingEntity e : at(boss.body.now.head().add(boss.body.now.headWay.scale(1.2)), 2.2)) boss.strike(e, 10, boss.body.now.headWay.scale(0.8));
        }

        @Override
        public void recover(int t) {
            entityData.set(SUNK, 1 - (float) part(t, 30));
            if (t % 4 == 0 && sea > DriftIsle.SEA) tide(sea - 1);
        }

        @Override
        public void stop() {
            entityData.set(SUNK, 0F);
        }
    };

    /** The whole of it, out of the water. */
    private final LairMove<Driftback> breach = new LairMove<>(this, "breach", 40, 44, 24, 22) {
        @Override
        public void windup(int t) {
            if (t % 8 == 0) {
                boss.say(SoundEvents.GENERIC_EXPLODE, 2F, 0.4F + t * 0.01F);
                boss.shake(false);
            }
            if (t % 3 == 0) boss.burst(ParticleTypes.SPLASH, boss.middle().add(0, -2, 0), 60, 17, 0.3);
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.shake(true);
                boss.say(SoundEvents.RAVAGER_ROAR, 6F, 0.4F);
                for (LivingEntity e : boss.challengers()) if (e.position().subtract(boss.middle()).horizontalDistance() < ARENA + 2) {
                    Harm.shove(e, new Vec3(e.getDeltaMovement().x, 1.35, e.getDeltaMovement().z));
                    e.fallDistance = -10;
                }
                for (int i = 0; i < 24; i++) boss.burst(ParticleTypes.CLOUD, boss.middle().add(new Vec3(17.5, -1.5, 0).yRot(i * 0.262F)), 6, 0.8, 0.2);
            }
            if (t != 36) return;
            boss.shake(true);
            boss.say(SoundEvents.GENERIC_EXPLODE, 5F, 0.4F);
            boss.quake(boss.middle(), 17, 8);
            for (int i = 0; i < 24; i++) splash(boss.middle().add(new Vec3(17.5, -1.5, 0).yRot(i * 0.262F)), 20, 1);
            for (int i = 0; i < 7; i++) {                           // and what it threw up comes down
                Vec3 at = i == 0 ? boss.floor(prey()) : boss.anywhere(13);
                Field.mark(boss, at, 1.8, 26 + i * 3, WATER, 7);
            }
        }
    };

    private final LairMove<Driftback> daze = new LairMove<>(this, "daze", 16, 98, 20, 10) {
        @Override
        public void windup(int t) {
            if (t == 0) boss.say(SoundEvents.TURTLE_DEATH, 5F, 0.4F);
            if (t == 14) {
                boss.say(SoundEvents.ANVIL_LAND, 3F, 0.3F);
                boss.shake(true);
            }
        }

        @Override
        public void active(int t) {
            if (t % 26 == 12) boss.say(SoundEvents.TURTLE_HURT, 4F, 0.35F);
            if (boss.pain > boss.getMaxHealth() * 0.17F && t > 30) boss.nextStage();
        }
    };

    private final LairMove<Driftback> death = new LairMove<>(this, "death", 44, 88, 12, 0) {
        @Override
        public void windup(int t) {
            if (t == 2) boss.say(SoundEvents.RAVAGER_ROAR, 6F, 0.3F);
            if (t % 9 == 0) boss.shake(false);
        }

        @Override
        public void active(int t) {
            if (t == 7) {
                boss.say(SoundEvents.GENERIC_EXPLODE, 4F, 0.4F);
                boss.shake(true);
                boss.burst(boss.soil(), boss.body.now.head(), 80, 2, 0.3);
            }
            if (t % 10 == 0) boss.burst(ParticleTypes.CLOUD, boss.body.now.head(), 8, 1, 0.02);
        }

        @Override
        public void recover(int t) {
            if (t != 10) return;
            boss.flare(boss.body.now.head(), 90, 1.4, 0.9);
            boss.say(SoundEvents.CONDUIT_DEACTIVATE, 5F, 0.4F);
            boss.end();
        }
    };

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(SPOT, new Vector3f(0, 0, 8));
        entityData.define(EYES, new Vector3f(0, 0, 8));
        entityData.define(SUNK, 0F);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        noPhysics = true;
        setNoGravity(true);
        if (!asleep()) {                                            // saved with the sea over it, perhaps
            stripped = 22;
            sea = HIGH;
        }
    }

    static Driftback lay(net.minecraft.world.level.ServerLevelAccessor level, BlockPos home) {
        return lay(ForlornFossil.DRIFTBACK.get(), level, home);
    }
}
