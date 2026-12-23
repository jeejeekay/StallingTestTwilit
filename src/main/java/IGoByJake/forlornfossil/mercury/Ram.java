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
 * Their yard is full of the same stuff, in two colours: spires in the floor, plates in the walls. A ram that runs into its
 * own colour is thrown off it and comes again, faster. A ram that runs into the other colour sticks to it, and is
 * helpless. So stand where it will miss you and hit the wrong thing. Ferrox runs, stamps and butts; Azur leaps from spire
 * to spire, throws iron and never stands still. They take turns, mostly. Late in the fight they change colours.
 */
public class Ram extends Paired {
    /** Whether the poles have changed places. Kept by the first. */
    private static final EntityDataAccessor<Boolean> TURNED = SynchedEntityData.defineId(Ram.class, EntityDataSerializers.BOOLEAN);
    public static final int RED = 0xFF4A3A, BLUE = 0x3484FF;
    public static final double ARENA = 21;

    public final Gait body = new Gait(RamBody.BUILD);
    private final Gait.Frame frame = new Gait.Frame(RamBody.BUILD);
    private double draw, drawO;
    private int sinceTurn;

    public Ram(EntityType<? extends Ram> type, Level level) {
        super(type, level, RED);
        barColour(BossEvent.BossBarColor.PURPLE);
        body.landing = this::foot;
    }

    public static AttributeSupplier.Builder attributes() {
        return PhasedBoss.attributes().add(Attributes.MAX_HEALTH, 400).add(Attributes.ARMOR, 4);
    }

    // ------------------------------------------------------------------ body

    @Override
    protected BossPart[] createParts() {
        return new BossPart[]{new BossPart(this, 1.1F, 1.1F), new BossPart(this, 1.4F, 1.3F), new BossPart(this, 1.3F, 1.3F)};
    }

    @Override
    protected void placeParts(BossPart[] parts) {
        parts[0].middle(body.now.head);
        parts[1].middle(body.now.chest);
        parts[2].middle(body.now.hips);
    }

