package net.entropy.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.entropy.entity.SeatEntity;
import net.entropy.registry.EntropyEntities;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

/** Cushion: half fall damage, a bed-like bounce, and you can sit on it (SeatEntity). */
public class CushionBlock extends Block implements SimpleWaterloggedBlock {
    public static final MapCodec<CushionBlock> CODEC = simpleCodec(CushionBlock::new);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty OCCUPIED = BlockStateProperties.OCCUPIED;
    private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 9.0, 16.0);

    public CushionBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(WATERLOGGED, false).setValue(OCCUPIED, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        entity.causeFallDamage(fallDistance, 0.5F, level.damageSources().fall());
    }

    @Override
    public void updateEntityMovementAfterFallOn(BlockGetter level, Entity entity) {
        if (entity.isSuppressingBounce()) {
            super.updateEntityMovementAfterFallOn(level, entity);
        } else {
            Vec3 motion = entity.getDeltaMovement();
            if (motion.y < 0.0) {
                double factor = entity instanceof LivingEntity ? 1.0 : 0.8;
                entity.setDeltaMovement(motion.x, -motion.y * 0.66F * factor, motion.z);
            }
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.getMainHandItem().getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof CushionBlock) {
            return InteractionResult.PASS;
        }
        if (hit.getDirection() != Direction.DOWN) {
            if (unseat(state, level, pos, player)) {
                return InteractionResult.SUCCESS;
            }
            if (seat(state, level, pos, player)) {
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    /** Sneak-clicking an occupied cushion kicks a non-player rider off. */
    public boolean unseat(BlockState state, Level level, BlockPos pos, Player player) {
        if (player.isShiftKeyDown() && state.getValue(OCCUPIED)) {
            for (SeatEntity seat : level.getEntitiesOfClass(SeatEntity.class, new AABB(pos),
                    e -> pos.equals(e.getCushionPos()))) {
                if (seat.getFirstPassenger() instanceof Player) {
                    return false;
                }
                if (!level.isClientSide()) {
                    seat.delete();
                }
                return true;
            }
        }
        return false;
    }

    public boolean seat(BlockState state, Level level, BlockPos pos, Player player) {
        if (state.getValue(OCCUPIED) || player.isShiftKeyDown() || player.isPassenger()) {
            return false;
        }
        if (!level.isClientSide()) {
            SeatEntity seat = new SeatEntity(EntropyEntities.SEAT, level);
            seat.setPos(pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5);
            seat.setCushionPos(pos);
            level.addFreshEntity(seat);
            level.setBlock(pos, state.setValue(OCCUPIED, true), Block.UPDATE_CLIENTS);
            player.startRiding(seat);
        }
        return true;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED, OCCUPIED);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(WATERLOGGED,
                context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER);
    }
}
