package net.entropy.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.entropy.armor.ElysiumArmour;
import net.entropy.registry.EntropyEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LivingEntity.class)
public abstract class ElysiumLivingEntityMixin {
    @WrapMethod(method = "hurtServer", require = 0)
    private boolean elysium$voltage(ServerLevel level, DamageSource source, float amount, Operation<Boolean> original) {
        LivingEntity self = (LivingEntity) (Object) this;
        MobEffectInstance effect = self.getEffect(EntropyEffects.VULNERABILITY);
        if (effect != null && ElysiumArmour.isAffectedByVulnerability(source)) {
            amount += amount * (0.05F * (effect.getAmplifier() + 2));
        }
        return original.call(level, source, amount);
    }
}
