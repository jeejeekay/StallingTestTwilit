package IGoByJake.forlornfossil.block;

import IGoByJake.forlornfossil.mars.DireMole;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A stone that rings: struck, touched or shot at. Once it has done what it is for it is dull for a while. */
public class DuskBellBlock extends Block {
    private static final VoxelShape SHAPE = box(3, 0, 3, 13, 16, 13);

    /** It has just been rung in earnest, and has nothing left in it. */
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty DULL = net.minecraft.world.level.block.state.properties.BooleanProperty.create("dull");

    public DuskBellBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(DULL, false));
    }

    @Override
    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DULL);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ring(level, pos);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void attack(BlockState state, Level level, BlockPos pos, Player player) {
        ring(level, pos);
    }

    @Override
    public void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        ring(level, hit.getBlockPos());
    }

    public static void ring(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel l)) return;
        if (l.getBlockState(pos).hasProperty(DULL) && l.getBlockState(pos).getValue(DULL)) {
            l.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 0.7F, 0.5F);
            l.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 6, 0.2, 0.1, 0.2, 0.01);
            return;
        }
        l.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 4F, 0.55F);
        l.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 3F, 0.6F);
        l.sendParticles(ParticleTypes.SONIC_BOOM, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 1, 0, 0, 0, 0);
        for (DireMole m : l.getEntitiesOfClass(DireMole.class, new AABB(pos).inflate(48))) m.rung(pos);
    }
}
