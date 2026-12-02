package com.sekwah.narutomod.client.renderer.entity.jutsuprojectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sekwah.narutomod.client.model.jutsu.JutsuObjMesh;
import com.sekwah.narutomod.entity.jutsuprojectile.WaterBulletEntity;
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
import net.minecraft.world.phys.Vec3;

public class WaterBulletRenderer extends EntityRenderer<WaterBulletEntity, WaterBulletRenderer.WaterBulletRenderState> {

    private static final Identifier WATER_BULLET_OBJ = Identifier.fromNamespaceAndPath("narutomod", "models/entity/jutsu/water_bullet.obj");
    private static final Identifier WATER_BULLET_TEX = Identifier.fromNamespaceAndPath("narutomod", "textures/entity/jutsu/projectiles/water_bullet_obj.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityTranslucent(WATER_BULLET_TEX);
    private static final RenderType EYES_RENDER_TYPE = RenderTypes.eyes(WATER_BULLET_TEX);

    public static class WaterBulletRenderState extends EntityRenderState {
        public float yRot;
        public float xRot;
        public float age;
        public float progress;
        public boolean isDragon;
    }

    public WaterBulletRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public WaterBulletRenderState createRenderState() {
        return new WaterBulletRenderState();
    }

    @Override
    public void extractRenderState(WaterBulletEntity entity, WaterBulletRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        float age = entity.tickCount + partialTicks;
        float maxLife = Math.max(1.0F, (float) entity.getMaxLife());
        Vec3 motion = entity.getDeltaMovement();
        if (motion.lengthSqr() > 1.0E-6D) {
            float targetYaw = WaterBulletEntity.computeYawFromMotion(motion);
            float targetPitch = WaterBulletEntity.computePitchFromMotion(motion);
            if (entity.hasMotionRot()) {
                state.yRot = Mth.rotLerp(partialTicks, entity.getPrevMotionYaw(), targetYaw);
                state.xRot = Mth.lerp(partialTicks, entity.getPrevMotionPitch(), targetPitch);
            } else {
                state.yRot = targetYaw;
                state.xRot = targetPitch;
            }
        } else {
            state.yRot = entity.getYRot(partialTicks);
            state.xRot = entity.getXRot(partialTicks);
        }
        state.age = age;
        state.progress = Mth.clamp(age / maxLife, 0.0F, 1.0F);
        state.isDragon = entity.isDragon();
    }

    @Override
    public void submit(WaterBulletRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                       CameraRenderState cameraRenderState) {
        JutsuObjMesh mesh = JutsuObjMesh.getOrLoad(WATER_BULLET_OBJ);
        float fadeOut = RenderMathUtil.fadeOut(state.progress, 0.82F);
        float dragonSizeMult = state.isDragon ? 1.65F : 1.0F;

        poseStack.pushPose();
        try {
            poseStack.rotateDegrees(Axis.YP, 180.0F - state.yRot);
            poseStack.rotateDegrees(Axis.XP, state.xRot);
            poseStack.translate(0.0D, 0.25D, 0.0D);
            poseStack.scale(dragonSizeMult, dragonSizeMult, dragonSizeMult);

            // Aligned OBJ water core
            submitNodeCollector.submitCustomGeometry(poseStack, RENDER_TYPE, (pose, consumer) ->
                    mesh.render(pose, consumer, RenderMathUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                            1.0F, 1.0F, 1.0F, 0.90F * fadeOut)
            );

            // Subtle eyes glow outer layer (1.08x)
            poseStack.pushPose();
            poseStack.scale(1.08F, 1.08F, 1.08F);
            submitNodeCollector.submitCustomGeometry(poseStack, EYES_RENDER_TYPE, (pose, consumer) ->
                    mesh.render(pose, consumer, RenderMathUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                            0.25F, 0.72F, 1.0F, 0.38F * fadeOut)
            );
            poseStack.popPose();
        } finally {
            poseStack.popPose();
        }
        super.submit(state, poseStack, submitNodeCollector, cameraRenderState);
    }
}
