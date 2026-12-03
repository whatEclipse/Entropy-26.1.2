package net.entropy.blocks;

import com.mojang.serialization.MapCodec;
import net.entropy.registry.EntropyBlocks;
import net.entropy.registry.EntropyItems;
import net.entropy.sounds.EntropySounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import net.minecraft.world.phys.Vec3;

/** Sheared lumen: shines a trail of lumen light blocks out of its open face and can be stocked with moths. */
public class PeeledLumenBlock extends LumenBlock {
    public static final MapCodec<PeeledLumenBlock> CODEC = simpleCodec(PeeledLumenBlock::new);
    public static final BooleanProperty HAS_MOTHS = BooleanProperty.create("has_moths");

    public PeeledLumenBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(HAS_MOTHS, false));
    }

    @Override
    protected MapCodec<? extends LumenBlock> codec() {
        return CODEC;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        BlockPos front = pos.relative(state.getValue(FACING));
        if (MothSourceBlock.isDarkEnoughForMoths(level, front)) {
            if (state.getValue(HAS_MOTHS) && stack.is(Items.GLASS_BOTTLE)) {
                if (!level.isClientSide()) {
                    MothSourceBlock.give(player, stack, new ItemStack(EntropyItems.MOTH_BOTTLE));
                    level.playSound(null, pos, EntropySounds.MOTH_BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                    level.setBlockAndUpdate(pos, state.setValue(HAS_MOTHS, false));
                }
                return InteractionResult.SUCCESS;
            }
            if (!state.getValue(HAS_MOTHS) && stack.is(EntropyItems.MOTH_BOTTLE)) {
                if (!level.isClientSide()) {
                    MothSourceBlock.give(player, stack, new ItemStack(Items.GLASS_BOTTLE));
                    level.playSound(null, pos, EntropySounds.MOTH_BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                    level.setBlockAndUpdate(pos, state.setValue(HAS_MOTHS, true));
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        Direction facing = state.getValue(FACING);
        BlockPos front = pos.relative(facing);
        if (state.getValue(HAS_MOTHS) && !level.getBlockState(front).isSolidRender() && level.getFluidState(front).isEmpty()) {
            Vec3 at = Vec3.atCenterOf(pos).add(facing.getStepX() * 0.6, facing.getStepY() * 0.6, facing.getStepZ() * 0.6);
            MothSourceBlock.spawnMothParticles(level, front, at, random, false);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HAS_MOTHS);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        level.scheduleTick(pos, this, 1);
    }

    /** Places the first lumen light in front of the open face (or marks a blocked face with a max-distance light). */
    protected void tryPlacingLights(BlockState state, LevelAccessor level, BlockPos pos) {
        BlockPos front = pos.relative(state.getValue(FACING));
        if (LumenLightBlock.canPlaceNewLight(level, front)) {
            level.setBlock(front, EntropyBlocks.LUMEN_LIGHT.defaultBlockState()
                    .setValue(LumenLightBlock.FACING, state.getValue(FACING))
                    .setValue(LumenLightBlock.DISTANCE, 1)
                    .setValue(LumenLightBlock.WATERLOGGED, level.getFluidState(front).isSourceOfType(Fluids.WATER)), Block.UPDATE_CLIENTS);
            level.scheduleTick(front, EntropyBlocks.LUMEN_LIGHT, 1);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        tryPlacingLights(state, level, pos);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        tryPlacingLights(state, level, pos);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (direction == state.getValue(FACING)) {
            ticks.scheduleTick(pos, this, 1);
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }
}
