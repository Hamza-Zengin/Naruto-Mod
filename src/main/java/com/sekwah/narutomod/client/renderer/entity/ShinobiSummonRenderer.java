package com.sekwah.narutomod.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.client.model.entity.ShinobiSummonModel;
import com.sekwah.narutomod.entity.ShinobiSummonEntity;
import com.sekwah.narutomod.entity.SummoningContract;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

/**
 * Renderer for {@link ShinobiSummonEntity} supporting all 4 Kuchiyose contract textures.
 */
public class ShinobiSummonRenderer extends MobRenderer<ShinobiSummonEntity, ShinobiSummonRenderer.SummonRenderState, ShinobiSummonModel> {

    private static final Identifier NINKEN_TEXTURE = Identifier.fromNamespaceAndPath(
            NarutoMod.MOD_ID, "textures/entity/mob/summon_ninken.png");
    private static final Identifier TOAD_TEXTURE = Identifier.fromNamespaceAndPath(
            NarutoMod.MOD_ID, "textures/entity/mob/summon_toad.png");
    private static final Identifier SNAKE_TEXTURE = Identifier.fromNamespaceAndPath(
            NarutoMod.MOD_ID, "textures/entity/mob/summon_snake.png");
    private static final Identifier SLUG_TEXTURE = Identifier.fromNamespaceAndPath(
            NarutoMod.MOD_ID, "textures/entity/mob/summon_slug.png");

    public static class SummonRenderState extends LivingEntityRenderState {
        public SummoningContract contract = SummoningContract.NINKEN;
    }

    public ShinobiSummonRenderer(EntityRendererProvider.Context context) {
        super(context, new ShinobiSummonModel(context.bakeLayer(ShinobiSummonModel.LAYER_LOCATION)), 0.55F);
    }

    @Override
    public SummonRenderState createRenderState() {
        return new SummonRenderState();
    }

    @Override
    public void extractRenderState(ShinobiSummonEntity entity, SummonRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.contract = entity.getContract();
    }

    @Override
    protected void scale(SummonRenderState state, PoseStack poseStack) {
        SummoningContract contract = state.contract != null ? state.contract : SummoningContract.NINKEN;
        float scale = switch (contract) {
            case NINKEN -> 0.95F;
            case TOAD -> 1.25F;
            case SNAKE -> 1.05F;
            case SLUG -> 1.15F;
        };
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
}
