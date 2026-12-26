package IGoByJake.quicreate.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Only on the test machine: says what is put outside of the world. */
@Mixin(PoiManager.class)
public abstract class PoiProbeMixin {
    @Inject(method = "m_217919_(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Holder;)V", at = @At("HEAD"), remap = false, require = 0)
    private void quicreate$says(BlockPos pos, Holder<PoiType> type, CallbackInfo ci) {
        if (pos.getY() < -64 || pos.getY() >= 320) System.out.println("[selftest] POI outside the world: " + pos + " " + type.unwrapKey());
    }
}
