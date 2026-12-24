🇹🇷 **Türkçe** | [🇬🇧 English](README.en.md)

# VATAN: Tarihsel Strateji Simülasyonu (`v4.8`)

> **"Tarihi sadece okumayın, kararları siz verin."**

**VATAN**, Türk tarihinin kırılma noktalarını konu alan, kararlarınızla olayların seyrine yön verdiğiniz tarihsel strateji simülasyonu oyunudur. **Orijinal `Beta V3.0` sürümü hiç yapay zekâ kullanılmadan el emeğiyle Java'da yazılmış ve 5 yıldız almıştır**; tek bir byte değiştirilmeden `orijinal-v3` dalı, `v3.0-orijinal` etiketi ve `VatanBetaV3.0.exe` arşivinde anı olarak korunmaktadır. **`v4.8`** hattı bu özgün mirası bozmadan Java 21 LTS, JavaFX 21 donanım hızlandırmalı 3D arayüz, *Bannerlord × Detroit: Become Human* esintili stratejik ve anlatısal derinlik, veri odaklı senaryo motoru, otomatik testler ve gerçek uydu dijital ikiz haritalarıyla modern bir AAA mimarisine taşır.

---

## Ekran Görüntüleri

| Ana Menü (3D Harekat Odası) | Chapter 1: Şehzade Mustafa (1080p) |
|---|---|
| ![Ana Menü](docs/screenshots/menu.png) | ![Chapter 1](docs/screenshots/ch1_warroom.png) |

| Chapter 3: Enver Paşa (3D Sefer Alayı & 12 Stat) | Chapter 5: Hakkari SRTM Dağları |
|---|---|
| ![Chapter 3](docs/screenshots/ch3_warroom.png) | ![Chapter 5](docs/screenshots/ch5_hakkari.png) |

| Karar Akış Şeması & Düğüm İnceleyici | 3D Tarihî Atlas (WGS84 & Rakım) |
|---|---|
| ![Karar Akış Şeması](docs/screenshots/flowchart.png) | ![3D Tarihî Atlas](docs/screenshots/atlas3d.png) |

---

## Orijinal `v3.0` vs Güncel `v4.8`

