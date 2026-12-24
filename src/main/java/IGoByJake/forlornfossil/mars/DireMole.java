package IGoByJake.forlornfossil.mars;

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
import IGoByJake.forlornfossil.entity.Mote;
import IGoByJake.forlornfossil.entity.Pack;
import IGoByJake.forlornfossil.entity.Ray;
import IGoByJake.forlornfossil.entity.Scent;
import IGoByJake.forlornfossil.entity.Shot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.VanillaGameEvent;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * The dire mole: what the underzealots pray to. It stands in the ground to its waist, goes through it as others go through
 * water, and has no eyes in its face.
 * <p>
 * It feels footsteps, and its hands go where it last felt some: sneak, or stand still, and it digs in the wrong place. Not for
 * long: then it smells for you. What you smell of lies where you trod, and runs from there to the star of its nose; the star
 * stands open round the one eye it has, and from then on it is no longer an animal that digs. That lasts until someone strikes
 * the eye: that puts it on its hands, and it has to do without for a good while.
 */
public class DireMole extends Quarry {
    public static final double ARENA = 20;
    /** Ticks it remembers where it felt something. */
    private static final int REMEMBERS = 90;
    private static final int HEAD = 0, CHEST = 1, BELLY = 2, HAND = 3, NOSE = 5;
    /** Ticks it cannot smell after a blow to the eye, and how hard that has to be, in one or in several. */
    private static final int NUMB = 480;
    /** How high over the altar the dark gathers when it is called. */
    private static final double DARK = 11.5;
    private static final float SORE = 7;
    private static final EntityDataAccessor<Boolean> SCENTED = SynchedEntityData.defineId(DireMole.class, EntityDataSerializers.BOOLEAN);

    public final MoleBody body = new MoleBody();
    private final MoleBody.Frame frame = new MoleBody.Frame();
    @Nullable
    private Vec3 trace;
    private int tracedAt = -9999, moves, numbAt = -9999, called = -9999, storm;
    /** Whom everything looks at from the roof just now; see client/Spy. */
    private static final EntityDataAccessor<Integer> SPIED = SynchedEntityData.defineId(DireMole.class, EntityDataSerializers.INT);

