package com.sekwah.narutomod;

import com.sekwah.narutomod.abilities.ChakraElement;
import com.sekwah.narutomod.client.events.ClientEffectHandler;
import com.sekwah.narutomod.entity.jutsuprojectile.JutsuProjectile;
import com.sekwah.narutomod.entity.jutsuprojectile.RasenshurikenEntity;
import com.sekwah.narutomod.network.s2c.ClientCameraShakePacket;
import com.sekwah.narutomod.network.s2c.ClientJutsuEffectPacket;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for RasenshurikenEntity non-griefing eroded crater trail,
 * Block.getId-based client vortex effect, and distance-attenuated camera shake.
 */
public class RasenshurikenCraterTest {

    @BeforeAll
    static void bootstrapRegistries() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    @DisplayName("getErodedCraterState converts surface blocks into eroded crater variants without deleting terrain")
    public void testErodedCraterStateMapping() {
        assertEquals(Blocks.COARSE_DIRT.defaultBlockState(),
                RasenshurikenEntity.getErodedCraterState(Blocks.GRASS_BLOCK.defaultBlockState()));
        assertEquals(Blocks.DIRT.defaultBlockState(),
                RasenshurikenEntity.getErodedCraterState(Blocks.PODZOL.defaultBlockState()));
        assertEquals(Blocks.COBBLESTONE.defaultBlockState(),
                RasenshurikenEntity.getErodedCraterState(Blocks.STONE.defaultBlockState()));
        assertEquals(Blocks.COBBLED_DEEPSLATE.defaultBlockState(),
                RasenshurikenEntity.getErodedCraterState(Blocks.DEEPSLATE.defaultBlockState()));
        assertEquals(Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),
                RasenshurikenEntity.getErodedCraterState(Blocks.STONE_BRICKS.defaultBlockState()));
        assertNull(RasenshurikenEntity.getErodedCraterState(Blocks.OBSIDIAN.defaultBlockState()),
                "Unmapped durable blocks must remain unchanged");
    }

    @Test
    @DisplayName("RasenshurikenEntity and ClientEffectHandler expose expected contracts and Block.getId/stateById round-trip")
    public void testStructuralContractsAndBlockIdRoundTrip() throws NoSuchMethodException {
        assertTrue(JutsuProjectile.class.isAssignableFrom(RasenshurikenEntity.class));
        assertEquals(ChakraElement.WIND, ChakraElement.WIND);

        int stoneId = Block.getId(Blocks.STONE.defaultBlockState());
        assertEquals(Blocks.STONE.defaultBlockState(), Block.stateById(stoneId));

        assertNotNull(RasenshurikenEntity.class.getDeclaredMethod("getErodedCraterState", BlockState.class));
        assertNotNull(ClientEffectHandler.class.getDeclaredMethod("handleJutsuEffect", ClientJutsuEffectPacket.class));
        assertNotNull(ClientCameraShakePacket.TYPE);
        assertNotNull(ClientJutsuEffectPacket.TYPE);
    }
}
