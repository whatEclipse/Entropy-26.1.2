package net.entropy.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

public final class MobConversions {
    private MobConversions() {}

    public static Mob convertTo(Mob from, EntityType<?> type) {
        if (!(from.level() instanceof ServerLevel level)) return null;
        if (!(type.create(level, EntitySpawnReason.CONVERSION) instanceof Mob to)) return null;
        to.snapTo(from.position(), from.getYRot(), from.getXRot()); // older name: copyPosition(from)
        to.setBaby(from.isBaby());
        to.setNoAi(from.isNoAi());
        if (from.hasCustomName()) {
            to.setCustomName(from.getCustomName());
            to.setCustomNameVisible(from.isCustomNameVisible());
        }
        if (from.isPersistenceRequired()) to.setPersistenceRequired();
        to.setInvulnerable(from.isInvulnerable());
        to.setSilent(from.isSilent());
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = from.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                to.setItemSlot(slot, stack.copy());
                to.setDropChance(slot, from.getDropChances().byEquipment(slot));
                stack.setCount(0);
            }
        }
        level.addFreshEntity(to);
        if (from.isPassenger()) {
            Entity vehicle = from.getVehicle();
            from.stopRiding();
            to.startRiding(vehicle, true, false);
        }
        from.discard();
        return to;
    }
}
