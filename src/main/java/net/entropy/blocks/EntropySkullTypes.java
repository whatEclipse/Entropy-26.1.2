package net.entropy.blocks;

import net.entropy.Entropy;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.SkullBlock;
import org.jspecify.annotations.Nullable;

public enum EntropySkullTypes implements SkullBlock.Type {
    DROWNED("drowned", "textures/entity/zombie/drowned.png", "textures/entity/zombie/drowned_outer_layer.png"),
    HUSK("husk", "textures/entity/zombie/husk.png", null),
    STRAY("stray", "textures/entity/skeleton/stray.png", "textures/entity/skeleton/stray_overlay.png"),
    ZOMBIFIED_PIGLIN("zombified_piglin", "textures/entity/piglin/zombified_piglin.png", null),
    ZOMBIE_VILLAGER("zombie_villager", "textures/entity/zombie_villager/zombie_villager.png", null),
    WARDEN("warden", "textures/entity/warden/warden.png", null),
    WARDEN_WALL("warden_wall", "textures/entity/warden/warden.png", null),
    BLOT("blot", Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "textures/entity/blot/blot.png"), null),
    HOGLIN("hoglin", "textures/entity/hoglin/hoglin.png", null),
    ZOGLIN("zoglin", "textures/entity/hoglin/zoglin.png", null);

    private final String name;
    private final Identifier texture;
    private final @Nullable Identifier overlayTexture;

    EntropySkullTypes(String name, String texturePath, @Nullable String overlayPath) {
        this(name, Identifier.withDefaultNamespace(texturePath),
                overlayPath == null ? null : Identifier.withDefaultNamespace(overlayPath));
    }

    EntropySkullTypes(String name, Identifier texture, @Nullable Identifier overlayTexture) {
        this.name = Entropy.MOD_ID + "_" + name;
        this.texture = texture;
        this.overlayTexture = overlayTexture;
        TYPES.put(this.name, this);
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public Identifier texture() {
        return texture;
    }

    public @Nullable Identifier overlayTexture() {
        return overlayTexture;
    }
}
