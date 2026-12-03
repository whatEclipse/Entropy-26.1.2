package net.entropy.registry;

import net.entropy.Entropy;
import net.fabricmc.fabric.api.registry.FabricPotionBrewingBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;

public class EntropyPotions {
    public static final Holder<Potion> FOULNESS = register("foulness", new Potion("foulness", new MobEffectInstance(EntropyEffects.FOULNESS, 900)));
    public static final Holder<Potion> LONG_FOULNESS = register("long_foulness", new Potion("foulness", new MobEffectInstance(EntropyEffects.FOULNESS, 1800)));

    private static Holder<Potion> register(String name, Potion potion) {
        return Registry.registerForHolder(BuiltInRegistries.POTION, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, name), potion);
    }

    public static void initialize() {
        FabricPotionBrewingBuilder.BUILD.register(builder -> {
            builder.addMix(Potions.AWKWARD, EntropyItems.ROTTEN_LARD, FOULNESS);
            builder.addMix(FOULNESS, Items.REDSTONE, LONG_FOULNESS);
        });
    }
}
