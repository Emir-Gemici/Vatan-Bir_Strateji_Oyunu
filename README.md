🇹🇷 **Türkçe** | [🇬🇧 English](README.en.md)

# VATAN: Tarihsel Strateji Simülasyonu (`v5.1.0 — Professional Game Experience`)

> **"Tarihi sadece okumayın, kararları siz verin."**

**VATAN**, Türk tarihinin kırılma noktalarını konu alan, kararlarınızla olayların seyrine ve karakter ilişkilerine yön verdiğiniz tarihsel strateji simülasyonudur. **Orijinal `Beta V3.0` sürümü hiç yapay zekâ kullanılmadan el emeğiyle Java'da yazılmış ve 5 yıldız almıştır**; tek bir byte değiştirilmeden `orijinal-v3` dalı, `v3.0-orijinal` etiketi ve `VatanBetaV3.0.exe` arşivinde anı olarak korunmaktadır. Ayrıca kararlı **`v4.8.0`** (`main` dalı) ve **`v5.0.0`** (`8037ab1`) korunmaktadır. **`v5.1.0`** (`v5-cinematic` dalı) bu mirası bozmadan toplu 3D ormanlar/tarihî yollar, obsidiyen-ceviz kaide, canlı duygu portreleri, tam ekran **Sinematik Diyalog (`C`)**, **`16:10` (`2560×1600`, `1920×1200`) / `16:9` / `21:9` ekran ayarları**, 5 bölüm anlatı eşliği, kişilik sahibi uyarlanabilir müzakere ve **`-Pcommercial-clean`** ticari temiz ses yapısıyla profesyonel bir deneyime taşır.

---

## Ekran Görüntüleri (`v5.1.0`)

| Ana Menü (`2560×1600` • `16:10`) | Tam Ekran Sinematik Diyalog (`C`) |
|---|---|
| ![Ana Menü 2560x1600](docs/screenshots/menu_2560x1600.png) | ![Sinematik Diyalog](docs/screenshots/cinematic_ch1.png) |

| Chapter 1: Şehzade Mustafa (3D Orman, Yol & 4 Minareli Payitaht) | Diplomatik Müzakere (4 Duruş & Kişilik Sistemi) |
|---|---|
| ![Chapter 1](docs/screenshots/ch1_warroom.png) | ![Diplomatik Müzakere](docs/screenshots/negotiation.png) |

| Chapter 3: Enver Paşa (3D Sefer Alayı & 12 Stat) | Chapter 5: Hakkari SRTM Dağları (Radom & Helipad Üssü) |
|---|---|
| ![Chapter 3](docs/screenshots/ch3_warroom.png) | ![Chapter 5](docs/screenshots/ch5_hakkari.png) |

| Karar Akış Şeması (Yakınlaştırma / Checkpoint) | Ekran & Çözünürlük Ayarları (`16:10 / 16:9 / 21:9`) |
|---|---|
| ![Karar Akış Şeması](docs/screenshots/flowchart.png) | ![Ekran Ayarları](docs/screenshots/settings_display.png) |

| 3D Tarihî Atlas (WGS84, Orman & Haversine İntikal) | — |
|---|---|
| ![3D Tarihî Atlas](docs/screenshots/atlas3d.png) | |

---

## Orijinal `v3.0` vs `v5.0.0` vs `v5.1.0` (`v5-cinematic`)

| Özellik | Orijinal `Beta V3.0` (`orijinal-v3`) | `v5.0.0` (`8037ab1`) | Güncel `v5.1.0` (`v5-cinematic`) |
|---|---|---|---|
| Oynanabilir Bölüm | 2 / 5 (Ch3, Ch5) | 5 / 5 (127 olay) | **5 / 5 (127 olay)** — Ch3/Ch5 stat matematiği dokunulmadı |
| 3D Harita & Mimari | Metin tabanlı | 5-dönem mimari, bump map | **Obsidiyen & ceviz kaide**, **toplu `TriangleMesh` orman (`75`/`32`/`0`) & tarihî yol/demiryolu**, **4 minareli Payitaht**, **Hakkari radom+helipad**, tüylü arazi eteği, mesafe LOD |
| Portre & Diyalog | ANSI terminal | Yuvarlak portreler | **Canlı `Mood` çerçeveli uzun portreler (`184×232`)**, döneme oranlı patina, **Tam Ekran Sinematik Diyalog (`C`/`1–9`/`M`/`ESC`)**, doğal noktalama duraksamaları |
| Ekran & En-Boy Oranı | Terminal | Sabit 16:9 odaklı | **`16:10` (`2560×1600`, `1920×1200` vb.), `16:9`, `21:9`**, Tam Ekran / Çerçevesiz / Pencereli, **`F11`**, UI ölçeği, sıfır kırpma/siyah şerit |
| Hikâye Eşliği & Müzakere | Doğrusal | Ch1/2/4 güven & 3 duruş | **Ch3/Ch5 salt-okunur `ClassicNarrativeOverlay` (`extendedStoryMode`)**, **5 kişilikli uyarlanabilir spam-karşıtı müzakere**, 4. **`CONCESSION_OFFER`** + kaynak bedeli, **3D harita cephe hazırlık bonusu** |
| Ticari Hazırlık & Steam | Yok | Telifsiz atmosfer | **`-Pcommercial-clean` (`0` MP3, CI doğrulamalı)**, **`PlatformBridge` / `SteamPlatformBridge`**, tam boyut Steam kapsülleri (`460×215`, `616×353`, `231×87`, `1920×620`) |
| Test & Oyun Testi | Yok | 100 test | **120 / 120 JUnit 5 testi** (`en_US` + `tr-TR`), **`FullPlaythroughAuditTest`**, `FeedbackReporter` tur ritim telemetrisi & [PLAYTEST_PROTOCOL.md](docs/PLAYTEST_PROTOCOL.md) |
| Tepe Bellek (OS RSS) | — | 701,91 MB | **`669,49 MB`** (varsayılan) / **`695,23 MB`** (`--clean-audio`) |

