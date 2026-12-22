package IGoByJake.forlornfossil.world;

import IGoByJake.forlornfossil.ForlornFossil;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public class ArenaPiece extends StructurePiece {
    private final BlockPos centre;

    public ArenaPiece(BlockPos centre) {
        super(ForlornFossil.ARENA_PIECE.get(), 0, ArenaPlan.bounds(centre));
        this.centre = centre;
    }

    public ArenaPiece(CompoundTag tag) {
        super(ForlornFossil.ARENA_PIECE.get(), tag);
        centre = NbtUtils.readBlockPos(tag.getCompound("Centre"));
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.put("Centre", NbtUtils.writeBlockPos(centre));
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random, BoundingBox box, ChunkPos chunk, BlockPos pos) {
        ArenaPlan.build(level, centre, box);
    }
}
