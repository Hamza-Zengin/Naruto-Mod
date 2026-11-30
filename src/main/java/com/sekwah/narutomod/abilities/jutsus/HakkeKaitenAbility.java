package com.sekwah.narutomod.abilities.jutsus;

import com.sekwah.narutomod.abilities.Ability;
import com.sekwah.narutomod.abilities.NarutoAbilities;
import com.sekwah.narutomod.capabilities.INinjaData;
import com.sekwah.narutomod.capabilities.NinjaRank;
import com.sekwah.narutomod.entity.ShadowCloneEntity;
import com.sekwah.narutomod.entity.jutsuprojectile.JutsuVisualEffectEntity;
import com.sekwah.narutomod.events.JutsuLightManager;
import com.sekwah.narutomod.network.PacketHandler;
import com.sekwah.narutomod.network.s2c.ClientCameraShakePacket;
import com.sekwah.narutomod.sounds.NarutoSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Hyuga Clan Gentle Fist: Eight Trigrams Palms Revolving Heaven (Hakke Kaiten)
 * Releases chakra from all tenketsu while spinning rapidly to form a 360-degree
 * defensive dome that deflects projectiles and knocks back surrounding foes.
 */
public class HakkeKaitenAbility extends Ability implements Ability.Cooldown {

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
        return "hyuga";
    }

    @Override
    public float getDefaultChakraCost() {
        return 30.0f;
    }

    @Override
    public int getDefaultCooldown() {
        return 10 * 20;
    }

    @Override
    public float getDefaultDamage() {
        return 12.0f;
    }

    @Override
    public boolean canActivate(Player player, INinjaData ninjaData) {
        if (!super.canActivate(player, ninjaData)) return false;
        if (ninjaData == null) return false;
        if (!isExplicitlyUnlocked(ninjaData)
                && (ninjaData.getClan() == null || !ninjaData.getClan().getPath().equalsIgnoreCase("hyuga"))) {
            if (player != null) {
                player.sendOverlayMessage(Component.translatable("jutsu.fail.notclan",
                        Component.literal("Hyuga").withStyle(ChatFormatting.AQUA)));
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
        boolean byakuganOn = ninjaData != null && ninjaData.getToggleAbilityData() != null
                && ninjaData.getToggleAbilityData().hasToggleAbility(NarutoAbilities.BYAKUGAN.getId());
        if (byakuganOn) {
            damage *= 1.25f;
        }

        double radius = 5.0D + 2.0D * Ability.getMasteryProgress(mastery);
        Vec3 center = player.position().add(0.0D, 1.0D, 0.0D);

        serverLevel.playSound(null, player.blockPosition(), NarutoSounds.KAITEN_SPIN.get(), SoundSource.PLAYERS, 1.3f, 1.05f);
        PacketHandler.sendToTrackingAndSelf(new ClientCameraShakePacket(0.65f, 12, center, 16.0f), player);

        JutsuVisualEffectEntity kaitenVis = JutsuVisualEffectEntity.create(
                serverLevel, player.getX(), player.getY(), player.getZ(),
                JutsuVisualEffectEntity.TYPE_HAKKE_KAITEN, 28, player.getYRot());
        kaitenVis.setTargetId(player.getId());
        kaitenVis.setCasterUUID(player.getUUID());
        serverLevel.addFreshEntity(kaitenVis);
        JutsuLightManager.updateLight(serverLevel, kaitenVis, player.blockPosition().above(),
                JutsuLightManager.LIGHT_CHAKRA, 28);

        // Brief Resistance II while spinning
        player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 40, 1, false, true, true));

        // 360-degree spinning chakra dome particles
        for (int ring = 0; ring < 3; ring++) {
            double yOff = 0.3D + ring * 0.85D;
            double r = radius * (ring == 1 ? 0.95D : 0.72D);
            for (int i = 0; i < 24; i++) {
                double angle = (2.0D * Math.PI * i) / 24.0D;
                double px = center.x + Math.cos(angle) * r;
                double pz = center.z + Math.sin(angle) * r;
                serverLevel.sendParticles(ParticleTypes.END_ROD, px, player.getY() + yOff, pz, 1, 0.05, 0.05, 0.05, 0.02,
                        ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
            }
        }

        AABB domeBox = player.getBoundingBox().inflate(radius);

        // Deflect / destroy nearby hostile projectiles
        List<Projectile> projectiles = serverLevel.getEntitiesOfClass(Projectile.class, domeBox,
                p -> p.isAlive() && p.getOwner() != player);
        for (Projectile proj : projectiles) {
            Vec3 away = proj.position().subtract(center);
            if (away.lengthSqr() < 1.0E-4D) {
                away = new Vec3(0.0D, 0.5D, 1.0D);
            }
            proj.setDeltaMovement(away.normalize().scale(1.6D));
            proj.needsSync = true;
            proj.discard();
        }

        // AOE damage + strong radial knockback
        List<LivingEntity> targets = serverLevel.getEntitiesOfClass(LivingEntity.class, domeBox,
                e -> e.isAlive() && e != player && !ShadowCloneEntity.areAllies(player, e));
        for (LivingEntity target : targets) {
            Vec3 away = target.position().subtract(player.position());
            Vec3 pushDir = away.lengthSqr() > 1.0E-4D ? away.normalize() : player.getLookAngle();
            target.hurtServer(serverLevel, player.damageSources().playerAttack(player), damage);
            target.setDeltaMovement(pushDir.scale(1.85D * powerMult).add(0.0D, 0.55D, 0.0D));
            target.needsSync = true;
        }
    }
}
