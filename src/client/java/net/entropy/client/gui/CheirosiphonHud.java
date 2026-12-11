package net.entropy.client.gui;

import net.entropy.Entropy;
import net.entropy.attachment.HeatState;
import net.entropy.items.weapons.CheirosiphonItem;
import net.entropy.registry.EntropyAttachments;
import net.entropy.registry.EntropyItems;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class CheirosiphonHud {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath(Entropy.MOD_ID,"cheirosiphon_heat");
    private static final Identifier CROSSHAIR = Identifier.fromNamespaceAndPath(Entropy.MOD_ID,"textures/gui/cheirosiphon_crosshair.png");

    private CheirosiphonHud() {}

    public static void init() {
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (graphics, deltaTracker) -> {
            if (!isHolding(Minecraft.getInstance().player)) {
                original.extractRenderState(graphics, deltaTracker);
            }
        });
        HudElementRegistry.addLast(HUD_ID, CheirosiphonHud::render);
    }

    private static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.options.hideGui || !isHolding(player)) return;
        if (!mc.options.getCameraType().isFirstPerson()) return;
        if (!player.getMainHandItem().is(EntropyItems.CHEIROSIPHON) && !player.getOffhandItem().is(EntropyItems.CHEIROSIPHON)) return;

        int x = graphics.guiWidth() / 2 - 18;
        int y = graphics.guiHeight() / 2 - 6;
        graphics.blit(RenderPipelines.GUI_TEXTURED, CROSSHAIR, x, y, 0.0F, 0.0F, 37, 13, 37, 13, 64, 64);

        HeatState state = player.getAttachedOrElse(EntropyAttachments.HEAT, HeatState.IDLE);
        float progress = Math.min(1.0F, (float) state.heat() / CheirosiphonItem.MAX_HEAT);
        int height1 = (int) (13.0F * (1.0F - progress));
        int height2 = progress == 0.0F ? 0 : 1 + (int) (13.0F * progress);
        if (height2 > 0) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, CROSSHAIR, x, y + height1, 0.0F, 13 + height1, 37, height2, 37, height2, 64, 64);
        }
    }

    private static boolean isHolding(LocalPlayer player) {
        return player != null
                && (player.getMainHandItem().is(EntropyItems.CHEIROSIPHON)
                || player.getOffhandItem().is(EntropyItems.CHEIROSIPHON));
    }
}