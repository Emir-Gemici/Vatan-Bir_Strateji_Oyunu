🇹🇷 **Türkçe** | [🇬🇧 English](README.en.md)

# VATAN: Tarihsel Strateji Simülasyonu (`v5.0.0 — Cinematic Experience`)

> **"Tarihi sadece okumayın, kararları siz verin."**

**VATAN**, Türk tarihinin kırılma noktalarını konu alan, kararlarınızla olayların seyrine ve karakter ilişkilerine yön verdiğiniz tarihsel strateji simülasyonudur. **Orijinal `Beta V3.0` sürümü hiç yapay zekâ kullanılmadan el emeğiyle Java'da yazılmış ve 5 yıldız almıştır**; tek bir byte değiştirilmeden `orijinal-v3` dalı, `v3.0-orijinal` etiketi ve `VatanBetaV3.0.exe` arşivinde anı olarak korunmaktadır. Ayrıca **`v4.8.0`** (`main` dalı) korunmaktadır. **`v5.0.0`** (`v5-cinematic` dalı) bu mirası bozmadan özgün yağlıboya sanat yönetimi, 5 döneme özel 3D mimari, karakter güveni & gecikmeli yankı sistemi, 3 turlu diplomatik müzakere, akış şeması checkpoint tekrarı ve **9 eksenli gerçekçilik kalite kapısı**yla sinematik bir deneyime taşır.

---

## Ekran Görüntüleri

| Ana Menü (Hero Kartları & 5 Bölüm) | Chapter 1 Sinematik Açılış (Ken Burns) |
|---|---|
| ![Ana Menü](docs/screenshots/menu.png) | ![Ch1 Açılış](docs/screenshots/ch1_intro.png) |

| Chapter 1: Şehzade Mustafa (1080p) | Diplomatik Müzakere Mini Oyunu |
|---|---|
| ![Chapter 1](docs/screenshots/ch1_warroom.png) | ![Diplomatik Müzakere](docs/screenshots/negotiation.png) |

| Chapter 3: Enver Paşa (3D Sefer Alayı & 12 Stat) | Chapter 5: Hakkari SRTM Dağları (Modern Karakol) |
|---|---|
| ![Chapter 3](docs/screenshots/ch3_warroom.png) | ![Chapter 5](docs/screenshots/ch5_hakkari.png) |

| Karar Akış Şeması & Checkpoint Tekrarı | 3D Tarihî Atlas (WGS84 & Haversine İntikal) |
|---|---|
| ![Karar Akış Şeması](docs/screenshots/flowchart.png) | ![3D Tarihî Atlas](docs/screenshots/atlas3d.png) |

---

## Orijinal `v3.0` vs `v5.0.0` (`v5-cinematic`)

