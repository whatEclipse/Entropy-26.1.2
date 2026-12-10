package net.entropy.client.skull;

import net.minecraft.client.model.object.skull.SkullModel;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.resources.Identifier;

/** A head plus an inflated overlay head drawn with a second texture. The overlay is submitted by SkullBlockRendererMixin. */
public class LayeredSkullModel extends SkullModelBase {
    private final SkullModelBase base;
    private final SkullModel overlay;
    private final Identifier overlayTexture;

    public LayeredSkullModel(SkullModelBase base, SkullModel overlay, Identifier overlayTexture) {
        super(base.root());
        this.base = base;
        this.overlay = overlay;
        this.overlayTexture = overlayTexture;
    }

    public SkullModel overlay() {
        return overlay;
    }

    public Identifier overlayTexture() {
        return overlayTexture;
    }

    @Override
    public void setupAnim(SkullModelBase.State state) {
        this.base.setupAnim(state);
    }
}
