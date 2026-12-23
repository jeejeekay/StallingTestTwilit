package IGoByJake.forlornfossil.entity;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.boss.LairBoss;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * A solid thing that belongs to a fight: it grows out of the ground, can be stood on or hidden behind, sprung off, struck
 * till it breaks, turned by hand. Its boss is told ({@link LairBoss#broken}).
 */
public class Prop extends Entity {
    public enum Kind {
        TOADSTOOL("toadstool", 1.9F, 1.3F, 10, true, 1.15, 0xFF9A3A, SoundEvents.SLIME_BLOCK_PLACE, SoundEvents.FUNGUS_BREAK),
        BIG_TOADSTOOL("toadstool", 2.9F, 2.0F, 24, true, 1.5, 0xFF9A3A, SoundEvents.SLIME_BLOCK_PLACE, SoundEvents.FUNGUS_BREAK),
        MIRROR("mirror", 1.5F, 2.6F, 60, true, 0, 0xFFF2C0, SoundEvents.COPPER_STEP, SoundEvents.GLASS_BREAK),
        KNOT("knot", 1.4F, 1.4F, 16, false, 0, 0xE8B06A, SoundEvents.PHANTOM_FLAP, SoundEvents.FIRE_EXTINGUISH),
        ICE("iceblock", 1.7F, 2.4F, 18, true, 0, 0xBFE8FF, SoundEvents.GLASS_HIT, SoundEvents.GLASS_BREAK),
        STILT("stilt", 1.6F, 2.2F, 30, true, 0, 0xC8683C, SoundEvents.DEEPSLATE_HIT, SoundEvents.DEEPSLATE_BREAK),
        COCOON("cocoon", 1.4F, 2.0F, 22, true, 0, 0xDDE4FF, SoundEvents.WOOL_HIT, SoundEvents.WOOL_BREAK),
        SATELLITE("satellite", 1.8F, 1.4F, 26, true, 0, 0x5E86FF, SoundEvents.COPPER_HIT, SoundEvents.GENERIC_EXPLODE),
        LODESTONE("lodestone", 1.6F, 2.8F, 40, true, 0, 0xB9C4D8, SoundEvents.CHAIN_HIT, SoundEvents.ANVIL_DESTROY),
        VENT("vent", 1.5F, 0.6F, 20, true, 0, 0xFF7A2A, SoundEvents.BASALT_HIT, SoundEvents.BASALT_BREAK);

        public final String piece;
        final float wide, high, tough;
        final boolean solid;
        final double springs;
        public final int colour;
        final SoundEvent touched, broken;

        Kind(String piece, float wide, float high, float tough, boolean solid, double springs, int colour, SoundEvent touched, SoundEvent broken) {
            this.piece = piece;
            this.wide = wide;
            this.high = high;
            this.tough = tough;
            this.solid = solid;
            this.springs = springs;
            this.colour = colour;
            this.touched = touched;
            this.broken = broken;
        }
    }

    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(Prop.class, EntityDataSerializers.INT);
    /** Whatever the fight needs it to remember; also which look it has. */
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(Prop.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> WORN = SynchedEntityData.defineId(Prop.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> TURN = SynchedEntityData.defineId(Prop.class, EntityDataSerializers.FLOAT);
    @Nullable
    private LairBoss boss;
    private int life = Integer.MAX_VALUE, shook, sprang;
    private float turn, turnO;
    private boolean hangs;

    public Prop(EntityType<? extends Prop> type, Level level) {
        super(type, level);
    }

    public static Prop put(LairBoss boss, Kind kind, Vec3 at, double yaw) {
        Prop p = new Prop(ForlornFossil.PROP.get(), boss.level());
        p.boss = boss;
        p.entityData.set(KIND, kind.ordinal());
        p.entityData.set(TURN, (float) yaw);
        p.setPos(at);
        boss.level().addFreshEntity(p);
        return p;
    }

    public Prop lives(int ticks) {
        life = ticks;
        return this;
    }

    /** Stays in the air where it is put. */
    public Prop floats() {
        hangs = true;
        return this;
    }

    public Prop state(int to) {
        entityData.set(STATE, to);
        return this;
    }

    public int state() {
        return entityData.get(STATE);
    }

    public float yaw() {
        return entityData.get(TURN);
    }

    public void yaw(double to) {
        entityData.set(TURN, (float) Mth.wrapDegrees(to));
    }

    public Vec3 faces() {
        return Gait.forward(yaw());
    }

    public Kind kind() {
        return Kind.values()[Mth.clamp(entityData.get(KIND), 0, Kind.values().length - 1)];
    }

    public boolean of(LairBoss b, Kind k) {
        return boss == b && kind() == k && isAlive();
    }

    public Vec3 middle() {
        return position().add(0, getBbHeight() / 2, 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (shook > 0) shook--;
        if (sprang > 0) sprang--;
        if (!level().isClientSide && kind() == Kind.MIRROR && state() > 0) state(state() - 1);
        turnO = turn;
        turn += Mth.wrapDegrees(yaw() - turn) * 0.35F;
        Kind k = kind();
        if (k.springs > 0 && tickCount > 6) for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().move(0, 0.25, 0).inflate(-0.1, 0, -0.1), LivingEntity::isAlive)) spring(e, k);
        if (level().isClientSide) return;
        if (boss == null || boss.isRemoved() || boss.asleep()) {
            discard();
            return;
        }
        if (tickCount > life) {
            crumble(null);
            return;
        }
        if (!hangs && tickCount % 4 == 0) {
            double floor = LairBoss.ground(level(), getX(), getZ(), getY());
            if (floor < getY() - 0.02) setPos(getX(), Math.max(floor, getY() - 0.8), getZ());
        }
    }

    /** Off it goes, higher if it wants to (sneak to stay). Each player's own game does it for them. */
    private void spring(LivingEntity e, Kind k) {
        if (e instanceof LairBoss || e.getDeltaMovement().y > 0.2 || e.getY() < getY() + getBbHeight() - 0.35 || e.isShiftKeyDown()) return;
        sprang = 8;
        e.fallDistance = 0;
        if (level().isClientSide ? e instanceof Player p && p.isLocalPlayer() : !(e instanceof Player)) e.setDeltaMovement(e.getDeltaMovement().x * 1.15, k.springs, e.getDeltaMovement().z * 1.15);
        if (!level().isClientSide) playSound(SoundEvents.SLIME_BLOCK_FALL, 1.2F, 0.7F);
    }

    /** Broken, by someone or by nobody. */
    public void crumble(@Nullable LivingEntity by) {
        if (isRemoved()) return;
        Harm.burst(level(), new Hue(kind().colour), middle(), 26, getBbWidth() * 0.3, 0.4);
        playSound(kind().broken, 1.6F, 0.8F);
        discard();
        if (boss != null && !boss.isRemoved()) boss.broken(this, by);
    }

    /** Wears it down; true if that broke it. */
    public boolean wear(float amount, @Nullable LivingEntity by) {
        entityData.set(WORN, entityData.get(WORN) + amount);
        shook = 8;
        level().broadcastEntityEvent(this, (byte) 60);
        playSound(kind().touched, 1.4F, 0.8F);
        Harm.burst(level(), new Hue(kind().colour), middle(), 5, getBbWidth() * 0.3, 0.2);
        if (entityData.get(WORN) < kind().tough) return false;
        crumble(by);
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isRemoved() || source.getEntity() instanceof LairBoss) return false;
        if (boss != null && source.getEntity() instanceof LivingEntity l && boss.touched(this, l)) return true;
        wear(Math.max(1, amount), source.getEntity() instanceof LivingEntity l ? l : null);
        return true;
    }

    /** Turned by hand to face the way you look; a little at a time while sneaking. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        net.minecraft.world.item.ItemStack held = player.getItemInHand(hand);
        if (kind() == Kind.KNOT && held.is(net.minecraft.world.item.Items.GLASS_BOTTLE)) {          // in it goes
            if (!level().isClientSide) {
                player.setItemInHand(hand, net.minecraft.world.item.ItemUtils.createFilledResult(held, player, new net.minecraft.world.item.ItemStack(ForlornFossil.STORM_BOTTLE.get())));
                playSound(SoundEvents.BOTTLE_FILL_DRAGONBREATH, 1.4F, 1);
                crumble(player);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (kind() == Kind.VENT) {
            if (!level().isClientSide && boss != null) boss.touched(this, player);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (kind() != Kind.MIRROR) return InteractionResult.PASS;
        if (!level().isClientSide) {
            yaw(player.isShiftKeyDown() ? yaw() + 15 : player.getYRot());
            playSound(SoundEvents.COPPER_PLACE, 1.2F, 0.6F);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 60) shook = 8;
        else super.handleEntityEvent(id);
    }

    public void draw(float partial, float age, Pieces.Sink out) {
        Kind k = kind();
        double grow = Gait.ease(Math.min(1, age / 9)), size = k == Kind.BIG_TOADSTOOL ? 1.5 : 1, squash = sprang > 0 ? 1 - 0.35 * Math.sin((sprang - partial) / 8 * Math.PI) : 1;
        double shake = shook > 0 ? 0.12 * Math.sin(age * 2.7) * (shook - partial) / 8 : 0, worn = entityData.get(WORN) / k.tough;
        Vec3 f = Gait.forward(turnO + Mth.wrapDegrees(turn - turnO) * partial), l = new Vec3(f.z, 0, -f.x), up = new Vec3(0, 1, 0).add(l.scale(shake)).add(f.scale(0.12 * worn)).normalize(), at = getPosition(partial);
        if (hangs()) {
            at = at.add(0, getBbHeight() / 2 + 0.12 * Math.sin(age * 0.07), 0);
            if (k == Kind.KNOT) {
                f = Gait.forward(age * 11);
                l = new Vec3(f.z, 0, -f.x);
                up = new Vec3(0, 1, 0).add(l.scale(0.2)).normalize();
            }
        }
        // these are modelled standing: their length is their height, so up is the way they point
        out.piece(k.piece + (state() > 0 && k == Kind.MIRROR ? "_lit" : ""), at, up, Pieces.square(up, f.scale(-1)), grow * size / Math.sqrt(squash), grow * size * squash, 0.7 + 0.3 * Math.sin(age * 0.1));
        if (k == Kind.ICE && state() > 0) out.piece("frozen" + state(), at.add(0, 0.95, 0), f, new Vec3(0, 1, 0), grow, grow, 0.4);
        if (k == Kind.VENT && state() > 0) out.piece("vent_lid", at.add(0, 0.55, 0), up, f.scale(-1), grow, grow, 0.2);
    }

    private boolean hangs() {
        Kind k = kind();
        return k == Kind.KNOT || k == Kind.SATELLITE;
    }

    @Override
    public boolean canBeCollidedWith() {
        return kind().solid && !isRemoved();
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.scalable(kind().wide, kind().high);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(1);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (KIND.equals(key)) refreshDimensions();
        if (TURN.equals(key) && tickCount == 0) turn = turnO = yaw();
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(KIND, 0);
        entityData.define(STATE, 0);
        entityData.define(WORN, 0F);
        entityData.define(TURN, 0F);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
