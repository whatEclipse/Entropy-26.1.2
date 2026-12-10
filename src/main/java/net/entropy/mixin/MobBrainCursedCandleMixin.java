package net.entropy.mixin;

import net.entropy.blocks.EntropyCandleBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Befoul UpdateAttackTargetTaskMixin: mobs near a lit cursed candle never start attacking. In 26.1 StartAttacking is a builder lambda
 * with nothing to hook, so brain based mobs (piglins, hoglins, ...) get their attack target wiped right after their brain tick instead.
 * Goal based mobs are handled by NearestAttackableTargetGoalMixin / HurtByTargetGoalMixin.
 */
@Mixin(Mob.class)
public abstract class MobBrainCursedCandleMixin {
    @Inject(method = "tick", at = @At("TAIL"), require = 0)
    private void entropy$cursedCandleBrainTargets(CallbackInfo ci) {
        Mob self = (Mob) (Object) this;
        if (self.tickCount % 2 == 0 && self.level() instanceof ServerLevel level
                && self.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
                && EntropyCandleBlock.isAffectedByCursedCandle(self, self.blockPosition(), level)) {
            self.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
        }
    }
}