| Özellik | Orijinal `Beta V3.0` (`orijinal-v3`) | Güncel `v4.8` (`main`) |
|---|---|---|
| Geliştirme Yöntemi | %100 el emeği (AI öncesi) | Orijinal çekirdek korundu + modernizasyon |
| Oynanabilir Bölüm | 2 / 5 (Ch3, Ch5) | **5 / 5** (Ch1, Ch2, Ch3, Ch4, Ch5 — **127 olay**) |
| Arayüz | ANSI renkli terminal | **JavaFX 21 3D Harekat Odası** + `--cli` modu |
| Harita | Metin tabanlı bölge puanları | **NASA SRTM / GEBCO DEM + Natural Earth 1:50m/1:10m** + 3D Sefer Alayı & kritik cephe halkası |
| Karar Ağacı & `% Keşif` | Yok | Etkileşimli **Karar Akış Şeması + Düğüm İnceleyici** + kalıcı keşif takibi |
| Kontroller & Ayarlar | Yalnız klavye numara | `WASD`/Ok kamera, `R`/`F`, `F3` telemetri, `F10` Ayarlar, `Hedef Cephe` komuta seçici |
| Seslendirme | Ch3 ve Ch5 | Ch3/Ch5 + **45 yeni seslendirme** (Ch1/Ch2/Ch4) + tekil daemon SFX işçisi |
| Kaydet / Yükle | Yok | **Atomik JSON Save/Load** (`slot1`–`slot3`, `autosave`) + Vekayiname |
| Grafik Kalite Ayarı | Yok | **Düşük / Orta / Yüksek** (kalıcı profil ayarı + materyal/ağ/doku havuzu) |
| Kalıcı Uzman Ajanlar | Yok | **4 kalıcı stüdyo ajanı** (`denetçi`, `senaryo`, `seslendirme`, `yazılım`) |
| Otomatik Test & CI | Yok | **72 JUnit 5 testi** (`en_US` + `tr-TR` + Linux/Windows GitHub Actions matrisi) |
| Dağıtım | Haricî bağlantı | **GitHub Releases** (Fat JAR + tek dosya Windows EXE + BOM'suz SHA-256) |

---

## Oynanabilir Bölümler (5/5 Aktif)

| Bölüm | Tarihsel Figür | Dönem | Altyapı | İçerik |
|---|---|---|---|---|
| **Chapter 1** | **Şehzade Mustafa** | 1541–1553 | JSON `ScenarioEngine` | 15 olay • 4 son • Amasya, Manisa, Estergon, Aköyük |
| **Chapter 2** | **Sultan II. Abdülhamid** | 1876–1908 | JSON `ScenarioEngine` | 15 olay • 4 son • Yıldız, Mısır, Hicaz, Bağdat |
| **Chapter 3** | **Enver Paşa** | 1912–1922 | Orijinal + 3D Köprü | 65 olay • 6 rota (`TARIHSEL`, `TURAN`, `CUMHURIYET`, `SERIAT`, `KOMUNIST`, `PARCALANMA`) |
| **Chapter 4** | **Kazım Karabekir** | 1919–1921 | JSON `ScenarioEngine` | 15 olay • 4 son • Erzurum, Sivas, Kars, Batum |
| **Chapter 5** | **Osman Pamukoğlu** | 1993–1995 | Orijinal + 3D Köprü | 17 olay • 7 son • Gerçek SRTM Hakkari–Cilo–İkiyaka |

---

## Yazılım Mimarisi

```mermaid
flowchart TD
    UI["VatanFxApplication (JavaFX 21 3D)<br/>ReadingPane • DecisionFlowchartView • Atlas • Settings (F10) • Telemetry (F3)"]
    CLI["CliGameUI (--cli / Jansi)"]
    BRIDGE["GameUI Soyutlama Katmanı (CAS resetIfActive)"]
    ENGINE["ScenarioEngine (Ch1, Ch2, Ch4 JSON)"]
    CLASSIC["Orijinal Bölümler (Ch3: 65 olay, Ch5: 17 olay)"]
    MAP["WarMap3DView • GraphicsQuality • MaterialPool<br/>DigitalTwinTerrainLoader (Önbellekli) • TerrainMeshBuilder"]
    GEO["HistoricalGazetteer (WGS84 / PlaceRole)<br/>WarMapLayout (Locale-Bağımsız) • RegionFocusDetector"]
    GAMEPLAY["FlowchartModel (describeNode) • AdvisorCouncil<br/>CommandActionEngine • HistoricalQuizBank"]
    PERSIST["SaveManager (Atomik JSON) • ProfileManager (Thread-Safe)<br/>MuzikKutusu (Tekil Executor) • UiSoundEffects (Tekil Executor)"]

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

## Ölçülen Test ve Performans Sonuçları (`v4.8.0`)

### JUnit 5 Doğrulama (`en_US` ve `tr-TR` Locale Matrisi)
- **Toplam:** `72 / 72` test **BAŞARILI** (`0` başarısız, `0` hata, `0` atlandı) — hem `en_US` hem `tr-TR` locale altında.
- **Kapsam:** Tarih/coğrafya/mantık denetimi (`HistoricalGeoLogicAuditTest`), dijital ikiz DEM & WGS84 (`DigitalTwinGeoTest`), Türkçe `İ/ı` yerel ayar regresyonları (`WarMapLayoutTest`), 5 bölümde tüm sonların/koşullu seçimlerin ulaşılabilirliği ve çıkmaz kontrolü (`StoryIntegrityTest`), karar akış şeması + düğüm inceleyici & `% Keşif` matematiği (`FlowchartModelTest`), Save/Load bütünlüğü (`SaveManagerTest`), arazi seyreltme (`TerrainMeshBuilderTest`), kaynak/MP3 bütünlüğü (`ResourceIntegrityTest`, 360 ses kaynağı).

### 3D Harekat Odası Kararlı-Durum Ölçümleri (`--perf-probe`, 1,5 sn JIT Isınma Sonrası)
**Ortam:** Windows 11 • JDK `21.0.11` • JavaFX `21.0.5` • **`com.sun.prism.d3d.D3DPipeline`** (donanım hızlandırmalı Direct3D).

| Bölüm | Kalite | Köşe (Vertices) | Üçgen (Triangles) | FPS | Ort. Kare (ms) | p95 Kare (ms) | Arazi İnşa (ms) | JVM Heap (MB) | CPU (ms / 2,4s) |
|---|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Ch1 | `LOW` *(30 FPS sınırı)* | 2.928 | 5.640 | 31,47 | 31,99 | 35,17 | 0,19 *(önbellek)* | 132,92 | 1.437 |
| Ch1 | `MEDIUM` *(4× az üçgen)* | 6.461 | 12.600 | **62,44** | **16,11** | 17,94 | 0,07 *(önbellek)* | 115,24 | 1.218 |
| Ch1 | `HIGH` | 25.200 | 49.762 | **62,75** | **16,00** | **16,90** | **0,04** *(önbellek)* | **111,44** | **781** |
| Ch5 | `HIGH` | 17.600 | 34.662 | **62,13** | **16,44** | 17,45 | 46,37 *(ilk yükleme)* | 117,37 | 1.000 |

- **Tepe İşletim Sistemi Bellek Kullanımı (Working Set RSS):** **`678,14 MB`** (`v4.7`: `703,23 MB` → **`-25,09 MB` iyileşme**).
- **`v4.7` → `v4.8` CPU İyileşmesi (`Ch1 HIGH`):** `1.312 ms` → **`781 ms`** (**~%40 daha düşük CPU** — paylaşılan `PhongMaterial` havuzu, tekil `particleMaterial` ve kare dışı `setRotationAxis` sayesinde).

---

## Kurulum, Derleme ve Windows Tek-EXE Paketleme

**Gereksinim:** Kaynaktan derlemek için JDK 21 LTS (gömülü Maven Wrapper sayesinde haricî Maven gerekmez). Tek-EXE paketi Java kurulumu **gerektirmez**.

```powershell
# JUnit 5 testleri + çalıştırılabilir fat JAR
.\mvnw.cmd -B clean test package

# 3D Harekat Odası (varsayılan masaüstü modu)
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-4.8.0.jar

# Klasik renkli terminal modu
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-4.8.0.jar --cli

# Kendi kendini doğrulayan Windows x64 tek dosya EXE + BOM'suz SHA-256 üretimi
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\package-windows.ps1
```

### SHA-256, Sürüm Arşivi ve Kod İmzalama Bildirimi
- `scripts/package-windows.ps1`, gömülü `jlink` Java 21 çalışma zamanı (`jdk.management` dahil) içeren **`VATAN-3D-Windows-x64.exe`** dosyasını üretir, tüm içeriği geçici bir klasöre çıkarıp her dosyanın SHA-256 özetini doğrular ve BOM'suz **`.sha256`** dosyasını yazar.
- Yerel tüm sürüm EXE'leri (`v3.0-orijinal` + `v4.0`–`v4.8.0`) Git deposu dışında **`O:\Vatan\Exeler\`** klasöründe arşivlenir; orijinal `O:\Vatan\out\artifacts\Vatan_jar\VatanBetaV3.0.exe` dosyasına asla dokunulmaz.
- **Kod imzası yoktur (unsigned):** Paket şu an EV/OV kod imzalama sertifikasıyla imzalanmadığı için Windows SmartScreen **"Bilinmeyen yayımcı"** uyarısı gösterebilir. Çalıştırmadan önce SHA-256 özetini doğrulayın.

---

## Dokunulmaz Anı Dalları

| Dal / Etiket | Commit | Durum |
|---|---|---|
| `orijinal-v3` | `b9b9fe5609671a2201d80b189338a0b78a78c91b` | Dokunulmaz AI öncesi orijinal **Beta V3.0** |
| `v3.0-orijinal` | `b9b9fe5609671a2201d80b189338a0b78a78c91b` | Dokunulmaz anı etiketi |
| Eski `master` commit'i | `e74def636773279a18eef31e0892c3fa15a5711f` | `orijinal-v3` geçmişinde korunuyor (`4dcbd20` merge'i; ayrı dal referansı temizlendi) |

---

## Kalıcı 4 Uzman Ajan (`AGENTS.md` + `.agents/`)
1. **`vatan-denetci-ajan`** — Tarih, coğrafya/WGS84, mantık ve sıfır propaganda denetçisi.
2. **`vatan-senaryo-yazari-ajani`** — Orijinal Ch3/Ch5 üslubu ve gerçek tarih araştırmasıyla senaryo yazarı.
3. **`vatan-seslendirme-ajani`** — Karakter bazlı özgün ses kastı, prosodi ve mastering yönetmeni.
4. **`vatan-yazilim-denetcisi`** — Yazılım mimarisi, JavaFX thread-safety, bellek/performans, Locale/CI ve paketleme güvenliği denetçisi.

---

## Sürüm Geçmişi
- **`v3.0-orijinal`**: Orijinal el emeği Beta V3.0 (Ch3 & Ch5).
- **`v4.0`–`v4.5`**: Maven + JUnit 5, JSON Save/Load, 5/5 oynanabilir bölüm (`ScenarioEngine`), JavaFX 21 3D Harekat Odası, NASA SRTM/GEBCO & Natural Earth 1:50m/1:10m dijital ikiz haritaları.
- **`v4.6`**: Kalıcı ajan altyapısı, 45 duygusal Türkçe seslendirme, Payitaht/Sancak/Karargâh 3D ayrımı ve tam Ch3/Ch5 parametre paritesi.
- **`v4.7`**: Karar Akış Şeması + `% Keşif`, `ReadingPane`, locale-bağımsız Türkçe normalizasyon, `StoryIntegrityTest`, grafik kalite katmanları, önbellekleme, Windows+Linux CI matrisi ve çift dilli README.
- **`v4.8`**: *Bannerlord × Detroit* yükseltmesi (3D Sefer Alayı, kritik cephe kızıl halkaları, Karar Akış Şeması Düğüm İnceleyici, `Hedef Cephe` komuta seçici, `F10` Ayarlar, `F3` Canlı Telemetri, `WASD`/Ok kamera), 4. kalıcı ajan (`vatan-yazilim-denetcisi`), çift denetçi doğrulaması, atomik Save/Load & ProfileManager, `PhongMaterial` havuzu (`-%40` CPU, `-25 MB` tepe RSS), en az yetkili `en_US`+`tr-TR` CI matrisi ve **`72/72` test**.

---

*Tarihe ve emeğe saygıyla.*
