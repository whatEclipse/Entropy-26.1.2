package net.entropy.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.entropy.client.spectrecles.SpectreclesClientState;
import net.entropy.registry.EntropyAttachments;
import net.entropy.util.HiddenSignText;
import net.minecraft.client.renderer.blockentity.AbstractSignRenderer;
import net.minecraft.client.renderer.blockentity.state.SignRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSignRenderer.class)
public abstract class AbstractSignRendererMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"), require = 0)
    private void entropy$showHidden(CallbackInfo ci, @Local(argsOnly = true) SignBlockEntity be, @Local(argsOnly = true) SignRenderState state) {
        if (!SpectreclesClientState.isPlayerUsingLens()) return;
        HiddenSignText.Data data = be.getAttachedOrElse(EntropyAttachments.HIDDEN_SIGN_TEXT, HiddenSignText.Data.EMPTY);
        if (!data.has()) return;
        SignText text = new SignText().setColor(DyeColor.WHITE).setHasGlowingText(true);
        for (int i = 0; i < 4 && i < data.lines().size(); i++) {
            text = text.setMessage(i, Component.literal(data.lines().get(i)));
        }
        state.frontText = text;
        state.backText = text;
    }
}
