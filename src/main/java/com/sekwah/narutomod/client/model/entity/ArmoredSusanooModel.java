package com.sekwah.narutomod.client.model.entity;

import com.sekwah.narutomod.NarutoMod;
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
import net.minecraft.util.Mth;

/**
 * 3D Towering Samurai Armored Susanoo (Kanseitai Susanoo: Yoroi) enveloping the shinobi.
 * Uses a 128x128 spectral armor texture sheet featuring:
 * - Horned kabuto samurai helmet with tengu mask crest and glowing visor eyes
 * - Heavy torso cuirass, dorsal spine, lateral spectral ribcage frame, and waist tassets
 * - Three-tiered samurai sode pauldrons and articulated armored limbs
 * - Grand energy katana with flaming chakra aura sheath held in the right hand
 */
public class ArmoredSusanooModel extends HumanoidModel<HumanoidRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "armored_susanoo"), "main");

    private final ModelPart visorEyes;
    private final ModelPart maskCrest;
    private final ModelPart torsoArmor;
    private final ModelPart chestPlate;
    private final ModelPart tassetFront;
    private final ModelPart[] ribLeftFrontParts;
    private final ModelPart[] ribRightFrontParts;
    private final ModelPart swordAura;

    public ArmoredSusanooModel(ModelPart root) {
        super(root);
        this.visorEyes = this.head.getChild("visor_eyes");
        this.maskCrest = this.head.getChild("mask_crest");
        this.torsoArmor = this.body.getChild("torso_armor");
        this.chestPlate = this.body.getChild("chest_plate");
        this.tassetFront = this.body.getChild("waist_tassets").getChild("tasset_front");
        ModelPart ribLeft = this.body.getChild("rib_left");
        ModelPart ribRight = this.body.getChild("rib_right");
        this.ribLeftFrontParts = new ModelPart[3];
        this.ribRightFrontParts = new ModelPart[3];
        for (int i = 0; i < 3; i++) {
            this.ribLeftFrontParts[i] = ribLeft.getChild("rib_left_front_" + i);
            this.ribRightFrontParts[i] = ribRight.getChild("rib_right_front_" + i);
        }
        this.swordAura = this.rightArm.getChild("sword_hilt").getChild("sword_blade").getChild("sword_aura");
    }

    public void setFirstPersonView(boolean firstPerson) {
        boolean visible = !firstPerson;
        this.head.visible = visible;
        this.visorEyes.visible = visible;
        this.maskCrest.visible = visible;
        this.torsoArmor.visible = visible;
        this.chestPlate.visible = visible;
        this.rightArm.visible = visible;
        this.leftArm.visible = visible;
        this.tassetFront.visible = visible;
        for (ModelPart part : this.ribLeftFrontParts) {
            part.visible = visible;
        }
        for (ModelPart part : this.ribRightFrontParts) {
            part.visible = visible;
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();

        // 1. Head: Samurai Kabuto Helmet, Kuwagata Horns, Tengu Mask Crest & Glowing Visor Eyes
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.5F, -8.5F, -4.5F, 9.0F, 9.0F, 9.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);

        head.addOrReplaceChild("helmet_crown",
                CubeListBuilder.create()
                        .texOffs(36, 0)
                        .addBox(-5.5F, -10.5F, -5.5F, 11.0F, 4.0F, 11.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        head.addOrReplaceChild("helmet_shikoro_back",
                CubeListBuilder.create()
                        .texOffs(80, 0)
                        .addBox(-6.0F, -5.0F, 1.5F, 12.0F, 5.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 0.2F, 0.0F, 0.14F, 0.0F, 0.0F));

        PartDefinition leftHorn = head.addOrReplaceChild("left_horn",
                CubeListBuilder.create()
                        .texOffs(112, 0)
                        .addBox(-1.0F, -5.0F, -0.75F, 2.0F, 5.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(2.8F, -10.0F, -4.4F, -0.20F, 0.0F, 0.42F));
        leftHorn.addOrReplaceChild("left_horn_tip",
                CubeListBuilder.create()
                        .texOffs(120, 0)
                        .addBox(-0.75F, -4.5F, -0.5F, 2.0F, 5.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.2F, -4.6F, 0.0F, -0.18F, 0.0F, -0.32F));

        PartDefinition rightHorn = head.addOrReplaceChild("right_horn",
                CubeListBuilder.create()
                        .texOffs(112, 0)
                        .addBox(-1.0F, -5.0F, -0.75F, 2.0F, 5.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-2.8F, -10.0F, -4.4F, -0.20F, 0.0F, -0.42F));
        rightHorn.addOrReplaceChild("right_horn_tip",
                CubeListBuilder.create()
                        .texOffs(120, 0)
                        .addBox(-1.25F, -4.5F, -0.5F, 2.0F, 5.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-0.2F, -4.6F, 0.0F, -0.18F, 0.0F, 0.32F));

        PartDefinition maskCrest = head.addOrReplaceChild("mask_crest",
                CubeListBuilder.create()
                        .texOffs(90, 10)
                        .addBox(-2.5F, -4.0F, -5.6F, 5.0F, 4.0F, 2.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        maskCrest.addOrReplaceChild("forehead_crest",
                CubeListBuilder.create()
                        .texOffs(80, 10)
                        .addBox(-2.0F, -11.5F, -6.2F, 4.0F, 4.0F, 1.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        head.addOrReplaceChild("visor_eyes",
                CubeListBuilder.create()
                        .texOffs(104, 10)
                        .addBox(-3.5F, -5.8F, -4.85F, 7.0F, 2.0F, 1.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        // 2. Body: Armored Cuirass, Spectral Ribcage Frame, Dorsal Spine & Samurai Waist Tassets
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("torso_armor",
                CubeListBuilder.create()
                        .texOffs(0, 18)
                        .addBox(-5.5F, -0.5F, -3.5F, 11.0F, 12.0F, 7.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        body.addOrReplaceChild("chest_plate",
                CubeListBuilder.create()
                        .texOffs(36, 18)
                        .addBox(-4.0F, 1.0F, -4.3F, 8.0F, 7.0F, 1.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        body.addOrReplaceChild("dorsal_spine",
                CubeListBuilder.create()
                        .texOffs(54, 18)
                        .addBox(-1.5F, -2.0F, 3.6F, 3.0F, 14.0F, 2.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        PartDefinition ribLeft = body.addOrReplaceChild("rib_left", CubeListBuilder.create(), PartPose.ZERO);
        addSpectralRibWing(ribLeft, "rib_left", 1.0F);
        PartDefinition ribRight = body.addOrReplaceChild("rib_right", CubeListBuilder.create(), PartPose.ZERO);
        addSpectralRibWing(ribRight, "rib_right", -1.0F);

        PartDefinition tassets = body.addOrReplaceChild("waist_tassets", CubeListBuilder.create(),
                PartPose.offset(0.0F, 11.0F, 0.0F));
        tassets.addOrReplaceChild("tasset_front",
                CubeListBuilder.create()
                        .texOffs(64, 28)
                        .addBox(-5.0F, 0.0F, -1.0F, 10.0F, 6.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 0.0F, -3.6F, -0.18F, 0.0F, 0.0F));
        tassets.addOrReplaceChild("tasset_back",
                CubeListBuilder.create()
                        .texOffs(64, 28)
                        .addBox(-5.0F, 0.0F, -1.0F, 10.0F, 6.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.6F, 0.18F, 0.0F, 0.0F));
        tassets.addOrReplaceChild("tasset_left",
                CubeListBuilder.create()
                        .texOffs(88, 24)
                        .addBox(-1.0F, 0.0F, -3.5F, 2.0F, 6.0F, 7.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(5.6F, 0.0F, 0.0F, 0.0F, 0.0F, -0.22F));
        tassets.addOrReplaceChild("tasset_right",
                CubeListBuilder.create()
                        .texOffs(88, 24)
                        .addBox(-1.0F, 0.0F, -3.5F, 2.0F, 6.0F, 7.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-5.6F, 0.0F, 0.0F, 0.0F, 0.0F, 0.22F));

        // 3. Arms: Layered Samurai Pauldrons + Articulated Armored Forearms + Grand Energy Katana
        PartDefinition rightArm = root.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(0, 38)
                        .addBox(-2.5F, -2.0F, -2.5F, 5.0F, 12.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offset(-5.0F, 2.0F, 0.0F));
        rightArm.addOrReplaceChild("right_gauntlet",
                CubeListBuilder.create()
                        .texOffs(40, 38)
                        .addBox(-3.0F, 4.5F, -3.0F, 6.0F, 6.0F, 6.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        addSamuraiPauldron(rightArm, "right_pauldron", -1.0F);

        // Grand Energy Katana gripped in the right hand
        PartDefinition swordHilt = rightArm.addOrReplaceChild("sword_hilt",
                CubeListBuilder.create()
                        .texOffs(64, 38)
                        .addBox(-0.75F, -0.75F, -4.0F, 2.0F, 2.0F, 7.0F, CubeDeformation.NONE)
                        .texOffs(82, 38)
                        .addBox(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-0.5F, 9.0F, -1.5F, 0.26F, 0.0F, 0.0F));

        PartDefinition swordBlade = swordHilt.addOrReplaceChild("sword_blade",
                CubeListBuilder.create()
                        .texOffs(0, 88)
                        .addBox(-0.5F, -1.6F, -25.0F, 1.0F, 3.0F, 20.0F, CubeDeformation.NONE)
                        .texOffs(42, 88)
                        .addBox(-0.5F, -1.2F, -29.0F, 1.0F, 2.0F, 4.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        swordBlade.addOrReplaceChild("sword_aura",
                CubeListBuilder.create()
                        .texOffs(56, 88)
                        .addBox(-1.2F, -2.5F, -27.5F, 2.0F, 5.0F, 22.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        PartDefinition leftArm = root.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(20, 38)
                        .addBox(-2.5F, -2.0F, -2.5F, 5.0F, 12.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offset(5.0F, 2.0F, 0.0F));
        leftArm.addOrReplaceChild("left_gauntlet",
                CubeListBuilder.create()
                        .texOffs(40, 38)
                        .addBox(-3.0F, 4.5F, -3.0F, 6.0F, 6.0F, 6.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        addSamuraiPauldron(leftArm, "left_pauldron", 1.0F);

        // 4. Legs: Armored Suneate Greaves & Knee Guards
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg",
                CubeListBuilder.create()
                        .texOffs(0, 68)
                        .addBox(-2.5F, 0.0F, -2.5F, 5.0F, 12.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offset(-1.9F, 12.0F, 0.0F));
        rightLeg.addOrReplaceChild("right_knee",
                CubeListBuilder.create()
                        .texOffs(40, 68)
                        .addBox(-2.75F, 3.5F, -3.0F, 5.0F, 3.0F, 1.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        PartDefinition leftLeg = root.addOrReplaceChild("left_leg",
                CubeListBuilder.create()
                        .texOffs(20, 68)
                        .addBox(-2.5F, 0.0F, -2.5F, 5.0F, 12.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offset(1.9F, 12.0F, 0.0F));
        leftLeg.addOrReplaceChild("left_knee",
                CubeListBuilder.create()
                        .texOffs(40, 68)
                        .addBox(-2.25F, 3.5F, -3.0F, 5.0F, 3.0F, 1.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void addSpectralRibWing(PartDefinition ribRoot, String name, float dirSign) {
        for (int i = 0; i < 3; i++) {
            float y = 1.0F + i * 3.5F;
            float xOffset = dirSign * (6.2F + (i == 1 ? 0.5F : 0.0F));
            ribRoot.addOrReplaceChild(name + "_flank_" + i,
                    CubeListBuilder.create()
                            .texOffs(64, 18)
                            .addBox(-1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 8.0F, CubeDeformation.NONE),
                    PartPose.offsetAndRotation(xOffset, y, 0.0F, 0.0F, 0.0F, dirSign * -0.10F));
            ribRoot.addOrReplaceChild(name + "_back_" + i,
                    CubeListBuilder.create()
                            .texOffs(84, 18)
                            .addBox(-2.5F, -1.0F, -1.0F, 5.0F, 2.0F, 2.0F, CubeDeformation.NONE),
                    PartPose.offsetAndRotation(dirSign * 3.8F, y, 3.8F, 0.0F, dirSign * 0.28F, 0.0F));
            ribRoot.addOrReplaceChild(name + "_front_" + i,
                    CubeListBuilder.create()
                            .texOffs(84, 18)
                            .addBox(-2.5F, -1.0F, -1.0F, 5.0F, 2.0F, 2.0F, CubeDeformation.NONE),
                    PartPose.offsetAndRotation(dirSign * 4.4F, y, -3.8F, 0.0F, dirSign * -0.32F, 0.0F));
        }
    }

    private static void addSamuraiPauldron(PartDefinition arm, String name, float dirSign) {
        PartDefinition pauldron = arm.addOrReplaceChild(name,
                CubeListBuilder.create()
                        .texOffs(0, 56)
                        .addBox(-3.5F, -3.5F, -3.5F, 7.0F, 3.0F, 7.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(dirSign * 0.8F, -0.5F, 0.0F, 0.0F, 0.0F, dirSign * 0.14F));
        pauldron.addOrReplaceChild(name + "_mid",
                CubeListBuilder.create()
                        .texOffs(28, 56)
                        .addBox(-3.5F, -1.0F, -3.0F, 7.0F, 3.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(dirSign * 0.35F, 0.6F, 0.0F, 0.0F, 0.0F, dirSign * 0.10F));
        pauldron.addOrReplaceChild(name + "_low",
                CubeListBuilder.create()
                        .texOffs(54, 56)
                        .addBox(-3.0F, 1.5F, -2.5F, 6.0F, 3.0F, 5.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(dirSign * 0.55F, 0.8F, 0.0F, 0.0F, 0.0F, dirSign * 0.08F));
        pauldron.addOrReplaceChild(name + "_spike",
                CubeListBuilder.create()
                        .texOffs(76, 56)
                        .addBox(-1.0F, -6.0F, -1.5F, 2.0F, 4.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(dirSign * 1.8F, -1.0F, 0.0F, 0.0F, 0.0F, dirSign * 0.38F));
    }

    @Override
    public void setupAnim(HumanoidRenderState state) {
        super.setupAnim(state);
        if (state != null) {
            float pulse = 1.0F + 0.06F * Mth.sin(state.ageInTicks * 0.22F);
            this.swordAura.xScale = pulse;
            this.swordAura.yScale = pulse;
        }
    }
}
