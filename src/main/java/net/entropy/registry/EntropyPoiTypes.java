package net.entropy.registry;

import net.entropy.Entropy;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PoiHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Points of interest for LIT warding / cursed candles, so the candle effects can find them cheaply. */
public class EntropyPoiTypes {
    public static final ResourceKey<PoiType> WARDING_CANDLE = key("warding_candle");
    public static final ResourceKey<PoiType> CURSED_CANDLE = key("cursed_candle");

    private static ResourceKey<PoiType> key(String name) {
        return ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, name));
    }

    private static Iterable<BlockState> litStates(Block base, Collection<Block> colored) {
        List<BlockState> states = new ArrayList<>();
        List<Block> all = new ArrayList<>(colored);
        all.add(base);
        for (Block block : all) {
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                if (state.getValue(AbstractCandleBlock.LIT)) states.add(state);
            }
        }
        return states;
    }

    public static void initialize() {
        PoiHelper.register(WARDING_CANDLE.identifier(), 0, 1,
                litStates(EntropyBlocks.WARDING_CANDLE, EntropyBlocks.COLORED_WARDING_CANDLES.values()));
        PoiHelper.register(CURSED_CANDLE.identifier(), 0, 1,
                litStates(EntropyBlocks.CURSED_CANDLE, EntropyBlocks.COLORED_CURSED_CANDLES.values()));
    }
}
