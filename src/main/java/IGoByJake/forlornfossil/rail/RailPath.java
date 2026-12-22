package IGoByJake.forlornfossil.rail;

import IGoByJake.forlornfossil.ForlornFossil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;

import javax.annotation.Nullable;

/** Works out where a rail goes next, straight from the blocks: along walls, into and round corners, up and down steps. */
public final class RailPath {
    private RailPath() {
    }

    public static boolean isRail(BlockGetter level, BlockPos pos) {
        return level.getBlockState(pos).is(ForlornFossil.GEAR_RAILS);
    }

    public static boolean open(BlockGetter level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    public static boolean valid(BlockGetter level, RailNode node) {
        return isRail(level, node.pos()) && open(level, node.pos().relative(node.face()));
    }

    /**
     * The next rail side, or null where the rail ends.
     *
     * @param climb where a rail forks: above 0 takes the way up, below 0 the way down, 0 stays level
     */
    @Nullable
    public static RailNode next(BlockGetter level, RailNode n, int climb) {
        Direction ahead = n.heading();
        BlockPos straight = n.pos().relative(ahead);
        BlockPos inner = straight.relative(n.face());
        int first = Integer.signum(climb);
        for (int i = 0; i < 3; i++) {
            int dy = first == 0 ? (i == 0 ? 0 : i == 1 ? 1 : -1) : (i == 0 ? first : i == 1 ? 0 : -first);
            RailNode in = new RailNode(inner.above(dy), ahead.getOpposite(), n.clockwise());
            if (valid(level, in)) return in;
            RailNode on = new RailNode(straight.above(dy), n.face(), n.clockwise());
            if (valid(level, on)) return on;
        }
        RailNode round = new RailNode(n.pos(), ahead, n.clockwise());
        return valid(level, round) ? round : null;
    }

    @Nullable
    public static RailNode previous(BlockGetter level, RailNode n) {
        RailNode back = next(level, n.turned(), 0);
        return back == null ? null : back.turned();
    }
}
