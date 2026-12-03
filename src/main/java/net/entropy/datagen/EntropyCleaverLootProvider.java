package net.entropy.datagen;

import net.entropy.Entropy;
import net.entropy.registry.EntropyItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.SimpleFabricLootTableSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;


public class EntropyCleaverLootProvider extends SimpleFabricLootTableSubProvider {
    public EntropyCleaverLootProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, LootContextParamSets.ENTITY);
    }

    private static ResourceKey<LootTable> key(String name) {
        return ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "entities/cursed_cleaver/" + name));
    }

    private static LootTable.Builder table(Item item, float min, float max) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(net.minecraft.world.level.storage.loot.providers.number.ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(item).apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)))));
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        output.accept(key("lard"), table(EntropyItems.LARD, 0, 2));
        output.accept(key("lard_extra"), table(EntropyItems.LARD, 2, 4));
        output.accept(key("rotten_lard"), table(EntropyItems.ROTTEN_LARD, 0, 2));
        output.accept(key("rotten_lard_extra"), table(EntropyItems.ROTTEN_LARD, 2, 4));
        output.accept(key("cursed_yarn"), table(EntropyItems.CURSED_YARN, 0, 2));
    }

    @Override
    public String getName() {
        return "Entropy Cleaver Loot";
    }
}
