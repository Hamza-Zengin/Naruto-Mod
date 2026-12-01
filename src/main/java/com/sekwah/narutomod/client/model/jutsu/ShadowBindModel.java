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
 * 9. KAGE MANE NO JUTSU — 3D Shadow Pool, 8-Way Branching Shadow Web Tendrils, Coiling Claws &amp; Spiral Bind.
 */
public class ShadowBindModel extends Model<JutsuVisualModels.VisualState> {
    private final ModelPart shadowPool;
    private final ModelPart shadowTendrils;
    private final ModelPart claws;
    private final ModelPart bindSpiral;
    private final ModelPart[] clawBases = new ModelPart[6];
    private final ModelPart[] clawMids = new ModelPart[6];
    private final ModelPart[] clawTips = new ModelPart[6];

    public ShadowBindModel(ModelPart part) {
        super(part, RenderTypes::entityTranslucent);
        this.shadowPool = part.getChild("shadow_pool");
        this.shadowTendrils = part.getChild("shadow_tendrils");
        this.claws = part.getChild("claws");
        this.bindSpiral = part.getChild("bind_spiral");
        for (int i = 0; i < 6; i++) {
            this.clawBases[i] = this.claws.getChild("claw_" + i);
            this.clawMids[i] = this.clawBases[i].getChild("claw_mid_" + i);
            this.clawTips[i] = this.clawMids[i].getChild("claw_tip_" + i);
        }
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Rounded Multi-Rotated Shadow Pool Disc, Rim & Tapered Segmented Shadow Ribbon
        PartDefinition pool = root.addOrReplaceChild("shadow_pool",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-8.5F, -0.8F, -8.5F, 17, 1, 17)
                        .texOffs(0, 25).addBox(-1.9F, -0.6F, 0.0F, 3.8F, 1.0F, 11.5F),
                PartPose.ZERO);
        pool.addOrReplaceChild("pool_rot_a",
                CubeListBuilder.create().texOffs(0, 0).addBox(-8.5F, -0.78F, -8.5F, 17, 1, 17),
                PartPose.rotation(0.0F, 0.5236F, 0.0F));
        pool.addOrReplaceChild("pool_rot_b",
                CubeListBuilder.create().texOffs(0, 0).addBox(-8.5F, -0.76F, -8.5F, 17, 1, 17),
                PartPose.rotation(0.0F, 1.0472F, 0.0F));
        JutsuModelGeometryHelper.addCircularXZRing(pool, "pool_rim_", 12, 9.8F,
                -0.55F, 0.0F, 0.0F, 72, 0,
                -2.6F, -0.4F, -1.0F, 5.2F, 0.8F, 2.0F);
        pool.addOrReplaceChild("ribbon_mid",
                CubeListBuilder.create().texOffs(0, 25).addBox(-1.4F, -0.6F, 11.0F, 2.8F, 1.0F, 11.5F),
                PartPose.rotation(0.0F, 0.08F, 0.0F));
        pool.addOrReplaceChild("ribbon_tip",
                CubeListBuilder.create().texOffs(0, 25).addBox(-0.95F, -0.6F, 21.8F, 1.9F, 1.0F, 12.0F),
                PartPose.rotation(0.0F, -0.06F, 0.0F));

        // 8-Way Branching Jagged Ground Shadow Tendrils & Webbing Strips
        PartDefinition tendrils = root.addOrReplaceChild("shadow_tendrils", CubeListBuilder.create(), PartPose.ZERO);
        for (int i = 0; i < 8; i++) {
            float angle = (float) (i * Math.PI * 2.0 / 8.0);
            float tx = Mth.cos(angle) * 7.8F;
            float tz = Mth.sin(angle) * 7.8F;
            float yaw = -angle + (float) (Math.PI / 2.0);
            PartDefinition mainTendril = tendrils.addOrReplaceChild("tendril_main_" + i,
                    CubeListBuilder.create().texOffs(42, 22).addBox(-0.8F, -0.55F, 0.0F, 1.6F, 0.7F, 11.0F),
                    PartPose.offsetAndRotation(tx, 0.0F, tz, 0.0F, yaw + (i % 2 == 0 ? 0.08F : -0.08F), 0.0F));
            mainTendril.addOrReplaceChild("tendril_tip_" + i,
                    CubeListBuilder.create().texOffs(42, 34).addBox(-0.45F, -0.5F, 0.0F, 0.9F, 0.6F, 7.5F),
                    PartPose.offsetAndRotation(0.0F, 0.0F, 10.4F, 0.0F, (i % 2 == 0 ? -0.28F : 0.28F), 0.0F));
            mainTendril.addOrReplaceChild("tendril_fork_l_" + i,
                    CubeListBuilder.create().texOffs(68, 22).addBox(-0.45F, -0.5F, 0.0F, 0.9F, 0.6F, 7.0F),
                    PartPose.offsetAndRotation(-0.4F, 0.0F, 4.8F, 0.0F, 0.52F, 0.0F));
            mainTendril.addOrReplaceChild("tendril_fork_r_" + i,
                    CubeListBuilder.create().texOffs(68, 32).addBox(-0.4F, -0.5F, 0.0F, 0.8F, 0.6F, 6.2F),
                    PartPose.offsetAndRotation(0.4F, 0.0F, 6.8F, 0.0F, -0.58F, 0.0F));
            float webAngle = angle + (float) (Math.PI / 8.0);
            tendrils.addOrReplaceChild("tendril_web_" + i,
                    CubeListBuilder.create().texOffs(72, 10).addBox(-3.8F, -0.45F, -0.45F, 7.6F, 0.6F, 0.9F),
                    PartPose.offsetAndRotation(Mth.cos(webAngle) * 13.0F, 0.0F, Mth.sin(webAngle) * 13.0F,
                            0.0F, -webAngle + (float) (Math.PI / 2.0), 0.0F));
        }

