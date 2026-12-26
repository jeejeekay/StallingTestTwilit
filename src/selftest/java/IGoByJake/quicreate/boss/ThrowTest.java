package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.boss.core.PhasedBoss;
import IGoByJake.quicreate.boss.entity.Pack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Build-only: the same throws on every real planet, under Ad Astra's own gravity, against how they go in the Overworld. */
final class ThrowTest {
    private static final String[] WORLDS = {"overworld", "moon", "mars", "mercury", "venus", "glacio"};
    /** Thrown to a spot 12 blocks off, this steeply. */
    private static final double[] SENDS = {0.36, 0.55, 0.66, 0.85, 1.25};
    /** Struck, with this much along and up. */
    private static final double[][] BLOWS = {{0.8, 0.35}, {1.1, 0.5}, {1.3, 0.66}, {0.45, 1.15}, {0.12, 1.3}};

    private static final class One {
        Dummy who;
        String name;
        Vec3 from, at;
        double high;
        int ticks;
        float hurt;
        boolean up, down;
    }

    private static final Map<String, One> HOME = new LinkedHashMap<>();
    private static final Map<net.minecraft.world.entity.LivingEntity, Float> FELL = new WeakHashMap<>();
    private static List<One> all = new ArrayList<>();

    private ThrowTest() {
    }

    static void steps() {
        MinecraftForge.EVENT_BUS.addListener((LivingHurtEvent e) -> {
            if (e.getSource().is(DamageTypeTags.IS_FALL)) FELL.merge(e.getEntity(), e.getAmount(), Float::sum);
        });
        for (String w : WORLDS) SelfTest.step("throws: on " + w, 260, () -> begin(w), () -> flies(w));
    }

    private static final BlockPos SPOT = new BlockPos(1608, 0, 1608);

    private static BlockPos spot(ServerLevel l) {
        return SPOT.atY(l.getMaxBuildHeight() - 40);
    }

    private static void begin(String w) {
        ServerLevel l = HomeTest.world(SelfTest.level.getServer(), w);
        BlockPos mid = spot(l);
        HomeTest.fetch(l, mid, 3);
        for (BlockPos p : BlockPos.betweenClosed(mid.offset(-24, 0, -24), mid.offset(24, 0, 24))) l.setBlock(p, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
        PhasedBoss boss = Bosses.RAT_KING.get().create(l);
        boss.moveTo(mid.getX() - 20, mid.getY() + 1, mid.getZ(), 0, 0);
        all = new ArrayList<>();
        int row = 0;
        for (double up : SENDS) add(l, mid, "thrown " + up, row++, d -> boss.sends(d, d.position().add(12, 0, 0), up));
        for (double[] b : BLOWS) add(l, mid, "struck " + b[0] + " " + b[1], row++, d -> boss.strike(d, 1, new Vec3(b[0], b[1], 0)));
    }

    private static void add(ServerLevel l, BlockPos mid, String name, int row, java.util.function.Consumer<Dummy> does) {
        One o = new One();
        o.name = name;
        o.who = new Dummy(l);
        o.from = new Vec3(mid.getX() - 14, mid.getY() + 1, mid.getZ() - 18 + row * 4);
        o.who.moveTo(o.from.x, o.from.y, o.from.z);
        l.addFreshEntity(o.who);
        o.who.setOnGround(true);
        does.accept(o.who);
        all.add(o);
    }

    private static boolean flies(String w) {
        boolean done = true;
        for (One o : all) {
            if (o.down) continue;
            o.who.invulnerableTime = 0;                              // no air, too cold: that is not what is looked at here
            o.who.clearFire();
            if (!o.who.onGround()) o.up = true;
            o.high = Math.max(o.high, o.who.getY() - o.from.y);
            o.ticks++;
            if (o.up && o.who.onGround()) {
                o.down = true;
                o.at = o.who.position();
                o.hurt = FELL.getOrDefault(o.who, 0F);
            } else done = false;
        }
        if (!done) return false;
        ServerLevel l = HomeTest.world(SelfTest.level.getServer(), w);
        double pull = Pack.gravity(all.get(0).who);
        boolean ok = true;
        for (One o : all) {
            One h = w.equals("overworld") ? o : HOME.get(o.name);
            if (h == o) HOME.put(o.name, o);
            double far = o.at.x - o.from.x, there = h.at.x - h.from.x;
            boolean lands = !o.name.startsWith("thrown") || Math.abs(far - 12) < 1.2, right = lands && Math.abs(o.high - h.high) < 0.4 && Math.abs(far - there) < 1 && (h.hurt >= 3 ? Math.abs(o.hurt - h.hurt) <= 1 : o.hurt <= h.hurt);
            ok &= right;
            SelfTest.check("throws: " + w + String.format(" (%.3f): ", pull) + o.name, right, String.format("%.1f high, %.1f far, %d ticks, %.0f hurt; Overworld %.1f, %.1f, %d, %.0f", o.high, far, o.ticks, o.hurt, h.high, there, h.ticks, h.hurt));
            o.who.discard();
        }
        BlockPos mid = spot(l);
        for (BlockPos p : BlockPos.betweenClosed(mid.offset(-24, 0, -24), mid.offset(24, 0, 24))) l.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        HomeTest.leave(l, mid, 3);
        return ok;
    }
}
