package net.entropy.client.mixin;

import net.entropy.network.UpdateSignHiddenTextPayload;
import net.entropy.registry.EntropyAttachments;
import net.entropy.util.HiddenSignText;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;
import java.util.List;

@Mixin(AbstractSignEditScreen.class)
public abstract class AbstractSignEditScreenMixin {
    @Shadow @Final protected SignBlockEntity sign;
    @Shadow @Final private String[] messages; // array is only mutated in place

    @Unique private boolean entropy$editingHidden() {
        return sign.getAttachedOrElse(EntropyAttachments.HIDDEN_SIGN_TEXT, HiddenSignText.Data.EMPTY).editing();
    }

    @Inject(method = "<init>", at = @At("TAIL"), require = 0)
    private void entropy$blankMessages(CallbackInfo ci) {
        if (entropy$editingHidden()) Arrays.fill(messages, "");
    }

    @Inject(method = "removed", at = @At("HEAD"), cancellable = true, require = 0)
    private void entropy$sendHidden(CallbackInfo ci) {
        if (!entropy$editingHidden()) return;
        if (Minecraft.getInstance().getConnection() != null) {
            ClientPlayNetworking.send(new UpdateSignHiddenTextPayload(sign.getBlockPos(), List.of(messages)));
        }
        Minecraft.getInstance().textInputManager().stopTextInput();
        ci.cancel();
    }
}