package IGoByJake.forlornfossil.boss;

import IGoByJake.forlornfossil.body.Gait;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.entity.PartEntity;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * A boss that goes on four legs: a {@link Gait} for its body, a home it sleeps in and goes back to, and running with
 * weight. It wakes when someone comes close and settles again when everyone has gone.
 */
public abstract class BeastBoss extends PhasedBoss {
    private static final EntityDataAccessor<Boolean> ASLEEP = SynchedEntityData.defineId(BeastBoss.class, EntityDataSerializers.BOOLEAN);
    /** Which way round a move goes: 1 or -1. */
    private static final EntityDataAccessor<Integer> SIDE = SynchedEntityData.defineId(BeastBoss.class, EntityDataSerializers.INT);

    public final Gait gait;
    protected final Mess mess = new Mess();
    private final BossPart[] parts;
    protected BlockPos home;
    private int alone;
    private Vec3 slide = Vec3.ZERO, dash = Vec3.ZERO;
    private double pace;
    private float glance;
    private boolean ran;
    /** A move is carrying it: nothing else shifts it this tick. */
    public boolean held;
    /** Where its head should turn this tick. */
    @Nullable
    public Vec3 lookAt;
    /** Damage taken since the move under way began. */
    public float pain;

    protected BeastBoss(EntityType<? extends BeastBoss> type, Level level, Gait.Build build) {
        super(type, level);
        gait = new Gait(build);
        gait.landing = this::foot;
        parts = createParts();
        setId(getId());
    }

    // ------------------------------------------------------------------ what each one says for itself

    /** Its extra boxes; {@link #placeParts} puts them where they belong every tick. */
    protected abstract BossPart[] createParts();

    protected abstract void placeParts(BossPart[] parts, Gait.Frame frame);

    /** How far from home it goes, and how close someone has to come to wake it. */
    protected abstract double arena();

    protected abstract double wakesAt();

    protected abstract BossMove<?> waking();

    /** Fills the gait's cues for the move under way. */
    protected abstract void pose(String move, int stage, double t, double n);

    protected abstract SoundEvent footfall();

    /** It has just woken; it has just gone back to sleep and is whole again. */
    protected void roused() {
    }

    protected void settled() {
    }

    /** True while it is at peace: awake, but not in a fight. */
    protected boolean peaceful() {
        return false;
    }

    // ------------------------------------------------------------------ ticking

    @Override
    protected void customServerAiStep() {
        phase();                                                 // makes its moves, the first time
        if (home == null) home = blockPosition();
        List<LivingEntity> near = challengers();
        if (peaceful()) alone = 0;
        else if (asleep()) {
            showBar(false);
            for (LivingEntity e : near) if (e.position().distanceToSqr(position()) < wakesAt() * wakesAt()) {
                rouse();
                break;
            }
        } else if (near.isEmpty() && !dying()) {
            if (++alone > 200) settle();
        } else alone = 0;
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
        double over = out.length() - arena();
        if (over > 0) all = all.subtract(out.normalize().scale(Math.min(over, all.length())));
        go(all);
    }

    @Override
    public void tick() {
        super.tick();
        if (isRemoved()) return;
        BossMove<?> m = move();
        int n = m == null ? 1 : m.length(stage());
        pose(m == null ? "" : m.id, stage().ordinal(), Math.min(stageTicks(), n), n);
        gait.tick(position(), getYRot(), Mth.wrapDegrees(yHeadRot - getYRot()), this::ground);
        placeParts(parts, gait.now);
    }

    public double ground(double x, double z, double near) {
        return ground(level(), x, z, near);
    }

