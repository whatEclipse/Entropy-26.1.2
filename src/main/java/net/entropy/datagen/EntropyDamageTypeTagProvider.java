package net.entropy.datagen;

import net.entropy.registry.EntropyDamageTypes;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageType;

import java.util.concurrent.CompletableFuture;

public class EntropyDamageTypeTagProvider extends FabricTagsProvider<DamageType> {
    public EntropyDamageTypeTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, Registries.DAMAGE_TYPE, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        builder(DamageTypeTags.IS_FIRE).add(EntropyDamageTypes.WARDING_FIRE).add(EntropyDamageTypes.CURSED_FIRE);
        builder(DamageTypeTags.NO_KNOCKBACK).add(EntropyDamageTypes.WARDING_FIRE).add(EntropyDamageTypes.CURSED_FIRE);
        builder(DamageTypeTags.BYPASSES_ARMOR).add(EntropyDamageTypes.WARDING_FIRE).add(EntropyDamageTypes.CURSED_FIRE);
    }
}
