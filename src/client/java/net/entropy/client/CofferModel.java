package net.entropy.client;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public class CofferModel extends Model<Float> {
    private final ModelPart lid;

    public CofferModel(ModelPart root) {
        super(root, RenderTypes::entityCutout);
        this.lid = root.getChild("lid");
    }

    public static LayerDefinition createLayer(boolean dbl) {
        float width = dbl ? 30.0F : 14.0F;
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("lid", CubeListBuilder.create()
                        .texOffs(0, 23).addBox(-7.0F, -5.0F, -14.0F, width, 5.0F, 14.0F)
                        .texOffs(0, 0).addBox(dbl ? 19.0F : 3.0F, -2.0F, -15.0F, 3.0F, 3.0F, 1.0F)
                        .texOffs(0, 0).addBox(-6.0F, -2.0F, -15.0F, 3.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, 15.0F, 7.0F));
        root.addOrReplaceChild("base", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-7.0F, -9.0F, -7.0F, width, 9.0F, 14.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        return LayerDefinition.create(mesh, dbl ? 128 : 64, dbl ? 128 : 64);
    }

    @Override
    public void setupAnim(Float open) {
        super.setupAnim(open);
        this.lid.xRot = -(open * ((float) Math.PI / 2.0F));
    }
}
