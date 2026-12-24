package IGoByJake.forlornfossil.cratersting;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.boss.BossPhase;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.entity.Mote;
import IGoByJake.forlornfossil.world.CraterPlan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.entity.PartEntity;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The Cratersting: a scorpion grown out of moon rock and star crystal, asleep in the dust of its crater. Ordinary
 * health, but its shell halves most blows. Its <b>legs</b> are the way in: each can be broken, every broken leg makes it
 * slower to turn that way, and with three gone at once it goes down with the star on its back wide open.
 * <p>
 * It never spins on the spot: {@link Rig} walks it round. The moves are in {@link StingMoves}, the poses in {@link Poses}.
 */
public class Cratersting extends PhasedBoss {
    private static final EntityDataAccessor<Boolean> ASLEEP = SynchedEntityData.defineId(Cratersting.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Vector3f> AIM = SynchedEntityData.defineId(Cratersting.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Integer> SIDE = SynchedEntityData.defineId(Cratersting.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BROKEN = SynchedEntityData.defineId(Cratersting.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> YOUNG = SynchedEntityData.defineId(Cratersting.class, EntityDataSerializers.INT);
    /** How far from the middle it fights, and how near wakes it. */
    public static final double ARENA = 21, WAKES_AT = 8.5;
    /** What a leg can take, how long it stays broken, and how many broken legs bring it down. */
    public static final float LEG = 32;
    public static final int MENDS = 300, FALLS = 3;
    /** Parts: 0 to 7 legs, 8 the left claw, 9 the right, then the tail. */
    public static final int BODY = -1, CLAWS = Rig.LEGS, TAIL = CLAWS + 2;

    public final Rig rig = new Rig();
    private final StingPart[] parts = new StingPart[TAIL + 3];
    private final float[] legHurt = new float[Rig.LEGS];
    private final int[] mending = new int[Rig.LEGS];
    private BlockPos home;
    private Vec3 walk = Vec3.ZERO, wish = Vec3.ZERO, carry = Vec3.ZERO, dash = Vec3.ZERO;
    private int alone;
    /** Its move has hold of it: nothing else shifts it this tick. */
    boolean held;
    int blocked, flanked;
    float tripped;
    StingMoves moves;

    public Cratersting(EntityType<? extends Cratersting> type, Level level) {
        super(type, level);
        for (int i = 0; i < parts.length; i++) parts[i] = i < CLAWS ? new StingPart(this, i, 1.0F, 2.1F) : new StingPart(this, i, i < TAIL ? 1.5F : 1.2F, i < TAIL ? 1.3F : 1.2F);
        setId(getId());
        setMaxUpStep(2.1F);
        xpReward = 400;
        barColour(BossEvent.BossBarColor.PURPLE);
        rig.landing = this::foot;
    }

    public static AttributeSupplier.Builder attributes() {
        return PhasedBoss.attributes().add(Attributes.MAX_HEALTH, 420).add(Attributes.ARMOR, 6);
    }

    /** Puts it to sleep in the dust here. */
    public static Cratersting lay(ServerLevel level, BlockPos home) {
        Cratersting boss = ForlornFossil.CRATERSTING.get().create(level);
        boss.home = home.immutable();
        boss.moveTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 0, 0);
        level.addFreshEntity(boss);
        return boss;
    }

    // ------------------------------------------------------------------ what it is made of

    @Override
    protected List<BossPhase<?>> createPhases() {
        moves = new StingMoves(this);
        return List.of(new Stretch("shell", 0.8), new Stretch("stars", 0.5), new Stretch("heart", -1));
    }

    @Override
    @Nullable
    protected BossMove<?> makesRoom() {
        return asleep() || lastMove().equals("collapse") ? null : moves.hurl;          // first it has to get up
    }

    @Override
    protected List<BossMove<?>> createScripted() {
        return moves.all();
    }

    /** All three stretches share the moves; the choice and the numbers change. */
    private final class Stretch extends BossPhase<Cratersting> {
        private final double until;

        Stretch(String id, double until) {
            super(Cratersting.this, id);
            this.until = until;
        }

        @Override
        public double until() {
            return until;
        }

        @Override
        public void enter() {
            if (id.equals("shell")) young(3);
            else if (!asleep()) startMove(moves.shed);
        }

        @Override
        public BossMove<?> choose() {
            return asleep() ? null : moves.next();
        }

        /** Prowls round whoever is nearest, always facing them: the legs do the rest. */
        @Override
        public void idle() {
            LivingEntity e = nearest();
            if (asleep() || e == null) return;
            Vec3 to = e.position().subtract(position()).multiply(1, 0, 1);
            double far = to.length();
            if (far < 0.1) return;
            to = to.scale(1 / far);
            Vec3 across = Rig.turn(to, tickCount / 90 % 2 == 0 ? 90 : -90);
            double pace = 0.12 + 0.035 * phaseIndex();
            wish(far > 6.5 ? to.scale(pace * 2.4).add(across.scale(pace * 0.4)) : far < 4.4 ? to.scale(-pace * 2.1).add(across.scale(pace * 0.5)) : across.scale(pace));
            bear(e.position(), 5.5F + phaseIndex());
        }
    }

    // ------------------------------------------------------------------ ticking

    @Override
    protected void customServerAiStep() {
        phase();                                                 // makes its moves, the first time
        if (home == null) home = blockPosition();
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
        mend();
        wish = carry = Vec3.ZERO;
        held = false;
        super.customServerAiStep();
        if (isRemoved()) return;
        if (held) {
            walk = dash = Vec3.ZERO;
            return;
        }
        walk = walk.lerp(wish, 0.15);
        Vec3 all = asleep() ? Vec3.ZERO : walk.scale(0.55 + 0.45 * rig.drive()).add(carry).add(dash);
        dash = dash.scale(0.72);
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
        int broken = broken(), stage = stage().ordinal();
        for (int i = 0; i < Rig.LEGS; i++) rig.legs[i].broken = (broken >> i & 1) == 1;
        int n = m == null ? 1 : m.length(stage());
        String pose = m == null ? "" : m.id;
        int at = Math.min(stageTicks(), n);
        if (pose.equals("constellation") && stage == 1) {                 // one leap after another
            int k = at % StingMoves.HOP;
            pose = "vault";
            stage = k < StingMoves.CROUCH ? 0 : 1;
            at = k < StingMoves.CROUCH ? k * 18 / StingMoves.CROUCH : k - StingMoves.CROUCH;
            n = k < StingMoves.CROUCH ? 18 : StingMoves.HOP - StingMoves.CROUCH;
        }
        Poses.cue(rig, pose, stage, at, n, aim(), side(), phaseIndex(), asleep(), tickCount);
        rig.tick(position(), getYRot(), Mth.wrapDegrees(yHeadRot - getYRot()), this::ground);
        Rig.Frame f = rig.now;
        for (int i = 0; i < Rig.LEGS; i++) parts[i].middle(f.ankle[i].lerp(f.foot[i], 0.5).add(0, 0.35, 0));
        for (int i = 0; i < 2; i++) parts[CLAWS + i].middle(f.wrist[i].add(f.handWay[i].scale(0.8)));
        for (int i = 0; i < 3; i++) parts[TAIL + i].middle(f.tail[2 + i * 2].lerp(f.tail[3 + i * 2], 0.5));
        if (level().isClientSide && asleep() && random.nextInt(18) == 0) level().addParticle(ParticleTypes.END_ROD, getRandomX(0.8), getY() + 1.2, getRandomZ(0.8), 0, 0.02, 0);
    }

    /** The top of the ground a foot can stand on here. */
    private double ground(double x, double z, double near) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = Mth.floor(near + 2.4), low = Mth.floor(near) - 5; y >= low; y--) {
            BlockState s = level().getBlockState(p.set(Mth.floor(x), y, Mth.floor(z)));
            if (s.isAir()) continue;
            VoxelShape shape = s.getCollisionShape(level(), p);
            if (!shape.isEmpty()) return y + shape.max(Direction.Axis.Y);
        }
        return near;
    }

    double rigGround(Vec3 at) {
        return ground(at.x, at.z, rig.floor());
    }

    /** A foot came down: dust and a knock of stone, where you can see and hear it. */
    private void foot(int leg, Vec3 at, double force) {
        if (!level().isClientSide) return;
        BlockState s = level().getBlockState(BlockPos.containing(at.x, at.y - 0.3, at.z));
        if (!s.isAir()) {
            BlockParticleOption dust = new BlockParticleOption(ParticleTypes.BLOCK, s);
            for (int i = 0; i < 2 + (int) (force * 6); i++) level().addParticle(dust, at.x, at.y + 0.1, at.z, (random.nextDouble() - 0.5) * 0.3, 0.12, (random.nextDouble() - 0.5) * 0.3);
        }
        level().playLocalSound(at.x, at.y, at.z, SoundEvents.DEEPSLATE_BRICKS_STEP, getSoundSource(), 0.5F + (float) force * 0.7F, 0.55F + random.nextFloat() * 0.2F + (leg & 1) * 0.08F, false);
    }

    public void rouse() {
        phase();                                                 // makes its moves, the first time
        entityData.set(ASLEEP, false);
        showBar(true);
        showProgress();
        startMove(moves.wake);
    }

    /** Everyone is gone: heals, goes home and lies down again. */
    private void settle() {
        alone = 0;
        endMove();
        moves.clear();
        entityData.set(ASLEEP, true);
        entityData.set(BROKEN, 0);
        Arrays.fill(legHurt, 0);
        setHealth(getMaxHealth());
        Vec3 m = middle();
        moveTo(m.x, m.y, m.z, getYRot(), 0);
        setPhase(0);
    }

    // ------------------------------------------------------------------ moving

    /** Where it would like to walk this tick; the legs ease it in, and out. */
    void wish(Vec3 flat) {
        wish = flat;
    }

    void dash(Vec3 flat) {
        dash = flat;
    }

    /** Turned by something bigger than its legs (its own claw, its tail): the pose follows from the ground up. */
    void swung(float yaw) {
        face(yaw);
    }

    /**
     * Turns to face a point, the way it must: only as hard as the feet that are down can push it, and round a foot on
     * the inside of the turn, so its middle travels and its back end swings out.
     */
    void bear(Vec3 at, float most) {
        float was = getYRot(), gap = gap(at);
        turnTo(at, (float) (most * rig.drive() * strength(gap > 0 ? -1 : 1)));
        float by = Mth.wrapDegrees(getYRot() - was);
        if (Math.abs(by) < 0.01F) return;
        Vec3 r = position().subtract(rig.pivot(by > 0 ? 1 : -1));
        carry = carry.add(Rig.turn(r, by).subtract(r).multiply(1, 0, 1));
    }

    /** Broken legs weaken it, most of all on the side it is turning to. */
    private double strength(int side) {
        double s = 1;
        for (Rig.Leg leg : rig.legs) if (leg.broken) s -= leg.side == side ? 0.2 : 0.08;
        return Math.max(0.25, s);
    }

    /** How far it still has to turn to face this, in degrees; + is to its right. */
    public float gap(Vec3 at) {
        return Mth.wrapDegrees((float) (Mth.atan2(at.z - getZ(), at.x - getX()) * Mth.RAD_TO_DEG) - 90F - getYRot());
    }

    @Override
    public net.minecraft.world.entity.MobType getMobType() {
        return net.minecraft.world.entity.MobType.ARTHROPOD;
    }

    @Override
    protected int turnWeight() {
        return doing("pivot") ? 4 : 7;
    }

    // ------------------------------------------------------------------ state

    public boolean asleep() {
        return entityData.get(ASLEEP);
    }

    public Vec3 aim() {
        return new Vec3(entityData.get(AIM));
    }

    /** Sets the spot a move is about, on the ground there. */
    void aim(Vec3 at) {
        entityData.set(AIM, new Vec3(at.x, ground(at.x, at.z, rig.floor()), at.z).toVector3f());
    }

    public int side() {
        return entityData.get(SIDE);
    }

    void side(int side) {
        entityData.set(SIDE, side);
    }

    /** A bit for every broken leg. */
    public int broken() {
        return entityData.get(BROKEN);
    }

    /** How many of its young are on its back. */
    public int young() {
        return entityData.get(YOUNG);
    }

    void young(int n) {
        entityData.set(YOUNG, n);
    }

    @Override
    protected Vec3 roomMiddle() {
        return middle();
    }

    @Override
    protected double roomSize() {
        return ARENA;
    }

    public Vec3 middle() {
        return home == null ? position() : Vec3.atBottomCenterOf(home);
    }

    /** The star on its back is open: everything hurts more. */
    public boolean open() {
        return doing("collapse");
    }

    @Override
    @Nullable
    public Vec3 dizzy() {
        return open() && stage() == BossMove.Stage.ACTIVE && rig.now.spine[1] != null ? rig.now.centre.add(0, 2.1, 0) : null;
    }

    /** Kept inside the crater. */
    Vec3 inside(Vec3 at, double edge) {
        Vec3 d = at.subtract(middle()).multiply(1, 0, 1);
        if (d.length() > ARENA - edge) d = d.normalize().scale(ARENA - edge);
        return new Vec3(middle().x + d.x, rig.floor(), middle().z + d.z);
    }

    // ------------------------------------------------------------------ legs and being hurt

    private void mend() {
        int broken = broken();
        for (int i = 0; i < Rig.LEGS; i++) {
            if ((broken >> i & 1) == 1) {
                if (!dying() && !doing("collapse") && --mending[i] <= 0) {
                    broken &= ~(1 << i);
                    say(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.5F, 0.8F);
                }
            } else if (tickCount % 20 == 0) legHurt[i] = Math.max(0, legHurt[i] - 0.5F);
        }
        entityData.set(BROKEN, broken);
    }

    void mendAll() {
        entityData.set(BROKEN, 0);
        Arrays.fill(legHurt, 0);
    }

    /** A leg gives way. With enough of them gone, so does it. */
    void snapLeg(int leg) {
        if ((broken() >> leg & 1) == 1) return;
        entityData.set(BROKEN, broken() | 1 << leg);
        legHurt[leg] = 0;
        mending[leg] = MENDS;
        Vec3 at = rig.now.knee[leg];
        burst(rock(), at, 40, 0.4, 0.2);
        glints(at, 14, 0.5, 0.6);
        say(SoundEvents.AMETHYST_CLUSTER_BREAK, 3F, 0.6F);
        say(SoundEvents.TURTLE_EGG_BREAK, 2.5F, 0.5F);
        shake(false);
        if (Integer.bitCount(broken()) >= FALLS) fall();
    }

    void fall() {
        if (dying() || doing("collapse") || doing("rise") || doing("shed") || doing("vault") && stage() == BossMove.Stage.ACTIVE) return;
        side(getRandom().nextBoolean() ? 1 : -1);
        startMove(moves.collapse);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return hit(BODY, source, amount);
    }

    /** Something hit this part of it (see the numbers at the top). */
    boolean hit(int part, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(source, amount);
        if (level().isClientSide) return false;
        if (dying()) return super.hurt(source, amount);                               // only its own end gets through
        if (asleep()) {
            if (source.getEntity() != null) rouse();
            return false;
        }
        Vec3 from = source.getSourcePosition();
        boolean leg = part >= 0 && part < CLAWS;
        if (doing("guard") && stage() != BossMove.Stage.RECOVER && from != null) {
            if (Math.abs(gap(from)) < 70) {
                blocked++;
                turnsAside(source, rig.now.wrist[blocked % 2]);
                if (source.getDirectEntity() != source.getEntity()) return false;      // a blade gets in between them, a little
                amount *= 0.5F;
            } else flanked++;
        }
        float much = open() ? 1.5F : leg ? 1 : phaseIndex() >= 2 ? 0.85F : 0.5F;
        if (!super.hurt(source, amount * much)) return false;
        if (!leg && !open() && phaseIndex() < 2) say(SoundEvents.AMETHYST_BLOCK_HIT, 1.2F, 0.6F);     // that was mostly shell
        if (dying()) return true;
        if (leg && !open() && (broken() >> part & 1) == 0 && (legHurt[part] += amount) >= LEG) snapLeg(part);
        if (doing("waltz") && stage() == BossMove.Stage.ACTIVE && part == CLAWS + (side() > 0 ? 0 : 1) && (tripped += amount) >= 20) {
            say(SoundEvents.SHIELD_BREAK, 3F, 0.6F);                                    // knocked the claw from under it
            fall();
        }
        return true;
    }


    @Override
    protected boolean sheltered() {
        return asleep();
    }

    @Override
    public boolean touches(AABB box) {
        if (asleep()) return false;
        if (super.touches(box)) return true;
        for (StingPart p : parts) if (p.getBoundingBox().intersects(box)) return true;
        return false;
    }

    @Override
    protected void beaten() {
        moves.clear();
        startMove(moves.death);
    }

    void end() {
        finish();
    }

    /** For the death scene: legs go one after another. */
    void giveOut(int legs) {
        int bits = 0;
        for (int i = 0; i < Math.min(legs, Rig.LEGS); i++) bits |= 1 << i * 3 % 8;
        if ((broken() | bits) != broken()) {
            entityData.set(BROKEN, broken() | bits);
            say(SoundEvents.AMETHYST_CLUSTER_BREAK, 2.5F, 0.6F);
            shake(false);
        }
    }

    @Override
    public List<LivingEntity> challengers() {
        Vec3 c = middle();
        List<LivingEntity> all = new ArrayList<>();
        for (Player p : level().players()) if (p.isAlive() && !p.isSpectator() && p.position().distanceToSqr(c) < (ARENA + 16) * (ARENA + 16)) all.add(p);
        LivingEntity target = getTarget();
        if (target != null && target.isAlive() && !target.isRemoved() && !all.contains(target)) all.add(target);
        return all;
    }

    // ------------------------------------------------------------------ effects

    ParticleOptions rock() {
        return new BlockParticleOption(ParticleTypes.BLOCK, CraterPlan.rock());
    }

    /** Darts of starlight in a ring, amethyst and diamond by turns; lift is how much of it goes up. */
    void glints(Vec3 at, int count, double speed, double lift) {
        if (!(level() instanceof ServerLevel l)) return;
        for (int i = 0; i < count; i++) {
            double a = Math.PI * 2 * (i + random.nextDouble() * 0.7) / count;
            l.sendParticles(i % 2 == 0 ? new Mote(0x6CF0E2, 2, 18) : ForlornFossil.STAR_STREAK.get(), at.x, at.y, at.z, 0, Math.cos(a), lift * (0.3 + random.nextDouble()), Math.sin(a), speed * (0.7 + random.nextDouble() * 0.6));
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
        return getBoundingBox().inflate(10);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ASLEEP, true);
        entityData.define(AIM, new Vector3f());
        entityData.define(SIDE, 1);
        entityData.define(BROKEN, 0);
        entityData.define(YOUNG, 3);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (home != null) tag.put("Home", NbtUtils.writeBlockPos(home));
        tag.putBoolean("Asleep", asleep());
        tag.putInt("Young", young());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Home")) home = NbtUtils.readBlockPos(tag.getCompound("Home"));
        entityData.set(ASLEEP, !tag.contains("Asleep") || tag.getBoolean("Asleep"));
        if (tag.contains("Young")) young(tag.getInt("Young"));
        setNoGravity(false);
        noPhysics = false;
    }
}
