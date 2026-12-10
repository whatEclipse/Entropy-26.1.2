package net.entropy.world;

import net.entropy.Entropy;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public final class EntropyConfiguredFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> LUMEN_PLANT = ResourceKey.create(Registries.CONFIGURED_FEATURE,
            Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "lumen_plant"));

    public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        context.register(LUMEN_PLANT, new ConfiguredFeature<>(EntropyFeatures.LUMEN_PLANT, NoneFeatureConfiguration.INSTANCE));
    }

    private EntropyConfiguredFeatures() {}
}
