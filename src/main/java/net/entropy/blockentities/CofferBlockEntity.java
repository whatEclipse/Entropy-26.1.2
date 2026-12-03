package net.entropy.blockentities;

import net.entropy.registry.EntropyBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** 27-slot chest storage for the coffer (same behaviour as a vanilla chest, own block entity type). */
public class CofferBlockEntity extends ChestBlockEntity {
    public CofferBlockEntity(BlockPos pos, BlockState state) {
        super(EntropyBlockEntities.COFFER, pos, state);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.entropy.coffer");
    }
}
