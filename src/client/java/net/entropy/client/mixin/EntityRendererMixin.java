package net.entropy.client.mixin;

import net.entropy.registry.EntropyEffects;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    // 26.1 name guessed: EntityRenderer#getBlockLightLevel(T entity, BlockPos pos) (yarn getBlockLight)
    @Inject(method = "getBlockLightLevel", at = @At("HEAD"), cancellable = true, require = 0)
    private void entropy$lumenanceLight(Entity entity, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (entity instanceof LivingEntity living && living.hasEffect(EntropyEffects.LUMENANCE)) {
            cir.setReturnValue(15);
        }
    }
}
