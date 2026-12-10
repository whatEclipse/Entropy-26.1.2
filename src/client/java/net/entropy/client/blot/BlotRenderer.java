package net.entropy.client.blot;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.entropy.Entropy;
import net.entropy.entity.BlotEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class BlotRenderer extends MobRenderer<BlotEntity, BlotRenderState, BlotModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "blot"), "main");
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "textures/entity/blot/blot.png");

    public BlotRenderer(EntityRendererProvider.Context context) {
        super(context, new BlotModel(context.bakeLayer(LAYER)), 0.375F);
    }

    @Override
    public Identifier getTextureLocation(BlotRenderState state) {
        return TEXTURE;
    }

    @Override
    public BlotRenderState createRenderState() {
        return new BlotRenderState();
    }

    @Override
    public void extractRenderState(BlotEntity blot, BlotRenderState state, float partialTick) {
        super.extractRenderState(blot, state, partialTick);
        state.beheaded = blot.isBeheaded();
        state.tame = blot.isTame();
        state.flyingPitch = Mth.lerp(partialTick, blot.prevFlyingPitch, blot.flyingPitch);
        state.idleState = blot.idleState;
        state.hostileState = blot.hostileState;
        state.holdingState = blot.holdingState;
        state.heldState = blot.heldState;
        state.throwingState = blot.throwingState;
        state.castSpellState = blot.castSpellState;
        state.flyingState = blot.flyingState;
        state.spawnState = blot.spawnState;
        state.attackState = blot.attackState;
        state.deathState = blot.deathState;
    }

    @Override
    protected void setupRotations(BlotRenderState state, PoseStack poseStack, float bodyRot, float scale) {
        super.setupRotations(state, poseStack, bodyRot, scale);
        if (state.flyingState.isStarted()) {
            poseStack.mulPose(Axis.XP.rotationDegrees(state.flyingPitch));
        }
    }

    /** The original never tipped the blot over on death; its death animation does the falling. */
    @Override
    protected float getFlipDegrees() {
        return 0.0F;
    }
}
