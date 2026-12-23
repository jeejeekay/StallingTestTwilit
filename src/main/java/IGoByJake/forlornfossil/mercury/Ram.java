package IGoByJake.forlornfossil.mercury;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.body.Gait;
import IGoByJake.forlornfossil.body.Pieces;
import IGoByJake.forlornfossil.boss.Act;
import IGoByJake.forlornfossil.boss.BossMove;
import IGoByJake.forlornfossil.boss.BossPart;
import IGoByJake.forlornfossil.boss.BossPhase;
import IGoByJake.forlornfossil.boss.LairMove;
import IGoByJake.forlornfossil.boss.Paired;
import IGoByJake.forlornfossil.boss.PhasedBoss;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.entity.Harm;
import IGoByJake.forlornfossil.entity.Hue;
import IGoByJake.forlornfossil.entity.Mote;
import IGoByJake.forlornfossil.entity.Shot;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Ferrox and Azur: twin rams, one the north of a magnet and one the south. The first of the pair is Ferrox.
 * <p>
 * Their yard is made of the same stuff. The wall all round is blue and the spire in the middle is red, so whichever of
 * them is red just now has the outside to itself: it gallops round and round until you stand between it and a plate on the
 * far side, and then it is pulled there, straight through you. The blue one keeps to the middle: it is drawn to the spire,
 * leaps on and off it and hammers the floor. What pulls them also holds them. One that misses you and hits the wrong
 * colour sticks to it, and the jolt drags you after it. Late in the fight they change colours, and with them places.
 */
public class Ram extends Paired {
    /** Whether the poles have changed places. Kept by the first. */
    private static final EntityDataAccessor<Boolean> TURNED = SynchedEntityData.defineId(Ram.class, EntityDataSerializers.BOOLEAN);
    public static final int RED = 0xFF4A3A, BLUE = 0x3484FF;
    public static final double ARENA = 21;

    public final Gait body = new Gait(RamBody.BUILD);
    private final Gait.Frame frame = new Gait.Frame(RamBody.BUILD);
    private double draw, drawO;
    private int sinceTurn, sat;
    /** One leap on or off the spire, and how much of it is looking. */
    private static final int LEAP = 36, LOOKS = 22;

    public Ram(EntityType<? extends Ram> type, Level level) {
        super(type, level, RED);
        barColour(BossEvent.BossBarColor.PURPLE);
        body.landing = this::foot;
        body.stride = Gait.Stride.HOOVES;
    }

    public static AttributeSupplier.Builder attributes() {
        return PhasedBoss.attributes().add(Attributes.MAX_HEALTH, 400).add(Attributes.ARMOR, 4);
    }

    // ------------------------------------------------------------------ body

    @Override
    protected BossPart[] createParts() {
        return new BossPart[]{new BossPart(this, 1.6F, 1.5F), new BossPart(this, 2.2F, 2.2F), new BossPart(this, 1.9F, 1.9F)};
    }

    @Override
    protected void placeParts(BossPart[] parts) {
        parts[0].middle(body.now.head);
        parts[1].middle(body.now.chest);
        parts[2].middle(body.now.hips);
    }

    @Override
    protected void live(String move, int stage, double t, double n) {
        boolean up = move.equals("perch") && stage == 1, leaps = up && t % LEAP >= LOOKS;
        RamBody.pose(body, switch (move) {
            case "perch" -> stage == 0 ? "charge" : stage == 2 || leaps ? "hop" : t < LEAP ? "charge" : "perched";
            case "volley" -> "filings";
            default -> move;
        }, up && !leaps ? t < LEAP ? 0 : 1 : stage, up ? leaps ? t % LEAP - LOOKS : t % LEAP : t, up ? leaps ? LEAP - LOOKS : LOOKS : n, asleep(), side(), tickCount + (second() ? 57 : 0));
        body.tick(position(), getYRot(), Mth.wrapDegrees(yHeadRot - getYRot()), this::ground);
        drawO = draw;
        draw = Mth.lerp(0.14, draw, move.equals("volley") && stage < 2 || move.equals("whirl") || move.equals("turn") ? 1 : 0);
        if (level().isClientSide && !asleep() && random.nextInt(3) == 0) {
            Vec3 at = body.now.head.add((random.nextDouble() - 0.5) * 1.2, 0.4, (random.nextDouble() - 0.5) * 1.2);
            level().addParticle(new Mote(colour(), 1.6F, 12), at.x, at.y, at.z, 0, 0.02, 0);
        }
    }

    @Override
    public void draw(float partial, float age, Pieces.Sink out) {
        if (!body.ready()) return;
        frame.between(body.before, body.now, partial);
        RamBody.place(frame, age, asleep() ? 0.15 : 0.85, Mth.lerp(partial, drawO, draw), out);
    }

