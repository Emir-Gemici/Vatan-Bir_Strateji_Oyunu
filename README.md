🇹🇷 **Türkçe** | [🇬🇧 English](README.en.md)

# VATAN: Tarihsel Strateji Simülasyonu (`v5.2.0 — Director's Cut`)

> **"Tarihi sadece okumayın, kararları siz verin."**

**VATAN**, Türk tarihinin kırılma noktalarını konu alan, kararlarınızla olayların seyrine, karakter psikolojisine ve dünya dengelerine yön verdiğiniz tarihsel strateji simülasyonudur. **Orijinal `Beta V3.0` sürümü hiç yapay zekâ kullanılmadan el emeğiyle Java'da yazılmış ve 5 yıldız almıştır**; tek bir byte değiştirilmeden `orijinal-v3` dalı, `v3.0-orijinal` etiketi ve `VatanBetaV3.0.exe` arşivinde anı olarak korunmaktadır. Kararlı **`v4.8.0`** (`main` dalı) ve **`v5.0.0`** (`8037ab1`) ile **`v5.1.0`** (`47f703b`) sürümleri de korunmuştur. **`v5.2.0 — Director's Cut`** (`v5-cinematic` dalı) bu temeli çok vuruşlu **Sahne Yönetmeni**, 16 profilli **Karakter Psikolojisi ve Bilgi Sınırı**, **6 Perdeli Dramatik Yay**, **8 Eksenli Dinamik Dünya**, **3 Kademeli Mekanik Zorluk Modu**, **Ch1 İlk 30 Dk Ticari Demosu**, **tam İngilizce hikâye yerelleştirmesi (Ch1/2/4)**, izole **LWJGL 3.3.4 / OpenGL 3.3 Core** karşılaştırma prototipi ve **`152 / 152`** çift yerel ayarlı testle bir üst seviyeye taşır.

---

## Ekran Görüntüleri (`v5.2.0 — Director's Cut`)

| Çok Vuruşlu Sahne Yönetmeni (Ch1 Açılış • 1/3) | Karar Sonrası Tepki & Bilgi Sınırı Notu |
|---|---|
| ![Sahne Yönetmeni Ch1](docs/screenshots/director_ch1_opening.png) | ![Karar Sonrası Tepki](docs/screenshots/director_ch1_reaction.png) |

| Chapter 1 Ücretsiz Demo Vitrini (Epilog) | İngilizce Arayüz & Yerelleştirme (`--lang=en`) |
|---|---|
| ![Ch1 Demo Epilog](docs/screenshots/demo_epilogue_ch1.png) | ![EN Menü v5.2.0](docs/screenshots/menu_en_v52.png) |

| JavaFX 21 3D Amasya (`D3DPipeline`) | LWJGL 3.3.4 / OpenGL 3.3 Core Prototipi (`1.200` Ağaç) |
|---|---|
| ![JavaFX 21 Amasya](docs/screenshots/prototype_javafx_amasya.png) | ![LWJGL 3 Amasya](docs/screenshots/prototype_lwjgl_amasya.png) |

| Ekran & Çözünürlük Ayarları (`16:10 / 16:9 / 21:9`) | Chapter 5: Hakkari SRTM Dağları (Radom & Helipad Üssü) |
|---|---|
| ![Ekran Ayarları](docs/screenshots/settings_display.png) | ![Chapter 5](docs/screenshots/ch5_hakkari.png) |

| Karar Akış Şeması (Yakınlaştırma / Checkpoint) | 3D Tarihî Atlas (WGS84, Orman & Haversine İntikal) |
|---|---|
| ![Karar Akış Şeması](docs/screenshots/flowchart.png) | ![3D Tarihî Atlas](docs/screenshots/atlas3d.png) |

---

## Orijinal `v3.0` vs `v5.1.0` vs `v5.2.0` (`v5-cinematic`)

