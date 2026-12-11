package net.entropy.loottable;

import net.entropy.registry.EntropyItems;
import net.fabricmc.fabric.api.loot.v3.FabricLootTableBuilder;
import net.fabricmc.fabric.api.loot.v3.LootTableSource;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.Random;

public class EntropyLootTableModifier {

    int random = java.util.concurrent.ThreadLocalRandom.current().nextInt(1, 4);

    public static void modifyLootTables(ResourceKey<LootTable> key, FabricLootTableBuilder builder, LootTableSource source, HolderLookup.Provider provider) {
        if (key.identifier().equals(Identifier.withDefaultNamespace("chests/buried_treasure"))) {
            LootPool.Builder poolBuilder = LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .when(LootItemRandomChanceCondition.randomChance(0.3F))
                    .add(LootItem.lootTableItem(EntropyItems.ATLAN_TRIDENT))
                    .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1)).build());

            builder.pool(poolBuilder.build());
        }
        if (key.identifier().equals(Identifier.withDefaultNamespace("chests/trial_chambers/reward_ominous"))) {
            builder.pool(LootPool.lootPool()
                    .setRolls(UniformGenerator.between(1.0F, 3.0F))
                    .when(LootItemRandomChanceCondition.randomChance(0.2f))
                    .add(LootItem.lootTableItem(EntropyItems.ELYSIUM_UPGRADE_SMITHING_TEMPLATE))
                    .build());
        }
        if (key.identifier().equals(Identifier.withDefaultNamespace("chests/ruined_portal"))) {
            LootPool.Builder poolBuilder = LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .when(LootItemRandomChanceCondition.randomChance(0.2F))
                    .add(LootItem.lootTableItem(EntropyItems.SCYTHE_UPGRADE_TEMPLATE))
                    .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1)).build());

            builder.pool(poolBuilder.build());
        }
    }
}