    /** Whom it has in its hands; -1 = nobody. */
    private static final EntityDataAccessor<Integer> CAUGHT = SynchedEntityData.defineId(DireMole.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<org.joml.Vector3f> ROOF = SynchedEntityData.defineId(DireMole.class, EntityDataSerializers.VECTOR3);

    /** Where somebody trod, and when. */
    private record Trod(Vec3 at, int when, int colour) { }

    private final java.util.ArrayDeque<Trod> trail = new java.util.ArrayDeque<>();
    private float sore;
    /** Those who have come up to pray to it. */
    private final List<Mob> flock = new ArrayList<>();
    /** The one it has the scent of. */
    @Nullable
    private LivingEntity marked;
    private String special = "";

    public DireMole(EntityType<? extends DireMole> type, Level level) {
        super(type, level, 0xEE7C84);
        barColour(BossEvent.BossBarColor.PINK);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    @Nullable
    protected BossMove<?> makesRoom() {
        return under() || peaceful() ? null : cuff;
    }

    public static AttributeSupplier.Builder attributes() {
        return PhasedBoss.attributes().add(Attributes.MAX_HEALTH, 400).add(Attributes.ARMOR, 4);
    }

    // ------------------------------------------------------------------ what it knows

    /** Every step and blow the game itself tells of comes to it through the ground. */
    public static void trodden(VanillaGameEvent event) {
        if (event.getLevel().isClientSide) return;
        Entity by = event.getCause();
        if (by == null || by.isSpectator() || by instanceof Quarry || by instanceof Critter) return;
        Entity who = by instanceof Projectile p && p.getOwner() != null ? p.getOwner() : by;
        if (who instanceof Quarry || by instanceof Projectile) return;
        if (event.getVanillaEvent() == GameEvent.STEP && by.isDiscrete()) return;
        for (DireMole m : event.getLevel().getEntitiesOfClass(DireMole.class, by.getBoundingBox().inflate(44))) m.feels(event.getEventPosition(), who);
    }

    /** Something trod there. With several people about it keeps to the one it is after, unless that one has gone quiet. */
    public void feels(Vec3 at, @Nullable Entity who) {
        if (asleep() || dying() || at.subtract(middle()).horizontalDistance() > ARENA + 6) return;
        if (who != null && !lost() && who != nearest()) return;
        trace = at;
        tracedAt = tickCount;
    }

    /** Nothing has moved for so long that it has no idea. */
    public boolean lost() {
        return trace == null || tickCount - tracedAt > REMEMBERS;
    }

    /** Where it felt someone last. Never where they are. */
    @Override
    public Vec3 prey() {
        if (scented() && marked != null) return quarry();
        return trace == null ? middle() : trace;
    }

    /** The one it has smelled, wherever they have got to; if they are gone, where they were. */
    private Vec3 quarry() {
        if (marked != null && marked.isAlive() && challengers().contains(marked)) {
            trace = marked.position();
            tracedAt = tickCount;
        }
        return trace == null ? middle() : trace;
    }

    /** It has someone's scent, and the eye in the star is open. The same on both sides. */
    public boolean scented() {
        return entityData.get(SCENTED);
    }

    /** Can it smell at all just now? */
    public boolean numb() {
        return tickCount - numbAt < NUMB;
    }

    /** The thread is broken. */
    private void lose(boolean hurt) {
        parts(false);
        if (scented() && marked != null) darts(new Mote(Scent.of(marked), 3.2F, 16), body.now.nose(), 40, 0.5, 0.7);
        entityData.set(SPIED, -1);
        trail.clear();
        entityData.set(SCENTED, false);
        marked = null;
        sore = 0;
        if (hurt) numbAt = tickCount;
    }

    /** Does the dark hang over the room? Once it has been called it stays, until the eye is struck. */
    private boolean cloud;

    public boolean clouded() {
        return cloud;
    }

    private void parts(boolean comes) {
        if (cloud == comes || !(level() instanceof ServerLevel l)) return;
        cloud = comes;
        Vec3 o = middle().add(0, DARK, 0);
        l.playSound(null, o.x, o.y, o.z, comes ? Pack.sound("alexscaves:dark_cloud_appear", SoundEvents.WITHER_SPAWN) : Pack.sound("alexscaves:dark_cloud_disappear", SoundEvents.WITHER_HURT), getSoundSource(), 4F, 0.8F);
        burst(new Mote(comes ? 0x0A0608 : 0x9C1108, 5F, 24), o, 90, 2.6, comes ? 0.05 : 0.4);
        storm = 0;
    }

    private void looms() {
        if (!cloud || !(level() instanceof ServerLevel l)) return;
        Vec3 o = middle().add(0, DARK, 0);
        for (int i = 0; i < 9; i++) {
            double a = random.nextDouble() * 6.283, d = 4.6 * Math.sqrt(random.nextDouble());
            l.sendParticles(new Mote(random.nextInt(9) == 0 ? 0x4A0806 : 0x0A0608, 6F, 22), o.x + Math.cos(a) * d, o.y + random.nextGaussian() * 0.5, o.z + Math.sin(a) * d, 0, -Math.sin(a) * 0.12, 0, Math.cos(a) * 0.12, 1);
        }
        if (tickCount % 3 == 0) burst(ParticleTypes.LARGE_SMOKE, o, 5, 2.2, 0.02);
        if (tickCount % 70 == 0) {
            var eye = Pack.particle("alexscaves:void_being_eye", ParticleTypes.SMOKE);
            if (eye != ParticleTypes.SMOKE) for (int i = 0; i < 5; i++) l.sendParticles(eye, o.x, o.y, o.z, 0, Math.cos(i * 1.257) * 2.6, Math.sin(i * 1.257) * 1.6, 0, 1);
            l.playSound(null, o.x, o.y, o.z, Pack.sound("alexscaves:beholder_idle", SoundEvents.WARDEN_HEARTBEAT), getSoundSource(), 3F, 0.6F);
        }
    }

    /** Did this land on the eye? Only when that is open. */
    private boolean blinds(DamageSource source) {
        return scented() && body.now.head != null && (struck() == NOSE || meets(source, body.now.nose(), 0.8));
    }

    @Nullable
    public LivingEntity marked() {
        return marked;
    }

    /** The id of whoever sees themselves from the roof just now; -1 = nobody. The same on both sides. */
    public int spied() {
        return entityData.get(SPIED);
    }

    /** Just under the eye that hangs in the middle of the roof. */
    public Vec3 eyeInRoof() {
        return new Vec3(entityData.get(ROOF));
    }

    /** Leaves a footprint of scent for this one, if they have moved since the last. */
    private void treads(LivingEntity e) {
        for (var it = trail.descendingIterator(); it.hasNext(); ) {
            Trod t = it.next();
            if (t.colour != Scent.of(e)) continue;
            if (t.at.distanceTo(e.position()) < 0.9 && tickCount - t.when < 12) return;
            break;
        }
        trail.add(new Trod(floor(e.position()), tickCount, Scent.of(e)));
    }

    private void flows() {
        if (trail.isEmpty() || !(level() instanceof ServerLevel l)) return;
        Vec3 nose = under() ? position().add(0, 0.8, 0) : body.now.nose();
        trail.removeIf(t -> tickCount - t.when >= Scent.LIES + Scent.FLOWS);
        for (Trod t : trail) Scent.drifts(l, t.at, tickCount - t.when, nose, t.colour);
    }

    // ------------------------------------------------------------------ body

    @Override
    protected BossPart[] createParts() {
        return new BossPart[]{new BossPart(this, 2.3F, 1.7F), new BossPart(this, 3.2F, 1.9F), new BossPart(this, 3.5F, 1.8F), new BossPart(this, 1.5F, 1.3F), new BossPart(this, 1.5F, 1.3F), new BossPart(this, 1.3F, 1.3F)};
    }

    @Override
    protected void placeParts(BossPart[] parts) {
        if (body.now.head == null) return;
        parts[HEAD].middle(body.now.head);
        parts[CHEST].middle(body.now.chest.add(body.now.chestUp.scale(0.5)));
        parts[BELLY].middle(body.now.waist.add(body.now.waistUp.scale(0.7)));
        for (int i = 0; i < 2; i++) parts[HAND + i].middle(body.now.blade(i));
        parts[NOSE].middle(body.now.nose());
    }

    @Override
    protected void live(String move, int stage, double t, double n) {
        MoleBody.pose(body, move, stage, t, n, asleep(), scented(), side(), tickCount);
        body.tick(position(), getYRot(), asleep() ? 0 : Mth.wrapDegrees(yHeadRot - getYRot()), this::ground);
        for (int i = 0; i < 2; i++) if ((body.dug >> i & 1) != 0) foot(i, body.now.blade(i), 0.6);
        if (caught() >= 0 && doing("grab") && level().getEntity(caught()) instanceof LivingEntity e) carries(e, body.now.hand[0].add(body.now.hand[1]).scale(0.5).add(body.now.chestWay.scale(0.75)));
    }

    @Override
    protected SoundEvent footfall() {
        return SoundEvents.ROOTED_DIRT_BREAK;
    }

    /** The more it has been hurt, the more eyes open in its fur. */
    @Override
    public String skin() {
        return asleep() || phaseIndex() == 0 ? "" : "_" + Math.min(2, phaseIndex());
    }

    /** Nothing of it is out of the ground. The same on both sides. */
    public boolean under() {
        return !asleep() && body.ready() && body.now.rise < 0.3;
    }

    @Override
    public boolean isPickable() {
        return super.isPickable() && !under();
    }

    @Override
    public void draw(float partial, float age, Pieces.Sink out) {
        if (!body.ready()) return;
        frame.between(body.before, body.now, partial);
        MoleBody.place(frame, age, 0.6, out);
    }

    @Override
    protected double arena() {
        return ARENA;
    }

    @Override
    protected double wakesAt() {
        return 10;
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
    protected int turnWeight() {
        return 8;
    }

    /** It is in the ground, not on it: nothing holds it up and nothing stops it. */
    @Override
    public void tick() {
        noPhysics = true;
        setNoGravity(true);
        super.tick();
        if (doing("maelstrom") && stage() == BossMove.Stage.ACTIVE && stageTicks() < 88) tugs(e -> {
            Vec3 d = position().subtract(e.position()).multiply(1, 0, 1);
            double far = d.length();
            if (far > 19 || far < 2.4) return null;
            d = d.scale(1 / far);
            return d.scale(e.onGround() ? 0.05 : 0.028).add(new Vec3(-d.z, 0, d.x).scale(0.014));
        });
        if (!level().isClientSide && !isRemoved() && home != null && Math.abs(getY() - middle().y) > 0.01) setPos(getX(), middle().y, getZ());
    }

    @Override
    protected void settled() {
        trace = null;
        lose(false);
        numbAt = called = -9999;
        special = "";
        moves = 0;
        parts(false);
    }

    @Override
    protected void customServerAiStep() {
        Vec3 was = position();
        super.customServerAiStep();
        if (asleep() || isRemoved()) return;
        if (scented()) {
            if (marked == null || !marked.isAlive() || !challengers().contains(marked)) lose(false);
            else if (!doing("scent")) {
                treads(marked);
                if (tickCount % 90 == 0) say(Pack.sound("alexscaves:beholder_idle", SoundEvents.SNIFFER_SNIFFING), 2F, 0.8F);
                storms();
            }
        }
        if (spied() >= 0 && !doing("bore") && !doing("grab")) entityData.set(SPIED, -1);
        flows();
        looms();
        haunts();
        flock.removeIf(m -> !m.isAlive());
        Vec3 v = getDeltaMovement();
        setDeltaMovement(v.x, 0, v.z);
        if (v.horizontalDistance() < 0.07 || tickCount % 3 != 0) return;
        // it leaves the ground turned over behind it
        spreads(was.subtract(forward().scale(under() ? 0.6 : 1.6)), under() ? 1.1 : 1.7, Blocks.COARSE_DIRT.defaultBlockState(), 160);
        burst(soil(), position().add(0, 0.2, 0), 5, under() ? 0.7 : 1.5, 0.1);
        if (tickCount % 12 == 0) say(SoundEvents.ROOTED_DIRT_STEP, 2.4F, 0.5F);
    }

    // ------------------------------------------------------------------ the fight

    @Override
    protected List<BossPhase<?>> createPhases() {
        leads("cuff", "hurl", "pepper", "sink");
        leads("rake", "slam", "toss");
        leads("grab", "wisps", "trail");
        leads("maelstrom", "clap", "wisps");
        leads("wisps", "bore");
        leads("slam", "rake", "clap");
        return List.of(new Act<>(this, "topsoil", 0.8, this::choose, this::range, () -> { }), new Act<>(this, "clay", 0.55, this::choose, this::range, () -> startMove(rite)),
                new Act<>(this, "bedrock", -1, this::choose, this::range, () -> startMove(rite)));
    }

    /** Between blows it comes round through the ground at a little distance, pulling itself along. */
    private void range() {
        prowl(prey(), 6.5, 0.16 + 0.03 * phaseIndex(), 6);
    }

    private BossMove<?> choose() {
        int act = phaseIndex();
        boolean has = scented();
        if (!has && !numb() && (lost() || moves >= 2)) {
            moves = 0;
            return smell;
        }
        moves++;
        Vec3 at = prey();
        double far = at.subtract(position()).horizontalDistance();
        LivingEntity e = nearest();
        boolean up = e != null && e.getY() > middle().y + 1.3;         // off the ground, as people are here: it has something for that
        if (flock.size() < 2 && tickCount - called > 420 - 60 * act) return call;
        if (has) {
            may(wisps, 7);
            may(maelstrom, 6);
            may(burn, trail.size() > 6 ? 7 : 2);
            may(bore, 5);
            may(warrens, act > 0 ? 4 : 0);
            may(rite, act > 0 && !cloud ? 4 : 0);
            may(rake, 3);
            may(hurl, 3);
            may(pepper, 2);
            may(sink, 2);
            may(clap, up && far < 7 ? 8 : 0);
            may(slam, 4);
            return pick();
        }
        may(rake, far < 6.5 ? 7 : 1);
        may(slam, far < 9 ? 6 : 1);
        may(toss, far < 5 ? 4 : 0);
        may(clap, up && far < 7 ? 12 : far < 5 ? 2 : 0);
        may(hurl, far > 5 ? 7 : 2);
        may(pepper, far > 3.5 ? 6 : 1);
        may(sink, far > 9 ? 7 : 2 + act);
        return pick();
    }

    public boolean open() {
        return doing("stunned") && stage() != BossMove.Stage.RECOVER;
    }

    @Override
    protected float suffers(DamageSource source, float amount, @Nullable Vec3 from) {
        if (doing("wake") || under()) return 0;
        if (source.getEntity() != null) {                          // that it felt, wherever it came from
            trace = source.getEntity().position();
            tracedAt = tickCount;
        }
        if (blinds(source)) {
            sore += amount;
            if (sore >= SORE) say(Pack.sound("alexscaves:forsaken_screech", SoundEvents.SNIFFER_DEATH), 3F, 0.9F);
            burst(new Mote(0xE81C0C, 2.6F, 10), body.now.nose(), 14, 0.3, 0.25);
            say(SoundEvents.SLIME_BLOCK_BREAK, 2F, 0.7F);
            if (sore >= SORE) {
                lose(true);
                if (!open()) startMove(stunned);
            }
            return amount * 1.5F;
        }
        double soft = open() ? 1.6 : doing("erupt") && stage() == BossMove.Stage.RECOVER ? 1.3 : 1;
        return (float) (amount * soft * (struck() == HAND || struck() == HAND + 1 ? 0.8 : struck() == HEAD ? 1.15 : 1));
    }

    @Override
    protected void wounded(DamageSource source, float amount) {
        if (tickCount % 4 == 0) say(SoundEvents.SNIFFER_HURT, 2F, 0.6F);
    }

    private void spray(Vec3 at, int count, double wide, double speed) {
        burst(soil(), at, count, wide, speed);
        burst(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, Blocks.COARSE_DIRT.defaultBlockState()), at, count, wide, speed);
    }

    /** Hurts everyone round this spot and throws them outward. */
    private void lands(Vec3 spot, double wide, float damage, double push, double up) {
        for (LivingEntity e : challengers()) {
            Vec3 d = e.position().subtract(spot);
            if (d.horizontalDistance() < wide && Math.abs(d.y) < 2.6) strike(e, damage, (d.horizontalDistance() < 0.1 ? forward() : d.multiply(1, 0, 1).normalize()).scale(push).add(0, up, 0));
        }
    }

    /** A boulder out of the floor, flat and fast. Where it lands it bursts, the ground jumps, and the pieces go on. */
    private void boulder(Vec3 from, Vec3 to, double speed) {
        Vec3 spot = floor(inside(to, 0.5)), way = spot.subtract(from).multiply(1, 0, 1).normalize();
        Field.warn(this, spot, 2.3, (int) Math.max(8, spot.subtract(from).horizontalDistance() / speed) + 1);
        Shot.fire(this, Shot.Kind.CLOD, from, Shot.lob(Shot.Kind.CLOD, from, spot, speed), 10).big(1.9F).lands((s, on) -> {
            spray(spot.add(0, 0.6, 0), 60, 1, 0.35);
            level().playSound(null, spot.x, spot.y, spot.z, SoundEvents.GENERIC_EXPLODE, getSoundSource(), 1.8F, 0.9F);
            lands(spot, 2.5, 11, 1.0, 0.5);
            Field.ripple(this, spot, 6, 13, glow, 5);
            for (int i = -1; i <= 1; i += 2) Shot.fire(this, Shot.Kind.CLOD, spot.add(0, 0.8, 0), way.yRot(i * 0.6F).scale(0.5).add(0, 0.38, 0), 5).big(0.75F).bounces(1);
        });
    }

    private final LairMove<DireMole> wake = new LairMove<>(this, "wake", 28, 24, 26, 14) {
        @Override
        public void windup(int t) {
            if (t % 7 == 0) boss.say(SoundEvents.SNIFFER_SNIFFING, 3F, 0.6F);
            if (t > 14) boss.spray(boss.position(), 6, 1.2, 0.15);
        }

        @Override
        public void active(int t) {
            if (t != 2) return;
            boss.say(SoundEvents.RAVAGER_ROAR, 4F, 1.25F);
            boss.say(SoundEvents.GENERIC_EXPLODE, 2F, 0.7F);
            boss.spray(boss.position().add(0, 1, 0), 120, 1.8, 0.4);
            boss.shake(true);
            LivingEntity e = boss.nearest();
            if (e != null) boss.feels(e.position(), e);
        }

        @Override
        public void recover(int t) {
            boss.turnTo(prey(), 6);
            moves = 1;                                             // it does not take long to go after your scent
        }
    };

    // ---- by feel

    /** One spade, flat across the front, and then the other one back. */
    private final LairMove<DireMole> rake = new LairMove<>(this, "rake", 14, 11, 7, 5) {
        private int swings;
        private boolean again;

        @Override
        public void start() {
            super.start();
            if (!again) {
                swings = boss.phaseIndex() > 0 ? 3 : 2;
                boss.side(boss.random.nextBoolean() ? 1 : -1);
            }
            again = false;
        }

        @Override
        public void windup(int t) {
            if (t < 6) {
                boss.turnTo(prey(), 10);
                if (far() > 4) boss.dash(boss.forward().scale(Math.min(0.5, (far() - 4) * 0.2)));
            }
            if (t != 6) return;
            Vec3 way = boss.forward();
            fan(boss.position(), way, 72, 5.5, 11);
            boss.say(SoundEvents.RAVAGER_AMBIENT, 2F, 1.3F);
        }

        @Override
        public void active(int t) {
            if (t == 1) boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 4F, 0.5F);
            if (t > 6 || t < 1) return;
            Vec3 left = Gait.left(boss.getYRot());
            boss.spray(boss.floor(boss.body.now.blade(boss.side() > 0 ? 0 : 1)).add(0, 0.2, 0), 8, 0.5, 0.2);
            if (t == 3) for (LivingEntity e : near(boss.position().add(0, 1, 0), 5.5, 0.35)) boss.strike(e, 9, left.scale(-boss.side() * 1.3).add(boss.forward().scale(0.35)).add(0, 0.35, 0));
        }

        @Override
        public void recover(int t) {
            if (t != 4 || --swings <= 0) return;
            boss.side(-boss.side());
            again = true;
            boss.startMove(rake);
        }
    }.suits(0, 7, 0, 100);

    /** Both spades down in front of it, and the ground jumps. They are stuck for a moment. */
    private final LairMove<DireMole> slam = new LairMove<>(this, "slam", 20, 8, 14, 6) {
        private Vec3 at = Vec3.ZERO;

        @Override
        public void windup(int t) {
            if (t < 8) {
                boss.turnTo(prey(), 9);
                if (far() > 3.8) boss.dash(boss.forward().scale(Math.min(0.42, (far() - 3.8) * 0.16)));
                else if (far() < 2.4) boss.dash(boss.forward().scale(-0.22));
            }
            if (t == 8) {
                at = boss.floor(boss.position().add(boss.forward().scale(4.2)));
                warn(at, 2.7, 17);
                boss.say(SoundEvents.RAVAGER_AMBIENT, 3F, 0.7F);
            }
        }

        @Override
        public void active(int t) {
            if (t != 3) return;
            boss.spray(at.add(0, 0.4, 0), 70, 1.3, 0.35);
            boss.quake(at, 13 + boss.phaseIndex() * 3, 6);
            hit(at(at.add(0, 0.8, 0), 2.8), 12, 1.3, 0.55);
        }
    }.suits(0, 9.5, 0, 80);

    /** Right up against it: in under your feet with both, and over its shoulder. */
    private final LairMove<DireMole> toss = new LairMove<>(this, "toss", 14, 12, 8, 6) {
        private Vec3 at = Vec3.ZERO;

        @Override
        public void windup(int t) {
            if (t < 5) boss.turnTo(prey(), 11);
            if (t == 5) {
                boss.side(boss.random.nextBoolean() ? 1 : -1);
                at = boss.floor(boss.position().add(boss.forward().scale(3)));
                warn(at, 2.2, 13);
            }
            if (t > 5) boss.spray(at, 4, 0.8, 0.1);
        }

        @Override
        public void active(int t) {
            if (t == 1) boss.say(SoundEvents.SHOVEL_FLATTEN, 4F, 0.6F);
            if (t != 3) return;
            boss.spray(at.add(0, 0.6, 0), 60, 0.9, 0.45);
            for (LivingEntity e : at(at.add(0, 0.8, 0), 2.4)) boss.strike(e, 7, boss.forward().scale(-0.45).add(0, 1.15, 0));
        }
    }.suits(0, 5, 0, 60);

    /** Both hands together and apart. It hurts nobody; it is alone again. */
    private final LairMove<DireMole> cuff = new LairMove<>(this, "cuff", 7, 7, 7, 2) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 10);
        }

        @Override
        public void active(int t) {
            if (t != 1) return;
            boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 4F, 0.4F);
            boss.say(SoundEvents.RAVAGER_AMBIENT, 3F, 1.3F);
            boss.spray(boss.position().add(0, 0.6, 0), 50, 2.2, 0.35);
            shove(7.5, -1, 1.7, 0.42);
        }
    };

    /** For whoever hangs in the air, and people do here: right up out of the ground, and its hands meet where they are. What it catches it throws at the floor. */
    private final LairMove<DireMole> clap = new LairMove<>(this, "clap", 15, 10, 10, 6) {
        @Override
        public void windup(int t) {
            boss.turnTo(ahead(8), 11);
            if (far() > 3.5) boss.dash(boss.forward().scale(Math.min(0.55, (far() - 3.5) * 0.2)));
            if (t == 1) boss.say(SoundEvents.RAVAGER_ROAR, 3F, 1.5F);
            Vec3 at = boss.position().add(boss.forward().scale(3)).add(0, 4, 0);
            if (t > 3) for (int i = 0; i < 6; i++) boss.burst(new Mote(0xFFFFFF, 1.6F, 5), at.add(Gait.forward(t * 20 + i * 60).scale(2.2)).add(0, (i % 3 - 1) * 1.6, 0), 1, 0, 0);
        }

        @Override
        public void active(int t) {
            if (t != 4) return;
            Vec3 at = boss.position().add(boss.forward().scale(3));
            boss.say(SoundEvents.WARDEN_ATTACK_IMPACT, 4F, 0.7F);
            boss.say(SoundEvents.ANVIL_LAND, 2F, 0.6F);
            boss.burst(ParticleTypes.SWEEP_ATTACK, at.add(0, 4, 0), 4, 0.8, 0);
            boss.flare(at.add(0, 4, 0), 24, 0.8, 0.4);
            for (LivingEntity e : boss.challengers()) {
                double up = e.getY() - boss.middle().y;
                if (e.position().subtract(at).horizontalDistance() < 3 && up > 0.9 && up < 7.5) {
                    boss.strike(e, 12, boss.forward().scale(1.1).add(0, -1.3, 0));
                    boss.say(SoundEvents.WARDEN_ATTACK_IMPACT, 4F, 1.2F);
                }
            }
        }
    };

    /** Boulders, hand over hand: one where you are, one where you are going, and so on. */
    private final LairMove<DireMole> hurl = new LairMove<>(this, "hurl", 18, MoleBody.BEAT * 5, 10, 8) {
        @Override
        public void start() {
            super.start();
            boss.side(boss.random.nextBoolean() ? 1 : -1);
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 9);
            if (t > 6) boss.spray(boss.position().add(boss.forward().scale(2.6)), 6, 1, 0.15);
            if (t % 5 == 0) boss.say(SoundEvents.SNIFFER_DIGGING, 4F, 0.8F);
        }

        @Override
        public void active(int t) {
            int q = t % MoleBody.BEAT, i = t / MoleBody.BEAT;
            boss.turnTo(prey(), 5);
            if (i >= 2 + Math.min(1, boss.phaseIndex())) {
                boss.nextStage();
                return;
            }
            if (q != 5) return;
            boss.say(SoundEvents.SHOVEL_FLATTEN, 4F, 0.5F);
            boss.say(SoundEvents.GENERIC_EXPLODE, 1.2F, 1.4F);
            Vec3 side = Gait.left(boss.getYRot()), from = boss.position().add(side.scale((i % 2 == 0 ? boss.side() : -boss.side()) * 1.4)).add(boss.forward().scale(1.8)).add(0, 3.6, 0);
            boss.boulder(from, i % 2 == 0 || lost() ? prey() : ahead(18), 0.85);
        }
    };

    /** A whole armful of the floor, thrown like shot: low and high at once, so that jumping is no answer. Being behind it is, or a long way off, or a shield. */
    private final LairMove<DireMole> pepper = new LairMove<>(this, "pepper", 18, 12, 12, 8) {
        private Vec3 way = Vec3.ZERO;

        @Override
        public void windup(int t) {
            if (t < 11) boss.turnTo(lost() ? prey() : ahead(10), 9);
            if (t == 2) boss.side(boss.random.nextBoolean() ? 1 : -1);
            if (t == 11) {
                way = boss.forward();
                for (int i = -1; i <= 1; i++) lane(boss.position().add(way.yRot(i * 0.34F).scale(3)), boss.position().add(way.yRot(i * 0.34F).scale(13)), 1.6, 10, 1.2);
            }
            if (t > 6) boss.spray(boss.position().add(boss.forward().scale(3)), 5, 0.8, 0.12);
            if (t % 6 == 5) boss.say(SoundEvents.ROOTED_DIRT_BREAK, 3F, 0.5F);
        }

        @Override
        public void active(int t) {
            if (t != 4) return;
            boss.say(SoundEvents.SHOVEL_FLATTEN, 4F, 0.5F);
            boss.say(SoundEvents.GENERIC_EXPLODE, 2F, 1.3F);
            Vec3 from = boss.position().add(way.scale(2)).add(0, 1.6, 0);
            for (int i = 0; i < 15; i++) {
                float a = (i % 5 - 2) * 0.17F + (boss.random.nextFloat() - 0.5F) * 0.08F;
                Shot.fire(boss, Shot.Kind.CLOD, from, way.yRot(a).scale(1.15 + boss.random.nextDouble() * 0.2).add(0, 0.02 + i / 5 * 0.2, 0), 6).big(0.6F + boss.random.nextFloat() * 0.35F).lives(30);
            }
            boss.spray(from, 60, 0.8, 0.5);
        }
    };

    /** Under, to where it felt you last, and up. */
    private final LairMove<DireMole> sink = new LairMove<>(this, "sink", 20, 80, 1, 0) {
        @Override
        public void windup(int t) {
            dives(t);
        }

        @Override
        public void active(int t) {
            tunnel(t, prey(), 0.36, 14);
        }

        @Override
        public void recover(int t) {
            boss.startMove(erupt);
        }
    };

    private void dives(int t) {
        if (t < 8) turnTo(prey(), 6);
        if (t == 8) say(Pack.sound("alexscaves:underzealot_dig", SoundEvents.SNIFFER_DIGGING), 4F, 0.6F);
        if (t > 9) {
            spray(position(), 14, 1.4, 0.25);
            shake(false);
        }
    }

    private int length() {
        return doing("bore") ? 108 : 78;
    }

    /** Along under the floor, a heap of earth with something in it. It cannot turn tightly down there. */
    private void tunnel(int t, Vec3 to, double speed, int least) {
        double left = run(to, speed, 8);
        if (t % 8 == 0) say(SoundEvents.SNIFFER_DIGGING, 3F, 0.5F);
        if (left < 1.3 && t > least || t >= length()) nextStage();
    }

    /** The mark shows, and then it comes. If it has met nobody it stands there with its whole belly out. */
    private final LairMove<DireMole> erupt = new LairMove<>(this, "erupt", 19, 12, 22, 6) {
        @Override
        public void windup(int t) {
            if (t == 0) warn(boss.position(), 3.1, 20);
            boss.spray(boss.position(), 8, 1.4, 0.2 + t * 0.01);
            if (t % 5 == 0) {
                boss.say(SoundEvents.ROOTED_DIRT_BREAK, 4F, 0.4F + t * 0.02F);
                boss.shake(false);
            }
        }

        @Override
        public void active(int t) {
            if (t != 1) return;
            boss.say(SoundEvents.GENERIC_EXPLODE, 3F, 0.7F);
            boss.say(SoundEvents.RAVAGER_ROAR, 3F, 1.4F);
            boss.shake(true);
            boss.spray(boss.position().add(0, 1.5, 0), 130, 1.6, 0.5);
            for (LivingEntity e : near(boss.position().add(0, 1, 0), 3.2, -1)) boss.strike(e, 13, away(e, 0.45, 1.05));
            Field.ripple(boss, boss.floor(boss.position()), 11, 24, glow, 5);
            int n = 3 + boss.phaseIndex();
            double a = boss.random.nextDouble() * 6.28;
            for (int i = 0; i < n; i++) Shot.fire(boss, Shot.Kind.CLOD, boss.position().add(0, 2.5, 0), Gait.forward(Math.toDegrees(a) + i * 360.0 / n).scale(0.42).add(0, 0.5, 0), 6).big(0.9F).bounces(1);
        }
    };

    /** For checks: whom it has in its hands. -1 = nobody. */
    public int caught() {
        return entityData.get(CAUGHT);
    }

    /**
     * The end of a hunt: both hands wide open round where you are, and shut. If you are in them you stay where you were looking from,
     * and watch it have three good bites of you before it throws you at the wall; only then are you behind your own eyes again. Enough
     * blows meanwhile, yours or a friend's, and it drops you. If you are not in them it stands there with its whole belly out.
     */
    private final LairMove<DireMole> grab = new LairMove<>(this, "grab", 16, 54, 18, 6) {
        private static final float ENOUGH_TO_LET_GO = 22;
        @Nullable
        private LivingEntity has;

        @Override
        public void start() {
            super.start();
            has = null;
            boss.side(1);
        }

        @Override
        public void windup(int t) {
            if (t < 7) boss.run(quarry(), 0.34, 9);
            if (t == 6) warn(boss.position().add(boss.forward().scale(1.4)), 2.6, 12);
            boss.spray(boss.position().add(boss.forward()), 8, 1.4, 0.2 + t * 0.01);
            if (t % 5 == 0) boss.say(SoundEvents.ROOTED_DIRT_BREAK, 4F, 0.4F + t * 0.03F);
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.say(SoundEvents.GENERIC_EXPLODE, 2.5F, 0.8F);
                boss.shake(true);
                boss.spray(boss.position().add(boss.forward().scale(1.4)).add(0, 1, 0), 90, 1.4, 0.45);
                for (LivingEntity e : near(boss.position().add(boss.forward().scale(1.4)).add(0, 1, 0), 2.6, -1)) if (has == null && boss.strike(e, 4, Vec3.ZERO)) has = e;
                if (has == null) {
                    entityData.set(SPIED, -1);
                    return;
                }
                has.stopRiding();
                boss.side(-1);
                entityData.set(CAUGHT, has.getId());
                boss.say(Pack.sound("alexscaves:beholder_enter", SoundEvents.WARDEN_ROAR), 3F, 1.2F);
            }
            if (has == null) {
                if (t > 9) boss.nextStage();
                return;
            }
            if (t < 47 && (!has.isAlive() || has.isRemoved() || boss.pain >= ENOUGH_TO_LET_GO || has.distanceTo(boss) > 12)) {
                if (boss.pain >= ENOUGH_TO_LET_GO) boss.say(SoundEvents.SNIFFER_HURT, 4F, 0.6F);
                boss.nextStage();
                return;
            }
            if (t == 12 || t == 24 || t == 36) {
                boss.strike(has, 4, Vec3.ZERO);
                boss.say(SoundEvents.GENERIC_EAT, 4F, 0.5F);
                boss.say(SoundEvents.TURTLE_EGG_CRACK, 3F, 0.5F);
                boss.burst(new Mote(0x9C1108, 2.4F, 14, Mote.DROP), has.getBoundingBox().getCenter(), 14, 0.35, 0.25);
            }
            if (t < 40) boss.turnTo(boss.middle(), 4);
            if (t == 47) entityData.set(CAUGHT, -1);
            if (t != 49) return;
            Vec3 way = boss.forward();
            boss.sends(has, boss.middle().add(way.scale(ARENA - 2)), 0.85);
            entityData.set(SPIED, -1);
            boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 5F, 0.4F);
            boss.say(SoundEvents.RAVAGER_ROAR, 3F, 1.4F);
        }

        @Override
        public void stop() {
            entityData.set(CAUGHT, -1);
            entityData.set(SPIED, -1);
            boss.side(1);
            has = null;
        }
    };

    // ---- by nose

    /** Up goes the nose. What everyone here smells of runs to it through the air, each in a colour of their own; then it is only one of them. */
    private final LairMove<DireMole> smell = new LairMove<>(this, "smell", 12, 56, 1, 0) {
        @Override
        public void start() {
            super.start();
            lose(false);
        }

        @Override
        public void windup(int t) {
            if (t == 0) boss.say(SoundEvents.SNIFFER_SCENTING, 4F, 0.7F);
        }

        @Override
        public void active(int t) {
            List<LivingEntity> all = boss.challengers();
            if (all.isEmpty()) return;
            if (t == 40 || marked == null && t > 40) {
                marked = all.get(boss.random.nextInt(all.size()));
                boss.say(SoundEvents.SNIFFER_SCENTING, 4F, 1.1F);
            }
            if (t % 10 == 0) boss.say(SoundEvents.SNIFFER_SNIFFING, 4F, 0.6F + t * 0.008F);
            for (LivingEntity e : all) if (marked == null || e == marked) treads(e);
            if (marked != null) boss.turnTo(marked.position(), 3);
            if (t == 55 && marked != null) boss.startMove(scent);
        }
    };

    /** It has you. The head comes round like a whip; the star opens in your colour, and so does the ground you stand on. */
    private final LairMove<DireMole> scent = new LairMove<>(this, "scent", 24, 1, 1, 0) {
        @Override
        public void windup(int t) {
            if (marked == null || !marked.isAlive()) {
                boss.endMove();
                return;
            }
            Vec3 at = quarry(), nose = boss.body.now.nose();
            int c = Scent.of(marked);
            boss.turnTo(at, 17);
            if (t == 3) {
                boss.entityData.set(SCENTED, true);
                sore = 0;
                boss.say(SoundEvents.RAVAGER_ROAR, 4F, 1.5F);
                boss.say(Pack.sound("alexscaves:beholder_enter", SoundEvents.WARDEN_SONIC_CHARGE), 3F, 1F);
                boss.level().playSound(null, marked.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, boss.getSoundSource(), 3F, 1.2F);
                boss.shake(false);
                boss.darts(new Mote(c, 3.4F, 14), nose, 36, 0.55, 0.5);
                boss.burst(new Mote(0xFFFFFF, 2.6F, 6), nose, 10, 0.3, 0.1);
            }
            if (t >= 3) treads(marked);
        }

        @Override
        public void active(int t) {
            LairMove<DireMole> next = switch (special) {             // each time something else to begin with
                case "bore" -> wisps;
                case "wisps" -> maelstrom;
                default -> bore;
            };
            special = next.id;
            boss.startMove(next);
        }
    };

    /** After you under the floor, wherever you go, faster than you run; when it is under you the mark comes up and it stays with that. */
    private final LairMove<DireMole> bore = new LairMove<>(this, "bore", 18, 110, 1, 0) {
        @Override
        public void windup(int t) {
            quarry();
            dives(t);
            if (t == 17 && marked != null) {
                entityData.set(ROOF, boss.middle().add(0, SunkenShrine.EYE - 0.6, 0).toVector3f());
                entityData.set(SPIED, marked.getId());
            }                    // and from now on you see yourself as something up there does
        }

        @Override
        public void active(int t) {
            tunnel(t, t % 50 < 30 ? quarry() : ahead(14), 0.4 + 0.03 * boss.phaseIndex(), 60);
            if (marked != null && t % 2 == 0) boss.burst(new Mote(Scent.of(marked), 2.4F, 12), boss.position().add(0, 0.9, 0), 2, 0.5, 0.05);
            if (t % 24 == 12) reaches(ahead(20));
        }

        @Override
        public void recover(int t) {
            boss.startMove(marked != null ? grab : erupt);
        }
    };

    /**
     * Pieces of the dark come out of the middle of the star, one after another, and each of them has your scent too: they go wide,
     * and then they come round. An arrow or a blade does for one of them. Better than running.
     */
    private final LairMove<DireMole> wisps = new LairMove<>(this, "wisps", 14, 92, 9, 5) {
        @Override
        public void windup(int t) {
            boss.turnTo(quarry(), 9);
            if (t == 2) boss.say(Pack.sound("alexscaves:beholder_enter", SoundEvents.WARDEN_SONIC_CHARGE), 4F, 0.8F);
            boss.burst(new Mote(0x0A0608, 3.4F, 10), boss.body.now.nose(), 8, 0.9, 0.02);
            boss.burst(new Mote(0xE81C0C, 2.4F, 8), boss.body.now.nose(), 3, 0.6, 0.02);
        }

        @Override
        public void active(int t) {
            boss.turnTo(quarry(), 5);
            int each = 14 - 2 * boss.phaseIndex(), i = t / each;
            if (i >= 5 + 2 * boss.phaseIndex()) {
                boss.nextStage();
                return;
            }
            if (t % each != 0) return;
            Vec3 nose = boss.body.now.nose(), way = quarry().subtract(boss.position()).multiply(1, 0, 1).normalize();
            Vec3 out = way.yRot((i % 2 == 0 ? 1 : -1) * (0.7F + 0.25F * (i % 3))).add(0, 0.5 + 0.2 * (i % 2), 0).normalize();
            Shot.fire(boss, Shot.Kind.GLOOM, nose, out.scale(0.46 + 0.05 * boss.phaseIndex()), 7).homes(marked != null ? marked : boss.nearest(), 7.5).lives(120)
                    .lands((s, on) -> boss.burst(new Mote(0x0A0608, 4F, 14), s.middle(), 16, 0.4, 0.12));
            boss.say(SoundEvents.SOUL_ESCAPE, 5F, 0.6F);
            boss.say(SoundEvents.WARDEN_SONIC_BOOM, 0.8F, 1.7F);
        }
    };

    /**
     * Draws a circle in the air, and the room begins to turn: pieces of the floor come loose and go round it, and everybody is
     * pulled in, more so whoever has left the ground. One after another the stones let go. Then all of it is thrown outward.
     */
    private final LairMove<DireMole> maelstrom = new LairMove<>(this, "maelstrom", 20, 104, 14, 6) {
        private final List<Shot> stones = new ArrayList<>();

        @Override
        public void start() {
            super.start();
            stones.clear();
        }

        private Vec3 place(int i, int t) {
            double a = i * Math.PI * 2 / 8 + t * 0.085, r = 5.6 + 0.6 * Math.sin(i * 2.1 + t * 0.05);
            return boss.position().add(Math.cos(a) * r, 0.6 + Math.min(1, t / 24.0) * (1.6 + 1.2 * Math.sin(i * 1.7 + t * 0.06)), Math.sin(a) * r);
        }

        @Override
        public void windup(int t) {
            boss.turnTo(quarry(), 6);
            if (t == 2) boss.say(Pack.sound("alexscaves:dark_cloud_appear", SoundEvents.WITHER_SPAWN), 3F, 0.7F);
            if (t % 2 == 0) boss.spray(boss.floor(place(t / 2 % 8, 0)), 10, 0.6, 0.2);
        }

        @Override
        public void active(int t) {
            boss.turnTo(quarry(), 3);
            if (t == 0) for (int i = 0; i < 8; i++) stones.add(Shot.fire(boss, Shot.Kind.CLOD, place(i, 0), Vec3.ZERO, 8).big(1.1F).waits(400).lives(500));
            for (int i = 0; i < stones.size(); i++) {
                Shot s = stones.get(i);
                if (s == null || s.isRemoved()) continue;
                Vec3 at = place(i, t);
                if (t >= 34 && t < 90 && (t - 34) % 7 == 0 && (t - 34) / 7 == i) {
                    Vec3 to = (i % 2 == 0 ? quarry() : ahead(12)).add(0, 0.9, 0), from = s.position();
                    s.discard();
                    Shot.fire(boss, Shot.Kind.CLOD, from, to.subtract(from).normalize().scale(1.15).add(0, 0.05 * to.subtract(from).horizontalDistance() / 2.3, 0), 8).big(1.1F).lands((shot, on) -> boss.spray(shot.position(), 24, 0.5, 0.3));
                    boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 3F, 0.6F);
                    stones.set(i, null);
                    continue;
                }
                s.setPos(at.x, at.y, at.z);
            }
            if (t % 14 == 0) boss.say(SoundEvents.PHANTOM_FLAP, 4F, 0.4F);
            if (t < 88) {
                for (int i = 0; i < 7; i++) {                       // everything small goes round and in as well
                    double a = boss.random.nextDouble() * 6.28, r = 4 + boss.random.nextDouble() * 12;
                    Vec3 p = boss.position().add(Math.cos(a) * r, 0.3 + boss.random.nextDouble() * 3, Math.sin(a) * r);
                    if (boss.level() instanceof ServerLevel l) l.sendParticles(new Mote(i % 3 == 0 ? 0xE81C0C : 0x1A0A0C, 2.6F, 14), p.x, p.y, p.z, 0, -Math.cos(a) * 0.3 - Math.sin(a) * 0.45, 0.04, -Math.sin(a) * 0.3 + Math.cos(a) * 0.45, 1);
                }
            }
            if (t == 84) warn(boss.position(), 6, 16);
            if (t != 100) return;
            boss.say(SoundEvents.GENERIC_EXPLODE, 4F, 0.6F);
            boss.say(SoundEvents.WARDEN_SONIC_BOOM, 3F, 0.7F);
            boss.shake(true);
            lands(boss.position(), 6.2, 9, 1.7, 0.6);
            Field.ripple(boss, boss.floor(boss.position()), 17, 30, glow, 6);
        }

        @Override
        public void stop() {
            stones.forEach(s -> {
                if (s != null) s.discard();
            });
            stones.clear();
        }
    };

    /** Everywhere you have been in the last few seconds it can still smell. It goes back over all of that, step by step, faster than you made it, and whatever comes up out of it comes up where you are in the end. */
    private final LairMove<DireMole> burn = new LairMove<>(this, "trail", 16, 90, 10, 6) {
        private final List<Vec3> steps = new ArrayList<>();
        private Vec3 last = Vec3.ZERO;

        @Override
        public void start() {
            super.start();
            steps.clear();
            for (Trod t : trail) if (steps.isEmpty() || steps.get(steps.size() - 1).distanceTo(t.at) > 0.8) steps.add(t.at);
            last = steps.isEmpty() ? quarry() : steps.get(steps.size() - 1);
        }

        @Override
        public void windup(int t) {
            boss.turnTo(quarry(), 8);
            if (t == 1) boss.say(SoundEvents.SNIFFER_SCENTING, 4F, 0.5F);
            for (Vec3 s : steps) if (boss.random.nextInt(3) == 0) boss.burst(new Mote(0x9C1108, 2.2F, 8), s.add(0, 0.1, 0), 1, 0.15, 0.02);
        }

        @Override
        public void active(int t) {
            Vec3 now = quarry();
            boss.turnTo(now, 6);
            if (now.subtract(last).horizontalDistance() > 1.1) steps.add(last = boss.floor(now));       // you are still making more of it
            if (t < 60 && t < steps.size()) barb(steps.get(t));
            else if (t < 60 && t % 6 == 0) barb(t % 12 == 0 ? now : ahead(14));
            if (t == 62) {
                Vec3 at = ahead(16);
                for (int i = 0; i < 9; i++) barb(at.add(Gait.forward(i * 40).scale(2.6)));
            }
            if (t == 74) barb(quarry());
            if (t > 80) boss.nextStage();
        }
    };

    /** Something black comes up out of the ground there, as high as a house, and goes again. */
    private void barb(Vec3 to) {
        Vec3 at = floor(inside(to, 0.3));
        Field.warn(this, at, 1.0, 11).ends(() -> {
            for (int i = 0; i <= 14; i++) {
                double p = i / 14.0;
                burst(new Mote(i % 4 == 0 ? 0x9C1108 : 0x0A0608, (float) (3.8 - 2.6 * p), 9), at.add(Math.sin(p * 5 + at.x) * 0.3 * p, p * 4.4, Math.cos(p * 5 + at.z) * 0.3 * p), 2, 0.1, 0.01);
            }
            spray(at.add(0, 0.2, 0), 10, 0.4, 0.25);
            if (random.nextInt(2) == 0) level().playSound(null, at.x, at.y, at.z, SoundEvents.WARDEN_ATTACK_IMPACT, getSoundSource(), 1.2F, 0.9F + random.nextFloat() * 0.3F);
            for (LivingEntity e : challengers()) if (e.position().subtract(at).horizontalDistance() < 1.25 && e.getY() > at.y - 1 && e.getY() < at.y + 4.4) strike(e, 7, new Vec3(0, 0.7, 0));
        });
    }

    /** While it has your scent, whatever it prays to itself is awake in the roof, and keeps reaching down for you: where you are, and then where you are going. Once it has been called down it hardly stops. */
    private void storms() {
        if (dying() || doing("rite") || ++storm < (cloud ? 38 - 6 * phaseIndex() : 84 - 10 * phaseIndex())) return;
        storm = 0;
        LivingEntity e = marked;
        if (e == null) return;
        reaches(random.nextBoolean() ? e.position() : ahead(e, 22));
        if (cloud) reaches(ahead(e, 30).add((random.nextDouble() - 0.5) * 5, 0, (random.nextDouble() - 0.5) * 5));
    }

    /** Four heaps come round you, and only the last is the mole. They all come up. */
    private final LairMove<DireMole> warrens = new LairMove<>(this, "warrens", 18, 170, 1, 0) {
        private static final int ROUND = 44, EACH = 26;
        private final List<Field> heaps = new ArrayList<>();
        private final List<Vec3> spots = new ArrayList<>();

        @Override
        public void start() {
            super.start();
            heaps.clear();
            spots.clear();
        }

        @Override
        public void windup(int t) {
            quarry();
            dives(t);
            if (t != 14) return;
            for (int i = 0; i < 3; i++) {
                heaps.add(Field.heap(boss, boss.floor(boss.position()), 1.1, 400));
                spots.add(null);
            }
        }

        private Vec3 round(int i, int t) {
            double a = i * Math.PI / 2 + t * 0.045;
            return boss.inside(quarry().add(Math.cos(a) * 7, 0, Math.sin(a) * 7), 0.5);
        }

        @Override
        public void active(int t) {
            if (t % 8 == 0) boss.say(SoundEvents.SNIFFER_DIGGING, 3F, 0.5F);
            for (int i = 0; i < 3; i++) {
                Field h = heaps.get(i);
                int own = t - ROUND - i * EACH;
                if (h.isRemoved()) continue;
                Vec3 to = own < 0 ? round(i, t) : spots.get(i) == null ? quarry() : spots.get(i), d = to.subtract(h.position()).multiply(1, 0, 1);
                double pace = own < 0 ? 0.42 : 0.55;
                if (spots.get(i) == null) h.setPos(boss.floor(h.position().add(d.length() < pace ? d : d.normalize().scale(pace))));
                if (own >= 0 && spots.get(i) == null && (d.length() < 1.2 || own >= 12)) {
                    spots.set(i, h.position());
                    Vec3 at = h.position();
                    Field.warn(boss, at, 2.3, 16).ends(() -> {
                        h.discard();
                        boss.spray(at.add(0, 1, 0), 60, 0.9, 0.45);
                        boss.level().playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE, boss.getSoundSource(), 1.6F, 1.1F);
                        for (LivingEntity e : at(at.add(0, 1, 0), 2.4)) boss.strike(e, 8, e.position().subtract(at).multiply(1, 0, 1).normalize().scale(0.4).add(0, 0.8, 0));
                        Field.ripple(boss, at, 5, 11, glow, 4);
                    });
                }
            }
            int own = t - ROUND - 3 * EACH;
            if (own < 0) boss.run(round(3, t), 0.42, 10);
            else {
                double left = boss.run(quarry(), 0.42, 9);
                if (left < 1.3 || own > 40) boss.nextStage();
            }
        }

        @Override
        public void recover(int t) {
            boss.startMove(erupt);
        }

        @Override
        public void stop() {
            heaps.forEach(Entity::discard);
        }
    };

    // ---- by those who pray to it

    /** One of them, up out of the ground and on its knees. They are the real ones, from Alex's Caves; without that mod nobody comes. */
    private void kneels(Vec3 at) {
        Mob m = Pack.creature("alexscaves:underzealot", level());
        if (m == null) return;
        CompoundTag t = m.saveWithoutId(new CompoundTag());
        t.putString("DeathLootTable", "minecraft:empty");          // nobody is to farm them here
        m.load(t);
        Vec3 d = middle().subtract(at);
        m.moveTo(at.x, at.y, at.z, (float) Gait.yawOf(d), 0);
        m.setYBodyRot(m.getYRot());
        m.setYHeadRot(m.getYRot());
        m.setHealth(Math.min(m.getHealth(), 14));
        level().addFreshEntity(m);
        flock.add(m);
        spray(at.add(0, 0.2, 0), 14, 0.4, 0.2);
    }

    /**
     * And up to fight for it. Now and then one of them comes up with something else looking out of it: faster, burning red, and
     * when its time is up, or it is killed, what was in it gets out.
     */
    private final LairMove<DireMole> call = new LairMove<>(this, "call", 14, 34, 8, 4) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 6);
            if (t == 2) boss.say(Pack.sound("alexscaves:underzealot_chant", SoundEvents.EVOKER_PREPARE_SUMMON), 4F, 0.9F);
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 4);
            int n = 2 + Math.min(2, boss.phaseIndex());
            if (t % 7 != 0 || t / 7 >= n) return;
            called = boss.tickCount;
            Vec3 at = boss.floor(boss.inside(prey().add(Gait.forward(boss.random.nextInt(360)).scale(5 + boss.random.nextDouble() * 3)), 1));
            boss.kneels(at);
            if (flock.isEmpty()) return;
            Mob m = flock.get(flock.size() - 1);
            LivingEntity e = boss.nearest();
            if (e != null) m.setTarget(e);
            Vec3 d = prey().subtract(at).multiply(1, 0, 1).normalize();
            m.setDeltaMovement(d.x * 0.3, 0.45, d.z * 0.3);
            if (t == 0) boss.possesses(m);
        }
    };

    private void possesses(Mob m) {
        m.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 400, 1, false, false));
        m.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_BOOST, 400, 1, false, false));
        possessed = m;
        possessedFor = 130;
        level().playSound(null, m.blockPosition(), Pack.sound("alexscaves:watcher_scare", SoundEvents.WITHER_AMBIENT), getSoundSource(), 3F, 1F);
    }

    @Nullable
    private Mob possessed;
    private int possessedFor;

    private void haunts() {
        if (possessed == null) return;
        Mob m = possessed;
        Vec3 at = m.position();
        burst(new Mote(0xE81C0C, 2F, 7), m.getEyePosition(), 2, 0.12, 0.01);
        burst(new Mote(0x0A0608, 3F, 12), at.add(0, 0.9, 0), 3, 0.35, 0.03);
        LivingEntity e = nearest();
        if (e != null && possessedFor % 30 == 10 && m.onGround()) {      // comes at you in leaps
            Vec3 d = ahead(e, 10).subtract(at).multiply(1, 0, 1);
            m.setDeltaMovement(d.scale(Math.min(1.1, d.length() * 0.12) / Math.max(0.1, d.length())).add(0, 0.42, 0));
        }
        if (--possessedFor > 0 && m.isAlive()) return;
        possessed = null;
        level().playSound(null, m.blockPosition(), Pack.sound("alexscaves:forsaken_screech", SoundEvents.WITHER_HURT), getSoundSource(), 3F, 1.2F);
        burst(ParticleTypes.LARGE_SMOKE, at.add(0, 0.8, 0), 30, 0.5, 0.1);
        for (int i = 0; i < 6; i++) barb(at.add(Gait.forward(i * 60).scale(2.2)));
        barb(at);
        if (m.isAlive()) m.kill();
    }

    /** Gone the way they came. */
    private void dismiss() {
        for (Mob m : flock) if (m.isAlive()) {
            spray(m.position().add(0, 0.4, 0), 20, 0.4, 0.2);
            m.discard();
        }
        flock.clear();
        possessed = null;
    }

    @Override
    protected void clear() {
        dismiss();
        super.clear();
    }

    /** Off their knees and at you. */
    private void rises() {
        LivingEntity e = nearest();
        for (Mob m : flock) if (m.isAlive()) {
            Pack.tell(m, "setPraying", boolean.class, false);
            m.setNoAi(false);
            if (e != null) m.setTarget(e);
        }
    }

    /** How long they pray, once they are all there. */
    private static final int PRAYS = 70;

    /**
     * They come up in a ring round their altar and kneel, and it stands over them and lets nobody near. Kill them all before they
     * are done and nothing comes of it. Otherwise the dark comes down over the room, and stays, until you have struck the eye; and they get
     * up off their knees, and it goes on with everything else it can do.
     */
    private final LairMove<DireMole> rite = new LairMove<>(this, "rite", 26, PRAYS, 8, 4) {
        private int came;

        @Override
        public void start() {
            super.start();
            dismiss();
            came = 0;
            if (!scented()) {                                      // they show it who has come
                List<LivingEntity> all = boss.challengers();
                if (!all.isEmpty()) {
                    marked = all.get(boss.random.nextInt(all.size()));
                    boss.entityData.set(SCENTED, true);
                    sore = 0;
                }
            }
        }

        /** Nobody stands at it while they pray: both hands, right round, and it hurts a little as well. */
        private void wards() {
            boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 4F, 0.4F);
            boss.say(SoundEvents.RAVAGER_AMBIENT, 3F, 1.3F);
            boss.spray(boss.position().add(0, 0.6, 0), 40, 2.2, 0.35);
            for (LivingEntity e : near(boss.position().add(0, 1.2, 0), 8, -1)) {
                boss.strike(e, 3, Vec3.ZERO);
                boss.shove(e, away(e, 1.7, 0.6));
            }
        }

        private Vec3 over() {
            return boss.middle().add(0, DARK, 0);
        }

        @Override
        public void windup(int t) {
            Vec3 off = boss.middle().subtract(boss.position());
            if (off.horizontalDistance() > 1) boss.dash(off.multiply(1, 0, 1).normalize().scale(Math.min(0.6, off.horizontalDistance() * 0.14)));     // to its own altar
            boss.turnTo(quarry(), 6);
            if (t == 2) boss.say(Pack.sound("alexscaves:underzealot_chant", SoundEvents.EVOKER_PREPARE_SUMMON), 4F, 0.8F);
            if (t == MoleBody.FIRST) wards();
            int n = 3 + boss.phaseIndex();
            if (t < 6 || t % 3 != 0 || (t - 6) / 3 >= n) return;
            int i = (t - 6) / 3;
            kneels(boss.floor(boss.middle().add(Gait.forward(i * 360.0 / n + 20).scale(SunkenShrine.RING))));
            came = flock.size();
        }

        @Override
        public void active(int t) {
            boss.turnTo(quarry(), 2);
            flock.removeIf(m -> !m.isAlive());
            if (came > 0 && flock.isEmpty()) {                     // nobody left to call it
                boss.say(SoundEvents.SNIFFER_HURT, 4F, 0.6F);
                boss.endMove();
                return;
            }
            for (Mob m : flock) {
                if (t == 4) {
                    m.setNoAi(true);
                    Pack.tell(m, "setPraying", boolean.class, true);
                    Pack.tell(m, "setParticlePos", BlockPos.class, BlockPos.containing(over()));
                }
                if (t > 4 && (t + m.getId()) % 5 == 0) boss.level().broadcastEntityEvent(m, (byte) 61);
            }
            boss.burst(new Mote(0x0A0608, 5F, 18), over(), 2 + t / 6, 0.4 + t * 0.03, 0.04);            // it gathers: that is how long there is
            if (t % 24 == 10) boss.say(Pack.sound("alexscaves:underzealot_chant", SoundEvents.EVOKER_CAST_SPELL), 3F, 0.8F + t * 0.005F);
            if (t % MoleBody.WARDS == MoleBody.WARDED && t < 62) wards();
            if (t != PRAYS - 2) return;
            parts(true);
            boss.shake(true);
            boss.say(SoundEvents.RAVAGER_ROAR, 4F, 0.7F);
        }

        @Override
        public void stop() {
            rises();
        }
    };

    /** Something comes down out of the dark there, and takes hold of the ground. */
    private void reaches(Vec3 to) {
        Vec3 at = floor(inside(to, 0.5)), top = middle().add(0, DARK, 0);
        Field.warn(this, at, 1.5, 22).ends(() -> {
            for (int i = 0; i <= 40; i++) {
                double p = i / 40.0;
                Vec3 q = top.lerp(at, p).add(Math.sin(p * 7) * 0.5 * (1 - p), Math.sin(Math.PI * p) * 1.6, Math.cos(p * 7) * 0.5 * (1 - p));
                burst(new Mote(i % 4 == 0 ? 0x4A0806 : 0x0A0608, (float) (3.4 - 1.8 * p), 12), q, 2, 0.12, 0.01);
            }
            burst(new Mote(0x9C1108, 2.6F, 12), at.add(0, 0.3, 0), 22, 0.7, 0.2);
            spray(at.add(0, 0.3, 0), 16, 0.6, 0.25);
            level().playSound(null, at.x, at.y, at.z, SoundEvents.WARDEN_ATTACK_IMPACT, getSoundSource(), 2F, 0.6F);
            for (LivingEntity e : challengers()) if (e.position().subtract(at).horizontalDistance() < 1.8 && e.getY() > at.y - 1) strike(e, 8, new Vec3(0, 0.45, 0));
        });
    }

    @Override
    @Nullable
    public Vec3 dizzy() {
        return body.ready() && doing("stunned") && stage() == BossMove.Stage.ACTIVE ? body.now.head.add(0, 1.7, 0) : null;
    }

    private final LairMove<DireMole> stunned = new LairMove<>(this, "stunned", 16, STUN, 22, 14) {
        @Override
        public void active(int t) {
            if (t % 30 == 0) boss.say(SoundEvents.SNIFFER_IDLE, 3F, 0.5F);
            if (boss.comesRound()) boss.nextStage();
        }

        @Override
        public void recover(int t) {
            if (t == 6) boss.say(SoundEvents.RAVAGER_ROAR, 3F, 1.2F);
            moves = 0;
            tracedAt = boss.tickCount;
        }
    };

    /** Clawing at the air for something to hold on to, and nothing there. It goes down a hole of its own digging. */
    private final LairMove<DireMole> death = new LairMove<>(this, "death", 14, 70, 34, 0) {
        @Override
        public void windup(int t) {
            if (t == 0) {
                boss.say(SoundEvents.SNIFFER_DEATH, 4F, 0.6F);
                boss.shake(true);
            }
        }

        @Override
        public void active(int t) {
            if (t % 7 == 0) {
                boss.say(SoundEvents.ROOTED_DIRT_BREAK, 4F, 0.4F);
                boss.shake(false);
            }
            if (t % 4 == 0) boss.spray(boss.position().add(0, 0.6, 0), 24, 1.8, 0.35);
            if (t % 18 == 0) boss.say(SoundEvents.RAVAGER_ROAR, 3F, 1.4F - t * 0.007F);
            boss.spreads(boss.position(), 1.5 + t * 0.055, Blocks.COARSE_DIRT.defaultBlockState(), 400);
        }

        @Override
        public void recover(int t) {
            if (t < 24) boss.spray(boss.position(), 16, 1.6, 0.2);
            if (t != 32) return;
            boss.say(SoundEvents.GENERIC_EXPLODE, 4F, 0.5F);
            boss.shake(true);
            for (int i = 0; i < 6; i++) boss.spray(boss.position().add(0, i, 0), 70, 0.7 + i * 0.12, 0.55);
            boss.flare(boss.position().add(0, 1.2, 0), 40, 0.8, 1.2);
            boss.end();
        }
    };

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(SCENTED, false);
        entityData.define(SPIED, -1);
        entityData.define(CAUGHT, -1);
        entityData.define(ROOF, new org.joml.Vector3f());
    }

    static DireMole lay(net.minecraft.world.level.ServerLevelAccessor level, BlockPos home) {
        return lay(ForlornFossil.DIRE_MOLE.get(), level, home);
    }
}
