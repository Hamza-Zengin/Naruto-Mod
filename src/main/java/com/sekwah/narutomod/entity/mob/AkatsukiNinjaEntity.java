package com.sekwah.narutomod.entity.mob;

import com.sekwah.narutomod.advancements.NinjaProgressTrigger;
import com.sekwah.narutomod.capabilities.INinjaData;
import com.sekwah.narutomod.capabilities.NinjaCapabilityHandler;
import com.sekwah.narutomod.entity.ShadowCloneEntity;
import com.sekwah.narutomod.entity.ai.NinjaJutsuAttackGoal;
import com.sekwah.narutomod.entity.ai.NinjaJutsuCooldowns;
import com.sekwah.narutomod.entity.ai.NinjaJutsuProfile;
import com.sekwah.narutomod.entity.ai.NinjaJutsuUser;
import com.sekwah.narutomod.item.NarutoItems;
import com.sekwah.narutomod.registries.NarutoRegistries;
import com.sekwah.narutomod.sounds.NarutoSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Locale;

/**
 * Akatsuki S-Rank Rogue Shinobi (Mini-Boss)
 * Features 3 distinct archetypes (Flame Illusion, Tide Shark, Clay Tempest) with dynamic Boss Bar titles,
 * specialized elemental Jutsu AI profiles, Chakra Dash blitzes, and +5 exam progress on defeat.
 */
public class AkatsukiNinjaEntity extends Monster implements NinjaJutsuUser {

    public enum AkatsukiArchetype {
        FLAME_ILLUSION("flame_illusion", 160.0D, 0.36D, 8.5D),
        TIDE_SHARK("tide_shark", 190.0D, 0.34D, 9.5D),
        CLAY_TEMPEST("clay_tempest", 150.0D, 0.39D, 7.5D);

        private final String id;
        private final double maxHealth;
        private final double movementSpeed;
        private final double attackDamage;

        AkatsukiArchetype(String id, double maxHealth, double movementSpeed, double attackDamage) {
            this.id = id;
            this.maxHealth = maxHealth;
            this.movementSpeed = movementSpeed;
            this.attackDamage = attackDamage;
        }

        public String getId() {
            return this.id;
        }

        public double getMaxHealth() {
            return this.maxHealth;
        }

        public double getMovementSpeed() {
            return this.movementSpeed;
        }

        public double getAttackDamage() {
            return this.attackDamage;
        }

        public NinjaJutsuProfile getJutsuProfile() {
            return switch (this) {
                case FLAME_ILLUSION -> NinjaJutsuProfile.akatsukiFlamePreset();
                case TIDE_SHARK -> NinjaJutsuProfile.akatsukiTidePreset();
                case CLAY_TEMPEST -> NinjaJutsuProfile.akatsukiClayPreset();
            };
        }

        public static AkatsukiArchetype fromId(@Nullable String id) {
            if (id == null || id.isBlank()) {
                return FLAME_ILLUSION;
            }
            String normalized = id.trim().toLowerCase(Locale.ROOT);
            for (AkatsukiArchetype archetype : values()) {
                if (archetype.id.equals(normalized)) {
                    return archetype;
                }
            }
            return FLAME_ILLUSION;
        }
    }

