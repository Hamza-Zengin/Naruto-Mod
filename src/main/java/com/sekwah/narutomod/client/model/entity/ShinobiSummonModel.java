package com.sekwah.narutomod.client.model.entity;

import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.client.renderer.entity.ShinobiSummonRenderer;
import com.sekwah.narutomod.entity.SummoningContract;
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
 * Shared 3D quadruped/creature model for {@link com.sekwah.narutomod.entity.ShinobiSummonEntity}.
 * Adapts limb visibility and animation per {@link SummoningContract}.
 */
public class ShinobiSummonModel extends EntityModel<ShinobiSummonRenderer.SummonRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "shinobi_summon"), "main");

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart frontRightLeg;
    private final ModelPart frontLeftLeg;
    private final ModelPart backRightLeg;
    private final ModelPart backLeftLeg;

    public ShinobiSummonModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.tail = this.body.getChild("tail");
        this.frontRightLeg = this.body.getChild("front_right_leg");
        this.frontLeftLeg = this.body.getChild("front_left_leg");
        this.backRightLeg = this.body.getChild("back_right_leg");
        this.backLeftLeg = this.body.getChild("back_left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.5F, -3.5F, -6.5F, 9.0F, 7.0F, 13.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 15.5F, 0.0F));

        body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 20)
                        .addBox(-3.5F, -3.5F, -6.0F, 7.0F, 6.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -1.5F, -6.5F));

        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(26, 20)
                        .addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 8.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -1.0F, 6.5F, -0.35F, 0.0F, 0.0F));

        body.addOrReplaceChild("front_right_leg",
                CubeListBuilder.create()
                        .texOffs(0, 34)
                        .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(-3.0F, 3.5F, -4.0F));

        body.addOrReplaceChild("front_left_leg",
                CubeListBuilder.create()
                        .texOffs(12, 34)
                        .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(3.0F, 3.5F, -4.0F));

        body.addOrReplaceChild("back_right_leg",
                CubeListBuilder.create()
                        .texOffs(24, 34)
                        .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(-3.0F, 3.5F, 4.0F));

        body.addOrReplaceChild("back_left_leg",
                CubeListBuilder.create()
                        .texOffs(36, 34)
                        .addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(3.0F, 3.5F, 4.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(ShinobiSummonRenderer.SummonRenderState state) {
        super.setupAnim(state);
        this.resetPose();

        SummoningContract contract = state.contract != null ? state.contract : SummoningContract.NINKEN;
        boolean hasLegs = contract == SummoningContract.NINKEN || contract == SummoningContract.TOAD;
        this.frontRightLeg.visible = hasLegs;
        this.frontLeftLeg.visible = hasLegs;
        this.backRightLeg.visible = hasLegs;
        this.backLeftLeg.visible = hasLegs;

        this.head.yRot += Mth.clamp(state.yRot, -45.0F, 45.0F) * Mth.DEG_TO_RAD;
        this.head.xRot += Mth.clamp(state.xRot, -30.0F, 30.0F) * Mth.DEG_TO_RAD;

        float walkPos = state.walkAnimationPos;
        float walkSpeed = Math.min(state.walkAnimationSpeed, 1.0F);

        switch (contract) {
            case NINKEN -> {
                float swing = Mth.cos(walkPos * 0.6662F) * 1.1F * walkSpeed;
                this.frontRightLeg.xRot += swing;
                this.backLeftLeg.xRot += swing;
                this.frontLeftLeg.xRot -= swing;
                this.backRightLeg.xRot -= swing;
                this.tail.yRot += Mth.sin(state.ageInTicks * 0.35F) * 0.45F;
            }
            case TOAD -> {
                float hop = Math.abs(Mth.sin(walkPos * 0.65F)) * walkSpeed;
                this.body.y -= hop * 3.0F;
                this.frontRightLeg.xRot -= hop * 0.6F;
                this.frontLeftLeg.xRot -= hop * 0.6F;
                this.backRightLeg.xRot += hop * 0.7F;
                this.backLeftLeg.xRot += hop * 0.7F;
                this.tail.visible = false;
            }
            case SNAKE -> {
                this.body.y += 4.5F;
                float slither = Mth.sin(state.ageInTicks * 0.3F + walkPos * 0.5F);
                this.body.yRot += slither * 0.18F;
                this.tail.yRot -= slither * 0.45F;
            }
            case SLUG -> {
                this.body.y += 4.5F;
                float pulse = 0.5F + 0.5F * Mth.sin(state.ageInTicks * 0.12F);
                this.body.xScale = 1.0F + pulse * 0.08F;
                this.body.zScale = 1.0F + pulse * 0.06F;
            }
        }
    }
}
