package net.entropy.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.entropy.network.UpdateSignHiddenTextPayload;
import net.entropy.registry.EntropyAttachments;
import net.entropy.registry.EntropyItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SignBlockEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class HiddenSignText {
    public record Data(boolean has, boolean editing, List<String> lines) {
        public static final Data EMPTY = new Data(false, false, List.of("", "", "", ""));
        public static final Codec<Data> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.BOOL.fieldOf("has_hidden_text").forGetter(Data::has),
                Codec.BOOL.fieldOf("editing_hidden_text").forGetter(Data::editing),
                Codec.STRING.listOf().fieldOf("texts").forGetter(Data::lines)
        ).apply(i, Data::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, Data::has,
                ByteBufCodecs.BOOL, Data::editing,
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(4)), Data::lines,
                Data::new);
    }

    private record Editing(ResourceKey<Level> dim, BlockPos pos, UUID editor) {}
    private static final List<Editing> EDITING = new ArrayList<>();

    private static final class PendingOpen {
        final ServerPlayer player;
        final BlockPos pos;
        int ticks = 3;
        PendingOpen(ServerPlayer player, BlockPos pos) { this.player = player; this.pos = pos; }
    }
    private static final List<PendingOpen> PENDING_OPEN = new ArrayList<>();

    private static void stopEditing(SignBlockEntity sign) {
        sign.setAttached(EntropyAttachments.HIDDEN_SIGN_TEXT, Data.EMPTY);
        sign.setAllowedPlayerEditor(null);
        sign.setChanged();
    }

    private static boolean finishedEditing(MinecraftServer server, Editing e) {
        ServerLevel level = server.getLevel(e.dim());
        if (level == null || !level.hasChunkAt(e.pos())) return true;   // the load hook below cleans up
        if (!(level.getBlockEntity(e.pos()) instanceof SignBlockEntity sign)) return true;
        if (!sign.getAttachedOrElse(EntropyAttachments.HIDDEN_SIGN_TEXT, Data.EMPTY).editing()) return true;
        ServerPlayer editor = server.getPlayerList().getPlayer(e.editor());
        if (editor == null || editor.level() != level || sign.playerIsTooFarAwayToEdit(e.editor())) {
            stopEditing(sign);
            return true;
        }
        return false;
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            PENDING_OPEN.removeIf(p -> {
                if (--p.ticks > 0) return false;
                if (p.player.isRemoved() || p.player.hasDisconnected()) return true;
                var level = p.player.level();
                if (level.hasChunkAt(p.pos) && level.getBlockEntity(p.pos) instanceof SignBlockEntity sign
                        && sign.getAttachedOrElse(EntropyAttachments.HIDDEN_SIGN_TEXT, Data.EMPTY).editing()) {
                    p.player.openTextEdit(sign, true);
                }
                return true;
            });
            if (server.getTickCount() % 10 == 0) {
                EDITING.removeIf(e -> finishedEditing(server, e));
            }
        });

        ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register((be, level) -> {
            if (be instanceof SignBlockEntity sign
                    && sign.getAttachedOrElse(EntropyAttachments.HIDDEN_SIGN_TEXT, Data.EMPTY).editing()) {
                stopEditing(sign);
            }
        });

        PayloadTypeRegistry.serverboundPlay().register(UpdateSignHiddenTextPayload.TYPE, UpdateSignHiddenTextPayload.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(UpdateSignHiddenTextPayload.TYPE, (payload, context) -> context.server().execute(() -> {
            ServerPlayer player = context.player();
            var level = player.level();
            if (!level.hasChunkAt(payload.pos())) return;
            if (!(level.getBlockEntity(payload.pos()) instanceof SignBlockEntity sign)) return;
            Data current = sign.getAttachedOrElse(EntropyAttachments.HIDDEN_SIGN_TEXT, Data.EMPTY);
            if (!current.editing()
                    || !player.getUUID().equals(sign.getPlayerWhoMayEdit())
                    || sign.playerIsTooFarAwayToEdit(player.getUUID())) return;
            List<String> lines = payload.lines().stream().map(s -> s.length() > 90 ? s.substring(0, 90) : s).toList();
            sign.setAttached(EntropyAttachments.HIDDEN_SIGN_TEXT, new Data(true, false, lines));
            sign.setAllowedPlayerEditor(null);
            sign.setChanged();
        }));

        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!stack.is(EntropyItems.LUMEN_SLICE)) return InteractionResult.PASS;
            if (!(level.getBlockEntity(hit.getBlockPos()) instanceof SignBlockEntity sign)) return InteractionResult.PASS;
            if (level.isClientSide() || !(player instanceof ServerPlayer sp)) return InteractionResult.SUCCESS;

            Data current = sign.getAttachedOrElse(EntropyAttachments.HIDDEN_SIGN_TEXT, Data.EMPTY);
            if (current.has()) return InteractionResult.SUCCESS; // already has hidden text: no effect

            CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(sp, hit.getBlockPos(), stack);
            if (!player.isCreative()) stack.shrink(1);
            player.awardStat(Stats.ITEM_USED.get(EntropyItems.LUMEN_SLICE));
            level.playSound(null, hit.getBlockPos(), SoundEvents.GLOW_INK_SAC_USE, SoundSource.BLOCKS, 1.0F, 1.0F); // stand-in for Befoul's lumen slice use sound
            sign.setAttached(EntropyAttachments.HIDDEN_SIGN_TEXT, new Data(false, true, Data.EMPTY.lines()));
            sign.setAllowedPlayerEditor(player.getUUID());
            PENDING_OPEN.add(new PendingOpen(sp, hit.getBlockPos()));
            EDITING.add(new Editing(level.dimension(), hit.getBlockPos().immutable(), player.getUUID()));
            return InteractionResult.SUCCESS;
        });
    }

    private HiddenSignText() {}
}