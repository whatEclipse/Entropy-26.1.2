package net.entropy.registry;

import net.entropy.Entropy;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageEffects;
import net.minecraft.world.damagesource.DamageScaling;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.Level;

public final class EntropyDamageTypes {
    public static final ResourceKey<DamageType> WARDING_FIRE = key("warding_fire");
    public static final ResourceKey<DamageType> CURSED_FIRE = key("cursed_fire");

    private static ResourceKey<DamageType> key(String p) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, p));
    }

    public static void bootstrap(BootstrapContext<DamageType> ctx) {
        ctx.register(WARDING_FIRE, new DamageType("entropy.warding_fire", DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0.1F, DamageEffects.BURNING));
        ctx.register(CURSED_FIRE, new DamageType("entropy.cursed_fire", DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0.1F, DamageEffects.BURNING));
    }

    public static DamageSource source(Level level, ResourceKey<DamageType> key) {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(key));
    }
}
