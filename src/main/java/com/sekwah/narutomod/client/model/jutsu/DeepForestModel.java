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
 * Mokuton: Jukai Kōtan — 3D Dynamic Emerging Deep Forest Trunks, Twisting Roots &amp; Dark-Emerald Canopies.
 */
public class DeepForestModel extends Model<JutsuVisualModels.VisualState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "deep_forest"), "main");

    private final ModelPart groundRoots;
    private final ModelPart[] trunks = new ModelPart[5];

    public DeepForestModel(ModelPart part) {
        super(part, RenderTypes::entityTranslucent);
        this.groundRoots = part.getChild("ground_roots");
        for (int i = 0; i < 5; i++) {
            this.trunks[i] = part.getChild("trunk_" + i);
        }
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Radiating surface roots on ground
        PartDefinition surfaceRoots = root.addOrReplaceChild("ground_roots", CubeListBuilder.create(), PartPose.ZERO);
        for (int i = 0; i < 8; i++) {
            float angle = (float) (i * Math.PI * 2.0 / 8.0);
            surfaceRoots.addOrReplaceChild("surface_root_" + i,
                    CubeListBuilder.create().texOffs(76, 0).addBox(-1.5F, -2.5F, 2.0F, 3.0F, 3.0F, 12.0F),
                    PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.08F, angle, (i % 2 == 0 ? 0.08F : -0.08F)));
        }

        // 5 Thick twisting gnarled tree trunks/roots with branching limbs and dark-emerald canopies
        float[] offsetX = {0.0F, -11.5F, 11.5F, -7.0F, 7.5F};
        float[] offsetZ = {0.0F, -6.5F, -5.5F, 9.5F, 9.0F};
        float[] leanX = {0.08F, 0.22F, -0.18F, 0.16F, -0.20F};
        float[] leanZ = {0.05F, -0.18F, 0.20F, 0.14F, -0.14F};

        for (int i = 0; i < 5; i++) {
            float yaw = i * 1.15F;
            PartDefinition trunk = root.addOrReplaceChild("trunk_" + i,
                    CubeListBuilder.create()
                            .texOffs(0, 0).addBox(-3.0F, -18.0F, -3.0F, 6.0F, 18.0F, 6.0F),
                    PartPose.offsetAndRotation(offsetX[i], 0.0F, offsetZ[i], leanX[i], yaw, leanZ[i]));
            trunk.addOrReplaceChild("trunk_oct_" + i,
                    CubeListBuilder.create().texOffs(0, 0).addBox(-2.8F, -17.6F, -2.8F, 5.6F, 17.6F, 5.6F),
                    PartPose.rotation(0.0F, 0.7854F, 0.0F));
            trunk.addOrReplaceChild("root_a_" + i,
                    CubeListBuilder.create().texOffs(62, 0).addBox(-1.5F, -9.5F, -1.5F, 3.0F, 10.0F, 3.0F),
                    PartPose.offsetAndRotation(2.2F, 0.5F, 1.0F, 0.42F, 0.35F, -0.42F));
            trunk.addOrReplaceChild("root_b_" + i,
                    CubeListBuilder.create().texOffs(62, 0).addBox(-1.5F, -9.5F, -1.5F, 3.0F, 10.0F, 3.0F),
                    PartPose.offsetAndRotation(-2.2F, 0.5F, -1.0F, -0.42F, -0.35F, 0.42F));

            // Twisting mid trunk
            PartDefinition mid = trunk.addOrReplaceChild("trunk_mid_" + i,
                    CubeListBuilder.create()
                            .texOffs(26, 0).addBox(-2.5F, -16.0F, -2.5F, 5.0F, 16.0F, 5.0F),
                    PartPose.offsetAndRotation(0.0F, -16.5F, 0.0F, 0.24F, 0.32F, -0.14F));
            mid.addOrReplaceChild("trunk_mid_oct_" + i,
                    CubeListBuilder.create().texOffs(26, 0).addBox(-2.3F, -15.6F, -2.3F, 4.6F, 15.6F, 4.6F),
                    PartPose.rotation(0.0F, 0.7854F, 0.0F));

            // Branching limbs
            PartDefinition branchL = mid.addOrReplaceChild("branch_l_" + i,
                    CubeListBuilder.create().texOffs(48, 0).addBox(-1.5F, -12.0F, -1.5F, 3.0F, 12.0F, 3.0F),
                    PartPose.offsetAndRotation(-1.8F, -10.5F, 0.0F, 0.18F, 0.0F, -0.68F));
            branchL.addOrReplaceChild("canopy_l_" + i,
                    CubeListBuilder.create().texOffs(50, 28).addBox(-4.0F, -15.0F, -4.0F, 8.0F, 5.0F, 8.0F),
                    PartPose.rotation(0.0F, 0.35F, 0.25F));

            PartDefinition branchR = mid.addOrReplaceChild("branch_r_" + i,
                    CubeListBuilder.create().texOffs(48, 0).addBox(-1.5F, -12.0F, -1.5F, 3.0F, 12.0F, 3.0F),
                    PartPose.offsetAndRotation(1.8F, -12.0F, 0.5F, -0.22F, 0.45F, 0.65F));
            branchR.addOrReplaceChild("canopy_r_" + i,
                    CubeListBuilder.create().texOffs(50, 28).addBox(-4.0F, -15.0F, -4.0F, 8.0F, 5.0F, 8.0F),
                    PartPose.rotation(0.0F, -0.35F, -0.25F));

            // Lush layered dark-emerald canopy crown
            PartDefinition canopy = mid.addOrReplaceChild("canopy_" + i,
                    CubeListBuilder.create()
                            .texOffs(0, 28).addBox(-6.0F, -20.5F, -6.0F, 12.0F, 7.0F, 12.0F)
                            .texOffs(50, 28).addBox(-4.0F, -24.5F, -4.0F, 8.0F, 5.0F, 8.0F),
                    PartPose.ZERO);
            canopy.addOrReplaceChild("canopy_rot_" + i,
                    CubeListBuilder.create().texOffs(0, 28).addBox(-5.8F, -20.0F, -5.8F, 11.6F, 6.6F, 11.6F),
                    PartPose.rotation(0.12F, 0.7854F, -0.10F));
        }

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(JutsuVisualModels.VisualState state) {
        super.setupAnim(state);
        float age = state.age();
        float progress = state.progress();

        float rootEmerge = Mth.clamp(age / 5.0F, 0.1F, 1.0F);
        float sink = progress > 0.88F ? ((progress - 0.88F) / 0.12F) * 38.0F : 0.0F;
        this.groundRoots.xScale = rootEmerge;
        this.groundRoots.zScale = rootEmerge;
        this.groundRoots.y = sink;

        for (int i = 0; i < 5; i++) {
            float localAge = Math.max(0.0F, age - i * 1.4F);
            float tEmerge = Mth.clamp(localAge / 7.0F, 0.0F, 1.0F);
            float ease = 1.0F - (1.0F - tEmerge) * (1.0F - tEmerge);
            this.trunks[i].y = (1.0F - ease) * 38.0F + sink;
            this.trunks[i].zRot = ((i % 2 == 0) ? 0.08F : -0.08F) + Mth.sin(age * 0.14F + i) * 0.04F;
        }
    }
}
