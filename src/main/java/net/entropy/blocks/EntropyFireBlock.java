package net.entropy.blocks;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.entropy.attachment.FireType;
import net.entropy.registry.EntropyAttachments;
import net.entropy.registry.EntropyDamageTypes;
import net.entropy.registry.EntropyTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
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
 * Entities inside get the matching fire type attachment (see EntityMixin) and are ignited/hurt.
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

    // SIGNATURE GUESS (26.1): BlockBehaviour#entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)
    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                                InsideBlockEffectApplier applier, boolean intersects) {
        if (!(level instanceof ServerLevel server)) return;
        {
            entity.setAttached(EntropyAttachments.FIRE_TYPE, warding ? FireType.WARDING : FireType.CURSED);
            entity.igniteForSeconds(8.0F);
            entity.hurtServer(server, EntropyDamageTypes.source(level, warding ? EntropyDamageTypes.WARDING_FIRE : EntropyDamageTypes.CURSED_FIRE), 2.0F);
        }
    }
}