        // 6 Thinner Articulated 3-Joint Curving Shadow Claws
        PartDefinition claws = root.addOrReplaceChild("claws", CubeListBuilder.create(), PartPose.ZERO);
        for (int i = 0; i < 6; i++) {
            float angle = (float) (i * Math.PI * 2.0 / 6.0);
            float cx = Mth.cos(angle) * 8.6F;
            float cz = Mth.sin(angle) * 8.6F;
            PartDefinition clawBase = claws.addOrReplaceChild("claw_" + i,
                    CubeListBuilder.create()
                            .texOffs(0, 42).addBox(-0.75F, -8.5F, -0.75F, 1.5F, 8.5F, 1.5F),
                    PartPose.offsetAndRotation(cx, 0.0F, cz, 0.16F, -angle + (float) (Math.PI / 2.0), 0.0F));
            PartDefinition clawMid = clawBase.addOrReplaceChild("claw_mid_" + i,
                    CubeListBuilder.create().texOffs(10, 42).addBox(-0.55F, -8.0F, -0.55F, 1.1F, 8.0F, 1.1F),
                    PartPose.offsetAndRotation(0.0F, -8.1F, 0.0F, 0.34F, 0.0F, 0.0F));
            clawMid.addOrReplaceChild("claw_tip_" + i,
                    CubeListBuilder.create().texOffs(18, 42).addBox(-0.35F, -7.0F, -0.35F, 0.7F, 7.0F, 0.7F),
                    PartPose.offsetAndRotation(0.0F, -7.6F, 0.0F, 0.44F, 0.0F, 0.0F));
        }

        // Ascending Spiral Shadow Bind Ring between the claws
        PartDefinition spiral = root.addOrReplaceChild("bind_spiral", CubeListBuilder.create(), PartPose.offset(0.0F, -6.0F, 0.0F));
        for (int i = 0; i < 16; i++) {
            float t = i / 16.0F;
            float angle = t * (float) (Math.PI * 4.0);
            float radius = 7.6F - t * 1.4F;
            float sy = 4.5F - t * 13.5F;
            spiral.addOrReplaceChild("spiral_seg_" + i,
                    CubeListBuilder.create().texOffs(26, 46).addBox(-1.9F, -0.45F, -0.45F, 3.8F, 0.9F, 0.9F),
                    PartPose.offsetAndRotation(Mth.cos(angle) * radius, sy, Mth.sin(angle) * radius,
                            0.18F, -angle + (float) (Math.PI / 2.0), 0.24F));
        }

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(JutsuVisualModels.VisualState state) {
        super.setupAnim(state);
        setupAnim(state.age(), state.progress());
    }

    public void setupAnim(float age, float progress) {
        float clampedProgress = Mth.clamp(progress, 0.0F, 1.0F);
        float emerge = Mth.clamp(age / 6.0F, 0.0F, 1.0F);
        float constrict = Mth.clamp(clampedProgress * 1.35F, 0.0F, 1.0F);

        float poolExpand = 0.40F + emerge * 0.65F;
        this.shadowPool.xScale = poolExpand;
        this.shadowPool.zScale = poolExpand;
        this.shadowTendrils.xScale = 0.35F + emerge * 0.72F;
        this.shadowTendrils.zScale = 0.35F + emerge * 0.72F;
        this.shadowTendrils.yRot = Mth.sin(age * 0.12F) * 0.05F;

        float tightScale = 1.06F - constrict * 0.24F;
        this.claws.y = (1.0F - emerge) * 22.0F - constrict * 2.5F;
        this.claws.yRot = age * 0.08F + Mth.sin(age * 0.18F) * 0.14F;
        this.claws.xScale = tightScale;
        this.claws.zScale = tightScale;

        for (int i = 0; i < 6; i++) {
            float wave = Mth.sin(age * 0.32F + i * 1.0472F) * 0.08F;
            this.clawBases[i].xRot = 0.12F + constrict * 0.24F + wave;
            this.clawMids[i].xRot = 0.28F + constrict * 0.22F + wave * 0.6F;
            this.clawTips[i].xRot = 0.36F + constrict * 0.26F;
        }

        this.bindSpiral.y = (1.0F - emerge) * 18.0F - 4.0F - constrict * 6.5F;
        this.bindSpiral.yRot = -age * 0.32F;
        this.bindSpiral.xScale = tightScale;
        this.bindSpiral.zScale = tightScale;
    }
}
