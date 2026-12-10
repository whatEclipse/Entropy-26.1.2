package net.entropy.client.mixin;

import net.entropy.attachment.FireType;
import net.entropy.client.util.EntropyFireSprites;
import net.entropy.registry.EntropyAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Befoul InGameOverlayRendererMixin: the first person fire overlay uses the soul / warding / cursed fire sprite. */
@Mixin(ScreenEffectRenderer.class)
public abstract class ScreenEffectRendererMixin {
    @ModifyVariable(method = "renderScreenEffect", at = @At("STORE"), ordinal = 0, require = 0)
    private TextureAtlasSprite entropy$fireOverlaySprite(TextureAtlasSprite vanilla) {
        var player = Minecraft.getInstance().player;
        if (player == null) return vanilla;
        FireType type = player.getAttachedOrElse(EntropyAttachments.FIRE_TYPE, FireType.DEFAULT);
        return EntropyFireSprites.choose(vanilla, type, 1);
    }
}
