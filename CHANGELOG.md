# Changelog

**🌐 Language:** **English** | [🇹🇷 Türkçe](CHANGELOG.tr.md)

> **Note:** `release-please` automatically updates this English `CHANGELOG.md` file only; the Turkish version ([`CHANGELOG.tr.md`](CHANGELOG.tr.md)) is maintained manually.

This file documents the release history and notable changes for `Naruto-Mod`.

## [Unreleased]

### Performance Improvements ⚡️ & Tests
- **Performance (`AnchoredJigsawStructure.afterPlace`):** Structure pieces that do not intersect `chunkBox` are now filtered out via `pieceBox.intersects(chunkBox)` before the `sky_bridge` string check, avoiding unnecessary string allocations and block scans.
- **Test Coverage:** Added `AnchoredJigsawStructureTest` unit tests (foundation base block classification and material selection) and live `narutomod:anchored_jigsaw` registry verification inside `NarutoModGameTests`.

### Features ✨ — Structure Ground Anchoring & Foundation System (Polish Pass 3)
- **Custom `narutomod:anchored_jigsaw` Structure Type:** Added `AnchoredJigsawStructure` for all `10` mod structures (`valley_of_the_end`, `5` Great Villages, `chunin_arena`, `myobokuzan_shrine`, `uchiha_shrine`, `akatsuki_hideout`). A `17`-point radial height and water-depth scan rejects overly steep cliffs; the starting elevation is anchored to the surrounding terrain median rather than small hilltops, and `afterPlace` extends dynamic stone/deepslate/sandstone/dirt foundation columns from each piece's base down to natural solid ground.
- **Valley of the End Buried Foundation Skirt & `beard_box`:** Updated `scripts/gen_valley.py` to add a `4`-block-deep buried rock foundation (`start_height: -4`, `jig_y: 6`) to all `6` Valley of the End pieces, and updated `valley_of_the_end.json` to `terrain_adaptation: "beard_box"`.
- **Hybrid `terrain_matching` & `foundation.py`:** Switched road, canyon, shore, and training-ground pieces (`konoha_main_street`, `konoha_training_ground`, `suna_avenue`, `akatsuki_canyon`, `valley_canyon_walls`, `valley_shore`) to `terrain_matching` projection and added `scripts/foundation.py` to audit all `.nbt` base layers.

### Bug Fixes 🐛 & Balancing (Polish Pass 2)
- **Chakra Blade (`chakra_blades`):** Reduced scale by 50% and realigned vertical/horizontal held transforms so the tip points to the player's right and the sharp edge faces forward like standard swords.
- **ANBU Tactical Tantō (`anbu_tanto`):** Reduced 3D in-hand, ground, and item-frame scale by 25%.
- **Valley of the End (`valley_of_the_end`):** Restricted generation to jungle biomes (`#minecraft:is_jungle`) and regenerated outer boundaries with soft edges that blend organically into surrounding terrain instead of sharp rectangular walls.
- **Smoke Bomb (`smoke_bomb`):** Added a simple `64×64` textured 3D model and `SmokeBombRenderer` for 3D rendering both in hand and when thrown.
- **Paper Bomb (`paper_bomb`):** Moved from the "Naruto Blocks" creative tab to the "Ninja Weapons" tab.
- **Structure Spawn Frequency:** Reduced spawn frequency of the other 9 structures by ~25% (`spacing`: 42 → 49) and balanced `valley_of_the_end` weight from 4 → 5.

### Bug Fixes 🐛 & Visual Overhaul (Polish Pass 1)
- **Shuriken 3D Unification:** Updated `ShurikenRenderer` to use the 3D model in flight (`ItemDisplayContext.NONE`) and removed the `fixed` exception from `items/shuriken.json`. Added a new `64×64` `shuriken_3d.png` texture and a 32-part `shuriken_3d.json` model with a center ring and 4 beveled blades.
- **Gunbai & Kunai Held Orientation:** Applied a Y `+90°` correction to `gunbai_uchiwa_3d.json` hand rotations so the thin edge faces forward; aligned `kunai_3d.json` and `explosive_kunai_3d.json` `firstperson`/`thirdperson` transforms to the ANBU Tantō reference.
- **Kusanagi & Chakra Blade Remodeling:** Remodeled `kusanagi_sword_3d` in the ANBU Tantō architecture (`0.5px` sharp edge, curved *sori*, *tsuba*, wrapped *tsuka*, ~15% longer) with a new `64×64` texture. Remodeled `chakra_blades_3d` with an Asuma-style finger-ring hilt, curved guard, and slim wide blade, and updated its display name across all 8 languages (`Chakra Blade`).
- **Valley of the End (2× Scale) & Monument Obelisks:** Regenerated all Valley of the End pieces at 2× scale via `scripts/gen_valley.py`; replaced statues with a light-stone obelisk featuring the Senju crest and wood/leaf motifs on Hashirama's side, and a dark-stone obelisk crowned with the red/white Uchiha fan on Madara's side, complete with plinths, stairs, arches, and lantern details (`max_distance_from_center: 116`).
- **Structure Chest Balancing:** Halved chest and barrel counts across all `.nbt` structures per structure (rounded up, min `1`).
- **Creative Tabs:** Removed spawn eggs from the mod tab and moved them to the vanilla `SPAWN_EGGS` tab via `BuildCreativeModeTabContentsEvent`; added a new `narutomod_blocks` ("Naruto Blocks", icon `stone_lantern`) tab auto-populated from `BLOCK_ITEMS` with 8-language keys (`466` keys).
- **Water Dragon Rotation:** Fixed `WaterBulletEntity` and `WaterBulletRenderer` to interpolate rotation from `deltaMovement` using the `atan2(-x, z)` convention and align at spawn.

