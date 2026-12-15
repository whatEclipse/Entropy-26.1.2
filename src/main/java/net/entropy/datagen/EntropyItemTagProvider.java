package net.entropy.datagen;

import net.minecraft.world.item.Item;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagEntry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.entropy.registry.EntropyItems;
import net.entropy.registry.EntropyTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.ItemTags;

import java.util.concurrent.CompletableFuture;

public class EntropyItemTagProvider extends FabricTagsProvider.ItemTagsProvider {
    public EntropyItemTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        var warding = valueLookupBuilder(EntropyTags.WARDING_CANDLE_ITEMS).add(EntropyItems.WARDING_CANDLE);
        EntropyItems.COLORED_WARDING_CANDLES.values().forEach(warding::add);
        var cursed = valueLookupBuilder(EntropyTags.CURSED_CANDLE_ITEMS).add(EntropyItems.CURSED_CANDLE);
        EntropyItems.COLORED_CURSED_CANDLES.values().forEach(cursed::add);
        var cushions = valueLookupBuilder(EntropyTags.CUSHION_ITEMS);
        EntropyItems.CUSHIONS.values().forEach(cushions::add);
        valueLookupBuilder(EntropyTags.LUMEN_ITEMS).add(EntropyItems.LUMEN).add(EntropyItems.PEELED_LUMEN);

        valueLookupBuilder(ItemTags.CANDLES)
                .addOptionalTag(EntropyTags.WARDING_CANDLE_ITEMS).addOptionalTag(EntropyTags.CURSED_CANDLE_ITEMS);

