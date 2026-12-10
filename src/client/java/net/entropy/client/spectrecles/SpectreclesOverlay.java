package net.entropy.client.spectrecles;

import com.mojang.blaze3d.platform.NativeImage;
import net.entropy.Entropy;
import net.entropy.items.LensItem;
import net.entropy.items.SpectreclesItem;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public final class SpectreclesOverlay {
    private static final Identifier ID = Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "spectrecles_overlay");
    private static final int W = 256, H = 128;
    private static final int OPEN_TICKS = 40;

    private static DynamicTexture texture;
    private static NativeImage image;
    private static int builtFor = -1;
    private static int useTicks;

    private SpectreclesOverlay() {}

    public static void init() {
        HudElementRegistry.addFirst(ID, SpectreclesOverlay::render);
    }

    public static void tick(Minecraft mc) {
        if (mc.player != null && SpectreclesHelper.isPlayerUsingSpectrecles()) {
            if (useTicks < 10000) useTicks++;
        } else {
            useTicks = 0;
        }
    }

    private static void ensureTexture(Minecraft mc) {
        if (texture == null) {
            image = new NativeImage(NativeImage.Format.RGBA, W, H, false);
            texture = new DynamicTexture(() -> "entropy_spectrecles_overlay", image);
            mc.getTextureManager().register(ID, texture);
        }
        int step = Math.min(useTicks, OPEN_TICKS);
        if (step == builtFor) return;
        builtFor = step;
        float uTime = step / 4.0F;
        float factor = -15.0F / (uTime + 1.0F) + 16.0F;
        for (int py = 0; py < H; py++) {
            float v = (py + 0.5F) / H;
            for (int px = 0; px < W; px++) {
                float u = (px + 0.5F) / W;
                float d1 = 1.0F - (float) Math.hypot(u - 0.25F, v - 0.5F);
                float d2 = 1.0F - (float) Math.hypot(u - 0.75F, v - 0.5F);
                float dist = Math.max(d1, d2);
                float visible = Mth.clamp(factor * (dist - 0.5F), 0.0F, 1.0F);
                int alpha = Math.round((1.0F - visible) * 255.0F);
                image.setPixel(px, py, alpha << 24); // black, alpha only
            }
        }
        texture.upload();
    }

    private static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !SpectreclesHelper.isFirstPerson() || !SpectreclesHelper.isPlayerUsingSpectrecles()) return;
        ensureTexture(mc);
        int w = graphics.guiWidth();
        int h = graphics.guiHeight();

        ItemStack lens = SpectreclesItem.getActiveLens(mc.player.getUseItem()).orElse(ItemStack.EMPTY);
        if (lens.getItem() instanceof LensItem l) {
            graphics.fill(0, 0, w, h, (13 << 24) | (l.getColor() & 0xFFFFFF)); // ~5 % lens colour
        }
        graphics.blit(RenderPipelines.GUI_TEXTURED, ID, 0, 0, 0.0F, 0.0F, w, h, W, H, W, H);
    }
}
