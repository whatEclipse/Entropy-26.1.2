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
        builder(DamageTypeTags.IS_FIRE)
                .add(EntropyDamageTypes.WARDING_FIRE)
                .add(EntropyDamageTypes.CURSED_FIRE)
                .add(EntropyDamageTypes.CHEIROSIPHON)
                .add(EntropyDamageTypes.CHEIROSIPHON_OVERHEAT)
                .add(EntropyDamageTypes.CHEIROSIPHON_OVERHEAT_MAIN_HAND);

        builder(DamageTypeTags.IS_PROJECTILE)
                .add(EntropyDamageTypes.CHEIROSIPHON)
                .add(EntropyDamageTypes.GHASTLY_FIREBALL);

        builder(DamageTypeTags.NO_KNOCKBACK)
                .add(EntropyDamageTypes.WARDING_FIRE)
                .add(EntropyDamageTypes.CURSED_FIRE);

        builder(DamageTypeTags.BYPASSES_ARMOR)
                .add(EntropyDamageTypes.WARDING_FIRE)
                .add(EntropyDamageTypes.CURSED_FIRE)
                .add(EntropyDamageTypes.CHEIROSIPHON_BLAST)
                .add(EntropyDamageTypes.CHEIROSIPHON_OVERHEAT_MAIN_HAND)
                .add(EntropyDamageTypes.VULNERABILITY_WASH_AWAY)
                .add(EntropyDamageTypes.ELYSIUM_ARMOUR_ZAP_PIERCING);

        builder(DamageTypeTags.BYPASSES_COOLDOWN)
                .add(EntropyDamageTypes.ELYSIUM_ARMOUR_ZAP_PIERCING);
    }
}
