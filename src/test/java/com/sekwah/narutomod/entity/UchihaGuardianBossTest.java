package com.sekwah.narutomod.entity;

import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.abilities.jutsus.SharinganAbility;
import com.sekwah.narutomod.client.renderer.NarutoRenderEvents;
import com.sekwah.narutomod.client.renderer.entity.UchihaGuardianBossRenderer;
import com.sekwah.narutomod.entity.ai.NinjaJutsuProfile;
import com.sekwah.narutomod.entity.mob.AkatsukiNinjaEntity;
import com.sekwah.narutomod.entity.mob.ChuninChampionEntity;
import com.sekwah.narutomod.entity.mob.RogueNinjaEntity;
import com.sekwah.narutomod.entity.mob.SageTrialBossEntity;
import com.sekwah.narutomod.entity.mob.ShinobiVillagerEntity;
import com.sekwah.narutomod.entity.mob.UchihaGuardianBossEntity;
import com.sekwah.narutomod.entity.mob.VillageNinjaEntity;
import com.sekwah.narutomod.worldgen.UchihaShrinePostProcessor;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.phys.AABB;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Behavioral unit tests for {@link UchihaGuardianBossEntity},
 * {@link UchihaGuardianBossRenderer}, and {@link UchihaShrinePostProcessor}.
 */
public class UchihaGuardianBossTest {

    @BeforeAll
    static void bootstrapRegistries() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    @DisplayName("UchihaGuardianBossEntity attributes, profile, duel gating, and phase transitions behave deterministically")
    public void testAttributesProfileDuelGatingAndPhaseTransitions() {
        assertEquals(Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "sharingan"), UchihaGuardianBossEntity.SHARINGAN_ID);
        assertEquals(32.0D, UchihaGuardianBossEntity.BOSS_PARTICIPATION_RADIUS, 0.0001D);
        assertEquals(150, UchihaGuardianBossEntity.SHARINGAN_MASTERY_BONUS);

        AttributeSupplier attrs = UchihaGuardianBossEntity.createAttributes().build();
        assertEquals(260.0D, attrs.getBaseValue(Attributes.MAX_HEALTH), 0.0001D);
        assertEquals(0.36D, attrs.getBaseValue(Attributes.MOVEMENT_SPEED), 0.0001D);
        assertEquals(9.0D, attrs.getBaseValue(Attributes.ATTACK_DAMAGE), 0.0001D);
        assertEquals(0.45D, attrs.getBaseValue(Attributes.KNOCKBACK_RESISTANCE), 0.0001D);
        assertEquals(38.0D, attrs.getBaseValue(Attributes.FOLLOW_RANGE), 0.0001D);

        NinjaJutsuProfile profile = UchihaGuardianBossEntity.createUchihaBossProfile();
        assertTrue(profile.isFireballEnabled());
        assertTrue(profile.isKawarimiEnabled());
        assertEquals(32, profile.getGlobalCooldownTicks());
        assertEquals(7, profile.getHandSealWindupTicks());

        // Phase 2 triggers at <= 50% HP only once
        assertFalse(UchihaGuardianBossEntity.shouldTriggerPhaseTwo(260.0F, 260.0F, false));
        assertFalse(UchihaGuardianBossEntity.shouldTriggerPhaseTwo(130.01F, 260.0F, false));
        assertTrue(UchihaGuardianBossEntity.shouldTriggerPhaseTwo(130.0F, 260.0F, false));
        assertTrue(UchihaGuardianBossEntity.shouldTriggerPhaseTwo(65.0F, 260.0F, false));
        assertFalse(UchihaGuardianBossEntity.shouldTriggerPhaseTwo(65.0F, 260.0F, true));
        assertFalse(UchihaGuardianBossEntity.shouldTriggerPhaseTwo(0.0F, 0.0F, false));

