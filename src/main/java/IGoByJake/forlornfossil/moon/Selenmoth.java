package IGoByJake.forlornfossil.moon;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.block.MothLampBlock;
import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.body.Wings;
import IGoByJake.forlornfossil.boss.Act;
import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.boss.BossPart;
import IGoByJake.forlornfossil.boss.BossPhase;
import IGoByJake.forlornfossil.boss.LairMove;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.boss.Quarry;
import IGoByJake.forlornfossil.entity.Critter;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.entity.Harm;
import IGoByJake.forlornfossil.entity.Ray;
import IGoByJake.forlornfossil.entity.Shot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The Selenmoth: pale, soft, as big as a house, and helpless before a light.
 * <p>
 * There is one lamp in her garden, at the top of a crag with a ledge winding up it. Climb it (she makes that hard), light the
 * lamp, and she comes: round and round it first, closer each time, sweeping the gallery with her wings; then she settles on
 * it and drinks. Put it out under her nose and she drops where she is, dazed, right in front of you. Leave it lit and she
 * uses it: she turns its light on the garden like a lighthouse, or lets it all out at once.
 * On the ground she swoops, lays eggs and calls down the moon; on the ledge she rakes you, blows you off, claps you off,
 * gnaws the ledge away and comes up the whole flight herself. Her orbs lift whoever they touch, and whoever is in the air
 * when she knocks them comes down hard.
 */
public class Selenmoth extends Quarry {
    private static final EntityDataAccessor<Boolean> DRINKS = SynchedEntityData.defineId(Selenmoth.class, EntityDataSerializers.BOOLEAN);
    public static final double ARENA = 21;
    /** Ticks it takes her to drink the lamp dry, how soon it dazes her when it goes out under her, how long it stays cold, how long a gap in the steps stays. */
    private static final int DRINK = 120, USED = 18, COLD = 460, GAP = 260;
    /** No closer to the spire than this, unless she means to. */
    private static final double CLEAR = 10;

    public final Wings body = new Wings(Wings.Build.MOTH);
    private final Wings.Frame frame = new Wings.Frame(Wings.Build.MOTH);
    private final Map<BlockPos, Integer> gaps = new HashMap<>();
    private int drunk, coldUntil, longing;
    /** She gets one blow in on the way to a light, and then it has her. */
    private boolean drawn, told = true, circled;
    private Vec3 aim = Vec3.ZERO;

    public Selenmoth(EntityType<? extends Selenmoth> type, Level level) {
        super(type, level, 0xABC6FB);
        barColour(BossEvent.BossBarColor.WHITE);
        body.landing = this::foot;
    }

    public static AttributeSupplier.Builder attributes() {
        return PhasedBoss.attributes().add(Attributes.MAX_HEALTH, 340).add(Attributes.ARMOR, 2);
    }

    @Override
    public MobType getMobType() {
        return MobType.ARTHROPOD;
    }

    // ------------------------------------------------------------------ body

    @Override
    protected BossPart[] createParts() {
        return new BossPart[]{new BossPart(this, 1.2F, 1.1F), new BossPart(this, 1.7F, 1.6F), new BossPart(this, 1.5F, 1.3F), new BossPart(this, 2.2F, 1.0F), new BossPart(this, 2.2F, 1.0F)};
    }

    @Override
    protected void placeParts(BossPart[] parts) {
        if (body.now.wing[0][2] == null) return;
        parts[0].middle(body.now.head);
        parts[1].middle(body.now.chest);
        parts[2].middle(body.now.hips.subtract(body.now.hindWay.scale(0.6)));
        for (int s = 0; s < 2; s++) parts[3 + s].middle(MothBody.spot(body.now, s));
    }

    @Override
    protected void live(String move, int stage, double t, double n) {
        MothBody.pose(body, move, stage, t, n, asleep(), entityData.get(DRINKS), side(), tickCount);
        body.tick(position(), getYRot(), Mth.wrapDegrees(yHeadRot - getYRot()), this::ground);
        if (!level().isClientSide || asleep() || random.nextInt(4) != 0) return;
        Vec3 at = body.now.hips.add((random.nextDouble() - 0.5) * 3, 0, (random.nextDouble() - 0.5) * 3);
        level().addParticle(ParticleTypes.END_ROD, at.x, at.y, at.z, 0, -0.04, 0);
    }

    @Override
    public void draw(float partial, float age, Pieces.Sink out) {
        if (!body.ready()) return;
        frame.between(body.before, body.now, partial);
        MothBody.place(frame, age, asleep() ? 0.05 : doing("motes") || doing("burst") ? 1 : 0.75, out);
    }

    @Override
    protected double arena() {
        return ARENA;
    }

    @Override
    protected double wakesAt() {
        return 7;
    }

    /** She sleeps at the foot of the spire, south of it. */
    @Override
    protected Vec3 bed() {
        return middle().add(0, 0, 14);
    }

    @Override
    protected BossMove<?> waking() {
        return wake;
    }

    @Override
    protected BossMove<?> dies() {
        return death;
    }

    // ------------------------------------------------------------------ the lamp and the steps

    public BlockPos lamp() {
        return BlockPos.containing(middle()).above(LampGarden.HIGH + 1);
    }

