package com.sekwah.narutomod.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.client.model.entity.NinkenSummonModel;
import com.sekwah.narutomod.client.model.entity.SlugSummonModel;
import com.sekwah.narutomod.client.model.entity.SnakeSummonModel;
import com.sekwah.narutomod.client.model.entity.ToadSummonModel;
import com.sekwah.narutomod.entity.ShinobiSummonEntity;
import com.sekwah.narutomod.entity.SummoningContract;
import com.sekwah.sekclib.util.ColorUtil;
import com.sekwah.sekclib.util.RenderMathUtil;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/**
 * Renderer for {@link ShinobiSummonEntity} supporting all 4 distinct Kuchiyose 3D models,
 * 128x128 shaded textures, mastery scaling, and Slug healing aura glow.
 */
public class ShinobiSummonRenderer extends MobRenderer<ShinobiSummonEntity, ShinobiSummonRenderer.SummonRenderState, EntityModel<ShinobiSummonRenderer.SummonRenderState>> {

    private static final Identifier NINKEN_TEXTURE = Identifier.fromNamespaceAndPath(
            NarutoMod.MOD_ID, "textures/entity/mob/summon_ninken.png");
    private static final Identifier TOAD_TEXTURE = Identifier.fromNamespaceAndPath(
            NarutoMod.MOD_ID, "textures/entity/mob/summon_toad.png");
    private static final Identifier SNAKE_TEXTURE = Identifier.fromNamespaceAndPath(
            NarutoMod.MOD_ID, "textures/entity/mob/summon_snake.png");
    private static final Identifier SLUG_TEXTURE = Identifier.fromNamespaceAndPath(
            NarutoMod.MOD_ID, "textures/entity/mob/summon_slug.png");

    private final NinkenSummonModel ninkenModel;
    private final ToadSummonModel toadModel;
    private final SnakeSummonModel snakeModel;
    private final SlugSummonModel slugModel;

    public static class SummonRenderState extends LivingEntityRenderState {
        public SummoningContract contract = SummoningContract.NINKEN;
        public float masteryScale = 1.0F;
        public int actionTicks = 0;
        public float actionAnim = 0.0F;
        public float attackAnim = 0.0F;
    }

    public ShinobiSummonRenderer(EntityRendererProvider.Context context) {
        super(context, new NinkenSummonModel(context.bakeLayer(NinkenSummonModel.LAYER_LOCATION)), 0.65F);
        this.ninkenModel = (NinkenSummonModel) this.model;
        this.toadModel = new ToadSummonModel(context.bakeLayer(ToadSummonModel.LAYER_LOCATION));
        this.snakeModel = new SnakeSummonModel(context.bakeLayer(SnakeSummonModel.LAYER_LOCATION));
        this.slugModel = new SlugSummonModel(context.bakeLayer(SlugSummonModel.LAYER_LOCATION));
        this.addLayer(new SlugHealGlowLayer(this));
    }

    @Override
    public SummonRenderState createRenderState() {
        return new SummonRenderState();
    }

    @Override
    public void extractRenderState(ShinobiSummonEntity entity, SummonRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.contract = entity.getContract();
        state.masteryScale = entity.getMasteryScale();
        state.actionTicks = entity.getActionTicks();
        state.actionAnim = entity.getActionAnimation(partialTick);
        state.attackAnim = entity.getSwingAnimation(partialTick);
    }

    @Override
    public void submit(SummonRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                       CameraRenderState cameraRenderState) {
        if (state == null) {
            return;
        }
        SummoningContract contract = state.contract != null ? state.contract : SummoningContract.NINKEN;
        this.model = switch (contract) {
            case NINKEN -> this.ninkenModel;
            case TOAD -> this.toadModel;
            case SNAKE -> this.snakeModel;
            case SLUG -> this.slugModel;
        };
        super.submit(state, poseStack, submitNodeCollector, cameraRenderState);
    }

    @Override
    protected void scale(SummonRenderState state, PoseStack poseStack) {
        float scale = Mth.clamp(state.masteryScale, 1.0F, 1.25F);
        poseStack.scale(scale, scale, scale);
    }

    @Override
    public Identifier getTextureLocation(SummonRenderState state) {
        SummoningContract contract = state.contract != null ? state.contract : SummoningContract.NINKEN;
        return switch (contract) {
            case NINKEN -> NINKEN_TEXTURE;
            case TOAD -> TOAD_TEXTURE;
            case SNAKE -> SNAKE_TEXTURE;
            case SLUG -> SLUG_TEXTURE;
        };
    }

    private static final class SlugHealGlowLayer extends RenderLayer<SummonRenderState, EntityModel<SummonRenderState>> {

        SlugHealGlowLayer(RenderLayerParent<SummonRenderState, EntityModel<SummonRenderState>> parent) {
            super(parent);
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight,
                           SummonRenderState state, float yRot, float xRot) {
            if (state == null || state.isInvisible || state.contract != SummoningContract.SLUG || state.actionAnim <= 0.0F) {
                return;
            }
            float pulse = Mth.sin(state.actionAnim * Mth.PI);
            if (pulse <= 0.02F) {
                return;
            }
            poseStack.pushPose();
            poseStack.translate(0.0D, -0.025D, 0.0D);
            poseStack.scale(1.03F, 1.03F, 1.03F);
            int tintColor = ColorUtil.argb(0.42F * pulse, 0.25F, 1.0F, 0.78F);
            submitNodeCollector.submitModel(
                    this.getParentModel(),
                    state,
                    poseStack,
                    RenderTypes.entityTranslucent(SLUG_TEXTURE),
                    RenderMathUtil.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY,
                    tintColor,
                    null,
                    state.outlineColor
            );
            poseStack.popPose();
        }
    }
}
