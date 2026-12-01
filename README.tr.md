# Naruto-Mod (Minecraft 26.3 NeoForge)

**🌐 Dil:** [🇬🇧 English](README.md) | **Türkçe**

[![Build and Release](https://github.com/Hamza-Zengin/Naruto-Mod/actions/workflows/gradle.yml/badge.svg)](https://github.com/Hamza-Zengin/Naruto-Mod/actions/workflows/gradle.yml)
[![Minecraft 26.3](https://img.shields.io/badge/Minecraft-26.3%20NeoForge-orange.svg?style=for-the-badge&logo=curseforge&logoColor=white)](https://github.com/Hamza-Zengin/Naruto-Mod)
[![Version](https://img.shields.io/badge/Version-0.1.0-blue.svg?style=for-the-badge)](https://github.com/Hamza-Zengin/Naruto-Mod/releases)
[![Java 25](https://img.shields.io/badge/Java-25-red.svg?style=for-the-badge&logo=openjdk&logoColor=white)](https://github.com/Hamza-Zengin/Naruto-Mod)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg?style=for-the-badge)](LICENSE)

![Naruto-Mod Banner](banner.jpg)

**Minecraft 26.3 NeoForge** için sıfırdan modernize edilmiş kapsamlı Naruto Shinobi Evreni modu. **7 ninja klanı**, **özel 3D modelli ve oyuncu katmanlı 47 veri odaklı jutsu**, **8 slotlu radyal jutsu çarkı**, **elementel savaş komboları**, **4 eklemli `128×128` Kuchiyose sözleşme çağırması**, **kademeli incelen gerçekçi 3D silahlar**, **2 yapı seti (`narutomod_villages` ve `narutomod_landmarks`) ile 10 dünya yapısı**, **17 özel shinobi/tüccar/boss/çağrı mobu (3 Akatsuki arketipi dahil)**, **15 shinobi görevi**, **31 başarım**, **28 özel ses (30 ses olayı)** ve sunucu dostu özelleştirme araçları sunar.

---

## 📋 Gereksinimler

- **Minecraft:** `26.3`
- **Mod Yükleyici:** `NeoForge 26.3.0.83+`
- **Zorunlu Kütüphane:** [`SekCLib 0.2.0+`](https://github.com/Hamza-Zengin/SekCLib)
- **Java:** `JDK 25`

---

## 🌟 Öne Çıkan Özellikler

### 🥋 Klanlar, Rütbe & Ustalık Sistemi
Ninja Menüsü (`J` tuşu) üzerinden klanınızı seçin, görevleri (`D`–`S`, `ANBU` ve `Kage` rütbe) tamamlayın ve shinobi rütbenizi yükseltin:
- **7 Klan:** Wandering Shinobi (+%20 Ustalık Kazancı, -%10 Çakra Maliyeti), Uchiha, Hyūga, Uzumaki, Nara, Senju, Kaguya.
- **Rütbe & Fiziksel Pasifler:** Akademi Öğrencisi → Genin → Chūnin → Jōnin → ANBU → Kage ilerlemesi; **15 shinobi görevi**, kilometre taşı odaklı ANBU/Kage sınavları, her rütbede dengeli fiziksel pasif bonuslar, her jutsu için Tier 1–5 ustalık ölçeklemesi ve rütbe/parşömen hibrit kilit açma sistemi.
- **Dinamik Jutsu Ansiklopedisi & Çark Dizilimi:** `NinjaMenuScreen` içinde her jutsu için canlı element, çakra maliyeti, bekleme süresi, temel hasar, kilit durumu ve 8 slotlu çark ataması.
- **Shinobi Başarım Ağacı:** Klan seçimi, ilk jutsu, çağırma sözleşmeleri, çakra kontrolü, element ustalığı, ANBU/Kage terfileri, Shinra Tensei ustalığı ve efsanevi boss zaferlerini takip eden **31 adımlı** özel advancement ağacı.

### 🌀 47 Jutsu, 3D Modeller & Oyuncu Katmanları, Kombolar & Parşömenler
- **8 Slotlu Radyal Jutsu Çarkı (`V` Tuşu) & Özel Dōjutsu Tuşu (`G`):** `V` tuşuna basılı tutarak 8 slotlu radyal çarktan hızlıca jutsu seçin, `G` tuşuyla kilidi açılmış Sharingan/Byakugan dōjutsularını doğrudan açıp kapatın.
- **Özel 3D Jutsu Modelleri & Oyuncu Avatar Katmanları:** Jutsular için çok parçalı animasyonlu 3D modeller ve parlayan katmanlar (`Kirin`, `Rasenshuriken`, `Hakke Kaiten` kubbesi, `Shadow Strangle` gölge kolları, `Deep Forest` kökleri, `Chakra Transfer` lotusu, `Hiraishin Lv.2` altın kesiği, `Shinra Tensei` şok küresi, dönen 3D `Bone Shrapnel` mızrakları ve fazlası), ayrıca **Zırhlı Susanoo** (`TOGGLE` 3D samuray avatarı + enerji kılıcı dalgası) ve **Byakugō Mührü** (parlayan alın elması & Yin vücut çizgileri) oyuncu katmanları.
- **5 Ana Element + Klan, Uzay-Zaman, Senjutsu, Tıbbi, ANBU & Kage Teknikleri:** Ateş (*Katon*), Su (*Suiton*), Yıldırım (*Raiton*), Rüzgar (*Fūton*), Toprak (*Doton*), Kekkei Genkai, Uçan Raijin (*Hiraishin*), Bilge Modu (*Sennin Mōdo*), destek/tıbbi teknikler ve ileri seviye ANBU/Kage teknikleri.
- **Elementel Savaş Komboları:** Savaş alanında aktif **Su + Yıldırım**, **Rüzgar + Ateş**, **Ateş + Toprak** ve **Toprak + Yıldırım** etkileşimleri.
- **İşlevsel & Kopyalama Parşömenleri:** Tier 4+ ustalığa ulaşılan klan dışı jutsuları `BlankJutsuScroll` ile parşömene aktarın; `SealedAmmoScroll` ile 64'e kadar Kunai/Senbon/Shuriken/Patlayıcı Kunai taşıyın; `clan_rebirth_scroll` ile klanınızı sıfırlayın; `shinobi_tracker_scroll` ile yapılar/köyler için Kaşif Haritası çıkarın ve `summoning_contract_scroll` ile Ninken/Kurbağa/Yılan/Sümüklüböcek sözleşmesi imzalayın.
- **Oynanış Hissi:** Duruma duyarlı saydamlaşan dinamik HUD, ekran ölçeğine uyumlu minimalist seçili jutsu rozeti, **28 özel ses (30 ses olayı)** (3'lü hızlı el mührü ses dizisi dahil), dinamik jutsu ışığı (`JutsuLightManager`) ve mikro ekran sarsıntısı.

<details>
<summary><b>📜 Tüm 47 Jutsu Listesini Görüntüle</b></summary>

| Kategori / Element | Jutsular |
| :--- | :--- |
| **Ateş (*Katon*)** | `Fireball` (`fireball` — *Gōkakyū*), `Phoenix Flower` (`phoenix_flower` — *Hōsenka*, 90° yaylı 4 ateş topu), `Ash Pile Burning` (`ash_pile_burning` — *Haisekishō*) |
| **Su (*Suiton*)** | `Water Bullet` (`water_bullet` — *Teppodama*), `Water Dragon` (`water_dragon` — *Suiryūdan*), `Water Encampment Wall` (`water_encampment_wall` — *Suijinheki*) |
| **Yıldırım (*Raiton*)** | `Chidori` (`chidori`), `Chidori Stream` (`chidori_stream` — *Chidori Nagashi*, ustalıkla uzayan elektrik alanı), `Kirin` (`kirin`) |
| **Rüzgar (*Fūton*)** | `Wind Breaker` (`wind_breaker` — *Toppa*), `Vacuum Spheres` (`vacuum_spheres` — *Shinkūgyoku*), `Rasenshuriken` (`rasenshuriken`) |
| **Toprak (*Doton*)** | `Mud Wall` (`mud_wall` — *Doryūheki*), `Earth Dragon Bullet` (`earth_dragon_bullet` — *Doryūdan*), `Stone Spikes` (`stone_spikes` — *Doryūsō*) |
| **Klan & Kekkei Genkai** | `Sharingan` (`sharingan`), `Amaterasu` (`amaterasu`), `Tsukuyomi` (`tsukuyomi`), `Susanoo Ribcage` (`susanoo_ribcage`), `Byakugan` (`byakugan`), `Hakke Kūshō` (`hakke_kusho`), `Hakke Kaiten` (`hakke_kaiten` — Hyūga), `Shadow Possession` (`shadow_possession` — *Kagemane*), `Kage Kubishibari` (`shadow_strangle` — Nara), `Wood Prison` (`wood_prison` — *Mokuton: Shichūrō*), `Mokuton: Jukai Kōtan` (`deep_forest_emergence` — Senju), `Bone Dance` (`bone_dance` — *Sawarabi no Mai*), `Teshi Sendan` (`digital_shrapnel` — Kaguya), `Adamantine Chains` (`adamantine_chains` — *Kongō Fūsa*), `Chakra Ten'i` (`chakra_transfer` — Uzumaki) |
| **Genel, Uzay-Zaman, Senjutsu, Tıbbi, ANBU & Kage** | `Chakra Charge` (`chakra_charge`), `Water Walk` (`water_walk`), `Leap` (`leap`, `X`), `Shadow Clone` (`shadow_clone` — *Kage Bunshin*), `Substitution` (`kawarimi`), `Rasengan` (`rasengan`), `Summoning` (`summoning` — *Kuchiyose*), `Hiraishin` (`hiraishin` — Uçan Raijin, Jōnin), `Hiraishin: Ni no Dan` (`hiraishin_level_two` — ANBU), `Byakugō no In` (`byakugo_seal` — ANBU), `Susanoo: Yoroi` (`armored_susanoo` — Kage), `Shinra Tensei` (`shinra_tensei` — Kage), `Sage Mode` (`sage_mode` — *Sennin Mōdo*, Jōnin), `Mystical Palm` (`mystical_palm` — *Shōsen*), `Chakra Scalpel` (`chakra_scalpel` — *Chakura no Mesu*), `Eight Gates` (`eight_gates` — *Hachimon Tonkō*), `Eight Gates Death` (`eight_gates_death` — *Hachimon: Shimon*) |

</details>

### ⚔️ Gerçekçi 3D Silahlar & Köy Zırh Setleri
- **Kademeli İncelen `64×64` 3D Silahlar:** `Kunai`, `Patlayıcı Kunai` (「爆」 parşömenli), `Hiraishin Kunai` (60 sn'lik uzay-zaman işareti), `Shuriken`, `Samehada` (kafatası dipçikli, bandajlı ve dikenli), `Çakra Bıçağı` (Asuma tarzı 4 halkalı Hien muşta bıçağı), `Kusanagi Kılıcı` (kavisli *sori* namlu & süslü *tsuba*), `Gunbai Uchiwa` (mermileri yansıtır & ateş toplarını güçlendirir) ve `ANBU Kılıcı` (sekizgen *tsuba* & *kissaki* uçlu *tanto*) — elde, yerde, eşya çerçevesinde ve fırlatıldığında tam 3D görünüm.
- **Efsanevi & Fırlatılabilir Silahlar:** `Kubikiribōchō` (hasar/öldürme ile kendi kendini onaran), `Kemik Kılıcı`, `Fūma Shuriken`, `Senbon`, `Patlayıcı Mühür`, `Sis Bombası` ve `Işık Bombası`.
- **Köy Zırhları & Pasif Bonuslar:** `5` Büyük Köyün **Kage Şapkası** (eşleşen elementte %-15 çakra maliyeti + Max Çakra) ve **Jōnin Yeleği** (-1 tick el mührü gecikmesi), **Savaşan Devletler Zırhı** (%-15 jutsu/patlama hasarı), **Bilge Pelerini (*Sage Cloak*)** (+%50 çakra yenilenmesi, +%12 Senjutsu hasarı & düşme hasarı bağışıklığı), **Akatsuki Pelerini**, **ANBU Zırhı** ve alın koruyucuları.

### 🏯 Dünya Üretimi (10 Yapı / 2 Yapı Seti) & Shinobi Ekosistemi (17 Yaşayan Mob)
- **2 Yapı Setine Ayrılmış 10 Dünya Yapısı:** Köyler (`narutomod_villages`) ve önemli yapılar (`narutomod_landmarks`) ayrı yerleşim ızgaralarıyla oluşur ve özel `narutomod:anchored_jigsaw` sistemiyle çevre arazi eğimine göre hizalanıp altlarına dinamik temel sütunları örülür.
- **17 Özel Yaşayan Mob Varlığı:**
  - **5 Köy Ninja Savunucusu:** `konoha_ninja`, `suna_ninja`, `kiri_ninja`, `kumo_ninja`, `iwa_ninja`
  - **5 Köy Tüccar Köylüsü:** `konoha_villager`, `suna_villager`, `kiri_villager`, `kumo_villager`, `iwa_villager` (7 ortak + 3 köye özel ticaret teklifi)
  - **7 Ek Shinobi, Boss, Çağrı & Klon Varlığı:** `village_ninja` (genel muhafız), `rogue_ninja` (Kaçak Ninja / Nukenin), `akatsuki_ninja` (**3 savaş arketipi ve özel karakter skinine** sahip Akatsuki S-Rütbe Kaçak Shinobi: *Alev İllüzyonisti*, *Gelgit Köpekbalığı* ve *Kil Fırtınası*), `chunin_champion` (Chūnin Sınav Şampiyonu bossu), `sage_trial_boss` (Myōbokuzan Tapınağı Kurbağa Bilge Sınav Ustası bossu), `shinobi_summon` (**4 eklemli `128×128` Kuchiyose sözleşme modeli** — *Ninken*, şişen boğaz keseli *Kurbağa*, 7 segmentli *Yılan* ve sallanan antenli/şifa auralı *Sümüklüböcek* — farklı hitbox'lar ve `%100 → %125` ustalık büyümesiyle) ve `shadow_clone` (Kage Bunshin)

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

Naruto-Mod, sunucu sahiplerinin modpack ve PvP/PvE dengesini kod değiştirmeden ayarlayabilmesi için veri odaklı tasarlanmıştır:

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

Tüm `8` dil dosyası (`en_us`, `tr_tr`, `de_de`, `es_es`, `fr_fr`, `ja_jp`, `pt_br`, `ru_ru`), `/naruto` komut çıktıları ve GUI menü sekmeleri dahil olmak üzere **`746` anahtar** ile %100 eşitliğe sahiptir.

---

## 🔧 Kaynaktan Derleme ve Geliştirme

### Ön Koşullar
- **Java:** `JDK 25` gereklidir (`java.toolchain.languageVersion = JavaLanguageVersion.of(25)`).
- **SekCLib (`0.2.0+`):** **GitHub Packages** veya **`mavenLocal()`** üzerinden çözülür (ikiden birini seçin):
  1. **Seçenek A — GitHub Packages (PAT):** `read:packages` yetkisine sahip bir GitHub Personal Access Token (PAT) bilgisini Gradle özellikleriyle (`~/.gradle/gradle.properties`: `gpr.user=<kullanıcı_adı>` ve `gpr.key=<token>`) veya ortam değişkenleriyle (`GITHUB_ACTOR` ve `GITHUB_TOKEN`) tanımlayın.
  2. **Seçenek B — Yerel `SekCLib` Derlemesi (`mavenLocal()`):** [`Hamza-Zengin/SekCLib`](https://github.com/Hamza-Zengin/SekCLib) deposunu (ör. `../SekCLib` dizinine) klonlayın ve Naruto-Mod'u derlemeden önce yerel Maven deposuna yayınlayın:
     ```bash
     git clone https://github.com/Hamza-Zengin/SekCLib.git ../SekCLib
     cd ../SekCLib && ./gradlew publishToMavenLocal -PisRelease=true
     ```

### Doğrulama, Testler ve Derleme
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

> **Changelog Notu:** `release-please` yalnızca İngilizce [`CHANGELOG.md`](CHANGELOG.md) dosyasını otomatik olarak günceller; Türkçe [`CHANGELOG.tr.md`](CHANGELOG.tr.md) dosyası elle güncellenmektedir.

---

## 📜 Lisans & Atıflar

- **Naruto-Mod:** [**MIT Lisansı**](LICENSE) ile lisanslanmıştır. Orijinal mod temelleri **Alastair Hawkes (Sekwah41)**'e, Minecraft 26.3+ NeoForge portu, yeniden yazılan sistemler ve yeni içerikler **Hamza Zengin**'e aittir. Ayrıntılar için [`LICENSE`](LICENSE) ve [`AUTHOR.MD`](AUTHOR.MD) dosyalarına bakın.
- **SekCLib (Bağımlılık):** [`SekCLib`](https://github.com/Hamza-Zengin/SekCLib) ayrı bir yardımcı kütüphane olarak **MIT Lisansı** ile lisanslanmıştır.

### ⚠️ Yasal Uyarı (Disclaimer)
*Naruto-Mod resmi olmayan, hayran yapımı bir Minecraft modudur; Masashi Kishimoto, Shueisha, Studio Pierrot, TV Tokyo, Viz Media veya Bandai Namco ile hiçbir bağlantısı, ortaklığı veya onayı yoktur. Tüm Naruto karakterleri, isimleri ve ilgili fikri mülkiyet hakları kendi sahiplerine aittir.*

---

## 👥 Geliştiriciler & Teşekkür

- **Hamza Zengin (Shiin)** — *Lead Developer & Maintainer (26.3 NeoForge Port, Data-Driven Sistemler & 3D Görsel Revizyon)*
- **Alastair Hawkes (Sekwah41)** — *Orijinal Naruto Mod & SekCLib*
