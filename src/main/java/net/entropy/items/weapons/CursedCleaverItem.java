package net.entropy.items.weapons;

import net.entropy.registry.EntropyEffects;
import net.entropy.registry.EntropyItems;
import net.entropy.registry.EntropyTags;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.entropy.Entropy;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;

/**
 * Netherite-tier axe that blinds targets with obscurity and harvests lard / rotten lard / cursed yarn
 * from certain mobs (the entity tags decide which loot table applies).
 */
public class CursedCleaverItem extends AxeItem {
    public CursedCleaverItem(Properties properties) {
        super(ToolMaterial.NETHERITE, 3.0F, -2.4F, properties);
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        target.addEffect(new MobEffectInstance(EntropyEffects.OBSCURITY, 100));
        super.hurtEnemy(stack, target, attacker);
    }


    private record Head(Supplier<Item> item, float chance) {}

    private static final Map<EntityType<?>, Head> HEADS = Map.of(
            EntityType.DROWNED, new Head(() -> EntropyItems.DROWNED_HEAD, 0.1F),
            EntityType.HOGLIN, new Head(() -> EntropyItems.HOGLIN_HEAD, 0.1F),
            EntityType.HUSK, new Head(() -> EntropyItems.HUSK_HEAD, 0.1F),
            EntityType.STRAY, new Head(() -> EntropyItems.STRAY_SKULL, 0.1F),
            EntityType.WARDEN, new Head(() -> EntropyItems.WARDEN_HEAD, 1.0F),
            EntityType.ZOGLIN, new Head(() -> EntropyItems.ZOGLIN_HEAD, 1.0F),
            EntityType.ZOMBIE_VILLAGER, new Head(() -> EntropyItems.ZOMBIE_VILLAGER_HEAD, 0.25F),
            EntityType.ZOMBIFIED_PIGLIN, new Head(() -> EntropyItems.ZOMBIFIED_PIGLIN_HEAD, 0.1F));

    private static ResourceKey<LootTable> table(String name) {
        return ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "entities/cursed_cleaver/" + name));
    }

    public static void registerEvents() {
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (!(source.getEntity() instanceof LivingEntity attacker)) return;
            if (!attacker.getMainHandItem().is(EntropyItems.CURSED_CLEAVER)) return;
            if (!(entity.level() instanceof ServerLevel level)) return;

            EntityType<?> type = entity.getType();
            roll(level, entity, source, type, EntropyTags.DROPS_LARD, "lard");
            roll(level, entity, source, type, EntropyTags.DROPS_EXTRA_LARD, "lard_extra");
            roll(level, entity, source, type, EntropyTags.DROPS_ROTTEN_LARD, "rotten_lard");
            roll(level, entity, source, type, EntropyTags.DROPS_EXTRA_ROTTEN_LARD, "rotten_lard_extra");
            roll(level, entity, source, type, EntropyTags.DROPS_CURSED_YARN, "cursed_yarn");
            Head head = HEADS.get(type);
            if (head != null && entity.getRandom().nextFloat() < head.chance()) {
                entity.spawnAtLocation(level, new ItemStack(head.item().get()));
            }
        });
    }

    private static void roll(ServerLevel level, LivingEntity entity, net.minecraft.world.damagesource.DamageSource source,
                             EntityType<?> type, TagKey<EntityType<?>> tag, String tableName) {
        if (!BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(type).is(tag)) return ;
        LootTable lootTable = level.getServer().reloadableRegistries().getLootTable(table(tableName));
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, entity)
                .withParameter(LootContextParams.ORIGIN, entity.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, source)
                .create(LootContextParamSets.ENTITY);
        lootTable.getRandomItems(params).forEach(stack -> entity.spawnAtLocation(level, stack));
    }
}
