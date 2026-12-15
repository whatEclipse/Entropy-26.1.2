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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class EntropyDamageTypes {

    public static final ResourceKey<DamageType> ELECTRODE = key("electrode");
    public static final ResourceKey<DamageType> CHEIROSIPHON = key("cheirosiphon");
    public static final ResourceKey<DamageType> CHEIROSIPHON_BLAST = key("cheirosiphon_blast");
    public static final ResourceKey<DamageType> CHEIROSIPHON_OVERHEAT = key("cheirosiphon_overheat");
    public static final ResourceKey<DamageType> CHEIROSIPHON_OVERHEAT_MAIN_HAND = key("cheirosiphon_overheat_main_hand");
    public static final ResourceKey<DamageType> GHASTLY_FIREBALL = key("ghastly_fireball");
    public static final ResourceKey<DamageType> ELYSIUM_ARMOUR_ZAP = key("elysium_armour_zap");
    public static final ResourceKey<DamageType> ELYSIUM_ARMOUR_ZAP_PIERCING = key("elysium_armour_zap_piercing");
    public static final ResourceKey<DamageType> VULNERABILITY_WASH_AWAY = key("vulnerability_wash_away");

    public static final ResourceKey<DamageType> WARDING_FIRE = key("warding_fire");
    public static final ResourceKey<DamageType> CURSED_FIRE = key("cursed_fire");

    private static ResourceKey<DamageType> key(String p) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, p));
    }

    public static void bootstrap(BootstrapContext<DamageType> ctx) {
        for (ResourceKey<DamageType> k : new ResourceKey[]{ELECTRODE, CHEIROSIPHON, CHEIROSIPHON_BLAST, CHEIROSIPHON_OVERHEAT,
                CHEIROSIPHON_OVERHEAT_MAIN_HAND, GHASTLY_FIREBALL, ELYSIUM_ARMOUR_ZAP, ELYSIUM_ARMOUR_ZAP_PIERCING, VULNERABILITY_WASH_AWAY}) {
            ctx.register(k, new DamageType("entropy." + k.identifier().getPath(), DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0.1F));
        }
        ctx.register(WARDING_FIRE, new DamageType("entropy.warding_fire", DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0.1F, DamageEffects.BURNING));
        ctx.register(CURSED_FIRE, new DamageType("entropy.cursed_fire", DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, 0.1F, DamageEffects.BURNING));
    }

    public static DamageSource source(Level level, ResourceKey<DamageType> key) {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(key));
    }
    public static DamageSource source(Level level, ResourceKey<DamageType> key, @Nullable Entity direct, @Nullable Entity causing) {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(key), direct, causing);
    }

    public static DamageSource source(Level level, ResourceKey<DamageType> key, @Nullable Entity attacker) {
        return source(level, key, attacker, attacker);
    }
}
