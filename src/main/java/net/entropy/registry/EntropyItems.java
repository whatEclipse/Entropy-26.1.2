package net.entropy.registry;

import java.util.function.Consumer;
import java.util.function.Function;
import net.entropy.Entropy;
import net.entropy.armor.EntropyArmorMaterials;
import net.entropy.datagen.EntropyJukeboxSongs;
import net.entropy.foods.EntropyFoods;
import net.entropy.items.contracts.ClosedContractItem;
import net.entropy.items.contracts.OpenContractItem;
import net.entropy.items.weapons.AtlanTridentItem;
import net.entropy.items.weapons.ScytheItem;
import net.entropy.items.weapons.SharkToothCleaverItem;
import net.entropy.items.weapons.CheirosiphonItem;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.Block;
import java.util.EnumMap;
import java.util.Map;
import net.entropy.items.LensItem;
import net.entropy.items.MothBottleItem;
import net.entropy.items.weapons.CursedCleaverItem;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EquipmentSlot;

public class EntropyItems {

    static ResourceKey<Item> sackItemKey = ResourceKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "sack"));

    public static final Item SCYTHE = registerItem("scythe", properties -> new ScytheItem(properties));
    public static final Item ATLAN_TRIDENT = registerItem("atlan_trident", properties -> new AtlanTridentItem(properties));
    public static final Item SHARK_TOOTH_CLEAVER = registerItem("shark_tooth_cleaver", properties -> new SharkToothCleaverItem(properties)
    {
        @Override
        public void appendHoverText(ItemStack itemStack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag tooltipFlag) {
            builder.accept(Component.translatable("tooltip.entropy.not_implemented"));
            super.appendHoverText(itemStack, context, display, builder, tooltipFlag);
        }
    });


    public static final Item OPEN_CONTRACT = Registry.register(
            BuiltInRegistries.ITEM,
            Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "open_contract"),
            new OpenContractItem(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "open_contract")))
                    .component(DataComponents.WRITABLE_BOOK_CONTENT, WritableBookContent.EMPTY))
    );
    public static final Item CLOSED_CONTRACT = registerItem("closed_contract", ClosedContractItem::new);

    public static final Item BUTTER = registerItem("butter", properties -> new Item(properties
            .food(EntropyFoods.BUTTER, EntropyFoods.BUTTER_CONSUMABLE)));
    public static final Item BUTTERED_BREAD = registerItem("buttered_bread", properties -> new Item(properties
            .food(EntropyFoods.BUTTERED_BREAD, EntropyFoods.BUTTERED_BREAD_CONSUMABLE)));
    public static final Item SALT = registerItem("salt", properties -> new Item(properties));
    public static final Item SCYTHE_UPGRADE_TEMPLATE = registerItem("scythe_upgrade_template", properties -> new Item(properties));

    public static final Item MUSIC_DISC_DELIRIO = registerItem("music_disc_delirio", properties
            -> new Item(properties.jukeboxPlayable(EntropyJukeboxSongs.DELIRIO_KEY).stacksTo(1).rarity(Rarity.RARE)));
    //public static final Item MUSIC_DISC_I_WILL_NEVER_BE_ON_YOUR_SIDE_AGAIN = registerItem("music_disc_i_will_never_be_on_your_side_again", properties
    //       -> new Item(properties.jukeboxPlayable(EntropyJukeboxSongs.I_WILL_NEVER_BE_ON_YOUR_SIDE_AGAIN_KEY).stacksTo(1).rarity(Rarity.EPIC)));
    public static final Item MUSIC_DISC_PERFECT_FUNERAL = registerItem("music_disc_perfect_funeral", properties
         -> new Item(properties.jukeboxPlayable(EntropyJukeboxSongs.PERFECT_FUNERAL_KEY).stacksTo(1).rarity(Rarity.EPIC)));

    public static final Item ELYSIUM_INGOT = registerItem("elysium_ingot", Item::new);
    public static final Item ELYSIUM_UPGRADE_SMITHING_TEMPLATE = registerItem("elysium_upgrade_smithing_template", Item::new);

    public static final Item ELYSIUM_BLOCK_ITEM = registerBlockItem("elysium_block", EntropyBlocks.ELYSIUM_BLOCK);
    public static final Item DIM_SELFLIT_REDSTONE_LAMP_ITEM = registerBlockItem("dim_selflit_redstone_lamp", EntropyBlocks.DIM_SELFLIT_REDSTONE_LAMP);
    public static final Item SELFLIT_REDSTONE_LAMP_ITEM = registerBlockItem("selflit_redstone_lamp", EntropyBlocks.SELFLIT_REDSTONE_LAMP);
    public static final Item BRILLIANT_SELFLIT_REDSTONE_LAMP_ITEM = registerBlockItem("brilliant_selflit_redstone_lamp", EntropyBlocks.BRILLIANT_SELFLIT_REDSTONE_LAMP);
    public static final Item GRAVITATOR_ITEM = registerBlockItem("gravitator", EntropyBlocks.GRAVITATOR);
    public static final Item REPULSOR_ITEM = registerBlockItem("repulsor", EntropyBlocks.REPULSOR);
    public static final Item ELECTRODE_ITEM = registerBlockItem("electrode", EntropyBlocks.ELECTRODE);

    public static final Item GHASTLY_FIREBALL = registerItem("ghastly_fireball", properties -> new Item(properties.stacksTo(16)));
    public static final Item CHEIROSIPHON = registerItem("cheirosiphon", properties -> new CheirosiphonItem(properties.stacksTo(1)));

    public static final Item ELYSIUM_HELMET = registerItem("elysium_helmet", p -> new Item(p.humanoidArmor(EntropyArmorMaterials.ELYSIUM_MATERIAL, ArmorType.HELMET)));
    public static final Item ELYSIUM_CHESTPLATE = registerItem("elysium_chestplate", p -> new Item(p.humanoidArmor(EntropyArmorMaterials.ELYSIUM_MATERIAL, ArmorType.CHESTPLATE)));
    public static final Item ELYSIUM_LEGGINGS = registerItem("elysium_leggings", p -> new Item(p.humanoidArmor(EntropyArmorMaterials.ELYSIUM_MATERIAL, ArmorType.LEGGINGS)));
    public static final Item ELYSIUM_BOOTS = registerItem("elysium_boots", p -> new Item(p.humanoidArmor(EntropyArmorMaterials.ELYSIUM_MATERIAL, ArmorType.BOOTS)));

    public static final Item AMETHYST_BRICKS = registerBlockItem("amethyst_bricks", EntropyBlocks.AMETHYST_BRICKS);
    public static final Item AMETHYST_BRICK_STAIRS = registerBlockItem("amethyst_brick_stairs", EntropyBlocks.AMETHYST_BRICK_STAIRS);
    public static final Item AMETHYST_BRICK_SLAB = registerBlockItem("amethyst_brick_slab", EntropyBlocks.AMETHYST_BRICK_SLAB);
    public static final Item AMETHYST_BRICK_WALL = registerBlockItem("amethyst_brick_wall", EntropyBlocks.AMETHYST_BRICK_WALL);
    public static final Item AMETHYST_PILLAR = registerBlockItem("amethyst_pillar", EntropyBlocks.AMETHYST_PILLAR);
    public static final Item CHISELED_AMETHYST = registerBlockItem("chiseled_amethyst", EntropyBlocks.CHISELED_AMETHYST);

    public static final Item CAST_IRON_SHEET = registerBlockItem("cast_iron_sheet", EntropyBlocks.CAST_IRON_SHEET);
    public static final Item CAST_IRON_SHEET_STAIRS = registerBlockItem("cast_iron_sheet_stairs", EntropyBlocks.CAST_IRON_SHEET_STAIRS);
    public static final Item CAST_IRON_SHEET_SLAB = registerBlockItem("cast_iron_sheet_slab", EntropyBlocks.CAST_IRON_SHEET_SLAB);
    public static final Item CAST_IRON_SHEET_WALL = registerBlockItem("cast_iron_sheet_wall", EntropyBlocks.CAST_IRON_SHEET_WALL);
    public static final Item CAST_IRON_HULL = registerBlockItem("cast_iron_hull", EntropyBlocks.CAST_IRON_HULL);
    public static final Item CAST_IRON_SUPPORT_BEAM = registerBlockItem("cast_iron_support_beam", EntropyBlocks.CAST_IRON_SUPPORT_BEAM);
    public static final Item CAST_IRON_CRATE = registerBlockItem("cast_iron_crate", EntropyBlocks.CAST_IRON_CRATE);
    public static final Item CAST_IRON_GRATE = registerBlockItem("cast_iron_grate", EntropyBlocks.CAST_IRON_GRATE);
    public static final Item CAST_IRON_GRATE_STAIRS = registerBlockItem("cast_iron_grate_stairs", EntropyBlocks.CAST_IRON_GRATE_STAIRS);
    public static final Item CAST_IRON_DOOR = registerDoubleBlockItem("cast_iron_door", EntropyBlocks.CAST_IRON_DOOR);
    public static final Item CAST_IRON_PORTHOLE_DOOR = registerDoubleBlockItem("cast_iron_porthole_door", EntropyBlocks.CAST_IRON_PORTHOLE_DOOR);
    public static final Item CAST_IRON_LANTERN = registerBlockItem("cast_iron_lantern", EntropyBlocks.CAST_IRON_LANTERN);
    public static final Item VERDIGRIS_HULL = registerBlockItem("verdigris_hull", EntropyBlocks.VERDIGRIS_HULL);
    public static final Item RAT_MAID_PLUSHIE = registerBlockItem("rat_maid_plushie", EntropyBlocks.RAT_MAID_PLUSHIE);
    public static final Item MOSS_LAYER = registerBlockItem("moss_layer", EntropyBlocks.MOSS_LAYER);
    public static final Item SNOW_LAYER = registerBlockItem("snow_layer", EntropyBlocks.SNOW_LAYER);
    public static final Item STICKSHIFT = registerBlockItem("stickshift", EntropyBlocks.STICKSHIFT);
    public static final Item GIANT_ACORN_BLOCK = registerBlockItem("giant_acorn_block", EntropyBlocks.GIANT_ACORN_BLOCK);
    public static final Item IRON_SCAFFOLDING = registerBlockItem("iron_scaffolding", EntropyBlocks.IRON_SCAFFOLDING);
    public static final Item STEEL_BAR = registerBlockItem("steel_bar", EntropyBlocks.STEEL_BAR);
    public static final Item BRAZIER = registerBlockItem("brazier", EntropyBlocks.BRAZIER);
    public static final Item SOUL_BRAZIER = registerBlockItem("soul_brazier", EntropyBlocks.SOUL_BRAZIER);
    public static final Item CHOCOLATE_EGG = registerBlockItem("chocolate_egg", EntropyBlocks.CHOCOLATE_EGG);
    public static final Item CHISELED_CHOCOLATE_EGG = registerBlockItem("chiseled_chocolate_egg", EntropyBlocks.CHISELED_CHOCOLATE_EGG);
    public static final Item CHOCOLATE_FROG = registerBlockItem("chocolate_frog", EntropyBlocks.CHOCOLATE_FROG);
    public static final Item CHOCOLATE_RAT = registerBlockItem("chocolate_rat", EntropyBlocks.CHOCOLATE_RAT);
    public static final Item CHOCOLATE_RAVEN = registerBlockItem("chocolate_raven", EntropyBlocks.CHOCOLATE_RAVEN);
    public static final Item CHOCOLATE_SQUIRREL = registerBlockItem("chocolate_squirrel", EntropyBlocks.CHOCOLATE_SQUIRREL);
    public static final Item CHOCOLATE_CREWMATE = registerBlockItem("chocolate_crewmate", EntropyBlocks.CHOCOLATE_CREWMATE);;
    public static final Item POLISHED_CALCITE = registerBlockItem("polished_calcite", EntropyBlocks.POLISHED_CALCITE);
    public static final Item POLISHED_CALCITE_STAIRS = registerBlockItem("polished_calcite_stairs", EntropyBlocks.POLISHED_CALCITE_STAIRS);
    public static final Item POLISHED_CALCITE_SLAB = registerBlockItem("polished_calcite_slab", EntropyBlocks.POLISHED_CALCITE_SLAB);
    public static final Item POLISHED_CALCITE_WALL = registerBlockItem("polished_calcite_wall", EntropyBlocks.POLISHED_CALCITE_WALL);
    public static final Item CALCITE_BRICKS = registerBlockItem("calcite_bricks", EntropyBlocks.CALCITE_BRICKS);
    public static final Item CALCITE_BRICK_STAIRS = registerBlockItem("calcite_brick_stairs", EntropyBlocks.CALCITE_BRICK_STAIRS);
    public static final Item CALCITE_BRICK_SLAB = registerBlockItem("calcite_brick_slab", EntropyBlocks.CALCITE_BRICK_SLAB);
    public static final Item CALCITE_BRICK_WALL = registerBlockItem("calcite_brick_wall", EntropyBlocks.CALCITE_BRICK_WALL);
    public static final Item POLISHED_TUFF = registerBlockItem("polished_tuff", EntropyBlocks.POLISHED_TUFF);
    public static final Item POLISHED_TUFF_STAIRS = registerBlockItem("polished_tuff_stairs", EntropyBlocks.POLISHED_TUFF_STAIRS);
    public static final Item POLISHED_TUFF_SLAB = registerBlockItem("polished_tuff_slab", EntropyBlocks.POLISHED_TUFF_SLAB);
    public static final Item POLISHED_TUFF_WALL = registerBlockItem("polished_tuff_wall", EntropyBlocks.POLISHED_TUFF_WALL);
    public static final Item TUFF_BRICKS = registerBlockItem("tuff_bricks", EntropyBlocks.TUFF_BRICKS);
    public static final Item TUFF_BRICK_STAIRS = registerBlockItem("tuff_brick_stairs", EntropyBlocks.TUFF_BRICK_STAIRS);
    public static final Item TUFF_BRICK_SLAB = registerBlockItem("tuff_brick_slab", EntropyBlocks.TUFF_BRICK_SLAB);
    public static final Item TUFF_BRICK_WALL = registerBlockItem("tuff_brick_wall", EntropyBlocks.TUFF_BRICK_WALL);
    public static final Item SMOOTH_BASALT_STAIRS = registerBlockItem("smooth_basalt_stairs", EntropyBlocks.SMOOTH_BASALT_STAIRS);
    public static final Item SMOOTH_BASALT_SLAB = registerBlockItem("smooth_basalt_slab", EntropyBlocks.SMOOTH_BASALT_SLAB);
    public static final Item SMOOTH_BASALT_WALL = registerBlockItem("smooth_basalt_wall", EntropyBlocks.SMOOTH_BASALT_WALL);
    public static final Item SMOOTH_SANDSTONE_WALL = registerBlockItem("smooth_sandstone_wall", EntropyBlocks.SMOOTH_SANDSTONE_WALL);
    public static final Item SMOOTH_RED_SANDSTONE_WALL = registerBlockItem("smooth_red_sandstone_wall", EntropyBlocks.SMOOTH_RED_SANDSTONE_WALL);
    public static final Item POLISHED_ANDESITE_WALL = registerBlockItem("polished_andesite_wall", EntropyBlocks.POLISHED_ANDESITE_WALL);
    public static final Item POLISHED_DIORITE_WALL = registerBlockItem("polished_diorite_wall", EntropyBlocks.POLISHED_DIORITE_WALL);
    public static final Item POLISHED_GRANITE_WALL = registerBlockItem("polished_granite_wall", EntropyBlocks.POLISHED_GRANITE_WALL);
    public static final Item QUARTZ_WALL = registerBlockItem("quartz_wall", EntropyBlocks.QUARTZ_WALL);
    public static final Item SMOOTH_QUARTZ_WALL = registerBlockItem("smooth_quartz_wall", EntropyBlocks.SMOOTH_QUARTZ_WALL);
    public static final Item MUG = registerBlockItem("mug", EntropyBlocks.MUG);
    public static final Item STRIPPED_OAK_BRANCH = registerBlockItem("stripped_oak_branch", EntropyBlocks.STRIPPED_OAK_BRANCH);
    public static final Item STRIPPED_SPRUCE_BRANCH = registerBlockItem("stripped_spruce_branch", EntropyBlocks.STRIPPED_SPRUCE_BRANCH);
    public static final Item STRIPPED_BIRCH_BRANCH = registerBlockItem("stripped_birch_branch", EntropyBlocks.STRIPPED_BIRCH_BRANCH);
    public static final Item STRIPPED_JUNGLE_BRANCH = registerBlockItem("stripped_jungle_branch", EntropyBlocks.STRIPPED_JUNGLE_BRANCH);
    public static final Item STRIPPED_ACACIA_BRANCH = registerBlockItem("stripped_acacia_branch", EntropyBlocks.STRIPPED_ACACIA_BRANCH);
    public static final Item STRIPPED_DARK_OAK_BRANCH = registerBlockItem("stripped_dark_oak_branch", EntropyBlocks.STRIPPED_DARK_OAK_BRANCH);
    public static final Item STRIPPED_CRIMSON_BRANCH = registerBlockItem("stripped_crimson_branch", EntropyBlocks.STRIPPED_CRIMSON_BRANCH);
    public static final Item STRIPPED_WARPED_BRANCH = registerBlockItem("stripped_warped_branch", EntropyBlocks.STRIPPED_WARPED_BRANCH);
    public static final Item STRIPPED_MANGROVE_BRANCH = registerBlockItem("stripped_mangrove_branch", EntropyBlocks.STRIPPED_MANGROVE_BRANCH);
    public static final Item OAK_BRANCH = registerBlockItem("oak_branch", EntropyBlocks.OAK_BRANCH);
    public static final Item SPRUCE_BRANCH = registerBlockItem("spruce_branch", EntropyBlocks.SPRUCE_BRANCH);
    public static final Item BIRCH_BRANCH = registerBlockItem("birch_branch", EntropyBlocks.BIRCH_BRANCH);
    public static final Item JUNGLE_BRANCH = registerBlockItem("jungle_branch", EntropyBlocks.JUNGLE_BRANCH);
    public static final Item ACACIA_BRANCH = registerBlockItem("acacia_branch", EntropyBlocks.ACACIA_BRANCH);
    public static final Item DARK_OAK_BRANCH = registerBlockItem("dark_oak_branch", EntropyBlocks.DARK_OAK_BRANCH);
    public static final Item CRIMSON_BRANCH = registerBlockItem("crimson_branch", EntropyBlocks.CRIMSON_BRANCH);
    public static final Item WARPED_BRANCH = registerBlockItem("warped_branch", EntropyBlocks.WARPED_BRANCH);
    public static final Item MANGROVE_BRANCH = registerBlockItem("mangrove_branch", EntropyBlocks.MANGROVE_BRANCH);
    public static final Item AQUARIUM_GLASS = registerBlockItem("aquarium_glass", EntropyBlocks.AQUARIUM_GLASS);
    public static final Item EQUIVALENCE_DETECTOR = registerBlockItem("equivalence_detector", EntropyBlocks.EQUIVALENCE_DETECTOR);

    public static final Item LARD = registerItem("lard", properties -> new Item(properties));
    public static final Item ROTTEN_LARD = registerItem("rotten_lard", properties -> new Item(properties));
    public static final Item LUMEN_SLICE = registerItem("lumen_slice", properties -> new Item(properties
            .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build(),
                    Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(EntropyEffects.LUMENANCE, 200))).build())));
    public static final Item LUMENADE = registerItem("lumenade", properties -> new Item(properties.stacksTo(16)
            .usingConvertsTo(Items.GLASS_BOTTLE)
            .component(DataComponents.CONSUMABLE, Consumable.builder().animation(ItemUseAnimation.DRINK).consumeSeconds(1.6F)
                    .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(EntropyEffects.LUMENANCE, 2400))).build())));
    public static final Item CURSED_YARN = registerItem("cursed_yarn", properties -> new Item(properties));
    public static final Item CURSED_CLEAVER = registerItem("cursed_cleaver", properties -> new CursedCleaverItem(properties.stacksTo(1)));
    public static final Item MOTH_BOTTLE = registerItem("moth_bottle", properties -> new MothBottleItem(properties.stacksTo(16)));

    public static final Item DROWNED_HEAD = registerHeadItem("drowned_head", EntropyBlocks.DROWNED_HEAD, EntropyBlocks.DROWNED_WALL_HEAD);
    public static final Item HUSK_HEAD = registerHeadItem("husk_head", EntropyBlocks.HUSK_HEAD, EntropyBlocks.HUSK_WALL_HEAD);
    public static final Item STRAY_SKULL = registerHeadItem("stray_skull", EntropyBlocks.STRAY_SKULL, EntropyBlocks.STRAY_WALL_SKULL);
    public static final Item ZOMBIFIED_PIGLIN_HEAD = registerHeadItem("zombified_piglin_head", EntropyBlocks.ZOMBIFIED_PIGLIN_HEAD, EntropyBlocks.ZOMBIFIED_PIGLIN_WALL_HEAD);
    public static final Item ZOMBIE_VILLAGER_HEAD = registerHeadItem("zombie_villager_head", EntropyBlocks.ZOMBIE_VILLAGER_HEAD, EntropyBlocks.ZOMBIE_VILLAGER_WALL_HEAD);
    public static final Item WARDEN_HEAD = registerHeadItem("warden_head", EntropyBlocks.WARDEN_HEAD, EntropyBlocks.WARDEN_WALL_HEAD);
    public static final Item BLOT_HEAD = registerHeadItem("blot_head", EntropyBlocks.BLOT_HEAD, EntropyBlocks.BLOT_WALL_HEAD);
    public static final Item HOGLIN_HEAD = registerWallHeadItem("hoglin_head", EntropyBlocks.HOGLIN_WALL_HEAD);
    public static final Item ZOGLIN_HEAD = registerWallHeadItem("zoglin_head", EntropyBlocks.ZOGLIN_WALL_HEAD);

    public static final Item INK = registerBlockItem("ink", EntropyBlocks.INK);
    public static final Item INK_DIPPED_CHURRO = registerItem("ink_dipped_churro", properties -> new Item(properties
            .food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.8F).build(), Consumables.defaultFood().build())));

    public static final Item COFFER = registerBlockItem("coffer", EntropyBlocks.COFFER);
    public static final Item LENS = registerItem("lens", properties -> new LensItem(properties.stacksTo(1), 8048621, false));
    public static final Item FOREBODING_LENS = registerItem("foreboding_lens", properties -> new LensItem(properties.stacksTo(1), 9817668, true));
    public static final Item BEHAVIOURAL_LENS = registerItem("behavioural_lens", properties -> new LensItem(properties.stacksTo(1), 11027662, true));
    public static final Item TRACKING_LENS = registerItem("tracking_lens", properties -> new LensItem(properties.stacksTo(1), 13833750, true));
    public static final Item NOCTURNAL_LENS = registerItem("nocturnal_lens", properties -> new LensItem(properties.stacksTo(1), 5730254, true));
    public static final Item STEGANOGRAPHIC_LENS = registerItem("steganographic_lens", properties -> new LensItem(properties.stacksTo(1), 15782988, true));
    public static final Item SPECTRECLES = registerItem("spectrecles", p -> new net.entropy.items.SpectreclesItem(p.stacksTo(1)));

    public static final Item LARD_BLOCK = registerBlockItem("lard_block", EntropyBlocks.LARD_BLOCK);
    public static final Item ROTTEN_LARD_BLOCK = registerBlockItem("rotten_lard_block", EntropyBlocks.ROTTEN_LARD_BLOCK);
    public static final Item LUMEN = registerBlockItem("lumen", EntropyBlocks.LUMEN);
    public static final Item PEELED_LUMEN = registerBlockItem("peeled_lumen", EntropyBlocks.PEELED_LUMEN);
    public static final Item LUMEN_STEM = registerBlockItem("lumen_stem", EntropyBlocks.LUMEN_STEM);
    public static final Item WARDING_CANDLE = registerBlockItem("warding_candle", EntropyBlocks.WARDING_CANDLE);
    public static final Item CURSED_CANDLE = registerBlockItem("cursed_candle", EntropyBlocks.CURSED_CANDLE);

    public static final Map<DyeColor, Item> COLORED_WARDING_CANDLES = new EnumMap<>(DyeColor.class);
    public static final Map<DyeColor, Item> COLORED_CURSED_CANDLES = new EnumMap<>(DyeColor.class);
    public static final Map<DyeColor, Item> CUSHIONS = new EnumMap<>(DyeColor.class);

    static {
        for (DyeColor color : DyeColor.values()) {
            String name = color.getName();
            COLORED_WARDING_CANDLES.put(color, registerBlockItem(name + "_warding_candle", EntropyBlocks.COLORED_WARDING_CANDLES.get(color)));
            COLORED_CURSED_CANDLES.put(color, registerBlockItem(name + "_cursed_candle", EntropyBlocks.COLORED_CURSED_CANDLES.get(color)));
            CUSHIONS.put(color, registerBlockItem(name + "_cushion", EntropyBlocks.CUSHIONS.get(color)));
        }
    }

    private static Item registerHeadItem(String name, Block standing, Block wall) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, name));
        return Registry.register(BuiltInRegistries.ITEM, key, new StandingAndWallBlockItem(standing, wall, Direction.DOWN,
                new Item.Properties().setId(key).rarity(Rarity.UNCOMMON).equippable(EquipmentSlot.HEAD)));
    }

    private static Item registerWallHeadItem(String name, Block wall) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, name));
        return Registry.register(BuiltInRegistries.ITEM, key, new BlockItem(wall,
                new Item.Properties().setId(key).rarity(Rarity.UNCOMMON).equippable(EquipmentSlot.HEAD)));
    }

    private static Item registerItem(String name, Function<Item.Properties, Item> properties) {
        return Registry.register(BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, name),
                properties.apply(new Item.Properties().setId(ResourceKey.create(Registries.ITEM,
                        Identifier.fromNamespaceAndPath(Entropy.MOD_ID, name)))));
    }
    private static Item registerBlockItem(String name, Block block) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(Entropy.MOD_ID, name));
        return Registry.register(BuiltInRegistries.ITEM, key, new BlockItem(block, new Item.Properties().setId(key)));
    }

    private static Item registerDoubleBlockItem(String name, Block block) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(Entropy.MOD_ID, name));
        return Registry.register(BuiltInRegistries.ITEM, key, new DoubleHighBlockItem(block, new Item.Properties().setId(key)));
    }

    public static void initialize() {
    }
}
