package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.planet.VoidSpin;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.registries.ForgeRegistries;

/** Void Motors from one world to another, and while the one that is driven is not loaded. */
public final class SpinTest {
    private SpinTest() {
    }

    private static BlockState at(String id, Direction way) {
        BlockState s = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id)).defaultBlockState();
        return s.hasProperty(BlockStateProperties.FACING) ? s.setValue(BlockStateProperties.FACING, way) : s.setValue(BlockStateProperties.HORIZONTAL_FACING, way);
    }

    private static float speed(ServerLevel l, BlockPos p) {
        return l.getBlockEntity(p) instanceof KineticBlockEntity k ? k.getSpeed() : -999;
    }

    static void steps() {
        BlockPos far = new BlockPos(1204, 150, 1204), home = new BlockPos(2004, 150, 2004);
        ServerLevel[] l = new ServerLevel[2];
        SelfTest.step("spin: a drive on Mars, a press at home", 900, () -> {
            l[0] = HomeTest.world(SelfTest.level.getServer(), "mars");
            l[1] = SelfTest.level;
            HomeTest.fetch(l[0], far, 1);
            HomeTest.fetch(l[1], home, 1);
        }, () -> {
            if (!l[0].shouldTickBlocksAt(ChunkPos.asLong(far)) || !l[1].shouldTickBlocksAt(ChunkPos.asLong(home))) return false;
            l[0].setBlock(far, at("create:creative_motor", Direction.EAST), 3);
            l[0].setBlock(far.east(), at("createutilities:void_motor", Direction.WEST), 3);
            l[1].setBlock(home, at("createutilities:void_motor", Direction.EAST), 3);
            l[1].setBlock(home.east(), at("create:mechanical_press", Direction.EAST), 3);
            return true;
        });
        SelfTest.step("spin: it gets there", 1200, () -> {
        }, () -> {
            if (SelfTest.waited < 70 || SelfTest.waited < 1190 && speed(l[1], home.east()) == 0) return false;
            float drive = speed(l[0], far.east()), press = speed(l[1], home.east()), weighs = l[0].getBlockEntity(far.east()) instanceof VoidSpin.Motor m ? m.quicreate$weighs() : -1;
            if (weighs <= 1 && SelfTest.waited < 1190) return false;                          // it is told once a second or so
            SelfTest.check("spin: the press turns from another world", drive != 0 && press == drive, "drive " + drive + ", press " + press);
            SelfTest.check("spin: its stress weighs on the drive", weighs > 1, weighs + " su");
            HomeTest.leave(l[0], far, 1);
            return true;
        });
        SelfTest.step("spin: nobody at the drive", 900, () -> {
        }, () -> {
            if (l[0].shouldTickBlocksAt(ChunkPos.asLong(far))) {
                SelfTest.waited = 0;
                return false;
            }
            if (SelfTest.waited < 100) return false;
            SelfTest.check("spin: goes on while the drive is not loaded", speed(l[1], home.east()) != 0, "press " + speed(l[1], home.east()) + ", drive's place loaded " + l[0].isLoaded(far));
            HomeTest.fetch(l[0], far, 1);
            return true;
        });
        SelfTest.step("spin: back at the drive", 900, () -> {
        }, () -> {
            if (!l[0].shouldTickBlocksAt(ChunkPos.asLong(far))) {
                SelfTest.waited = 0;
                return false;
            }
            if (SelfTest.waited == 60) {
                SelfTest.check("spin: still the same once it is loaded again", speed(l[1], home.east()) == speed(l[0], far.east()) && speed(l[0], far.east()) != 0, "drive " + speed(l[0], far.east()) + ", press " + speed(l[1], home.east()));
                l[0].setBlock(far, Blocks.AIR.defaultBlockState(), 3);
            }
            if (SelfTest.waited < 130) return false;
            SelfTest.check("spin: no drive, no turning", speed(l[1], home.east()) == 0 && speed(l[0], far.east()) == 0, "motor on Mars " + speed(l[0], far.east()) + ", press " + speed(l[1], home.east()));
            l[1].setBlock(home.east(), at("create:creative_motor", Direction.WEST), 3);                  // now the other way round
            return true;
        });
        SelfTest.step("spin: the other way round", 100, () -> {
        }, () -> {
            if (SelfTest.waited < 60) return false;
            SelfTest.check("spin: the one that took gives now", speed(l[0], far.east()) != 0 && speed(l[0], far.east()) == speed(l[1], home), "home " + speed(l[1], home) + ", Mars " + speed(l[0], far.east()));
            HomeTest.leave(l[0], far, 1);
            HomeTest.leave(l[1], home, 1);
            return true;
        });
    }
}
