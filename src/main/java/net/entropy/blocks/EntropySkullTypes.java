package net.entropy.blocks;

import net.entropy.Entropy;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.SkullBlock;


public enum EntropySkullTypes implements SkullBlock.Type {
    DROWNED("drowned", "textures/entity/zombie/drowned.png"),
    HUSK("husk", "textures/entity/zombie/husk.png"),
    STRAY("stray", "textures/entity/skeleton/stray.png"),
    ZOMBIFIED_PIGLIN("zombified_piglin", "textures/entity/piglin/zombified_piglin.png"),
    ZOMBIE_VILLAGER("zombie_villager", "textures/entity/zombie_villager/zombie_villager.png"),
    WARDEN("warden", "textures/entity/warden/warden.png", true),
    /** Wall-mounted warden head: Befoul uses a separate, shifted model for it. */
    WARDEN_WALL("warden_wall", "textures/entity/warden/warden.png", true),
    HOGLIN("hoglin", "textures/entity/hoglin/hoglin.png"),
    ZOGLIN("zoglin", "textures/entity/hoglin/zoglin.png");

    private final String name;
    private final Identifier texture;
    private final boolean translucent;

    EntropySkullTypes(String name, String texturePath) {
        this(name, texturePath, false);
    }

    EntropySkullTypes(String name, String texturePath, boolean translucent) {
        this.translucent = translucent;
        this.name = Entropy.MOD_ID + "_" + name;
        this.texture = Identifier.withDefaultNamespace(texturePath);
        TYPES.put(this.name, this);
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public boolean translucent() {
        return translucent;
    }

    public Identifier texture() {
        return texture;
    }
}