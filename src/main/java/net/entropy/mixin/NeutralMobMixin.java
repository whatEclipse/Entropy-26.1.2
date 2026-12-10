package net.entropy.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.entropy.registry.EntropyEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.TamableAnimal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(NeutralMob.class)
public interface NeutralMobMixin {
    @WrapOperation(method = "isAngryAt", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/NeutralMob;canAttack(Lnet/minecraft/world/entity/LivingEntity;)Z"), require = 0)
    private boolean entropy$targetFoul(NeutralMob self, LivingEntity target, Operation<Boolean> original) {
        if (self instanceof TamableAnimal tamable && tamable.isOwnedBy(target) && target.hasEffect(EntropyEffects.FOULNESS)) {
            return true;
        }
        return original.call(self, target);
    }
}
