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
 * What it crawls on is molten where it has been, and a moment later it is a wall, so the longer it is about the less room
 * there is, and the better there is to hide behind when it breathes out. There is water under the floor: knock the lid off
 * a valve as it goes over, and one of the three vents of the shell goes cold and it lies stunned. When the third is cold
 * the shell cracks, and what comes out is not slow any more.
 */
public class Kilnback extends Quarry {
    /** Which vents still burn, a bit for each; and whether it has lost its shell. */
    private static final EntityDataAccessor<Integer> LIT = SynchedEntityData.defineId(Kilnback.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BARE = SynchedEntityData.defineId(Kilnback.class, EntityDataSerializers.BOOLEAN);
    public static final double ARENA = 22;
    private static final int WALLS = 120, WATER = 0x9FD8FF, REST = 340;

    public final Crawler body = new Crawler(KilnBody.HIGH);
    private final Crawler.Frame frame = new Crawler.Frame();
    /** The feet of its walls, oldest first. */
    private final Deque<BlockPos> walls = new ArrayDeque<>();
    private Vec3 laid = Vec3.ZERO;
    private float sore;
    private double heat, heatO;

    public Kilnback(EntityType<? extends Kilnback> type, Level level) {
        super(type, level, 0xFF8A2A);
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
        grind(doing("spin") ? 2.3 : 1.7);
        if (dying()) return;
        Vec3 tail = body.now.foot[bare() ? 5 : 6];
        if (tail == null || tail.subtract(laid).horizontalDistance() < 1.1 || doing("spin") || doing("slam")) return;
        laid = tail;
        Vec3 at = floor(tail);
        if (bare()) {
            Field.pool(this, at, 1.1, 90, glow, 0).touches(10, this::sears);
            return;
        }
        Field.pool(this, at, 1.1, 26, glow, 0).touches(10, this::sears).ends(() -> raise(at));
    }

    private void sears(LivingEntity e) {
        if (strike(e, 3, Vec3.ZERO)) e.setSecondsOnFire(3);
    }

    /** What it left there has set. */
    private void raise(Vec3 at) {
        if (bare() || dying() || asleep()) return;
        BlockPos c = BlockPos.containing(at.x, middle().y, at.z);
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-1, 0, -1), c.offset(1, 0, 1))) {
            double dx = p.getX() + 0.5 - at.x, dz = p.getZ() + 0.5 - at.z;
            if (dx * dx + dz * dz > 0.62) continue;
            wall(p.immutable(), 3);
        }
        level().playSound(null, c, SoundEvents.LAVA_EXTINGUISH, getSoundSource(), 0.7F, 0.7F);
    }

    private void wall(BlockPos foot, int high) {
        Vec3 at = Vec3.atBottomCenterOf(foot);
        if (!level().getBlockState(foot).isAir() && level().getBlockState(foot).getBlock() != Blocks.LIGHT || walls.contains(foot) || at.distanceTo(position()) < 2.4) return;
        if (level().getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(foot).expandTowards(0, high - 1, 0).inflate(0.8), e -> e != this).size() > 0 || props(Prop.Kind.VENT).stream().anyMatch(p -> p.position().distanceTo(at) < 1.8)) return;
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

    /** It goes through its own walls. Returns how many went. */
    private int grind(double reach) {
        int n = 0;
        for (BlockPos p : List.copyOf(walls)) if (Vec3.atBottomCenterOf(p).subtract(position()).horizontalDistance() < reach) {
            walls.remove(p);
            crumble(p);
            n++;
        }
        if (n > 0) say(SoundEvents.BASALT_BREAK, 2F, 0.7F);
        return n;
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
        if (lit() == 0) take(Math.max(1, getHealth() - getMaxHealth() * 0.33F), null);          // that was the last: it cracks
        else {
            side(random.nextBoolean() ? 1 : -1);
            startMove(quenched);
            take(getMaxHealth() * 0.05F, null);
        }
    }

    // ------------------------------------------------------------------ the fight

    @Override
    protected List<BossPhase<?>> createPhases() {
        return List.of(new Act<>(this, "banked", 0.67, this::choose, this::creep, () -> { }), new Act<>(this, "stoked", 0.34, this::choose, this::creep, () -> {
            if (!doing("quenched")) startMove(bellows);
        }), new Act<>(this, "bare", -1, this::choose, this::creep, () -> startMove(crack)));
    }

    private void creep() {
        Vec3 p = prey();
        if (bare()) {
            prowl(p, 7, 0.36, 9);
            return;
        }
        // across the room rather than at you, so that the walls go somewhere
        Vec3 d = p.subtract(position()).multiply(1, 0, 1);
        run(inside(p.add(d.normalize().yRot((float) Math.sin(tickCount * 0.013) * 1.3F).scale(7)), 2), 0.17 + 0.05 * phaseIndex(), 3);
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
        may(spin, 5 + act);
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
            int fan = bare() ? 1 : 0;
            for (int i = -fan; i <= fan; i++) {
                Vec3 at = to.add(boss.forward().yRot(1.57F).scale(i * 3.2));
                Shot.fire(boss, Shot.Kind.CLINKER, mouth(), Shot.lob(Shot.Kind.CLINKER, mouth(), at, 0.6), 8).lands((s, on) -> {
                    Vec3 f = boss.floor(s.position());
                    Field.pool(boss, f, 1.5, 40, glow, 0).touches(10, Kilnback.this::sears).ends(() -> {
                        if (!bare() && !dying()) wall(BlockPos.containing(f.x, boss.middle().y, f.z), 2);
                    });
                    boss.burst(ParticleTypes.LAVA, f, 8, 0.4, 0);
                });
            }
            boss.say(SoundEvents.FIRECHARGE_USE, 3F, 0.6F);
        }
    };

    private final LairMove<Kilnback> bite = new LairMove<>(this, "bite", 13, KilnBody.BITE * 2, 12, 12) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 8);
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
            if (q >= 3 && q <= 6) for (LivingEntity e : at(mouth(), 1.3)) if (boss.strike(e, 9, away(e, 0.6, 0.25))) e.setSecondsOnFire(2);
        }
    };

    /** Hitches the whole furnace up off its back, and lets it drop. */
    private final LairMove<Kilnback> slam = new LairMove<>(this, "slam", 24, 8, 18, 16) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 3);
            if (t % 8 == 2) boss.say(SoundEvents.CHAIN_PLACE, 3F, 0.4F);
        }

        @Override
        public void active(int t) {
            if (t != 3) return;
            hit(near(boss.position().add(0, 1, 0), 4.2, -1), 13, 1, 0.5);
            boss.quake(boss.position(), 13, 7);
            boss.say(SoundEvents.ANVIL_LAND, 5F, 0.3F);
            for (BlockPos p : List.copyOf(walls)) if (boss.random.nextInt(3) == 0) {         // the shock brings some of them down
                walls.remove(p);
                crumble(p);
            }
        }
    };

    /** Draws in, and off it goes over the floor from wall to wall. Its own walls slow it; water stops it dead. */
    private final LairMove<Kilnback> spin = new LairMove<>(this, "spin", 24, 150, 16, 18) {
        private Vec3 way = Vec3.ZERO;
        private double fast;
        private int turns;

        @Override
        public void start() {
            super.start();
            boss.side(boss.random.nextBoolean() ? 1 : -1);
            sore = 0;
        }

        @Override
        public void windup(int t) {
            if (t % 6 == 0) boss.say(SoundEvents.GRINDSTONE_USE, 3F, 0.4F + t * 0.02F);
            way = prey().subtract(boss.position()).multiply(1, 0, 1).normalize();
            fast = 0.62 + 0.1 * boss.phaseIndex();
            turns = 0;
        }

        @Override
        public void active(int t) {
            boss.held = true;
            fast -= 0.0016;
            int broke = grind(2.4);
            fast -= broke * 0.012;
            Vec3 to = boss.position().add(way.scale(fast));
            Vec3 out = to.subtract(boss.middle()).multiply(1, 0, 1);
            if (out.length() > ARENA - 1.2 && out.dot(way) > 0) {
                Vec3 n = out.normalize(), back = way.subtract(n.scale(2 * way.dot(n))), at = prey().subtract(boss.position()).multiply(1, 0, 1).normalize();
                way = back.lerp(at, 0.55).normalize();
                boss.say(SoundEvents.ANVIL_LAND, 3F, 0.6F);
                boss.shake(false);
                if (++turns > 4 + boss.phaseIndex()) boss.nextStage();
                return;
            }
            boss.setPos(to.x, boss.ground(to.x, to.z, boss.middle().y + 0.3), to.z);
            if (fast < 0.3) boss.nextStage();
            hit(near(boss.position().add(0, 1, 0), 2.6, -1), 11, 1.4, 0.45);
            if (t % 5 == 0) {
                boss.say(SoundEvents.GRINDSTONE_USE, 2F, 0.6F);
                boss.burst(ParticleTypes.LAVA, boss.position().add(0, 0.4, 0), 4, 1.4, 0);
            }
        }
    };

    /** Every vent that is still lit blows off. The fewer that are, the more places there are to stand. */
    private final LairMove<Kilnback> steam = new LairMove<>(this, "steam", 10, 58, 10, 14) {
        @Override
        public void active(int t) {
            if (t == 0) {
                boss.say(SoundEvents.LAVA_EXTINGUISH, 4F, 0.4F);
                for (int i = 0; i < 3; i++) {
                    if ((lit() >> i & 1) == 0) continue;
                    int k = i;
                    Ray.cast(boss, () -> {
                        if (!boss.doing("steam") || (lit() >> k & 1) == 0) return null;
                        Vec3 at = KilnBody.vent(boss.body.now, k), way = at.subtract(boss.body.now.shell).multiply(1, 0, 1).normalize();
                        return new Vec3[]{at, at.add(way.scale(8)).add(0, -at.y + boss.middle().y + 0.7, 0)};
                    }, 1.5, 22, 32, 0xE8EEF4, 6).through();
                }
            }
            if (t > 22 && t % 2 == 0) for (int i = 0; i < 3; i++) if ((lit() >> i & 1) != 0) {
                Vec3 at = KilnBody.vent(boss.body.now, i), way = at.subtract(boss.body.now.shell).multiply(1, 0, 1).normalize();
                blow(ParticleTypes.CLOUD, at, way.scale(0.7).add(0, -0.1, 0), 4);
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

    /** In: it drags at you. Out: fire, as far as the next wall. */
    private final LairMove<Kilnback> bellows = new LairMove<>(this, "bellows", 46, 56, 14, 20) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 4);
            if (t % 14 == 0) boss.say(SoundEvents.PHANTOM_SWOOP, 4F, 0.3F);
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = mouth().subtract(e.position());
                if (d.length() > 16 || d.length() < 3 || !sees(e)) continue;
                e.setDeltaMovement(e.getDeltaMovement().add(d.normalize().multiply(0.055, 0.01, 0.055)));
                e.hurtMarked = true;
            }
            for (int i = 0; i < 2; i++) {
                Vec3 at = mouth().add(boss.body.now.headWay.yRot((boss.random.nextFloat() - 0.5F) * 1.2F).scale(4 + boss.random.nextDouble() * 6));
                blow(ParticleTypes.SMOKE, at, mouth().subtract(at).scale(0.09), 1);
            }
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 2.2F);
            if (t % 7 == 0) boss.say(SoundEvents.BLAZE_SHOOT, 4F, 0.4F);
            Vec3 w = boss.body.now.headWay;
            blow(ParticleTypes.FLAME, mouth(), w.scale(0.85).add(0, -0.03, 0), 9);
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
                Shot.fire(boss, Shot.Kind.CLINKER, boss.body.now.shell, Shot.lob(Shot.Kind.CLINKER, boss.body.now.shell, to, 0.45), 8).big(1.4F).lands((s, on) -> Field.pool(boss, boss.floor(s.position()), 1.6, 80, glow, 0).touches(10, Kilnback.this::sears));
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
            Field.mark(boss, at, 1.7, 26, glow, 0);
            Shot.fire(boss, Shot.Kind.CLINKER, at.add(0, 19, 0), new Vec3(0, -0.15, 0), 9).lands((s, on) -> Field.pool(boss, boss.floor(s.position()), 1.4, 50, glow, 0).touches(10, Kilnback.this::sears));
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
