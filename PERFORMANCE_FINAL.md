# VATAN `v6.0.0-RC` — Performans ve 30 Dakikalık Kararlılık Raporu (`PERFORMANCE_FINAL.md`)

**Kaynak Dal / Commit:** `v6-definitive` (`63128f5`)
**Donanım:** ASUS ROG Strix G18 G815LW • Intel Core Ultra 9 275HX • **NVIDIA GeForce RTX 5080 Laptop GPU** (`16303 MiB`, Sürücü `621.47`) • 95,4 GB RAM • Windows 11 • `2560×1600` (16:10).
**Yöntem:** Aynı kamera, çözünürlük, grafik profili, VSync ve donanım koşullarında **3 tekrarlı** `--perf-probe-v6` ölçümü (`v6_rc_final_bench_r1..r3.json`) + `60 FPS` tavanlı **30 dakikalık** termal korumalı soak testi (`v6_rc_soak30m.json`).

---

## 1. Önceki (`f65f197`) vs Final RC (`63128f5`) RTX 5080 Kıyaslaması

| Senaryo | `f65f197` (Önce) | Final RC R1 / R2 / R3 | Final Medyan | Değişim | Avg / p95 / p99 (Medyan) | 1% Low (R1/R2/R3) | DC / Tris / VRAM / Sıcaklık |
|---|---:|---:|---:|---:|---:|---:|---:|
| **`ch1 ULTRA 2560×1600`** | `109,46 FPS` | `133,72 / 140,03 / 144,33` | **`140,03 FPS`** | **`+27,9%`** | `7,15 / 7,57 / 28,44 ms` | `35,08 / 35,16 / 129,88` | `38 / 158.396 / 682 MiB / 58 °C` |
| **`ch5 ULTRA 2560×1600`** | `106,21 FPS` | `138,83 / 134,27 / 135,74` | **`135,74 FPS`** | **`+27,8%`** | `7,11 / 7,43 / 19,67 ms` | `133,16 / 34,99 / 50,85` | `39 / 143.686 / 682 MiB / 59 °C` |
| **`ch1 CINEMATIC 2560×1600`** (VSync 60, 4K gölge) | `57,77 FPS` | `60,36 / 60,35 / 60,37` | **`60,36 FPS`** | **Kilitli 60 (`+4,5%`)** | `16,67 / 17,07 / 17,46 ms` | `55,40 / 58,07 / 57,28` | `38 / 156.108 / 731 MiB / 53 °C` |
| **`ch1 ULTRA 1920×1080`** | `110,53 FPS` | `144,29 / 144,33 / 144,31` | **`144,31 FPS`** | **`+30,6%`** | `6,94 / 7,51 / 7,83 ms` | `126,55 / 127,67 / 131,03` | `39 / 161.546 / 648 MiB / 59 °C` |
| `ch1 HIGH 2560×1600` (VSync 60) | — | `60,37 / 60,40 / 60,38` | `60,38 FPS` | Kilitli 60 | `16,67 / 17,08 / 17,28 ms` | `56,98 / 57,90 / 57,87` | `39 / 82.346 / 668 MiB / 52 °C` |
| `ch5 HIGH 2560×1600` (VSync 60) | — | `58,16 / 58,58 / 58,73` | `58,58 FPS` | ~60 | `16,68 / 17,08 / 17,51 ms` | `57,11 / 57,36 / 56,48` | `39 / 66.086 / 622 MiB / 54 °C` |

> **Dürüst Kare-Süresi Notu:** Kilitsiz `ULTRA 2560×1600` testinin 2,8 saniyelik kısa ölçüm penceresinde `ch1` (`R1`/`R2`) ve `ch5` (`R2`/`R3`) birer adet ~`20–28,5 ms` GC/zamanlayıcı sıçraması görmüş; `R3 ch1 ULTRA` (`129,88 FPS` 1% low) ve `R1 ch5 ULTRA` (`133,16 FPS` 1% low) ise sıfır takılmayla tamamlanmıştır. 30 dakikalık sürekli koşuda (`60 FPS` tavanlı) `p99` kare süresi `16,92–17,35 ms` bandında kaya gibi sabittir.

### JavaFX 3D Uyumluluk Modu (Aynı Koşullarda, Final RC)
- `ch1 HIGH 2560×1600`: medyan `57,87 FPS` (`49.762` üçgen, `17,51 ms`)
- `ch1 ULTRA 2560×1600`: medyan `76,24 FPS` (`49.762` üçgen, `13,15 ms`, 2.400 ağaç)
- `ch5 HIGH 2560×1600`: medyan `62,56 FPS` (`34.662` üçgen, `16,01 ms`)
- `ch5 ULTRA 2560×1600`: medyan `75,78 FPS` (`34.662` üçgen, `13,21 ms`, 2.400 ağaç)
- `ch1 HIGH 1920×1080`: medyan `61,89 FPS` (`49.762` üçgen, `16,19 ms`)