    private static final EntityDataAccessor<String> DATA_ARCHETYPE =
            SynchedEntityData.defineId(AkatsukiNinjaEntity.class, EntityDataSerializers.STRING);

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            java.util.UUID.randomUUID(),
            Component.translatable("entity.narutomod.akatsuki_ninja.flame_illusion"),
            BossEvent.BossBarColor.RED,
            BossEvent.BossBarOverlay.NOTCHED_10);

    private final NinjaJutsuCooldowns jutsuCooldowns = new NinjaJutsuCooldowns(40);
    private int dashCooldown = 60;

    public AkatsukiNinjaEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 75;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ARCHETYPE, AkatsukiArchetype.FLAME_ILLUSION.getId());
    }

    public AkatsukiArchetype getArchetype() {
        return AkatsukiArchetype.fromId(this.entityData.get(DATA_ARCHETYPE));
    }

    public void setArchetype(@Nullable AkatsukiArchetype archetype) {
        AkatsukiArchetype resolved = archetype != null ? archetype : AkatsukiArchetype.FLAME_ILLUSION;
        this.entityData.set(DATA_ARCHETYPE, resolved.getId());
        this.bossEvent.setName(Component.translatable("entity.narutomod.akatsuki_ninja." + resolved.getId()));
        applyArchetypeStats(resolved);
    }

    private void applyArchetypeStats(AkatsukiArchetype archetype) {
        AttributeInstance maxHp = this.getAttribute(Attributes.MAX_HEALTH);
        if (maxHp != null) {
            maxHp.setBaseValue(archetype.getMaxHealth());
            if (this.getHealth() > archetype.getMaxHealth() || this.tickCount == 0) {
                this.setHealth((float) archetype.getMaxHealth());
            }
        }
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.setBaseValue(archetype.getMovementSpeed());
        }
        AttributeInstance damage = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (damage != null) {
            damage.setBaseValue(archetype.getAttackDamage());
        }
    }

    @Override
    public NinjaJutsuCooldowns getJutsuCooldowns() {
        return this.jutsuCooldowns;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 160.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.ATTACK_DAMAGE, 8.5D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.45D)
                .add(Attributes.FOLLOW_RANGE, 36.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new NinjaJutsuAttackGoal<>(this, () -> this.getArchetype().getJutsuProfile()));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.25D, false));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, RogueNinjaEntity.class, AkatsukiNinjaEntity.class).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, VillageNinjaEntity.class, true));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, ChuninChampionEntity.class, true));
        this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, ShadowCloneEntity.class, true));
        this.targetSelector.addGoal(6, new NearestAttackableTargetGoal<>(this, AbstractGolem.class, true));
        this.targetSelector.addGoal(7, new NearestAttackableTargetGoal<>(this, ShinobiVillagerEntity.class, true));
        this.targetSelector.addGoal(8, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, true));
        this.targetSelector.addGoal(9, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false,
                (target, serverLevel) -> isValidHostileTarget(target)));
    }

    public static boolean isOutlawAlly(@Nullable Entity target) {
        return RogueNinjaEntity.isOutlawAlly(target);
    }

    public static boolean isOutlawAllyClass(@Nullable Class<?> targetClass) {
        return RogueNinjaEntity.isOutlawAllyClass(targetClass);
    }

    public static boolean isValidHostileTarget(@Nullable LivingEntity target) {
        return RogueNinjaEntity.isValidHostileTarget(target);
    }

    public static boolean shouldTargetClass(@Nullable Class<?> targetClass) {
        return RogueNinjaEntity.shouldTargetClass(targetClass);
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (isOutlawAlly(target)) {
            return false;
        }
        return super.canAttack(target);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason,
                                        @Nullable SpawnGroupData spawnData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData);
        RandomSource random = level.getRandom();
        AkatsukiArchetype[] archetypes = AkatsukiArchetype.values();
        this.setArchetype(archetypes[random.nextInt(archetypes.length)]);
        this.populateDefaultEquipmentSlots(random, difficulty);
        return data;
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        ItemStack mainWeapon = switch (this.getArchetype()) {
            case TIDE_SHARK -> new ItemStack(NarutoItems.SAMEHADA.get());
            case FLAME_ILLUSION -> new ItemStack(NarutoItems.KUSANAGI_SWORD.get());
            case CLAY_TEMPEST -> new ItemStack(NarutoItems.EXPLOSIVE_KUNAI.get());
        };
        this.setItemSlot(EquipmentSlot.MAINHAND, mainWeapon);
        this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(NarutoItems.HEADBAND_LEAF_SCRATCHED.get()));
        this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(NarutoItems.AKATSUKI_CLOAK.get()));
        this.setDropChance(EquipmentSlot.HEAD, 0.08F);
        this.setDropChance(EquipmentSlot.MAINHAND, 0.12F);
        this.setDropChance(EquipmentSlot.CHEST, 0.18F);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putString("Archetype", this.getArchetype().getId());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setArchetype(AkatsukiArchetype.fromId(
                input.getStringOr("Archetype", AkatsukiArchetype.FLAME_ILLUSION.getId())));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return NarutoSounds.AKATSUKI_BOSS_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return NarutoSounds.AKATSUKI_BOSS_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return NarutoSounds.AKATSUKI_BOSS_DEATH.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 160;
    }

    @Override
    public float getVoicePitch() {
        return 0.96F + (this.random.nextFloat() - 0.5F) * 0.08F;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());

            this.jutsuCooldowns.tick();
            if (this.dashCooldown > 0) this.dashCooldown--;

            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive()) {
                double distSqr = this.distanceToSqr(target);

                // Execute Chakra Dash blitz at medium range
                if (distSqr >= 20.0D && distSqr <= 81.0D && this.dashCooldown <= 0 && this.onGround()) {
                    performChakraDash(target);
                    this.dashCooldown = 90 + this.random.nextInt(30);
                }
            }
        }
    }

    private void performChakraDash(LivingEntity target) {
        if (this.level() instanceof ServerLevel serverLevel) {
            Vec3 dir = target.position().subtract(this.position()).normalize();
            this.setDeltaMovement(dir.x * 1.35D, 0.32D, dir.z * 1.35D);
            this.needsSync = true;
            serverLevel.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 8, 0.2, 0.1, 0.2, 0.03,
                    ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
            serverLevel.playSound(null, this.blockPosition(), NarutoSounds.LEAP.get(), SoundSource.HOSTILE, 1.0f, 1.1f);
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!this.level().isClientSide() && source.getEntity() instanceof Player killer) {
            // Award +4 bonus enemy defeats (+1 from standard LivingDeathEvent = +5 total exam progress)
            var data = killer.getData(NinjaCapabilityHandler.NINJA_DATA);
            for (int i = 0; i < 4; i++) {
                data.addEnemyDefeated();
            }
            if (killer instanceof ServerPlayer serverPlayer) {
                NarutoRegistries.NINJA_PROGRESS_TRIGGER.get().trigger(
                        serverPlayer, NinjaProgressTrigger.Action.DEFEAT_BOSS, "akatsuki_ninja");
            }
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel serverLevel, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(serverLevel, source, recentlyHit);

        this.spawnAtLocation(serverLevel, new ItemStack(NarutoItems.CHAKRA_METAL.get(), 2 + this.random.nextInt(3)));
        this.spawnAtLocation(serverLevel, new ItemStack(NarutoItems.ICHIRAKU_RAMEN.get(), 1 + this.random.nextInt(2)));
        this.spawnAtLocation(serverLevel, new ItemStack(NarutoItems.FUMA_SHURIKEN.get(), 1 + this.random.nextInt(2)));

        float roll = this.random.nextFloat();
        if (roll < 0.22f) {
            this.spawnAtLocation(serverLevel, new ItemStack(NarutoItems.SCROLL_RASENSHURIKEN.get(), 1));
        } else if (roll < 0.44f) {
            this.spawnAtLocation(serverLevel, new ItemStack(NarutoItems.SCROLL_KIRIN.get(), 1));
        } else if (roll < 0.59f) {
            this.spawnAtLocation(serverLevel, new ItemStack(NarutoItems.SCROLL_WATER_DRAGON.get(), 1));
        } else if (roll < 0.74f) {
            this.spawnAtLocation(serverLevel, new ItemStack(NarutoItems.SCROLL_STONE_SPIKES.get(), 1));
        } else if (roll < 0.92f) {
            this.spawnAtLocation(serverLevel, new ItemStack(NarutoItems.BLANK_JUTSU_SCROLL.get(), 1));
        }
        if (this.random.nextFloat() < 0.12f) {
            this.spawnAtLocation(serverLevel, new ItemStack(NarutoItems.WARRING_STATES_ARMOR.get(), 1));
        }
    }
}
