package net.entropy.mixin;

import net.entropy.blocks.EntropyCandleBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Mobs near a lit cursed candle do not rally their friends when hurt. */
@Mixin(HurtByTargetGoal.class)
public abstract class HurtByTargetGoalMixin extends TargetGoal {
    protected HurtByTargetGoalMixin(Mob mob, boolean mustSee) {
        super(mob, mustSee);
    }

    @Inject(method = "alertOthers", at = @At("HEAD"), cancellable = true, require = 0)
    private void entropy$noGroupRevenge(CallbackInfo ci) {
        if (this.mob.level() instanceof ServerLevel level
                && EntropyCandleBlock.isAffectedByCursedCandle(this.mob, this.mob.blockPosition(), level)) {
            ci.cancel();
        }
    }
}