    public boolean lit() {
        BlockState s = level().getBlockState(lamp());
        return s.getBlock() instanceof MothLampBlock && s.getValue(MothLampBlock.LIT);
    }

    public boolean cold() {
        return tickCount < coldUntil;
    }

    /** The ground under this, wherever that is. */
    private Vec3 under(Vec3 at) {
        return new Vec3(at.x, ground(at.x, at.z, at.y), at.z);
    }

    private void cool(int ticks) {
        MothLampBlock.light(level(), lamp(), false);
        coldUntil = tickCount + ticks;
        told = circled = false;
    }

    public boolean drinks() {
        return entityData.get(DRINKS);
    }

    /** The place on the platform where she sits. */
    private Vec3 seat() {
        return middle().add(2.9, LampGarden.HIGH + 1.3, -1.7);
    }

    /** The middle of this step (from 0; between them for halves), on top of it. */
    public Vec3 step(double s) {
        double a = Math.toRadians(s * 24), r = LampGarden.core(s) + LampGarden.LEDGE * 0.52;
        return middle().add(Math.sin(a) * r, Math.max(0, s) + 1, Math.cos(a) * r);
    }

    /** Whoever she is after is on the crag: which step, or -1. The gallery counts as one more than there are. */
    public int climber() {
        Vec3 p = prey(), d = p.subtract(middle());
        if (d.horizontalDistance() > LampGarden.core(d.y) + LampGarden.LEDGE + 1.2 || d.y < 1.8) return -1;
        return d.y > LampGarden.HIGH + 0.6 ? LampGarden.FLIGHT : LampGarden.step(d.x, d.y, d.z);
    }

    @Override
    protected void settled() {
        MothLampBlock.light(level(), lamp(), false);
        entityData.set(DRINKS, false);
        drunk = longing = coldUntil = 0;
        drawn = circled = false;
        told = true;
        gaps.clear();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (asleep() || isRemoved()) return;
        gaps.entrySet().removeIf(g -> {                            // the steps grow back
            if (tickCount < g.getValue()) return false;
            mess.undo(level(), g.getKey());
            return true;
        });
        if (dying()) return;
        Vec3 l = Vec3.atCenterOf(lamp());
        if (cold()) {
            if (lit()) {                                           // too soon
                MothLampBlock.light(level(), lamp(), false);
                burst(ParticleTypes.SMOKE, l, 14, 0.2, 0.03);
            } else if (tickCount % 8 == 0) burst(ParticleTypes.SMOKE, l.add(0, 0.4, 0), 1, 0.1, 0.01);
        } else if (!told) {                                        // and now it will take again
            told = true;
            burst(ParticleTypes.END_ROD, l, 30, 0.4, 0.08);
            level().playSound(null, lamp(), SoundEvents.BELL_RESONATE, getSoundSource(), 3F, 1.6F);
        } else if (!lit() && tickCount % 6 == 0) burst(ParticleTypes.END_ROD, l, 1, 0.2, 0.02);
        if (drunk > 0 && !lit()) {                                 // it went out, and not by her
            boolean under = drunk > USED && position().distanceTo(seat()) < 5;
            drunk = 0;
            drawn = circled = false;
            entityData.set(DRINKS, false);
            if (under) startMove(daze);
        }
        if (move() != null) entityData.set(DRINKS, false);
    }

    /** Off the crag they go. If they were floating they stop floating, there and then. */
    private void knocks(LivingEntity e, float damage, double push) {
        Vec3 d = e.position().subtract(middle()).multiply(1, 0, 1);
        d = d.lengthSqr() < 0.04 ? forward() : d.normalize();
        boolean floats = e.removeEffect(MobEffects.LEVITATION);
        Vec3 to = d.scale(push).add(0, floats ? -0.7 : 0.25, 0);
        if (damage > 0) strike(e, damage, to);
        else Harm.shove(e, to);
        if (floats) burst(ParticleTypes.CLOUD, e.position().add(0, 0.8, 0), 14, 0.4, 0.1);
    }

    /** Coming down hard in her garden costs so much and no more; the ground shows it. */
    public static void lands(net.minecraftforge.event.entity.living.LivingFallEvent event) {
        LivingEntity e = event.getEntity();
        if (e.level().isClientSide || event.getDistance() < 7 || e instanceof PhasedBoss) return;
        for (Selenmoth m : e.level().getEntitiesOfClass(Selenmoth.class, e.getBoundingBox().inflate(50))) {
            if (m.asleep()) continue;
            event.setDistance(Math.min(event.getDistance(), 10));
            m.burst(m.soil(), e.position(), 40, 0.8, 0.2);
            e.level().playSound(null, e.blockPosition(), SoundEvents.PLAYER_BIG_FALL, m.getSoundSource(), 1.5F, 0.7F);
            return;
        }
    }

    // ------------------------------------------------------------------ flying round it

