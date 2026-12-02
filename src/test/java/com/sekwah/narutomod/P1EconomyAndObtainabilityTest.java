package com.sekwah.narutomod;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.sekwah.narutomod.item.IchirakuRamenItem;
import com.sekwah.narutomod.item.armor.NarutoArmorMaterial;
import com.sekwah.narutomod.loot.AddNarutoLootModifier;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Tests for P1 Phase 2 Economy, Armor Balance, Loot Coverage, and Recipe Obtainability.
 */
public class P1EconomyAndObtainabilityTest {

    private static final Path DATA_DIR = Paths.get("src/main/resources/data/narutomod");

    @BeforeAll
    static void bootstrapMinecraftRegistries() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    @DisplayName("Verify IchirakuRamenItem heal, regen, chakra/stamina restore, and 10s cooldown constants")
    void testIchirakuRamenBalanceConstants() {
        Assertions.assertEquals(4.0F, IchirakuRamenItem.DIRECT_HEAL_AMOUNT, 0.001F);
        Assertions.assertEquals(200, IchirakuRamenItem.REGEN_DURATION_TICKS);
        Assertions.assertEquals(60.0f, IchirakuRamenItem.CHAKRA_RESTORE, 0.001f);
        Assertions.assertEquals(60.0f, IchirakuRamenItem.STAMINA_RESTORE, 0.001f);
        Assertions.assertEquals(200, IchirakuRamenItem.COOLDOWN_TICKS);
    }

    @Test
    @DisplayName("Verify HEADBAND and CHUNIN_MAT sit below Diamond tier while higher tiers remain intact")
    void testArmorMaterialProgression() {
        int diamondDurability = ArmorMaterials.DIAMOND.durability();
        float diamondToughness = ArmorMaterials.DIAMOND.toughness();
        Assertions.assertEquals(33, diamondDurability);
        Assertions.assertEquals(2.0F, diamondToughness, 0.001F);

        Assertions.assertEquals(15, NarutoArmorMaterial.HEADBAND.durability());
        Assertions.assertEquals(0.5F, NarutoArmorMaterial.HEADBAND.toughness(), 0.001F);
        Assertions.assertTrue(NarutoArmorMaterial.HEADBAND.durability() < diamondDurability);
        Assertions.assertTrue(NarutoArmorMaterial.HEADBAND.toughness() < diamondToughness);
        Assertions.assertEquals(2, NarutoArmorMaterial.HEADBAND.defense().get(ArmorType.BOOTS));
        Assertions.assertEquals(4, NarutoArmorMaterial.HEADBAND.defense().get(ArmorType.LEGGINGS));
        Assertions.assertEquals(5, NarutoArmorMaterial.HEADBAND.defense().get(ArmorType.CHESTPLATE));
        Assertions.assertEquals(2, NarutoArmorMaterial.HEADBAND.defense().get(ArmorType.HELMET));
        Assertions.assertEquals(4, NarutoArmorMaterial.HEADBAND.defense().get(ArmorType.BODY));

        Assertions.assertEquals(22, NarutoArmorMaterial.CHUNIN_MAT.durability());
        Assertions.assertEquals(1.0F, NarutoArmorMaterial.CHUNIN_MAT.toughness(), 0.001F);
        Assertions.assertTrue(NarutoArmorMaterial.CHUNIN_MAT.durability() < diamondDurability);
        Assertions.assertTrue(NarutoArmorMaterial.CHUNIN_MAT.toughness() < diamondToughness);
        Assertions.assertEquals(2, NarutoArmorMaterial.CHUNIN_MAT.defense().get(ArmorType.BOOTS));
        Assertions.assertEquals(5, NarutoArmorMaterial.CHUNIN_MAT.defense().get(ArmorType.LEGGINGS));
        Assertions.assertEquals(6, NarutoArmorMaterial.CHUNIN_MAT.defense().get(ArmorType.CHESTPLATE));
        Assertions.assertEquals(2, NarutoArmorMaterial.CHUNIN_MAT.defense().get(ArmorType.HELMET));
        Assertions.assertEquals(5, NarutoArmorMaterial.CHUNIN_MAT.defense().get(ArmorType.BODY));

        // Verify higher tiers remain intact
        Assertions.assertEquals(38, NarutoArmorMaterial.ANBU_MAT.durability());
        Assertions.assertEquals(40, NarutoArmorMaterial.JONIN_MAT.durability());
        Assertions.assertEquals(42, NarutoArmorMaterial.AKATSUKI_MAT.durability());
        Assertions.assertEquals(42, NarutoArmorMaterial.SAGE_MAT.durability());
        Assertions.assertEquals(44, NarutoArmorMaterial.WARRING_STATES_MAT.durability());
    }

