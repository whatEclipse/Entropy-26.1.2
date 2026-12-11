package net.entropy.particles;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.entropy.registry.EntropyParticles;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record MagneticWaveParticleOption(boolean isReversed, float distance, float widthScale) implements ParticleOptions {
    public static final MapCodec<MagneticWaveParticleOption> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.BOOL.fieldOf("reversed").forGetter(MagneticWaveParticleOption::isReversed),
            Codec.FLOAT.fieldOf("distance").forGetter(MagneticWaveParticleOption::distance),
            Codec.FLOAT.fieldOf("width_scale").forGetter(MagneticWaveParticleOption::widthScale)
    ).apply(i, MagneticWaveParticleOption::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, MagneticWaveParticleOption> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, MagneticWaveParticleOption::isReversed,
            ByteBufCodecs.FLOAT, MagneticWaveParticleOption::distance,
            ByteBufCodecs.FLOAT, MagneticWaveParticleOption::widthScale,
            MagneticWaveParticleOption::new);

    @Override
    public ParticleType<?> getType() {
        return EntropyParticles.MAGNETIC_WAVE;
    }
}