# Naruto-Mod (Minecraft 26.3 NeoForge)

**🌐 Language:** **English** | [🇹🇷 Türkçe](README.tr.md)

[![Build and Release](https://github.com/Hamza-Zengin/Naruto-Mod/actions/workflows/gradle.yml/badge.svg)](https://github.com/Hamza-Zengin/Naruto-Mod/actions/workflows/gradle.yml)
[![Minecraft 26.3](https://img.shields.io/badge/Minecraft-26.3%20NeoForge-orange.svg?style=for-the-badge&logo=curseforge&logoColor=white)](https://github.com/Hamza-Zengin/Naruto-Mod)
[![Version](https://img.shields.io/badge/Version-0.1.0-blue.svg?style=for-the-badge)](https://github.com/Hamza-Zengin/Naruto-Mod/releases)
[![Java 25](https://img.shields.io/badge/Java-25-red.svg?style=for-the-badge&logo=openjdk&logoColor=white)](https://github.com/Hamza-Zengin/Naruto-Mod)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg?style=for-the-badge)](LICENSE)

![Naruto-Mod Banner](banner.jpg)

A comprehensive Naruto Shinobi Universe mod modernized from the ground up for **Minecraft 26.3 NeoForge**. It features **7 ninja clans**, **38 data-driven jutsus**, an **8-slot radial jutsu wheel**, **elemental combat combos**, **tapered 3D shinobi weapons**, **10 world structures including the 5 Great Shinobi Villages**, **16 custom shinobi/merchant/boss/enemy mobs**, and server-friendly data-driven customization tools.

---

## 📋 Requirements

- **Minecraft:** `26.3`
- **Mod Loader:** `NeoForge 26.3.0.83+`
- **Required Library:** [`SekCLib 0.2.0+`](https://github.com/Hamza-Zengin/SekCLib)
- **Java:** `JDK 25`

---

## 🌟 Key Features (v0.1.0)

### 🥋 Clans, Rank Progression & Mastery System
Choose your clan in the Ninja Menu (`J` key), complete missions (`D` through `S` rank), and advance your shinobi rank:
- **7 Clans:** Wandering Shinobi, Uchiha, Hyūga, Uzumaki, Nara, Senju, Kaguya.
- **Ranks & Physical Passives:** Academy Student → Genin → Chūnin → Jōnin → ANBU → Kage progression with balanced physical passives per rank, Tier 1–5 mastery scaling per jutsu, and a hybrid rank/scroll unlock system.
- **Dynamic Jutsu Encyclopedia & Wheel Loadout:** Live element, chakra cost, cooldown, base damage, lock status, and 8-slot wheel assignment inside `NinjaMenuScreen`.
- **Shinobi Advancement Tree:** Custom 27-node advancement tree tracking clan selection, first jutsu, chakra control, elemental synergy, rank promotions, and legendary boss defeats.

### 🌀 38 Jutsus, Radial Wheel, Elemental Combos & Scroll System
- **8-Slot Radial Jutsu Wheel (`V` Key) & Dedicated Dōjutsu Key (`G`):** Hold `V` to quickly pick a jutsu from the 8-slot radial wheel; press `G` to toggle unlocked Sharingan/Byakugan dōjutsu directly.
- **5 Core Elements + Clan, Space-Time, Senjutsu & Medical Techniques:** Fire (*Katon*), Water (*Suiton*), Lightning (*Raiton*), Wind (*Fūton*), Earth (*Doton*), Kekkei Genkai, Flying Raijin (*Hiraishin*), Sage Mode (*Sennin Mōdo*), and support/medical arts.
- **Elemental Combat Combos:** Active battlefield synergies including **Water + Lightning**, **Wind + Fire**, **Fire + Earth**, and **Earth + Lightning**.
- **Jutsu Transcription & Sealed Ammo:** Transcribe mastered Tier 4+ non-clan jutsus onto a `BlankJutsuScroll`; store up to 64 each of Kunai/Senbon/Shuriken/Explosive Kunai in a `SealedAmmoScroll`.
- **Combat Polish:** Context-sensitive dynamic HUD fading, responsive selected-jutsu badge, rapid 3-seal hand-sign audio sequence, and subtle micro screen-shake.

<details>
<summary><b>📜 View All 38 Jutsus</b></summary>

| Category / Element | Jutsus |
| :--- | :--- |
| **Fire (*Katon*)** | `Fireball` (`fireball` — *Gōkakyū*), `Phoenix Flower` (`phoenix_flower` — *Hōsenka*, 90° arc of 4 fireballs), `Ash Pile Burning` (`ash_pile_burning` — *Haisekishō*) |
| **Water (*Suiton*)** | `Water Bullet` (`water_bullet` — *Teppodama*), `Water Dragon` (`water_dragon` — *Suiryūdan*), `Water Encampment Wall` (`water_encampment_wall` — *Suijinheki*) |
| **Lightning (*Raiton*)** | `Chidori` (`chidori`), `Chidori Stream` (`chidori_stream` — *Chidori Nagashi*, mastery-scaling shock field), `Kirin` (`kirin`) |
| **Wind (*Fūton*)** | `Wind Breaker` (`wind_breaker` — *Toppa*), `Vacuum Spheres` (`vacuum_spheres` — *Shinkūgyoku*), `Rasenshuriken` (`rasenshuriken`) |
| **Earth (*Doton*)** | `Mud Wall` (`mud_wall` — *Doryūheki*), `Earth Dragon Bullet` (`earth_dragon_bullet` — *Doryūdan*), `Stone Spikes` (`stone_spikes` — *Doryūsō*) |
| **Clan & Kekkei Genkai** | `Sharingan` (`sharingan`), `Amaterasu` (`amaterasu`), `Tsukuyomi` (`tsukuyomi`), `Susanoo Ribcage` (`susanoo_ribcage`), `Byakugan` (`byakugan`), `Hakke Kūshō` (`hakke_kusho`), `Shadow Possession` (`shadow_possession` — *Kagemane*), `Wood Prison` (`wood_prison` — *Mokuton: Shichūrō*), `Bone Dance` (`bone_dance` — *Sawarabi no Mai*), `Adamantine Chains` (`adamantine_chains` — *Kongō Fūsa*) |
| **General, Space-Time, Senjutsu & Medical** | `Chakra Charge` (`chakra_charge`), `Water Walk` (`water_walk`), `Leap` (`leap`, `X`), `Shadow Clone` (`shadow_clone` — *Kage Bunshin*), `Substitution` (`kawarimi`), `Rasengan` (`rasengan`), `Summoning` (`summoning` — *Kuchiyose*), `Hiraishin` (`hiraishin` — Flying Raijin space-time teleport to an active `Hiraishin Kunai` marker, Jōnin), `Sage Mode` (`sage_mode` — *Sennin Mōdo*, channeled Nature Energy Senjutsu unlocked via the Toad Sage Trial, Jōnin), `Mystical Palm` (`mystical_palm` — *Shōsen*), `Chakra Scalpel` (`chakra_scalpel` — *Chakura no Mesu*), `Eight Gates` (`eight_gates` — *Hachimon Tonkō*), `Eight Gates Death` (`eight_gates_death` — *Hachimon: Shimon*) |

</details>

### ⚔️ Tapered 3D Weapons & Village Armor Sets
- **Tapered `64×64` 3D Weapons:** `Kunai`, `Explosive Kunai` (with「爆」explosive tag), `Hiraishin Kunai` (60s space-time marker), `Shuriken`, `Samehada`, `Chakra Blades` (Asuma-style wind-infused trench knives), `Sword of Kusanagi`, `Gunbai Uchiwa` (deflects projectiles & boosts fireballs), and `ANBU Tactical Tantō` — rendered in 3D in hand, on ground, in item frames, and when thrown.
- **Legendary & Throwable Tools:** `Kubikiribōchō` (self-repairs on hit/kill), `Kaguya Bone Sword`, `Fūma Shuriken`, `Senbon`, `Paper Bomb`, `Smoke Bomb`, and `Flash Bomb`.
- **Village Armor & Passive Bonuses:** **Kage Hats** for the 5 Great Villages (-15% matching element chakra cost + Max Chakra), **Jōnin Vests** (-1 tick hand-seal delay), **Warring States Armor** (-15% jutsu/explosion damage), **Myōbokuzan Sage Cloak** (+50% chakra regen, +12% Senjutsu damage & fall damage immunity), **Akatsuki Cloak**, **ANBU Armor**, and village headbands.

### 🏯 World Generation (10 Structures) & Shinobi Ecosystem (16 Living Mobs)
- **10 Non-Overlapping World Structures:** All structures share a single [`narutomod_structures.json`](src/main/resources/data/narutomod/worldgen/structure_set/narutomod_structures.json) placement grid (`spacing: 49`, `separation: 24` chunks = minimum `384` blocks apart) and adapt cleanly to surrounding terrain via `narutomod:anchored_jigsaw` with dynamic foundation columns.
- **16 Custom Living Mob Entities:**
  - **5 Village Ninja Defenders:** `konoha_ninja`, `suna_ninja`, `kiri_ninja`, `kumo_ninja`, `iwa_ninja`
  - **5 Village Merchant Villagers:** `konoha_villager`, `suna_villager`, `kiri_villager`, `kumo_villager`, `iwa_villager` (7 shared + 3 village-exclusive trade offers)
  - **6 Additional Shinobi, Boss & Clone Entities:** `village_ninja` (generic guard), `rogue_ninja` (Nukenin), `akatsuki_ninja` (S-Rank Rogue Shinobi), `chunin_champion` (Chūnin Exam Arena Boss), `sage_trial_boss` (Toad Sage Trial Master at Myōbokuzan Shrine), and `shadow_clone` (Kage Bunshin)

<details>
<summary><b>🗺️ View All 10 World Structures</b></summary>

| Structure | Description |
| :--- | :--- |
| **Konoha Village** (`konoha_village`) | Hokage Residence/Plaza, one-time **Ichiraku Ramen**, training ground, dōjō, interior lighting, and Konoha ninja/villagers |
| **Suna, Kiri, Kumo, Iwa Villages** | Four Great Villages, each tailored to its biome architecture with village guard ninjas and village-specific merchant villagers |
| **Valley of the End** (`valley_of_the_end`) | 2×-scale 6-piece canyon complex in jungle biomes with multi-tier waterfall, Hashirama & Madara obelisks, river, and sculpted canyon walls |
| **Chūnin Exam Arena** (`chunin_arena`) | Elevated `360°` spectator gallery, tiered seating, 2-story Kage box, and the **Chunin Exam Champion** boss encounter |
| **Myōbokuzan & Uchiha Shrines** | Toad Sage shrine (`myobokuzan_shrine`, home to the **Toad Sage Trial Master**) and Uchiha stone tablet shrine (`uchiha_shrine`) |
| **Akatsuki Hideout** (`akatsuki_hideout`) | Ritual cavern defended by persistent **2 Akatsuki Ninjas + 5 Rogue Ninjas** |

</details>

---

## 🛠️ Server Admin Customization

Naruto-Mod v0.1.0 is data-driven so server owners and modpack authors can tune PvP/PvE balance without editing code:

1. **DataPack Jutsu Balancing (`data/narutomod/jutsus/*.json`):**
   Override any jutsu's `chakra_cost`, `stamina_cost`, `cooldown_ticks`, `base_damage`, `requiredRank` (camelCase), and `extra_params` via DataPacks. Values automatically sync from server to clients on join/reload.
   ```json
   {
     "chakra_cost": 55.0,
     "stamina_cost": 0.0,
     "cooldown_ticks": 400,
     "base_damage": 5.5,
     "requiredRank": "JONIN",
     "extra_params": {
       "cast_cooldown_ticks": 60.0
     }
   }
   ```
2. **Global Loot Modifiers (`data/narutomod/loot_modifiers/*.json`):**
   16 JSON loot modifiers controlling chest scroll/item drop chances (`chance`, `min_count`, `max_count`, `target_loot_tables`).
3. **Griefing & Area Protection (`narutoJutsuGriefing`):**
   Control whether jutsus and ninja explosives can break, burn, or modify blocks:
   ```mcfunction
   /gamerule narutoJutsuGriefing false
   ```
   Server-side C2S packet validation and rate-limiting are also built in.

---

## 🌐 Multi-Language Support

All `8` language files (`en_us`, `tr_tr`, `de_de`, `es_es`, `fr_fr`, `ja_jp`, `pt_br`, `ru_ru`) maintain **100% key parity across `678` localization keys**, including full `/naruto` command feedback localization and GUI menu tabs.

---

## 🔧 Development & Building

```bash
# Asset, model, sound, and localization audit scripts:
python3 scripts/check_model_parts.py
python3 scripts/check_lang.py
python3 scripts/check_sounds.py
python3 scripts/check_item_models.py
python3 scripts/check_unused_textures.py

# Unit tests, GameTest server, and production JAR build (output under build/libs/):
./gradlew test
./gradlew runGameTestServer
./gradlew clean build
```

---

## 📜 License & Attribution

- **Naruto-Mod:** Licensed under the [**MIT License**](LICENSE). Original mod foundations by **Alastair Hawkes (Sekwah41)**; Minecraft 26.3+ NeoForge port, rewritten systems, and new content by **Hamza Zengin**. See [`LICENSE`](LICENSE) and [`AUTHOR.MD`](AUTHOR.MD) for details.
- **SekCLib (Dependency):** [`SekCLib`](https://github.com/Hamza-Zengin/SekCLib) is a separate companion library licensed under the **MIT License**.

### ⚠️ Disclaimer
*Naruto-Mod is an unofficial, fan-made Minecraft modification and is not affiliated with, endorsed by, or associated with Masashi Kishimoto, Shueisha, Studio Pierrot, TV Tokyo, Viz Media, or Bandai Namco. All Naruto characters, names, and related intellectual property belong to their respective owners.*

---

## 👥 Authors & Credits

- **Hamza Zengin (Shiin)** — *Lead Developer & Maintainer (26.3 NeoForge Port, Data-Driven Systems & v0.1.0 Overhaul)*
- **Alastair Hawkes (Sekwah41)** — *Original Naruto Mod & SekCLib*
