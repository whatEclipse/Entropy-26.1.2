package net.entropy.network;

import net.entropy.Entropy;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.List;

public record UpdateSignHiddenTextPayload(BlockPos pos, List<String> lines) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<UpdateSignHiddenTextPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "update_sign_hidden_text"));

    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateSignHiddenTextPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, UpdateSignHiddenTextPayload::pos,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(4)), UpdateSignHiddenTextPayload::lines,
            UpdateSignHiddenTextPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
