package net.entropy.registry;

import net.entropy.Entropy;
import net.entropy.entity.projectile.CheirosiphonFlameEntity;
import net.entropy.entity.projectile.GhastlyFireballEntity;
import net.entropy.entity.projectile.ThrownAtlanTridentEntity;
import net.entropy.entity.projectile.BloodScytheEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import java.util.LinkedHashMap;
import java.util.Map;
import net.entropy.entity.SeatEntity;
import net.entropy.entity.BlotEntity;
import net.entropy.entity.BlotHeadEntity;

public class EntropyEntities {

    public static final Map<EntityType<? extends Entity>, Identifier> ENTITIES = new LinkedHashMap<>();

    public static final EntityType<BloodScytheEntity> BLOOD_SCYTHE = create("blood_scythe",
            EntityType.Builder.<BloodScytheEntity>of(BloodScytheEntity::new, MobCategory.MISC)
                    .noSave()
                    .sized(5.0F, 0.2F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "blood_scythe")))
    );

    public static final EntityType<ThrownAtlanTridentEntity> THROWN_ATLAN_TRIDENT = create("thrown_atlan_trident",
            EntityType.Builder.<ThrownAtlanTridentEntity>of(ThrownAtlanTridentEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "thrown_atlan_trident"))
    ));

    public static final EntityType<SeatEntity> SEAT = create("seat",
            EntityType.Builder.<SeatEntity>of(SeatEntity::new, MobCategory.MISC)
                    .sized(0.0F, 0.0F)
                    .clientTrackingRange(10)
                    .updateInterval(20)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "seat"))));

    public static final EntityType<BlotEntity> BLOT = create("blot",
            EntityType.Builder.<BlotEntity>of(BlotEntity::new, MobCategory.CREATURE)
                    .sized(0.75F, 1.5F)
                    .clientTrackingRange(10)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "blot"))));

    public static final EntityType<BlotHeadEntity> BLOT_HEAD = create("blot_head",
            EntityType.Builder.<BlotHeadEntity>of(BlotHeadEntity::new, MobCategory.MISC)
                    .sized(0.75F, 0.4375F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "blot_head"))));

    public static final EntityType<CheirosiphonFlameEntity> CHEIROSIPHON_FLAME = create("cheirosiphon_flame",
            EntityType.Builder.<CheirosiphonFlameEntity>of(CheirosiphonFlameEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .fireImmune()
                    .noSave()
                    .clientTrackingRange(8)
                    .updateInterval(2)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Entropy.MOD_ID,"cheirosiphon_flame"))));

    public static final EntityType<GhastlyFireballEntity> GHASTLY_FIREBALL = create("ghastly_fireball",
            EntityType.Builder.<GhastlyFireballEntity>of(GhastlyFireballEntity::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .fireImmune()
                    .noSave()
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "ghastly_fireball"))));

    private static <T extends EntityType<? extends Entity>> T create(String name, T entity) {
        ENTITIES.put(entity, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, name));
        return entity;
    }

    public static void initialize() {
        ENTITIES.forEach((entityType, id) -> Registry.register(BuiltInRegistries.ENTITY_TYPE, id, entityType));

    }
}