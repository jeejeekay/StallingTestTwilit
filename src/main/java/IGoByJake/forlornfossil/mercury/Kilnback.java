package IGoByJake.forlornfossil.mercury;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.body.Crawler;
import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.boss.Act;
import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.boss.BossPart;
import IGoByJake.forlornfossil.boss.BossPhase;
import IGoByJake.forlornfossil.boss.LairMove;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.boss.Quarry;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.entity.Harm;
import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.entity.Ray;
import IGoByJake.forlornfossil.entity.Shot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * The Kilnback: a slug that has let a furnace grow on it.
 * <p>
 * Drawn into its shell it goes across the room like a thrown stone, and the slag it slings off sets behind it: a few of
 * those and the room is a maze. The slug itself takes no notice and crawls over the walls; for you they are what to hide
 * behind when it breathes out. There is water under the floor: knock the lid off a valve as it goes over, and one of the
 * three vents of the shell goes cold and it lies stunned. When the third is cold the shell cracks, and what comes out is
 * not slow any more.
 */
public class Kilnback extends Quarry {
    /** Which vents still burn, a bit for each; and whether it has lost its shell. */
    private static final EntityDataAccessor<Integer> LIT = SynchedEntityData.defineId(Kilnback.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BARE = SynchedEntityData.defineId(Kilnback.class, EntityDataSerializers.BOOLEAN);
    public static final double ARENA = 22;
    private static final int WALLS = 230, WATER = 0x9FD8FF, REST = 340;

    public final Crawler body = new Crawler(KilnBody.HIGH);
    private final Crawler.Frame frame = new Crawler.Frame();
    /** The feet of its walls, oldest first. */
    private final Deque<BlockPos> walls = new ArrayDeque<>();
    private Vec3 laid = Vec3.ZERO;
    private float sore;
    private double heat, heatO;

    public Kilnback(EntityType<? extends Kilnback> type, Level level) {
        super(type, level, 0xFF8A2A);
        noPhysics = true;                                          // it goes over what is in its way, see over()
        setNoGravity(true);
        barColour(BossEvent.BossBarColor.RED);
    }

    public static AttributeSupplier.Builder attributes() {
        return PhasedBoss.attributes().add(Attributes.MAX_HEALTH, 420).add(Attributes.ARMOR, 4);
    }

    // ------------------------------------------------------------------ body

    @Override
    protected BossPart[] createParts() {
        return new BossPart[]{new BossPart(this, 1.3F, 1.2F), new BossPart(this, 3.4F, 3.0F), new BossPart(this, 1.9F, 1.0F), new BossPart(this, 1.8F, 1.0F)};
    }

    @Override
    protected void placeParts(BossPart[] parts) {
        if (body.now.foot[0] == null) return;
        parts[0].middle(body.now.head);
        parts[1].middle(bare() ? body.now.foot[3].add(0, 0.6, 0) : body.now.shell);
        parts[2].middle(body.now.foot[1]);
        parts[3].middle(body.now.foot[6]);
    }

    @Override
    protected void live(String move, int stage, double t, double n) {
        KilnBody.pose(body, move, stage, t, n, asleep(), bare(), side(), tickCount);
        body.tick(position(), getYRot(), Mth.wrapDegrees(yHeadRot - getYRot()), this::ground);
        heatO = heat;
        heat = Mth.lerp(0.12, heat, move.equals("bellows") || move.equals("steam") || move.equals("spin") || move.equals("heart") ? 1 : 0);
        if (!level().isClientSide || asleep() || bare()) return;
        for (int i = 0; i < 3; i++) if ((lit() >> i & 1) != 0 && random.nextInt(5) == 0) {
            Vec3 at = KilnBody.vent(body.now, i);
            level().addParticle(ParticleTypes.SMOKE, at.x, at.y + 0.3, at.z, 0, 0.06, 0);
        }
        Vec3 top = KilnBody.onShell(body.now, new Vec3(0, 2.4, -0.4));
        level().addParticle(lit() == 0 ? ParticleTypes.CLOUD : ParticleTypes.LARGE_SMOKE, top.x, top.y, top.z, 0, 0.08, 0);
    }

    @Override
    public void draw(float partial, float age, Pieces.Sink out) {
        if (!body.ready()) return;
        frame.between(body.before, body.now, partial);
        KilnBody.place(frame, age, asleep() ? 0.15 : 0.85, asleep() ? 0 : lit(), bare(), Mth.lerp(partial, heatO, heat), out);
    }

    @Override
    protected int turnWeight() {
        return bare() ? 5 : 11;
    }

    @Override
    protected double arena() {
        return ARENA;
    }

    @Override
    protected double wakesAt() {
        return 9;
    }

    @Override
    protected BossMove<?> waking() {
        return wake;
    }

    @Override
    protected BossMove<?> dies() {
        return death;
    }

    public int lit() {
        return entityData.get(LIT);
    }

    public boolean bare() {
        return entityData.get(BARE);
    }

    @Override
    protected void roused() {
        for (int i = 0; i < 5; i++) {
            double a = i * Math.PI * 2 / 5 + 0.3;
            Prop.put(this, Prop.Kind.VENT, floor(middle().add(Math.cos(a) * 11, 0, Math.sin(a) * 11)), 0).state(1);
        }
        laid = position();
    }

    @Override
    protected void settled() {
        entityData.set(LIT, 7);
        entityData.set(BARE, false);
        walls.clear();
        sore = 0;
    }

    // ------------------------------------------------------------------ its trail

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (asleep() || isRemoved()) return;
        over();
        if (dying()) return;
        Vec3 tail = body.now.foot[bare() ? 5 : 6];
        if (tail == null || tail.subtract(laid).horizontalDistance() < 1.1 || doing("spin") || doing("slam")) return;
        laid = tail;
        Field.pool(this, floor(tail), 1.1, bare() ? 90 : 50, glow, 0).of(Field.FIRE).touches(10, this::sears);
    }

