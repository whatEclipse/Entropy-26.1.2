package net.entropy.entity.armor;

import net.entropy.Entropy;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;

import java.util.Map;
import java.util.WeakHashMap;


public class ElysiumArmourModel extends HumanoidModel<HumanoidRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Entropy.MOD_ID,"elysium_armour"), "main");

    private final Map<HumanoidRenderState, HumanoidModel<HumanoidRenderState>> parents = new WeakHashMap<>();
    private final ModelPart helmet;
    private final ModelPart chestBody, leggingsBody;
    private final ModelPart rightPauldron, leftPauldron;
    private final ModelPart rightLeggings, leftLeggings;
    private final ModelPart rightBoot, leftBoot;

    public ElysiumArmourModel(ModelPart root) {
        super(root);
        this.helmet = this.head.getChild("helmet");
        this.chestBody = this.body.getChild("chestplate");
        this.leggingsBody = this.body.getChild("leggings_body");
        this.rightPauldron = this.rightArm.getChild("pauldron");
        this.leftPauldron = this.leftArm.getChild("pauldron");
        this.rightLeggings = this.rightLeg.getChild("leggings");
        this.leftLeggings = this.leftLeg.getChild("leggings");
        this.rightBoot = this.rightLeg.getChild("boot");
        this.leftBoot = this.leftLeg.getChild("boot");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5.0F, 2.0F, 0.0F));
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5.0F, 2.0F, 0.0F));
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12.0F, 0.0F));
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12.0F, 0.0F));

        head.addOrReplaceChild("helmet", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 9.0F, 8.0F, new CubeDeformation(0.55F))
                        .texOffs(0, 32).addBox(-1.0F, -10.2F, -5.75F, 2.0F, 6.0F, 15.0F, new CubeDeformation(0.13F)),
                PartPose.ZERO);

        body.addOrReplaceChild("chestplate", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-4.0F, 0.25F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.5F)), PartPose.ZERO);
        body.addOrReplaceChild("leggings_body", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.31F)), PartPose.ZERO);

        rightArm.addOrReplaceChild("pauldron", CubeListBuilder.create()
                .texOffs(40, 16).addBox(-3.25F, -2.25F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.75F)), PartPose.ZERO);
        leftArm.addOrReplaceChild("pauldron", CubeListBuilder.create().mirror()
                .texOffs(40, 16).addBox(-0.75F, -2.25F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.75F)), PartPose.ZERO);

        rightLeg.addOrReplaceChild("leggings", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.33F)), PartPose.ZERO);
        leftLeg.addOrReplaceChild("leggings", CubeListBuilder.create().mirror()
                .texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.33F)), PartPose.ZERO);
        rightLeg.addOrReplaceChild("boot", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-2.1F, -0.25F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.5F)), PartPose.ZERO);
        leftLeg.addOrReplaceChild("boot", CubeListBuilder.create().mirror()
                .texOffs(0, 16).addBox(-1.9F, -0.25F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.5F)), PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    public void showOnly(EquipmentSlot slot) {
        boolean headSlot = slot == EquipmentSlot.HEAD;
        boolean chest = slot == EquipmentSlot.CHEST;
        boolean legs = slot == EquipmentSlot.LEGS;
        boolean feet = slot == EquipmentSlot.FEET;

        this.head.visible = headSlot;
        this.hat.visible = false;
        this.body.visible = chest || legs;
        this.rightArm.visible = chest;
        this.leftArm.visible = chest;
        this.rightLeg.visible = legs || feet;
        this.leftLeg.visible = legs || feet;

        this.helmet.visible = headSlot;
        this.chestBody.visible = chest;
        this.leggingsBody.visible = legs;
        this.rightPauldron.visible = chest;
        this.leftPauldron.visible = chest;
        this.rightLeggings.visible = legs;
        this.leftLeggings.visible = legs;
        this.rightBoot.visible = feet;
        this.leftBoot.visible = feet;
    }
    public void setParent(HumanoidRenderState state, HumanoidModel<HumanoidRenderState> parent) {
        this.parents.put(state, parent);
    }

    @Override
    public void setupAnim(HumanoidRenderState state) {
        super.setupAnim(state);
        HumanoidModel<HumanoidRenderState> parent = this.parents.get(state);
        if (parent == null) return;
        copyPose(parent.head, this.head);
        copyPose(parent.body, this.body);
        copyPose(parent.rightArm, this.rightArm);
        copyPose(parent.leftArm, this.leftArm);
        copyPose(parent.rightLeg, this.rightLeg);
        copyPose(parent.leftLeg, this.leftLeg);
    }

    private static void copyPose(ModelPart from, ModelPart to) {
        to.x = from.x;
        to.y = from.y;
        to.z = from.z;
        to.xRot = from.xRot;
        to.yRot = from.yRot;
        to.zRot = from.zRot;
    }
}