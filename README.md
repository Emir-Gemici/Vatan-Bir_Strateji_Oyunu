🇹🇷 **Türkçe** | [🇬🇧 English](README.en.md)

# VATAN: Tarihsel Strateji Simülasyonu (`v4.7`)

> **"Tarihi sadece okumayın, kararları siz verin."**

**VATAN**, Türk tarihinin kırılma noktalarını konu alan, kararlarınızla olayların seyrine yön verdiğiniz tarihsel strateji simülasyonu oyunudur. **Orijinal `Beta V3.0` sürümü hiç yapay zekâ kullanılmadan el emeğiyle Java'da yazılmış ve 5 yıldız almıştır**; tek bir byte değiştirilmeden `orijinal-v3` dalı ve `v3.0-orijinal` etiketinde anı olarak korunmaktadır. **`v4.x`** hattı bu özgün mirası bozmadan Java 21 LTS, JavaFX 21 donanım hızlandırmalı 3D arayüz, veri odaklı senaryo motoru, otomatik testler ve gerçek uydu dijital ikiz haritalarıyla modern bir mimariye taşır.

---

## Ekran Görüntüleri

| Ana Menü (3D Harekat Odası) | Chapter 1: Şehzade Mustafa (1080p) |
|---|---|
| ![Ana Menü](docs/screenshots/menu.png) | ![Chapter 1](docs/screenshots/ch1_warroom.png) |

| Chapter 3: Enver Paşa (12 Stat + 10 Bölge) | Chapter 5: Hakkari SRTM Dağları |
|---|---|
| ![Chapter 3](docs/screenshots/ch3_warroom.png) | ![Chapter 5](docs/screenshots/ch5_hakkari.png) |

| Karar Akış Şeması (Flowchart) | 3D Tarihî Atlas (WGS84 & Rakım) |
|---|---|
| ![Karar Akış Şeması](docs/screenshots/flowchart.png) | ![3D Tarihî Atlas](docs/screenshots/atlas3d.png) |

---

## Orijinal `v3.0` vs Güncel `v4.7`

| Özellik | Orijinal `Beta V3.0` (`orijinal-v3`) | Güncel `v4.7` (`v4`) |
|---|---|---|
| Geliştirme Yöntemi | %100 el emeği (AI öncesi) | Orijinal çekirdek korundu + modernizasyon |
| Oynanabilir Bölüm | 2 / 5 (Ch3, Ch5) | **5 / 5** (Ch1, Ch2, Ch3, Ch4, Ch5 — **127 olay**) |
| Arayüz | ANSI renkli terminal | **JavaFX 21 3D Harekat Odası** + `--cli` modu |
| Harita | Metin tabanlı bölge puanları | **NASA SRTM / GEBCO DEM + Natural Earth 1:50m/1:10m** |
| Karar Ağacı & `% Keşif` | Yok | Etkileşimli **Karar Akış Şeması** + kalıcı keşif takibi |
| Seslendirme | Ch3 ve Ch5 | Ch3/Ch5 + **45 yeni seslendirme** (Ch1/Ch2/Ch4) |
| Kaydet / Yükle | Yok | **JSON Save/Load** (`slot1`–`slot3`, `autosave`) + Vekayiname |
| Grafik Kalite Ayarı | Yok | **Düşük / Orta / Yüksek** (kalıcı profil ayarı) |
| Yeni Bölüm Ekleme | Ayrı `.java` sınıfı kopyalama | Veri odaklı **JSON `ScenarioEngine`** |
| Otomatik Test & CI | Yok | **71 JUnit 5 testi** + Linux/Windows GitHub Actions |
| Dağıtım | Haricî bağlantı | **GitHub Releases** (Fat JAR + tek dosya Windows EXE + SHA-256) |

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
    UI["VatanFxApplication (JavaFX 21 3D)<br/>ReadingPane • DecisionFlowchartView • Atlas"]
    CLI["CliGameUI (--cli / Jansi)"]
    BRIDGE["GameUI Soyutlama Katmanı"]
    ENGINE["ScenarioEngine (Ch1, Ch2, Ch4 JSON)"]
    CLASSIC["Orijinal Bölümler (Ch3: 65 olay, Ch5: 17 olay)"]
    MAP["WarMap3DView • GraphicsQuality<br/>DigitalTwinTerrainLoader (Önbellekli) • TerrainMeshBuilder"]
    GEO["HistoricalGazetteer (WGS84 / PlaceRole)<br/>WarMapLayout (Locale-Bağımsız) • RegionFocusDetector"]
    GAMEPLAY["FlowchartModel • AdvisorCouncil<br/>CommandActionEngine • HistoricalQuizBank"]
    PERSIST["SaveManager (JSON) • ProfileManager<br/>MuzikKutusu (MP3SPI / Async + Leak-Free)"]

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

## Ölçülen Test ve Performans Sonuçları

### JUnit 5 Doğrulama (`en_US` Locale Simülasyonu Dahil)
- **Toplam:** `71 / 71` test **BAŞARILI** (`0` başarısız, `0` hata, `0` atlandı).
- **Kapsam:** Tarih/coğrafya/mantık denetimi (`HistoricalGeoLogicAuditTest`), dijital ikiz DEM & WGS84 (`DigitalTwinGeoTest`), Türkçe `İ/ı` yerel ayar regresyonları (`WarMapLayoutTest` — `en_US`, `Locale.ROOT`, `tr-TR`), 5 bölümde tüm sonların/koşullu seçimlerin ulaşılabilirliği ve çıkmaz kontrolü (`StoryIntegrityTest`), karar akış şeması & `% Keşif` matematiği (`FlowchartModelTest`), Save/Load bütünlüğü (`SaveManagerTest`), arazi seyreltme (`TerrainMeshBuilderTest`), kaynak/MP3 bütünlüğü (`ResourceIntegrityTest`, 360 ses kaynağı).

