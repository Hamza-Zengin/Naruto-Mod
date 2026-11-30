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
 * Rinnegan: Shinra Tensei — Multi-Shell Expanding Gravity Shock Sphere &amp; 3 Tilted Refraction Rings.
 */
public class ShinraTenseiModel extends Model<JutsuVisualModels.VisualState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "shinra_tensei"), "main");

    private final ModelPart coreSphere;
    private final ModelPart outerShell;
    private final ModelPart orbitRing1;
    private final ModelPart orbitRing2;
    private final ModelPart orbitRing3;

    public ShinraTenseiModel(ModelPart part) {
        super(part, RenderTypes::entityTranslucent);
        this.coreSphere = part.getChild("core_sphere");
        this.outerShell = part.getChild("outer_shell");
        this.orbitRing1 = part.getChild("orbit_ring_1");
        this.orbitRing2 = part.getChild("orbit_ring_2");
        this.orbitRing3 = part.getChild("orbit_ring_3");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Inner multi-axis chamfered gravity core sphere (centered at Y = -14)
        PartDefinition core = root.addOrReplaceChild("core_sphere",
                CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 10.0F, 10.0F),
                PartPose.offset(0.0F, -14.0F, 0.0F));
        core.addOrReplaceChild("core_rot_y",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.8F, -4.4F, -4.8F, 9.6F, 8.8F, 9.6F),
                PartPose.rotation(0.0F, 0.7854F, 0.0F));
        core.addOrReplaceChild("core_rot_x",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.4F, -4.8F, -4.8F, 8.8F, 9.6F, 9.6F),
                PartPose.rotation(0.7854F, 0.0F, 0.0F));
        core.addOrReplaceChild("core_rot_diag",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.7F, -4.7F, -4.7F, 9.4F, 9.4F, 9.4F),
                PartPose.rotation(0.5236F, 0.7854F, 0.5236F));

        // Outer expanding geodesic gravity shock shell
        PartDefinition shell = root.addOrReplaceChild("outer_shell", CubeListBuilder.create(), PartPose.offset(0.0F, -14.0F, 0.0F));
        JutsuModelGeometryHelper.addCircularXZRing(shell, "shell_eq_", 12, 14.0F,
                0.0F, 0.0F, 0.0F, 62, 8,
                -4.0F, -1.5F, -1.0F, 8.0F, 3.0F, 2.0F);
        for (int i = 0; i < 8; i++) {
            float angle = (float) (i * Math.PI * 2.0 / 8.0);
            float rx = Mth.cos(angle) * 12.5F;
            float rz = Mth.sin(angle) * 12.5F;
            shell.addOrReplaceChild("shell_rib_" + i,
                    CubeListBuilder.create().texOffs(44, 0).addBox(-2.0F, -7.0F, -1.5F, 4.0F, 14.0F, 3.0F),
                    PartPose.offsetAndRotation(rx, 0.0F, rz, 0.0F, -angle + (float) (Math.PI / 2.0), 0.0F));
        }
        shell.addOrReplaceChild("shell_cap_top",
                CubeListBuilder.create().texOffs(0, 24).addBox(-6.0F, -11.0F, -6.0F, 12.0F, 3.0F, 12.0F),
                PartPose.ZERO);
        shell.addOrReplaceChild("shell_cap_bot",
                CubeListBuilder.create().texOffs(0, 24).addBox(-6.0F, 8.0F, -6.0F, 12.0F, 3.0F, 12.0F),
                PartPose.ZERO);

        // 3 Tilted Gravity Refraction Rings
        PartDefinition r1 = root.addOrReplaceChild("orbit_ring_1", CubeListBuilder.create(), PartPose.offset(0.0F, -14.0F, 0.0F));
        JutsuModelGeometryHelper.addCircularXZRing(r1, "or1_seg_", 16, 17.5F,
                0.0F, 0.42F, 0.28F, 62, 0,
                -3.5F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F);

        PartDefinition r2 = root.addOrReplaceChild("orbit_ring_2", CubeListBuilder.create(), PartPose.offset(0.0F, -14.0F, 0.0F));
        JutsuModelGeometryHelper.addCircularXZRing(r2, "or2_seg_", 16, 19.5F,
                0.0F, -0.38F, 0.52F, 62, 0,
                -3.5F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F);

        PartDefinition r3 = root.addOrReplaceChild("orbit_ring_3", CubeListBuilder.create(), PartPose.offset(0.0F, -14.0F, 0.0F));
        JutsuModelGeometryHelper.addCircularXZRing(r3, "or3_seg_", 16, 21.5F,
                0.0F, 0.18F, -0.58F, 62, 0,
                -3.5F, -1.0F, -1.0F, 7.0F, 2.0F, 2.0F);

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(JutsuVisualModels.VisualState state) {
        super.setupAnim(state);
        float age = state.age();
        float progress = state.progress();

        float expand = 0.35F + Mth.sqrt(progress) * 2.55F;
        float coreExpand = 0.45F + progress * 1.45F;

        this.coreSphere.xScale = coreExpand;
        this.coreSphere.yScale = coreExpand;
        this.coreSphere.zScale = coreExpand;
        this.coreSphere.yRot = age * 0.45F;

        this.outerShell.xScale = expand;
        this.outerShell.yScale = expand;
        this.outerShell.zScale = expand;
        this.outerShell.yRot = -age * 0.28F;

        this.orbitRing1.xScale = expand;
        this.orbitRing1.yScale = expand;
        this.orbitRing1.zScale = expand;
        this.orbitRing1.yRot = age * 0.55F;

        this.orbitRing2.xScale = expand;
        this.orbitRing2.yScale = expand;
        this.orbitRing2.zScale = expand;
        this.orbitRing2.yRot = -age * 0.65F;

        this.orbitRing3.xScale = expand;
        this.orbitRing3.yScale = expand;
        this.orbitRing3.zScale = expand;
        this.orbitRing3.yRot = age * 0.48F;
    }
}
