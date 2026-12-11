package net.entropy.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public class ArcSparkParticle extends SingleQuadParticle {
    protected ArcSparkParticle(ClientLevel level, TextureAtlasSprite sprite, double x, double y, double z, float size) {
        super(level, x, y, z, 0.0, 0.0, 0.0, sprite);
        this.lifetime = 1;
        this.gravity = 0.0F;
        this.hasPhysics = false;
        this.quadSize = size;
        this.setColor(0.7F, 0.8F, 1.0F);
        this.alpha = 0.85F;
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    @Override
    protected int getLightCoords(float partialTick) {
        return 15728880;
    }
}