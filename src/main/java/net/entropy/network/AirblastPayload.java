package net.entropy.network;

import net.entropy.Entropy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record AirblastPayload() implements CustomPacketPayload {
    public static final AirblastPayload INSTANCE = new AirblastPayload();
    public static final CustomPacketPayload.Type<AirblastPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "cheirosiphon_airblast"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AirblastPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
