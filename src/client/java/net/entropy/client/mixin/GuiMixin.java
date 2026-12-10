package net.entropy.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.entropy.Entropy;
import net.entropy.registry.EntropyEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {
    private static final Identifier ENTROPY_HEART_CONTAINER = Identifier.withDefaultNamespace("hud/heart/container");
    private static final Identifier ENTROPY_FOOD_EMPTY = Identifier.withDefaultNamespace("hud/food_empty");
    private static final Identifier ENTROPY_FOOD_EMPTY_HUNGER = Identifier.withDefaultNamespace("hud/food_empty_hunger");
    private static final Identifier ENTROPY_OBSCURITY_ICON = Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "mob_effect/obscurity");

    @Shadow @Final private RandomSource random;

    @Unique
    private void entropy$drawMelting(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y) {
        for (int column = 0; column < 9; column++) {
            int offset = this.random.nextIntBetweenInclusive(-1, 1);
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, 9, 9, column, 0, x + column, y + offset, 1, 9);
        }
    }

    @Inject(method = "extractHearts", at = @At("HEAD"), cancellable = true, require = 0)
    private void entropy$obscureHearts(GuiGraphicsExtractor graphics, Player player, int xLeft, int yLineBase, int healthRowHeight,
                                       int heartOffsetIndex, float maxHealth, int currentHealth, int oldHealth, int absorption,
                                       boolean blink, CallbackInfo ci) {
        if (!player.hasEffect(EntropyEffects.OBSCURITY)) return;
        for (int i = 9; i >= 0; i--) {
            int x = xLeft + (i % 10) * 8;
            int y = yLineBase - (i / 10) * healthRowHeight;
            entropy$drawMelting(graphics, ENTROPY_HEART_CONTAINER, x, y);
        }
        ci.cancel();
    }

    @Inject(method = "extractFood", at = @At("HEAD"), cancellable = true, require = 0)
    private void entropy$obscureFood(GuiGraphicsExtractor graphics, Player player, int yLineBase, int xRight, CallbackInfo ci) {
        if (!player.hasEffect(EntropyEffects.OBSCURITY)) return;
        Identifier empty = player.hasEffect(MobEffects.HUNGER) ? ENTROPY_FOOD_EMPTY_HUNGER : ENTROPY_FOOD_EMPTY;
        for (int i = 0; i < 10; i++) {
            int x = xRight - i * 8 - 9;
            entropy$drawMelting(graphics, empty, x, yLineBase);
        }
        ci.cancel();
    }

    @WrapOperation(method = "extractEffects", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;getMobEffectSprite(Lnet/minecraft/core/Holder;)Lnet/minecraft/resources/Identifier;"), require = 0)
    private Identifier entropy$obscureEffectIcons(Holder<MobEffect> effect, Operation<Identifier> original) {
        var player = Minecraft.getInstance().player;
        if (player != null && player.hasEffect(EntropyEffects.OBSCURITY)) return ENTROPY_OBSCURITY_ICON;
        return original.call(effect);
    }
}