| Özellik | Orijinal `Beta V3.0` (`orijinal-v3`) | `v5.1.0` (`47f703b`) | Güncel `v5.2.0 — Director's Cut` (`v5-cinematic`) |
|---|---|---|---|
| Oynanabilir Bölüm | 2 / 5 (Ch3, Ch5) | 5 / 5 (127 olay) | **5 / 5 (127 olay)** — Ch3 (66 girdi: 65 olay + stat) & Ch5 (18 girdi: 17 olay + stat) dokunulmadı |
| Sinematik & Sahne Yönetmeni | ANSI terminal | Tek ekran diyalog (`C`) | **Çok vuruşlu `SceneDirectorEngine`** (Ch1 açılış + 3 kritik karar el emeği 3 vuruş), çift konuşmacılı kompozisyon, kamera kaydırma/yakınlaştırma, **karar sonrası tepki vuruşu** |
| Karakter Psikolojisi | Sabit metinler | 4 ilişki puanı | **`CharacterPsychologyEngine` (16 derin profil)**, sıkı **`canCharacterKnow` bilgi sınırı** (`fail-closed`), 6 ruh hâli, **Karakter Dosyası** penceresi |
| Dramatik Yay & Dünya | Doğrusal | 5 bölüm anlatı eşliği | **6 perdeli `DramaticArcEngine`**, sakin bağ kurma anları, **8 eksenli `WorldDynamicsEngine`** (sert hazine/ikmal sınırı, alanlar arası yayılma, tutarlılık doğrulayıcısı) |
| Zorluk & İlk 30 Dk Demo | Sabit | Tek denge | **3 mekanik `DifficultyMode`** (`Hikâye` / `Dengeli` / `Zorlu Strateji` — gizli duruş ipuçları, sıkı hazine/diplomasi), **Ch1 `--demo` vitrin epilogu** |
| Dil & Ticari Hazırlık | Yalnız TR | TR + UI EN + `-Pcommercial-clean` | **Tam edebi EN hikâye paketleri** (`en_ch1.json`, `en_ch2.json`, `en_ch4.json`, `en_overlays.json` + Ch3/Ch5 klasik miras notu), **`THIRD_PARTY_NOTICES.txt`**, `MP3_COUNT=0`, `SteamPlatformBridge` gerçek-vs-hazırlık matrisi |
| 3D Motor Değerlendirmesi | Metin | JavaFX 21 3D | JavaFX 21 3D + izole **LWJGL 3.3.4 / OpenGL 3.3 Core** Amasya benchmark (`152,60 FPS`, `2048²` 3×3 PCF gölge, `1.200` instanced ağaç) — [ENGINE_BENCHMARK_V52.md](docs/ENGINE_BENCHMARK_V52.md) |
| Test & Kapalı Beta Ölçümü | Yok | 120 test | **`152 / 152` JUnit 5 testi** (`en_US` + `tr-TR`), **`LocalPlaytestMetrics`** (onaylı, çevrimdışı, sıfır kişisel veri, atomik yazım), 9 ölçütlü [PLAYTEST_PROTOCOL.md](docs/PLAYTEST_PROTOCOL.md) |
| Tepe Bellek (OS RSS) | — | 669,49 MB / 695,23 MB | **`667,70 MB`** (varsayılan) / **`675,86 MB`** (`--clean-audio`) |

---

## Oynanabilir Bölümler (5/5 Aktif)

| Bölüm | Tarihsel Figür | Dönem | Altyapı | İçerik |
|---|---|---|---|---|
| **Chapter 1** | **Şehzade Mustafa** | 1541–1553 | JSON `ScenarioEngine` + `SceneDirector` | 15 olay • 4 son • **Ücretsiz `--demo` vitrini** • TR + Tam EN |
| **Chapter 2** | **Sultan II. Abdülhamid** | 1876–1908 | JSON `ScenarioEngine` + `SceneDirector` | 15 olay • 4 son • Dönem uyumlu danışman unvanları • TR + Tam EN |
| **Chapter 3** | **Enver Paşa** | 1912–1922 | Orijinal + 3D + `ClassicNarrativeOverlay` | 65 olay • 6 rota • `TURN:11/22/55` checkpoint • Klasik TR anlatı |
| **Chapter 4** | **Kazım Karabekir** | 1919–1921 | JSON `ScenarioEngine` + `SceneDirector` | 15 olay • 4 son • Doğu Cephesi & Kafkas dengesi • TR + Tam EN |
| **Chapter 5** | **Osman Pamukoğlu** | 1993–1995 | Orijinal + 3D + `ClassicNarrativeOverlay` | 17 olay • 7 son • `TURN:3` checkpoint & SRTM Hakkari • Klasik TR anlatı |

---

## Ölçülen Test ve Performans Sonuçları (`v5.2.0`)

