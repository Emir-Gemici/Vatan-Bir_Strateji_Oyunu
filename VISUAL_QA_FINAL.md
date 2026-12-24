# VATAN `v6.0.0-RC` — Görsel Kalite Güvence Raporu (`VISUAL_QA_FINAL.md`)

**Kaynak Dal / Commit:** `v6-definitive` (`63128f5`)
**Fiziksel Ekran:** ASUS ROG Strix G18 G815LW • `2560×1600` (16:10, %150 Windows DPI)
**Görüntü Arşivi:** [docs/screenshots/rc/](docs/screenshots/rc/)

---

## 1. Kritik Görsel/Coğrafi Hata Yakalaması ve Kapatılması (`63128f5`)
- **İlk RC İncelemesinde Yakalanan Sorun:** `rc_atlas_1920x1080.png` `read_file` ile incelendiğinde ağaçların Akdeniz üzerinde göründüğü ve şehirlerin/yolların/gemilerin NASA SRTM arazi dokusuna göre Kuzey↔Güney ters yerleştiği tespit edildi.
- **Kök Neden:** `TerrainGrid.java` ve `LwjglOffscreenRenderer.buildChunkedTerrain` kuzeyi `r=0 / v=0 / nz=-1.0 / z_gl=-44.0` olarak yerleştirirken `EraWorldBuilder.worldZFromNz` / `nzFromWorldZ` (JavaFX Y-aşağı koordinat sisteminden kopyalanan işaret nedeniyle) `nz`'yi tersliyordu (`-nz * MAP_D * 0.5`). `WarMap3DView.syncGlCamera` da `camPivot.getZ()` değerini işaretsiz aktarıyordu.
- **Uygulanan Düzeltme (`63128f5`):**
  - `EraWorldBuilder.worldZFromNz(nz)` → `(float) (nz * (MAP_D * 0.5))`
  - `EraWorldBuilder.nzFromWorldZ(wz)` → `wz / (MAP_D * 0.5)`
  - `EraWorldBuilder.buildForestInstances`: 1 hücrelik kıyı/kara güvenlik kontrolü (`grid.isLand(gr, gc)` ve 4 komşu hücre).
  - `WarMap3DView.syncGlCamera`: `float pz = (float) (-camPivot.getZ() * sz);`
  - Yeni birim testi: `GraphicsEngineCoreTest.worldZMatchesNorthUpTerrainGridAndForestNeverSpawnsInSea()`.
- **Yeniden Alınan Görsellerde Doğrulama (`read_file`):**
  - `rc_atlas_1920x1080.png`: **Karadeniz üstte**, **Akdeniz ortada**, **Kızıldeniz güneydoğuda**. `[PAYİTAHT] İstanbul • 40 m` doğrudan Boğaz üzerinde, `[SANCAK] Amasya • 411 m` iç kuzey Anadolu'da, **deniz üzerinde tek bir ağaç yok**, gemiler Akdeniz/Ege sularında.
  - `rc_ch1_amasya_2560x1600.png`: Altın saat ışığı, yumuşak toz parçacıkları, zemine oturan kaleler ve konaklar, `2560×1600` (16:10) kusursuz yerleşim.
  - `rc_ch3_en_warroom_1920x1080.png` & `rc_ch3_warroom_1920x1080.png`: Kızıl akşam atmosferi, **`Suriye • 25/25`** sağ panel içinde rahat boşlukla hizalı, kavisli çapraz kılıç arması (`HeraldryCanvas`), Boğaz'da İstanbul ve Çanakkale, temiz EN HUD.
  - `rc_ch4_erzurum_snow_1920x1080.png`: Soğuk kış ışığında karlı bazalt kaleler (Erzurum, Sarıkamış, Kars, Van, Batum, Trabzon), yumuşak kar billboard parçacıkları, sıfır deniz ağacı.
  - `rc_ch5_hakkari_night_1920x1080.png`: Okunabilir ay ışıklı dağ gecesi, beton karakol + beyaz radom + helipad minyatürleri (`Hakkari Tugayı`, `Cilo / Uludoruk`, `Yüksekova`, `Kato Dağı`, `İkiyaka Dağları`), sıfır kopuk yapı.

---