    /** Flies there without going through the spire: round it, if it is in the way. */
    private double skirt(Vec3 to, double speed, double turn, @Nullable Vec3 eyes) {
        Vec3 m = middle(), a = position().subtract(m), b = to.subtract(m);
        double ra = Math.max(0.1, a.horizontalDistance()), rb = b.horizontalDistance();
        boolean over = a.y > LampGarden.HIGH + 3 && b.y > LampGarden.HIGH + 1;
        double from = Math.atan2(a.z, a.x), round = Mth.wrapDegrees(Math.toDegrees(Math.atan2(b.z, b.x) - from));
        if (over || Math.abs(round) < 38 || rb > 7 && Quarry.off(a.multiply(1, 0, 1), b.multiply(1, 0, 1), Vec3.ZERO) > 8) return wing(to, speed, turn, eyes);
        double next = from + Math.toRadians(Math.signum(round) * Math.min(42, Math.abs(round))), r = Mth.clamp(ra, CLEAR, 16);
        wing(new Vec3(m.x + Math.cos(next) * r, Mth.lerp(0.35, getY(), to.y), m.z + Math.sin(next) * r), speed, turn, null);
        return to.distanceTo(position());
    }

    /** To the light if there is one; round and round the spire if not, at the height of whoever she is after. */
    private void drift() {
        LivingEntity e = nearest();
        if (!lit() || cold()) {
            double high = e == null ? 7 : Mth.clamp(e.getY() - middle().y + 3.5, 5, LampGarden.HIGH + 5);
            circle(middle(), 14, high, 0.38, 6, e == null ? null : e.position());
            return;
        }
        if (!circled) {                                            // like any moth: round it first
            circled = true;
            startMove(orbit);
            return;
        }
        double far = seat().distanceTo(position());
        if (far > (drinks() ? 2.8 : 1.4)) {                        // once she is at it she does not let go for a gust
            Vec3 above = seat().add(0, position().subtract(seat()).horizontalDistance() > 4 ? 4 : 0, 0);
            skirt(above, 0.55, 9, Vec3.atCenterOf(lamp()));
            entityData.set(DRINKS, false);
            if (++longing > 200) {
                longing = 0;
                drawn = false;
            }
            return;
        }
        hover(seat());
        turnTo(Vec3.atCenterOf(lamp()), 7);
        longing = 0;
        entityData.set(DRINKS, true);
        if (drunk++ % 26 == 5) {
            say(SoundEvents.HONEY_DRINK, 2F, 0.6F);
            burst(ParticleTypes.END_ROD, Vec3.atCenterOf(lamp()), 8, 0.3, 0.05);
        }
        if (drunk < DRINK) return;
        drunk = 0;
        drawn = false;
        entityData.set(DRINKS, false);
        startMove(random.nextInt(3) > 0 ? beacon : burst);
    }

    // ------------------------------------------------------------------ the fight

    @Override
    protected List<BossPhase<?>> createPhases() {
        return List.of(new Act<>(this, "drawn", 0.8, this::choose, this::drift, () -> { }), new Act<>(this, "brood", 0.5, this::choose, this::drift, () -> startMove(lay)),
                new Act<>(this, "moonstruck", -1, this::choose, this::drift, () -> startMove(spiral)));
    }

    private BossMove<?> choose() {
        int act = phaseIndex(), on = climber();
        boolean light = lit() && !cold();
        if (drinks() || light && drawn) return null;               // busy
        drawn = light;
        may(lay, props(Prop.Kind.EGG).size() + critters(Critter.Kind.MOTHLING).size() < 4 + act * 2 ? 4 : 0);
        may(motes, 5);
        if (on >= 0) {
            may(rake, 6);
            may(gust, on > 2 ? 4 : 1);
            may(clap, on > 3 ? 5 : 2);
            may(gnaw, on < LampGarden.FLIGHT - 4 && gaps.isEmpty() ? 5 : 0);
            may(spiral, on < LampGarden.FLIGHT ? act > 1 ? 6 : act > 0 ? 3 : 0 : 0);
        } else may(swoop, 7);
        may(moonfall, act > 0 ? 4 : 1);
        return pick();
    }

    public boolean open() {
        return doing("daze") && stage() != BossMove.Stage.WINDUP;
    }

    @Override
    @Nullable
    public Vec3 dizzy() {
        return doing("daze") && stage() == BossMove.Stage.ACTIVE && body.ready() ? body.now.head.add(0, 1.3, 0) : null;
    }

    @Override
    protected float suffers(DamageSource source, float amount, @Nullable Vec3 from) {
        if (doing("wake")) return 0;
        return amount * (open() ? 1.7F : drinks() ? 1.2F : 1);
    }

    @Override
    protected void wounded(DamageSource source, float amount) {
        say(SoundEvents.PHANTOM_HURT, 1.4F, 0.9F);
        burst(ParticleTypes.END_ROD, body.now.chest, 8, 0.8, 0.04);
    }

