package IGoByJake.quicreate.boss;

import earth.terrarium.adastra.api.systems.TemperatureApi;
import me.duquee.createutilities.CreateUtilities;
import me.duquee.createutilities.blocks.voidtypes.VoidLinkBehaviour;
import me.duquee.createutilities.blocks.voidtypes.tank.VoidTankTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.registries.ForgeRegistries;

/** What becomes of water put down on each planet, how hot boilers are there, and tanks that go on filling. */
final class WaterTest {
    static void steps() {
        for (String w : new String[]{"moon", "mars", "venus", "mercury", "glacio"}) {
            BlockPos[] at = new BlockPos[1];
            boolean hot = w.equals("venus") || w.equals("mercury");
            int[] ready = {-1};
            SelfTest.step("water: " + w, 700, () -> {
                var l = HomeTest.world(SelfTest.level.getServer(), w);
                BlockPos c = new BlockPos(1000, 0, 1000);
                HomeTest.fetch(l, c, 2);
                at[0] = l.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, c).above(6);
                for (int i = 0; i < 4; i++) for (BlockPos p : BlockPos.betweenClosed(at[0].offset(i * 6 - 1, -1, -1), at[0].offset(i * 6 + 1, 0, 1))) l.setBlock(p, p.getY() == at[0].getY() && p.getX() == at[0].getX() + i * 6 && p.getZ() == at[0].getZ() ? Blocks.AIR.defaultBlockState() : Blocks.STONE.defaultBlockState(), 3);
                for (BlockPos p : BlockPos.betweenClosed(at[0].offset(11, -2, -2), at[0].offset(13, 3, 2))) TemperatureApi.API.setTemperature(l, p.immutable(), (short) 20);
                ((net.minecraft.world.item.BucketItem) net.minecraft.world.item.Items.WATER_BUCKET).emptyContents(null, l, at[0], null);
                l.setBlock(at[0].east(6), Blocks.WATER.defaultBlockState(), 3);
                l.setBlock(at[0].east(12), Blocks.WATER.defaultBlockState(), 3);
                l.setBlock(at[0].east(18), Blocks.OAK_SLAB.defaultBlockState().setValue(net.minecraft.world.level.block.SlabBlock.WATERLOGGED, true), 3);
                l.scheduleTick(at[0].east(18), net.minecraft.world.level.material.Fluids.WATER, 5);
                l.setBlock(at[0].above(3), block("create:fluid_tank").defaultBlockState(), 3);
            }, () -> {
                var l = HomeTest.world(SelfTest.level.getServer(), w);
                if (ready[0] < 0 && l.shouldTickBlocksAt(ChunkPos.asLong(at[0].east(18)))) ready[0] = SelfTest.waited;
                if (ready[0] < 0 || SelfTest.waited - ready[0] < 40) return false;
                boolean bucket = !l.getFluidState(at[0]).isEmpty(), machine = !l.getFluidState(at[0].east(6)).isEmpty(), cooled = !l.getFluidState(at[0].east(12)).isEmpty(), slab = !l.getFluidState(at[0].east(18)).isEmpty();
                SelfTest.check("water: " + (hot ? "boils away on " : "stays on ") + w, hot ? !bucket && !machine && !slab && l.getBlockState(at[0].east(18)).is(Blocks.OAK_SLAB) : bucket && machine, "left: bucket " + bucket + ", machine " + machine + ", slab " + slab + ", there " + TemperatureApi.API.getTemperature(l, at[0].east(18)) + " hot " + TemperatureApi.API.isHot(l, at[0].east(18)) + ", waiting " + l.getFluidTicks().hasScheduledTick(at[0].east(18), net.minecraft.world.level.material.Fluids.WATER) + ", time " + l.getGameTime() + " ready " + ready[0] + " of " + SelfTest.waited + " " + at[0]);
                SelfTest.check("water: stays where it is kept cool, on " + w, cooled, l.getBlockState(at[0].east(12)) + " at " + TemperatureApi.API.getTemperature(l, at[0].east(12)));
                var tank = (com.simibubi.create.content.fluids.tank.FluidTankBlockEntity) l.getBlockEntity(at[0].above(3));
                tank.boiler.updateTemperature(tank);
                SelfTest.check("boiler: heat on " + w, tank.boiler.activeHeat == (hot ? 18 : 0), tank.boiler.activeHeat + "");
                HomeTest.leave(l, at[0], 2);
                return true;
            });
        }
        BlockPos at = new BlockPos(3208, 200, 3208);
        VoidTankTileEntity[] block = new VoidTankTileEntity[1];
        me.duquee.createutilities.blocks.voidtypes.motor.VoidMotorNetworkHandler.NetworkKey[] key = new me.duquee.createutilities.blocks.voidtypes.motor.VoidMotorNetworkHandler.NetworkKey[1];
        int[] was = new int[2];
        SelfTest.step("void tank: pumped into while it is loaded", 200, () -> {
            HomeTest.fetch(SelfTest.level, at, 1);
            SelfTest.level.setBlock(at, block("createutilities:void_tank").defaultBlockState(), 3);
            block[0] = (VoidTankTileEntity) SelfTest.level.getBlockEntity(at);
            key[0] = block[0].getBehaviour(VoidLinkBehaviour.TYPE).getNetworkKey();
        }, () -> {
            IFluidHandler h = block[0].getCapability(ForgeCapabilities.FLUID_HANDLER, null).orElseThrow(IllegalStateException::new);
            h.fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 10), IFluidHandler.FluidAction.EXECUTE);
            return SelfTest.waited >= 99;
        });
        SelfTest.step("void tank: goes on by itself when nobody is there", 900, () -> {
            HomeTest.leave(SelfTest.level, at, 1);
            was[0] = -1;
        }, () -> {
            var tank = CreateUtilities.VOID_TANKS_DATA.computeStorageIfAbsent(key[0]);
            if (SelfTest.level.shouldTickBlocksAt(ChunkPos.asLong(at))) return false;
            if (was[0] < 0) {
                was[0] = tank.getFluidAmount();
                was[1] = SelfTest.waited;
            }
            if (SelfTest.waited - was[1] < 200) return false;
            int more = tank.getFluidAmount() - was[0];
            SelfTest.check("void tank: at the rate it had", more >= 1700 && more <= 2300, more + " mB in 200 ticks, pumped 10 a tick; loaded " + SelfTest.level.isLoaded(at) + ", holds " + tank.getFluidAmount() + " of " + tank.getCapacity());
            return true;
        });
        SelfTest.step("void tank: not twice once it is back, and not at all once it is gone", 100, () -> {
            HomeTest.fetch(SelfTest.level, at, 1);
        }, () -> {
            var tank = CreateUtilities.VOID_TANKS_DATA.computeStorageIfAbsent(key[0]);
            if (SelfTest.waited == 5) {
                was[0] = tank.getFluidAmount();
                SelfTest.level.setBlock(at, Blocks.AIR.defaultBlockState(), 3);
            }
            if (SelfTest.waited == 45) HomeTest.leave(SelfTest.level, at, 1);
            if (SelfTest.waited < 98) return false;
            SelfTest.check("void tank: broken, it stops", tank.getFluidAmount() == was[0], tank.getFluidAmount() + " after " + was[0]);
            return true;
        });
    }

    private static Block block(String id) {
        return ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
    }
}
