package IGoByJake.forlornfossil.item;

import IGoByJake.forlornfossil.boss.LairBoss;
import IGoByJake.forlornfossil.entity.Field;
import IGoByJake.forlornfossil.entity.Harm;
import IGoByJake.forlornfossil.entity.Shot;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** What the bosses leave behind. Use one and it does, in your hands, a little of what its owner did. */
public final class Trophies {
    private Trophies() {
    }

    /** Used: does this, and then rests. Server side only. */
    private static class Trophy extends Item {
        private final int wait;
        private final SoundEvent sound;
        private final float pitch;
        private final Consumer<Player> does;

        Trophy(Properties properties, int wait, SoundEvent sound, float pitch, Consumer<Player> does) {
            super(properties);
            this.wait = wait;
            this.sound = sound;
            this.pitch = pitch;
            this.does = does;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            player.getCooldowns().addCooldown(this, wait);
            if (!level.isClientSide) {
                does.accept(player);
                level.playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, 1.4F, pitch);
                player.awardStat(Stats.ITEM_USED.get(this));
                if (stack.isDamageableItem()) stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
                else if (!player.getAbilities().instabuild) stack.shrink(1);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable(getDescriptionId() + ".tip").withStyle(ChatFormatting.GRAY));
        }
    }

    private static Supplier<Item> make(int wait, SoundEvent sound, double pitch, Consumer<Player> does) {
        return () -> new Trophy(new Item.Properties().durability(160).rarity(Rarity.RARE).fireResistant(), wait, sound, (float) pitch, does);
    }

    private static Vec3 eye(Player p) {
        return p.getEyePosition().add(p.getLookAngle().scale(0.8)).subtract(0, 0.2, 0);
    }

    private static Vec3 flat(Player p) {
        return Vec3.directionFromRotation(0, p.getYRot());
    }

    /** Whoever they are looking at, more or less. */
    @Nullable
    private static LivingEntity ahead(Player p, double reach) {
        LivingEntity best = null;
        double most = 0.8;
        for (LivingEntity e : Harm.foes(p, p.level(), p.getBoundingBox().inflate(reach))) {
            double dot = e.getBoundingBox().getCenter().subtract(p.getEyePosition()).normalize().dot(p.getLookAngle());
            if (dot > most) {
                most = dot;
                best = e;
            }
        }
        return best;
    }

    /** Every trophy, by the name of its item. */
    public static Map<String, Supplier<Item>> all() {
        Map<String, Supplier<Item>> t = new LinkedHashMap<>();
        t.put("moonlit_antenna", make(100, SoundEvents.AMETHYST_BLOCK_CHIME, 1.2, p -> {
            Vec3 left = new Vec3(flat(p).z, 0, -flat(p).x);
            for (int i = -2; i <= 2; i++) Shot.fire(p, Shot.Kind.MOTE, p.getEyePosition().add(left.scale(i * 0.8)).add(0, 0.8 - 0.2 * Math.abs(i), 0), p.getLookAngle().add(left.scale(i * 0.25)).normalize().scale(0.6), 6).waits(4 + 3 * Math.abs(i)).homes(ahead(p, 24), 9);
        }));
        t.put("dusk_ear", make(200, SoundEvents.WARDEN_TENDRIL_CLICKS, 0.6, p -> Field.ring(p, p.position(), 24, 24, 0xE4506C, 3).touches(1, e -> {
            e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 300, 0, false, false));
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1, false, false));
        })));
        t.put("half_life", make(120, SoundEvents.SLIME_SQUISH, 0.7, p -> {
            for (int i = 0; i < 2; i++) Shot.fire(p, Shot.Kind.ACID, eye(p), p.getLookAngle().yRot(i == 0 ? 0.12F : -0.12F).scale(1.1).add(0, 0.2, 0), 7).big(1.4F).lands((s, on) -> Field.pool(p, s.position(), 2.6, 120, 0x9CFF3A, 3));
        }));
        t.put("twin_poles", make(100, SoundEvents.CHAIN_BREAK, 0.6, p -> {
            boolean away = p.isShiftKeyDown();
            for (LivingEntity e : Harm.foes(p, p.level(), p.getBoundingBox().inflate(11))) {
                Vec3 d = e.position().subtract(p.position()).multiply(1, 0, 1).normalize();
                if (e instanceof LairBoss) continue;
                Harm.shove(e, away ? d.scale(1.5).add(0, 0.45, 0) : d.scale(-1.1).add(0, 0.35, 0));
                Harm.hurt(p, e, 4, e.getDeltaMovement());
            }
            Field.ring(p, p.position(), 11, 9, away ? 0xFF4A3A : 0x3484FF, 0);
        }));
        t.put("kiln_heart", make(140, SoundEvents.FIRECHARGE_USE, 0.6, p -> {
            for (int i = -2; i <= 2; i++) Shot.fire(p, Shot.Kind.CLINKER, eye(p), flat(p).yRot(i * 0.24F).scale(0.7).add(0, 0.45, 0), 7).lands((s, on) -> Field.pool(p, s.position(), 1.5, 70, 0xFF7A2A, 2).touches(10, e -> e.setSecondsOnFire(3)));
        }));
        t.put("tide_shell", make(200, SoundEvents.CONDUIT_ACTIVATE, 0.8, p -> {
            Field.ring(p, p.position(), 9, 18, 0x5EC8E8, 5).touches(1, e -> {
                if (!(e instanceof LairBoss)) Harm.shove(e, e.position().subtract(p.position()).multiply(1, 0, 1).normalize().scale(1.2).add(0, 0.5, 0));
            });
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 1));
            p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 1200, 0));
        }));
        t.put("deck_gun", make(60, SoundEvents.GENERIC_EXPLODE, 1.3, p -> {
            Shot.fire(p, Shot.Kind.CANNONBALL, eye(p), p.getLookAngle().scale(1.7), 14).lands((s, on) -> Field.ring(p, s.position(), 3.5, 7, 0xFFB060, 5));
            Harm.shove(p, p.getDeltaMovement().subtract(p.getLookAngle().scale(0.35)));
        }));
        return t;
    }
}
