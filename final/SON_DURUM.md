# VATAN • 29 Aralık 2026 • Yerel aday 46710f7

**Yerel test için hazır. Dağıtım kararı DÜZELT.** [41 kabul maddesi](raporlar/KAPILAR.md) içinde 12 geçti, 6 kaldı, 23 doğrulanmadı. `origin/main` **`46710f7`** (doküman commit’iyle güncelleniyor).
- `O:\Vatan\VATAN-Sesli-28\VATAN-Sesli-x64.exe` hâlâ `f5d13ef` (üzerine yazılmadı).

## Geçen kontroller
- [`46710f7` 3 paket](kanit/RC/packages/46710f7/SHA256SUMS.txt) (`20261229T042040Z`, imzasız): `Full` `c324e358...` (`244` dosya, `14` lisans, özgün `LGPL-2.1.txt` dahil), `CommercialClean` `0271b65d...` (`243` dosya, `13` lisans, `MP3=0`, `LGPL=0`), `Demo` `82275735...` (yalnız Ch1, `0` `Pamukoğlu`, `MP3=0`, `LGPL=0`).
- Testler (`test-suites.json`): `Full` (`tr-TR`, `en-US`) **`329/329`**; `Clean`/`Demo` **`324+5`**. `4957ab2` [CI `52419245020`](kanit/RC/review29/ci-4957ab2.json) yeşil (yeni CI push sonrası izlenecek).
- Ses ([`verified-46710f7`](kanit/RC/voice28/verified-46710f7/audio-summary.json)): `pass3` **`15/20`** uygulandı (`yedek-4957ab2/` altında 20 yedek; `72/77` çözüldü, **`5`** inatçı klip korundu). `546/546` çözme (`11.393,99 s`), medyan `-16,4 LUFS` (`0,0` fark), tepe `-1,4 dBTP` (`pass3` `-16,5..-16,3`), **`47/47` kapanış** (yeni `OriginalAmbientAudio.start()` dahil). [`verify-4957ab2`](kanit/RC/review29/verify-4957ab2/device-all.csv) A6 `21/21`, A5 `4/4`; [`cli_235d5ac`](kanit/RC/cli_235d5ac/summary.json) `4/4`; `V2/V5/V7` `8/8`.
- Wave 4 grafik/kod: ölü HDR kapısı açıldı (`-Dvatan.hdr.disable=true` şalterli), `AnimationTimer` VSync tüketimi eklendi (**`Intel HIGH` `FX 42,76→59,59`, `gpu 8,29 ms`, `wm=0`; `RTX CINEMATIC` `FX 43,10→59,39`, `gpu 2,30 ms`; `RTX ULTRA` `FX 72,14`, `fx95 17,22 ms`, `GL 340,29`** — HDR tüm kademelerde MSAA’dan hızlı; `6` PNG incelendi, taşma yok). Ch5 çadır eteği (`skirtLow=-0,85`) boşluğu kapattı (dik sırtta hafif sütun görünümü). `Janissary Commander`, `Mustafa Kemal`, `OriginalAmbientAudio.start()` ve `196`/`162`/`187` LGPL sayımı düzeltildi.

## Kalanlar ve sınırlar
- **T3 açık:** `soak235d5ac_intelFull` **`3.600,338 s`**, `exit=0`, `nvlddmkm=0`, `24/24`, `gl=205` (watcher başlatıcı stub `33864`’ü izledi); yeni `run_soak_childpid.ps1` hazır. **Overlay’siz RTX 1h soak** bekleniyor (`MSIAfterburner`/`RTSS` yükseltilmiş, `NVIDIA Overlay` NVIDIA App’ten yeniden başlıyor; `621.47` değiştirilmedi).
- **T1 açık:** `RTX ULTRA` `GL=340,29` (`20 s`, aktif overlay) için boşta `3×60 s` overlay’siz karşılaştırma ve `Intel HIGH` boşta tekrar ölçüm açık.
- **A1 / A4 açık:** `5` inatçı replik (`ch4_03`, `ch1_m64`, `ch4_e34`, `2/Chapter3_52`, `4/Chapter3_57`) eski dosyada; `3/Chapter5_15` (`Citem'den`) dahil **insan dinlemesi yapılmadı**.
- **Dağıtım:** EXE’ler imzasız; App Control, `T7` temiz Windows, `V3` DPI, `V6` gamepad, `G4/G5` oyuncu testi, `N5/N7` editör/tarihçi ve `C6` mağaza açık.

## Alınan tasarım kararları (`K32–K34`, [KARARLAR.md](KARARLAR.md))
| Madde | Karar | Gerekçe |
|---|---|---|
| `G6` · `ch5_politik_yukselis` | Seçenek A (Ch5 korunuyor) | Klasik V3 kuralı korundu (`GUI=41/42`, `CLI=40/42`) |
| `G6` · `ch5_yalniz_kurt` | Seçenek A (bilinen sınır) | `min K=10`; Ch5 kuralları değişmedi |
| `G2` · `balanced_visible >= %70` | V7c korunuyor | M3 `%100` tek rotaya çöktü; `G4/G5` insan verisi beklenecek |

## Sonraki sürüm
- `RTX` `NVIDIA Overlay` + `MSIAfterburner`/`RTSS` kapatılıp `run_soak_childpid.ps1` ile 1 saatlik soak ve boşta `3×60 s` `T1` ölçümü.
- Dik Ch5 sırtlarında çadır eteği yerine zemin düzleştirme (`V4`), `AdvisorCouncil`/`en_ch1` kalan `"Janissary Çorbacı"` adları ve `Vatan.java` `CP857` hijyeni. [Ayrıntılı devir](DURUM.md) · [Açık konular](../YAPILACAKLAR.md).
