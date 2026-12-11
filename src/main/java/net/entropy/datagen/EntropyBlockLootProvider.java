package net.entropy.datagen;

import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Item;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.entropy.blocks.BookStackBlock;
import net.entropy.registry.EntropyBlocks;
import net.entropy.registry.EntropyItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.LimitCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraft.advancements.criterion.StatePropertiesPredicate;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.IntRange;

import java.util.concurrent.CompletableFuture;

public class EntropyBlockLootProvider extends FabricBlockLootSubProvider {
    public EntropyBlockLootProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    private static boolean hasValidItem(Item item) {
        return item != null && item != Items.AIR;
    }

    private static boolean hasValidBlock(Block block) {
        return block != null && block != Blocks.AIR;
    }

    private void safeDropSelf(Block block) {
        if (hasValidBlock(block) && hasValidItem(block.asItem())) {
            dropSelf(block);
        }
    }

    private void safeAdd(Block block, LootTable.Builder builder) {
        if (hasValidBlock(block) && builder != null) {
            add(block, builder);
        }
    }

    @Override
    public void generate() {
        EntropyBlocks.COLORED_WARDING_CANDLES.values().forEach(this::safeDropSelf);
        EntropyBlocks.COLORED_CURSED_CANDLES.values().forEach(this::safeDropSelf);
        EntropyBlocks.CUSHIONS.values().forEach(this::safeDropSelf);
        safeDropSelf(EntropyBlocks.WARDING_CANDLE);
        safeDropSelf(EntropyBlocks.CURSED_CANDLE);
        safeDropSelf(EntropyBlocks.LARD_BLOCK);
        safeDropSelf(EntropyBlocks.ROTTEN_LARD_BLOCK);
        safeDropSelf(EntropyBlocks.LUMEN);
        for (var head : new Block[]{EntropyBlocks.DROWNED_HEAD, EntropyBlocks.HUSK_HEAD,
                EntropyBlocks.STRAY_SKULL, EntropyBlocks.ZOMBIFIED_PIGLIN_HEAD, EntropyBlocks.ZOMBIE_VILLAGER_HEAD,
                EntropyBlocks.WARDEN_HEAD, EntropyBlocks.HOGLIN_WALL_HEAD, EntropyBlocks.ZOGLIN_WALL_HEAD}) {
            safeDropSelf(head);
        }
        if (hasValidBlock(EntropyBlocks.COFFER)) {
            add(EntropyBlocks.COFFER, createNameableBlockEntityTable(EntropyBlocks.COFFER));
        }

        if (hasValidBlock(EntropyBlocks.LUMEN_STEM) && hasValidItem(EntropyItems.LUMEN_STEM)) {
            add(EntropyBlocks.LUMEN_STEM, createSingleItemTable(EntropyItems.LUMEN_STEM));
        }
        if (hasValidBlock(EntropyBlocks.LUMEN_STEM_PLANT) && hasValidItem(EntropyItems.LUMEN_STEM)) {
            add(EntropyBlocks.LUMEN_STEM_PLANT, createSingleItemTable(EntropyItems.LUMEN_STEM));
        }
        if (hasValidBlock(EntropyBlocks.ATTACHED_LUMEN_STEM) && hasValidItem(EntropyItems.LUMEN_STEM)) {
            add(EntropyBlocks.ATTACHED_LUMEN_STEM, createSingleItemTable(EntropyItems.LUMEN_STEM));
        }

        if (hasValidBlock(EntropyBlocks.PEELED_LUMEN) && hasValidItem(EntropyItems.LUMEN_SLICE)) {
            add(EntropyBlocks.PEELED_LUMEN, createSilkTouchDispatchTable(EntropyBlocks.PEELED_LUMEN,
                    applyExplosionDecay(EntropyBlocks.PEELED_LUMEN, LootItem.lootTableItem(EntropyItems.LUMEN_SLICE)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(3.0F, 7.0F)))
                            .apply(ApplyBonusCount.addUniformBonusCount(
                                    registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE)))
                            .apply(LimitCount.limitCount(IntRange.lowerBound(9))))));
        }

        if (hasValidBlock(EntropyBlocks.BOOK_STACK)) {
            var books = LootItem.lootTableItem(Items.BOOK);
            for (int count = 2; count <= 4; count++) {
                books.apply(SetItemCountFunction.setCount(net.minecraft.world.level.storage.loot.providers.number.ConstantValue.exactly(count))
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(EntropyBlocks.BOOK_STACK)
                                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(BookStackBlock.BOOKS, count))));
            }
            add(EntropyBlocks.BOOK_STACK, LootTable.lootTable().withPool(
                    applyExplosionDecay(EntropyBlocks.BOOK_STACK, LootPool.lootPool().add(books))));
        }

        if (hasValidBlock(EntropyBlocks.WARDING_FIRE)) {
            add(EntropyBlocks.WARDING_FIRE, LootTable.lootTable());
        }
        if (hasValidBlock(EntropyBlocks.CURSED_FIRE)) {
            add(EntropyBlocks.CURSED_FIRE, LootTable.lootTable());
        }

        generateExtra();
    }

    private static Block block(String name) {
        Identifier id = Identifier.fromNamespaceAndPath("entropy", name);
        Block found = BuiltInRegistries.BLOCK.getOptional(id).orElse(null);
        return hasValidBlock(found) ? found : null;
    }

    private static Item item(String name) {
        Identifier id = Identifier.fromNamespaceAndPath("entropy", name);
        Item found = BuiltInRegistries.ITEM.getOptional(id).orElse(null);
        return hasValidItem(found) ? found : null;
    }

    @SuppressWarnings("unchecked")
    private void generateExtra() {
        String[] self = new String[]{
                "acacia_branch",
                "amethyst_brick_slab",
                "amethyst_brick_stairs",
                "amethyst_brick_wall",
                "amethyst_bricks",
                "amethyst_pillar",
                "aquarium_glass",
                "birch_branch",
                "brazier",
                "calcite_brick_stairs",
                "calcite_brick_wall",
                "calcite_bricks",
                "calcite_stairs",
                "calcite_wall",
                "cast_iron_crate",
                "cast_iron_grate",
                "cast_iron_grate_stairs",
                "cast_iron_hull",
                "cast_iron_lantern",
                "cast_iron_sheet",
                "cast_iron_sheet_stairs",
                "cast_iron_sheet_wall",
                "cast_iron_support_beam",
                "chiseled_amethyst",
                "chiseled_chocolate_egg",
                "chocolate_crewmate",
                "chocolate_egg",
                "chocolate_frog",
                "chocolate_rat",
                "chocolate_raven",
                "chocolate_squirrel",
                "crimson_branch",
                "dark_oak_branch",
                "display_case",
                "equivalence_detector",
                "iron_scaffolding",
                "jungle_branch",
                "mangrove_branch",
                "moss_layer",
                "mug",
                "oak_branch",
                "polished_andesite_wall",
                "polished_calcite",
                "polished_calcite_stairs",
                "polished_calcite_wall",
                "polished_diorite_wall",
                "polished_granite_wall",
                "polished_tuff",
                "polished_tuff_stairs",
                "polished_tuff_wall",
                "quartz_wall",
                "rat_maid_plushie",
                "smooth_basalt_stairs",
                "smooth_basalt_wall",
                "smooth_quartz_wall",
                "smooth_red_sandstone_wall",
                "smooth_sandstone_wall",
                "snow_layer",
                "soul_brazier",
                "spruce_branch",
                "steel_bar",
                "stripped_acacia_branch",
                "stripped_birch_branch",
                "stripped_crimson_branch",
                "stripped_dark_oak_branch",
                "stripped_jungle_branch",
                "stripped_mangrove_branch",
                "stripped_oak_branch",
                "stripped_spruce_branch",
                "stripped_warped_branch",
                "tuff_brick_stairs",
                "tuff_brick_wall",
                "tuff_bricks",
                "tuff_stairs",
                "tuff_wall",
                "verdigris_hull",
                "warped_branch",
                "brilliant_selflit_redstone_lamp",
                "dim_selflit_redstone_lamp",
                "electrode",
                "elysium_block",
                "gravitator",
                "repulsor",
                "selflit_redstone_lamp"};
        for (String name : self) {
            safeDropSelf(block(name));
        }

        String[] mugs = new String[]{
                "honey_mug",
                "lava_mug",
                "milk_mug",
                "pilk_mug",
                "potion_mug",
                "powder_snow_mug"};
        Item mugItem = item("mug");
        if (hasValidItem(mugItem)) {
            for (String name : mugs) {
                Block b = block(name);
                if (hasValidBlock(b)) {
                    dropOther(b, mugItem);
                }
            }
        }

        String[] slabs = new String[]{
                "calcite_brick_slab",
                "calcite_slab",
                "cast_iron_sheet_slab",
                "polished_calcite_slab",
                "polished_tuff_slab",
                "smooth_basalt_slab",
                "tuff_brick_slab",
                "tuff_slab"};
        for (String name : slabs) {
            Block b = block(name);
            if (hasValidBlock(b) && hasValidItem(b.asItem())) {
                safeAdd(b, createSlabItemTable(b));
            }
        }

        String[] doors = new String[]{
                "cast_iron_door",
                "cast_iron_porthole_door"};
        for (String name : doors) {
            Block b = block(name);
            if (hasValidBlock(b) && hasValidItem(b.asItem())) {
                safeAdd(b, createDoorTable(b));
            }
        }

        Block acornBlock = block("giant_acorn_block");
        Item acornItem = item("acorn");
        if (hasValidBlock(acornBlock) && hasValidItem(acornItem)) {
            add(acornBlock, createSilkTouchDispatchTable(acornBlock,
                    applyExplosionDecay(acornBlock, LootItem.lootTableItem(acornItem)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(9.0F, 16.0F)))
                            .apply(ApplyBonusCount.addBonusBinomialDistributionCount(
                                    registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE), 0.5714286F, 3)))));
        }

        Block stickshift = block("stickshift");
        if (hasValidBlock(stickshift) && hasValidItem(stickshift.asItem())) {
            Property<Boolean> badToTheBone = (Property<Boolean>) stickshift.getStateDefinition().getProperty("bad_to_the_bone");
            LootPool.Builder skullPool = LootPool.lootPool().add(LootItem.lootTableItem(Items.SKELETON_SKULL));
            if (badToTheBone != null) {
                skullPool.when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(stickshift)
                        .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(badToTheBone, true)));
            }
            add(stickshift, LootTable.lootTable()
                    .withPool(skullPool)
                    .withPool(applyExplosionDecay(stickshift, LootPool.lootPool().add(LootItem.lootTableItem(stickshift)))));
        }
    }

    @Override
    public String getName() {
        return "Entropy Block Loot";
    }
}