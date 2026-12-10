package net.entropy.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;

/** Rising bubble: a normal camera-facing quad, animated over 20 ticks. */
public class HotspotBubbleParticle extends net.minecraft.client.particle.SingleQuadParticle {
    private final SpriteSet sprites;
    private final Item lensItem;

    public HotspotBubbleParticle(ClientLevel level, double x, double y, double z, double xa, double ya, double za,
                                 SpriteSet sprites, Item lens) {
        super(level, x, y, z, xa, ya, za, sprites.first());
        this.sprites = sprites;
        this.lensItem = lens;
        this.setSpriteFromAge(sprites);
        this.setParticleSpeed(xa, ya, za);
        this.hasPhysics = false;
        this.lifetime = 20;
    }

    @Override
    public void tick() {
        if (net.entropy.client.spectrecles.SpectreclesHelper.isPlayerUsingLens(this.lensItem)) {
            super.tick();
            this.setSpriteFromAge(this.sprites);
        } else {
            this.remove();
        }
    }

    @Override
    protected int getLightCoords(float partialTick) {
        return 15728880;
    }
    @Override
    protected Layer getLayer() {
        return Layer.bySprite(this.sprite);
    }

    public record Factory(SpriteSet sprites, Item lens) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z,
                                       double xAux, double yAux, double zAux, RandomSource random) {
            return new HotspotBubbleParticle(level, x, y, z, xAux, yAux, zAux, sprites, lens);
        }
    }
}
