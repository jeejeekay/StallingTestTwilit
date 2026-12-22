package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.ForlornFossil;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Screen shake, scaled by the game's own "Distortion Effects" setting. */
@Mod.EventBusSubscriber(modid = ForlornFossil.MODID, value = Dist.CLIENT)
public final class Shake {
    private static float amount, before;

    private Shake() {
    }

    public static void add(float much) {
        amount = Math.min(1.5F, amount + much);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        before = amount;
        amount *= 0.86F;
        if (amount < 0.01F) amount = 0;
    }

    @SubscribeEvent
    public static void camera(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (amount <= 0 && before <= 0 || mc.player == null) return;
        float a = (before + (amount - before) * (float) event.getPartialTick()) * mc.options.screenEffectScale().get().floatValue();
        double t = mc.player.tickCount + event.getPartialTick();
        event.setPitch(event.getPitch() + (float) Math.sin(t * 2.3) * a * 1.6F);
        event.setYaw(event.getYaw() + (float) Math.sin(t * 1.9 + 1) * a * 1.3F);
        event.setRoll(event.getRoll() + (float) Math.sin(t * 2.7 + 2) * a * 1.2F);
    }
}
