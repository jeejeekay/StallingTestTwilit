package IGoByJake.forlornfossil.mercury;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.body.Strider;
import IGoByJake.forlornfossil.boss.Act;
import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.boss.BossPart;
import IGoByJake.forlornfossil.boss.BossPhase;
import IGoByJake.forlornfossil.boss.LairMove;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.boss.Quarry;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.entity.Ray;
import IGoByJake.forlornfossil.entity.Shot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The Meridian: a mantis in mirror plates that has made the Sun its weapon.
 * <p>
 * Blades slide off the plates. Its own light does not: there are six mirrors on the floor of its dial, and each sends
 * whatever falls on it the way it is turned. Stand behind one while the beam follows you, turn it on the mantis, and the
 * plates go white and burst. Its splinters can be struck back into it to the same end.
 */
public class Meridian extends Quarry {
    private static final EntityDataAccessor<Boolean> PLATED = SynchedEntityData.defineId(Meridian.class, EntityDataSerializers.BOOLEAN);
    /** While it has images of itself: what they stand round. */
    private static final EntityDataAccessor<Optional<BlockPos>> IMAGES = SynchedEntityData.defineId(Meridian.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    public static final double ARENA = 21, MIRRORS = 13;
    /** Ticks of its own light that burst the plates, and how long it goes without them. */
    private static final int HOT = 22, BARE = 560;
    private static final Vec3 NOWHERE = new Vec3(0, -30, 0);

    public final Strider body = new Strider(Strider.Build.MANTIS);
    private final Strider.Frame frame = new Strider.Frame(Strider.Build.MANTIS);
    private int heat, bare, cool;
    private double open, openO;

    public Meridian(EntityType<? extends Meridian> type, Level level) {
        super(type, level, 0xFFD860);
        barColour(BossEvent.BossBarColor.YELLOW);
        body.landing = this::foot;
    }

    public static AttributeSupplier.Builder attributes() {
        return PhasedBoss.attributes().add(Attributes.MAX_HEALTH, 380).add(Attributes.ARMOR, 6);
    }

    // ------------------------------------------------------------------ body

    @Override
    protected BossPart[] createParts() {
        return new BossPart[]{new BossPart(this, 1.2F, 1.0F), new BossPart(this, 1.3F, 2.0F), new BossPart(this, 1.8F, 1.4F), new BossPart(this, 1.4F, 1.2F)};
    }

    @Override
    protected void placeParts(BossPart[] parts) {
        if (body.now.hip[0] == null) return;
        parts[0].middle(body.now.head);
        parts[1].middle(body.now.body.lerp(body.now.neck, 0.5));
        parts[2].middle(body.now.at(0, 0, -1));
        parts[3].middle(body.now.at(0, 0.3, -2.5));
    }

    @Override
    protected void live(String move, int stage, double t, double n) {
        MantisBody.pose(body, move, stage, t, n, asleep(), side(), tickCount);
        openO = open;
        open = Mth.lerp(0.14, open, asleep() || move.equals("shatter") || move.equals("death") ? 0 : move.equals("beam") || move.equals("dial") || move.equals("web") || move.equals("glass") || move.equals("wake") && stage == 1 ? 1 : 0.15);
        body.tick(position(), getYRot(), Mth.wrapDegrees(yHeadRot - getYRot()), this::ground);
    }

    @Override
    public void draw(float partial, float age, Pieces.Sink out) {
        if (!body.ready()) return;
        frame.between(body.before, body.now, partial);
        double o = Mth.lerp(partial, openO, open), glow = asleep() ? 0.1 : 0.8;
        MantisBody.place(frame, age, glow, plated(), o, out);
        BlockPos hub = entityData.get(IMAGES).orElse(null);
        if (hub == null) return;
        Vec3 c = Vec3.atBottomCenterOf(hub);
        for (int i = 1; i < 4; i++) {                               // the same thing again, a quarter of the way round
            int k = i;
            MantisBody.place(frame, age, glow, true, o, (name, at, way, up, wide, along, g) -> out.piece(name, round(at.subtract(c), k).add(c), round(way, k), round(up, k), wide, along, g));
        }
    }

    /** So many quarter turns. */
    private static Vec3 round(Vec3 v, int quarters) {
        return switch (quarters & 3) {
            case 1 -> new Vec3(-v.z, v.y, v.x);
            case 2 -> new Vec3(-v.x, v.y, -v.z);
            case 3 -> new Vec3(v.z, v.y, -v.x);
            default -> v;
        };
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return entityData.get(IMAGES).isPresent() ? getBoundingBox().inflate(50) : super.getBoundingBoxForCulling();
    }

    @Override
    protected SoundEvent footfall() {
        return SoundEvents.CHAIN_STEP;
    }

    @Override
    protected double heavy() {
        return 0.7;
    }

    @Override
    protected int turnWeight() {
        return 5;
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

    public boolean plated() {
        return entityData.get(PLATED);
    }

    public boolean imaged() {
        return entityData.get(IMAGES).isPresent();
    }

    private Vec3 chest() {
        return body.now.body.lerp(body.now.neck, 0.5);
    }

    private Vec3 lens() {
        return MantisBody.lens(body.now, open);
    }

    @Override
    protected void roused() {
        mirrors();
    }

    @Override
    protected void settled() {
        entityData.set(PLATED, true);
        entityData.set(IMAGES, Optional.empty());
        heat = bare = 0;
    }

    /** Puts up the ones that are missing, looking inward. */
    private void mirrors() {
        List<Prop> have = props(Prop.Kind.MIRROR);
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3 + Math.PI / 6;
            Vec3 at = middle().add(Math.cos(a) * MIRRORS, 0, Math.sin(a) * MIRRORS);
            if (have.stream().noneMatch(p -> p.position().distanceTo(at) < 2)) Prop.put(this, Prop.Kind.MIRROR, floor(at), Gait.yawOf(middle().subtract(at)));
        }
    }

    private void plates() {
        if (plated()) return;
        entityData.set(PLATED, true);
        heat = 0;
        say(SoundEvents.ARMOR_EQUIP_NETHERITE, 4F, 0.6F);
        say(SoundEvents.AMETHYST_BLOCK_RESONATE, 4F, 0.7F);
        flare(chest(), 30, 0.9, 0.5);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (asleep() || dying() || isRemoved()) return;
        if (!plated() && !doing("shatter") && ++bare > BARE) plates();
        if (heat > 0 && ++cool > 14) heat--;
    }

    // ------------------------------------------------------------------ light

    /** Its own light has found it. */
    private void scorch(int much) {
        cool = 0;
        if (doing("shatter") || dying()) return;
        if (!plated()) {
            if (tickCount % 5 == 0) take(3, null);
            return;
        }
        heat += much;
        if (tickCount % 3 == 0) flare(chest(), 6, 0.5, 0.8);
        if (tickCount % 6 == 0) say(SoundEvents.LAVA_EXTINGUISH, 2F, 1.2F + heat * 0.03F);
        if (heat >= HOT) bursts();
    }

    private void bursts() {
        heat = bare = 0;
        entityData.set(PLATED, false);
        images(false);
        say(SoundEvents.GLASS_BREAK, 5F, 0.4F);
        say(SoundEvents.GENERIC_EXPLODE, 3F, 1.2F);
        flare(chest(), 60, 1.6, 0.5);
        shake(true);
        for (int i = 0; i < 14; i++) Shot.fire(this, Shot.Kind.SPLINTER, chest(), new Vec3(0.55, 0.12, 0).yRot(i * 0.449F), 4).lives(26);
        side(random.nextBoolean() ? 1 : -1);
        startMove(shatter);
    }

    private void images(boolean on) {
        if (imaged() == on) return;
        entityData.set(IMAGES, on ? Optional.of(home) : Optional.empty());
        for (int i = 0; i < 4; i++) {
            Vec3 at = round(position().subtract(middle()), i).add(middle());
            burst(ParticleTypes.CLOUD, at.add(0, 1.6, 0), 30, 0.9, 0.05);
            flare(at.add(0, 1.6, 0), 16, 0.7, 0.4);
        }
        say(SoundEvents.ILLUSIONER_MIRROR_MOVE, 4F, 0.7F);
    }

    /**
     * Where a beam goes that starts here and points there: up to three mirrors catch it and send it on the way they face.
     * One that is nearly turned to the mantis finds it; one seen from behind just stops it.
     */
    public List<Vec3> trace(Vec3 from, Vec3 way, double length) {
        List<Vec3> all = new ArrayList<>(List.of(from));
        Prop last = null;
        for (int k = 0; k < 4; k++) {
            Vec3 a = all.get(all.size() - 1), b = a.add(way.scale(length));
            Prop hit = null;
            double near = length;
            for (Prop p : props(Prop.Kind.MIRROR)) {
                if (p == last) continue;
                AABB box = p.getBoundingBox().inflate(0.35, 0.3, 0.35);
                Vec3 at = box.contains(a) ? null : box.clip(a, b).orElse(null);
                if (at != null && at.distanceTo(a) < near) {
                    near = at.distanceTo(a);
                    hit = p;
                }
            }
            if (hit == null) {
                all.add(b);
                return all;
            }
            Vec3 at = a.add(way.scale(near + 0.5)), out = hit.faces();
            all.add(at);
            hit.state(6);
            if (out.dot(way) > 0.35) return all;
            Vec3 me = chest().subtract(at).normalize();
            way = me.multiply(1, 0, 1).normalize().dot(out) > 0.95 ? me : out;
            last = hit;
        }
        return all;
    }

    /** Burning segments for a path that is worked out afresh every tick. */
    private void burn(java.util.function.Supplier<List<Vec3>> path, java.util.function.BooleanSupplier on, double width, int warn, int live, float damage) {
        for (int i = 0; i < 4; i++) {
            int k = i;
            Ray r = Ray.cast(this, () -> {
                if (!on.getAsBoolean()) return null;
                List<Vec3> p = path.get();
                Vec3 hide = middle().add(NOWHERE);
                return k + 1 < p.size() ? new Vec3[]{p.get(k), p.get(k + 1)} : new Vec3[]{hide, hide.add(0, 0.01, 0)};
            }, width, warn, live, glow, damage).touches(e -> e.setSecondsOnFire(3));
            if (i > 0) r.through();
        }
    }

    // ------------------------------------------------------------------ the fight

    @Override
    protected List<BossPhase<?>> createPhases() {
        return List.of(new Act<>(this, "dawn", 0.67, this::choose, this::stalk, () -> { }), new Act<>(this, "noon", 0.34, this::choose, this::stalk, () -> {
            plates();
            mirrors();
            startMove(web);
        }), new Act<>(this, "dusk", -1, this::choose, this::stalk, () -> {
            plates();
            mirrors();
            startMove(mirage);
        }));
    }

    private void stalk() {
        int act = phaseIndex();
        prowl(prey(), 6.5, 0.24 + 0.06 * act, 7);
    }

    private BossMove<?> choose() {
        double far = prey().subtract(position()).horizontalDistance();
        int act = phaseIndex();
        may(reap, far < 6 ? 8 : 1);
        may(lunge, far > 4 && far < 11 ? 6 : 1);
        may(beam, 7);
        may(glass, far > 5 ? 4 : 2);
        may(volley, far > 5 ? 5 : 2);
        may(parry, act > 0 && far < 6 ? 5 : 0);
        may(vault, far < 4 ? 4 : 2);
        may(dial, act > 0 ? 4 : 1);
        if (act > 0) may(web, 4);
        if (act > 1) may(mirage, 5);
        return pick();
    }

    public boolean open() {
        return doing("shatter") && stage() != BossMove.Stage.WINDUP;
    }

    @Override
    public boolean returned(Shot shot, LivingEntity by) {
        if (shot.kind() != Shot.Kind.SPLINTER) return false;
        shot.turned(by, chest().subtract(shot.middle()).normalize().scale(1.2));
        say(SoundEvents.AMETHYST_CLUSTER_HIT, 2F, 1.4F);
        return true;
    }

    @Override
    protected float suffers(DamageSource source, float amount, @Nullable Vec3 from) {
        if (doing("wake")) return 0;
        if (source.getDirectEntity() instanceof Shot s && s.kind() == Shot.Kind.SPLINTER) {
            scorch(8);
            return plated() ? 2 : amount * 1.5F;
        }
        if (doing("parry") && stage() == BossMove.Stage.ACTIVE && !(source.getDirectEntity() instanceof Projectile)) {
            glances(from, chest());
            startMove(riposte);
            return 0;
        }
        if (imaged() && pain + amount > 16) {                       // that was the real one
            bursts();
            return amount;
        }
        if (!plated()) return amount * (open() ? 1.7F : 1.1F);
        say(SoundEvents.SHIELD_BLOCK, 1, 1.5F);
        return amount * 0.35F;
    }

    @Override
    protected void wounded(DamageSource source, float amount) {
        burst(ParticleTypes.CRIT, chest(), 8, 0.5, 0.2);
        if (!plated()) say(SoundEvents.SPIDER_HURT, 2F, 0.5F);
    }

    private final LairMove<Meridian> wake = new LairMove<>(this, "wake", 36, 30, 18, 12) {
        @Override
        public void windup(int t) {
            if (t % 7 == 2) boss.say(SoundEvents.CHAIN_PLACE, 3F, 0.5F + t * 0.01F);
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 5);
            if (t != 3) return;
            boss.say(SoundEvents.BEACON_ACTIVATE, 5F, 0.7F);
            boss.say(SoundEvents.SPIDER_AMBIENT, 4F, 0.4F);
            boss.flare(lens(), 60, 1.3, 0.5);
            boss.shake(true);
        }
    };

