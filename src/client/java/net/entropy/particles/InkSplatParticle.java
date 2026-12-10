package net.entropy.particles;

import net.entropy.registry.EntropyBlocks;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Quaternionf;

public class InkSplatParticle extends SingleQuadParticle {
    private final float angle;

    public InkSplatParticle(ClientLevel level, double x, double y, double z, TextureAtlasSprite sprite) {
        super(level, x, y, z, 0.0, 0.0, 0.0, sprite);
        this.lifetime = this.random.nextIntBetweenInclusive(100, 200);
        this.angle = this.random.nextIntBetweenInclusive(0, 3) * ((float) Math.PI / 2F);
        this.quadSize = 0.25F;
        this.setParticleSpeed(0.0, 0.0, 0.0);
    }

    @Override
    public void tick() {
        super.tick();
        BlockState below = this.level.getBlockState(BlockPos.containing(this.x, this.y - 1.0, this.z));
        if (FallingBlock.isFree(below) || below.is(EntropyBlocks.INK)) {
            this.remove();
        }
    }

    private float ageProgress(float partialTick) {
        return (this.age + partialTick) / this.lifetime;
    }

    @Override
    public float getQuadSize(float partialTick) {
        return super.getQuadSize(partialTick) * Mth.clamp(12.0F * ageProgress(partialTick), 0.0F, 1.0F);
    }

    @Override
    public void extract(QuadParticleRenderState state, Camera camera, float partialTick) {
        float half = (float) (Math.PI / 2.0);
        this.extractRotatedQuad(state, camera, new Quaternionf().rotationY(this.angle).rotateX(-half), partialTick);
        this.extractRotatedQuad(state, camera, new Quaternionf().rotationY(this.angle).rotateX(half), partialTick);
    }

    @Override
    protected Layer getLayer() {
        return Layer.bySprite(this.sprite);
    }

    public record Factory(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z,
                                       double xAux, double yAux, double zAux, RandomSource random) {
            return new InkSplatParticle(level, x, y, z, sprites.get(random));
        }
    }
}
