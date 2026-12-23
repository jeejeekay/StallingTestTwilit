package IGoByJake.forlornfossil.entity;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.boss.LairBoss;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

/**
 * A place where something is happening: a ring running outward along the ground (jump it), a mark that says where
 * something is about to land, a pool that burns, a column that turns and wanders.
 */
public class Field extends Entity {
    public static final int RING = 0, MARK = 1, POOL = 2, COLUMN = 3;
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(Field.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LIFE = SynchedEntityData.defineId(Field.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COLOUR = SynchedEntityData.defineId(Field.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(Field.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HEIGHT = SynchedEntityData.defineId(Field.class, EntityDataSerializers.FLOAT);
    @Nullable
    private LivingEntity owner;
    @Nullable
    private Entity follows;
    private float damage;
    private Vec3 drift = Vec3.ZERO;
    @Nullable
    private Consumer<LivingEntity> touch;
    @Nullable
    private Runnable end;
    private int every = 10;
    private final Set<Entity> hit = new HashSet<>();

    public Field(EntityType<? extends Field> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    private static Field make(LivingEntity owner, int kind, Vec3 at, double radius, double height, int life, int colour) {
        Field f = new Field(ForlornFossil.FIELD.get(), owner.level());
        f.owner = owner;
        f.entityData.set(KIND, kind);
        f.entityData.set(LIFE, life);
        f.entityData.set(COLOUR, colour);
        f.entityData.set(RADIUS, (float) radius);
        f.entityData.set(HEIGHT, (float) height);
        f.setPos(at);
        owner.level().addFreshEntity(f);
        return f;
    }

    /** Runs out to this radius in so many ticks. Whoever is off the ground when it passes is spared. */
    public static Field ring(LivingEntity owner, Vec3 at, double radius, int ticks, int colour, float damage) {
        Field f = make(owner, RING, at, radius, 1.1, ticks, colour);
        f.damage = damage;
        return f;
    }

    /** Fills up in so many ticks; then whoever is still in it is hurt, and what comes comes. */
    public static Field mark(LivingEntity owner, Vec3 at, double radius, int ticks, int colour, float damage) {
        Field f = make(owner, MARK, at, radius, 2.5, ticks, colour);
        f.damage = damage;
        return f;
    }

    public static Field pool(LivingEntity owner, Vec3 at, double radius, int ticks, int colour, float damage) {
        Field f = make(owner, POOL, at, radius, 0.8, ticks, colour);
        f.damage = damage;
        return f;
    }

    public static Field column(LivingEntity owner, Vec3 at, double radius, double height, int ticks, int colour) {
        Field f = make(owner, COLUMN, at, radius, height, ticks, colour);
        f.every = 1;
        return f;
    }

    public Field follows(Entity who) {
        follows = who;
        return this;
    }

    public boolean on(Entity who) {
        return follows == who;
    }

    public Field drifts(Vec3 a) {
        drift = a;
        return this;
    }

    /** What it does to whoever is in it, on top of the damage. Every so many ticks. */
    public Field touches(int every, Consumer<LivingEntity> what) {
        this.every = every;
        touch = what;
        return this;
    }

    public Field ends(Runnable what) {
        end = what;
        return this;
    }

    public int kind() {
        return entityData.get(KIND);
    }

    public int colour() {
        return entityData.get(COLOUR);
    }

    public float reach() {
        return entityData.get(RADIUS);
    }

    public float height() {
        return entityData.get(HEIGHT);
    }

    /** 0 to 1 over its life. */
    public float done(float partial) {
        return Mth.clamp((tickCount + partial) / entityData.get(LIFE), 0, 1);
    }

    public void over() {
        entityData.set(LIFE, Math.max(1, tickCount));
    }

    private void on(LivingEntity e, Vec3 push) {
        if (damage > 0) Harm.hurt(owner, e, damage, push);
        if (touch != null) touch.accept(e);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (owner == null || owner.isRemoved() || owner instanceof LairBoss b && b.asleep()) {
            discard();
            return;
        }
        if (follows != null && !follows.isRemoved()) setPos(follows.getX(), kind() == MARK ? LairBoss.ground(level(), follows.getX(), follows.getZ(), follows.getY()) : follows.getY(), follows.getZ());
        else if (drift.lengthSqr() > 0) setPos(position().add(drift));
        float r = reach(), h = height();
        boolean last = tickCount >= entityData.get(LIFE);
        int kind = kind();
        double now = kind == RING ? r * done(0) : r;
        if (kind != MARK || last) for (LivingEntity e : Harm.foes(owner, level(), new AABB(getX() - now - 1, getY() - 1, getZ() - now - 1, getX() + now + 1, getY() + h, getZ() + now + 1))) {
            Vec3 d = e.position().subtract(position()).multiply(1, 0, 1);
            double far = d.length();
            Vec3 away = far < 0.01 ? Vec3.ZERO : d.scale(1 / far);
            if (kind == RING) {
                if (Math.abs(far - now) < 0.75 + r / entityData.get(LIFE) && e.getY() < getY() + 0.6 && e.onGround() && hit.add(e)) on(e, away.scale(0.6).add(0, 0.4, 0));
            } else if (far < now + e.getBbWidth() / 2 && (kind == MARK || tickCount % every == 0)) on(e, kind == MARK ? away.scale(0.5).add(0, 0.5, 0) : away.scale(0.1));
        }
        if (last) {
            if (end != null) end.run();
            discard();
        }
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return new AABB(position(), position()).inflate(reach() + 1, height() + 1, reach() + 1);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 128 * 128;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(KIND, 0);
        entityData.define(LIFE, 20);
        entityData.define(COLOUR, 0xFFFFFF);
        entityData.define(RADIUS, 1F);
        entityData.define(HEIGHT, 1F);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
