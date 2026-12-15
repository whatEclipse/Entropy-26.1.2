package net.entropy.registry;

import net.entropy.Entropy;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public class EntropyEnchantments {
    public static final ResourceKey<Enchantment> SPEWING = key("spewing");
    public static final ResourceKey<Enchantment> REELING = key("reeling");

    public static final ResourceKey<Enchantment> JET = key("jet");
    public static final ResourceKey<Enchantment> GHASTLY = key("ghastly");
    public static final ResourceKey<Enchantment> LEAP = key("leap");

    private static ResourceKey<Enchantment> key(String path) {
        return ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, path));
    }

    public static int level(RegistryAccess access, ResourceKey<Enchantment> enchantment, ItemStack stack) {
        if (stack.isEmpty()) return 0;
        return EnchantmentHelper.getItemEnchantmentLevel(access.getOrThrow(enchantment), stack);
    }
}
