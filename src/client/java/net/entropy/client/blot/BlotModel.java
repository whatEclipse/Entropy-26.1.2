package net.entropy.client.blot;

import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** Befoul's blot model; geometry and keyframe animations come from the original. */
public class BlotModel extends EntityModel<BlotRenderState> {
    private final ModelPart base;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftEar;
    private final ModelPart rightEar;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart leftEye;
    private final ModelPart rightEye;
    private final ModelPart[] leftDripsX, leftDripsY, leftDripsZ, rightDripsX, rightDripsY, rightDripsZ;

    private final KeyframeAnimation idle, walking, hostile, holding, held, throwing, castSpell, attack, death, flying, spawn;

    public BlotModel(ModelPart root) {
        super(root, BlotRenderTypes::blot);
        this.base = root.getChild("root");
        this.body = base.getChild("body");
        this.head = body.getChild("head");
        this.leftEar = head.getChild("left_ear");
        this.rightEar = head.getChild("right_ear");
        this.leftArm = body.getChild("left_arm");
        this.rightArm = body.getChild("right_arm");
        this.leftLeg = base.getChild("left_leg");
        this.rightLeg = base.getChild("right_leg");
        this.leftEye = head.getChild("left_eye");
        this.rightEye = head.getChild("right_eye");
        this.leftDripsX = drips(leftArm, "left_drip_dark", "left_drip_light", "x");
        this.leftDripsY = drips(leftArm, "left_drip_dark", "left_drip_light", "y");
        this.leftDripsZ = drips(leftArm, "left_drip_dark", "left_drip_light", "z");
        this.rightDripsX = drips(rightArm, "right_drip_light", "right_drip_dark", "x");
        this.rightDripsY = drips(rightArm, "right_drip_light", "right_drip_dark", "y");
        this.rightDripsZ = drips(rightArm, "right_drip_light", "right_drip_dark", "z");

        this.idle = BlotAnimations.BLOT_IDLE.bake(root);
        this.walking = BlotAnimations.BLOT_WALKING.bake(root);
        this.hostile = BlotAnimations.BLOT_HOSTILE.bake(root);
        this.holding = BlotAnimations.BLOT_HOLDING.bake(root);
        this.held = BlotAnimations.BLOT_HELD.bake(root);
        this.throwing = BlotAnimations.BLOT_THROWING.bake(root);
        this.castSpell = BlotAnimations.BLOT_CAST_SPELL.bake(root);
        this.attack = BlotAnimations.BLOT_ATTACK.bake(root);
        this.death = BlotAnimations.BLOT_DEATH.bake(root);
        this.flying = BlotAnimations.BLOT_FLYING.bake(root);
        this.spawn = BlotAnimations.BLOT_SPAWN.bake(root);
    }

