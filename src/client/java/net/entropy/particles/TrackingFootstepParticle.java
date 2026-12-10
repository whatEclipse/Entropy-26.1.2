package net.entropy.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;

/** Footprint left by a tracked entity. The remaining lifetime arrives through the "x velocity" argument. */
public class TrackingFootstepParticle extends LensQuadParticle {
    public static final int MAX_AGE = 600;

    public TrackingFootstepParticle(ClientLevel level, double x, double y, double z,
                                    SpriteSet sprites, Item lens, int maxAge) {
        super(level, x, y, z, sprites.first(), lens);
        this.lifetime = Math.min(MAX_AGE, maxAge);
        this.quadSize = 0.25F;
    }

    @Override
    public void tick() {
        if (lensActive()) {
            this.age++;
            if (this.age == this.lifetime) this.remove();
        } else {
            this.remove();
        }
    }

    /** Fade is measured against the full 600 ticks, so old footsteps start already partly faded. */
    @Override
    protected float alphaFor(float partialTick) {
        return Mth.clamp(-2.0F * ((this.age + partialTick + MAX_AGE - this.lifetime) / MAX_AGE) + 2.0F, 0.0F, 1.0F);
    }

    public record Factory(SpriteSet sprites, Item lens) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z,
                                       double xAux, double yAux, double zAux, RandomSource random) {
            return new TrackingFootstepParticle(level, x, y, z, sprites, lens, (int) xAux);
        }
    }
}
