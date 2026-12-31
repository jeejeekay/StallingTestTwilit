package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.boss.Strangers;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.UUID;

/** Build-only: the bosses of Cataclysm and Mowzie's Mobs: when each of them lets its frame begin for whoever it goes for, and that it does so once. And a flat place on every planet for the films. */
public final class StrangersTest {
    private StrangersTest() {
    }

    public static void does(Object of, String name, Class<?>[] types, Object... with) {
        try {
            of.getClass().getMethod(name, types).invoke(of, with);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** What the player does to wake it, if it does not do so by itself. */
    public static void wake(Mob b) {
        String n = ForgeRegistries.ENTITY_TYPES.getKey(b.getType()).getPath();
        Class<?>[] flag = {boolean.class}, number = {int.class};
        if (n.equals("ancient_remnant")) {
            does(b, "setNecklace", flag, true);
            does(b, "setAttackState", number, 2);
        } else if (n.equals("the_harbinger")) does(b, "setIsAct", flag, true);
        else if (n.equals("scylla")) does(b, "setAct", flag, true);
    }

    /** As it is found in its building. */
    public static Mob sleeping(ServerLevel l, String kind) {
        Mob b = (Mob) ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(kind)).create(l);
        String n = kind.substring(kind.indexOf(':') + 1);
        Class<?>[] flag = {boolean.class};
        if (n.equals("ancient_remnant")) does(b, "setNecklace", flag, false);
        else if (n.equals("the_harbinger")) does(b, "setIsAct", flag, false);
        else if (n.equals("scylla")) does(b, "setAct", flag, false);
        b.setPersistenceRequired();
        return b;
    }

    private static List<?> waiting() {
        try {
            var f = Strangers.class.getDeclaredField("WAITING");
            f.setAccessible(true);
            return (List<?>) f.get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static void steps() {
        for (String planet : new String[]{"moon", "mars", "venus", "mercury", "glacio"}) SelfTest.step(planet + ": a flat place", 0, () -> {
            ServerLevel l = HomeTest.world(SelfTest.level.getServer(), planet);
            BlockPos best = null;
            int least = 999;
            for (int k = 0; k < 10; k++) {
                BlockPos at = new BlockPos(1200 + 96 * k, 0, 900);
                HomeTest.fetch(l, at, 2);
                int low = 999, high = -999;
                for (int x = -20; x <= 20; x += 5) for (int z = -20; z <= 20; z += 5) {
                    int y = l.getHeight(Heightmap.Types.WORLD_SURFACE, at.getX() + x, at.getZ() + z);
                    low = Math.min(low, y);
                    high = Math.max(high, y);
                }
                if (high - low < least && low > l.getMinBuildHeight() + 8) {
                    least = high - low;
                    best = at.atY(l.getHeight(Heightmap.Types.WORLD_SURFACE, at.getX(), at.getZ()));
                }
                HomeTest.leave(l, at, 2);
            }
            HomeTest.fetch(l, best, 3);
            var stone = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("ad_astra", planet + "_stone")).defaultBlockState();
            for (BlockPos p : BlockPos.betweenClosed(best.offset(-18, -2, -18), best.offset(18, 20, 18))) if (Math.hypot(p.getX() - best.getX(), p.getZ() - best.getZ()) < 18.5) l.setBlock(p, p.getY() < best.getY() ? stone : Blocks.AIR.defaultBlockState(), 2);
            HomeTest.FOUND.put("flat_" + planet, best);
            SelfTest.check(planet + ": a flat place", least < 60, best + ", " + least);
            HomeTest.leave(l, best, 3);
        }, () -> true);
        for (String kind : "cataclysm:ender_guardian cataclysm:ancient_remnant cataclysm:the_harbinger cataclysm:ignis cataclysm:netherite_monstrosity cataclysm:the_leviathan cataclysm:scylla cataclysm:maledictus mowziesmobs:frostmaw mowziesmobs:ferrous_wroughtnaut mowziesmobs:umvuthi mowziesmobs:sculptor".split(" ")) {
            Object[] it = new Object[2];
            int[] took = {-1};
            SelfTest.step(kind + ": begins", 200, () -> {
                ServerLevel l = HomeTest.world(SelfTest.level.getServer(), "mars");
                BlockPos c = HomeTest.FOUND.get("flat_mars");
                HomeTest.fetch(l, c, 2);
                Mob b = sleeping(l, kind);
                b.moveTo(c.getX() + 0.5, c.getY(), c.getZ() + 0.5, 0, 0);
                l.addFreshEntity(b);
                FakePlayer p = new FakePlayer(l, new com.mojang.authlib.GameProfile(UUID.randomUUID(), "somebody"));
                p.moveTo(c.getX() + 0.5, c.getY(), c.getZ() + 4.4);
                it[0] = b;
                it[1] = p;
            }, () -> {
                Mob b = (Mob) it[0];
                FakePlayer p = (FakePlayer) it[1];
                if (SelfTest.waited < 5) return false;
                if (SelfTest.waited == 5) {
                    b.setTarget(p);
                    SelfTest.check(kind + ": waits for its moment", waiting().size() == 1, waiting().size() + "");
                    wake(b);
                    if (kind.endsWith("frostmaw")) b.hurt(b.damageSources().playerAttack(p), 1);          // it looks round for whoever is really there
                }
                if (b.getTarget() != p) b.setTarget(p);
                if (SelfTest.waited > 6 && waiting().isEmpty()) {
                    took[0] = SelfTest.waited - 5;
                    b.setTarget(null);
                    b.setTarget(p);
                    SelfTest.check(kind + ": begins, and only once", waiting().isEmpty(), "after " + took[0] + " ticks");
                    b.discard();
                    return true;
                }
                return false;
            });
            SelfTest.step(kind + ": gone", 0, () -> {
                if (took[0] < 0) SelfTest.check(kind + ": begins, and only once", false, "never; " + waiting().size());
                ((Mob) it[0]).discard();
            }, () -> true);
        }
    }
}
