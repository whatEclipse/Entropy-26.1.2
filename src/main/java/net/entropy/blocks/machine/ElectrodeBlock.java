package net.entropy.blocks.machine;

import com.mojang.serialization.MapCodec;
import net.entropy.blockentities.ElectrodeBlockEntity;
import net.entropy.blockentities.ElysiumMachineBlock;
import net.entropy.registry.EntropyBlockEntities;
import net.entropy.registry.EntropyTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

public class ElectrodeBlock extends ElysiumMachineBlock {
    public static final MapCodec<ElectrodeBlock> CODEC = simpleCodec(ElectrodeBlock::new);
    public static final IntegerProperty CHARGES = IntegerProperty.create("charges", 0, 4);
    public static final BooleanProperty HAS_ROD = BooleanProperty.create("has_rod");

    public ElectrodeBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(CHARGES, 0).setValue(HAS_ROD, false));
    }

    @Override
    protected MapCodec<? extends ElectrodeBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CHARGES, HAS_ROD);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null) return null;
        return state.setValue(HAS_ROD, hasRodInFront(context.getLevel(), context.getClickedPos(), state));
    }

    public static boolean hasRodInFront(Level level, BlockPos pos, BlockState state) {
        return level.getBlockState(pos.relative(state.getValue(FACING))).is(EntropyTags.LIGHTNING_RODS);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ElectrodeBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (placer != null && level.getBlockEntity(pos) instanceof ElectrodeBlockEntity electrode) {
            electrode.setOwner(placer.getUUID());
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) < state.getValue(ELYSIUM_POWER)) {
            var facing = state.getValue(FACING);
            level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    facing.getStepX() * 0.2, facing.getStepY() * 0.2, facing.getStepZ() * 0.2);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (hit.getDirection() == state.getValue(FACING)) {
            for (InteractionHand hand : InteractionHand.values()) {
                if (player.getItemInHand(hand).getItem() instanceof BlockItem blockItem
                        && blockItem.getBlock().defaultBlockState().is(EntropyTags.LIGHTNING_RODS)) {
                    return InteractionResult.PASS;
                }
            }
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (level.getBlockEntity(pos) instanceof ElectrodeBlockEntity electrode && electrode.canBeUsedBy(player)) {
            player.openMenu(electrode);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, EntropyBlockEntities.ELECTRODE, ElectrodeBlockEntity::tick);
    }
}