    /** Is this one the red pole just now? */
    public boolean red() {
        return second() == (first() instanceof Ram r && r.entityData.get(TURNED));
    }

    public int colour() {
        return red() ? RED : BLUE;
    }

    @Override
    public String skin() {
        return red() ? "" : "_azur";
    }

    @Override
    protected SoundEvent footfall() {
        return SoundEvents.IRON_GOLEM_STEP;
    }

    @Override
    protected double heavy() {
        return 1;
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
        return 15;
    }

    @Override
    protected BossMove<?> waking() {
        return wake;
    }

    @Override
    protected BossMove<?> dies() {
        return death;
    }

    // ------------------------------------------------------------------ two of them

    @Override
    protected boolean two() {
        return true;
    }

    @Override
    protected Vec3 beside() {
        return bed().add(7, 0, 0);
    }

    @Override
    protected Vec3 bed() {
        return middle().add(-3.5, 0, -8);
    }

    @Nullable
    private Ram twin() {
        return other() instanceof Ram r ? r : null;
    }

    @Override
    protected void settled() {
        entityData.set(TURNED, false);
        sinceTurn = 0;
    }

    /** Finds its way round the spires, except when it is running something down. */
    @Override
    protected double girth() {
        return doing("charge") || doing("pincer") || doing("dash") ? 0 : 2.4;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (asleep() || isRemoved() || dying() || first().dying() || second()) return;
        sinceTurn++;
        dethrones();
        Ram t = twin();
        if (t != null && rushing() && t.rushing() && chest().distanceTo(t.chest()) < 3.4) clash(t);
    }

    /** Nobody sits out this fight on top of the spire: it hums, and then it throws them off. */
    private void dethrones() {
        Vec3 top = LodeYard.top(middle());
        boolean any = false;
        for (LivingEntity e : challengers()) any |= e.getY() > top.y - 0.6 && e.position().subtract(top).horizontalDistance() < 3;
        if (!any) {
            sat = 0;
            return;
        }
        if (++sat == 24) {
            Field.warn(this, top, 1.6, 22);
            level().playSound(null, top.x, top.y, top.z, SoundEvents.LODESTONE_COMPASS_LOCK, getSoundSource(), 3F, 0.6F);
        }
        if (sat < 46) return;
        sat = 0;
        burst(new Mote(RED, 2.6F, 16), top.add(0, 0.5, 0), 60, 0.8, 0.5);
        level().playSound(null, top.x, top.y, top.z, SoundEvents.TRIDENT_RIPTIDE_2, getSoundSource(), 3F, 0.7F);
        for (LivingEntity e : challengers()) {
            Vec3 d = e.position().subtract(top).multiply(1, 0, 1);
            if (e.getY() > top.y - 0.6 && d.length() < 3) strike(e, 4, (d.length() < 0.1 ? new Vec3(0, 0, 1) : d.normalize()).scale(1.3).add(0, 0.4, 0));
        }
    }

    private Vec3 chest() {
        return body.now.chest;
    }

    private boolean rushing() {
        return (doing("charge") || doing("pincer") || doing("dash")) && stage() == BossMove.Stage.ACTIVE;
    }

    private boolean attacking() {
        return move() != null && !open() && !doing("wake");
    }

    /** Head on. */
    private void clash(Ram t) {
        Vec3 at = chest().lerp(t.chest(), 0.5);
        burst(new Mote(RED, 2.4F, 14), at, 40, 0.6, 0.5);
        burst(new Mote(BLUE, 2.4F, 14), at, 40, 0.6, 0.5);
        say(SoundEvents.ANVIL_LAND, 5F, 0.4F);
        shake(true);
        for (Ram r : List.of(this, t)) {
            r.dash(r.position().subtract(at).multiply(1, 0, 1).normalize().scale(0.7));
            r.side(r.random.nextBoolean() ? 1 : -1);
            r.startMove(r.clash);
        }
        take(getMaxHealth() * 0.05F, null);
    }

    /** It has hit something it cannot leave: stuck, and helpless. */
    private void sticks(Vec3 at) {
        burst(new Mote(colour(), 2.4F, 16), at.add(0, 1, 0), 40, 0.6, 0.4);
        burst(new Mote(red() ? BLUE : RED, 2.4F, 16), at.add(0, 1, 0), 40, 0.6, 0.4);
        say(SoundEvents.ANVIL_LAND, 5F, 0.5F);
        shake(true);
        jolt(at);
        startMove(stunned);
    }

    /** One hard pull toward this spot for everyone near it, once; and then it is over. */
    private void jolt(Vec3 at) {
        Field.ring(this, floor(at.lerp(position(), 0.6)), 13, 12, colour(), 0);
        say(SoundEvents.BEACON_DEACTIVATE, 4F, 1.6F);
        for (LivingEntity e : challengers()) {
            Vec3 d = position().subtract(e.position()).multiply(1, 0, 1);
            if (d.length() < 14 && d.length() > 3.5) Harm.shove(e, d.normalize().scale(Math.min(1.5, 0.3 + d.length() * 0.12)).add(0, 0.3, 0));
        }
    }

