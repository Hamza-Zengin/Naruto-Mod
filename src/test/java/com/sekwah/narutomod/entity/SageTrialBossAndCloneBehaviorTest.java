package com.sekwah.narutomod.entity;

import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.capabilities.NinjaData;
import com.sekwah.narutomod.capabilities.toggleabilitydata.ToggleAbilityData;
import com.sekwah.narutomod.entity.ai.NinjaJutsuProfile;
import com.sekwah.narutomod.entity.mob.AkatsukiNinjaEntity;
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
import net.minecraft.world.entity.player.Player;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Behavioral unit tests for {@link SageTrialBossEntity} profile/phase transitions/constants
 * and {@link ShadowCloneEntity} ally/root-owner resolution &amp; active-ability syncing.
 */
public class SageTrialBossAndCloneBehaviorTest {

    @BeforeAll
    static void bootstrapRegistries() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    @DisplayName("SageTrialBossEntity profile, constants, and Phase 2 threshold behave deterministically")
    public void testSageTrialBossProfilePhaseAndConstants() {
        assertEquals(Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "sage_mode"), SageTrialBossEntity.SAGE_MODE_ID);
        assertEquals(32.0D, SageTrialBossEntity.BOSS_PARTICIPATION_RADIUS, 0.0001D);

        NinjaJutsuProfile profile = SageTrialBossEntity.createSageTrialProfile();
        assertEquals(7.0D, profile.getMinRangedDistance(), 0.0001D);
        assertEquals(24.0D, profile.getMaxRangedDistance(), 0.0001D);
        assertEquals(6.5D, profile.getCloseThreatDistance(), 0.0001D);
        assertEquals(0.35F, profile.getCriticalHealthRatio(), 0.0001F);
        assertEquals(36, profile.getGlobalCooldownTicks());
        assertEquals(8, profile.getHandSealWindupTicks());
        assertTrue(profile.isWaterBulletEnabled());
        assertTrue(profile.isVacuumSpheresEnabled());
        assertTrue(profile.isKawarimiEnabled());

        AttributeSupplier attrs = SageTrialBossEntity.createAttributes().build();
        assertEquals(180.0D, attrs.getBaseValue(Attributes.MAX_HEALTH), 0.0001D);
        assertEquals(38.0D, attrs.getBaseValue(Attributes.FOLLOW_RANGE), 0.0001D);

        // Phase 2 triggers at <= 50% HP only once
        assertFalse(SageTrialBossEntity.shouldTriggerPhaseTwo(180.0F, 180.0F, false));
        assertFalse(SageTrialBossEntity.shouldTriggerPhaseTwo(90.01F, 180.0F, false));
        assertTrue(SageTrialBossEntity.shouldTriggerPhaseTwo(90.0F, 180.0F, false));
        assertTrue(SageTrialBossEntity.shouldTriggerPhaseTwo(45.0F, 180.0F, false));
        assertFalse(SageTrialBossEntity.shouldTriggerPhaseTwo(45.0F, 180.0F, true));
        assertFalse(SageTrialBossEntity.shouldTriggerPhaseTwo(0.0F, 0.0F, false));

        // Protected friendlies & duel gating
        assertTrue(SageTrialBossEntity.isProtectedFriendlyClass(VillageNinjaEntity.class));
        assertTrue(SageTrialBossEntity.isProtectedFriendlyClass(ShinobiVillagerEntity.class));
        assertTrue(SageTrialBossEntity.isProtectedFriendlyClass(ChuninChampionEntity.class));
        assertTrue(SageTrialBossEntity.isProtectedFriendlyClass(SageTrialBossEntity.class));
        assertFalse(SageTrialBossEntity.canAttackTargetClass(VillageNinjaEntity.class, true));
        assertFalse(SageTrialBossEntity.canAttackTargetClass(Player.class, false));
        assertTrue(SageTrialBossEntity.canAttackTargetClass(Player.class, true));
        assertFalse(SageTrialBossEntity.canAttackTargetClass(ShadowCloneEntity.class, false));
        assertTrue(SageTrialBossEntity.canAttackTargetClass(ShadowCloneEntity.class, true));
        assertTrue(SageTrialBossEntity.canAttackTargetClass(RogueNinjaEntity.class, false));
        assertTrue(SageTrialBossEntity.canAttackTargetClass(AkatsukiNinjaEntity.class, false));
        assertFalse(SageTrialBossEntity.isValidHostileTarget(null));
        assertFalse(SageTrialBossEntity.shouldClearTargetOutsideDuel(null, false));
        assertFalse(SageTrialBossEntity.shouldClearTargetOutsideDuel(null, true));

