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
 * 3D articulated Ninken (Kakashi/Pakkun-inspired shinobi hound) model using a 128x128 texture sheet.
 * Features a muscular hound torso, Konoha shinobi flak vest with back scroll pouch,
 * Konoha-banded head with hinged jaw and articulated pointed ears,
 * 4 two-jointed legs with paws resting cleanly at Y = 24, and an articulated curling tail.
 */
public class NinkenSummonModel extends EntityModel<ShinobiSummonRenderer.SummonRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "summon_ninken"), "main");

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart rightEar;
    private final ModelPart leftEar;
    private final ModelPart frontRightLeg;
    private final ModelPart frontRightPaw;
    private final ModelPart frontLeftLeg;
    private final ModelPart frontLeftPaw;
    private final ModelPart backRightLeg;
    private final ModelPart backRightPaw;
    private final ModelPart backLeftLeg;
    private final ModelPart backLeftPaw;
    private final ModelPart tail;
    private final ModelPart tailTip;

    public NinkenSummonModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.rightEar = this.head.getChild("right_ear");
        this.leftEar = this.head.getChild("left_ear");
        this.frontRightLeg = this.body.getChild("front_right_leg");
        this.frontRightPaw = this.frontRightLeg.getChild("front_right_paw");
        this.frontLeftLeg = this.body.getChild("front_left_leg");
        this.frontLeftPaw = this.frontLeftLeg.getChild("front_left_paw");
        this.backRightLeg = this.body.getChild("back_right_leg");
        this.backRightPaw = this.backRightLeg.getChild("back_right_paw");
        this.backLeftLeg = this.body.getChild("back_left_leg");
        this.backLeftPaw = this.backLeftLeg.getChild("back_left_paw");
        this.tail = this.body.getChild("tail");
        this.tailTip = this.tail.getChild("tail_tip");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Muscular hound torso (root Y = 15.5 -> paw bottom at Y_body = +8.5 -> ground Y = 24.0)
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-3.5F, -3.0F, -6.5F, 7.0F, 6.0F, 13.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 15.5F, 0.0F));

        body.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(42, 0)
                        .addBox(-4.0F, -2.5F, -7.2F, 8.0F, 6.0F, 5.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        body.addOrReplaceChild("collar",
                CubeListBuilder.create()
                        .texOffs(70, 0)
                        .addBox(-3.5F, -2.8F, -7.8F, 7.0F, 3.0F, 2.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        body.addOrReplaceChild("shinobi_vest",
                CubeListBuilder.create()
                        .texOffs(0, 20)
                        .addBox(-4.5F, -3.4F, -4.5F, 9.0F, 6.0F, 8.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        body.addOrReplaceChild("back_pouch",
                CubeListBuilder.create()
                        .texOffs(36, 20)
                        .addBox(-2.5F, -5.0F, -1.5F, 5.0F, 2.0F, 5.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        // Head with Konoha headband, hinged jaw, and perked ears
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 36)
                        .addBox(-3.5F, -4.5F, -5.5F, 7.0F, 6.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -2.0F, -7.0F));

        head.addOrReplaceChild("headband",
                CubeListBuilder.create()
                        .texOffs(28, 36)
                        .addBox(-4.0F, -5.0F, -6.0F, 8.0F, 2.0F, 7.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        head.addOrReplaceChild("snout",
                CubeListBuilder.create()
                        .texOffs(60, 36)
                        .addBox(-2.0F, -1.5F, -9.0F, 4.0F, 2.0F, 4.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(78, 36)
                        .addBox(-1.5F, 0.0F, -3.5F, 3.0F, 2.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 0.5F, -5.2F));

        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create()
                        .texOffs(94, 36)
                        .addBox(-1.0F, -3.5F, -1.5F, 2.0F, 4.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-2.8F, -4.5F, -2.0F, 0.15F, 0.0F, -0.22F));

        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create()
                        .texOffs(106, 36)
                        .addBox(-1.0F, -3.5F, -1.5F, 2.0F, 4.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(2.8F, -4.5F, -2.0F, 0.15F, 0.0F, 0.22F));

        // 4 articulated two-jointed legs resting at Y = 24.0
        PartDefinition frontRightLeg = body.addOrReplaceChild("front_right_leg",
                CubeListBuilder.create()
                        .texOffs(0, 52)
                        .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(-2.8F, 2.0F, -4.5F));
        frontRightLeg.addOrReplaceChild("front_right_paw",
                CubeListBuilder.create()
                        .texOffs(14, 52)
                        .addBox(-1.5F, 0.0F, -2.5F, 3.0F, 3.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 3.5F, 0.0F));

        PartDefinition frontLeftLeg = body.addOrReplaceChild("front_left_leg",
                CubeListBuilder.create()
                        .texOffs(30, 52)
                        .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(2.8F, 2.0F, -4.5F));
        frontLeftLeg.addOrReplaceChild("front_left_paw",
                CubeListBuilder.create()
                        .texOffs(44, 52)
                        .addBox(-1.5F, 0.0F, -2.5F, 3.0F, 3.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 3.5F, 0.0F));

        PartDefinition backRightLeg = body.addOrReplaceChild("back_right_leg",
                CubeListBuilder.create()
                        .texOffs(0, 62)
                        .addBox(-1.5F, 0.0F, -2.0F, 3.0F, 4.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(-2.8F, 2.0F, 4.5F));
        backRightLeg.addOrReplaceChild("back_right_paw",
                CubeListBuilder.create()
                        .texOffs(16, 62)
                        .addBox(-1.5F, 0.0F, -2.5F, 3.0F, 3.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 3.5F, 0.0F));

        PartDefinition backLeftLeg = body.addOrReplaceChild("back_left_leg",
                CubeListBuilder.create()
                        .texOffs(32, 62)
                        .addBox(-1.5F, 0.0F, -2.0F, 3.0F, 4.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(2.8F, 2.0F, 4.5F));
        backLeftLeg.addOrReplaceChild("back_left_paw",
                CubeListBuilder.create()
                        .texOffs(48, 62)
                        .addBox(-1.5F, 0.0F, -2.5F, 3.0F, 3.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 3.5F, 0.0F));

        // Curling shinobi hound tail
        PartDefinition tail = body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(0, 74)
                        .addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -2.0F, 6.2F, 0.45F, 0.0F, 0.0F));
        tail.addOrReplaceChild("tail_tip",
                CubeListBuilder.create()
                        .texOffs(18, 74)
                        .addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 0.0F, 4.8F, 0.40F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(ShinobiSummonRenderer.SummonRenderState state) {
        super.setupAnim(state);
        this.resetPose();

        float age = state.ageInTicks;
        float walkPos = state.walkAnimationPos;
        float walkSpeed = Math.min(state.walkAnimationSpeed, 1.0F);

        // 1. Alert head tracking & breathing
        float breath = Mth.sin(age * 0.14F);
        this.body.y += breath * 0.22F;
        this.head.yRot += Mth.clamp(state.yRot, -45.0F, 45.0F) * Mth.DEG_TO_RAD * 0.85F;
        this.head.xRot += Mth.clamp(state.xRot, -30.0F, 30.0F) * Mth.DEG_TO_RAD * 0.65F;

        // 2. Ear perk & twitch
        float earAlert = walkSpeed * 0.22F + Mth.sin(age * 0.19F) * 0.06F;
        this.rightEar.xRot += earAlert;
        this.leftEar.xRot += earAlert;
        this.rightEar.zRot -= Mth.cos(age * 0.13F) * 0.05F;
        this.leftEar.zRot += Mth.cos(age * 0.13F) * 0.05F;

        // 3. Fast galloping stride (bounding hound gait with paw flexion)
        float frontStride = Mth.sin(walkPos * 0.85F) * walkSpeed;
        float backStride = Mth.sin(walkPos * 0.85F + 1.2F) * walkSpeed;
        float bounce = Math.abs(Mth.cos(walkPos * 0.85F)) * walkSpeed;

        this.body.y -= bounce * 1.1F;
        this.body.xRot += frontStride * 0.14F;
        this.frontRightLeg.xRot += frontStride * 0.95F;
        this.frontLeftLeg.xRot += Mth.sin(walkPos * 0.85F + 0.35F) * walkSpeed * 0.95F;
        this.backRightLeg.xRot -= backStride * 0.95F;
        this.backLeftLeg.xRot -= Mth.sin(walkPos * 0.85F + 1.55F) * walkSpeed * 0.95F;

        this.frontRightPaw.xRot -= Math.max(0.0F, frontStride) * 0.45F;
        this.frontLeftPaw.xRot -= Math.max(0.0F, frontStride) * 0.45F;
        this.backRightPaw.xRot += Math.max(0.0F, -backStride) * 0.45F;
        this.backLeftPaw.xRot += Math.max(0.0F, -backStride) * 0.45F;

        // 4. Wagging & curling tail
        float wag = Mth.sin(age * 0.38F) * 0.42F;
        this.tail.yRot += wag;
        this.tailTip.yRot += wag * 0.75F;
        this.tail.xRot += walkSpeed * 0.18F;

        // 5. Jaw snap & lunge on attack
        float attack = Math.max(state.actionAnim, state.attackAnim);
        if (attack > 0.0F) {
            float snap = Mth.sin(attack * Mth.PI);
            this.body.xRot += snap * 0.20F;
            this.head.xRot -= snap * 0.18F;
            this.jaw.xRot += snap * 0.68F;
            this.rightEar.xRot += snap * 0.25F;
            this.leftEar.xRot += snap * 0.25F;
            this.frontRightLeg.xRot -= snap * 0.55F;
            this.frontLeftLeg.xRot -= snap * 0.55F;
        }
    }
}
