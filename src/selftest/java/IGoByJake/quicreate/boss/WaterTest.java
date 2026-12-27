package IGoByJake.quicreate.boss;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;

/** What becomes of water put down on each planet. */
final class WaterTest {
    static void steps() {
        for (String w : new String[]{"moon", "mars", "venus", "mercury", "glacio"}) {
            BlockPos[] at = new BlockPos[1];
            SelfTest.step("water: " + w, 60, () -> {
                var l = HomeTest.world(SelfTest.level.getServer(), w);
                BlockPos c = new BlockPos(1000, 0, 1000);
                HomeTest.fetch(l, c, 1);
                at[0] = l.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, c);
                var bucket = (net.minecraft.world.item.BucketItem) net.minecraft.world.item.Items.WATER_BUCKET;
                boolean put = bucket.emptyContents(null, l, at[0], null);
                SelfTest.check("water: bucket on " + w, true, put + ", right after: " + l.getBlockState(at[0]) + ", ultrawarm " + l.dimensionType().ultraWarm());
                l.setBlock(at[0].east(4), Blocks.WATER.defaultBlockState(), 3);
            }, () -> {
                if (SelfTest.waited < 50) return false;
                var l = HomeTest.world(SelfTest.level.getServer(), w);
                SelfTest.check("water: later on " + w, true, l.getBlockState(at[0]) + " and set by a machine " + l.getBlockState(at[0].east(4)));
                HomeTest.leave(l, at[0], 1);
                return true;
            });
        }
    }
}