---

## Oynanabilir Bölümler (5/5 Aktif)

| Bölüm | Tarihsel Figür | Dönem | Altyapı | İçerik |
|---|---|---|---|---|
| **Chapter 1** | **Şehzade Mustafa** | 1541–1553 | JSON `ScenarioEngine` | 15 olay • 4 son • 4 ilişki & gecikmeli yankılar |
| **Chapter 2** | **Sultan II. Abdülhamid** | 1876–1908 | JSON `ScenarioEngine` | 15 olay • 4 son • Turn-aware danışman unvanları & denge |
| **Chapter 3** | **Enver Paşa** | 1912–1922 | Orijinal + 3D + `ClassicNarrativeOverlay` | 65 olay • 6 rota • `TURN:11/22/55` checkpoint |
| **Chapter 4** | **Kazım Karabekir** | 1919–1921 | JSON `ScenarioEngine` | 15 olay • 4 son • Doğu Cephesi & Kafkas dengesi |
| **Chapter 5** | **Osman Pamukoğlu** | 1993–1995 | Orijinal + 3D + `ClassicNarrativeOverlay` | 17 olay • 7 son • `TURN:3` checkpoint & SRTM Hakkari |

---

## Ölçülen Test ve Performans Sonuçları (`v5.1.0`)

### JUnit 5 Doğrulama (`en_US` ve `tr-TR` Locale Matrisi)
- **Toplam:** **`120 / 120`** test **BAŞARILI** (`0` başarısız, `0` hata, `0` atlandı) — hem `en_US` hem `tr-TR` yerel ayarında.
- **Yeni `v5.1` Test Sınıfları:** `DisplayPresetTest` (4), `FullPlaythroughAuditTest` (5), `ClassicNarrativeOverlayTest` (3), `CommercialBuildAuditTest` (4), genişletilmiş `DiplomaticNegotiationTest` (8).

### 3D Harekat Odası Kararlı-Durum Ölçümleri (`--perf-probe`, 1,5 sn JIT Isınma Sonrası)
**Ortam:** Windows 11 • JDK `21.0.11` • JavaFX `21.0.5` • **`com.sun.prism.d3d.D3DPipeline`** (donanım hızlandırmalı Direct3D; **toplu 3D ormanlar ve tarihî yollar aktif**).

| Profil | Bölüm | Kalite | Üçgen | FPS | Ort. Kare (ms) | p95 Kare (ms) | Arazi İnşa (ms) | JVM Heap (MB) | CPU (ms / 2,4s) |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| Varsayılan *(RSS: **669,49 MB**)* | Ch1 | `LOW` *(30 FPS)* | 5.640 | 31,44 | 31,99 | 35,97 | 0,07 *(önbellek)* | 75,26 | 1.187 |
| Varsayılan | Ch1 | `MEDIUM` | 12.600 | **62,34** | **16,11** | 16,97 | 0,09 *(önbellek)* | 87,47 | **953** |
| Varsayılan | Ch1 | `HIGH` | 49.762 | **62,30** | **16,11** | 16,91 | **0,06** *(önbellek)* | **83,85** | 1.062 |
| Varsayılan | Ch5 | `HIGH` | 34.662 | **62,54** | **16,44** | **16,88** | 62,64 *(ilk yük)* | 100,00 | **765** |
| `--clean-audio` *(RSS: **695,23 MB**)* | Ch1 | `LOW` *(30 FPS)* | 5.640 | 31,10 | 32,21 | 36,33 | 0,07 *(önbellek)* | 80,57 | 1.046 |
| `--clean-audio` | Ch1 | `MEDIUM` | 12.600 | **62,36** | **16,10** | 17,21 | 0,11 *(önbellek)* | 79,37 | **921** |
| `--clean-audio` | Ch1 | `HIGH` | 49.762 | **62,77** | **16,00** | **16,87** | **0,07** *(önbellek)* | **75,14** | 1.203 |
| `--clean-audio` | Ch5 | `HIGH` | 34.662 | **62,28** | **16,44** | 18,49 | 51,29 *(ilk yük)* | **78,33** | **890** |

