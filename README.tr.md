# Naruto-Mod (Minecraft 26.3 NeoForge)

**Dil:** [English](README.md) | **Türkçe**

[![Build and Release](https://github.com/Hamza-Zengin/Naruto-Mod/actions/workflows/gradle.yml/badge.svg)](https://github.com/Hamza-Zengin/Naruto-Mod/actions/workflows/gradle.yml)
[![Minecraft 26.3](https://img.shields.io/badge/Minecraft-26.3%20NeoForge-orange.svg?style=for-the-badge&logo=curseforge&logoColor=white)](https://github.com/Hamza-Zengin/Naruto-Mod)
[![Version](https://img.shields.io/badge/Version-0.1.0-blue.svg?style=for-the-badge)](https://github.com/Hamza-Zengin/Naruto-Mod/releases)
[![Java 25](https://img.shields.io/badge/Java-25-red.svg?style=for-the-badge&logo=openjdk&logoColor=white)](https://github.com/Hamza-Zengin/Naruto-Mod)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg?style=for-the-badge)](LICENSE)

![Naruto-Mod Banner](banner.jpg)

**Minecraft 26.3 NeoForge** için veri odaklı Naruto Shinobi Evreni modu — **47 jutsu**, **7 klan**, **özel sesli 4 boss**, **arazi uyumlu 10 dünya yapısı**, **64×64 minimalist 2D envanter ikonları** ve **gerçekçi 3D shinobi silahları**.

---

## Gereksinimler

- **Minecraft:** `26.3`
- **Mod Yükleyici:** `NeoForge 26.3.0.83+`
- **Zorunlu Kütüphane:** [`SekCLib 0.2.0+`](https://github.com/Hamza-Zengin/SekCLib)
- **Java:** `JDK 25`

---

## Temel Sistemler

### Klanlar, İlerleme & Görevler
- **7 Klan:** Wandering Shinobi, Uchiha, Hyūga, Uzumaki, Nara, Senju, Kaguya (`J` Menüsü).
- **Rütbeler & Ustalık:** Akademi Öğrencisi → Genin → Chūnin → Jōnin → ANBU → Kage; **15 shinobi görevi**, rütbe pasifleri, Tier 1–5 jutsu ölçeklemesi ve **31 başarım**.

### 47 Veri Odaklı Jutsu, Görsel Katmanlar & Klonlar
- **Radyal Çark (`V`) & Dōjutsu Tuşu (`G`):** 8 slotlu hızlı çark + doğrudan Sharingan/Byakugan aç/kapa.
- **3D Jutsular & Oyuncu Katmanları:** `Zırhlı Susanoo`, `Susanoo Kaburga`, `Byakugō Mührü`, `Sharingan` (1–3 Tomoe & Mangekyō), `Byakugan`, `Bilge Modu` (3 aşama), `Rasenshuriken`, `Kirin`, `Shinra Tensei`, `Hiraishin` ve elementel kombolar (`Su+Yıldırım`, `Rüzgar+Ateş`, `Ateş+Toprak`, `Toprak+Yıldırım`).
- **Anime Mantığında Kage Bunshin (`Shadow Clone`):** Klonlar çağrıldığı anda oyuncudaki tüm aktif görsel ve savaş tekniklerini (Sharingan, Byakugan, Bilge Modu aşamaları, Susanoo Kaburga/Zırhlı hasar azaltması, Byakugō yenilenmesi, 8 Kapı, Su Yürüyüşü) kopyalar ve korur.

<details>
<summary><b>Tüm 47 Jutsu</b></summary>

| Kategori | Jutsular |
| :--- | :--- |
| **Ateş (*Katon*)** | `fireball`, `phoenix_flower`, `ash_pile_burning` |
| **Su (*Suiton*)** | `water_bullet`, `water_dragon`, `water_encampment_wall` |
| **Yıldırım (*Raiton*)** | `chidori`, `chidori_stream`, `kirin` |
| **Rüzgar (*Fūton*)** | `wind_breaker`, `vacuum_spheres`, `rasenshuriken` |
| **Toprak (*Doton*)** | `mud_wall`, `earth_dragon_bullet`, `stone_spikes` |
| **Klan & Kekkei Genkai** | `sharingan`, `amaterasu`, `tsukuyomi`, `susanoo_ribcage`, `byakugan`, `hakke_kusho`, `hakke_kaiten`, `shadow_possession`, `shadow_strangle`, `wood_prison`, `deep_forest_emergence`, `bone_dance`, `digital_shrapnel`, `adamantine_chains`, `chakra_transfer` |
| **Genel, Senjutsu & Kage** | `chakra_charge`, `water_walk`, `leap`, `shadow_clone`, `kawarimi`, `rasengan`, `summoning`, `hiraishin`, `hiraishin_level_two`, `byakugo_seal`, `armored_susanoo`, `shinra_tensei`, `sage_mode`, `mystical_palm`, `chakra_scalpel`, `eight_gates`, `eight_gates_death` |

</details>

### 64×64 Minimalist İkonlar, 3D Silahlar & Zırhlar
- **117 Minimalist 64×64 Envanter İkonu:** Tüm silahlar, parşömenler, bloklar, spawn yumurtaları, zırhlar ve 25 farklı köy/çizikli alınlık için temiz cel-shaded 2D ikonlar.
- **Kademeli İncelen `64×64` 3D Silahlar:** `Kunai`, `Patlayıcı Kunai`, `Hiraishin Kunai`, `Shuriken`, `Fūma Shuriken`, `Senbon`, `Samehada`, `Çakra Bıçağı`, `Kusanagi`, `Kubikiribōchō`, `Kemik Kılıcı`, `Gunbai Uchiwa`, `ANBU Tantō`, ayrıca `Patlayıcı Mühür`, `Sis Bombası` ve `Işık Bombası`.
- **Shinobi Ekipmanları:** 5 Köy Kage Şapkası, Jōnin Yelekleri, Savaşan Devletler Zırhı, Bilge Pelerini, Akatsuki Pelerini, ANBU Zırhı ve alın koruyucuları.

### Dünya Üretimi (10 Yapı), Özel Sesli 4 Boss & 19 Mob
- **Dengeli & Çapraz Korumalı Yerleşim:** Köyler (`narutomod_villages`) ve önemli yapılar (`narutomod_landmarks`) `narutomod:anchored_jigsaw` ile sığ eğimlerde doğal biyom eteği, dik uçurumlarda ise 2×2 tema uyumlu destek sütunları oluşturur.
- **Özel `.ogg` Ses Setine Sahip 4 Boss (43 ses / 45 ses olayı):**
  - **Uchiha Tapınağı Muhafızı (`uchiha_boss`):** Mangekyō Sharingan, aşamalı Susanoo Kaburga (`<=%75 HP`) ve Zırhlı Susanoo (`<=%40 HP`), Amaterasu ve Susanoo Kesmesi.
  - **Kurbağa Bilge Sınav Ustası (`sage_trial_boss`):** Bilge Modu'nun kilidini açan iki fazlı Senjutsu düellosu.
  - **Akatsuki S-Rütbe Bossu (`akatsuki_ninja`):** Mabedi koruyan rastgele arketipli (*Alev İllüzyonisti*, *Gelgit Köpekbalığı*, *Kil Fırtınası*) Akatsuki üyesi.
  - **Chūnin Sınav Şampiyonu (`chunin_champion`):** Çok elementli arena bossu.
- **19 Yaşayan Mob:** 5 köy ninja savunucusu, 5 köy tüccarı, `village_ninja`, `rogue_ninja`, `chakra_wolf`, `shadow_clone`, `shinobi_summon` (4 eklemli `128×128` Kuchiyose modeli: *Ninken*, *Kurbağa*, *Yılan*, *Sümüklüböcek*) ve 4 boss.

<details>
<summary><b>Tüm 10 Dünya Yapısı</b></summary>

| Yapı | Öne Çıkanlar |
| :--- | :--- |
| **5 Büyük Köy** (`konoha`, `suna`, `kiri`, `kumo`, `iwa`) | Biyomuna uygun mimari, ferah sokaklar, her köye 3 ev varyantı, tek seferlik **İchiraku Ramen** (Konoha), köy ninjaları ve tüccarlar |
| **Uchiha Mabedi** (`uchiha_shrine`) | `37×28×37` dev mabet + `29×20×25` Torii avlusu, yüksek kontrastlı Uchiha amblemleri, Naka Taş Tableti mahzeni ve **Uchiha Tapınağı Muhafızı** bossu |
| **Akatsuki Mabedi** (`akatsuki_hideout`) | `39×28×39` dağ mağarası & Gedō Mazō konsey salonu, Beş Mühürlü kapı, 3 sandıklı gizli mahzen, 1 rastgele arketip Akatsuki bossu + 5 Kaçak Ninja |
| **Myōbokuzan Tapınağı** (`myobokuzan_shrine`) | Yüksek yayla kurbağa tapınağı, durgun su halkası ve **Kurbağa Bilge Sınav Ustası** |
| **Chūnin Sınav Arenası** (`chunin_arena`) | `360°` seyirci galerisi, Kage locası ve **Chūnin Sınav Şampiyonu** |
| **Son Vadi** (`valley_of_the_end`) | Yağmur ormanlarında 2x ölçekli dev kanyon, çok kademeli şelale, Hashirama & Madara heykelleri ve nehir |

</details>

---

## Sunucu Özelleştirme & Çoklu Dil

- **DataPack:** `data/narutomod/jutsus/*.json` ile jutsu dengesini, `data/narutomod/loot_modifiers/*.json` ile sandık ganimetlerini özelleştirin.
- **Koruma:** `/gamerule narutoJutsuGriefing false` + yerleşik C2S paket doğrulama ve rate-limiting.
- **8 Dil:** `en_us`, `tr_tr`, `de_de`, `es_es`, `fr_fr`, `ja_jp`, `pt_br`, `ru_ru` — **`769` anahtar** ile %100 eşitlik.

---

## Kaynaktan Derleme

- **Ön Koşullar:** `JDK 25` ve [`SekCLib 0.2.0+`](https://github.com/Hamza-Zengin/SekCLib) (GitHub Packages veya `../SekCLib && ./gradlew publishToMavenLocal -PisRelease=true`).

```bash
./gradlew checkAllAssets test runGameTestServer build
```

---

## Lisans & Katkılar

- **Lisans:** [MIT Lisansı](LICENSE) (detaylar: [`AUTHOR.MD`](AUTHOR.MD)). *Resmi olmayan, hayran yapımı bir moddur; Masashi Kishimoto, Shueisha, Studio Pierrot veya Bandai Namco ile bağlantılı değildir.*
- **Geliştiriciler:** **Hamza Zengin (Shiin)** (*26.3 NeoForge Port, Veri Odaklı Sistemler & Görsel Revizyon*) · **Alastair Hawkes (Sekwah41)** (*Orijinal Naruto Mod & SekCLib*).
