package net.entropy.world;

import net.entropy.Entropy;
import net.entropy.world.feature.LumenPlantFeature;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public final class EntropyFeatures {
    public static final Feature<NoneFeatureConfiguration> LUMEN_PLANT = Registry.register(BuiltInRegistries.FEATURE,
            Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "lumen_plant"), new LumenPlantFeature(NoneFeatureConfiguration.CODEC));

    public static void initialize() {}

    private EntropyFeatures() {}
}
