package net.entropy.blockentities;

import net.entropy.blocks.machine.BeaconPowered;
import net.entropy.registry.EntropyBlockExtras;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.Blocks;

public abstract class ElysiumMachineBlock extends BaseEntityBlock {
    public static final IntegerProperty ELYSIUM_POWER = IntegerProperty.create("elysium_power", 0, 4);
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;

    protected ElysiumMachineBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ELYSIUM_POWER, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ELYSIUM_POWER);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
        return state.setValue(ELYSIUM_POWER, lampPower(context.getLevel(), context.getClickedPos(), state));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    public boolean isReceivingSide(BlockState state, Direction side) {
        return side == state.getValue(FACING).getOpposite();
    }

    public int lampPower(Level level, BlockPos pos, BlockState state) {
        int best = 0;
        for (Direction d : Direction.values()) {
            if (!isReceivingSide(state, d)) continue;
            BlockState neighbour = level.getBlockState(pos.relative(d));
            if (neighbour.hasProperty(BlockStateProperties.LIT) && !neighbour.getValue(BlockStateProperties.LIT)) continue;
            best = Math.max(best, EntropyBlockExtras.lampPower(neighbour.getBlock()));
        }
        return best;
    }

    public static int beaconPower(Level level, BlockPos pos, BlockState state) {
        if (state.getValue(FACING) != Direction.UP) return 0;
        BlockPos.MutableBlockPos cursor = pos.mutable();
        for (int i = 0; i < 64; i++) {
            cursor.move(Direction.DOWN);
            if (level.isOutsideBuildHeight(cursor)) return 0;
            if (level.getBlockEntity(cursor) instanceof BeaconBlockEntity beacon) {
                return beacon.getBeamSections().isEmpty() ? 0 : 4;
            }
            BlockState s = level.getBlockState(cursor);
            if (s.canOcclude() && !s.is(Blocks.BEDROCK)) return 0;
        }
        return 0;
    }

    public static BlockState refreshPower(Level level, BlockPos pos, BlockState state, BeaconPowered be) {
        if (level.isClientSide() || !(state.getBlock() instanceof ElysiumMachineBlock machine)) return state;
        if (level.getGameTime() % 10 == 0) {
            be.setBeaconPower(beaconPower(level, pos, state));
        }
        int power = Math.max(be.getBeaconPower(), machine.lampPower(level, pos, state));
        if (power != state.getValue(ELYSIUM_POWER)) {
            state = state.setValue(ELYSIUM_POWER, power);
            level.setBlock(pos, state, Block.UPDATE_ALL);
        }
        return state;
    }
}
