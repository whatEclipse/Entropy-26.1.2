package net.entropy.mixin;

import net.entropy.util.BlotConversion;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Befoul LivingEntityRendererMixin / SkeletonEntityRendererMixin: mobs shake while converting to a blot (like powder snow freezing).
 * 26.1 renderers read the shaking from their render state, which copies Entity#isFullyFrozen, so on the client we report "fully frozen"
 * for converting mobs. Client side only: the server's freezing damage logic is untouched.
 */
@Mixin(Entity.class)
public abstract class EntityBlotShakeMixin {
    @Inject(method = "isFullyFrozen", at = @At("RETURN"), cancellable = true, require = 0)
    private void entropy$blotConversionShake(CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (!cir.getReturnValue() && self.level().isClientSide() && self instanceof LivingEntity living && BlotConversion.isConverting(living)) {
            cir.setReturnValue(true);
        }
    }
}
