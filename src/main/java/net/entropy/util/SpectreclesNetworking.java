package net.entropy.util;

import net.entropy.blocks.EntropyCandleBlock;
import net.entropy.items.SpectreclesItem;
import net.entropy.network.LensHotspotPayload;
import net.entropy.network.SpectreclesCyclePayload;
import net.entropy.registry.EntropyCriteria;
import net.entropy.registry.EntropyItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Direction;

import java.util.Optional;

public final class SpectreclesNetworking {
    private SpectreclesNetworking() {}

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(SpectreclesCyclePayload.TYPE, SpectreclesCyclePayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(LensHotspotPayload.TYPE, LensHotspotPayload.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(SpectreclesCyclePayload.TYPE, (payload, context) ->
                context.server().execute(() -> {
                    ServerPlayer player = context.player();
                    ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
                    if (stack.getItem() instanceof SpectreclesItem) {
                        SpectreclesItem.cycle(player, stack);
                    }
                }));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (player.isUsingItem()) tickUsing(player, player.getUseItem());
            }
        });
    }

    private static void tickUsing(ServerPlayer player, ItemStack stack) {
        if (!(stack.getItem() instanceof SpectreclesItem)) return;
        Optional<ItemStack> active = SpectreclesItem.getActiveLens(stack);
        if (active.isEmpty()) {
            EntropyCriteria.USING_SPECTRECLES.trigger(player, ItemStack.EMPTY);
            return;
        }
        ItemStack lens = active.get();
        EntropyCriteria.USING_SPECTRECLES.trigger(player, lens);

        boolean foreboding = lens.is(EntropyItems.FOREBODING_LENS);
        boolean behavioural = lens.is(EntropyItems.BEHAVIOURAL_LENS);
        if (!foreboding && !behavioural) return;

        ServerLevel level = (ServerLevel) player.level();
        for (int i = 0; i < 16; i++) {
            BlockPos pos = BlockPos.containing(
                    player.getX() + player.getRandom().nextGaussian() * 8,
                    player.getY() + player.getRandom().nextGaussian() * 8,
                    player.getZ() + player.getRandom().nextGaussian() * 8);
            if (foreboding) {
                if (blockAllowsSpawning(level, pos) && Monster.isDarkEnoughToSpawn(level, pos, level.getRandom())
                        && isSpaceEmpty(level, pos)
                        && !EntropyCandleBlock.isAffectedByWardingCandle(pos, level)
                        && hasMonsterSpawnEntries(level, pos)) {
                    ServerPlayNetworking.send(player, new LensHotspotPayload(pos, true));
                    break;
                }
            } else {
                BlockState state = level.getBlockState(pos);
                BlockPos below = pos.below();
                if (state.getCollisionShape(level, pos).isEmpty()
                        && level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)
                        && !EntropyCandleBlock.isAffectedByCursedCandle(pos, level)) {
                    ServerPlayNetworking.send(player, new LensHotspotPayload(pos, false));
                    break;
                }
            }
        }
    }

    private static boolean hasMonsterSpawnEntries(ServerLevel level, BlockPos pos) {
        if (level.getFluidState(pos).is(FluidTags.WATER)) return false;
        var pool = level.getChunkSource().getGenerator()
                .getMobsAt(level.getBiome(pos), level.structureManager(), MobCategory.MONSTER, pos);
        return !pool.isEmpty();
    }

    private static boolean isSpaceEmpty(ServerLevel level, BlockPos pos) {
        return level.noCollision(new AABB(pos.getX() + 0.1, pos.getY(), pos.getZ() + 0.1,
                pos.getX() + 0.9, pos.getY() + 0.9, pos.getZ() + 0.9));
    }

    private static boolean blockAllowsSpawning(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.is(BlockTags.PREVENT_MOB_SPAWNING_INSIDE) || state.isSignalSource()) return false;
        BlockPos below = pos.below();
        return level.getBlockState(below).isValidSpawn(level, below, EntityType.PLAYER);
    }
}
