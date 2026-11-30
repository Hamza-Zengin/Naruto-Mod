package com.sekwah.narutomod.client.renderer.entity;

import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.entity.mob.AkatsukiNinjaEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

/**
 * Archetype-aware renderer for Akatsuki S-Rank Shinobi Mini-Bosses.
 * Selects between Flame Illusion, Tide Shark, and Clay Tempest skins based on entity archetype.
 */
public class AkatsukiMobRenderer extends HumanoidMobRenderer<AkatsukiNinjaEntity, AkatsukiMobRenderer.AkatsukiRenderState, HumanoidModel<AkatsukiMobRenderer.AkatsukiRenderState>> {

    public static final Identifier TEX_DEFAULT =
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "textures/entity/mob/akatsuki_ninja.png");
    public static final Identifier TEX_FLAME =
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "textures/entity/mob/akatsuki_flame.png");
    public static final Identifier TEX_TIDE =
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "textures/entity/mob/akatsuki_tide.png");
    public static final Identifier TEX_CLAY =
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "textures/entity/mob/akatsuki_clay.png");

    public static class AkatsukiRenderState extends HumanoidRenderState {
        public AkatsukiNinjaEntity.AkatsukiArchetype archetype = AkatsukiNinjaEntity.AkatsukiArchetype.FLAME_ILLUSION;
    }

    public AkatsukiMobRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(
                this,
                ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), HumanoidModel::new),
                context.getEquipmentRenderer()
        ));
    }

    @Override
    public AkatsukiRenderState createRenderState() {
        return new AkatsukiRenderState();
    }

    @Override
    public void extractRenderState(AkatsukiNinjaEntity entity, AkatsukiRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.archetype = entity != null ? entity.getArchetype() : AkatsukiNinjaEntity.AkatsukiArchetype.FLAME_ILLUSION;
    }

    @Override
    public Identifier getTextureLocation(AkatsukiRenderState state) {
        return resolveTexture(state != null ? state.archetype : null);
    }

    public static Identifier resolveTexture(AkatsukiNinjaEntity.AkatsukiArchetype archetype) {
        if (archetype == null) {
            return TEX_DEFAULT;
        }
        return switch (archetype) {
            case TIDE_SHARK -> TEX_TIDE;
            case CLAY_TEMPEST -> TEX_CLAY;
            case FLAME_ILLUSION -> TEX_FLAME;
        };
    }
}
