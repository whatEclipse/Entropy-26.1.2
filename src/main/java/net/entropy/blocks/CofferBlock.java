package net.entropy.blocks;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.entropy.blockentities.CofferBlockEntity;
import net.entropy.registry.EntropyBlockEntities;
import net.entropy.sounds.EntropySounds;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CofferBlock extends ChestBlock {
    public static final MapCodec<CofferBlock> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(propertiesCodec()).apply(instance, CofferBlock::new));

    public CofferBlock(Properties properties) {
        super(() -> EntropyBlockEntities.COFFER, EntropySounds.COFFER_OPEN, EntropySounds.COFFER_CLOSE, properties);
    }

    @Override
    public MapCodec<? extends ChestBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CofferBlockEntity(pos, state);
    }
}
