package com.sekwah.narutomod;

import com.sekwah.narutomod.capabilities.MissionDataManager;
import com.sekwah.narutomod.capabilities.MissionDefinition;
import com.sekwah.narutomod.capabilities.MissionLogic;
import com.sekwah.narutomod.capabilities.NinjaCapabilityHandler;
import com.sekwah.narutomod.capabilities.NinjaData;
import com.sekwah.narutomod.capabilities.NinjaMission;
import com.sekwah.narutomod.capabilities.NinjaRank;
import com.sekwah.narutomod.entity.ShadowCloneEntity;
import com.sekwah.narutomod.entity.jutsuprojectile.visual.AreaEffectVisualBehavior;
import com.sekwah.narutomod.entity.mob.AkatsukiNinjaEntity;
import com.sekwah.narutomod.entity.mob.ChuninChampionEntity;
import com.sekwah.narutomod.entity.mob.RogueNinjaEntity;
import com.sekwah.narutomod.entity.mob.SageTrialBossEntity;
import com.sekwah.narutomod.entity.mob.UchihaGuardianBossEntity;
import com.sekwah.narutomod.entity.mob.VillageNinjaEntity;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * P0 regression tests for Phase 3 entity, boss, summon/clone attribution,
 * Amaterasu pillar gating, and structure-spawned mob gear initialization fixes.
 */
public class P0EntityAndBossRegressionTest {

    @BeforeAll
    static void bootstrapRegistries() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    @DisplayName("AreaEffectVisualBehavior gates Amaterasu pillar damage on positive effectDamage and protects mob casters and allies")
    void testAmaterasuPillarDamageGatingAndCasterProtection() throws IOException {
        // Zero/negative/NaN damage (such as Uchiha Boss's 0.0F visual pillar) must never tick DoT damage
        assertFalse(AreaEffectVisualBehavior.shouldAmaterasuPillarDealDamage(0.0F));
        assertFalse(AreaEffectVisualBehavior.shouldAmaterasuPillarDealDamage(-5.0F));
        assertFalse(AreaEffectVisualBehavior.shouldAmaterasuPillarDealDamage(Float.NaN));

        // Player AmaterasuAbility leaves default 22.0F damage and must continue ticking DoT
        assertTrue(AreaEffectVisualBehavior.shouldAmaterasuPillarDealDamage(22.0F));
        assertTrue(AreaEffectVisualBehavior.shouldAmaterasuPillarDealDamage(0.1F));

        UUID mobBossUuid = UUID.randomUUID();
        UUID playerUuid = UUID.randomUUID();
        UUID cloneUuid = UUID.randomUUID();
        UUID enemyUuid = UUID.randomUUID();

        // Mob caster (UchihaGuardianBossEntity) is protected from its own pillar
        assertTrue(AreaEffectVisualBehavior.isAmaterasuPillarTargetProtected(
                mobBossUuid, mobBossUuid, null, false, false));
        // Summons/clones owned by the caster are protected
        assertTrue(AreaEffectVisualBehavior.isAmaterasuPillarTargetProtected(
                mobBossUuid, cloneUuid, mobBossUuid, false, false));
        // Explicitly owned/allied entities are protected even if UUIDs differ
        assertTrue(AreaEffectVisualBehavior.isAmaterasuPillarTargetProtected(
                playerUuid, cloneUuid, null, true, false));
        assertTrue(AreaEffectVisualBehavior.isAmaterasuPillarTargetProtected(
                playerUuid, cloneUuid, null, false, true));

        // Unrelated hostile targets are NOT protected
        assertFalse(AreaEffectVisualBehavior.isAmaterasuPillarTargetProtected(
                mobBossUuid, enemyUuid, null, false, false));
        assertFalse(AreaEffectVisualBehavior.isAmaterasuPillarTargetProtected(
                mobBossUuid, enemyUuid, playerUuid, false, false));
        assertFalse(AreaEffectVisualBehavior.isAmaterasuPillarTargetProtected(
                null, enemyUuid, null, false, false));

        Path behaviorPath = Paths.get("src/main/java/com/sekwah/narutomod/entity/jutsuprojectile/visual/AreaEffectVisualBehavior.java");
        String source = Files.readString(behaviorPath);
        assertTrue(source.contains("entity.getEffectDamage()"));
        assertTrue(source.contains("entity.getCasterUUID()"));
        assertTrue(source.contains("entity.isOwnedByAlly("));
        assertTrue(source.contains("serverLevel.getEntity("));
    }

