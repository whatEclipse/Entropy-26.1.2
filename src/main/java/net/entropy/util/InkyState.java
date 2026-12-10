package net.entropy.util;

import net.entropy.registry.EntropyAttachments;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class InkyState {
    public static final int DRIP_TICKS = 40;

    private InkyState() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) tick(player);
        });
    }

    public static boolean isInky(Player player) {
        return player.getAttachedOrElse(EntropyAttachments.INKY_TICKS, 0) > 0;
    }

    public static void onInkCollision(Player player) {
        player.setAttached(EntropyAttachments.INKY_TICKS, DRIP_TICKS);
    }

    private static void tick(ServerPlayer player) {
        int ticks = player.getAttachedOrElse(EntropyAttachments.INKY_TICKS, 0);
        if (ticks <= 0) return;
        if (!player.isSpectator() && !player.getAbilities().instabuild && player.getAbilities().flying) {
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
        }
        if (player.isInLava() || player.isInWater()) {
            player.setAttached(EntropyAttachments.INKY_TICKS, 0);
            return;
        }
        player.setAttached(EntropyAttachments.INKY_TICKS, ticks - 1);
        if (player.level() instanceof ServerLevel level && ticks % 2 == 0) {
            level.sendParticles(net.entropy.particles.EntropyParticles.FALLING_INK, player.getRandomX(0.5), player.getY() + player.getRandom().nextDouble() * player.getBbHeight() * 0.8, player.getRandomZ(0.5), 1, 0, 0, 0, 0);
        }
    }
}