    // ------------------------------------------------------------------ the fight

    @Override
    protected List<BossPhase<?>> createPhases() {
        return List.of(new Act<>(this, "apart", 0.8, this::choose, this::circle, () -> { }), new Act<>(this, "together", 0.5, this::choose, this::circle, () -> both(true)),
                new Act<>(this, "reversal", -1, this::choose, this::circle, () -> both(false)));
    }

    /** A new act opens with both of them. */
    private void both(boolean run) {
        if (!second()) startMove(run ? pincer : turn);
    }

    /** The red one keeps to the wall, the blue one to the spire, and you are in between. */
    private void circle() {
        Vec3 p = prey(), m = middle(), out = position().subtract(m).multiply(1, 0, 1);
        if (red()) {
            int way = side();
            double a = Math.atan2(out.z, out.x) + way * 0.5;
            run(m.add(Math.cos(a) * OUTSIDE, 0, Math.sin(a) * OUTSIDE), 0.34, 7);
            lookAt = p;
            return;
        }
        if (givesGround(p, 3.4, 7, 0.26)) return;
        Vec3 to = p.subtract(m).multiply(1, 0, 1);                   // between you and the spire, never far from it
        run(m.add((to.length() < 0.5 ? new Vec3(0, 0, 1) : to.normalize()).yRot(side() * 0.5F).scale(Mth.clamp(to.length() - 5, 5.5, 9))), 0.26, 6);
        lookAt = p;
    }

    private static final double OUTSIDE = 17.5;

    private BossMove<?> choose() {
        Ram t = twin();
        if (t != null && t.attacking() && (act() == 0 || random.nextInt(4) > 0)) return null;       // one at a time
        double far = prey().subtract(position()).horizontalDistance();
        int act = act();
        boolean free = t != null && t.move() == null;
        if (!second() && act > 1 && sinceTurn > 460 && free) return turn;
        if (red()) {                                                // outside
            may(circuit, 12);
            may(volley, far > 6 ? 3 : 1);
            may(butt, far < 5 ? 6 : 0);
        } else {                                                    // in the middle
            may(perch, 7);
            may(stomp, far < 11 ? 7 : 2);
            may(charge, far > 4 ? 6 : 2);
            may(butt, far < 5 ? 8 : 0);
        }
        if (act > 0) may(pincer, free ? 5 : 0);
        if (act > 1) may(whirl, free && !second() ? 7 : 0);
        return pick();
    }

    @Override
    @Nullable
    public Vec3 dizzy() {
        return body.ready() && (doing("clash") || doing("stunned")) && stage() == BossMove.Stage.ACTIVE ? body.now.head.add(0, 1.7, 0) : null;
    }

    public boolean open() {
        return (doing("clash") || doing("stunned")) && stage() != BossMove.Stage.WINDUP;
    }

    @Override
    protected float suffers(DamageSource source, float amount, @Nullable Vec3 from) {
        if (doing("wake") || doing("turn")) return 0;
        float much = amount * (open() ? 1.7F : 0.75F);
        if (!second()) return much;
        if (invulnerableTime > 10) return 0;
        pain += much;
        wounded(source, much);
        bleeds(source, much);
        return 0;
    }

    @Override
    protected void wounded(DamageSource source, float amount) {
        say(SoundEvents.IRON_GOLEM_HURT, 1.4F, 0.7F);
        burst(ParticleTypes.CRIT, chest(), 7, 0.5, 0.2);
    }

    private void hits(List<LivingEntity> all, float damage, double flat, double up) {
        for (LivingEntity e : all) if (strike(e, damage, e.position().subtract(position()).multiply(1, 0, 1).normalize().scale(flat).add(0, up, 0))) say(SoundEvents.GOAT_RAM_IMPACT, 4F, 0.6F);
    }

