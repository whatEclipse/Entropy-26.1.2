package net.entropy.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.entropy.Entropy;
import net.entropy.blockentities.CofferBlockEntity;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.MultiblockChestResources;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;

/** Vanilla chest rendering with the coffer textures (assets/entropy/textures/entity/chest/coffer*.png). */
public class CofferRenderer extends ChestRenderer<CofferBlockEntity> {
    public static final MultiblockChestResources<Identifier> TEXTURES = new MultiblockChestResources<>(
            Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "coffer"),
            Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "coffer_left"),
            Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "coffer_right"));
    private static final MultiblockChestResources<SpriteId> SPRITES = TEXTURES.map(Sheets.CHEST_MAPPER::apply);

    private final SpriteGetter sprites;
    private final MultiblockChestResources<ChestModel> models;

    public CofferRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
        this.sprites = context.sprites();
        this.models = ChestRenderer.LAYERS.map(layer -> new ChestModel(context.bakeLayer(layer)));
    }

    @Override
    public void submit(ChestRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.mulPose(modelTransformation(state.facing));
        float open = 1.0F - state.open;
        open = 1.0F - open * open * open;
        collector.submitModel(models.select(state.type), open, poseStack, state.lightCoords, OverlayTexture.NO_OVERLAY,
                -1, SPRITES.select(state.type), sprites, 0, state.breakProgress);
        poseStack.popPose();
    }
}