### 3D Harekat Odası Gerçek Ölçümleri (`--perf-probe`)
**Ortam:** Windows 11 • JDK `21.0.11` • JavaFX `21.0.5` • **`com.sun.prism.d3d.D3DPipeline`** (donanım hızlandırmalı Direct3D).

| Bölüm | Kalite | Köşe (Vertices) | Üçgen (Triangles) | FPS | Ort. Kare (ms) | p95 Kare (ms) | Arazi İnşa (ms) | JVM Heap (MB) |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| Ch1 | `LOW` *(soğuk JIT)* | 2.928 | 5.640 | 18,06 | 58,59 | 72,58 | 0,44 | 101,31 |
| Ch1 | `MEDIUM` *(45 FPS sınırı)* | 6.461 | 12.600 | 34,34 | 29,27 | 32,86 | 0,08 *(önbellek)* | 111,90 |
| Ch1 | `HIGH` | 25.200 | 49.762 | **62,77** | **16,11** | **16,81** | **0,07** *(önbellek)* | 114,91 |
| Ch5 | `HIGH` | 17.600 | 34.662 | **62,44** | **16,33** | **16,90** | 40,95 *(ilk yükleme)* | 118,51 |

- **Tepe İşletim Sistemi Bellek Kullanımı (Working Set RSS):** `703,23 MB` (JavaFX D3D sürücüsü, gömülü harita dokuları ve ses motoru dahil).
- **Not:** `LOW` profili ilk 2,4 saniyelik soğuk JVM/JIT ısınma penceresinde ölçülmüştür; `MEDIUM` (45 FPS hedefi) 60 Hz VSync kuantizasyonu nedeniyle yaklaşık 34 FPS civarında seyretmiştir.

---

## Kurulum, Derleme ve Windows Tek-EXE Paketleme

**Gereksinim:** Kaynaktan derlemek için JDK 21 LTS (gömülü Maven Wrapper sayesinde haricî Maven gerekmez). Tek-EXE paketi Java kurulumu **gerektirmez**.

```powershell
# JUnit 5 testleri + çalıştırılabilir fat JAR
.\mvnw.cmd -B clean test package

# 3D Harekat Odası (varsayılan masaüstü modu)
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-4.7.0.jar

# Klasik renkli terminal modu
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-4.7.0.jar --cli

# Kendi kendini doğrulayan Windows x64 tek dosya EXE + SHA-256 üretimi
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\package-windows.ps1
```

### SHA-256 ve Kod İmzalama Bildirimi
- `scripts/package-windows.ps1`, gömülü `jlink` Java 21 çalışma zamanı içeren **`VATAN-3D-Windows-x64.exe`** dosyasını üretir, tüm içeriği geçici bir klasöre çıkarıp her dosyanın SHA-256 özetini doğrular ve **`VATAN-3D-Windows-x64.exe.sha256`** dosyasını yazar.
- **Kod imzası yoktur (unsigned):** Paket şu an EV/OV kod imzalama sertifikasıyla imzalanmadığı için Windows SmartScreen **"Bilinmeyen yayımcı"** uyarısı gösterebilir. Çalıştırmadan önce SHA-256 özetini doğrulayın.
- **Kayıtlar:** Oyun kayıtları ve keşif profili kullanıcı dizininde `~/.vatan/` altında tutulur.

---

## Dokunulmaz Anı Dalları

| Dal / Etiket | Commit | Durum |
|---|---|---|
| `orijinal-v3` | `b9b9fe5609671a2201d80b189338a0b78a78c91b` | Dokunulmaz AI öncesi orijinal **Beta V3.0** |
| `v3.0-orijinal` | `b9b9fe5609671a2201d80b189338a0b78a78c91b` | Dokunulmaz anı etiketi |
| `origin/master` | `e74def636773279a18eef31e0892c3fa15a5711f` | Dokunulmaz ilk sürüm geçmişi |

---

## Sürüm Geçmişi
- **`v3.0-orijinal`**: Orijinal el emeği Beta V3.0 (Ch3 & Ch5).
- **`v4.0`–`v4.5`**: Maven + JUnit 5, JSON Save/Load, 5/5 oynanabilir bölüm (`ScenarioEngine`), JavaFX 21 3D Harekat Odası, NASA SRTM/GEBCO & Natural Earth 1:50m/1:10m dijital ikiz haritaları.
- **`v4.6`**: 3 kalıcı uzman ajan (`AGENTS.md` + `.agents/`), 45 duygusal Türkçe seslendirme, Payitaht/Sancak/Karargâh 3D ayrımı ve tam Ch3/Ch5 parametre paritesi.
- **`v4.7`**: Karar Akış Şeması + `% Keşif`, `ReadingPane`, locale-bağımsız Türkçe normalizasyon (`en_US` Linux CI düzeltmesi), `StoryIntegrityTest` (71/71 test), `GraphicsQuality` (Düşük/Orta/Yüksek), önbellekleme, ses klip sızıntısı önlemi, Windows+Linux CI matrisi, SHA-256 doğrulamalı tek-EXE paketleyici ve çift dilli portföy dokümantasyonu.

---

*Tarihe ve emeğe saygıyla.*
