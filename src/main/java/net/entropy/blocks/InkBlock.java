package net.entropy.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.entity.InsideBlockEffectApplier;

import java.util.List;

public class InkBlock extends FallingBlock {
    public static final MapCodec<InkBlock> CODEC = simpleCodec(InkBlock::new);
    public static final IntegerProperty LAYERS = IntegerProperty.create("layers", 1, 8);

    private static final VoxelShape[] SHAPES = new VoxelShape[9];

    static {
        for (int layers = 1; layers <= 8; layers++) {
            SHAPES[layers] = Block.box(0.0, 0.0, 0.0, 16.0, layers * 2.0, 16.0);
        }
    }

    public InkBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LAYERS, 1));
    }

    @Override
    protected MapCodec<? extends FallingBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LAYERS);
    }

    @Override
    public int getDustColor(BlockState state, BlockGetter level, BlockPos pos) {
        return 0xFF1B1B22;
    }

    @Override
    protected int getDelayAfterPlace() {
        return 4;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(LAYERS)];
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (context instanceof EntityCollisionContext entityContext && entityContext.getEntity() != null) {
            Entity entity = entityContext.getEntity();
            if (entity.getType() == EntityType.FALLING_BLOCK) {
                return getShape(state, level, pos, context);
            }
            if (isWearingLeatherBoots(entity) && !context.isDescending()
                    && context.isAbove(getShape(state, level, pos, context), pos, false)) {
                return Shapes.block();
            }
        }
        return Shapes.empty();
    }

    @Override
    protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    public static boolean isWearingLeatherBoots(Entity entity) {
        return entity instanceof LivingEntity living && living.getItemBySlot(EquipmentSlot.FEET).is(Items.LEATHER_BOOTS);
    }

    public static boolean canWalkOnInk(Entity entity, BlockPos pos, BlockState state) {
        return state.is(net.entropy.registry.EntropyBlocks.INK) && isWearingLeatherBoots(entity)
                && entity.getY() > pos.getY() + state.getValue(LAYERS) / 8.0F;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean intersects) {
        if (entity.isSpectator() || isWearingLeatherBoots(entity)) {
            return;
        }
        if (entity.getY() - pos.getY() < state.getValue(LAYERS) / 8.0F) {
            if (entity instanceof net.minecraft.world.entity.player.Player player && !level.isClientSide()) {
                net.entropy.util.InkyState.onInkCollision(player); // Befoul InkyComponent (exact trigger condition guessed)
            }
            entity.makeStuckInBlock(state, new Vec3(1.75, 0.1, 1.75));
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState existing = context.getLevel().getBlockState(context.getClickedPos());
        if (existing.is(this) && existing.getValue(LAYERS) < 8) {
            return existing.setValue(LAYERS, Math.min(8, existing.getValue(LAYERS) + 1));
        }
        return super.getStateForPlacement(context);
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        int layers = state.getValue(LAYERS);
        if (context.getItemInHand().is(asItem()) && layers < 8) {
            return !context.replacingClickedOnBlock() || context.getClickedFace() == Direction.UP;
        }
        return layers == 1;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(LAYERS) == 1) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        } else {
            tick(state, level, pos, random);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos below = pos.below();
        if (isFree(level.getBlockState(below)) && pos.getY() >= level.getMinY()) {
            FallingBlockEntity falling = FallingBlockEntity.fall(level, pos, state);
            return;
        }

        int layers = state.getValue(LAYERS);
        List<Direction> directions = Direction.Plane.HORIZONTAL.shuffledCopy(random);
        for (Direction direction : directions) {
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighbor = level.getBlockState(neighborPos);
            int neighborLayers;
            if (neighbor.is(this)) {
                neighborLayers = neighbor.getValue(LAYERS);
            } else if (isFree(neighbor)) {
                neighborLayers = 0;
            } else {
                continue;
            }
            if (layers - neighborLayers >= 2) {
                level.setBlock(pos, layers == 1 ? Blocks.AIR.defaultBlockState() : state.setValue(LAYERS, layers - 1), Block.UPDATE_ALL);
                level.setBlock(neighborPos, defaultBlockState().setValue(LAYERS, Math.min(8, neighborLayers + 1)), Block.UPDATE_ALL);
                return;
            }
        }
    }

    @Override
    public void onLand(Level level, BlockPos pos, BlockState fallingState, BlockState currentState, FallingBlockEntity entity) {
        merge(level, pos, fallingState, currentState);
    }

    public void merge(Level level, BlockPos pos, BlockState incoming, BlockState current) {
        if (!isFree(current) && !current.is(this)) {
            return;
        }
        int existing = current.is(this) ? current.getValue(LAYERS) : 0;
        int added = incoming.is(this) ? incoming.getValue(LAYERS) : 1;
        int total = existing + added;
        level.setBlock(pos, defaultBlockState().setValue(LAYERS, Math.min(8, total)), Block.UPDATE_ALL);
        int overflow = total - 8;
        if (overflow > 0) {
            BlockPos above = pos.above();
            BlockState aboveState = level.getBlockState(above);
            if (isFree(aboveState) || aboveState.is(this)) {
                int stacked = aboveState.is(this) ? aboveState.getValue(LAYERS) : 0;
                level.setBlock(above, defaultBlockState().setValue(LAYERS, Math.min(8, stacked + overflow)), Block.UPDATE_ALL);
            }
        }
    }

    public static void incrementInk(Level level, BlockPos pos) {
        InkBlock ink = (InkBlock) net.entropy.registry.EntropyBlocks.INK;
        ink.merge(level, pos, ink.defaultBlockState(), level.getBlockState(pos));
    }
}
