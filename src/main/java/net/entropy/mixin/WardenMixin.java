package net.entropy.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.entropy.registry.EntropyEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.warden.AngerManagement;
import net.minecraft.world.entity.monster.warden.Warden;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Warden.class)
public abstract class WardenMixin {
    // Befoul used Yarn "isEnemy"; Mojang name is canTargetEntity(Entity) — verify in 26.1.
    @Inject(method = "canTargetEntity", at = @At("HEAD"), cancellable = true, require = 0)
    private void entropy$fouled(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        Warden self = (Warden) (Object) this;
        if (entity instanceof LivingEntity living && living.hasEffect(EntropyEffects.FOULNESS)
                && living.level() == self.level()
                && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(living)
                && !living.isInvulnerable() && !living.isDeadOrDying()
                && self.level().getWorldBorder().isWithinBounds(living.getBoundingBox())) {
            cir.setReturnValue(true);
        }
    }

    @WrapOperation(method = "increaseAngerAt(Lnet/minecraft/world/entity/Entity;IZ)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/warden/AngerManagement;increaseAnger(Lnet/minecraft/world/entity/Entity;I)I"),
            require = 0)
    private int entropy$smellsAwful(AngerManagement management, Entity entity, int amount, Operation<Integer> original) {
        if (entity instanceof LivingEntity living && living.hasEffect(EntropyEffects.FOULNESS)) {
            original.call(management, entity, 800);
            Warden self = (Warden) (Object) this;
            if (self.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)) {
                self.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
                self.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, living);
                return 0;
            }
            return 800;
        }
        return original.call(management, entity, amount);
    }
}
