package IGoByJake.forlornfossil.block;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.fossil.FossilBoss;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Turn the Winding Key here and the fossil gets up. */
public class WindingAltarBlock extends Block {
    public WindingAltarBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(ForlornFossil.WINDING_KEY.get())) {
            if (hand == InteractionHand.MAIN_HAND && !level.isClientSide) player.displayClientMessage(Component.translatable("message.forlornfossil.altar"), true);
            return hand == InteractionHand.MAIN_HAND ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            if (level.getDifficulty() == Difficulty.PEACEFUL) {
                player.displayClientMessage(Component.translatable("message.forlornfossil.peaceful"), true);
                return InteractionResult.CONSUME;
            }
            if (!player.getAbilities().instabuild) held.shrink(1);
            wind(server, pos);
            if (player instanceof ServerPlayer sp) {
                Advancement wake = server.getServer().getAdvancements().getAdvancement(ForlornFossil.id("wake"));
                if (wake != null) sp.getAdvancements().award(wake, "done");
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static FossilBoss wind(ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 2F, 0.5F);
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        return FossilBoss.wake(level, pos, true);
    }
}