    @Override
    protected void live(String move, int stage, double t, double n) {
        RamBody.pose(body, switch (move) {                             // Azur's own moves are held like others they share
            case "perch", "volley" -> stage == 1 && move.equals("perch") ? "hop" : "filings";
            case "dart" -> "charge";
            default -> move;
        }, stage, t, n, asleep(), side(), tickCount + (second() ? 57 : 0));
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

    // ------------------------------------------------------------------ two of them

    @Override
    protected boolean two() {
        return true;
    }

    @Override
    protected Vec3 beside() {
        return middle().add(forward().yRot(1.57F).scale(3.6));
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
        return doing("charge") || doing("pincer") || doing("dart") ? 0 : 1.7;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (asleep() || isRemoved() || dying() || first().dying() || second()) return;
        sinceTurn++;
        Ram t = twin();
        if (t != null && rushing() && t.rushing() && chest().distanceTo(t.chest()) < 2.4) clash(t);
    }

    private Vec3 chest() {
        return body.now.chest;
    }

    private boolean rushing() {
        return (doing("charge") || doing("pincer")) && stage() == BossMove.Stage.ACTIVE;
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
        startMove(stunned);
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

    /** They keep opposite each other, with you in between; whoever is not attacking keeps well off. */
    private void circle() {
        Ram t = twin();
        Vec3 p = prey();
        double off = t != null && t.attacking() ? 12 : 9;
        if (t != null && !second()) {
            Vec3 d = p.subtract(t.position()).multiply(1, 0, 1);
            if (d.length() > 1) {
                run(inside(p.add(d.normalize().scale(off)), 1.5), 0.3, 6);
                lookAt = p;
                return;
            }
        }
        prowl(p, off, 0.24 + 0.04 * act(), 6);
    }

    private BossMove<?> choose() {
        Ram t = twin();
        if (t != null && t.attacking() && (act() == 0 || random.nextInt(4) > 0)) return null;       // one at a time
        double far = prey().subtract(position()).horizontalDistance();
        int act = act();
        boolean free = t != null && t.move() == null;
        if (!second() && act > 1 && sinceTurn > 460 && free) return turn;
        if (!second()) {                                            // Ferrox: straight at you
            may(charge, far > 5 ? 9 : 3);
            may(butt, far < 5 ? 8 : 0);
            may(stomp, far < 10 ? 5 : 2);
        } else {                                                    // Azur: anywhere but where you look
            may(perch, 7);
            may(volley, far > 5 ? 6 : 2);
            may(dart, 6);
            may(butt, far < 4 ? 3 : 0);
        }
        if (act > 0) may(pincer, free ? 6 : 0);
        if (act > 1) may(whirl, free && !second() ? 6 : 0);
        return pick();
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

    /** What a run came to this tick. */
    private enum Met { NOTHING, OWN, OTHER, WALL }

    /** Straight on, striking whoever is before its horns; says what else was. */
    private Met rush(Vec3 way, double speed, float damage) {
        run(position().add(way.scale(8)), speed, 8);
        Vec3 brow = body.now.head.add(way.scale(0.5));
        hits(challengers().stream().filter(e -> e.getBoundingBox().inflate(0.7).contains(brow)).toList(), damage, 1.4, 0.45);
        if (tickCount % 2 == 0) burst(new Mote(colour(), 2F, 12), position().add(0, 0.5, 0), 4, 0.4, 0.02);
        Vec3 ahead = position().add(way.scale(1.7)).subtract(middle());
        int pole = LodeYard.pole(ahead);
        if (pole != 0 && ahead.dot(way) > (ahead.horizontalDistance() > 16 ? 0 : -99)) return pole == (red() ? 1 : -1) ? Met.OWN : Met.OTHER;
        return ahead.horizontalDistance() > LodeYard.WALL - 0.6 && ahead.dot(way) > 0 ? Met.WALL : Met.NOTHING;
    }

    /** Down the row of crosses. Off its own colour it comes straight back at you, up to three times. */
    private final LairMove<Ram> charge = new LairMove<>(this, "charge", 26, 220, 14, 18) {
        private Vec3 way = Vec3.ZERO;
        private int coil, bounced, ran;

        /** At you; off a pole, only as far round as a thing thrown back by it can go. */
        private void aims(int wait, @Nullable Vec3 off) {
            Vec3 at = prey().subtract(boss.position()).multiply(1, 0, 1).normalize();
            way = off == null || at.dot(off) > 0.25 ? at : way.subtract(off.scale(2 * way.dot(off))).multiply(1, 0, 1).normalize();
            coil = wait;
            ran = 0;
            lane(boss.position().add(way.scale(1.5)), boss.position().add(way.scale(17)), 2, wait, 0.8 + bounced * 0.08);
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
                aims(20, null);
                boss.say(SoundEvents.GOAT_PREPARE_RAM, 4F, 0.6F);
            }
            if (t > 6) boss.turnTo(boss.position().add(way.scale(5)), 12);
            if (t % 7 == 5) boss.burst(boss.soil(), boss.body.now.foot[0], 10, 0.3, 0.1);
            if (t == 25) coil = 0;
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
    private final LairMove<Ram> pincer = new LairMove<>(this, "pincer", 50, 46, 14, 22) {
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
            lane(boss.position().add(way.scale(1.5)), p, 2, 20, 0.85);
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
                if (far() > 2.6) boss.run(prey(), 0.3, 9);
            }
            if (t != 6) return;
            at = boss.position().add(boss.forward().scale(1.9));
            warn(at, 1.7, 15);
        }

        @Override
        public void active(int t) {
            if (t != 3) return;
            boss.say(SoundEvents.GOAT_RAM_IMPACT, 4F, 0.5F);
            hits(near(at.add(0, 1, 0), 1.8, -1), 10, 1.0, 0.4);
            boss.burst(boss.soil(), at, 30, 0.7, 0.2);
        }
    };

    /** Ferrox: up, and down with all four where the cross is, and the floor jumps. So should you. */
    private final LairMove<Ram> stomp = new LairMove<>(this, "hop", 22, 14, 16, 16) {
        private Vec3 from = Vec3.ZERO, to = Vec3.ZERO;

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 6);
            if (t != 4) return;
            from = boss.position();
            to = LodeYard.beside(boss.middle(), boss.inside(prey(), 1.5));
            warn(to, 2.6, 32);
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
            hits(near(boss.position().add(0, 1, 0), 2.6, -1), 10, 0.9, 0.5);
            Field.ring(boss, boss.floor(boss.position()), 9 + 2 * act(), 22, colour(), 5);
        }

        @Override
        public void stop() {
            boss.lands();
        }
    };