*Not: `v5.1-a` ara ölçümünde (`Ch1 HIGH` `--clean-audio`: `890 ms`, `Ch1 MEDIUM`: `453 ms`) `updatePins()` hatası nedeniyle orman/yollar gizliydi; yukarıdaki final tabloda tüm 3D ormanlar ve tarihî yollar aktifken ölçülmüş gerçek değerler verilmiştir.*

---

## Kurulum, Derleme ve Windows Tek-EXE Paketleme

```powershell
# JUnit 5 testleri + çalıştırılabilir fat JAR (JDK 21 LTS gerekli)
.\mvnw.cmd -B clean verify

# Ticari temiz ses yapısı (0 MP3, commercial.clean=true, yalnızca prosedürel atmosfer)
.\mvnw.cmd -B -Pcommercial-clean -DskipTests clean package

# 3D Harekat Odası (varsayılan / 2560x1600 16:10 / demo / terminal)
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.1.0.jar
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.1.0.jar --window-size=2560x1600 --clean-audio
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.1.0.jar --demo
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.1.0.jar --cli

# Kendi kendini doğrulayan Windows x64 tek dosya EXE + BOM'suz SHA-256 üretimi
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\package-windows.ps1 -ExeName "VATAN-v5.1.0-Professional-Windows-x64.exe"
```

### Önemli Teknik ve Ticari Bildirimler
- **Kod imzası yoktur (unsigned):** EXE henüz EV/OV sertifikasıyla imzalanmadığından Windows SmartScreen "Bilinmeyen yayımcı" uyarısı gösterebilir; çalıştırmadan önce SHA-256 özetini doğrulayın.
- **Eski `v3.0` Ses Lisansları:** Varsayılan yapıda korunan eski MP3 dosyalarının ticari lisans belgeleri depoda yoktur; ticari dağıtım için **`-Pcommercial-clean`** profilini kullanın ([ASSET_LICENSES.md](docs/ASSET_LICENSES.md)).
- **Doğrulanmamış Alanlar:** Harici insan oyun testi ([PLAYTEST_PROTOCOL.md](docs/PLAYTEST_PROTOCOL.md)), canlı Linux GPU koşusu ve fiziksel 4K monitör testi henüz yapılmamıştır.

---

## Dokümantasyon
- [REALISM_AUDIT.md](docs/REALISM_AUDIT.md) — 5 bölüm, doğrulanmış kaynaklar, 9 eksenli gerçekçilik kalite kapısı
- [PLAYTEST_PROTOCOL.md](docs/PLAYTEST_PROTOCOL.md) — İnsan oyun testi & tempo değerlendirme protokolü
- [ENGINE_ANALYSIS.md](docs/ENGINE_ANALYSIS.md) — JavaFX 21 vs jMonkeyEngine / LWJGL değerlendirmesi
- [ASSET_LICENSES.md](docs/ASSET_LICENSES.md) — Görsel/ses varlık lisans kaydı ve `-Pcommercial-clean`
- [STEAM_STORE_PAGE.md](docs/store/STEAM_STORE_PAGE.md) & [STEAM_TECHNICAL_ROADMAP.md](docs/store/STEAM_TECHNICAL_ROADMAP.md) — Steam hazırlık paketi & kapsüller (`docs/store/capsules/`)

---

## Korunan Anı Dalları ve Arşiv

| Dal / Etiket | Commit | Durum |
|---|---|---|
| `orijinal-v3` | `b9b9fe5609671a2201d80b189338a0b78a78c91b` | Dokunulmaz AI öncesi orijinal **Beta V3.0** |
| `v3.0-orijinal` | `b9b9fe5609671a2201d80b189338a0b78a78c91b` | Dokunulmaz anı etiketi |
| `main` (`v4.8.0`) | `6b7a89eabb1fb821c8011e48b14c4abf2889de43` | Kararlı `v4.8.0` hattı (onay olmadan değiştirilmedi) |
| `v5-cinematic` | yerel çalışma dalı | **`v5.1.0 — Professional Game Experience`** |

---

*Tarihe ve emeğe saygıyla.*
