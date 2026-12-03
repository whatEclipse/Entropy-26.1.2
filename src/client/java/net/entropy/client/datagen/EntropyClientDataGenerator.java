package net.entropy.client.datagen;

import net.entropy.datagen.EntropyModelProvider;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class EntropyClientDataGenerator implements DataGeneratorEntrypoint {
    @Override
    public void onInitializeDataGenerator(FabricDataGenerator dataGenerator) {
        var pack =dataGenerator.createPack();
        pack.addProvider(EntropyModelProvider::new);
    }
}