    /** Azur: onto the top of a spire, and off it again at you; sometimes by way of a second one. */
    private final LairMove<Ram> perch = new LairMove<>(this, "perch", 10, 150, 16, 14) {
        private Vec3 from = Vec3.ZERO, to = Vec3.ZERO;
        private int leap, at, hops;

        @Override
        public void start() {
            super.start();
            leap = 0;
            at = -1;
            hops = 1 + boss.random.nextInt(1 + act());
        }

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 8);
        }

        /** The spire that is neither this one nor right beside you, nearest first. */
        private int next() {
            int best = -1;
            double least = 1.0E9;
            for (int i = 0; i < LodeYard.SPIRES; i++) {
                Vec3 s = LodeYard.top(boss.middle(), i);
                double d = s.distanceTo(boss.position()) + boss.random.nextDouble() * 6;
                if (i != at && s.subtract(prey()).horizontalDistance() > 4 && d < least) {
                    least = d;
                    best = i;
                }
            }
            return best;
        }

        @Override
        public void active(int t) {
            int q = t % 34;
            if (q == 0) {
                from = boss.position();
                if (leap >= hops) {
                    to = LodeYard.beside(boss.middle(), boss.inside(prey(), 1.5));
                    warn(to, 2.1, 33);
                } else {
                    at = next();
                    to = at < 0 ? boss.position() : LodeYard.top(boss.middle(), at);
                }
            }
            if (q < 20) {                                           // looks before it leaps
                if (leap > 0) {
                    boss.held = true;
                    boss.setDeltaMovement(Vec3.ZERO);
                }
                boss.turnTo(leap >= hops ? prey() : to, 14);
                if (leap < hops && q < 12) boss.nudge(t);
                return;
            }
            if (q == 20) {
                from = boss.position();
                boss.say(SoundEvents.GOAT_LONG_JUMP, 4F, 0.9F);
            }
            double p = (q - 19) / 14.0;
            boss.held = true;
            boss.setNoGravity(true);
            boss.setPos(from.x + (to.x - from.x) * p, Mth.lerp(p, from.y, to.y) + 10 * p * (1 - p), from.z + (to.z - from.z) * p);
            boss.setDeltaMovement(Vec3.ZERO);
            if (q < 33) return;
            boss.say(SoundEvents.CHAIN_FALL, 3F, 0.8F);
            boss.burst(new Mote(colour(), 2F, 12), to, 20, 0.6, 0.2);
            if (leap++ < hops) return;
            boss.lands();
            hits(near(boss.position().add(0, 1, 0), 2.1, -1), 9, 0.8, 0.45);
            boss.burst(boss.soil(), boss.position(), 40, 0.8, 0.25);
            boss.nextStage();
        }

        @Override
        public void stop() {
            boss.lands();
        }
    };

    /** While it stands up there it may as well throw something. */
    private void nudge(int t) {
        if (t % 5 != 4) return;
        Vec3 at = chest().add(0, 1.2, 0), to = prey().add(0, 0.8, 0).subtract(at).normalize();
        Shot.fire(this, Shot.Kind.FILING, at, to.scale(0.7), 4).waits(12).lives(50);
        say(SoundEvents.CHAIN_HIT, 2F, 0.8F);
    }

    /** Azur: pulls iron out of the ground, lets it hang in a fan so that you can see where it points, and lets it go. */
    private final LairMove<Ram> volley = new LairMove<>(this, "volley", 18, 36, 10, 16) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 7);
            if (t == 4) boss.say(SoundEvents.CHAIN_BREAK, 4F, 0.7F);
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 5);
            if (t != 0 && t != 14 && !(t == 28 && act() > 0)) return;
            Vec3 way = prey().subtract(boss.position()).multiply(1, 0, 1).normalize();
            int wide = t == 14 ? 2 : 3;
            for (int i = -wide; i <= wide; i++) {
                Vec3 d = way.yRot((i + (t == 14 ? 0.5F : 0)) * 0.2F);
                Shot.fire(boss, Shot.Kind.FILING, boss.position().add(d.scale(1.8)).add(0, 1, 0), d.scale(0.66), 5).waits(16).lives(46);
            }
            boss.say(SoundEvents.CHAIN_HIT, 3F, 0.6F);
        }
    };

    /** Azur: three short dashes, each across the last. */
    private final LairMove<Ram> dart = new LairMove<>(this, "dart", 6, 78, 12, 12) {
        private Vec3 way = Vec3.ZERO;

        @Override
        public void active(int t) {
            int q = t % 26, k = t / 26;
            if (q == 0) {
                way = prey().subtract(boss.position()).multiply(1, 0, 1).normalize().yRot(k == 2 ? 0 : (k % 2 == 0 ? 0.45F : -0.45F));
                lane(boss.position().add(way.scale(1.5)), boss.position().add(way.scale(8.5)), 1.8, 14, 0.9);
            }
            if (q < 14) {
                boss.turnTo(boss.position().add(way.scale(5)), 14);
                return;
            }
            if (q == 14) boss.say(SoundEvents.TRIDENT_RIPTIDE_1, 3F, 0.9F);
            Met met = rush(way, 0.95, 8);
            if (met == Met.OTHER) boss.sticks(boss.position().add(way.scale(1.4)));
            else if (met != Met.NOTHING) boss.dash(way.scale(-0.5));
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
            if (t % 14 == 0 && !second()) Field.warn(boss, boss.floor(boss.position().lerp(o.position(), 0.5)), 3.4, 14);
            mid = boss.position().lerp(o.position(), 0.5);
            double left = boss.run(mid.add(boss.position().subtract(mid).multiply(1, 0, 1).normalize().scale(2)), 0.6, 11);
            boss.lookAt = mid;
            Vec3 d = boss.position().subtract(mid);
            turn = Math.atan2(d.z, d.x);
            fast = 0.05;
            if (!second() && left < 0.8 && o.position().distanceTo(boss.position()) < 5 && t > 12) {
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
            mid = boss.inside(mid.add(prey().subtract(mid).multiply(1, 0, 1).normalize().scale(Math.min(0.3, t * 0.006))), 3);
            for (Ram r : List.of(boss, o)) {
                double a = turn + (r == boss ? 0 : Math.PI);
                Vec3 at = mid.add(Math.cos(a) * 2.1, 0, Math.sin(a) * 2.1);
                r.held = true;
                r.setPos(at.x, r.ground(at.x, at.z, boss.middle().y), at.z);
                r.setYRot((float) Gait.yawOf(mid.subtract(at)));
                r.yBodyRot = r.yHeadRot = r.getYRot();
                if (t % 3 == 0) for (LivingEntity e : at(at.add(0, 1.2, 0), 1.9)) if (r.strike(e, 8, new Vec3(-Math.sin(a), 0.5, Math.cos(a)))) r.say(SoundEvents.GOAT_RAM_IMPACT, 3F, 0.7F);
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

    private final LairMove<Ram> clash = new LairMove<>(this, "clash", 7, 98, 18, 14) {
        @Override
        public void active(int t) {
            boss.stars(boss.body.now.head);
            if (t % 24 == 8) boss.say(SoundEvents.GOAT_HURT, 3F, 0.4F);
            if (first().pain + (twin() == null ? 0 : twin().pain) > boss.getMaxHealth() * 0.17F && t > 40) boss.nextStage();
        }
    };

    private final LairMove<Ram> stunned = new LairMove<>(this, "stunned", 6, 84, 14, 14) {
        @Override
        public void active(int t) {
            boss.stars(boss.body.now.head);
            if (t % 28 == 6) boss.say(SoundEvents.GOAT_HURT, 3F, 0.4F);
            if (boss.pain > boss.getMaxHealth() * 0.15F && t > 40) boss.nextStage();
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
