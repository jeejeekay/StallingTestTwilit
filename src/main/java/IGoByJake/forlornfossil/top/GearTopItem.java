package IGoByJake.forlornfossil.top;

import IGoByJake.forlornfossil.ForlornFossil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** Throws the Gear Top under your feet and puts you on it. Getting off gives the item back. */
public class GearTopItem extends Item {
    public GearTopItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isPassenger()) return InteractionResultHolder.pass(stack);
        if (!level.isClientSide) {
            GearTopEntity top = new GearTopEntity(ForlornFossil.GEAR_TOP.get(), level);
            top.moveTo(player.getX(), player.getY() + 0.05, player.getZ(), player.getYRot(), 0);
            if (!level.noCollision(top)) return InteractionResultHolder.fail(stack);
            top.push(player.getDeltaMovement().multiply(1, 0, 1));
            top.setKeepItem(player.getAbilities().instabuild);
            level.addFreshEntity(top);
            player.startRiding(top, true);
            level.playSound(null, player.blockPosition(), SoundEvents.COPPER_PLACE, SoundSource.PLAYERS, 1.0F, 1.4F);
            player.displayClientMessage(Component.translatable("message.forlornfossil.gear_top"), true);
            if (!player.getAbilities().instabuild) stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        for (int i = 1; i <= 3; i++) lines.add(Component.translatable("item.forlornfossil.gear_top.tip" + i).withStyle(ChatFormatting.GRAY));
    }
}
