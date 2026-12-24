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
 * You fight it standing on it, and it is made of parts. Four flippers and a tail lie in the water, out of anyone's reach, until one
 * of them comes over the side and slaps the deck. Then a wall of water runs across it, to be jumped; and what has come down lies
 * there for a good while, soft as it is, while the rest of it goes on. Each has only so much in it. Once that is spent it slides
 * back into the sea and does not come up again, and that hurts so much that the head comes crashing down on the deck: the one
 * thing that ever stops it. What it has left it uses all the harder. The end of it is a head, a shell, and a great deal of sea.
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
    private static final int HEAD = 0, NECK = 1, FLIPPER = 3, TAIL = 11, WATER = 0x7FD4E8;
    /** What of it has had enough: a bit for each flipper, and one for the tail. */
    private static final EntityDataAccessor<Integer> LOST = SynchedEntityData.defineId(Driftback.class, EntityDataSerializers.INT);
    private static final int WHIP = 4;
    /** How much each of them has in it, of all there is. */
    private static final float EACH = 0.1F;

    public final TurtleBody body = new TurtleBody();
    private final TurtleBody.Frame frame = new TurtleBody.Frame();
    private final float[] worn = new float[5];
    private int beaten = -1;
    private double leans;
    private int stripped, more, turn;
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
        BossPart[] all = new BossPart[14];
        all[HEAD] = new BossPart(this, 2.7F, 2.2F);
        all[NECK] = new BossPart(this, 1.8F, 1.8F);
        all[NECK + 1] = new BossPart(this, 1.8F, 1.8F);
        for (int i = 0; i < 8; i++) all[FLIPPER + i] = new BossPart(this, 2.6F, 1.5F);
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
        for (int i = 0; i < 8; i++) parts[FLIPPER + i].middle(f.tip[i / 2].lerp(f.elbow[i / 2], i % 2 == 0 ? 0.12 : 0.46));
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
        body.pose(move, stage, t, n, asleep(), spot(), new Vec3(entityData.get(EYES)), side(), entityData.get(LOST), tickCount);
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
        TurtleBody.place(frame, position(), age, 0.8, out);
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
        entityData.set(LOST, 0);
        java.util.Arrays.fill(worn, 0);
        beaten = -1;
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
        if (beaten >= 0 && !dying()) {
            int which = beaten;
            beaten = -1;
            entityData.set(LOST, entityData.get(LOST) | 1 << which);
            Vec3 at = which == WHIP ? body.now.tail[6] : body.now.tip[which];
            burst(ParticleTypes.CLOUD, at, 30, 1.2, 0.1);
            burst(new IGoByJake.forlornfossil.entity.Hue(WATER), at, 40, 1.4, 0.3);
            heard(at, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 3F, 0.5F);
            startMove(daze);
        }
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

    // ------------------------------------------------------------------ its parts

    /** Has this flipper (or the tail: 4) had enough? */
    public boolean lost(int which) {
        return (entityData.get(LOST) >> which & 1) != 0;
    }

    /** How many of its five have. */
    public int losses() {
        return Integer.bitCount(entityData.get(LOST));
    }

    private int flippers() {
        return 4 - Integer.bitCount(entityData.get(LOST) & 15);
    }

    /** Does it lie on the deck, where one can get at it? */
    private boolean aboard(int which) {
        if (body.now.neck[0] == null || lost(which)) return false;
        return (which == WHIP ? body.now.tail[6] : body.now.tip[which]).subtract(position()).horizontalDistance() < ARENA + 0.5;
    }

    /** One that still can: the nearest to this place, mostly. */
    private int some(Vec3 at) {
        int best = -1;
        for (int i = 0; i < 4; i++) if (!lost(i) && (best < 0 || TurtleBody.palm(i).distanceToSqr(at) * (i == turn ? 2.5 : 1) < TurtleBody.palm(best).distanceToSqr(at) * (best == turn ? 2.5 : 1))) best = i;
        turn = best;
        return best;
    }

    public boolean bared() {
        return stripped > 18;
    }

    // ------------------------------------------------------------------ the fight

    @Override
    protected List<BossPhase<?>> createPhases() {
        return List.of(new Act<>(this, "adrift", 0.8, this::choose, () -> { }, () -> { }), new Act<>(this, "under way", 0.5, this::choose, () -> { }, () -> after = losses() < 5 ? tide : flood),
                new Act<>(this, "overboard", -1, this::choose, () -> { }, () -> after = breach));
    }

    private BossMove<?> choose() {
        if (after != null) {
            BossMove<?> m = after;
            after = null;
            return m;
        }
        Vec3 p = prey().subtract(middle());
        int gone = losses(), hands = flippers();
        may(slam, hands > 0 ? 12 : 0);
        may(rake, hands > 0 ? 5 : 0);
        may(clap, !lost(0) && !lost(1) || !lost(2) && !lost(3) ? 5 : 0);
        may(drum, hands > 1 && gone > 0 ? 4 : 0);
        may(pound, lost(WHIP) ? 0 : 6);
        may(lash, lost(WHIP) ? 0 : p.z < 2 ? 6 : 0);
        may(snap, p.z > -2.5 ? 5 + gone : 0);
        may(jet, 4);
        may(boarders, critters(Critter.Kind.CRABLET).size() < 3 ? 2 : 0);
        may(tide, gone > 0 ? 5 : 0);
        may(roll, gone > 1 ? 3 : 0);
        may(flood, gone > 2 ? 5 : 0);
        may(breach, gone > 2 ? 4 : 0);
        return pick();
    }

    /** Whoever stands about its chin too long finds that they are standing on it. */
    @Override
    @Nullable
    protected BossMove<?> makesRoom() {
        if (!body.ready()) return null;                              // at its chin, that is; what it leaves lying on the deck it leaves lying there
        Vec3 chin = body.now.head();
        for (LivingEntity e : challengers()) if (e.position().subtract(chin).horizontalDistance() < 4.5) return flip;
        return null;
    }

    public boolean open() {
        return doing("daze") && stage() == BossMove.Stage.ACTIVE;
    }

    @Override
    @Nullable
    public Vec3 dizzy() {
        return body.ready() && open() ? body.now.head().add(0, 2.2, 0) : null;
    }

    @Override
    protected float suffers(DamageSource source, float amount, @Nullable Vec3 from) {
        if (doing("wake")) return 0;
        int on = struck();
        if (on < FLIPPER) return amount * (on == HEAD ? open() ? 1.6F : 0.9F : 0.65F);
        int which = on >= TAIL ? WHIP : (on - FLIPPER) / 2;
        if (!aboard(which)) return 0;                                // out there it is only something in the water
        float much = Math.min(amount * 0.95F, Math.max(1, getMaxHealth() * EACH - worn[which]));
        worn[which] += much;
        if (tickCount % 2 == 0) burst(new IGoByJake.forlornfossil.entity.Hue(WATER), from == null ? body.now.tip[which & 3] : from, 6, 0.3, 0.15);
        if (worn[which] >= getMaxHealth() * EACH - 0.01F) beaten = which;
        return much;
    }

    @Override
    protected void wounded(DamageSource source, float amount) {
        if (tickCount % 3 == 0) cry(SoundEvents.TURTLE_HURT, 1.6F, 0.4F);
    }

    /** Nobody runs round this one: it is what they run on. */
    @Override
    protected boolean flanked() {
        return false;
    }

    /** Where the one it is after stands, or is going to, within reach of the head. */
    private Vec3 aim(boolean leads) {
        Vec3 p = (leads ? ahead(12) : prey()).subtract(middle()).multiply(1, 0, 1);
        p = new Vec3(p.x, 0, Math.max(p.z, -1.5));
        Vec3 out = p.subtract(TurtleBody.nape()).multiply(1, 0, 1);
        if (out.length() > 12.4) p = TurtleBody.nape().multiply(1, 0, 1).add(out.normalize().scale(12.4));
        return p.length() > 11 ? p.normalize().scale(11) : p;
    }

    /** Something heavy comes down here, and the water it sends up goes all the way across: a ring as high as your knee. Jump it. */
    private void waves(Vec3 at, double strong) {
        Field.ripple(this, at, 23, 44, WATER, 7);
        heard(at, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 3F, 0.5F);
        heard(at, SoundEvents.GENERIC_EXPLODE, 1.6F, 0.6F);
        burst(soil(), at, 40, 1.2, 0.3);
        splash(at.add(0, 0.4, 0), 90, 2.4);
        shake(strong > 1);
    }

    /** Under the flat of it. */
    private void slaps(int i, double strong) {
        Vec3 at = deck(TurtleBody.slap(i)), hand = deck(TurtleBody.shoulder(i));
        for (LivingEntity e : challengers()) if (off(at.add(at.subtract(hand).normalize()), hand, e.position()) < 2.2 && Math.abs(e.getY() - at.y) < 3) {
            Vec3 out = e.position().subtract(at).multiply(1, 0, 1);
            strike(e, 13, (out.length() < 0.1 ? new Vec3(0, 0, 1) : out.normalize()).add(0, 0.5, 0));
        }
        waves(deck(TurtleBody.palm(i)), strong);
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

    /** Rears back, and the whole neck comes down over the rim; again, and again where you are going. After the last one its chin lies on the deck for a while. */
    private final LairMove<Driftback> snap = new LairMove<>(this, "snap", 24, 9, 34, 6) {
        @Override
        public void start() {
            super.start();
            if (more <= 0) more = boss.losses() > 2 ? 3 : 2;
            bit = false;
        }

        @Override
        public void windup(int t) {
            if (t < 9) spot(aim(more % 2 == 1));
            if (t == 9) {
                warn(deck(spot()), 2.2, 17);
                cry(SoundEvents.TURTLE_AMBIENT_LAND, 4F, 0.3F);
            }
        }

        @Override
        public void active(int t) {
            if (t == 1) cry(SoundEvents.RAVAGER_ATTACK, 4F, 0.4F);
            if (t == 4) {
                cry(SoundEvents.ANVIL_LAND, 3F, 0.4F);
                boss.burst(boss.soil(), deck(spot()).add(0, 0.2, 0), 50, 1, 0.3);
                boss.shake(false);
            }
            if (t < 3 || t > 6 || bit) return;
            Vec3 at = boss.middle().add(spot()).add(0, 0.8, 0);
            for (LivingEntity e : boss.challengers()) if (e.getBoundingBox().distanceToSqr(at) < 2 * 2 && strike(e, 15, e.position().subtract(at).multiply(1, 0, 1).normalize().scale(0.9).add(0, 0.55, 0))) bit = true;
        }

        @Override
        public void recover(int t) {
            if (t == 4 && --more > 0) boss.startMove(this);
        }
    };

    /**
     * A flipper, up over the side and flat on the deck, and the water it throws up goes right across. Then it lies there, and all
     * there is to it is within reach. What is left of the others goes on meanwhile, each from its own side: jump, strike, jump.
     */
    private final LairMove<Driftback> slam = new LairMove<>(this, "slam", 24, 122, 12, 6) {
        @Override
        public void start() {
            super.start();
            boss.side(Math.max(0, some(prey().subtract(boss.middle()))));
        }

        @Override
        public void windup(int t) {
            if (t != 4) return;
            splash(boss.body.now.tip[boss.side() & 3], 60, 2);
            covers(boss.side() & 3, 23);
        }

        private void covers(int i, int ticks) {
            Vec3 a = deck(TurtleBody.slap(i)), b = deck(TurtleBody.shoulder(i).scale(0.86));
            lane(b, a.add(a.subtract(b).normalize().scale(1.4)), 4, ticks, 99);
        }

        @Override
        public void active(int t) {
            int i = boss.side() & 3;
            if (t == 3) slaps(i, 2);
            for (int k = 0; k < 3; k++) {
                int at = TurtleBody.FIRST + k * TurtleBody.NEXT, h = TurtleBody.helper(entityData.get(LOST), i, k);
                if (t == at - 18) {
                    if (h >= 0) covers(h, 18);
                    else stones(deck(k % 2 == 0 ? prey().subtract(boss.middle()) : ahead(16).subtract(boss.middle())), 24);
                }
                if (t == at && h >= 0) slaps(h, 1);
            }
        }
    };

    /** One of the rocks it carries, shaken loose, comes down here. */
    private void stones(Vec3 at, int ticks) {
        Field.warn(this, at, 1.9, ticks);
        IGoByJake.forlornfossil.entity.Shot.fire(this, IGoByJake.forlornfossil.entity.Shot.Kind.REEF, at.add(0, 0.034 * ticks * ticks * 0.72, 0), new Vec3(0, -0.02, 0), 8).lands((s, on) -> {
            heard(at, SoundEvents.GENERIC_EXPLODE, 1.2F, 1.1F);
            burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSSY_COBBLESTONE.defaultBlockState()), at.add(0, 0.4, 0), 50, 0.9, 0.25);
            for (LivingEntity e : challengers()) if (e != on && e.position().distanceTo(at) < 1.9) strike(e, 8, e.position().subtract(at).multiply(1, 0, 1).normalize().scale(0.6).add(0, 0.4, 0));
        });
    }

    /** Two of them, from both sides, flat against each other across the deck; and there they lie. */
    private final LairMove<Driftback> clap = new LairMove<>(this, "clap", 26, 84, 12, 6) {
        @Override
        public void start() {
            super.start();
            boolean front = !lost(0) && !lost(1), back = !lost(2) && !lost(3);
            boss.side(front && (!back || prey().subtract(boss.middle()).z > 0) ? 0 : 2);
        }

        @Override
        public void windup(int t) {
            if (t == 2) cry(SoundEvents.TURTLE_AMBIENT_LAND, 4F, 0.4F);
            Vec3 m = TurtleBody.claps(boss.side());
            if (t == 6) for (int s = -1; s <= 1; s += 2) lane(deck(m.add(s * 10.5, 0, 0)), deck(m.add(s * 0.6, 0, 0)), 3.6, 22, 1.8);
        }

        @Override
        public void active(int t) {
            Vec3 m = deck(TurtleBody.claps(boss.side()));
            if (t >= 1 && t <= 5) for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(m);
                if (Math.abs(d.z) < 1.9 && Math.abs(d.x) < 11 && Math.abs(d.x) > 9.5 - t * 2.2 && d.y < 2.2 && d.y > -2) boss.strike(e, 14, new Vec3(0, 0.55, d.z >= 0 ? 1 : -1));
            }
            if (t == 5) waves(m, 2);
            if (t == 38 || t == 62) stones(deck((t == 38 ? prey() : ahead(16)).subtract(boss.middle())), 24);
        }
    };

    /** Lays one on the deck at the edge, and draws it round to the other side. Over it, or out of its way. */
    private final LairMove<Driftback> rake = new LairMove<>(this, "rake", 22, TurtleBody.RAKES + 44, 10, 6) {
        @Override
        public void start() {
            super.start();
            boss.side(Math.max(0, some(prey().subtract(boss.middle()))) + (boss.random.nextBoolean() ? 4 : 0));
        }

        @Override
        public void windup(int t) {
            int i = boss.side() & 3;
            if (t == 2) splash(boss.body.now.tip[i], 60, 2);
            Vec3 way = TurtleBody.rakes(i);
            if (t == 4) fan(boss.middle().add(TurtleBody.shoulder(i)), way, 54, way.length() + 0.8, 20);
        }

        @Override
        public void active(int t) {
            int i = boss.side() & 3;
            if (t == 4) heard(deck(TurtleBody.slap(i)), SoundEvents.GRINDSTONE_USE, 4F, 0.4F);
            if (t < 2 || t > TurtleBody.RAKES + 4) return;
            Vec3 tip = boss.body.now.tip[i], hand = boss.body.now.elbow[i], was = boss.body.before.tip[i];
            if (t % 2 == 0) splash(tip, 14, 0.8);
            for (LivingEntity e : boss.challengers()) if (off(hand, tip, e.position()) < 1.7 && e.getY() < boss.middle().y + 0.8) boss.strike(e, 11, tip.subtract(was).multiply(1, 0, 1).normalize().scale(1.2).add(0, 0.5, 0));
        }
    };

    /** The tail, right up over its own back, and down along the middle of it. Then that lies there. */
    private final LairMove<Driftback> pound = new LairMove<>(this, "pound", 28, 92, 14, 6) {
        @Override
        public void windup(int t) {
            if (t == 2) splash(boss.middle().add(TurtleBody.rump()), 90, 2);
            if (t == 6) lane(deck(new Vec3(0, 0, -11.8)), deck(new Vec3(0, 0, 0.8)), 3.4, 25, 99);
        }

        @Override
        public void active(int t) {
            if (t == 3) {
                for (LivingEntity e : boss.challengers()) {
                    Vec3 d = e.position().subtract(boss.middle());
                    if (Math.abs(d.x) < 1.9 && d.z < 1.8 && d.y < 3) boss.strike(e, 13, new Vec3(d.x >= 0 ? 1 : -1, 0.5, 0));
                }
                waves(deck(new Vec3(0, 0, -1.5)), 2);
            }
            if (t == 30 || t == 54 || t == 74) stones(deck((t == 54 ? ahead(16) : prey()).subtract(boss.middle())), 24);
        }
    };

    /** All of them in turn. Keep jumping. */
    private final LairMove<Driftback> drum = new LairMove<>(this, "drum", 16, TurtleBody.SLAP * 6, 18, 18) {
        @Override
        public void start() {
            super.start();
            boss.side(TurtleBody.nearest(prey().subtract(boss.middle())));
        }

        private int which(int k) {
            return TurtleBody.drums(entityData.get(LOST), boss.side(), k);
        }

        @Override
        public void active(int t) {
            int k = t / TurtleBody.SLAP, q = t % TurtleBody.SLAP;
            if (k >= 5) {
                boss.nextStage();
                return;
            }
            Vec3 a = deck(TurtleBody.slap(which(k))), b = deck(TurtleBody.shoulder(which(k)).scale(0.86));
            if (q == 1) lane(b, a.add(a.subtract(b).normalize().scale(1.4)), 4, TurtleBody.LANDS - 1, 99);
            if (q == TurtleBody.LANDS) slaps(which(k), 1);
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
     * It is no higher than your knee: jump it, twice.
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
            fan(lies(0)[0], lies(0)[1], 32, 22, 22);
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

    /** One of its own is done for. Up goes the head, and down on the deck, and there it lies until it has got over it. */
    private final LairMove<Driftback> daze = new LairMove<>(this, "daze", 14, STUN, 18, 8) {
        @Override
        public void windup(int t) {
            more = 0;
            if (t != 1) return;
            cry(SoundEvents.TURTLE_HURT, 6F, 0.3F);
            cry(SoundEvents.RAVAGER_ROAR, 5F, 0.5F);
            boss.shake(true);
            warn(deck(new Vec3(1.1, 0, 4.6)), 2.6, 16);
        }

        @Override
        public void active(int t) {
            if (t == 5) {
                Vec3 at = deck(new Vec3(1.1, 0, 4.6));
                heard(at, SoundEvents.GENERIC_EXPLODE, 3F, 0.5F);
                boss.shake(true);
                boss.burst(boss.soil(), at, 70, 1.4, 0.3);
                for (LivingEntity e : near(at.add(0, 1, 0), 2.4, -1)) boss.strike(e, 6, e.position().subtract(at).multiply(1, 0, 1).normalize().scale(0.8).add(0, 0.4, 0));
            }
            if (t > 10 && boss.comesRound()) boss.nextStage();
        }
    };

    /** Where the shell has holes to breathe through. */
    private static final Vec3[] VENTS = {new Vec3(0, 0, -6.5), new Vec3(-6.2, 0, 3), new Vec3(6.2, 0, 3)};

    /**
     * It heaves, and the sea comes over the rim: a wall too high to jump, from one end of the deck to the other. But a turtle has to
     * breathe, and where it does, it blows. Stand there, and you go up over the wave.
     */
    private final LairMove<Driftback> tide = new LairMove<>(this, "tide", 46, 98, 10, 8) {
        private static final int WAVE = 34, SECOND = 60;
        private static final double FAST = 0.78;

        /** Where the wave is this long after it came aboard, along the deck; NaN = there is none. */
        private double wave(int t, int k) {
            int q = t - k * SECOND;
            return q < 0 || q > WAVE || k > 0 && losses() < 3 ? Double.NaN : (k == 0 ? 1 : -1) * (13 - q * FAST);
        }

        private void breathes(double hard) {
            for (Vec3 v : VENTS) {
                Vec3 at = deck(v);
                boss.burst(ParticleTypes.BUBBLE_POP, at.add(0, 0.2, 0), 4, 0.6, 0.02);
                if (boss.level() instanceof net.minecraft.server.level.ServerLevel l) for (int i = 0; i < 3; i++) l.sendParticles(new IGoByJake.forlornfossil.entity.Mote(0xF4FDFF, 2F, 12), at.x + boss.random.nextGaussian() * 0.5, at.y + 0.1, at.z + boss.random.nextGaussian() * 0.5, 0, 0, hard, 0, 1);
            }
        }

        @Override
        public void windup(int t) {
            if (t == 2) cry(SoundEvents.CONDUIT_ACTIVATE, 5F, 0.4F);
            if (t == 6) for (Vec3 v : VENTS) {
                Field.mark(boss, deck(v), 1.9, 46, 0xFFFFFF, 0);
                heard(deck(v), SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 3F, 1F);
            }
            if (t > 6) breathes(0.12 + t * 0.006);
            if (t > 14 && t % 2 == 0) for (int i = -3; i <= 3; i++) boss.burst(ParticleTypes.SPLASH, boss.middle().add(i * 3, 0.5, Math.sqrt(170 - i * i * 9)), 12, 0.8, 0.3);
            if (t == 30) boss.shake(false);
        }

        @Override
        public void active(int t) {
            if (t > WAVE + 2 && losses() < 3) {
                boss.nextStage();
                return;
            }
            if (t == WAVE + 2) for (Vec3 v : VENTS) Field.mark(boss, deck(v), 1.9, SECOND - WAVE, 0xFFFFFF, 0);
            breathes(0.3);
            for (int k = 0; k < 2; k++) {
                double z = wave(t, k);
                if (Double.isNaN(z)) continue;
                int way = k == 0 ? -1 : 1;
                if (t % 6 == 0) heard(boss.middle().add(0, 1, z), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 3F, 0.4F);
                if (boss.level() instanceof net.minecraft.server.level.ServerLevel l) for (double x = -12.4; x <= 12.4; x += 0.8) {
                    if (x * x + z * z > 170) continue;
                    double y = boss.middle().y;
                    l.sendParticles(new IGoByJake.forlornfossil.entity.Mote(0x4FB4D8, 5F, 7), boss.middle().x + x, y + 0.9, boss.middle().z + z, 2, 0.2, 0.6, 0.15, 0);
                    l.sendParticles(new IGoByJake.forlornfossil.entity.Mote(WATER, 5F, 6), boss.middle().x + x, y + 2.3, boss.middle().z + z + way * 0.2, 1, 0.3, 0.4, 0.15, 0);
                    l.sendParticles(new IGoByJake.forlornfossil.entity.Mote(0xF4FDFF, 4F, 6), boss.middle().x + x, y + 3.2 + 0.3 * Math.sin(x + t), boss.middle().z + z + way * 0.7, 1, 0.3, 0.15, 0.2, 0);
                }
                for (Vec3 v : VENTS) if (Math.abs((z - v.z) * way + 6.4) < FAST / 2 + 0.01) {               // it is nearly there
                    Vec3 at = deck(v);
                    splash(at, 60, 0.7);
                    boss.darts(new IGoByJake.forlornfossil.entity.Hue(WATER), at.add(0, 0.4, 0), 24, 0.12, 1);
                    heard(at, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, 3F, 1.4F);
                    for (LivingEntity e : boss.challengers()) if (e.position().subtract(at).horizontalDistance() < 2.1 && e.getY() < at.y + 3) {
                        Harm.shove(e, new Vec3(0, 1.05, 0));
                        e.fallDistance = -10;
                    }
                }
                for (LivingEntity e : boss.challengers()) {
                    Vec3 d = e.position().subtract(boss.middle());
                    if (Math.abs(d.z - z) < 1.1 && d.y < 2.9 && d.y > -2 && d.horizontalDistance() < ARENA + 1) boss.strike(e, 11, new Vec3(0, 0.5, way * 1.3));
                }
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
        }
    };

    /** The deck jumps under whoever stands at something of it: right across, to where its head can get at them. No harm done. */
    private final LairMove<Driftback> flip = new LairMove<>(this, "flip", 6, 6, 6, 2) {
        @Override
        public void active(int t) {
            if (t != 0) return;
            cry(SoundEvents.TURTLE_AMBIENT_LAND, 4F, 0.6F);
            boss.shake(false);
            for (LivingEntity e : boss.challengers()) {
                boolean near = false;
                for (BossPart p : boss.boxes()) near |= p.getBoundingBox().inflate(4).intersects(e.getBoundingBox());
                if (!near) continue;
                heard(e.position(), SoundEvents.PISTON_EXTEND, 4F, 0.7F);
                boss.burst(boss.soil(), e.position().add(0, 0.2, 0), 40, 1.2, 0.3);
                boss.shove(e, new Vec3(0, 0.55, 0));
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

    /** Over to one side, and over to the other: everything slides, and the low side is where the sea comes aboard. Crouching helps. */
    private final LairMove<Driftback> roll = new LairMove<>(this, "roll", 22, 150, 12, 8) {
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
     * The whole of it, out of the water: up you go, down it comes, and then the rocks it threw up. All of the deck is
     * red before it jumps; so be in the air with it.
     */
    private final LairMove<Driftback> breach = new LairMove<>(this, "breach", 44, 96, 24, 22) {
        @Override
        public void windup(int t) {
            if (t % 10 == 0) boss.shake(false);
            if (t == 4) cry(SoundEvents.TURTLE_AMBIENT_LAND, 5F, 0.25F);
            if (t == 6) fan(boss.middle(), new Vec3(0, 0, 1), 180, ARENA - 0.6, 37);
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
            if (t < 26 || t > 74 || t % 8 != 2) return;            // and what it threw up comes down
            stones(t % 16 == 10 ? boss.floor(prey()) : boss.anywhere(10), 30);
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
        entityData.define(LOST, 0);
        entityData.define(EYES, new Vector3f(0, 0, 8));
        entityData.define(ADRIFT, false);
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Wild", wild);
        tag.putBoolean("Adrift", adrift());
        tag.putInt("About", about);
        tag.putInt("Lost", entityData.get(LOST));
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        noPhysics = true;
        setNoGravity(true);
        wild = tag.getBoolean("Wild");
        about = tag.getInt("About");
        entityData.set(ADRIFT, tag.getBoolean("Adrift"));
        if (!asleep()) stripped = 22;
        entityData.set(LOST, tag.getInt("Lost"));
    }

    static Driftback lay(net.minecraft.world.level.ServerLevelAccessor level, BlockPos home) {
        return lay(ForlornFossil.DRIFTBACK.get(), level, home);
    }
}
