package net.entropy.client.spectrecles;

import net.entropy.items.SpectreclesItem;
import net.entropy.network.LensHotspotPayload;
import net.entropy.network.SpectreclesCyclePayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.world.InteractionHand;

public final class SpectreclesClient {
    private SpectreclesClient() {}

    public static void init() {
        ClientPreAttackCallback.EVENT.register((client, player, clickCount) -> {
            var stack = player.getItemInHand(InteractionHand.MAIN_HAND);
            if (stack.getItem() instanceof SpectreclesItem && SpectreclesItem.getLenses(stack).size() >= 2) {
                if (clickCount > 0) ClientPlayNetworking.send(new SpectreclesCyclePayload());
                return true;
            }
            return false;
        });

        ClientPlayNetworking.registerGlobalReceiver(LensHotspotPayload.TYPE, (payload, context) ->
                context.client().execute(() ->
                        HotspotManager.addHotspot(context.client(), payload.foreboding(), payload.pos())));

        SpectreclesOverlay.init();
        TrackingManager.init();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            HotspotManager.tick(client);
            TrackingManager.tick(client);
            SpectreclesOverlay.tick(client);
        });
    }
}
