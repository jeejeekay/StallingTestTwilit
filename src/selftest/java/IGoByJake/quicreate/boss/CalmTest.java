package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.boss.earth.Drifting;
import IGoByJake.quicreate.boss.world.Isles;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.Event;

/** Build-only: nothing hostile turns up by itself on the bosses' islands at sea. */
final class CalmTest {
    private CalmTest() {
    }

    static void run() {
        var l = SelfTest.level;
        BlockPos c = new BlockPos(3000, l.getSeaLevel(), 3000);
        while (Isles.off(l, c, true) < 220) c = c.east(50);
        SelfTest.check("a night at sea is as before", asks(EntityType.ZOMBIE, MobSpawnType.NATURAL, c) == Event.Result.DEFAULT, "at " + c + " in " + l.dimension().location());
        Drifting.of(l).stays(c);
        SelfTest.check("no zombie, drowned or patrol on the island", asks(EntityType.ZOMBIE, MobSpawnType.NATURAL, c.offset(20, 1, 5)) == Event.Result.DENY && asks(EntityType.DROWNED, MobSpawnType.NATURAL, c.offset(0, -6, 44)) == Event.Result.DENY
                && asks(EntityType.PILLAGER, MobSpawnType.PATROL, c) == Event.Result.DENY, "");
        SelfTest.check("sheep, spawners, eggs and what is farther off as before", asks(EntityType.SHEEP, MobSpawnType.NATURAL, c) == Event.Result.DEFAULT && asks(EntityType.ZOMBIE, MobSpawnType.SPAWNER, c) == Event.Result.DEFAULT
                && asks(EntityType.ZOMBIE, MobSpawnType.SPAWN_EGG, c) == Event.Result.DEFAULT && asks(EntityType.ZOMBIE, MobSpawnType.NATURAL, c.east(60)) == Event.Result.DEFAULT, "");
        var again = l.getDataStorage();
        again.save();
        BlockPos bank = c;
        while (Isles.off(l, bank, true) > 20) bank = bank.offset(l.random.nextInt(1200) - 600, 0, l.random.nextInt(1200) - 600);
        SelfTest.check("none on an island that has always been there", asks(EntityType.SKELETON, MobSpawnType.NATURAL, bank) == Event.Result.DENY, "at " + bank);
    }

    private static Event.Result asks(EntityType<? extends net.minecraft.world.entity.Mob> type, MobSpawnType why, BlockPos at) {
        var mob = type.create(SelfTest.level);
        mob.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        var e = new MobSpawnEvent.PositionCheck(mob, SelfTest.level, why, null);
        MinecraftForge.EVENT_BUS.post(e);
        return e.getResult();
    }
}
