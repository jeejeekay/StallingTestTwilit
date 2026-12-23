package IGoByJake.forlornfossil.mars;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.block.DuskBellBlock;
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
 * long: then it smells for you, and from then on it has your scent. A thread of it runs from you to the star of its nose, the
 * star stands open round the one eye it has, it knows where you are and it does the worst it can. That lasts until someone
 * strikes the eye; then it has to do without for a good while. The stone bells undo it while it smells, and while it is about
 * one of the things it needs the scent for; at any other time a bell is only a noise.
 */
public class DireMole extends Quarry {
    public static final double ARENA = 20;
    /** Ticks it remembers where it felt something, and ticks a bell takes to find its voice again. */
    private static final int REMEMBERS = 90, DULL = 900;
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
    private int tracedAt = -9999, moves, flinched, numbAt = -9999;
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
        if (scented() && marked != null) darts(new Mote(Scent.of(marked), 3.2F, 16), body.now.nose(), 40, 0.5, 0.7);
        entityData.set(SCENTED, false);
        marked = null;
        sore = 0;
        if (hurt) numbAt = tickCount;
    }

    /** Did this land on the eye? Only when that is open. */
    private boolean blinds(DamageSource source) {
        return scented() && body.now.head != null && (struck() == NOSE || meets(source, body.now.nose(), 0.8));
    }

    @Nullable
    public LivingEntity marked() {
        return marked;
    }

    /** From the first sniff until the blow: all that time a bell undoes it. */
    public boolean tender() {
        BossMove<?> m = move();
        if (m == null) return false;
        return switch (m.id) {
            case "smell", "scent", "bore", "warrens", "rite" -> true;
            case "barrage" -> stage() == BossMove.Stage.WINDUP;
            default -> false;
        };
    }

    /** A bell. */
    public void rung(BlockPos bell) {
        if (asleep() || dying() || open() || doing("wake") || !(level() instanceof ServerLevel l)) return;
        Vec3 from = Vec3.atCenterOf(bell), to = body.now.head == null ? position() : body.now.head, d = to.subtract(from);
        if (tender()) {
            for (double at = 0; at < d.length(); at += 1.6) l.sendParticles(ParticleTypes.SONIC_BOOM, from.x + d.x * at / d.length(), from.y + d.y * at / d.length(), from.z + d.z * at / d.length(), 1, 0, 0, 0, 0);
            BlockState s = l.getBlockState(bell);
            if (s.hasProperty(DuskBellBlock.DULL)) brief(bell, s.setValue(DuskBellBlock.DULL, true), DULL);
            say(SoundEvents.BELL_RESONATE, 4F, 0.7F);
            say(SoundEvents.SNIFFER_DEATH, 4F, 0.7F);
            shake(true);
            clear();
            lose(true);
            startMove(stunned);
        } else if (move() == null && tickCount - flinched > 120) {
            flinched = tickCount;
            side(d.dot(Gait.left(getYRot())) > 0 ? -1 : 1);
            startMove(hush);
        }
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
        if (!level().isClientSide && !isRemoved() && home != null && Math.abs(getY() - middle().y) > 0.01) setPos(getX(), middle().y, getZ());
    }

    @Override
    protected void settled() {
        trace = null;
        lose(false);
        numbAt = -9999;
        special = "";
        moves = 0;
    }

    @Override
    protected void customServerAiStep() {
        Vec3 was = position();
        super.customServerAiStep();
        if (asleep() || isRemoved()) return;
        if (scented()) {
            if (marked == null || !marked.isAlive() || !challengers().contains(marked)) lose(false);
            else if (!doing("scent")) {                            // the thread, for as long as it lasts
                Scent.drifts(marked, under() ? position().add(0, 0.8, 0) : body.now.nose(), tickCount, 5);
                if (tickCount % 90 == 0) say(Pack.sound("alexscaves:beholder_idle", SoundEvents.SNIFFER_SNIFFING), 2F, 0.8F);
            }
        }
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
        return List.of(new Act<>(this, "topsoil", 0.8, this::choose, this::range, () -> { }), new Act<>(this, "clay", 0.5, this::choose, this::range, () -> startMove(rite)),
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
        double far = prey().subtract(position()).horizontalDistance();
        may(rake, far < 6.5 ? 8 : 1);
        may(slam, far < 7 ? 6 : 0);
        may(toss, far < 5 ? 5 : 0);
        may(shovel, far > 5 ? 8 : 2);
        may(heave, far > 4.5 ? 6 : 1);
        may(sink, has ? 0 : far > 9 ? 7 : 1 + act);
        may(bore, has ? 8 : 0);
        may(barrage, has && far > 4 ? 6 : 0);
        may(warrens, has && act > 0 ? 7 : 0);
        may(rite, has && act > 0 ? 5 : 0);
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
            burst(new Mote(0xE81C0C, 2.6F, 10), body.now.nose(), 14, 0.3, 0.25);
            say(SoundEvents.SLIME_BLOCK_BREAK, 2F, 0.7F);
            if (sore >= SORE) {
                lose(true);
                if (!open()) startMove(recoil);
            }
            return amount * 1.5F;
        }
        double soft = open() ? 1.6 : doing("recoil") || doing("erupt") && stage() == BossMove.Stage.RECOVER ? 1.3 : 1;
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

    /** Throws a lump of earth so that it comes down there. It stays lying a while, and one can stand on it or behind it. */
    private void hurl(Vec3 from, Vec3 to, double speed, float damage, double wide) {
        Vec3 spot = floor(inside(to, 0.5));
        Field.warn(this, spot, wide, (int) Math.max(8, spot.subtract(from).horizontalDistance() / speed) + 1);
        Shot.fire(this, Shot.Kind.CLOD, from, Shot.lob(Shot.Kind.CLOD, from, spot, speed), 0).big((float) (wide / 1.5)).lands((s, on) -> {
            spray(spot.add(0, 0.4, 0), 24, wide * 0.4, 0.2);
            for (LivingEntity e : challengers()) if (e.position().subtract(spot).horizontalDistance() < wide + 0.3 && Math.abs(e.getY() - spot.y) < 2.6) strike(e, damage, e.position().subtract(spot).multiply(1, 0, 1).normalize().scale(0.5).add(0, 0.4, 0));
            lump(BlockPos.containing(spot.x, middle().y + 0.1, spot.z), 150);
            if (random.nextBoolean()) lump(BlockPos.containing(spot.x + 1, middle().y + 0.1, spot.z), 130);
        });
    }

    /** One block of earth on the floor for so many ticks, if there is room for it. */
    private void lump(BlockPos p, int ticks) {
        BlockState s = level().getBlockState(p);
        if (!s.isAir() && !s.is(Blocks.LIGHT) && !s.is(Blocks.COARSE_DIRT) || !level().getBlockState(p.below()).isCollisionShapeFullBlock(level(), p.below())) return;
        for (LivingEntity e : challengers()) if (e.getBoundingBox().intersects(new net.minecraft.world.phys.AABB(p))) return;
        brief(p, Blocks.COARSE_DIRT.defaultBlockState(), ticks);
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
        }
    };

    // ---- by feel

    /** One spade, flat across the front, and then the other one back. */
    private final LairMove<DireMole> rake = new LairMove<>(this, "rake", 15, 11, 7, 12) {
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
            for (int i = -1; i <= 1; i++) warn(boss.position().add(way.yRot(i * 0.8F).scale(3.9)), 1.55, 11 + (1 - i * boss.side()) * 2);
            boss.say(SoundEvents.RAVAGER_AMBIENT, 2F, 1.3F);
        }

        @Override
        public void active(int t) {
            if (t == 1) boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 4F, 0.5F);
            if (t > 6 || t < 1) return;
            Vec3 left = Gait.left(boss.getYRot());
            boss.spray(boss.floor(boss.body.now.blade(boss.side() > 0 ? 0 : 1)).add(0, 0.2, 0), 8, 0.5, 0.2);
            if (t == 3) for (LivingEntity e : near(boss.position().add(0, 1, 0), 5.5, 0.35)) boss.strike(e, 9, left.scale(-boss.side() * 0.85).add(boss.forward().scale(0.35)).add(0, 0.35, 0));
        }

        @Override
        public void recover(int t) {
            if (t != 4 || --swings <= 0) return;
            boss.side(-boss.side());
            again = true;
            boss.startMove(rake);
        }
    };

    /** Both spades down in front of it, and the ground jumps. They are stuck for a moment. */
    private final LairMove<DireMole> slam = new LairMove<>(this, "slam", 22, 8, 26, 12) {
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
            boss.quake(at, 9 + boss.phaseIndex() * 2, 4);
            hit(at(at.add(0, 0.8, 0), 2.8), 12, 0.6, 0.75);
        }
    };

    /** Right up against it: in under your feet with both, and over its shoulder. */
    private final LairMove<DireMole> toss = new LairMove<>(this, "toss", 15, 12, 14, 14) {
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
    };

    /** Digs in, and throws what it has dug: a fan of it, each lump somewhere else. */
    private final LairMove<DireMole> shovel = new LairMove<>(this, "shovel", 18, 14, 14, 16) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), t < 12 ? 7 : 2);
            if (t == 2) boss.side(boss.random.nextBoolean() ? 1 : -1);
            if (t > 8) boss.spray(boss.position().add(boss.forward().scale(3)), 5, 0.8, 0.12);
            if (t % 6 == 5) boss.say(SoundEvents.ROOTED_DIRT_BREAK, 3F, 0.5F);
        }

        @Override
        public void active(int t) {
            if (t != 4) return;
            boss.say(SoundEvents.SHOVEL_FLATTEN, 4F, 0.5F);
            Vec3 from = boss.position().add(boss.forward().scale(2.2)).add(0, 3.6, 0), to = prey(), way = to.subtract(boss.position()).multiply(1, 0, 1);
            double far = Math.max(5, way.length());
            way = way.normalize();
            int n = 3 + 2 * Math.min(1, boss.phaseIndex());
            for (int i = 0; i < n; i++) {                          // one at you, the others to the sides and behind, a good stride apart
                double a = (i - (n - 1) / 2.0) * Math.min(0.55, 4.4 / far);
                boss.hurl(from, boss.position().add(way.yRot((float) a).scale(far + (i % 2 == 0 ? 0 : 2.6))), 0.5, 8, 1.6);
            }
            boss.spray(from, 40, 0.8, 0.3);
        }
    };

    /** Puts its whole weight behind the floor: a bank of earth runs out from it. Jump it, or be somewhere else. */
    private final LairMove<DireMole> heave = new LairMove<>(this, "heave", 22, 46, 14, 16) {
        private final List<Vec3> ways = new ArrayList<>();
        private Vec3 from = Vec3.ZERO;
        private final java.util.Set<Entity> met = new java.util.HashSet<>();

        @Override
        public void start() {
            super.start();
            ways.clear();
            met.clear();
        }

        @Override
        public void windup(int t) {
            if (t < 9) boss.turnTo(prey(), 9);
            if (t != 9) return;
            from = boss.position();
            int n = boss.phaseIndex();
            for (int i = -n; i <= n; i++) ways.add(boss.forward().yRot(i * 0.62F));
            for (Vec3 w : ways) lane(from.add(w.scale(3)), from.add(w.scale(17)), 3, 15, 0.62);
            boss.say(SoundEvents.RAVAGER_AMBIENT, 3F, 0.6F);
        }

        @Override
        public void active(int t) {
            if (t == 2) {
                boss.say(SoundEvents.GENERIC_EXPLODE, 2F, 0.6F);
                boss.shake(false);
            }
            if (t < 2 || t % 2 != 0) return;
            double at = 3 + (t - 2) * 0.62;
            for (Vec3 w : ways) {
                Vec3 mid = from.add(w.scale(at)), l = new Vec3(-w.z, 0, w.x);
                if (mid.subtract(boss.middle()).horizontalDistance() > ARENA + 1.5) continue;
                for (double q = -1.5; q <= 1.5; q += 0.75) {
                    Vec3 p = mid.add(l.scale(q));
                    boss.lump(BlockPos.containing(p.x, boss.middle().y + 0.1, p.z), 13);
                }
                boss.spray(mid.add(0, 0.8, 0), 9, 0.9, 0.12);
                for (LivingEntity e : boss.challengers()) {
                    Vec3 d = e.position().subtract(mid);
                    if (Math.abs(d.dot(w)) < 1.1 && Math.abs(d.dot(l)) < 2.1 && e.getY() < boss.middle().y + 0.85 && met.add(e)) boss.strike(e, 9, w.scale(0.8).add(0, 0.65, 0));
                }
            }
            if (t % 6 == 0) boss.level().playSound(null, from.x + ways.get(ways.size() / 2).x * at, from.y, from.z + ways.get(ways.size() / 2).z * at, SoundEvents.ROOTED_DIRT_BREAK, boss.getSoundSource(), 4F, 0.5F);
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

    /** Along under the floor, a heap of earth with something in it. It cannot turn tightly down there. */
    private void tunnel(int t, Vec3 to, double speed, int least) {
        double left = run(to, speed, 8);
        if (t % 8 == 0) say(SoundEvents.SNIFFER_DIGGING, 3F, 0.5F);
        if (t % 3 == 0) spray(position().add(0, 0.3, 0), 5, 0.7, 0.12);
        if (left < 1.3 && t > least || t >= 78) nextStage();
    }

    /** The mark shows, and then it comes. If it has met nobody it stands there with its whole belly out. */
    private final LairMove<DireMole> erupt = new LairMove<>(this, "erupt", 19, 12, 40, 10) {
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
            int n = 4 + boss.phaseIndex();
            double a = boss.random.nextDouble() * 6.28;
            for (int i = 0; i < n; i++) boss.hurl(boss.position().add(0, 3, 0), boss.position().add(Gait.forward(Math.toDegrees(a) + i * 360.0 / n).scale(6.5 + i % 2 * 2.5)), 0.32, 6, 1.4);
        }
    };

    // ---- by nose

    /** Up goes the nose. What everyone here smells of runs to it through the air, each in a colour of their own; then it is only one of them. */
    private final LairMove<DireMole> smell = new LairMove<>(this, "smell", 14, 62, 6, 0) {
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
            for (LivingEntity e : all) if (marked == null || e == marked) Scent.drifts(e, boss.body.now.nose(), boss.tickCount, marked == null ? Math.min(9, 3 + t / 5) : 14);
            if (marked != null) boss.turnTo(marked.position(), 3);
            if (t == 61 && marked != null) boss.startMove(scent);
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
            if (t >= 3) {
                Scent.drifts(marked, nose, boss.tickCount, 8);
                double a = boss.tickCount * 0.5;
                for (int i = 0; i < 4; i++) boss.burst(new Mote(c, 2.2F, 10), at.add(Math.cos(a + i * 1.57) * 1.1, 0.1 + t * 0.07, Math.sin(a + i * 1.57) * 1.1), 1, 0.02, 0);
            }
        }

        @Override
        public void active(int t) {
            LairMove<DireMole> next = "bore".equals(special) ? barrage : bore;
            special = next.id;
            boss.startMove(next);
        }
    };

    /** After you under the floor, wherever you go, faster than you run; when it is under you the mark comes up and it stays with that. */
    private final LairMove<DireMole> bore = new LairMove<>(this, "bore", 18, 100, 1, 0) {
        @Override
        public void windup(int t) {
            quarry();
            dives(t);
        }

        @Override
        public void active(int t) {
            tunnel(t, quarry(), 0.38 + 0.03 * boss.phaseIndex(), 18);
            if (marked != null && t % 2 == 0) boss.burst(new Mote(Scent.of(marked), 2.4F, 12), boss.position().add(0, 0.7, 0), 2, 0.5, 0.05);
        }

        @Override
        public void recover(int t) {
            boss.startMove(erupt);
        }
    };

    /** Hand over hand, as fast as it can dig, and all of it at you. */
    private final LairMove<DireMole> barrage = new LairMove<>(this, "barrage", 22, MoleBody.BEAT * 10, 20, 16) {
        @Override
        public void start() {
            super.start();
            boss.side(boss.random.nextBoolean() ? 1 : -1);
        }

        @Override
        public void windup(int t) {
            boss.turnTo(quarry(), 9);
            if (t > 6) boss.spray(boss.position().add(boss.forward().scale(2.6)), 6, 1, 0.15);
            if (t % 5 == 0) boss.say(SoundEvents.SNIFFER_DIGGING, 4F, 0.8F);
        }

        @Override
        public void active(int t) {
            Vec3 at = quarry();
            boss.turnTo(at, 4);
            int q = t % MoleBody.BEAT, i = t / MoleBody.BEAT;
            if (i >= 6 + 2 * boss.phaseIndex()) {
                boss.nextStage();
                return;
            }
            if (q < 4) boss.spray(boss.position().add(boss.forward().scale(3)), 5, 0.6, 0.15);
            if (q != 5) return;
            boss.say(SoundEvents.SHOVEL_FLATTEN, 4F, 0.6F + 0.02F * i);
            Vec3 side = Gait.left(boss.getYRot()), from = boss.position().add(side.scale((i % 2 == 0 ? boss.side() : -boss.side()) * 1.4)).add(boss.forward().scale(1.8)).add(0, 3.6, 0);
            // where you are, then to one side of that, then to the other: keep going one way and you walk into it
            boss.hurl(from, at.add(side.scale(new double[]{0, 3.4, -3.4}[i % 3])), 0.62, 9, 1.9);
        }
    };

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
                        boss.lump(BlockPos.containing(at.x, boss.middle().y + 0.1, at.z), 120);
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

    /** Gone the way they came. */
    private void dismiss() {
        for (Mob m : flock) if (m.isAlive()) {
            spray(m.position().add(0, 0.4, 0), 20, 0.4, 0.2);
            m.discard();
        }
        flock.clear();
    }

    @Override
    protected void clear() {
        dismiss();
        super.clear();
    }

    /**
     * They come up in a ring round their altar and kneel, and what they call on answers: eyes in the dark over them, and every
     * so often it reaches down, once for each of them still praying. Kill them, ring a bell, or strike the eye.
     */
    private final LairMove<DireMole> rite = new LairMove<>(this, "rite", 30, MoleBody.TOLL * 7, 18, 14) {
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

        private Vec3 over() {
            return boss.middle().add(0, DARK, 0);
        }

        @Override
        public void windup(int t) {
            Vec3 off = boss.middle().subtract(boss.position());
            if (off.horizontalDistance() > 1) boss.dash(off.multiply(1, 0, 1).normalize().scale(Math.min(0.5, off.horizontalDistance() * 0.12)));     // to its own altar
            boss.turnTo(quarry(), 6);
            if (t == 2) boss.say(Pack.sound("alexscaves:underzealot_chant", SoundEvents.EVOKER_PREPARE_SUMMON), 4F, 0.8F);
            int n = 3 + boss.phaseIndex();
            if (t < 6 || t % 3 != 0 || (t - 6) / 3 >= n) return;
            int i = (t - 6) / 3;
            kneels(boss.floor(boss.middle().add(Gait.forward(i * 360.0 / n + 20).scale(BellCave.RING))));
            came = flock.size();
        }

        @Override
        public void active(int t) {
            boss.turnTo(quarry(), 2);
            if (t == 0) {
                boss.say(Pack.sound("alexscaves:dark_cloud_appear", SoundEvents.WITHER_SPAWN), 3F, 0.8F);
                if (boss.level() instanceof ServerLevel l) for (int i = 0; i < 5; i++) {
                    double a = i * Math.PI * 2 / 5;
                    if (Pack.particle("alexscaves:void_being_eye", ParticleTypes.SMOKE) != ParticleTypes.SMOKE) l.sendParticles(Pack.particle("alexscaves:void_being_eye", ParticleTypes.SMOKE), over().x, over().y, over().z, 0, Math.cos(a) * 2.6, Math.sin(a) * 1.6, 0, 1);
                }
            }
            flock.removeIf(m -> !m.isAlive());
            if (came > 0 && flock.isEmpty()) {                     // nobody left to call: it is alone with you
                boss.say(Pack.sound("alexscaves:dark_cloud_disappear", SoundEvents.WITHER_HURT), 3F, 0.8F);
                lose(true);
                boss.startMove(stunned);
                return;
            }
            for (Mob m : flock) {
                if (t == 14) {
                    m.setNoAi(true);
                    Pack.tell(m, "setPraying", boolean.class, true);
                    Pack.tell(m, "setParticlePos", BlockPos.class, BlockPos.containing(over()));
                }
                if (t > 14 && (t + m.getId()) % 5 == 0) boss.level().broadcastEntityEvent(m, (byte) 61);
            }
            boss.burst(new Mote(0x0A0608, 5F, 18), over(), 12, 1.6, 0.04);
            boss.burst(ParticleTypes.LARGE_SMOKE, over(), 4, 1.5, 0.02);
            if (t % 60 == 30) boss.say(Pack.sound("alexscaves:underzealot_chant", SoundEvents.EVOKER_CAST_SPELL), 3F, 0.8F);
            int beat = t % MoleBody.TOLL;
            if (beat != 8 || t < 20) return;
            Vec3 to = quarry();
            int n = 1 + Math.max(2, flock.size());
            double a = boss.random.nextDouble() * 6.28;
            for (int i = 0; i < n; i++) reaches(i == 0 ? to : to.add(Gait.forward(Math.toDegrees(a) + i * 360.0 / (n - 1)).scale(3.6 + i % 2 * 2.2)));
        }

        @Override
        public void stop() {
            dismiss();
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
            for (LivingEntity e : challengers()) if (e.position().subtract(at).horizontalDistance() < 1.8 && Math.abs(e.getY() - at.y) < 3) strike(e, 8, new Vec3(0, 0.45, 0));
        });
    }

    /** Struck in the eye. */
    private final LairMove<DireMole> recoil = new LairMove<>(this, "recoil", 6, 34, 12, 10) {
        @Override
        public void windup(int t) {
            if (t == 0) {
                boss.say(Pack.sound("alexscaves:forsaken_screech", SoundEvents.SNIFFER_DEATH), 3F, 0.9F);
                boss.shake(true);
            }
        }

        @Override
        public void active(int t) {
            if (t % 9 == 0) boss.say(SoundEvents.SNIFFER_HURT, 3F, 0.7F);
        }
    };

    // ---- bells

    private final LairMove<DireMole> hush = new LairMove<>(this, "hush", 5, 10, 10, 6) {
        @Override
        public void windup(int t) {
            if (t == 0) boss.say(SoundEvents.SNIFFER_IDLE, 3F, 0.7F);
        }
    };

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
    }

    static DireMole lay(net.minecraft.world.level.ServerLevelAccessor level, BlockPos home) {
        return lay(ForlornFossil.DIRE_MOLE.get(), level, home);
    }
}
