package IGoByJake.forlornfossil.rail;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/** One side of one rail block, and which way round it is being travelled. */
public record RailNode(BlockPos pos, Direction face, boolean clockwise) {
    public Direction heading() {
        return clockwise ? face.getClockWise() : face.getCounterClockWise();
    }

    public Vec3 centre() {
        return Vec3.atCenterOf(pos).add(face.getStepX() * 0.5, 0, face.getStepZ() * 0.5);
    }

    public RailNode turned() {
        return new RailNode(pos, face, !clockwise);
    }
}