    /** A slug: up one side of a wall and down the other. */
    private void over() {
        double y = 0, near = getY();
        for (int i = -1; i <= 1; i++) {
            Vec3 at = position().add(forward().scale(i * 0.9));
            y += ground(at.x, at.z, Math.min(near, middle().y + 2)) / 3;
        }
        if (doing("spin")) y = middle().y;
        setPos(getX(), Mth.clamp(Mth.lerp(0.3, near, y), middle().y, middle().y + 3), getZ());
    }

    private void sears(LivingEntity e) {
        if (strike(e, 3, Vec3.ZERO)) e.setSecondsOnFire(3);
    }



    private void wall(BlockPos foot, int high) {
        Vec3 at = Vec3.atBottomCenterOf(foot);
        if (!level().getBlockState(foot).isAir() && level().getBlockState(foot).getBlock() != Blocks.LIGHT || walls.contains(foot) || at.distanceTo(position()) < 1.9) return;
        if (level().getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(foot).expandTowards(0, high - 1, 0).inflate(0.5), e -> e != this).size() > 0 || props(Prop.Kind.VENT).stream().anyMatch(p -> p.position().distanceTo(at) < 1.8)) return;
        for (int y = 0; y < high; y++) {
            BlockPos p = foot.above(y);
            if (level().getBlockState(p).isAir() || level().getBlockState(p).is(Blocks.LIGHT)) mess.set(level(), p, y == 0 && random.nextInt(3) == 0 ? Blocks.MAGMA_BLOCK.defaultBlockState() : random.nextInt(3) == 0 ? Blocks.SMOOTH_BASALT.defaultBlockState() : Blocks.BASALT.defaultBlockState());
        }
        walls.add(foot);
        while (walls.size() > WALLS) crumble(walls.poll());
    }

    private void crumble(BlockPos foot) {
        for (int y = 0; y < 3; y++) {
            BlockPos p = foot.above(y);
            BlockState s = level().getBlockState(p);
            if (!s.isAir()) burst(new BlockParticleOption(ParticleTypes.BLOCK, s), Vec3.atCenterOf(p), 6, 0.3, 0.1);
            mess.undo(level(), p);
        }
    }

    public int walls() {
        return walls.size();
    }

    // ------------------------------------------------------------------ water

    /** A valve is struck: up it goes, for a few seconds. */
    @Override
    public boolean touched(Prop prop, LivingEntity by) {
        if (prop.kind() != Prop.Kind.VENT) return false;
        if (prop.state() != 1) return true;
        prop.state(0);
        Vec3 at = prop.position();
        say(SoundEvents.IRON_TRAPDOOR_OPEN, 3F, 0.6F);
        level().playSound(null, prop.blockPosition(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, getSoundSource(), 3F, 0.7F);
        Field.column(this, at, 1.5, 7, 90, WATER).touches(1, e -> {
            e.clearFire();
            e.fallDistance = 0;
            if (e.getY() < at.y + 6) Harm.shove(e, new Vec3(e.getDeltaMovement().x * 0.9, 0.42, e.getDeltaMovement().z * 0.9));
        });
        opened.add(new Open(prop, tickCount));
        return true;
    }

    private record Open(Prop valve, int since) {
    }

    private final List<Open> opened = new java.util.ArrayList<>();

    /** Water on hot stone. */
    private void waters() {
        opened.removeIf(o -> {
            if (o.valve.isRemoved()) return true;
            int t = tickCount - o.since;
            if (t > REST) {
                o.valve.state(1);
                return true;
            }
            if (t < 90) {
                if (t % 3 == 0) burst(ParticleTypes.SPLASH, o.valve.position().add(0, 2.5, 0), 20, 0.8, 0.3);
                if (o.valve.position().subtract(position()).horizontalDistance() < 3 || body.now.shell.subtract(o.valve.position()).horizontalDistance() < 2.8) quench();
            }
            return false;
        });
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && !asleep() && !isRemoved() && !dying()) waters();
    }

    private void quench() {
        if (bare() || doing("quenched") || doing("crack") || doing("wake")) return;
        int left = lit(), off = Integer.lowestOneBit(left);
        entityData.set(LIT, left & ~off);
        lands();
        say(SoundEvents.LAVA_EXTINGUISH, 5F, 0.5F);
        say(SoundEvents.GENERIC_EXTINGUISH_FIRE, 5F, 0.5F);
        burst(ParticleTypes.CLOUD, body.now.shell, 120, 1.6, 0.15);
        shake(true);
        if (lit() == 0) take(Math.max(1, getHealth() - getMaxHealth() * 0.49F), null);          // that was the last: it cracks
        else {
            side(random.nextBoolean() ? 1 : -1);
            startMove(quenched);
            take(getMaxHealth() * 0.05F, null);
        }
    }

    // ------------------------------------------------------------------ the fight

    @Override
    protected List<BossPhase<?>> createPhases() {
        return List.of(new Act<>(this, "banked", 0.8, this::choose, this::creep, () -> { }), new Act<>(this, "stoked", 0.5, this::choose, this::creep, () -> {
            if (!doing("quenched")) startMove(spin);
        }), new Act<>(this, "bare", -1, this::choose, this::creep, () -> startMove(crack)));
    }

    private void creep() {
        Vec3 p = prey();
        if (bare()) {
            prowl(p, 7, 0.36, 9);
            return;
        }
        Vec3 d = p.subtract(position()).multiply(1, 0, 1);
        run(inside(p.add(d.normalize().yRot((float) Math.sin(tickCount * 0.013) * 1.3F).scale(5)), 2), 0.24 + 0.05 * phaseIndex(), 5);
        lookAt = p;
    }

    private BossMove<?> choose() {
        double far = prey().subtract(position()).horizontalDistance();
        boolean ahead = Math.abs(gap(prey())) < 60;
        int act = phaseIndex();
        if (bare()) {
            may(slough, 7);
            may(bite, far < 6 ? 8 : 2);
            may(heart, 5);
            may(spit, 4);
            return pick();
        }
        may(spit, far > 5 ? 6 : 2);
        may(bite, far < 6.5 && ahead ? 7 : 0);
        may(slam, far < 6 ? 6 : 1);
        may(steam, far < 7 && !ahead ? 7 : 2);
        may(spin, walls.size() < 60 ? 14 : 5 + act);
        may(bellows, far > 4 ? 3 + 3 * act : 1);
        return pick();
    }

    public boolean open() {
        return (doing("quenched") || doing("crack")) && stage() != BossMove.Stage.WINDUP;
    }

    private boolean shut() {
        return doing("spin") && stage() != BossMove.Stage.RECOVER || doing("crack") && stage() == BossMove.Stage.WINDUP;
    }

    @Override
    protected float suffers(DamageSource source, float amount, @Nullable Vec3 from) {
        if (doing("wake")) return 0;
        if (bare()) return amount * (struck() == 1 || meets(source, body.now.foot[3].add(0, 0.9, 0), 0.9) ? 1.25F : 0.9F);
        if (shut()) return glances(from, body.now.shell);
        boolean soft = struck() != 1 && struck() != -1 || meets(source, body.now.head, 0.8);
        if (!soft && !open()) {
            say(SoundEvents.BASALT_HIT, 2F, 0.6F);
            return amount * (0.45F - 0.1F * Integer.bitCount(lit()));
        }
        if (!open()) {
            sore += amount;
            if (sore > 34) {                                        // enough of that
                sore = 0;
                startMove(spin);
            }
        }
        return amount * (open() ? 1.6F : 0.9F);
    }

    @Override
    protected void wounded(DamageSource source, float amount) {
        burst(ParticleTypes.LAVA, body.now.head, 3, 0.3, 0);
        say(SoundEvents.STRIDER_HURT, 1.6F, 0.5F);
    }

    private Vec3 mouth() {
        return body.now.head.add(body.now.headWay.scale(0.7));
    }

    private final LairMove<Kilnback> wake = new LairMove<>(this, "wake", 40, 30, 16, 12) {
        @Override
        public void windup(int t) {
            if (t % 10 == 0) boss.say(SoundEvents.BASALT_BREAK, 3F, 0.4F);
            if (t == 24) boss.say(SoundEvents.FIRECHARGE_USE, 4F, 0.4F);
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 3);
            if (t != 14) return;
            boss.say(SoundEvents.RAVAGER_ROAR, 4F, 0.6F);
            boss.say(SoundEvents.STRIDER_RETREAT, 4F, 0.4F);
            boss.flare(boss.body.now.shell, 60, 1.3, 0.8);
            boss.shake(true);
        }
    };

    /** Gobs of slag. Where they hit they burn, and then they are in the way. */
    private final LairMove<Kilnback> spit = new LairMove<>(this, "spit", 16, KilnBody.GOB * 4, 12, 16) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 6);
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 4);
            if (t % KilnBody.GOB != 4) return;
            LivingEntity e = boss.nearest();
            Vec3 to = e == null ? prey() : e.position().add(e.getDeltaMovement().multiply(10, 0, 10));
            int fan = phaseIndex() > 0 ? 1 : 0;
            for (int i = -fan; i <= fan; i++) {
                Vec3 at = boss.floor(boss.inside(to.add(boss.forward().yRot(1.57F).scale(i * 3.2)), 1));
                warn(at, 1.5, (int) (at.subtract(mouth()).horizontalDistance() / 0.6) + 2);
                Shot.fire(boss, Shot.Kind.CLINKER, mouth(), Shot.lob(Shot.Kind.CLINKER, mouth(), at, 0.6), 8).big(1.3F).lands((s, on) -> {
                    Vec3 f = boss.floor(s.position());
                    Field.pool(boss, f, 1.5, 40, glow, 0).of(Field.FIRE).touches(10, Kilnback.this::sears).ends(() -> {
                        if (!bare() && !dying()) wall(BlockPos.containing(f.x, boss.middle().y, f.z), 2);
                    });
                    boss.burst(ParticleTypes.LAVA, f, 14, 0.5, 0);
                    boss.burst(ParticleTypes.FLAME, f.add(0, 0.3, 0), 24, 0.6, 0.08);
                });
            }
            boss.say(SoundEvents.FIRECHARGE_USE, 3F, 0.6F);
        }
    };

    private final LairMove<Kilnback> bite = new LairMove<>(this, "bite", 13, KilnBody.BITE * 2, 12, 12) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 8);
            if (t == 1) warn(boss.position().add(prey().subtract(boss.position()).multiply(1, 0, 1).normalize().scale(4)), 1.5, 16);
            if (far() > 3.5) boss.run(prey(), bare() ? 0.5 : 0.24, 8);
        }

        @Override
        public void active(int t) {
            int q = t % KilnBody.BITE;
            if (q < 3 || q > 9) boss.turnTo(prey(), bare() ? 12 : 7);
            if (q == 1) {
                boss.dash(boss.forward().scale(bare() ? 0.9 : 0.35));
                boss.say(SoundEvents.STRIDER_EAT, 4F, 0.5F);
            }
            if (q == 6 && t < KilnBody.BITE) warn(boss.position().add(prey().subtract(boss.position()).multiply(1, 0, 1).normalize().scale(4)), 1.5, 12);
            if (q == 3) boss.burst(ParticleTypes.FLAME, mouth(), 22, 0.4, 0.1);
            if (q >= 3 && q <= 6) for (LivingEntity e : at(mouth(), 1.3)) if (boss.strike(e, 9, away(e, 0.6, 0.25))) e.setSecondsOnFire(2);
        }
    };

    /** Hitches the whole furnace up off its back, and lets it drop. */
    private final LairMove<Kilnback> slam = new LairMove<>(this, "slam", 24, 8, 18, 16) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 3);
            if (t == 1) warn(boss.position(), 4.2, 26);
            if (t % 8 == 2) boss.say(SoundEvents.CHAIN_PLACE, 3F, 0.4F);
        }

        @Override
        public void active(int t) {
            if (t != 3) return;
            hit(near(boss.position().add(0, 1, 0), 4.2, -1), 13, 1, 0.5);
            boss.quake(boss.position(), 13, 7);
            boss.say(SoundEvents.ANVIL_LAND, 5F, 0.3F);
            boss.burst(ParticleTypes.LAVA, boss.position().add(0, 0.3, 0), 40, 2.4, 0);
            boss.burst(ParticleTypes.LARGE_SMOKE, boss.position().add(0, 0.3, 0), 50, 2.6, 0.08);
        }
    };

    /** Draws in, and off it goes: straight, wall to wall, with a moment at each to take aim. Behind it the slag stands up. */
    private final LairMove<Kilnback> spin = new LairMove<>(this, "spin", 24, 260, 16, 18) {
        private static final int AIM = 13;
        private Vec3 way = Vec3.ZERO, from = Vec3.ZERO;
        private double far, gone, since;
        private int legs, wait;

        @Override
        public void start() {
            super.start();
            boss.side(boss.random.nextBoolean() ? 1 : -1);
            sore = legs = 0;
        }

        /** The next line: through where you are, square to the room or aslant, so that the lines make a maze. */
        private void aims(int ticks) {
            Vec3 d = prey().subtract(boss.position()).multiply(1, 0, 1), m = boss.position().subtract(boss.middle()).multiply(1, 0, 1);
            Vec3 best = Vec3.ZERO, last = legs == 0 ? Vec3.ZERO : way;
            double most = -9;
            for (int i = 0; i < 8; i++) {
                Vec3 w = new Vec3(1, 0, 0).yRot((float) (Math.PI / 4 * i));
                double run = run(m, w), fits = d.lengthSqr() < 0.1 ? 0 : d.normalize().dot(w);
                if (run < 9 || Math.abs(w.dot(last)) > 0.95) continue;                // never back down its own wall
                if (fits > most) {
                    most = fits;
                    best = w;
                }
            }
            way = best.lengthSqr() < 0.1 ? m.normalize().scale(-1) : best;
            far = run(m, way);
            from = boss.position();
            gone = since = 0;
            wait = ticks;
            lane(from.add(way.scale(2)), from.add(way.scale(far)), 2.6, ticks, speed());
        }

        private double run(Vec3 m, Vec3 w) {
            double b = m.dot(w), r = ARENA - 1.4;
            return -b + Math.sqrt(Math.max(0, b * b - m.lengthSqr() + r * r));
        }

        private double speed() {
            return 1.15 + 0.2 * boss.phaseIndex();
        }

        @Override
        public void windup(int t) {
            if (t % 6 == 0) boss.say(SoundEvents.GRINDSTONE_USE, 3F, 0.4F + t * 0.02F);
            boss.burst(ParticleTypes.LAVA, boss.position().add(0, 0.4, 0), 2, 1.2, 0);
            if (t == 23 - AIM) aims(AIM);
        }

        @Override
        public void active(int t) {
            boss.held = true;
            if (t == 0) wait = 0;
            boss.burst(ParticleTypes.FLAME, boss.position().add(0, 0.4, 0), 5, 1.4, 0.12);
            if (wait > 0) {
                if (--wait == 0) boss.say(SoundEvents.FIRECHARGE_USE, 3F, 0.5F);
                return;
            }
            Vec3 a = boss.position();
            gone = Math.min(far, gone + speed());
            Vec3 b = from.add(way.scale(gone));
            boss.setPos(b.x, boss.middle().y, b.z);
            smash(b);
            for (LivingEntity e : boss.challengers()) if (off(a.add(0, 1, 0), b.add(0, 1, 0), e.position().add(0, 1, 0)) < 2.2 && boss.strike(e, 11, away(e, 1.2, 0.45))) e.setSecondsOnFire(3);
            // a wall along the line it has left, with a way through every so often
            for (; since < gone - 2.6; since += 0.8) {
                if (since < 2 || since % 9 > 6.4 || since > far - 2) continue;
                Vec3 at = from.add(way.scale(since));
                wall(BlockPos.containing(at.x, boss.middle().y, at.z), 2);
            }
            if (t % 4 == 0) boss.say(SoundEvents.BASALT_PLACE, 2F, 0.6F);
            if (gone < far) return;
            boss.say(SoundEvents.ANVIL_LAND, 2F, 0.6F);
            boss.burst(ParticleTypes.LAVA, b.add(0, 1, 0), 20, 1, 0);
            boss.shake(false);
            if (++legs > 3 + boss.phaseIndex()) boss.nextStage();
            else aims(AIM);
        }
    };

    /** Where it crosses a wall at speed it goes through: that is a door from now on. */
    private void smash(Vec3 at) {
        boolean any = false;
        for (BlockPos p : List.copyOf(walls)) if (Vec3.atBottomCenterOf(p).subtract(at).horizontalDistance() < 1.7) {
            walls.remove(p);
            crumble(p);
            any = true;
        }
        if (any) say(SoundEvents.BASALT_BREAK, 2F, 0.7F);
    }

    /** Every vent that is still lit blows off. The fewer that are, the more places there are to stand. */
    private final LairMove<Kilnback> steam = new LairMove<>(this, "steam", 10, 58, 10, 14) {
        @Override
        public void active(int t) {
            if (t == 0) {
                boss.say(SoundEvents.LAVA_EXTINGUISH, 4F, 0.4F);
                for (int i = 0; i < 3; i++) {
                    if ((lit() >> i & 1) == 0) continue;
                    int k = i;
                    Vec3 v = KilnBody.vent(boss.body.now, k), out = v.subtract(boss.body.now.shell).multiply(1, 0, 1).normalize();
                    lane(v, v.add(out.scale(8)), 1.8, 22, 2);
                    Ray.cast(boss, () -> {
                        if (!boss.doing("steam") || (lit() >> k & 1) == 0) return null;
                        Vec3 at = KilnBody.vent(boss.body.now, k), way = at.subtract(boss.body.now.shell).multiply(1, 0, 1).normalize();
                        return new Vec3[]{at, at.add(way.scale(8)).add(0, -at.y + boss.middle().y + 0.7, 0)};
                    }, 1.5, 22, 32, 0xE8EEF4, 6).through();
                }
            }
            if (t > 22) for (int i = 0; i < 3; i++) if ((lit() >> i & 1) != 0) {
                Vec3 at = KilnBody.vent(boss.body.now, i), way = at.subtract(boss.body.now.shell).multiply(1, 0, 1).normalize();
                blow(ParticleTypes.CLOUD, at, way.scale(0.8).add(0, -0.12, 0), 12);
            }
            if (t > 22) boss.turnTo(boss.position().add(boss.forward().yRot(0.6F * boss.side()).scale(5)), 1.4F);
            if (t % 9 == 0 && t > 20) boss.say(SoundEvents.FIRE_EXTINGUISH, 3F, 0.5F);
        }
    };

    private void blow(net.minecraft.core.particles.ParticleOptions kind, Vec3 at, Vec3 way, int n) {
        if (!(level() instanceof ServerLevel l)) return;
        for (int i = 0; i < n; i++) {
            Vec3 w = way.add((random.nextDouble() - 0.5) * 0.24, (random.nextDouble() - 0.5) * 0.16, (random.nextDouble() - 0.5) * 0.24);
            l.sendParticles(kind, at.x, at.y, at.z, 0, w.x, w.y, w.z, 0.8 + random.nextDouble() * 0.5);
        }
    }

    /** Is there anything between its mouth and this one? */
    private boolean sees(LivingEntity e) {
        return level().clip(new ClipContext(mouth(), e.position().add(0, e.getBbHeight() * 0.6, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
    }

    /** In, and the air shimmers. Out: fire, as far as the next wall. */
    private final LairMove<Kilnback> bellows = new LairMove<>(this, "bellows", 46, 56, 14, 20) {
        @Override
        public void windup(int t) {
            if (t < 22) boss.turnTo(prey(), 6);
            if (t % 14 == 0) boss.say(SoundEvents.PHANTOM_SWOOP, 3F, 0.3F);
            if (t == 20) {                                       // as far as it will reach, and how wide
                Vec3 w = prey().subtract(boss.position()).multiply(1, 0, 1).normalize();
                for (int i = -1; i <= 1; i++) lane(boss.position().add(w.scale(3)), boss.position().add(w.yRot(i * 0.4F).scale(14)), 2.2, 26, 1.2);
            }
            for (int i = 0; i < 6; i++) {
                Vec3 at = mouth().add(boss.body.now.headWay.yRot((boss.random.nextFloat() - 0.5F) * 1.2F).scale(4 + boss.random.nextDouble() * 6));
                blow(ParticleTypes.SMOKE, at, mouth().subtract(at).scale(0.09), 1);
            }
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 1.4F);
            if (t % 7 == 0) boss.say(SoundEvents.BLAZE_SHOOT, 4F, 0.4F);
            Vec3 w = boss.body.now.headWay;
            blow(ParticleTypes.FLAME, mouth(), w.scale(0.95).add(0, -0.03, 0), 26);
            if (t % 3 == 0) blow(ParticleTypes.LARGE_SMOKE, mouth(), w.scale(0.6), 2);
            if (t < 5 || t % 5 != 0) return;
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = e.position().subtract(mouth()).multiply(1, 0, 1);
                if (d.length() < 14 && d.normalize().dot(w.multiply(1, 0, 1).normalize()) > 0.86 && sees(e) && boss.strike(e, 6, d.normalize().scale(0.35))) e.setSecondsOnFire(4);
            }
        }
    };

    private final LairMove<Kilnback> quenched = new LairMove<>(this, "quenched", 9, 100, 20, 16) {
        @Override
        public void active(int t) {
            boss.stars(boss.body.now.head);
            if (t % 20 == 4) boss.say(SoundEvents.STRIDER_HURT, 3F, 0.4F);
            if (t % 6 == 0) boss.burst(ParticleTypes.CLOUD, boss.body.now.shell, 5, 1, 0.03);
            if (boss.pain > boss.getMaxHealth() * 0.17F && t > 40) boss.nextStage();
        }
    };

    /** The shell goes. */
    private final LairMove<Kilnback> crack = new LairMove<>(this, "crack", 38, 44, 10, 10) {
        @Override
        public void windup(int t) {
            if (t % 7 == 0) {
                boss.say(SoundEvents.BASALT_BREAK, 4F, 0.4F + t * 0.01F);
                boss.flare(boss.body.now.shell, 14, 0.9, 0.6);
            }
        }

        @Override
        public void active(int t) {
            if (t != 0) return;
            entityData.set(BARE, true);
            entityData.set(LIT, 0);
            boss.say(SoundEvents.GENERIC_EXPLODE, 5F, 0.5F);
            boss.burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BASALT.defaultBlockState()), boss.body.now.shell, 200, 1.8, 0.5);
            boss.flare(boss.body.now.shell, 80, 1.7, 0.6);
            boss.quake(boss.position(), 12, 8);
            boss.shake(true);
            for (int i = 0; i < 9; i++) {
                Vec3 to = boss.anywhere(ARENA - 3);
                Shot.fire(boss, Shot.Kind.CLINKER, boss.body.now.shell, Shot.lob(Shot.Kind.CLINKER, boss.body.now.shell, to, 0.45), 8).big(1.4F).lands((s, on) -> Field.pool(boss, boss.floor(s.position()), 1.6, 80, glow, 0).of(Field.FIRE).touches(10, Kilnback.this::sears));
            }
            for (BlockPos p : List.copyOf(walls)) crumble(p);
            walls.clear();
        }
    };

    /** What is left of it, at a speed you had not expected, and the floor on fire behind it. */
    private final LairMove<Kilnback> slough = new LairMove<>(this, "slough", 14, 96, 12, 16) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 9);
            if (t == 1) lane(boss.position().add(boss.forward().scale(2)), prey(), 2, 14, 0.7);
            if (t == 3) boss.say(SoundEvents.STRIDER_RETREAT, 4F, 0.5F);
        }

        @Override
        public void active(int t) {
            Vec3 d = prey().subtract(boss.position()).multiply(1, 0, 1);
            Vec3 aim = (d.length() < 2.5 ? boss.forward() : d.normalize()).yRot((float) Math.sin(t * 0.27) * 0.7F);
            boss.run(boss.position().add(aim.scale(8)), 0.66, 9);
            if (hit(at(mouth(), 1.4), 9, 1.1, 0.4)) boss.say(SoundEvents.STRIDER_EAT, 4F, 0.4F);
        }
    };

    /** Stands up on its tail, and the heart beats: three rings, and slag coming down between them. */
    private final LairMove<Kilnback> heart = new LairMove<>(this, "heart", 18, 72, 14, 20) {
        @Override
        public void active(int t) {
            boss.turnTo(prey(), 4);
            if (t % 24 == 6) {
                boss.say(SoundEvents.WARDEN_HEARTBEAT, 5F, 0.6F);
                boss.say(SoundEvents.FIRECHARGE_USE, 3F, 0.4F);
                boss.flare(boss.body.now.foot[3].add(0, 0.8, 0), 30, 1.1, 0.5);
                Field.ring(boss, boss.floor(boss.position()), 16, 32, glow, 7);
            }
            if (t % 8 != 0) return;
            Vec3 at = boss.floor(t % 24 == 0 ? prey() : boss.anywhere(ARENA - 3));
            warn(at, 1.7, 26);
            Shot.fire(boss, Shot.Kind.CLINKER, at.add(0, 19, 0), new Vec3(0, -0.15, 0), 9).lands((s, on) -> Field.pool(boss, boss.floor(s.position()), 1.4, 50, glow, 0).of(Field.FIRE).touches(10, Kilnback.this::sears));
        }
    };

    private final LairMove<Kilnback> death = new LairMove<>(this, "death", 32, 70, 10, 0) {
        @Override
        public void windup(int t) {
            if (t == 3) boss.say(SoundEvents.STRIDER_DEATH, 5F, 0.4F);
            if (t % 6 == 0) boss.burst(ParticleTypes.LAVA, boss.body.now.foot[3], 8, 0.6, 0);
        }

        @Override
        public void active(int t) {
            if (t % 8 == 0) boss.burst(ParticleTypes.LARGE_SMOKE, boss.body.now.foot[3], 12, 1, 0.03);
            if (t % 16 == 0) boss.say(SoundEvents.LAVA_EXTINGUISH, 3F, 0.4F);
        }

        @Override
        public void recover(int t) {
            if (t != 8) return;
            boss.flare(boss.body.now.foot[3], 80, 1.4, 0.8);
            boss.say(SoundEvents.GENERIC_EXPLODE, 3F, 0.6F);
            boss.end();
        }
    };

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(LIT, 7);
        entityData.define(BARE, false);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(BARE, phaseIndex() == 2);
        if (phaseIndex() == 2) entityData.set(LIT, 0);
        laid = position();
    }

    static Kilnback lay(net.minecraft.world.level.ServerLevelAccessor level, BlockPos home) {
        return lay(ForlornFossil.KILNBACK.get(), level, home);
    }
}
