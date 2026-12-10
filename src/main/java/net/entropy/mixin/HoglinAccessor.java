package net.entropy.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Hoglin.class)
public interface HoglinAccessor {
    @Invoker("finishConversion")
    void entropy$finishConversion(ServerLevel level);
}
