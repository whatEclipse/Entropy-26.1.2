package net.entropy.mixin;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;

/** Lets us add our head blocks to the vanilla skull block entity's valid blocks (FabricBlockEntityType#addSupportedBlock no longer exists). */
@Mixin(BlockEntityType.class)
public interface BlockEntityTypeAccessor {
    @Accessor("validBlocks")
    Set<Block> entropy$getValidBlocks();

    @Accessor("validBlocks")
    @Mutable
    void entropy$setValidBlocks(Set<Block> blocks);
}
