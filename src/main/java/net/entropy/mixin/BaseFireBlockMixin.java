package net.entropy.mixin;

import net.entropy.attachment.FireType;
import net.entropy.blocks.EntropyFireBlock;
import net.entropy.registry.EntropyAttachments;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.entropy.registry.EntropyBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BaseFireBlock.class)
public abstract class BaseFireBlockMixin {
    @Inject(method = "getState", at = @At("RETURN"), cancellable = true, require = 0)
    private static void entropy$getFireState(BlockGetter level, BlockPos pos, CallbackInfoReturnable<BlockState> cir) {
        BlockState below = level.getBlockState(pos.below());
        if (EntropyFireBlock.isWardingBase(below)) {
            cir.setReturnValue(EntropyBlocks.WARDING_FIRE.defaultBlockState());
        } else if (EntropyFireBlock.isCursedBase(below)) {
            cir.setReturnValue(EntropyBlocks.CURSED_FIRE.defaultBlockState());
        }
    }

    @Inject(method = "entityInside", at = @At("HEAD"), require = 0)
    private void entropy$soulFireType(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier applier,
                                      boolean intersects, CallbackInfo ci) {
        if (!level.isClientSide() && state.is(Blocks.SOUL_FIRE)) {
            entity.setAttached(EntropyAttachments.FIRE_TYPE, FireType.SOUL);
        }
    }
}