| Özellik | Orijinal `Beta V3.0` (`orijinal-v3`) | Güncel `v5.0.0` (`v5-cinematic`) |
|---|---|---|
| Geliştirme Yöntemi | %100 el emeği (AI öncesi) | Orijinal çekirdek korundu + `v5.0` sinematik katman |
| Oynanabilir Bölüm | 2 / 5 (Ch3, Ch5) | **5 / 5** (Ch1–Ch5 — **127 olay**) |
| Görsel & Sanat | ANSI renkli terminal | **14 özgün yağlıboya illüstrasyon** (key art, bölüm bannerları, **9 portre**)* + JavaFX 21 3D + `--cli` |
| 3D Harita & Mimari | Metin tabanlı bölge puanları | **NASA SRTM / GEBCO DEM + Natural Earth 1:50m/1:10m**, DEM bump-map kabartma, **5 döneme özgü 3D mimari** (taş kale → telgraf konağı → tabya → bazalt kale → modern beton karakol/helipad), Haversine mesafe & dönem intikal süresi |
| Hikâye & Nedensellik | Doğrusal metin akışı | **Karakter güveni (`-100..+100`)**, `DialogueVariant` hafızası, `DelayedConsequence` ("Geçmişin Yankısı"), **`CausalityEntry` Nedensellik Defteri**, kritik karar vurgusu, alternatif tarih sapma kaydı (`divergenceTurn`) |
| Oynanış & Etkileşim | Yalnız klavye numara | **3 turlu Diplomatik Müzakere mini oyunu**, stratejik emirler (fırsat maliyetli), `WASD`/Ok kamera, `R`/`F`, `F3` telemetri, `F10` sekmeli Ayarlar, canlı **TR/EN** geçişi, `--demo` modu |
| Karar Ağacı & Tekrar | Yok | Etkileşimli **Karar Akış Şeması + Düğüm İnceleyici + Checkpoint'ten Yeniden Oyna** (`checkpoints/`) |
| Ses & Mikser | Ch3 ve Ch5 | Ch3/Ch5 + **45 yeni Türkçe seslendirme** + **bağımsız Müzik/Seslendirme/SFX ses mikseri** & yumuşak fade |
| Kaydet / Yükle | Yok | **Atomik JSON Save/Load** (`slot1`–`slot3`, `autosave`, `saveExecutor` arka plan yazımı) + Vekayiname |
| Gerçekçilik & Ajanlar | Yok | **4 kalıcı stüdyo ajanı** + **9 Eksenli Gerçekçilik Kalite Kapısı** ([REALISM_AUDIT.md](docs/REALISM_AUDIT.md)) |
| Otomatik Test & CI | Yok | **93 JUnit 5 testi** (`en_US` + `tr-TR` locale matrisi; sıfır hata) |
| Dağıtım | Haricî bağlantı | **Fat JAR + tek dosya Windows x64 EXE** (gömülü Java 21 + BOM'suz SHA-256) |

*\*`ch3_banner.jpg`, görsel üretim kotası (`HTTP 429`) nedeniyle `vatan_keyart.jpg` üzerinden kızıl tonlu kırpma olarak üretilmiştir; ayrıntılar [ASSET_LICENSES.md](docs/ASSET_LICENSES.md) dosyasındadır.*

---

## Oynanabilir Bölümler (5/5 Aktif)

| Bölüm | Tarihsel Figür | Dönem | Altyapı | İçerik |
|---|---|---|---|---|
| **Chapter 1** | **Şehzade Mustafa** | 1541–1553 | JSON `ScenarioEngine` | 15 olay • 4 son • 4 ilişki & gecikmeli yankılar |
| **Chapter 2** | **Sultan II. Abdülhamid** | 1876–1908 | JSON `ScenarioEngine` | 15 olay • 4 son • Turn-aware danışman unvanları & denge |
| **Chapter 3** | **Enver Paşa** | 1912–1922 | Orijinal + 3D Köprü | 65 olay • 6 rota • `TURN:11/22/55` checkpoint |
| **Chapter 4** | **Kazım Karabekir** | 1919–1921 | JSON `ScenarioEngine` | 15 olay • 4 son • Doğu Cephesi & Kafkas dengesi |
| **Chapter 5** | **Osman Pamukoğlu** | 1993–1995 | Orijinal + 3D Köprü | 17 olay • 7 son • `TURN:3` checkpoint & SRTM Hakkari |

---

## Yazılım Mimarisi

```mermaid
flowchart TD
    UI["VatanFxApplication (JavaFX 21 3D)<br/>Hero Menu • Intro Swoop • Negotiation • Flowchart • Atlas • F10 Settings • F3 Telemetry"]
    CLI["CliGameUI (--cli / Jansi)"]
    BRIDGE["GameUI Soyutlama Katmanı (CAS resetIfActive)"]
    ENGINE["ScenarioEngine (Ch1, Ch2, Ch4 JSON)<br/>Relationships • DialogueVariant • DelayedConsequence • Divergence"]
    CLASSIC["Orijinal Bölümler (Ch3: 65 olay, Ch5: 17 olay)"]
    MAP["WarMap3DView • 5-Era Architecture • Bump Maps • MaterialPool<br/>DigitalTwinTerrainLoader (Önbellekli) • TerrainMeshBuilder (Zero-Alloc)"]
    GEO["HistoricalGazetteer (WGS84 / Haversine / Period Travel Time)<br/>WarMapLayout (Locale-Bağımsız) • RegionFocusDetector"]
    GAMEPLAY["DiplomaticNegotiationEngine • CausalityEntry • FlowchartModel<br/>AdvisorCouncil (Turn-Aware) • CommandActionEngine • HistoricalQuizBank"]
    PERSIST["SaveManager (Atomik JSON + checkpoints/) • ProfileManager (Thread-Safe)<br/>MuzikKutusu (Mixer + Fade) • UiSoundEffects (SFX Volume)"]

    UI --> BRIDGE
    CLI --> BRIDGE
    BRIDGE --> ENGINE
    BRIDGE --> CLASSIC
    UI --> MAP
    MAP --> GEO
    ENGINE --> GAMEPLAY
    CLASSIC --> GAMEPLAY
    ENGINE --> PERSIST
    CLASSIC --> PERSIST
    UI --> PERSIST
```

---

## Ölçülen Test ve Performans Sonuçları (`v5.0.0`)

### JUnit 5 Doğrulama (`en_US` ve `tr-TR` Locale Matrisi)
- **Toplam:** **`93 / 93`** test **BAŞARILI** (`0` başarısız, `0` hata, `0` atlandı) — hem `en_US` hem `tr-TR` yerel ayarında.
- **Yeni v5 Test Sınıfları:** `RealismAndConsistencyAuditTest` (7), `RelationshipAndConsequenceTest` (5), `DiplomaticNegotiationTest` (4), `UiI18nAndAudioMixerTest` (2), `FlowchartCheckpointTest` (1), `AssetIntegrityV5Test` (2).

### 3D Harekat Odası Kararlı-Durum Ölçümleri (`--perf-probe`, 1,5 sn JIT Isınma Sonrası)
**Ortam:** Windows 11 • JDK `21.0.11` • JavaFX `21.0.5` • **`com.sun.prism.d3d.D3DPipeline`** (donanım hızlandırmalı Direct3D).

| Bölüm | Kalite | Köşe (Vertices) | Üçgen (Triangles) | FPS | Ort. Kare (ms) | p95 Kare (ms) | Arazi İnşa (ms) | JVM Heap (MB) | CPU (ms / 2,4s) |
|---|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Ch1 | `LOW` *(30 FPS sınırı)* | 2.928 | 5.640 | 31,43 | 32,00 | 33,75 | 0,07 *(önbellek)* | 83,11 | 1.656 |
| Ch1 | `MEDIUM` *(4× az üçgen)* | 6.461 | 12.600 | **62,45** | **16,10** | **16,85** | 0,09 *(önbellek)* | 84,15 | 1.250 |
| Ch1 | `HIGH` | 25.200 | 49.762 | **62,29** | **16,11** | 17,20 | **0,05** *(önbellek)* | **80,45** | **765** |
| Ch5 | `HIGH` | 17.600 | 34.662 | **61,96** | **16,44** | 17,06 | 39,55 *(ilk yükleme)* | **97,49** | **562** |

- **Tepe İşletim Sistemi Bellek Kullanımı (Working Set RSS):** **`680,50 MB`** (`v4.8.0`: `678,14 MB` — yağlıboya görseller, bump map'ler ve 5 dönemlik 3D mimariye rağmen yalnızca `+2,36 MB`).
- **Heap & CPU Optimizasyonu:** `TerrainMeshBuilder.buildBumpMap` zero-alloc `pw.setArgb(...)` ve `WarMap3DView.updateFloatingLabels()` ön-ayrılmış tamponu sayesinde `Ch1 HIGH` heap kullanımı **`171,28 MB` → `80,45 MB` (-%53)**, CPU süresi **`1.296 ms` → `765 ms` (-%41)** düştü.

---

## Kurulum, Derleme ve Windows Tek-EXE Paketleme

```powershell
# JUnit 5 testleri + çalıştırılabilir fat JAR (JDK 21 LTS gerekli)
.\mvnw.cmd -B clean verify

# 3D Harekat Odası (varsayılan masaüstü modu)
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.0.0.jar

# Ücretsiz demo görünümü (Ch1 açık, diğerleri rozetli)
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.0.0.jar --demo

# Klasik renkli terminal modu
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.0.0.jar --cli

# Kendi kendini doğrulayan Windows x64 tek dosya EXE + BOM'suz SHA-256 üretimi
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\package-windows.ps1
```

### Önemli Teknik ve Ticari Bildirimler
- **Kod imzası yoktur (unsigned):** EXE henüz EV/OV sertifikasıyla imzalanmadığından Windows SmartScreen "Bilinmeyen yayımcı" uyarısı gösterebilir; çalıştırmadan önce SHA-256 özetini doğrulayın.
- **Eski `v3.0` Ses Lisansları:** Orijinal `v3.0` kök MP3 dosyalarının ticari lisans belgeleri depoda yer almamaktadır; ticari Steam yayını öncesinde temizlenmesi/değiştirilmesi gerekir ([ASSET_LICENSES.md](docs/ASSET_LICENSES.md)).

---

## Dokümantasyon ve Planlama Belgeleri
- [REALISM_AUDIT.md](docs/REALISM_AUDIT.md) — 5 bölüm, doğrulanmış kaynaklar, 9 eksenli gerçekçilik kalite kapısı
- [V5_AUDIT_BASELINE.md](docs/V5_AUDIT_BASELINE.md) — `v4.8.0` başlangıç denetimi
- [ENGINE_ANALYSIS.md](docs/ENGINE_ANALYSIS.md) — JavaFX 21 vs jMonkeyEngine / LWJGL değerlendirmesi
- [ASSET_LICENSES.md](docs/ASSET_LICENSES.md) — Görsel/ses varlık lisans kaydı
- [STEAM_STORE_PAGE.md](docs/store/STEAM_STORE_PAGE.md) & [STEAM_TECHNICAL_ROADMAP.md](docs/store/STEAM_TECHNICAL_ROADMAP.md) — Steam hazırlık paketi

---

## Korunan Anı Dalları ve Arşiv

| Dal / Etiket | Commit | Durum |
|---|---|---|
| `orijinal-v3` | `b9b9fe5609671a2201d80b189338a0b78a78c91b` | Dokunulmaz AI öncesi orijinal **Beta V3.0** |
| `v3.0-orijinal` | `b9b9fe5609671a2201d80b189338a0b78a78c91b` | Dokunulmaz anı etiketi |
| `main` (`v4.8.0`) | `6b7a89eabb1fb821c8011e48b14c4abf2889de43` | Kararlı `v4.8.0` hattı (onay olmadan değiştirilmedi) |
| `v5-cinematic` | yerel çalışma dalı | **`v5.0.0 — Cinematic Experience`** |

---

*Tarihe ve emeğe saygıyla.*
