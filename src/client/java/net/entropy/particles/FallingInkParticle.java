package net.entropy.particles;

import net.entropy.particles.EntropyParticles;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.FluidState;

public class FallingInkParticle extends SingleQuadParticle {
    public FallingInkParticle(ClientLevel level, double x, double y, double z, double xa, double ya, double za, TextureAtlasSprite sprite) {
        super(level, x, y, z, xa, ya, za, sprite);
        this.xd = xa;
        this.yd = ya;
        this.zd = za;
        this.gravity = 1.0F;
        this.quadSize = (float) (this.quadSize * 0.75);
        this.lifetime = this.random.nextIntBetweenInclusive(80, 120);
        this.roll = this.random.nextIntBetweenInclusive(0, 3) * ((float) Math.PI / 2F);
        this.oRoll = this.roll;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.removed && (this.onGround || isInFluid())) {
            this.remove();
            this.level.addParticle(EntropyParticles.INK_SPLAT, this.x, this.y + this.random.nextFloat() * 0.005F, this.z, 0.0, 0.0, 0.0);
        }
    }

    protected boolean isInFluid() {
        BlockPos pos = BlockPos.containing(this.x, this.y, this.z);
        FluidState fluid = this.level.getFluidState(pos);
        if (fluid.isEmpty()) return false;
        return this.y < pos.getY() + fluid.getHeight(this.level, pos);
    }

    @Override
    protected Layer getLayer() {
        return Layer.bySprite(this.sprite);
    }

    public record Factory(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z,
                                       double xAux, double yAux, double zAux, RandomSource random) {
            return new FallingInkParticle(level, x, y, z, xAux, yAux, zAux, sprites.get(random));
        }
    }
}
