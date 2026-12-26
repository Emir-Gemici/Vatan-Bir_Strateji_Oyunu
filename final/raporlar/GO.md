# GO — Dokunulmamış `O` Referans Kareleri ve GPU Tabanı (`7.0.0-M4`)

- **Durum / SHA:** `main @ 8e96d0c` (G4 `bde88d9` üstüne yalnızca ölçüm/kil kancaları + test; görsel stil/shader/HUD değişikliği **yok**).
- **Kapsam:** `measurementScope=lwjgl_offscreen_render_loop`, `externalPresentMon=DOĞRULANMADI`.

## 1. GPU Yönlendirme Kanıtı (`LWJGL-OpenGL3.3`)
- Çıplak `java.exe`: `POWER_SAVING` → `Intel(R) Graphics` (`matched=true`); `AUTO_DGPU` → `Intel(R) Graphics` (`matched=false`, Optimus pin).
- Geçici `jpackage` + `PeGpuExportPatcher` (`.vgpu`):
  - `VATAN-PowerSave.exe` (`POWER_SAVING`): `Intel(R) Graphics`, `OpenGL 3.3.0 - Build 32.0.101.8860`, **`matched=true`** ([kanıt](../kanit/GO/gpu_probe_launcher_intel.json)).
  - `VATAN.exe` (`AUTO_DGPU`): `NVIDIA GeForce RTX 5080 Laptop GPU/PCIe/SSE2`, `OpenGL 3.3.0 NVIDIA 621.47`, `529/16303 MiB`, `52 °C`, **`matched=true`** ([kanıt](../kanit/GO/gpu_probe_launcher_rtx.json)).

## 2. Sıralı, Termal Korumalı (`88 °C`) `O` Performans Tabanı (`3×60s`, `warmup=15s`)
Tam tablo: [go_bench_summary.csv](../kanit/GO/bench/go_bench_summary.csv). Tümü `thermalAborted=False`.

| Cihaz / Mod | Çözünürlük / Kalite | FPS Limit | Bölüm / Hareket | Medyan FPS | 1% Low | p99 (ms) | Maks °C |
|---|---|---|---|---:|---:|---:|---:|
| Intel (`POWER_SAVING`) | 1920×1080 `HIGH` | 60 | ch1 `static` / `orbit` | 60.00 / 60.00 | 27.10 / 30.98 | 36.90 / 32.28 | -1 |
| Intel (`POWER_SAVING`) | 1920×1080 `HIGH` | 60 | ch5 `static` / `orbit` | 56.71 / 59.04 | 25.90 / 29.06 | 38.61 / 34.41 | -1 |
| RTX 5080 (`AUTO_DGPU`) | 1920×1080 `HIGH` | 60 | ch1 `static` / `orbit` | 60.02 / 60.02 | 58.11 / 58.07 | 17.21 / 17.22 | 51 / 50 |
| RTX 5080 (`AUTO_DGPU`) | 1920×1080 `HIGH` | 60 | ch5 `static` / `orbit` | 60.02 / 60.02 | 57.67 / 57.99 | 17.34 / 17.24 | 50 / 50 |
| RTX 5080 (`AUTO_DGPU`) | 2560×1600 `CINEMATIC` | 60 | ch1 `static` | 60.01 | 55.07 | 18.16 | 52 |
| RTX 5080 (`AUTO_DGPU`) | 2560×1600 `ULTRA` | 0 | ch1 `static` | 547.72 | 58.09 | 17.21 | 87 |

## 3. Referans Kareler ve Somut Kusur Özeti
- **Tekrar komutu:** [repro_go.ps1](../kanit/GO/repro_go.ps1) (`-Prefix O|A|B`, `-Duser.home=%TEMP%\vatan_probe_home` ile yalıtıldı).
- **Kilitli `ch1_t12` kamera:** `yaw=-2.66, pitch=-41.78, dist=64.08` (`ch1_01_amasya_nakil`, `runSeed=20261226`). Doğal `T1` (`ch1_m01_saruhan_berati`) ayrı çekildi.
- **20 PNG + JSON:** [screens/](../kanit/GO/screens/) (`ch1_t01`, `ch1_t12` `hud/rep2/en/nohud/clay/near/far/720p/1600p/post/next`, `ch2..ch5` `hud/nohud`).
- **Tekrar farkı:** `hud` vs `rep2`: `%27.964` piksel, `mean=0.2994/255`, `max=219` (canlı su dalgası/parçacık/gemi animasyonu).
- **Kusur kaydı:** [o_visual_audit.md](../kanit/GO/o_visual_audit.md) — gemi çarpışması ve kıyı kesmesi, parlak beyaz üçgen izler, Amasya/Ch5 yüzen-batan temeller ve siyah sırt boşlukları, gökyüzü/ışık uyumsuzluğu, 720p'de [2]/[3] şık kesilmesi, daire portre, Erzurum/Batum etiket çakışması.

## 4. Testler, Dürüst Bulgular ve Doğrulama
- **Maven (JDK 21, offline):** EN `256/256 PASS` ([log](../kanit/GO/mvn_en_full.txt)), TR `256/256 PASS` ([log](../kanit/GO/mvn_tr_full.txt)), `CH3_CH5_DIFF_LINES=0`, `PII_FILES=0`.
- **Dürüst `.vatan` notu:** `GO` koşuları varsayılan `user.home` ile çalıştığından `%USERPROFILE%\.vatan` içinde 4 dosya güncellendi (`profile.json`, `checkpoints\ch1\{ch1_01_amasya_nakil,ch1_m01_saruhan_berati}.json`, `checkpoints\ch4\ch4_e01_erzincan_1918.json`). `GA`/`GB` için `repro_go.ps1` `-Duser.home=%TEMP%\vatan_probe_home` ile yalıtıldı.
- **Bağımsız Doğrulayıcı:** `PASS` (`GO Skeptical Verifier`: 34 satır, 8/8 link sağlam, `20` `O_*.png`, `10/10` CSV satırı, dual-GPU JSON'lar ve `CH3_CH5_DIFF_LINES=0` doğrulandı).
