package net.entropy.blocks;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.entropy.registry.EntropyTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Warding fire (burns on lard blocks) and cursed fire (burns on rotten lard blocks).
 * The custom burning behaviour on entities (a per-entity fire type + blot conversion) is NOT implemented yet,
 * so entities currently take normal fire damage.
 */
public class EntropyFireBlock extends BaseFireBlock {
    public static final MapCodec<EntropyFireBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            com.mojang.serialization.Codec.BOOL.fieldOf("warding").forGetter(block -> block.warding),
            propertiesCodec()
    ).apply(instance, (warding, properties) -> new EntropyFireBlock(properties, warding)));

    private final boolean warding;

    public EntropyFireBlock(Properties properties, boolean warding) {
        super(properties, 2.0F);
        this.warding = warding;
    }

    @Override
    protected MapCodec<? extends BaseFireBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        return canSurvive(state, level, pos) ? defaultBlockState() : Blocks.AIR.defaultBlockState();
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return warding ? isWardingBase(below) : isCursedBase(below);
    }

    public static boolean isWardingBase(BlockState state) {
        return state.is(EntropyTags.WARDING_FIRE_BASE_BLOCKS);
    }

    public static boolean isCursedBase(BlockState state) {
        return state.is(EntropyTags.CURSED_FIRE_BASE_BLOCKS);
    }

    @Override
    protected boolean canBurn(BlockState state) {
        return true;
    }
}
