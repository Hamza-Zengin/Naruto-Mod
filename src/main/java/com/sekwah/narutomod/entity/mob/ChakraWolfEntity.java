package com.sekwah.narutomod.entity.mob;

import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.entity.ShadowCloneEntity;
import com.sekwah.narutomod.entity.ShinobiSummonEntity;
import com.sekwah.narutomod.entity.ai.WolfPounceGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariants;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Giant Chakra Wolf (Dev Kurt)
 * Swift nocturnal predator that hunts in packs, telegraphs pounce leaps via {@link WolfPounceGoal},
 * and gains heightened speed and reduced pounce cooldown during darkness ({@link Level#isDarkOutside()}).
 */
public class ChakraWolfEntity extends Monster {

    // Balance constants
    public static final double MAX_HEALTH = 28.0D;
    public static final double ATTACK_DAMAGE = 5.0D;
    public static final double MOVEMENT_SPEED = 0.38D;
    public static final double FOLLOW_RANGE = 24.0D;
    public static final double NIGHT_SPEED_MULTIPLIER = 1.15D;
    public static final double PACK_ALERT_RANGE = 16.0D;

    public static final Identifier NIGHT_SPEED_MODIFIER_ID =
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "night_speed_boost");
    private static final AttributeModifier NIGHT_SPEED_MODIFIER = new AttributeModifier(
            NIGHT_SPEED_MODIFIER_ID,
            NIGHT_SPEED_MULTIPLIER - 1.0D,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
    );

    private static final EntityDataAccessor<Boolean> DATA_POUNCE_WINDUP =
            SynchedEntityData.defineId(ChakraWolfEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_NIGHT_EMPOWERED =
            SynchedEntityData.defineId(ChakraWolfEntity.class, EntityDataSerializers.BOOLEAN);

    private int pounceCooldownTicks = 0;

    public ChakraWolfEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 12;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_POUNCE_WINDUP, false);
        builder.define(DATA_NIGHT_EMPOWERED, false);
    }

    public boolean isPounceWindingUp() {
        return this.entityData.get(DATA_POUNCE_WINDUP);
    }

    public void setPounceWindingUp(boolean windingUp) {
        this.entityData.set(DATA_POUNCE_WINDUP, windingUp);
    }

    public boolean isNightEmpowered() {
        return this.entityData.get(DATA_NIGHT_EMPOWERED);
    }

    public int getPounceCooldown() {
        return this.pounceCooldownTicks;
    }

    public void setPounceCooldown(int ticks) {
        this.pounceCooldownTicks = Math.max(0, ticks);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, MAX_HEALTH)
                .add(Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE)
                .add(Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED)
                .add(Attributes.FOLLOW_RANGE, FOLLOW_RANGE);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new WolfPounceGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.15D, true));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this,
                VillageNinjaEntity.class, ShinobiVillagerEntity.class, ChuninChampionEntity.class,
                SageTrialBossEntity.class, AbstractVillager.class, AbstractGolem.class, ChakraWolfEntity.class) {
            @Override
            protected void alertOthers() {
                LivingEntity attacker = this.mob.getLastHurtByMob();
                if (attacker == null) {
                    return;
                }
                AABB searchAabb = AABB.unitCubeFromLowerCorner(this.mob.position())
                        .inflate(PACK_ALERT_RANGE, 10.0D, PACK_ALERT_RANGE);
                List<ChakraWolfEntity> nearbyWolves = this.mob.level().getEntitiesOfClass(
                        ChakraWolfEntity.class, searchAabb, EntitySelector.NO_SPECTATORS);
                for (ChakraWolfEntity other : nearbyWolves) {
                    if (this.mob != other
                            && other.getTarget() == null
                            && !other.isAlliedTo(attacker)
                            && other.canAttack(attacker)) {
                        this.alertOther(other, attacker);
                    }
                }
            }
        }.setAlertOthers());

        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, ShinobiSummonEntity.class, true));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, ShadowCloneEntity.class, true));
    }

    public static boolean isProtectedFriendly(@Nullable Entity target) {
        return target instanceof VillageNinjaEntity
                || target instanceof ShinobiVillagerEntity
                || target instanceof ChuninChampionEntity
                || target instanceof SageTrialBossEntity
                || target instanceof AbstractVillager
                || target instanceof AbstractGolem
                || target instanceof ChakraWolfEntity;
    }

    public static boolean isProtectedFriendlyClass(@Nullable Class<?> targetClass) {
        if (targetClass == null) {
            return false;
        }
        return VillageNinjaEntity.class.isAssignableFrom(targetClass)
                || ShinobiVillagerEntity.class.isAssignableFrom(targetClass)
                || ChuninChampionEntity.class.isAssignableFrom(targetClass)
                || SageTrialBossEntity.class.isAssignableFrom(targetClass)
                || AbstractVillager.class.isAssignableFrom(targetClass)
                || AbstractGolem.class.isAssignableFrom(targetClass)
                || ChakraWolfEntity.class.isAssignableFrom(targetClass);
    }

    public static boolean canAttackTargetClass(@Nullable Class<?> targetClass) {
        if (targetClass == null || isProtectedFriendlyClass(targetClass)) {
            return false;
        }
        return Player.class.isAssignableFrom(targetClass)
                || ShinobiSummonEntity.class.isAssignableFrom(targetClass)
                || ShadowCloneEntity.class.isAssignableFrom(targetClass);
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (isProtectedFriendly(target)) {
            return false;
        }
        return super.canAttack(target);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            if (this.pounceCooldownTicks > 0) {
                this.pounceCooldownTicks--;
            }

            boolean night = this.level().isDarkOutside();
            if (this.entityData.get(DATA_NIGHT_EMPOWERED) != night) {
                this.entityData.set(DATA_NIGHT_EMPOWERED, night);
            }

            AttributeInstance speedAttr = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speedAttr != null) {
                if (night) {
                    if (!speedAttr.hasModifier(NIGHT_SPEED_MODIFIER_ID)) {
                        speedAttr.addOrUpdateTransientModifier(NIGHT_SPEED_MODIFIER);
                    }
                } else if (speedAttr.hasModifier(NIGHT_SPEED_MODIFIER_ID)) {
                    speedAttr.removeModifier(NIGHT_SPEED_MODIFIER_ID);
                }
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WOLF_SOUNDS.get(WolfSoundVariants.SoundSet.ANGRY)
                .adultSounds().growlSound().value();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WOLF_SOUNDS.get(WolfSoundVariants.SoundSet.ANGRY)
                .adultSounds().hurtSound().value();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WOLF_SOUNDS.get(WolfSoundVariants.SoundSet.ANGRY)
                .adultSounds().deathSound().value();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState blockState) {
        this.playSound(SoundEvents.WOLF_STEP.value(), 0.2F, 0.85F);
    }

    @Override
    protected float getSoundVolume() {
        return 0.6F;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.8F;
    }
}
