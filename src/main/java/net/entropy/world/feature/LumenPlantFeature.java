package net.entropy.world.feature;

import com.mojang.serialization.Codec;
import net.entropy.blocks.AttachedLumenStemBlock;
import net.entropy.blocks.LumenBlock;
import net.entropy.registry.EntropyBlocks;
import net.entropy.registry.EntropyTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class LumenPlantFeature extends Feature<NoneFeatureConfiguration> {
    public LumenPlantFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int height = random.nextIntBetweenInclusive(4, 8);

        if (!level.getBlockState(origin.below()).is(EntropyTags.LUMEN_STEM_PLACEABLE)) return false;

        BlockPos top = origin.above(height - 1);
        BlockPos side = top.relative(dir);
        BlockPos sideBelow = side.below();

        for (int i = 0; i < height; i++) {
            if (!level.getBlockState(origin.above(i)).isAir()) return false;
        }
        if (!level.getBlockState(side).isAir() || !level.getBlockState(sideBelow).isAir()) return false;

        for (int i = 0; i < height - 1; i++) {
            level.setBlock(origin.above(i), EntropyBlocks.LUMEN_STEM_PLANT.defaultBlockState(), 3);
        }
        BlockState front = EntropyBlocks.ATTACHED_LUMEN_STEM.defaultBlockState()
                .setValue(AttachedLumenStemBlock.FACING, dir.getOpposite())
                .setValue(AttachedLumenStemBlock.PART, AttachedLumenStemBlock.AttachedStemPart.FRONT);
        BlockState back = front.setValue(AttachedLumenStemBlock.PART, AttachedLumenStemBlock.AttachedStemPart.BACK);
        BlockState lumen = EntropyBlocks.LUMEN.defaultBlockState().setValue(LumenBlock.FACING, Direction.DOWN);

        level.setBlock(sideBelow, lumen, 3);
        level.setBlock(side, front, 3);
        level.setBlock(top, back, 3);
        return true;
    }
}
