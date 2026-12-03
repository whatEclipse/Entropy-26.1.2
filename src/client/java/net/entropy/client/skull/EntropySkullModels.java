package net.entropy.client.skull;

import net.entropy.Entropy;
import net.entropy.blocks.EntropySkullTypes;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.PartPose;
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

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(Identifier.fromNamespaceAndPath(Entropy.MOD_ID, name), "main");
    }

    public static void register() {
        ModelLayerRegistry.registerModelLayer(ZOMBIE_VILLAGER_HEAD, EntropySkullModels::zombieVillagerLayer);
        ModelLayerRegistry.registerModelLayer(WARDEN_HEAD, () -> wardenLayer(-13.0F, -5.0F));
        ModelLayerRegistry.registerModelLayer(WARDEN_WALL_HEAD, () -> wardenLayer(-9.0F, -6.0F));
        ModelLayerRegistry.registerModelLayer(HOGLIN_HEAD, EntropySkullModels::hoglinLayer);
    }

    public static SkullModelBase create(EntityModelSet models, EntropySkullTypes type) {
        return switch (type) {
            case DROWNED, HUSK -> new SkullModel(models.bakeLayer(ModelLayers.ZOMBIE_HEAD));
            case STRAY -> new SkullModel(models.bakeLayer(ModelLayers.SKELETON_SKULL));
            case ZOMBIFIED_PIGLIN -> new PiglinHeadModel(models.bakeLayer(ModelLayers.PIGLIN_HEAD));
            case ZOMBIE_VILLAGER -> new SkullModel(models.bakeLayer(ZOMBIE_VILLAGER_HEAD));
            case WARDEN -> new SkullModel(models.bakeLayer(WARDEN_HEAD));
            case WARDEN_WALL -> new SkullModel(models.bakeLayer(WARDEN_WALL_HEAD));
            case HOGLIN, ZOGLIN -> new SkullModel(models.bakeLayer(HOGLIN_HEAD));
        };
    }

    private static LayerDefinition zombieVillagerLayer() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F)
                .texOffs(24, 0).addBox(-1.0F, -3.0F, -6.0F, 2.0F, 4.0F, 2.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    /** Befoul's warden head: head pivot (0, pivotY, 0), box starts at z = boxZ; tendrils hang off the head. */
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

    /** Befoul's hoglin head (ears and horns are siblings of the head, not children). */
    private static LayerDefinition hoglinLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(61, 1).addBox(-7.0F, 0.0F, -19.0F, 14.0F, 6.0F, 19.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, -12.0F, 0.87266463F, 0.0F, 0.0F));
        root.addOrReplaceChild("right_ear", CubeListBuilder.create()
                        .texOffs(1, 1).addBox(-6.0F, 2.0F, -2.0F, 6.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(-6.0F, -5.0F, -3.0F, 0.0F, 0.0F, -0.6981317F));
        root.addOrReplaceChild("left_ear", CubeListBuilder.create()
                        .texOffs(1, 6).addBox(0.0F, 2.0F, -2.0F, 6.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(6.0F, -5.0F, -3.0F, 0.0F, 0.0F, 0.6981317F));
        root.addOrReplaceChild("right_horn", CubeListBuilder.create()
                .texOffs(10, 13).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 11.0F, 2.0F), PartPose.offset(-7.0F, 2.0F, -12.0F));
        root.addOrReplaceChild("left_horn", CubeListBuilder.create()
                .texOffs(1, 13).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 11.0F, 2.0F), PartPose.offset(7.0F, 2.0F, -12.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }
}