# GB — Ch1 Oynanabilir "Kabartma Harita Masası" ve `O / A / B` Kıyas (`7.0.0-M4`)

- **Durum / SHA:** `main @ a2dfbac` (`GA ace4dc5/fee1ccf`, `RTSS 1f434ea` üstüne). `B` **yalnızca Chapter 1** için aktiftir; `Ch2–Ch5` `CLASSIC_3D_A` olarak korundu ([B_ch2_tr_1080p_hud.png](../kanit/GB/screens/B_ch2_tr_1080p_hud.png)).
- **Kapsam:** `measurementScope=lwjgl_offscreen_render_loop`, `externalPresentMon=DOĞRULANMADI`, fiziksel gamepad ve insan oyuncu testi `DOĞRULANMADI`.

## 1. Onaylı CC BY 4.0 Sanat Türevleri ve Uygulama
- **Kaynak / lisans:** [art_provenance.md](../kanit/GB/art_provenance.md) ve `THIRD_PARTY_NOTICES.txt` §9 (orijinal PNG'ler dokunulmadı; Lanczos türevleri: `src/main/resources/art/ch1_b/lala_cafer_portrait.png` `512×768`, `amasya_valley_vignette.png` `960×540`; oyun içi Yapım Ekibi kartına da eklendi).
- **Bileşenler:** `VisualPresentationMode` (`RELIEF_TABLE_B` / `CLASSIC_3D_A` geri dönüşü; Ch2–Ch5 daima `A`), `Ch1ReliefDecisionPanel` (canlı 3B harita çevresinde geçirgen ceviz/mat bronz masa çerçevesi, yuvarlak maskesiz `2:3` portre, kırmızı balmumu mühür, `"Önceki Belge"` dönüşü, yalnız Amasya turlarında `16:9` vadi minyatürü), `ReadingPane` yüksek kontrastlı koyu mürekkep `#221a12` + sayaç rengi.
- **Doğal `T1` vs hedef `T12`:** `T1` (`ch1_m01_saruhan_berati`, Manisa, İshak Efendi) Amasya/Lala Cafer görsellerini **açmaz**; `T12` (`ch1_01_amasya_nakil`, `runSeed=20261226`) Lala Cafer Paşa portresini (sağa bakan) ve Amasya minyatürünü açar.

## 2. Görülen ve Düzeltilen `B_pass1` Kusuru (`720p`)
- [B_pass1_ch1_t12_tr_720p_hud.png](../kanit/GB/screens/B_pass1_ch1_t12_tr_720p_hud.png) içinde **`1 / 2` sayfa sayacı krem parşömen üzerinde okunmuyordu** ve **`[3]` şıkkı kaydırma altında kesiliyordu**.
- Düzeltme: `ReadingPane` koyu sayaç rengi `#4f3518` ve `Ch1ReliefDecisionPanel` kompakt `720p` yüksekliği (`154px`, `12.5px` gövde) → [B_ch1_t12_tr_720p_hud.png](../kanit/GB/screens/B_ch1_t12_tr_720p_hud.png) içinde metin **tek sayfada** ve **`[1]–[3]` şıklarının üçü de kesilmeden** görünür.
- **Ek kareler:** [B_ch1_t12_tr_1080p_hud.png](../kanit/GB/screens/B_ch1_t12_tr_1080p_hud.png), [B_ch1_t12_en_1080p_hud.png](../kanit/GB/screens/B_ch1_t12_en_1080p_hud.png), [B_ch1_t12_tr_1080p_newangle.png](../kanit/GB/screens/B_ch1_t12_tr_1080p_newangle.png), [B_ch1_archive_tr_1080p.png](../kanit/GB/screens/B_ch1_archive_tr_1080p.png).

## 3. Eşleştirilmiş `O / A / B` Performans (`ch1`, `1920×1080 HIGH`, `fpsLimit=60`)
Tam `B` tablosu: [gb_bench_summary.csv](../kanit/GB/bench/gb_bench_summary.csv). Tümü `matched=True`, `thermalAborted=False`.

| Cihaz / Mod | `O` FPS (1% Low / p99) | `A` FPS (1% Low / p99) | `B` FPS (1% Low / p99) | Maks °C |
|---|---|---|---|---|
| Intel `ch1 static` (`3×60s`) | 60.00 (27.10 / 36.90 ms) | 59.52 (26.25 / 38.09 ms) | 52.29 (17.48 / 57.21 ms) | -1 |
| Intel `ch1 orbit` (`3×60s`) | 60.00 (30.98 / 32.28 ms) | 55.94 (18.01 / 55.52 ms) | 49.37 (16.38 / 61.06 ms) | -1 |
| RTX 5080 `ch1 static` (`B: 1×60s`) | 60.02 (58.11 / 17.21 ms) | 60.02 (57.83 / 17.29 ms) | 60.02 (57.73 / 17.32 ms) | 54 |

- **Dürüst not:** `B` Intel koşusu `1f434ea` (`prism.dirtyopts=false` tam kare `D3D9Ex` sunumu — MSI Afterburner/RTSS uyumluluğu için) açıkken alındı; RTX 5080 tam `60.02 FPS` sabit kalırken Intel iGPU'da `~7 FPS` ek sunum maliyeti gözlendi.

## 4. Testler, Güvenlik ve Paket
- **Maven (JDK 21, offline):** `en-US` `264/264 PASS` ([log](../kanit/GB/mvn_en_full.txt)), `tr-TR` `264/264 PASS` ([log](../kanit/GB/mvn_tr_full.txt)), `-Pcommercial-clean clean test package` `EXIT=0` ([log](../kanit/GB/mvn_commercial.txt)), `CH3_CH5_DIFF_LINES=0`, `PII_FILES=0`.
- **`.vatan`:** `GO` sonrasında **0 yeni değişiklik** (`126` dosyada yalnız `GO` notundaki aynı 4 dosya).
- **Bağımsız EXE (`GA+RTSS`):** `O:\Vatan\VATAN-3D-Windows-x64-v7.0.0-M4-GA-RTSS.exe` (`184.54 MB`, SHA-256 `615E56DB...84DB739F`, `CFG_DIRTYOPTS_FALSE=True`; `GB` öncesi `fee1ccf` tabanlıdır).
- **Bağımsız Doğrulayıcı:** `PASS` (`GB Skeptical Verifier`: 31 satır, 12/12 link sağlam, 3/3 CSV satırı, `B_pass1`/`B` 720p çifti, yalnız 2 onaylı PNG ve `CH3_CH5_DIFF_LINES=0` doğrulandı).
