package IGoByJake.quicreate.boss;

import IGoByJake.quicreate.turbine.TurbineBlock;
import IGoByJake.quicreate.turbine.TurbineBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.registries.ForgeRegistries;
import org.antarcticgardens.cna.content.heat.HeatBlockEntity;

/** Build-only: the Rocket Turbine put down, fed, cooled, starved and broken. */
final class TurbineTest {
    private static final BlockPos AT = new BlockPos(8, -40, 9200);      // its front; the shaft to the north, the rest to the south
    private static int given;

    private TurbineTest() {
    }

    private static Block block(String id) {
        return ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation(id));
    }

    private static TurbineBlockEntity it() {
        return (TurbineBlockEntity) SelfTest.level.getBlockEntity(AT);
    }

    private static HeatBlockEntity plate() {
        return (HeatBlockEntity) SelfTest.level.getBlockEntity(AT.south(2));
    }

    private static int fill(String fluid, int n, Direction side) {
        Fluid f = ForgeRegistries.FLUIDS.getValue(new net.minecraft.resources.ResourceLocation(fluid));
        IFluidHandler h = SelfTest.level.getBlockEntity(AT.south()).getCapability(ForgeCapabilities.FLUID_HANDLER, side).orElse(null);
        return h == null ? -1 : h.fill(new FluidStack(f, n), IFluidHandler.FluidAction.EXECUTE);
    }

    private static void empty() {
        SelfTest.level.getBlockEntity(AT.south()).load(new net.minecraft.nbt.CompoundTag());
    }

    private static String how() {
        KineticBlockEntity shaft = (KineticBlockEntity) SelfTest.level.getBlockEntity(AT.north());
        return "level " + it().turbineLevel() + (it().cryo() ? " cryo" : "") + ", " + it().getGeneratedSpeed() + " rpm, shaft " + (shaft == null ? "none" : shaft.getSpeed() + " with " + (shaft.hasNetwork() ? shaft.getOrCreateNetwork().calculateCapacity() : 0) + " su") + ", plate " + Math.round(plate().getHeat());
    }

    private static boolean gives(int rpm, int su) {
        KineticBlockEntity shaft = (KineticBlockEntity) SelfTest.level.getBlockEntity(AT.north());
        return Math.abs(shaft.getSpeed()) == rpm && shaft.hasNetwork() && Math.abs(shaft.getOrCreateNetwork().calculateCapacity() - su) < 2;
    }

    static void steps() {
        SelfTest.step("turbine: put down by hand", 60, () -> {
            for (int z = -1; z <= 2; z++) SelfTest.level.setChunkForced(new ChunkPos(AT).x, new ChunkPos(AT).z + z, true);
        }, () -> SelfTest.waited > 30);
        SelfTest.step("turbine: three blocks", 5, () -> {
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 12; z++) SelfTest.level.setBlock(AT.offset(x, -1, z), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
            var who = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(SelfTest.level);
            who.setPos(Vec3.atBottomCenterOf(AT.north(2)));
            who.setYRot(0);
            ItemStack one = new ItemStack(block("quicreate:rocket_turbine"));
            who.setItemInHand(InteractionHand.MAIN_HAND, one);
            SelfTest.level.setBlock(AT.south(2), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
            one.useOn(new UseOnContext(who, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atBottomCenterOf(AT), Direction.UP, AT.below(), false)));
            SelfTest.check("turbine: not where there is no room", SelfTest.level.getBlockState(AT).isAir() && one.getCount() == 1, SelfTest.level.getBlockState(AT).toString());
            SelfTest.level.removeBlock(AT.south(2), false);
            one.useOn(new UseOnContext(who, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atBottomCenterOf(AT), Direction.UP, AT.below(), false)));
            StringBuilder s = new StringBuilder();
            boolean ok = one.isEmpty();
            for (TurbineBlock.Part p : TurbineBlock.Part.values()) {
                BlockState b = SelfTest.level.getBlockState(AT.south(p.ordinal()));
                s.append(b).append(' ').append(SelfTest.level.getBlockEntity(AT.south(p.ordinal())) != null).append("; ");
                ok &= b.is(block("quicreate:rocket_turbine")) && b.getValue(TurbineBlock.PART) == p && b.getValue(TurbineBlock.HORIZONTAL_FACING) == Direction.NORTH;
            }
            SelfTest.check("turbine: three in a row, the shaft towards whoever places it", ok, s.toString());
            SelfTest.level.setBlock(AT.north(), block("create:shaft").defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS, Direction.Axis.Z), 3);
            SelfTest.check("turbine: fuel only from above, no water", fill("ad_astra:fuel", 10, Direction.NORTH) == -1 && fill("minecraft:water", 10, Direction.UP) == 0 && fill("ad_astra:fuel", 10, Direction.UP) == 10, "");
            SelfTest.check("turbine: a pipe joins on top", com.simibubi.create.content.fluids.pipes.FluidPipeBlock.canConnectTo(SelfTest.level, AT.south(), SelfTest.level.getBlockState(AT.south()), Direction.DOWN), "");
        }, () -> true);
        SelfTest.step("turbine: full rate, heat taken away", 400, () -> { }, () -> {
            fill("ad_astra:fuel", 1000, Direction.UP);
            plate().setHeat(0);
            boolean ok = it().turbineLevel() == TurbineBlockEntity.MAX && gives(64, 32768);
            if (ok || SelfTest.waited == 399) SelfTest.check("turbine: fuel gives 32,768 su at 64 rpm", ok, how() + " after " + SelfTest.waited + " ticks");
            return ok;
        });
        SelfTest.step("turbine: what it burns", 200, () -> given = 0, () -> {
            given += fill("ad_astra:fuel", 1000, Direction.UP);
            plate().setHeat(0);
            if (SelfTest.waited == 199) SelfTest.check("turbine: burns 1 mB a tick", Math.abs(given - 199) < 6, given + " mB in 199 ticks");
            return SelfTest.waited == 199;
        });
        SelfTest.step("turbine: half the fuel", 1400, TurbineTest::empty, () -> {
            if (SelfTest.waited % 20 == 0) fill("ad_astra:fuel", 10, Direction.UP);
            plate().setHeat(0);
            if (SelfTest.waited == 1399) SelfTest.check("turbine: half the fuel, about half of it", Math.abs(it().turbineLevel() - 9) < 3, how());
            return SelfTest.waited == 1399;
        });
        SelfTest.step("turbine: no heat pipe", 1600, () -> { }, () -> {
            fill("ad_astra:fuel", 1000, Direction.UP);
            if (SelfTest.waited == 1599) SelfTest.check("turbine: without any heat pipe it only idles", it().turbineLevel() < 4 && it().turbineLevel() > 0 && plate().getHeat() <= 6000, how());
            return SelfTest.waited == 1599;
        });
        SelfTest.step("turbine: six pipes, six Stirling engines", 2400, () -> {
            for (int z = 3; z < 9; z++) {
                SelfTest.level.setBlock(AT.offset(0, 0, z), net.minecraft.world.level.block.Block.updateFromNeighbourShapes(block("create_new_age:heat_pipe").defaultBlockState(), SelfTest.level, AT.offset(0, 0, z)), 3);
                SelfTest.level.setBlock(AT.offset(0, 1, z), block("create_new_age:stirling_engine").defaultBlockState(), 3);
            }
        }, () -> {
            fill("ad_astra:fuel", 1000, Direction.UP);
            if (SelfTest.waited % 400 == 399) {
                StringBuilder s = new StringBuilder(how());
                for (int z = 3; z < 9; z++) s.append(", ").append(SelfTest.level.getBlockEntity(AT.offset(0, 0, z)) instanceof HeatBlockEntity h ? Math.round(h.getHeat()) : "gone").append("/").append(SelfTest.level.getBlockEntity(AT.offset(0, 1, z)) instanceof HeatBlockEntity h ? Math.round(h.getHeat()) + "@" + ((KineticBlockEntity) h).getSpeed() : "gone");
                SelfTest.check("turbine: heat goes down the pipes, nothing melts, at " + SelfTest.waited, it().turbineLevel() > 3 && !s.toString().contains("gone"), s.toString());
            }
            return SelfTest.waited == 2399;
        });
        SelfTest.step("turbine: cryo", 1800, () -> { }, () -> {
            plate().setHeat(0);
            SelfTest.check0("turbine: changing fuels does not break it", SelfTest.level.getBlockEntity(AT) instanceof TurbineBlockEntity, "");
            boolean ok = fill("ad_astra:cryo_fuel", 1000, Direction.UP) >= 0 && it().cryo() && it().turbineLevel() == TurbineBlockEntity.MAX && gives(128, 65536);
            if (ok || SelfTest.waited == 1799) SelfTest.check("turbine: cryo fuel gives 65,536 su at 128 rpm", ok, how() + " after " + SelfTest.waited + " ticks");
            return ok;
        });
        SelfTest.step("turbine: saved and loaded, then broken", 20, () -> {
            var tag = it().saveWithoutMetadata();
            TurbineBlockEntity copy = (TurbineBlockEntity) ((TurbineBlock) block("quicreate:rocket_turbine")).newBlockEntity(AT, SelfTest.level.getBlockState(AT));
            copy.load(tag);
            SelfTest.check("turbine: keeps its level", copy.turbineLevel() == it().turbineLevel() && copy.cryo(), "");
            SelfTest.level.destroyBlock(AT.south(), true);
        }, () -> {
            if (SelfTest.waited < 5) return false;
            int n = SelfTest.level.getEntitiesOfClass(ItemEntity.class, new AABB(AT).inflate(6), e -> e.getItem().is(block("quicreate:rocket_turbine").asItem())).stream().mapToInt(e -> e.getItem().getCount()).sum();
            SelfTest.check("turbine: broken in the middle, all gone, one item", n == 1 && SelfTest.level.getBlockState(AT).isAir() && SelfTest.level.getBlockState(AT.south(2)).isAir(), n + " items");
            return true;
        });
    }
}
