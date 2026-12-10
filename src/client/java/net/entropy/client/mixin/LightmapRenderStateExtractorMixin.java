package net.entropy.client.mixin;

import net.entropy.client.spectrecles.SpectreclesHelper;
import net.entropy.registry.EntropyItems;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapRenderStateExtractor.class)
public abstract class LightmapRenderStateExtractorMixin {
    @Inject(method = "extract", at = @At("TAIL"))
    private void entropy$nocturnalLens(LightmapRenderState renderState, float partialTicks, CallbackInfo ci) {
        if (renderState.needsUpdate && SpectreclesHelper.isPlayerUsingLens(EntropyItems.NOCTURNAL_LENS)) {
            renderState.nightVisionEffectIntensity = 1.0F;
        }
    }
}