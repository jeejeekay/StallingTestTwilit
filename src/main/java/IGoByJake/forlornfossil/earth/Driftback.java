package IGoByJake.forlornfossil.earth;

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
import IGoByJake.forlornfossil.entity.Harm;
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
 * Out at sea it is only a green hump that drifts by now and then, and goes its way if it is let be ({@link Drifting}).
 * Strike it, and it comes up under you.
 * <p>
 * The entity itself stays in the middle of the deck and cannot be touched; all there is to hit are its boxes.
 */
public class Driftback extends Quarry {
    /** From the middle of the deck: where the move under way is aimed, and where the one it is after is. How far under it is, 0 to 1. */
    private static final EntityDataAccessor<Vector3f> SPOT = SynchedEntityData.defineId(Driftback.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Vector3f> EYES = SynchedEntityData.defineId(Driftback.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Float> SUNK = SynchedEntityData.defineId(Driftback.class, EntityDataSerializers.FLOAT);
    /** Passing by, not lying anywhere. */
    private static final EntityDataAccessor<Boolean> ADRIFT = SynchedEntityData.defineId(Driftback.class, EntityDataSerializers.BOOLEAN);
    public static final double ARENA = 12.6;
    /** How long it stays about before it goes down again. */
    private static final int STAYS = 6000;
    private static final int HEAD = 0, LURE = 1, NECK = 2, FLIPPER = 4, TAIL = 8, WATER = 0x7FD4E8, HIGH = 9;

    public final TurtleBody body = new TurtleBody();
    private final TurtleBody.Frame frame = new TurtleBody.Frame();
    private int stripped, sea = DriftIsle.SEA, more;
    private boolean bit;
    /** It came in from the sea, and that is where it goes when this is over. */
    private boolean wild;
    private int about, sinks;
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

    // ------------------------------------------------------------------ passing by

    public boolean adrift() {
        return entityData.get(ADRIFT);
    }

    /** Sets it swimming here, on top of the sea. */
    public static Driftback pass(net.minecraft.server.level.ServerLevel level, Vec3 at, float way) {
        Driftback d = ForlornFossil.DRIFTBACK.get().create(level);
        d.wild = true;
        d.entityData.set(ADRIFT, true);
        d.moveTo(at.x, at.y, at.z, way, 0);
        level.addFreshEntity(d);
        return d;
    }

    private void drift() {
        showBar(false);
        if (sinks > 0 || ++about > STAYS || about > 400 && level().getNearestPlayer(getX(), getY(), getZ(), 170, false) == null) {                // and down it goes
            if (sinks == 0) splash(position(), 60, 3);
            setPos(getX(), getY() - 0.06, getZ());
            if (++sinks > 90) discard();
            return;
        }
        Vec3 way = forward();
        if (tickCount % 10 == 0) for (int far = 8; far <= 20; far += 6) if (!sea(position().add(way.scale(far)))) {
            setYRot(getYRot() + 12);                               // round it goes, nose along the shore
            break;
        }
        way = forward();
        setPos(getX() + way.x * 0.06, seaTop() + 0.1 + 0.12 * Math.sin(tickCount * 0.04), getZ() + way.z * 0.06);
        yHeadRot = yBodyRot = getYRot();
        if (tickCount % 420 == 200) {                              // it breathes, now and then
            burst(ParticleTypes.CLOUD, position().add(way.scale(-0.8)).add(0, 2, 0), 24, 0.2, 0.12);
            level().playSound(null, blockPosition(), SoundEvents.PLAYER_SPLASH, getSoundSource(), 0.6F, 0.5F);
        }
    }

    private double seaTop() {
        return level().getSeaLevel() - 0.1;
    }

    private boolean sea(Vec3 at) {
        BlockPos p = BlockPos.containing(at.x, level().getSeaLevel() - 1, at.z);
        return level().getFluidState(p).is(net.minecraft.tags.FluidTags.WATER) && level().getBlockState(p.above()).isAir();
    }

    /** Somebody has struck it. Where there is sea enough all round, it comes up; otherwise it slips away. */
    private void engage(@Nullable LivingEntity by) {
        if (sinks > 0) return;
        int open = 0;
        for (int i = 0; i < 24; i++) if (sea(position().add(new Vec3(i % 2 == 0 ? 26 : 14, 0, 0).yRot(i * 0.2618F)))) open++;
        if (open < 21) {
            sinks = 1;
            splash(position(), 80, 3);
            return;
        }
        home = new BlockPos(Mth.floor(getX()), level().getSeaLevel() - 1 - DriftIsle.SEA, Mth.floor(getZ()));
        entityData.set(ADRIFT, false);
        refreshDimensions();
        BlockPos c = home;
        for (int y = 0; y >= -12; y--) for (int x = -19; x <= 19; x++) for (int z = -19; z <= 19; z++) {
            BlockState shell = DriftIsle.shell(x, y, z);
            if (shell != null) mess.quiet(level(), c.offset(x, y, z), shell);
        }
        stripped = 22;
        Vec3 m = middle();
        setPos(m.x, m.y, m.z);
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, AABB.ofSize(m, 40, 30, 40), e -> e != this)) if (e.position().subtract(m).horizontalDistance() < 14 && e.getY() < m.y) {
            e.teleportTo(e.getX(), floor(e.position()).y + 0.1, e.getZ());                  // up with it
            e.fallDistance = 0;
        }
        if (by != null) setTarget(by);
        for (int i = 0; i < 24; i++) burst(ParticleTypes.SPLASH, m.add(new Vec3(13, -1.2, 0).yRot(i * 0.262F)), 40, 1, 0.4);
        rouse();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (adrift() && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (level().isClientSide || !(source.getEntity() instanceof LivingEntity by)) return false;
            engage(by);
            return true;
        }
        return super.hurt(source, amount);
    }

