package net.entropy.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.entropy.blocks.BookStackBlock;
import net.entropy.registry.EntropyBlocks;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnchantingTableBlock.class)
public abstract class EnchantingTableBlockMixin {
    @WrapOperation(method = "isValidBookShelf", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z"), require = 0)
    private static boolean entropy$stackBooks(BlockState state, TagKey<Block> tag, Operation<Boolean> original) {
        return original.call(state, tag) || (state.is(EntropyBlocks.BOOK_STACK) && state.getValue(BookStackBlock.BOOKS) > 2);
    }
}
