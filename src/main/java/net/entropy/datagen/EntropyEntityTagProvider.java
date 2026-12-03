package net.entropy.datagen;

import net.entropy.registry.EntropyTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;

import java.util.concurrent.CompletableFuture;

public class EntropyEntityTagProvider extends FabricTagsProvider.EntityTypeTagsProvider {
    public EntropyEntityTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        valueLookupBuilder(EntropyTags.CONVERTS_TO_BLOT)
                .add(EntityType.ZOMBIE).add(EntityType.ZOMBIE_VILLAGER).add(EntityType.DROWNED).add(EntityType.HUSK)
                .add(EntityType.SKELETON).add(EntityType.WITHER_SKELETON).add(EntityType.STRAY);
        valueLookupBuilder(EntropyTags.DROPS_CURSED_YARN).add(EntityType.CAVE_SPIDER);
        valueLookupBuilder(EntropyTags.DROPS_LARD).add(EntityType.PIGLIN).add(EntityType.PIGLIN_BRUTE);
        valueLookupBuilder(EntropyTags.DROPS_EXTRA_LARD).add(EntityType.HOGLIN);
        valueLookupBuilder(EntropyTags.DROPS_ROTTEN_LARD).add(EntityType.ZOMBIFIED_PIGLIN);
        valueLookupBuilder(EntropyTags.DROPS_EXTRA_ROTTEN_LARD).add(EntityType.ZOGLIN);
        valueLookupBuilder(EntropyTags.GUARANTEED_HEAD_DROP)
                .add(EntityType.PLAYER).add(EntityType.ENDER_DRAGON).add(EntityType.WARDEN);
        valueLookupBuilder(EntropyTags.LIKELY_HEAD_DROP).add(EntityType.ZOGLIN).add(EntityType.ZOMBIE_VILLAGER);
        valueLookupBuilder(EntropyTags.NEUTRAL_WHEN_CURSED_CANDLE_NEAR_TARGET).add(EntityType.GHAST);
        valueLookupBuilder(EntropyTags.UNAFFECTED_BY_CURSED_CANDLES)
                .addOptionalTag(EntityTypeTags.RAIDERS).add(EntityType.PIGLIN_BRUTE).add(EntityType.GUARDIAN)
                .add(EntityType.ELDER_GUARDIAN).add(EntityType.ENDER_DRAGON).add(EntityType.WITHER)
                .add(EntityType.SHULKER).add(EntityType.VEX).add(EntityType.WARDEN);
    }

    @Override
    public String getName() {
        return "Entropy Entity Tags";
    }
}
