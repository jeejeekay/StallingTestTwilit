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
import IGoByJake.forlornfossil.entity.Prop;
import IGoByJake.forlornfossil.entity.Ray;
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
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Ferrox and Azur: twin rams, one the north of a magnet and one the south. The first of the pair is Ferrox.
 * <p>
 * Whatever either of them hits takes its charge. Then one of them throws you off and the other draws you in, and which
 * is which is up to you. They would fly together themselves if they ever ran close enough at the same time, and there is
 * only one thing they both run at. Late in the fight they turn about, and everything pulls the other way.
 */
public class Ram extends Paired {
    /** Whether the poles have changed places. Kept by the first. */
    private static final EntityDataAccessor<Boolean> TURNED = SynchedEntityData.defineId(Ram.class, EntityDataSerializers.BOOLEAN);
    public static final int RED = 0xFF4A3A, BLUE = 0x3484FF;
    public static final double ARENA = 21;
    private static final int KEEPS = 340;

    public final Gait body = new Gait(RamBody.BUILD);
    private final Gait.Frame frame = new Gait.Frame(RamBody.BUILD);
    /** Who carries which charge, and for how much longer: more than 0 is red, less is blue. Kept by the first. */
    private final Map<LivingEntity, Integer> charged = new HashMap<>();
    private double draw, drawO;
    private int sinceTurn;

    public Ram(EntityType<? extends Ram> type, Level level) {
        super(type, level, RED);
        barColour(BossEvent.BossBarColor.PURPLE);
        body.landing = this::foot;
    }

    public static AttributeSupplier.Builder attributes() {
        return PhasedBoss.attributes().add(Attributes.MAX_HEALTH, 440).add(Attributes.ARMOR, 6);
    }

    // ------------------------------------------------------------------ body

    @Override
    protected BossPart[] createParts() {
        return new BossPart[]{new BossPart(this, 1.3F, 1.3F), new BossPart(this, 1.7F, 1.5F), new BossPart(this, 1.6F, 1.5F)};
    }

    @Override
    protected void placeParts(BossPart[] parts) {
        parts[0].middle(body.now.head);
        parts[1].middle(body.now.chest);
        parts[2].middle(body.now.hips);
    }

