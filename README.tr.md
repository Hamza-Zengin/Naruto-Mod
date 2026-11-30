# Naruto-Mod (Minecraft 26.3 NeoForge)

**🌐 Dil:** [🇬🇧 English](README.md) | **Türkçe**

[![Build and Release](https://github.com/Hamza-Zengin/Naruto-Mod/actions/workflows/gradle.yml/badge.svg)](https://github.com/Hamza-Zengin/Naruto-Mod/actions/workflows/gradle.yml)
[![Minecraft 26.3](https://img.shields.io/badge/Minecraft-26.3%20NeoForge-orange.svg?style=for-the-badge&logo=curseforge&logoColor=white)](https://github.com/Hamza-Zengin/Naruto-Mod)
[![Version](https://img.shields.io/badge/Version-0.1.0-blue.svg?style=for-the-badge)](https://github.com/Hamza-Zengin/Naruto-Mod/releases)
[![Java 25](https://img.shields.io/badge/Java-25-red.svg?style=for-the-badge&logo=openjdk&logoColor=white)](https://github.com/Hamza-Zengin/Naruto-Mod)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg?style=for-the-badge)](LICENSE)

![Naruto-Mod Banner](banner.jpg)

**Minecraft 26.3 NeoForge** için sıfırdan modernize edilmiş kapsamlı Naruto Shinobi Evreni modu. **7 ninja klanı**, **38 veri odaklı jutsu**, **8 slotlu radyal jutsu çarkı**, **elementel savaş komboları**, **kademeli incelen gerçekçi 3D silahlar**, **5 Büyük Shinobi Köyü ile 10 dünya yapısı**, **16 özel shinobi/tüccar/boss/düşman mobu** ve sunucu dostu özelleştirme araçları sunar.

---

## 📋 Gereksinimler

- **Minecraft:** `26.3`
- **Mod Yükleyici:** `NeoForge 26.3.0.83+`
- **Zorunlu Kütüphane:** [`SekCLib 0.2.0+`](https://github.com/Hamza-Zengin/SekCLib)
- **Java:** `JDK 25`

---

## 🌟 Öne Çıkan Özellikler (v0.1.0)

### 🥋 Klanlar, Rütbe & Ustalık Sistemi
Ninja Menüsü (`J` tuşu) üzerinden klanınızı seçin, görevleri (`D`–`S` rütbe) tamamlayın ve shinobi rütbenizi yükseltin:
- **7 Klan:** Wandering Shinobi, Uchiha, Hyūga, Uzumaki, Nara, Senju, Kaguya.
- **Rütbe & Fiziksel Pasifler:** Akademi Öğrencisi → Genin → Chūnin → Jōnin → ANBU → Kage ilerlemesi; her rütbede dengeli fiziksel pasif bonuslar, her jutsu için Tier 1–5 ustalık ölçeklemesi ve rütbe/parşömen hibrit kilit açma sistemi.
- **Dinamik Jutsu Ansiklopedisi & Çark Dizilimi:** `NinjaMenuScreen` içinde her jutsu için canlı element, çakra maliyeti, bekleme süresi, temel hasar, kilit durumu ve 8 slotlu çark ataması.
- **Shinobi Başarım Ağacı:** Klan seçimi, ilk jutsu, çakra kontrolü, element ustalığı, rütbe ilerlemesi ve efsanevi boss zaferlerini takip eden 27 adımlı özel advancement ağacı.

### 🌀 38 Jutsu, Radyal Çark, Elementel Kombolar & Parşömen Sistemi
- **8 Slotlu Radyal Jutsu Çarkı (`V` Tuşu) & Özel Dōjutsu Tuşu (`G`):** `V` tuşuna basılı tutarak 8 slotlu radyal çarktan hızlıca jutsu seçin, `G` tuşuyla kilidi açılmış Sharingan/Byakugan dōjutsularını doğrudan açıp kapatın.
- **5 Ana Element + Klan, Uzay-Zaman, Senjutsu & Tıbbi Teknikler:** Ateş (*Katon*), Su (*Suiton*), Yıldırım (*Raiton*), Rüzgar (*Fūton*), Toprak (*Doton*), Kekkei Genkai, Uçan Raijin (*Hiraishin*), Bilge Modu (*Sennin Mōdo*) ve destek/tıbbi teknikler.
- **Elementel Savaş Komboları:** Savaş alanında aktif **Su + Yıldırım**, **Rüzgar + Ateş**, **Ateş + Toprak** ve **Toprak + Yıldırım** etkileşimleri.
- **Jutsu Kopyalama & Mühürlü Cephane:** Tier 4+ ustalığa ulaşılan klan dışı jutsuları `BlankJutsuScroll` ile parşömene aktarın; `SealedAmmoScroll` ile 64'e kadar Kunai/Senbon/Shuriken/Patlayıcı Kunai taşıyın.
- **Oynanış Hissi:** Duruma duyarlı saydamlaşan dinamik HUD, ekran ölçeğine uyumlu minimalist seçili jutsu rozeti, 3'lü hızlı el mührü ses dizisi ve mikro ekran sarsıntısı.

<details>
<summary><b>📜 Tüm 38 Jutsu Listesini Görüntüle</b></summary>

| Kategori / Element | Jutsular |
| :--- | :--- |
| **Ateş (*Katon*)** | `Fireball` (`fireball` — *Gōkakyū*), `Phoenix Flower` (`phoenix_flower` — *Hōsenka*, 90° yaylı 4 ateş topu), `Ash Pile Burning` (`ash_pile_burning` — *Haisekishō*) |
| **Su (*Suiton*)** | `Water Bullet` (`water_bullet` — *Teppodama*), `Water Dragon` (`water_dragon` — *Suiryūdan*), `Water Encampment Wall` (`water_encampment_wall` — *Suijinheki*) |
| **Yıldırım (*Raiton*)** | `Chidori` (`chidori`), `Chidori Stream` (`chidori_stream` — *Chidori Nagashi*, ustalıkla uzayan elektrik alanı), `Kirin` (`kirin`) |
| **Rüzgar (*Fūton*)** | `Wind Breaker` (`wind_breaker` — *Toppa*), `Vacuum Spheres` (`vacuum_spheres` — *Shinkūgyoku*), `Rasenshuriken` (`rasenshuriken`) |
| **Toprak (*Doton*)** | `Mud Wall` (`mud_wall` — *Doryūheki*), `Earth Dragon Bullet` (`earth_dragon_bullet` — *Doryūdan*), `Stone Spikes` (`stone_spikes` — *Doryūsō*) |
| **Klan & Kekkei Genkai** | `Sharingan` (`sharingan`), `Amaterasu` (`amaterasu`), `Tsukuyomi` (`tsukuyomi`), `Susanoo Ribcage` (`susanoo_ribcage`), `Byakugan` (`byakugan`), `Hakke Kūshō` (`hakke_kusho`), `Shadow Possession` (`shadow_possession` — *Kagemane*), `Wood Prison` (`wood_prison` — *Mokuton: Shichūrō*), `Bone Dance` (`bone_dance` — *Sawarabi no Mai*), `Adamantine Chains` (`adamantine_chains` — *Kongō Fūsa*) |
| **Genel, Uzay-Zaman, Senjutsu & Tıbbi** | `Chakra Charge` (`chakra_charge`), `Water Walk` (`water_walk`), `Leap` (`leap`, `X`), `Shadow Clone` (`shadow_clone` — *Kage Bunshin*), `Substitution` (`kawarimi`), `Rasengan` (`rasengan`), `Summoning` (`summoning` — *Kuchiyose*), `Hiraishin` (`hiraishin` — aktif `Hiraishin Kunai` işaretine anlık uzay-zaman ışınlanması, Jōnin), `Sage Mode` (`sage_mode` — *Sennin Mōdo*, Kurbağa Bilge Sınavını geçerek açılan odaklı Doğa Enerjisi tekniği, Jōnin), `Mystical Palm` (`mystical_palm` — *Shōsen*), `Chakra Scalpel` (`chakra_scalpel` — *Chakura no Mesu*), `Eight Gates` (`eight_gates` — *Hachimon Tonkō*), `Eight Gates Death` (`eight_gates_death` — *Hachimon: Shimon*) |

</details>

### ⚔️ Gerçekçi 3D Silahlar & Köy Zırh Setleri
- **Kademeli İncelen `64×64` 3D Silahlar:** `Kunai`, `Patlayıcı Kunai` (「爆」 parşömenli), `Hiraishin Kunai` (60 sn'lik uzay-zaman işareti), `Shuriken`, `Samehada` (kafatası dipçikli, bandajlı ve dikenli), `Çakra Bıçağı` (Asuma tarzı 4 halkalı Hien muşta bıçağı), `Kusanagi Kılıcı` (kavisli *sori* namlu & süslü *tsuba*), `Gunbai Uchiwa` (mermileri yansıtır & ateş toplarını güçlendirir) ve `ANBU Kılıcı` (sekizgen *tsuba* & *kissaki* uçlu *tanto*) — elde, yerde, eşya çerçevesinde ve fırlatıldığında tam 3D görünüm.
- **Efsanevi & Fırlatılabilir Silahlar:** `Kubikiribōchō` (hasar/öldürme ile kendi kendini onaran), `Kemik Kılıcı`, `Fūma Shuriken`, `Senbon`, `Patlayıcı Mühür`, `Sis Bombası` ve `Işık Bombası`.
- **Köy Zırhları & Pasif Bonuslar:** `5` Büyük Köyün **Kage Şapkası** (eşleşen elementte %-15 çakra maliyeti + Max Çakra) ve **Jōnin Yeleği** (-1 tick el mührü gecikmesi), **Savaşan Devletler Zırhı** (%-15 jutsu/patlama hasarı), **Bilge Pelerini (*Sage Cloak*)** (+%50 çakra yenilenmesi, +%12 Senjutsu hasarı & düşme hasarı bağışıklığı), **Akatsuki Pelerini**, **ANBU Zırhı** ve alın koruyucuları.

### 🏯 Dünya Üretimi (10 Yapı) & Shinobi Ekosistemi (16 Yaşayan Mob)
- **Birbirine Bitişmeyen 10 Dünya Yapısı:** Tüm yapılar tek bir [`narutomod_structures.json`](src/main/resources/data/narutomod/worldgen/structure_set/narutomod_structures.json) yerleşim ızgarasında (`spacing: 49`, `separation: 24` chunk = minimum `384` blok mesafe) oluşur ve özel `narutomod:anchored_jigsaw` sistemiyle çevre arazi eğimine göre hizalanıp altlarına dinamik temel sütunları örülür.
- **16 Özel Yaşayan Mob Varlığı:**
  - **5 Köy Ninja Savunucusu:** `konoha_ninja`, `suna_ninja`, `kiri_ninja`, `kumo_ninja`, `iwa_ninja`
  - **5 Köy Tüccar Köylüsü:** `konoha_villager`, `suna_villager`, `kiri_villager`, `kumo_villager`, `iwa_villager` (7 ortak + 3 köye özel ticaret teklifi)
  - **6 Ek Shinobi, Boss & Klon Varlığı:** `village_ninja` (genel muhafız), `rogue_ninja` (Kaçak Ninja / Nukenin), `akatsuki_ninja` (Akatsuki S-Rütbe Kaçak Shinobi), `chunin_champion` (Chūnin Sınav Şampiyonu bossu), `sage_trial_boss` (Myōbokuzan Tapınağı Kurbağa Bilge Sınav Ustası bossu) ve `shadow_clone` (Kage Bunshin)

<details>
<summary><b>🗺️ Tüm 10 Dünya Yapısını Görüntüle</b></summary>

| Yapı | Açıklama |
| :--- | :--- |
| **Konoha Köyü** (`konoha_village`) | Hokage Köşkü/Meydanı, tek seferlik **İchiraku Ramen**, eğitim alanı, dōjō, iç mekan aydınlatmaları ve Konoha ninja/tüccarları |
| **Suna, Kiri, Kumo, Iwa Köyleri** | Her biri kendi biyomuna uygun mimariye, köy ninjalarına ve köye özel ticaret sunan tüccar köylülere sahip 4 büyük köy |
| **Son Vadi** (`valley_of_the_end`) | Yağmur ormanı biyomlarında araziye yumuşak geçişle oluşan 2x ölçekli 6 parçalı dev kanyon kompleksi (çok kademeli şelale, Hashirama & Madara obeliskleri, nehir ve organik kanyon duvarları) |
| **Chūnin Sınav Arenası** (`chunin_arena`) | Yükseltilmiş `360°` seyirci galerisi, tribün oturakları, 2 katlı Kage locası ve **Chūnin Sınav Şampiyonu** boss karşılaşması |
| **Myōbokuzan & Uchiha Tapınakları** | Kurbağa Bilge tapınağı (`myobokuzan_shrine`, **Kurbağa Bilge Sınav Ustası** içerir) ve Uchiha taş tablet tapınağı (`uchiha_shrine`) |
| **Akatsuki Sığınağı** (`akatsuki_hideout`) | Tek seferlik kalıcı **2 Akatsuki Üyesi + 5 Kaçak Ninja** savunucusu barındıran ritüel mağarası |

</details>

---

## 🛠️ Sunucu Yöneticileri İçin Özelleştirme

Naruto-Mod v0.1.0, sunucu sahiplerinin modpack ve PvP/PvE dengesini kod değiştirmeden ayarlayabilmesi için veri odaklı tasarlanmıştır:

1. **DataPack Jutsu Dengeleme (`data/narutomod/jutsus/*.json`):**
   Her jutsu'nun `chakra_cost`, `stamina_cost`, `cooldown_ticks`, `base_damage`, `requiredRank` (camelCase) ve `extra_params` değerlerini DataPack ile geçersiz kılabilirsiniz. Değerler sunucudan istemcilere otomatik senkronize edilir.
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
   Sandık ganimet tablolarına düşen parşömen/eşya olasılıkları (`chance`, `min_count`, `max_count`, `target_loot_tables`) 16 JSON dosyasıyla yönetilir.
3. **Griefing & Alan Koruma (`narutoJutsuGriefing`):**
   Jutsuların bloklara zarar vermesini kontrol etmek için:
   ```mcfunction
   /gamerule narutoJutsuGriefing false
   ```
   Ayrıca sunucu tarafında C2S paket doğrulama ve rate-limiting yerleşik olarak aktiftir.

---

## 🌐 Çoklu Dil Desteği

Tüm `8` dil dosyası (`en_us`, `tr_tr`, `de_de`, `es_es`, `fr_fr`, `ja_jp`, `pt_br`, `ru_ru`), `/naruto` komut çıktıları ve GUI menü sekmeleri dahil olmak üzere **`678` anahtar** ile %100 eşitliğe sahiptir.

---

## 🔧 Geliştirme ve Derleme

```bash
# Varlık, model, ses ve dil bütünlüğü doğrulama betikleri:
python3 scripts/check_model_parts.py
python3 scripts/check_lang.py
python3 scripts/check_sounds.py
python3 scripts/check_item_models.py
python3 scripts/check_unused_textures.py

# Testler, GameTest sunucusu ve üretim JAR derlemesi (build/libs/ altında oluşur):
./gradlew test
./gradlew runGameTestServer
./gradlew clean build
```

---

## 📜 Lisans & Atıflar

- **Naruto-Mod:** [**MIT Lisansı**](LICENSE) ile lisanslanmıştır. Orijinal mod temelleri **Alastair Hawkes (Sekwah41)**'e, Minecraft 26.3+ NeoForge portu, yeniden yazılan sistemler ve yeni içerikler **Hamza Zengin**'e aittir. Ayrıntılar için [`LICENSE`](LICENSE) ve [`AUTHOR.MD`](AUTHOR.MD) dosyalarına bakın.
- **SekCLib (Bağımlılık):** [`SekCLib`](https://github.com/Hamza-Zengin/SekCLib) ayrı bir yardımcı kütüphane olarak **MIT Lisansı** ile lisanslanmıştır.

### ⚠️ Yasal Uyarı (Disclaimer)
*Naruto-Mod resmi olmayan, hayran yapımı bir Minecraft modudur; Masashi Kishimoto, Shueisha, Studio Pierrot, TV Tokyo, Viz Media veya Bandai Namco ile hiçbir bağlantısı, ortaklığı veya onayı yoktur. Tüm Naruto karakterleri, isimleri ve ilgili fikri mülkiyet hakları kendi sahiplerine aittir.*

---

## 👥 Geliştiriciler & Teşekkür

- **Hamza Zengin (Shiin)** — *Lead Developer & Maintainer (26.3 NeoForge Port, Data-Driven Sistemler & v0.1.0 Revizyonu)*
- **Alastair Hawkes (Sekwah41)** — *Orijinal Naruto Mod & SekCLib*
