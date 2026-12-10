package net.entropy.client.mixin;

import net.entropy.client.spectrecles.SpectreclesHelper;
import net.entropy.registry.EntropyItems;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.ParticlesRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
    @Inject(method = "extract", at = @At("HEAD"), cancellable = true)
    private void entropy$hideParticles(ParticlesRenderState state, Frustum frustum, Camera camera, float partialTick, CallbackInfo ci) {
        if (SpectreclesHelper.isPlayerUsingLens(EntropyItems.NOCTURNAL_LENS)) {
            ci.cancel();
        }
    }
}