        // Protected friendlies & duel gating
        assertTrue(UchihaGuardianBossEntity.isProtectedFriendlyClass(VillageNinjaEntity.class));
        assertTrue(UchihaGuardianBossEntity.isProtectedFriendlyClass(ShinobiVillagerEntity.class));
        assertTrue(UchihaGuardianBossEntity.isProtectedFriendlyClass(ChuninChampionEntity.class));
        assertTrue(UchihaGuardianBossEntity.isProtectedFriendlyClass(SageTrialBossEntity.class));
        assertTrue(UchihaGuardianBossEntity.isProtectedFriendlyClass(UchihaGuardianBossEntity.class));
        assertFalse(UchihaGuardianBossEntity.canAttackTargetClass(VillageNinjaEntity.class, true));
        assertFalse(UchihaGuardianBossEntity.canAttackTargetClass(Player.class, false));
        assertTrue(UchihaGuardianBossEntity.canAttackTargetClass(Player.class, true));
        assertFalse(UchihaGuardianBossEntity.canAttackTargetClass(ShadowCloneEntity.class, false));
        assertTrue(UchihaGuardianBossEntity.canAttackTargetClass(ShadowCloneEntity.class, true));
        assertTrue(UchihaGuardianBossEntity.canAttackTargetClass(RogueNinjaEntity.class, false));
        assertTrue(UchihaGuardianBossEntity.canAttackTargetClass(AkatsukiNinjaEntity.class, false));
        assertFalse(UchihaGuardianBossEntity.isValidHostileTarget(null));
        assertFalse(UchihaGuardianBossEntity.shouldClearTargetOutsideDuel(null, false));
    }

    @Test
    @DisplayName("Susanoo damage reduction scales across inactive, Phase 1 Ribcage (25%), and Phase 2 Armored (40%)")
    public void testSusanooDamageReductionAndSharinganMasteryBonus() {
        assertEquals(0.0F, UchihaGuardianBossEntity.applySusanooDamageReduction(0.0F, true, true), 0.0001F);
        assertEquals(0.0F, UchihaGuardianBossEntity.applySusanooDamageReduction(-5.0F, true, false), 0.0001F);
        assertEquals(100.0F, UchihaGuardianBossEntity.applySusanooDamageReduction(100.0F, false, false), 0.0001F);
        assertEquals(75.0F, UchihaGuardianBossEntity.applySusanooDamageReduction(100.0F, true, false), 0.0001F);
        assertEquals(60.0F, UchihaGuardianBossEntity.applySusanooDamageReduction(100.0F, true, true), 0.0001F);

        Identifier uchihaClan = Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "uchiha");
        Identifier hyugaClan = Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "hyuga");

        assertEquals(150, UchihaGuardianBossEntity.computeSharinganMasteryBonus(uchihaClan, false));
        assertEquals(150, UchihaGuardianBossEntity.computeSharinganMasteryBonus(hyugaClan, true));
        assertEquals(150, UchihaGuardianBossEntity.computeSharinganMasteryBonus(null, true));
        assertEquals(0, UchihaGuardianBossEntity.computeSharinganMasteryBonus(hyugaClan, false));
        assertEquals(0, UchihaGuardianBossEntity.computeSharinganMasteryBonus(null, false));
    }

    @Test
    @DisplayName("UchihaGuardianBossRenderer render data reflects Mangekyo Sharingan, Ribcage, and Armored Susanoo")
    public void testBossRenderStateData() {
        Identifier expectedEye = SharinganAbility.SharinganStage.MANGEKYOU.getTexture();

        NarutoRenderEvents.NinjaRenderStateData idle = UchihaGuardianBossRenderer.createBossRenderStateData(false, false);
        assertTrue(idle.hasSharingan());
        assertEquals(expectedEye, idle.eyeTexture());
        assertFalse(idle.hasSusanooRibcage());
        assertFalse(idle.hasArmoredSusanoo());

        NarutoRenderEvents.NinjaRenderStateData phaseOne = UchihaGuardianBossRenderer.createBossRenderStateData(true, false);
        assertTrue(phaseOne.hasSharingan());
        assertEquals(expectedEye, phaseOne.eyeTexture());
        assertTrue(phaseOne.hasSusanooRibcage());
        assertFalse(phaseOne.hasArmoredSusanoo());

        NarutoRenderEvents.NinjaRenderStateData phaseTwo = UchihaGuardianBossRenderer.createBossRenderStateData(true, true);
        assertTrue(phaseTwo.hasSharingan());
        assertEquals(expectedEye, phaseTwo.eyeTexture());
        assertFalse(phaseTwo.hasSusanooRibcage());
        assertTrue(phaseTwo.hasArmoredSusanoo());
    }

    @Test
    @DisplayName("UchihaShrinePostProcessor matches uchiha_shrine pieces and prevents duplicate boss spawns")
    public void testShrinePostProcessorPieceMatchingAndDedup() {
        assertFalse(UchihaShrinePostProcessor.isShrinePiece(null));

        StructurePoolElement shrineElement = StructurePoolElement
                .single("narutomod:uchiha_shrine")
                .apply(StructureTemplatePool.Projection.RIGID);
        StructurePoolElement courtyardElement = StructurePoolElement
                .single("narutomod:uchiha_courtyard")
                .apply(StructureTemplatePool.Projection.RIGID);
        StructurePoolElement emptyElement = StructurePoolElement
                .empty()
                .apply(StructureTemplatePool.Projection.RIGID);

        BoundingBox box = new BoundingBox(0, 64, 0, 36, 91, 36);
        PoolElementStructurePiece shrinePiece = new PoolElementStructurePiece(
                null, shrineElement, BlockPos.ZERO, 0, Rotation.NONE, box, LiquidSettings.APPLY_WATERLOGGING);
        PoolElementStructurePiece courtyardPiece = new PoolElementStructurePiece(
                null, courtyardElement, BlockPos.ZERO, 0, Rotation.NONE, box, LiquidSettings.APPLY_WATERLOGGING);
        PoolElementStructurePiece emptyPiece = new PoolElementStructurePiece(
                null, emptyElement, BlockPos.ZERO, 0, Rotation.NONE, box, LiquidSettings.APPLY_WATERLOGGING);

        assertTrue(UchihaShrinePostProcessor.isShrinePiece(shrinePiece));
        assertFalse(UchihaShrinePostProcessor.isShrinePiece(courtyardPiece));
        assertFalse(UchihaShrinePostProcessor.isShrinePiece(emptyPiece));

        AtomicReference<AABB> capturedBox = new AtomicReference<>();
        AtomicBoolean getLevelCalled = new AtomicBoolean(false);
        AtomicBoolean bossPresent = new AtomicBoolean(true);

        WorldGenLevel level = (WorldGenLevel) Proxy.newProxyInstance(
                WorldGenLevel.class.getClassLoader(),
                new Class<?>[]{WorldGenLevel.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getMinY" -> {
                            return -64;
                        }
                        case "getMaxY" -> {
                            return 320;
                        }
                        case "getBlockState" -> {
                            BlockPos p = (BlockPos) args[0];
                            return p.getY() <= 69 ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.AIR.defaultBlockState();
                        }
                        case "getEntitiesOfClass" -> {
                            capturedBox.set((AABB) args[1]);
                            return bossPresent.get() ? List.<Object>of(new Object()) : Collections.emptyList();
                        }
                        case "getLevel" -> {
                            getLevelCalled.set(true);
                            throw new AssertionError("getLevel() must not be called when an existing boss is present");
                        }
                        default -> throw new UnsupportedOperationException("Unexpected method: " + method.getName());
                    }
                });

        BoundingBox chunkBox = new BoundingBox(16, 60, 16, 31, 95, 31);
        UchihaShrinePostProcessor.maybeSpawnUchihaBoss(level, box, chunkBox);
        assertFalse(getLevelCalled.get());
        assertNotNull(capturedBox.get());
        assertEquals(18 - 24.0D, capturedBox.get().minX, 0.001D);
        assertEquals(18 + 1 + 24.0D, capturedBox.get().maxX, 0.001D);

        // Outside chunkBox exits immediately before checking entities or getLevel
        capturedBox.set(null);
        BoundingBox outsideChunk = new BoundingBox(0, 60, 0, 15, 95, 15);
        UchihaShrinePostProcessor.maybeSpawnUchihaBoss(level, box, outsideChunk);
        assertNull(capturedBox.get());
        assertFalse(getLevelCalled.get());
    }
}