## 2. FAZ 2 Grafik Cilası Kontrol Listesi (Kapatılanlar)
- `GL_POINTS` kare parçacıkları → kamera-dönük **yumuşak billboard** (`uCamRight`/`uCamUp` + radyal üstel sönümleme).
- Yamaçta havada duran yapılar → 6 mimari arketipte **derin temel eteği** + her köy evi için gerçek arazi `sampleWorldY()`.
- Tekrarlı koni ağaçlar → **3 katmanlı köke gömülü çam**, şehir kaçınma yarıçapı, örnek bazlı dönme/rüzgâr salınımı/renk tonu/dip AO.
- Keskin gölge ve acne → **12 noktalı döndürülmüş Poisson disk PCF** + doğru `mn.b` normal haritası.
- Su/kıyı geçişi → **ACES tone-mapped kıyı köpüklü su** + `glBlendFuncSeparate` (`IntArgbPre` uyumlu).
- Harita kenar kopukluğu → mesafe-tabanlı atmosferik kenar sisi.
- Aşırı parlak odak ışıkları → dengeli altın odak / kriz nokta ışıkları.
- Kamera sertliği → üstel kamera sönümleme.

---

## 3. 8 Çözünürlük ve DPI Ölçekleme Matrisi (`63128f5` Final İkili)
> **Dürüst Ayrım:** Fiziksel test monitörü **`2560×1600 @%150`** ekranlıdır; diğer tüm boyutlar ve `-Dglass.win.uiScale` değerleri **pencere/yazılım simülasyonudur**.

| Çözünürlük / Ölçek | Tür | Dosya | Boyut | Görsel Denetim |
|---|---|---|---:|---|
| `1280×720` (16:9) | Simüle pencere | `rc_res_1280x720.png` | `680,897 B` | `read_file` ✓ Temiz, kırpılma yok |
| `1366×768` (16:9) | Simüle pencere | `rc_res_1366x768.png` | `764,046 B` | Üretildi (`exit=0`) |
| `1920×1080` (16:9) | Simüle pencere | `rc_res_1920x1080.png` | `1,526,848 B` | Üretildi (`exit=0`) |
| `1920×1200` (16:10) | Simüle pencere | `rc_res_1920x1200.png` | `1,791,222 B` | Üretildi (`exit=0`) |
| `2560×1440` (16:9) | Simüle pencere | `rc_res_2560x1440.png` | `2,960,813 B` | Üretildi (`exit=0`) |
| **`2560×1600` (16:10)** | **Fiziksel panel** | `rc_res_2560x1600.png` | `3,341,022 B` | `read_file` ✓ (`rc_ch1_amasya_2560x1600.png`) |
| `3440×1440` (21:9) | Simüle pencere | `rc_res_3440x1440.png` | `3,640,603 B` | Üretildi (`exit=0`) |
| `3840×2160` (16:9 4K) | Simüle pencere | `rc_res_3840x2160.png` | `6,369,914 B` | `read_file` ✓ Harita keskin; `%100` ölçekte HUD kompakt (Ayarlar → Arayüz Ölçeği `%150`/`%200` önerilir) |
| `%125` / `%150` / `%200` | Simüle `-Dglass.win.uiScale` | `rc_dpi_125/150/200.png` | `~1,52 MB` | `scene.snapshot` mantıksal `1920×1080` yakaladığı için fiziksel OS `%200` ölçek testi yerine geçmez |

## 4. Önceki Turda Yakalanıp Düzeltilen UI Öğeleri ve Kalan Bilinen Görsel Notlar
- **Düzeltilenler:** `"Suriye • 25/25"` sağ panel teması, koyu bronz `.combo-box` açılır menü CSS'i, Ch3 kavisli çapraz kılıç arması, EN HUD'daki Türkçe etiketler (`Emir`, `Ses`, `Bölge Hakimiyeti`, `Harita Lejantı`, `°K/°D` → `°N/°E`).
- **Bilinen Açık Görsel Notlar:** `hakkari_ch5_1993.png` ve `ottoman_ch3_1914.png` alt dokularına pişirilmiş Türkçe coğrafi yazılar (`KARADENİZ`, `KATO DAĞI` vb.) EN modunda da görünmeye devam eder; `KNOWN_ISSUES.md`'ye kaydedilmiştir.
- **Diğer Ekranlar (`docs/screenshots/rc/`):** `rc_settings_2560x1600.png`, `rc_director_ch1_1920x1080.png`, `rc_flowchart_1920x1080.png`, `rc_negotiation_1920x1080.png`, `rc_demo_ending_1920x1080.png` önceki RC yakalamasından korunmuştur (bu ekranlarda Z-ekseni değişikliğinden etkilenen 3B arazi-ağaç eşleşmesi yoktur).