### Features ✨ — Content
- **Village Building Blocks (Batch C-1):** Added **Tatami Mat** (`tatami`), **Tatami Slab** (`tatami_slab`), neighbor-connecting translucent **Shōji Panel** (`shoji_panel`), and light-level `13` **Stone Lantern** (`stone_lantern`) blocks with crafting recipes, loot tables, and `8`-language localization so players can build their own shinobi village.

## [0.1.0] - 2026-11-16

### Architecture & Infrastructure
- **Full NeoForge 26.3 Port:** Full compatibility with `DataComponents`-based item/scroll data, `StreamCodec` networking, and the modern item/equipment model system.
- **SekCLib 0.1.0 Integration (Breaking Change Adaptation):**
  - Flattened SekCLib `capabilitysync` package layout (`com.sekwah.sekclib.network.capabilitysync.*` → `com.sekwah.sekclib.capabilitysync.*`).
  - Added automatic full capability synchronization for players in Spectator mode.
  - Adopted shared `ColorUtil` and `RenderMathUtil` rendering helpers from SekCLib.
- **`NinjaData` Modularization:** Preserved the `INinjaData` interface and `@Sync` fields while extracting chakra/stamina calculations (`ChakraStaminaLogic`), rank progression (`RankProgression`), and mission logic (`MissionLogic`) into standalone helper classes.
- **Automated Testing & GameTest Infrastructure:** Added `runGameTestServer` (`NarutoModGameTests`) alongside JUnit unit tests to verify `ServerSecurityValidator`, jutsu chakra/cooldown flows, mission lifecycles, and C2S packet codecs in a live NeoForge server environment.

### Gameplay & Systems
- **Data-Driven Jutsu Balancing:** Customize chakra cost, cooldown, base damage, and rank requirements via JSON definitions under `data/narutomod/jutsus/`, with automatic server-to-client synchronization (`JutsuDataManager`).
- **Elemental Jutsu Interactions:** Active battlefield elemental combos (Water + Lightning, Wind + Fire, Earth + Lightning).
- **Game Feel:** Context-sensitive fading dynamic HUD, staggered hand-seal sound/spark effects, and micro screen-shake on jutsu cast.
- **Tactical NPCs & Environmental Traces:** Enhanced tactical AI for `AkatsukiNinjaEntity` and `RogueNinjaEntity`; persistent/semi-persistent environmental traces such as `AmaterasuFireBlock`, craters, and dust effects.

### Server Security & Compatibility
- **C2S Packet Security:** Server-side request validation and rate-limiting.
- **Area Protection & Griefing Control:** `narutoJutsuGriefing` game rule and block-interaction compatibility with server area-protection plugins.

### Ecosystem & UI
- **Global Loot Modifiers (GLM):** Data-driven loot injection into vanilla chests via `AddNarutoLootModifier` (`data/narutomod/loot_modifiers/`).
- **Shinobi Advancement Tree:** Custom progression and advancement tree based on `NinjaProgressTrigger` (`data/narutomod/advancement/shinobi/`).
- **Dynamic Jutsu Encyclopedia:** Live Jutsu Detail Card in `NinjaMenuScreen` displaying `JutsuDataManager` values (element color, chakra cost, cooldown in seconds, base damage, and lock status).

### Content Expansion & Revisions (2026-11-18)
- **32 Data-Driven Jutsus:** Added `Phoenix Flower` (90° arc of 4 fireballs), `Chidori Stream` (mastery-scaling shock field), `Mystical Palm`, `Earth Dragon Bullet`, `Vacuum Spheres`, `Stone Spikes`, and `Water Dragon`.
- **Scroll & Economy Systems:** Added `BlankJutsuScrollItem` to transcribe Tier 4+ jutsus and `SealedAmmoScrollItem` to store up to 64 of each ninja projectile.
- **10 World Structures & 47 `.nbt` Templates:** 5 Great Shinobi Villages (`Konoha` with one-time Ichiraku Ramen, `Suna`, `Kiri`, `Kumo`, `Iwa`), giant 5-piece `Valley of the End`, `Chūnin Exam Arena`, `Myōbokuzan`, `Uchiha Shrine`, and `Akatsuki Hideout` with one-time defenders; all structures spaced at least `24` chunks (`384` blocks) apart on the unified `narutomod_structures.json` grid.
- **10 New Village Mobs & Texture Updates:** `5` village-specific Ninja defenders (`VillageNinjaEntity`) and `5` Merchant Villagers (`ShinobiVillagerEntity`) with `y=12` eye level to avoid 3D headband clipping.
- **Tapered 3D Weapons (`64×64`) & Village Armor:** Tapered 3D models and `64×64` textures for `Kunai`, `Explosive Kunai`, `Samehada`, `Chakra Blade (Hien)`, and `ANBU Blade (Tantō)` with 3D rendering on the ground, in item frames, and when thrown; passive bonuses for the 5-village Kage Hats, Jōnin Vests, Warring States Armor, and Sage Cloak.
