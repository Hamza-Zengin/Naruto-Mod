package com.sekwah.narutomod;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sekwah.narutomod.entity.SummoningContract;
import com.sekwah.narutomod.entity.mob.AkatsukiNinjaEntity;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class SummoningAndArchetypesTest {

    private static final Path MISSIONS_DIR = Path.of("src/main/resources/data/narutomod/missions");
    private static final Path STRUCTURE_SET_DIR = Path.of("src/main/resources/data/narutomod/worldgen/structure_set");

    @Test
    void allFourSummoningContractsHaveValidIdsAndMultipliers() {
        SummoningContract[] contracts = SummoningContract.values();
        assertEquals(4, contracts.length, "Expected 4 summoning contracts");

        for (SummoningContract c : contracts) {
            assertNotNull(c.getId());
            assertFalse(c.getId().isBlank());
            assertEquals(c, SummoningContract.fromId(c.getId()));
            assertTrue(c.getHealthMultiplier() > 0.0D);
            assertTrue(c.getSpeedMultiplier() > 0.0D);
            assertTrue(c.getAttackDamageMultiplier() > 0.0D);
        }
        assertEquals(SummoningContract.NINKEN, SummoningContract.fromId("unknown_contract"));
        assertEquals(SummoningContract.NINKEN, SummoningContract.fromId(null));
    }

    @Test
    void allThreeAkatsukiArchetypesExist() {
        AkatsukiNinjaEntity.AkatsukiArchetype[] archetypes = AkatsukiNinjaEntity.AkatsukiArchetype.values();
        assertEquals(3, archetypes.length, "Expected 3 Akatsuki archetypes");
        assertNotNull(AkatsukiNinjaEntity.AkatsukiArchetype.FLAME_ILLUSION);
        assertNotNull(AkatsukiNinjaEntity.AkatsukiArchetype.TIDE_SHARK);
        assertNotNull(AkatsukiNinjaEntity.AkatsukiArchetype.CLAY_TEMPEST);
    }

    @Test
    void all15MissionJsonsExistAndAreValid() throws IOException {
        assertTrue(Files.isDirectory(MISSIONS_DIR), "Missions data directory must exist");
        List<Path> missionFiles;
        try (Stream<Path> stream = Files.list(MISSIONS_DIR)) {
            missionFiles = stream.filter(p -> p.toString().endsWith(".json")).toList();
        }
        assertEquals(15, missionFiles.size(), "Expected 15 mission JSON definitions");

        for (Path file : missionFiles) {
            JsonObject obj = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            assertTrue(obj.has("rank_label"), "Mission JSON missing rank_label: " + file.getFileName());
            assertTrue(obj.has("required_rank"), "Mission JSON missing required_rank: " + file.getFileName());
            assertTrue(obj.has("target_type"), "Mission JSON missing target_type: " + file.getFileName());
            assertTrue(obj.has("target_count"), "Mission JSON missing target_count: " + file.getFileName());
        }
    }

    @Test
    void villageAndLandmarkStructureSetsExistAndAreValid() throws IOException {
        Path villages = STRUCTURE_SET_DIR.resolve("narutomod_villages.json");
        Path landmarks = STRUCTURE_SET_DIR.resolve("narutomod_landmarks.json");
        assertTrue(Files.exists(villages), "narutomod_villages.json must exist");
        assertTrue(Files.exists(landmarks), "narutomod_landmarks.json must exist");

        JsonObject villagesJson = JsonParser.parseString(Files.readString(villages)).getAsJsonObject();
        JsonObject landmarksJson = JsonParser.parseString(Files.readString(landmarks)).getAsJsonObject();
        assertTrue(villagesJson.has("structures") && villagesJson.getAsJsonArray("structures").size() > 0);
        assertTrue(landmarksJson.has("structures") && landmarksJson.getAsJsonArray("structures").size() > 0);
    }
}
