package net.entropy.mixin;

import net.entropy.blocks.EntropyCandleBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.biome.MobSpawnSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NaturalSpawner.class)
public abstract class NaturalSpawnerMixin {
    @Inject(method = {"isValidSpawnPostitionForType", "isValidSpawnPositionForType"}, at = @At("RETURN"), cancellable = true, require = 0)
    private static void entropy$wardSpawning(ServerLevel level, MobCategory category, StructureManager structures,
                                             ChunkGenerator generator, MobSpawnSettings.SpawnerData data,
                                             BlockPos.MutableBlockPos pos, double distance, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && category == MobCategory.MONSTER && EntropyCandleBlock.isAffectedByWardingCandle(pos, level)) {
            cir.setReturnValue(false);
        }
    }
}
