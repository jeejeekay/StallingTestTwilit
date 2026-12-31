package IGoByJake.quicreate.film;

import IGoByJake.quicreate.boss.client.Film;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Build-only: the shaders' clock goes by the film. */
@Mixin(targets = "net.irisshaders.iris.uniforms.SystemTimeUniforms$Timer", remap = false)
public abstract class FilmClock {
    @Shadow(remap = false)
    private float frameTimeCounter;
    @Shadow(remap = false)
    private float lastFrameTime;

    @Inject(method = "beginFrame", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void quicreate$film(long now, CallbackInfo ci) {
        if (!Film.rolls) return;
        lastFrameTime = 1F / Film.RATE;
        frameTimeCounter += lastFrameTime;
        ci.cancel();
    }
}
