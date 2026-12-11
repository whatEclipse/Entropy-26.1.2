package net.entropy.attachment;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record HeatState(boolean active, int heat, boolean overheated) {
    public static final HeatState IDLE = new HeatState(false, 0, false);

    public static final StreamCodec<ByteBuf, HeatState> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, HeatState::active,
            ByteBufCodecs.VAR_INT, HeatState::heat,
            ByteBufCodecs.BOOL, HeatState::overheated,
            HeatState::new);
}
