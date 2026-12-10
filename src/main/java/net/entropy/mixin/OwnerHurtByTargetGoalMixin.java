package net.entropy.mixin;

import net.entropy.registry.EntropyEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(OwnerHurtByTargetGoal.class)
public abstract class OwnerHurtByTargetGoalMixin {
    @Shadow @Final private TamableAnimal tameAnimal;

    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true, require = 0)
    private void entropy$foulOwner(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity owner = tameAnimal.getOwner();
        if (owner != null && owner.hasEffect(EntropyEffects.FOULNESS)) cir.setReturnValue(false);
    }
}
