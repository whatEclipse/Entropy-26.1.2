package net.entropy.blocks;

import com.mojang.serialization.MapCodec;
import net.entropy.particles.EntropyParticles;
import net.entropy.registry.EntropyTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;
import net.entropy.registry.EntropyPoiTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.village.poi.PoiManager;

public class EntropyCandleBlock extends AbstractCandleBlock implements SimpleWaterloggedBlock {
    public static final MapCodec<EntropyCandleBlock> CODEC = simpleCodec(EntropyCandleBlock::new);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final VoxelShape SHAPE = Block.box(6.0, 0.0, 6.0, 10.0, 14.0, 10.0);
    private static final Iterable<Vec3> PARTICLE_OFFSET = List.of(new Vec3(0.5, 1.0625, 0.5));

    public EntropyCandleBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LIT, false).setValue(WATERLOGGED, false));
    }

    @Override
    protected MapCodec<? extends AbstractCandleBlock> codec() {
        return CODEC;
    }

    @Override
    protected Iterable<Vec3> getParticleOffsets(BlockState state) {
        return PARTICLE_OFFSET;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) return;
        SimpleParticleType flame = state.is(EntropyTags.WARDING_CANDLES) ? EntropyParticles.WARDING_FLAME
                : state.is(EntropyTags.CURSED_CANDLES) ? EntropyParticles.CURSED_FLAME
                : ParticleTypes.SMALL_FLAME;
        for (Vec3 offset : getParticleOffsets(state)) {
            spawnCandleParticles(level, offset.add(pos.getX(), pos.getY(), pos.getZ()), random, flame);
        }
    }

    private static void spawnCandleParticles(Level level, Vec3 pos, RandomSource random, SimpleParticleType flame) {
        float f = random.nextFloat();
        if (f < 0.3F) {
            level.addParticle(ParticleTypes.SMOKE, pos.x, pos.y, pos.z, 0.0, 0.0, 0.0);
            if (f < 0.17F) {
                level.playLocalSound(pos.x + 0.5, pos.y + 0.5, pos.z + 0.5, SoundEvents.CANDLE_AMBIENT, SoundSource.BLOCKS,
                        1.0F + random.nextFloat(), random.nextFloat() * 0.7F + 0.3F, false);
            }
        }
        level.addParticle(flame, pos.x, pos.y, pos.z, 0.0, 0.0, 0.0);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.getAbilities().mayBuild && player.getMainHandItem().isEmpty() && state.getValue(LIT)) {
            extinguish(player, state, level, pos);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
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

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT, WATERLOGGED);
    }

    @Override
    protected boolean canBeLit(BlockState state) {
        return !state.getValue(WATERLOGGED) && super.canBeLit(state);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return Block.canSupportCenter(level, pos.below(), Direction.UP);
    }

    public static boolean isAffectedByCursedCandle(LivingEntity entity, BlockPos pos, ServerLevel level) {
        return !BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(entity.getType()).is(EntropyTags.UNAFFECTED_BY_CURSED_CANDLES)
                && isAffectedByCursedCandle(pos, level);
    }

    public static boolean isAffectedByCursedCandle(BlockPos pos, ServerLevel level) {
        return level.getPoiManager().findClosest(holder -> holder.is(EntropyPoiTypes.CURSED_CANDLE), pos, 24, PoiManager.Occupancy.ANY).isPresent();
    }

    public static boolean isAffectedByWardingCandle(BlockPos pos, ServerLevel level) {
        return level.getPoiManager().findClosest(holder -> holder.is(EntropyPoiTypes.WARDING_CANDLE), pos, 16, PoiManager.Occupancy.ANY).isPresent();
    }

    public static int getLuminance(BlockState state) {
        return 0;
    }
}