package IGoByJake.quicreate.boss.client;

import IGoByJake.quicreate.boss.Fight;
import IGoByJake.quicreate.boss.Bosses;
import IGoByJake.quicreate.boss.core.LairBoss;
import IGoByJake.quicreate.boss.core.PhasedBoss;
import IGoByJake.quicreate.boss.world.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import IGoByJake.quicreate.boss.Dummy;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Consumer;

/** Build-only: one boss in its arena, put through its moves for the camera. */
public class Stage<T extends PhasedBoss> {
    public final String tag;
    public final Arena arena;
    public final BlockPos centre;
    final Class<T> kind;
    /** How far its room reaches. */
    public final int out;
    public T boss;
    public Dummy bait;
    /** Leaves what stands in the room standing between acts. */
    public boolean keeps;
    /** How it wakes: what is done before it does, and from where that is seen. */
    public Consumer<T> before;
    public Vec3 wakesFrom, wakesTo;

    public Stage(String tag, Fight<T> fight) {
        this.tag = tag;
        arena = fight.arena;
        centre = fight.centre;
        kind = fight.kind;
        out = arena.out;
    }

    /** For the one that has no arena of its own kind. */
    Stage(String tag, Class<T> kind, BlockPos centre, int out) {
        this.tag = tag;
        this.kind = kind;
        this.centre = centre;
        this.out = out;
        arena = null;
    }

    public Vec3 d(double x, double y, double z) {
        return Vec3.atBottomCenterOf(centre).add(x, y, z);
    }

    /** The place from above and from inside, and it asleep, then waking: shots 0 to 3. */
    public void open(Vec3 above, Vec3 inside, Vec3 asleep, int wakes) {
        Demo.shot(tag + "_00_place", 130, p -> {
            p.setGameMode(GameType.SPECTATOR);
            p.serverLevel().setDayTime(6000);
            p.serverLevel().getEntitiesOfClass(Dummy.class, box()).forEach(Entity::discard);
            arena.build(p.serverLevel(), centre);
            Demo.look(p, above, d(0, 1.5, 0));
        });
        Demo.shot(tag + "_01_inside", 40, p -> Demo.look(p, inside, d(0, 2, 0)));
        Demo.shot(tag + "_02_asleep", 40, p -> Demo.look(p, asleep, d(0, 0.8, 0)));
        Demo.shot(tag + "_03_wakes_0", 24, p -> {
            boss = p.serverLevel().getEntitiesOfClass(kind, box(), b -> !(b instanceof LairBoss l) || l.leads()).get(0);
            bait = new Dummy(p.level());
            bait.setNoAi(true);
            bait.setInvulnerable(true);
            bait.setInvisible(true);
            bait.moveTo(d(0, 0, 8));
            p.level().addFreshEntity(bait);
            boss.setTarget(bait);
            if (before != null) before.accept(boss);
            if (boss instanceof LairBoss b) b.rouse();
            if (wakesFrom != null) Demo.look(p, wakesFrom, wakesTo);
            else Demo.look(p, asleep.add(asleep.subtract(d(0, 0, 0)).normalize().scale(2)).add(0, 1, 0), d(0, 1.6, 0.5));
        });
        if (Demo.ROARS) {
            int starts = switch (tag) { case "rat" -> 50; case "turtle" -> 81; case "crab" -> 46; case "mole" -> 35; case "shear" -> 58 + IGoByJake.quicreate.boss.moon.ShearBody.FINDS; case "ray" -> 30; case "newt" -> 29; case "rams" -> 37; default -> 67; };
            Vec3 from = switch (tag) { case "turtle" -> d(-15, 7, 3); case "shear" -> d(-8, 4, 8); case "ray" -> d(-9, 5, 15); case "newt" -> d(-6, 3, 8); case "rams" -> d(-7, 3, 16); default -> d(-10, 4, 9); };
            Vec3 to = switch (tag) { case "turtle" -> d(2, 3, 13); case "shear" -> d(0, 3, 2.5); case "ray" -> d(0, 9.5, 2); case "newt" -> d(0, 1.6, 2); case "rams" -> d(1, 1.8, 10.5); default -> d(0, 2.4, 2.5); };
            for (int v = 1; v <= 2; v++) {
                int k = v;
                Demo.shot("roar_" + tag + "_" + v + "_go", starts - 4, p -> {
                    PhasedBoss.INTRO = k;
                    boss.endMove();
                    Vec3 m = d(0, 0, tag.equals("rams") ? 8 : 0);
                    boss.moveTo(m.x, tag.equals("ray") ? m.y + 9 : m.y, m.z);
                    boss.setDeltaMovement(Vec3.ZERO);
                    boss.setYRot(0);
                    bait.moveTo(d(0, 0, tag.equals("rams") ? 18 : 12));
                    boss.setTarget(bait);
                    Fight.start(boss, "wake");
                    Demo.look(p, from, to);
                });
                for (int i = 0; i < 24; i++) Demo.shot(String.format("roar_%s_%d_%02d", tag, v, i), 2, p -> { });
            }
            return;
        }
        if (Demo.INTROS) {
            for (int i = 10; i < 25; i++) Demo.shot(tag + "_03_wakes_" + i, 6, p -> { });
            return;
        }
        for (int i = 1; i <= wakes; i++) Demo.shot(tag + "_03_wakes_" + (wakes > 9 ? String.format("%02d", i) : i), wakes > 9 ? 6 : 16, p -> { });
    }

    AABB box() {
        return AABB.ofSize(d(0, 0, 0), out * 2 + 20, 90, out * 2 + 20);
    }

    /** In the middle facing south, in this phase, prey at this place, starting this move; then so many pictures, so far apart. */
    public void act(String name, int phase, String move, Consumer<T> dress, Vec3 prey, Vec3 from, Vec3 to, int first, int apart, int count) {
        Demo.shot(tag + "_" + name + "_0", first, p -> {
            boss.endMove();
            p.serverLevel().getEntitiesOfClass(Entity.class, box(), e -> e != boss && e != bait && !(e instanceof LairBoss) && !(keeps && e instanceof IGoByJake.quicreate.boss.entity.Prop) && ForgeRegistries.ENTITY_TYPES.getKey(e.getType()).getNamespace().equals(Bosses.MODID)).forEach(Entity::discard);
            if (phase >= 0 && boss.phaseIndex() != phase) boss.setPhase(phase);
            boss.endMove();
            Vec3 m = d(0, 0, 0);
            boss.moveTo(m.x, m.y, m.z);
            boss.setDeltaMovement(Vec3.ZERO);
            boss.face(0);
            boss.setHealth(boss.getMaxHealth());
            if (dress != null) dress.accept(boss);
            bait.moveTo(tag.equals("rat") ? new Vec3(prey.x, LairBoss.ground(boss.level(), prey.x, prey.z, prey.y + 2.4), prey.z) : prey);
            boss.setTarget(bait);
            if (!move.isEmpty()) Fight.start(boss, move);
            Demo.look(p, from, to);
        });
        for (int i = 1; i < count; i++) Demo.shot(tag + "_" + name + "_" + i, apart, p -> { });
    }

    public void then(String name, int wait, Consumer<ServerPlayer> what) {
        Demo.shot(tag + "_" + name, wait, what);
    }
}
