package com.sekwah.narutomod.commands;

import com.sekwah.narutomod.NarutoMod;
import com.sekwah.narutomod.clans.Clan;
import com.sekwah.narutomod.clans.NarutoClans;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for input validation helpers in {@link NarutoCommandHandlers}.
 */
public class NarutoCommandHandlersTest {

    private static final Identifier TEMP_TEST_CLAN_ID =
            Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "unit_test_clan");

    @BeforeAll
    static void bootstrapRegistries() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @AfterEach
    void cleanupTestClan() {
        NarutoClans.CLAN_MAP.remove(TEMP_TEST_CLAN_ID);
    }

    @Test
    @DisplayName("tryParseModId accepts valid lowercase identifiers and rejects invalid inputs")
    public void testTryParseModId() {
        Identifier valid = NarutoCommandHandlers.tryParseModId("uchiha");
        assertNotNull(valid);
        assertEquals(NarutoMod.MOD_ID, valid.getNamespace());
        assertEquals("uchiha", valid.getPath());

        assertNotNull(NarutoCommandHandlers.tryParseModId("eight_gates"));
        assertNotNull(NarutoCommandHandlers.tryParseModId("shadow_clone"));

        // Invalid identifiers must return null instead of throwing
        assertNull(NarutoCommandHandlers.tryParseModId(null));
        assertNull(NarutoCommandHandlers.tryParseModId(""));
        assertNull(NarutoCommandHandlers.tryParseModId("   "));
        assertNull(NarutoCommandHandlers.tryParseModId(".."));
        assertNull(NarutoCommandHandlers.tryParseModId("../uchiha"));
        assertNull(NarutoCommandHandlers.tryParseModId("foo..bar"));
        assertNull(NarutoCommandHandlers.tryParseModId("Uchiha"));
        assertNull(NarutoCommandHandlers.tryParseModId("FIREBALL"));
        assertNull(NarutoCommandHandlers.tryParseModId("Shadow_Clone"));
        assertNull(NarutoCommandHandlers.tryParseModId("uchiha clan"));
        assertNull(NarutoCommandHandlers.tryParseModId(" fireball"));
        assertNull(NarutoCommandHandlers.tryParseModId("fire:ball"));
    }

    @Test
    @DisplayName("setClan validation helper rejects null and unknown clans while accepting registered clans")
    public void testClanValidationHelper() {
        assertFalse(NarutoCommandHandlers.isValidClan(null));
        assertFalse(NarutoCommandHandlers.isValidClan(
                NarutoCommandHandlers.tryParseModId("nonexistent_clan")));
        assertFalse(NarutoCommandHandlers.isValidClan(
                Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "unknown_clan_xyz")));

        NarutoClans.CLAN_MAP.put(TEMP_TEST_CLAN_ID,
                new Clan(Component.literal("Test Clan"), Component.literal("Test Description")));
        assertTrue(NarutoCommandHandlers.isValidClan(TEMP_TEST_CLAN_ID));
    }

    @Test
    @DisplayName("lockJutsu validation helper rejects null and unregistered jutsus")
    public void testJutsuValidationHelper() {
        assertFalse(NarutoCommandHandlers.isValidJutsu(null));
        assertFalse(NarutoCommandHandlers.isValidJutsu(
                NarutoCommandHandlers.tryParseModId("unregistered_jutsu_xyz")));
        assertFalse(NarutoCommandHandlers.isValidJutsu(
                Identifier.fromNamespaceAndPath(NarutoMod.MOD_ID, "does_not_exist")));
    }
}
