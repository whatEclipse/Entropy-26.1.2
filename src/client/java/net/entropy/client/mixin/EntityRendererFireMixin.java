package net.entropy.client.mixin;

import net.entropy.attachment.FireType;
import net.entropy.client.EntropyFireState;
import net.entropy.registry.EntropyAttachments;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Copies the entity's fire type into its render state so the flame renderer (which only gets the state) can pick the sprite. */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererFireMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"), require = 0)
    private void entropy$copyFireType(Entity entity, EntityRenderState state, float partialTicks, CallbackInfo ci) {
        ((EntropyFireState) state).entropy$setFireType(entity.getAttachedOrElse(EntropyAttachments.FIRE_TYPE, FireType.DEFAULT));
    }
}
