package net.entropy.particles;

import net.entropy.registry.EntropyParticles;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.particle.EndRodParticle;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SingleQuadParticle;

public class EntropyParticlesClient {
    public static void registerFactories() {
        ParticleProviderRegistry registry = ParticleProviderRegistry.getInstance();

        registry.register(EntropyParticles.ELYSIUM_FLAME, FlameParticle.Provider::new);
        registry.register(EntropyParticles.MAGNETIC_WAVE, MagneticParticle.WaveProvider::new);
        registry.register(EntropyParticles.MAGNETIC_PULSE, MagneticParticle.PulseProvider::new);
        registry.register(EntropyParticles.ARC, ArcParticle.Provider::new);

        registry.register(EntropyParticles.BLOOD_BUBBLE, BloodBubbleParticle.Factory::new);
        registry.register(EntropyParticles.BLOOD_BUBBLE_SPLATTER, BloodBubbleSplatterParticle.Factory::new);
        registry.register(EntropyParticles.STUN, StunParticle.Provider::new);

        registry.register(EntropyParticles.FALLING_INK, FallingInkParticle.Factory::new);
        registry.register(EntropyParticles.INK_SPLAT, InkSplatParticle.Factory::new);

        registry.register(EntropyParticles.MOTH, sprites -> new MothParticle.Factory(sprites, false));
        registry.register(EntropyParticles.LUNAR_MOTH, sprites -> new MothParticle.Factory(sprites, true));

        registry.register(EntropyParticles.LUMEN_LIGHT_SPECK, sprites -> {
            EndRodParticle.Provider base = new EndRodParticle.Provider(sprites);
            return (options, level, x, y, z, xa, ya, za, random) -> {
                Particle particle = base.createParticle(options, level, x, y, z, xa, ya, za, random);
                if (particle instanceof SingleQuadParticle quad) {
                    quad.setColor(1.0F, 1.0F, 0.76F);
                    quad.setParticleSpeed(xa, ya, za);
                }
                return particle;
            };

        });
    }
}
