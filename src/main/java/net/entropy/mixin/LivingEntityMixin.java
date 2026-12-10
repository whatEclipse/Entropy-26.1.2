package net.entropy.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.entropy.blocks.InkBlock;
import net.entropy.entity.SeatEntity;
import net.entropy.registry.*;
import net.entropy.util.MobConversions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @WrapWithCondition(method = "checkFallDamage", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;sendParticles(Lnet/minecraft/core/particles/ParticleOptions;DDDIDDDD)I"), require = 0)
    private boolean entropy$fallParticles(ServerLevel level, ParticleOptions options, double x, double y, double z, int count,
                                          double dx, double dy, double dz, double speed, @Local(argsOnly = true) BlockState state) {
        return !(state.is(EntropyBlocks.LUMEN_LIGHT) || state.is(EntropyBlocks.MOTH_SOURCE));
    }

    @Inject(method = "getVisibilityPercent", at = @At("RETURN"), cancellable = true, require = 0)
    private void entropy$headVisibility(Entity looker, CallbackInfoReturnable<Double> cir) {
        if (looker == null) return;
        LivingEntity self = (LivingEntity) (Object) this;
        var head = self.getItemBySlot(EquipmentSlot.HEAD);
        EntityType<?> t = looker.getType();
        if ((t == EntityType.DROWNED && head.is(EntropyItems.DROWNED_HEAD)) || (t == EntityType.HUSK && head.is(EntropyItems.HUSK_HEAD))
                || (t == EntityType.STRAY && head.is(EntropyItems.STRAY_SKULL))
                || (t == EntityType.ZOMBIFIED_PIGLIN && head.is(EntropyItems.ZOMBIFIED_PIGLIN_HEAD))) {
            cir.setReturnValue(cir.getReturnValue() * 0.5D);
        }
    }

    @Inject(method = "dismountVehicle", at = @At("HEAD"), cancellable = true, require = 0)
    private void entropy$dismountAboveCushion(Entity vehicle, CallbackInfo ci) {
        if (vehicle instanceof SeatEntity seat) {
            ((LivingEntity) (Object) this).dismountTo(seat.getX(), seat.getY() + 0.25D, seat.getZ());
            ci.cancel();
        }
    }

    @Inject(method = "dropFromLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;Z)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void entropy$noLootForCursedYarn(ServerLevel level, DamageSource source, boolean playerKill, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.typeHolder().is(EntropyTags.DROPS_CURSED_YARN) && source.getEntity() instanceof LivingEntity attacker
                && attacker.getMainHandItem().is(EntropyItems.CURSED_CLEAVER)) {
            ci.cancel();
        }
    }

    @WrapOperation(method = "hurtServer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;checkTotemDeathProtection(Lnet/minecraft/world/damagesource/DamageSource;)Z"), require = 0)
    private boolean entropy$noBlotTotems(LivingEntity self, DamageSource source, Operation<Boolean> original) {
        return !self.getType().equals(EntropyEntities.BLOT) && original.call(self, source);
    }

    @ModifyExpressionValue(method = "handleRelativeFrictionAndCalculateMovement", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;onClimbable()Z"), require = 0)
    private boolean entropy$climbableInk(boolean climbing) {
        LivingEntity self = (LivingEntity) (Object) this;
        return climbing || InkBlock.canWalkOnInk(self, self.blockPosition(), self.getInBlockState());
    }

    @WrapOperation(method = "hurtServer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;die(Lnet/minecraft/world/damagesource/DamageSource;)V"), require = 0)
    private void entropy$convertOnDeath(LivingEntity self, DamageSource source, Operation<Void> original) {
        if (!self.level().isClientSide() && self instanceof Mob mob && self.level() instanceof ServerLevel level) {
            if (source.is(EntropyDamageTypes.WARDING_FIRE)) {
                if (mob.getType() == EntityType.ZOMBIFIED_PIGLIN) {
                    EntityType<?> originalType = mob.getAttached(EntropyAttachments.ZOMBIFIED_PIGLIN_ORIGINAL);
                    if (originalType != null) {
                        Mob converted = MobConversions.convertTo(mob, originalType);
                        if (converted instanceof AbstractPiglin piglin) piglin.setImmuneToZombification(true);
                        if (converted != null) return;
                    }
                } else if (mob.getType() == EntityType.ZOGLIN) {
                    Mob converted = MobConversions.convertTo(mob, EntityType.HOGLIN);
                    if (converted instanceof Hoglin hoglin) {
                        hoglin.setImmuneToZombification(true);
                        return;
                    }
                }
            } else if (source.is(EntropyDamageTypes.CURSED_FIRE)) {
                if (mob instanceof AbstractPiglin piglin) {
                    ((AbstractPiglinAccessor) piglin).entropy$playConvertedSound();
                    ((AbstractPiglinAccessor) piglin).entropy$finishConversion(level);
                    return;
                } else if (mob instanceof Hoglin hoglin) {
                    mob.playSound(SoundEvents.HOGLIN_CONVERTED_TO_ZOMBIFIED, 1.0F, mob.getVoicePitch());
                    if (MobConversions.convertTo(mob, EntityType.ZOGLIN) != null) return;
                }
            }
        }
        original.call(self, source);
    }
}
