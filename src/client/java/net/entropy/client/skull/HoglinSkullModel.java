package net.entropy.client.skull;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.object.skull.SkullModelBase;

/**
 * Vanilla's SkullModel overwrites head.xRot every frame, which wipes the hoglin head's built-in 50 degree tilt
 * (and leaves the ears/horns floating). This model keeps the pose from the layer definition.
 */
public class HoglinSkullModel extends SkullModelBase {
    public HoglinSkullModel(ModelPart root) {
        super(root);
    }
}
