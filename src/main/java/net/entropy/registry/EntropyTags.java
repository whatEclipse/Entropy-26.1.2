package net.entropy.registry;

import net.entropy.Entropy;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class EntropyTags {
    public static final TagKey<Block> WARDING_CANDLES = block("warding_candles");
    public static final TagKey<Block> CURSED_CANDLES = block("cursed_candles");
    public static final TagKey<Block> CUSHIONS = block("cushions");
    public static final TagKey<Block> LUMENS = block("lumens");
    public static final TagKey<Block> LUMEN_STEMS = block("lumen_stems");
    public static final TagKey<Block> LUMEN_STEM_PLACEABLE = block("lumen_stem_placeable");
    public static final TagKey<Block> WARDING_FIRE_BASE_BLOCKS = block("warding_fire_base_blocks");
    public static final TagKey<Block> CURSED_FIRE_BASE_BLOCKS = block("cursed_fire_base_blocks");
    public static final TagKey<Block> LIGHTNING_RODS = block("lightning_rods");

    public static final TagKey<Item> WARDING_CANDLE_ITEMS = item("warding_candles");
    public static final TagKey<Item> CURSED_CANDLE_ITEMS = item("cursed_candles");
    public static final TagKey<Item> CUSHION_ITEMS = item("cushions");
    public static final TagKey<Item> LUMEN_ITEMS = item("lumens");
    public static final TagKey<Item> REPAIRS_ELYSIUM_ARMOR = item("repairs_elysium_armor");
    public static final TagKey<Item> ELYSIUM_ARMOUR_TAG = item("elysium_armor");


    public static final TagKey<EntityType<?>> CONVERTS_TO_BLOT = entity("converts_to_blot");
    public static final TagKey<EntityType<?>> DROPS_CURSED_YARN = entity("drops_cursed_yarn");
    public static final TagKey<EntityType<?>> DROPS_LARD = entity("drops_lard");
    public static final TagKey<EntityType<?>> DROPS_EXTRA_LARD = entity("drops_extra_lard");
    public static final TagKey<EntityType<?>> DROPS_ROTTEN_LARD = entity("drops_rotten_lard");
    public static final TagKey<EntityType<?>> DROPS_EXTRA_ROTTEN_LARD = entity("drops_extra_rotten_lard");
    public static final TagKey<EntityType<?>> GUARANTEED_HEAD_DROP = entity("guaranteed_head_drop");
    public static final TagKey<EntityType<?>> LIKELY_HEAD_DROP = entity("likely_head_drop");
    public static final TagKey<EntityType<?>> NEUTRAL_WHEN_CURSED_CANDLE_NEAR_TARGET = entity("neutral_when_cursed_candle_near_target");
    public static final TagKey<EntityType<?>> UNAFFECTED_BY_CURSED_CANDLES = entity("unaffected_by_cursed_candles");

    private static TagKey<EntityType<?>> entity(String name) {
        return TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, name));
    }

    private static TagKey<Block> block(String name) {
        return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, name));
    }

    private static TagKey<Item> item(String name) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, name));
    }
}
