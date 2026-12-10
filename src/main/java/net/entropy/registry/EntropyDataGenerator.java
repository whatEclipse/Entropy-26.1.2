package net.entropy.registry;

import net.entropy.datagen.EntropyBlockLootProvider;
import net.entropy.datagen.EntropyAdvancementProvider;
import net.entropy.datagen.EntropyBlockTagProvider;
import net.entropy.datagen.EntropyCleaverLootProvider;
import net.entropy.datagen.EntropyEntityTagProvider;
import net.entropy.datagen.EntropyItemTagProvider;
import net.entropy.datagen.EntropyJukeboxSongs;
import net.entropy.datagen.EntropyRecipeProvider;
import net.entropy.datagen.EntropyRegistryDataProvider;
import net.entropy.datagen.EntropySoundsProvider;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;

public class EntropyDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		var pack = fabricDataGenerator.createPack();

		pack.addProvider(EntropyRegistryDataProvider::new);
		pack.addProvider(EntropySoundsProvider::new);
		pack.addProvider(EntropyBlockTagProvider::new);
		pack.addProvider(EntropyItemTagProvider::new);
		pack.addProvider(EntropyBlockLootProvider::new);
		pack.addProvider(EntropyAdvancementProvider::new);
		pack.addProvider(EntropyEntityTagProvider::new);
		pack.addProvider(EntropyCleaverLootProvider::new);
		pack.addProvider(EntropyRecipeProvider::new);
	}

	@Override
	public void buildRegistry(RegistrySetBuilder registrySetBuilder) {
		registrySetBuilder.add(Registries.JUKEBOX_SONG, EntropyJukeboxSongs::bootstrap);
		registrySetBuilder.add(Registries.DAMAGE_TYPE, EntropyDamageTypes::bootstrap);
	}
}