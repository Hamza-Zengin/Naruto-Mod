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
 * Nara Kage Kubishibari no Jutsu — 3D Ground Shadow Pool &amp; 6 Articulated Snapping Shadow Tendrils.
 */
public class ShadowStrangleModel extends Model<JutsuVisualModels.VisualState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "shadow_strangle"), "main");

    private final ModelPart shadowPool;
    private final ModelPart armsGroup;
    private final ModelPart[] arms = new ModelPart[6];
    private final ModelPart[] armMids = new ModelPart[6];
    private final ModelPart[] armTips = new ModelPart[6];

    public ShadowStrangleModel(ModelPart part) {
        super(part, RenderTypes::entityTranslucent);
        this.shadowPool = part.getChild("shadow_pool");
        this.armsGroup = part.getChild("arms_group");
        for (int i = 0; i < 6; i++) {
            this.arms[i] = this.armsGroup.getChild("arm_" + i);
            this.armMids[i] = this.arms[i].getChild("arm_mid_" + i);
            this.armTips[i] = this.armMids[i].getChild("arm_tip_" + i);
        }
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Multi-layered octagonal ink-black shadow pool + rim
        PartDefinition pool = root.addOrReplaceChild("shadow_pool",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-10.0F, -0.8F, -10.0F, 20.0F, 1.0F, 20.0F),
                PartPose.ZERO);
        pool.addOrReplaceChild("pool_rot_a",
                CubeListBuilder.create().texOffs(0, 0).addBox(-10.0F, -0.75F, -10.0F, 20.0F, 1.0F, 20.0F),
                PartPose.rotation(0.0F, 0.5236F, 0.0F));
        pool.addOrReplaceChild("pool_rot_b",
                CubeListBuilder.create().texOffs(0, 0).addBox(-10.0F, -0.70F, -10.0F, 20.0F, 1.0F, 20.0F),
                PartPose.rotation(0.0F, 1.0472F, 0.0F));
        JutsuModelGeometryHelper.addCircularXZRing(pool, "pool_rim_", 12, 11.5F,
                -0.5F, 0.0F, 0.0F, 82, 0,
                -3.0F, -0.45F, -1.5F, 6.0F, 1.0F, 3.0F);

        // 6 Articulated 3-segment curving shadow tendrils/claws
        PartDefinition armsGroup = root.addOrReplaceChild("arms_group", CubeListBuilder.create(), PartPose.ZERO);
        for (int i = 0; i < 6; i++) {
            float angle = (float) (i * Math.PI * 2.0 / 6.0);
            float radius = 10.5F;
            float ax = Mth.cos(angle) * radius;
            float az = Mth.sin(angle) * radius;
            float yaw = -angle + (float) (Math.PI / 2.0);

            PartDefinition armBase = armsGroup.addOrReplaceChild("arm_" + i,
                    CubeListBuilder.create()
                            .texOffs(0, 24).addBox(-1.5F, -10.0F, -1.5F, 3.0F, 10.0F, 3.0F),
                    PartPose.offsetAndRotation(ax, 0.0F, az, 0.05F, yaw, 0.0F));

            PartDefinition armMid = armBase.addOrReplaceChild("arm_mid_" + i,
                    CubeListBuilder.create()
                            .texOffs(16, 24).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                    PartPose.offsetAndRotation(0.0F, -9.4F, 0.0F, 0.28F, 0.0F, 0.0F));

            PartDefinition armTip = armMid.addOrReplaceChild("arm_tip_" + i,
                    CubeListBuilder.create()
                            .texOffs(28, 24).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 8.0F, 2.0F),
                    PartPose.offsetAndRotation(0.0F, -8.4F, 0.0F, 0.35F, 0.0F, 0.0F));

            armTip.addOrReplaceChild("claw_talon_l_" + i,
                    CubeListBuilder.create().texOffs(40, 24).addBox(-0.5F, -6.0F, -1.0F, 1.0F, 6.0F, 2.0F),
                    PartPose.offsetAndRotation(-0.9F, -7.2F, 0.0F, 0.38F, 0.0F, -0.24F));
            armTip.addOrReplaceChild("claw_talon_r_" + i,
                    CubeListBuilder.create().texOffs(40, 24).addBox(-0.5F, -6.0F, -1.0F, 1.0F, 6.0F, 2.0F),
                    PartPose.offsetAndRotation(0.9F, -7.2F, 0.0F, 0.38F, 0.0F, 0.24F));
        }

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(JutsuVisualModels.VisualState state) {
        super.setupAnim(state);
        float age = state.age();
        float progress = state.progress();

        float emerge = Mth.clamp(age / 5.0F, 0.0F, 1.0F);
        float retract = progress > 0.86F ? ((progress - 0.86F) / 0.14F) : 0.0F;
        float snap = Mth.clamp((age - 4.0F) / 6.0F, 0.0F, 1.0F);

        float poolScale = 0.30F + emerge * 0.78F;
        this.shadowPool.xScale = poolScale;
        this.shadowPool.zScale = poolScale;
        this.shadowPool.yRot = age * 0.08F;

        this.armsGroup.y = (1.0F - emerge) * 24.0F + retract * 24.0F;
        this.armsGroup.yRot = Mth.sin(age * 0.16F) * 0.18F;

        for (int i = 0; i < 6; i++) {
            float wave = Mth.sin(age * 0.38F + i * 1.05F) * 0.10F;
            this.arms[i].xRot = -0.22F + snap * 0.58F + wave;
            this.armMids[i].xRot = 0.22F + snap * 0.36F + wave * 0.6F;
            this.armTips[i].xRot = 0.30F + snap * 0.42F;
        }
    }
}
