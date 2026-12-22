package IGoByJake.forlornfossil.top;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.boss.RamResult;
import IGoByJake.forlornfossil.client.ClientTop;
import IGoByJake.forlornfossil.net.Net;
import IGoByJake.forlornfossil.rail.RailNode;
import IGoByJake.forlornfossil.rail.RailPath;
import IGoByJake.forlornfossil.rail.RailRider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;

/**
 * The Gear Top: a spinning cog you stand on. It glides over the ground, dashes, locks its teeth into gear rails and
 * is carried along them, and leaps off again. What it runs into is hurt by how fast it is going.
 * <p>
 * The rider's own game moves it ({@link #drive}) and tells the server; the server decides what it hits.
 */
public class GearTopEntity extends Entity {
    /** Speeds are in blocks per tick (x20 for blocks per second). */
    public static final double CRUISE = 0.42, DASH = 1.0, RAIL_TOP_SPEED = 0.95, FASTEST = 1.5;
    /** From this speed on, a ram cracks bone and small bone creatures shatter outright. */
    public static final double RAM_SPEED = 0.55;
    private static final double FROM_RAIL = 0.55, ABOVE_RAIL_BASE = 0.15;

    private static final EntityDataAccessor<Float> SPEED = SynchedEntityData.defineId(GearTopEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> RAIL = SynchedEntityData.defineId(GearTopEntity.class, EntityDataSerializers.BOOLEAN);

    private final RailRider rail = new RailRider();
    private Vec3 velocity = Vec3.ZERO;
    private boolean onRail, jumpHeld, keepItem;
    private double railSpeed;
    private Vec3 settle = Vec3.ZERO;
    private int noLatch, dashWait, ramWait, empty;
    private boolean dashAsked;
    // for the client
    public float spin, spinO;
    private double toX, toY, toZ;
    private int toSteps;

    public GearTopEntity(EntityType<? extends GearTopEntity> type, Level level) {
        super(type, level);
        setMaxUpStep(1.0F);
        blocksBuilding = true;
    }

    // ------------------------------------------------------------------ state

    public Vec3 velocity() {
        return velocity;
    }

    public double speed() {
        return velocity.length();
    }

    /** The speed everyone sees (the rider's own game knows it first). */
    public double shownSpeed() {
        return level().isClientSide && !drivenHere() ? entityData.get(SPEED) : speed();
    }

    public boolean onRail() {
        return level().isClientSide && !drivenHere() ? entityData.get(RAIL) : onRail;
    }

    public RailNode railNode() {
        return onRail ? rail.node() : null;
    }

    public void setKeepItem(boolean keep) {
        keepItem = keep;
    }

    public void push(Vec3 v) {
        velocity = velocity.add(v);
    }

    /** Asks for a dash or a leap, as pressing jump does (for riders without a keyboard). */
    public void askDash() {
        dashAsked = true;
    }

    private boolean drivenHere() {
        return level().isClientSide && ClientTop.isLocal(getFirstPassenger());
    }

    /** Thrown by a hit: leaves any rail and flies off. Server side. */
    public void knock(Vec3 v) {
        thrown(v);
        if (getFirstPassenger() instanceof ServerPlayer p && !(p instanceof FakePlayer)) Net.knock(p, this, v, false);
    }

    /** The same, on the rider's side. */
    public void thrown(Vec3 v) {
        onRail = false;
        noLatch = 12;
        velocity = v;
    }

    // ------------------------------------------------------------------ tick

    @Override
    public void tick() {
        super.tick();
        Entity rider = getFirstPassenger();
        if (level().isClientSide) {
            if (drivenHere()) {
                ClientTop.Input in = ClientTop.input();
                drive(in.strafe(), in.forward(), in.jump(), in.yaw(), in.pitch(), ClientTop.holdsHeart());
                Net.ride(this);
                toSteps = 0;
            } else if (toSteps > 0) {
                setPos(getX() + (toX - getX()) / toSteps, getY() + (toY - getY()) / toSteps, getZ() + (toZ - getZ()) / toSteps);
                toSteps--;
            }
            spinO = spin;
            spin += (float) (onRail() ? (railNode() == null || railNode().clockwise() ? 1 : -1) * shownSpeed() / 0.556 : 0.35 + shownSpeed());
            return;
        }
        if (rider == null) {
            if (++empty > 5) giveBack(null);
            return;
        }
        empty = 0;
        boolean remote = rider instanceof ServerPlayer && !(rider instanceof FakePlayer);
        if (!remote) {
            LivingEntity l = rider instanceof LivingEntity living ? living : null;
            drive(l == null ? 0 : l.xxa, l == null ? 0 : l.zza, dashAsked, rider.getYRot(), rider.getXRot(), l != null && l.getOffhandItem().is(ForlornFossil.HOLLOW_HEART.get()));
            dashAsked = false;
        }
        entityData.set(SPEED, (float) speed());
        entityData.set(RAIL, onRail);
        hits(rider);
        effects((ServerLevel) level());
    }

    /** One tick of movement. Runs where the rider is: their own game, or the server for riders that have none. */
    private void drive(float strafe, float forward, boolean jump, float yaw, float pitch, boolean heart) {
        if (noLatch > 0) noLatch--;
        if (dashWait > 0) dashWait--;
        boolean pressed = jump && !jumpHeld;
        jumpHeld = jump;
        double sin = Mth.sin(yaw * Mth.DEG_TO_RAD), cos = Mth.cos(yaw * Mth.DEG_TO_RAD);
        Vec3 look = new Vec3(-sin, 0, cos);
        Vec3 wish = new Vec3(strafe * cos - forward * sin, 0, forward * cos + strafe * sin);
        if (wish.lengthSqr() > 1) wish = wish.normalize();
        double boost = heart ? 1.2 : 1;
        if (onRail) rideRail(wish, look, pitch, pressed, boost);
        else glide(wish, look, pressed, boost);
        setDeltaMovement(velocity);
    }

    private void rideRail(Vec3 wish, Vec3 look, float pitch, boolean leap, double boost) {
        Vec3 along = rail.along();
        double push = wish.dot(along);
        if (push > 0.2) railSpeed += 0.03;
        else if (push < -0.2) {
            railSpeed -= 0.05;
            if (railSpeed <= 0.02) {
                rail.turnRound();
                railSpeed = 0.08;
            }
        } else railSpeed += Mth.clamp(CRUISE - railSpeed, -0.004, 0.012);
        railSpeed = Mth.clamp(railSpeed, 0.02, RAIL_TOP_SPEED * boost);
        if (leap) {
            Vec3 out = rail.out();
            Vec3 way = look.dot(out) > 0.15 ? look : out.add(rail.along().scale(0.4)).normalize();
            leave(way.scale(Math.min(FASTEST, Math.max(0.75, railSpeed * 1.15 + 0.2))).add(0, 0.22, 0));
            playSound(SoundEvents.TRIDENT_RIPTIDE_1, 0.6F, 1.5F);
            return;
        }
        if (!rail.advance(level(), railSpeed, pitch < -20 ? 1 : pitch > 25 ? -1 : 0)) {
            leave(rail.node() == null ? velocity : rail.along().scale(railSpeed).add(0, 0.12, 0));
            return;
        }
        settle = settle.scale(0.6);
        Vec3 p = rail.position().add(rail.out().scale(FROM_RAIL)).add(0, ABOVE_RAIL_BASE - 0.5, 0).add(settle);
        velocity = rail.along().scale(railSpeed);
        setPos(p);
        fallDistance = 0;
    }

    private void leave(Vec3 v) {
        onRail = false;
        noLatch = 6;
        velocity = v;
    }

    private void glide(Vec3 wish, Vec3 look, boolean dash, double boost) {
        Vec3 flat = new Vec3(velocity.x, 0, velocity.z);
        double was = flat.length(), limit = Math.max(CRUISE * boost, was);
        flat = flat.add(wish.scale(onGround() ? 0.045 : 0.02));
        double now = flat.length();
        if (now > limit) flat = flat.scale(limit / now);
        now = flat.length();
        if (now > CRUISE * boost) flat = flat.scale(onGround() ? 0.972 : 0.99);
        else if (wish.lengthSqr() < 0.01) flat = flat.scale(0.96);
        double up = velocity.y - 0.06;
        if (onGround() && up < 0) up = -0.06;
        if (dash && dashWait == 0) {
            Vec3 way = wish.lengthSqr() > 0.1 ? wish.normalize() : look;
            flat = way.scale(Math.max(DASH * boost, now));
            if (onGround()) up = 0.12;
            dashWait = 24;
            playSound(SoundEvents.TRIDENT_RIPTIDE_1, 0.5F, 1.8F);
        }
        velocity = new Vec3(flat.x, up, flat.z);
        move(MoverType.SELF, velocity);
        if (verticalCollision) velocity = new Vec3(velocity.x, 0, velocity.z);
        if (latch(look)) return;
        if (horizontalCollision) {                       // a cog bounces off a wall
            Vec3 went = position().subtract(xo, yo, zo);
            double x = Math.abs(went.x) < Math.abs(velocity.x) * 0.5 ? -velocity.x * 0.5 : velocity.x;
            double z = Math.abs(went.z) < Math.abs(velocity.z) * 0.5 ? -velocity.z * 0.5 : velocity.z;
            velocity = new Vec3(x, velocity.y, z);
        }
    }

    /** Teeth into the rail: at the height it is at, or one block up. */
    private boolean latch(Vec3 look) {
        if (noLatch > 0) return false;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            double towards = velocity.x * d.getStepX() + velocity.z * d.getStepZ();
            if (towards < 0.02) continue;
            for (int dy = 0; dy <= 1; dy++) {
                BlockPos pos = BlockPos.containing(getX() + d.getStepX() * 0.95, getY() + 0.3 + dy, getZ() + d.getStepZ() * 0.95);
                RailNode node = new RailNode(pos, d.getOpposite(), true);
                if (!RailPath.valid(level(), node)) continue;
                Vec3 way = new Vec3(velocity.x - towards * d.getStepX(), 0, velocity.z - towards * d.getStepZ());
                if (way.length() < 0.08) way = look;
                Direction h = node.heading();
                if (way.x * h.getStepX() + way.z * h.getStepZ() < 0) node = node.turned();
                if (!rail.attach(level(), node) && !rail.attach(level(), node.turned())) continue;
                onRail = true;
                railSpeed = Mth.clamp(velocity.horizontalDistance() * 0.9, 0.25, RAIL_TOP_SPEED);
                settle = position().subtract(rail.position().add(rail.out().scale(FROM_RAIL)).add(0, ABOVE_RAIL_BASE - 0.5, 0));
                velocity = rail.along().scale(railSpeed);
                playSound(SoundEvents.CHAIN_PLACE, 1.0F, 1.3F);
                return true;
            }
        }
        return false;
    }

