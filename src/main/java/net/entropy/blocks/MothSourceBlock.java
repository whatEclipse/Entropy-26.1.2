package net.entropy.blocks;

import com.mojang.serialization.MapCodec;
import net.entropy.particles.EntropyParticles;
import net.entropy.registry.EntropyItems;
import net.entropy.sounds.EntropySounds;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Invisible, unbreakable block created by moth bottles / lumens. Only exists to emit moth particles. */
public class MothSourceBlock extends Block {
    public static final MapCodec<MothSourceBlock> CODEC = simpleCodec(MothSourceBlock::new);

    /** Set when the source was placed while sneaking: it then only emits regular moths, never lunar ones. */
    public static final BooleanProperty REGULAR_ONLY = BooleanProperty.create("regular_only");

    public MothSourceBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(REGULAR_ONLY, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(REGULAR_ONLY);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(REGULAR_ONLY, context.isSecondaryUseActive());
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        spawnMothParticles(level, pos, Vec3.atBottomCenterOf(pos).add(0.0, 0.9, 0.0), random, true, state.getValue(REGULAR_ONLY));
    }

    public static void spawnMothParticles(Level level, BlockPos pos, Vec3 at, RandomSource random, boolean fromSource) {
        spawnMothParticles(level, pos, at, random, fromSource, false);
    }

    public static void spawnMothParticles(Level level, BlockPos pos, Vec3 at, RandomSource random, boolean fromSource, boolean regularOnly) {
        double chance = fromSource ? 0.2 : 0.1;
        if (random.nextFloat() < chance && isDarkEnoughForMoths(level, pos)) {
            var type = (!regularOnly && isNight(level) && random.nextFloat() < 0.75F) ? EntropyParticles.LUNAR_MOTH : EntropyParticles.MOTH;
            level.addParticle(type, at.x, at.y, at.z, 0.0, 0.0, 0.0);
        }
    }

    /** TODO(26.1): verify. Uses the sky darkness instead of a sky-angle check (26.1 moved day time to clocks). */
    public static boolean isNight(Level level) {
        return level.isDarkOutside();
    }

    public static boolean isDarkEnoughForMoths(Level level, BlockPos pos) {
        return isNight(level) || level.getBrightness(LightLayer.BLOCK, pos) == 0;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.GLASS_BOTTLE)) {
            if (!level.isClientSide()) {
                give(player, stack, new ItemStack(EntropyItems.MOTH_BOTTLE));
                level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                level.playSound(null, pos, EntropySounds.MOTH_BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    /** Consumes one of {@code held} (unless creative) and hands {@code result} to the player. */
    static void give(Player player, ItemStack held, ItemStack result) {
        if (!player.getAbilities().instabuild) {
            held.shrink(1);
            if (!player.getInventory().add(result)) {
                player.drop(result, false);
            }
        }
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return !context.getItemInHand().is(EntropyItems.MOTH_BOTTLE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (context.isHoldingItem(Items.GLASS_BOTTLE) || context.isHoldingItem(EntropyItems.MOTH_BOTTLE)) {
            return Shapes.block();
        }
        return Shapes.empty();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return true;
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
