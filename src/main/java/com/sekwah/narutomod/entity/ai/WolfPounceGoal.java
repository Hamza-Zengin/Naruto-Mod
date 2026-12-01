package com.sekwah.narutomod.entity.ai;

import com.sekwah.narutomod.entity.mob.ChakraWolfEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariants;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;

/**
 * Custom pounce AI goal for {@link ChakraWolfEntity}.
 * Telegraphs with a brief windup and growl, leaps toward the target, and applies bonus damage plus brief Slowness on contact.
 */
public class WolfPounceGoal extends Goal {

    // Balance constants
    public static final double MIN_POUNCE_DIST = 4.0D;
    public static final double MAX_POUNCE_DIST = 8.0D;
    public static final int WINDUP_TICKS = 10;
    public static final int BASE_COOLDOWN_TICKS = 60;
    public static final float NIGHT_COOLDOWN_FACTOR = 0.75F;
    public static final float POUNCE_DAMAGE_BONUS = 3.0F;
    public static final int SLOWNESS_DURATION_TICKS = 30;
    public static final int SLOWNESS_AMPLIFIER = 1;
    public static final double POUNCE_HORIZONTAL_SPEED = 0.95D;
    public static final double POUNCE_VERTICAL_SPEED = 0.42D;
    public static final double IMPACT_HITBOX_INFLATE = 0.6D;
    private static final int MAX_AIR_TICKS = 30;

    private final ChakraWolfEntity wolf;
    @Nullable
    private LivingEntity target;
    private int windupTicks;
    private int airTicks;
    private boolean pounced;
    private boolean impactApplied;
    private boolean landed;

    public WolfPounceGoal(ChakraWolfEntity wolf) {
        this.wolf = wolf;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
    }

    public static boolean canPounce(double distSqr, boolean onGround, int cooldown, boolean targetAlive) {
        if (!targetAlive || !onGround || cooldown > 0 || Double.isNaN(distSqr)) {
            return false;
        }
        double minSq = MIN_POUNCE_DIST * MIN_POUNCE_DIST;
        double maxSq = MAX_POUNCE_DIST * MAX_POUNCE_DIST;
        return distSqr >= minSq && distSqr <= maxSq;
    }

    public static Vec3 computePounceVelocity(@Nullable Vec3 from, @Nullable Vec3 to) {
        if (from == null || to == null) {
            return new Vec3(0.0D, POUNCE_VERTICAL_SPEED, 0.0D);
        }
        double dx = to.x - from.x;
        double dz = to.z - from.z;
        double horizLenSqr = dx * dx + dz * dz;
        if (horizLenSqr <= 1.0E-6D) {
            return new Vec3(0.0D, POUNCE_VERTICAL_SPEED, 0.0D);
        }
        double horizLen = Math.sqrt(horizLenSqr);
        return new Vec3(
                (dx / horizLen) * POUNCE_HORIZONTAL_SPEED,
                POUNCE_VERTICAL_SPEED,
                (dz / horizLen) * POUNCE_HORIZONTAL_SPEED
        );
    }

    public static int computePounceCooldown(int baseCooldown, boolean isNight) {
        if (baseCooldown <= 0) {
            return 0;
        }
        if (isNight) {
            return Math.max(1, Math.round(baseCooldown * NIGHT_COOLDOWN_FACTOR));
        }
        return baseCooldown;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public boolean canUse() {
        LivingEntity currentTarget = this.wolf.getTarget();
        if (currentTarget == null || !this.wolf.canAttack(currentTarget)) {
            return false;
        }
        double distSqr = this.wolf.distanceToSqr(currentTarget);
        if (!canPounce(distSqr, this.wolf.onGround(), this.wolf.getPounceCooldown(), currentTarget.isAlive())) {
            return false;
        }
        return this.wolf.getSensing().hasLineOfSight(currentTarget);
    }

    @Override
    public boolean canContinueToUse() {
        if (this.target == null || !this.target.isAlive() || !this.wolf.canAttack(this.target)) {
            return false;
        }
        if (!this.pounced) {
            return this.windupTicks >= 0;
        }
        if (this.impactApplied || this.landed) {
            return false;
        }
        return this.airTicks < MAX_AIR_TICKS;
    }

    @Override
    public void start() {
        this.target = this.wolf.getTarget();
        this.windupTicks = WINDUP_TICKS;
        this.airTicks = 0;
        this.pounced = false;
        this.impactApplied = false;
        this.landed = false;

        this.wolf.setPounceWindingUp(true);
        this.wolf.getNavigation().stop();

        if (this.wolf.level() instanceof ServerLevel serverLevel) {
            SoundEvent growl = SoundEvents.WOLF_SOUNDS.get(WolfSoundVariants.SoundSet.ANGRY)
                    .adultSounds().growlSound().value();
            serverLevel.playSound(null, this.wolf.blockPosition(), growl,
                    this.wolf.getSoundSource(), 1.1F, 0.85F);
        }
    }

    @Override
    public void tick() {
        if (this.target == null) {
            return;
        }

        this.wolf.getLookControl().setLookAt(this.target, 30.0F, 30.0F);

        if (!this.pounced) {
            this.wolf.getNavigation().stop();
            if (this.windupTicks > 0) {
                this.windupTicks--;
                return;
            }

            this.wolf.setPounceWindingUp(false);
            Vec3 velocity = computePounceVelocity(this.wolf.position(), this.target.position());
            this.wolf.setDeltaMovement(velocity);
            this.wolf.needsSync = true;
            this.pounced = true;
            this.airTicks = 0;
            return;
        }

        this.airTicks++;
        if (!this.impactApplied) {
            this.tryApplyPounceImpact();
        }
        if (this.airTicks > 1 && this.wolf.onGround()) {
            this.landed = true;
        }
    }

    private void tryApplyPounceImpact() {
        if (!(this.wolf.level() instanceof ServerLevel serverLevel)
                || this.target == null
                || !this.target.isAlive()
                || !this.wolf.canAttack(this.target)) {
            return;
        }
        if (!this.wolf.getBoundingBox().inflate(IMPACT_HITBOX_INFLATE).intersects(this.target.getBoundingBox())) {
            return;
        }

        this.impactApplied = true;
        float damage = (float) this.wolf.getAttributeValue(Attributes.ATTACK_DAMAGE) + POUNCE_DAMAGE_BONUS;
        boolean hurt = this.target.hurtServer(serverLevel, serverLevel.damageSources().mobAttack(this.wolf), damage);
        if (hurt) {
            this.target.addEffect(new MobEffectInstance(
                    MobEffects.SLOWNESS, SLOWNESS_DURATION_TICKS, SLOWNESS_AMPLIFIER));
            this.wolf.setLastHurtMob(this.target);

            SoundEvent wolfHurt = SoundEvents.WOLF_SOUNDS.get(WolfSoundVariants.SoundSet.ANGRY)
                    .adultSounds().hurtSound().value();
            serverLevel.playSound(null, this.wolf.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG,
                    this.wolf.getSoundSource(), 1.0F, 0.9F);
            serverLevel.playSound(null, this.wolf.blockPosition(), wolfHurt,
                    this.wolf.getSoundSource(), 0.75F, 0.75F);
        }
    }

    @Override
    public void stop() {
        this.wolf.setPounceWindingUp(false);
        boolean isNight = this.wolf.level().isDarkOutside();
        this.wolf.setPounceCooldown(computePounceCooldown(BASE_COOLDOWN_TICKS, isNight));
        this.target = null;
        this.windupTicks = 0;
        this.airTicks = 0;
        this.pounced = false;
        this.impactApplied = false;
        this.landed = false;
    }
}
