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
 * Uzumaki Chakra Transfer — Dual Counter-Rotating Golden-Emerald Seal Rings &amp; 6 Ascending Lotus Petals.
 */
public class ChakraTransferModel extends Model<JutsuVisualModels.VisualState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "chakra_transfer"), "main");

    private final ModelPart outerSealRing;
    private final ModelPart innerSealRing;
    private final ModelPart petalsGroup;
    private final ModelPart[] petals = new ModelPart[6];
    private final ModelPart auraColumn;

    public ChakraTransferModel(ModelPart part) {
        super(part, RenderTypes::entityTranslucent);
        this.outerSealRing = part.getChild("outer_seal_ring");
        this.innerSealRing = part.getChild("inner_seal_ring");
        this.petalsGroup = part.getChild("petals_group");
        for (int i = 0; i < 6; i++) {
            this.petals[i] = this.petalsGroup.getChild("petal_" + i);
        }
        this.auraColumn = part.getChild("aura_column");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Outer golden-emerald chakra seal ring + 4 cardinal glyph nodes
        PartDefinition outer = root.addOrReplaceChild("outer_seal_ring", CubeListBuilder.create(), PartPose.ZERO);
        JutsuModelGeometryHelper.addCircularXZRing(outer, "outer_seg_", 16, 17.0F,
                -0.6F, 0.0F, 0.0F, 0, 0,
                -3.5F, -0.45F, -1.0F, 7.0F, 1.0F, 2.0F);
        for (int i = 0; i < 4; i++) {
            float angle = (float) (i * Math.PI / 2.0);
            float gx = Mth.cos(angle) * 17.0F;
            float gz = Mth.sin(angle) * 17.0F;
            outer.addOrReplaceChild("glyph_node_" + i,
                    CubeListBuilder.create().texOffs(36, 0).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 2.0F, 3.0F),
                    PartPose.offsetAndRotation(gx, -1.0F, gz, 0.0F, angle + 0.7854F, 0.0F));
        }

        // Inner counter-rotating seal ring + central Uzumaki spiral medallion
        PartDefinition inner = root.addOrReplaceChild("inner_seal_ring",
                CubeListBuilder.create().texOffs(0, 6).addBox(-4.0F, -0.5F, -4.0F, 8.0F, 1.0F, 8.0F),
                PartPose.ZERO);
        JutsuModelGeometryHelper.addCircularXZRing(inner, "inner_seg_", 12, 10.5F,
                -0.7F, 0.0F, 0.0F, 20, 0,
                -2.5F, -0.4F, -1.0F, 5.0F, 1.0F, 2.0F);

        // 6 Ascending Lotus Petals spiralling upward
        PartDefinition petalsGroup = root.addOrReplaceChild("petals_group", CubeListBuilder.create(), PartPose.ZERO);
        for (int i = 0; i < 6; i++) {
            float angle = (float) (i * Math.PI * 2.0 / 6.0);
            float px = Mth.cos(angle) * 11.5F;
            float pz = Mth.sin(angle) * 11.5F;
            float yaw = -angle + (float) (Math.PI / 2.0);
            PartDefinition petal = petalsGroup.addOrReplaceChild("petal_" + i,
                    CubeListBuilder.create()
                            .texOffs(0, 18).addBox(-2.0F, -7.0F, -1.0F, 4.0F, 7.0F, 2.0F),
                    PartPose.offsetAndRotation(px, -2.0F, pz, -0.28F, yaw, 0.0F));
            petal.addOrReplaceChild("petal_tip_" + i,
                    CubeListBuilder.create()
                            .texOffs(16, 18).addBox(-1.5F, -5.0F, -0.5F, 3.0F, 5.0F, 1.0F),
                    PartPose.offsetAndRotation(0.0F, -6.5F, 0.0F, 0.32F, 0.0F, 0.0F));
        }

        // Soft translucent vertical healing chakra pillar
        PartDefinition column = root.addOrReplaceChild("aura_column",
                CubeListBuilder.create()
                        .texOffs(40, 10).addBox(-3.0F, -22.0F, -3.0F, 6.0F, 22.0F, 6.0F),
                PartPose.ZERO);
        column.addOrReplaceChild("aura_column_oct",
                CubeListBuilder.create()
                        .texOffs(40, 10).addBox(-2.8F, -21.5F, -2.8F, 5.6F, 21.5F, 5.6F),
                PartPose.rotation(0.0F, 0.7854F, 0.0F));

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(JutsuVisualModels.VisualState state) {
        super.setupAnim(state);
        float age = state.age();
        float emerge = Mth.clamp(age / 5.0F, 0.25F, 1.0F);

        this.outerSealRing.yRot = age * 0.24F;
        this.outerSealRing.xScale = emerge;
        this.outerSealRing.zScale = emerge;

        this.innerSealRing.yRot = -age * 0.36F;
        this.innerSealRing.xScale = emerge;
        this.innerSealRing.zScale = emerge;

        this.petalsGroup.yRot = age * 0.32F;
        for (int i = 0; i < 6; i++) {
            float cycle = ((age * 0.75F + i * 3.0F) % 18.0F);
            this.petals[i].y = -1.5F - cycle;
            this.petals[i].xRot = -0.25F - (cycle / 18.0F) * 0.45F;
            float petalScale = Mth.sin((cycle / 18.0F) * (float) Math.PI) * 1.15F + 0.15F;
            this.petals[i].xScale = petalScale;
            this.petals[i].yScale = petalScale;
            this.petals[i].zScale = petalScale;
        }

        float colPulse = 0.85F + 0.18F * Mth.sin(age * 0.45F);
        this.auraColumn.xScale = colPulse * emerge;
        this.auraColumn.zScale = colPulse * emerge;
        this.auraColumn.yRot = -age * 0.18F;
    }
}
