package net.entropy.registry;

import net.entropy.Entropy;
import net.entropy.effects.StunnedEffect;
import net.entropy.effects.VulnerabilityEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class EntropyEffects {

    public static final Holder<MobEffect> STUNNED = register("stunned", new StunnedEffect());

    public static final Holder<MobEffect> OBSCURITY = register("obscurity", new MobEffect(MobEffectCategory.HARMFUL, 0x4E4E4E) {});
    public static final Holder<MobEffect> LUMENANCE = register("lumenance", new MobEffect(MobEffectCategory.BENEFICIAL, 0xFFFFAA) {});
    public static final Holder<MobEffect> FOULNESS = register("foulness", new MobEffect(MobEffectCategory.HARMFUL, 0xFFCECE) {});
    public static final Holder<MobEffect> VULNERABILITY = register("vulnerability", new VulnerabilityEffect() {});



    private static Holder<MobEffect> register(String name, MobEffect effect) {
        return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT,
                Identifier.fromNamespaceAndPath(Entropy.MOD_ID, name), effect);
    }

    public static void initialize() {
        StunnedEffect.registerEvents();
    }
}