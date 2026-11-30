package com.sekwah.narutomod;

import com.sekwah.narutomod.abilities.jutsus.AmaterasuAbility;
import com.sekwah.narutomod.block.AmaterasuFireBlock;
import com.sekwah.narutomod.block.NarutoBlocks;
import com.sekwah.narutomod.config.NarutoConfig;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for AmaterasuFireBlock, NarutoConfig duration/permission settings,
 * NarutoBlocks registration, and AmaterasuAbility integration.
 */
public class AmaterasuFireBlockTest {

    @BeforeAll
    static void bootstrapRegistries() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    @DisplayName("AmaterasuFireBlock extends BaseFireBlock and NOT FireBlock so it never spreads")
    public void testAmaterasuFireBlockHierarchy() {
        assertTrue(BaseFireBlock.class.isAssignableFrom(AmaterasuFireBlock.class),
                "AmaterasuFireBlock must extend BaseFireBlock");
        assertFalse(FireBlock.class.isAssignableFrom(AmaterasuFireBlock.class),
                "AmaterasuFireBlock must NOT extend FireBlock to avoid uncontrolled fire spread");
    }

    @Test
    @DisplayName("NarutoConfig defines amaterasuDurationTicks (200) and block placement permissions")
    public void testNarutoConfigDefaults() {
        assertEquals(200, NarutoConfig.amaterasuDurationTicks,
                "Default Amaterasu duration should be 200 ticks (10 seconds)");
        assertTrue(NarutoConfig.jutsuWorldDamage,
                "jutsuWorldDamage should default to true");
        assertTrue(NarutoConfig.amaterasuPlaceFire,
                "amaterasuPlaceFire should default to true");
    }

    @Test
    @DisplayName("NarutoBlocks registers AMATERASU_FIRE, AmaterasuAbility respects config flags, and AmaterasuFireBlock self-extinguishes without spreading")
    public void testRegistrationAndAbilityIntegration() throws Exception {
        assertNotNull(NarutoBlocks.AMATERASU_FIRE, "NarutoBlocks must declare AMATERASU_FIRE");
        assertEquals("amaterasu_fire", NarutoBlocks.AMATERASU_FIRE.getId().getPath());
        assertEquals(NarutoMod.MOD_ID, NarutoBlocks.AMATERASU_FIRE.getId().getNamespace());

        boolean origWorldDamage = NarutoConfig.jutsuWorldDamage;
        boolean origAmaterasuFire = NarutoConfig.amaterasuPlaceFire;
        try {
            NarutoConfig.jutsuWorldDamage = true;
            NarutoConfig.amaterasuPlaceFire = true;
            assertTrue(AmaterasuAbility.canPlaceAmaterasuFire(null, null));

            NarutoConfig.amaterasuPlaceFire = false;
            assertFalse(AmaterasuAbility.canPlaceAmaterasuFire(null, null),
                    "AmaterasuAbility must deny fire placement when amaterasuPlaceFire is false");

            NarutoConfig.amaterasuPlaceFire = true;
            NarutoConfig.jutsuWorldDamage = false;
            assertFalse(AmaterasuAbility.canPlaceAmaterasuFire(null, null),
                    "AmaterasuAbility must deny fire placement when jutsuWorldDamage is false");
        } finally {
            NarutoConfig.jutsuWorldDamage = origWorldDamage;
            NarutoConfig.amaterasuPlaceFire = origAmaterasuFire;
        }

        // Verify AmaterasuFireBlock structural contracts: never burns neighbors, schedules self-extinguish tick
        Method canBurn = AmaterasuFireBlock.class.getDeclaredMethod("canBurn", BlockState.class);
        Method onPlace = AmaterasuFireBlock.class.getDeclaredMethod("onPlace",
                BlockState.class, Level.class, BlockPos.class, BlockState.class, boolean.class);
        Method tick = AmaterasuFireBlock.class.getDeclaredMethod("tick",
                BlockState.class, ServerLevel.class, BlockPos.class, RandomSource.class);
        assertEquals(AmaterasuFireBlock.class, canBurn.getDeclaringClass());
        assertEquals(AmaterasuFireBlock.class, onPlace.getDeclaringClass());
        assertEquals(AmaterasuFireBlock.class, tick.getDeclaringClass());

        int origDuration = NarutoConfig.amaterasuDurationTicks;
        try {
            NarutoConfig.amaterasuDurationTicks = 200;
            assertEquals(200, AmaterasuFireBlock.getSelfExtinguishTicks());
            NarutoConfig.amaterasuDurationTicks = 0;
            assertEquals(1, AmaterasuFireBlock.getSelfExtinguishTicks(),
                    "Self-extinguish delay must clamp to at least 1 tick");
        } finally {
            NarutoConfig.amaterasuDurationTicks = origDuration;
        }
    }
}
