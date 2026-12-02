package com.sekwah.narutomod.abilities.utility;

import com.sekwah.narutomod.abilities.Ability;
import com.sekwah.narutomod.abilities.ChakraElement;
import com.sekwah.narutomod.capabilities.ChakraNatureLogic;
import com.sekwah.narutomod.capabilities.INinjaData;
import com.sekwah.narutomod.config.NarutoConfig;
import com.sekwah.narutomod.events.PlayerEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Water Walking (Suimen Hoko) and Wall/Tree Walking (Ki Nobori) ability
 */
public class WaterWalkAbility extends Ability implements Ability.Toggled {

    @Override
    public ActivationType activationType() {
        return ActivationType.TOGGLE;
    }

    @Override
    public com.sekwah.narutomod.abilities.ChakraElement getChakraElement() {
        return com.sekwah.narutomod.abilities.ChakraElement.WATER;
    }

    @Override
    public com.sekwah.narutomod.capabilities.NinjaRank getDefaultRequiredRank() {
        return com.sekwah.narutomod.capabilities.NinjaRank.ACADEMY_STUDENT;
    }

    @Override
    public boolean isUtilityAbility() {
        return true;
    }

    private final int CHARKA_COOLDOWN = 15;

    @Override
    public boolean handleCost(Player player, INinjaData ninjaData, int chargeAmount) {
        if (ninjaData == null) {
            return false;
        }
        boolean isInitial = ninjaData.getToggleAbilityData() == null
                || ninjaData.getToggleAbilityData().getActiveTicks(this.getRegistryName()) == 0
                || !ninjaData.getToggleAbilityData().hasToggleAbility(this.getRegistryName());
        if (isInitial) {
            float initChakra = getFinalChakraCost(player, ninjaData);
            float initStamina = getStaminaCost();
            if (initChakra > 0f || initStamina > 0f) {
                return tryConsume(player, ninjaData, initChakra, initStamina, CHARKA_COOLDOWN);
            }
        }

        WaterChecks checks = player != null ? this.checkSteadyNormalFastPush(player) : new WaterChecks(false, false, false);

        float fullCost = 0;
        if (checks.pushUpFast) {
            fullCost += getExtraParam("push_cost", 1.0f);
        } else if (checks.steadyCheck) {
            fullCost += getExtraParam("steady_cost", 0.12f);
        } else if (canWallWalk(player)) {
            fullCost += getExtraParam("wall_cost", 0.14f);
        }
        if (fullCost > 0) {
            fullCost = computeSustainedChakraCost(player, ninjaData, fullCost);
        }
        if (ninjaData.getChakra() < fullCost) {
            if (player != null) {
                player.sendOverlayMessage(Component.translatable("jutsu.fail.notenoughchakra", Component.translatable("jutsu.waterwalk").withStyle(ChatFormatting.YELLOW)));
            }
            return false;
        }
        ninjaData.useChakra(fullCost, CHARKA_COOLDOWN);
        return true;
    }

    public float computeSustainedChakraCost(@javax.annotation.Nullable Player player,
                                            @javax.annotation.Nullable INinjaData ninjaData,
                                            float baseCost) {
        if (baseCost <= 0.0f) {
            return 0.0f;
        }
        int mastery = ninjaData != null ? ninjaData.getAbilityMastery(this) : 0;
        float cost = baseCost * getChakraCostMultiplier(mastery);
        if (ChakraNatureLogic.hasNatureBonus(ninjaData, this.getChakraElement())) {
            cost *= ChakraNatureLogic.NATURE_COST_MULTIPLIER;
        }
        if (isRinneganActive(ninjaData) && this.getChakraElement() != ChakraElement.NONE) {
            cost *= ChakraNatureLogic.NATURE_COST_MULTIPLIER;
        }
        if (player != null) {
            ChakraElement hatAffinity = PlayerEvents.getKageHatElement(
                    player.getItemBySlot(EquipmentSlot.HEAD).getItem());
            if (hatAffinity != null && hatAffinity != ChakraElement.NONE && hatAffinity == this.getChakraElement()) {
                cost *= 0.85f;
            }
        }
        return Math.max(0.01f, cost);
    }

