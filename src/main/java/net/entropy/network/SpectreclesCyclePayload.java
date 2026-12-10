package net.entropy.network;

import net.entropy.Entropy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SpectreclesCyclePayload() implements CustomPacketPayload {
    public static final Type<SpectreclesCyclePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "spectrecles_cycle"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SpectreclesCyclePayload> STREAM_CODEC =
            StreamCodec.unit(new SpectreclesCyclePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
