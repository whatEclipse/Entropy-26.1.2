package net.entropy.client.mixin;

import net.entropy.client.spectrecles.SpectreclesHelper;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    @Inject(method = "isSlowDueToUsingItem", at = @At("RETURN"), cancellable = true)
    private void entropy$noSprintBlock(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && SpectreclesHelper.isUsingSpectrecles((LocalPlayer) (Object) this)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "itemUseSpeedMultiplier", at = @At("RETURN"), cancellable = true)
    private void entropy$noSlowdown(CallbackInfoReturnable<Float> cir) {
        if (SpectreclesHelper.isUsingSpectrecles((LocalPlayer) (Object) this)) {
            cir.setReturnValue(1.0F);
        }
    }
}