    /** Collects the nested x/y/z helper parts of two drips so they can counter-rotate the arm. */
    private static ModelPart[] drips(ModelPart arm, String first, String second, String axis) {
        ModelPart a = arm.getChild(first + "_x");
        ModelPart b = arm.getChild(second + "_x");
        return switch (axis) {
            case "x" -> new ModelPart[]{a, b};
            case "y" -> new ModelPart[]{a.getChild(first + "_y"), b.getChild(second + "_y")};
            default -> new ModelPart[]{a.getChild(first + "_y").getChild(first + "_z"), b.getChild(second + "_y").getChild(second + "_z")};
        };
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition base = root;

        PartDefinition body = base.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 15).addBox(-5.0F, -9.0F, -3.0F, 10.0F, 11.0F, 6.0F), PartPose.offset(0.0F, -8.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 7.0F, 8.0F), PartPose.offset(0.0F, -9.0F, 0.0F));
        head.addOrReplaceChild("left_ear", CubeListBuilder.create()
                .texOffs(40, 21).addBox(-1.0F, -6.0F, -1.0F, 3.0F, 8.0F, 2.0F)
                .texOffs(2, 0).addBox(2.0F, -6.0F, 0.0F, 1.0F, 8.0F, 0.0F), PartPose.offset(6.0F, -3.0F, 0.0F));
        head.addOrReplaceChild("right_ear", CubeListBuilder.create()
                .texOffs(16, 32).addBox(-2.0F, -6.0F, -1.0F, 3.0F, 8.0F, 2.0F)
                .texOffs(0, 0).addBox(-3.0F, -6.0F, 0.0F, 1.0F, 8.0F, 0.0F), PartPose.offset(-6.0F, -3.0F, 0.0F));
        head.addOrReplaceChild("left_eye", CubeListBuilder.create()
                .texOffs(4, 0).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F), PartPose.offset(4.0F, -3.0F, -4.05F));
        head.addOrReplaceChild("right_eye", CubeListBuilder.create()
                .texOffs(4, 0).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F), PartPose.offset(-4.0F, -3.0F, -4.05F));

        PartDefinition leftArm = body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(28, 28).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 11.0F, 4.0F), PartPose.offset(7.0F, -7.0F, 0.0F));
        drip(leftArm, "left_drip_dark", 0.0F, 50, 31);
        drip(leftArm, "left_drip_light", 7.0F, 50, 47);
        PartDefinition rightArm = body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 11.0F, 4.0F), PartPose.offset(-7.0F, -7.0F, 0.0F));
        drip(rightArm, "right_drip_light", 7.0F, 50, 39);
        drip(rightArm, "right_drip_dark", 0.0F, 50, 23);

        base.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F), PartPose.offset(3.0F, -6.0F, 0.0F));
        base.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(32, 11).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F), PartPose.offset(-3.0F, -6.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    /** The ink drips hanging off the arms: three nested empty parts (x, y, z) around a flat 4x8 plane. */
    private static void drip(PartDefinition arm, String name, float y, int u, int v) {
        PartDefinition x = arm.addOrReplaceChild(name + "_x", CubeListBuilder.create(), PartPose.offset(0.0F, y, 0.0F));
        PartDefinition yy = x.addOrReplaceChild(name + "_y", CubeListBuilder.create(), PartPose.ZERO);
        yy.addOrReplaceChild(name + "_z", CubeListBuilder.create().texOffs(u, v).addBox(-2.0F, 0.0F, 0.0F, 4.0F, 8.0F, 0.0F), PartPose.ZERO);
    }

    @Override
    public void setupAnim(BlotRenderState state) {
        super.setupAnim(state); // resets every part to its default pose, like the original's resetPose pass
        float time = state.ageInTicks;

        walking.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 5.0F, 2.5F);
        if (state.holdingState.isStarted()) {
            leftArm.resetPose();
            rightArm.resetPose();
        }
        holding.apply(state.holdingState, time);
        idle.apply(state.idleState, time);
        held.apply(state.heldState, time);
        attack.apply(state.attackState, time);
        spawn.apply(state.spawnState, time);
        hostile.apply(state.hostileState, time);
        throwing.apply(state.throwingState, time);
        flying.apply(state.flyingState, time);
        castSpell.apply(state.castSpellState, time);
        death.apply(state.deathState, time);

        float deg = (float) (Math.PI / 180.0);
        head.xRot += state.xRot * deg;
        head.yRot += state.yRot * deg;
        head.visible = !state.beheaded;

        float t = time * 0.05F;
        leftEye.y += Mth.cos(t * 0.9F) * 0.75F;
        leftEye.x += Mth.sin(-2.0F * t * 0.9F) * 0.33F;
        rightEye.y += Mth.cos(t) * 0.75F;
        rightEye.x += Mth.sin(2.0F * t) * 0.33F;

        if (!state.tame && state.deathTime == 0.0F) {
            // wild blots squint
            leftEye.yScale *= 0.5F;
            rightEye.yScale *= 0.5F;
            leftEye.zRot -= 0.1F;
            rightEye.zRot += 0.1F;
        }

        // the drips hang straight down, so they cancel the arm's rotation
        for (ModelPart part : leftDripsX) part.xRot = -leftArm.xRot;
        for (ModelPart part : leftDripsY) part.yRot = -leftArm.yRot;
        for (ModelPart part : leftDripsZ) part.zRot = -leftArm.zRot;
        for (ModelPart part : rightDripsX) part.xRot = -rightArm.xRot;
        for (ModelPart part : rightDripsY) part.yRot = -rightArm.yRot;
        for (ModelPart part : rightDripsZ) part.zRot = -rightArm.zRot;
    }
}
