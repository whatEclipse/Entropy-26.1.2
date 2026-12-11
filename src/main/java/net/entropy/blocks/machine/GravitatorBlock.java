package net.entropy.blocks.machine;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.entropy.blockentities.ElysiumMachineBlock;
import net.entropy.blockentities.GravitatorBlockEntity;
import net.entropy.registry.EntropyBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public class GravitatorBlock extends ElysiumMachineBlock {
    public static final MapCodec<GravitatorBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            propertiesCodec(), Codec.BOOL.fieldOf("is_outwards").forGetter(b -> b.isOutwards)
    ).apply(i, GravitatorBlock::new));

    private static final VoxelShape X_SHAPE = makeShape(Direction.Axis.X);
    private static final VoxelShape Y_SHAPE = makeShape(Direction.Axis.Y);
    private static final VoxelShape Z_SHAPE = makeShape(Direction.Axis.Z);

    public final boolean isOutwards;

    public GravitatorBlock(Properties properties, boolean isOutwards) {
        super(properties);
        this.isOutwards = isOutwards;
    }

    private static VoxelShape makeShape(Direction.Axis axis) {
        return Shapes.or(makeBox(0, 16, 0, 4, axis), makeBox(2, 14, 3, 13, axis), makeBox(0, 16, 12, 16, axis));
    }

    private static VoxelShape makeBox(int mins, int maxs, int axisMin, int axisMax, Direction.Axis axis) {
        return switch (axis) {
            case X -> box(axisMin, mins, mins, axisMax, maxs, maxs);
            case Y -> box(mins, axisMin, mins, maxs, axisMax, maxs);
            case Z -> box(mins, mins, axisMin, maxs, maxs, axisMax);
        };
    }

    @Override
    protected MapCodec<? extends GravitatorBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING).getAxis()) {
            case X -> X_SHAPE;
            case Y -> Y_SHAPE;
            case Z -> Z_SHAPE;
        };
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GravitatorBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, EntropyBlockEntities.GRAVITATOR,
                (l, p, s, be) -> GravitatorBlockEntity.tick(l, p, s, be, isOutwards));
    }
}
