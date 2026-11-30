package com.sekwah.narutomod.client.model.entity;

import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.client.renderer.entity.ShinobiSummonRenderer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/**
 * 3D articulated Gamakichi-inspired warrior Toad Summon model using a 128x128 texture sheet.
 * Features a broad squatting amphibian torso, cream belly, inflatable throat sac,
 * orange-red trimmed shinobi haori jacket with upturned collar, brow ridges, golden horizontal-pupil eyes,
 * hinged lower jaw, crossed back scroll and blade, and splayed forelimbs and webbed hind legs resting at Y = 24.
 */
public class ToadSummonModel extends EntityModel<ShinobiSummonRenderer.SummonRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "summon_toad"), "main");

    private final ModelPart body;
    private final ModelPart throatSac;
    private final ModelPart haoriJacket;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart backScroll;
    private final ModelPart backBlade;

    public ToadSummonModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.throatSac = this.body.getChild("throat_sac");
        this.haoriJacket = this.body.getChild("haori_jacket");
        this.head = this.body.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.rightLeg = this.body.getChild("right_leg");
        this.leftLeg = this.body.getChild("left_leg");
        this.backScroll = this.body.getChild("back_scroll");
        this.backBlade = this.body.getChild("back_blade");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Squatting warrior toad torso (root Y = 12 -> forehands & hind feet rest cleanly at Y = 24.0)
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-8.0F, -5.0F, -6.0F, 16.0F, 10.0F, 12.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 12.0F, 0.0F));

        body.addOrReplaceChild("belly",
                CubeListBuilder.create()
                        .texOffs(58, 0)
                        .addBox(-5.0F, -1.0F, -7.0F, 10.0F, 6.0F, 2.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        body.addOrReplaceChild("throat_sac",
                CubeListBuilder.create()
                        .texOffs(58, 10)
                        .addBox(-6.0F, -2.0F, -2.0F, 12.0F, 4.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -2.5F, -6.0F));

        // Orange-red trimmed shinobi haori jacket with open lapels and upturned collar
        PartDefinition haoriJacket = body.addOrReplaceChild("haori_jacket",
                CubeListBuilder.create()
                        .texOffs(0, 24)
                        .addBox(-9.0F, -5.5F, 0.0F, 18.0F, 10.0F, 7.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        haoriJacket.addOrReplaceChild("haori_right_lapel",
                CubeListBuilder.create()
                        .texOffs(52, 24)
                        .addBox(-9.0F, -5.0F, -6.5F, 4.0F, 9.0F, 7.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        haoriJacket.addOrReplaceChild("haori_left_lapel",
                CubeListBuilder.create()
                        .texOffs(76, 24)
                        .addBox(5.0F, -5.0F, -6.5F, 4.0F, 9.0F, 7.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        haoriJacket.addOrReplaceChild("haori_collar",
                CubeListBuilder.create()
                        .texOffs(90, 0)
                        .addBox(-7.0F, -7.5F, 3.5F, 14.0F, 2.0F, 3.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        // Amphibian warrior skull with brow ridges, golden eyes, and hinged lower jaw
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 44)
                        .addBox(-8.0F, -6.0F, -7.0F, 16.0F, 6.0F, 12.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -5.5F, -1.5F));

        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(58, 44)
                        .addBox(-7.5F, 0.0F, -9.0F, 15.0F, 2.0F, 10.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 0.0F, 2.0F));

        head.addOrReplaceChild("right_brow",
                CubeListBuilder.create()
                        .texOffs(58, 58)
                        .addBox(-2.5F, -1.5F, -2.5F, 5.0F, 2.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-4.8F, -6.2F, -4.5F, 0.06F, 0.0F, 0.10F));

        head.addOrReplaceChild("left_brow",
                CubeListBuilder.create()
                        .texOffs(80, 58)
                        .addBox(-2.5F, -1.5F, -2.5F, 5.0F, 2.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(4.8F, -6.2F, -4.5F, 0.06F, 0.0F, -0.10F));

        head.addOrReplaceChild("snout_bridge",
                CubeListBuilder.create()
                        .texOffs(102, 58)
                        .addBox(-2.0F, -1.0F, -2.5F, 4.0F, 2.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -5.8F, -4.2F, 0.08F, 0.0F, 0.0F));

        head.addOrReplaceChild("right_eye",
                CubeListBuilder.create()
                        .texOffs(90, 8)
                        .addBox(-2.0F, -1.5F, -0.5F, 4.0F, 3.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(-4.8F, -3.8F, -6.8F));

        head.addOrReplaceChild("left_eye",
                CubeListBuilder.create()
                        .texOffs(102, 8)
                        .addBox(-2.0F, -1.5F, -0.5F, 4.0F, 3.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(4.8F, -3.8F, -6.8F));

        // Crossed shinobi scroll & tantō blade strapped across the back
        body.addOrReplaceChild("back_scroll",
                CubeListBuilder.create()
                        .texOffs(0, 98)
                        .addBox(-2.0F, -8.0F, -2.0F, 4.0F, 16.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -1.5F, 8.2F, 0.05F, 0.0F, 0.58F));

        PartDefinition backBlade = body.addOrReplaceChild("back_blade",
                CubeListBuilder.create()
                        .texOffs(18, 98)
                        .addBox(-1.0F, -9.0F, -1.0F, 2.0F, 18.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -1.5F, 7.6F, 0.05F, 0.0F, -0.62F));
        backBlade.addOrReplaceChild("blade_guard",
                CubeListBuilder.create()
                        .texOffs(28, 98)
                        .addBox(-2.0F, -0.5F, -2.0F, 4.0F, 1.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -4.5F, 0.0F));

        // Splayed muscular forelimbs with haori sleeves + 3-fingered hands resting at Y = 24.0
        PartDefinition rightArm = body.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(0, 66)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-10.2F, -1.5F, -4.8F, -0.18F, 0.0F, 0.04F));
        rightArm.addOrReplaceChild("haori_right_sleeve",
                CubeListBuilder.create()
                        .texOffs(36, 66)
                        .addBox(-2.5F, -1.5F, -2.5F, 5.0F, 6.0F, 5.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        addToadHand(rightArm, "right", 80, 1);

        PartDefinition leftArm = body.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(18, 66)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(10.2F, -1.5F, -4.8F, -0.18F, 0.0F, -0.04F));
        leftArm.addOrReplaceChild("haori_left_sleeve",
                CubeListBuilder.create()
                        .texOffs(58, 66)
                        .addBox(-2.5F, -1.5F, -2.5F, 5.0F, 6.0F, 5.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        addToadHand(leftArm, "left", 100, -1);

        // Splayed rear hind legs + vertical calves + webbed feet resting at Y = 24.0
        PartDefinition rightLeg = body.addOrReplaceChild("right_leg",
                CubeListBuilder.create()
                        .texOffs(0, 84)
                        .addBox(-6.0F, -2.5F, -2.5F, 6.0F, 5.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offset(-9.0F, 3.0F, 3.0F));
        addToadHindLimb(rightLeg, "right", -1, 48, 84);

        PartDefinition leftLeg = body.addOrReplaceChild("left_leg",
                CubeListBuilder.create()
                        .texOffs(24, 84)
                        .addBox(0.0F, -2.5F, -2.5F, 6.0F, 5.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offset(9.0F, 3.0F, 3.0F));
        addToadHindLimb(leftLeg, "left", 1, 66, 94);

        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void addToadHand(PartDefinition arm, String side, int handTexU, int zSign) {
        PartDefinition palm = arm.addOrReplaceChild(side + "_hand",
                CubeListBuilder.create()
                        .texOffs(handTexU, 66)
                        .addBox(-2.5F, 0.0F, -3.5F, 5.0F, 2.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 11.4F, 0.0F, 0.18F, 0.0F, -0.04F * zSign));

        palm.addOrReplaceChild(side + "_finger_outer",
                CubeListBuilder.create().texOffs(80, 74).addBox(-1.0F, 0.0F, -3.0F, 2.0F, 2.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-1.8F, 0.02F, -3.3F, 0.0F, 0.36F, 0.0F));
        palm.addOrReplaceChild(side + "_finger_mid",
                CubeListBuilder.create().texOffs(80, 74).addBox(-1.0F, 0.0F, -3.0F, 2.0F, 2.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 0.0F, -3.5F));
        palm.addOrReplaceChild(side + "_finger_inner",
                CubeListBuilder.create().texOffs(80, 74).addBox(-1.0F, 0.0F, -3.0F, 2.0F, 2.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(1.8F, 0.02F, -3.3F, 0.0F, -0.36F, 0.0F));
    }

    private static void addToadHindLimb(PartDefinition thigh, String side, int xSign, int calfTexU, int footTexV) {
        PartDefinition calf = thigh.addOrReplaceChild(side + "_calf",
                CubeListBuilder.create()
                        .texOffs(calfTexU, 84)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(xSign * 5.8F, 0.0F, 0.0F, 0.0F, -xSign * 0.12F, 0.0F));

        PartDefinition foot = calf.addOrReplaceChild(side + "_foot",
                CubeListBuilder.create()
                        .texOffs(84, footTexV)
                        .addBox(-3.0F, 0.0F, -4.0F, 6.0F, 2.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 7.0F, 0.3F));

        foot.addOrReplaceChild(side + "_toe_outer",
                CubeListBuilder.create().texOffs(80, 74).addBox(-1.0F, 0.0F, -3.0F, 2.0F, 2.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-2.2F, 0.02F, -3.8F, 0.0F, 0.34F, 0.0F));
        foot.addOrReplaceChild(side + "_toe_mid",
                CubeListBuilder.create().texOffs(80, 74).addBox(-1.0F, 0.0F, -3.0F, 2.0F, 2.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 0.0F, -4.0F));
        foot.addOrReplaceChild(side + "_toe_inner",
                CubeListBuilder.create().texOffs(80, 74).addBox(-1.0F, 0.0F, -3.0F, 2.0F, 2.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(2.2F, 0.02F, -3.8F, 0.0F, -0.34F, 0.0F));
    }

    @Override
    public void setupAnim(ShinobiSummonRenderer.SummonRenderState state) {
        super.setupAnim(state);
        this.resetPose();

        float age = state.ageInTicks;
        float breath = Mth.sin(age * 0.11F);
        float sacPulse = 0.5F + 0.5F * Mth.sin(age * 0.14F);

        // 1. Throat sac breathing inflation & subtle haori sway
        this.body.y += breath * 0.30F;
        this.throatSac.xScale = 1.0F + sacPulse * 0.12F;
        this.throatSac.yScale = 1.0F + sacPulse * 0.22F;
        this.throatSac.zScale = 1.0F + sacPulse * 0.26F;
        this.haoriJacket.xRot += breath * 0.025F;
        this.backScroll.zRot += breath * 0.015F;
        this.backBlade.zRot -= breath * 0.015F;

        // 2. Head tracking & mouth breathing
        this.head.yRot += Mth.clamp(state.yRot, -45.0F, 45.0F) * Mth.DEG_TO_RAD * 0.70F;
        this.head.xRot += Mth.clamp(state.xRot, -30.0F, 30.0F) * Mth.DEG_TO_RAD * 0.50F;
        this.jaw.xRot += sacPulse * 0.05F;

        // 3. Frog leap locomotion cycle
        float walkSpeed = Math.min(state.walkAnimationSpeed, 1.0F);
        float hop = Math.abs(Mth.sin(state.walkAnimationPos * 0.65F)) * walkSpeed;
        float stride = Mth.sin(state.walkAnimationPos * 0.65F) * walkSpeed;

        this.body.y -= hop * 2.8F;
        this.body.xRot += hop * 0.16F;
        this.rightLeg.xRot += hop * 0.55F + stride * 0.14F;
        this.leftLeg.xRot += hop * 0.55F - stride * 0.14F;
        this.rightArm.xRot -= hop * 0.45F - stride * 0.10F;
        this.leftArm.xRot -= hop * 0.45F + stride * 0.10F;

        // 4. Slam strike & melee cleave pose
        float slam = state.actionAnim;
        if (slam > 0.0F) {
            float arc = Mth.sin(slam * Mth.PI);
            this.body.y -= arc * 2.2F;
            this.body.xRot += arc * 0.28F;
            this.rightLeg.xRot += arc * 0.72F;
            this.leftLeg.xRot += arc * 0.72F;
            this.rightArm.xRot -= arc * 0.85F;
            this.leftArm.xRot -= arc * 0.85F;
            this.jaw.xRot += arc * 0.32F;
            this.throatSac.yScale += arc * 0.25F;
            this.throatSac.zScale += arc * 0.30F;
        } else if (state.attackAnim > 0.0F) {
            float swing = Mth.sin(state.attackAnim * Mth.PI);
            this.body.xRot += swing * 0.20F;
            this.rightArm.xRot -= swing * 0.65F;
            this.leftArm.xRot -= swing * 0.65F;
            this.jaw.xRot += swing * 0.24F;
        }
    }
}
