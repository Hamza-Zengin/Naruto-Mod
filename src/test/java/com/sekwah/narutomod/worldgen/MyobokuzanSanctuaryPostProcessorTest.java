package com.sekwah.narutomod.worldgen;

import com.sekwah.narutomod.gametest.NarutoModGameTests;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link MyobokuzanSanctuaryPostProcessor} and {@link NarutoModGameTests#isGameTestEnabled(boolean, String)}.
 */
public class MyobokuzanSanctuaryPostProcessorTest {

    @BeforeAll
    static void bootstrapRegistries() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    @DisplayName("pickArenaStoneBlock returns valid stone variants for dais and inner pad")
    public void testPickArenaStoneBlock() {
        for (int hash = -10; hash < 20; hash++) {
            BlockState outer = MyobokuzanSanctuaryPostProcessor.pickArenaStoneBlock(hash, false);
            assertTrue(
                    outer.is(Blocks.MOSSY_STONE_BRICKS)
                            || outer.is(Blocks.CRACKED_STONE_BRICKS)
                            || outer.is(Blocks.MOSSY_COBBLESTONE)
                            || outer.is(Blocks.STONE_BRICKS),
                    "Unexpected outer dais block: " + outer);

            BlockState inner = MyobokuzanSanctuaryPostProcessor.pickArenaStoneBlock(hash, true);
            assertTrue(
                    inner.is(Blocks.MOSSY_STONE_BRICKS)
                            || inner.is(Blocks.CRACKED_STONE_BRICKS)
                            || inner.is(Blocks.STONE_BRICKS),
                    "Unexpected inner pad block: " + inner);
        }
    }

    @Test
    @DisplayName("isProtectedSanctuaryBlock and isProtectedSanctuaryColumn preserve shrine hall blocks")
    public void testProtectedSanctuaryBlocksAndColumns() {
        assertTrue(MyobokuzanSanctuaryPostProcessor.isProtectedSanctuaryBlock(Blocks.TERRACOTTA.defaultBlockState()));
        assertTrue(MyobokuzanSanctuaryPostProcessor.isProtectedSanctuaryBlock(Blocks.RED_NETHER_BRICK_STAIRS.defaultBlockState()));
        assertTrue(MyobokuzanSanctuaryPostProcessor.isProtectedSanctuaryBlock(Blocks.RED_NETHER_BRICK_SLAB.defaultBlockState()));
        assertTrue(MyobokuzanSanctuaryPostProcessor.isProtectedSanctuaryBlock(Blocks.DARK_OAK_PLANKS.defaultBlockState()));
        assertTrue(MyobokuzanSanctuaryPostProcessor.isProtectedSanctuaryBlock(Blocks.CHEST.defaultBlockState()));
        assertTrue(MyobokuzanSanctuaryPostProcessor.isProtectedSanctuaryBlock(Blocks.GOLD_BLOCK.defaultBlockState()));
        assertTrue(MyobokuzanSanctuaryPostProcessor.isProtectedSanctuaryBlock(
                net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(
                        net.minecraft.resources.Identifier.withDefaultNamespace("lightning_rod")).defaultBlockState()));
        assertTrue(MyobokuzanSanctuaryPostProcessor.isProtectedSanctuaryBlock(Blocks.OAK_LOG.defaultBlockState()));
        assertTrue(MyobokuzanSanctuaryPostProcessor.isProtectedSanctuaryBlock(Blocks.LANTERN.defaultBlockState()));

        assertFalse(MyobokuzanSanctuaryPostProcessor.isProtectedSanctuaryBlock(Blocks.AIR.defaultBlockState()));
        assertFalse(MyobokuzanSanctuaryPostProcessor.isProtectedSanctuaryBlock(Blocks.STONE.defaultBlockState()));
        assertFalse(MyobokuzanSanctuaryPostProcessor.isProtectedSanctuaryBlock(Blocks.DIRT.defaultBlockState()));
        assertFalse(MyobokuzanSanctuaryPostProcessor.isProtectedSanctuaryBlock(Blocks.WATER.defaultBlockState()));

        Map<BlockPos, BlockState> blocks = new HashMap<>();
        blocks.put(new BlockPos(5, 70, 5), Blocks.CHEST.defaultBlockState());
        blocks.put(new BlockPos(6, 70, 6), Blocks.STONE.defaultBlockState());

        WorldGenLevel level = (WorldGenLevel) Proxy.newProxyInstance(
                WorldGenLevel.class.getClassLoader(),
                new Class<?>[]{WorldGenLevel.class},
                (proxy, method, args) -> {
                    if ("getBlockState".equals(method.getName())) {
                        return blocks.getOrDefault(((BlockPos) args[0]).immutable(), Blocks.AIR.defaultBlockState());
                    }
                    throw new UnsupportedOperationException("Unexpected method: " + method.getName());
                });

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        assertTrue(MyobokuzanSanctuaryPostProcessor.isProtectedSanctuaryColumn(level, cursor, 5, 5, 68, 75));
        assertFalse(MyobokuzanSanctuaryPostProcessor.isProtectedSanctuaryColumn(level, cursor, 6, 6, 68, 75));
    }

    @Test
    @DisplayName("NarutoModGameTests.isGameTestEnabled only matches narutomod in comma-separated namespaces")
    public void testGameTestNamespaceMatching() {
        assertTrue(NarutoModGameTests.isGameTestEnabled(true, ""));
        assertTrue(NarutoModGameTests.isGameTestEnabled(false, "narutomod"));
        assertTrue(NarutoModGameTests.isGameTestEnabled(false, "othermod, narutomod, thirdmod"));

        assertFalse(NarutoModGameTests.isGameTestEnabled(false, ""));
        assertFalse(NarutoModGameTests.isGameTestEnabled(false, "   "));
        assertFalse(NarutoModGameTests.isGameTestEnabled(false, null));
        assertFalse(NarutoModGameTests.isGameTestEnabled(false, "othermod"));
        assertFalse(NarutoModGameTests.isGameTestEnabled(false, "narutomod_extra,minecraft"));
    }
}