    @Test
    @DisplayName("ShadowCloneEntity root owner resolution and ally checks link players, clones, and Kuchiyose summons")
    void testCloneAndSummonRootOwnerAlliance() throws IOException {
        assertNull(ShadowCloneEntity.resolveRootOwnerUUID(null));

        UUID ownerA = UUID.randomUUID();
        UUID ownerB = UUID.randomUUID();
        UUID cloneA = UUID.randomUUID();
        UUID summonA = UUID.randomUUID();
        UUID summonB = UUID.randomUUID();

        // Player <-> Clone, Player <-> Summon, and Clone <-> Summon with same owner are all allied
        assertTrue(ShadowCloneEntity.areOwnerUUIDsAllied(ownerA, cloneA, ownerA, ownerA));
        assertTrue(ShadowCloneEntity.areOwnerUUIDsAllied(ownerA, summonA, ownerA, ownerA));
        assertTrue(ShadowCloneEntity.areOwnerUUIDsAllied(cloneA, summonA, ownerA, ownerA));

        // Different owners' summons and clones are never allied
        assertFalse(ShadowCloneEntity.areOwnerUUIDsAllied(cloneA, summonB, ownerA, ownerB));
        assertFalse(ShadowCloneEntity.areOwnerUUIDsAllied(summonA, summonB, ownerA, ownerB));
        assertFalse(ShadowCloneEntity.areOwnerUUIDsAllied(ownerA, summonB, ownerA, ownerB));

        // Null root owners only ally if entity UUID is identical
        assertTrue(ShadowCloneEntity.areOwnerUUIDsAllied(summonA, summonA, null, null));
        assertFalse(ShadowCloneEntity.areOwnerUUIDsAllied(summonA, summonB, null, null));

        Path clonePath = Paths.get("src/main/java/com/sekwah/narutomod/entity/ShadowCloneEntity.java");
        String cloneSource = Files.readString(clonePath);
        assertTrue(cloneSource.contains("if (entity instanceof ShinobiSummonEntity summon)"));
        assertTrue(cloneSource.contains("summon.getOwnerUUID()"));
    }

    @Test
    @DisplayName("AkatsukiNinjaEntity, VillageNinjaEntity, and RogueNinjaEntity structure-spawn fallback helpers preserve NBT gear")
    void testStructureSpawnArchetypeAndGearFallbackHelpers() throws IOException {
        // Akatsuki random archetype selection covers all 3 archetypes
        Set<AkatsukiNinjaEntity.AkatsukiArchetype> seen = EnumSet.noneOf(AkatsukiNinjaEntity.AkatsukiArchetype.class);
        RandomSource random = RandomSource.create(42L);
        for (int i = 0; i < 40; i++) {
            seen.add(AkatsukiNinjaEntity.pickRandomArchetype(random));
        }
        assertEquals(3, seen.size(), "Random Akatsuki archetype fallback must cover all 3 archetypes");

        // Akatsuki structure-spawned (no Archetype tag, not initialized) triggers initialization; explicit tag or prior init does not
        assertTrue(AkatsukiNinjaEntity.shouldInitializeStructureArchetype(false, false));
        assertFalse(AkatsukiNinjaEntity.shouldInitializeStructureArchetype(true, false));
        assertFalse(AkatsukiNinjaEntity.shouldInitializeStructureArchetype(false, true));
        assertFalse(AkatsukiNinjaEntity.shouldInitializeStructureArchetype(true, true));

        // Gear fallback triggers ONLY when relevant equipment slots are empty so preserved NBT gear is never overwritten
        assertTrue(AkatsukiNinjaEntity.shouldEquipDefaultGear(true, true));
        assertFalse(AkatsukiNinjaEntity.shouldEquipDefaultGear(false, true));
        assertFalse(AkatsukiNinjaEntity.shouldEquipDefaultGear(true, false));
        assertFalse(AkatsukiNinjaEntity.shouldEquipDefaultGear(false, false));

        assertTrue(VillageNinjaEntity.shouldEquipDefaultGear(true, true, true));
        assertFalse(VillageNinjaEntity.shouldEquipDefaultGear(false, true, true));
        assertFalse(VillageNinjaEntity.shouldEquipDefaultGear(true, false, true));
        assertFalse(VillageNinjaEntity.shouldEquipDefaultGear(true, true, false));

        assertTrue(RogueNinjaEntity.shouldEquipDefaultGear(true, true, true));
        assertFalse(RogueNinjaEntity.shouldEquipDefaultGear(false, true, true));
        assertFalse(RogueNinjaEntity.shouldEquipDefaultGear(true, false, true));
        assertFalse(RogueNinjaEntity.shouldEquipDefaultGear(true, true, false));

        String akatsukiSource = Files.readString(Paths.get("src/main/java/com/sekwah/narutomod/entity/mob/AkatsukiNinjaEntity.java"));
        assertTrue(akatsukiSource.contains("archetypeInitialized"));
        assertTrue(akatsukiSource.contains("input.getString(\"Archetype\")"));
        assertTrue(akatsukiSource.contains("ArchetypeInitialized"));
        assertTrue(akatsukiSource.contains("this.tickCount == 1"));
        assertTrue(akatsukiSource.contains("ensureDefaultEquipment()"));

        String villageSource = Files.readString(Paths.get("src/main/java/com/sekwah/narutomod/entity/mob/VillageNinjaEntity.java"));
        assertTrue(villageSource.contains("this.tickCount == 1"));
        assertTrue(villageSource.contains("equipForVillage("));

        String rogueSource = Files.readString(Paths.get("src/main/java/com/sekwah/narutomod/entity/mob/RogueNinjaEntity.java"));
        assertTrue(rogueSource.contains("this.tickCount == 1"));
        assertTrue(rogueSource.contains("ensureDefaultEquipment("));
    }

