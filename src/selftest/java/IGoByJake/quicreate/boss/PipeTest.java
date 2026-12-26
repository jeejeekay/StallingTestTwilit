package IGoByJake.quicreate.boss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.registries.ForgeRegistries;

/** Build-only: do Create's pipes and pumps fill Ad Astra's machines, and empty them? */
public final class PipeTest {
    private static final BlockPos AT = new BlockPos(8, -40, 9008);
    private static final String[] MACHINES = {"oxygen_loader", "oxygen_distributor", "fuel_refinery", "cryo_freezer"};
    private static final String[] IN = {"minecraft:water", "minecraft:water", "ad_astra:oil", "ad_astra:oxygen"}, OUT = {"ad_astra:oxygen", "ad_astra:oxygen", "ad_astra:fuel", "ad_astra:cryo_fuel"};

    private PipeTest() {
    }

    private static void run(String command) {
        SelfTest.level.getServer().getCommands().performPrefixedCommand(SelfTest.level.getServer().createCommandSourceStack().withLevel(SelfTest.level), command);
    }

    private static void put(BlockPos p, String block) {
        run("setblock " + p.getX() + " " + p.getY() + " " + p.getZ() + " " + block);
        if (!ForgeRegistries.BLOCKS.getKey(SelfTest.level.getBlockState(p).getBlock()).toString().equals(block.replaceAll("\\[.*", ""))) SelfTest.check("pipes: could not set " + block, false, SelfTest.level.getBlockState(p).toString());
    }

    static IFluidHandler tank(BlockPos p, Direction side) {
        BlockEntity b = SelfTest.level.getBlockEntity(p);
        return b == null ? null : b.getCapability(ForgeCapabilities.FLUID_HANDLER, side).orElse(null);
    }

    static String holds(BlockPos p) {
        IFluidHandler h = tank(p, Direction.WEST);
        if (h == null) return "no tank";
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < h.getTanks(); i++) s.append(h.getFluidInTank(i).isEmpty() ? "-" : ForgeRegistries.FLUIDS.getKey(h.getFluidInTank(i).getFluid()) + " " + h.getFluidInTank(i).getAmount()).append(i + 1 < h.getTanks() ? ", " : "");
        return s.toString();
    }

    static int amount(BlockPos p, String fluid) {
        IFluidHandler h = tank(p, Direction.WEST);
        int n = 0;
        if (h != null) for (int i = 0; i < h.getTanks(); i++) if (!h.getFluidInTank(i).isEmpty() && h.getFluidInTank(i).getFluid().isSame(ForgeRegistries.FLUIDS.getValue(new net.minecraft.resources.ResourceLocation(fluid)))) n += h.getFluidInTank(i).getAmount();
        return n;
    }

    /** From west to east: a Create tank, pipe, pump, pipe, the machine, pipe, pump, pipe, a Create tank. */
    private static void line(int k) {
        BlockPos a = AT.offset(0, 0, k * 6);
        for (int x = 0; x <= 8; x++) put(a.offset(x, -1, 0), "minecraft:stone");
        put(a, "create:fluid_tank");
        put(a.east(8), "create:fluid_tank");
        put(a.east(4), "ad_astra:" + MACHINES[k]);
        for (int x : new int[]{1, 3, 5, 7}) put(a.east(x), "create:fluid_pipe[east=true,west=true,north=false,south=false,up=false,down=false]");
        for (int x : new int[]{2, 6}) {
            put(a.east(x), "create:mechanical_pump[facing=east]");
            put(a.offset(x, 1, 0), "create:cogwheel[axis=x]");
            put(a.offset(x - 1, 1, 0), "create:creative_motor[facing=east]");
        }
    }

    static void steps() {
        SelfTest.step("pipes: lines are laid", 60, () -> {
            SelfTest.level.setChunkForced(new ChunkPos(AT).x, new ChunkPos(AT).z, true);
            for (int z = 0; z < 3; z++) SelfTest.level.setChunkForced(new ChunkPos(AT).x, new ChunkPos(AT).z + z, true);
            for (int k = 0; k < MACHINES.length; k++) line(k);
        }, () -> SelfTest.waited > 30);
        SelfTest.step("pipes: filled", 0, () -> {
            for (int k = 0; k < MACHINES.length; k++) {
                IFluidHandler h = tank(AT.offset(0, 0, k * 6), Direction.EAST);
                var f = ForgeRegistries.FLUIDS.getValue(new net.minecraft.resources.ResourceLocation(IN[k]));
                SelfTest.check("pipes: " + IN[k] + " into the first tank", h != null && h.fill(new FluidStack(f, 8000), IFluidHandler.FluidAction.EXECUTE) == 8000, "");
                SelfTest.check("pipes: a pipe joins the " + MACHINES[k], com.simibubi.create.content.fluids.pipes.FluidPipeBlock.canConnectTo(SelfTest.level, AT.offset(4, 0, k * 6), SelfTest.level.getBlockState(AT.offset(4, 0, k * 6)), Direction.EAST), "");
            }
        }, () -> true);
        for (int k = 0; k < MACHINES.length; k++) {
            int n = k;
            if (k < 3) SelfTest.step("pipes: " + IN[k] + " goes into the " + MACHINES[k], 200, () -> { }, () -> {
                BlockPos m = AT.offset(4, 0, n * 6);
                boolean ok = amount(m, IN[n]) >= 50;
                if (ok || SelfTest.waited == 199) SelfTest.check("pipes: " + MACHINES[n] + " holds", ok, holds(m) + "; pipe " + SelfTest.level.getBlockState(m.west()) + "; first tank " + holds(m.west(4)));
                return ok;
            });
        }
        // what they make: put it in where the machine would, and see whether a pump takes it out again
        for (int k = 0; k < MACHINES.length; k++) {
            int n = k;
            SelfTest.step("pipes: " + OUT[k] + " comes out of the " + MACHINES[k], 300, () -> {
                BlockEntity b = SelfTest.level.getBlockEntity(AT.offset(4, 0, n * 6));
                var c = ((earth.terrarium.botarium.common.fluid.base.BotariumFluidBlock<?>) b).getFluidContainer();
                long in = c.internalInsert(earth.terrarium.botarium.common.fluid.base.FluidHolder.ofMillibuckets(ForgeRegistries.FLUIDS.getValue(new net.minecraft.resources.ResourceLocation(OUT[n])), 1000), false);
                SelfTest.check("pipes: " + MACHINES[n] + " has made some", in > 0, in + ": " + holds(b.getBlockPos()));
            }, () -> {
                BlockPos last = AT.offset(8, 0, n * 6);
                boolean ok = amount(last, OUT[n]) >= 50;
                if (ok || SelfTest.waited == 299) SelfTest.check("pipes: last tank after the " + MACHINES[n], ok, holds(last) + "; machine " + holds(last.west(4)));
                return ok;
            });
        }
    }
}
