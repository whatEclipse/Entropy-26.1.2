package net.entropy.blocks;

import com.mojang.serialization.MapCodec;
import net.entropy.particles.EntropyParticles;
import net.entropy.registry.EntropyBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LumenLightBlock extends DirectionalBlock implements SimpleWaterloggedBlock {
    public static final MapCodec<LumenLightBlock> CODEC = simpleCodec(LumenLightBlock::new);
    public static final int MAX_DISTANCE = 16;
    public static final IntegerProperty DISTANCE = IntegerProperty.create("distance", 1, MAX_DISTANCE);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public LumenLightBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(DISTANCE, 1).setValue(WATERLOGGED, false).setValue(FACING, Direction.UP));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextFloat() < (MAX_DISTANCE - state.getValue(DISTANCE)) / 16.0F) {
            Vec3 velocity = Vec3.atLowerCornerOf(state.getValue(FACING).getUnitVec3i())
                    .scale(random.nextDouble() * 0.035 + 0.01);
            level.addParticle(EntropyParticles.LUMEN_LIGHT_SPECK,
                    pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble(), pos.getZ() + random.nextDouble(),
                    velocity.x, velocity.y, velocity.z);
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (!canSurvive(state, level, pos) || canPlaceNewLight(state, level, getFrontPos(state, pos))) {
            ticks.scheduleTick(pos, this, 1);
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    public static boolean canPlaceNewLight(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getValue(DISTANCE) != MAX_DISTANCE && canPlaceNewLight(level, pos);
    }

    public static boolean canPlaceNewLight(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || (state.is(Blocks.WATER) && state.getFluidState().isSource());
    }

    protected BlockState getNewLightState(BlockState state, BlockPos frontPos, LevelAccessor level) {
        return defaultBlockState()
                .setValue(FACING, state.getValue(FACING))
                .setValue(WATERLOGGED, level.getFluidState(frontPos).isSourceOfType(Fluids.WATER))
                .setValue(DISTANCE, Math.min(MAX_DISTANCE, state.getValue(DISTANCE) + 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, DISTANCE, WATERLOGGED);
    }

    @Override
    protected boolean canBeReplaced(BlockState state, net.minecraft.world.item.context.BlockPlaceContext context) {
        return true;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState behind = level.getBlockState(getBehindPos(state, pos));
        if (state.getValue(DISTANCE) == 1) {
            return lumenMatchesFacing(state, behind);
        }
        return isLowerDistance(state, behind);
    }

    protected boolean isLowerDistance(BlockState state, BlockState behind) {
        return behind.is(this) && behind.getValue(DISTANCE) + 1 == state.getValue(DISTANCE) && facingStateMatches(state, behind);
    }

    protected boolean lumenMatchesFacing(BlockState state, BlockState behind) {
        return behind.is(EntropyBlocks.PEELED_LUMEN) && facingStateMatches(state, behind);
    }

    protected boolean facingStateMatches(BlockState a, BlockState b) {
        return b.hasProperty(FACING) && b.getValue(FACING) == a.getValue(FACING);
    }

    protected BlockPos getBehindPos(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite());
    }

    protected BlockPos getFrontPos(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING));
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            level.setBlock(pos, state.getValue(WATERLOGGED) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            return;
        }
        BlockPos front = getFrontPos(state, pos);
        if (canPlaceNewLight(state, level, front)) {
            level.setBlockAndUpdate(front, getNewLightState(state, front, level));
            level.scheduleTick(front, this, 1);
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return true;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

}
