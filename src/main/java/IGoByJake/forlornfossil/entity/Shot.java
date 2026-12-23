package IGoByJake.forlornfossil.entity;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.boss.LairBoss;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;
import java.util.function.BiConsumer;

/**
 * Anything a boss throws. What it looks like and how it flies is its {@link Kind}; who threw it and what happens when it
 * lands is told to it when it is thrown. It hangs in the air for its first ticks if asked to, so it can be seen coming.
 */
public class Shot extends Entity {
    /** How it turns in the air: points the way it goes, tumbles end over end, spins about its own length, or stays upright. */
    public enum Turn { POINT, TUMBLE, DRILL, UPRIGHT }

    public enum Kind {
        CANNONBALL("cannonball", 0.7F, 0.05, 0.99, Turn.TUMBLE, 0x9FA1A6, SoundEvents.ANVIL_LAND),
        ANCHOR("anchor", 1.0F, 0.045, 0.99, Turn.TUMBLE, 0x9FA1A6, SoundEvents.ANVIL_LAND),
        HARPOON("harpoon", 0.5F, 0.01, 1, Turn.POINT, 0xC3C4C4, SoundEvents.TRIDENT_HIT_GROUND),
        CLAW("claw", 0.9F, 0.0, 0.98, Turn.TUMBLE, 0xD9572E, SoundEvents.TURTLE_EGG_CRACK),
        BUBBLE("bubble", 0.9F, -0.002, 0.985, Turn.UPRIGHT, 0x9FE0F0, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP),
        MOTE("mote", 0.5F, 0.0, 0.99, Turn.UPRIGHT, 0xDDE4FF, SoundEvents.AMETHYST_BLOCK_CHIME),
        PANEL("panel", 0.7F, 0.0, 1, Turn.POINT, 0x5E86FF, SoundEvents.GLASS_BREAK),
        SCRAP("scrap", 0.8F, 0.02, 0.995, Turn.TUMBLE, 0xBFC6D0, SoundEvents.ANVIL_LAND),
        SLAB("slab", 1.0F, 0.055, 0.995, Turn.TUMBLE, 0xC8683C, SoundEvents.DEEPSLATE_BREAK),
        GALE("gale", 0.6F, 0.0, 1, Turn.DRILL, 0xE8B06A, SoundEvents.PHANTOM_FLAP),
        SPORE("spore", 0.6F, 0.004, 0.97, Turn.UPRIGHT, 0xFFB03A, SoundEvents.SLIME_BLOCK_BREAK),
        ACID("acid", 0.6F, 0.05, 0.99, Turn.TUMBLE, 0x9CFF3A, SoundEvents.SLIME_SQUISH),
        SPLINTER("splinter", 0.5F, 0.0, 1, Turn.POINT, 0xFFF2C0, SoundEvents.GLASS_BREAK),
        FILING("filing", 0.6F, 0.0, 1, Turn.POINT, 0xB9C4D8, SoundEvents.CHAIN_HIT),
        CLINKER("clinker", 0.8F, 0.05, 0.995, Turn.TUMBLE, 0xFF7A2A, SoundEvents.LAVA_EXTINGUISH),
        BERG("berg", 1.1F, 0.055, 0.995, Turn.TUMBLE, 0xBFE8FF, SoundEvents.GLASS_BREAK),
        ICICLE("icicle", 0.5F, 0.0, 1, Turn.POINT, 0xD8F4FF, SoundEvents.GLASS_BREAK);

        public final String piece;
        public final float size;
        final double gravity, drag;
        public final Turn turn;
        public final int colour;
        final SoundEvent land;