    public SoundEvent castingSound() {
        return null;
    }

    public record WaterChecks(boolean steadyCheck, boolean pushUpFast, boolean pushUpNormal) {}

    public WaterChecks checkSteadyNormalFastPush(Player player) {
        int blockX = (int)Math.floor(player.getX());
        int blockZ = (int)Math.floor(player.getZ());
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

        final int block1 = (int) Math.round(player.getY() - 0.56f);
        boolean steadyCheck = triggerWaterWalk(player.level(), mutablePos.set(blockX, block1, blockZ));

        int block2 = (int) Math.round(player.getY());
        boolean pushUpFast = triggerWaterWalk(player.level(), mutablePos.set(blockX, block2, blockZ));

        int block3 = (int) Math.round(player.getY() - 0.47f);
        boolean pushUpNormal = triggerWaterWalk(player.level(), mutablePos.set(blockX, block3, blockZ));

        return new WaterChecks(steadyCheck, pushUpFast, pushUpNormal);
    }

    public static boolean hasActiveWaterWalk(Player player) {
        if (player == null || player.isSpectator() || player.isShiftKeyDown()) {
            return false;
        }
        try {
            INinjaData data = player.getData(com.sekwah.narutomod.capabilities.NinjaCapabilityHandler.NINJA_DATA);
            if (data == null) {
                return false;
            }
            if (data.isWaterWalkActive()) {
                return true;
            }
            var toggleData = data.getToggleAbilityData();
            return toggleData != null
                    && toggleData.hasToggleAbility(com.sekwah.narutomod.abilities.NarutoAbilities.WATER_WALK.getId());
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isStandingOnWaterSurface(Player player) {
        if (player == null) return false;
        Level level = player.level();
        int blockX = (int) Math.floor(player.getX());
        int blockZ = (int) Math.floor(player.getZ());
        int blockY = (int) Math.floor(player.getY() - 0.1D);
        BlockPos pos = new BlockPos(blockX, blockY, blockZ);
        FluidState fluidState = level.getFluidState(pos);
        return fluidState.is(Fluids.WATER) || fluidState.is(Fluids.FLOWING_WATER);
    }

    public static boolean isWallWalkActive(boolean waterWalkActive, boolean crouching, boolean inWater, boolean horizontalCollisionOrWall) {
        return waterWalkActive && !crouching && !inWater && horizontalCollisionOrWall;
    }

    public static boolean isTouchingClimbableWall(Player player) {
        if (player == null || player.isSpectator() || player.isShiftKeyDown() || player.isInWater() || player.getAbilities().flying) {
            return false;
        }
        Level level = player.level();
        if (level == null) {
            return false;
        }
        AABB box = player.getBoundingBox().inflate(0.18D, 0.0D, 0.18D);
        double minY = box.minY + 0.1D;
        double maxY = Math.max(minY + 0.05D, box.maxY - 0.1D);
        AABB checkBox = new AABB(box.minX, minY, box.minZ, box.maxX, maxY, box.maxZ);

        int minX = (int) Math.floor(checkBox.minX);
        int maxX = (int) Math.floor(checkBox.maxX);
        int blockMinY = (int) Math.floor(checkBox.minY);
        int blockMaxY = (int) Math.floor(checkBox.maxY);
        int minZ = (int) Math.floor(checkBox.minZ);
        int maxZ = (int) Math.floor(checkBox.maxZ);

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = minX; x <= maxX; x++) {
            for (int y = blockMinY; y <= blockMaxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    pos.set(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir() || !state.getFluidState().isEmpty()) {
                        continue;
                    }
                    VoxelShape shape = state.getCollisionShape(level, pos);
                    if (shape.isEmpty()) {
                        continue;
                    }
                    for (AABB shapeBox : shape.toAabbs()) {
                        if (shapeBox.move(x, y, z).intersects(checkBox)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public static boolean canWallWalk(Player player) {
        return hasActiveWaterWalk(player) && isTouchingClimbableWall(player);
    }

    public static boolean shouldClimbWall(float zza, boolean horizontalCollision, double horizontalSpeedSqr) {
        return zza > 0.05F || horizontalCollision || horizontalSpeedSqr > 0.001D;
    }

    public static double computeWallWalkYSpeed(boolean isClientSide, double currentYSpeed,
                                               float zza, boolean horizontalCollision, double horizontalSpeedSqr) {
        if (isClientSide && shouldClimbWall(zza, horizontalCollision, horizontalSpeedSqr)) {
            return Math.max(currentYSpeed, 0.28D);
        }
        return currentYSpeed < 0.0D ? 0.0D : currentYSpeed;
    }

    private WaterChecks updatePlayerMovement(Player player, INinjaData ninjaData) {
        WaterChecks checks = this.checkSteadyNormalFastPush(player);
        boolean onWater = checks.pushUpFast || checks.pushUpNormal || checks.steadyCheck;
        boolean wallWalking = !onWater && canWallWalk(player);

        Vec3 vec = player.getDeltaMovement();
        double resultingYSpeed = vec.y();
        if (checks.pushUpFast) {
            resultingYSpeed += 0.2D;
            if (resultingYSpeed > 0.6D) {
                resultingYSpeed = 0.6D;
            }
        }
        else if (checks.pushUpNormal) {
            resultingYSpeed += 0.1D;
            if (resultingYSpeed > 0.2D) {
                resultingYSpeed = 0.2D;
            }
        } else if (checks.steadyCheck && resultingYSpeed <= 0.0D) {
            resultingYSpeed = 0.0D;
            player.resetFallDistance();
            player.setOnGround(true);
            player.verticalCollision = true;
            player.verticalCollisionBelow = true;
            if(player.isFallFlying()) {
                player.stopFallFlying();
            }
        } else if (wallWalking) {
            resultingYSpeed = computeWallWalkYSpeed(
                    player.level().isClientSide(),
                    resultingYSpeed,
                    player.zza,
                    player.horizontalCollision,
                    vec.horizontalDistanceSqr());
            player.resetFallDistance();
            player.setOnGround(true);
            if (player.isFallFlying()) {
                player.stopFallFlying();
            }
        }
        int mastery = ninjaData != null ? ninjaData.getAbilityMastery(this) : 0;
        double masteryBonus = 1.0 + (getPowerMultiplier(mastery) - 1.0) * 0.25;
        double speedMult = ((checks.steadyCheck && NarutoConfig.waterWalkSpeed > 0) ? NarutoConfig.waterWalkSpeed : 1.0D) * masteryBonus;
        player.setDeltaMovement(vec.x() * speedMult, resultingYSpeed, vec.z() * speedMult);
        return checks;
    }

    public boolean triggerWaterWalk(Level level, BlockPos blockPos) {
        FluidState fluidState = level.getFluidState(blockPos);
        return fluidState.is(Fluids.WATER) || fluidState.is(Fluids.FLOWING_WATER);
    }

    @Override
    public void performServer(Player player, INinjaData ninjaData, int ticksActive) {
        WaterChecks checks = updatePlayerMovement(player, ninjaData);
        boolean onWater = checks.steadyCheck || checks.pushUpFast || checks.pushUpNormal;
        boolean wallWalking = !onWater && canWallWalk(player);
        if (wallWalking && player.level() instanceof ServerLevel serverLevel && player.tickCount % 3 == 0) {
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    player.getX(), player.getY() + 0.1D, player.getZ(),
                    2, 0.22D, 0.08D, 0.22D, 0.01D,
                    ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
        }
        if (ninjaData != null && player.tickCount % 180 == 0) {
            Vec3 known = player.getKnownMovement();
            Vec3 delta = player.getDeltaMovement();
            boolean movingOnWater = onWater && (known.horizontalDistanceSqr() > 0.001D || delta.horizontalDistanceSqr() > 0.001D);
            boolean movingOnWall = wallWalking && (Math.abs(known.y()) > 0.05D || Math.abs(delta.y()) > 0.05D);
            if (movingOnWater || movingOnWall) {
                net.minecraft.resources.Identifier reg = this.getRegistryName();
                if (reg != null) {
                    ninjaData.incrementJutsuMastery(reg, true);
                }
            }
        }
    }

    @Override
    public void performToggleClient(Player player, INinjaData ninjaData) {
        updatePlayerMovement(player, ninjaData);
    }
}
