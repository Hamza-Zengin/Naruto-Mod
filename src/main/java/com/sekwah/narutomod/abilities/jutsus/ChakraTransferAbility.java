package com.sekwah.narutomod.abilities.jutsus;

import com.sekwah.narutomod.abilities.Ability;
import com.sekwah.narutomod.capabilities.INinjaData;
import com.sekwah.narutomod.capabilities.NinjaCapabilityHandler;
import com.sekwah.narutomod.capabilities.NinjaRank;
import com.sekwah.narutomod.entity.ShadowCloneEntity;
import com.sekwah.narutomod.entity.jutsuprojectile.JutsuVisualEffectEntity;
import com.sekwah.narutomod.events.JutsuLightManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Uzumaki Clan Technique: Chakra Transfer
 * Channels the caster's abundant Uzumaki vitality to restore chakra to nearby allied players,
 * heal nearby allies and clones, and cleanse Poison, Wither, and Slowness.
 */
public class ChakraTransferAbility extends Ability implements Ability.Cooldown {

    @Override
    public ActivationType activationType() {
        return ActivationType.INSTANT;
    }

    @Override
    public NinjaRank getRequiredRank() {
        return NinjaRank.CHUNIN;
    }

    @Override
    public String getRequiredClanPath() {
        return "uzumaki";
    }

    @Override
    public float getDefaultChakraCost() {
        return 35.0f;
    }

    @Override
    public int getDefaultCooldown() {
        return 10 * 20;
    }

    @Override
    public float getDefaultDamage() {
        return 6.0f;
    }

    @Override
    public boolean canActivate(Player player, INinjaData ninjaData) {
        if (!super.canActivate(player, ninjaData)) return false;
        if (!isExplicitlyUnlocked(ninjaData)
                && (ninjaData == null || ninjaData.getClan() == null || !ninjaData.getClan().getPath().equalsIgnoreCase("uzumaki"))) {
            if (player != null) {
                player.sendOverlayMessage(Component.translatable("jutsu.fail.notclan",
                        Component.literal("Uzumaki").withStyle(ChatFormatting.GOLD)));
            }
            return false;
        }
        return true;
    }

    @Override
    public void performServer(Player player, INinjaData ninjaData, int ticksActive) {
        if (!(player.level() instanceof ServerLevel serverLevel)) return;

        int mastery = ninjaData != null ? ninjaData.getMastery(this.getRegistryName()) : 0;
        double range = 8.0D + 4.0D * Ability.getMasteryProgress(mastery);
        float healAmount = this.getDamage(ninjaData);
        float chakraGrant = 25.0f * getPowerMultiplier(mastery);

        serverLevel.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.9f, 1.35f);

        JutsuVisualEffectEntity casterSeal = JutsuVisualEffectEntity.create(
                serverLevel, player.getX(), player.getY(), player.getZ(),
                JutsuVisualEffectEntity.TYPE_CHAKRA_TRANSFER, 36, player.getYRot());
        casterSeal.setTargetId(player.getId());
        casterSeal.setCasterUUID(player.getUUID());
        serverLevel.addFreshEntity(casterSeal);
        JutsuLightManager.updateLight(serverLevel, casterSeal, player.blockPosition().above(),
                JutsuLightManager.LIGHT_CHAKRA, 36);

        AABB area = player.getBoundingBox().inflate(range);
        List<LivingEntity> allies = serverLevel.getEntitiesOfClass(LivingEntity.class, area,
                e -> e.isAlive() && e != player && isAlly(player, e));

        int allyVisuals = 0;
        for (LivingEntity ally : allies) {
            if (ally.getHealth() < ally.getMaxHealth()) {
                ally.heal(healAmount);
            }
            ally.removeEffect(MobEffects.POISON);
            ally.removeEffect(MobEffects.WITHER);
            ally.removeEffect(MobEffects.SLOWNESS);

            if (ally instanceof Player allyPlayer) {
                INinjaData allyData = allyPlayer.getData(NinjaCapabilityHandler.NINJA_DATA);
                if (allyData != null) {
                    allyData.addChakra(chakraGrant);
                }
            }

            if (allyVisuals < 3) {
                JutsuVisualEffectEntity allySeal = JutsuVisualEffectEntity.create(
                        serverLevel, ally.getX(), ally.getY(), ally.getZ(),
                        JutsuVisualEffectEntity.TYPE_CHAKRA_TRANSFER, 30, ally.getYRot());
                allySeal.setTargetId(ally.getId());
                allySeal.setCasterUUID(player.getUUID());
                serverLevel.addFreshEntity(allySeal);
                allyVisuals++;
            }

            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    ally.getX(), ally.getY() + ally.getBbHeight() * 0.6D, ally.getZ(),
                    14, 0.4, 0.5, 0.4, 0.04,
                    ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
        }

        // Also cleanse caster and emit golden chakra pulse
        player.removeEffect(MobEffects.POISON);
        player.removeEffect(MobEffects.WITHER);
        player.removeEffect(MobEffects.SLOWNESS);
        serverLevel.sendParticles(ParticleTypes.END_ROD,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                18, 0.7, 0.6, 0.7, 0.06,
                ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
    }

    private static boolean isAlly(Player caster, LivingEntity entity) {
        if (ShadowCloneEntity.areAllies(caster, entity)) {
            return true;
        }
        if (entity instanceof Player other) {
            return caster.getTeam() == null || caster.isAlliedTo(other);
        }
        return false;
    }
}