        Kind(String piece, float size, double gravity, double drag, Turn turn, int colour, SoundEvent land) {
            this.piece = piece;
            this.size = size;
            this.gravity = gravity;
            this.drag = drag;
            this.turn = turn;
            this.colour = colour;
            this.land = land;
        }
    }

    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(Shot.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> WAIT = SynchedEntityData.defineId(Shot.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> BIG = SynchedEntityData.defineId(Shot.class, EntityDataSerializers.FLOAT);
    @Nullable
    private LivingEntity owner, prey;
    private Vec3 way = Vec3.ZERO;
    private double homes;
    private float damage;
    private int life = 120, bounces;
    private boolean pierces, struck;
    @Nullable
    private BiConsumer<Shot, LivingEntity> landed;
    private final Set<Entity> hit = new HashSet<>();
    /** For drawing: the way it points. */
    public Vec3 aim = new Vec3(0, 0, 1), aimO = aim;

    public Shot(EntityType<? extends Shot> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public static Shot fire(LivingEntity owner, Kind kind, Vec3 from, Vec3 way, float damage) {
        Shot s = new Shot(ForlornFossil.SHOT.get(), owner.level());
        s.owner = owner;
        s.entityData.set(KIND, kind.ordinal());
        s.way = way;
        s.damage = damage;
        s.setPos(from.x, from.y - kind.size / 2, from.z);
        s.setDeltaMovement(way);
        owner.level().addFreshEntity(s);
        return s;
    }

    /** How to throw something with this much gravity so that it comes down there. */
    public static Vec3 lob(Vec3 from, Vec3 to, double speed, double gravity) {
        Vec3 d = to.subtract(from);
        double t = Math.max(8, d.horizontalDistance() / speed);
        return new Vec3(d.x / t, d.y / t + gravity * t / 2, d.z / t);
    }

    public static Vec3 lob(Kind kind, Vec3 from, Vec3 to, double speed) {
        return lob(from, to, speed, kind.gravity);
    }

    /** Hangs where it is for so long before it flies. */
    public Shot waits(int ticks) {
        entityData.set(WAIT, ticks);
        return this;
    }

    /** Bends toward this one, by so many degrees a tick. */
    public Shot homes(@Nullable LivingEntity at, double degrees) {
        prey = at;
        homes = Math.toRadians(degrees);
        return this;
    }

    public Shot lives(int ticks) {
        life = ticks;
        return this;
    }

    public Shot bounces(int times) {
        bounces = times;
        return this;
    }

    public Shot pierces() {
        pierces = true;
        return this;
    }

    public Shot big(float times) {
        entityData.set(BIG, times);
        return this;
    }

    /** What happens where it ends: with whoever it hit, or nobody. */
    public Shot lands(BiConsumer<Shot, LivingEntity> what) {
        landed = what;
        return this;
    }

    /** Aims it afresh, for whoever has knocked it back. */
    public void turned(LivingEntity by, Vec3 to) {
        owner = by;
        prey = null;
        way = to;
        hit.clear();
        life = 80;
        entityData.set(WAIT, 0);
        tickCount = 1;
    }

    @Nullable
    public LivingEntity owner() {
        return owner;
    }

    public Kind kind() {
        return Kind.values()[Mth.clamp(entityData.get(KIND), 0, Kind.values().length - 1)];
    }

    public float big() {
        return entityData.get(BIG);
    }

    public Vec3 middle() {
        return position().add(0, getBbHeight() / 2, 0);
    }

    public ParticleOptions trail() {
        return new Hue(kind().colour);
    }

    @Override
    public void tick() {
        super.tick();
        Kind k = kind();
        aimO = aim;
        Vec3 v = getDeltaMovement();
        if (v.lengthSqr() > 1.0E-4) aim = aim.lerp(v.normalize(), 0.6).normalize();
        if (level().isClientSide) {
            if (tickCount % 2 == 0) level().addParticle(trail(), getX(), getY() + getBbHeight() / 2, getZ(), -v.x * 0.1, -v.y * 0.1 + 0.01, -v.z * 0.1);
            return;
        }
        if (owner == null || owner.isRemoved() || owner instanceof LairBoss b && b.asleep() || tickCount > life + entityData.get(WAIT)) {
            end(null);
            return;
        }
        if (tickCount < entityData.get(WAIT)) {
            setDeltaMovement(way);                                 // so that it is seen pointing
            return;
        }
        if (homes > 0 && prey != null && prey.isAlive()) {
            Vec3 to = prey.getBoundingBox().getCenter().subtract(middle()).normalize(), now = way.normalize();
            double off = Math.acos(Mth.clamp(now.dot(to), -1, 1));
            if (off > 1.0E-3) way = now.lerp(to, Math.min(1, homes / off)).normalize().scale(way.length());
        }
        way = way.scale(k.drag).add(0, -k.gravity, 0);
        Vec3 from = middle(), to = from.add(way);
        BlockHitResult wall = level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (wall.getType() != HitResult.Type.MISS) to = wall.getLocation();
        for (LivingEntity e : Harm.foes(owner, level(), getBoundingBox().expandTowards(way).inflate(0.3))) {
            if (hit.contains(e) || e.getBoundingBox().inflate(0.15 + getBbWidth() / 2).clip(from, to).isEmpty() && !e.getBoundingBox().intersects(getBoundingBox())) continue;
            hit.add(e);
            if (damage > 0) Harm.hurt(owner, e, damage, way.multiply(0.7, 0, 0.7).add(0, 0.25, 0));
            if (!pierces) {
                end(e);
                return;
            }
        }
        if (owner instanceof net.minecraft.world.entity.player.Player) for (LairBoss b : level().getEntitiesOfClass(LairBoss.class, getBoundingBox().inflate(8))) if (hit.add(b) && b.touches(getBoundingBox())) {
            b.hurt(damageSources().indirectMagic(this, owner), damage);
            end(b);
            return;
        }
        setPos(to.x, to.y - getBbHeight() / 2, to.z);
        setDeltaMovement(way);
        if (wall.getType() == HitResult.Type.MISS) return;
        if (bounces-- <= 0) {
            end(null);
            return;
        }
        Vec3 n = Vec3.atLowerCornerOf(wall.getDirection().getNormal());
        way = way.subtract(n.scale(1.75 * way.dot(n)));
        setPos(position().add(n.scale(0.1)));
        hit.clear();
        playSound(k.land, 0.9F, 0.8F);
    }

    /** It is over, here. */
    public void end(@Nullable LivingEntity on) {
        if (struck) return;
        struck = true;
        Harm.burst(level(), trail(), middle(), 10, 0.3, 0.25);
        playSound(kind().land, 1.2F, 0.7F + random.nextFloat() * 0.3F);
        if (landed != null && owner != null && !owner.isRemoved()) landed.accept(this, on);
        discard();
    }

    public void draw(float partial, float age, Pieces.Sink out) {
        Kind k = kind();
        Vec3 at = getPosition(partial).add(0, getBbHeight() / 2, 0), f = aimO.lerp(aim, partial).normalize(), up = Pieces.square(f, new Vec3(0, 1, 0));
        double grow = Math.min(1, age / 5) * big();
        if (k.turn == Turn.TUMBLE) {
            Vec3 l = up.cross(f);
            double a = age * 0.45;
            Vec3 g = f.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
            up = g.cross(l).normalize();
            f = g;
        } else if (k.turn == Turn.DRILL) up = up.scale(Math.cos(age * 0.6)).add(up.cross(f).scale(Math.sin(age * 0.6)));
        else if (k.turn == Turn.UPRIGHT) {
            f = new Vec3(Math.cos(age * 0.08), 0, Math.sin(age * 0.08));
            up = new Vec3(0.15 * Math.sin(age * 0.2), 1, 0).normalize();
            f = Pieces.square(up, f);
        }
        out.piece(k.piece, at, f, up, grow, grow, 1);
    }

    /** Most of what is thrown can be knocked out of the air. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isRemoved() || !(source.getEntity() instanceof LivingEntity by) || by == owner) return false;
        if (owner instanceof LairBoss b && b.returned(this, by)) return true;
        if (kind().size > 0.95F && amount < 6) return false;
        end(null);
        return true;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public float getPickRadius() {
        return 0.4F;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        float s = kind().size * big();
        return EntityDimensions.scalable(s, s);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (KIND.equals(key) || BIG.equals(key)) refreshDimensions();
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(KIND, 0);
        entityData.define(WAIT, 0);
        entityData.define(BIG, 1F);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
