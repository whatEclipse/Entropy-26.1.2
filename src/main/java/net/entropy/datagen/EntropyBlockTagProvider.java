package net.entropy.datagen;

import net.minecraft.world.level.block.Block;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagEntry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.entropy.registry.EntropyBlocks;
import net.entropy.registry.EntropyTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;

import java.util.concurrent.CompletableFuture;

public class EntropyBlockTagProvider extends FabricTagsProvider.BlockTagsProvider {
    public EntropyBlockTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        var warding = valueLookupBuilder(EntropyTags.WARDING_CANDLES).add(EntropyBlocks.WARDING_CANDLE);
        EntropyBlocks.COLORED_WARDING_CANDLES.values().forEach(warding::add);
        var cursed = valueLookupBuilder(EntropyTags.CURSED_CANDLES).add(EntropyBlocks.CURSED_CANDLE);
        EntropyBlocks.COLORED_CURSED_CANDLES.values().forEach(cursed::add);
        var cushions = valueLookupBuilder(EntropyTags.CUSHIONS);
        EntropyBlocks.CUSHIONS.values().forEach(cushions::add);

        valueLookupBuilder(EntropyTags.LUMENS).add(EntropyBlocks.LUMEN).add(EntropyBlocks.PEELED_LUMEN);
        valueLookupBuilder(EntropyTags.LUMEN_STEMS)
                .add(EntropyBlocks.LUMEN_STEM).add(EntropyBlocks.LUMEN_STEM_PLANT).add(EntropyBlocks.ATTACHED_LUMEN_STEM);
        valueLookupBuilder(EntropyTags.LUMEN_STEM_PLACEABLE)
                .addOptionalTag(BlockTags.DIRT).addOptionalTag(BlockTags.SAND)
                .add(Blocks.FARMLAND).add(Blocks.CLAY).add(Blocks.GRAVEL);
        valueLookupBuilder(EntropyTags.WARDING_FIRE_BASE_BLOCKS).add(EntropyBlocks.LARD_BLOCK);
        valueLookupBuilder(EntropyTags.CURSED_FIRE_BASE_BLOCKS).add(EntropyBlocks.ROTTEN_LARD_BLOCK);

        valueLookupBuilder(BlockTags.CANDLES).addOptionalTag(EntropyTags.WARDING_CANDLES).addOptionalTag(EntropyTags.CURSED_CANDLES);
        valueLookupBuilder(BlockTags.FIRE).add(EntropyBlocks.WARDING_FIRE).add(EntropyBlocks.CURSED_FIRE);
        valueLookupBuilder(BlockTags.CLIMBABLE).add(EntropyBlocks.LUMEN_STEM_PLANT);
        valueLookupBuilder(BlockTags.MINEABLE_WITH_AXE).addOptionalTag(EntropyTags.LUMENS).addOptionalTag(EntropyTags.CUSHIONS);
        valueLookupBuilder(BlockTags.MINEABLE_WITH_PICKAXE).add(EntropyBlocks.COFFER);
        valueLookupBuilder(BlockTags.MINEABLE_WITH_HOE).add(EntropyBlocks.LARD_BLOCK).add(EntropyBlocks.ROTTEN_LARD_BLOCK);

