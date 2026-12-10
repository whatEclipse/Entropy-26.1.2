package net.entropy.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.entropy.attachment.FireType;
import net.entropy.registry.EntropyAttachments;
import net.entropy.registry.EntropyDamageTypes;
import net.entropy.registry.EntropyTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @WrapOperation(method = "isInvulnerableToBase", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;fireImmune()Z"), require = 0)
    private boolean entropy$fireImmunities(Entity self, Operation<Boolean> original, DamageSource source) {
        boolean immune = original.call(self);
        if (immune && self instanceof LivingEntity living) {
            boolean undead = living.isInvertedHealAndHarm();
            if (undead && source.is(EntropyDamageTypes.WARDING_FIRE)) return false;
            if (!undead && source.is(EntropyDamageTypes.CURSED_FIRE)) return false;
        }
        return immune || (source.is(EntropyDamageTypes.CURSED_FIRE) && self.typeHolder().is(EntropyTags.CONVERTS_TO_BLOT));
    }

    @WrapOperation(method = "baseTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z"), require = 0)
    private boolean entropy$fireDamage(Entity self, ServerLevel level, DamageSource source, float amount, Operation<Boolean> original) {
        FireType type = self.getAttachedOrElse(EntropyAttachments.FIRE_TYPE, FireType.DEFAULT);
        DamageSource used = switch (type) {
            case WARDING -> EntropyDamageTypes.source(level, EntropyDamageTypes.WARDING_FIRE);
            case CURSED -> EntropyDamageTypes.source(level, EntropyDamageTypes.CURSED_FIRE);
            default -> source;
        };
        return original.call(self, level, used, amount);
    }

    /** A tamed pet no longer counts its owner as an ally while the owner has Foulness (Yarn isTeammate; Entity.isAlliedTo is where Mojang has it). */
    @Inject(method = "isAlliedTo(Lnet/minecraft/world/entity/Entity;)Z", at = @At("RETURN"), cancellable = true, require = 0)
    private void entropy$foulOwnerIsNotAnAlly(Entity other, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && (Object) this instanceof net.minecraft.world.entity.TamableAnimal pet) {
            LivingEntity owner = pet.getOwner();
            if (owner != null && owner.equals(other) && owner.hasEffect(net.entropy.registry.EntropyEffects.FOULNESS)) {
                cir.setReturnValue(false);
            }
        }
    }

    @Inject(method = "baseTick", at = @At("TAIL"), require = 0)
    private void entropy$resetFireType(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        // server only: on the client remainingFireTicks is always 0, which wiped the synced fire type every tick
        if (!self.level().isClientSide() && self.getRemainingFireTicks() <= 0 && self.hasAttached(EntropyAttachments.FIRE_TYPE)) {
            self.removeAttached(EntropyAttachments.FIRE_TYPE);
        }
    }
}
