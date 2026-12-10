package net.entropy.util;

import net.entropy.entity.BlotEntity;
import net.entropy.entity.BlotState;
import net.entropy.registry.EntropyAttachments;
import net.entropy.registry.EntropyBlocks;
import net.entropy.registry.EntropyEntities;
import net.entropy.registry.EntropyTags;
import net.entropy.sounds.EntropySounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;

public final class BlotConversion {
    public static final int MAX_TICKS = 80;

    private BlotConversion() {}

    public static void serverTick(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        if (shouldConvert(mob, level)) {
            int ticks = mob.getAttachedOrElse(EntropyAttachments.BLOT_CONVERSION, 0) + 1;
            mob.setAttached(EntropyAttachments.BLOT_CONVERSION, ticks);
            if (ticks >= MAX_TICKS) convert(mob, level);
        } else if (mob.getAttachedOrElse(EntropyAttachments.BLOT_CONVERSION, 0) != 0) {
            mob.removeAttached(EntropyAttachments.BLOT_CONVERSION);
        }
    }

    public static boolean isConverting(LivingEntity e) {
        return e.getAttachedOrElse(EntropyAttachments.BLOT_CONVERSION, 0) > 0;
    }

    private static boolean shouldConvert(Mob mob, ServerLevel level) {
        if (!mob.isAlive() || mob.isInvulnerable() || mob.isRemoved() || !mob.typeHolder().is(EntropyTags.CONVERTS_TO_BLOT)) return false;
        for (var state : level.getBlockStates(mob.getBoundingBox().deflate(1.0E-6)).toList()) {
            if (state.is(EntropyBlocks.CURSED_FIRE)) return true;
        }
        return false;
    }

    private static void convert(Mob mob, ServerLevel level) {
        BlotEntity blot = EntropyEntities.BLOT.create(level, EntitySpawnReason.CONVERSION);
        if (blot == null) return;
        blot.snapTo(mob.position(), mob.getYRot(), mob.getXRot());
        blot.updateState(BlotState.SPAWN);
        blot.setNoAi(mob.isNoAi());
        if (mob.isPersistenceRequired()) blot.setPersistenceRequired();
        mob.dropPreservedEquipment(level, s -> true);
        if (mob.hasCustomName()) {
            blot.setCustomName(mob.getCustomName());
            blot.setCustomNameVisible(mob.isCustomNameVisible());
        }
        level.addFreshEntity(blot);
        if (mob.isPassenger()) {
            Entity vehicle = mob.getVehicle();
            mob.stopRiding();
            blot.startRiding(vehicle, true, false);
        }
        blot.playSound(EntropySounds.ENTITY_BLOT_CONVERT);
        mob.discard();
    }
}
