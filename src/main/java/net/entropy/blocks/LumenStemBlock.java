package net.entropy.blocks;

import com.mojang.serialization.MapCodec;
import net.entropy.registry.EntropyBlocks;
import net.entropy.registry.EntropyTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Tip of the lumen stem. When tall enough it can grow a lumen fruit on a side; shears take the fruit chance away. */
public class LumenStemBlock extends LumenStemPlantBlock {
    public static final MapCodec<LumenStemBlock> CODEC = simpleCodec(LumenStemBlock::new);
    public static final BooleanProperty CAN_FRUIT = BooleanProperty.create("can_fruit");
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 8, 14);

    public LumenStemBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(CAN_FRUIT, true));
    }

    @Override
    protected MapCodec<? extends LumenStemPlantBlock> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(CAN_FRUIT) && stack.is(Items.SHEARS)) {
            level.setBlockAndUpdate(pos, state.setValue(CAN_FRUIT, false));
            stack.hurtAndBreak(1, player, hand);
            if (!level.isClientSide()) {
                level.playSound(null, pos, SoundEvents.GROWING_PLANT_CROP, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction attachedTo = context.getClickedFace().getOpposite();
        BlockState adjacent = context.getLevel().getBlockState(context.getClickedPos().relative(attachedTo));
        if (attachedTo.getAxis().isHorizontal() && adjacent.is(EntropyBlocks.LUMEN_STEM)) {
            return EntropyBlocks.ATTACHED_LUMEN_STEM.defaultBlockState()
                    .setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER)
                    .setValue(AttachedLumenStemBlock.FACING, attachedTo)
                    .setValue(AttachedLumenStemBlock.PART, AttachedLumenStemBlock.AttachedStemPart.FRONT);
        }
        return super.getStateForPlacement(context);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            ticks.scheduleTick(pos, this, 1);
        }
        // Another stem segment above -> this one is part of the column now.
        if (state.is(EntropyBlocks.LUMEN_STEM) && direction == Direction.UP && neighborState.is(EntropyTags.LUMEN_STEMS)) {
            return EntropyBlocks.LUMEN_STEM_PLANT.withPropertiesOf(state);
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return canGrowInto(level.getBlockState(pos.above()));
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        level.setBlock(pos.above(), EntropyBlocks.LUMEN_STEM.defaultBlockState().setValue(WATERLOGGED,
                level.getFluidState(pos.above()).getType() == Fluids.WATER), Block.UPDATE_ALL);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextFloat() < 0.075F) {
            tryToGrowLumen(level, random, pos, state);
        }
        super.randomTick(state, level, pos, random);
    }

    private void tryToGrowLumen(LevelAccessor level, RandomSource random, BlockPos pos, BlockState state) {
        if (!state.getValue(CAN_FRUIT) || getHeight(level, pos) <= 3
                || !state.getFluidState().getType().equals(Fluids.EMPTY)) {
            return;
        }
        Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos stemPos = pos.relative(side);
        BlockPos fruitPos = stemPos.below();
        if (level.getBlockState(stemPos).isAir() && level.getBlockState(fruitPos).isAir()) {
            level.setBlock(fruitPos, EntropyBlocks.LUMEN.defaultBlockState()
                    .setValue(LumenBlock.FACING, Direction.DOWN), Block.UPDATE_ALL);
            level.setBlock(stemPos, EntropyBlocks.ATTACHED_LUMEN_STEM.defaultBlockState()
                    .setValue(AttachedLumenStemBlock.FACING, side.getOpposite())
                    .setValue(AttachedLumenStemBlock.PART, AttachedLumenStemBlock.AttachedStemPart.FRONT), Block.UPDATE_ALL);
        }
    }

    private int getHeight(LevelAccessor level, BlockPos pos) {
        int height = 1;
        BlockPos.MutableBlockPos cursor = pos.mutable().move(Direction.DOWN);
        while (level.getBlockState(cursor).is(EntropyBlocks.LUMEN_STEM_PLANT)) {
            height++;
            cursor.move(Direction.DOWN);
        }
        return height;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CAN_FRUIT);
    }
}