    @Test
    @DisplayName("Verify chest_scroll_chidori_stream.json and all 9 scroll GLMs decode cleanly")
    void testScrollLootModifiersIncludeChidoriStream() throws IOException {
        Path modifiersDir = DATA_DIR.resolve("loot_modifiers");
        Path chidoriStreamGlm = modifiersDir.resolve("chest_scroll_chidori_stream.json");
        Assertions.assertTrue(Files.isRegularFile(chidoriStreamGlm),
                "Missing chest_scroll_chidori_stream.json GLM");

        List<String> allScrollGlmItems = List.of(
                "chest_scroll_rasengan",
                "chest_scroll_chidori",
                "chest_scroll_shadow_clone",
                "chest_scroll_kirin",
                "chest_scroll_eight_gates",
                "chest_scroll_rasenshuriken",
                "chest_scroll_stone_spikes",
                "chest_scroll_water_dragon",
                "chest_scroll_chidori_stream"
        );

        for (String name : allScrollGlmItems) {
            Path glmPath = modifiersDir.resolve(name + ".json");
            Assertions.assertTrue(Files.isRegularFile(glmPath), "Missing scroll GLM: " + name);
            JsonObject modObj = JsonParser.parseString(Files.readString(glmPath)).getAsJsonObject();
            DataResult<AddNarutoLootModifier> res = AddNarutoLootModifier.CODEC.codec().parse(JsonOps.INSTANCE, modObj);
            Assertions.assertTrue(res.result().isPresent(),
                    "Failed to decode " + name + ": " + res.error().map(DataResult.Error::message).orElse(""));
        }

        JsonObject chidoriStreamObj = JsonParser.parseString(Files.readString(chidoriStreamGlm)).getAsJsonObject();
        Assertions.assertEquals("narutomod:scroll_chidori_stream", chidoriStreamObj.get("item").getAsString());
        Assertions.assertEquals("narutomod:add_naruto_loot", chidoriStreamObj.get("type").getAsString());
        Assertions.assertFalse(chidoriStreamObj.has("conditions"));
    }

    @Test
    @DisplayName("Verify all 4 regional Kage hat recipes and all 25 headbands are obtainable with zero recipe conflicts")
    void testKageHatAndHeadbandObtainabilityAndNoConflicts() throws IOException {
        Path recipeDir = DATA_DIR.resolve("recipe");
        Path advDir = DATA_DIR.resolve("advancement").resolve("recipes");

        List<String> kageHats = List.of(
                "kage_hat", "kazekage_hat", "mizukage_hat", "raikage_hat", "tsuchikage_hat"
        );
        for (String hat : kageHats) {
            assertValidRecipeAndAdvancement(recipeDir, advDir, hat, "narutomod:" + hat);
        }

        List<String> craftableHeadbands = List.of(
                "headband_blue",
                "headband_black",
                "headband_red",
                "headband_leaf_black",
                "headband_sound",
                "headband_waterfall",
                "headband_rain",
                "headband_grass",
                "headband_lava",
                "headband_youtube",
                "headband_leaf_scratched",
                "headband_leaf_black_scratched",
                "headband_rock_scratched",
                "headband_sand_scratched",
                "headband_sound_scratched",
                "headband_mist_scratched",
                "headband_waterfall_scratched",
                "headband_cloud_scratched",
                "headband_rain_scratched",
                "headband_grass_scratched"
        );
        for (String headband : craftableHeadbands) {
            assertValidRecipeAndAdvancement(recipeDir, advDir, headband, "narutomod:" + headband);
        }

        // Verify the 5 main village headbands are obtainable via their village chest loot tables
        Map<String, String> villageHeadbands = Map.of(
                "konoha_village.json", "narutomod:headband_leaf",
                "iwa_village.json", "narutomod:headband_rock",
                "suna_village.json", "narutomod:headband_sand",
                "kiri_village.json", "narutomod:headband_mist",
                "kumo_village.json", "narutomod:headband_cloud"
        );
        Path chestsDir = DATA_DIR.resolve("loot_table").resolve("chests");
        for (Map.Entry<String, String> entry : villageHeadbands.entrySet()) {
            Assertions.assertTrue(chestLootContainsItem(chestsDir.resolve(entry.getKey()), entry.getValue()),
                    entry.getKey() + " must contain " + entry.getValue());
        }

        // Verify zero shaped or shapeless recipe ingredient conflicts across ALL recipes
        Map<String, String> shapedSignatures = new HashMap<>();
        Map<String, String> shapelessSignatures = new HashMap<>();
        try (Stream<Path> walk = Files.list(recipeDir)) {
            for (Path recipeFile : walk.filter(p -> p.toString().endsWith(".json")).sorted().toList()) {
                JsonObject root = JsonParser.parseString(Files.readString(recipeFile)).getAsJsonObject();
                String type = root.get("type").getAsString();
                String fileName = recipeFile.getFileName().toString();
                if ("minecraft:crafting_shaped".equals(type)) {
                    JsonObject key = root.getAsJsonObject("key");
                    StringBuilder sig = new StringBuilder();
                    for (JsonElement rowElem : root.getAsJsonArray("pattern")) {
                        String row = rowElem.getAsString();
                        for (int i = 0; i < row.length(); i++) {
                            char c = row.charAt(i);
                            sig.append(c == ' ' ? " " : key.get(String.valueOf(c)).toString()).append('|');
                        }
                        sig.append('/');
                    }
                    String prev = shapedSignatures.putIfAbsent(sig.toString(), fileName);
                    Assertions.assertNull(prev, "Shaped recipe conflict between " + prev + " and " + fileName);
                } else if ("minecraft:crafting_shapeless".equals(type)) {
                    List<String> ingredients = new ArrayList<>();
                    for (JsonElement ing : root.getAsJsonArray("ingredients")) {
                        ingredients.add(ing.toString());
                    }
                    ingredients.sort(String::compareTo);
                    String sig = String.join(",", ingredients);
                    String prev = shapelessSignatures.putIfAbsent(sig, fileName);
                    Assertions.assertNull(prev, "Shapeless recipe conflict between " + prev + " and " + fileName);
                }
            }
        }
    }

