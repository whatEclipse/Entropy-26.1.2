package net.entropy.blocks;

import com.mojang.serialization.MapCodec;
import net.entropy.registry.EntropyBlocks;
import net.entropy.sounds.EntropySounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

/** Glowing fruit. Shearing it gives a peeled lumen (which can hold moths). */
public class LumenBlock extends DirectionalBlock {
    public static final MapCodec<LumenBlock> CODEC = simpleCodec(LumenBlock::new);

    public LumenBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (state.is(EntropyBlocks.LUMEN) && stack.is(Items.SHEARS)) {
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, EntropyBlocks.PEELED_LUMEN.withPropertiesOf(state)
                        .setValue(PeeledLumenBlock.HAS_MOTHS, true));
                level.playSound(null, pos, EntropySounds.LUMEN_SHEAR, SoundSource.BLOCKS, 1.0F, 1.0F);
                stack.hurtAndBreak(1, player, hand);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    /** TODO: verify in-game. Placement direction approximated as the clicked face (flipped when sneaking). */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        boolean sneaking = context.getPlayer() != null && context.getPlayer().isShiftKeyDown();
        return defaultBlockState().setValue(FACING, sneaking ? face.getOpposite() : face);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }
}
