# Naruto-Mod (Minecraft 26.3 NeoForge)

**Language:** **English** | [Türkçe](README.tr.md)

[![Build and Release](https://github.com/Hamza-Zengin/Naruto-Mod/actions/workflows/gradle.yml/badge.svg)](https://github.com/Hamza-Zengin/Naruto-Mod/actions/workflows/gradle.yml)
[![Minecraft 26.3](https://img.shields.io/badge/Minecraft-26.3%20NeoForge-orange.svg?style=for-the-badge&logo=curseforge&logoColor=white)](https://github.com/Hamza-Zengin/Naruto-Mod)
[![Version](https://img.shields.io/badge/Version-0.1.0-blue.svg?style=for-the-badge)](https://github.com/Hamza-Zengin/Naruto-Mod/releases)
[![Java 25](https://img.shields.io/badge/Java-25-red.svg?style=for-the-badge&logo=openjdk&logoColor=white)](https://github.com/Hamza-Zengin/Naruto-Mod)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg?style=for-the-badge)](LICENSE)

![Naruto-Mod Banner](banner.jpg)

A data-driven Naruto Shinobi Universe mod for **Minecraft 26.3 NeoForge** — featuring **47 jutsus**, **7 clans**, **4 voiced bosses**, **10 terrain-blended world structures**, **64×64 minimalist 2D inventory icons**, and **tapered 3D shinobi weapons**.

---

## Requirements

- **Minecraft:** `26.3`
- **Mod Loader:** `NeoForge 26.3.0.83+`
- **Dependency:** [`SekCLib 0.2.0+`](https://github.com/Hamza-Zengin/SekCLib)
- **Java:** `JDK 25`

---

## Core Systems

### Clans, Progression & Missions
- **7 Clans:** Wandering Shinobi, Uchiha, Hyūga, Uzumaki, Nara, Senju, Kaguya (`J` Menu).
- **Ranks & Mastery:** Academy Student → Genin → Chūnin → Jōnin → ANBU → Kage with **15 shinobi missions**, rank passives, Tier 1–5 jutsu scaling, and **31 advancements**.

### 47 Data-Driven Jutsus, Visual Layers & Clones
- **Radial Wheel (`V`) & Dōjutsu Key (`G`):** 8-slot quick wheel + direct Sharingan/Byakugan toggle.
- **3D Jutsus & Player Layers:** `Armored Susanoo`, `Susanoo Ribcage`, `Byakugō Seal`, `Sharingan` (1–3 Tomoe & Mangekyō), `Byakugan`, `Sage Mode` (3 stages), `Rasenshuriken`, `Kirin`, `Shinra Tensei`, `Hiraishin`, and elemental combos (`Water+Lightning`, `Wind+Fire`, `Fire+Earth`, `Earth+Lightning`).
- **Anime-Accurate Shadow Clones (`Kage Bunshin`):** Clones snapshot active visual & combat techniques at cast time (Sharingan, Byakugan, Sage Mode stages, Susanoo Ribcage/Armored damage reduction, Byakugō regeneration, Eight Gates, Water Walk).

<details>
<summary><b>All 47 Jutsus</b></summary>

| Category | Jutsus |
| :--- | :--- |
| **Fire (*Katon*)** | `fireball`, `phoenix_flower`, `ash_pile_burning` |
| **Water (*Suiton*)** | `water_bullet`, `water_dragon`, `water_encampment_wall` |
| **Lightning (*Raiton*)** | `chidori`, `chidori_stream`, `kirin` |
| **Wind (*Fūton*)** | `wind_breaker`, `vacuum_spheres`, `rasenshuriken` |
| **Earth (*Doton*)** | `mud_wall`, `earth_dragon_bullet`, `stone_spikes` |
| **Clan & Kekkei Genkai** | `sharingan`, `amaterasu`, `tsukuyomi`, `susanoo_ribcage`, `byakugan`, `hakke_kusho`, `hakke_kaiten`, `shadow_possession`, `shadow_strangle`, `wood_prison`, `deep_forest_emergence`, `bone_dance`, `digital_shrapnel`, `adamantine_chains`, `chakra_transfer` |
| **General, Senjutsu & Kage** | `chakra_charge`, `water_walk`, `leap`, `shadow_clone`, `kawarimi`, `rasengan`, `summoning`, `hiraishin`, `hiraishin_level_two`, `byakugo_seal`, `armored_susanoo`, `shinra_tensei`, `sage_mode`, `mystical_palm`, `chakra_scalpel`, `eight_gates`, `eight_gates_death` |

</details>

### 64×64 Minimalist Icons, 3D Weapons & Armor
- **117 Minimalist 64×64 Inventory Icons:** Clean cel-shaded 2D sprites across all weapons, scrolls, blocks, spawn eggs, armor, and 25 distinct village/scratched headbands.
- **Tapered `64×64` 3D Weapons & Tools:** `Kunai`, `Explosive Kunai`, `Hiraishin Kunai`, `Shuriken`, `Fūma Shuriken`, `Senbon`, `Samehada`, `Chakra Blades`, `Kusanagi`, `Kubikiribōchō`, `Bone Sword`, `Gunbai Uchiwa`, `ANBU Tantō`, plus `Paper/Smoke/Flash Bombs`.
- **Shinobi Gear:** 5 Village Kage Hats, Jōnin Vests, Warring States Armor, Myōbokuzan Sage Cloak, Akatsuki Cloak, ANBU Armor, and village headbands.

### World Generation (10 Structures), 4 Voiced Bosses & 19 Mobs
- **Balanced Cross-Excluded Placement:** Villages (`narutomod_villages`) and landmarks (`narutomod_landmarks`) use `narutomod:anchored_jigsaw` with hybrid natural terrain apron blending on shallow slopes and 2×2 theme-matched support pillars over deep cliffs.
- **4 Bosses with Custom `.ogg` Sound Sets (43 sounds / 45 events):**
  - **Uchiha Shrine Guardian (`uchiha_boss`):** Mangekyō Sharingan, progressive Susanoo Ribcage (`<=75% HP`) & Armored Susanoo (`<=40% HP`), Amaterasu, and Susanoo Slash.
  - **Toad Sage Trial Master (`sage_trial_boss`):** Two-phase Senjutsu duel unlocking Sage Mode.
  - **Akatsuki S-Rank Boss (`akatsuki_ninja`):** Randomized archetype (*Flame Illusion*, *Tide Shark*, *Clay Tempest*) guarding the Hideout.
  - **Chūnin Exam Champion (`chunin_champion`):** Multi-element arena boss.
- **19 Living Mobs:** 5 village ninja defenders, 5 village merchants, `village_ninja`, `rogue_ninja`, `chakra_wolf`, `shadow_clone`, `shinobi_summon` (4 articulated `128×128` Kuchiyose models: *Ninken*, *Toad*, *Snake*, *Slug*), and the 4 bosses.

<details>
<summary><b>All 10 World Structures</b></summary>

| Structure | Highlights |
| :--- | :--- |
| **5 Great Villages** (`konoha`, `suna`, `kiri`, `kumo`, `iwa`) | Biome-matched architecture, spaced streets, 3 house variants per village, one-time **Ichiraku Ramen** (Konoha), ninja guards & merchants |
| **Uchiha Shrine** (`uchiha_shrine`) | Grand `37×28×37` shrine + `29×20×25` Torii courtyard, high-contrast Uchiha crests, Naka Stone Tablet sanctum, and **Uchiha Shrine Guardian** boss |
| **Akatsuki Hideout** (`akatsuki_hideout`) | Monumental `39×28×39` mountain cavern & Gedō Mazō council hall, Five-Seal gate, 3-chest vault, 1 random-archetype Akatsuki boss + 5 Rogue Ninjas |
| **Myōbokuzan Shrine** (`myobokuzan_shrine`) | Highland toad sanctuary, tranquil water ring, and **Toad Sage Trial Master** |
| **Chūnin Exam Arena** (`chunin_arena`) | `360°` spectator gallery, Kage box, and **Chūnin Exam Champion** |
| **Valley of the End** (`valley_of_the_end`) | 2×-scale jungle canyon with multi-tier waterfall, Hashirama & Madara statues, and river |

</details>

---

## Server Customization & Localization

- **DataPacks:** Tune jutsu stats in `data/narutomod/jutsus/*.json` and chest drops in `data/narutomod/loot_modifiers/*.json`.
- **Griefing Protection:** `/gamerule narutoJutsuGriefing false` + built-in C2S packet validation and rate-limiting.
- **8 Languages:** `en_us`, `tr_tr`, `de_de`, `es_es`, `fr_fr`, `ja_jp`, `pt_br`, `ru_ru` with 100% parity across **769 keys**.

---

## Building from Source

- **Prerequisites:** `JDK 25` and [`SekCLib 0.2.0+`](https://github.com/Hamza-Zengin/SekCLib) (via GitHub Packages or `../SekCLib && ./gradlew publishToMavenLocal -PisRelease=true`).

```bash
./gradlew checkAllAssets test runGameTestServer build
```

---

## License & Credits

- **License:** [MIT License](LICENSE) (see [`AUTHOR.MD`](AUTHOR.MD)). *Fan-made unofficial mod; not affiliated with Masashi Kishimoto, Shueisha, Studio Pierrot, or Bandai Namco.*
- **Authors:** **Hamza Zengin (Shiin)** (*26.3 NeoForge Port, Data-Driven Systems & Visual Overhaul*) · **Alastair Hawkes (Sekwah41)** (*Original Naruto Mod & SekCLib*).