    /** Left, right, and later left and right again, a step with each. */
    private final LairMove<Meridian> reap = new LairMove<>(this, "reap", 14, MantisBody.CUT * 4, 10, 12) {
        @Override
        public void start() {
            super.start();
            boss.side(boss.random.nextBoolean() ? 1 : -1);
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 9);
            if (far() > 3.6) boss.run(prey(), 0.4, 9);
        }

        @Override
        public void active(int t) {
            int q = t % MantisBody.CUT;
            if (t >= MantisBody.CUT * (2 + boss.phaseIndex())) {
                boss.nextStage();
                return;
            }
            boss.turnTo(prey(), 6);
            if (q == 1) {
                boss.dash(boss.forward().scale(Mth.clamp((far() - 2.4) * 0.16, 0, 0.6)));
                boss.say(SoundEvents.PLAYER_ATTACK_SWEEP, 3F, 0.8F);
            }
            if (q == MantisBody.LANDS) hit(near(boss.position().add(boss.forward().scale(0.8)).add(0, 1.2, 0), 3.5, 0.25), 8, 0.5, 0.2);
        }
    };

    /** Folded, quite still; then it is where you were. */
    private final LairMove<Meridian> lunge = new LairMove<>(this, "lunge", 18, 13, 12, 14) {
        private Vec3 way = Vec3.ZERO;

        @Override
        public void windup(int t) {
            if (t < 14) boss.turnTo(prey(), 10);
            way = boss.forward();
            if (t == 12) {
                boss.flare(boss.body.now.head, 8, 0.4, 0.6);
                boss.say(SoundEvents.AMETHYST_BLOCK_CHIME, 4F, 1.8F);
            }
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.dash(way.scale(1.75));
                boss.say(SoundEvents.TRIDENT_RIPTIDE_1, 3F, 1.4F);
            }
            if (t < 7) hit(at(boss.position().add(way.scale(2.4)).add(0, 1.1, 0), 1.6), 12, 1, 0.35);
        }
    };

    /** The sun, through the disc, after you. It is slow to turn: that is what the mirrors are for. */
    private final LairMove<Meridian> beam = new LairMove<>(this, "beam", 26, 104, 14, 18) {
        private Vec3 way = Vec3.ZERO;
        private List<Vec3> path = List.of(Vec3.ZERO, Vec3.ZERO);

        private void aim(double most) {
            LivingEntity e = boss.nearest();
            Vec3 want = (e == null ? prey().add(0, 1, 0) : e.position().add(0, e.getBbHeight() * 0.45, 0)).subtract(lens()).normalize();
            if (way.lengthSqr() < 0.01) way = want;
            double off = Math.acos(Mth.clamp(way.dot(want), -1, 1)), turn = Math.toRadians(most);
            way = off < turn ? want : way.lerp(want, turn / off).normalize();
            path = trace(lens(), way, 34);
        }

        @Override
        public void start() {
            super.start();
            way = Vec3.ZERO;
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 7);
            aim(8);
            if (t == 2) {
                boss.say(SoundEvents.BEACON_POWER_SELECT, 4F, 1.4F);
                burn(() -> path, () -> boss.doing("beam") && boss.stage() != BossMove.Stage.RECOVER, 0.55, 24, 106, 6);
            }
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 5);
            aim(1.7 + 0.35 * boss.phaseIndex());
            if (t % 12 == 0) boss.say(SoundEvents.BEACON_AMBIENT, 4F, 1.7F);
            for (int k = 1; k + 1 < path.size(); k++) if (off(path.get(k), path.get(k + 1), chest()) < 1.5) {
                scorch(1);
                break;
            }
            if (!path.isEmpty() && t % 4 == 0) boss.burst(ParticleTypes.LAVA, path.get(path.size() - 1), 1, 0.1, 0);
        }
    };

    /** A bright spot on the floor, and then what it was the focus of. */
    private final LairMove<Meridian> glass = new LairMove<>(this, "glass", 14, 66, 10, 14) {
        @Override
        public void active(int t) {
            boss.turnTo(prey(), 4);
            if (t % 13 != 0) return;
            int n = boss.phaseIndex() > 1 ? 3 : 1;
            for (int i = 0; i < n; i++) {
                Vec3 at = boss.floor(boss.inside(i == 0 ? prey() : prey().add(new Vec3(4.5, 0, 0).yRot(t * 0.4F + i * 3.14F)), 0.5));
                Field.mark(boss, at, 1.5, 20, glow, 0);
                Ray.cast(boss, () -> new Vec3[]{at.add(0, 24, 0), at}, 1.3, 20, 12, glow, 8).through().touches(e -> e.setSecondsOnFire(3));
            }
            boss.say(SoundEvents.AMETHYST_BLOCK_CHIME, 4F, 0.7F + t * 0.01F);
        }
    };

    /** Fans of mirror splinters. Every one of them can be sent back. */
    private final LairMove<Meridian> volley = new LairMove<>(this, "volley", 14, 36, 10, 12) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 8);
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 6);
            if (t % 12 != 6) return;
            int n = 2 + boss.phaseIndex();
            Vec3 from = chest().add(boss.forward().scale(1.2)), to = prey().add(0, 1, 0).subtract(from).normalize();
            for (int i = -n; i <= n; i++) Shot.fire(boss, Shot.Kind.SPLINTER, from, to.yRot(i * 0.2F + (t / 12 % 2) * 0.1F).scale(0.68), 5).waits(5).lives(50);
            boss.say(SoundEvents.AMETHYST_CLUSTER_BREAK, 4F, 1.2F);
        }
    };

    /** Blades crossed, waiting for you to be impatient. */
    private final LairMove<Meridian> parry = new LairMove<>(this, "parry", 9, 44, 8, 8) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 10);
            if (t == 6) {
                boss.say(SoundEvents.TRIDENT_RETURN, 4F, 1.6F);
                boss.flare(chest().add(boss.forward()), 12, 0.4, 0.6);
            }
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 8);
        }
    };

    private final LairMove<Meridian> riposte = new LairMove<>(this, "riposte", 5, 9, 12, 12) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 16);
        }

        @Override
        public void active(int t) {
            if (t == 0) boss.say(SoundEvents.PLAYER_ATTACK_CRIT, 4F, 0.6F);
            if (t == 1) {
                boss.dash(boss.forward().scale(0.5));
                hit(near(boss.position().add(boss.forward()).add(0, 1.2, 0), 3.8, 0), 13, 1.4, 0.45);
            }
        }
    };

    /** Over you to the other side. */
    private final LairMove<Meridian> vault = new LairMove<>(this, "vault", 11, 17, 8, 2) {
        private Vec3 from = Vec3.ZERO, to = Vec3.ZERO;

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 8);
            if (t != 10) return;
            from = boss.position();
            Vec3 d = prey().subtract(from).multiply(1, 0, 1).normalize();
            to = boss.inside(prey().add(d.scale(5)), 1);
            boss.say(SoundEvents.PHANTOM_FLAP, 4F, 1.4F);
        }

        @Override
        public void active(int t) {
            boss.arc(from, to, (t + 1) / 17.0, 4);
            boss.turnTo(prey(), 18);
        }

        @Override
        public void recover(int t) {
            boss.lands();
            boss.turnTo(prey(), 14);
            if (t == 7) boss.startMove(boss.random.nextInt(3) == 0 ? volley : reap);
        }

        @Override
        public void stop() {
            boss.lands();
        }
    };

    /** The hands of the dial: from the middle out, at the height of your knees, round and round. */
    private final LairMove<Meridian> dial = new LairMove<>(this, "dial", 50, 150, 12, 20) {
        private double at;

        @Override
        public void windup(int t) {
            double far = boss.run(boss.middle(), 0.5, 10);
            if (t == 49 || far < 1.2 && t > 24) {
                Vec3 p = prey().subtract(boss.middle());
                at = Math.atan2(-p.z, p.x) - 0.6 - boss.random.nextDouble() * 0.4;       // over you, and then back over you
                int hands = 2 + boss.phaseIndex() / 2 * 2;
                for (int i = 0; i < hands; i++) {
                    double a = i * Math.PI * 2 / hands;
                    Ray.cast(boss, () -> !boss.doing("dial") || boss.stage() == BossMove.Stage.RECOVER ? null : new Vec3[]{boss.middle().add(0, 0.6, 0), boss.middle().add(new Vec3(ARENA + 1, 0.6, 0).yRot((float) (at + a)))}, 0.5, 28, 124, glow, 6).through().touches(e -> e.setSecondsOnFire(2));
                }
                boss.nextStage();
            }
        }

        @Override
        public void active(int t) {
            if (t > 26) at += (t < 88 ? 1 : -1) * (0.026 + 0.006 * boss.phaseIndex()) * Math.min(1, Math.abs(t - 88) / 14.0 + 0.1);        // it goes back on itself once
            if (t % 25 == 0) boss.say(SoundEvents.STONE_BUTTON_CLICK_ON, 5F, 0.5F);
            if (t % 14 == 0) boss.say(SoundEvents.BEACON_AMBIENT, 4F, 1.5F);
        }
    };

    /** All six mirrors are drawn into it: a star of light from one to the other, and then the other star. */
    private final LairMove<Meridian> web = new LairMove<>(this, "web", 24, 150, 12, 20) {
        @Override
        public void windup(int t) {
            boss.turnTo(boss.middle(), 5);
            if (t == 4) boss.say(SoundEvents.BEACON_ACTIVATE, 5F, 1.2F);
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 4);
            if (t % 50 != 0) return;
            List<Prop> all = new ArrayList<>(props(Prop.Kind.MIRROR));
            all.sort(java.util.Comparator.comparingDouble(p -> Math.atan2(p.getZ() - boss.middle().z, p.getX() - boss.middle().x)));
            int n = all.size(), skip = t % 100 == 0 ? 2 : boss.phaseIndex() > 1 ? 3 : 1;
            for (int i = 0; i < n; i++) {
                Prop a = all.get(i), b = all.get((i + skip) % n);
                if (a == b || skip == 3 && i >= n / 2) continue;
                Ray.cast(boss, () -> a.isRemoved() || b.isRemoved() || !boss.doing("web") ? null : new Vec3[]{a.position().add(0, 0.8, 0), b.position().add(0, 0.8, 0)}, 0.45, 26, 18, glow, 7).through().touches(e -> e.setSecondsOnFire(2));
                a.state(40);
            }
            if (t % 100 == 50 && boss.nearest() != null) Field.mark(boss, boss.floor(prey()), 2, 26, glow, 7);
        }
    };

    /** Four of it. Only one has a weight, and a shadow. */
    private final LairMove<Meridian> mirage = new LairMove<>(this, "mirage", 30, 138, 14, 20) {
        private Vec3 way = Vec3.ZERO;

        @Override
        public void windup(int t) {
            Vec3 d = boss.position().subtract(boss.middle()).multiply(1, 0, 1), out = d.length() < 1 ? boss.forward() : d.normalize();
            boss.run(boss.middle().add(out.scale(13)), 0.6, 11);
            if (t == 26) images(true);
        }

        @Override
        public void active(int t) {
            int q = t % 46;
            Vec3 d = boss.position().subtract(boss.middle()).multiply(1, 0, 1);
            if (q < 24) {
                double a = Math.atan2(d.z, d.x) + (t / 46 % 2 == 0 ? 0.5 : -0.5);
                boss.run(boss.middle().add(Math.cos(a) * 13, 0, Math.sin(a) * 13), 0.62, 12);
                return;
            }
            if (q < 34) {                                           // all four turn inward
                boss.turnTo(boss.middle(), 18);
                way = boss.forward();
                if (q == 28) boss.say(SoundEvents.AMETHYST_BLOCK_CHIME, 5F, 1.8F);
                return;
            }
            if (q == 34) boss.say(SoundEvents.TRIDENT_RIPTIDE_2, 5F, 1.3F);
            boss.run(boss.position().add(way.scale(8)), 1.25, 6);
            for (int i = 0; i < 4; i++) {
                Vec3 at = round(boss.position().add(boss.forward().scale(1.6)).subtract(boss.middle()), i).add(boss.middle()).add(0, 1.1, 0);
                for (LivingEntity e : at(at, 1.7)) boss.strike(e, i == 0 ? 10 : 7, round(way, i).scale(0.8).add(0, 0.3, 0));
            }
        }

        @Override
        public void recover(int t) {
            if (t == 0) images(false);
        }

        @Override
        public void stop() {
            images(false);
        }
    };

    private final LairMove<Meridian> shatter = new LairMove<>(this, "shatter", 8, 96, 20, 14) {
        @Override
        public void active(int t) {
            if (t % 20 == 6) boss.say(SoundEvents.SPIDER_HURT, 3F, 0.4F);
            if (boss.pain > boss.getMaxHealth() * 0.2F && t > 30) boss.nextStage();
        }
    };

    private final LairMove<Meridian> death = new LairMove<>(this, "death", 30, 66, 10, 0) {
        @Override
        public void windup(int t) {
            if (t == 0) images(false);
            if (t % 6 == 0) boss.say(SoundEvents.GLASS_BREAK, 4F, 0.5F + t * 0.01F);
        }

        @Override
        public void active(int t) {
            if (t == 0) boss.say(SoundEvents.BEACON_DEACTIVATE, 5F, 0.5F);
            if (t % 9 == 0) boss.flare(chest(), 10, 0.6, 0.9);
        }

        @Override
        public void recover(int t) {
            if (t != 8) return;
            boss.flare(chest(), 90, 1.5, 0.8);
            boss.burst(ParticleTypes.END_ROD, chest(), 60, 1, 0.2);
            boss.say(SoundEvents.GLASS_BREAK, 5F, 0.3F);
            boss.end();
        }
    };

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(PLATED, true);
        entityData.define(IMAGES, Optional.empty());
    }

    static Meridian lay(net.minecraft.world.level.ServerLevelAccessor level, BlockPos home) {
        return lay(ForlornFossil.MERIDIAN.get(), level, home);
    }
}
