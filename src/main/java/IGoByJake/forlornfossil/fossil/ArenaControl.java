package IGoByJake.forlornfossil.fossil;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.block.BoneGateBlock;
import IGoByJake.forlornfossil.block.CogLampBlock;
import IGoByJake.forlornfossil.rail.RailNode;
import IGoByJake.forlornfossil.rail.RailPath;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** The room's side of the fight: gates, lamps and rails near the place the boss calls home. Works in any room. */
public final class ArenaControl {
    private static final int REACH = 28;
    private final Level level;
    private final BlockPos home;
    private final List<BlockPos> gates = new ArrayList<>(), lamps = new ArrayList<>(), lowRails = new ArrayList<>();

    public ArenaControl(Level level, BlockPos home) {
        this.level = level;
        this.home = home;
        for (BlockPos p : BlockPos.betweenClosed(home.offset(-REACH, -2, -REACH), home.offset(REACH, 17, REACH))) {
            if (!level.isLoaded(p)) continue;
            BlockState s = level.getBlockState(p);
            if (s.is(ForlornFossil.BONE_GATE.get())) gates.add(p.immutable());
            else if (s.is(ForlornFossil.COG_LAMP.get())) lamps.add(p.immutable());
            else if (s.is(ForlornFossil.GEAR_RAILS) && p.getY() - home.getY() <= 2) lowRails.add(p.immutable());
        }
    }

    public int gates() {
        return gates.size();
    }

    public int lamps() {
        return lamps.size();
    }

    public void gate(boolean open) {
        for (BlockPos p : gates) {
            BlockState s = level.getBlockState(p);
            if (s.is(ForlornFossil.BONE_GATE.get()) && s.getValue(BoneGateBlock.OPEN) != open) level.setBlockAndUpdate(p, s.setValue(BoneGateBlock.OPEN, open));
        }
        if (!gates.isEmpty()) level.playSound(null, gates.get(0), open ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 2F, 0.5F);
    }

    public void lamps(boolean lit) {
        for (BlockPos p : lamps) {
            BlockState s = level.getBlockState(p);
            if (s.is(ForlornFossil.COG_LAMP.get())) level.setBlockAndUpdate(p, s.setValue(CogLampBlock.LIT, lit));
        }
    }

    /**
     * The nearest bit of the wall's rail, for the Bone Wheel to ride. Rails on pillars are left out: only sides that
     * look inward count.
     */
    @Nullable
    public RailNode wallRail(Vec3 from) {
        RailNode best = null;
        double nearest = Double.MAX_VALUE;
        for (BlockPos p : lowRails) {
            double dx = home.getX() - p.getX(), dz = home.getZ() - p.getZ();
            if (dx * dx + dz * dz < 17 * 17) continue;
            for (Direction d : Direction.Plane.HORIZONTAL) {
                if (d.getStepX() * dx + d.getStepZ() * dz <= 0) continue;
                RailNode n = new RailNode(p, d, true);
                double far = n.centre().distanceToSqr(from);
                if (far < nearest && RailPath.valid(level, n)) {
                    nearest = far;
                    best = n;
                }
            }
        }
        return best;
    }
}