### JUnit 5 Doğrulama (`en_US` ve `tr-TR` Locale Matrisi)
- **Toplam:** **`152 / 152`** test **BAŞARILI** (`0` başarısız, `0` hata, `0` atlandı) — hem **`en_US`** hem **`tr-TR`** yerel ayarında.
- **Yeni `v5.2` Test Sınıfları (+32 test):** `SceneDirectorTest` (7), `CharacterPsychologyTest` (4), `WorldDynamicsAndDifficultyTest` (9), `StoryLocalizationAuditTest` (6), `SaveBackwardCompatibilityV52Test` (6).
- **`-Pcommercial-clean` Doğrulaması:** `MP3_COUNT=0`, `META-INF/THIRD_PARTY_NOTICES.txt` mevcut, `commercial.clean=true`, `build.version=5.2.0`.

### 3D Harekat Odası Kararlı-Durum Ölçümleri (`--perf-probe`, 1,5 sn JIT Isınma Sonrası)
**Ortam:** Windows 11 • JDK `21.0.11` • JavaFX `21.0.5` • **`com.sun.prism.d3d.D3DPipeline`** (`RTX 5080` Optimus tarafından boşta bırakıldı: `0 MiB` VRAM).

| Profil | Bölüm | Kalite | FPS | Ort. Kare (ms) | p95 Kare (ms) | Arazi İnşa (ms) | JVM Heap (MB) | CPU (ms / 2,4s) |
|---|---|---|---:|---:|---:|---:|---:|---:|
| Varsayılan *(RSS: **667,70 MB**)* | Ch1 | `LOW` *(30 FPS)* | 31,06 | 32,24 | 38,52 | 0,13 *(önbellek)* | 74,31 | 1.437 |
| Varsayılan | Ch1 | `MEDIUM` | **62,43** | 16,20 | 17,34 | 0,08 *(önbellek)* | 83,33 | **828** |
| Varsayılan | Ch1 | `HIGH` | **62,34** | **16,11** | 17,18 | **0,05** *(önbellek)* | **75,37** | 1.046 |
| Varsayılan | Ch5 | `HIGH` | 61,97 | 16,55 | **16,95** | 55,75 *(ilk yük)* | 89,72 | **625** |
| `--clean-audio` *(RSS: **675,86 MB**)* | Ch1 | `LOW` *(30 FPS)* | 31,56 | 32,21 | 36,65 | 0,08 *(önbellek)* | 76,52 | 1.109 |
| `--clean-audio` | Ch1 | `MEDIUM` | **62,87** | **16,00** | 17,00 | 0,11 *(önbellek)* | 85,49 | **843** |
| `--clean-audio` | Ch1 | `HIGH` | **62,87** | **16,00** | **16,94** | **0,06** *(önbellek)* | **79,26** | 1.296 |
| `--clean-audio` | Ch5 | `HIGH` | 62,06 | 16,55 | 17,05 | 60,04 *(ilk yük)* | 84,66 | 812 |

### İzole LWJGL 3.3.4 / OpenGL 3.3 Core Prototipi (`prototypes/lwjgl-amasya-benchmark/`)
- Aynı NASA SRTM DEM (`ottoman_dem.bin.gz`) ve `ottoman_ch1_1553.png` dokusu üzerinde, **entegre `Intel(R) Graphics` iGPU** ile (`RTX 5080` boşta: `0 MiB`): **`152,60 FPS`**, **`6,55 ms` ort. / `6,77 ms` p95**, **`296,9 ms` CPU**, **`41,82 MB` Heap**, **`398,16 MB` Peak RSS**, `81.302` üçgen, `2048×2048` 3×3 PCF gölge haritası ve tek draw call'da **`1.200` instanced ağaç**. Detaylar: [ENGINE_BENCHMARK_V52.md](docs/ENGINE_BENCHMARK_V52.md).

---

## Kurulum, Derleme ve Windows Tek-EXE Paketleme

