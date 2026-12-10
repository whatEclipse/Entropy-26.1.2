package net.entropy.client.mixin;

import net.entropy.attachment.FireType;
import net.entropy.client.EntropyFireState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityRenderState.class)
public abstract class EntityRenderStateMixin implements EntropyFireState {
    @Unique
    private FireType entropy$fireType = FireType.DEFAULT;

    @Override
    public FireType entropy$getFireType() {
        return entropy$fireType;
    }

    @Override
    public void entropy$setFireType(FireType type) {
        this.entropy$fireType = type;
    }
}
