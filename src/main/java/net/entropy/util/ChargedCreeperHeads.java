package net.entropy.util;

import net.entropy.registry.EntropyItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

import java.util.Map;
import java.util.Set;

public final class ChargedCreeperHeads {
    public static final Map<EntityType<?>, Item> TYPE_TO_SKULL = Map.of(
            EntityType.DROWNED, EntropyItems.DROWNED_HEAD,
            EntityType.HOGLIN, EntropyItems.HOGLIN_HEAD,
            EntityType.HUSK, EntropyItems.HUSK_HEAD,
            EntityType.STRAY, EntropyItems.STRAY_SKULL,
            EntityType.WARDEN, EntropyItems.WARDEN_HEAD,
            EntityType.ZOGLIN, EntropyItems.ZOGLIN_HEAD,
            EntityType.ZOMBIE_VILLAGER, EntropyItems.ZOMBIE_VILLAGER_HEAD,
            EntityType.ZOMBIFIED_PIGLIN, EntropyItems.ZOMBIFIED_PIGLIN_HEAD);

    public static final Set<EntityType<?>> VANILLA = Set.of(EntityType.ZOMBIE, EntityType.SKELETON, EntityType.WITHER_SKELETON, EntityType.CREEPER, EntityType.PIGLIN);

    private static final java.util.Map<java.util.UUID, Long> LAST_DROP = new java.util.WeakHashMap<>();

    public static boolean claim(net.minecraft.world.entity.monster.Creeper creeper) {
        long now = creeper.level().getGameTime();
        Long last = LAST_DROP.put(creeper.getUUID(), now);
        return last == null || last != now;
    }

    private ChargedCreeperHeads() {}
}