```powershell
# JUnit 5 testleri + çalıştırılabilir fat JAR (JDK 21 LTS gerekli)
.\mvnw.cmd -B clean verify

# Ticari temiz ses yapısı (0 MP3, THIRD_PARTY_NOTICES.txt, commercial.clean=true)
.\mvnw.cmd -B -Pcommercial-clean -DskipTests clean package

# 3D Harekat Odası (varsayılan / EN / Ch1 demo / 2560x1600 16:10 / terminal)
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.2.0.jar
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.2.0.jar --lang=en --clean-audio
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.2.0.jar --demo
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.2.0.jar --window-size=2560x1600 --clean-audio
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.2.0.jar --cli

# Kendi kendini doğrulayan Windows x64 tek dosya EXE + BOM'suz SHA-256 üretimi
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\package-windows.ps1 -ExeName "VATAN-v5.2.0-DirectorsCut-Windows-x64.exe"
```

### Dürüst Teknik, Hukuki ve Görsel Bildirimler
- **Kod imzası yoktur (unsigned):** EXE henüz EV/OV sertifikasıyla imzalanmadığından Windows SmartScreen uyarısı gösterebilir; SHA-256 özetini doğrulayın.
- **Eski `v3.0` Ses ve `edge-tts` Lisans Notu:** Varsayılan yapıda korunan eski `v3.0` MP3 dosyaları ile Ch1/2/4 yapay zekâ destekli (`edge-tts`) seslendirmelerinin ticari dağıtım izinleri ayrıca hukuken doğrulanmalıdır (`META-INF/THIRD_PARTY_NOTICES.txt`). Ticari ses-temiz dağıtım için **`-Pcommercial-clean`** profili `0` MP3 ile paketlenir ([ASSET_LICENSES.md](docs/ASSET_LICENSES.md)).
- **İngilizce Menü Küçük Kozmetik Notu:** `menu_en_v52.png` ekran görüntüsünde kart alt rozetleri (`"15 Olay • 4 Son"` / `"Keşif: %15"`) henüz Türkçe kalmıştır; Ch1/2/4 hikâye olayları ve finalleri ise tam İngilizce paketlerle birebir çevrilidir. Ch3/Ch5 klasik tarihî miras olarak Türkçe korunur ve EN arayüzde bu açıkça belirtilir.
- **Doğrulanmamış Alanlar:** Harici insan kapalı beta testi ([PLAYTEST_PROTOCOL.md](docs/PLAYTEST_PROTOCOL.md)), canlı Linux GPU koşusu ve fiziksel 4K monitör testi henüz yapılmamıştır. Ayrıca Windows Optimus bu sistemde ayrık RTX 5080 yerine entegre Intel GPU seçmiştir (`0 MiB` RTX VRAM).

---

## Dokümantasyon
- [ENGINE_BENCHMARK_V52.md](docs/ENGINE_BENCHMARK_V52.md) — JavaFX 21 vs LWJGL 3.3.4 / jMonkeyEngine 11 kriterli benchmark & `v6.0` geçiş planı
- [REALISM_AUDIT.md](docs/REALISM_AUDIT.md) — 5 bölüm, doğrulanmış kaynaklar, 9 eksenli gerçekçilik kalite kapısı
- [PLAYTEST_PROTOCOL.md](docs/PLAYTEST_PROTOCOL.md) — 9 ölçütlü kapalı beta protokolü & `LocalPlaytestMetrics` gizlilik beyanı
- [ASSET_LICENSES.md](docs/ASSET_LICENSES.md) — Görsel/ses varlık lisans kaydı, `edge-tts` notu & `-Pcommercial-clean`
- [STEAM_STORE_PAGE.md](docs/store/STEAM_STORE_PAGE.md) & [STEAM_TECHNICAL_ROADMAP.md](docs/store/STEAM_TECHNICAL_ROADMAP.md) — Steam hazırlık paketi, `SteamPlatformBridge` gerçek-vs-hazırlık matrisi & kapsüller

---

## Korunan Anı Dalları ve Arşiv

| Dal / Etiket | Commit | Durum |
|---|---|---|
| `orijinal-v3` | `b9b9fe5609671a2201d80b189338a0b78a78c91b` | Dokunulmaz AI öncesi orijinal **Beta V3.0** |
| `v3.0-orijinal` | `b9b9fe5609671a2201d80b189338a0b78a78c91b` | Dokunulmaz anı etiketi |
| `main` (`v4.8.0`) | `6b7a89eabb1fb821c8011e48b14c4abf2889de43` | Kararlı `v4.8.0` hattı (onay olmadan değiştirilmedi) |
| `v5-cinematic` | yerel çalışma dalı | **`v5.2.0 — Director's Cut`** |

---

*Tarihe ve emeğe saygıyla.*
