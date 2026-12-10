package net.entropy.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.entropy.registry.EntropyItems;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 10% of vindicators (and raid-wave vindicators) wield a cursed cleaver; woodland mansion vindicators do so half the time. */
@Mixin(Vindicator.class)
public abstract class VindicatorMixin {
    // Yarn initEquipment == Mojang populateDefaultEquipmentSlots
    @Inject(method = "populateDefaultEquipmentSlots", at = @At("HEAD"), cancellable = true, require = 0)
    private void entropy$addCleaver(RandomSource random, DifficultyInstance difficulty, CallbackInfo ci) {
        if (random.nextFloat() < 0.1F) {
            Vindicator self = (Vindicator) (Object) this;
            self.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(EntropyItems.CURSED_CLEAVER));
            self.setDropChance(EquipmentSlot.MAINHAND, 0.5F);
            ci.cancel();
        }
    }

    // Yarn addBonusForWave == Mojang applyRaidBuffs
    @WrapOperation(method = "applyRaidBuffs", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/monster/illager/Vindicator;setItemSlot(Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/item/ItemStack;)V"),
            require = 0)
    private void entropy$equipCursedCleaver(Vindicator self, EquipmentSlot slot, ItemStack stack, Operation<Void> original) {
        original.call(self, slot, self.getRandom().nextFloat() < 0.1F ? new ItemStack(EntropyItems.CURSED_CLEAVER) : stack);
    }

    /** Befoul WoodlandMansionPieceMixin#setVindicatorLoot: vindicators placed by the mansion (structure spawn) get a cursed cleaver 50% of the time. */
    @Inject(method = "finalizeSpawn", at = @At("RETURN"), require = 0)
    private void entropy$mansionCleaver(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason,
                                        SpawnGroupData data, CallbackInfoReturnable<SpawnGroupData> cir) {
        if (reason == EntitySpawnReason.STRUCTURE) {
            Vindicator self = (Vindicator) (Object) this;
            if (self.getRandom().nextFloat() < 0.5F) {
                self.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(EntropyItems.CURSED_CLEAVER));
                self.setDropChance(EquipmentSlot.MAINHAND, 0.5F);
            }
        }
    }
}
