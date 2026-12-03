package net.entropy.blocks;

import com.mojang.serialization.MapCodec;
import net.entropy.registry.EntropyBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Sideways stem branch that holds a lumen. FRONT is the part touching the main stem, BACK the part above the fruit. */
public class AttachedLumenStemBlock extends LumenStemPlantBlock {
    public static final MapCodec<AttachedLumenStemBlock> CODEC = simpleCodec(AttachedLumenStemBlock::new);
    public static final EnumProperty<AttachedStemPart> PART = EnumProperty.create("part", AttachedStemPart.class);
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    private static final VoxelShape NORTH_SHAPE = Block.box(2, 0, 0, 14, 10, 14);
    private static final VoxelShape EAST_SHAPE = Block.box(2, 0, 2, 16, 10, 14);
    private static final VoxelShape SOUTH_SHAPE = Block.box(2, 0, 2, 14, 10, 16);
    private static final VoxelShape WEST_SHAPE = Block.box(0, 0, 2, 14, 10, 14);

    public AttachedLumenStemBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(PART, AttachedStemPart.FRONT));
    }

    @Override
    protected MapCodec<? extends LumenStemPlantBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return super.canSurvive(state, level, pos) || below.is(EntropyBlocks.LUMEN) || below.is(EntropyBlocks.PEELED_LUMEN);
    }

    /** TODO: orphaned parts are not converted back into stems/falling blocks yet; simplified to the vanilla-style survival check. */
    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, PART);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (state.getValue(PART) == AttachedStemPart.FRONT) {
            return switch (state.getValue(FACING).getOpposite()) {
                case EAST -> EAST_SHAPE;
                case SOUTH -> SOUTH_SHAPE;
                case WEST -> WEST_SHAPE;
                default -> NORTH_SHAPE;
            };
        }
        return super.getShape(state, level, pos, context);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return false;
    }

    public enum AttachedStemPart implements StringRepresentable {
        FRONT("front"),
        BACK("back");

        private final String name;

        AttachedStemPart(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
