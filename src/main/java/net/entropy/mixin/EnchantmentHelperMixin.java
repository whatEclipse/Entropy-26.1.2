package net.entropy.mixin;

import net.entropy.registry.EntropyItems;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
    @Inject(method = "getEnchantmentLevel", at = @At("RETURN"), cancellable = true, require = 0)
    private static void entropy$cleaverLooting(Holder<Enchantment> enchantment, LivingEntity entity, CallbackInfoReturnable<Integer> cir) {
        if (cir.getReturnValue() < 1 && enchantment.is(Enchantments.LOOTING) && entity.getMainHandItem().is(EntropyItems.CURSED_CLEAVER)) {
            cir.setReturnValue(1);
        }
    }
}
