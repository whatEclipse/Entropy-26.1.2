package net.entropy.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.entropy.items.SpectreclesItem;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Befoul HeldItemRendererMixin: using Spectrecles hides the first-person hands, like a spyglass. */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @WrapOperation(method = "renderArmWithItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;isScoping()Z"))
    private boolean entropy$isUsingSpectrecles(AbstractClientPlayer player, Operation<Boolean> original) {
        return original.call(player)
                || (player.isUsingItem() && player.getUseItem().getItem() instanceof SpectreclesItem);
    }
}
