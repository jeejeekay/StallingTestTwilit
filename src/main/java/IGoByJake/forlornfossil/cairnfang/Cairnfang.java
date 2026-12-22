package IGoByJake.forlornfossil.cairnfang;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.block.CairnBlock;
import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.boss.BossPhase;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.entity.PartEntity;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Cairnfang: a dire wolf of withered bone with two stone swords for teeth, wearing twelve smaller wolves for a hide.
 * <p>
 * A blow lands on whoever is nearest on that side. While that place is taken, the wolf there takes it and in the end is
 * shaken off, a real {@link Cairnling}; only where the hide is gone does a blow reach the beast. Each part of the hide is
 * also what lets it do something ({@link Hide}), so stripping it changes how it fights. From the front its fangs turn
 * blows aside. The body is {@link Gait}, the poses {@link Stance}, the moves {@link FangMoves}.
 */
public class Cairnfang extends PhasedBoss {
    private static final EntityDataAccessor<Boolean> ASLEEP = SynchedEntityData.defineId(Cairnfang.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> BOUND = SynchedEntityData.defineId(Cairnfang.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FANGS = SynchedEntityData.defineId(Cairnfang.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> AIM = SynchedEntityData.defineId(Cairnfang.class, EntityDataSerializers.VECTOR3);
    public static final double ARENA = 19.5, WAKES_AT = 9;
    /** What one wolf can take before it lets go. */
    public static final float GRIP = 15;
    public static final int LEFT_FANG = 1, RIGHT_FANG = 2;

    public final Gait gait = new Gait();
    private final BeastPart[] parts = {new BeastPart(this, 1.3F, 1.2F), new BeastPart(this, 1.9F, 2.0F), new BeastPart(this, 1.9F, 2.0F)};
    private final float[] grip = new float[Hide.SEATS];
    /** Cairns with an ember in them, and whose it is. */
    private final Map<BlockPos, Integer> embers = new LinkedHashMap<>();
    private final Map<BlockPos, BlockState> changed = new LinkedHashMap<>();
    private final List<BlockPos> cairns = new ArrayList<>();
    private BlockPos home;
    private int alone, pryWait;
    private Vec3 slide = Vec3.ZERO, dash = Vec3.ZERO;
    private double pace;
    private float glance;
    private boolean ran;
    /** A move is carrying it through the air: nothing else shifts it. */
    boolean held;
    @Nullable
    Vec3 lookAt;
    /** Damage and blows taken since the move under way began. */
    float pain;
    FangMoves moves;

    public Cairnfang(EntityType<? extends Cairnfang> type, Level level) {
        super(type, level);
        setId(getId());
        setMaxUpStep(1.6F);
        xpReward = 400;
        barColour(net.minecraft.world.BossEvent.BossBarColor.BLUE);
        Arrays.fill(grip, GRIP);
        gait.landing = this::paw;
    }

    public static AttributeSupplier.Builder attributes() {
        return PhasedBoss.attributes().add(Attributes.MAX_HEALTH, 340).add(Attributes.ARMOR, 4);
    }

    /** Puts it to sleep here, a heap of fur and stone. */
    public static Cairnfang lay(ServerLevel level, BlockPos home) {
        Cairnfang boss = ForlornFossil.CAIRNFANG.get().create(level);
        boss.home = home.immutable();
        boss.moveTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 0, 0);
        boss.face(0);
        level.addFreshEntity(boss);
        return boss;
    }

    // ------------------------------------------------------------------ what it is made of

    @Override
    protected List<BossPhase<?>> createPhases() {
        moves = new FangMoves(this);
        return List.of(new Stretch("hide", 0.66), new Stretch("pack", 0.33), new Stretch("bare", -1));
    }

    @Override
    protected List<BossMove<?>> createScripted() {
        return moves.all();
    }

    private final class Stretch extends BossPhase<Cairnfang> {
        private final double until;

        Stretch(String id, double until) {
            super(Cairnfang.this, id, 0);
            this.until = until;
        }

        @Override
        public double until() {
            return until;
        }

        @Override
        public void enter() {
            if (!asleep() && !id.equals("hide")) startMove(moves.shed);
        }

        @Override
        public BossMove<?> choose() {
            return asleep() ? null : moves.next();
        }

        /** Never stands still: goes round its prey at a lope, body along the circle, eyes on them. */
        @Override
        public void idle() {
            LivingEntity e = nearest();
            if (asleep() || e == null) return;
            prowl(e.position(), 8.5, 0.2 + 0.045 * phaseIndex());
        }
    }

    void prowl(Vec3 prey, double radius, double speed) {
        Vec3 out = position().subtract(prey).multiply(1, 0, 1);
        double far = out.length();
        out = far < 0.1 ? forward() : out.scale(1 / far);
        int way = tickCount / 160 % 2 == 0 ? 1 : -1;
        double a = Math.atan2(out.z, out.x) + way * 0.75, r = Mth.clamp(far + (radius - far) * 0.6, 3, 18);
        run(inside(prey.add(Math.cos(a) * r, 0, Math.sin(a) * r), 1.5), far > radius * 1.8 ? speed * 1.8 : speed, 7);
        lookAt = prey;
    }

    // ------------------------------------------------------------------ ticking

    @Override
    protected void customServerAiStep() {
        phase();                                                 // makes its moves, the first time
        if (home == null) home = blockPosition();
        if (pryWait > 0) pryWait--;
        List<LivingEntity> near = challengers();
        if (asleep()) {
            showBar(false);
            for (LivingEntity e : near) if (e.position().distanceToSqr(position()) < WAKES_AT * WAKES_AT) {
                rouse();
                break;
            }
        } else if (near.isEmpty() && !dying()) {
            if (++alone > 200) settle();
        } else alone = 0;
        if (tickCount % 5 == 0) embers.keySet().removeIf(p -> !burning(p));           // someone put it out: that wolf stays dead
        ran = held = false;
        lookAt = null;
        super.customServerAiStep();
        if (isRemoved()) return;
        float want = lookAt == null ? 0 : Mth.clamp(gap(lookAt), -85, 85);
        glance += Mth.clamp((want - glance) * 0.28F, -11, 11);
        yHeadRot = getYRot() + glance;
        if (held) {
            slide = dash = Vec3.ZERO;
            return;
        }
        if (!ran) {
            pace *= 0.8;
            slide = slide.scale(0.8);
        }
        Vec3 all = slide.add(dash);
        dash = dash.scale(0.78);
        Vec3 out = position().add(all).subtract(middle()).multiply(1, 0, 1);
        double over = out.length() - ARENA;
        if (over > 0) all = all.subtract(out.normalize().scale(Math.min(over, all.length())));
        go(all);
    }

    @Override
    public void tick() {
        super.tick();
        if (isRemoved()) return;
        BossMove<?> m = move();
        int n = m == null ? 1 : m.length(stage());
        Stance.cue(gait, m == null ? "" : m.id, stage().ordinal(), Math.min(stageTicks(), n), n, phaseIndex(), asleep(), fangs(), tickCount);
        gait.tick(position(), getYRot(), Mth.wrapDegrees(yHeadRot - getYRot()), this::ground);
        Gait.Frame f = gait.now;
        parts[0].middle(f.head.add(f.headWay.scale(0.45)));
        parts[1].middle(f.chest.add(0, -0.4, 0));
        parts[2].middle(f.hips.add(0, -0.4, 0));
        if (level().isClientSide && !asleep() && random.nextInt(4) == 0) level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, f.back.x + (random.nextDouble() - 0.5) * 0.6, f.back.y - 0.3, f.back.z + (random.nextDouble() - 0.5) * 0.6, 0, 0.02, 0);
    }

    double ground(double x, double z, double near) {
        return ground(level(), x, z, near);
    }

    static double ground(Level level, double x, double z, double near) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = Mth.floor(near + 1.4), low = Mth.floor(near) - 4; y >= low; y--) {
            BlockState s = level.getBlockState(p.set(Mth.floor(x), y, Mth.floor(z)));
            if (s.isAir()) continue;
            VoxelShape shape = s.getCollisionShape(level, p);
            if (!shape.isEmpty()) return y + shape.max(Direction.Axis.Y);
        }
        return near;
    }

    private void paw(int leg, Vec3 at, double force) {
        if (!level().isClientSide) return;
        BlockState s = level().getBlockState(BlockPos.containing(at.x, at.y - 0.3, at.z));
        if (!s.isAir()) for (int i = 0; i < 1 + (int) (force * 6); i++)
            level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, s), at.x, at.y + 0.1, at.z, (random.nextDouble() - 0.5) * 0.3, 0.12, (random.nextDouble() - 0.5) * 0.3);
        level().playLocalSound(at.x, at.y, at.z, SoundEvents.WOLF_STEP, getSoundSource(), 0.5F + (float) force * 0.9F, 0.45F + random.nextFloat() * 0.12F, false);
    }

    public void rouse() {
        phase();                                                 // makes its moves, the first time
        cairns.clear();
        BlockPos c = BlockPos.containing(middle());
        int r = (int) ARENA + 3;
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-r, -1, -r), c.offset(r, 4, r))) if (level().getBlockState(p).is(ForlornFossil.CAIRN.get())) cairns.add(p.immutable());
        entityData.set(ASLEEP, false);
        showBar(true);
        showProgress();
        startMove(moves.wake);
    }

    /** Everyone is gone: whole again, the den as it was, asleep. */
    private void settle() {
        alone = 0;
        endMove();
        kin().forEach(Entity::discard);
        mend();
        entityData.set(ASLEEP, true);
        entityData.set(BOUND, Hide.ALL);
        entityData.set(FANGS, LEFT_FANG | RIGHT_FANG);
        Arrays.fill(grip, GRIP);
        setHealth(getMaxHealth());
        stopFlying();
        Vec3 m = middle();
        moveTo(m.x, m.y, m.z, getYRot(), 0);
        setPhase(0);
    }

    // ------------------------------------------------------------------ moving

    /**
     * Runs toward a point. It gathers speed, cannot turn tightly at a gallop, and when the point is far round to the side
     * it digs in and slides on the way it was going while the body comes about. Returns how far there is left.
     */
    double run(Vec3 to, double speed, double turn) {
        ran = true;
        float gap = Math.abs(gap(to));
        double fast = Math.min(1, pace / 0.65);
        turnTo(to, (float) (turn * (1 - 0.4 * fast)));
        pace = Mth.lerp(speed > pace ? 0.1 : 0.16, pace, speed * (gap > 100 ? 0.3 : gap > 50 ? 0.65 : 1));
        boolean skids = gap > 55 && slide.length() > 0.28;
        slide = slide.lerp(forward().scale(pace), skids ? 0.1 : 0.3);
        if (skids && tickCount % 2 == 0) burst(soil(), position().add(0, 0.1, 0), 8, 0.7, 0.1);
        return to.subtract(position()).horizontalDistance();
    }

    void dash(Vec3 flat) {
        dash = flat;
    }

    double pace() {
        return pace;
    }

    void stopFlying() {
        noPhysics = false;
        setNoGravity(false);
    }

    /** How far it still has to turn to face this, in degrees; + is to its right. */
    public float gap(Vec3 at) {
        return Mth.wrapDegrees((float) (Mth.atan2(at.z - getZ(), at.x - getX()) * Mth.RAD_TO_DEG) - 90F - getYRot());
    }

    @Override
    protected int turnWeight() {
        return 5;
    }

    public Vec3 middle() {
        return home == null ? position() : Vec3.atBottomCenterOf(home);
    }

    Vec3 inside(Vec3 at, double edge) {
        Vec3 d = at.subtract(middle()).multiply(1, 0, 1);
        if (d.length() > ARENA - edge) d = d.normalize().scale(ARENA - edge);
        return new Vec3(middle().x + d.x, middle().y, middle().z + d.z);
    }

    // ------------------------------------------------------------------ state

    public boolean asleep() {
        return entityData.get(ASLEEP);
    }

    /** A bit for every wolf still holding on. */
    public int bound() {
        return entityData.get(BOUND);
    }

    public int worn() {
        return Integer.bitCount(bound());
    }

    public boolean has(int part) {
        return (bound() & part) != 0;
    }

    public int fangs() {
        return entityData.get(FANGS);
    }

    public Vec3 aim() {
        return new Vec3(entityData.get(AIM));
    }

    void aim(Vec3 at) {
        entityData.set(AIM, at.toVector3f());
    }

    public int embers() {
        return embers.size();
    }

    /** Its guard is down: blows shake the hide twice as hard, and hurt half as much again where it is bare. */
    public boolean open() {
        return doing("stagger") || doing("lodged") || doing("crosscut") && stage() == BossMove.Stage.RECOVER;
    }

    // ------------------------------------------------------------------ the hide

    Vec3 seatAt(int seat) {
        return gait.ready() && seat >= 0 ? Hide.seat(gait.now, seat).at() : position();
    }

    List<Cairnling> kin() {
        return level().getEntitiesOfClass(Cairnling.class, AABB.ofSize(middle(), 90, 40, 90), k -> k.isAlive() && k.isOf(this));
    }

    /** Whether a loose wolf may climb back on now. */
    boolean takesBack() {
        return !asleep() && !dying() && !open() && !(doing("scatter") && stage() != BossMove.Stage.RECOVER) && !doing("shed") && !doing("leap") && !doing("charge");
    }

    void take(Cairnling k) {
        if ((bound() >> k.seat() & 1) == 1) {
            k.discard();
            return;
        }
        entityData.set(BOUND, bound() | 1 << k.seat());
        grip[k.seat()] = GRIP * Mth.clamp(k.getHealth() / k.getMaxHealth(), 0.4F, 1);
        soul(k.position().add(0, 0.6, 0), 8, 0.3, 0.6);
        say(SoundEvents.WOLF_SHAKE, 1.2F, 0.7F);
        k.discard();
    }

    /** Shakes one off, flying outward. */
    void loosen(int seat, double force) {
        if ((bound() >> seat & 1) == 0 || !(level() instanceof ServerLevel server)) return;
        entityData.set(BOUND, bound() & ~(1 << seat));
        grip[seat] = GRIP;
        Hide.Seat s = Hide.seat(gait.now, seat);
        Cairnling k = ForlornFossil.CAIRNLING.get().create(server);
        k.belongs(this, seat);
        Vec3 at = s.at().add(s.out().scale(0.5));
        k.moveTo(at.x, Math.max(at.y - 0.4, getY() + 0.1), at.z, (float) Gait.yawOf(s.way()), 0);
        k.setDeltaMovement(s.out().x * force, 0.28 + 0.1 * force, s.out().z * force);
        server.addFreshEntity(k);
        burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLACK_WOOL.defaultBlockState()), at, 16, 0.3, 0.1);
        soul(at, 6, 0.4, 0.5);
        say(SoundEvents.WOLF_WHINE, 1.4F, 0.6F);
    }

    /** The wolves still on, nearest this point first. */
    private List<Integer> nearestTo(Vec3 from) {
        List<Integer> all = new ArrayList<>();
        for (int i = 0; i < Hide.SEATS; i++) if ((bound() >> i & 1) == 1) all.add(i);
        all.sort((a, b) -> Double.compare(seatAt(a).distanceToSqr(from), seatAt(b).distanceToSqr(from)));
        return all;
    }

    void loosenNear(Vec3 from, int count, double force) {
        List<Integer> all = nearestTo(from);
        for (int i = 0; i < Math.min(count, all.size()); i++) loosen(all.get(i), force);
    }

    /** The place on its body a blow from here would land. */
    public int seatFacing(Vec3 from) {
        int best = 0;
        for (int i = 1; i < Hide.SEATS; i++) if (seatAt(i).distanceToSqr(from) < seatAt(best).distanceToSqr(from)) best = i;
        return best;
    }

    /** One of its wolves was killed: the ember goes to the nearest cairn that has none. */
    void lost(Cairnling k) {
        BlockPos best = null;
        for (BlockPos p : cairns) {
            BlockState s = level().getBlockState(p);
            if (!s.is(ForlornFossil.CAIRN.get()) || embers.containsKey(p)) continue;
            if (best == null || p.distToCenterSqr(k.position()) < best.distToCenterSqr(k.position())) best = p;
        }
        if (best == null || k.seat() < 0) return;
        embers.put(best, k.seat());
        level().setBlockAndUpdate(best, level().getBlockState(best).setValue(CairnBlock.EMBER, true));
        Vec3 from = k.position().add(0, 0.6, 0), way = Vec3.atCenterOf(best).subtract(from);
        for (int i = 0; i < 14; i++) burst(ParticleTypes.SOUL_FIRE_FLAME, from.add(way.scale(i / 13.0)).add(0, Math.sin(i / 13.0 * Math.PI) * 1.5, 0), 2, 0.05, 0.01);
        level().playSound(null, best, SoundEvents.SOUL_ESCAPE, getSoundSource(), 2.5F, 0.6F);
    }

    private boolean burning(BlockPos p) {
        BlockState s = level().getBlockState(p);
        return s.is(ForlornFossil.CAIRN.get()) && s.getValue(CairnBlock.EMBER);
    }

    /** Calls every ember's wolf up out of its cairn. */
    int raise() {
        int n = 0;
        for (Map.Entry<BlockPos, Integer> e : new ArrayList<>(embers.entrySet())) {
            if (!burning(e.getKey()) || !(level() instanceof ServerLevel server)) continue;
            Cairnling k = ForlornFossil.CAIRNLING.get().create(server);
            k.belongs(this, e.getValue());
            Vec3 in = middle().subtract(Vec3.atCenterOf(e.getKey())).multiply(1, 0, 1).normalize();
            Vec3 at = Vec3.atBottomCenterOf(e.getKey()).add(in.scale(2.2));
            k.moveTo(at.x, ground(at.x, at.z, getY()), at.z, (float) Gait.yawOf(in), 0);
            server.addFreshEntity(k);
            burst(soil(), at, 30, 0.5, 0.15);
            soul(at.add(0, 0.5, 0), 12, 0.4, 1);
            dark(e.getKey());
            n++;
        }
        return n;
    }

    /** Puts a cairn's ember out from its own side. */
    void dark(BlockPos p) {
        embers.remove(p);
        if (burning(p)) level().setBlockAndUpdate(p, level().getBlockState(p).setValue(CairnBlock.EMBER, false));
    }

    @Nullable
    BlockPos nearestEmber() {
        BlockPos best = null;
        for (BlockPos p : embers.keySet()) if (burning(p) && (best == null || p.distToCenterSqr(position()) < best.distToCenterSqr(position()))) best = p;
        return best;
    }

    /** Eats what is in this cairn: up to this many bare places are covered again. */
    void feast(BlockPos p, int count) {
        dark(p);
        for (int i = 0; i < Hide.SEATS && count > 0; i++) {
            int seat = i;
            if ((bound() >> i & 1) == 1 || kin().stream().anyMatch(k -> k.seat() == seat) || embers.containsValue(i)) continue;
            entityData.set(BOUND, bound() | 1 << i);
            grip[i] = GRIP;
            count--;
        }
        heal(18);
        showProgress();
    }

    /** The standing cairn it would run into, if any. */
    @Nullable
    BlockPos cairnAhead(double reach) {
        Vec3 nose = gait.now.head.add(forward().scale(0.6));
        for (BlockPos p : cairns) if (level().getBlockState(p).is(ForlornFossil.CAIRN.get()) && Vec3.atCenterOf(p).subtract(nose).horizontalDistance() < reach && Math.abs(gap(Vec3.atCenterOf(p))) < 60) return p;
        return null;
    }

    /** Comes down on whatever cairn is under it. */
    void crush() {
        for (BlockPos p : new ArrayList<>(cairns)) if (level().getBlockState(p).is(ForlornFossil.CAIRN.get()) && Vec3.atCenterOf(p).subtract(position()).horizontalDistance() < 2.7) smash(p);
    }

    /** Runs a cairn down: stones everywhere, and whatever burned in it is gone. */
    void smash(BlockPos cairn) {
        embers.remove(cairn);
        for (BlockPos p : BlockPos.betweenClosed(cairn.offset(-2, -2, -2), cairn.offset(2, 2, 2))) {
            BlockState s = level().getBlockState(p);
            if (p.getY() < middle().y || !s.is(ForlornFossil.CAIRNFANG_BREAKS)) continue;
            changed.putIfAbsent(p.immutable(), s.is(ForlornFossil.CAIRN.get()) ? s.setValue(CairnBlock.EMBER, false) : s);
            level().setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
        }
        burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COBBLESTONE.defaultBlockState()), Vec3.atCenterOf(cairn), 140, 1.1, 0.35);
        say(SoundEvents.GENERIC_EXPLODE, 1.6F, 0.8F);
        say(SoundEvents.DEEPSLATE_BREAK, 3F, 0.5F);
        shake(true);
    }

    private void mend() {
        for (BlockPos p : new ArrayList<>(embers.keySet())) dark(p);
        embers.clear();
        changed.forEach((p, s) -> {
            if (level().isLoaded(p)) level().setBlockAndUpdate(p, s);
        });
        changed.clear();
    }

    // ------------------------------------------------------------------ fangs

    /** Lets go of one fang (it is in the air now), and says from where. */
    Vec3 dropFang(int bit) {
        entityData.set(FANGS, fangs() & ~bit);
        return gait.now.head.add(gait.now.headWay.scale(0.8));
    }

    void fangBack(int bit) {
        if (!asleep()) entityData.set(FANGS, fangs() | bit);
    }

    void fangBroken(int bit) {
        burst(ParticleTypes.CRIT, gait.now.head, 30, 0.6, 0.3);
        loosenNear(gait.now.head, 2, 0.5);
        if (!dying()) startMove(moves.stagger);
    }

    /** A blow from here meets stone: the fangs cover what is in front of its face, each its own side. */
    boolean parries(Vec3 from) {
        if (fangs() == 0 || open() || doing("howl") || doing("shed") || doing("wake") || doing("gnaw") || doing("hurl")) return false;
        float side = Mth.wrapDegrees(gap(from) - glance);
        if (Math.abs(side) > 42) return false;
        return fangs() == 3 || Math.abs(side) < 8 || (fangs() == RIGHT_FANG) == side > 0;
    }

    // ------------------------------------------------------------------ being hurt

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(source, amount);
        if (level().isClientSide) return false;
        if (dying()) return super.hurt(source, amount);                               // only its own end gets through
        if (source.getEntity() instanceof Cairnling || source.getEntity() == this) return false;
        if (asleep()) {
            if (source.getEntity() != null) rouse();
            return false;
        }
        if (doing("shed")) return false;                                              // nobody skips a third of it
        Entity by = source.getDirectEntity();
        Vec3 from = by instanceof Projectile ? by.position() : source.getSourcePosition();
        if (from == null) return wounded(source, amount);
        if (!(by instanceof Projectile)) from = from.add(0, 1.2, 0);
        if (parries(from)) {
            say(SoundEvents.ANVIL_LAND, 1F, 1.4F);
            burst(ParticleTypes.CRIT, gait.now.head.add(gait.now.headWay.scale(0.9)), 8, 0.3, 0.3);
            return false;
        }
        int seat = seatFacing(from);
        if ((bound() >> seat & 1) == 0) return wounded(source, amount * (open() ? 1.5F : 1));
        if (pryWait > 0) return false;
        pryWait = 6;
        pain += amount * 0.5F;
        float left = amount * (open() ? 2 : 1);
        for (int i : nearestTo(from)) {                                               // what one cannot hold goes on to the next
            float had = grip[i];
            grip[i] -= left;
            say(SoundEvents.WOLF_HURT, 1.2F, 0.55F);
            burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLACK_WOOL.defaultBlockState()), seatAt(i), 8, 0.25, 0.05);
            if (grip[i] > 0) break;
            loosen(i, 0.45);
            left = (left - had) * 0.6F;
            if (left < 2) break;
        }
        return true;
    }

    private boolean wounded(DamageSource source, float amount) {
        if (!super.hurt(source, amount)) return false;
        pain += amount;
        say(SoundEvents.WITHER_SKELETON_HURT, 1.6F, 0.6F);
        soul(gait.now.back, 5, 0.3, 0.5);
        return true;
    }

    @Override
    public boolean woundable() {
        return true;
    }

    @Override
    protected boolean sheltered() {
        return asleep();
    }

    @Override
    public boolean touches(AABB box) {
        if (super.touches(box)) return true;
        for (BeastPart p : parts) if (p.getBoundingBox().intersects(box)) return true;
        return false;
    }

    @Override
    protected void beaten() {
        stopFlying();
        startMove(moves.death);
    }

    void end() {
        for (Cairnling k : kin()) k.kill();
        mend();
        finish();
    }

    @Override
    public List<LivingEntity> challengers() {
        Vec3 c = middle();
        List<LivingEntity> all = new ArrayList<>();
        for (Player p : level().players()) if (p.isAlive() && !p.isSpectator() && p.position().distanceToSqr(c) < (ARENA + 14) * (ARENA + 14)) all.add(p);
        LivingEntity target = getTarget();
        if (target != null && target.isAlive() && !target.isRemoved() && !all.contains(target)) all.add(target);
        return all;
    }

    // ------------------------------------------------------------------ effects

    ParticleOptions soil() {
        return new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SOUL_SOIL.defaultBlockState());
    }

    /** Darts of soul fire in a ring; lift is how much of it goes up. */
    void soul(Vec3 at, int count, double speed, double lift) {
        if (!(level() instanceof ServerLevel l)) return;
        for (int i = 0; i < count; i++) {
            double a = Math.PI * 2 * (i + random.nextDouble() * 0.7) / count;
            l.sendParticles(ForlornFossil.SOUL_STREAK.get(), at.x, at.y, at.z, 0, Math.cos(a), lift * (0.3 + random.nextDouble()), Math.sin(a), speed * (0.7 + random.nextDouble() * 0.6));
        }
    }

    void howl(float pitch) {
        say(SoundEvents.WOLF_HOWL, 4F, 0.5F * pitch);
        say(SoundEvents.WITHER_AMBIENT, 2F, 0.5F * pitch);
        shake(true);
    }

    // ------------------------------------------------------------------ entity plumbing

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return parts;
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        if (parts != null) for (int i = 0; i < parts.length; i++) if (parts[i] != null) parts[i].setId(id + i + 1);
    }

    @Override
    public boolean isInWall() {
        return false;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(6);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ASLEEP, true);
        entityData.define(BOUND, Hide.ALL);
        entityData.define(FANGS, LEFT_FANG | RIGHT_FANG);
        entityData.define(AIM, new Vector3f());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (home != null) tag.put("Home", NbtUtils.writeBlockPos(home));
        tag.putBoolean("Asleep", asleep());
        tag.putInt("Bound", bound());
        ListTag lit = new ListTag(), was = new ListTag();
        embers.forEach((p, seat) -> {
            CompoundTag t = new CompoundTag();
            t.putLong("P", p.asLong());
            t.putInt("Seat", seat);
            lit.add(t);
        });
        changed.forEach((p, s) -> {
            CompoundTag t = new CompoundTag();
            t.putLong("P", p.asLong());
            t.put("S", NbtUtils.writeBlockState(s));
            was.add(t);
        });
        tag.put("Embers", lit);
        tag.put("Changed", was);
        ListTag stones = new ListTag();
        cairns.forEach(p -> stones.add(NbtUtils.writeBlockPos(p)));
        tag.put("Cairns", stones);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Home")) home = NbtUtils.readBlockPos(tag.getCompound("Home"));
        entityData.set(ASLEEP, !tag.contains("Asleep") || tag.getBoolean("Asleep"));
        if (tag.contains("Bound")) entityData.set(BOUND, tag.getInt("Bound"));
        for (Tag t : tag.getList("Embers", Tag.TAG_COMPOUND)) embers.put(BlockPos.of(((CompoundTag) t).getLong("P")), ((CompoundTag) t).getInt("Seat"));
        for (Tag t : tag.getList("Changed", Tag.TAG_COMPOUND)) changed.put(BlockPos.of(((CompoundTag) t).getLong("P")), NbtUtils.readBlockState(level().holderLookup(Registries.BLOCK), ((CompoundTag) t).getCompound("S")));
        for (Tag t : tag.getList("Cairns", Tag.TAG_COMPOUND)) cairns.add(NbtUtils.readBlockPos((CompoundTag) t));
        stopFlying();
    }
}
