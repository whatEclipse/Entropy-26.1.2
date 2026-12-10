package net.entropy.mixin;

import net.entropy.registry.EntropyEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FollowOwnerGoal.class)
public abstract class FollowOwnerGoalMixin {
    @Shadow @Final private TamableAnimal tamable;

    @Inject(method = "canUse", at = @At("RETURN"), cancellable = true, require = 0)
    private void entropy$foulOwner(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity owner = tamable.getOwner();
        if (cir.getReturnValue() && owner != null && owner.hasEffect(EntropyEffects.FOULNESS)) cir.setReturnValue(false);
    }
}