    /** Nobody is left to fight: one that came from the sea goes back to it. */
    @Override
    protected void settle() {
        super.settle();
        if (!wild) return;
        splash(position().add(0, -2, 0), 200, 8);
        discard();
    }

    @Override
    public net.minecraft.world.entity.EntityDimensions getDimensions(net.minecraft.world.entity.Pose pose) {
        return entityData != null && adrift() ? net.minecraft.world.entity.EntityDimensions.scalable(4.4F, 1.7F) : super.getDimensions(pose);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (ADRIFT.equals(key)) refreshDimensions();
    }

    /** You can stand on it. It does not mind. */
    @Override
    public boolean canBeCollidedWith() {
        return adrift();
    }

    /** From the head, for that is where the noise is made; what lands on the deck is heard where it lands. */
    private void cry(net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        heard(body.now.neck[0] == null ? position() : body.now.head(), sound, volume, pitch);
    }

    private void heard(Vec3 at, net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        level().playSound(null, at.x, at.y, at.z, sound, getSoundSource(), volume, pitch);
    }

    // ------------------------------------------------------------------ body

    @Override
    protected BossPart[] createParts() {
        BossPart[] all = new BossPart[11];
        all[HEAD] = new BossPart(this, 2.7F, 2.2F);
        all[LURE] = new BossPart(this, 1.2F, 1.0F);
        all[NECK] = new BossPart(this, 1.8F, 1.8F);
        all[NECK + 1] = new BossPart(this, 1.8F, 1.8F);
        for (int i = 0; i < 4; i++) all[FLIPPER + i] = new BossPart(this, 2.4F, 1.4F);
        for (int i = 0; i < 3; i++) all[TAIL + i] = new BossPart(this, 1.7F, 1.4F);
        return all;
    }

    @Override
    protected void placeParts(BossPart[] parts) {
        TurtleBody.Frame f = body.now;
        if (f.neck[0] == null) return;
        parts[HEAD].middle(f.head().add(f.headWay.scale(0.45)));
        parts[LURE].middle(f.head().add(f.headWay.scale(1.3)).subtract(f.headUp.scale(0.4 + f.jaw * 0.5)));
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
        if (adrift()) return;
        body.pose(move, stage, t, n, asleep(), spot(), new Vec3(entityData.get(EYES)), side(), entityData.get(SUNK), tickCount);
        body.tick(position(), !asleep() && !(move.equals("wake") && stage == 0));
        if (level().isClientSide && !asleep() && (move.equals("roll") || move.equals("dive")))
            IGoByJake.forlornfossil.client.Shake.aboard(position(), ARENA + 3, move.equals("roll") ? tip(stage, t, n) : 3 * Math.sin(tickCount * 0.06));
    }

