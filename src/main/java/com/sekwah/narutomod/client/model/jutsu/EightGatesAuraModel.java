package com.sekwah.narutomod.client.model.jutsu;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;

/**
 * 11. HACHIMON TONKŌ: EIGHT GATES — 3D Ground Chakra Vapor Rings, Rising Steam Plumes &amp; Upper Crown Ring.
 */
public class EightGatesAuraModel extends Model<JutsuVisualModels.VisualState> {
    private final ModelPart innerRing;
    private final ModelPart outerRing;
    private final ModelPart vaporPlumes;
    private final ModelPart upperCrown;
    private final ModelPart[] plumes = new ModelPart[8];

    public EightGatesAuraModel(ModelPart part) {
        super(part, RenderTypes::entityTranslucent);
        this.innerRing = part.getChild("inner_ring");
        this.outerRing = part.getChild("outer_ring");
        this.vaporPlumes = part.getChild("vapor_plumes");
        this.upperCrown = part.getChild("upper_crown");
        for (int i = 0; i < 8; i++) {
            this.plumes[i] = this.vaporPlumes.getChild("plume_" + i);
        }
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Circular inner ring composed of 16 smooth radial segments (64x64 TEX_WIND UV core)
        PartDefinition inner = root.addOrReplaceChild("inner_ring", CubeListBuilder.create(), PartPose.ZERO);
        JutsuModelGeometryHelper.addCircularXZRing(inner, "inner_seg_", 16, 10.0F,
                0.0F, 0.0F, 0.0F, 20, 24,
                -2.3F, -0.4F, -0.9F, 4.6F, 0.8F, 1.8F);

        // Circular outer ring composed of 16 smooth radial segments
        PartDefinition outer = root.addOrReplaceChild("outer_ring", CubeListBuilder.create(), PartPose.ZERO);
        JutsuModelGeometryHelper.addCircularXZRing(outer, "outer_seg_", 16, 16.0F,
                0.0F, 0.0F, 0.0F, 18, 28,
                -3.5F, -0.4F, -1.0F, 7.0F, 0.8F, 2.0F);

        // 8 rising angled vapor/energy columns (2-part tapering fin each)
        PartDefinition plumesGroup = root.addOrReplaceChild("vapor_plumes", CubeListBuilder.create(), PartPose.ZERO);
        for (int i = 0; i < 8; i++) {
            float angle = (float) (i * Math.PI * 2.0 / 8.0);
            float px = Mth.cos(angle) * 12.8F;
            float pz = Mth.sin(angle) * 12.8F;
            PartDefinition plume = plumesGroup.addOrReplaceChild("plume_" + i,
                    CubeListBuilder.create()
                            .texOffs(26, 20).addBox(-1.3F, -9.5F, -0.5F, 2.6F, 9.5F, 1.0F),
                    PartPose.offsetAndRotation(px, 0.0F, pz, -0.18F, -angle + (float) (Math.PI / 2.0), 0.14F));
            plume.addOrReplaceChild("plume_tip_" + i,
                    CubeListBuilder.create()
                            .texOffs(34, 22).addBox(-0.8F, -8.5F, -0.4F, 1.6F, 8.5F, 0.8F),
                    PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.16F, 0.0F, 0.10F));
        }

        // Upper crown energy ring (16 segments)
        PartDefinition crown = root.addOrReplaceChild("upper_crown", CubeListBuilder.create(), PartPose.ZERO);
        JutsuModelGeometryHelper.addCircularXZRing(crown, "crown_seg_", 16, 11.5F,
                -13.5F, 0.12F, 0.0F, 22, 32,
                -2.4F, -0.35F, -0.7F, 4.8F, 0.7F, 1.4F);

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(JutsuVisualModels.VisualState state) {
        super.setupAnim(state);
        setupAnim(state.age());
    }

    public void setupAnim(float age) {
        // Counter-rotating horizontal rings around the vertical Y axis
        this.innerRing.yRot = age * 0.16F;
        this.innerRing.xRot = 0.0F;
        this.innerRing.zRot = 0.0F;

        this.outerRing.yRot = -age * 0.11F;
        this.outerRing.xRot = 0.0F;
        this.outerRing.zRot = 0.0F;

        this.upperCrown.yRot = age * 0.22F;
        this.upperCrown.y = Mth.sin(age * 0.25F) * 0.8F;

        this.vaporPlumes.yRot = age * 0.09F;
        for (int i = 0; i < 8; i++) {
            float pulse = Mth.sin(age * 0.25F + i * 0.7854F);
            this.plumes[i].y = pulse * 1.4F;
            this.plumes[i].yScale = 0.88F + 0.22F * (pulse * 0.5F + 0.5F);
            this.plumes[i].xRot = -0.18F + pulse * 0.08F;
        }
    }
}
