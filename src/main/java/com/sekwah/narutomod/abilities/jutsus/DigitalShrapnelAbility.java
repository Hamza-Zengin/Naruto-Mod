package com.sekwah.narutomod.abilities.jutsus;

import com.sekwah.narutomod.abilities.Ability;
import com.sekwah.narutomod.capabilities.INinjaData;
import com.sekwah.narutomod.capabilities.NinjaRank;
import com.sekwah.narutomod.entity.jutsuprojectile.BoneShrapnelEntity;
import com.sekwah.narutomod.sounds.NarutoSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Shikotsumyaku: Teshi Sendan (Ten-Finger Drilling Bullets / Digital Shrapnel)
 * Kaguya Clan Kekkei Genkai: Fires a rapid 5-projectile high-velocity bone shrapnel burst.
 */
public class DigitalShrapnelAbility extends Ability implements Ability.Cooldown {

    private static final BlockParticleOption BONE_PARTICLE =
            new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState());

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
        return "kaguya";
    }

    @Override
    public float getDefaultChakraCost() {
        return 26.0f;
    }

    @Override
    public int getDefaultCooldown() {
        return 8 * 20;
    }

    @Override
    public float getDefaultDamage() {
        return 4.5f;
    }

    @Override
    public boolean canActivate(Player player, INinjaData ninjaData) {
        if (!super.canActivate(player, ninjaData)) return false;
        if (!isExplicitlyUnlocked(ninjaData)
                && (ninjaData == null || ninjaData.getClan() == null || !ninjaData.getClan().getPath().equalsIgnoreCase("kaguya"))) {
            if (player != null) {
                player.sendOverlayMessage(Component.translatable("jutsu.fail.notclan",
                        Component.literal("Kaguya").withStyle(ChatFormatting.WHITE)));
            }
            return false;
        }
        return true;
    }

    @Override
    public void performServer(Player player, INinjaData ninjaData, int ticksActive) {
        if (!(player.level() instanceof ServerLevel serverLevel)) return;

        int mastery = ninjaData != null ? ninjaData.getMastery(this.getRegistryName()) : 0;
        float damagePerBolt = this.getDamage(ninjaData);
        double maxRange = 22.0D + 6.0D * Ability.getMasteryProgress(mastery);

        serverLevel.playSound(null, player.blockPosition(), NarutoSounds.BONE_SHRAPNEL.get(), SoundSource.PLAYERS, 1.25f, 1.05f);

        Vec3 eyePos = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 right = look.cross(new Vec3(0.0D, 1.0D, 0.0D));
        if (right.lengthSqr() < 1.0E-4D) {
            right = new Vec3(1.0D, 0.0D, 0.0D);
        } else {
            right = right.normalize();
        }
        Vec3 up = right.cross(look).normalize();

        double[] yawOffsets = {-0.12D, -0.06D, 0.0D, 0.06D, 0.12D};
        double[] pitchOffsets = {0.02D, -0.02D, 0.0D, -0.02D, 0.02D};

        Vec3 muzzle = eyePos.add(look.scale(0.75D));
        serverLevel.sendParticles(BONE_PARTICLE, muzzle.x, muzzle.y, muzzle.z, 8, 0.18, 0.18, 0.18, 0.04,
                ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);

        double speed = 1.85D;
        int maxLife = Math.max(18, (int) Math.ceil(maxRange / speed) + 8);
        for (int b = 0; b < 5; b++) {
            Vec3 dir = look.add(right.scale(yawOffsets[b])).add(up.scale(pitchOffsets[b])).normalize();
            Vec3 spawnPos = eyePos.add(dir.scale(0.75D));
            BoneShrapnelEntity bolt = new BoneShrapnelEntity(serverLevel, player);
            bolt.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
            bolt.setDeltaMovement(dir.scale(speed));
            bolt.setDamage(damagePerBolt);
            bolt.setMaxLife(maxLife);
            bolt.alignRotationToMovement();
            serverLevel.addFreshEntity(bolt);
        }
    }
}