    @Test
    @DisplayName("NinjaCapabilityHandler credits UchihaGuardianBossEntity boss stats, resolves owner kills, and prevents double DEFEAT_BOSS mission credit")
    void testBossStatAttributionAndDefeatBossDeduplication() throws IOException {
        // Bosses defeated stat includes ChuninChampion, SageTrialBoss, and UchihaGuardianBoss
        assertTrue(NinjaCapabilityHandler.isBossStatEntityClass(ChuninChampionEntity.class));
        assertTrue(NinjaCapabilityHandler.isBossStatEntityClass(SageTrialBossEntity.class));
        assertTrue(NinjaCapabilityHandler.isBossStatEntityClass(UchihaGuardianBossEntity.class));
        assertFalse(NinjaCapabilityHandler.isBossStatEntityClass(AkatsukiNinjaEntity.class));
        assertFalse(NinjaCapabilityHandler.isBossStatEntityClass(RogueNinjaEntity.class));
        assertFalse(NinjaCapabilityHandler.isBossStatEntityClass(Player.class));
        assertFalse(NinjaCapabilityHandler.isBossStatEntityClass(null));

        // DEFEAT_BOSS in LivingDeathEvent only credits Akatsuki and ChuninChampion;
        // SageTrialBoss and UchihaGuardianBoss already advance DEFEAT_BOSS in die() for all 32-block participants.
        assertTrue(NinjaCapabilityHandler.grantsDeathEventBossMissionCredit(AkatsukiNinjaEntity.class));
        assertTrue(NinjaCapabilityHandler.grantsDeathEventBossMissionCredit(ChuninChampionEntity.class));
        assertFalse(NinjaCapabilityHandler.grantsDeathEventBossMissionCredit(SageTrialBossEntity.class));
        assertFalse(NinjaCapabilityHandler.grantsDeathEventBossMissionCredit(UchihaGuardianBossEntity.class));
        assertFalse(NinjaCapabilityHandler.grantsDeathEventBossMissionCredit(RogueNinjaEntity.class));
        assertFalse(NinjaCapabilityHandler.grantsDeathEventBossMissionCredit(null));

        // Simulate a 2-boss DEFEAT_BOSS mission when UchihaGuardianBossEntity is defeated:
        // LivingDeathEvent skips DEFEAT_BOSS increment, and die() increments once -> progress == 1 (not 2)
        List<MissionDefinition> snapshot = MissionDataManager.getAll();
        MissionDefinition bossMission = new MissionDefinition(
                "test_defeat_two_bosses",
                "S-Rank",
                NinjaRank.JONIN,
                NinjaMission.TargetType.DEFEAT_BOSS,
                2,
                300,
                List.of()
        );
        MissionDataManager.applySynced(List.of(bossMission));
        try {
            NinjaData data = new NinjaData(true);
            assertTrue(MissionLogic.acceptMission(data, bossMission));

            if (NinjaCapabilityHandler.grantsDeathEventBossMissionCredit(UchihaGuardianBossEntity.class)) {
                MissionLogic.incrementMissionProgress(data, 1);
            }
            // Simulating UchihaGuardianBossEntity#die() -> SageTrialBossEntity.notifyBossDefeatMissionProgress
            MissionLogic.incrementMissionProgress(data, 1);

            assertEquals(1, data.getMissionProgress(),
                    "Defeating UchihaGuardianBossEntity once must advance a 2-boss mission by 1, not 2");
            assertEquals(NinjaMission.MissionStatus.IN_PROGRESS.name(), data.getMissionStatus());
        } finally {
            MissionDataManager.applySynced(snapshot);
        }

        String handlerSource = Files.readString(Paths.get("src/main/java/com/sekwah/narutomod/capabilities/NinjaCapabilityHandler.java"));
        assertTrue(handlerSource.contains("ShadowCloneEntity.resolveRootOwnerUUID"));
        assertTrue(handlerSource.contains("getPlayerList().getPlayer("));
        assertTrue(handlerSource.contains("UchihaGuardianBossEntity"));
    }
}
