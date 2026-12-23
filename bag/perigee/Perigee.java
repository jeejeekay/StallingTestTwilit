package IGoByJake.forlornfossil.orbit;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.body.Wings;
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
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import javax.annotation.Nullable;
import java.util.List;
import java.util.ArrayList;

/**
 * Perigee: a vulture put together out of dead satellites, circling at the lowest point of an orbit that is running out.
 * <p>
 * It fights with the ground itself. What it launches feeds it power and burns you from above; shoot those down and it
 * blacks out. What you stand on it tears loose, piece by piece, and throws. In the end it comes down burning, and
 * whatever it lands on goes with it.
 */
public class Perigee extends Quarry {
    private static final EntityDataAccessor<Boolean> BURNS = SynchedEntityData.defineId(Perigee.class, EntityDataSerializers.BOOLEAN);
    public static final double ARENA = 24;

    public final Wings body = new Wings(Wings.Build.VULTURE);
    private final Wings.Frame frame = new Wings.Frame(Wings.Build.VULTURE);
    /** The rafts it has torn out, by their number in {@link WreckField#RAFTS}. */
    private final List<Integer> gone = new ArrayList<>();
    private int raft = -1, sky;
    private Vec3 aim = Vec3.ZERO;

    public Perigee(EntityType<? extends Perigee> type, Level level) {
        super(type, level, 0x5E9CFF);
        barColour(BossEvent.BossBarColor.BLUE);
        body.landing = this::foot;
    }

    public static AttributeSupplier.Builder attributes() {
        return PhasedBoss.attributes().add(Attributes.MAX_HEALTH, 380).add(Attributes.ARMOR, 7);
    }

    // ------------------------------------------------------------------ body

    @Override
    protected BossPart[] createParts() {
        return new BossPart[]{new BossPart(this, 1.4F, 1.3F), new BossPart(this, 2.0F, 1.8F), new BossPart(this, 1.6F, 1.5F), new BossPart(this, 2.4F, 1.0F), new BossPart(this, 2.4F, 1.0F)};
    }

    @Override
    protected void placeParts(BossPart[] parts) {
        if (body.now.wing[0][2] == null) return;
        parts[0].middle(body.now.head);
        parts[1].middle(body.now.chest);
        parts[2].middle(body.now.hips);
        for (int s = 0; s < 2; s++) parts[3 + s].middle(body.now.wing[s][1].lerp(body.now.wing[s][2], 0.5));
    }

    @Override
    protected void live(String move, int stage, double t, double n) {
        PerigeeBody.pose(body, move, stage, t, n, asleep(), side(), tickCount);
        body.tick(position(), getYRot(), Mth.wrapDegrees(yHeadRot - getYRot()), this::ground);
        if (!level().isClientSide || !entityData.get(BURNS)) return;
        for (int i = 0; i < 5; i++) {
            Vec3 at = body.now.chest.add(random.nextGaussian() * 0.9, random.nextGaussian() * 0.9, random.nextGaussian() * 0.9);
            level().addParticle(i < 3 ? ParticleTypes.FLAME : ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 0, 0.12, 0);
        }
    }

    @Override
    public void draw(float partial, float age, Pieces.Sink out) {
        if (!body.ready()) return;
        frame.between(body.before, body.now, partial);
        boolean out2 = doing("blackout") && stage() != BossMove.Stage.RECOVER || asleep();
        PerigeeBody.place(frame, age, out2 ? (random.nextInt(9) == 0 && !asleep() ? 0.7 : 0.05) : 0.9, entityData.get(BURNS) ? 1 : 0, out);
    }

    @Override
    protected double arena() {
        return ARENA;
    }

