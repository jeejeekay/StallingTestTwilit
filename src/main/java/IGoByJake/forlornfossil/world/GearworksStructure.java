package IGoByJake.forlornfossil.world;

import IGoByJake.forlornfossil.ForlornFossil;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/** Places the Hollow Gearworks deep underground. */
public class GearworksStructure extends Structure {
    public static final Codec<GearworksStructure> CODEC = simpleCodec(GearworksStructure::new);

    public GearworksStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        BlockPos centre = new BlockPos(context.chunkPos().getMiddleBlockX(), Mth.nextInt(context.random(), -38, -18), context.chunkPos().getMiddleBlockZ());
        return Optional.of(new GenerationStub(centre, pieces -> pieces.addPiece(new ArenaPiece(centre))));
    }

    @Override
    public StructureType<?> type() {
        return ForlornFossil.GEARWORKS.get();
    }
}
