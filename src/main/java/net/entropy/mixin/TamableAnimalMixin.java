package net.entropy.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.entropy.registry.EntropyEffects;
import net.entropy.registry.EntropyEntities;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TamableAnimal.class)
public abstract class TamableAnimalMixin {
    @Inject(method = "canAttack", at = @At("HEAD"), cancellable = true, require = 0)
    private void entropy$targetOwnerIfFoul(LivingEntity target, CallbackInfoReturnable<Boolean> cir) {
        TamableAnimal self = (TamableAnimal) (Object) this;
        if (self.isOwnedBy(target) && target.hasEffect(EntropyEffects.FOULNESS)) cir.setReturnValue(true);
    }

    @Inject(method = {"setInSittingPose", "setOrderedToSit"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void entropy$noSittingIfOwnerFoul(boolean sitting, CallbackInfo ci) {
        TamableAnimal self = (TamableAnimal) (Object) this;
        LivingEntity owner = self.getOwner();
        if (sitting && owner != null && owner.hasEffect(EntropyEffects.FOULNESS)) ci.cancel();
    }

    @WrapWithCondition(method = "die", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayer;sendSystemMessage(Lnet/minecraft/network/chat/Component;)V"), require = 0)
    private boolean entropy$noBlotDeathMessage(net.minecraft.server.level.ServerPlayer owner, Component message) {
        return !((TamableAnimal) (Object) this).getType().equals(EntropyEntities.BLOT);
    }
}
