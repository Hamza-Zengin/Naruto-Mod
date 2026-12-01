package com.sekwah.narutomod.entity;

import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.entity.ai.WolfPounceGoal;
import com.sekwah.narutomod.entity.mob.AkatsukiNinjaEntity;
import com.sekwah.narutomod.entity.mob.ChakraWolfEntity;
import com.sekwah.narutomod.entity.mob.ChuninChampionEntity;
import com.sekwah.narutomod.entity.mob.RogueNinjaEntity;
import com.sekwah.narutomod.entity.mob.SageTrialBossEntity;
import com.sekwah.narutomod.entity.mob.ShinobiVillagerEntity;
import com.sekwah.narutomod.entity.mob.VillageNinjaEntity;
import net.minecraft.SharedConstants;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link ChakraWolfEntity} attributes, targeting rules, and {@link WolfPounceGoal} physics/cooldown logic.
 */
public class ChakraWolfBehaviorTest {

    @BeforeAll
    static void bootstrapRegistries() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    @DisplayName("ChakraWolfEntity attributes and balance constants match specification")
    public void testAttributesAndConstants() {
        assertEquals(28.0D, ChakraWolfEntity.MAX_HEALTH, 0.0001D);
        assertEquals(5.0D, ChakraWolfEntity.ATTACK_DAMAGE, 0.0001D);
        assertEquals(0.38D, ChakraWolfEntity.MOVEMENT_SPEED, 0.0001D);
        assertEquals(24.0D, ChakraWolfEntity.FOLLOW_RANGE, 0.0001D);
        assertEquals(1.15D, ChakraWolfEntity.NIGHT_SPEED_MULTIPLIER, 0.0001D);
        assertEquals(16.0D, ChakraWolfEntity.PACK_ALERT_RANGE, 0.0001D);
        assertEquals(
                Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "night_speed_boost"),
                ChakraWolfEntity.NIGHT_SPEED_MODIFIER_ID
        );

        AttributeSupplier attrs = ChakraWolfEntity.createAttributes().build();
        assertEquals(28.0D, attrs.getBaseValue(Attributes.MAX_HEALTH), 0.0001D);
        assertEquals(5.0D, attrs.getBaseValue(Attributes.ATTACK_DAMAGE), 0.0001D);
        assertEquals(0.38D, attrs.getBaseValue(Attributes.MOVEMENT_SPEED), 0.0001D);
        assertEquals(24.0D, attrs.getBaseValue(Attributes.FOLLOW_RANGE), 0.0001D);

