package IGoByJake.forlornfossil.block;

import IGoByJake.forlornfossil.mars.Vesper;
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

/** A stone that rings: struck, touched or shot at. Whatever hunts by ear will come to it. */
public class DuskBellBlock extends Block {
    private static final VoxelShape SHAPE = box(3, 0, 3, 13, 16, 13);

    public DuskBellBlock(Properties properties) {
        super(properties);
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
        l.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 4F, 0.55F);
        l.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 3F, 0.6F);
        l.sendParticles(ParticleTypes.SONIC_BOOM, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 1, 0, 0, 0, 0);
        for (Vesper v : l.getEntitiesOfClass(Vesper.class, new AABB(pos).inflate(48))) v.hears(Vec3.atCenterOf(pos), pos);
    }
}
