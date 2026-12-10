package net.entropy.client.spectrecles;

import net.entropy.Entropy;
import net.entropy.items.LensItem;
import net.entropy.items.SpectreclesTooltipData;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class SpectreclesClientTooltip implements ClientTooltipComponent {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "textures/gui/container/spectrecles.png");
    private static final int TEX = 64;

    private record Sprite(int u, int v, int width, int height) {}
    private static final Sprite SLOT = new Sprite(4, 0, 18, 26);
    private static final Sprite OPEN_SLOT = new Sprite(22, 0, 18, 26);
    private static final Sprite BORDER_LEFT = new Sprite(0, 0, 4, 26);
    private static final Sprite BORDER_RIGHT = new Sprite(40, 0, 4, 26);
    private static final Sprite SELECTION = new Sprite(0, 26, 22, 28);

    private final List<ItemStack> lenses;
    private final int selectedSlot;

    public SpectreclesClientTooltip(SpectreclesTooltipData data) {
        this.lenses = data.lenses();
        this.selectedSlot = data.selectedSlot();
    }

    @Override
    public int getHeight(Font font) {
        return 30;
    }

    @Override
    public int getWidth(Font font) {
        return Math.min(LensItem.getTotalLenses(), lenses.size() + 1) * 18 + 8;
    }

    @Override
    public void extractImage(Font font, int x, int y, int w, int h, GuiGraphicsExtractor graphics) {
        draw(graphics, x, y + 1, BORDER_LEFT);
        for (int i = 0; i < lenses.size(); i++) {
            draw(graphics, x + 4 + i * 18, y + 1, SLOT);
            ItemStack lens = lenses.get(i);
            graphics.item(lens, x + 5 + i * 18, y + 6, i);
            graphics.itemDecorations(font, lens, x + 5 + i * 18, y + 6);
        }
        boolean full = lenses.size() >= LensItem.getTotalLenses();
        if (!full) {
            draw(graphics, x + 4 + lenses.size() * 18, y + 1, OPEN_SLOT);
        }
        draw(graphics, x + 4 + (lenses.size() + (full ? 0 : 1)) * 18, y + 1, BORDER_RIGHT);
        if (!lenses.isEmpty()) {
            draw(graphics, x + 2 + selectedSlot * 18, y, SELECTION);
        }
    }

    private static void draw(GuiGraphicsExtractor graphics, int x, int y, Sprite s) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, (float) s.u(), (float) s.v(),
                s.width(), s.height(), TEX, TEX);
    }
}
