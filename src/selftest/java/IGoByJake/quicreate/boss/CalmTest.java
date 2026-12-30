package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.boss.earth.Driftback;
import IGoByJake.quicreate.boss.fossil.FossilBoss;
import IGoByJake.quicreate.boss.world.ArenaPiece;
import IGoByJake.quicreate.boss.world.Arenas;
import IGoByJake.quicreate.boss.world.WayPiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.Event;

import java.util.ArrayList;
import java.util.List;

/** Build-only: nothing hostile turns up by itself in a boss's home until the boss is beaten, and no sinkhole goes through the Fossil's hall. */
final class CalmTest {
    private static BlockPos isle;
    private static Driftback turtle;
    private static final List<BlockPos> HALLS = new ArrayList<>();
    private static FossilBoss fossil;

    private CalmTest() {
    }

    static void steps() {
        SelfTest.step("calm: an island with its turtle", 100, () -> {
            ServerLevel l = SelfTest.level;
            isle = new BlockPos(1500, l.getSeaLevel() + 2, 1500);
            HomeTest.fetch(l, isle, 5);
            SelfTest.check("a night at sea is as before", asks(l, EntityType.ZOMBIE, MobSpawnType.NATURAL, isle) == Event.Result.DEFAULT, "");
            Arenas.ISLE.rises(l, isle);
        }, () -> SelfTest.waited > 40);
        SelfTest.step("calm: while it lives, and after", 100, () -> {
            ServerLevel l = SelfTest.level;
            turtle = l.getEntitiesOfClass(Driftback.class, new AABB(isle).inflate(40)).stream().findFirst().orElse(null);
            SelfTest.check("no zombie, drowned or patrol while it lives", turtle != null && asks(l, EntityType.ZOMBIE, MobSpawnType.NATURAL, isle.offset(20, 1, 5)) == Event.Result.DENY && asks(l, EntityType.DROWNED, MobSpawnType.NATURAL, isle.offset(0, -6, 44)) == Event.Result.DENY
                    && asks(l, EntityType.PILLAGER, MobSpawnType.PATROL, isle) == Event.Result.DENY, "" + turtle);
            SelfTest.check("sheep, spawners, eggs and what is farther off as before", asks(l, EntityType.SHEEP, MobSpawnType.NATURAL, isle) == Event.Result.DEFAULT && asks(l, EntityType.ZOMBIE, MobSpawnType.SPAWNER, isle) == Event.Result.DEFAULT
                    && asks(l, EntityType.ZOMBIE, MobSpawnType.SPAWN_EGG, isle) == Event.Result.DEFAULT && asks(l, EntityType.ZOMBIE, MobSpawnType.NATURAL, isle.east(70)) == Event.Result.DEFAULT, "");
            if (turtle != null) turtle.discard();
        }, () -> SelfTest.waited > 5);
        SelfTest.step("calm: beaten", 20, () -> SelfTest.check("beaten, the island is like any other", asks(SelfTest.level, EntityType.ZOMBIE, MobSpawnType.NATURAL, isle) == Event.Result.DEFAULT, ""), () -> true);

        SelfTest.step("mars: nothing goes through the Fossil's halls", 0, () -> {
            ServerLevel l = HomeTest.world(SelfTest.level.getServer(), "mars");
            var structures = l.registryAccess().registryOrThrow(Registries.STRUCTURE);
            var site = structures.get(new ResourceLocation("cataclysm:desert_site"));
            var shrine = structures.get(Bosses.id("sunken_shrine"));
            var state = l.getChunkSource().getGeneratorState();
            var sets = l.registryAccess().registryOrThrow(Registries.STRUCTURE_SET);
            var sp = (RandomSpreadStructurePlacement) sets.get(Bosses.id("desert_sites")).placement();
            var hp = (RandomSpreadStructurePlacement) sets.get(Bosses.id("sunken_shrine")).placement();
            int halls = 0, shrines = 0, holes = 0, rooms = 0, through = 0;
            List<BlockPos> hit = new ArrayList<>();
            for (int x = -110; x <= 110; x++) for (int z = -110; z <= 110; z++) {
                if (!sp.isStructureChunk(state, x, z)) continue;
                StructureStart s = l.getChunk(x, z, ChunkStatus.STRUCTURE_STARTS).getStartForStructure(site);
                if (s == null || !s.isValid()) continue;
                for (var p : s.getPieces()) if (p instanceof ArenaPiece hall) {
                    halls++;
                    BlockPos c = hall.centre();
                    HALLS.add(c);
                    boolean near = false;
                    for (int i = -9; i <= 9; i++) for (int k = -9; k <= 9; k++) {
                        ChunkPos at = new ChunkPos((c.getX() >> 4) + i, (c.getZ() >> 4) + k);
                        if (!hp.isStructureChunk(state, at.x, at.z)) continue;
                        StructureStart o = l.getChunk(at.x, at.z, ChunkStatus.STRUCTURE_STARTS).getStartForStructure(shrine);
                        if (o == null || !o.isValid()) continue;
                        shrines++;
                        for (var q : o.getPieces()) {
                            var b = q.getBoundingBox();
                            if (b.minX() > c.getX() + 29 || b.maxX() < c.getX() - 29 || b.minZ() > c.getZ() + 29 || b.maxZ() < c.getZ() - 29 || b.minY() > c.getY() + 24 || b.maxY() < c.getY() - 5) continue;
                            if (q instanceof ArenaPiece) rooms++;
                            else if (b.maxY() > c.getY() + 40) {
                                holes++;
                                near = true;
                            } else through++;
                        }
                    }
                    if (near) hit.add(c);
                }
            }
            SelfTest.check("mars: no shrine's room or sinkhole at a hall", halls > 8 && rooms == 0 && holes == 0, halls + " halls, " + shrines + " shrines near them, rooms " + rooms + ", sinkholes " + holes + " at " + hit + ", other ways whose boxes touch " + through);
        }, () -> true);
        SelfTest.step("mars: one of them, made", 200, () -> {
            if (!HALLS.isEmpty()) for (int i = 0; i < Math.min(4, HALLS.size()); i++) HomeTest.fetch(HomeTest.world(SelfTest.level.getServer(), "mars"), HALLS.get(i), 3);
        }, () -> SelfTest.waited > 80);
        SelfTest.step("mars: its floor is whole, and is mended", 100, () -> {
            ServerLevel l = HomeTest.world(SelfTest.level.getServer(), "mars");
            for (int i = 0; i < Math.min(4, HALLS.size()); i++) SelfTest.check("mars: floor of the hall at " + HALLS.get(i), gone(l, HALLS.get(i)) < 5, gone(l, HALLS.get(i)) + " blocks of it gone");
            BlockPos c = HALLS.get(0);
            fossil = l.getEntitiesOfClass(FossilBoss.class, new AABB(c).inflate(40)).stream().findFirst().orElse(null);
            SelfTest.check("mars: quiet while the Fossil lies there", fossil != null && asks(l, EntityType.SKELETON, MobSpawnType.NATURAL, c.offset(8, 1, 0)) == Event.Result.DENY, "" + fossil);
            for (int y = -5; y < 0; y++) for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) l.setBlock(c.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);
            int was = gone(l, c), put = Arenas.BONEYARD.mends(l, c);
            SelfTest.check("mars: a hole through its floor is mended", was > 500 && put >= was && gone(l, c) == 0, was + " gone, " + put + " put back");
            l.setBlock(c.offset(3, -1, 3), Blocks.AIR.defaultBlockState(), 2);
            SelfTest.check("mars: what somebody has dug is not", Arenas.BONEYARD.mends(l, c) == 0, "");
            if (fossil != null) fossil.discard();
        }, () -> SelfTest.waited > 5);
        SelfTest.step("mars: beaten", 20, () -> SelfTest.check("mars: beaten, anything may live there", asks(HomeTest.world(SelfTest.level.getServer(), "mars"), EntityType.SKELETON, MobSpawnType.NATURAL, HALLS.get(0).offset(8, 1, 0)) == Event.Result.DEFAULT, ""), () -> true);
    }

    private static int gone(ServerLevel l, BlockPos c) {
        int n = 0;
        for (int y = -5; y < 0; y++) for (int x = -28; x <= 28; x++) for (int z = -28; z <= 28; z++) {
            var be = Arenas.BONEYARD.at(x, y, z);
            if (be != null && be.canOcclude() && l.getBlockState(c.offset(x, y, z)).isAir()) n++;
        }
        return n;
    }

    private static Event.Result asks(ServerLevel l, EntityType<? extends net.minecraft.world.entity.Mob> type, MobSpawnType why, BlockPos at) {
        var mob = type.create(l);
        mob.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        var e = new MobSpawnEvent.PositionCheck(mob, l, why, null);
        MinecraftForge.EVENT_BUS.post(e);
        return e.getResult();
    }
}
