package com.sekwah.narutomod.client.renderer.entity;

import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.abilities.jutsus.SharinganAbility;
import com.sekwah.narutomod.client.renderer.NarutoRenderEvents;
import com.sekwah.narutomod.client.renderer.entity.layers.ArmoredSusanooLayer;
import com.sekwah.narutomod.client.renderer.entity.layers.SharinganEyesLayer;
import com.sekwah.narutomod.client.renderer.entity.layers.SusanooRibcageLayer;
import com.sekwah.narutomod.entity.mob.UchihaGuardianBossEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;

/**
 * Renderer for {@link UchihaGuardianBossEntity}.
 * Extends {@link HumanoidMobRenderer} with {@link AvatarRenderState} and {@link PlayerModel}
 * so it seamlessly reuses {@link SharinganEyesLayer}, {@link SusanooRibcageLayer}, and {@link ArmoredSusanooLayer}.
 */
public class UchihaGuardianBossRenderer extends HumanoidMobRenderer<UchihaGuardianBossEntity, AvatarRenderState, PlayerModel> {

    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            NarutoMod.MOD_ID, "textures/entity/mob/uchiha_boss.png");

    public UchihaGuardianBossRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel(context.bakeLayer(ModelLayers.PLAYER), false), 0.55F);
        this.addLayer(new HumanoidArmorLayer<>(
                this,
                ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), HumanoidModel::new),
                context.getEquipmentRenderer()
        ));
        this.addLayer(new SharinganEyesLayer(this));
        this.addLayer(new SusanooRibcageLayer(this, context.getModelSet()));
        this.addLayer(new ArmoredSusanooLayer(this, context.getModelSet()));
    }

    @Override
    public AvatarRenderState createRenderState() {
        return new AvatarRenderState();
    }

    @Override
    public void extractRenderState(UchihaGuardianBossEntity entity, AvatarRenderState state, float partialTick) {
        if (entity == null || state == null) {
            return;
        }
        super.extractRenderState(entity, state, partialTick);
        boolean duelActive = entity.isDuelActive();
        boolean phaseTwo = entity.isPhaseTwo();
        state.setRenderData(
                NarutoRenderEvents.NINJA_RENDER_DATA_KEY,
                createBossRenderStateData(duelActive, phaseTwo)
        );
    }

    public static NarutoRenderEvents.NinjaRenderStateData createBossRenderStateData(boolean duelActive, boolean phaseTwo) {
        return new NarutoRenderEvents.NinjaRenderStateData(
                duelActive && !phaseTwo,
                phaseTwo,
                false,
                true,
                SharinganAbility.SharinganStage.MANGEKYOU.getTexture(),
                false,
                "",
                false,
                false,
                false,
                false,
                0
        );
    }

    @Override
    public Identifier getTextureLocation(AvatarRenderState state) {
        return TEXTURE;
    }
}
