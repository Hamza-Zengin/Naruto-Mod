package com.sekwah.narutomod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.entity.mob.ChakraWolfEntity;
import net.minecraft.client.model.animal.wolf.AdultWolfModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/**
 * Renderer for the Giant Chakra Wolf ({@link ChakraWolfEntity}), reusing vanilla's
 * {@link AdultWolfModel} with a custom dark-fur/turquoise-chakra skin and emissive
 * eye & chakra rune overlay during night empowerment, aggression, or pounce windup.
 */
public class ChakraWolfRenderer extends MobRenderer<ChakraWolfEntity, ChakraWolfRenderer.ChakraWolfRenderState, AdultWolfModel> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            NarutoMod.MOD_ID, "textures/entity/chakra_wolf/chakra_wolf.png");
    private static final Identifier EYES_TEXTURE = Identifier.fromNamespaceAndPath(
            NarutoMod.MOD_ID, "textures/entity/chakra_wolf/chakra_wolf_eyes.png");

    public static class ChakraWolfRenderState extends WolfRenderState {
        public boolean isPounceWindingUp;
        public boolean isNightEmpowered;
    }

    public ChakraWolfRenderer(EntityRendererProvider.Context context) {
        super(context, new AdultWolfModel(context.bakeLayer(ModelLayers.WOLF)), 0.7F);
        this.addLayer(new ChakraWolfEyesLayer(this));
    }

    @Override
    public ChakraWolfRenderState createRenderState() {
        return new ChakraWolfRenderState();
    }

    @Override
    public void extractRenderState(ChakraWolfEntity entity, ChakraWolfRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.isPounceWindingUp = entity.isPounceWindingUp();
        state.isNightEmpowered = entity.isNightEmpowered();
        state.isAngry = entity.isAggressive() || entity.isPounceWindingUp();
        state.tailAngle = entity.isAggressive() ? (float) (Math.PI * 0.45) : (float) (Math.PI / 5);
    }

    @Override
    protected void scale(ChakraWolfRenderState state, PoseStack poseStack) {
        if (state.isPounceWindingUp) {
            poseStack.scale(1.45F, 1.18F, 1.45F);
        } else {
            poseStack.scale(1.4F, 1.4F, 1.4F);
        }
    }

    @Override
    public Identifier getTextureLocation(ChakraWolfRenderState state) {
        return TEXTURE;
    }

    private static final class ChakraWolfEyesLayer extends RenderLayer<ChakraWolfRenderState, AdultWolfModel> {
        private static final RenderType EYES_RENDER_TYPE = RenderTypes.eyes(EYES_TEXTURE);

        private ChakraWolfEyesLayer(RenderLayerParent<ChakraWolfRenderState, AdultWolfModel> renderer) {
            super(renderer);
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords,
                           ChakraWolfRenderState state, float yRot, float xRot) {
            if (!state.isInvisible && (state.isNightEmpowered || state.isAngry || state.isPounceWindingUp)) {
                submitNodeCollector.order(1).submitModel(
                        this.getParentModel(),
                        state,
                        poseStack,
                        EYES_RENDER_TYPE,
                        lightCoords,
                        OverlayTexture.NO_OVERLAY,
                        state.outlineColor
                );
            }
        }
    }
}
