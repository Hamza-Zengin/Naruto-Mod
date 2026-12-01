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
 * 7. FŪTON: DAITOPPA — 3D Sonic Wind Funnel, 3-Tier Vortex Cone &amp; 6 Spiral Aerodynamic Wind Blades.
 */
public class WindShockwaveModel extends Model<JutsuVisualModels.VisualState> {
    private final ModelPart ringFront;
    private final ModelPart ringMid;
    private final ModelPart ringBack;
    private final ModelPart vortexCone;
    private final ModelPart windBlades;
    private final ModelPart[] blades = new ModelPart[6];

    public WindShockwaveModel(ModelPart part) {
        super(part, RenderTypes::entityTranslucent);
        this.ringFront = part.getChild("ring_front");
        this.ringMid = part.getChild("ring_mid");
        this.ringBack = part.getChild("ring_back");
        this.vortexCone = part.getChild("vortex_cone");
        this.windBlades = part.getChild("wind_blades");
        for (int i = 0; i < 6; i++) {
            this.blades[i] = this.windBlades.getChild("blade_" + i);
        }
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // 3 Circular Aerodynamic Wind-Blade Torus Rings
        PartDefinition front = root.addOrReplaceChild("ring_front", CubeListBuilder.create(), PartPose.ZERO);
        JutsuModelGeometryHelper.addCircularZRing(front, "wf", 13.5F, -12.0F, 1.8F, 2.4F, 16, 0.6F, 0.16F, 18, 22);

        PartDefinition mid = root.addOrReplaceChild("ring_mid", CubeListBuilder.create(), PartPose.ZERO);
        JutsuModelGeometryHelper.addCircularZRing(mid, "wm", 9.6F, -2.0F, 1.6F, 2.8F, 16, 0.6F, -0.16F, 18, 28);

        PartDefinition back = root.addOrReplaceChild("ring_back", CubeListBuilder.create(), PartPose.ZERO);
        JutsuModelGeometryHelper.addCircularZRing(back, "wb", 5.8F, 8.0F, 1.4F, 2.6F, 12, 0.6F, 0.14F, 20, 34);

        // 3-Tier Forward-Tapering Central Wind Vortex Cone (4 angled cross strips per tier)
        PartDefinition cone = root.addOrReplaceChild("vortex_cone", CubeListBuilder.create(), PartPose.ZERO);

        PartDefinition tier0 = cone.addOrReplaceChild("cone_tier_0", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 5.5F));
        for (int i = 0; i < 4; i++) {
            float zAngle = (float) (i * Math.PI / 2.0);
            tier0.addOrReplaceChild("cone_t0_strip_" + i,
                    CubeListBuilder.create().texOffs(20, 18).addBox(-0.65F, -2.6F, -5.0F, 1.3F, 5.2F, 10.0F),
                    PartPose.offsetAndRotation(Mth.cos(zAngle) * 3.8F, Mth.sin(zAngle) * 3.8F, 0.0F, 0.22F, 0.18F, zAngle));
        }

        PartDefinition tier1 = cone.addOrReplaceChild("cone_tier_1", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, -3.5F));
        for (int i = 0; i < 4; i++) {
            float zAngle = (float) (i * Math.PI / 2.0 + Math.PI / 8.0);
            tier1.addOrReplaceChild("cone_t1_strip_" + i,
                    CubeListBuilder.create().texOffs(22, 20).addBox(-0.5F, -1.9F, -4.5F, 1.0F, 3.8F, 9.0F),
                    PartPose.offsetAndRotation(Mth.cos(zAngle) * 2.5F, Mth.sin(zAngle) * 2.5F, 0.0F, 0.26F, 0.22F, zAngle));
        }

        PartDefinition tier2 = cone.addOrReplaceChild("cone_tier_2", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, -11.5F));
        for (int i = 0; i < 4; i++) {
            float zAngle = (float) (i * Math.PI / 2.0 + Math.PI / 4.0);
            tier2.addOrReplaceChild("cone_t2_strip_" + i,
                    CubeListBuilder.create().texOffs(24, 24).addBox(-0.35F, -1.2F, -4.0F, 0.7F, 2.4F, 8.0F),
                    PartPose.offsetAndRotation(Mth.cos(zAngle) * 1.3F, Mth.sin(zAngle) * 1.3F, 0.0F, 0.30F, 0.25F, zAngle));
        }

        // 6 Spirally Angled 2-Segment Aerodynamic Wind Blades
        PartDefinition bladesGroup = root.addOrReplaceChild("wind_blades", CubeListBuilder.create(), PartPose.ZERO);
        for (int i = 0; i < 6; i++) {
            float angle = (float) (i * Math.PI * 2.0 / 6.0);
            float bx = Mth.cos(angle) * 8.2F;
            float by = Mth.sin(angle) * 8.2F;
            PartDefinition blade = bladesGroup.addOrReplaceChild("blade_" + i,
                    CubeListBuilder.create()
                            .texOffs(20, 22).addBox(-0.6F, -1.4F, -4.5F, 1.2F, 2.8F, 9.0F),
                    PartPose.offsetAndRotation(bx, by, 1.5F, 0.24F, 0.28F, angle));
            blade.addOrReplaceChild("blade_tip_" + i,
                    CubeListBuilder.create()
                            .texOffs(24, 26).addBox(-0.4F, -1.0F, -4.0F, 0.8F, 2.0F, 8.0F),
                    PartPose.offsetAndRotation(0.0F, 0.0F, -7.8F, -0.18F, 0.24F, 0.16F));
        }

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(JutsuVisualModels.VisualState state) {
        super.setupAnim(state);
        setupAnim(state.age());
    }

    public void setupAnim(float age) {
        this.ringFront.zRot = age * 0.85F;
        this.ringMid.zRot = -age * 0.72F;
        this.ringBack.zRot = age * 0.95F;

        this.vortexCone.zRot = -age * 1.35F;
        this.vortexCone.z = -Mth.sin(age * 0.45F) * 1.4F;

        this.windBlades.zRot = age * 1.15F;
        this.windBlades.z = -Mth.cos(age * 0.45F) * 1.2F;
        for (int i = 0; i < 6; i++) {
            float flutter = Mth.sin(age * 0.65F + i * 1.0472F) * 0.08F;
            this.blades[i].xRot = 0.24F + flutter;
        }
    }
}
