package net.entropy.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.entropy.blocks.EntropySkullTypes;
import net.entropy.client.skull.EntropySkullModels;
import net.entropy.client.skull.LayeredSkullModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.SkullBlock;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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
            cir.setReturnValue(RenderTypes.entityCutoutZOffset(entropyType.texture()));
        }
    }

    @Inject(method = "submitSkull", at = @At("TAIL"))
    private static void entropy$overlay(float animationValue, PoseStack poseStack, SubmitNodeCollector collector, int lightCoords,
                                        SkullModelBase model, RenderType renderType, int outlineColor,
                                        ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress, CallbackInfo ci) {
        if (model instanceof LayeredSkullModel layered) {
            SkullModelBase.State state = new SkullModelBase.State();
            state.animationPos = animationValue;
            collector.submitModel(layered.overlay(), state, poseStack, RenderTypes.entityTranslucent(layered.overlayTexture()),
                    lightCoords, OverlayTexture.NO_OVERLAY, outlineColor, null);
        }
    }
}
