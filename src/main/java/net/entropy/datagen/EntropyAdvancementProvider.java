package net.entropy.datagen;

import net.entropy.Entropy;
import net.entropy.items.SpectreclesItem;
import net.entropy.registry.EntropyBlocks;
import net.entropy.registry.EntropyItems;
import net.entropy.registry.EntropyTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.criterion.BlockPredicate;
import net.minecraft.advancements.criterion.ConsumeItemTrigger;
import net.minecraft.advancements.criterion.InventoryChangeTrigger;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.advancements.criterion.ItemUsedOnLocationTrigger;
import net.minecraft.advancements.criterion.LocationPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Items;
import net.entropy.advancement.UsingSpectreclesTrigger;
import net.entropy.registry.EntropyCriteria;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.world.item.Item;
import java.util.Optional;

import java.util.function.Consumer;
import java.util.concurrent.CompletableFuture;

public class EntropyAdvancementProvider extends FabricAdvancementProvider {
    public EntropyAdvancementProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Entropy.MOD_ID, path);
    }

    private static Component text(String key) {
        return Component.translatable("advancements." + key);
    }

    @Override
    public void generateAdvancement(HolderLookup.Provider registries, Consumer<AdvancementHolder> writer) {
        var items = registries.lookupOrThrow(Registries.ITEM);
        var blocks = registries.lookupOrThrow(Registries.BLOCK);

        AdvancementHolder cleaver = Advancement.Builder.advancement()
                .parent(Identifier.withDefaultNamespace("adventure/voluntary_exile"))
                .display(EntropyItems.CURSED_CLEAVER, text("adventure.obtain_cursed_cleaver.title"),
                        text("adventure.obtain_cursed_cleaver.description"), null, AdvancementType.TASK, true, true, false)
                .addCriterion("cursed_cleaver", InventoryChangeTrigger.TriggerInstance.hasItems(EntropyItems.CURSED_CLEAVER))
                .save(writer, id("adventure/obtain_cursed_cleaver").toString());

        Advancement.Builder.advancement().parent(cleaver)
                .display(EntropyItems.CURSED_YARN, text("adventure.obtain_cursed_yarn.title"),
                        text("adventure.obtain_cursed_yarn.description"), null, AdvancementType.TASK, true, true, false)
                .addCriterion("cursed_yarn", InventoryChangeTrigger.TriggerInstance.hasItems(EntropyItems.CURSED_YARN))
                .save(writer, id("adventure/obtain_cursed_yarn").toString());

        ItemPredicate.Builder lighters = ItemPredicate.Builder.item().of(items, Items.FLINT_AND_STEEL, Items.FIRE_CHARGE);
        Advancement.Builder.advancement().parent(cleaver)
                .display(EntropyItems.WARDING_CANDLE, text("adventure.light_candle.title"),
                        text("adventure.light_candle.description"), null, AdvancementType.TASK, true, true, false)
                .addCriterion("light_cursed_candle", ItemUsedOnLocationTrigger.TriggerInstance.itemUsedOnBlock(
                        LocationPredicate.Builder.location()
                                .setBlock(BlockPredicate.Builder.block().of(blocks, EntropyTags.CURSED_CANDLES)), lighters))
                .addCriterion("light_warding_candle", ItemUsedOnLocationTrigger.TriggerInstance.itemUsedOnBlock(
                        LocationPredicate.Builder.location()
                                .setBlock(BlockPredicate.Builder.block().of(blocks, EntropyTags.WARDING_CANDLES)), lighters))
                .requirements(AdvancementRequirements.Strategy.OR)
                .save(writer, id("adventure/light_candle").toString());

        AdvancementHolder eatLumen = Advancement.Builder.advancement()
                .parent(Identifier.withDefaultNamespace("husbandry/root"))
                .display(EntropyItems.LUMEN_SLICE, text("husbandry.eat_lumen.title"),
                        text("husbandry.eat_lumen.description"), null, AdvancementType.TASK, true, true, false)
                .addCriterion("eat_lumen", ConsumeItemTrigger.TriggerInstance.usedItem(items, EntropyItems.LUMEN_SLICE))
                .save(writer, id("husbandry/eat_lumen").toString());

        Advancement.Builder.advancement().parent(eatLumen)
                .display(EntropyItems.MOTH_BOTTLE, text("husbandry.bottle_moths.title"),
                        text("husbandry.bottle_moths.description"), null, AdvancementType.TASK, true, true, false)
                .addCriterion("bottle_moths", ItemUsedOnLocationTrigger.TriggerInstance.itemUsedOnBlock(
                        LocationPredicate.Builder.location()
                                .setBlock(BlockPredicate.Builder.block().of(blocks, EntropyBlocks.PEELED_LUMEN)),
                        ItemPredicate.Builder.item().of(items, Items.GLASS_BOTTLE)))
                .save(writer, id("husbandry/bottle_moths").toString());

        Advancement.Builder.advancement().parent(eatLumen)
                .display(Items.DARK_OAK_SIGN, text("husbandry.add_hidden_text_to_sign.title"),
                        text("husbandry.add_hidden_text_to_sign.description"), null, AdvancementType.TASK, true, true, false)
                .addCriterion("add_hidden_text_to_sign", ItemUsedOnLocationTrigger.TriggerInstance.itemUsedOnBlock(
                        LocationPredicate.Builder.location()
                                .setBlock(BlockPredicate.Builder.block().of(blocks, BlockTags.SIGNS)),
                        ItemPredicate.Builder.item().of(items, EntropyItems.LUMEN_SLICE)))
                .save(writer, id("husbandry/add_hidden_text_to_sign").toString());
        AdvancementHolder emptySpec = Advancement.Builder.advancement()
                .parent(id("adventure/obtain_cursed_yarn"))
                .display(EntropyItems.SPECTRECLES, text("adventure.use_empty_spectrecles.title"),
                        text("adventure.use_empty_spectrecles.description"), null, AdvancementType.TASK, true, true, false)
                .addCriterion("no_lens", EntropyCriteria.USING_SPECTRECLES.createCriterion(
                        new UsingSpectreclesTrigger.TriggerInstance(Optional.empty(),
                                ItemPredicate.Builder.item().withCount(MinMaxBounds.Ints.exactly(0)).build())))
                .save(writer, id("adventure/use_empty_spectrecles").toString());

        var allLenses = Advancement.Builder.advancement().parent(emptySpec)
                .display(EntropyItems.SPECTRECLES,
                        text("adventure.use_all_lenses.title"), text("adventure.use_all_lenses.description"),
                        null, AdvancementType.GOAL, true, true, false);
        Item[] lenses = {EntropyItems.LENS, EntropyItems.FOREBODING_LENS, EntropyItems.BEHAVIOURAL_LENS,
                EntropyItems.TRACKING_LENS, EntropyItems.NOCTURNAL_LENS, EntropyItems.STEGANOGRAPHIC_LENS};
        String[] names = {"lens", "foreboding", "behavioural", "tracking", "nocturnal", "steganographic"};
        for (int i = 0; i < lenses.length; i++) {
            allLenses.addCriterion(names[i], EntropyCriteria.USING_SPECTRECLES.createCriterion(
                    new UsingSpectreclesTrigger.TriggerInstance(Optional.empty(),
                            ItemPredicate.Builder.item().of(items, lenses[i]).build())));
        }
        allLenses.requirements(AdvancementRequirements.Strategy.AND).save(writer, id("adventure/use_all_lenses").toString());

    }


    @Override
    public String getName() {
        return "Entropy Advancements";
    }
}