package IGoByJake.forlornfossil.client;

import IGoByJake.forlornfossil.ForlornFossil;
import IGoByJake.forlornfossil.net.Net;
import IGoByJake.forlornfossil.top.GearTopEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

import javax.annotation.Nullable;

/** The Gear Top's link to the local player. Only touched on a client. */
public final class ClientTop {
    private ClientTop() {
    }

    public record Input(float strafe, float forward, boolean jump, float yaw, float pitch) {
    }

    public static boolean isLocal(@Nullable Entity e) {
        return e != null && e == Minecraft.getInstance().player;
    }

    public static Input input() {
        LocalPlayer p = Minecraft.getInstance().player;
        return p == null ? new Input(0, 0, false, 0, 0) : new Input(p.input.leftImpulse, p.input.forwardImpulse, p.input.jumping, p.getYRot(), p.getXRot());
    }

    public static boolean holdsHeart() {
        LocalPlayer p = Minecraft.getInstance().player;
        return p != null && p.getOffhandItem().is(ForlornFossil.HOLLOW_HEART.get());
    }

    public static void knocked(Net.Knock k) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(k.id()) instanceof GearTopEntity top)) return;
        if (k.reset()) top.setPos(k.position());
        top.thrown(k.velocity());
        Shake.add(0.5F);
    }
}