    @Override
    protected void live(String move, int stage, double t, double n) {
        RamBody.pose(body, move, stage, t, n, asleep(), side(), tickCount + (second() ? 57 : 0));
        body.tick(position(), getYRot(), Mth.wrapDegrees(yHeadRot - getYRot()), this::ground);
        drawO = draw;
        draw = Mth.lerp(0.14, draw, move.equals("well") || move.equals("filings") && stage < 2 || move.equals("rail") || move.equals("whirl") || move.equals("turn") ? 1 : 0);
        if (level().isClientSide && !asleep() && random.nextInt(3) == 0) {
            Vec3 at = body.now.head.add((random.nextDouble() - 0.5) * 1.2, 0.4, (random.nextDouble() - 0.5) * 1.2);
            level().addParticle(new Hue(colour()), at.x, at.y, at.z, 0, 0.02, 0);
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
        return 1.3;
    }

    @Override
    protected int turnWeight() {
        return 6;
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
        return middle().add(forward().yRot(1.57F).scale(4.5));
    }

    @Nullable
    private Ram twin() {
        return other() instanceof Ram r ? r : null;
    }

    private Ram lead() {
        return (Ram) first();
    }

    @Override
    protected void roused() {
        stones();
    }

    @Override
    protected void settled() {
        charged.clear();
        entityData.set(TURNED, false);
        sinceTurn = 0;
    }

    /** The four stones, where they are missing. */
    private void stones() {
        List<Prop> have = props(Prop.Kind.LODESTONE);
        for (int i = 0; i < 4; i++) {
            Vec3 at = middle().add(new Vec3(12, 0, 0).yRot((float) (Math.PI / 4 + i * Math.PI / 2)));
            if (have.stream().noneMatch(p -> p.position().distanceTo(at) < 2)) Prop.put(this, Prop.Kind.LODESTONE, floor(at), i * 90);
        }
    }

    // ------------------------------------------------------------------ charges

    /** What this one carries: 1 red, -1 blue, 0 nothing. */
    public int charge(LivingEntity e) {
        return Integer.signum(lead().charged.getOrDefault(e, 0));
    }

    public void charge(LivingEntity e, boolean red) {
        Ram l = lead();
        int was = charge(e);
        l.charged.put(e, red ? KEEPS : -KEEPS);
        if (was == (red ? 1 : -1)) return;
        level().getEntitiesOfClass(Field.class, e.getBoundingBox().inflate(2), f -> f.on(e) && f.kind() == Field.POOL).forEach(Field::discard);
        Field.pool(l, e.position(), 0.8, KEEPS, red ? RED : BLUE, 0).follows(e).touches(1000000, x -> { });
        level().playSound(null, e.blockPosition(), SoundEvents.LODESTONE_COMPASS_LOCK, getSoundSource(), 2F, red ? 0.7F : 1.4F);
        Harm.burst(level(), new Hue(red ? RED : BLUE), e.position().add(0, 1, 0), 20, 0.5, 0.4);
    }

    /** It has hit someone: its charge goes over. */
    private boolean butts(List<LivingEntity> all, float damage, double flat, double up) {
        boolean any = false;
        for (LivingEntity e : all) {
            Vec3 d = e.position().subtract(position()).multiply(1, 0, 1).normalize().scale(flat).add(0, up, 0);
            if (!strike(e, damage, d)) continue;
            charge(e, red());
            any = true;
        }
        return any;
    }

    /** Like pushes like, and draws the other. Near a ram it is hard to stand against; far off it is a breeze. */
    private void tugs(double strength, double reach) {
        for (LivingEntity e : challengers()) {
            int c = charge(e);
            Vec3 d = e.position().subtract(position()).multiply(1, 0, 1);
            double far = d.length();
            if (c == 0 || far > reach || far < 0.5) continue;
            double much = strength * (1 - far / reach) * (c == (red() ? 1 : -1) ? 1 : -1);
            if (much < 0 && far < 2) continue;
            e.setDeltaMovement(e.getDeltaMovement().add(d.scale(much / far)));
            e.hurtMarked = true;
            if (tickCount % 3 == 0) burst(new Hue(c > 0 ? RED : BLUE), e.position().add(0, 0.9, 0), 1, 0.3, 0.05);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (asleep() || isRemoved() || dying() || first().dying()) return;
        tugs(0.055, 8);
        if (second()) return;
        sinceTurn++;
        for (Iterator<Map.Entry<LivingEntity, Integer>> it = charged.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<LivingEntity, Integer> e = it.next();
            int left = e.getValue() - Integer.signum(e.getValue());
            if (left == 0 || !e.getKey().isAlive()) it.remove();
            else e.setValue(left);
        }
        Ram t = twin();
        if (t != null && rushing() && t.rushing() && chest().distanceTo(t.chest()) < 2.9) clash(t);
    }

    private Vec3 chest() {
        return body.now.chest;
    }

    private boolean rushing() {
        return (doing("charge") || doing("pincer")) && stage() == BossMove.Stage.ACTIVE;
    }

    /** Head on. */
    private void clash(Ram t) {
        Vec3 at = chest().lerp(t.chest(), 0.5);
        flare(at, 40, 1.4, 0.7);
        t.darts(new Hue(t.colour()), at, 40, 1.4, 0.7);
        say(SoundEvents.ANVIL_LAND, 5F, 0.4F);
        say(SoundEvents.LIGHTNING_BOLT_IMPACT, 4F, 1.2F);
        shake(true);
        for (Ram r : List.of(this, t)) {
            r.dash(r.position().subtract(at).multiply(1, 0, 1).normalize().scale(0.7));
            r.side(r.random.nextBoolean() ? 1 : -1);
            r.startMove(r.clash);
        }
        take(getMaxHealth() * 0.05F, null);
    }

    // ------------------------------------------------------------------ the fight

    @Override
    protected List<BossPhase<?>> createPhases() {
        return List.of(new Act<>(this, "apart", 0.67, this::choose, this::circle, () -> { }), new Act<>(this, "field", 0.34, this::choose, this::circle, () -> next(true)),
                new Act<>(this, "reversal", -1, this::choose, this::circle, () -> next(false)));
    }

    /** A new act: the stones are back, and it opens with both of them. */
    private void next(boolean rails) {
        if (second()) return;
        stones();
        Ram t = twin();
        if (rails) {
            startMove(rail);
            if (t != null) t.startMove(t.well);
        } else startMove(turn);
    }

    /** They keep opposite each other, with you in between. */
    private void circle() {
        Ram t = twin();
        Vec3 p = prey();
        if (t != null && !second()) {
            Vec3 d = p.subtract(t.position()).multiply(1, 0, 1);
            if (d.length() > 1) {
                run(inside(p.add(d.normalize().scale(9)), 1.5), 0.32, 6);
                lookAt = p;
                return;
            }
        }
        prowl(p, 9, 0.24 + 0.04 * act(), 5);
    }

    private BossMove<?> choose() {
        Ram t = twin();
        double far = prey().subtract(position()).horizontalDistance();
        int act = act();
        boolean free = t != null && t.move() == null;
        if (!second() && act > 1 && sinceTurn > 420 && free) return turn;
        may(charge, far > 5 ? 7 : 2);
        may(butt, far < 5 ? 8 : 0);
        may(hop, far < 9 ? 4 : 1);
        may(filings, 4);
        may(well, t != null && !t.doing("well") && !t.doing("whirl") ? 3 : 0);
        may(pincer, free ? 7 : 0);
        if (act > 0) may(rail, props(Prop.Kind.LODESTONE).size() + (t == null ? 0 : t.props(Prop.Kind.LODESTONE).size()) > 1 && (t == null || !t.doing("rail")) ? 5 : 0);
        if (act > 1) may(whirl, free && !second() ? 8 : 0);
        return pick();
    }

    public boolean open() {
        return (doing("clash") || doing("stunned")) && stage() != BossMove.Stage.WINDUP;
    }

    @Override
    protected float suffers(DamageSource source, float amount, @Nullable Vec3 from) {
        if (doing("wake") || doing("turn")) return 0;
        float much = amount * (open() ? 1.6F : 0.6F);
        if (source.getEntity() instanceof LivingEntity by && charge(by) == (red() ? -1 : 1)) {           // drawn to it, and so is your blade
            much *= 1.35F;
            darts(new Hue(colour()), chest(), 6, 0.6, 0.6);
        }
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

    /** The one thing a ram always does. A stone in the way ends it badly for both. */
    private final LairMove<Ram> charge = new LairMove<>(this, "charge", 24, 62, 14, 16) {
        private Vec3 way = Vec3.ZERO;

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 8);
            if (t == 3) boss.say(SoundEvents.GOAT_PREPARE_RAM, 4F, 0.6F);
            if (t % 7 == 5) boss.burst(boss.soil(), boss.body.now.foot[0], 10, 0.3, 0.1);
            way = boss.forward();
        }

        @Override
        public void active(int t) {
            Vec3 d = prey().subtract(boss.position()).multiply(1, 0, 1).normalize();
            if (t < 16 && d.dot(way) > 0.3) way = way.lerp(d, 0.09).normalize();
            rush(way, 0.92, 12);
            Vec3 out = boss.position().add(way.scale(2)).subtract(boss.middle());
            if (t > 14 && out.horizontalDistance() > ARENA - 0.8 && out.dot(way) > 0) boss.nextStage();
        }
    };

    /** Runs, and hits whatever is before its horns: you, or a stone. */
    private void rush(Vec3 way, double speed, float damage) {
        run(position().add(way.scale(8)), speed, 6);
        Vec3 brow = body.now.head.add(way.scale(0.6));
        if (butts(challengers().stream().filter(e -> e.getBoundingBox().inflate(0.9).contains(brow)).toList(), damage, 1.5, 0.5)) say(SoundEvents.GOAT_RAM_IMPACT, 4F, 0.6F);
        for (Prop p : level().getEntitiesOfClass(Prop.class, getBoundingBox().inflate(3), p -> p.kind() == Prop.Kind.LODESTONE)) {
            if (p.position().distanceTo(new Vec3(brow.x, p.getY(), brow.z)) > 1.5) continue;
            say(SoundEvents.ANVIL_LAND, 4F, 0.6F);
            shake(false);
            if (p.wear(21, null)) for (int i = 0; i < 8; i++) Shot.fire(this, Shot.Kind.FILING, p.position().add(0, 1.4, 0), new Vec3(0.6, 0.05, 0).yRot(i * 0.785F), 5).lives(30);
            dash(way.scale(-0.6));
            startMove(stunned);
            return;
        }
    }

    /** Both at once from two sides, at whatever is in the middle. If that is nothing any more, so much the worse for them. */
    private final LairMove<Ram> pincer = new LairMove<>(this, "pincer", 46, 46, 14, 18) {
        private Vec3 way = Vec3.ZERO;

        @Override
        public void start() {
            super.start();
            Ram t = twin();
            if (t != null && t.move() == null) t.startMove(t.pincer);
        }

        @Override
        public void windup(int t) {
            Ram o = twin();
            Vec3 p = prey();
            if (t < 30 && o != null) {                              // to its own side of you
                Vec3 d = boss.position().subtract(o.position()).multiply(1, 0, 1).normalize();
                boss.run(boss.inside(p.add(d.scale(10)), 1), 0.55, 9);
                boss.lookAt = p;
            } else boss.turnTo(p, 11);
            if (t == 30) boss.say(SoundEvents.GOAT_PREPARE_RAM, 5F, second() ? 0.8F : 0.5F);
            way = boss.forward();
        }

        @Override
        public void active(int t) {
            Ram o = twin();
            Vec3 d = prey().subtract(boss.position()).multiply(1, 0, 1).normalize();
            if (t < 7 && d.dot(way) > 0.3) way = way.lerp(d, 0.12).normalize();
            if (o != null && o.doing("pincer") && t >= 7) {         // and here they begin to feel each other
                Vec3 to = o.position().subtract(boss.position()).multiply(1, 0, 1);
                if (to.length() < 9 && to.normalize().dot(way) > 0.4) way = way.lerp(to.normalize(), 0.22).normalize();
            }
            rush(way, 0.96, 13);
        }
    };

    private final LairMove<Ram> butt = new LairMove<>(this, "butt", 14, 9, 12, 10) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 9);
            if (far() > 3) boss.run(prey(), 0.3, 9);
        }

        @Override
        public void active(int t) {
            if (t != 3) return;
            boss.say(SoundEvents.GOAT_RAM_IMPACT, 4F, 0.5F);
            Vec3 at = boss.position().add(boss.forward().scale(2.4));
            butts(near(at.add(0, 1, 0), 2.2, -1), 11, 1.1, 0.45);
            Field.ring(boss, boss.floor(at), 5, 9, colour(), 0);
            boss.burst(boss.soil(), at, 30, 0.7, 0.2);
        }
    };

    /** Up, and down with all four. The ring gives you its charge; if you already have it, it only throws you. */
    private final LairMove<Ram> hop = new LairMove<>(this, "hop", 12, 14, 12, 12) {
        private Vec3 from = Vec3.ZERO, to = Vec3.ZERO;

        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 6);
            if (t != 11) return;
            from = boss.position();
            to = boss.inside(from.add(prey().subtract(from).multiply(0.5, 0, 0.5)), 1);
            boss.say(SoundEvents.GOAT_LONG_JUMP, 4F, 0.5F);
        }

        @Override
        public void active(int t) {
            boss.arc(from, to, (t + 1) / 14.0, 2.6);
        }

        @Override
        public void recover(int t) {
            boss.lands();
            if (t != 0) return;
            boss.say(SoundEvents.ANVIL_LAND, 4F, 0.5F);
            boss.shake(false);
            boss.burst(boss.soil(), boss.position(), 50, 1, 0.3);
            butts(near(boss.position().add(0, 1, 0), 2.6, -1), 10, 0.9, 0.5);
            Field.ring(boss, boss.floor(boss.position()), 12, 22, colour(), 5).touches(1, e -> charge(e, red()));
        }

        @Override
        public void stop() {
            boss.lands();
        }
    };

    /** Pulls the iron out of the ground, lets it hang, and lets it go. It bends toward the other charge. */
    private final LairMove<Ram> filings = new LairMove<>(this, "filings", 18, 40, 10, 16) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 6);
            if (t == 4) boss.say(SoundEvents.CHAIN_BREAK, 4F, 0.5F);
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 5);
            int each = act() > 0 ? 3 : 4;
            if (t % each != 0 || t > 32) return;
            LivingEntity e = boss.nearest();
            Vec3 at = chest().add(new Vec3(2.2, 0.8 + boss.random.nextDouble(), 0).yRot(t * 0.7F)), to = prey().add((boss.random.nextDouble() - 0.5) * 4, 0.8, (boss.random.nextDouble() - 0.5) * 4).subtract(at).normalize();
            boolean drawn = e != null && charge(e) == (red() ? -1 : 1), off = e != null && charge(e) == (red() ? 1 : -1);
            Shot.fire(boss, Shot.Kind.FILING, at, to.scale(0.62), 5).waits(22).homes(drawn ? e : null, 3.4).lands((s, on) -> {
                if (on != null) charge(on, red());
            }).lives(off ? 26 : 60);
            boss.say(SoundEvents.CHAIN_HIT, 2F, 0.6F + t * 0.02F);
        }
    };

    /** Digs in and turns it all the way up. The other one is seldom idle meanwhile. */
    private final LairMove<Ram> well = new LairMove<>(this, "well", 18, 84, 12, 18) {
        @Override
        public void windup(int t) {
            boss.turnTo(prey(), 6);
            if (t == 2) Field.pool(boss, boss.floor(boss.position()), 12, 100, colour(), 0);
        }

        @Override
        public void active(int t) {
            boss.turnTo(prey(), 3);
            if (t % 16 == 0) boss.say(SoundEvents.BEACON_AMBIENT, 4F, 0.5F);
            for (LivingEntity e : boss.challengers()) if (e.distanceTo(boss) < 12 && charge(e) == 0 && t % 20 == 10) charge(e, !red());         // whoever has nothing yet is given the wrong one
            tugs(0.16, 13);
            if (t % 14 == 6) butts(near(chest(), 2.7, -1), 8, 1.2, 0.4);
        }
    };

    /** From stone to stone, faster than you can turn round. A line shows where it goes next. */
    private final LairMove<Ram> rail = new LairMove<>(this, "rail", 12, RamBody.RailTicks * 5, 14, 18) {
        private Vec3 from = Vec3.ZERO, to = Vec3.ZERO;

        @Override
        public void active(int t) {
            int q = t % RamBody.RailTicks, leg = t / RamBody.RailTicks, line = RamBody.RailTicks - RamBody.RailFlies;
            if (q == 0) {
                from = boss.position();
                List<Prop> all = boss.level().getEntitiesOfClass(Prop.class, boss.room(), p -> p.kind() == Prop.Kind.LODESTONE);
                Vec3 p = prey();
                if (leg >= 2 + act() || all.isEmpty()) {
                    if (leg >= 3 + act()) {
                        boss.nextStage();
                        return;
                    }
                    to = p.add(p.subtract(from).multiply(1, 0, 1).normalize().scale(3));
                } else {                                            // the stone that takes it closest past you
                    Vec3 best = null;
                    double least = 99;
                    for (Prop s : all) {
                        double off = off(from, s.position(), p);
                        if (s.position().distanceTo(from) > 6 && off < least) {
                            least = off;
                            best = s.position();
                        }
                    }
                    to = best == null ? p : best.subtract(best.subtract(from).multiply(1, 0, 1).normalize().scale(1.9));
                }
                to = boss.inside(to, 0.5);
                Vec3 a = from.add(0, 1.2, 0), b = to.add(0, 1.2, 0);
                Ray.cast(boss, () -> boss.doing("rail") ? new Vec3[]{a, b} : null, 0.7, line + 4, 0, colour(), 0).through();
                boss.say(SoundEvents.BEACON_POWER_SELECT, 4F, 0.9F + leg * 0.15F);
            }
            if (q < line) {
                boss.turnTo(to, 24);
                return;
            }
            if (q == line) boss.say(SoundEvents.TRIDENT_RIPTIDE_2, 4F, 0.7F);
            double p = (q - line + 1.0) / RamBody.RailFlies;
            boss.arc(from, to, p, 0.35);
            butts(at(boss.body.now.chest.add(0, -0.4, 0), 1.7), 11, 1.3, 0.45);
            if (p >= 1) {
                boss.lands();
                boss.say(SoundEvents.ANVIL_LAND, 3F, 1);
                boss.darts(new Hue(colour()), chest(), 16, 0.9, 0.5);
            }
        }

        @Override
        public void stop() {
            boss.lands();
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
                Vec3 at = mid.add(Math.cos(a) * 2.7, 0, Math.sin(a) * 2.7);
                r.held = true;
                r.setPos(at.x, r.ground(at.x, at.z, boss.middle().y), at.z);
                r.setYRot((float) Gait.yawOf(mid.subtract(at)));
                r.yBodyRot = r.yHeadRot = r.getYRot();
                if (t % 3 == 0) for (LivingEntity e : at(at.add(0, 1.2, 0), 1.9)) if (r.strike(e, 8, new Vec3(-Math.sin(a), 0.5, Math.cos(a)))) charge(e, r.red());
                if (t % 4 == 0) r.burst(new Hue(r.colour()), at.add(0, 1, 0), 3, 0.5, 0.1);
            }
            if (t % 9 == 0) boss.say(SoundEvents.GRINDSTONE_USE, 3F, 0.6F + (float) fast);
            boolean stone = boss.level().getEntitiesOfClass(Prop.class, boss.room(), p -> p.kind() == Prop.Kind.LODESTONE && p.position().distanceTo(mid) < 3.4).stream().peek(p -> p.crumble(null)).count() > 0;
            if (stone) clash(o);                                     // a stone between them throws them both over
            else if (t == 127) {                                      // and lets go
                for (Ram r : List.of(boss, o)) r.dash(new Vec3(-Math.sin(turn), 0, Math.cos(turn)).scale(r == boss ? 1.2 : -1.2));
                Field.ring(boss, boss.floor(mid), 13, 24, 0xC86AFF, 7);
                boss.shake(true);
                boss.startMove(stunned);
                o.startMove(o.stunned);
            }
        }
    };

    /** Both stop dead; and then north is south. */
    private final LairMove<Ram> turn = new LairMove<>(this, "turn", 30, 6, 16, 10) {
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
            if (t % 3 == 0) boss.darts(new Hue(t / 3 % 2 == 0 ? RED : BLUE), chest(), 6, 0.6, 0.6);
        }

        @Override
        public void active(int t) {
            if (t != 0) return;
            if (!second()) {
                entityData.set(TURNED, !entityData.get(TURNED));
                boss.say(SoundEvents.LIGHTNING_BOLT_IMPACT, 5F, 0.8F);
                boss.shake(true);
            }
            boss.darts(new Hue(colour()), chest(), 40, 1.3, 0.5);
            Field.ring(boss, boss.floor(boss.position()), 10, 18, colour(), 0);
        }
    };

    private final LairMove<Ram> clash = new LairMove<>(this, "clash", 7, 98, 18, 14) {
        @Override
        public void active(int t) {
            if (t % 24 == 8) boss.say(SoundEvents.GOAT_HURT, 3F, 0.4F);
            if (first().pain + (twin() == null ? 0 : twin().pain) > boss.getMaxHealth() * 0.17F && t > 40) boss.nextStage();
        }
    };

    private final LairMove<Ram> stunned = new LairMove<>(this, "stunned", 6, 40, 14, 14) {
        @Override
        public void active(int t) {
            if (t == 6) boss.say(SoundEvents.GOAT_HURT, 3F, 0.4F);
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
            if (t % 5 == 0) boss.darts(new Hue(colour()), chest(), 8, 0.7, 0.8);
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
