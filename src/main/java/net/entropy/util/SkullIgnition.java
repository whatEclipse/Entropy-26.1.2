package net.entropy.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.entropy.entity.BlotEntity;
import net.entropy.entity.BlotHeadEntity;
import net.entropy.entity.BlotState;
import net.entropy.registry.EntropyAttachments;
import net.entropy.registry.EntropyBlocks;
import net.entropy.registry.EntropyEntities;
import net.entropy.sounds.EntropySounds;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public final class SkullIgnition {
    public static final int DELAY = 60;

    public record Data(boolean ignited, int spawning, Optional<UUID> player) {
        public static final Data IDLE = new Data(false, DELAY, Optional.empty());
        public static final Codec<Data> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.BOOL.optionalFieldOf("ignited", false).forGetter(Data::ignited),
                Codec.INT.optionalFieldOf("spawning", DELAY).forGetter(Data::spawning),
                UUIDUtil.CODEC.optionalFieldOf("player").forGetter(Data::player)).apply(i, Data::new));
    }

    public static final Map<Block, EntityType<?>> SKULL_TO_TYPE = new java.util.LinkedHashMap<>();
    private static final Set<SkullBlockEntity> ACTIVE = new HashSet<>();

    private SkullIgnition() {}

    private static void put(EntityType<?> type, Block... blocks) {
        for (Block b : blocks) SKULL_TO_TYPE.put(b, type);
    }

    public static void register() {
        put(EntityType.DROWNED, EntropyBlocks.DROWNED_HEAD, EntropyBlocks.DROWNED_WALL_HEAD);
        put(EntityType.HUSK, EntropyBlocks.HUSK_HEAD, EntropyBlocks.HUSK_WALL_HEAD);
        put(EntityType.STRAY, EntropyBlocks.STRAY_SKULL, EntropyBlocks.STRAY_WALL_SKULL);
        put(EntityType.ZOMBIFIED_PIGLIN, EntropyBlocks.ZOMBIFIED_PIGLIN_HEAD, EntropyBlocks.ZOMBIFIED_PIGLIN_WALL_HEAD);
        put(EntityType.ZOMBIE_VILLAGER, EntropyBlocks.ZOMBIE_VILLAGER_HEAD, EntropyBlocks.ZOMBIE_VILLAGER_WALL_HEAD);
        put(EntityType.WARDEN, EntropyBlocks.WARDEN_HEAD, EntropyBlocks.WARDEN_WALL_HEAD);
        put(EntropyEntities.BLOT, EntropyBlocks.BLOT_HEAD, EntropyBlocks.BLOT_WALL_HEAD);
        put(EntityType.CREEPER, Blocks.CREEPER_HEAD, Blocks.CREEPER_WALL_HEAD);
        put(EntityType.ZOMBIE, Blocks.ZOMBIE_HEAD, Blocks.ZOMBIE_WALL_HEAD);
        put(EntityType.SKELETON, Blocks.SKELETON_SKULL, Blocks.SKELETON_WALL_SKULL);
        put(EntityType.WITHER_SKELETON, Blocks.WITHER_SKELETON_SKULL, Blocks.WITHER_SKELETON_WALL_SKULL);

        ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register((be, level) -> {
            if (be instanceof SkullBlockEntity skull && data(skull).ignited()) ACTIVE.add(skull);
        });
        ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((be, level) -> {
            if (be instanceof SkullBlockEntity skull) ACTIVE.remove(skull);
        });
        ServerTickEvents.END_LEVEL_TICK.register(SkullIgnition::tick);

        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (!player.getItemInHand(hand).is(Items.FLINT_AND_STEEL) || player.isSecondaryUseActive()) return InteractionResult.PASS;
            if (level.getBlockEntity(hit.getBlockPos()) instanceof SkullBlockEntity skull && SKULL_TO_TYPE.containsKey(skull.getBlockState().getBlock())) {
                if (!level.isClientSide()) ignite(skull, player);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });
    }

    public static void registerDispenser() {
        var previous = DispenserBlock.DISPENSER_REGISTRY.get(Items.FLINT_AND_STEEL); // 26.1 name/shape guessed
        DispenserBlock.registerBehavior(Items.FLINT_AND_STEEL, (source, stack) -> {
            ServerLevel level = source.level();
            BlockPos target = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
            if (level.getBlockEntity(target) instanceof SkullBlockEntity skull && SKULL_TO_TYPE.containsKey(skull.getBlockState().getBlock())) {
                ignite(skull, null);
                stack.hurtAndBreak(1, level, null, i -> {});
                return stack;
            }
            for (BlotHeadEntity head : level.getEntitiesOfClass(BlotHeadEntity.class, new AABB(target), EntitySelector.ENTITY_STILL_ALIVE)) {
                if (!head.isIgnited()) {
                    head.ignite(null);
                    stack.hurtAndBreak(1, level, null, i -> {});
                    return stack;
                }
            }
            return previous != null ? previous.dispense(source, stack) : stack;
        });
    }

    public static Data data(SkullBlockEntity skull) {
        return skull.getAttachedOrElse(EntropyAttachments.SKULL_IGNITION, Data.IDLE);
    }

    public static void ignite(SkullBlockEntity skull, Player player) {
        if (!SKULL_TO_TYPE.containsKey(skull.getBlockState().getBlock()) || data(skull).ignited()) return;
        skull.setAttached(EntropyAttachments.SKULL_IGNITION, new Data(true, DELAY, Optional.ofNullable(player).map(Player::getUUID)));
        skull.setChanged();
        ACTIVE.add(skull);
        Level level = skull.getLevel();
        if (level != null) {
            Vec3 c = Vec3.atCenterOf(skull.getBlockPos());
            level.playSound(null, c.x, c.y, c.z, EntropySounds.BLOCK_SKULL_SUMMON, SoundSource.NEUTRAL, 1.0F, 1.0F);
        }
    }

    private static void tick(ServerLevel world) {
        for (SkullBlockEntity skull : new HashSet<>(ACTIVE)) {
            if (skull.getLevel() != world) continue;
            Data d = data(skull);
            if (skull.isRemoved() || !d.ignited()) { ACTIVE.remove(skull); continue; }
            BlockPos pos = skull.getBlockPos();
            if (!world.getBlockState(pos).is(skull.getBlockState().getBlock())) {
                skull.setAttached(EntropyAttachments.SKULL_IGNITION, Data.IDLE);
                ACTIVE.remove(skull);
                continue;
            }
            Vec3 center = Vec3.atCenterOf(pos);
            for (int i = 0; i < 4; i++) {
                Vec3 dir = new Vec3(world.getRandom().nextDouble() - 0.5, world.getRandom().nextDouble() - 0.5, world.getRandom().nextDouble() - 0.5).normalize();
                Vec3 from = center.add(dir.scale(2.0));
                world.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, from.x, from.y, from.z, 0, -dir.x, -dir.y, -dir.z, 0.1);
            }
            int left = d.spawning() - 1;
            if (left > 0) {
                skull.setAttached(EntropyAttachments.SKULL_IGNITION, new Data(true, left, d.player()));
                continue;
            }
            skull.setAttached(EntropyAttachments.SKULL_IGNITION, Data.IDLE);
            ACTIVE.remove(skull);
            EntityType<?> type = SKULL_TO_TYPE.get(skull.getBlockState().getBlock());
            if (spawnEntity(world, Vec3.atBottomCenterOf(pos), type, d.player().orElse(null)) != null) {
                world.removeBlock(pos, false);
            }
        }
    }

    public static Entity spawnEntity(ServerLevel level, Vec3 pos, EntityType<?> type, UUID owner) {
        Entity entity = type.create(level, EntitySpawnReason.TRIGGERED);
        if (entity == null) return null;
        entity.snapTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
        if (entity instanceof Warden warden) {
            warden.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(pos)),
                    EntitySpawnReason.TRIGGERED, null);
        }
        if (entity instanceof TamableAnimal tamable && owner != null) {
            tamable.setOwnerReference(EntityReference.of(owner));
            tamable.setTame(true, true);
            tamable.setTarget(null);
        }
        if (entity instanceof BlotEntity blot) blot.updateState(BlotState.SPAWN);
        level.addFreshEntity(entity);
        return entity;
    }
}
