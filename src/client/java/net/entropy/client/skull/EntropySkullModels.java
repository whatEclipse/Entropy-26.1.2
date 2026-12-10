package net.entropy.client.skull;

import net.entropy.Entropy;
import net.entropy.blocks.EntropySkullTypes;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.object.skull.PiglinHeadModel;
import net.minecraft.client.model.object.skull.SkullModel;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.resources.Identifier;

public class EntropySkullModels {
    public static final ModelLayerLocation ZOMBIE_VILLAGER_HEAD = layer("zombie_villager_head");
    public static final ModelLayerLocation WARDEN_HEAD = layer("warden_head");
    public static final ModelLayerLocation WARDEN_WALL_HEAD = layer("warden_wall_head");
    public static final ModelLayerLocation HOGLIN_HEAD = layer("hoglin_head");
    public static final ModelLayerLocation BLOT_HEAD = layer("blot_head");
    public static final ModelLayerLocation DROWNED_OVERLAY = layer("drowned_head_overlay");
    public static final ModelLayerLocation STRAY_OVERLAY = layer("stray_skull_overlay");

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(Identifier.fromNamespaceAndPath(Entropy.MOD_ID, name), "main");
    }

    public static void register() {
        ModelLayerRegistry.registerModelLayer(ZOMBIE_VILLAGER_HEAD, EntropySkullModels::zombieVillagerLayer);
        ModelLayerRegistry.registerModelLayer(WARDEN_HEAD, () -> wardenLayer(-13.0F, -5.0F));
        ModelLayerRegistry.registerModelLayer(WARDEN_WALL_HEAD, () -> wardenLayer(-9.0F, -6.0F));
        ModelLayerRegistry.registerModelLayer(HOGLIN_HEAD, EntropySkullModels::hoglinLayer);
        ModelLayerRegistry.registerModelLayer(BLOT_HEAD, EntropySkullModels::blotHeadLayer);
        ModelLayerRegistry.registerModelLayer(DROWNED_OVERLAY, () -> overlayLayer(64));
        ModelLayerRegistry.registerModelLayer(STRAY_OVERLAY, () -> overlayLayer(32));
    }

    public static SkullModelBase create(EntityModelSet models, EntropySkullTypes type) {
        return switch (type) {
            case DROWNED -> layered(models, new SkullModel(models.bakeLayer(ModelLayers.ZOMBIE_HEAD)), DROWNED_OVERLAY, type);
            case HUSK -> new SkullModel(models.bakeLayer(ModelLayers.ZOMBIE_HEAD));
            case STRAY -> layered(models, new SkullModel(models.bakeLayer(ModelLayers.SKELETON_SKULL)), STRAY_OVERLAY, type);
            case ZOMBIFIED_PIGLIN -> new PiglinHeadModel(models.bakeLayer(ModelLayers.PIGLIN_HEAD));
            case ZOMBIE_VILLAGER -> new SkullModel(models.bakeLayer(ZOMBIE_VILLAGER_HEAD));
            case WARDEN -> new SkullModel(models.bakeLayer(WARDEN_HEAD));
            case WARDEN_WALL -> new SkullModel(models.bakeLayer(WARDEN_WALL_HEAD));
            case BLOT -> new SkullModel(models.bakeLayer(BLOT_HEAD));
            case HOGLIN, ZOGLIN -> new HoglinSkullModel(models.bakeLayer(HOGLIN_HEAD));
        };
    }

    private static SkullModelBase layered(EntityModelSet models, SkullModel base, ModelLayerLocation overlayLayer, EntropySkullTypes type) {
        return new LayeredSkullModel(base, new SkullModel(models.bakeLayer(overlayLayer)), type.overlayTexture());
    }

    /** Befoul scales a second copy of the head by 1.125 around its centre = an 8px head inflated by 0.5px per side. */
    private static LayerDefinition overlayLayer(int textureHeight) {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.5F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, textureHeight);
    }

    private static LayerDefinition zombieVillagerLayer() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F)
                .texOffs(24, 0).addBox(-1.0F, -3.0F, -6.0F, 2.0F, 4.0F, 2.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static LayerDefinition wardenLayer(float pivotY, float boxZ) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition head = mesh.getRoot().addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-8.0F, -3.0F, boxZ, 16.0F, 16.0F, 10.0F), PartPose.offset(0.0F, pivotY, 0.0F));
        head.addOrReplaceChild("right_tendril", CubeListBuilder.create()
                .texOffs(52, 32).addBox(-16.0F, 0.0F, -1.0F, 16.0F, 16.0F, 0.0F), PartPose.offset(-8.0F, -12.0F, 0.0F));
        head.addOrReplaceChild("left_tendril", CubeListBuilder.create()
                .texOffs(58, 0).addBox(0.0F, 0.0F, -1.0F, 16.0F, 16.0F, 0.0F), PartPose.offset(8.0F, -12.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static LayerDefinition blotHeadLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition head = mesh.getRoot().addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 7.0F, 8.0F), PartPose.ZERO);
        head.addOrReplaceChild("left_ear", CubeListBuilder.create()
                .texOffs(40, 21).addBox(-1.0F, -6.0F, -1.0F, 3.0F, 8.0F, 2.0F)
                .texOffs(2, 0).addBox(2.0F, -6.0F, 0.0F, 1.0F, 8.0F, 0.0F), PartPose.offset(6.0F, -3.0F, 0.0F));
        head.addOrReplaceChild("right_ear", CubeListBuilder.create()
                .texOffs(16, 32).addBox(-2.0F, -6.0F, -1.0F, 3.0F, 8.0F, 2.0F)
                .texOffs(0, 0).addBox(-3.0F, -6.0F, 0.0F, 1.0F, 8.0F, 0.0F), PartPose.offset(-6.0F, -3.0F, 0.0F));
        head.addOrReplaceChild("left_eye", CubeListBuilder.create()
                .texOffs(4, 0).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F), PartPose.offset(4.0F, -3.0F, -4.05F));
        head.addOrReplaceChild("right_eye", CubeListBuilder.create()
                .texOffs(4, 0).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F), PartPose.offset(-4.0F, -2.0F, -4.05F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static LayerDefinition hoglinLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition head = mesh.getRoot().addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(61, 1).addBox(-7.0F, 0.0F, -19.0F, 14.0F, 6.0F, 19.0F),
                PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.87266463F, 0.0F, 0.0F));
        head.addOrReplaceChild("right_ear", CubeListBuilder.create()
                        .texOffs(1, 1).addBox(-6.0F, 2.0F, -2.0F, 6.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(-8.0F, -1.0F, -3.0F, 0.0F, 0.0F, -0.5753794F));
        head.addOrReplaceChild("left_ear", CubeListBuilder.create()
                        .texOffs(1, 6).addBox(0.0F, 2.0F, -2.0F, 6.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(8.0F, -1.0F, -3.0F, 0.0F, 0.0F, 0.6102457F));
        head.addOrReplaceChild("right_horn", CubeListBuilder.create()
                .texOffs(10, 13).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 11.0F, 2.0F), PartPose.offset(-7.0F, 2.0F, -12.0F));
        head.addOrReplaceChild("left_horn", CubeListBuilder.create()
                .texOffs(1, 13).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 11.0F, 2.0F), PartPose.offset(7.0F, 2.0F, -12.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}
