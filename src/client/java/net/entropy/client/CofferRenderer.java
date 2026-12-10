package net.entropy.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.entropy.Entropy;
import net.entropy.blockentities.CofferBlockEntity;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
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
import net.minecraft.world.level.block.state.properties.ChestType;

public class CofferRenderer extends ChestRenderer<CofferBlockEntity> {
    public static final ModelLayerLocation SINGLE_LAYER = layer("coffer_single");
    public static final ModelLayerLocation DOUBLE_LAYER = layer("coffer_double");
    private static final SpriteId SINGLE_SPRITE = Sheets.CHEST_MAPPER.apply(Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "coffer"));
    private static final SpriteId DOUBLE_SPRITE = Sheets.CHEST_MAPPER.apply(Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "coffer_double"));

    private final SpriteGetter sprites;
    private final CofferModel singleModel;
    private final CofferModel doubleModel;

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(Identifier.fromNamespaceAndPath(Entropy.MOD_ID, name), "main");
    }

    public static void registerLayers() {
        ModelLayerRegistry.registerModelLayer(SINGLE_LAYER, () -> CofferModel.createLayer(false));
        ModelLayerRegistry.registerModelLayer(DOUBLE_LAYER, () -> CofferModel.createLayer(true));
    }

    public CofferRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
        this.sprites = context.sprites();
        this.singleModel = new CofferModel(context.bakeLayer(SINGLE_LAYER));
        this.doubleModel = new CofferModel(context.bakeLayer(DOUBLE_LAYER));
    }

    @Override
    public void submit(ChestRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.type == ChestType.LEFT) return;
        boolean isDouble = state.type == ChestType.RIGHT;

        float open = 1.0F - state.open;
        open = 1.0F - open * open * open;

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-state.facing.toYRot() - 180.0F));
        poseStack.translate(0.0F, 1.0F, 0.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        collector.submitModel(isDouble ? doubleModel : singleModel, open, poseStack, state.lightCoords,
                OverlayTexture.NO_OVERLAY, -1, isDouble ? DOUBLE_SPRITE : SINGLE_SPRITE, sprites, 0, state.breakProgress);
        poseStack.popPose();
    }
}
