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
 * 3D articulated Aoda-inspired Serpent Summon model using a 128x128 texture sheet.
 * Features a reared flared hood, triangular viper skull with brow crests, vertical slit eyes,
 * hinged fanged jaw, protruding forked crimson tongue, and 7 independently articulated
 * sinuous body/tail segments with dorsal diamond scales and cream belly plates.
 */
public class SnakeSummonModel extends EntityModel<ShinobiSummonRenderer.SummonRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "summon_snake"), "main");

    private final ModelPart body;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart tongue;
    private final ModelPart seg1;
    private final ModelPart seg2;
    private final ModelPart seg3;
    private final ModelPart seg4;
    private final ModelPart seg5;
    private final ModelPart seg6;
    private final ModelPart seg7;

    public SnakeSummonModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.neck = this.body.getChild("neck");
        this.head = this.neck.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.tongue = this.head.getChild("tongue");
        this.seg1 = this.body.getChild("seg_1");
        this.seg2 = this.seg1.getChild("seg_2");
        this.seg3 = this.seg2.getChild("seg_3");
        this.seg4 = this.seg3.getChild("seg_4");
        this.seg5 = this.seg4.getChild("seg_5");
        this.seg6 = this.seg5.getChild("seg_6");
        this.seg7 = this.seg6.getChild("seg_7");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Coiled anterior base resting cleanly on ground Y = 24.0 (21.0 + 3.0)
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.5F, -3.0F, -3.5F, 9.0F, 6.0F, 7.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 21.0F, -6.0F));

        // Reared serpent neck + flared lateral hood ridges
        PartDefinition neck = body.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(34, 0)
                        .addBox(-3.5F, -9.0F, -2.5F, 7.0F, 10.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -2.5F, -1.5F, 0.24F, 0.0F, 0.0F));

        neck.addOrReplaceChild("hood_right",
                CubeListBuilder.create()
                        .texOffs(60, 0)
                        .addBox(-1.5F, -7.0F, -2.0F, 3.0F, 7.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-3.6F, -1.2F, 0.0F, 0.0F, 0.18F, -0.14F));

        neck.addOrReplaceChild("hood_left",
                CubeListBuilder.create()
                        .texOffs(76, 0)
                        .addBox(-1.5F, -7.0F, -2.0F, 3.0F, 7.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(3.6F, -1.2F, 0.0F, 0.0F, -0.18F, 0.14F));

        // Triangular viper head with brow crests, slit eyes, hinged fanged jaw, and forked tongue
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 16)
                        .addBox(-4.0F, -4.0F, -6.5F, 8.0F, 4.0F, 8.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -8.8F, -0.5F, -0.22F, 0.0F, 0.0F));

        head.addOrReplaceChild("snout",
                CubeListBuilder.create()
                        .texOffs(34, 16)
                        .addBox(-2.5F, -3.0F, -10.5F, 5.0F, 3.0F, 4.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        head.addOrReplaceChild("right_brow",
                CubeListBuilder.create()
                        .texOffs(86, 16)
                        .addBox(-1.5F, -1.5F, -3.0F, 3.0F, 2.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-3.2F, -3.6F, -3.8F, 0.08F, -0.14F, 0.18F));

        head.addOrReplaceChild("left_brow",
                CubeListBuilder.create()
                        .texOffs(106, 16)
                        .addBox(-1.5F, -1.5F, -3.0F, 3.0F, 2.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(3.2F, -3.6F, -3.8F, 0.08F, 0.14F, -0.18F));

        head.addOrReplaceChild("right_eye",
                CubeListBuilder.create()
                        .texOffs(92, 0)
                        .addBox(-0.5F, -1.0F, -1.5F, 1.0F, 2.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(-3.9F, -2.0F, -5.0F));

        head.addOrReplaceChild("left_eye",
                CubeListBuilder.create()
                        .texOffs(102, 0)
                        .addBox(-0.5F, -1.0F, -1.5F, 1.0F, 2.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(3.9F, -2.0F, -5.0F));

        head.addOrReplaceChild("right_fang",
                CubeListBuilder.create()
                        .texOffs(92, 6)
                        .addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(-1.7F, -0.4F, -9.4F));

        head.addOrReplaceChild("left_fang",
                CubeListBuilder.create()
                        .texOffs(98, 6)
                        .addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(1.7F, -0.4F, -9.4F));

        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(54, 16)
                        .addBox(-3.0F, 0.0F, -9.5F, 6.0F, 2.0F, 9.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 0.0F, 0.2F));

        head.addOrReplaceChild("tongue",
                CubeListBuilder.create()
                        .texOffs(104, 6)
                        .addBox(-1.0F, -0.5F, -5.0F, 2.0F, 1.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 0.0F, -8.5F));

        // 7 independently articulated sinuous body/tail segments resting at ground Y = 24.0
        PartDefinition seg1 = body.addOrReplaceChild("seg_1",
                CubeListBuilder.create()
                        .texOffs(0, 32)
                        .addBox(-4.0F, -3.0F, 0.0F, 8.0F, 6.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 0.0F, 3.3F));

        PartDefinition seg2 = seg1.addOrReplaceChild("seg_2",
                CubeListBuilder.create()
                        .texOffs(28, 32)
                        .addBox(-3.5F, -2.5F, 0.0F, 7.0F, 5.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 0.5F, 4.6F));

        PartDefinition seg3 = seg2.addOrReplaceChild("seg_3",
                CubeListBuilder.create()
                        .texOffs(54, 32)
                        .addBox(-3.5F, -2.5F, 0.0F, 7.0F, 5.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 0.0F, 4.6F));

        PartDefinition seg4 = seg3.addOrReplaceChild("seg_4",
                CubeListBuilder.create()
                        .texOffs(80, 32)
                        .addBox(-3.0F, -2.0F, 0.0F, 6.0F, 4.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 0.5F, 4.6F));

        PartDefinition seg5 = seg4.addOrReplaceChild("seg_5",
                CubeListBuilder.create()
                        .texOffs(0, 46)
                        .addBox(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 0.0F, 4.6F));

        PartDefinition seg6 = seg5.addOrReplaceChild("seg_6",
                CubeListBuilder.create()
                        .texOffs(22, 46)
                        .addBox(-2.0F, -1.5F, 0.0F, 4.0F, 3.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 0.5F, 4.6F));

        seg6.addOrReplaceChild("seg_7",
                CubeListBuilder.create()
                        .texOffs(42, 46)
                        .addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 0.5F, 4.6F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(ShinobiSummonRenderer.SummonRenderState state) {
        super.setupAnim(state);
        this.resetPose();

        float age = state.ageInTicks;
        float walkSpeed = Math.min(state.walkAnimationSpeed, 1.0F);
        float phase = age * 0.24F + state.walkAnimationPos * 0.55F;
        float amp = 0.14F + walkSpeed * 0.26F;

        // 1. Travelling sine-wave slither down all 7 segments
        this.body.yRot += Mth.sin(phase) * (amp * 0.45F);
        this.seg1.yRot += Mth.sin(phase - 0.70F) * amp;
        this.seg2.yRot += Mth.sin(phase - 1.40F) * (amp * 1.15F);
        this.seg3.yRot += Mth.sin(phase - 2.10F) * (amp * 1.25F);
        this.seg4.yRot += Mth.sin(phase - 2.80F) * (amp * 1.30F);
        this.seg5.yRot += Mth.sin(phase - 3.50F) * (amp * 1.35F);
        this.seg6.yRot += Mth.sin(phase - 4.20F) * (amp * 1.40F);
        this.seg7.yRot += Mth.sin(phase - 4.90F) * (amp * 1.45F);

        // 2. Head tracking & poised neck sway
        this.neck.yRot -= Mth.sin(phase) * (amp * 0.35F);
        this.head.yRot += Mth.clamp(state.yRot, -45.0F, 45.0F) * Mth.DEG_TO_RAD * 0.75F;
        this.head.xRot += Mth.clamp(state.xRot, -30.0F, 30.0F) * Mth.DEG_TO_RAD * 0.55F;

        // 3. Flicking forked crimson tongue
        float tongueFlick = Math.max(0.0F, Mth.sin(age * 0.28F));
        this.tongue.z -= tongueFlick * 2.2F;
        this.tongue.xRot += Mth.sin(age * 0.9F) * 0.12F * tongueFlick;

        // 4. Striking rear-up + wide fanged jaw lunge on attack
        float strike = Math.max(state.actionAnim, state.attackAnim);
        if (strike > 0.0F) {
            float rear = Mth.sin(strike * Mth.PI);
            this.neck.xRot += rear * 0.42F;
            this.neck.y -= rear * 1.5F;
            this.head.xRot -= rear * 0.32F;
            this.jaw.xRot += rear * 0.75F;
            this.tongue.z -= rear * 1.5F;
        }
    }
}
