package net.entropy.network;

import net.entropy.Entropy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record AirblastPayload(int strength) implements CustomPacketPayload {
    public static final AirblastPayload INSTANT = new AirblastPayload(0);
    public static final CustomPacketPayload.Type<AirblastPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "cheirosiphon_airblast"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AirblastPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, AirblastPayload::strength,
            AirblastPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