    @Override
    protected double wakesAt() {
        return 7;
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
    protected void settled() {
        gone.clear();
        raft = -1;
        sky = 0;
        entityData.set(BURNS, false);
    }

    // ------------------------------------------------------------------ the ground, such as it is

    public int rafts() {
        return WreckField.RAFTS.length - gone.size();
    }

    private Vec3 raftAt(int i) {
        int[] r = WreckField.RAFTS[i];
        return middle().add(r[0], r[1], r[2]);
    }

    /** The raft under this point, the big one in the middle not counted; -1 for none. */
    private int raftUnder(Vec3 p) {
        for (int i = 1; i < WreckField.RAFTS.length; i++) if (!gone.contains(i) && raftAt(i).subtract(p).horizontalDistance() < WreckField.RAFTS[i][3] + 1.2) return i;
        return -1;
    }

    /** Takes a raft out of the sky; the scrap it was made of is what gets thrown next. */
    private void tear(int i) {
        if (i < 1 || gone.contains(i)) return;
        gone.add(i);
        int r = WreckField.RAFTS[i][3] + 1;
        BlockPos c = BlockPos.containing(raftAt(i));
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-r, -4, -r), c.offset(r, 3, r))) if (!level().getBlockState(p).isAir()) mess.set(level(), p.immutable(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        burst(ParticleTypes.EXPLOSION, raftAt(i), 8, 1.6, 0);
        burst(ParticleTypes.LARGE_SMOKE, raftAt(i), 40, 1.8, 0.05);
        say(SoundEvents.GENERIC_EXPLODE, 3F, 0.6F);
        shake(true);
    }

    /** Nobody falls out of this fight: whoever drops too far is caught, and dropped back where there is still something to stand on. */
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (asleep() || isRemoved()) return;
        for (LivingEntity e : challengers()) {
            if (e.getY() > middle().y - 15) continue;
            Vec3 to = raftAt(0);
            double best = to.subtract(e.position()).horizontalDistance();
            for (int i = 1; i < WreckField.RAFTS.length; i++) if (!gone.contains(i) && raftAt(i).subtract(e.position()).horizontalDistance() < best) {
                to = raftAt(i);
                best = to.subtract(e.position()).horizontalDistance();
            }
            e.fallDistance = 0;
            e.teleportTo(to.x, to.y + 1.2, to.z);
            e.setDeltaMovement(Vec3.ZERO);
            strike(e, 6, Vec3.ZERO);
            level().playSound(null, e.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, getSoundSource(), 1.5F, 0.6F);
        }
        // satellites go round for as long as they last
        List<Prop> up = props(Prop.Kind.SATELLITE);
        for (int i = 0; i < up.size(); i++) {
            double a = tickCount * 0.012 + i * Math.PI * 2 / Math.max(1, up.size());
            Vec3 to = middle().add(Math.cos(a) * 15, 7 + 1.5 * Math.sin(a * 2 + i), Math.sin(a) * 15);
            up.get(i).setPos(up.get(i).position().lerp(to, 0.08));
            up.get(i).yaw(Math.toDegrees(a));
        }
        if (sky > 0) sky--;
    }

    @Override
    public void broken(Prop prop, @Nullable LivingEntity by) {
        if (prop.kind() != Prop.Kind.SATELLITE || by == null || asleep() || dying()) return;
        burst(ParticleTypes.EXPLOSION, prop.middle(), 3, 0.4, 0);
        flare(prop.middle(), 26, 0.8, 0.5);
        sky = 700;
        if (props(Prop.Kind.SATELLITE).isEmpty() && !doing("reentry")) startMove(blackout);
    }

    // ------------------------------------------------------------------ the fight

    @Override
    protected List<BossPhase<?>> createPhases() {
        return List.of(new Act<>(this, "drift", 0.67, this::choose, this::orbit, () -> { }), new Act<>(this, "decay", 0.34, this::choose, this::orbit, () -> startMove(launch)),
                new Act<>(this, "reentry", -1, this::choose, this::orbit, () -> startMove(reentry)));
    }

    /** One slow round after another, always the same height, never nearer than it has to be. */
    private void orbit() {
        circle(middle(), 14, 5.5, 0.4 + 0.06 * phaseIndex(), 4.5, prey());
    }

    private BossMove<?> choose() {
        int act = phaseIndex(), up = props(Prop.Kind.SATELLITE).size();
        LivingEntity e = nearest();
        int under = e == null ? -1 : raftUnder(e.position());
        may(flyby, 6);
        may(panels, 6);
        may(launch, up == 0 && sky == 0 ? 9 : 0);
        may(downlink, up > 0 ? 7 : 0);
        may(grab, under > 0 && rafts() > 4 ? 6 + act * 2 : 0);
        may(well, act > 0 ? 4 : 0);
        may(reentry, act > 1 && rafts() > 3 ? 4 : 0);
        return pick();
    }

    public boolean open() {
        return doing("blackout") && stage() != BossMove.Stage.WINDUP;
    }

    @Override
    protected float suffers(DamageSource source, float amount, @Nullable Vec3 from) {
        if (doing("wake")) return 0;
        if (entityData.get(BURNS)) return glances(from, body.now.chest);
        return amount * (open() ? 1.7F : 1);
    }

    @Override
    protected void wounded(DamageSource source, float amount) {
        say(SoundEvents.COPPER_BREAK, 2F, 0.6F);
        burst(ParticleTypes.ELECTRIC_SPARK, body.now.chest, 8, 0.6, 0.3);
    }

    private final LairMove<Perigee> wake = new LairMove<>(this, "wake", 34, 40, 34, 10) {
        @Override
        public void windup(int t) {
            if (t % 9 == 2) boss.say(SoundEvents.NOTE_BLOCK_BIT.value(), 3F, 0.5F + t * 0.03F);
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 3);
            if (t % 13 == 0) boss.say(SoundEvents.PISTON_EXTEND, 3F, 0.5F);
        }

        @Override
        public void recover(int t) {
            if (t == 0) {
                boss.aloft(true);
                boss.wind(new Vec3(0, 0.2, 0));
                boss.say(SoundEvents.BEACON_ACTIVATE, 4F, 0.6F);
                boss.say(SoundEvents.PHANTOM_AMBIENT, 4F, 0.35F);
                boss.flare(boss.body.now.chest, 40, 1.1, 0.4);
                boss.shake(true);
            }
            boss.hover(boss.middle().add(0, 6, 0));
        }
    };

    /** A line shows where it will pass. Then it passes. */
    private final LairMove<Perigee> flyby = new LairMove<>(this, "flyby", 28, 34, 10, 18) {
        private Vec3 from = Vec3.ZERO;

        @Override
        public void windup(int t) {
            Vec3 p = prey();
            if (t == 0) from = boss.position().subtract(p).multiply(1, 0, 1).normalize();
            boss.wing(p.add(from.scale(17)).add(0, 3.4, 0), 0.9, 12, p);
            if (t < 24) aim = p;
            if (t == 10) Ray.cast(boss, () -> boss.doing("flyby") && boss.stage() == Stage.WINDUP ? new Vec3[]{boss.body.now.chest, aim.add(aim.subtract(boss.position()).multiply(1, 0, 1).normalize().scale(16)).add(0, 1, 0)} : null, 0.3, 60, 0, glow, 0).through();
            if (t == 12) boss.say(SoundEvents.BEACON_POWER_SELECT, 3F, 1.6F);
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.say(SoundEvents.PHANTOM_SWOOP, 4F, 0.4F);
                boss.say(SoundEvents.FIREWORK_ROCKET_LAUNCH, 4F, 0.5F);
                aim = aim.subtract(from.scale(18));
            }
            boss.wing(new Vec3(aim.x, prey().y - 0.6 + Math.max(0, t - 17) * 0.4, aim.z), 1.25, 5, null);
            for (LivingEntity e : boss.challengers()) if (boss.touches(e.getBoundingBox().inflate(0.2))) boss.strike(e, 11, boss.wind().normalize().scale(1.1).add(0, 0.45, 0));
        }

        @Override
        public void recover(int t) {
            boss.wing(boss.middle().add(0, 6, 0), 0.5, 6, null);
        }
    };

    /** Sheds its solar cells at you, a salvo for every stroke. */
    private final LairMove<Perigee> panels = new LairMove<>(this, "panels", 18, 56, 12, 18) {
        @Override
        public void windup(int t) {
            Vec3 p = prey(), back = boss.position().subtract(p).multiply(1, 0, 1).normalize();
            boss.hover(p.add(back.scale(12)).add(0, 4.5, 0));
            boss.turnTo(p, 8);
        }

        @Override
        public void active(int t) {
            boss.hover(boss.position());
            boss.turnTo(prey(), 5);
            if (t % 14 != 6) return;
            LivingEntity e = boss.nearest();
            boolean flat = t / 14 % 2 == 0;
            for (int s = 0; s < 2; s++) for (int i = 0; i < 4 + boss.phaseIndex(); i++) {
                Vec3 at = boss.body.now.wing[s][1].lerp(boss.body.now.wing[s][3], i / (3.0 + boss.phaseIndex())), to = (e == null ? prey() : e.getBoundingBox().getCenter()).subtract(at).normalize();
                Vec3 way = flat ? to.yRot((s == 0 ? -1 : 1) * i * 0.07F) : to.add(0, (i - 1.5) * 0.06, 0);
                Shot.fire(boss, Shot.Kind.PANEL, at, way.scale(0.95), 6).waits(4 + i * 2);
            }
            boss.say(SoundEvents.GLASS_BREAK, 2.5F, 1.4F);
            boss.say(SoundEvents.TRIDENT_THROW, 3F, 0.6F);
        }
    };

    /** Coughs up three satellites that will not stay dead. */
    private final LairMove<Perigee> launch = new LairMove<>(this, "launch", 20, 42, 10, 12) {
        @Override
        public void windup(int t) {
            boss.wing(boss.middle().add(0, 6, 0), 0.6, 9, prey());
        }

        @Override
        public void active(int t) {
            boss.hover(boss.middle().add(0, 6, 0));
            if (t % 13 != 3 || boss.props(Prop.Kind.SATELLITE).size() >= 3) return;
            Prop.put(boss, Prop.Kind.SATELLITE, boss.body.now.hips, t * 9).floats();
            boss.say(SoundEvents.FIREWORK_ROCKET_LAUNCH, 3F, 0.6F);
            boss.say(SoundEvents.NOTE_BLOCK_BIT.value(), 3F, 1.4F);
        }
    };

    /** Every satellite looks at you, and then every satellite burns. */
    private final LairMove<Perigee> downlink = new LairMove<>(this, "downlink", 20, 100, 14, 20) {
        @Override
        public void windup(int t) {
            boss.wing(boss.middle().add(0, 7, 0), 0.6, 9, prey());
            if (t == 6) boss.say(SoundEvents.BEACON_POWER_SELECT, 4F, 0.6F);
        }

        @Override
        public void active(int t) {
            boss.hover(boss.middle().add(0, 7, 0));
            boss.turnTo(prey(), 3);
            List<Prop> up = boss.props(Prop.Kind.SATELLITE);
            if (up.isEmpty()) {
                boss.nextStage();
                return;
            }
            if (t % 30 != 0 || t > 70) return;
            for (int i = 0; i < up.size(); i++) {
                Prop s = up.get(i);
                Vec3[] at = {prey()};
                int late = i * 5;
                Ray.cast(boss, () -> {
                    if (s.isRemoved() || !boss.doing("downlink")) return null;
                    at[0] = at[0].lerp(prey(), 0.075);                // it follows, but not quite as fast as you run
                    Vec3 d = at[0].subtract(s.middle()).normalize();
                    return new Vec3[]{s.middle(), s.middle().add(d.scale(40))};
                }, 0.55, 16 + late, 22, glow, 6);
            }
            boss.say(SoundEvents.BEACON_AMBIENT, 4F, 2F);
        }
    };

    /** Takes hold of what you stand on. You have as long as the light blinks. */
    private final LairMove<Perigee> grab = new LairMove<>(this, "grab", 44, 16, 1, 0) {
        @Override
        public void start() {
            super.start();
            LivingEntity e = boss.nearest();
            raft = e == null ? -1 : raftUnder(e.position());
            if (raft > 0) Field.mark(boss, raftAt(raft).add(0, 0.05, 0), WreckField.RAFTS[raft][3] + 0.6, 46, 0xFF5A3A, 0);
        }

        @Override
        public void windup(int t) {
            if (raft < 1) {
                boss.endMove();
                return;
            }
            boss.wing(raftAt(raft).add(0, t < 26 ? 6 : 2.6, 0), 0.7, 14, raftAt(raft));
            if (t % 8 == 0) boss.say(SoundEvents.NOTE_BLOCK_BIT.value(), 4F, t < 26 ? 0.8F : 1.6F);
        }

        @Override
        public void active(int t) {
            if (t == 1) {
                tear(raft);
                for (LivingEntity e : near(raftAt(raft), WreckField.RAFTS[raft][3] + 0.5, -1)) boss.strike(e, 5, away(e, 0.6, 0.9));
            }
            boss.wind(new Vec3(0, 0.45, 0));
        }

        @Override
        public void recover(int t) {
            boss.startMove(hurl);
        }
    };

    /** And there it comes back again, in pieces. */
    private final LairMove<Perigee> hurl = new LairMove<>(this, "hurl", 12, 60, 10, 18) {
        @Override
        public void windup(int t) {
            boss.wing(boss.middle().add(0, 8, 0), 0.6, 9, prey());
        }

        @Override
        public void active(int t) {
            boss.hover(boss.middle().add(0, 8, 0));
            boss.turnTo(prey(), 6);
            if (t % 12 != 8) return;
            LivingEntity e = boss.nearest();
            Vec3 from = boss.body.now.foot[0].lerp(boss.body.now.foot[1], 0.5), to = e == null ? prey() : e.position().add(e.getDeltaMovement().multiply(10, 0, 10));
            Field.mark(boss, new Vec3(to.x, boss.ground(to.x, to.z, to.y), to.z), 2, 20, glow, 0);
            Shot.fire(boss, Shot.Kind.SCRAP, from, Shot.lob(Shot.Kind.SCRAP, from, to, 0.8), 8).big(1.5F).lands((s, on) -> {
                boss.burst(ParticleTypes.EXPLOSION, s.position(), 1, 0, 0);
                hit(at(s.middle(), 2.3), 6, 0.6, 0.4);
            });
            boss.say(SoundEvents.TRIDENT_THROW, 3F, 0.4F);
        }
    };

    /** Folds its wings in front of it and grows heavy. Everything falls toward it; then it lets go. */
    private final LairMove<Perigee> well = new LairMove<>(this, "well", 24, 76, 16, 24) {
        @Override
        public void windup(int t) {
            boss.wing(boss.middle().add(0, 3, 0), 0.7, 12, prey());
            if (t == 6) boss.say(SoundEvents.PORTAL_TRIGGER, 1.6F, 0.6F);
        }

        @Override
        public void active(int t) {
            boss.hover(boss.middle().add(0, 3, 0));
            Vec3 c = boss.body.now.chest;
            for (LivingEntity e : boss.challengers()) {
                Vec3 d = c.subtract(e.position());
                double far = d.length();
                if (far > 26 || far < 1.5) continue;
                Vec3 pull = d.scale((e.onGround() ? 0.07 : 0.045) / far);
                e.push(pull.x, Math.min(0.02, pull.y), pull.z);
                e.hurtMarked = true;
                e.fallDistance = 0;
                if (far < 4 && t % 10 == 0) boss.strike(e, 4, Vec3.ZERO);
            }
            for (int i = 0; i < 6; i++) {
                Vec3 at = c.add(new Vec3(boss.random.nextGaussian(), boss.random.nextGaussian() * 0.6, boss.random.nextGaussian()).normalize().scale(6 + boss.random.nextDouble() * 8)), v = c.subtract(at).normalize();
                if (boss.level() instanceof net.minecraft.server.level.ServerLevel l) l.sendParticles(boss.light(), at.x, at.y, at.z, 0, v.x, v.y, v.z, 0.7);
            }
            if (t == 50) Field.mark(boss, boss.middle().add(0, 0.05, 0), 9, 26, glow, 0);
            if (t != 75) return;
            for (LivingEntity e : near(boss.middle().add(0, 1, 0), 9, -1)) boss.strike(e, 11, away(e, 1.3, 0.7));
            Field.ring(boss, boss.middle(), 22, 26, glow, 0);
            boss.flare(c, 60, 1.4, 0.3);
            boss.say(SoundEvents.GENERIC_EXPLODE, 4F, 0.5F);
            boss.shake(true);
        }
    };

    /** Climbs until it is a star, and comes down as one. Do not be on that raft. Afterwards it is stuck in what is left. */
    private final LairMove<Perigee> reentry = new LairMove<>(this, "reentry", 60, 34, 4, 0) {
        private Vec3 down = Vec3.ZERO;

        @Override
        public void windup(int t) {
            if (t < 34) boss.wing(boss.middle().add(0, 26, 0), 1.1, 12, null);
            else boss.hover(boss.position());
            if (t == 20) {
                boss.entityData.set(BURNS, true);
                boss.say(SoundEvents.FIRECHARGE_USE, 4F, 0.5F);
            }
            if (t != 30) return;
            LivingEntity e = boss.nearest();
            raft = e == null ? -1 : raftUnder(e.position());
            down = raft > 0 ? raftAt(raft) : raftAt(0);
            Field.mark(boss, down.add(0, 0.06, 0), 5, 52, 0xFF7A2A, 0);
        }

        @Override
        public void active(int t) {
            boss.wing(down.add(0, -0.5, 0), 1.7, 40, null);
            if (t % 3 == 0) boss.say(SoundEvents.FIRECHARGE_USE, 3F, 0.5F);
            if (boss.position().distanceTo(down) > 2.2 && t < 33) return;
            hit(near(down.add(0, 1, 0), 5.5, -1), 16, 1.2, 0.8);
            Field.ring(boss, boss.middle(), 20, 28, 0xFF7A2A, 7);
            for (int i = 0; i < 8; i++) Shot.fire(boss, Shot.Kind.SCRAP, down.add(0, 2, 0), new Vec3(0.45, 0.35, 0).yRot(i * 0.785F), 6);
            boss.burst(ParticleTypes.EXPLOSION_EMITTER, down.add(0, 1, 0), 1, 0, 0);
            boss.say(SoundEvents.GENERIC_EXPLODE, 4F, 0.4F);
            boss.shake(true);
            boss.entityData.set(BURNS, false);
            if (raft > 0) tear(raft);
            Vec3 c = raftAt(0);
            boss.setPos(c.x, c.y + 0.4, c.z);
            boss.startMove(blackout);
        }

        @Override
        public void stop() {
            boss.entityData.set(BURNS, false);
        }
    };

    /** No power. Lights flicker; it lies on the big dish and cannot lift a wing. */
    private final LairMove<Perigee> blackout = new LairMove<>(this, "blackout", 14, 104, 24, 10) {
        @Override
        public void windup(int t) {
            if (t == 0) boss.say(SoundEvents.BEACON_DEACTIVATE, 4F, 0.5F);
            Vec3 c = raftAt(0);
            boss.wing(c.add(0, 0.3, 0), 1.1, 40, null);
            if (t == 13) {
                boss.setPos(c.x, c.y + 0.3, c.z);
                boss.aloft(false);
                boss.say(SoundEvents.ANVIL_LAND, 3F, 0.4F);
                boss.shake(true);
            }
        }

        @Override
        public void active(int t) {
            if (t % 9 == 0) boss.burst(ParticleTypes.ELECTRIC_SPARK, boss.body.now.chest, 14, 1, 0.4);
            if (t % 26 == 20) boss.say(SoundEvents.NOTE_BLOCK_BIT.value(), 3F, 0.5F);
            if (boss.pain > boss.getMaxHealth() * 0.22F && t > 40) boss.nextStage();
        }

        @Override
        public void recover(int t) {
            if (t == 2) boss.say(SoundEvents.BEACON_ACTIVATE, 4F, 0.8F);
            if (t == 6) {
                boss.aloft(true);
                boss.wind(new Vec3(0, 0.3, 0));
            }
            if (t > 6) boss.hover(boss.position().add(0, 3, 0));
        }

        @Override
        public void stop() {
            if (!boss.dying()) boss.aloft(true);
        }
    };

    /** Its orbit has run out. */
    private final LairMove<Perigee> death = new LairMove<>(this, "death", 14, 70, 30, 0) {
        @Override
        public void windup(int t) {
            Vec3 c = raftAt(0);
            boss.aloft(true);
            boss.wing(c.add(0, 0.3, 0), 1.1, 40, null);
            if (t == 13) {
                boss.setPos(c.x, c.y + 0.3, c.z);
                boss.aloft(false);
            }
        }

        @Override
        public void active(int t) {
            if (t % 7 == 0) {
                Vec3 at = boss.body.now.chest.add(boss.random.nextGaussian(), boss.random.nextGaussian() * 0.5, boss.random.nextGaussian());
                boss.burst(ParticleTypes.EXPLOSION, at, 1, 0, 0);
                boss.say(SoundEvents.GENERIC_EXPLODE, 1.6F, 1.3F);
            }
            if (t % 20 == 0) boss.say(SoundEvents.NOTE_BLOCK_BIT.value(), 4F, 1 - t * 0.008F);
        }

        @Override
        public void recover(int t) {
            if (t == 0) boss.entityData.set(BURNS, true);
            if (t != 28) return;
            boss.burst(ParticleTypes.EXPLOSION_EMITTER, boss.body.now.chest, 2, 0.6, 0);
            boss.flare(boss.body.now.chest, 120, 1.8, 0.8);
            boss.say(SoundEvents.GENERIC_EXPLODE, 4F, 0.5F);
            boss.end();
        }
    };

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(BURNS, false);
    }

    static Perigee lay(net.minecraft.world.level.ServerLevelAccessor level, BlockPos home) {
        return lay(ForlornFossil.PERIGEE.get(), level, home);
    }
}
