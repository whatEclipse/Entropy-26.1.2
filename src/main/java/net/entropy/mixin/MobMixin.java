package net.entropy.mixin;

import net.entropy.registry.EntropyEffects;
import net.entropy.util.BlotConversion;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EntityReference;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(Mob.class)
public abstract class MobMixin extends LivingEntity {
    @Shadow @Final protected GoalSelector targetSelector;

    protected MobMixin(net.minecraft.world.entity.EntityType<? extends LivingEntity> type, net.minecraft.world.level.Level level) {
        super(type, level);
    }

    @Inject(method = "isSunBurnTick", at = @At("RETURN"), cancellable = true)
    private void entropy$blindedByLight(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && !isOnFire() && !hasCustomName() && tickCount % 40 == 0
                && level().getNearestPlayer(getX(), getY(), getZ(), 24.0D,
                e -> e instanceof Player p && p.hasEffect(EntropyEffects.LUMENANCE)) != null) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "dropCustomDeathLoot", at = @At("HEAD"), require = 0)
    private void entropy$dropSkulls(net.minecraft.server.level.ServerLevel level, net.minecraft.world.damagesource.DamageSource source, boolean playerKill, CallbackInfo ci) {
        if (source.getEntity() instanceof net.minecraft.world.entity.monster.Creeper creeper && creeper.isPowered()
                && !net.entropy.util.ChargedCreeperHeads.VANILLA.contains(getType())
                && net.entropy.util.ChargedCreeperHeads.TYPE_TO_SKULL.containsKey(getType())
                && net.entropy.util.ChargedCreeperHeads.claim(creeper)) {
            spawnAtLocation(level, new net.minecraft.world.item.ItemStack(net.entropy.util.ChargedCreeperHeads.TYPE_TO_SKULL.get(getType())));
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void entropy$tick(CallbackInfo ci) {
        Mob self = (Mob) (Object) this;
        if (level().isClientSide()) return;
        BlotConversion.serverTick(self);
        if (tickCount % 40 != 0) return;

        boolean reactive = self instanceof Monster || self instanceof NeutralMob
                || targetSelector.getAvailableGoals().stream().anyMatch(g -> g.getGoal() instanceof HurtByTargetGoal);
        if (!reactive || self.getTarget() != null) return;
        List<LivingEntity> fouled = level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(16.0D),
                e -> e.hasEffect(EntropyEffects.FOULNESS));
        LivingEntity target = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity e : fouled) {
            if (e == self || !self.canAttack(e)) continue;
            double d = self.distanceToSqr(e);
            if (d < best) { best = d; target = e; }
        }
        if (target == null) return;
        self.setTarget(target);
        if (self.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)) { // intermediary field_22355 (same constant Warden uses with a LivingEntity value)
            self.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, target);
        }
        self.setLastHurtByMob(target);
        self.setLastHurtMob(target);
        if (self instanceof NeutralMob neutral) {
            neutral.setTarget(target);
            neutral.setPersistentAngerTarget(EntityReference.of(target));
        }
    }
}
