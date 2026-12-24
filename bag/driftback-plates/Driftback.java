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
 * You fight it standing on it, and what you stand on is the fight. Its back is made of six-sided plates, and it can throw every
 * one of them up like the lid of a box: under you, in patterns, all of a third at a time. A plate that is up stays up for a
 * while, and is good to stand behind: water stops at it. So does the beak. Stand behind one when it bites, and it has bitten
 * into its own shell and cannot get loose. That is the one thing that ever stops it.
 * <p>
 * The head comes over the front rim, the tail over the back one, the flippers over the sides; whatever it brings aboard can
 * be hit. Later the plates of its rim come loose and skim across, it leans over until everything slides, and in the end it jumps.
 * <p>
 * Out at sea it is only a green hump that drifts by now and then, and goes its way if it is let be ({@link Drifting}).
 * Strike it, and it comes up under you.
 * <p>
 * The entity itself stays in the middle of the deck and cannot be touched; all there is to hit are its boxes.
 */
public class Driftback extends Quarry {
    /** From the middle of the deck: where the move under way is aimed, and where the one it is after is. */
    private static final EntityDataAccessor<Vector3f> SPOT = SynchedEntityData.defineId(Driftback.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Vector3f> EYES = SynchedEntityData.defineId(Driftback.class, EntityDataSerializers.VECTOR3);
    /** Passing by, not lying anywhere. */
    private static final EntityDataAccessor<Boolean> ADRIFT = SynchedEntityData.defineId(Driftback.class, EntityDataSerializers.BOOLEAN);
    public static final double ARENA = 12.6;
    /** How long it stays about before it goes down again. */
    private static final int STAYS = 6000;
    private static final int HEAD = 0, NECK = 1, FLIPPER = 3, TAIL = 7, WATER = 0x7FD4E8;
    /** How high a plate stands when it is up, and how long. */
    private static final int LID = 3, STANDS = 260;

    public final TurtleBody body = new TurtleBody();
    private final TurtleBody.Frame frame = new TurtleBody.Frame();
    /** Plates that are up, on their way, or about to be. */
    private final java.util.List<Plate> plates = new java.util.ArrayList<>();
    private double leans;
    private int stripped, more;
    private boolean bit;
    /** It came in from the sea, and that is where it goes when this is over. */
    private boolean wild;
    private int about, sinks;
    @Nullable
    private BossMove<?> after;

    private static final class Plate {
        private final int which, stays;
        private int when, high;
        private boolean falls;

        private Plate(int which, int when, int stays) {
            this.which = which;
            this.when = when;
            this.stays = stays;
        }
    }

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
        BossPart[] all = new BossPart[10];
        all[HEAD] = new BossPart(this, 2.7F, 2.2F);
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
        body.pose(move, stage, t, n, asleep(), spot(), new Vec3(entityData.get(EYES)), side(), tickCount);
        body.tick(position(), !asleep() && !(move.equals("wake") && stage == 0));
        leans = move.equals("roll") ? tip(stage, t, n) : 0;
        if (level().isClientSide && !asleep() && move.equals("roll")) IGoByJake.forlornfossil.client.Shake.aboard(position(), ARENA + 3, leans);
    }

    /** When it leans over, everything on it slides, unless there is a plate in the way. */
    @Override
    public void tick() {
        super.tick();
        if (!isRemoved() && !adrift() && Math.abs(leans) > 2) tugs(e -> e.onGround() && e.position().subtract(position()).horizontalDistance() < ARENA ? new Vec3(Math.sin(Math.toRadians(leans)) * (e.isShiftKeyDown() ? 0.08 : 0.24), 0, 0) : null);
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
        TurtleBody.Shed shed = null;
        double t = stageTicks() + partial;
        if (doing("shed") && stage() == BossMove.Stage.ACTIVE && t % TurtleBody.ROUND >= TurtleBody.FLIES) shed = new TurtleBody.Shed(Math.min(2, (int) t / TurtleBody.ROUND), t % TurtleBody.ROUND - TurtleBody.FLIES, spot());
        TurtleBody.place(frame, position(), age, 0.8, shed, out);
    }

