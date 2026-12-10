package net.entropy.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.entropy.client.EntropyFireState;
import net.entropy.client.util.EntropyFireSprites;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.FlameFeatureRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Befoul EntityRenderDispatcherMixin#getFireSprite0/1: burning entities use the soul / warding / cursed fire sprites. */
@Mixin(FlameFeatureRenderer.class)
public abstract class FlameFeatureRendererMixin {
    @ModifyVariable(method = "renderFlame", at = @At("STORE"), ordinal = 0, require = 0)
    private TextureAtlasSprite entropy$fire0(TextureAtlasSprite vanilla, @Local(argsOnly = true) EntityRenderState state) {
        return EntropyFireSprites.choose(vanilla, ((EntropyFireState) state).entropy$getFireType(), 0);
    }

    @ModifyVariable(method = "renderFlame", at = @At("STORE"), ordinal = 1, require = 0)
    private TextureAtlasSprite entropy$fire1(TextureAtlasSprite vanilla, @Local(argsOnly = true) EntityRenderState state) {
        return EntropyFireSprites.choose(vanilla, ((EntropyFireState) state).entropy$getFireType(), 1);
    }
}
