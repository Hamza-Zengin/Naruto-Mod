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
 * 3D articulated Katsuyu-inspired Healer Slug Summon model using a 128x128 texture sheet.
 * Features a soft 4-segment undulating pearl-white body with cobalt-blue dorsal stripes,
 * 2 pairs of swaying antennae (upper eye stalks + lower sensory feelers),
 * and a glowing emerald/cyan healing core crest.
 */
public class SlugSummonModel extends EntityModel<ShinobiSummonRenderer.SummonRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "summon_slug"), "main");

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart rightUpperAntenna;
    private final ModelPart leftUpperAntenna;
    private final ModelPart rightLowerFeeler;
    private final ModelPart leftLowerFeeler;
    private final ModelPart seg2;
    private final ModelPart healingCrest;
    private final ModelPart seg3;
    private final ModelPart seg4;

    public SlugSummonModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.rightUpperAntenna = this.head.getChild("right_upper_antenna");
        this.leftUpperAntenna = this.head.getChild("left_upper_antenna");
        this.rightLowerFeeler = this.head.getChild("right_lower_feeler");
        this.leftLowerFeeler = this.head.getChild("left_lower_feeler");
        this.seg2 = this.body.getChild("seg_2");
        this.healingCrest = this.seg2.getChild("healing_crest");
        this.seg3 = this.seg2.getChild("seg_3");
        this.seg4 = this.seg3.getChild("seg_4");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Segment 1 (anterior mantle body) resting cleanly at Y = 24.0 (20.0 + 4.0)
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-7.0F, -4.0F, -5.0F, 14.0F, 8.0F, 8.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 20.0F, -5.0F));

        // Soft rounded slug head + 2 pairs of antennae (upper eye stalks + lower sensory feelers)
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(46, 0)
                        .addBox(-5.0F, -4.0F, -5.0F, 10.0F, 7.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -0.8F, -4.5F));

        PartDefinition rightUpperAntenna = head.addOrReplaceChild("right_upper_antenna",
                CubeListBuilder.create()
                        .texOffs(80, 8)
                        .addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-3.0F, -3.5F, -3.0F, 0.32F, 0.0F, -0.24F));
        rightUpperAntenna.addOrReplaceChild("right_eye_bulb",
                CubeListBuilder.create()
                        .texOffs(100, 8)
                        .addBox(-1.5F, -8.0F, -1.5F, 3.0F, 2.0F, 3.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        PartDefinition leftUpperAntenna = head.addOrReplaceChild("left_upper_antenna",
                CubeListBuilder.create()
                        .texOffs(90, 8)
                        .addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(3.0F, -3.5F, -3.0F, 0.32F, 0.0F, 0.24F));
        leftUpperAntenna.addOrReplaceChild("left_eye_bulb",
                CubeListBuilder.create()
                        .texOffs(114, 8)
                        .addBox(-1.5F, -8.0F, -1.5F, 3.0F, 2.0F, 3.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        head.addOrReplaceChild("right_lower_feeler",
                CubeListBuilder.create()
                        .texOffs(102, 0)
                        .addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-3.2F, 0.5F, -4.5F, 0.80F, -0.25F, -0.22F));

        head.addOrReplaceChild("left_lower_feeler",
                CubeListBuilder.create()
                        .texOffs(108, 0)
                        .addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(3.2F, 0.5F, -4.5F, 0.80F, 0.25F, 0.22F));

        // Segments 2, 3, 4 chained cleanly at ground Y = 24.0 + emerald/cyan healing core crest
        PartDefinition seg2 = body.addOrReplaceChild("seg_2",
                CubeListBuilder.create()
                        .texOffs(0, 18)
                        .addBox(-8.0F, -5.0F, 0.0F, 16.0F, 10.0F, 8.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -1.0F, 2.8F));

        seg2.addOrReplaceChild("healing_crest",
                CubeListBuilder.create()
                        .texOffs(80, 0)
                        .addBox(-3.0F, -6.5F, 2.0F, 6.0F, 2.0F, 4.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        PartDefinition seg3 = seg2.addOrReplaceChild("seg_3",
                CubeListBuilder.create()
                        .texOffs(50, 18)
                        .addBox(-6.5F, -4.0F, 0.0F, 13.0F, 8.0F, 7.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 1.0F, 7.8F));

        seg3.addOrReplaceChild("seg_4",
                CubeListBuilder.create()
                        .texOffs(0, 38)
                        .addBox(-4.5F, -2.5F, 0.0F, 9.0F, 5.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 1.5F, 6.8F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(ShinobiSummonRenderer.SummonRenderState state) {
        super.setupAnim(state);
        this.resetPose();

        float age = state.ageInTicks;
        float walkSpeed = Math.min(state.walkAnimationSpeed, 1.0F);
        float glideFreq = 0.14F + walkSpeed * 0.16F;
        float glidePhase = age * glideFreq + state.walkAnimationPos * 0.45F;

        // 1. Gentle peristaltic glide wave across the 4 body segments
        float w1 = Mth.sin(glidePhase);
        float w2 = Mth.sin(glidePhase - 1.0F);
        float w3 = Mth.sin(glidePhase - 2.0F);
        float w4 = Mth.sin(glidePhase - 3.0F);

        this.body.xScale = 1.0F + w1 * 0.05F;
        this.body.zScale = 1.0F - w1 * 0.04F;
        this.seg2.xScale = 1.0F + w2 * 0.06F;
        this.seg2.yScale = 1.0F - w2 * 0.04F;
        this.seg3.xScale = 1.0F + w3 * 0.06F;
        this.seg3.yRot += w3 * (0.06F + walkSpeed * 0.10F);
        this.seg4.xScale = 1.0F + w4 * 0.05F;
        this.seg4.yRot += w4 * (0.08F + walkSpeed * 0.14F);

        // 2. Soft head turn & swaying upper eye stalks + lower sensory feelers
        this.head.yRot += Mth.clamp(state.yRot, -35.0F, 35.0F) * Mth.DEG_TO_RAD * 0.60F;
        this.head.xRot += Mth.clamp(state.xRot, -25.0F, 25.0F) * Mth.DEG_TO_RAD * 0.40F;

        float swayX = Mth.sin(age * 0.12F) * 0.14F;
        float swayZ = Mth.cos(age * 0.10F) * 0.12F;
        this.rightUpperAntenna.xRot += swayX;
        this.rightUpperAntenna.zRot += swayZ;
        this.leftUpperAntenna.xRot -= swayX * 0.8F;
        this.leftUpperAntenna.zRot -= swayZ;
        this.rightLowerFeeler.xRot += Mth.cos(age * 0.16F) * 0.18F;
        this.leftLowerFeeler.xRot += Mth.sin(age * 0.16F) * 0.18F;

        // 3. Healing-pulse body swell & glowing core crest expansion
        float healPulse = state.actionAnim;
        if (healPulse > 0.0F) {
            float swell = Mth.sin(healPulse * Mth.PI);
            this.body.xScale += swell * 0.10F;
            this.body.yScale += swell * 0.08F;
            this.seg2.xScale += swell * 0.14F;
            this.seg2.yScale += swell * 0.12F;
            this.seg3.xScale += swell * 0.10F;
            this.healingCrest.xScale = 1.0F + swell * 0.25F;
            this.healingCrest.yScale = 1.0F + swell * 0.35F;
            this.healingCrest.zScale = 1.0F + swell * 0.25F;
        }
    }
}
