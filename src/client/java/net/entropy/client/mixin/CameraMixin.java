package net.entropy.client.mixin;

import net.entropy.blocks.InkBlock;
import net.entropy.client.InkSubmersion;
import net.entropy.registry.EntropyBlocks;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Arrays;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Inject(method = "getFluidInCamera", at = @At("RETURN"), cancellable = true)
    private void entropy$inkIsPowderSnow(CallbackInfoReturnable<FogType> cir) {
        FogType type = cir.getReturnValue();
        if (type != FogType.NONE) {
            if (type == FogType.POWDER_SNOW) InkSubmersion.active = false;
            return;
        }
        InkSubmersion.active = false;
        Camera self = (Camera) (Object) this;
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || !self.isInitialized()) return;
        Camera.NearPlane plane = self.getNearPlane((float) (int) Minecraft.getInstance().options.fov().get());
        for (Vec3 point : Arrays.asList(plane.getPointOnPlane(0.0F, 0.0F), plane.getTopLeft(), plane.getTopRight(), plane.getBottomLeft(), plane.getBottomRight())) {
            Vec3 offsetPos = self.position().add(point);
            BlockPos checkPos = BlockPos.containing(offsetPos);
            BlockState state = level.getBlockState(checkPos);
            if (state.is(EntropyBlocks.INK) && self.position().y() < checkPos.getY() + state.getValue(InkBlock.LAYERS) / 8.0F + 0.0625F) {
                InkSubmersion.active = true;
                cir.setReturnValue(FogType.POWDER_SNOW);
                return;
            }
        }
    }
}
