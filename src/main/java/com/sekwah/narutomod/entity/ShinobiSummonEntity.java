package com.sekwah.narutomod.entity;

import com.sekwah.narutomod.sounds.NarutoSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Kuchiyose no Jutsu summon entity supporting 4 distinct contracts:
 * Ninken (fast melee hound), Toad (high-jump AOE slam), Snake (venomous strike),
 * and Slug (ally healing & debuff cleanse pulse).
 */
public class ShinobiSummonEntity extends PathfinderMob {

    private static final double BASE_MAX_HEALTH = 32.0D;
    private static final double BASE_MOVEMENT_SPEED = 0.34D;
    private static final double BASE_ATTACK_DAMAGE = 6.0D;

    private static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> DATA_OWNER_UUID =
            SynchedEntityData.defineId(ShinobiSummonEntity.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);
    private static final EntityDataAccessor<String> DATA_CONTRACT =
            SynchedEntityData.defineId(ShinobiSummonEntity.class, EntityDataSerializers.STRING);

    @Nullable
    private UUID ownerUUID;
    private int lifetimeTicks = 600;
    private int specialCooldownTicks = 50;

    public ShinobiSummonEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_OWNER_UUID, Optional.empty());
        builder.define(DATA_CONTRACT, SummoningContract.NINKEN.getId());
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, BASE_MAX_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_MOVEMENT_SPEED)
                .add(Attributes.ATTACK_DAMAGE, BASE_ATTACK_DAMAGE)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.25D, true) {
            @Override
            public boolean canUse() {
                if (ShinobiSummonEntity.this.getContract() == SummoningContract.SLUG) {
                    return false;
                }
                return super.canUse();
            }
        });
        this.goalSelector.addGoal(2, new SummonFollowOwnerGoal(this, 1.2D));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new SummonOwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new SummonOwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                (target, serverLevel) -> this.getContract() != SummoningContract.SLUG
                        && target instanceof Enemy
                        && !this.isAlliedToEntity(target)));
    }

    public SummoningContract getContract() {
        return SummoningContract.fromId(this.entityData.get(DATA_CONTRACT));
    }

    public void setContract(@Nullable SummoningContract contract) {
        SummoningContract resolved = contract != null ? contract : SummoningContract.NINKEN;
        this.entityData.set(DATA_CONTRACT, resolved.getId());
        this.setCustomName(Component.translatable(resolved.getTranslationKey()).withStyle(ChatFormatting.GOLD));
        this.setCustomNameVisible(true);
    }

    public void applyContractStats(float powerMult) {
        SummoningContract contract = this.getContract();
        double mult = Math.max(0.5D, powerMult);

        AttributeInstance maxHpAttr = this.getAttribute(Attributes.MAX_HEALTH);
        if (maxHpAttr != null) {
            double maxHp = BASE_MAX_HEALTH * contract.getHealthMultiplier() * mult;
            maxHpAttr.setBaseValue(maxHp);
            this.setHealth((float) maxHp);
        }

        AttributeInstance speedAttr = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            speedAttr.setBaseValue(BASE_MOVEMENT_SPEED * contract.getSpeedMultiplier());
        }

        AttributeInstance attackAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackAttr != null) {
            attackAttr.setBaseValue(BASE_ATTACK_DAMAGE * contract.getAttackDamageMultiplier() * mult);
        }
    }

    public void setOwner(@Nullable Player player) {
        if (player != null) {
            this.ownerUUID = player.getUUID();
            this.entityData.set(DATA_OWNER_UUID, Optional.of(EntityReference.of(player)));
        } else {
            this.ownerUUID = null;
            this.entityData.set(DATA_OWNER_UUID, Optional.empty());
        }
    }

    public void setOwnerUUID(@Nullable UUID uuid) {
        this.ownerUUID = uuid;
        if (uuid != null) {
            this.entityData.set(DATA_OWNER_UUID, Optional.of(EntityReference.of(uuid)));
        } else {
            this.entityData.set(DATA_OWNER_UUID, Optional.empty());
        }
    }

    @Nullable
    public UUID getOwnerUUID() {
        return this.entityData.get(DATA_OWNER_UUID).map(EntityReference::getUUID).orElse(this.ownerUUID);
    }

    @Nullable
    public Player getOwner() {
        UUID uuid = this.getOwnerUUID();
        if (uuid == null) return null;
        return this.level().getPlayerByUUID(uuid);
    }

    public int getLifetimeTicks() {
        return this.lifetimeTicks;
    }

    public void setLifetimeTicks(int ticks) {
        this.lifetimeTicks = Math.max(1, ticks);
    }

    public boolean isAlliedToEntity(@Nullable Entity other) {
        if (other == null) return false;
        if (other == this) return true;
        UUID ownerId = this.getOwnerUUID();
        if (ownerId != null && ownerId.equals(other.getUUID())) {
            return true;
        }
        if (other instanceof ShinobiSummonEntity otherSummon) {
            UUID otherOwner = otherSummon.getOwnerUUID();
            return ownerId != null && ownerId.equals(otherOwner);
        }
        Player owner = this.getOwner();
        if (owner != null) {
            return ShadowCloneEntity.areAllies(owner, other);
        }
        return false;
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (this.getContract() == SummoningContract.SLUG || this.isAlliedToEntity(target)) {
            return false;
        }
        return super.canAttack(target);
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (this.isAlliedToEntity(source.getEntity()) || this.isAlliedToEntity(source.getDirectEntity())) {
            return false;
        }
        return super.hurtServer(serverLevel, source, amount);
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        boolean hit = super.doHurtTarget(serverLevel, target);
        if (hit && this.getContract() == SummoningContract.SNAKE && target instanceof LivingEntity livingTarget) {
            livingTarget.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1));
            livingTarget.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 0));
        }
        return hit;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            return;
        }

        if (--this.lifetimeTicks <= 0) {
            this.poof();
            return;
        }

        if (this.specialCooldownTicks > 0) {
            this.specialCooldownTicks--;
        }

        if (this.level() instanceof ServerLevel serverLevel) {
            SummoningContract contract = this.getContract();
            if (contract == SummoningContract.TOAD && this.specialCooldownTicks <= 0) {
                LivingEntity target = this.getTarget();
                if (target != null && target.isAlive() && this.distanceToSqr(target) <= 36.0D && this.onGround()) {
                    performToadSlam(serverLevel, target);
                    this.specialCooldownTicks = 80;
                }
            } else if (contract == SummoningContract.SLUG && this.specialCooldownTicks <= 0) {
                performSlugHealPulse(serverLevel);
                this.specialCooldownTicks = 60;
            }
        }
    }

    private void performToadSlam(ServerLevel serverLevel, LivingEntity target) {
        Vec3 dir = target.position().subtract(this.position()).normalize();
        this.setDeltaMovement(dir.x * 0.65D, 0.62D, dir.z * 0.65D);
        this.needsSync = true;

        float slamDamage = (float) (this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.85D);
        AABB area = this.getBoundingBox().inflate(4.5D, 2.0D, 4.5D);
        List<LivingEntity> enemies = serverLevel.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != this && e.isAlive() && !this.isAlliedToEntity(e));

        for (LivingEntity enemy : enemies) {
            enemy.hurtServer(serverLevel, this.damageSources().mobAttack(this), slamDamage);
            Vec3 knock = enemy.position().subtract(this.position()).normalize();
            enemy.push(knock.x * 0.85D, 0.45D, knock.z * 0.85D);
        }

        serverLevel.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.25D, this.getZ(),
                18, 1.2D, 0.25D, 1.2D, 0.06D, ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
        serverLevel.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(),
                SoundSource.NEUTRAL, 0.7f, 1.15f);
    }

    private void performSlugHealPulse(ServerLevel serverLevel) {
        Player owner = this.getOwner();
        AABB area = this.getBoundingBox().inflate(10.0D);
        List<LivingEntity> nearby = serverLevel.getEntitiesOfClass(LivingEntity.class, area,
                e -> e.isAlive() && (e == this || (owner != null && (e == owner || ShadowCloneEntity.areAllies(owner, e)))));

        boolean healedAny = false;
        for (LivingEntity ally : nearby) {
            if (ally.getHealth() < ally.getMaxHealth()) {
                ally.heal(3.0F);
                healedAny = true;
            }
            boolean cleansed = ally.removeEffect(MobEffects.POISON)
                    | ally.removeEffect(MobEffects.WITHER)
                    | ally.removeEffect(MobEffects.SLOWNESS);
            if (cleansed || healedAny) {
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        ally.getX(), ally.getY() + ally.getBbHeight() * 0.6D, ally.getZ(),
                        6, 0.35D, 0.35D, 0.35D, 0.02D, ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
            }
        }
        if (healedAny) {
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.NEUTRAL, 0.7f, 1.3f);
        }
    }

    public void poof() {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.5D, this.getZ(),
                    24, 0.5D, 0.4D, 0.5D, 0.06D, ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
            serverLevel.playSound(null, this.blockPosition(), NarutoSounds.CLONE_POOF.get(),
                    SoundSource.PLAYERS, 1.0f, 0.9f);
        }
        this.discard();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        UUID owner = this.getOwnerUUID();
        if (owner != null) {
            output.store("OwnerUUID", UUIDUtil.CODEC, owner);
        }
        output.putString("Contract", this.getContract().getId());
        output.putInt("LifetimeTicks", this.lifetimeTicks);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        input.read("OwnerUUID", UUIDUtil.CODEC).ifPresent(this::setOwnerUUID);
        this.setContract(SummoningContract.fromId(input.getStringOr("Contract", SummoningContract.NINKEN.getId())));
        this.lifetimeTicks = input.getIntOr("LifetimeTicks", 600);
    }

    @Override
    protected void dropAllDeathLoot(ServerLevel serverLevel, DamageSource damageSource) {
        // Summons vanish into smoke on defeat
    }

    private static final class SummonFollowOwnerGoal extends Goal {
        private final ShinobiSummonEntity summon;
        private final double speedModifier;
        @Nullable
        private Player owner;
        private int timeToRecalcPath;

        SummonFollowOwnerGoal(ShinobiSummonEntity summon, double speedModifier) {
            this.summon = summon;
            this.speedModifier = speedModifier;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            Player owner = this.summon.getOwner();
            if (owner == null || !owner.isAlive() || owner.isSpectator()) {
                return false;
            }
            if (this.summon.distanceToSqr(owner) < 36.0D) {
                return false;
            }
            this.owner = owner;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.owner != null && this.owner.isAlive() && !this.summon.getNavigation().isDone()
                    && this.summon.distanceToSqr(this.owner) > 16.0D;
        }

        @Override
        public void start() {
            this.timeToRecalcPath = 0;
        }

        @Override
        public void stop() {
            this.owner = null;
            this.summon.getNavigation().stop();
        }

        @Override
        public void tick() {
            if (this.owner == null) return;
            this.summon.getLookControl().setLookAt(this.owner, 10.0F, (float) this.summon.getMaxHeadXRot());
            if (--this.timeToRecalcPath <= 0) {
                this.timeToRecalcPath = 10;
                if (this.summon.distanceToSqr(this.owner) > 576.0D) {
                    this.summon.snapTo(this.owner.getX() + 1.5D, this.owner.getY(), this.owner.getZ() + 1.5D,
                            this.summon.getYRot(), this.summon.getXRot());
                } else {
                    this.summon.getNavigation().moveTo(this.owner, this.speedModifier);
                }
            }
        }
    }

    private static final class SummonOwnerHurtByTargetGoal extends TargetGoal {
        private final ShinobiSummonEntity summon;
        @Nullable
        private LivingEntity ownerLastHurtBy;
        private int timestamp;

        SummonOwnerHurtByTargetGoal(ShinobiSummonEntity summon) {
            super(summon, false);
            this.summon = summon;
            this.setFlags(EnumSet.of(Goal.Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            if (this.summon.getContract() == SummoningContract.SLUG) return false;
            Player owner = this.summon.getOwner();
            if (owner == null) return false;
            this.ownerLastHurtBy = owner.getLastHurtByMob();
            int i = owner.getLastHurtByMobTimestamp();
            return i != this.timestamp && this.ownerLastHurtBy != null
                    && !this.summon.isAlliedToEntity(this.ownerLastHurtBy)
                    && this.canAttack(this.ownerLastHurtBy, TargetingConditions.DEFAULT);
        }

        @Override
        public void start() {
            this.mob.setTarget(this.ownerLastHurtBy);
            Player owner = this.summon.getOwner();
            if (owner != null) {
                this.timestamp = owner.getLastHurtByMobTimestamp();
            }
            super.start();
        }
    }

    private static final class SummonOwnerHurtTargetGoal extends TargetGoal {
        private final ShinobiSummonEntity summon;
        @Nullable
        private LivingEntity ownerLastHurt;
        private int timestamp;

        SummonOwnerHurtTargetGoal(ShinobiSummonEntity summon) {
            super(summon, false);
            this.summon = summon;
            this.setFlags(EnumSet.of(Goal.Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            if (this.summon.getContract() == SummoningContract.SLUG) return false;
            Player owner = this.summon.getOwner();
            if (owner == null) return false;
            this.ownerLastHurt = owner.getLastHurtMob();
            int i = owner.getLastHurtMobTimestamp();
            return i != this.timestamp && this.ownerLastHurt != null
                    && !this.summon.isAlliedToEntity(this.ownerLastHurt)
                    && this.canAttack(this.ownerLastHurt, TargetingConditions.DEFAULT);
        }

        @Override
        public void start() {
            this.mob.setTarget(this.ownerLastHurt);
            Player owner = this.summon.getOwner();
            if (owner != null) {
                this.timestamp = owner.getLastHurtMobTimestamp();
            }
            super.start();
        }
    }
}