    /** What the rider's game says. Believed as long as it is possible. */
    public void fromRider(ServerPlayer rider, Net.Ride ride) {
        Vec3 to = ride.position();
        boolean sane = Double.isFinite(to.x + to.y + to.z + ride.velocity().lengthSqr()) && to.distanceToSqr(position()) < 36 && ride.velocity().length() < 4;
        if (!sane) {
            Net.knock(rider, this, Vec3.ZERO, true);
            return;
        }
        double went = to.distanceTo(position());
        Vec3 v = ride.velocity();
        // speed is what damage goes by, so it has to have been travelled (with room for uneven packets)
        velocity = v.length() > went * 2 + 0.3 ? v.normalize().scale(went * 2 + 0.3) : v;
        onRail = ride.rail();
        setPos(to);
        setDeltaMovement(velocity);
    }

    // ------------------------------------------------------------------ ramming

    /** Damage for running into something: nothing at a crawl, 8 at cruising speed, 28 in a full dash. */
    public static float ramDamage(double speed) {
        return speed < 0.2 ? 0 : (float) (28 * Math.pow(speed, 1.45));
    }

    private void hits(Entity rider) {
        if (ramWait > 0) ramWait--;
        double speed = speed();
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.35, 0.6, 0.35), e -> e != rider && e.isAlive() && !(e instanceof PhasedBoss))) {
            if (!(e instanceof Enemy) && !(e instanceof Mob m && m.getTarget() == rider)) continue;
            float damage = ramDamage(speed);
            if (damage <= 0) continue;
            DamageSource source = rider instanceof Player p ? damageSources().playerAttack(p) : damageSources().mobAttack((LivingEntity) rider);
            if (e.hurt(source, damage)) {
                Vec3 away = e.position().subtract(position()).multiply(1, 0, 1).normalize().scale(speed);
                e.push(away.x, 0.25 + speed * 0.2, away.z);
                level().playSound(null, blockPosition(), SoundEvents.ANVIL_LAND, getSoundSource(), 0.35F, 1.7F);
            }
        }
        if (ramWait == 0 && rider instanceof LivingEntity living) {
            for (PhasedBoss boss : level().getEntitiesOfClass(PhasedBoss.class, getBoundingBox().inflate(32))) {
                if (!boss.woundable()) {
                    if (ram(boss, living)) break;
                } else if (ramDamage(speed) > 0 && boss.touches(getBoundingBox().inflate(0.35))) {       // ordinary health: an ordinary hit
                    boss.hurt(rider instanceof Player p ? damageSources().playerAttack(p) : damageSources().mobAttack(living), ramDamage(speed));
                    ramWait = 10;
                    break;
                }
            }
        }
    }

    /** Runs into a boss if it is touching one. True if it did. */
    public boolean ram(PhasedBoss boss, LivingEntity rider) {
        if (ramWait > 0) return false;
        RamResult result = boss.rammedBy(this, rider);
        if (result == RamResult.MISS) return false;
        ramWait = 12;
        Vec3 away = position().subtract(boss.position()).multiply(1, 0, 1).normalize();
        knock(away.scale(result == RamResult.HIT ? 0.8 : 0.55).add(0, 0.35, 0));
        return true;
    }

    private void effects(ServerLevel level) {
        double speed = speed();
        if (onRail) {
            if (tickCount % Math.max(2, 7 - (int) (speed * 5)) == 0) level.playSound(null, blockPosition(), SoundEvents.CHAIN_STEP, getSoundSource(), 0.5F, 0.8F + (float) speed);
            if (speed > 0.5) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 0.2, getZ(), 1, 0.3, 0.05, 0.3, 0.1);
        } else if (onGround() || speed > 0.05) {
            if (speed > 0.3 && tickCount % 2 == 0) level.sendParticles(ParticleTypes.WHITE_ASH, getX(), getY() + 0.1, getZ(), 4, 0.4, 0.05, 0.4, 0.02);
            if (tickCount % 8 == 0) level.playSound(null, blockPosition(), SoundEvents.MINECART_INSIDE, getSoundSource(), 0.12F, 1.6F);
        }
    }

    // ------------------------------------------------------------------ riding

    private void giveBack(Entity to) {
        if (isRemoved()) return;
        if (!keepItem) {
            ItemStack stack = new ItemStack(ForlornFossil.GEAR_TOP_ITEM.get());
            if (!(to instanceof Player p) || !p.isAlive() || !p.getInventory().add(stack)) spawnAtLocation(stack);
        }
        discard();
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!level().isClientSide && getPassengers().isEmpty()) giveBack(passenger);
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        return new Vec3(getX(), getY() + 0.1, getZ());
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    public double getPassengersRidingOffset() {
        return 0.42 + 0.35;                               // players sit 0.35 below where they are put
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (isVehicle() || player.isSecondaryUseActive()) return InteractionResult.PASS;
        if (!level().isClientSide) player.startRiding(this);
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide && !isVehicle() && !isRemoved()) giveBack(source.getEntity());
        return !isVehicle();
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected float getBlockSpeedFactor() {
        return 1.0F;                                      // skims over bone dust, soul sand and the like
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
        if (drivenHere()) return;
        toX = x;
        toY = y;
        toZ = z;
        toSteps = 3;
    }

    @Override
    public void lerpMotion(double x, double y, double z) {
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(SPEED, 0F);
        entityData.define(RAIL, false);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        keepItem = tag.getBoolean("KeepItem");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putBoolean("KeepItem", keepItem);
    }
}
