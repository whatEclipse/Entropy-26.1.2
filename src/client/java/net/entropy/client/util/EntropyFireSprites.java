package net.entropy.client.util;

import net.entropy.attachment.FireType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;

/** Looks up the soul / warding / cursed fire sprites from the same atlas the vanilla fire sprite lives in. */
public final class EntropyFireSprites {
    private EntropyFireSprites() {}

    public static TextureAtlasSprite choose(TextureAtlasSprite vanilla, FireType type, int frame) {
        if (type == FireType.DEFAULT) return vanilla;
        Identifier id = switch (type) {
            case SOUL -> Identifier.withDefaultNamespace("block/soul_fire_" + frame);
            case WARDING -> Identifier.fromNamespaceAndPath("entropy", "block/warding_fire_" + frame);
            case CURSED -> Identifier.fromNamespaceAndPath("entropy", "block/cursed_fire_" + frame);
            default -> null;
        };
        if (id == null) return vanilla;
        AbstractTexture texture = Minecraft.getInstance().getTextureManager().getTexture(vanilla.atlasLocation());
        if (texture instanceof TextureAtlas atlas) {
            TextureAtlasSprite sprite = atlas.getSprite(id);
            if (sprite != null) return sprite;
        }
        return vanilla;
    }
}