        assertEquals(4.0D, WolfPounceGoal.MIN_POUNCE_DIST, 0.0001D);
        assertEquals(8.0D, WolfPounceGoal.MAX_POUNCE_DIST, 0.0001D);
        assertEquals(10, WolfPounceGoal.WINDUP_TICKS);
        assertEquals(60, WolfPounceGoal.BASE_COOLDOWN_TICKS);
        assertEquals(0.75F, WolfPounceGoal.NIGHT_COOLDOWN_FACTOR, 0.0001F);
        assertEquals(3.0F, WolfPounceGoal.POUNCE_DAMAGE_BONUS, 0.0001F);
    }

    @Test
    @DisplayName("WolfPounceGoal.canPounce enforces [4.0, 8.0] distance, ground, cooldown, and alive target")
    public void testCanPounceBoundaries() {
        // Valid range [4.0, 8.0] -> distSqr in [16.0, 64.0]
        assertTrue(WolfPounceGoal.canPounce(16.0D, true, 0, true), "Exact min distance 4.0 must allow pounce");
        assertTrue(WolfPounceGoal.canPounce(36.0D, true, 0, true), "Mid distance 6.0 must allow pounce");
        assertTrue(WolfPounceGoal.canPounce(64.0D, true, 0, true), "Exact max distance 8.0 must allow pounce");
        assertTrue(WolfPounceGoal.canPounce(25.0D, true, -1, true), "Negative cooldown treated as ready");

        // Distance out of range
        assertFalse(WolfPounceGoal.canPounce(0.0D, true, 0, true), "Zero distance must not pounce");
        assertFalse(WolfPounceGoal.canPounce(9.0D, true, 0, true), "Distance 3.0 (<4) must not pounce");
        assertFalse(WolfPounceGoal.canPounce(15.999D, true, 0, true), "Just below 4.0 must not pounce");
        assertFalse(WolfPounceGoal.canPounce(64.001D, true, 0, true), "Just above 8.0 must not pounce");
        assertFalse(WolfPounceGoal.canPounce(100.0D, true, 0, true), "Distance 10.0 (>8) must not pounce");
        assertFalse(WolfPounceGoal.canPounce(Double.NaN, true, 0, true), "NaN distance must not pounce");

        // State rejections
        assertFalse(WolfPounceGoal.canPounce(36.0D, false, 0, true), "Airborne wolf must not pounce");
        assertFalse(WolfPounceGoal.canPounce(36.0D, true, 1, true), "Wolf on cooldown must not pounce");
        assertFalse(WolfPounceGoal.canPounce(36.0D, true, 60, true), "Wolf on full cooldown must not pounce");
        assertFalse(WolfPounceGoal.canPounce(36.0D, true, 0, false), "Dead target must not trigger pounce");
    }

    @Test
    @DisplayName("WolfPounceGoal.computePounceVelocity computes horizontal direction (~0.95) and vertical lift (~0.42)")
    public void testComputePounceVelocity() {
        Vec3 east = WolfPounceGoal.computePounceVelocity(new Vec3(0.0D, 64.0D, 0.0D), new Vec3(6.0D, 64.0D, 0.0D));
        assertEquals(0.95D, east.x, 0.0001D);
        assertEquals(0.42D, east.y, 0.0001D);
        assertEquals(0.0D, east.z, 0.0001D);

        Vec3 diag = WolfPounceGoal.computePounceVelocity(new Vec3(1.0D, 64.0D, 1.0D), new Vec3(4.0D, 67.0D, 5.0D));
        // (3, 4) normalized -> (0.6, 0.8) * 0.95 = (0.57, 0.76)
        assertEquals(0.57D, diag.x, 0.0001D);
        assertEquals(0.42D, diag.y, 0.0001D);
        assertEquals(0.76D, diag.z, 0.0001D);
        double horizSpeed = Math.sqrt(diag.x * diag.x + diag.z * diag.z);
        assertEquals(0.95D, horizSpeed, 0.0001D);

        // Degenerate zero horizontal distance falls back safely to vertical hop
        Vec3 sameXZ = WolfPounceGoal.computePounceVelocity(new Vec3(5.0D, 64.0D, 5.0D), new Vec3(5.0D, 66.0D, 5.0D));
        assertEquals(0.0D, sameXZ.x, 0.0001D);
        assertEquals(0.42D, sameXZ.y, 0.0001D);
        assertEquals(0.0D, sameXZ.z, 0.0001D);

        Vec3 nullSafe = WolfPounceGoal.computePounceVelocity(null, null);
        assertEquals(0.42D, nullSafe.y, 0.0001D);
    }

    @Test
    @DisplayName("WolfPounceGoal.computePounceCooldown applies -25% cooldown at night")
    public void testComputePounceCooldown() {
        assertEquals(60, WolfPounceGoal.computePounceCooldown(WolfPounceGoal.BASE_COOLDOWN_TICKS, false));
        assertEquals(45, WolfPounceGoal.computePounceCooldown(WolfPounceGoal.BASE_COOLDOWN_TICKS, true));
        assertEquals(0, WolfPounceGoal.computePounceCooldown(0, true));
        assertEquals(0, WolfPounceGoal.computePounceCooldown(-10, false));
    }

    @Test
    @DisplayName("ChakraWolfEntity protects village allies and itself while targeting Players, Summons, and Clones")
    public void testProtectedFriendlyAndTargetRules() {
        Class<?>[] protectedClasses = {
                VillageNinjaEntity.class,
                ShinobiVillagerEntity.class,
                ChuninChampionEntity.class,
                SageTrialBossEntity.class,
                AbstractVillager.class,
                Villager.class,
                WanderingTrader.class,
                AbstractGolem.class,
                IronGolem.class,
                SnowGolem.class,
                ChakraWolfEntity.class
        };

        for (Class<?> protectedClass : protectedClasses) {
            assertTrue(ChakraWolfEntity.isProtectedFriendlyClass(protectedClass),
                    protectedClass.getSimpleName() + " must be recognized as protected friendly");
            assertFalse(ChakraWolfEntity.canAttackTargetClass(protectedClass),
                    "ChakraWolf must never target " + protectedClass.getSimpleName());
        }

        Class<?>[] validTargets = {
                Player.class,
                ShinobiSummonEntity.class,
                ShadowCloneEntity.class
        };
        for (Class<?> targetClass : validTargets) {
            assertFalse(ChakraWolfEntity.isProtectedFriendlyClass(targetClass));
            assertTrue(ChakraWolfEntity.canAttackTargetClass(targetClass),
                    "ChakraWolf must be able to target " + targetClass.getSimpleName());
        }

        Class<?>[] nonTargets = {
                Animal.class,
                Cow.class,
                Pig.class,
                Chicken.class,
                RogueNinjaEntity.class,
                AkatsukiNinjaEntity.class
        };
        for (Class<?> nonTarget : nonTargets) {
            assertFalse(ChakraWolfEntity.canAttackTargetClass(nonTarget),
                    "ChakraWolf proactive target rules must not select " + nonTarget.getSimpleName());
        }

        assertFalse(ChakraWolfEntity.isProtectedFriendly(null));
        assertFalse(ChakraWolfEntity.isProtectedFriendlyClass(null));
        assertFalse(ChakraWolfEntity.canAttackTargetClass(null));
    }
}
