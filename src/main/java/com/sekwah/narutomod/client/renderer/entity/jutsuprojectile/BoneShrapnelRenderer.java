package com.sekwah.narutomod.client.renderer.entity.jutsuprojectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.client.model.jutsu.JutsuObjMesh;
import com.sekwah.narutomod.entity.jutsuprojectile.BoneShrapnelEntity;
import com.sekwah.sekclib.util.RenderMathUtil;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/**
 * Renders the 3D spinning calcified bone lance for {@link BoneShrapnelEntity}.
 */
public class BoneShrapnelRenderer extends EntityRenderer<BoneShrapnelEntity, BoneShrapnelRenderer.BoneShrapnelRenderState> {

    public static final Identifier TEX_BONE_SHRAPNEL =
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "textures/entity/jutsu/projectiles/bone_shrapnel_obj.png");
    public static final Identifier BONE_SHRAPNEL_OBJ =
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "models/entity/jutsu/bone_shrapnel.obj");
    private static final RenderType RENDER_TYPE = RenderTypes.entityCutout(TEX_BONE_SHRAPNEL);

    public static class BoneShrapnelRenderState extends EntityRenderState {
        public float yRot;
        public float xRot;
        public float age;
        public float progress;
    }

    public BoneShrapnelRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public BoneShrapnelRenderState createRenderState() {
        return new BoneShrapnelRenderState();
    }

    @Override
    public void extractRenderState(BoneShrapnelEntity entity, BoneShrapnelRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        float age = entity.tickCount + partialTicks;
        float maxLife = Math.max(1.0F, (float) entity.getMaxLife());
        state.yRot = entity.getYRot(partialTicks);
        state.xRot = entity.getXRot(partialTicks);
        state.age = age;
        state.progress = Mth.clamp(age / maxLife, 0.0F, 1.0F);
    }

    @Override
    public void submit(BoneShrapnelRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                       CameraRenderState cameraRenderState) {
        int solidLight = RenderMathUtil.clampMinLight(state.lightCoords, RenderMathUtil.MIN_AMBIENT_LIGHT);
        JutsuObjMesh mesh = JutsuObjMesh.getOrLoad(BONE_SHRAPNEL_OBJ);

        poseStack.pushPose();
        try {
            poseStack.rotateDegrees(Axis.YP, 180.0F - state.yRot);
            poseStack.rotateDegrees(Axis.XP, state.xRot);
            poseStack.translate(0.0D, 0.15D, 0.0D);

            // Drill spin along velocity vector + slight pitch wobble
            poseStack.rotateDegrees(Axis.ZP, state.age * 36.0F);
            poseStack.rotateDegrees(Axis.XP, Mth.sin(state.age * 0.9F) * 4.0F);

            submitNodeCollector.submitCustomGeometry(poseStack, RENDER_TYPE, (pose, consumer) ->
                    mesh.render(pose, consumer, solidLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F)
            );
        } finally {
            poseStack.popPose();
        }
        super.submit(state, poseStack, submitNodeCollector, cameraRenderState);
    }
}
