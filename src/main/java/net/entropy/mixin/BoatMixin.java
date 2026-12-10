package net.entropy.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.entropy.registry.EntropyEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = {"net.minecraft.world.entity.vehicle.boat.AbstractBoat", "net.minecraft.world.entity.vehicle.AbstractBoat"})
public abstract class BoatMixin {
    @WrapWithCondition(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;startRiding(Lnet/minecraft/world/entity/Entity;)Z"), require = 0)
    private boolean entropy$noFoulPassengers(Entity passenger, Entity vehicle) {
        return !(passenger instanceof LivingEntity living && living.hasEffect(EntropyEffects.FOULNESS));
    }
}
