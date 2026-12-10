package net.entropy.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.entropy.registry.EntropyAttachments;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractPiglin.class)
public abstract class AbstractPiglinMixin {
    @WrapOperation(method = {"finishConversion", "zombify"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/monster/piglin/AbstractPiglin;convertTo(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/ConversionParams;Lnet/minecraft/world/entity/ConversionParams$AfterConversion;)Lnet/minecraft/world/entity/Mob;"),
            require = 0)
    private Mob entropy$saveOriginalType(AbstractPiglin self, EntityType<?> type, ConversionParams params, ConversionParams.AfterConversion<?> after, Operation<Mob> original) {
        EntityType<?> originalType = self.getType();
        Mob result = original.call(self, type, params, after);
        if (result instanceof ZombifiedPiglin zombified) {
            zombified.setAttached(EntropyAttachments.ZOMBIFIED_PIGLIN_ORIGINAL, originalType);
        }
        return result;
    }
}
