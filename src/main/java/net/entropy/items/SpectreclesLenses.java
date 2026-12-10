package net.entropy.items;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public record SpectreclesLenses(List<ItemStack> lenses, int selected) {
    public static final SpectreclesLenses EMPTY = new SpectreclesLenses(List.of(), 0);

    public static final Codec<SpectreclesLenses> CODEC = RecordCodecBuilder.create(i -> i.group(
            ItemStack.CODEC.listOf().fieldOf("lenses").forGetter(SpectreclesLenses::lenses),
            Codec.INT.optionalFieldOf("selected", 0).forGetter(SpectreclesLenses::selected)
    ).apply(i, SpectreclesLenses::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, SpectreclesLenses> STREAM_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()), SpectreclesLenses::lenses,
            ByteBufCodecs.VAR_INT, SpectreclesLenses::selected,
            SpectreclesLenses::new);
}