    private final LairMove<Selenmoth> wake = new LairMove<>(this, "wake", 34, 40, 30, 10) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 3);
            if (t % 10 == 3) boss.say(SoundEvents.PHANTOM_FLAP, 2F, 0.5F);
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.aloft(true);
                boss.wind(new Vec3(0, 0.12, 0));
            }
            boss.hover(boss.bed().add(0, 6, 0));
            boss.turnTo(prey(), 4);
        }

        @Override
        public void recover(int t) {
            boss.hover(boss.bed().add(0, 6, 0));
            if (t != 4) return;
            boss.say(SoundEvents.PHANTOM_AMBIENT, 4F, 0.6F);
            boss.burst(ParticleTypes.END_ROD, boss.body.now.chest, 60, 1.5, 0.12);
            boss.shake(true);
            told = false;                                          // the lamp calls out, once, so that it is seen
        }
    };

    /** On the ground: draws up, a row of crosses runs across the garden, and then all her weight comes down it. Afterwards she is low and slow for a moment. */
    private final LairMove<Selenmoth> swoop = new LairMove<>(this, "swoop", 26, 28, 34, 14) {
        private Vec3 from = Vec3.ZERO, to = Vec3.ZERO;

        @Override
        public void windup(int t) {
            Vec3 p = prey();
            if (t == 6) {                                          // never through the spire: across it, if that is how they stand
                Vec3 out = p.subtract(boss.middle()).multiply(1, 0, 1), way = p.subtract(boss.position()).multiply(1, 0, 1).normalize();
                if (Quarry.off(p.subtract(way.scale(9)), p.add(way.scale(9)), new Vec3(boss.middle().x, p.y, boss.middle().z)) < 7.5) {
                    Vec3 across = new Vec3(-out.z, 0, out.x).normalize();
                    way = across.dot(way) < 0 ? across.scale(-1) : across;
                }
                from = p.subtract(way.scale(9));
                to = p.add(way.scale(8));
                lane(p.subtract(way.scale(5)), p.add(way.scale(7)), 3, 18, 0.9);
                boss.say(SoundEvents.PHANTOM_AMBIENT, 4F, 0.8F);
            }
            if (t < 6) boss.skirt(p.add(0, 6, 0), 0.4, 9, p);
            else {
                boss.skirt(from.add(0, 5, 0), 0.95, 16, p);
                boss.turnTo(to, 12);
            }
        }

        @Override
        public void active(int t) {
            if (t == 0) boss.say(SoundEvents.PHANTOM_SWOOP, 4F, 0.6F);
            boss.wing(t < 18 ? new Vec3(to.x, boss.middle().y - 0.4, to.z) : to.add(0, 3, 0), 0.95, 9, null);
            for (LivingEntity e : boss.challengers()) if (boss.touches(e.getBoundingBox().inflate(0.2))) boss.strike(e, 10, boss.wind().normalize().add(0, 0.4, 0));
        }

        @Override
        public void recover(int t) {
            boss.hover(boss.inside(boss.position(), 2).add(0, 1.4, 0));
            boss.turnTo(prey(), 4);
        }
    };

    /** On the steps: comes past at your height and takes the two steps with the crosses on them. */
    private final LairMove<Selenmoth> rake = new LairMove<>(this, "rake", 26, 16, 12, 14) {
        private int side = 1;
        private Vec3 at = Vec3.ZERO, next = Vec3.ZERO;

        @Override
        public void windup(int t) {
            if (t == 4) {
                int s = boss.climber();
                at = prey();
                next = s < 0 || s >= LampGarden.FLIGHT - 1 ? at : boss.step(s + 1.2);
                side = boss.random.nextBoolean() ? 1 : -1;
                Field.warn(boss, at, 1.7, 22);
                if (next != at) Field.warn(boss, next, 1.7, 22);
                boss.say(SoundEvents.PHANTOM_AMBIENT, 4F, 0.9F);
            }
            Vec3 aimed = t < 4 ? prey() : at, out = aimed.subtract(boss.middle()).multiply(1, 0, 1);
            out = out.lengthSqr() < 1 ? boss.forward().scale(-1) : out.normalize();
            boss.skirt(boss.middle().add(out.yRot(side * 0.75F).scale(11)).add(0, aimed.y - boss.middle().y + 1.5, 0), 0.9, 16, aimed);
            boss.turnTo(aimed, 12);
        }

        @Override
        public void active(int t) {
            if (t == 0) boss.say(SoundEvents.PHANTOM_SWOOP, 4F, 0.7F);
            Vec3 out = at.subtract(boss.middle()).multiply(1, 0, 1).normalize();
            boss.wing(t < 6 ? at.add(out.scale(1.2)).add(0, 0.2, 0) : boss.middle().add(out.yRot(-side * 0.8F).scale(13)).add(0, at.y - boss.middle().y + 2, 0), 1.1, 24, null);
            if (t != 1 && t != 4) return;
            for (LivingEntity e : boss.challengers()) if (e.position().distanceTo(at) < 2 || e.position().distanceTo(next) < 2) boss.knocks(e, t == 1 ? 7 : 0, 0.75);
            for (Vec3 p : new Vec3[]{at, next}) boss.burst(boss.soil(), p, 14, 0.8, 0.2);
        }
    };

    /** Stands in the air off the ledge, draws her wings right back, and blows at the place she has picked. Be somewhere else, or crouch. */
    private final LairMove<Selenmoth> gust = new LairMove<>(this, "gust", 34, 22, 14, 18) {
        private Vec3 at = Vec3.ZERO;

        @Override
        public void windup(int t) {
            if (t < 12) at = prey();
            Vec3 out = at.subtract(boss.middle()).multiply(1, 0, 1);
            out = out.lengthSqr() < 1 ? boss.forward().scale(-1) : out.normalize();
            boss.skirt(boss.middle().add(out.yRot(0.9F).scale(10)).add(0, at.y - boss.middle().y + 1, 0), 0.8, 14, at);
            boss.turnTo(at, 11);
            if (t == 12) Field.warn(boss, boss.under(at), 3, 24);
            if (t % 11 == 4) boss.say(SoundEvents.ENDER_DRAGON_FLAP, 2F, 1.2F);
        }

        @Override
        public void active(int t) {
            boss.hover(boss.position());
            Vec3 from = boss.body.now.chest, d = at.add(0, 1, 0).subtract(from);
            if (boss.level() instanceof net.minecraft.server.level.ServerLevel l) for (int i = 0; i < 9; i++) {
                Vec3 v = d.normalize().add((boss.random.nextDouble() - 0.5) * 0.3, (boss.random.nextDouble() - 0.5) * 0.3, (boss.random.nextDouble() - 0.5) * 0.3);
                l.sendParticles(i % 3 == 0 ? ParticleTypes.END_ROD : ParticleTypes.CLOUD, from.x, from.y, from.z, 0, v.x, v.y, v.z, 1.1);
            }
            if (t % 7 != 2) return;
            boss.say(SoundEvents.ENDER_DRAGON_FLAP, 4F, 0.7F);
            for (LivingEntity e : boss.challengers()) if (e.position().distanceTo(at) < 3.6 && !e.isShiftKeyDown()) boss.knocks(e, 3, 1.05);
        }
    };

    /** Comes up right in front of the ledge with her wings wide, and brings them together. Two marks to either side of you: go up or down past them. */
    private final LairMove<Selenmoth> clap = new LairMove<>(this, "clap", 30, 10, 20, 16) {
        private Vec3 at = Vec3.ZERO;
        private int s;

        @Override
        public void windup(int t) {
            if (t < 10) {
                at = prey();
                s = boss.climber();
            }
            Vec3 out = at.subtract(boss.middle()).multiply(1, 0, 1);
            out = out.lengthSqr() < 1 ? boss.forward().scale(-1) : out.normalize();
            boss.skirt(at.add(out.scale(t < 22 ? 5.5 : 3.4)).add(0, 0.4, 0), 0.8, 18, at);
            boss.turnTo(at, 13);
            if (t == 10) for (double d = -1.3; d <= 1.4; d += 1.3) Field.warn(boss, s < 0 || s >= LampGarden.FLIGHT ? boss.under(at.add(out.yRot(1.57F).scale(d * 1.6))) : boss.step(Mth.clamp(s + d, 0, LampGarden.FLIGHT - 1)), 1.7, 23);
            if (t == 12) boss.say(SoundEvents.PHANTOM_AMBIENT, 4F, 0.6F);
        }

        @Override
        public void active(int t) {
            boss.hover(boss.position());
            if (t != 3) return;
            boss.say(SoundEvents.GENERIC_EXPLODE, 2F, 1.5F);
            boss.say(SoundEvents.ENDER_DRAGON_FLAP, 4F, 0.5F);
            boss.burst(ParticleTypes.CLOUD, at.add(0, 1, 0), 40, 1.6, 0.25);
            boss.burst(ParticleTypes.END_ROD, at.add(0, 1, 0), 24, 1.2, 0.2);
            boss.shake(false);
            for (LivingEntity e : boss.challengers()) if (e.position().subtract(at).horizontalDistance() < 4 && Math.abs(e.getY() - at.y) < 2.6) boss.knocks(e, 7, 1.15);
        }

        @Override
        public void recover(int t) {                               // close, slow, and right in front of you
            boss.hover(boss.position());
        }
    };

    /** Settles on the steps above you and eats a hole in them. It can be jumped. They grow back. */
    private final LairMove<Selenmoth> gnaw = new LairMove<>(this, "gnaw", 30, 12, 14, 16) {
        private int s;

        @Override
        public void windup(int t) {
            if (t == 2) {
                s = Mth.clamp(boss.climber() + 3, 1, LampGarden.FLIGHT - 3);
                Field.warn(boss, boss.step(s), 1.5, 28);
                Field.warn(boss, boss.step(s + 0.7), 1.5, 28);
            }
            Vec3 at = boss.step(s), out = at.subtract(boss.middle()).multiply(1, 0, 1).normalize();
            boss.skirt(at.add(out.scale(2.6)).add(0, 0.6, 0), 0.8, 18, at);
            boss.turnTo(at, 12);
        }

        @Override
        public void active(int t) {
            boss.hover(boss.position());
            if (t != 4) return;
            BlockPos c = BlockPos.containing(boss.middle());
            for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) for (int y = s - 3; y <= s; y++) {
                double r = Math.sqrt(x * x + z * z);
                if (r <= LampGarden.core(y) - 0.3 || r > LampGarden.core(y) + LampGarden.LEDGE + 0.3 || LampGarden.step(x, s, z) != s) continue;
                BlockPos p = c.offset(x, y, z);
                if (boss.level().getBlockState(p).isAir()) continue;
                boss.mess.quiet(boss.level(), p, Blocks.AIR.defaultBlockState());
                gaps.put(p, boss.tickCount + GAP);
            }
            hit(at(boss.step(s), 2), 5, 0.4, 0.2);
            boss.burst(boss.soil(), boss.step(s), 60, 1.2, 0.2);
            boss.say(SoundEvents.GENERIC_EAT, 4F, 0.5F);
            boss.say(SoundEvents.DEEPSLATE_BREAK, 3F, 0.7F);
        }
    };

    /** Orbs like a shulker's: each gathers beside her first, leaves sideways, comes round in an arc and follows you. Whoever it touches floats. Hit them, shoot them, or put the crag between. */
    private final LairMove<Selenmoth> motes = new LairMove<>(this, "motes", 18, 44, 12, 28) {
        @Override
        public void windup(int t) {
            Vec3 p = prey(), out = boss.position().subtract(boss.middle()).multiply(1, 0, 1).normalize();
            boss.skirt(boss.middle().add(out.scale(12)).add(0, p.y - boss.middle().y + 4, 0), 0.5, 9, p);
            boss.turnTo(p, 7);
            if (t == 6) boss.say(SoundEvents.SHULKER_AMBIENT, 3F, 0.7F);
        }

        @Override
        public void active(int t) {
            boss.hover(boss.position());
            boss.turnTo(prey(), 5);
            if (t % 11 != 0 || t / 11 >= 2 + boss.phaseIndex()) return;
            int i = t / 11;
            Vec3 way = boss.body.now.left().scale(i % 2 == 0 ? 1 : -1).add(0, 0.25 + 0.35 * (i / 2), 0).normalize();
            Shot.fire(boss, Shot.Kind.MOTE, boss.body.now.chest.add(way.scale(2.6)), way.scale(0.4), 5).big(1.5F).waits(16).homes(boss.nearest(), 4).lives(200).lands((o, on) -> {
                if (on == null) return;
                on.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 70, 1), boss);
                boss.burst(ParticleTypes.END_ROD, on.position().add(0, 0.6, 0), 16, 0.4, 0.08);
            });
            boss.say(SoundEvents.SHULKER_SHOOT, 2F, 0.8F + i * 0.08F);
        }
    };

    /** A light! Round it she goes, three times, each time closer, and whatever stands on that ring goes over the edge. Keep off the rings, or in under the lamp. */
    private final LairMove<Selenmoth> orbit = new LairMove<>(this, "orbit", 40, 72, 8, 0) {
        private double from;
        private int way = 1;

        @Override
        public void windup(int t) {
            Vec3 d = boss.position().subtract(boss.middle());
            if (t < 30) from = Math.atan2(d.z, d.x);
            double r = 9;
            boss.skirt(boss.middle().add(Math.cos(from) * r, LampGarden.HIGH + 2.4, Math.sin(from) * r), 0.95, 16, Vec3.atCenterOf(boss.lamp()));
            if (t == 4) boss.say(SoundEvents.PHANTOM_AMBIENT, 4F, 1F);
            if (t == 30) {
                way = boss.random.nextBoolean() ? 1 : -1;
                for (int i = 0; i < 9; i++) {
                    double a = from + way * i * Math.PI * 2 / 9;
                    Field.warn(boss, boss.middle().add(Math.cos(a) * 4.1, LampGarden.HIGH + 1, Math.sin(a) * 4.1), 1.3, 12 + 24 + i * 2);
                }
            }
        }

        @Override
        public void active(int t) {
            double r = Mth.lerp(t / 72.0, 8.5, 3.4), a = from + way * t / 24.0 * Math.PI * 2;
            boss.wing(boss.middle().add(Math.cos(a + way * 0.5) * r, LampGarden.HIGH + 1.7, Math.sin(a + way * 0.5) * r), 1.25, 34, null);
            boss.burst(ParticleTypes.END_ROD, boss.position(), 3, 0.8, 0.02);
            if (t % 12 == 0) boss.say(SoundEvents.PHANTOM_FLAP, 4F, 0.8F + t * 0.004F);
            if (t < 22 || t % 4 != 0) return;
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(boss.middle());
                if (d.y > LampGarden.HIGH && d.horizontalDistance() > 2.3 && (boss.touches(e.getBoundingBox().inflate(0.3)) || e.distanceTo(boss) < 2.6)) boss.knocks(e, 5, 1.1);
            }
        }
    };

    /** She has drunk enough to use it: the light goes out over the garden in two beams, each a line of fire along the ground, and turns, right round. Run with it, jump it, or be up on the crag. */
    private final LairMove<Selenmoth> beacon = new LairMove<>(this, "beacon", 34, 150, 20, 26) {
        private double from;
        private int way = 1;

        private Vec3 out(int arm, double t, double r) {
            double a = from + arm * Math.PI + way * Math.max(0, t) / 150.0 * Math.PI * 2.2;
            return boss.middle().add(Math.cos(a) * r, 0.7, Math.sin(a) * r);
        }

        @Override
        public void windup(int t) {
            boss.hover(boss.middle().add(0, LampGarden.HIGH + 4.6, 0));
            if (t == 0) {
                Vec3 d = prey().subtract(boss.middle());
                way = boss.random.nextBoolean() ? 1 : -1;
                from = Math.atan2(d.z, d.x) - way * 0.9;
                for (int arm = 0; arm < 2; arm++) {
                    int k = arm;
                    int[] n = {-34, -34};
                    Ray.cast(boss, () -> !boss.doing("beacon") ? null : new Vec3[]{Vec3.atCenterOf(boss.lamp()).add(0, 1.2, 0), out(k, n[0]++, 22)}, 1.2, 34, 150, glow, 0).through();
                    Ray.cast(boss, () -> !boss.doing("beacon") ? null : new Vec3[]{out(k, n[1], 6), out(k, n[1]++, 22)}, 1.5, 34, 150, glow, 0).through().touches(e -> boss.knocks(e, 8, 0.9));
                }
                boss.say(SoundEvents.BEACON_ACTIVATE, 4F, 0.6F);
            }
            if (t == 30) boss.say(SoundEvents.BEACON_POWER_SELECT, 4F, 0.6F);
        }

        @Override
        public void active(int t) {
            boss.hover(boss.middle().add(0, LampGarden.HIGH + 4.6, 0));
            Vec3 to = out(0, t, 20);
            boss.turnTo(to, 6);
            if (t % 3 == 0) for (int arm = 0; arm < 2; arm++) boss.burst(ParticleTypes.END_ROD, out(arm, t, 6 + boss.random.nextInt(16)), 5, 0.5, 0.05);
            if (t % 20 == 0) boss.say(SoundEvents.BEACON_AMBIENT, 4F, 1.3F);
        }

        @Override
        public void recover(int t) {
            boss.hover(boss.middle().add(0, LampGarden.HIGH + 4, 0));
            if (t == 0) boss.cool(COLD / 2);
        }
    };

    /** Drops eggs about the garden, one to each pass. Each hatches one of her young, if nobody has broken it: a blow or an arrow will do. */
    private final LairMove<Selenmoth> lay = new LairMove<>(this, "lay", 12, 66, 10, 18) {
        @Override
        public void active(int t) {
            int i = t / 13;
            double a = boss.getId() + i * 1.35 + boss.tickCount / 400 * 0.8, r = 11.5 + i % 2 * 4;
            Vec3 to = boss.middle().add(Math.cos(a) * r, 0, Math.sin(a) * r);
            boss.skirt(to.add(0, 2.6, 0), 0.75, 16, null);
            if (t % 13 != 12) return;
            Prop.put(boss, Prop.Kind.EGG, boss.floor(new Vec3(boss.getX(), 0, boss.getZ())), boss.getYRot()).lives(300 + boss.random.nextInt(80));
            boss.say(SoundEvents.SNIFFER_EGG_PLOP, 3F, 0.8F);
        }
    };

    @Override
    public void broken(Prop prop, @Nullable LivingEntity by) {
        if (prop.kind() != Prop.Kind.EGG || by != null || asleep() || dying()) return;
        Critter.spawn(this, Critter.Kind.MOTHLING, prop.middle(), new Vec3(0, 0.3, 0));
    }

    /** Calls the moon down, a pillar at a time: wherever you are going to be, on the grass or on the steps. */
    private final LairMove<Selenmoth> moonfall = new LairMove<>(this, "moonfall", 22, 90, 14, 26) {
        @Override
        public void windup(int t) {
            boss.skirt(boss.middle().add(0, LampGarden.HIGH + 7, 0), 0.8, 12, prey());
            if (t == 2) boss.say(SoundEvents.BEACON_ACTIVATE, 4F, 1.4F);
        }

        @Override
        public void active(int t) {
            boss.hover(boss.middle().add(0, LampGarden.HIGH + 7, 0));
            boss.turnTo(prey(), 3);
            int every = 14 - 2 * boss.phaseIndex();
            if (t % every != 0) return;
            LivingEntity e = boss.nearest();
            if (e == null) return;
            int on = boss.climber();                               // one for you, one for where you might go
            Vec3 at = t / every % 2 == 0 ? e.position().add(e.getDeltaMovement().multiply(6, 0, 6)) : on >= 0 && on < LampGarden.FLIGHT ? boss.step(Mth.clamp(on + (t / every % 4 == 1 ? 2 : -2), 0, LampGarden.FLIGHT - 1)) : e.position().add(new Vec3(5 + boss.random.nextInt(3), 0, 0).yRot(boss.random.nextFloat() * 6.28F));
            Vec3 floor = new Vec3(at.x, boss.ground(at.x, at.z, e.getY()), at.z);
            Field.mark(boss, floor, 1.9, 24, glow, 9).ends(() -> {
                Ray.cast(boss, () -> new Vec3[]{floor.add(0, 16, 0), floor}, 1.6, 0, 6, glow, 0).through();
                boss.level().playSound(null, BlockPos.containing(floor), SoundEvents.AMETHYST_CLUSTER_BREAK, boss.getSoundSource(), 3F, 0.6F);
            });
        }
    };

    /** Up the whole flight herself, from the bottom step to the top: the crosses run ahead of her. Get off it, or be on the platform already. */
    private final LairMove<Selenmoth> spiral = new LairMove<>(this, "spiral", 32, LampGarden.FLIGHT * 3 + 4, 14, 22) {
        @Override
        public void windup(int t) {
            boss.skirt(boss.step(0).add(0, 0.6, 5), 0.8, 16, boss.step(2));
            if (t < LampGarden.FLIGHT) Field.warn(boss, boss.step(t), 1.6, 32 + t * 3 - t);
            if (t == 2) boss.say(SoundEvents.PHANTOM_AMBIENT, 4F, 0.5F);
        }

        @Override
        public void active(int t) {
            double s = t / 3.0;
            Vec3 to = s > LampGarden.FLIGHT - 0.5 ? boss.middle().add(boss.forward().scale(12)).add(0, LampGarden.HIGH + 5, 0) : boss.step(s + 1).add(0, 0.5, 0);
            boss.wing(to, 1.1, 40, null);
            if (t % 9 == 0) boss.say(SoundEvents.PHANTOM_FLAP, 4F, 0.6F);
            if (s <= LampGarden.FLIGHT - 0.5) for (LivingEntity e : boss.challengers()) if (e.position().distanceTo(boss.step(s)) < 2.4 || boss.touches(e.getBoundingBox())) boss.knocks(e, 10, 1);
        }
    };

    /** Everything off the platform. Down the steps with you. */
    private final LairMove<Selenmoth> burst = new LairMove<>(this, "burst", 28, 12, 18, 24) {
        @Override
        public void windup(int t) {
            boss.wing(boss.middle().add(0, LampGarden.HIGH + 4.5, 0), 0.6, 14, prey());
            if (t == 2) Field.warn(boss, boss.middle().add(0, LampGarden.HIGH + 1, 0), LampGarden.GALLERY + 0.4, 26);
            if (t % 8 == 0) boss.say(SoundEvents.BEACON_ACTIVATE, 3F, 0.6F + t * 0.03F);
        }

        @Override
        public void active(int t) {
            boss.hover(boss.middle().add(0, LampGarden.HIGH + 4, 0));
            if (t != 0) return;
            Vec3 top = boss.middle().add(0, LampGarden.HIGH + 1, 0);
            for (LivingEntity e : boss.challengers()) if (e.position().subtract(top).horizontalDistance() < LampGarden.GALLERY + 1.4 && e.getY() > top.y - 0.6) boss.knocks(e, 9, 1.1);
            Field.ring(boss, top.add(0, 0.1, 0), LampGarden.GALLERY, 6, glow, 0).of(Field.LIGHT);
            boss.burst(ParticleTypes.END_ROD, boss.body.now.chest, 120, 2, 0.3);
            boss.say(SoundEvents.GENERIC_EXPLODE, 3F, 1.3F);
            boss.shake(true);
        }
    };

    /** The light went out under her nose. She does not know which way is up, and she is right there. */
    private final LairMove<Selenmoth> daze = new LairMove<>(this, "daze", 8, STUN, 16, 0) {
        @Override
        public void windup(int t) {
            if (t != 0) return;
            boss.cool(COLD);
            boss.say(SoundEvents.PHANTOM_DEATH, 4F, 0.8F);
            boss.burst(ParticleTypes.CLOUD, boss.body.now.chest, 30, 1, 0.05);
            boss.setPos(boss.seat());
            boss.aloft(false);
        }

        @Override
        public void active(int t) {
            if (t % 16 == 8) boss.say(SoundEvents.PHANTOM_FLAP, 2F, 1.1F);
            if (boss.comesRound()) boss.nextStage();
        }

        @Override
        public void recover(int t) {
            if (t == 2) {
                boss.aloft(true);
                boss.wind(new Vec3(0, 0.25, 0));
            }
            if (t > 2) boss.hover(boss.position().add(0, 2, 0));
            if (t == 15) boss.startMove(burst);
        }

        @Override
        public void stop() {
            if (!boss.dying()) boss.aloft(true);
        }
    };

    private final LairMove<Selenmoth> death = new LairMove<>(this, "death", 20, 90, 24, 0) {
        @Override
        public void windup(int t) {
            boss.aloft(true);
            boss.hover(boss.position().add(0, 1, 0));
        }

        @Override
        public void active(int t) {
            boss.skirt(boss.middle().add(0, LampGarden.HIGH + 3 + t * 0.05, 0), 0.4, 9, null);
            if (t == 60) MothLampBlock.light(boss.level(), boss.lamp(), true);
            boss.burst(ParticleTypes.END_ROD, boss.body.now.chest, 4, 1.6, 0.02);
        }

        @Override
        public void recover(int t) {
            boss.hover(boss.position());
            if (t != 20) return;
            boss.burst(ParticleTypes.FLASH, boss.body.now.chest, 1, 0, 0);
            boss.burst(ParticleTypes.END_ROD, boss.body.now.chest, 220, 2.5, 0.2);
            boss.say(SoundEvents.AMETHYST_CLUSTER_BREAK, 4F, 0.5F);
            boss.end();
        }
    };

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(DRINKS, false);
    }

    static Selenmoth lay(net.minecraft.world.level.ServerLevelAccessor level, BlockPos home) {
        return lay(ForlornFossil.SELENMOTH.get(), level, home);
    }
}
