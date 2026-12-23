package IGoByJake.forlornfossil.fossil;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

/** One of its brow horns, hollowed. Blow it and three of the herd run where you look. */
public class HerdHornItem extends Item {
    private static final int WAIT = 200;

    public HerdHornItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            Vec3 way = Vec3.directionFromRotation(0, player.getYRot()), left = new Vec3(way.z, 0, -way.x);
            for (int i = -1; i <= 1; i++) HerdBeast.send(player, player.position().add(way.scale(1.8 - Math.abs(i) * 1.6)).add(left.scale(i * 2.1)).add(0, 0.1, 0), way, 34);
            level.playSound(null, player.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 1.4F, 0.6F);
            player.getCooldowns().addCooldown(this, WAIT);
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("item.forlornfossil.herd_horn.tip").withStyle(ChatFormatting.GRAY));
    }
}
