package net.entropy.datagen;

import java.util.Arrays;
import net.minecraft.tags.TagKey;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.advancements.Criterion;
import net.entropy.registry.EntropyItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class EntropyRecipeProvider extends FabricRecipeProvider {
    public EntropyRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        return new RecipeProvider(registries, output) {
            @Override
            public void buildRecipes() {
                shapeless(RecipeCategory.MISC, EntropyItems.LARD, 9).requires(EntropyItems.LARD_BLOCK)
                        .unlockedBy("has_lard_block", has(EntropyItems.LARD_BLOCK)).save(output);
                shaped(RecipeCategory.BUILDING_BLOCKS, EntropyItems.LARD_BLOCK).define('#', EntropyItems.LARD)
                        .pattern("###").pattern("###").pattern("###")
                        .unlockedBy("has_lard", has(EntropyItems.LARD)).save(output);
                shapeless(RecipeCategory.MISC, EntropyItems.ROTTEN_LARD, 9).requires(EntropyItems.ROTTEN_LARD_BLOCK)
                        .unlockedBy("has_rotten_lard_block", has(EntropyItems.ROTTEN_LARD_BLOCK)).save(output);
                shaped(RecipeCategory.BUILDING_BLOCKS, EntropyItems.ROTTEN_LARD_BLOCK).define('#', EntropyItems.ROTTEN_LARD)
                        .pattern("###").pattern("###").pattern("###")
                        .unlockedBy("has_rotten_lard", has(EntropyItems.ROTTEN_LARD)).save(output);

                shaped(RecipeCategory.DECORATIONS, EntropyItems.WARDING_CANDLE)
                        .define('S', Items.STRING).define('#', EntropyItems.LARD).pattern("S").pattern("#")
                        .unlockedBy("has_lard", has(EntropyItems.LARD)).save(output);
                shaped(RecipeCategory.DECORATIONS, EntropyItems.CURSED_CANDLE)
                        .define('S', Items.STRING).define('#', EntropyItems.ROTTEN_LARD).pattern("S").pattern("#")
                        .unlockedBy("has_rotten_lard", has(EntropyItems.ROTTEN_LARD)).save(output);

                shaped(RecipeCategory.DECORATIONS, EntropyItems.COFFER)
                        .define('D', Items.COBBLED_DEEPSLATE).define('P', net.minecraft.tags.ItemTags.PLANKS)
                        .pattern("PDP").pattern("D D").pattern("PDP")
                        .unlockedBy("has_cobbled_deepslate", has(Items.COBBLED_DEEPSLATE)).save(output);

                shaped(RecipeCategory.TOOLS, EntropyItems.LENS).define('A', Items.AMETHYST_SHARD)
                        .pattern(" A ").pattern("A A").pattern(" A ")
                        .unlockedBy("has_amethyst_shard", has(Items.AMETHYST_SHARD)).save(output);
                lens(EntropyItems.FOREBODING_LENS, Ingredient.of(EntropyItems.LARD), "has_lard", EntropyItems.LARD);
                lens(EntropyItems.BEHAVIOURAL_LENS, Ingredient.of(EntropyItems.ROTTEN_LARD), "has_rotten_lard", EntropyItems.ROTTEN_LARD);
                lens(EntropyItems.TRACKING_LENS, tag(net.minecraft.tags.ItemTags.SOUL_FIRE_BASE_BLOCKS), "has_soul_sand", Items.SOUL_SAND);
                lens(EntropyItems.NOCTURNAL_LENS, Ingredient.of(Items.GLOW_INK_SAC), "has_glow_ink_sac", Items.GLOW_INK_SAC);
                lens(EntropyItems.STEGANOGRAPHIC_LENS, Ingredient.of(EntropyItems.LUMEN_SLICE), "has_lumen_slice", EntropyItems.LUMEN_SLICE);

                shapeless(RecipeCategory.FOOD, EntropyItems.LUMENADE)
                        .requires(Items.SUGAR).requires(Items.GLASS_BOTTLE).requires(EntropyItems.LUMEN_SLICE, 2)
                        .unlockedBy("has_lumen_slice", has(EntropyItems.LUMEN_SLICE)).save(output);

                dyeRecipes(EntropyItems.COLORED_WARDING_CANDLES, EntropyItems.WARDING_CANDLE, "warding_candle");
                dyeRecipes(EntropyItems.COLORED_CURSED_CANDLES, EntropyItems.CURSED_CANDLE, "cursed_candle");
                dyeRecipes(EntropyItems.CUSHIONS, null, "cushion");

                addGeneratedRecipes();
            }

            private Item item(String id) {
                return BuiltInRegistries.ITEM.getOptional(Identifier.parse(id))
                        .filter(i -> i != Items.AIR)
                        .orElse(null);
            }

            private boolean specValid(Object spec) {
                if (spec instanceof String str) {
                    return str.startsWith("#") || item(str) != null;
                }
                for (String s : (String[]) spec) {
                    if (!s.startsWith("#") && item(s) == null) return false;
                }
                return true;
            }

            private TagKey<Item> itemTag(String id) {
                return TagKey.create(Registries.ITEM, Identifier.parse(id));
            }

            private Ingredient ing(Object spec) {
                if (spec instanceof String str) {
                    return str.startsWith("#") ? tag(itemTag(str.substring(1))) : Ingredient.of(item(str));
                }
                Item[] items = Arrays.stream((String[]) spec)
                        .map(s -> s.startsWith("#") ? null : item(s))
                        .filter(i -> i != null)
                        .toArray(Item[]::new);
                return Ingredient.of(items);
            }

            private Criterion<?> unlock(Object spec) {
                if (spec instanceof String str) {
                    return str.startsWith("#") ? has(itemTag(str.substring(1))) : has(item(str));
                }
                return has(item(((String[]) spec)[0]));
            }

            private void saveRecipe(RecipeBuilder builder, String result, String name) {
                Item resItem = item(result);
                if (resItem == null) return;
                String defaultId = BuiltInRegistries.ITEM.getKey(resItem).toString();
                String customId = "entropy:" + name;
                if (customId.equals(defaultId)) {
                    builder.save(output);
                } else {
                    builder.save(output, customId);
                }
            }

            private void saveRecipe(SingleItemRecipeBuilder builder, String result, String name) {
                Item resItem = item(result);
                if (resItem == null) return;
                String defaultId = BuiltInRegistries.ITEM.getKey(resItem).toString();
                String customId = "entropy:" + name;
                if (customId.equals(defaultId)) {
                    builder.save(output);
                } else {
                    builder.save(output, customId);
                }
            }

            private void saveRecipe(SmithingTransformRecipeBuilder builder, String result, String name) {
                if (item(result) == null) return;
                builder.save(output, "entropy:" + name);
            }

            private void addShaped(String name, RecipeCategory category, String result, int count, String[] pattern, Object... keys) {
                if (item(result) == null) return;
                for (int i = 1; i < keys.length; i += 2) {
                    if (!specValid(keys[i])) return;
                }
                var builder = shaped(category, item(result), count);
                for (int i = 0; i < keys.length; i += 2) {
                    builder.define((Character) keys[i], ing(keys[i + 1]));
                }
                for (String row : pattern) builder.pattern(row);
                builder.unlockedBy("has_ingredient", unlock(keys[1]));
                saveRecipe(builder, result, name);
            }

            private void addShapeless(String name, RecipeCategory category, String result, int count, Object... ingredients) {
                if (item(result) == null) return;
                for (Object ingredient : ingredients) {
                    if (!specValid(ingredient)) return;
                }
                var builder = shapeless(category, item(result), count);
                for (Object ingredient : ingredients) builder.requires(ing(ingredient));
                builder.unlockedBy("has_ingredient", unlock(ingredients[0]));
                saveRecipe(builder, result, name);
            }

            private void addStonecutting(String name, String ingredient, String result, int count) {
                if (item(result) == null || !specValid(ingredient)) return;
                var builder = SingleItemRecipeBuilder.stonecutting(ing(ingredient), RecipeCategory.BUILDING_BLOCKS, item(result), count)
                        .unlockedBy("has_ingredient", unlock(ingredient));
                saveRecipe(builder, result, name);
            }

            private void addSmithing(String name, String template, String base, String addition, String result) {
                if (item(result) == null || !specValid(template) || !specValid(base) || !specValid(addition)) return;
                var builder = SmithingTransformRecipeBuilder.smithing(ing(template), ing(base), ing(addition), RecipeCategory.MISC, item(result))
                        .unlocks("has_ingredient", unlock(base));
                saveRecipe(builder, result, name);
            }

            private void addGeneratedRecipes() {
                addShaped("acacia_branch", RecipeCategory.MISC, "entropy:acacia_branch", 6, new String[]{"#", "#", "#"}, '#', "minecraft:acacia_log");
                addStonecutting("amethyst_brick_slab_from_amethyst_block", "minecraft:amethyst_block", "entropy:amethyst_brick_slab", 2);
                addStonecutting("amethyst_brick_slab_from_amethyst_bricks", "entropy:amethyst_bricks", "entropy:amethyst_brick_slab", 2);
                addStonecutting("amethyst_brick_slab_from_amethyst_pillar", "entropy:amethyst_pillar", "entropy:amethyst_brick_slab", 2);
                addStonecutting("amethyst_brick_slab_from_chiseled_amethyst", "entropy:chiseled_amethyst", "entropy:amethyst_brick_slab", 2);
                addStonecutting("amethyst_brick_stairs_from_amethyst_block", "minecraft:amethyst_block", "entropy:amethyst_brick_stairs", 1);
                addStonecutting("amethyst_brick_stairs_from_amethyst_bricks", "entropy:amethyst_bricks", "entropy:amethyst_brick_stairs", 1);
                addStonecutting("amethyst_brick_stairs_from_amethyst_pillar", "entropy:amethyst_pillar", "entropy:amethyst_brick_stairs", 1);
                addStonecutting("amethyst_brick_stairs_from_chiseled_amethyst", "entropy:chiseled_amethyst", "entropy:amethyst_brick_stairs", 1);
                addStonecutting("amethyst_brick_wall_from_amethyst_block", "minecraft:amethyst_block", "entropy:amethyst_brick_wall", 1);
                addStonecutting("amethyst_brick_wall_from_amethyst_bricks", "entropy:amethyst_bricks", "entropy:amethyst_brick_wall", 1);
                addStonecutting("amethyst_brick_wall_from_amethyst_pillar", "entropy:amethyst_pillar", "entropy:amethyst_brick_wall", 1);
                addStonecutting("amethyst_brick_wall_from_chiseled_amethyst", "entropy:chiseled_amethyst", "entropy:amethyst_brick_wall", 1);
                addStonecutting("amethyst_bricks_from_amethyst_block", "minecraft:amethyst_block", "entropy:amethyst_bricks", 1);
                addShaped("amethyst_bricks_from_amethyst_block_shaped", RecipeCategory.BUILDING_BLOCKS, "entropy:amethyst_bricks", 4, new String[]{"AA", "AA"}, 'A', "minecraft:amethyst_block");
                addStonecutting("amethyst_bricks_from_amethyst_pillar", "entropy:amethyst_pillar", "entropy:amethyst_bricks", 1);
                addStonecutting("amethyst_bricks_from_chiseled_amethyst", "entropy:chiseled_amethyst", "entropy:amethyst_bricks", 1);
                addStonecutting("amethyst_pillar_from_amethyst_block", "minecraft:amethyst_block", "entropy:amethyst_pillar", 1);
                addStonecutting("amethyst_pillar_from_amethyst_bricks", "entropy:amethyst_bricks", "entropy:amethyst_pillar", 1);
                addStonecutting("amethyst_pillar_from_chiseled_amethyst", "entropy:chiseled_amethyst", "entropy:amethyst_pillar", 1);
                addShaped("aquarium_glass", RecipeCategory.MISC, "entropy:aquarium_glass", 3, new String[]{"PI", "IP"}, 'P', "minecraft:glass_pane", 'I', "minecraft:copper_ingot");
                addShaped("birch_branch", RecipeCategory.MISC, "entropy:birch_branch", 6, new String[]{"#", "#", "#"}, '#', "minecraft:birch_log");
                addShaped("brazier", RecipeCategory.MISC, "entropy:brazier", 1, new String[]{"#X#", "###"}, '#', "minecraft:iron_ingot", 'X', new String[]{"minecraft:coal", "minecraft:charcoal"});
                addShapeless("butter_and_bread_to_buttered_bread_shapeless", RecipeCategory.MISC, "entropy:buttered_bread", 2, "minecraft:bread", "entropy:butter");
                addShaped("calcite_brick_slab", RecipeCategory.MISC, "entropy:calcite_brick_slab", 6, new String[]{"###"}, '#', "entropy:calcite_bricks");
                addStonecutting("calcite_brick_slab_from_calcite_bricks_stonecutting", "entropy:calcite_bricks", "entropy:calcite_brick_slab", 2);
                addStonecutting("calcite_brick_slab_from_calcite_stonecutting", "minecraft:calcite", "entropy:calcite_brick_slab", 2);
                addStonecutting("calcite_brick_slab_from_polished_calcite_stonecutting", "entropy:polished_calcite", "entropy:calcite_brick_slab", 2);
                addShaped("calcite_brick_stairs", RecipeCategory.MISC, "entropy:calcite_brick_stairs", 4, new String[]{"#  ", "## ", "###"}, '#', "entropy:calcite_bricks");
                addStonecutting("calcite_brick_stairs_from_calcite_bricks_stonecutting", "entropy:calcite_bricks", "entropy:calcite_brick_stairs", 1);
                addStonecutting("calcite_brick_stairs_from_calcite_stonecutting", "minecraft:calcite", "entropy:calcite_brick_stairs", 1);
                addStonecutting("calcite_brick_stairs_from_polished_calcite_stonecutting", "entropy:polished_calcite", "entropy:calcite_brick_stairs", 1);
                addShaped("calcite_brick_wall", RecipeCategory.MISC, "entropy:calcite_brick_wall", 6, new String[]{"###", "###"}, '#', "entropy:calcite_bricks");
                addStonecutting("calcite_brick_wall_from_calcite_bricks_stonecutting", "entropy:calcite_bricks", "entropy:calcite_brick_wall", 1);
                addStonecutting("calcite_brick_wall_from_calcite_stonecutting", "minecraft:calcite", "entropy:calcite_brick_wall", 1);
                addStonecutting("calcite_brick_wall_from_polished_calcite_stonecutting", "entropy:polished_calcite", "entropy:calcite_brick_wall", 1);
                addShaped("calcite_bricks", RecipeCategory.MISC, "entropy:calcite_bricks", 4, new String[]{"##", "##"}, '#', "entropy:polished_calcite");
                addStonecutting("calcite_bricks_from_calcite_stonecutting", "minecraft:calcite", "entropy:calcite_bricks", 1);
                addStonecutting("calcite_bricks_from_polished_calcite_stonecutting", "entropy:polished_calcite", "entropy:calcite_bricks", 1);
                addShaped("cast_iron_crate", RecipeCategory.BUILDING_BLOCKS, "entropy:cast_iron_crate", 1, new String[]{"#S#", "# #", "#S#"}, '#', "entropy:cast_iron_sheet", 'S', "entropy:cast_iron_sheet_slab");
                addStonecutting("cast_iron_crate_from_cast_iron_hull_stonecutting", "entropy:cast_iron_hull", "entropy:cast_iron_crate", 1);
                addStonecutting("cast_iron_crate_from_cast_iron_sheet_stonecutting", "entropy:cast_iron_sheet", "entropy:cast_iron_crate", 1);
                addStonecutting("cast_iron_crate_from_iron_ingot_stonecutting", "minecraft:iron_ingot", "entropy:cast_iron_crate", 1);
                addShaped("cast_iron_door", RecipeCategory.REDSTONE, "entropy:cast_iron_door", 3, new String[]{"##", "##", "##"}, '#', "entropy:cast_iron_sheet");
                addStonecutting("cast_iron_door_from_iron_door_stonecutting", "minecraft:iron_door", "entropy:cast_iron_door", 1);
                addShaped("cast_iron_grate", RecipeCategory.BUILDING_BLOCKS, "entropy:cast_iron_grate", 2, new String[]{"###", "###"}, '#', "minecraft:iron_bars");
                addStonecutting("cast_iron_grate_from_cast_iron_crate_stonecutting", "entropy:cast_iron_crate", "entropy:cast_iron_grate", 1);
                addStonecutting("cast_iron_grate_from_cast_iron_hull_stonecutting", "entropy:cast_iron_hull", "entropy:cast_iron_grate", 1);
                addStonecutting("cast_iron_grate_from_cast_iron_sheet_stonecutting", "entropy:cast_iron_sheet", "entropy:cast_iron_grate", 1);
                addStonecutting("cast_iron_grate_from_iron_ingot_stonecutting", "minecraft:iron_ingot", "entropy:cast_iron_grate", 1);
                addShaped("cast_iron_grate_stairs", RecipeCategory.BUILDING_BLOCKS, "entropy:cast_iron_grate_stairs", 4, new String[]{"#  ", "## ", "###"}, '#', "minecraft:iron_bars");
                addStonecutting("cast_iron_grate_stairs_from_cast_iron_crate_stonecutting", "entropy:cast_iron_crate", "entropy:cast_iron_grate_stairs", 1);
                addStonecutting("cast_iron_grate_stairs_from_cast_iron_hull_stonecutting", "entropy:cast_iron_hull", "entropy:cast_iron_grate_stairs", 1);
                addStonecutting("cast_iron_grate_stairs_from_cast_iron_sheet_stonecutting", "entropy:cast_iron_sheet", "entropy:cast_iron_grate_stairs", 1);
                addStonecutting("cast_iron_grate_stairs_from_iron_ingot_stonecutting", "minecraft:iron_ingot", "entropy:cast_iron_grate_stairs", 1);
                addShaped("cast_iron_hull", RecipeCategory.BUILDING_BLOCKS, "entropy:cast_iron_hull", 2, new String[]{"#", "#"}, '#', "entropy:cast_iron_sheet");
                addStonecutting("cast_iron_hull_from_cast_iron_crate_stonecutting", "entropy:cast_iron_crate", "entropy:cast_iron_hull", 1);
                addStonecutting("cast_iron_hull_from_cast_iron_sheet_stonecutting", "entropy:cast_iron_sheet", "entropy:cast_iron_hull", 1);
                addStonecutting("cast_iron_hull_from_iron_ingot_stonecutting", "minecraft:iron_ingot", "entropy:cast_iron_hull", 1);
                addShaped("cast_iron_lantern", RecipeCategory.MISC, "entropy:cast_iron_lantern", 1, new String[]{"###", "#C#", "###"}, '#', "minecraft:iron_nugget", 'C', "minecraft:prismarine_crystals");
                addShapeless("cast_iron_porthole_door", RecipeCategory.REDSTONE, "entropy:cast_iron_porthole_door", 1, "entropy:cast_iron_door", "minecraft:glass_pane");
                addStonecutting("cast_iron_porthole_door_from_iron_door_stonecutting", "minecraft:iron_door", "entropy:cast_iron_porthole_door", 1);
                addShapeless("cast_iron_sheet", RecipeCategory.BUILDING_BLOCKS, "entropy:cast_iron_sheet", 3, "minecraft:iron_ingot", "minecraft:iron_ingot", "minecraft:charcoal");
                addStonecutting("cast_iron_sheet_from_cast_iron_crate_stonecutting", "entropy:cast_iron_crate", "entropy:cast_iron_sheet", 1);
                addStonecutting("cast_iron_sheet_from_cast_iron_hull_stonecutting", "entropy:cast_iron_hull", "entropy:cast_iron_sheet", 1);
                addStonecutting("cast_iron_sheet_from_iron_ingot_stonecutting", "minecraft:iron_ingot", "entropy:cast_iron_sheet", 1);
                addShaped("cast_iron_sheet_slab", RecipeCategory.BUILDING_BLOCKS, "entropy:cast_iron_sheet_slab", 6, new String[]{"###"}, '#', "entropy:cast_iron_sheet");
                addStonecutting("cast_iron_sheet_slab_from_cast_iron_crate_stonecutting", "entropy:cast_iron_crate", "entropy:cast_iron_sheet_slab", 2);
                addStonecutting("cast_iron_sheet_slab_from_cast_iron_hull_stonecutting", "entropy:cast_iron_hull", "entropy:cast_iron_sheet_slab", 2);
                addStonecutting("cast_iron_sheet_slab_from_cast_iron_sheet_stonecutting", "entropy:cast_iron_sheet", "entropy:cast_iron_sheet_slab", 2);
                addStonecutting("cast_iron_sheet_slab_from_iron_ingot_stonecutting", "minecraft:iron_ingot", "entropy:cast_iron_sheet_slab", 2);
                addShaped("cast_iron_sheet_stairs", RecipeCategory.BUILDING_BLOCKS, "entropy:cast_iron_sheet_stairs", 4, new String[]{"#  ", "## ", "###"}, '#', "entropy:cast_iron_sheet");
                addStonecutting("cast_iron_sheet_stairs_from_cast_iron_crate_stonecutting", "entropy:cast_iron_crate", "entropy:cast_iron_sheet_stairs", 1);
                addStonecutting("cast_iron_sheet_stairs_from_cast_iron_hull_stonecutting", "entropy:cast_iron_hull", "entropy:cast_iron_sheet_stairs", 1);
                addStonecutting("cast_iron_sheet_stairs_from_cast_iron_sheet_stonecutting", "entropy:cast_iron_sheet", "entropy:cast_iron_sheet_stairs", 1);
                addStonecutting("cast_iron_sheet_stairs_from_iron_ingot_stonecutting", "minecraft:iron_ingot", "entropy:cast_iron_sheet_stairs", 1);
                addShaped("cast_iron_sheet_wall", RecipeCategory.BUILDING_BLOCKS, "entropy:cast_iron_sheet_wall", 6, new String[]{"###", "###"}, '#', "entropy:cast_iron_sheet");
                addStonecutting("cast_iron_sheet_wall_from_cast_iron_crate_stonecutting", "entropy:cast_iron_crate", "entropy:cast_iron_sheet_wall", 1);
                addStonecutting("cast_iron_sheet_wall_from_cast_iron_hull_stonecutting", "entropy:cast_iron_hull", "entropy:cast_iron_sheet_wall", 1);
                addStonecutting("cast_iron_sheet_wall_from_cast_iron_sheet_stonecutting", "entropy:cast_iron_sheet", "entropy:cast_iron_sheet_wall", 1);
                addStonecutting("cast_iron_sheet_wall_from_iron_ingot_stonecutting", "minecraft:iron_ingot", "entropy:cast_iron_sheet_wall", 1);
                addShaped("cast_iron_support_beam", RecipeCategory.BUILDING_BLOCKS, "entropy:cast_iron_support_beam", 4, new String[]{"I I", " I ", "I I"}, 'I', "minecraft:iron_ingot");
                addStonecutting("cast_iron_support_beam_from_cast_iron_crate_stonecutting", "entropy:cast_iron_crate", "entropy:cast_iron_support_beam", 1);
                addStonecutting("cast_iron_support_beam_from_cast_iron_hull_stonecutting", "entropy:cast_iron_hull", "entropy:cast_iron_support_beam", 1);
                addStonecutting("cast_iron_support_beam_from_cast_iron_sheet_stonecutting", "entropy:cast_iron_sheet", "entropy:cast_iron_support_beam", 1);
                addStonecutting("cast_iron_support_beam_from_iron_ingot_stonecutting", "minecraft:iron_ingot", "entropy:cast_iron_support_beam", 1);
                addStonecutting("chiseled_amethyst_from_amethyst_block", "minecraft:amethyst_block", "entropy:chiseled_amethyst", 1);
                addStonecutting("chiseled_amethyst_from_amethyst_bricks", "entropy:amethyst_bricks", "entropy:chiseled_amethyst", 1);
                addStonecutting("chiseled_amethyst_from_amethyst_pillar", "entropy:amethyst_pillar", "entropy:chiseled_amethyst", 1);
                addShapeless("chocolate_egg", RecipeCategory.MISC, "entropy:chocolate_egg", 4, "minecraft:cocoa_beans", "minecraft:cocoa_beans", "minecraft:milk_bucket", "minecraft:sugar", "minecraft:sugar", "minecraft:egg");
                addShaped("crimson_branch", RecipeCategory.MISC, "entropy:crimson_branch", 6, new String[]{"#", "#", "#"}, '#', "minecraft:crimson_stem");
                addShaped("dark_oak_branch", RecipeCategory.MISC, "entropy:dark_oak_branch", 6, new String[]{"#", "#", "#"}, '#', "minecraft:dark_oak_log");
                addShapeless("dripstone_to_salt_shapeless", RecipeCategory.MISC, "entropy:salt", 1, "minecraft:dripstone_block", "minecraft:dripstone_block");
                addShaped("equivalence_detector", RecipeCategory.MISC, "entropy:equivalence_detector", 1, new String[]{"#R#", "AQA", "#R#"}, '#', "minecraft:cobblestone", 'A', "minecraft:amethyst_shard", 'Q', "minecraft:quartz", 'R', "minecraft:redstone");
                addShaped("iron_scaffolding", RecipeCategory.MISC, "entropy:iron_scaffolding", 12, new String[]{"IXI", "IXI", "IXI"}, 'X', "minecraft:iron_bars", 'I', "entropy:steel_bar");
                addShaped("jungle_branch", RecipeCategory.MISC, "entropy:jungle_branch", 6, new String[]{"#", "#", "#"}, '#', "minecraft:jungle_log");
                addShaped("mangrove_branch", RecipeCategory.MISC, "entropy:mangrove_branch", 6, new String[]{"#", "#", "#"}, '#', "minecraft:mangrove_log");
                addShapeless("milk_bottle_and_salt_to_butter_shapeless", RecipeCategory.MISC, "entropy:butter", 1, "farmersdelight:milk_bottle", "entropy:salt");
                addShapeless("milk_bucket_and_salt_to_butter_shapeless", RecipeCategory.MISC, "entropy:butter", 3, "minecraft:milk_bucket", "entropy:salt");
                addShapeless("moss_layer", RecipeCategory.MISC, "entropy:moss_layer", 1, "minecraft:moss_carpet");
                addShaped("mug", RecipeCategory.MISC, "entropy:mug", 1, new String[]{"##", "..", "##"}, '#', "#minecraft:planks", '.', "minecraft:iron_nugget");
                addShaped("music_disc_to_music_disc_delirio", RecipeCategory.MISC, "entropy:music_disc_delirio", 1, new String[]{"#", "C", "P"}, '#', "minecraft:rose_bush", 'C', "#c:music_discs", 'P', "minecraft:phantom_membrane");
                addShaped("music_disc_to_music_disc_perfect_funeral", RecipeCategory.MISC, "entropy:music_disc_perfect_funeral", 1, new String[]{" # ", "ACA", " P "}, '#', "minecraft:lilac", 'C', "#c:music_discs", 'A', "minecraft:amethyst_shard", 'P', "minecraft:phantom_membrane");
                addSmithing("netherite_hoe_to_scythe_smith", "entropy:scythe_upgrade_template", "minecraft:netherite_hoe", "minecraft:iron_ingot", "entropy:scythe");
                addShaped("oak_branch", RecipeCategory.MISC, "entropy:oak_branch", 6, new String[]{"#", "#", "#"}, '#', "minecraft:oak_log");
                addStonecutting("oxidized_cut_copper_from_verdigris_hull_stonecutting", "entropy:verdigris_hull", "entropy:oxidized_cut_copper", 1);
                addShapeless("paper_to_contract_shapeless", RecipeCategory.MISC, "entropy:open_contract", 1, "minecraft:feather", "minecraft:ink_sac", "minecraft:paper");
                addShaped("polished_andesite_wall", RecipeCategory.MISC, "entropy:polished_andesite_wall", 6, new String[]{"###", "###"}, '#', "minecraft:polished_andesite");
                addStonecutting("polished_andesite_wall_from_andesite_stonecutting", "minecraft:andesite", "entropy:polished_andesite_wall", 1);
                addStonecutting("polished_andesite_wall_stonecutting", "minecraft:polished_andesite", "entropy:polished_andesite_wall", 1);
                addShaped("polished_calcite", RecipeCategory.MISC, "entropy:polished_calcite", 4, new String[]{"##", "##"}, '#', "minecraft:calcite");
                addShaped("polished_calcite_slab", RecipeCategory.MISC, "entropy:polished_calcite_slab", 6, new String[]{"###"}, '#', "entropy:polished_calcite");
                addStonecutting("polished_calcite_slab_from_calcite_stonecutting", "minecraft:calcite", "entropy:polished_calcite_slab", 2);
                addStonecutting("polished_calcite_slab_from_polished_calcite_stonecutting", "entropy:polished_calcite", "entropy:polished_calcite_slab", 2);
                addShaped("polished_calcite_stairs", RecipeCategory.MISC, "entropy:polished_calcite_stairs", 4, new String[]{"#  ", "## ", "###"}, '#', "entropy:polished_calcite");
                addStonecutting("polished_calcite_stairs_from_calcite_stonecutting", "minecraft:calcite", "entropy:polished_calcite_stairs", 1);
                addStonecutting("polished_calcite_stairs_from_polished_calcite_stonecutting", "entropy:polished_calcite", "entropy:polished_calcite_stairs", 1);
                addStonecutting("polished_calcite_stonecutting", "minecraft:calcite", "entropy:polished_calcite", 1);
                addShaped("polished_calcite_wall", RecipeCategory.MISC, "entropy:polished_calcite_wall", 6, new String[]{"###", "###"}, '#', "entropy:polished_calcite");
                addStonecutting("polished_calcite_wall_from_calcite_stonecutting", "minecraft:calcite", "entropy:polished_calcite_wall", 1);
                addStonecutting("polished_calcite_wall_from_polished_calcite_stonecutting", "entropy:polished_calcite", "entropy:polished_calcite_wall", 1);
                addShaped("polished_diorite_wall", RecipeCategory.MISC, "entropy:polished_diorite_wall", 6, new String[]{"###", "###"}, '#', "minecraft:polished_diorite");
                addStonecutting("polished_diorite_wall_from_andesite_stonecutting", "minecraft:diorite", "entropy:polished_diorite_wall", 1);
                addStonecutting("polished_diorite_wall_stonecutting", "minecraft:polished_diorite", "entropy:polished_diorite_wall", 1);
                addShaped("polished_granite_wall", RecipeCategory.MISC, "entropy:polished_granite_wall", 6, new String[]{"###", "###"}, '#', "minecraft:polished_granite");
                addStonecutting("polished_granite_wall_from_granite_stonecutting", "minecraft:granite", "entropy:polished_granite_wall", 1);
                addStonecutting("polished_granite_wall_stonecutting", "minecraft:polished_granite", "entropy:polished_granite_wall", 1);
                addShaped("polished_tuff", RecipeCategory.MISC, "entropy:polished_tuff", 4, new String[]{"##", "##"}, '#', "minecraft:tuff");
                addShaped("polished_tuff_slab", RecipeCategory.MISC, "entropy:polished_tuff_slab", 6, new String[]{"###"}, '#', "entropy:polished_tuff");
                addStonecutting("polished_tuff_slab_from_polished_tuff_stonecutting", "entropy:polished_tuff", "entropy:polished_tuff_slab", 2);
                addStonecutting("polished_tuff_slab_from_tuff_stonecutting", "minecraft:tuff", "entropy:polished_tuff_slab", 2);
                addShaped("polished_tuff_stairs", RecipeCategory.MISC, "entropy:polished_tuff_stairs", 4, new String[]{"#  ", "## ", "###"}, '#', "entropy:polished_tuff");
                addStonecutting("polished_tuff_stairs_from_polished_tuff_stonecutting", "entropy:polished_tuff", "entropy:polished_tuff_stairs", 1);
                addStonecutting("polished_tuff_stairs_from_tuff_stonecutting", "minecraft:tuff", "entropy:polished_tuff_stairs", 1);
                addStonecutting("polished_tuff_stonecutting", "minecraft:tuff", "entropy:polished_tuff", 1);
                addShaped("polished_tuff_wall", RecipeCategory.MISC, "entropy:polished_tuff_wall", 6, new String[]{"###", "###"}, '#', "entropy:polished_tuff");
                addStonecutting("polished_tuff_wall_from_polished_tuff_stonecutting", "entropy:polished_tuff", "entropy:polished_tuff_wall", 1);
                addStonecutting("polished_tuff_wall_from_tuff_stonecutting", "minecraft:tuff", "entropy:polished_tuff_wall", 1);
                addShaped("quartz_wall", RecipeCategory.MISC, "entropy:quartz_wall", 6, new String[]{"###", "###"}, '#', "minecraft:quartz_block");
                addStonecutting("quartz_wall_stonecutting", "minecraft:quartz_block", "entropy:quartz_wall", 1);
                addShapeless("rat_maid_plushie", RecipeCategory.MISC, "entropy:rat_maid_plushie", 1, "minecraft:purple_wool", "minecraft:white_wool", "minecraft:black_wool", "minecraft:string");
                addShaped("smooth_basalt_slab", RecipeCategory.MISC, "entropy:smooth_basalt_slab", 6, new String[]{"###"}, '#', "minecraft:smooth_basalt");
                addStonecutting("smooth_basalt_slab_stonecutting", "minecraft:smooth_basalt", "entropy:smooth_basalt_slab", 2);
                addShaped("smooth_basalt_stairs", RecipeCategory.MISC, "entropy:smooth_basalt_stairs", 4, new String[]{"#  ", "## ", "###"}, '#', "minecraft:smooth_basalt");
                addStonecutting("smooth_basalt_stairs_stonecutting", "minecraft:smooth_basalt", "entropy:smooth_basalt_stairs", 1);
                addShaped("smooth_basalt_wall", RecipeCategory.MISC, "entropy:smooth_basalt_wall", 6, new String[]{"###", "###"}, '#', "minecraft:smooth_basalt");
                addStonecutting("smooth_basalt_wall_stonecutting", "minecraft:smooth_basalt", "entropy:smooth_basalt_wall", 1);
                addShaped("smooth_quartz_wall", RecipeCategory.MISC, "entropy:smooth_quartz_wall", 6, new String[]{"###", "###"}, '#', "minecraft:smooth_quartz");
                addStonecutting("smooth_quartz_wall_stonecutting", "minecraft:smooth_quartz", "entropy:smooth_quartz_wall", 1);
                addShaped("smooth_red_sandstone_wall", RecipeCategory.MISC, "entropy:smooth_red_sandstone_wall", 6, new String[]{"###", "###"}, '#', "minecraft:smooth_red_sandstone");
                addStonecutting("smooth_red_sandstone_wall_stonecutting", "minecraft:smooth_red_sandstone", "entropy:smooth_red_sandstone_wall", 1);
                addShaped("smooth_sandstone_wall", RecipeCategory.MISC, "entropy:smooth_sandstone_wall", 6, new String[]{"###", "###"}, '#', "minecraft:smooth_sandstone");
                addStonecutting("smooth_sandstone_wall_stonecutting", "minecraft:smooth_sandstone", "entropy:smooth_sandstone_wall", 1);
                addShapeless("snow_layer", RecipeCategory.MISC, "entropy:snow_layer", 1, "minecraft:snow");
                addShaped("soul_brazier", RecipeCategory.MISC, "entropy:soul_brazier", 1, new String[]{"#X#", "###"}, '#', "minecraft:iron_ingot", 'X', "#minecraft:soul_fire_base_blocks");
                addShaped("spruce_branch", RecipeCategory.MISC, "entropy:spruce_branch", 6, new String[]{"#", "#", "#"}, '#', "minecraft:spruce_log");
                addShaped("steel_bar", RecipeCategory.MISC, "entropy:steel_bar", 1, new String[]{"#", ".", "#"}, '#', "minecraft:iron_ingot", '.', "minecraft:iron_nugget");
                addShaped("stickshift", RecipeCategory.MISC, "entropy:stickshift", 1, new String[]{"X", "#"}, '#', "minecraft:cobbled_deepslate", 'X', "minecraft:stick");
                addShaped("stripped_acacia_branch", RecipeCategory.MISC, "entropy:stripped_acacia_branch", 6, new String[]{"#", "#", "#"}, '#', "minecraft:stripped_acacia_log");
                addShaped("stripped_birch_branch", RecipeCategory.MISC, "entropy:stripped_birch_branch", 6, new String[]{"#", "#", "#"}, '#', "minecraft:stripped_birch_log");
                addShaped("stripped_crimson_branch", RecipeCategory.MISC, "entropy:stripped_crimson_branch", 6, new String[]{"#", "#", "#"}, '#', "minecraft:stripped_crimson_stem");
                addShaped("stripped_dark_oak_branch", RecipeCategory.MISC, "entropy:stripped_dark_oak_branch", 6, new String[]{"#", "#", "#"}, '#', "minecraft:stripped_dark_oak_log");
                addShaped("stripped_jungle_branch", RecipeCategory.MISC, "entropy:stripped_jungle_branch", 6, new String[]{"#", "#", "#"}, '#', "minecraft:stripped_jungle_log");
                addShaped("stripped_mangrove_branch", RecipeCategory.MISC, "entropy:stripped_mangrove_branch", 6, new String[]{"#", "#", "#"}, '#', "minecraft:stripped_mangrove_log");
                addShaped("stripped_oak_branch", RecipeCategory.MISC, "entropy:stripped_oak_branch", 6, new String[]{"#", "#", "#"}, '#', "minecraft:stripped_oak_log");
                addShaped("stripped_spruce_branch", RecipeCategory.MISC, "entropy:stripped_spruce_branch", 6, new String[]{"#", "#", "#"}, '#', "minecraft:stripped_spruce_log");
                addShaped("stripped_warped_branch", RecipeCategory.MISC, "entropy:stripped_warped_branch", 6, new String[]{"#", "#", "#"}, '#', "minecraft:stripped_warped_stem");
                addShaped("tuff_brick_slab", RecipeCategory.MISC, "entropy:tuff_brick_slab", 6, new String[]{"###"}, '#', "entropy:tuff_bricks");
                addStonecutting("tuff_brick_slab_from_polished_tuff_stonecutting", "entropy:polished_tuff", "entropy:tuff_brick_slab", 2);
                addStonecutting("tuff_brick_slab_from_tuff_bricks_stonecutting", "entropy:tuff_bricks", "entropy:tuff_brick_slab", 2);
                addStonecutting("tuff_brick_slab_from_tuff_stonecutting", "minecraft:tuff", "entropy:tuff_brick_slab", 2);
                addShaped("tuff_brick_stairs", RecipeCategory.MISC, "entropy:tuff_brick_stairs", 4, new String[]{"#  ", "## ", "###"}, '#', "entropy:tuff_bricks");
                addStonecutting("tuff_brick_stairs_from_polished_tuff_stonecutting", "entropy:polished_tuff", "entropy:tuff_brick_stairs", 1);
                addStonecutting("tuff_brick_stairs_from_tuff_bricks_stonecutting", "entropy:tuff_bricks", "entropy:tuff_brick_stairs", 1);
                addStonecutting("tuff_brick_stairs_from_tuff_stonecutting", "minecraft:tuff", "entropy:tuff_brick_stairs", 1);
                addShaped("tuff_brick_wall", RecipeCategory.MISC, "entropy:tuff_brick_wall", 6, new String[]{"###", "###"}, '#', "entropy:tuff_bricks");
                addStonecutting("tuff_brick_wall_from_polished_tuff_stonecutting", "entropy:polished_tuff", "entropy:tuff_brick_wall", 1);
                addStonecutting("tuff_brick_wall_from_tuff_bricks_stonecutting", "entropy:tuff_bricks", "entropy:tuff_brick_wall", 1);
                addStonecutting("tuff_brick_wall_from_tuff_stonecutting", "minecraft:tuff", "entropy:tuff_brick_wall", 1);
                addShaped("tuff_bricks", RecipeCategory.MISC, "entropy:tuff_bricks", 4, new String[]{"##", "##"}, '#', "entropy:polished_tuff");
                addStonecutting("tuff_bricks_from_polished_tuff_stonecutting", "entropy:polished_tuff", "entropy:tuff_bricks", 1);
                addStonecutting("tuff_bricks_from_tuff_stonecutting", "minecraft:tuff", "entropy:tuff_bricks", 1);
                addShaped("verdigris_hull", RecipeCategory.BUILDING_BLOCKS, "entropy:verdigris_hull", 4, new String[]{"##", "##"}, '#', "minecraft:oxidized_copper");
                addStonecutting("verdigris_hull_from_oxidized_copper_stonecutting", "minecraft:oxidized_copper", "entropy:verdigris_hull", 4);
                addStonecutting("verdigris_hull_from_oxidized_cut_copper_stonecutting", "minecraft:oxidized_cut_copper", "entropy:verdigris_hull", 1);
                addShaped("warped_branch", RecipeCategory.MISC, "entropy:warped_branch", 6, new String[]{"#", "#", "#"}, '#', "minecraft:warped_stem");
                addShapeless("selflit_redstone_lamp", RecipeCategory.REDSTONE, "entropy:selflit_redstone_lamp", 1, "minecraft:redstone_lamp", "minecraft:redstone_torch");
                addShapeless("dim_selflit_redstone_lamp", RecipeCategory.REDSTONE, "entropy:dim_selflit_redstone_lamp", 1, "entropy:selflit_redstone_lamp", "minecraft:tinted_glass");
                addShapeless("brilliant_selflit_redstone_lamp", RecipeCategory.REDSTONE, "entropy:brilliant_selflit_redstone_lamp", 1, "entropy:selflit_redstone_lamp", "minecraft:glowstone_dust");

                addShapeless("elysium_ingot", RecipeCategory.MISC, "entropy:elysium_ingot", 1, "minecraft:netherite_scrap", "minecraft:copper_ingot");
                addShapeless("elysium_ingots_from_block", RecipeCategory.MISC, "entropy:elysium_ingot", 9, "entropy:elysium_block");
                addShaped("elysium_block", RecipeCategory.MISC, "entropy:elysium_block", 1, new String[]{"###", "###", "###"}, '#', "entropy:elysium_ingot");

                addShaped("electrode", RecipeCategory.REDSTONE, "entropy:electrode", 1, new String[]{"CCC", "CQC", "EEE"},
                        'C', "minecraft:copper_ingot", 'Q', "minecraft:quartz", 'E', "entropy:elysium_ingot");
                addShaped("gravitator", RecipeCategory.REDSTONE, "entropy:gravitator", 1, new String[]{"CED"},
                        'C', "minecraft:copper_block", 'E', "entropy:elysium_ingot", 'D', "minecraft:daylight_detector");
                addShaped("repulsor", RecipeCategory.REDSTONE, "entropy:repulsor", 1, new String[]{" C ", " E ", " D "},
                        'C', "minecraft:copper_block", 'E', "entropy:elysium_ingot", 'D', "minecraft:daylight_detector");
                addShaped("cheirosiphon", RecipeCategory.TOOLS, "entropy:cheirosiphon", 1, new String[]{"B E", " R ", "H L"},
                        'B', "minecraft:bucket", 'E', "entropy:elysium_ingot", 'H', "minecraft:hopper", 'L', "minecraft:lever", 'R', "entropy:repulsor");

                addSmithing("elysium_helmet", "entropy:elysium_upgrade_smithing_template", "minecraft:diamond_helmet", "entropy:elysium_ingot", "entropy:elysium_helmet");
                addSmithing("elysium_chestplate", "entropy:elysium_upgrade_smithing_template", "minecraft:diamond_chestplate", "entropy:elysium_ingot", "entropy:elysium_chestplate");
                addSmithing("elysium_leggings", "entropy:elysium_upgrade_smithing_template", "minecraft:diamond_leggings", "entropy:elysium_ingot", "entropy:elysium_leggings");
                addSmithing("elysium_boots", "entropy:elysium_upgrade_smithing_template", "minecraft:diamond_boots", "entropy:elysium_ingot", "entropy:elysium_boots");
            }

            private void lens(Item result, Ingredient focus, String criterion, net.minecraft.world.level.ItemLike trigger) {
                shaped(RecipeCategory.TOOLS, result).define('A', Items.AMETHYST_SHARD).define('I', focus)
                        .pattern(" A ").pattern("AIA").pattern(" A ")
                        .unlockedBy(criterion, has(trigger)).save(output);
            }

            private void dyeRecipes(Map<DyeColor, Item> family, Item base, String group) {
                for (Map.Entry<DyeColor, Item> entry : family.entrySet()) {
                    List<Item> others = new ArrayList<>();
                    if (base != null) others.add(base);
                    family.forEach((color, item) -> { if (color != entry.getKey()) others.add(item); });
                    shapeless(RecipeCategory.DECORATIONS, entry.getValue())
                            .group(group)
                            .requires(BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(entry.getKey().getSerializedName() + "_dye")))
                            .requires(Ingredient.of(others.toArray(new Item[0])))
                            .unlockedBy("has_" + group, has(others.get(0)))
                            .save(output);
                }
            }
        };
    }

    @Override
    public String getName() {
        return "Entropy Recipes";
    }
}