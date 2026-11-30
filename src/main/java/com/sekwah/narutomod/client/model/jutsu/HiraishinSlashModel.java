package com.sekwah.narutomod.client.model.jutsu;

import com.sekwah.narutomod.NarutoMod;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/**
 * Hiraishin: Ni no Dan — Ground Golden Flying Raijin Formula Seal, Crossed Crescent Arc Blades &amp; Thunderbolt Core.
 */
public class HiraishinSlashModel extends Model<JutsuVisualModels.VisualState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "hiraishin_slash"), "main");

    private final ModelPart groundSeal;
    private final ModelPart slashLeft;
    private final ModelPart slashRight;
    private final ModelPart thunderboltCore;

    public HiraishinSlashModel(ModelPart part) {
        super(part, RenderTypes::entityTranslucent);
        this.groundSeal = part.getChild("ground_seal");
        this.slashLeft = part.getChild("slash_left");
        this.slashRight = part.getChild("slash_right");
        this.thunderboltCore = part.getChild("thunderbolt_core");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Ground golden Flying Raijin formula seal
        PartDefinition seal = root.addOrReplaceChild("ground_seal",
                CubeListBuilder.create()
                        .texOffs(0, 6).addBox(-6.0F, -0.5F, -6.0F, 12.0F, 1.0F, 12.0F),
                PartPose.ZERO);
        JutsuModelGeometryHelper.addCircularXZRing(seal, "seal_ring_seg_", 12, 13.5F,
                -0.6F, 0.0F, 0.0F, 0, 0,
                -3.0F, -0.45F, -1.0F, 6.0F, 1.0F, 2.0F);
        seal.addOrReplaceChild("formula_cross_a",
                CubeListBuilder.create().texOffs(0, 0).addBox(-12.5F, -0.45F, -0.9F, 6.0F, 1.0F, 2.0F),
                PartPose.rotation(0.0F, 0.7854F, 0.0F));
        seal.addOrReplaceChild("formula_cross_b",
                CubeListBuilder.create().texOffs(0, 0).addBox(6.5F, -0.45F, -0.9F, 6.0F, 1.0F, 2.0F),
                PartPose.rotation(0.0F, 0.7854F, 0.0F));

        // Crossed twin lightning-fast crescent arc blades (slash_left & slash_right)
        PartDefinition left = root.addOrReplaceChild("slash_left",
                CubeListBuilder.create()
                        .texOffs(52, 0).addBox(-6.0F, -1.0F, -1.5F, 12.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -14.0F, 0.0F, 0.15F, 0.0F, 0.68F));
        left.addOrReplaceChild("slash_left_wing_a",
                CubeListBuilder.create().texOffs(52, 8).addBox(-13.5F, -0.5F, -1.0F, 9.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.28F, -0.22F));
        left.addOrReplaceChild("slash_left_wing_b",
                CubeListBuilder.create().texOffs(52, 8).addBox(4.5F, -0.5F, -1.0F, 9.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.28F, 0.22F));

        PartDefinition right = root.addOrReplaceChild("slash_right",
                CubeListBuilder.create()
                        .texOffs(52, 0).addBox(-6.0F, -1.0F, -1.5F, 12.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -14.0F, 0.0F, -0.15F, 0.0F, -0.68F));
        right.addOrReplaceChild("slash_right_wing_a",
                CubeListBuilder.create().texOffs(52, 8).addBox(-13.5F, -0.5F, -1.0F, 9.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.28F, -0.22F));
        right.addOrReplaceChild("slash_right_wing_b",
                CubeListBuilder.create().texOffs(52, 8).addBox(4.5F, -0.5F, -1.0F, 9.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.28F, 0.22F));

        // Vertical jagged thunderbolt core
        PartDefinition bolt = root.addOrReplaceChild("thunderbolt_core",
                CubeListBuilder.create()
                        .texOffs(16, 22).addBox(-2.0F, -14.0F, -2.0F, 4.0F, 14.0F, 4.0F),
                PartPose.offset(0.0F, -4.0F, 0.0F));
        bolt.addOrReplaceChild("bolt_upper",
                CubeListBuilder.create().texOffs(0, 22).addBox(-1.5F, -10.0F, -1.5F, 3.0F, 10.0F, 3.0F),
                PartPose.offsetAndRotation(0.8F, -13.0F, 0.0F, 0.14F, 0.45F, -0.22F));
        bolt.addOrReplaceChild("bolt_lower",
                CubeListBuilder.create().texOffs(0, 22).addBox(-1.5F, -6.0F, -1.5F, 3.0F, 10.0F, 3.0F),
                PartPose.offsetAndRotation(-0.8F, 2.0F, 0.0F, -0.14F, -0.45F, 0.22F));

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(JutsuVisualModels.VisualState state) {
        super.setupAnim(state);
        float age = state.age();
        float progress = state.progress();

        float snap = Mth.clamp(age / 3.5F, 0.20F, 1.15F);
        float decay = 1.0F - progress * 0.25F;

        this.groundSeal.yRot = age * 0.42F * (1.0F - progress * 0.5F);

        this.slashLeft.zRot = 0.68F + Mth.sin(age * 0.9F) * 0.08F;
        this.slashLeft.xScale = snap * 1.25F;
        this.slashLeft.yScale = decay;

        this.slashRight.zRot = -0.68F - Mth.sin(age * 0.9F) * 0.08F;
        this.slashRight.xScale = snap * 1.25F;
        this.slashRight.yScale = decay;

        float flicker = 0.85F + 0.25F * Mth.sin(age * 2.6F);
        this.thunderboltCore.yRot = age * 1.15F;
        this.thunderboltCore.xScale = flicker;
        this.thunderboltCore.zScale = flicker;
    }
}
