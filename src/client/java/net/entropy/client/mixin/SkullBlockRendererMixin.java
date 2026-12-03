package net.entropy.client.mixin;

import net.entropy.blocks.EntropySkullTypes;
import net.entropy.client.skull.EntropySkullModels;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.SkullBlock;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Teaches the vanilla skull renderer about the custom head types (model + texture). */
@Mixin(SkullBlockRenderer.class)
public abstract class SkullBlockRendererMixin {
    @Inject(method = "createModel", at = @At("HEAD"), cancellable = true)
    private static void entropy$createModel(EntityModelSet modelSet, SkullBlock.Type type,
                                            CallbackInfoReturnable<SkullModelBase> cir) {
        if (type instanceof EntropySkullTypes entropyType) {
            cir.setReturnValue(EntropySkullModels.create(modelSet, entropyType));
        }
    }

    @Inject(method = "getSkullRenderType", at = @At("HEAD"), cancellable = true)
    private static void entropy$renderType(SkullBlock.Type type, @Nullable Identifier texture,
                                           CallbackInfoReturnable<RenderType> cir) {
        if (texture == null && type instanceof EntropySkullTypes entropyType) {
            cir.setReturnValue(entropyType.translucent()
                    ? RenderTypes.entityTranslucent(entropyType.texture())
                    : RenderTypes.entityCutoutZOffset(entropyType.texture()));
        }
    }
}