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
 * Uchiha Armored Susanoo — Massive 5-Segment Sweeping Crimson/Purple Energy Crescent Blade.
 */
public class SusanooSlashModel extends Model<JutsuVisualModels.VisualState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "susanoo_slash"), "main");

    private final ModelPart bladeCenter;
    private final ModelPart bladeUpper;
    private final ModelPart bladeLower;
    private final ModelPart auraTrail;
    private final ModelPart shockCrest;

    public SusanooSlashModel(ModelPart part) {
        super(part, RenderTypes::entityTranslucent);
        this.bladeCenter = part.getChild("blade_center");
        this.bladeUpper = part.getChild("blade_upper");
        this.bladeLower = part.getChild("blade_lower");
        this.auraTrail = part.getChild("aura_trail");
        this.shockCrest = part.getChild("shock_crest");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // 1. Massive central crescent blade core
        root.addOrReplaceChild("blade_center",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-8.0F, -2.0F, -6.0F, 16.0F, 4.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, -16.0F, -4.0F, 0.0F, 0.0F, -0.32F));

        // 2. Swept upper crescent horn
        PartDefinition upper = root.addOrReplaceChild("blade_upper",
                CubeListBuilder.create()
                        .texOffs(0, 12).addBox(5.5F, -1.5F, -2.5F, 12.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, -16.0F, -1.0F, 0.0F, -0.38F, -0.58F));
        upper.addOrReplaceChild("blade_upper_tip",
                CubeListBuilder.create().texOffs(0, 22).addBox(16.0F, -1.0F, -1.5F, 9.0F, 2.0F, 3.0F),
                PartPose.rotation(0.0F, -0.28F, -0.22F));

        // 3. Swept lower crescent horn
        PartDefinition lower = root.addOrReplaceChild("blade_lower",
                CubeListBuilder.create()
                        .texOffs(0, 12).addBox(-17.5F, -1.5F, -2.5F, 12.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, -16.0F, -1.0F, 0.0F, 0.38F, -0.06F));
        lower.addOrReplaceChild("blade_lower_tip",
                CubeListBuilder.create().texOffs(0, 22).addBox(-25.0F, -1.0F, -1.5F, 9.0F, 2.0F, 3.0F),
                PartPose.rotation(0.0F, 0.28F, 0.22F));

        // 4. Billowing Susanoo aura trail behind the arc
        PartDefinition trail = root.addOrReplaceChild("aura_trail",
                CubeListBuilder.create()
                        .texOffs(48, 0).addBox(-7.0F, -1.0F, 0.0F, 14.0F, 2.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, -16.0F, 0.5F, 0.05F, 0.0F, -0.32F));
        trail.addOrReplaceChild("aura_trail_l",
                CubeListBuilder.create().texOffs(48, 0).addBox(-19.0F, -1.0F, 1.5F, 14.0F, 2.0F, 7.0F),
                PartPose.rotation(0.0F, 0.35F, 0.18F));
        trail.addOrReplaceChild("aura_trail_r",
                CubeListBuilder.create().texOffs(48, 0).addBox(5.0F, -1.0F, 1.5F, 14.0F, 2.0F, 7.0F),
                PartPose.rotation(0.0F, -0.35F, -0.18F));

        // 5. Razor-sharp leading shock crest along front edge
        root.addOrReplaceChild("shock_crest",
                CubeListBuilder.create()
                        .texOffs(48, 12).addBox(-8.0F, -1.0F, -9.5F, 16.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -16.0F, -4.0F, 0.0F, 0.0F, -0.32F));

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(JutsuVisualModels.VisualState state) {
        super.setupAnim(state);
        float age = state.age();
        float progress = state.progress();

        float sweepScale = 0.85F + progress * 0.65F;
        float roll = -0.32F + Mth.sin(age * 0.35F) * 0.06F;

        this.bladeCenter.zRot = roll;
        this.bladeCenter.xScale = sweepScale;
        this.bladeUpper.xScale = sweepScale;
        this.bladeLower.xScale = sweepScale;

        this.shockCrest.zRot = roll;
        this.shockCrest.xScale = sweepScale * (1.02F + 0.06F * Mth.sin(age * 1.4F));
        this.shockCrest.z = -4.0F - Mth.sin(age * 0.8F) * 0.6F;

        this.auraTrail.zRot = roll;
        this.auraTrail.xScale = sweepScale;
        this.auraTrail.zScale = 1.0F + 0.25F * Mth.sin(age * 0.6F);
    }
}
