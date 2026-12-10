package net.entropy.blocks;

import com.mojang.serialization.MapCodec;
import net.entropy.registry.EntropyBlocks;
import net.entropy.registry.EntropyTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.BlockUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Optional;

/** Body segment of the lumen stem (kelp-like column). Climbable via the minecraft:climbable tag. */
public class LumenStemPlantBlock extends Block implements SimpleWaterloggedBlock, BonemealableBlock {
    public static final MapCodec<LumenStemPlantBlock> CODEC = simpleCodec(LumenStemPlantBlock::new);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 16, 14);

    public LumenStemPlantBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(WATERLOGGED, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(WATERLOGGED,
                context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(EntropyBlocks.LUMEN_STEM.asItem());
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (!state.canSurvive(level, pos)) {
            ticks.scheduleTick(pos, this, 1);
        }
        // Nothing stem-like above anymore -> this segment becomes the tip again.
        if (state.is(EntropyBlocks.LUMEN_STEM_PLANT) && direction == Direction.UP && !isAnyStem(neighborState)) {
            return EntropyBlocks.LUMEN_STEM.withPropertiesOf(state);
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    /** The main column: tip or body. Checked by block so it does not depend on the lumen_stems tag having been generated. */
    public static boolean isMainStem(BlockState state) {
        return state.is(EntropyBlocks.LUMEN_STEM) || state.is(EntropyBlocks.LUMEN_STEM_PLANT);
    }

    public static boolean isAnyStem(BlockState state) {
        return isMainStem(state) || state.is(EntropyBlocks.ATTACHED_LUMEN_STEM) || state.is(EntropyTags.LUMEN_STEMS);
    }

    public boolean canPlantAt(LevelReader level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return below.is(EntropyBlocks.LUMEN_STEM_PLANT) || below.is(EntropyBlocks.LUMEN_STEM)
                || below.is(EntropyTags.LUMEN_STEM_PLACEABLE);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return canPlantAt(level, pos);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    protected boolean canGrowInto(BlockState state) {
        return state.isAir() || (state.is(Blocks.WATER) && state.getFluidState().isSource());
    }

    // --- bonemeal: grow the top of the column ---

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return getEnd(level, pos).map(end -> canGrowInto(level.getBlockState(end.above()))).orElse(false);
    }

    @Override
    public boolean isBonemealSuccess(net.minecraft.world.level.Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    protected Optional<BlockPos> getEnd(BlockGetter level, BlockPos pos) {
        return BlockUtil.getTopConnectedBlock(level, pos, EntropyBlocks.LUMEN_STEM_PLANT, Direction.UP, EntropyBlocks.LUMEN_STEM);
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        getEnd(level, pos).ifPresent(end -> {
            if (canGrowInto(level.getBlockState(end.above()))) {
                level.setBlock(end.above(), EntropyBlocks.LUMEN_STEM.defaultBlockState().setValue(WATERLOGGED,
                        level.getFluidState(end.above()).getType() == Fluids.WATER), Block.UPDATE_ALL);
            }
        });
    }
}
