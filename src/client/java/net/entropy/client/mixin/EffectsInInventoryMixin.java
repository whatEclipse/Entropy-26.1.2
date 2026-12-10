package net.entropy.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.entropy.effects.ObscurityText;
import net.entropy.registry.EntropyEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EffectsInInventory.class)
public abstract class EffectsInInventoryMixin {
    @Unique private static final Identifier ENTROPY$OBSCURITY_SPRITE = Identifier.fromNamespaceAndPath("entropy", "mob_effect/obscurity");
    @Unique private MobEffectInstance entropy$current;

    @Unique
    private static boolean entropy$obscured() {
        var player = Minecraft.getInstance().player;
        return player != null && player.hasEffect(EntropyEffects.OBSCURITY);
    }

    @Inject(method = "getEffectName", at = @At("HEAD"))
    private void entropy$trackEntry(MobEffectInstance effect, CallbackInfoReturnable<Component> cir) {
        this.entropy$current = effect;
    }

    @Inject(method = "getEffectName", at = @At("RETURN"), cancellable = true)
    private void entropy$obscureName(MobEffectInstance effect, CallbackInfoReturnable<Component> cir) {
        if (entropy$obscured()) {
            cir.setReturnValue(Component.translatable(ObscurityText.getObscuredKey(effect.getEffect().hashCode() + effect.getDuration())));
        }
    }

    @WrapOperation(method = "extractEffects", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/effect/MobEffectUtil;formatDuration(Lnet/minecraft/world/effect/MobEffectInstance;FF)Lnet/minecraft/network/chat/Component;"))
    private Component entropy$obscureDuration(MobEffectInstance effect, float factor, float tickRate, Operation<Component> original) {
        if (entropy$obscured()) {
            return original.call(effect, Minecraft.getInstance().player.getRandom().nextFloat(), tickRate);
        }
        return original.call(effect, factor, tickRate);
    }

    @WrapOperation(method = "extractEffects", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;getMobEffectSprite(Lnet/minecraft/core/Holder;)Lnet/minecraft/resources/Identifier;"))
    private Identifier entropy$obscureSprite(Holder<MobEffect> effect, Operation<Identifier> original) {
        return entropy$obscured() ? ENTROPY$OBSCURITY_SPRITE : original.call(effect);
    }

    @ModifyVariable(method = "extractText", at = @At("HEAD"), argsOnly = true, ordinal = 4)
    private int entropy$noObscurityTooltip(int mouseX) {
        if (this.entropy$current != null && this.entropy$current.getEffect().equals(EntropyEffects.OBSCURITY)) {
            return Integer.MIN_VALUE;
        }
        return mouseX;
    }
}
