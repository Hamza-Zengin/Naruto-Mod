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
 * Hyūga Hakke Kaiten — 3D Spinning Revolving Heaven Chakra Dome, Counter-Rotating Spiral Rings &amp; Bagua Seal.
 */
public class HakkeKaitenModel extends Model<JutsuVisualModels.VisualState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "hakke_kaiten"), "main");

    private final ModelPart domeGroup;
    private final ModelPart domeNorth;
    private final ModelPart domeSouth;
    private final ModelPart domeEast;
    private final ModelPart domeWest;
    private final ModelPart domeTop;
    private final ModelPart innerRing1;
    private final ModelPart innerRing2;
    private final ModelPart groundRing;
    private final ModelPart trigramSeal;

    public HakkeKaitenModel(ModelPart part) {
        super(part, RenderTypes::entityTranslucent);
        this.domeGroup = part.getChild("dome_group");
        this.domeNorth = this.domeGroup.getChild("dome_north");
        this.domeSouth = this.domeGroup.getChild("dome_south");
        this.domeEast = this.domeGroup.getChild("dome_east");
        this.domeWest = this.domeGroup.getChild("dome_west");
        this.domeTop = this.domeGroup.getChild("dome_top");
        this.innerRing1 = part.getChild("inner_ring_1");
        this.innerRing2 = part.getChild("inner_ring_2");
        this.groundRing = part.getChild("ground_ring");
        this.trigramSeal = part.getChild("trigram_seal");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Outer faceted chakra dome (cardinal curved walls + diagonal bevels + upper crown)
        PartDefinition dome = root.addOrReplaceChild("dome_group", CubeListBuilder.create(), PartPose.ZERO);

        dome.addOrReplaceChild("dome_north",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-8.0F, -12.0F, -1.5F, 16.0F, 12.0F, 3.0F)
                        .texOffs(40, 0).addBox(-6.0F, -20.5F, 2.2F, 12.0F, 10.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -16.5F, 0.22F, 0.0F, 0.0F));
        dome.addOrReplaceChild("dome_south",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-8.0F, -12.0F, -1.5F, 16.0F, 12.0F, 3.0F)
                        .texOffs(40, 0).addBox(-6.0F, -20.5F, -5.2F, 12.0F, 10.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 16.5F, -0.22F, 0.0F, 0.0F));
        dome.addOrReplaceChild("dome_east",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-8.0F, -12.0F, -1.5F, 16.0F, 12.0F, 3.0F)
                        .texOffs(40, 0).addBox(-6.0F, -20.5F, 2.2F, 12.0F, 10.0F, 3.0F),
                PartPose.offsetAndRotation(16.5F, 0.0F, 0.0F, 0.22F, -(float) (Math.PI / 2.0), 0.0F));
        dome.addOrReplaceChild("dome_west",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-8.0F, -12.0F, -1.5F, 16.0F, 12.0F, 3.0F)
                        .texOffs(40, 0).addBox(-6.0F, -20.5F, 2.2F, 12.0F, 10.0F, 3.0F),
                PartPose.offsetAndRotation(-16.5F, 0.0F, 0.0F, 0.22F, (float) (Math.PI / 2.0), 0.0F));

        // 4 Diagonal chamfer panels to complete octagonal vortex dome silhouette
        for (int i = 0; i < 4; i++) {
            float angle = (float) (Math.PI / 4.0 + i * Math.PI / 2.0);
            float dx = Mth.cos(angle) * 16.2F;
            float dz = Mth.sin(angle) * 16.2F;
            dome.addOrReplaceChild("dome_diag_" + i,
                    CubeListBuilder.create()
                            .texOffs(40, 0).addBox(-6.0F, -13.0F, -1.5F, 12.0F, 13.0F, 3.0F),
                    PartPose.offsetAndRotation(dx, 0.0F, dz, 0.26F, -angle + (float) (Math.PI / 2.0), 0.0F));
        }

        PartDefinition top = dome.addOrReplaceChild("dome_top",
                CubeListBuilder.create()
                        .texOffs(0, 18).addBox(-7.0F, -22.5F, -7.0F, 14.0F, 3.0F, 14.0F),
                PartPose.ZERO);
        top.addOrReplaceChild("dome_top_rot",
                CubeListBuilder.create()
                        .texOffs(0, 18).addBox(-6.5F, -23.0F, -6.5F, 13.0F, 3.0F, 13.0F),
                PartPose.rotation(0.0F, 0.7854F, 0.0F));

        // 2 Counter-rotating inner spiral chakra rings + turbine vanes
        PartDefinition ring1 = root.addOrReplaceChild("inner_ring_1", CubeListBuilder.create(), PartPose.offset(0.0F, -10.5F, 0.0F));
        JutsuModelGeometryHelper.addCircularXZRing(ring1, "ir1_seg_", 12, 12.2F,
                0.0F, 0.22F, 0.14F, 72, 0,
                -4.0F, -1.5F, -1.0F, 8.0F, 3.0F, 2.0F);
        for (int i = 0; i < 4; i++) {
            float yaw = (float) (i * Math.PI / 2.0);
            ring1.addOrReplaceChild("ir1_vane_" + i,
                    CubeListBuilder.create().texOffs(72, 8).addBox(4.0F, -1.0F, -2.0F, 10.0F, 2.0F, 4.0F),
                    PartPose.rotation(0.28F, yaw, 0.18F));
        }

        PartDefinition ring2 = root.addOrReplaceChild("inner_ring_2", CubeListBuilder.create(), PartPose.offset(0.0F, -12.5F, 0.0F));
        JutsuModelGeometryHelper.addCircularXZRing(ring2, "ir2_seg_", 12, 10.8F,
                0.0F, -0.22F, -0.14F, 72, 0,
                -4.0F, -1.5F, -1.0F, 8.0F, 3.0F, 2.0F);
        for (int i = 0; i < 4; i++) {
            float yaw = (float) (i * Math.PI / 2.0 + Math.PI / 4.0);
            ring2.addOrReplaceChild("ir2_vane_" + i,
                    CubeListBuilder.create().texOffs(72, 8).addBox(3.5F, -1.0F, -2.0F, 10.0F, 2.0F, 4.0F),
                    PartPose.rotation(-0.28F, yaw, -0.18F));
        }

        // Expanding ground impact shockwave ring
        PartDefinition ground = root.addOrReplaceChild("ground_ring", CubeListBuilder.create(), PartPose.ZERO);
        JutsuModelGeometryHelper.addCircularXZRing(ground, "gr_seg_", 16, 19.5F,
                -1.2F, 0.0F, 0.0F, 60, 18,
                -3.5F, -1.0F, -1.5F, 7.0F, 2.0F, 3.0F);

        // Ground Bagua Eight-Trigrams Seal Disc
        PartDefinition seal = root.addOrReplaceChild("trigram_seal",
                CubeListBuilder.create()
                        .texOffs(0, 40).addBox(-12.0F, -0.4F, -12.0F, 24.0F, 1.0F, 24.0F),
                PartPose.ZERO);
        seal.addOrReplaceChild("trigram_seal_rot",
                CubeListBuilder.create()
                        .texOffs(0, 40).addBox(-12.0F, -0.35F, -12.0F, 24.0F, 1.0F, 24.0F),
                PartPose.rotation(0.0F, 0.7854F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(JutsuVisualModels.VisualState state) {
        super.setupAnim(state);
        float age = state.age();
        float progress = state.progress();

        float pop = Mth.clamp(age / 3.5F, 0.25F, 1.0F);
        float pulse = 1.0F + 0.08F * Mth.sin(age * 0.75F);
        float domeScale = pop * pulse;

        this.domeGroup.yRot = age * 0.92F;
        this.domeGroup.xScale = domeScale;
        this.domeGroup.yScale = domeScale;
        this.domeGroup.zScale = domeScale;
        this.domeTop.yRot = age * 0.35F;

        this.innerRing1.yRot = age * 1.38F;
        this.innerRing1.xRot = 0.32F + Mth.sin(age * 0.28F) * 0.14F;
        this.innerRing1.xScale = pop;
        this.innerRing1.zScale = pop;

        this.innerRing2.yRot = -age * 1.46F;
        this.innerRing2.zRot = -0.32F + Mth.cos(age * 0.28F) * 0.14F;
        this.innerRing2.xScale = pop;
        this.innerRing2.zScale = pop;

        float expand = 0.55F + progress * 0.95F;
        this.groundRing.xScale = expand;
        this.groundRing.zScale = expand;
        this.groundRing.yRot = -age * 0.55F;

        this.trigramSeal.yRot = age * 0.22F;
        this.domeNorth.y = Mth.sin(age * 0.6F) * 0.4F;
        this.domeSouth.y = Mth.sin(age * 0.6F) * 0.4F;
        this.domeEast.y = Mth.cos(age * 0.6F) * 0.4F;
        this.domeWest.y = Mth.cos(age * 0.6F) * 0.4F;
    }
}
