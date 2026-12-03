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

/** Lit warding candles stop natural monster spawning within 16 blocks. */
@Mixin(NaturalSpawner.class)
public abstract class NaturalSpawnerMixin {
    // "Postition" is a typo in Mojang's own name; the second spelling is kept in case it gets fixed.
    @Inject(method = {"isValidSpawnPostitionForType", "isValidSpawnPositionForType"}, at = @At("RETURN"), cancellable = true, require = 0)
    private static void entropy$wardSpawning(ServerLevel level, MobCategory category, StructureManager structures,
                                             ChunkGenerator generator, MobSpawnSettings.SpawnerData data,
                                             BlockPos.MutableBlockPos pos, double distance, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && category == MobCategory.MONSTER && EntropyCandleBlock.isAffectedByWardingCandle(pos, level)) {
            cir.setReturnValue(false);
        }
    }
}
