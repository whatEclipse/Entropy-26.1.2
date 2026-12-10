package net.entropy.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractPiglin.class)
public interface AbstractPiglinAccessor {
    @Invoker("finishConversion")
    void entropy$finishConversion(ServerLevel level);

    @Invoker("playConvertedSound")
    void entropy$playConvertedSound();
}
