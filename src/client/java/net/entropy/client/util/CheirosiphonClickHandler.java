package net.entropy.client.util;

import net.entropy.network.AirblastPayload;
import net.entropy.registry.EntropyItems;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.player.LocalPlayer;

public final class CheirosiphonClickHandler {
    private CheirosiphonClickHandler() {}

    public static void init() {
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            LocalPlayer player = client.player;
            if (player == null || client.screen != null) return;
            if (!player.getMainHandItem().is(EntropyItems.CHEIROSIPHON)) return;
            while (client.options.keyAttack.consumeClick()) {
                ClientPlayNetworking.send(AirblastPayload.INSTANCE);
            }
        });
    }
}