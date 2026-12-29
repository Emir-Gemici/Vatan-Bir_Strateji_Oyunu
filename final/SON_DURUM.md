# VATAN • 29 Aralık 2026 • Yerel aday a575ceb (yayımlanmadı)

**Yerel test için hazır. Dağıtım kararı DÜZELT.** [41 kabul maddesi](raporlar/KAPILAR.md) içinde 15 geçti, 6 kaldı, 20 doğrulanmadı.
- **Son yayımlı ön sürüm:** `46710f7` (`20261229T042040Z`; `origin/main` belgeleri `31c9aaa`, [CI `52449956263`](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/actions/runs/52449956263) yeşil, `O:\Vatan\VATAN-Sesli-28\VATAN-Sesli-x64.exe` = `46710f7`).
- **Güncel yerel aday (`push`/yayın/Drive yok):** `a575ceb` (`ce11be7` + `a575ceb`, `20261229T063939Z`).

## Geçen kontroller
- [`a575ceb` 3 paket](kanit/RC/packages/a575ceb/SHA256SUMS.txt) (`20261229T063939Z`, imzasız): `Full` `93e532b4...` (`151.072.256` B, `244` dosya, `14` lisans, özgün `LGPL-2.1.txt` dahil, `546` MP3 `46710f7` ile bayt-özdeş, `lgpl=196/162/187`), `CommercialClean` `cc10d3cc...` (`67.600.896` B, `243` dosya, `13` lisans, `MP3=0`, `LGPL=0`), `Demo` `6b8884c5...` (`57.794.048` B, yalnız Ch1, `258` sınıf, `0` `Pamukoğlu`, `uEraId` projekte edilmiş).
- Testler ([`test-suites.json`](kanit/RC/packages/a575ceb/test-suites.json)): `Full` (`tr-TR`, `en-US`) **`334/334`**; `Clean`/`Demo` **`329+5`** atlama.
- İşlev ve kar görselleri: [`cli_a575ceb`](kanit/RC/cli_a575ceb/summary.json) **`4/4`** (ters yerel); [`v_probes_a575ceb`](kanit/RC/review29/v_probes_a575ceb/) Demo Ch1 + Full 4 yapılandırma **`5/5` (`glErr=0`)**; [`map29_a575ceb`](kanit/RC/review29/map29_a575ceb/summary.json) **`6/6` (`glErr=0`)** görsel incelemede ova/Ch5 ağaç ucu donu kalktı, kışlık yüksek kesim karı korundu, Ch1/2/3 karsız.
- Önceki `46710f7` ses doğrulaması korundu ([`verified-46710f7`](kanit/RC/voice28/verified-46710f7/audio-summary.json)): `546/546` çözme, `-16,4 LUFS`, `-1,4 dBTP`, `47/47` kapanış (`pass3` `15/20`, `72/77` çözüldü, `5` korundu).
- [`soak46710f7_rtxClean_noOv`](kanit/RC/lab/soak46710f7_rtxClean_noOv/audit.json) (1 sa RTX 5080 `621.47`, 0 overlay): **`3.600,339 s`**, `exit=0`, `nvlddmkm=0`, `24/24`, `gl=212`, maks `61,06 °C`, `dedicated 154,27→163,85 MiB` (iki kısa `4957ab2` CPU derlemesi çakıştı).

## Kalanlar ve sınırlar
- **T1 açık ([`t1-a575ceb.json`](kanit/RC/review29/t1-a575ceb.json), 0 overlay, HDR açık, `nvlddmkm=0`):** `Intel HIGH` VSync açık `ch1` `FX 53,18/54,26`, `ch5` `59,89/59,49`; VSync kapalı `ch1` `58,83/59,94`, `ch5` `59,93/59,96`. `RTX CINEMATIC` `GL 60,01 / FX 59,66` (`53–54 °C`). `RTX ULTRA` `n=2` `GL 377,67 / FX 82,83` (`3.` deneme `10,004 s`’de `88 °C` termal kesiciyle temiz durdu, `exit=0`). `a575_rtx_high_off` atlandı.
- **T3 açık ([`partial-summary.json`](kanit/RC/lab/soakA575_intelFull/partial-summary.json)):** `soakA575_intelFull` **`34,92 dk` (`2.095,13 s`, `11` döngü, `11/11` geri yükleme, `gl=212`, `0` uygulama hatası, `dedicated=0,26 MiB`)** noktasında harici yük kaynaklı **`Kernel-Power 41 (Bugcheck=0)`** ile kesildi (RTX `44→82 °C`, açılışta Intel DTT `10111`, 3 IPF sağlayıcı `Degraded`). Kullanıcı 1 saat tekrarı istemedi; `T3` dürüstçe açık.
- **A1 / A4 açık:** `5` inatçı replik eski dosyada; insan dinlemesi yapılmadı.
- **Dağıtım / insan kapıları:** EXE’ler imzasız; App Control, `T7`, `V3` DPI, `V6` gamepad, `G4/G5`, `N5/N7`, `C6` açık.

## Alınan tasarım kararları (`K32–K34`, [KARARLAR.md](KARARLAR.md))
| Madde | Karar | Gerekçe |
|---|---|---|
| `G6` · `ch5_politik_yukselis` | Seçenek A (Ch5 korunuyor) | Klasik V3 kuralı korundu (`GUI=41/42`, `CLI=40/42`) |
| `G6` · `ch5_yalniz_kurt` | Seçenek A (bilinen sınır) | `min K=10`; Ch5 kuralları değişmedi |
| `G2` · `balanced_visible >= %70` | V7c korunuyor | M3 `%100` tek rotaya çöktü; `G4/G5` insan verisi beklenecek |

## Sonraki sürüm
- `a575ceb`’in yayımlanması/push’u için kullanıcı onayı; makinede ASUS Intel DTT/IPF sürücü kontrolü ve başlangıç overlay hijyeni.
- Dik Ch5 sırtlarında çadır zemin düzleştirme (`V4`), `AdvisorCouncil`/`en_ch1` kalan `"Janissary Çorbacı"` adları ve `Vatan.java` `CP857` hijyeni. [Ayrıntılı devir](DURUM.md) · [Açık konular](../YAPILACAKLAR.md).
