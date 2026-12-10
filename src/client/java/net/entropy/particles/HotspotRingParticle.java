package net.entropy.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;

public class HotspotRingParticle extends LensQuadParticle {
    private final SpriteSet sprites;

    public HotspotRingParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites, Item lens) {
        super(level, x, y, z, sprites.first(), lens);
        this.sprites = sprites;
        this.lifetime = 20;
        this.age = 0;
        this.quadSize = 0.5F;
        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        if (lensActive()) {
            super.tick();
            this.setSpriteFromAge(this.sprites);
        } else {
            this.remove();
        }
    }

    public record Factory(SpriteSet sprites, Item lens) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z,
                                       double xAux, double yAux, double zAux, RandomSource random) {
            return new HotspotRingParticle(level, x, y, z, sprites, lens);
        }
    }
}