    private final LairMove<Ram> wake = new LairMove<>(this, "wake", 34, 28, 14, 12) {
        @Override
        public void windup(int t) {
            if (t == 20) boss.say(SoundEvents.CHAIN_PLACE, 3F, 0.5F);
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 5);
            if (t != (second() ? 12 : 3)) return;
            boss.say(SoundEvents.GOAT_SCREAMING_AMBIENT, 4F, second() ? 0.8F : 0.5F);
            boss.say(SoundEvents.IRON_GOLEM_REPAIR, 3F, 0.5F);
            boss.darts(new Hue(colour()), chest(), 40, 1.1, 0.5);
            boss.shake(false);
        }
    };

    /** Has the run under way met anyone? */
    private boolean found;

    /** What a run came to this tick. */
    private enum Met { NOTHING, OWN, OTHER, WALL }

    /** Straight on, striking whoever is before its horns; says what else was. */
    private Met rush(Vec3 way, double speed, float damage) {
        turnTo(position().add(way.scale(8)), 16);
        dash(way.scale(speed));
        Vec3 nose = position().add(way.scale(3)), tail = position().subtract(way.scale(Math.max(0.5, speed)));
        List<LivingEntity> met = challengers().stream().filter(e -> Math.abs(e.getY() - getY()) < 2.6 && off(tail, nose, e.position()) < 1.7).toList();
        for (LivingEntity e : met) {                                 // thrown to the side it was already on, not carried along
            Vec3 d = e.position().subtract(position()), l = new Vec3(way.z, 0, -way.x);
            if (strike(e, damage, way.scale(0.7).add(l.scale(d.dot(l) >= 0 ? 0.8 : -0.8)).add(0, 0.5, 0))) {
                say(SoundEvents.GOAT_RAM_IMPACT, 4F, 0.6F);
                found = true;
            }
        }
        if (tickCount % 2 == 0) burst(new Mote(colour(), 2F, 12), position().add(0, 0.5, 0), 4, 0.4, 0.02);
        Vec3 ahead = position().add(way.scale(1.7 + speed * 0.5)).subtract(middle());
        int pole = LodeYard.pole(ahead);
        if (pole != 0 && (ahead.horizontalDistance() < 16 || ahead.dot(way) > 0)) return pole == (red() ? 1 : -1) ? Met.OWN : Met.OTHER;
        return ahead.horizontalDistance() > LodeYard.WALL - 0.8 && ahead.dot(way) > 0 ? Met.WALL : Met.NOTHING;
    }

    /** Round the outside at a gallop, until you are in line with a plate on the other side; and then it goes there. */
    private final LairMove<Ram> circuit = new LairMove<>(this, "circuit", 14, 170, 1, 0) {
        @Override
        public void start() {
            super.start();
            dashes = act();
            boss.side(boss.random.nextBoolean() ? 1 : -1);
        }

        @Override
        public void windup(int t) {
            if (t == 2) boss.say(SoundEvents.GOAT_SCREAMING_AMBIENT, 4F, 0.6F);
            rounds(0.45);
        }

        private void rounds(double speed) {
            Vec3 out = boss.position().subtract(boss.middle()).multiply(1, 0, 1);
            double a = Math.atan2(out.z, out.x) + boss.side() * 0.42;
            boss.run(boss.middle().add(Math.cos(a) * OUTSIDE, 0, Math.sin(a) * OUTSIDE), speed, 11);
            boss.lookAt = prey();
            if (boss.tickCount % 2 == 0) boss.burst(new Mote(colour(), 2F, 12), boss.position().add(0, 0.5, 0), 3, 0.4, 0.02);
        }

        @Override
        public void active(int t) {
            rounds(0.8);
            Vec3 at = boss.position().subtract(boss.middle()), d = prey().subtract(boss.position()).multiply(1, 0, 1);
            if (t < 34 || at.horizontalDistance() < 14 || d.length() < 5) return;
            Vec3 to = LodeYard.line(at, d.normalize());
            if (to != null && (to.distanceTo(at) > 20 || t > 100 && to.distanceTo(at) > 10)) boss.startMove(dash);
        }

        @Override
        public void recover(int t) {
            boss.endMove();
        }
    };

    private int dashes;

    /** It has its line: a red thread to the plate, the crosses along it, and then all of it at once. If it met nobody it is stuck there. */
    private final LairMove<Ram> dash = new LairMove<>(this, "dash", 24, 44, 12, 18) {
        private Vec3 way = Vec3.ZERO;

        @Override
        public void start() {
            super.start();
            found = false;
            way = prey().subtract(boss.position()).multiply(1, 0, 1).normalize();
            Vec3 at = boss.position().subtract(boss.middle()), to = LodeYard.line(at, way);
            if (to == null) to = at.multiply(1, 0, 1).add(way.scale(20));
            Vec3 end = boss.middle().add(to).add(0, 1.4, 0);
            lane(boss.position().add(way.scale(2)), end.subtract(way.scale(1.5)), 2.6, 23, SPEED);
            IGoByJake.forlornfossil.entity.Ray.cast(boss, () -> !boss.doing("dash") || boss.stage() != BossMove.Stage.WINDUP ? null : new Vec3[]{boss.body.now.head, end}, 0.5, 24, 0, colour(), 0).through();
            boss.level().playSound(null, end.x, end.y, end.z, SoundEvents.BEACON_POWER_SELECT, boss.getSoundSource(), 5F, 1.5F);
            boss.say(SoundEvents.GOAT_PREPARE_RAM, 5F, 0.6F);
        }

        private static final double SPEED = 1.5;

        @Override
        public void windup(int t) {
            boss.turnTo(boss.position().add(way.scale(5)), 16);      // skids round, and digs in
            if (t < 8) boss.burst(boss.soil(), boss.position(), 14, 0.9, 0.15);
            if (t % 4 == 0) boss.burst(new Mote(colour(), 2.4F, 10), chest(), 6, 0.9, 0.05);
        }

        @Override
        public void active(int t) {
            if (t == 0) {
                boss.say(SoundEvents.TRIDENT_RIPTIDE_3, 4F, 0.8F);
                boss.shake(false);
            }
            Met met = rush(way, SPEED, 14);
            if (t < 4 || met == Met.NOTHING) return;
            Vec3 at = boss.position().add(way.scale(1.8));
            if (met == Met.OWN) {                                   // the spire, and it is red: off it goes again
                boss.dash(way.scale(-0.9));
                boss.say(SoundEvents.CHAIN_BREAK, 4F, 0.7F);
                boss.nextStage();
            } else if (dashes-- > 0 || found) {                      // kicks off, and comes back the other way
                boss.say(SoundEvents.ANVIL_LAND, 4F, 0.8F);
                boss.burst(new Mote(colour(), 2.4F, 16), at.add(0, 1, 0), 30, 0.5, 0.4);
                Vec3 d = prey().subtract(boss.position()).multiply(1, 0, 1).normalize();
                if (dashes >= 0 && LodeYard.line(boss.position().subtract(boss.middle()), d) != null) boss.startMove(dash);
                else boss.nextStage();
            } else boss.sticks(at);
        }
    };

    /** Down the row of crosses. Off its own colour it comes straight back at you, up to three times. */
    private final LairMove<Ram> charge = new LairMove<>(this, "charge", 28, 220, 14, 18) {
        private Vec3 way = Vec3.ZERO;
        private int coil, bounced, ran;

        /** At you; off a pole, only as far round as a thing thrown back by it can go. */
        private void aims(int wait, @Nullable Vec3 off) {
            found = false;
            Vec3 at = prey().subtract(boss.position()).multiply(1, 0, 1).normalize();
            way = off == null || at.dot(off) > 0.25 ? at : way.subtract(off.scale(2 * way.dot(off))).multiply(1, 0, 1).normalize();
            coil = wait;
            ran = 0;
            lane(boss.position().add(way.scale(1.5)), boss.position().add(way.scale(17)), 2.6, wait, 0.8 + bounced * 0.08);
        }

        @Override
        public void start() {
            super.start();
            bounced = 0;
        }

        @Override
        public void windup(int t) {
            if (t < 6) boss.turnTo(prey(), 10);
            if (t == 6) {
                aims(22, null);
                boss.say(SoundEvents.GOAT_PREPARE_RAM, 4F, 0.6F);
            }
            if (t > 6) boss.turnTo(boss.position().add(way.scale(5)), 12);
            if (t % 7 == 5) boss.burst(boss.soil(), boss.body.now.foot[0], 10, 0.3, 0.1);
            if (t == 27) coil = 0;
        }

        @Override
        public void active(int t) {
            if (coil > 0) {                                         // gathering itself for the next one
                coil--;
                boss.turnTo(boss.position().add(way.scale(5)), 14);
                return;
            }
            ran++;
            Met met = rush(way, 0.86 + bounced * 0.08, 12);
            if (ran < 5 && met != Met.OTHER) return;
            switch (met) {
                case OTHER -> boss.sticks(boss.position().add(way.scale(1.4)));
                case OWN -> {
                    boss.say(SoundEvents.CHAIN_BREAK, 4F, 0.7F);
                    boss.say(SoundEvents.BEACON_POWER_SELECT, 3F, 1.2F + bounced * 0.2F);
                    boss.burst(new Mote(colour(), 2.4F, 16), boss.position().add(way.scale(1.4)).add(0, 1, 0), 40, 0.5, 0.5);
                    Vec3 off = LodeYard.off(boss.position().subtract(boss.middle()));
                    boss.dash(off.scale(0.8));
                    if (bounced++ >= 1 + act()) boss.nextStage();
                    else aims(18, off);
                }
                case WALL -> boss.nextStage();
                default -> {
                    if (ran > 44) boss.nextStage();
                }
            }
        }
    };

    /** Both at once from two sides, at whatever is in the middle. If that is nothing any more, so much the worse for them. */
    private final LairMove<Ram> pincer = new LairMove<>(this, "pincer", 52, 46, 14, 22) {
        private Vec3 way = Vec3.ZERO;

        @Override
        public void start() {
            super.start();
            Ram t = twin();
            if (t != null && !t.doing("pincer") && !t.open()) t.startMove(t.pincer);
        }

        @Override
        public void windup(int t) {
            Ram o = twin();
            Vec3 p = prey();
            if (t < 30 && o != null) {                              // to its own side of you
                Vec3 d = boss.position().subtract(o.position()).multiply(1, 0, 1).normalize();
                boss.run(boss.inside(p.add(d.scale(10)), 1), 0.55, 9);
                boss.lookAt = p;
            } else boss.turnTo(boss.position().add(way.lengthSqr() < 0.1 ? boss.forward() : way.scale(5)), 13);
            if (t != 30) return;
            boss.say(SoundEvents.GOAT_PREPARE_RAM, 5F, second() ? 0.8F : 0.5F);
            way = p.subtract(boss.position()).multiply(1, 0, 1).normalize();
            lane(boss.position().add(way.scale(1.5)), p.add(way.scale(3)), 2.6, 20, 0.85);
        }

        @Override
        public void active(int t) {
            Ram o = twin();
            if (o != null && o.doing("pincer") && t >= 5) {         // and here they begin to feel each other
                Vec3 to = o.position().subtract(boss.position()).multiply(1, 0, 1);
                if (to.length() < 9 && to.normalize().dot(way) > 0.4) way = way.lerp(to.normalize(), 0.25).normalize();
            }
            Met met = rush(way, 0.9, 12);
            if (t > 4 && met == Met.OTHER) boss.sticks(boss.position().add(way.scale(1.4)));
            else if (t > 4 && met != Met.NOTHING) boss.nextStage();
        }
    };

    private final LairMove<Ram> butt = new LairMove<>(this, "butt", 18, 9, 12, 10) {
        private Vec3 at = Vec3.ZERO;

        @Override
        public void windup(int t) {
            if (t < 6) {
                boss.turnTo(prey(), 9);
                if (far() > 4) boss.run(prey(), 0.3, 9);
            }
            if (t != 6) return;
            at = boss.position().add(boss.forward().scale(3.2));
            warn(at, 2, 15);
        }

        @Override
        public void active(int t) {
            if (t != 3) return;
            boss.say(SoundEvents.GOAT_RAM_IMPACT, 4F, 0.5F);
            hits(near(at.add(0, 1, 0), 2.2, -1), 10, 1.0, 0.4);
            boss.burst(boss.soil(), at, 30, 0.7, 0.2);
        }
    };

    /** Ferrox: up, and down with all four where the cross is, and the floor jumps. So should you. */
    private final LairMove<Ram> stomp = new LairMove<>(this, "hop", 22, 14, 16, 16) {
        private Vec3 from = Vec3.ZERO, to = Vec3.ZERO;

        @Override
        public void windup(int t) {
            if (t < 6) boss.turnTo(prey(), 10);
            if (t != 6) return;
            from = boss.position();
            to = LodeYard.beside(boss.middle(), boss.inside(prey(), 1.5));
            warn(to, 3, 30);
            boss.say(SoundEvents.GOAT_LONG_JUMP, 4F, 0.5F);
        }

        @Override
        public void active(int t) {
            if (t == 0) from = boss.position();
            boss.arc(from, to, (t + 1) / 14.0, 3.4);
        }

        @Override
        public void recover(int t) {
            boss.lands();
            if (t != 0) return;
            boss.say(SoundEvents.ANVIL_LAND, 4F, 0.5F);
            boss.shake(false);
            hits(near(boss.position().add(0, 1, 0), 3.2, -1), 10, 0.9, 0.5);
            Field.ring(boss, boss.floor(boss.position()), 9 + 2 * act(), 22, colour(), 5);
        }

        @Override
        public void stop() {
            boss.lands();
        }
    };

    /** Onto the top of the spire, a volley from up there, and down on you with everything it weighs. */
    private final LairMove<Ram> perch = new LairMove<>(this, "perch", 8, LEAP * 3 + 1, 18, 14) {
        private Vec3 from = Vec3.ZERO, to = Vec3.ZERO;

        @Override
        public void windup(int t) {
            boss.turnTo(boss.middle(), 12);
            if (boss.position().subtract(boss.middle()).horizontalDistance() < 5) boss.back(boss.middle(), 0.3, 12);      // makes itself room for the leap
        }

        @Override
        public void active(int t) {
            int q = t % LEAP, leg = t / LEAP;
            Vec3 top = LodeYard.top(boss.middle());
            if (leg > 0) {                                          // it stands there
                boss.held = true;
                boss.setDeltaMovement(Vec3.ZERO);
                if (leg == 1 || q < LOOKS) boss.setPos(top.x, top.y, top.z);
            }
            if (leg == 1) {
                boss.turnTo(prey(), 9);
                if (q == 4) boss.say(SoundEvents.CHAIN_BREAK, 4F, 0.7F);
                if (q == 6 || q == 20) fan(q == 6 ? 0 : 0.5F, q == 6 ? 1 : 2, top.add(0, 1.2, 0));
                return;
            }
            if (q == 0) {
                from = leg == 0 ? boss.position() : top;
                to = leg == 0 ? top : LodeYard.beside(boss.middle(), boss.inside(prey(), 2));
                if (leg == 2) {
                    warn(to, 3.2, LEAP - 1);
                    boss.say(SoundEvents.GOAT_PREPARE_RAM, 4F, 0.6F);
                }
            }
            if (q < LOOKS) {
                boss.turnTo(to, 14);
                return;
            }
            if (q == LOOKS) {
                from = boss.position();
                boss.say(SoundEvents.GOAT_LONG_JUMP, 4F, 0.7F);
            }
            double p = (q - LOOKS + 1) / (double) (LEAP - LOOKS);
            boss.held = true;
            boss.setNoGravity(true);
            boss.setPos(from.x + (to.x - from.x) * p, Mth.lerp(p, from.y, leg == 0 ? to.y : boss.middle().y) + 9 * p * (1 - p), from.z + (to.z - from.z) * p);
            boss.setDeltaMovement(Vec3.ZERO);
            if (q < LEAP - 1) return;
            boss.say(leg == 0 ? SoundEvents.CHAIN_FALL : SoundEvents.ANVIL_LAND, 4F, leg == 0 ? 0.8F : 0.5F);
            boss.burst(new Mote(colour(), 2F, 12), to, 30, 0.8, 0.2);
            if (leg == 0) return;
            boss.lands();
            boss.shake(true);
            hits(near(boss.position().add(0, 1, 0), 3.4, -1), 12, 1, 0.5);
            Field.ring(boss, boss.floor(boss.position()), 10 + 2 * act(), 22, colour(), 6);
            boss.nextStage();
        }

        @Override
        public void stop() {
            boss.lands();
        }
    };

    /** A fan of iron, hung in the air long enough to see where each piece points. Wide apart: stand between them. */
    private void fan(float shift, int wide, Vec3 from) {
        Vec3 way = prey().subtract(from).multiply(1, 0, 1).normalize();
        double drop = (prey().y + 0.8 - from.y) / Math.max(4, prey().subtract(from).horizontalDistance());
        for (int i = -wide; i <= wide; i++) {
            if (shift != 0 && i == wide) continue;
            Vec3 d = way.yRot((i + shift) * 0.36F);
            Shot.fire(this, Shot.Kind.FILING, from.add(d.scale(2.2)), d.add(0, drop, 0).scale(0.8), 6).waits(20).lives(60).big(1.7F);
        }
        say(SoundEvents.CHAIN_HIT, 3F, 0.6F);
    }

    /** Pulls iron out of the ground, lets it hang so that you can see where it points, and lets it go. */
    private final LairMove<Ram> volley = new LairMove<>(this, "volley", 18, 42, 10, 16) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 7);
            if (t == 4) boss.say(SoundEvents.CHAIN_BREAK, 4F, 0.7F);
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 5);
            if (t == 0 || t == 24) fan(t == 0 ? 0 : 0.5F, t == 0 ? 1 : 2, boss.position().add(0, 1.2, 0));
        }
    };

    /** Horns locked, round and round each other, and across the floor after you. */
    private final LairMove<Ram> whirl = new LairMove<>(this, "whirl", 44, 128, 8, 8) {
        private Vec3 mid = Vec3.ZERO;
        private double turn, fast;

        @Override
        public void start() {
            super.start();
            Ram t = twin();
            if (!second() && t != null) t.startMove(t.whirl);
        }

        @Override
        public void windup(int t) {
            Ram o = twin();
            if (o == null) {
                boss.endMove();
                return;
            }
            if (t % 14 == 0 && !second()) Field.warn(boss, boss.floor(boss.position().lerp(o.position(), 0.5)), 4.4, 14);
            mid = boss.position().lerp(o.position(), 0.5);
            double left = boss.run(mid.add(boss.position().subtract(mid).multiply(1, 0, 1).normalize().scale(2.7)), 0.6, 11);
            boss.lookAt = mid;
            Vec3 d = boss.position().subtract(mid);
            turn = Math.atan2(d.z, d.x);
            fast = 0.05;
            if (!second() && left < 0.8 && o.position().distanceTo(boss.position()) < 6.6 && t > 12) {
                boss.nextStage();
                o.nextStage();
            }
        }

        @Override
        public void active(int t) {
            Ram o = twin();
            if (o == null || !o.doing("whirl")) {
                boss.endMove();
                return;
            }
            if (second()) return;                                    // the first moves them both
            fast = Math.min(0.34, fast + 0.007);
            turn += fast;
            mid = LodeYard.beside(boss.middle(), boss.inside(mid.add(prey().subtract(mid).multiply(1, 0, 1).normalize().scale(Math.min(0.3, t * 0.006))), 4));
            for (Ram r : List.of(boss, o)) {
                double a = turn + (r == boss ? 0 : Math.PI);
                Vec3 at = mid.add(Math.cos(a) * 2.8, 0, Math.sin(a) * 2.8);
                r.held = true;
                r.setPos(at.x, r.ground(at.x, at.z, boss.middle().y), at.z);
                r.setYRot((float) Gait.yawOf(mid.subtract(at)));
                r.yBodyRot = r.yHeadRot = r.getYRot();
                if (t % 3 == 0) for (LivingEntity e : at(at.add(0, 1.2, 0), 2.4)) if (r.strike(e, 8, new Vec3(-Math.sin(a), 0.5, Math.cos(a)))) r.say(SoundEvents.GOAT_RAM_IMPACT, 3F, 0.7F);
                if (t % 4 == 0) r.burst(new Hue(r.colour()), at.add(0, 1, 0), 3, 0.5, 0.1);
            }
            if (t % 9 == 0) boss.say(SoundEvents.GRINDSTONE_USE, 3F, 0.6F + (float) fast);
            if (t == 127) {                                      // and lets go
                for (Ram r : List.of(boss, o)) r.dash(new Vec3(-Math.sin(turn), 0, Math.cos(turn)).scale(r == boss ? 1.2 : -1.2));
                Field.ring(boss, boss.floor(mid), 13, 24, 0xC86AFF, 7);
                boss.shake(true);
                boss.startMove(stunned);
                o.startMove(o.stunned);
            }
        }
    };

    /** Both stop dead; and then north is south: what threw them off now holds them. */
    private final LairMove<Ram> turn = new LairMove<>(this, "turn", 34, 6, 16, 10) {
        @Override
        public void start() {
            super.start();
            sinceTurn = 0;
            Ram t = twin();
            if (!second() && t != null) t.startMove(t.turn);
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 3);
            if (t % 6 == 0 && !second()) boss.say(SoundEvents.LODESTONE_COMPASS_LOCK, 5F, 0.5F + t * 0.03F);
            boss.burst(new Mote(t / 3 % 2 == 0 ? RED : BLUE, 2.2F, 12), chest(), 5, 0.6, 0.1);
        }

        @Override
        public void active(int t) {
            if (t != 0) return;
            if (!second()) {
                entityData.set(TURNED, !entityData.get(TURNED));
                boss.say(SoundEvents.LIGHTNING_BOLT_IMPACT, 5F, 0.8F);
                boss.shake(true);
            }
            boss.burst(new Mote(colour(), 2.6F, 20), chest(), 60, 0.7, 0.4);
        }
    };

    private final LairMove<Ram> clash = new LairMove<>(this, "clash", 7, STUN, 18, 14) {
        @Override
        public void active(int t) {
            if (t % 24 == 8) boss.say(SoundEvents.GOAT_HURT, 3F, 0.4F);
            if (boss.comesRound() || twin() != null && twin().doing("clash") && boss.felt() + twin().felt() > boss.getMaxHealth() * 0.2F) boss.nextStage();
        }
    };

    private final LairMove<Ram> stunned = new LairMove<>(this, "stunned", 6, STUN, 14, 14) {
        @Override
        public void active(int t) {
            if (t % 28 == 6) boss.say(SoundEvents.GOAT_HURT, 3F, 0.4F);
            if (boss.comesRound()) boss.nextStage();
        }
    };

    private final LairMove<Ram> death = new LairMove<>(this, "death", 30, 66, 10, 0) {
        @Override
        public void start() {
            super.start();
            Ram t = twin();
            if (!second() && t != null) t.startMove(t.death);
            boss.side(second() ? -1 : 1);
        }

        @Override
        public void windup(int t) {
            if (t == 4) boss.say(SoundEvents.GOAT_SCREAMING_DEATH, 4F, second() ? 0.6F : 0.4F);
            if (t % 5 == 0) boss.burst(new Mote(colour(), 2.2F, 14), chest(), 8, 0.6, 0.2);
        }

        @Override
        public void active(int t) {
            Ram o = twin();
            if (t == 0) boss.say(SoundEvents.ANVIL_LAND, 4F, 0.4F);
            if (o != null && !second() && t % 5 == 0) for (int i = 1; i < 8; i++) boss.burst(new Hue(0xC86AFF), chest().lerp(o.chest(), i / 8.0), 1, 0.1, 0.02);
        }

        @Override
        public void recover(int t) {
            if (t != 8 || second()) return;
            for (Ram r : twin() == null ? List.of(boss) : List.of(boss, twin())) r.darts(new Hue(r.colour()), r.chest(), 70, 1.4, 0.8);
            boss.say(SoundEvents.ANVIL_DESTROY, 5F, 0.4F);
            boss.end();
        }
    };

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TURNED, false);
    }

    static Ram lay(net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.core.BlockPos home) {
        return lay(ForlornFossil.FERROX_AZUR.get(), level, home);
    }
}
