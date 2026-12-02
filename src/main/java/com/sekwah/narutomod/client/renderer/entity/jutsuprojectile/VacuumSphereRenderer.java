package com.sekwah.narutomod.client.renderer.entity.jutsuprojectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sekwah.narutomod.client.model.jutsu.JutsuObjMesh;
import com.sekwah.narutomod.entity.jutsuprojectile.VacuumSphereEntity;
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

public class VacuumSphereRenderer extends EntityRenderer<VacuumSphereEntity, VacuumSphereRenderer.VacuumSphereRenderState> {

    private static final Identifier VACUUM_SPHERE_OBJ = Identifier.fromNamespaceAndPath("narutomod", "models/entity/jutsu/vacuum_sphere.obj");
    private static final Identifier VACUUM_SPHERE_TEX = Identifier.fromNamespaceAndPath("narutomod", "textures/entity/jutsu/projectiles/vacuum_sphere_obj.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityTranslucent(VACUUM_SPHERE_TEX);
    private static final RenderType EYES_RENDER_TYPE = RenderTypes.eyes(VACUUM_SPHERE_TEX);

    public static class VacuumSphereRenderState extends EntityRenderState {
        public float yRot;
        public float xRot;
        public float age;
        public float progress;
    }

    public VacuumSphereRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public VacuumSphereRenderState createRenderState() {
        return new VacuumSphereRenderState();
    }

    @Override
    public void extractRenderState(VacuumSphereEntity entity, VacuumSphereRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        float age = entity.tickCount + partialTicks;
        float maxLife = Math.max(1.0F, (float) entity.getMaxLife());
        state.yRot = entity.getYRot(partialTicks);
        state.xRot = entity.getXRot(partialTicks);
        state.age = age;
        state.progress = Mth.clamp(age / maxLife, 0.0F, 1.0F);
    }

    @Override
    public void submit(VacuumSphereRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                       CameraRenderState cameraRenderState) {
        JutsuObjMesh mesh = JutsuObjMesh.getOrLoad(VACUUM_SPHERE_OBJ);
        float fadeOut = RenderMathUtil.fadeOut(state.progress, 0.80F);
        float spin = state.age * 16.0F;

        poseStack.pushPose();
        try {
            poseStack.rotateDegrees(Axis.YP, 180.0F - state.yRot);
            poseStack.rotateDegrees(Axis.XP, state.xRot);
            poseStack.translate(0.0D, 0.22D, 0.0D);

            // Dual-axis spinning OBJ vacuum sphere core
            poseStack.pushPose();
            poseStack.rotateDegrees(Axis.YP, spin);
            poseStack.rotateDegrees(Axis.XP, spin * 0.70F);
            submitNodeCollector.submitCustomGeometry(poseStack, RENDER_TYPE, (pose, consumer) ->
                    mesh.render(pose, consumer, RenderMathUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                            1.0F, 1.0F, 1.0F, 0.86F * fadeOut)
            );
            poseStack.popPose();

            // Outer eyes glow halo (1.12x) with counter dual-axis spin
            poseStack.pushPose();
            poseStack.scale(1.12F, 1.12F, 1.12F);
            poseStack.rotateDegrees(Axis.YP, -spin * 0.80F);
            poseStack.rotateDegrees(Axis.ZP, spin * 0.65F);
            submitNodeCollector.submitCustomGeometry(poseStack, EYES_RENDER_TYPE, (pose, consumer) ->
                    mesh.render(pose, consumer, RenderMathUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                            0.75F, 1.0F, 0.92F, 0.42F * fadeOut)
            );
            poseStack.popPose();
        } finally {
            poseStack.popPose();
        }
        super.submit(state, poseStack, submitNodeCollector, cameraRenderState);
    }
}
