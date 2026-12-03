package net.entropy.mixin;

import net.entropy.blocks.EntropyCandleBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Mobs near a lit cursed candle never pick a target. */
@Mixin(NearestAttackableTargetGoal.class)
public abstract class NearestAttackableTargetGoalMixin extends TargetGoal {
    protected NearestAttackableTargetGoalMixin(Mob mob, boolean mustSee) {
        super(mob, mustSee);
    }

    @Inject(method = "canUse", at = @At("RETURN"), cancellable = true, require = 0)
    private void entropy$accursed(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && this.mob.level() instanceof ServerLevel level
                && EntropyCandleBlock.isAffectedByCursedCandle(this.mob, this.mob.blockPosition(), level)) {
            cir.setReturnValue(false);
        }
    }
}