        addGeneratedTags();
    }

    private static TagKey<Item> tag(String id) {
        return TagKey.create(Registries.ITEM, Identifier.parse(id));
    }

    private static TagEntry element(String id) {
        return TagEntry.element(Identifier.parse(id));
    }

    private void addGeneratedTags() {
        getOrCreateRawBuilder(tag("entropy:beheading_items"))
                .add(TagEntry.optionalTag(Identifier.parse("minecraft:axes")))
                .add(element("entropy:scythe"));

        getOrCreateRawBuilder(tag("farmersdelight:knives"))
                .add(element("entropy:cursed_cleaver"));

        getOrCreateRawBuilder(tag("enchancement:strongly_enchanted"))
                .add(element("entropy:elysium_helmet"))
                .add(element("entropy:elysium_chestplate"))
                .add(element("entropy:elysium_leggings"))
                .add(element("entropy:elysium_boots"));

        getOrCreateRawBuilder(tag("entropy:branches"))
                .add(element("entropy:crimson_branch"))
                .add(element("entropy:warped_branch"))
                .add(element("entropy:stripped_crimson_branch"))
                .add(element("entropy:stripped_warped_branch"))
                .addTag(Identifier.parse("entropy:branches_that_burn"));

        getOrCreateRawBuilder(tag("entropy:elysium_armor"))
                .add(element("entropy:elysium_helmet"))
                .add(element("entropy:elysium_chestplate"))
                .add(element("entropy:elysium_leggings"))
                .add(element("entropy:elysium_boots"));

        getOrCreateRawBuilder(tag("entropy:branches_that_burn"))
                .add(element("entropy:oak_branch"))
                .add(element("entropy:birch_branch"))
                .add(element("entropy:spruce_branch"))
                .add(element("entropy:jungle_branch"))
                .add(element("entropy:acacia_branch"))
                .add(element("entropy:dark_oak_branch"))
                .add(element("entropy:mangrove_branch"))
                .add(element("entropy:stripped_oak_branch"))
                .add(element("entropy:stripped_birch_branch"))
                .add(element("entropy:stripped_spruce_branch"))
                .add(element("entropy:stripped_jungle_branch"))
                .add(element("entropy:stripped_acacia_branch"))
                .add(element("entropy:stripped_dark_oak_branch"))
                .add(element("entropy:stripped_mangrove_branch"));

        getOrCreateRawBuilder(tag("entropy:chocolate"))
                .add(element("entropy:chocolate_egg"))
                .add(element("entropy:chiseled_chocolate_egg"))
                .add(element("entropy:chocolate_rat"))
                .add(element("entropy:chocolate_raven"))
                .add(element("entropy:chocolate_frog"))
                .add(element("entropy:chocolate_squirrel"))
                .add(element("entropy:chocolate_crewmate"));

        getOrCreateRawBuilder(tag("minecraft:enchantable/durability"))
                .add(element("entropy:scythe"))
                .add(element("entropy:atlan_trident"))
                .add(element("entropy:shark_tooth_cleaver"))
                .add(element("entropy:elysium_helmet"))
                .add(element("entropy:elysium_chestplate"))
                .add(element("entropy:elysium_leggings"))
                .add(element("entropy:elysium_boots"))
                .add(element("entropy:cursed_cleaver"));

        getOrCreateRawBuilder(tag("minecraft:enchantable/armor"))
                .add(element("entropy:elysium_helmet"))
                .add(element("entropy:elysium_chestplate"))
                .add(element("entropy:elysium_leggings"))
                .add(element("entropy:elysium_boots"));
        getOrCreateRawBuilder(tag("minecraft:enchantable/head_armor")).add(element("entropy:elysium_helmet"));
        getOrCreateRawBuilder(tag("minecraft:enchantable/chest_armor")).add(element("entropy:elysium_chestplate"));
        getOrCreateRawBuilder(tag("minecraft:enchantable/leg_armor")).add(element("entropy:elysium_leggings"));
        getOrCreateRawBuilder(tag("minecraft:enchantable/foot_armor")).add(element("entropy:elysium_boots"));

        getOrCreateRawBuilder(tag("minecraft:enchantable/swords"))
                .add(element("entropy:shark_tooth_cleaver"));

        getOrCreateRawBuilder(tag("minecraft:enchantable/trident"))
                .add(element("entropy:atlan_trident"));

        getOrCreateRawBuilder(tag("minecraft:slabs"))
                .add(element("entropy:polished_calcite_slab"))
                .add(element("entropy:calcite_brick_slab"))
                .add(element("entropy:polished_tuff_slab"))
                .add(element("entropy:tuff_brick_slab"))
                .add(element("entropy:smooth_basalt_slab"));

        getOrCreateRawBuilder(tag("minecraft:stairs"))
                .add(element("entropy:polished_calcite_stairs"))
                .add(element("entropy:calcite_brick_stairs"))
                .add(element("entropy:polished_tuff_stairs"))
                .add(element("entropy:tuff_brick_stairs"))
                .add(element("entropy:smooth_basalt_stairs"));

        getOrCreateRawBuilder(tag("minecraft:swords"))
                .add(element("entropy:shark_tooth_cleaver"));

        getOrCreateRawBuilder(tag("minecraft:axes"))
                .add(element("entropy:cursed_cleaver"));

        getOrCreateRawBuilder(tag("minecraft:trident"))
                .add(element("entropy:atlan_trident"));

        getOrCreateRawBuilder(tag("minecraft:walls"))
                .add(element("entropy:polished_calcite_wall"))
                .add(element("entropy:calcite_brick_wall"))
                .add(element("entropy:polished_tuff_wall"))
                .add(element("entropy:tuff_brick_wall"))
                .add(element("entropy:smooth_basalt_wall"))
                .add(element("entropy:quartz_wall"))
                .add(element("entropy:smooth_quartz_wall"))
                .add(element("entropy:smooth_sandstone_wall"))
                .add(element("entropy:smooth_red_sandstone_wall"))
                .add(element("entropy:polished_andesite_wall"))
                .add(element("entropy:polished_diorite_wall"))
                .add(element("entropy:polished_granite_wall"));

        getOrCreateRawBuilder(tag("entropy:repairs_elysium_armor")).add(element("entropy:elysium_ingot"));
    }

    @Override
    public String getName() {
        return "Entropy Item Tags";
    }
}