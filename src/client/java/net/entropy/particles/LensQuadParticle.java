package net.entropy.particles;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.entropy.client.spectrecles.SpectreclesHelper;
import org.joml.Quaternionf;

public abstract class LensQuadParticle extends SingleQuadParticle {
    protected final Item lensItem;

    protected LensQuadParticle(ClientLevel level, double x, double y, double z, TextureAtlasSprite sprite, Item lensItem) {
        super(level, x, y, z, 0.0, 0.0, 0.0, sprite);
        this.lensItem = lensItem;
        this.hasPhysics = false;
        this.gravity = 0.0F;
        this.setParticleSpeed(0.0, 0.0, 0.0);
    }

    protected float progress(float partialTick) {
        return (this.age + partialTick) / this.lifetime;
    }

    protected float alphaFor(float partialTick) {
        return Mth.clamp(-2.0F * progress(partialTick) + 2.0F, 0.0F, 1.0F);
    }

    protected boolean lensActive() {
        return SpectreclesHelper.isPlayerUsingLens(this.lensItem);
    }

    @Override
    protected int getLightCoords(float partialTick) {
        return 15728880;
    }

    @Override
    public void extract(QuadParticleRenderState state, Camera camera, float partialTick) {
        this.setAlpha(alphaFor(partialTick));
        float half = (float) (Math.PI / 2.0);
        this.extractRotatedQuad(state, camera, new Quaternionf().rotateX(-half), partialTick);
        this.extractRotatedQuad(state, camera, new Quaternionf().rotateX(half), partialTick);
    }

    @Override
    protected Layer getLayer() {
        return Layer.bySprite(this.sprite);
    }
}
