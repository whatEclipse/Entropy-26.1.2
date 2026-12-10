package net.entropy.world;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;

public final class EntropyWorldgen {
    public static void register() {
        EntropyFeatures.initialize();
        BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.LUSH_CAVES),
                GenerationStep.Decoration.UNDERGROUND_DECORATION, EntropyPlacedFeatures.LUMEN_PLANT);
    }

    private EntropyWorldgen() {}
}