    /** The top of what can be stood on here, looking from a little above to a few blocks below. */
    public static double ground(Level level, double x, double z, double near) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = Mth.floor(near + 1.4), low = Mth.floor(near) - 4; y >= low; y--) {
            BlockState s = level.getBlockState(p.set(Mth.floor(x), y, Mth.floor(z)));
            if (s.isAir()) continue;
            VoxelShape shape = s.getCollisionShape(level, p);
            if (!shape.isEmpty()) return y + shape.max(Direction.Axis.Y);
        }
        return near;
    }

    private void foot(int leg, Vec3 at, double force) {
        if (!level().isClientSide) return;
        BlockState s = level().getBlockState(BlockPos.containing(at.x, at.y - 0.3, at.z));
        double heavy = gait.build.stand() / 2;
        if (!s.isAir()) for (int i = 0; i < 1 + (int) (force * 6 * heavy); i++)
            level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, s), at.x, at.y + 0.1, at.z, (random.nextDouble() - 0.5) * 0.3 * heavy, 0.12, (random.nextDouble() - 0.5) * 0.3 * heavy);
        level().playLocalSound(at.x, at.y, at.z, footfall(), getSoundSource(), (0.5F + (float) force * 0.9F) * (float) heavy, (0.62F + random.nextFloat() * 0.12F) / (float) Math.sqrt(heavy) * 0.8F, false);
    }

    public void rouse() {
        phase();                                                 // makes its moves, the first time
        entityData.set(ASLEEP, false);
        showBar(true);
        showProgress();
        roused();
        startMove(waking());
    }

    /** Everyone is gone: whole again, the room as it was, asleep at home. */
    protected void settle() {
        alone = 0;
        endMove();
        stopFlying();
        mess.restore(level());
        setHealth(getMaxHealth());
        settled();
        entityData.set(ASLEEP, true);
        Vec3 m = middle();
        moveTo(m.x, m.y, m.z, getYRot(), 0);
        setPhase(0);
    }

    // ------------------------------------------------------------------ moving

    /**
     * Runs toward a point. It gathers speed, cannot turn tightly at a gallop, and when the point is far round to the side
     * it digs in and slides on the way it was going while the body comes about. Returns how far there is left.
     */
    public double run(Vec3 to, double speed, double turn) {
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

    /** Round this point at a distance, body along the circle, eyes on the middle; the other way round now and then. */
    public void prowl(Vec3 prey, double radius, double speed, double turn) {
        Vec3 out = position().subtract(prey).multiply(1, 0, 1);
        double far = out.length();
        out = far < 0.1 ? forward() : out.scale(1 / far);
        int way = tickCount / 160 % 2 == 0 ? 1 : -1;
        double a = Math.atan2(out.z, out.x) + way * 0.75, r = Mth.clamp(far + (radius - far) * 0.6, 3, 18);
        run(inside(prey.add(Math.cos(a) * r, 0, Math.sin(a) * r), 1.5), far > radius * 1.8 ? speed * 1.8 : speed, turn);
        lookAt = prey;
    }

    public void dash(Vec3 flat) {
        dash = flat;
    }

    public double pace() {
        return pace;
    }

    public void stopFlying() {
        noPhysics = false;
        setNoGravity(false);
    }

    /** How far it still has to turn to face this, in degrees; + is to its right. */
    public float gap(Vec3 at) {
        return Mth.wrapDegrees((float) (Mth.atan2(at.z - getZ(), at.x - getX()) * Mth.RAD_TO_DEG) - 90F - getYRot());
    }

    /** How far its head is turned from its body. */
    protected float glance() {
        return glance;
    }

    public Vec3 middle() {
        return home == null ? position() : Vec3.atBottomCenterOf(home);
    }

    public Vec3 inside(Vec3 at, double edge) {
        Vec3 d = at.subtract(middle()).multiply(1, 0, 1);
        if (d.length() > arena() - edge) d = d.normalize().scale(arena() - edge);
        return new Vec3(middle().x + d.x, middle().y, middle().z + d.z);
    }

    // ------------------------------------------------------------------ state

    public boolean asleep() {
        return entityData.get(ASLEEP);
    }

    public int side() {
        return entityData.get(SIDE);
    }

    public void side(int side) {
        entityData.set(SIDE, side);
    }

    @Override
    protected boolean sheltered() {
        return asleep();
    }

    @Override
    public boolean touches(AABB box) {
        if (super.touches(box)) return true;
        for (BossPart p : parts) if (p.getBoundingBox().intersects(box)) return true;
        return false;
    }

    @Override
    public List<LivingEntity> challengers() {
        Vec3 c = middle();
        List<LivingEntity> all = new ArrayList<>();
        for (Player p : level().players()) if (p.isAlive() && !p.isSpectator() && p.position().distanceToSqr(c) < (arena() + 14) * (arena() + 14)) all.add(p);
        LivingEntity target = getTarget();
        if (target != null && target.isAlive() && !target.isRemoved() && !all.contains(target)) all.add(target);
        return all;
    }

    /** What flies up from under its feet. */
    public ParticleOptions soil() {
        BlockState s = level().getBlockState(BlockPos.containing(getX(), getY() - 0.3, getZ()));
        return new BlockParticleOption(ParticleTypes.BLOCK, s.isAir() ? net.minecraft.world.level.block.Blocks.COARSE_DIRT.defaultBlockState() : s);
    }

    /** Darts of light in a ring; lift is how much of it goes up. */
    public void darts(ParticleOptions kind, Vec3 at, int count, double speed, double lift) {
        if (!(level() instanceof ServerLevel l)) return;
        for (int i = 0; i < count; i++) {
            double a = Math.PI * 2 * (i + random.nextDouble() * 0.7) / count;
            l.sendParticles(kind, at.x, at.y, at.z, 0, Math.cos(a), lift * (0.3 + random.nextDouble()), Math.sin(a), speed * (0.7 + random.nextDouble() * 0.6));
        }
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
        return getBoundingBox().inflate(7);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ASLEEP, true);
        entityData.define(SIDE, 1);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (home != null) tag.put("Home", NbtUtils.writeBlockPos(home));
        tag.putBoolean("Asleep", asleep());
        tag.put("Changed", mess.save());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Home")) home = NbtUtils.readBlockPos(tag.getCompound("Home"));
        entityData.set(ASLEEP, !tag.contains("Asleep") || tag.getBoolean("Asleep"));
        mess.load(level(), tag.getList("Changed", Tag.TAG_COMPOUND));
        stopFlying();
    }
}
