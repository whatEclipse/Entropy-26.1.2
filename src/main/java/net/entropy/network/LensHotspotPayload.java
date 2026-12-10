package net.entropy.network;

import net.entropy.Entropy;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record LensHotspotPayload(BlockPos pos, boolean foreboding) implements CustomPacketPayload {
    public static final Type<LensHotspotPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "lens_hotspot"));
    public static final StreamCodec<RegistryFriendlyByteBuf, LensHotspotPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, LensHotspotPayload::pos,
            ByteBufCodecs.BOOL, LensHotspotPayload::foreboding,
            LensHotspotPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
