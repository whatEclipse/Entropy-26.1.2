package net.entropy.client.blot;

import com.mojang.blaze3d.vertex.PoseStack;
import net.entropy.Entropy;
import net.entropy.client.skull.EntropySkullModels;
import net.entropy.entity.BlotHeadEntity;
import net.minecraft.client.model.object.skull.SkullModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

public class BlotHeadEntityRenderer extends EntityRenderer<BlotHeadEntity, EntityRenderState> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "textures/entity/blot/blot.png");
    private final SkullModel model;

    public BlotHeadEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new SkullModel(context.bakeLayer(EntropySkullModels.BLOT_HEAD));
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }

    @Override
    public void submit(EntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -0.25F, 0.0F);
        SkullBlockRenderer.submitSkull(0.0F, poseStack, collector, state.lightCoords, model,
                RenderTypes.entityCutoutZOffset(TEXTURE), 0, null);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
