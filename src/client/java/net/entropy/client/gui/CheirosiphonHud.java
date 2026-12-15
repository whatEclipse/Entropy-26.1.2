package net.entropy.client.gui;

import net.entropy.Entropy;
import net.entropy.attachment.HeatState;
import net.entropy.client.util.CheirosiphonClickHandler;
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
    private static final Identifier CROSSHAIR = Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "textures/gui/cheirosiphon_crosshair.png");

    private CheirosiphonHud() {}

    public static void init() {
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (graphics, deltaTracker) -> {
            Minecraft mc = Minecraft.getInstance();
            if (!isHolding(mc.player)) {
                original.extractRenderState(graphics, deltaTracker);
                return;
            }
            if (mc.screen != null || mc.options.hideGui || !mc.options.getCameraType().isFirstPerson()) return;
            render(graphics, mc.player);
        });
    }

    private static void render(GuiGraphicsExtractor graphics, LocalPlayer player) {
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

        // Leap charge (third row of the crosshair texture)
        int charge = CheirosiphonClickHandler.chargeTicks();
        if (charge > 0) {
            float chargeProgress = Math.min(1.0F, (float) charge / CheirosiphonItem.MAX_LEAP_CHARGE);
            int chargeTop = (int) (13.0F * (1.0F - chargeProgress));
            int chargeHeight = 1 + (int) (13.0F * chargeProgress);
            graphics.blit(RenderPipelines.GUI_TEXTURED, CROSSHAIR, x, y + chargeTop, 0.0F, 26 + chargeTop, 37, chargeHeight, 37, chargeHeight, 64, 64);
        }
    }

    private static boolean isHolding(LocalPlayer player) {
        return player != null
                && (player.getMainHandItem().is(EntropyItems.CHEIROSIPHON)
                || player.getOffhandItem().is(EntropyItems.CHEIROSIPHON));
    }
}