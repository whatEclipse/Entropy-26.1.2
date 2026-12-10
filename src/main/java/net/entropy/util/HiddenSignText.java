package net.entropy.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.entropy.network.UpdateSignHiddenTextPayload;
import net.entropy.registry.EntropyAttachments;
import net.entropy.registry.EntropyItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.SignBlockEntity;

import java.util.ArrayList;
import java.util.List;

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

    private static final class PendingOpen {
        final ServerPlayer player;
        final BlockPos pos;
        int ticks = 3;
        PendingOpen(ServerPlayer player, BlockPos pos) { this.player = player; this.pos = pos; }
    }
    private static final List<PendingOpen> PENDING_OPEN = new ArrayList<>();

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> PENDING_OPEN.removeIf(p -> {
            if (--p.ticks > 0) return false;
            if (p.player.isRemoved() || p.player.hasDisconnected()) return true;
            var level = p.player.level();
            if (level.hasChunkAt(p.pos) && level.getBlockEntity(p.pos) instanceof SignBlockEntity sign
                    && sign.getAttachedOrElse(EntropyAttachments.HIDDEN_SIGN_TEXT, Data.EMPTY).editing()) {
                p.player.openTextEdit(sign, true);
            }
            return true;
        }));

        PayloadTypeRegistry.serverboundPlay().register(UpdateSignHiddenTextPayload.TYPE, UpdateSignHiddenTextPayload.STREAM_CODEC);

        // Server receiver: store the 4 lines as literal text (Befoul UpdateSignHiddenTextC2SPacket handler).
        ServerPlayNetworking.registerGlobalReceiver(UpdateSignHiddenTextPayload.TYPE, (payload, context) -> context.server().execute(() -> {
            ServerPlayer player = context.player();
            var level = player.level();
            if (!level.hasChunkAt(payload.pos())) return;
            if (!(level.getBlockEntity(payload.pos()) instanceof SignBlockEntity sign)) return;
            Data current = sign.getAttachedOrElse(EntropyAttachments.HIDDEN_SIGN_TEXT, Data.EMPTY);
            if (!current.editing() || sign.playerIsTooFarAwayToEdit(player.getUUID())) return;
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
            return InteractionResult.SUCCESS;
        });
    }

    private HiddenSignText() {}
}