*(Not: LWJGL `ULTRA` `3×` daha fazla üçgen (`158K` vs `50K`) ve `3.600` ağaç çizmesine rağmen `2560×1600`'de JavaFX'in neredeyse **2 katı** FPS verir.)*

---

## 2. 30 Dakikalık Termal Korumalı Kararlılık (Soak) Testi (`--soak-minutes=30 --fps-limit=60`)
Döngü içeriği: 5 bölüm geçişi (`ch1..ch5`), kalite geçişleri (`MEDIUM/HIGH/ULTRA/CINEMATIC`), `Save/Load` checkpoint doğrulaması, `TR/EN` dil değişimi, tam ekran geçişi ve menü duraklatması.

- **Sonuç:** `30 / 30` örnek • `elapsedSec = 1804` • `exit = 0` • **`thermalAborted = False`** (kesme eşiği `88 °C`).
- **FPS:** min `59,93`, max `60,02`, ort **`59,95`**
- **1% Low FPS:** min `57,65`, max `59,12`, ort **`58,38`**
- **p99 Kare Süresi:** min `16,92 ms`, max `17,35 ms`, ort **`17,13 ms`**
- **JVM Heap (ham):** min `75,96 MB`, max `239,01 MB`, ort `115,17 MB`
- **JVM Heap (GC sonrası):** min `47,24 MB`, max `75,36 MB`, ort `69,99 MB` (15. dk `72,23` → 30. dk **`73,46 MB`**, son 15 dk farkı **`+1,23 MB`** — sızıntı yok!)
- **Aktif GPU Kaynak Sayısı (`gpuHandles`):** **`min = 137, max = 137`** (sıfır sızıntı)
- **Aktif İş Parçacığı (`threads`):** **`min = 10, max = 10`** (sıfır sızıntı)
- **VRAM (NVML):** min `501 MiB`, max `616 MiB`, ort **`547,9 MiB`** (30. dk: `525 MiB`)
- **GPU Sıcaklığı (NVML):** min `48 °C`, max `53 °C`, ort **`50,6 °C`**
- **GPU Gücü (NVML):** min `28,08 W`, max `42,41 W`, ort **`37,23 W`**

| Dakika | FPS | 1% Low | p99 | Heap | After GC | GPU Handles | Threads | VRAM | Sıcaklık | Güç |
|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 1 | `59,93` | `58,59` | `17,07 ms` | `239,01 MB` | `47,24 MB` | `137` | `10` | `544 MiB` | `52 °C` | `39,93 W` |
| 5 | `59,93` | `58,73` | `17,03 ms` | `89,10 MB` | `66,28 MB` | `137` | `10` | `501 MiB` | `50 °C` | `35,92 W` |
| 10 | `60,02` | `58,66` | `17,05 ms` | `169,60 MB` | `69,97 MB` | `137` | `10` | `516 MiB` | `51 °C` | `39,30 W` |
| 15 | `59,94` | `58,49` | `17,10 ms` | `151,13 MB` | `72,23 MB` | `137` | `10` | `559 MiB` | `53 °C` | `35,09 W` |
| 20 | `59,95` | `58,48` | `17,10 ms` | `152,97 MB` | `74,54 MB` | `137` | `10` | `607 MiB` | `48 °C` | `28,78 W` |
| 25 | `59,95` | `58,33` | `17,14 ms` | `152,96 MB` | `73,37 MB` | `137` | `10` | `510 MiB` | `50 °C` | `40,33 W` |
| 30 | `59,95` | `58,39` | `17,13 ms` | `200,76 MB` | `73,46 MB` | `137` | `10` | `525 MiB` | `51 °C` | `36,30 W` |

> **Ölçüm Şeffaflığı Notu:** Dış PowerShell izleyicisi (`Get-Process -Id $proc.Id`) `jpackage` başlatıcı saplamasını izlediğinden OS `WorkingSet64` sabit `8,91–9,04 MB` (`handles=123`) kaydetmiştir; gerçek JVM/OpenGL/NVML bellek, kaynak ve termal ölçümler doğrudan aktif render sürecinin içinden (`v6_rc_soak30m.json`) alınmıştır. `60` dakikalık test yerine gece güvenlik/süre dengesi gereği `30` dakikalık tam soak uygulanmıştır.

---

## 3. 3× Soğuk Yeniden Başlatma Döngüsü (`--auto-close-ms=3500`)
| Döngü | Çıkış Kodu | Süre | Kalan Süreç |
|---|---:|---:|---:|
| 1 | `0` | `6.665 ms` | `0` |
| 2 | `0` | `6.426 ms` | `0` |
| 3 | `0` | `6.370 ms` | `0` |
