package net.entropy.particles;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.entropy.registry.EntropyParticles;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record ArcParticleOption(double targetX, double targetY, double targetZ, float scale, int entityId) implements ParticleOptions {
    public static final MapCodec<ArcParticleOption> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            com.mojang.serialization.Codec.DOUBLE.fieldOf("targetX").forGetter(ArcParticleOption::targetX),
            com.mojang.serialization.Codec.DOUBLE.fieldOf("targetY").forGetter(ArcParticleOption::targetY),
            com.mojang.serialization.Codec.DOUBLE.fieldOf("targetZ").forGetter(ArcParticleOption::targetZ),
            com.mojang.serialization.Codec.FLOAT.fieldOf("scale").forGetter(ArcParticleOption::scale),
            com.mojang.serialization.Codec.INT.optionalFieldOf("entity_id", 0).forGetter(ArcParticleOption::entityId)
    ).apply(i, ArcParticleOption::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ArcParticleOption> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, ArcParticleOption::targetX,
            ByteBufCodecs.DOUBLE, ArcParticleOption::targetY,
            ByteBufCodecs.DOUBLE, ArcParticleOption::targetZ,
            ByteBufCodecs.FLOAT, ArcParticleOption::scale,
            ByteBufCodecs.VAR_INT, ArcParticleOption::entityId,
            ArcParticleOption::new);

    public ArcParticleOption(double x, double y, double z) {
        this(x, y, z, 1.0F, 0);
    }

    @Override
    public ParticleType<?> getType() {
        return EntropyParticles.ARC;
    }
}