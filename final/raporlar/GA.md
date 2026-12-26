# GA — Gerçek 3B Dünya Güncellemesi ve `O → A` Kıyas (`7.0.0-M4`)

- **Durum / SHA:** `main @ ace4dc5` (GO `25d7594` üstüne 13 seçmeli RC2 grafik dosyası + `uNeutralClay` + Ch4 etiket çakışma onarımı + Amasya köprü onarımı + `GAVisualRegressionTest`; B portre/düzeni **henüz eklenmedi**).
- **Kapsam:** `measurementScope=lwjgl_offscreen_render_loop`, `externalPresentMon=DOĞRULANMADI`.

## 1. Somut `O → A` Görsel İyileştirmeler ve Hata Onarımı
- **Seçmeli RC2 aktarımı:** `PlanarReflectionPass`, `PostProcessHdrPass`, `SettlementLayerBuilder`, `CinematicApproachController`, `VisualEnvironmentState`, `WorldDecisionVisualState`, `RenderDebugMode`, `Historical3DAssetBuilder`, `AtmosphericSkyPass`, `LivingWorldSceneBuilder`, `LivingWorldShaders`, `LwjglOffscreenRenderer`, `WarMap3DView` (tümü OpenGL 3.3 aktif kare yolunda; JavaFX fallback korundu).
- **Görülen ve düzeltilen `A_pass1` kusuru:** [A_pass1_ch1_t12_tr_1080p_near.png](../kanit/GA/screens/A_pass1_ch1_t12_tr_1080p_near.png) içinde dev taş viyadük Amasya Yalıboyu çatılarını çapraz kesiyordu → `SettlementLayerBuilder.java` içinde alçak kemerli taş köprüye (`bridgeSpan=riverHalfW+0.45f`, genişlik `0.56f`) indirildi ve [A_ch1_t12_tr_1080p_near.png](../kanit/GA/screens/A_ch1_t12_tr_1080p_near.png) ile aynı kamerada (`yaw=-2.66, pitch=-32.87, dist=28.85`) doğrulandı.
- **Diğer `O → A` sonuçları:** Ch2 Ege gemi çarpışması gitti ve su yansıması/izleri yumuşadı; Ch4 `Erzurum • 18/25` / `Batum • 8/25` etiket çakışması giderildi; Ch5 Hakkari yüksek sarı helipad direği zemine oturdu.
- **Dürüst açık gözlem:** [A_ch1_t12_tr_1080p_clay.png](../kanit/GA/screens/A_ch1_t12_tr_1080p_clay.png) içinde arazi/binalar/gökyüzü kil olurken denizde düzlemsel yansıma tonu hâlâ kısmen görünüyor; `GB` öncesinde veya `GB` sırasında kontrol edilecek.

## 2. Eşleştirilmiş `O` vs `A` Performans (`-Duser.home=%TEMP%\vatan_probe_home`)
Tam tablo: [ga_bench_summary.csv](../kanit/GA/bench/ga_bench_summary.csv). Tümü `matched=True`, `thermalAborted=False`.

| Cihaz / Mod | Çözünürlük / Kalite | Bölüm / Hareket | `O` FPS (1% Low / p99) | `A` FPS (1% Low / p99) | Maks °C |
|---|---|---|---|---|---|
| Intel (`POWER_SAVING`) | 1920×1080 `HIGH` | ch1 `static` | 60.00 (27.10 / 36.90 ms) | 59.52 (26.25 / 38.09 ms) | -1 |
| Intel (`POWER_SAVING`) | 1920×1080 `HIGH` | ch1 `orbit` | 60.00 (30.98 / 32.28 ms) | 55.94 (18.01 / 55.52 ms) | -1 |
| Intel (`POWER_SAVING`) | 1920×1080 `HIGH` | ch5 `static` | 56.71 (25.90 / 38.61 ms) | 58.95 (22.05 / 45.35 ms) | -1 |
| Intel (`POWER_SAVING`) | 1920×1080 `HIGH` | ch5 `orbit` | 59.04 (29.06 / 34.41 ms) | 56.72 (20.90 / 47.85 ms) | -1 |
| RTX 5080 (`AUTO_DGPU`) | 1920×1080 `HIGH` | ch1 `static` | 60.02 (58.11 / 17.21 ms) | 60.02 (57.83 / 17.29 ms) | 52 |
| RTX 5080 (`AUTO_DGPU`) | 2560×1600 `CINEMATIC` (`1×60s`) | ch1 `static` | 60.01 (55.07 / 18.16 ms) | 60.01 (55.95 / 17.87 ms) | 55 |

## 3. Kanıt, Testler ve Doğrulama
- **Kareler:** [GA screens/](../kanit/GA/screens/) (20 `A_*.png` + `A_pass1_ch1_t12_tr_1080p_near.png` + JSON'lar), [O screens/](../kanit/GO/screens/).
- **Maven (JDK 21, offline):** EN `261/261 PASS`, TR `261/261 PASS` ([GA EN log](../kanit/GA/mvn_en_full.txt), [GA TR log](../kanit/GA/mvn_tr_full.txt)), `CH3_CH5_DIFF_LINES=0`, `PII_FILES=0`.
- **Bağımsız Doğrulayıcı:** `CONDITIONAL_PASS → kapatıldı` (`GA Skeptical Verifier`: 27 satır, 0/8 kırık link, 6/6 `A` CSV satırı, `A_pass1` çifti, `CH3_CH5_DIFF_LINES=0`; `1600p CINEMATIC` `1×60s` eklendi; RTSS düzeltmesi sonrası `HEAD=1f434ea`).
