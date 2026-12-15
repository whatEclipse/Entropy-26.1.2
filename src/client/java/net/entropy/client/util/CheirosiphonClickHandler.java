package net.entropy.client.util;

import net.entropy.items.weapons.CheirosiphonItem;
import net.entropy.network.AirblastPayload;
import net.entropy.registry.EntropyEnchantments;
import net.entropy.registry.EntropyItems;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

public final class CheirosiphonClickHandler {
    private static int heldTicks;

    private CheirosiphonClickHandler() {}

    public static int chargeTicks() {
        return heldTicks;
    }

    public static void init() {
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            LocalPlayer player = client.player;
            if (player == null || client.screen != null) {
                heldTicks = 0;
                return;
            }
            ItemStack held = player.getMainHandItem();
            if (!held.is(EntropyItems.CHEIROSIPHON)) {
                heldTicks = 0;
                return;
            }

            boolean leap = EntropyEnchantments.level(player.registryAccess(), EntropyEnchantments.LEAP, held) > 0;
            if (!leap) {
                heldTicks = 0;
                while (client.options.keyAttack.consumeClick()) {
                    ClientPlayNetworking.send(AirblastPayload.INSTANT);
                }
                return;
            }

            while (client.options.keyAttack.consumeClick()) {
            }
            if (client.options.keyAttack.isDown()) {
                if (heldTicks < CheirosiphonItem.MAX_LEAP_CHARGE) heldTicks++;
            } else if (heldTicks > 0) {
                ClientPlayNetworking.send(new AirblastPayload(heldTicks));
                heldTicks = 0;
            }
        });
    }
}