    @Override
    public void draw(float partial, float age, Pieces.Sink out) {
        if (adrift()) {
            Vec3 at = getPosition(partial), w = Gait.forward(getViewYRot(partial)), u = new Vec3(0, 1, 0).add(w.scale(0.03 * Math.sin(age * 0.05))).normalize(), l = u.cross(w).normalize();
            double nod = Math.sin(age * 0.045);
            out.piece("hump", at.add(0, 0.1, 0), w, u, 1.3, 1.3, 0.6);
            Vec3 way = w.scale(0.98).add(l.scale(0.2 * Math.sin(age * 0.02))).normalize();
            out.piece("head", at.add(w.scale(4.2)).add(0, -0.35 + 0.2 * nod, 0), way, u, 1, 1, 0.6);
            for (int i = 0; i < 4; i++) {                          // paddling
                double s = i % 2 == 0 ? 1 : -1, stroke = Math.sin(age * 0.06 + (i < 2 ? 0 : 2.4));
                Vec3 arm = l.scale(s).add(w.scale((i < 2 ? 0.5 : -0.6) + 0.4 * stroke)).add(0, -0.3 - 0.25 * Math.cos(age * 0.06 + (i < 2 ? 0 : 2.4)), 0).normalize();
                out.piece(i % 2 == 0 ? "flipper_l" : "flipper_r", at.add(l.scale(s * 1.9)).add(w.scale(i < 2 ? 1.8 : -2)).add(0, -0.6, 0), arm, Pieces.square(arm, u), 0.6, 0.6, 0.6);
            }
            return;
        }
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
        return adrift();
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
        return adrift() ? 0 : 11;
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
        if (adrift()) {
            drift();
            return;
        }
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
        for (int x = -24; x <= 24; x++) for (int z = -24; z <= 24; z++) {
            double r = Math.sqrt(x * x + z * z), less = Math.max(0, r - ARENA - 6) * 1.5;
            if (r > 24) continue;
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
        return List.of(new Act<>(this, "adrift", 0.8, this::choose, () -> { }, () -> { }), new Act<>(this, "under way", 0.5, this::choose, () -> { }, () -> falls(dive)),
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
        boolean ahead = p.z > -2.5;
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
        return doing("dive") && winded() || (doing("snap") || doing("worry")) && stage() == BossMove.Stage.RECOVER || doing("daze") && stage() != BossMove.Stage.WINDUP;
    }

    /** Under water, after a dart: it hangs there. */
    private boolean winded() {
        return stage() == BossMove.Stage.ACTIVE && stageTicks() % TurtleBody.SWIM >= TurtleBody.DARTS + 7;
    }

    @Override
    @Nullable
    public Vec3 dizzy() {
        return body.ready() && (doing("daze") && stage() == BossMove.Stage.ACTIVE || doing("dive") && winded()) ? body.now.head().add(0, 2.2, 0) : null;
    }

    @Override
    protected float suffers(DamageSource source, float amount, @Nullable Vec3 from) {
        if (doing("wake")) return 0;
        int on = struck();
        if (doing("gape") && stage() == BossMove.Stage.ACTIVE && (on == LURE || on == HEAD)) {      // it had not thought of that
            cry(SoundEvents.SLIME_ATTACK, 3F, 0.5F);
            if (pain + amount * 2.2F > 34) falls(null);
            return amount * 2.2F;
        }
        if (on >= FLIPPER && shot(source)) return glances(source, middle());              // plated
        if (on == HEAD || on == LURE) return amount * (open() ? 1.35F : 0.9F);
        return amount * (on >= TAIL ? 0.4F : on >= FLIPPER ? 0.5F : 0.65F);
    }

    @Override
    protected void wounded(DamageSource source, float amount) {
        if (tickCount % 3 == 0) cry(SoundEvents.TURTLE_HURT, 1.6F, 0.4F);
    }

    /** Where the one it is after stands, within reach of the head. */
    private Vec3 aim() {
        Vec3 p = prey().subtract(middle()).multiply(1, 0, 1);
        p = new Vec3(p.x, 0, Math.max(p.z, -1.5));
        Vec3 out = p.subtract(TurtleBody.nape()).multiply(1, 0, 1);
        if (out.length() > 12.4) p = TurtleBody.nape().multiply(1, 0, 1).add(out.normalize().scale(12.4));
        return p.length() > 11 ? p.normalize().scale(11) : p;
    }

    private Vec3 deck(Vec3 rel) {
        return floor(middle().add(rel));
    }

    private void splash(Vec3 at, int n, double wide) {
        burst(ParticleTypes.SPLASH, at, n, wide, 0.4);
        burst(ParticleTypes.CLOUD, at, n / 8, wide * 0.6, 0.08);
        if (n > 30) heard(at, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.6F, 0.6F);
    }

    private final LairMove<Driftback> wake = new LairMove<>(this, "wake", 54, 64, 20, 14) {
        @Override
        public void windup(int t) {
            if (t % 24 == 0) {
                heard(boss.middle(), SoundEvents.GENERIC_EXPLODE, 1.6F, 0.4F);
                boss.shake(t > 20);
            }
            if (t >= 14 && t % 2 == 0) strip(1 + (t - 14) / 2);
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                strip(22);
                splash(boss.middle().add(0, -2, 14), 200, 3);
            }
            if (t != 20) return;
            cry(SoundEvents.RAVAGER_ROAR, 5F, 0.35F);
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
            if (t < 9) spot(aim());
            if (t == 9) {
                warn(deck(spot()), 2.2, 20);
                cry(SoundEvents.TURTLE_AMBIENT_LAND, 4F, 0.3F);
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
    private final LairMove<Driftback> worry = new LairMove<>(this, "worry", 20, 9, 64, 12) {
        @Override
        public void windup(int t) {
            if (t < 5) spot(aim());
            if (t == 5) warn(deck(spot()), 2.2, 17);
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
        if (t == 1) cry(SoundEvents.RAVAGER_ATTACK, 4F, 0.4F);
        if (t == 4) {
            cry(SoundEvents.ANVIL_LAND, 3F, 0.4F);
            burst(soil(), deck(spot()).add(0, 0.2, 0), 50, 1, 0.3);
            shake(false);
        }
        if (t < 3 || t > 6 || bit) return;
        Vec3 at = middle().add(spot()).add(0, 0.8, 0);
        for (LivingEntity e : challengers()) if (e.getBoundingBox().distanceToSqr(at) < 2 * 2 && strike(e, 15, e.position().subtract(at).multiply(1, 0, 1).normalize().scale(0.9).add(0, 0.55, 0))) bit = true;
    }

    private void rests(int t) {
        if (t == 5 && more > 0) {
            more--;
            startMove(worry);
        } else if (t == 14 && bit) endMove();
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
                warn(deck(TurtleBody.slap(boss.side() & 3)), 3, 25);
            }
        }

        @Override
        public void active(int t) {
            if (t == 3) slaps(boss.side() & 3, 11);
        }
    };

    private void slaps(int i, double reach) {
        Vec3 at = deck(TurtleBody.slap(i));
        for (LivingEntity e : challengers()) if (e.position().subtract(at).horizontalDistance() < 3.1 && Math.abs(e.getY() - at.y) < 3) strike(e, 13, e.position().subtract(at).multiply(1, 0, 1).normalize().scale(1).add(0, 0.5, 0));
        quake(at, reach, 6);
        splash(at.add(0, 0.4, 0), 80, 2.6);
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
            if (q == 1) warn(deck(TurtleBody.slap(which(k))), 3, TurtleBody.LANDS - 1);
            if (q == TurtleBody.LANDS) slaps(which(k), 8);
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
            if (t == 4) splash(boss.middle().add(TurtleBody.rump()), 80, 2);
        }

        @Override
        public void active(int t) {
            if (t == 2) cry(SoundEvents.PLAYER_ATTACK_SWEEP, 5F, 0.3F);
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

    /**
     * Lays its open mouth on the rim and coughs up froth. Where a lump of it bursts the deck is as slick as ice for a while.
     * That thing on its tongue is part of it, and the soft spot.
     */
    private final LairMove<Driftback> gape = new LairMove<>(this, "gape", 24, 100, 14, 16) {
        @Override
        public void windup(int t) {
            if (t < 12) spot(new Vec3(Mth.clamp(prey().x - boss.middle().x, -6.5, 6.5), 0, 9));
            if (t == 4) cry(SoundEvents.TURTLE_AMBIENT_LAND, 3F, 0.3F);
        }

        @Override
        public void active(int t) {
            Vec3 m = boss.body.now.head().add(boss.body.now.headWay.scale(1.2)).add(0, -0.2, 0);
            if (t % 24 == 4) {
                cry(SoundEvents.LLAMA_SPIT, 4F, 0.4F);
                boss.burst(ParticleTypes.BUBBLE_POP, m, 30, 0.6, 0.12);
                for (int i = -1; i <= 1; i++) {
                    Vec3 to = boss.inside(i == 0 ? prey() : prey().add(new Vec3(i * 5.5, 0, boss.random.nextInt(5) - 2)), 1.5);
                    IGoByJake.forlornfossil.entity.Shot.froth(boss, m, boss.floor(to), 0.36, 2.4);
                }
            }
            for (LivingEntity e : boss.challengers()) if (e.position().subtract(m).horizontalDistance() < 1.6) {
                boss.nextStage();
                cry(SoundEvents.RAVAGER_ATTACK, 3F, 0.4F);
                boss.strike(e, 14, e.position().subtract(m).multiply(1, 0, 1).normalize().scale(1.3).add(0, 0.6, 0));
                return;
            }
        }
    };

    /**
     * A jet of water as hard as a lance, laid flat along the deck: it goes across in little more than a second, and back.
     * Crosses run ahead of it along the arc you stand on. It is no higher than your knee: jump it, twice.
     */
    private final LairMove<Driftback> jet = new LairMove<>(this, "jet", 30, TurtleBody.JET * 2 + 10, 18, 14) {
        @Override
        public void start() {
            super.start();
            boss.side(boss.random.nextBoolean() ? 1 : -1);
        }

        /** Where the jet lies when it is this far round (-1 to 1): from its mouth, and which way. */
        private Vec3[] lies(double a) {
            double k = TurtleBody.SIZE;
            Vec3 from = boss.middle().add(-boss.side() * 4.2 * a * k, 0, 17 * k), to = boss.middle().add(boss.side() * 15 * a * k, 0, -4 * k);
            return new Vec3[]{from, to.subtract(from).normalize()};
        }

        @Override
        public void windup(int t) {
            if (t == 2) cry(SoundEvents.CONDUIT_ACTIVATE, 3F, 0.5F);
            Vec3 m = boss.body.now.head().add(boss.body.now.headWay.scale(1.4));
            if (boss.level() instanceof net.minecraft.server.level.ServerLevel l) for (int i = 0; i < 4; i++) {     // drinks the sea in first
                Vec3 o = new Vec3(boss.random.nextGaussian(), boss.random.nextDouble() * 0.6 - 0.5, boss.random.nextGaussian()).scale(2.4);
                l.sendParticles(new IGoByJake.forlornfossil.entity.Mote(WATER, 2.2F, 9), m.x + o.x, m.y + o.y, m.z + o.z, 0, -o.x, -o.y, -o.z, 0.12);
            }
            if (t != 8) return;
            double far = Mth.clamp(prey().subtract(lies(0)[0]).horizontalDistance(), 5, 18);
            for (int i = 0; i <= 8; i++) {
                double a = -1 + i / 4.0, when = 0;
                while (when < TurtleBody.JET && TurtleBody.sweeps(when) < a) when++;
                Vec3[] j = lies(a);
                Vec3 at = j[0].add(j[1].scale(far));
                if (at.subtract(boss.middle()).horizontalDistance() < ARENA) warn(boss.floor(at), 1.1, 22 + (int) when);
            }
        }

        @Override
        public void active(int t) {
            if (t == TurtleBody.JET + 1) cry(SoundEvents.TURTLE_AMBIENT_LAND, 3F, 0.5F);
            boolean rests = t >= TurtleBody.JET && t < TurtleBody.JET + 10;
            Vec3[] j = lies(TurtleBody.sweeps(t));
            Vec3 a = j[0], w = j[1], side = new Vec3(w.z, 0, -w.x), mouth = boss.body.now.head().add(boss.body.now.headWay.scale(1.6));
            if (t % 5 == 0) cry(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2F, 1.3F);
            if (t % 9 == 0) cry(SoundEvents.TRIDENT_RIPTIDE_2, 2F, 0.8F);
            if (boss.level() instanceof net.minecraft.server.level.ServerLevel l) {
                for (double d = 0; d < 24; d += 0.55) {            // darts of water, all going one way and fast, in a line as hard as a rail
                    Vec3 p = a.add(w.scale(d));
                    if (p.subtract(boss.middle()).horizontalDistance() > ARENA + 1.5) continue;
                    double y = d < 3 ? Mth.lerp(d / 3, mouth.y, boss.floor(p).y + 0.35) : boss.floor(p).y + 0.35;
                    int k = (int) (d / 0.55);
                    if (!rests || k % 2 == 0) l.sendParticles(new IGoByJake.forlornfossil.entity.Hue(k % 3 == 0 ? WATER : 0xF4FDFF), p.x, y + (boss.random.nextDouble() - 0.5) * 0.3, p.z, 0, w.x, 0.005, w.z, 2.1);
                    l.sendParticles(new IGoByJake.forlornfossil.entity.Mote(k % 2 == 0 ? 0xF4FDFF : 0xBFEFFF, 3.2F, 2), p.x, y, p.z, 1, 0.04, 0.03, 0.04, 0);
                    if (k % 3 == 0) for (int s = -1; s <= 1; s += 2) l.sendParticles(ParticleTypes.SPLASH, p.x + side.x * s * 0.5, y, p.z + side.z * s * 0.5, 2, 0.15, 0.05, 0.15, 0.2);
                }
            }
            for (LivingEntity e : boss.challengers()) {
                if (e.getY() > boss.floor(e.position()).y + 0.5) continue;
                Vec3 flat = new Vec3(e.getX(), a.y, e.getZ());
                if (off(a, a.add(w.scale(24)), flat) < 1) boss.strike(e, 8, w.scale(0.8).add(0, 0.35, 0));
            }
        }
    };

    /** It breathes out, through more holes than you had noticed. */
    private final LairMove<Driftback> spout = new LairMove<>(this, "spout", 14, 74, 12, 14) {
        @Override
        public void active(int t) {
            if (t % 24 != 0) return;
            for (int i = 0; i < 3 + boss.phaseIndex(); i++) {
                Vec3 at = i == 0 ? boss.floor(prey()) : boss.anywhere(9.5);
                Field.mark(boss, at, 1.5, 24, WATER, 5).ends(() -> {
                    splash(at, 40, 0.8);
                    Field.column(boss, at, 1.4, 6, 44, WATER).of(Field.SPRAY).touches(1, e -> {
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
            Vec3 at = boss.floor(boss.middle().add(Math.cos(a) * 11, 0, Math.sin(a) * 11));
            Critter.spawn(boss, Critter.Kind.CRABLET, at.add(0, 0.6, 0), boss.middle().subtract(at).normalize().scale(0.3).add(0, 0.25, 0));
            boss.burst(ParticleTypes.SPLASH, at, 12, 0.4, 0.2);
        }
    };

    /** Over to one side, and over to the other, and each time some of the sea goes across. Jump it. */
    private final LairMove<Driftback> roll = new LairMove<>(this, "roll", 26, 150, 20, 18) {
        @Override
        public void start() {
            super.start();
            boss.side(boss.random.nextBoolean() ? 1 : -1);
        }

        @Override
        public void windup(int t) {
            if (t == 0) cry(SoundEvents.TURTLE_AMBIENT_LAND, 3F, 0.3F);
        }

        @Override
        public void active(int t) {
            double tip = tip(1, t, 150);
            if (t != 22 && t != 97) return;
            int from = tip > 0 ? 1 : -1, gap = boss.random.nextInt(7);          // the low side is where it comes aboard
            heard(boss.middle().add(from * 11, 0, 0), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2.5F, 0.4F);
            for (int i = 0; i < 7; i++) {
                if (i == gap) continue;
                double z = (i - 3) * 3.4, x = Math.sqrt(Math.max(4, 12.6 * 12.6 - z * z));
                warn(boss.floor(boss.middle().add(from * Math.min(x, 9.5), 0, z)), 1.5, 14);
                Field.column(boss, boss.middle().add(from * x, -0.6, z), 1.7, 1.1, 74, WATER).of(Field.SPRAY).drifts(new Vec3(-from * 0.34, 0, 0)).touches(6, e -> boss.strike(e, 6, new Vec3(-from * 0.9, 0.35, 0)));
            }
        }
    };

    /**
     * Takes the deck down with everyone on it, and then it is a fight in open water. The head swims round you; it stops,
     * draws breath (a line of light shows where it is going), and darts. If it misses, it hangs there with no breath left:
     * swim to it. Enough of that and it comes up early, dazed. Where the bubbles rise there is air.
     */
    private final LairMove<Driftback> dive = new LairMove<>(this, "dive", 44, TurtleBody.SWIM * 4, 40, 18) {
        @Override
        public void start() {
            super.start();
            boss.side(boss.random.nextBoolean() ? 1 : -1);
            bit = false;
        }

        @Override
        public void windup(int t) {
            if (t == 0) {
                cry(SoundEvents.ELDER_GUARDIAN_CURSE, 4F, 0.4F);
                boss.shake(true);
            }
            if (t > 4 && t % 3 == 0 && sea < HIGH) tide(sea + 1);
            entityData.set(SUNK, (float) part(t, 44));
        }

        @Override
        public void active(int t) {
            if (sea < HIGH && t % 3 == 0) tide(sea + 1);
            if (t % 200 == 6) for (int i = 0; i < 3; i++) {
                Vec3 at = boss.floor(boss.middle().add(new Vec3(6.5, 0, 0).yRot(i * 2.09F + 0.5F)));
                Field.column(boss, at, 1.6, 10, 200, 0xE6FBFF).touches(4, e -> e.setAirSupply(Math.min(e.getMaxAirSupply(), e.getAirSupply() + 40)));
            }
            if (t % 20 == 0) for (LivingEntity e : boss.challengers()) e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DOLPHINS_GRACE, 60, 0, true, false));
            int q = t % TurtleBody.SWIM;
            Vec3 head = boss.body.now.head();
            if (q < TurtleBody.DRAWS) {
                LivingEntity e = boss.nearest();
                spot((e == null ? boss.middle().add(0, 3, 0) : e.position().add(0, 0.6, 0)).subtract(boss.middle()));
            }
            if (q == TurtleBody.DRAWS) {
                bit = false;
                cry(SoundEvents.TURTLE_AMBIENT_LAND, 4F, 0.35F);
                Vec3 to = boss.middle().add(spot());
                IGoByJake.forlornfossil.entity.Ray.cast(boss, () -> !boss.doing("dive") ? null : new Vec3[]{boss.body.now.head(), to}, 0.8, TurtleBody.DARTS - TurtleBody.DRAWS, 0, 0xFF3A2A, 0).through();
                Field.warn(boss, boss.floor(to), 2, TurtleBody.DARTS - TurtleBody.DRAWS + 3);
            }
            if (q >= TurtleBody.DRAWS && q < TurtleBody.DARTS && boss.level() instanceof net.minecraft.server.level.ServerLevel l) for (int i = 0; i < 6; i++) {
                Vec3 o = boss.body.now.headWay.scale(3 + boss.random.nextDouble() * 3).add((boss.random.nextDouble() - 0.5) * 4, (boss.random.nextDouble() - 0.5) * 4, (boss.random.nextDouble() - 0.5) * 4);
                l.sendParticles(ParticleTypes.BUBBLE, head.x + o.x, head.y + o.y, head.z + o.z, 0, -o.x, -o.y, -o.z, 0.25);
            }
            if (q == TurtleBody.DARTS) {
                cry(SoundEvents.TRIDENT_RIPTIDE_3, 4F, 0.5F);
                cry(SoundEvents.RAVAGER_ATTACK, 4F, 0.4F);
            }
            if (q >= TurtleBody.DARTS && q < TurtleBody.DARTS + 8) {
                boss.burst(ParticleTypes.BUBBLE, head, 40, 1, 0.4);
                if (!bit) for (LivingEntity e : at(head.add(boss.body.now.headWay.scale(0.9)), 2)) bit |= boss.strike(e, 11, boss.body.now.headWay.scale(1));
            }
            if (q == TurtleBody.DARTS + 7) {
                boss.pain = 0;
                cry(SoundEvents.TURTLE_HURT, 3F, 0.3F);
            }
            if (q > TurtleBody.DARTS + 7 && t % 4 == 0) boss.burst(ParticleTypes.BUBBLE_COLUMN_UP, head.add(boss.body.now.headWay.scale(1.2)), 8, 0.4, 0.2);
            if (boss.comesRound() && boss.felt() > boss.getMaxHealth() * 0.16F) falls(null);           // that is enough of that
        }

        @Override
        public void recover(int t) {
            entityData.set(SUNK, 1 - (float) part(t, 34));
            if (t % 3 == 0 && sea > DriftIsle.SEA) tide(sea - 1);
        }

        @Override
        public void stop() {
            entityData.set(SUNK, 0F);
        }
    };

    /**
     * The whole of it, out of the water: up you go, down it comes, and then the rocks it threw up. The deck shows a ring of
     * crosses before it jumps, and one for every rock on its way.
     */
    private final LairMove<Driftback> breach = new LairMove<>(this, "breach", 44, 96, 24, 22) {
        @Override
        public void windup(int t) {
            if (t % 10 == 0) boss.shake(false);
            if (t == 4) cry(SoundEvents.TURTLE_AMBIENT_LAND, 5F, 0.25F);
            if (t == 6) for (int i = 0; i < 9; i++) warn(boss.floor(boss.middle().add(i == 0 ? Vec3.ZERO : new Vec3(6.8, 0, 0).yRot(i * 0.785F))), i == 0 ? 3.4 : 2.4, 37);
            if (t % 3 == 0) boss.burst(ParticleTypes.SPLASH, boss.middle().add(0, -2, 0), 60, 12, 0.3);
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.shake(true);
                cry(SoundEvents.RAVAGER_ROAR, 6F, 0.4F);
                for (LivingEntity e : boss.challengers()) if (e.onGround() && e.position().subtract(boss.middle()).horizontalDistance() < ARENA + 2) {
                    boss.strike(e, 4, new Vec3(0, 1.25, 0));
                    e.fallDistance = -10;
                }
                for (int i = 0; i < 24; i++) boss.burst(ParticleTypes.CLOUD, boss.middle().add(new Vec3(13, -1.2, 0).yRot(i * 0.262F)), 6, 0.8, 0.2);
            }
            if (t == 36) {
                boss.shake(true);
                boss.quake(boss.middle(), 13, 8);
                for (int i = 0; i < 24; i++) splash(boss.middle().add(new Vec3(13, -1.2, 0).yRot(i * 0.262F)), i % 8 == 0 ? 40 : 20, 1);
            }
            if (t < 26 || t > 74 || t % 8 != 2) return;            // and what it threw up comes down
            Vec3 at = t % 16 == 10 ? boss.floor(prey()) : boss.anywhere(10);
            warn(at, 1.9, 30);
            IGoByJake.forlornfossil.entity.Shot.fire(boss, IGoByJake.forlornfossil.entity.Shot.Kind.REEF, at.add(0, 22, 0), new Vec3(0, -0.02, 0), 8).lands((s, on) -> {
                heard(at, SoundEvents.GENERIC_EXPLODE, 1.2F, 1.1F);
                boss.burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSSY_COBBLESTONE.defaultBlockState()), at.add(0, 0.4, 0), 50, 0.9, 0.25);
                for (LivingEntity e : near(at.add(0, 1, 0), 1.9, -1)) if (e != on) boss.strike(e, 8, e.position().subtract(at).multiply(1, 0, 1).normalize().scale(0.6).add(0, 0.4, 0));
            });
        }
    };

    private final LairMove<Driftback> daze = new LairMove<>(this, "daze", 16, STUN, 20, 10) {
        @Override
        public void windup(int t) {
            if (t == 0) cry(SoundEvents.TURTLE_DEATH, 5F, 0.4F);
            if (t == 14) {
                cry(SoundEvents.ANVIL_LAND, 3F, 0.3F);
                boss.shake(true);
            }
        }

        @Override
        public void active(int t) {
            if (t % 26 == 12) cry(SoundEvents.TURTLE_HURT, 4F, 0.35F);
            if (boss.comesRound()) boss.nextStage();
        }
    };

    private final LairMove<Driftback> death = new LairMove<>(this, "death", 44, 88, 12, 0) {
        @Override
        public void windup(int t) {
            if (t == 2) cry(SoundEvents.RAVAGER_ROAR, 6F, 0.3F);
            if (t % 9 == 0) boss.shake(false);
        }

        @Override
        public void active(int t) {
            if (t == 7) {
                cry(SoundEvents.GENERIC_EXPLODE, 4F, 0.4F);
                boss.shake(true);
                boss.burst(boss.soil(), boss.body.now.head(), 80, 2, 0.3);
            }
            if (t % 10 == 0) boss.burst(ParticleTypes.CLOUD, boss.body.now.head(), 8, 1, 0.02);
        }

        @Override
        public void recover(int t) {
            if (t != 10) return;
            boss.flare(boss.body.now.head(), 90, 1.4, 0.9);
            cry(SoundEvents.CONDUIT_DEACTIVATE, 5F, 0.4F);
            boss.end();
        }
    };

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(SPOT, new Vector3f(0, 0, 8));
        entityData.define(EYES, new Vector3f(0, 0, 8));
        entityData.define(SUNK, 0F);
        entityData.define(ADRIFT, false);
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Wild", wild);
        tag.putBoolean("Adrift", adrift());
        tag.putInt("About", about);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        noPhysics = true;
        setNoGravity(true);
        wild = tag.getBoolean("Wild");
        about = tag.getInt("About");
        entityData.set(ADRIFT, tag.getBoolean("Adrift"));
        if (!asleep()) {                                            // saved with the sea over it, perhaps
            stripped = 22;
            sea = HIGH;
        }
    }

    static Driftback lay(net.minecraft.world.level.ServerLevelAccessor level, BlockPos home) {
        return lay(ForlornFossil.DRIFTBACK.get(), level, home);
    }
}
