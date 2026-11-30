package com.sekwah.narutomod.abilities.jutsus;

import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.abilities.Ability;
import com.sekwah.narutomod.capabilities.INinjaData;
import com.sekwah.narutomod.capabilities.NinjaRank;
import com.sekwah.narutomod.entity.ShadowCloneEntity;
import com.sekwah.narutomod.network.PacketHandler;
import com.sekwah.narutomod.network.s2c.ClientCameraShakePacket;
import com.sekwah.narutomod.sounds.NarutoSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Armored Susanoo (Kanseitai Susanoo: Yoroi)
 * Kage Ultimate Uchiha Technique: Manifests armored Susanoo plating for immense
 * Absorption and Resistance while unleashing a devastating forward energy slash wave.
 */
public class ArmoredSusanooAbility extends Ability implements Ability.Cooldown {

    @Override
    public ActivationType activationType() {
        return ActivationType.INSTANT;
    }

    @Override
    public NinjaRank getRequiredRank() {
        return NinjaRank.KAGE;
    }

    @Override
    public String getRequiredClanPath() {
        return "uchiha";
    }

    @Override
    public List<Identifier> getPrerequisites() {
        return List.of(Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "susanoo_ribcage"));
    }

    @Override
    public int getRequiredMastery() {
        return 150;
    }

    @Override
    public float getDefaultChakraCost() {
        return 75.0f;
    }

    @Override
    public int getDefaultCooldown() {
        return 25 * 20;
    }

    @Override
    public float getDefaultDamage() {
        return 24.0f;
    }

    @Override
    public boolean canActivate(Player player, INinjaData ninjaData) {
        if (!super.canActivate(player, ninjaData)) return false;
        if (ninjaData == null) return false;
        if (!isExplicitlyUnlocked(ninjaData)
                && (ninjaData.getClan() == null || !ninjaData.getClan().getPath().equalsIgnoreCase("uchiha"))) {
            if (player != null) {
                player.sendOverlayMessage(Component.translatable("jutsu.fail.notclan",
                        Component.literal("Uchiha").withStyle(ChatFormatting.RED)));
            }
            return false;
        }
        if (!SharinganAbility.hasMangekyou(ninjaData)) {
            if (player != null) {
                player.sendOverlayMessage(Component.translatable("jutsu.susanoo.requires_mangekyou")
                        .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
            }
            return false;
        }
        return true;
    }

    @Override
    public void performServer(Player player, INinjaData ninjaData, int ticksActive) {
        if (!(player.level() instanceof ServerLevel serverLevel)) return;

        int mastery = ninjaData != null ? ninjaData.getMastery(this.getRegistryName()) : 0;
        float powerMult = getPowerMultiplier(mastery);
        float damage = this.getDamage(ninjaData);
        int buffDuration = Ability.getScaledDurationTicks(160, mastery, 0.50D);

        // Armored Susanoo defensive buff
        player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, buffDuration, 3, false, true, true));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, buffDuration, 3, false, true, true));

        serverLevel.playSound(null, player.blockPosition(), NarutoSounds.SUSANOO_ARMOR.get(), SoundSource.PLAYERS, 1.6f, 0.85f);
        PacketHandler.sendToTrackingAndSelf(new ClientCameraShakePacket(0.95f, 16), player);

        // Massive forward energy slash wave
        Vec3 eyePos = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        Set<Integer> hitIds = new HashSet<>();
        int maxDist = 20 + (int) Math.round(6.0D * Ability.getMasteryProgress(mastery));

        for (int i = 2; i <= maxDist; i += 2) {
            Vec3 pos = eyePos.add(look.scale(i));
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.x, pos.y, pos.z, 14, 1.4, 1.2, 1.4, 0.05,
                    ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
            serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, pos.x, pos.y, pos.z, 2, 1.0, 0.5, 1.0, 0.0,
                    ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);

            AABB slashBox = new AABB(pos.x - 2.8D, pos.y - 2.2D, pos.z - 2.8D,
                    pos.x + 2.8D, pos.y + 2.2D, pos.z + 2.8D);
            List<LivingEntity> targets = serverLevel.getEntitiesOfClass(LivingEntity.class, slashBox,
                    e -> e.isAlive() && e != player && !ShadowCloneEntity.areAllies(player, e));
            for (LivingEntity target : targets) {
                if (hitIds.add(target.getId())) {
                    target.hurtServer(serverLevel, player.damageSources().playerAttack(player), damage);
                    target.setDeltaMovement(look.scale(2.4D * powerMult).add(0.0D, 0.65D, 0.0D));
                    target.needsSync = true;
                }
            }
        }
    }
}
