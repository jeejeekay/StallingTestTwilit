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
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * The Selenmoth: pale, soft, as big as a house, and helpless before a light.
 * <p>
 * She goes to whatever lamp is lit and hangs there drinking it, low enough to reach. Let her finish and she is stronger
 * for it; put the lamp out while she drinks and she drops, dazed. With every lamp dark she hides in her own dust, and
 * nothing is left of her but the eyes. So the lamps are the fight: they say where she is, and when.
 */
public class Selenmoth extends Quarry {
    private static final EntityDataAccessor<Boolean> VEILED = SynchedEntityData.defineId(Selenmoth.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DRINKS = SynchedEntityData.defineId(Selenmoth.class, EntityDataSerializers.BOOLEAN);
    public static final double ARENA = 21;
    /** Ticks it takes her to drink a lamp dry, and how soon it dazes her when it goes out under her. */
    private static final int DRINK = 130, USED = 18;

    public final Wings body = new Wings(Wings.Build.MOTH);
    private final Wings.Frame frame = new Wings.Frame(Wings.Build.MOTH);
    private final List<BlockPos> lamps = new ArrayList<>();
    @Nullable
    private BlockPos lamp;
    private int drunk, full;
    /** She gets one blow in on the way to a light, and then it has her. After so long without reaching it she may try something else. */
    private boolean drawn;
    private int longing;
    private Vec3 aim = Vec3.ZERO;

    public Selenmoth(EntityType<? extends Selenmoth> type, Level level) {
        super(type, level, 0xABC6FB);
        barColour(BossEvent.BossBarColor.WHITE);
        body.landing = this::foot;
    }

    public static AttributeSupplier.Builder attributes() {
        return PhasedBoss.attributes().add(Attributes.MAX_HEALTH, 340).add(Attributes.ARMOR, 2);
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
        if (!level().isClientSide || asleep() || random.nextInt(3) != 0) return;
        Vec3 at = body.now.hips.add((random.nextDouble() - 0.5) * 3, 0, (random.nextDouble() - 0.5) * 3);
        level().addParticle(veiled() ? ParticleTypes.WHITE_ASH : ParticleTypes.END_ROD, at.x, at.y, at.z, 0, -0.04, 0);
    }

    @Override
    public void draw(float partial, float age, Pieces.Sink out) {
        if (!body.ready()) return;
        frame.between(body.before, body.now, partial);
        MothBody.place(frame, age, asleep() ? 0.05 : doing("motes") || doing("burst") || doing("beams") ? 1 : veiled() ? 0.55 : 0.75, out);
    }

    @Override
    public String skin() {
        return veiled() ? "_dark" : "";
    }

    @Override
    protected double arena() {
        return ARENA;
    }

    @Override
    protected double wakesAt() {
        return 8;
    }

    @Override
    protected BossMove<?> waking() {
        return wake;
    }

    @Override
    protected BossMove<?> dies() {
        return death;
    }

    public boolean veiled() {
        return entityData.get(VEILED);
    }

    private void veil(boolean on) {
        if (veiled() == on) return;
        entityData.set(VEILED, on);
        burst(ParticleTypes.CLOUD, body.now.chest, 40, 1.4, 0.05);
        say(SoundEvents.PHANTOM_FLAP, 2F, 0.6F);
    }

    // ------------------------------------------------------------------ lamps

    @Override
    protected void roused() {
        lamps.clear();
        BlockPos c = BlockPos.containing(middle());
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-24, -2, -24), c.offset(24, 6, 24))) if (level().getBlockState(p).getBlock() instanceof MothLampBlock) lamps.add(p.immutable());
    }

    @Override
    protected void settled() {
        lamps.forEach(p -> MothLampBlock.light(level(), p, false));
        entityData.set(VEILED, false);
        entityData.set(DRINKS, false);
        full = drunk = longing = 0;
        drawn = false;
        lamp = null;
    }

    private boolean lit(BlockPos p) {
        BlockState s = level().getBlockState(p);
        return s.getBlock() instanceof MothLampBlock && s.getValue(MothLampBlock.LIT);
    }

    public int lights() {
        return (int) lamps.stream().filter(this::lit).count();
    }

    @Nullable
    private BlockPos nearestLight() {
        return lamps.stream().filter(this::lit).min((a, b) -> Double.compare(a.distToCenterSqr(position()), b.distToCenterSqr(position()))).orElse(null);
    }

    public boolean drinks() {
        return entityData.get(DRINKS);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (asleep() || dying() || isRemoved()) return;
        if (lamp != null && !lit(lamp)) {                          // it went out, and not by her
            boolean hers = drunk <= 0, under = drunk > USED && !doing("daze") && position().distanceTo(Vec3.atBottomCenterOf(lamp)) < 6;
            lamp = null;
            drunk = 0;
            drawn = false;
            entityData.set(DRINKS, false);
            if (!hers && under) startMove(daze);
        }
        if (move() == null) veil(lights() == 0);
        else if (doing("daze")) veil(false);
        if (move() != null) entityData.set(DRINKS, false);
        if (lights() > 0 && doing("ambush")) endMove();            // light again: that is all it takes
    }

    /** To the nearest light; round and round in the dark if there is none. */
    private void drift() {
        LivingEntity e = nearest();
        if (lamp == null) lamp = nearestLight();
        if (lamp == null) {
            circle(middle(), 13, 7.5, 0.34, 5, e == null ? null : e.position());
            return;
        }
        Vec3 at = Vec3.atBottomCenterOf(lamp), to = at.add(middle().subtract(at).multiply(1, 0, 1).normalize().scale(1.5)).add(0, 0.15, 0);
        double far = to.subtract(position()).length();
        if (far > (drinks() ? 2.8 : 1.6)) {                          // once she is at it she does not let go for a gust
            wing(to, 0.42, 7, at);
            entityData.set(DRINKS, false);
            if (++longing > 160) {
                longing = 0;
                drawn = false;
            }
            return;
        }
        hover(to);
        turnTo(at, 7);
        longing = 0;
        entityData.set(DRINKS, true);
        if (drunk++ % 26 == 5) {
            say(SoundEvents.HONEY_DRINK, 2F, 0.6F);
            flare(at.add(0, 0.6, 0), 6, 0.25, 0.8);
        }
        if (drunk < DRINK) return;
        BlockPos dry = lamp;
        lamp = null;
        drunk = 0;
        drawn = false;
        full++;
        heal(10);
        showProgress();
        entityData.set(DRINKS, false);
        MothLampBlock.light(level(), dry, false);
        startMove(full % 2 == 0 ? burst : motes);
    }

    // ------------------------------------------------------------------ the fight

    @Override
    protected List<BossPhase<?>> createPhases() {
        return List.of(new Act<>(this, "drawn", 0.67, this::choose, this::drift, () -> { }), new Act<>(this, "dust", 0.34, this::choose, this::drift, () -> startMove(eclipse)),
                new Act<>(this, "moonstruck", -1, this::choose, this::drift, () -> startMove(moonfall)));
    }

    private BossMove<?> choose() {
        int act = phaseIndex();
        boolean dark = lights() == 0;
        if (drinks()) return drunk < 30 || drunk > 90 || random.nextInt(5) > 0 ? null : dust;            // busy
        if (!dark && drawn) return null;
        drawn = !dark;
        may(dust, 3);
        may(motes, dark ? 2 : 5);
        may(swoop, dark ? 0 : 6);
        may(ambush, dark ? 9 : 0);
        may(cocoon, props(Prop.Kind.COCOON).isEmpty() && critters(Critter.Kind.MOTHLING).size() < 4 ? 3 : 0);
        may(beams, act > 0 ? 4 : 1);
        if (act > 0 && lights() > 2) may(eclipse, 5);
        if (act > 1) {
            may(moonfall, 5);
            may(spiral, 5);
        }
        return pick();
    }

    public boolean open() {
        return doing("daze") && stage() != BossMove.Stage.WINDUP;
    }

    @Override
    protected float suffers(DamageSource source, float amount, @Nullable Vec3 from) {
        if (doing("wake")) return 0;
        return amount * (open() ? 1.6F : drinks() ? 1.2F : veiled() ? 0.4F : 1);
    }

    @Override
    protected void wounded(DamageSource source, float amount) {
        say(SoundEvents.PHANTOM_HURT, 1.4F, 1.3F);
        burst(ParticleTypes.WHITE_ASH, body.now.chest, 14, 0.8, 0.05);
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
            boss.hover(boss.middle().add(0, 5, 0));
            boss.turnTo(prey(), 4);
        }

        @Override
        public void recover(int t) {
            boss.hover(boss.middle().add(0, 5, 0));
            if (t != 4) return;
            boss.say(SoundEvents.PHANTOM_AMBIENT, 4F, 0.6F);
            boss.flare(boss.body.now.chest, 50, 1, 0.5);
            boss.shake(true);
        }
    };

    /** Beats her wings at you: the dust hangs about in clouds, and in them you can hardly see or run. */
    private final LairMove<Selenmoth> dust = new LairMove<>(this, "dust", 16, 30, 12, 24) {
        @Override
        public void windup(int t) {
            boss.hover(prey().add(boss.forward().scale(-6)).add(0, 3.5, 0));
            boss.turnTo(prey(), 7);
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 5);
            if (t % 10 != 2) return;
            boss.say(SoundEvents.ENDER_DRAGON_FLAP, 3F, 1.1F);
            Vec3 way = boss.forward().yRot((t / 10 - 1) * 0.55F), at = boss.position().add(way.scale(3));
            at = new Vec3(at.x, boss.middle().y, at.z);
            Field.column(boss, at, 2.4, 2.6, 170, 0xB8BEDC).drifts(way.scale(0.06)).touches(8, e -> {
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1, false, false));
                e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, false));
            });
            for (LivingEntity e : near(boss.position(), 8, 0.4)) IGoByJake.forlornfossil.entity.Harm.shove(e, away(e, 0.8, 0.25));
        }
    };

    /** Opens all four eyes; motes of moonlight hang round her, then come after you one by one. Strike them out of the air. */
    private final LairMove<Selenmoth> motes = new LairMove<>(this, "motes", 20, 22, 14, 26) {
        @Override
        public void windup(int t) {
            boss.hover(boss.position().lerp(prey().add(boss.forward().scale(-8)).add(0, 4.5, 0), 0.5));
            boss.turnTo(prey(), 7);
            if (t == 6) boss.say(SoundEvents.BEACON_ACTIVATE, 3F, 1.4F);
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 5);
            int most = 5 + 2 * boss.phaseIndex();
            if (t % 3 != 0 || t / 3 >= most) return;
            double a = t / 3 * 6.28 / most;
            Vec3 side = boss.body.now.left().scale(Math.cos(a) * 2.6).add(boss.body.now.up.scale(Math.sin(a) * 2.2 + 0.6));
            Shot.fire(boss, Shot.Kind.MOTE, boss.body.now.chest.add(side), side.normalize().scale(0.25).add(boss.forward().scale(0.18)), 6).waits(24 + t * 2).homes(boss.nearest(), 5.5).lives(110);
            boss.say(SoundEvents.AMETHYST_BLOCK_CHIME, 2F, 0.8F + t * 0.03F);
        }
    };

    /** Draws up, and then all her weight comes past at the height of your head. */
    private final LairMove<Selenmoth> swoop = new LairMove<>(this, "swoop", 20, 30, 18, 20) {
        @Override
        public void windup(int t) {
            Vec3 p = prey();
            Vec3 back = boss.position().subtract(p).multiply(1, 0, 1).normalize();
            boss.hover(p.add(back.scale(10)).add(0, 5, 0));
            boss.turnTo(p, 9);
            if (t < 15) aim = p;
            if (t == 8) boss.say(SoundEvents.PHANTOM_AMBIENT, 4F, 1.1F);
        }

        @Override
        public void active(int t) {
            glideAt(t, 0.95);
        }

        @Override
        public void recover(int t) {
            boss.wing(boss.middle().add(0, 6, 0), 0.4, 6, prey());
        }
    };

    /** Down through where they stood and up again, striking whoever is in the way. */
    private void glideAt(int t, double speed) {
        Vec3 way = aim.subtract(middle().lerp(position(), 1)).multiply(1, 0, 1);
        if (t == 0) {
            say(SoundEvents.PHANTOM_SWOOP, 4F, 0.8F);
            aim = aim.add(way.normalize().scale(9));
        }
        Vec3 to = t < 14 ? new Vec3(aim.x, middle().y - 0.6, aim.z) : aim.add(0, 7, 0);
        wing(to, speed, 6, null);
        for (LivingEntity e : challengers()) if (touches(e.getBoundingBox().inflate(0.2))) strike(e, 10, wind().normalize().scale(1).add(0, 0.4, 0));
        if (tickCount % 3 == 0) burst(ParticleTypes.WHITE_ASH, position().add(0, 1, 0), 10, 0.8, 0.02);
    }

    /** Out of the dark, three times. The eyes open first. Any light at all and she breaks it off. */
    private final LairMove<Selenmoth> ambush = new LairMove<>(this, "ambush", 26, 28, 10, 16) {
        @Override
        public void start() {
            super.start();
            aim = Vec3.ZERO;
        }

        @Override
        public void windup(int t) {
            if (t == 0) aim = Vec3.directionFromRotation(0, boss.random.nextFloat() * 360);
            Vec3 p = prey();
            if (t < 16) boss.wing(boss.inside(p.add(aim.scale(13)), 1).add(0, 4, 0), 0.9, 20, p);
            else boss.hover(boss.position());
            boss.turnTo(p, 14);
            if (t == 16) {
                boss.flare(boss.body.now.head, 14, 0.3, 0.3);
                boss.say(SoundEvents.PHANTOM_AMBIENT, 3F, 1.5F);
            }
            if (t == 22) aim = p;
        }

        @Override
        public void active(int t) {
            glideAt(t, 1.05);
        }
    };

    /** Hangs cocoons up. Break them, or they open. */
    private final LairMove<Selenmoth> cocoon = new LairMove<>(this, "cocoon", 12, 44, 10, 20) {
        @Override
        public void active(int t) {
            int i = t / 22;
            Vec3 to = boss.middle().add(new Vec3(12, 0, 0).yRot(boss.getId() + i * 2.4F + boss.tickCount / 400F));
            boss.wing(to.add(0, 2, 0), 0.7, 14, null);
            if (t % 22 != 20) return;
            Prop.put(boss, Prop.Kind.COCOON, new Vec3(boss.getX(), boss.middle().y, boss.getZ()), boss.getYRot()).lives(170);
            boss.say(SoundEvents.WOOL_PLACE, 2F, 0.6F);
        }
    };

    @Override
    public void broken(Prop prop, @Nullable LivingEntity by) {
        if (prop.kind() != Prop.Kind.COCOON || by != null || asleep() || dying()) return;
        for (int i = 0; i < 3; i++) Critter.spawn(this, Critter.Kind.MOTHLING, prop.middle(), new Vec3(random.nextGaussian() * 0.2, 0.3, random.nextGaussian() * 0.2));
    }

    /** Light out of the eyes on her wings, two lines that close on each other like shears. */
    private final LairMove<Selenmoth> beams = new LairMove<>(this, "beams", 22, 60, 14, 24) {
        @Override
        public void windup(int t) {
            boss.hover(boss.inside(prey().add(boss.forward().scale(-9)), 1).add(0, 4, 0));
            boss.turnTo(prey(), 7);
            if (t == 4) cast();
            if (t == 5) boss.say(SoundEvents.BEACON_POWER_SELECT, 4F, 0.8F);
        }

        private void cast() {
            for (int s = 0; s < 2; s++) {
                int side = s;
                Ray.cast(boss, () -> {
                    if (!boss.doing("beams") || boss.stage() == Stage.RECOVER) return null;
                    double k = boss.stage() == Stage.WINDUP ? 0 : boss.stageTicks() / 60.0;
                    double a = (side == 0 ? 1 : -1) * 0.85 * Math.cos(Math.PI * 1.5 * k);
                    Vec3 from = MothBody.spot(boss.body.now, side), way = boss.forward().yRot((float) a);
                    return new Vec3[]{from, new Vec3(from.x + way.x * 30, boss.middle().y - 3.2 * (30 / 9.0 - 1) + 0.6, from.z + way.z * 30)};
                }, 0.7, 20, 58, glow, 7);
            }
        }

        @Override
        public void active(int t) {
            boss.hover(boss.position());
            boss.turnTo(prey(), 1.2F);
            if (t % 12 == 0) boss.say(SoundEvents.BEACON_AMBIENT, 3F, 1.6F);
        }
    };

    /** One beat of the wings, and there is not a light left in the place. */
    private final LairMove<Selenmoth> eclipse = new LairMove<>(this, "eclipse", 24, 14, 12, 8) {
        @Override
        public void windup(int t) {
            boss.wing(boss.middle().add(0, 6, 0), 0.8, 14, prey());
            if (t == 6) boss.say(SoundEvents.PHANTOM_AMBIENT, 4F, 0.5F);
        }

        @Override
        public void active(int t) {
            boss.hover(boss.middle().add(0, 5, 0));
            if (t != 2) return;
            lamp = null;
            drunk = 0;
            lamps.forEach(p -> MothLampBlock.light(boss.level(), p, false));
            Field.ring(boss, boss.middle(), 20, 26, 0x6078C8, 5);
            boss.say(SoundEvents.ENDER_DRAGON_FLAP, 4F, 0.5F);
            boss.shake(true);
            boss.veil(true);
        }
    };

    /** Calls the moon down on you, a pillar at a time. Keep moving. */
    private final LairMove<Selenmoth> moonfall = new LairMove<>(this, "moonfall", 22, 90, 14, 26) {
        @Override
        public void windup(int t) {
            boss.wing(boss.middle().add(0, 7, 0), 0.6, 10, prey());
        }

        @Override
        public void active(int t) {
            boss.hover(boss.middle().add(0, 7, 0));
            boss.turnTo(prey(), 3);
            if (t % 12 != 0) return;
            LivingEntity e = boss.nearest();
            if (e == null) return;
            Vec3 at = boss.inside(e.position().add(e.getDeltaMovement().multiply(6, 0, 6)), 0);
            at = new Vec3(at.x, boss.ground(at.x, at.z, e.getY()), at.z);
            Vec3 floor = at;
            Field.mark(boss, floor, 1.9, 22, glow, 9).ends(() -> {
                Ray.cast(boss, () -> new Vec3[]{floor.add(0, 26, 0), floor}, 2.2, 0, 7, glow, 0).through();
                boss.level().playSound(null, BlockPos.containing(floor), SoundEvents.AMETHYST_CLUSTER_BREAK, boss.getSoundSource(), 3F, 0.6F);
                boss.flare(floor.add(0, 0.3, 0), 14, 0.5, 0.8);
            });
        }
    };

    /** Round the room faster and faster, and a ring goes out each time she passes the south. */
    private final LairMove<Selenmoth> spiral = new LairMove<>(this, "spiral", 12, 120, 16, 24) {
        @Override
        public void active(int t) {
            double a = t * 0.105, r = 14 - 9.5 * part(t, 110);
            Vec3 to = boss.middle().add(Math.cos(a) * r, 1.6 + Math.sin(t * 0.1), Math.sin(a) * r);
            boss.wing(to, 0.85, 24, null);
            for (LivingEntity e : boss.challengers()) if (boss.touches(e.getBoundingBox())) boss.strike(e, 8, away(e, 0.9, 0.4));
            if (t % 24 == 20) {
                Field.ring(boss, new Vec3(boss.getX(), boss.middle().y, boss.getZ()), 11, 22, glow, 6);
                boss.say(SoundEvents.PHANTOM_FLAP, 4F, 0.6F);
            }
        }
    };

    /** What she has drunk comes out again, all at once. */
    private final LairMove<Selenmoth> burst = new LairMove<>(this, "burst", 34, 16, 20, 30) {
        @Override
        public void windup(int t) {
            boss.wing(boss.middle().add(0, 4, 0), 0.7, 12, prey());
            if (t == 4) Field.mark(boss, boss.middle(), 9, 30, glow, 0);
            if (t % 8 == 0) boss.say(SoundEvents.BEACON_ACTIVATE, 3F, 0.6F + t * 0.03F);
        }

        @Override
        public void active(int t) {
            boss.hover(boss.middle().add(0, 4, 0));
            if (t != 0) return;
            hit(near(boss.middle(), 9, -1), 13, 1.2, 0.6);
            Field.ring(boss, boss.middle(), 21, 34, glow, 7);
            for (int i = 0; i < 12; i++) Shot.fire(boss, Shot.Kind.MOTE, boss.body.now.chest, new Vec3(0.42, -0.02, 0).yRot(i * 0.5236F), 6).homes(boss.nearest(), 1.8).lives(80);
            boss.burst(ParticleTypes.FLASH, boss.body.now.chest, 1, 0, 0);
            boss.flare(boss.body.now.chest, 70, 1.3, 0.4);
            boss.say(SoundEvents.BEACON_DEACTIVATE, 4F, 1.4F);
            boss.say(SoundEvents.GENERIC_EXPLODE, 3F, 1.3F);
            boss.shake(true);
        }
    };

    /** The light went out under her nose. She does not know which way is up. */
    private final LairMove<Selenmoth> daze = new LairMove<>(this, "daze", 8, 92, 24, 16) {
        @Override
        public void windup(int t) {
            if (t == 0) {
                boss.say(SoundEvents.PHANTOM_DEATH, 4F, 1.1F);
                boss.burst(ParticleTypes.CLOUD, boss.body.now.chest, 30, 1, 0.05);
                boss.aloft(false);
            }
        }

        @Override
        public void active(int t) {
            if (t % 16 == 8) boss.say(SoundEvents.PHANTOM_FLAP, 2F, 1.1F);
            if (boss.pain > boss.getMaxHealth() * 0.2F && t > 36) boss.nextStage();
        }

        @Override
        public void recover(int t) {
            if (t == 4) {
                boss.aloft(true);
                boss.wind(new Vec3(0, 0.2, 0));
            }
            if (t > 4) boss.hover(boss.position().add(0, 2, 0));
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
            boss.veil(false);
            boss.hover(boss.position().add(0, 1, 0));
        }

        @Override
        public void active(int t) {
            boss.wing(boss.middle().add(0, 3 + t * 0.09, 0), 0.25, 8, null);
            if (t % 11 == 0 && t / 11 < lamps.size()) MothLampBlock.light(boss.level(), lamps.get(t / 11), true);
            boss.burst(ParticleTypes.WHITE_ASH, boss.body.now.chest, 16, 1.6, 0.02);
        }

        @Override
        public void recover(int t) {
            boss.hover(boss.position());
            if (t != 20) return;
            boss.burst(ParticleTypes.FLASH, boss.body.now.chest, 1, 0, 0);
            boss.flare(boss.body.now.chest, 140, 1.6, 0.9);
            boss.burst(ParticleTypes.END_ROD, boss.body.now.chest, 160, 2.5, 0.12);
            boss.say(SoundEvents.AMETHYST_CLUSTER_BREAK, 4F, 0.5F);
            boss.end();
        }
    };

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(VEILED, false);
        entityData.define(DRINKS, false);
    }

    static Selenmoth lay(net.minecraft.world.level.ServerLevelAccessor level, BlockPos home) {
        return lay(ForlornFossil.SELENMOTH.get(), level, home);
    }
}