        addGeneratedTags();
    }

    private static TagKey<Block> tag(String id) {
        return TagKey.create(Registries.BLOCK, Identifier.parse(id));
    }

    private static TagEntry element(String id) {
        return TagEntry.element(Identifier.parse(id));
    }

    private void addGeneratedTags() {
        getOrCreateRawBuilder(tag("entropy:branches"))
                .add(element("entropy:crimson_branch"))
                .add(element("entropy:warped_branch"))
                .add(element("entropy:stripped_crimson_branch"))
                .add(element("entropy:stripped_warped_branch"))
                .addTag(Identifier.parse("entropy:branches_that_burn"));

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

        getOrCreateRawBuilder(tag("entropy:mugs"))
                .add(element("entropy:mug"))
                .add(element("entropy:lava_mug"))
                .add(element("entropy:milk_mug"))
                .add(element("entropy:potion_mug"))
                .add(element("entropy:pilk_mug"))
                .add(element("entropy:powder_snow_mug"))
                .add(element("entropy:honey_mug"));

        getOrCreateRawBuilder(tag("entropy:lightning_rods"))
                .add(element("minecraft:lightning_rod"))
                .add(element("minecraft:waxed_lightning_rod"));

        getOrCreateRawBuilder(tag("minecraft:climbable"))
                .add(element("entropy:iron_scaffolding"));

        getOrCreateRawBuilder(tag("minecraft:doors"))
                .add(element("entropy:cast_iron_door"))
                .add(element("entropy:cast_iron_porthole_door"));

        getOrCreateRawBuilder(tag("minecraft:lanterns"))
                .add(element("entropy:cast_iron_lantern"));

        getOrCreateRawBuilder(tag("minecraft:mangrove_roots_can_grow_through"))
                .add(element("entropy:moss_layer"));

        getOrCreateRawBuilder(tag("minecraft:mineable/axe"))
                .add(element("entropy:crimson_branch"))
                .add(element("entropy:warped_branch"))
                .add(element("entropy:stripped_crimson_branch"))
                .add(element("entropy:stripped_warped_branch"))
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
                .add(element("entropy:stripped_mangrove_branch"))
                .add(element("entropy:giant_acorn_block"));

        getOrCreateRawBuilder(tag("minecraft:mineable/mangrove_logs_can_grow_through"))
                .add(element("entropy:moss_layer"));

        getOrCreateRawBuilder(tag("minecraft:mineable/pickaxe"))
                .add(element("entropy:cast_iron_sheet"))
                .add(element("entropy:cast_iron_sheet_slab"))
                .add(element("entropy:cast_iron_sheet_stairs"))
                .add(element("entropy:cast_iron_sheet_wall"))
                .add(element("entropy:cast_iron_crate"))
                .add(element("entropy:cast_iron_grate"))
                .add(element("entropy:cast_iron_grate_stairs"))
                .add(element("entropy:cast_iron_lantern"))
                .add(element("entropy:cast_iron_door"))
                .add(element("entropy:cast_iron_porthole_door"))
                .add(element("entropy:cast_iron_hull"))
                .add(element("entropy:verdigris_hull"))
                .add(element("entropy:cast_iron_support_beam"))
                .add(element("entropy:amethyst_bricks"))
                .add(element("entropy:amethyst_brick_slab"))
                .add(element("entropy:amethyst_brick_stairs"))
                .add(element("entropy:amethyst_brick_wall"))
                .add(element("entropy:amethyst_pillar"))
                .add(element("entropy:chiseled_amethyst"))
                .add(element("entropy:steel_bar"))
                .add(element("entropy:brazier"))
                .add(element("entropy:soul_brazier"))
                .add(element("entropy:polished_calcite"))
                .add(element("entropy:polished_calcite_stairs"))
                .add(element("entropy:polished_calcite_slab"))
                .add(element("entropy:calcite_bricks"))
                .add(element("entropy:calcite_brick_stairs"))
                .add(element("entropy:calcite_brick_slab"))
                .add(element("entropy:polished_tuff"))
                .add(element("entropy:polished_tuff_stairs"))
                .add(element("entropy:polished_tuff_slab"))
                .add(element("entropy:tuff_bricks"))
                .add(element("entropy:tuff_brick_stairs"))
                .add(element("entropy:tuff_brick_slab"))
                .add(element("entropy:smooth_basalt_stairs"))
                .add(element("entropy:smooth_basalt_slab"))
                .add(element("entropy:iron_scaffolding"))
                .add(element("entropy:aquarium_glass"))
                .add(element("entropy:equivalence_detector"))
                .add(element("entropy:elysium_block"))
                .add(element("entropy:gravitator"))
                .add(element("entropy:repulsor"))
                .add(element("entropy:electrode"))
                .add(element("entropy:dim_selflit_redstone_lamp"))
                .add(element("entropy:selflit_redstone_lamp"))
                .add(element("entropy:brilliant_selflit_redstone_lamp"));

        getOrCreateRawBuilder(tag("minecraft:needs_stone_tool"))
                .add(element("entropy:cast_iron_sheet"))
                .add(element("entropy:cast_iron_sheet_slab"))
                .add(element("entropy:cast_iron_sheet_stairs"))
                .add(element("entropy:cast_iron_sheet_wall"))
                .add(element("entropy:cast_iron_crate"))
                .add(element("entropy:cast_iron_grate"))
                .add(element("entropy:cast_iron_grate_stairs"))
                .add(element("entropy:cast_iron_lantern"))
                .add(element("entropy:cast_iron_door"))
                .add(element("entropy:cast_iron_porthole_door"))
                .add(element("entropy:cast_iron_hull"))
                .add(element("entropy:verdigris_hull"))
                .add(element("entropy:cast_iron_support_beam"));

        getOrCreateRawBuilder(tag("minecraft:slabs"))
                .add(element("entropy:cast_iron_sheet_slab"))
                .add(element("entropy:polished_calcite_slab"))
                .add(element("entropy:calcite_brick_slab"))
                .add(element("entropy:polished_tuff_slab"))
                .add(element("entropy:tuff_brick_slab"))
                .add(element("entropy:smooth_basalt_slab"));

        getOrCreateRawBuilder(tag("minecraft:stairs"))
                .add(element("entropy:cast_iron_sheet_stairs"))
                .add(element("entropy:cast_iron_grate_stairs"))
                .add(element("entropy:polished_calcite_stairs"))
                .add(element("entropy:calcite_brick_stairs"))
                .add(element("entropy:polished_tuff_stairs"))
                .add(element("entropy:tuff_brick_stairs"))
                .add(element("entropy:smooth_basalt_stairs"));

        getOrCreateRawBuilder(tag("minecraft:trapdoors"))
                .add(element("entropy:cast_iron_grate"));

        getOrCreateRawBuilder(tag("minecraft:walls"))
                .add(element("entropy:amethyst_brick_wall"))
                .add(element("entropy:cast_iron_sheet_wall"))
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
    }

    @Override
    public String getName() {
        return "Entropy Block Tags";
    }
}