    /** Its middle may be inside one of its own plates. */
    @Override
    public Vec3 getLightProbePosition(float partial) {
        return adrift() ? super.getLightProbePosition(partial) : position().add(0, 6, 0);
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
        plates.clear();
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
        plates.removeIf(this::moves);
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

    // ------------------------------------------------------------------ its plates

    /** This one is going to come up: white shows which, and then whoever stands on it goes up with it. If it is up already, it comes down. */
    private void lifts(int which, int warn, int stays) {
        for (Plate p : plates) if (p.which == which) {
            if (p.high == LID && stays == 0) p.falls = true;
            return;
        }
        Vec3 m = floor(middle().add(DriftIsle.middle(which)));
        Field.warn(this, m, 2.3, warn);
        plates.add(new Plate(which, tickCount + warn, stays));
    }

    /** Is there a plate up here, more than half way? */
    public boolean raised(Vec3 at) {
        Vec3 d = at.subtract(middle());
        if (d.horizontalDistance() > 11.4 || DriftIsle.seam(Mth.floor(d.x), Mth.floor(d.z))) return false;
        int which = DriftIsle.plate(Mth.floor(d.x), Mth.floor(d.z));
        for (Plate p : plates) if (p.which == which) return p.high > 1;
        return false;
    }

    /** One tick of it. True when it is back where it belongs. */
    private boolean moves(Plate p) {
        int t = tickCount - p.when;
        if (t < 0) {
            if (t % 3 == 0 && level() instanceof net.minecraft.server.level.ServerLevel l) each(p.which, (x, z) -> {                    // its outline
                if (random.nextInt(3) == 0) l.sendParticles(new IGoByJake.forlornfossil.entity.Mote(0xFFFFFF, 1.6F, 5), x + 0.5, middle().y + 0.12, z + 0.5, 1, 0.2, 0, 0.2, 0);
            });
            return dying();
        }
        Vec3 m = middle().add(DriftIsle.middle(p.which));
        if (t == 0) {
            heard(m, SoundEvents.PISTON_EXTEND, 3F, 0.5F);
            heard(m, SoundEvents.DEEPSLATE_BREAK, 2F, 0.5F);
            burst(soil(), m.add(0, 0.3, 0), 30, 1.4, 0.2);
            for (LivingEntity e : challengers()) if (on(e, p.which) && e.getY() < m.y + 1.4) {
                Vec3 out = e.position().subtract(m).multiply(1, 0, 1);
                strike(e, 5, (out.lengthSqr() < 0.04 ? Vec3.ZERO : out.normalize().scale(0.34)).add(0, 0.86, 0));
            }
            return false;
        }
        if (!p.falls && p.high < LID) {
            if (t % 2 == 0) {
                layer(p.which, p.high++, true);
                for (LivingEntity e : challengers()) if (on(e, p.which) && e.getY() < m.y + p.high && e.getY() > m.y - 1.5) e.teleportTo(e.getX(), m.y + p.high, e.getZ());
            }
            return false;
        }
        if (!p.falls && t > 8 + p.stays || dying()) p.falls = true;
        if (p.falls && t % 2 == 0) {
            if (p.high == LID) heard(m, SoundEvents.PISTON_CONTRACT, 2F, 0.5F);
            if (p.high > 0) layer(p.which, --p.high, false);
        }
        return p.falls && p.high == 0;
    }

    private static boolean in(int which, int x, int z) {
        return Math.sqrt(x * x + z * z) < 11.2 && DriftIsle.plate(x, z) == which && !DriftIsle.seam(x, z);
    }

    private boolean on(LivingEntity e, int which) {
        return in(which, Mth.floor(e.getX()) - centre().getX(), Mth.floor(e.getZ()) - centre().getZ());
    }

    private interface Column {
        void at(int x, int z);
    }

    private void each(int which, Column what) {
        BlockPos c = centre();
        Vec3 m = DriftIsle.middle(which);
        for (int x = Mth.floor(m.x) - 4; x <= m.x + 4; x++) for (int z = Mth.floor(m.z) - 4; z <= m.z + 4; z++) if (in(which, x, z)) what.at(c.getX() + x, c.getZ() + z);
    }

    private void layer(int which, int y, boolean up) {
        BlockPos c = centre();
        each(which, (x, z) -> {
            BlockPos p = new BlockPos(x, c.getY() + y, z);
            if (up) {
                BlockState s = DriftIsle.shell(x - c.getX(), -1, z - c.getZ());
                mess.quiet(level(), p, s == null ? Blocks.TUFF.defaultBlockState() : s);
            } else {
                BlockState was = mess.was(p);
                mess.quiet(level(), p, was != null && was.is(Blocks.LIGHT) ? was : Blocks.AIR.defaultBlockState());
            }
        });
    }

    /** Knocks a plate down that is up here. */
    private boolean fells(Vec3 at) {
        if (!raised(at)) return false;
        Vec3 d = at.subtract(middle());
        int which = DriftIsle.plate(Mth.floor(d.x), Mth.floor(d.z));
        for (Plate p : plates) if (p.which == which && !p.falls) {
            p.falls = true;
            heard(at, SoundEvents.DEEPSLATE_BREAK, 4F, 0.6F);
            burst(soil(), at.add(0, 1, 0), 60, 1.2, 0.3);
            return true;
        }
        return false;
    }

    /** How many are up, or will be. */
    public int up() {
        return plates.size();
    }

    private int under(Vec3 at) {
        Vec3 d = at.subtract(middle());
        return DriftIsle.plate(Mth.floor(d.x), Mth.floor(d.z));
    }

    public boolean bared() {
        return stripped > 18;
    }

    // ------------------------------------------------------------------ the fight

    @Override
    protected List<BossPhase<?>> createPhases() {
        return List.of(new Act<>(this, "adrift", 0.8, this::choose, () -> { }, () -> { }), new Act<>(this, "under way", 0.5, this::choose, () -> { }, () -> after = ranks),
                new Act<>(this, "overboard", -1, this::choose, () -> { }, () -> after = breach));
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
        may(jet, 5);
        may(heave, up() < 3 ? 8 : 3);
        may(seams, 6);
        may(boarders, critters(Critter.Kind.CRABLET).size() < 3 ? 3 : 0);
        if (act > 0) {
            may(roll, 5);
            may(shed, 7);
            may(ranks, 6);
            may(flood, 6);
        }
        if (act > 1) {
            may(drum, 5);
            may(breach, 6);
        }
        return pick();
    }

    /** Whoever stands about its chin too long finds that they are standing on it. */
    @Override
    @Nullable
    protected BossMove<?> makesRoom() {
        return flip;
    }

    public boolean open() {
        return doing("stuck") && stage() != BossMove.Stage.RECOVER;
    }

    @Override
    @Nullable
    public Vec3 dizzy() {
        return body.ready() && doing("stuck") && stage() == BossMove.Stage.ACTIVE ? body.now.head().add(0, 2.2, 0) : null;
    }

    @Override
    protected float suffers(DamageSource source, float amount, @Nullable Vec3 from) {
        if (doing("wake")) return 0;
        int on = struck();
        if (on >= FLIPPER && shot(source)) return glances(source, middle());              // plated
        if (on == HEAD) return amount * (open() ? 1.6F : 0.9F);
        return amount * (on >= TAIL ? 0.4F : on >= FLIPPER ? 0.5F : 0.65F);
    }

    @Override
    protected void wounded(DamageSource source, float amount) {
        if (tickCount % 3 == 0) cry(SoundEvents.TURTLE_HURT, 1.6F, 0.4F);
    }

    /** Where the one it is after stands, or is going to, within reach of the head. */
    private Vec3 aim(boolean leads) {
        Vec3 p = (leads ? ahead(12) : prey()).subtract(middle()), high = p;
        p = p.multiply(1, 0, 1);
        p = new Vec3(p.x, 0, Math.max(p.z, -1.5));
        Vec3 out = p.subtract(TurtleBody.nape()).multiply(1, 0, 1);
        if (out.length() > 12.4) p = TurtleBody.nape().multiply(1, 0, 1).add(out.normalize().scale(12.4));
        p = p.length() > 11 ? p.normalize().scale(11) : p;
        return raised(middle().add(p)) && high.y > 1.5 ? p.add(0, LID, 0) : p;          // on top of a plate it can be reached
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
    private final LairMove<Driftback> snap = new LairMove<>(this, "snap", 27, 9, 30, 10) {
        @Override
        public void start() {
            super.start();
            more = boss.phaseIndex();
            bit = false;
        }

        @Override
        public void windup(int t) {
            if (t < 9) spot(aim(false));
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
    private final LairMove<Driftback> worry = new LairMove<>(this, "worry", 20, 9, 30, 10) {
        @Override
        public void windup(int t) {
            if (t < 5) spot(aim(more % 2 == 0));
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
        if (t == 2) {                                              // is there anything in the way? Its own shell, say
            Vec3 to = spot(), d = TurtleBody.nape().subtract(to).multiply(1, 0, 1);
            if (to.y < 1) for (double q = 0; q < Math.min(9, d.length() - 1); q += 0.5) {
                Vec3 at = to.add(d.normalize().scale(q));
                if (!raised(middle().add(at)) || raised(middle().add(at.add(d.normalize().scale(1))))) continue;                         // the near edge of it
                spot(at);
                startMove(stuck);
                return;
            }
        }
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
        }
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
            if (t != 3) return;
            slaps(boss.side() & 3, 11);
            Vec3 o = DriftIsle.middle(DriftIsle.plate(-TurtleBody.slap(boss.side() & 3).x * 0.8, -TurtleBody.slap(boss.side() & 3).z * 0.8));
            lifts(DriftIsle.plate(o.x, o.z), 14, STANDS);          // down on one side: up on the other
            lifts(under(ahead(10)), 18, STANDS);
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
     * A jet of water as hard as a lance, laid flat along the deck: it goes across in little more than a second, and back.
     * Crosses run ahead of it along the arc you stand on. It is no higher than your knee: jump it, twice; or stand behind a
     * plate that is up.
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
            double far = 24;
            if (boss.level() instanceof net.minecraft.server.level.ServerLevel l) {
                for (double d = 0; d < 24; d += 0.55) {            // darts of water, all going one way and fast, in a line as hard as a rail
                    Vec3 p = a.add(w.scale(d));
                    if (p.subtract(boss.middle()).horizontalDistance() > ARENA + 1.5) continue;
                    if (raised(p)) {
                        far = d;
                        splash(p, 12, 0.5);
                        break;
                    }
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
                if (off(a, a.add(w.scale(far)), flat) < 1) boss.strike(e, 8, w.scale(0.8).add(0, 0.35, 0));
            }
        }
    };

    /** Its beak is in the edge of a plate. It pulls, and the plate does not mind; until the plate gives. */
    private final LairMove<Driftback> stuck = new LairMove<>(this, "stuck", 6, STUN, 18, 12) {
        @Override
        public void windup(int t) {
            if (t != 1) return;
            cry(SoundEvents.ANVIL_LAND, 5F, 0.5F);
            cry(SoundEvents.TURTLE_HURT, 4F, 0.35F);
            boss.shake(true);
            boss.burst(boss.soil(), boss.middle().add(spot()).add(0, 1.6, 0), 70, 0.8, 0.3);
            for (Plate p : plates) if (p.which == under(boss.middle().add(spot()))) p.when = boss.tickCount - 8;             // that one stays
        }

        @Override
        public void active(int t) {
            for (Plate p : plates) if (p.which == under(boss.middle().add(spot()))) p.when = boss.tickCount - 8 - t % 2;
            if (t % 15 == 7) {
                heard(boss.middle().add(spot()), SoundEvents.DEEPSLATE_HIT, 4F, 0.5F);
                boss.burst(boss.soil(), boss.middle().add(spot()).add(0, 1.6, 0), 14, 0.5, 0.2);
            }
            if (boss.comesRound()) boss.nextStage();
        }

        @Override
        public void recover(int t) {
            if (t == 0) fells(boss.middle().add(spot()));
        }
    };

    /** Shrugs, and here and there a plate flies up: the one you are on, the one you are going to, and one or two besides. They stay up. */
    private final LairMove<Driftback> heave = new LairMove<>(this, "heave", 22, 16, 10, 10) {
        @Override
        public void windup(int t) {
            if (t == 2) {
                cry(SoundEvents.TURTLE_AMBIENT_LAND, 4F, 0.3F);
                lifts(under(prey()), 20, STANDS);
                java.util.List<Integer> all = DriftIsle.plates();
                for (int i = 0; i < 1 + boss.phaseIndex(); i++) lifts(all.get(boss.random.nextInt(all.size())), 20, STANDS);
            }
            if (t == 12) lifts(under(ahead(16)), 18, STANDS);
        }

        @Override
        public void active(int t) {
            if (t == 0) boss.shake(false);
        }
    };

    /** Every third plate, all over its back; then the next third, and the next. The ones that have just been are the ones to be on. */
    private final LairMove<Driftback> ranks = new LairMove<>(this, "ranks", 12, TurtleBody.RANK * 7, 14, 16) {
        private int first;

        @Override
        public void start() {
            super.start();
            first = boss.random.nextInt(3);
            plates.forEach(p -> p.falls = p.high > 0);
        }

        @Override
        public void active(int t) {
            int k = t / TurtleBody.RANK, warn = 24 - 2 * boss.phaseIndex();
            if (t % TurtleBody.RANK != 0) return;
            if (k >= 4 + boss.phaseIndex()) {
                boss.nextStage();
                return;
            }
            cry(SoundEvents.TURTLE_AMBIENT_LAND, 3F, 0.4F + k * 0.05F);
            for (int p : DriftIsle.plates()) if (DriftIsle.kind(p) == (first + k) % 3) lifts(p, warn, 4);
        }

        @Override
        public void recover(int t) {
            if (t == 4) lifts(under(ahead(16)), 20, STANDS);
        }
    };

    /** Water comes up between the plates like blades; be in the middle of one. Then it comes up through the middles; be anywhere else. */
    private final LairMove<Driftback> seams = new LairMove<>(this, "seams", 10, 132, 10, 14) {
        private static final int EVERY = 44, BURSTS = 24;

        private void grooves(net.minecraft.core.particles.ParticleOptions what, int one, double lift) {
            if (!(boss.level() instanceof net.minecraft.server.level.ServerLevel l)) return;
            for (int x = -11; x <= 11; x++) for (int z = -11; z <= 11; z++) {
                if (x * x + z * z > 121 || boss.random.nextInt(one) != 0 || !DriftIsle.seam(x, z)) continue;
                l.sendParticles(what, boss.middle().x - 0.5 + x + boss.random.nextDouble(), boss.middle().y + 0.1, boss.middle().z - 0.5 + z + boss.random.nextDouble(), 0, 0, lift, 0, 1);
            }
        }

        @Override
        public void active(int t) {
            int q = t % EVERY, k = t / EVERY;
            if (q == 0) cry(SoundEvents.CONDUIT_ACTIVATE, 4F, 0.6F + 0.15F * k);
            if (k == 1) {                                          // the middles
                if (q == 0) for (int p : DriftIsle.plates()) {
                    Vec3 at = boss.floor(boss.middle().add(DriftIsle.middle(p)));
                    if (at.distanceTo(prey()) < 9) Field.mark(boss, at, 1.6, BURSTS, WATER, 7).ends(() -> {
                        splash(at, 34, 0.7);
                        boss.darts(new IGoByJake.forlornfossil.entity.Hue(WATER), at.add(0, 0.4, 0), 18, 0.12, 0.9);
                    });
                }
                return;
            }
            if (q < BURSTS) {
                if (q % 2 == 0) grooves(new IGoByJake.forlornfossil.entity.Mote(0xFFFFFF, 1.5F, 5), 2, 0.02);
                return;
            }
            if (q == BURSTS) {
                heard(boss.middle(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 4F, 0.8F);
                heard(boss.middle(), SoundEvents.TRIDENT_RIPTIDE_2, 3F, 0.7F);
                boss.shake(false);
            }
            if (q > BURSTS + 10) return;
            grooves(new IGoByJake.forlornfossil.entity.Mote(q % 2 == 0 ? 0xF4FDFF : WATER, 3F, 7), 2, 0.55);
            grooves(ParticleTypes.SPLASH, 3, 0.4);
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(boss.middle());
                if (d.y > -1 && d.y < 2.4 && d.horizontalDistance() < 11.4 && DriftIsle.seam(Mth.floor(d.x), Mth.floor(d.z))) boss.strike(e, 8, DriftIsle.middle(under(e.position())).subtract(d).multiply(1, 0, 1).normalize().scale(0.35).add(0, 0.45, 0));
            }
        }
    };

    /** The edge of its shell comes off: three plates at a time let go, skim over the deck like stones over a pond, and go home on the other side. Then the gaps; then across. Jump them, or stand between. */
    private final LairMove<Driftback> shed = new LairMove<>(this, "shed", 16, TurtleBody.ROUND * 3, 16, 16) {
        @Override
        public void windup(int t) {
            if (t != 2) return;
            Vec3 d = prey().subtract(boss.middle()).multiply(1, 0, 1);
            spot(d.lengthSqr() < 1 ? new Vec3(0, 0, -1) : d.normalize().scale(-1));
            cry(SoundEvents.TURTLE_SHAMBLE, 5F, 0.4F);
        }

        @Override
        public void active(int t) {
            int q = t % TurtleBody.ROUND, k = t / TurtleBody.ROUND, fly = q - TurtleBody.FLIES;
            double all = TurtleBody.ROUND - TurtleBody.FLIES;
            for (int row = 0; row < 3; row++) {
                if (q == 0) {
                    Vec3 a = TurtleBody.skims(k, row, all * 0.14, spot()), b = TurtleBody.skims(k, row, all * 0.86, spot());
                    lane(boss.middle().add(a.x, 0, a.z), boss.middle().add(b.x, 0, b.z), 3.4, TurtleBody.FLIES, TurtleBody.RIM * TurtleBody.SIZE * 2 / all);
                }
                if (fly < 0) continue;
                Vec3 at = boss.middle().add(TurtleBody.skims(k, row, fly, spot()));
                if (at.y < boss.middle().y - 0.6) continue;
                fells(at);
                boss.burst(boss.soil(), at, 5, 0.8, 0.15);
                Vec3 way = TurtleBody.skims(k, row, fly + 1, spot()).subtract(TurtleBody.skims(k, row, fly, spot())).multiply(1, 0, 1).normalize();
                for (LivingEntity e : boss.challengers()) if (e.position().subtract(at).horizontalDistance() < 2 && e.getY() < boss.middle().y + 0.85) boss.strike(e, 10, way.scale(1.1).add(0, 0.45, 0));
            }
            if (fly == 0) {
                heard(boss.middle().add(TurtleBody.skims(k, 1, 2, spot())), SoundEvents.GRINDSTONE_USE, 4F, 0.5F);
                cry(SoundEvents.TRIDENT_RIPTIDE_1, 4F, 0.6F);
            }
        }
    };

    /** Stretches its neck right up over you, and the sea comes out of it: a column as hard as a pillar, that walks after you and is a little slower than you are. */
    private final LairMove<Driftback> flood = new LairMove<>(this, "flood", 34, 110, 20, 18) {
        private Vec3 at = Vec3.ZERO;

        @Override
        public void windup(int t) {
            if (t < 20) {
                Vec3 p = prey().subtract(boss.middle()).multiply(1, 0, 1);
                at = p.length() < 5 ? p.add(new Vec3(5, 0, 0).yRot(boss.getId())) : p.scale(0.35);                     // it begins beside you
                spot(at);
            }
            if (t == 4) cry(SoundEvents.CONDUIT_ACTIVATE, 5F, 0.5F);
            if (t == 10) IGoByJake.forlornfossil.entity.Ray.cast(boss, () -> !boss.doing("flood") || boss.stage() == BossMove.Stage.RECOVER ? null : new Vec3[]{boss.body.now.head().add(boss.body.now.headWay.scale(1.5)), boss.middle().add(at)}, 2, 24, 110, WATER, 6)
                    .through().touches(e -> Harm.shove(e, e.position().subtract(boss.middle().add(at)).multiply(1, 0, 1).normalize().scale(0.9).add(0, 0.3, 0)));
        }

        @Override
        public void active(int t) {
            Vec3 d = (t % 44 < 26 ? prey() : ahead(12)).subtract(boss.middle()).multiply(1, 0, 1).subtract(at);
            double most = 0.16 + 0.03 * boss.phaseIndex();
            at = d.length() < most ? at.add(d) : at.add(d.normalize().scale(most));
            if (at.length() > 11.5) at = at.normalize().scale(11.5);
            spot(at);
            Vec3 foot = boss.middle().add(at);
            splash(foot.add(0, 0.2, 0), 14, 0.9);
            if (t % 16 == 0) Field.ripple(boss, boss.middle().add(at), 6, 20, WATER, 4);
            if (t % 10 == 0) cry(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2.5F, 0.6F);
            fells(foot);
        }
    };

    /** The plate you stand on, off with it, and you with it: back to the middle. No harm done. */
    private final LairMove<Driftback> flip = new LairMove<>(this, "flip", 7, 6, 8, 2) {
        @Override
        public void active(int t) {
            if (t != 0) return;
            cry(SoundEvents.TURTLE_AMBIENT_LAND, 4F, 0.6F);
            heard(prey(), SoundEvents.PISTON_EXTEND, 4F, 0.7F);
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = boss.middle().subtract(e.position()).multiply(1, 0, 1);
                boolean near = false;
                for (BossPart p : boss.boxes()) near |= p.getBoundingBox().inflate(4).intersects(e.getBoundingBox());
                if (!near) continue;
                boss.burst(boss.soil(), e.position().add(0, 0.2, 0), 40, 1.2, 0.3);
                Harm.shove(e, (d.length() < 2 ? new Vec3(0, 0, -1) : d.normalize()).scale(1.7).add(0, 0.5, 0));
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

    /** Over to one side, and over to the other: everything slides, and the low side is where the sea comes aboard. A plate that is up will hold you; crouching helps. */
    private final LairMove<Driftback> roll = new LairMove<>(this, "roll", 26, 150, 20, 18) {
        @Override
        public void start() {
            super.start();
            boss.side(boss.random.nextBoolean() ? 1 : -1);
        }

        @Override
        public void windup(int t) {
            if (t == 0) {
                cry(SoundEvents.TURTLE_AMBIENT_LAND, 3F, 0.3F);
                for (int i = 0; i < 2; i++) lifts(DriftIsle.plate(5.2 * (i == 0 ? 1 : -1), boss.random.nextInt(3) * 4.5 - 4.5), 24, 170);
            }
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
                    if (!boss.strike(e, 4, new Vec3(0, 1.25, 0))) Harm.shove(e, new Vec3(0, 1.25, 0));               // up you go, whatever else has just hit you
                    e.fallDistance = -10;
                }
                for (int i = 0; i < 24; i++) boss.burst(ParticleTypes.CLOUD, boss.middle().add(new Vec3(13, -1.2, 0).yRot(i * 0.262F)), 6, 0.8, 0.2);
            }
            if (t == 36) {
                boss.shake(true);
                boss.quake(boss.middle(), 13, 8);
                for (int i = 0; i < 24; i++) splash(boss.middle().add(new Vec3(13, -1.2, 0).yRot(i * 0.262F)), i % 8 == 0 ? 40 : 20, 1);
            }
            if (t == 37) for (int p : DriftIsle.plates()) if (boss.random.nextInt(5) == 0) lifts(p, 16, STANDS);                    // and not all of it lies as it did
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
        if (!asleep()) {                                            // saved with half its plates up, perhaps: they come down
            stripped = 22;
            for (int p : DriftIsle.plates()) {
                Plate up = new Plate(p, tickCount - 9, 0);
                up.high = LID;
                up.falls = true;
                plates.add(up);
            }
        }
    }

    static Driftback lay(net.minecraft.world.level.ServerLevelAccessor level, BlockPos home) {
        return lay(ForlornFossil.DRIFTBACK.get(), level, home);
    }
}
