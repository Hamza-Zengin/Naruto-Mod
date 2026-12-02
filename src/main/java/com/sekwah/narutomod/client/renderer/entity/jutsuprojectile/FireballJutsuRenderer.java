package com.sekwah.narutomod.client.renderer.entity.jutsuprojectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sekwah.narutomod.client.model.jutsu.JutsuObjMesh;
import com.sekwah.narutomod.entity.jutsuprojectile.FireballJutsuEntity;
import com.sekwah.sekclib.util.RenderMathUtil;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public class FireballJutsuRenderer extends EntityRenderer<FireballJutsuEntity, FireballJutsuRenderer.FireballRenderState> {
   private static final Identifier FIREBALL_OBJ = Identifier.fromNamespaceAndPath("narutomod", "models/entity/jutsu/fireball_core.obj");
   public static final Identifier FIREBALL_TEX = Identifier.fromNamespaceAndPath("narutomod", "textures/entity/jutsu/projectiles/fireball_obj.png");
   private static final RenderType RENDER_TYPE = RenderTypes.entityTranslucent(FIREBALL_TEX);
   private static final RenderType EYES_RENDER_TYPE = RenderTypes.eyes(FIREBALL_TEX);

   public static class FireballRenderState extends EntityRenderState {
      public float scale = 1.65F;
      public float alpha = 0.92F;
      public boolean isMini = false;
   }

   public FireballJutsuRenderer(EntityRendererProvider.Context manager) {
      super(manager);
   }

   @Override
   public FireballRenderState createRenderState() {
      return new FireballRenderState();
   }

   @Override
   public void extractRenderState(FireballJutsuEntity entity, FireballRenderState state, float partial) {
      super.extractRenderState(entity, state, partial);
      state.isMini = entity.isPhoenixMini();
      float age = entity.time + partial;
      state.ageInTicks = age;
      float scale = 1.0F;
      if (entity.isImpacted()) {
         scale = 1.15F + (entity.getImpactTicks() + partial) * (state.isMini ? 0.08F : 0.14F);
      } else if (age < FireballJutsuEntity.GROW_TIME) {
         scale = FireballJutsuEntity.INITIAL_SCALE
                 + (FireballJutsuEntity.GROW_SCALE * (age / FireballJutsuEntity.GROW_TIME));
      }
      state.scale = scale * (state.isMini ? 0.525F : 1.65F);
      state.alpha = entity.isImpacted()
              ? Math.max(0.15F, 0.92F - (entity.getImpactTicks() + partial) * (state.isMini ? 0.08F : 0.042F))
              : 0.92F;
   }

   @Override
   public void submit(FireballRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
      JutsuObjMesh mesh = JutsuObjMesh.getOrLoad(FIREBALL_OBJ);

      poseStack.pushPose();
      poseStack.translate(0.0F, state.boundingBoxHeight / 2.0F, 0.0F);
      poseStack.scale(state.scale, state.scale, state.scale);

      float fadeOut = state.alpha / 0.92F;
      float spin = state.ageInTicks * 12.0F;

      // Rotating OBJ fire core
      poseStack.pushPose();
      poseStack.rotateDegrees(Axis.YP, spin);
      poseStack.rotateDegrees(Axis.XP, spin * 0.55F);
      submitNodeCollector.submitCustomGeometry(poseStack, RENDER_TYPE, (pose, consumer) ->
              mesh.render(pose, consumer, RenderMathUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                      1.0F, 1.0F, 1.0F, state.alpha)
      );
      poseStack.popPose();

      // Slightly larger (1.18x) counter-rotating eyes glow outer halo
      poseStack.pushPose();
      poseStack.scale(1.18F, 1.18F, 1.18F);
      poseStack.rotateDegrees(Axis.YP, -spin * 0.85F);
      poseStack.rotateDegrees(Axis.ZP, spin * 0.45F);
      submitNodeCollector.submitCustomGeometry(poseStack, EYES_RENDER_TYPE, (pose, consumer) ->
              mesh.render(pose, consumer, RenderMathUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                      1.0F, 0.62F, 0.18F, 0.55F * fadeOut)
      );
      poseStack.popPose();

      poseStack.popPose();
      super.submit(state, poseStack, submitNodeCollector, cameraRenderState);
   }

   @Override
   protected int getBlockLightLevel(FireballJutsuEntity entity, BlockPos pos) {
      return 15;
   }
}
