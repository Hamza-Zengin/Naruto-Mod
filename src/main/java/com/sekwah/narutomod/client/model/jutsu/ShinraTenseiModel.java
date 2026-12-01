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
 * Rinnegan: Shinra Tensei — Anime Multi-Layered Ground Shockwaves, Pressure Equator &amp; Tilted Gravity Refraction Rings.
 */
public class ShinraTenseiModel extends Model<JutsuVisualModels.VisualState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "shinra_tensei"), "main");

    private final ModelPart groundShockInner;
    private final ModelPart groundShockOuter;
    private final ModelPart refractionRing1;
    private final ModelPart refractionRing2;
    private final ModelPart refractionRing3;
    private final ModelPart pressureEquator;

    public ShinraTenseiModel(ModelPart part) {
        super(part, RenderTypes::entityTranslucent);
        this.groundShockInner = part.getChild("ground_shock_inner");
        this.groundShockOuter = part.getChild("ground_shock_outer");
        this.refractionRing1 = part.getChild("refraction_ring_1");
        this.refractionRing2 = part.getChild("refraction_ring_2");
        this.refractionRing3 = part.getChild("refraction_ring_3");
        this.pressureEquator = part.getChild("pressure_equator");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // 24-segment inner & outer flared ground shock/dust wave rings
        PartDefinition shockInner = root.addOrReplaceChild("ground_shock_inner", CubeListBuilder.create(), PartPose.ZERO);
        JutsuModelGeometryHelper.addCircularXZRing(shockInner, "gsi_seg_", 24, 18.0F,
                -1.2F, 0.24F, 0.0F, 16, 48,
                -2.7F, -0.5F, -1.2F, 5.4F, 1.0F, 2.4F);

        PartDefinition shockOuter = root.addOrReplaceChild("ground_shock_outer", CubeListBuilder.create(), PartPose.ZERO);
        JutsuModelGeometryHelper.addCircularXZRing(shockOuter, "gso_seg_", 24, 24.0F,
                -0.8F, -0.18F, 0.0F, 24, 34,
                -3.5F, -0.4F, -1.4F, 7.0F, 0.8F, 2.8F);

        // 3 Tilted 20-segment silver-lavender gravity refraction rings around dome center
        PartDefinition r1 = root.addOrReplaceChild("refraction_ring_1", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -10.5F, 0.0F, 0.38F, 0.0F, 0.24F));
        JutsuModelGeometryHelper.addCircularXZRing(r1, "rr1_seg_", 20, 16.5F,
                0.0F, 0.0F, 0.0F, 20, 60,
                -2.9F, -0.4F, -0.6F, 5.8F, 0.8F, 1.2F);

        PartDefinition r2 = root.addOrReplaceChild("refraction_ring_2", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -10.5F, 0.0F, -0.42F, 0.0F, 0.36F));
        JutsuModelGeometryHelper.addCircularXZRing(r2, "rr2_seg_", 20, 18.5F,
                0.0F, 0.0F, 0.0F, 36, 44,
                -3.2F, -0.4F, -0.6F, 6.4F, 0.8F, 1.2F);

        PartDefinition r3 = root.addOrReplaceChild("refraction_ring_3", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, -10.5F, 0.0F, 0.28F, 0.0F, -0.52F));
        JutsuModelGeometryHelper.addCircularXZRing(r3, "rr3_seg_", 20, 20.5F,
                0.0F, 0.0F, 0.0F, 44, 80,
                -3.5F, -0.35F, -0.55F, 7.0F, 0.7F, 1.1F);

        // 24-segment razor-thin equatorial pressure belt
        PartDefinition equator = root.addOrReplaceChild("pressure_equator", CubeListBuilder.create(),
                PartPose.offset(0.0F, -10.5F, 0.0F));
        JutsuModelGeometryHelper.addCircularXZRing(equator, "pe_seg_", 24, 19.5F,
                0.0F, 0.0F, 0.0F, 18, 62,
                -2.85F, -0.55F, -0.8F, 5.7F, 1.1F, 1.6F);

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(JutsuVisualModels.VisualState state) {
        super.setupAnim(state);
        float age = state.age();
        float progress = Mth.clamp(state.progress(), 0.0F, 1.0F);
        float inv = 1.0F - progress;
        float easeOut = 1.0F - inv * inv * inv;

        float innerExpand = 0.35F + easeOut * 2.45F;
        float outerExpand = 0.45F + easeOut * 2.85F;
        float expand = 0.32F + easeOut * 2.75F;

        float innerThin = Math.max(0.35F, 1.15F - easeOut * 0.75F);
        float outerThin = Math.max(0.28F, 1.05F - easeOut * 0.72F);
        float ringThin = Math.max(0.45F, 1.10F - easeOut * 0.52F);

        this.groundShockInner.xScale = innerExpand;
        this.groundShockInner.zScale = innerExpand;
        this.groundShockInner.yScale = innerThin;
        this.groundShockInner.yRot = age * 0.22F;

        this.groundShockOuter.xScale = outerExpand;
        this.groundShockOuter.zScale = outerExpand;
        this.groundShockOuter.yScale = outerThin;
        this.groundShockOuter.yRot = -age * 0.16F;

        this.refractionRing1.xScale = expand;
        this.refractionRing1.yScale = expand * ringThin;
        this.refractionRing1.zScale = expand;
        this.refractionRing1.yRot = age * 0.52F;

        this.refractionRing2.xScale = expand;
        this.refractionRing2.yScale = expand * ringThin;
        this.refractionRing2.zScale = expand;
        this.refractionRing2.yRot = -age * 0.62F;

        this.refractionRing3.xScale = expand;
        this.refractionRing3.yScale = expand * ringThin;
        this.refractionRing3.zScale = expand;
        this.refractionRing3.yRot = age * 0.44F;

        this.pressureEquator.xScale = expand;
        this.pressureEquator.yScale = expand * ringThin;
        this.pressureEquator.zScale = expand;
        this.pressureEquator.yRot = -age * 0.35F;
    }
}