    @Test
    @DisplayName("Verify lonely_march music disc exists in Konoha Village, Uchiha Shrine, and Valley of the End chests")
    void testLonelyMarchChestLootEntries() throws IOException {
        Path chestsDir = DATA_DIR.resolve("loot_table").resolve("chests");
        for (String chestFile : List.of("konoha_village.json", "uchiha_shrine.json", "valley_of_the_end.json")) {
            Path path = chestsDir.resolve(chestFile);
            Assertions.assertTrue(Files.isRegularFile(path), "Missing chest loot table: " + chestFile);
            JsonObject root = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
            JsonArray pools = root.getAsJsonArray("pools");
            Assertions.assertNotNull(pools, chestFile + " missing pools");
            boolean foundLonelyMarch = false;
            for (JsonElement poolElem : pools) {
                JsonObject pool = poolElem.getAsJsonObject();
                Assertions.assertFalse(pool.has("conditions"), chestFile + " uses legacy conditions");
                for (JsonElement entryElem : pool.getAsJsonArray("entries")) {
                    JsonObject entry = entryElem.getAsJsonObject();
                    Assertions.assertFalse(entry.has("functions"), chestFile + " uses legacy functions");
                    if ("narutomod:lonely_march".equals(entry.get("name").getAsString())) {
                        foundLonelyMarch = true;
                        Assertions.assertTrue(entry.get("weight").getAsInt() <= 2,
                                chestFile + " lonely_march should be low rarity");
                    }
                }
            }
            Assertions.assertTrue(foundLonelyMarch, chestFile + " must include narutomod:lonely_march");
        }
    }

    private static void assertValidRecipeAndAdvancement(Path recipeDir, Path advDir, String name, String expectedResultId)
            throws IOException {
        Path recipePath = recipeDir.resolve(name + ".json");
        Assertions.assertTrue(Files.isRegularFile(recipePath), "Missing recipe: " + recipePath);
        JsonObject root = JsonParser.parseString(Files.readString(recipePath)).getAsJsonObject();
        JsonObject result = root.getAsJsonObject("result");
        Assertions.assertNotNull(result, name + " missing result");
        Assertions.assertEquals(expectedResultId, result.get("id").getAsString(), name + " unexpected result.id");

        Path advPath = advDir.resolve(name + ".json");
        Assertions.assertTrue(Files.isRegularFile(advPath), "Missing recipe advancement: " + advPath);
    }

    private static boolean chestLootContainsItem(Path chestLootPath, String itemId) throws IOException {
        JsonObject root = JsonParser.parseString(Files.readString(chestLootPath)).getAsJsonObject();
        for (JsonElement poolElem : root.getAsJsonArray("pools")) {
            for (JsonElement entryElem : poolElem.getAsJsonObject().getAsJsonArray("entries")) {
                if (itemId.equals(entryElem.getAsJsonObject().get("name").getAsString())) {
                    return true;
                }
            }
        }
        return false;
    }
}
