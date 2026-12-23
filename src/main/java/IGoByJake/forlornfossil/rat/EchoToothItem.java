package IGoByJake.forlornfossil.cairnfang;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

/** One of its teeth, with a grip. Heavy, and the ground still answers to it: used, it raises a row of stone. */
public class StoneFangItem extends SwordItem {
    private static final int TEETH = 7, WAIT = 80;

    public StoneFangItem(Properties properties) {
        super(Tiers.DIAMOND, 5, -2.8F, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.onGround()) return InteractionResultHolder.pass(stack);
        if (!level.isClientSide) {
            Vec3 way = Vec3.directionFromRotation(0, player.getYRot());
            for (int i = 0; i < TEETH; i++) StoneTooth.raise(player, player.position().add(way.scale(1.6 + i * 1.15)), way, 2 + i * 2, 0.95F + i * 0.05F);
            level.playSound(null, player.blockPosition(), SoundEvents.DEEPSLATE_BREAK, SoundSource.PLAYERS, 1.5F, 0.5F);
            player.getCooldowns().addCooldown(this, WAIT);
            stack.hurtAndBreak(2, player, p -> p.broadcastBreakEvent(hand));
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("item.forlornfossil.stone_fang.tip").withStyle(ChatFormatting.GRAY));
    }
}