        // Mission hook null-safety
        assertDoesNotThrow(() -> SageTrialBossEntity.notifyBossDefeatMissionProgress(null, new NinjaData(true)));
    }

    @Test
    @DisplayName("ShadowCloneEntity resolves allies, root owners, command modes, and active abilities cleanly")
    public void testShadowCloneAllyResolutionAndActiveAbilities() {
        assertEquals(0, ShadowCloneEntity.MODE_FOLLOW);
        assertEquals(1, ShadowCloneEntity.MODE_PATROL);
        assertEquals(2, ShadowCloneEntity.MODE_HOLD);

        AttributeSupplier cloneAttrs = ShadowCloneEntity.createAttributes().build();
        assertEquals(4.0D, cloneAttrs.getBaseValue(Attributes.MAX_HEALTH), 0.0001D);
        assertEquals(0.32D, cloneAttrs.getBaseValue(Attributes.MOVEMENT_SPEED), 0.0001D);
        assertEquals(5.0D, cloneAttrs.getBaseValue(Attributes.ATTACK_DAMAGE), 0.0001D);
        assertEquals(24.0D, cloneAttrs.getBaseValue(Attributes.FOLLOW_RANGE), 0.0001D);

        assertNull(ShadowCloneEntity.resolveRootOwnerUUID(null));
        assertFalse(ShadowCloneEntity.areAllies(null, null));

        UUID playerA = UUID.randomUUID();
        UUID playerB = UUID.randomUUID();
        UUID cloneA1 = UUID.randomUUID();
        UUID cloneA2 = UUID.randomUUID();
        UUID cloneB1 = UUID.randomUUID();

        // Same entity UUID is allied even without owner
        assertTrue(ShadowCloneEntity.areOwnerUUIDsAllied(cloneA1, cloneA1, null, null));
        // Same root owner UUID links owner <-> clone and clone <-> clone
        assertTrue(ShadowCloneEntity.areOwnerUUIDsAllied(playerA, cloneA1, playerA, playerA));
        assertTrue(ShadowCloneEntity.areOwnerUUIDsAllied(cloneA1, cloneA2, playerA, playerA));
        // Different root owners are never allied
        assertFalse(ShadowCloneEntity.areOwnerUUIDsAllied(cloneA1, cloneB1, playerA, playerB));
        assertFalse(ShadowCloneEntity.areOwnerUUIDsAllied(cloneA1, playerB, playerA, playerB));
        // Unknown root owners with distinct entity UUIDs are not allied
        assertFalse(ShadowCloneEntity.areOwnerUUIDsAllied(cloneA1, cloneB1, null, null));

        // Active ability syncing set
        assertTrue(ShadowCloneEntity.collectActiveAbilityIds(null).isEmpty());
        NinjaData data = new NinjaData(true);
        assertTrue(ShadowCloneEntity.collectActiveAbilityIds(data).isEmpty());

        data.setSharinganActive(true);
        data.setByakuganActive(true);
        data.setEightGatesActive(true);
        data.setEighthGateActive(true);
        data.setWaterWalkActive(true);
        ToggleAbilityData toggleData = data.getToggleAbilityData();
        Identifier susanooId = Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "susanoo_ribcage");
        toggleData.getAbilitiesHashSet().add(susanooId);

        Set<String> activeIds = ShadowCloneEntity.collectActiveAbilityIds(data);
        assertTrue(activeIds.contains(NarutoMod.MOD_ID + ":sharingan"));
        assertTrue(activeIds.contains(NarutoMod.MOD_ID + ":byakugan"));
        assertTrue(activeIds.contains(NarutoMod.MOD_ID + ":eight_gates"));
        assertTrue(activeIds.contains(NarutoMod.MOD_ID + ":eight_gates_death"));
        assertTrue(activeIds.contains(NarutoMod.MOD_ID + ":water_walk"));
        assertTrue(activeIds.contains(susanooId.toString()));
    }
}
