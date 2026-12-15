package net.entropy.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.entropy.util.MansionProcessors;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Pseudo
@Mixin(targets = "net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces$MansionPiecePlacer")
public abstract class WoodlandMansionMixin {
    @WrapOperation(method = "createMansion", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", ordinal = 3), require = 0)
    private boolean entropy$southProcessors(List<Object> list, Object piece, Operation<Boolean> original) {
        return original.call(list, entropy$withProcessor(piece));
    }

    @WrapOperation(method = "createMansion", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", ordinal = 4), require = 0)
    private boolean entropy$westProcessors(List<Object> list, Object piece, Operation<Boolean> original) {
        return original.call(list, entropy$withProcessor(piece));
    }

    @WrapOperation(method = "addEntrance", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"), require = 0)
    private boolean entropy$entranceProcessors(List<Object> list, Object piece, Operation<Boolean> original) {
        return original.call(list, entropy$withProcessor(piece));
    }

    private static Object entropy$withProcessor(Object piece) {
        MansionProcessors.addTo(piece);
        return piece;
    }
}
