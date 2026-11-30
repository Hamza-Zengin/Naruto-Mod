package com.sekwah.narutomod.client.model.jutsu;

import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.client.renderer.entity.jutsuprojectile.BoneShrapnelRenderer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/**
 * Shikotsumyaku: Teshi Sendan — 3D Jagged Spinning Bone Lance Projectile Model.
 */
public class BoneShrapnelModel extends EntityModel<BoneShrapnelRenderer.BoneShrapnelRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "bone_shrapnel"), "main");

    private final ModelPart lance;

    public BoneShrapnelModel(ModelPart part) {
        super(part, RenderTypes::entityCutout);
        this.lance = part.getChild("lance");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Multi-part jagged bone lance along Z travel axis
        PartDefinition lance = root.addOrReplaceChild("lance", CubeListBuilder.create(), PartPose.ZERO);

        // Faceted octagonal bone shaft
        lance.addOrReplaceChild("shaft_core",
                CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 12.0F),
                PartPose.ZERO);
        lance.addOrReplaceChild("shaft_rot",
                CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 12.0F),
                PartPose.rotation(0.0F, 0.0F, 0.7854F));

        // Rear bone knuckle joint
        lance.addOrReplaceChild("knuckle_base",
                CubeListBuilder.create().texOffs(30, 0).addBox(-1.5F, -1.5F, 6.5F, 3.0F, 3.0F, 3.0F),
                PartPose.rotation(0.0F, 0.0F, 0.7854F));

        // Tapered sharp piercing lance tip (facing -Z forward)
        lance.addOrReplaceChild("tip_mid",
                CubeListBuilder.create().texOffs(0, 18).addBox(-1.0F, -1.0F, -8.5F, 2.0F, 2.0F, 5.0F),
                PartPose.rotation(0.0F, 0.0F, 0.3927F));
        lance.addOrReplaceChild("tip_point",
                CubeListBuilder.create().texOffs(18, 18).addBox(-0.5F, -0.5F, -12.0F, 1.0F, 1.0F, 4.0F),
                PartPose.ZERO);

        // 4 Angled jagged bone barbs swept backward
        lance.addOrReplaceChild("barb_top",
                CubeListBuilder.create().texOffs(32, 18).addBox(-0.5F, -3.2F, -2.5F, 1.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -0.5F, -1.5F, -0.45F, 0.0F, 0.0F));
        lance.addOrReplaceChild("barb_bottom",
                CubeListBuilder.create().texOffs(32, 18).addBox(-0.5F, 0.2F, -2.5F, 1.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.5F, -1.5F, 0.45F, 0.0F, 0.0F));
        lance.addOrReplaceChild("barb_left",
                CubeListBuilder.create().texOffs(32, 18).addBox(-0.5F, -3.2F, -2.5F, 1.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(-0.5F, 0.0F, 1.5F, -0.45F, 0.0F, -(float) (Math.PI / 2.0)));
        lance.addOrReplaceChild("barb_right",
                CubeListBuilder.create().texOffs(32, 18).addBox(-0.5F, -3.2F, -2.5F, 1.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(0.5F, 0.0F, 1.5F, -0.45F, 0.0F, (float) (Math.PI / 2.0)));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(BoneShrapnelRenderer.BoneShrapnelRenderState state) {
        super.setupAnim(state);
        this.lance.zRot = state.age * 0.65F;
    }
}
