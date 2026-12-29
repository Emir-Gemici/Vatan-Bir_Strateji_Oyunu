# VATAN • 29 Aralık 2026 • Yayımlı v7.0.0-M4 (102a9c6)

**Yayımlandı (`origin/main`, GitHub Release `v7.0.0-M4`, Google Drive). İnsan/sistem kabulü nedeniyle DÜZELT.** [41 kabul maddesi](raporlar/KAPILAR.md): 15 geçti, 6 kaldı, 20 doğrulanmadı.
- **Yayımlı sürüm:** **`102a9c6`** · `20261229T131232Z` · [GitHub Release](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v7.0.0-M4) · [Google Drive](https://drive.google.com/drive/folders/1yPTsyQvVgUtgkVHdCqD-K2_JYv02He7o) · `O:\Vatan\VATAN-Sesli-28\VATAN-Sesli-x64.exe` = `102a9c6`.

## Geçen kontroller (`102a9c6`)
- [`102a9c6` 3 paket](kanit/RC/packages/102a9c6/SHA256SUMS.txt) (imzasız, `-Pwindows-x64` yabancı native **`0`**, `WindowsLauncher` TR/EN + eski runtime budama): `Full` `22e83059...` (`149.962.752` B, `244` dosya, `14` lisans incl. `LGPL-2.1.txt`, `546` MP3 `46710f7` ile bayt-özdeş, `80`/`47` cue, `lgpl=190/162/187`), `CommercialClean` `65109367...` (`66.491.904` B, `243` dosya, `13` lisans, `MP3=0`, `LGPL=0`, `80`/`47` cue), `Demo` `cc6a87d9...` (`57.689.600` B, yalnız Ch1, `260` sınıf, `0` `Pamukoğlu`, `16`/`6` cue, yansıma: `uEraId=false`).
- Testler ([`test-suites.json`](kanit/RC/packages/102a9c6/test-suites.json)): `Full` (`tr-TR`, `en-US`) **`355/355`**; `Clean`/`Demo` **`350+5`** atlama; `0` deprecation uyarısı.
- Ch5 projektör, kar, müzik ve işlev: [`beam-check.csv`](kanit/RC/packages/102a9c6/beam-check.csv) `9/9` kule (`+1,85..+2,21`), `reappears=0`; [`beamcheck-codex.csv`](kanit/RC/packages/102a9c6/beamcheck-codex.csv) `reappeared=0/1809` (`maxRecovery<=0,000041`, `geomMiss=1`); [`snow-cells.csv`](kanit/RC/packages/102a9c6/snow-cells.csv) `southernNonZero=0, seaNonZero=0`; [`playlist-device-full.csv`](kanit/RC/packages/102a9c6/playlist-device-full.csv)/[`demo.csv`](kanit/RC/packages/102a9c6/playlist-device-demo.csv) `0` açık hat; [`cli_102a9c6`](kanit/RC/cli_102a9c6/summary.json) **`4/4`** (`en3/tr3=61`, `en5/tr5=18`); [`v_probes_102a9c6`](kanit/RC/review29/v_probes_102a9c6/) `4/4` + `demo1`; [`map29_102a9c6`](kanit/RC/review29/map29_102a9c6/summary.json) **`6/6`** (`Intel(R) Graphics`, görsel onaylı).
- [`soak46710f7_rtxClean_noOv`](kanit/RC/lab/soak46710f7_rtxClean_noOv/audit.json) (1 sa RTX `621.47`, 0 overlay): **`3.600,339 s`**, `exit=0`, `nvlddmkm=0`, `24/24`, `gl=212`, maks `61,06 °C`.

## Kalan insan / sistem sınırları
- **T1 açık ([`t1-opt-intel.json`](kanit/RC/review29/t1-opt-intel.json), 6 aktif overlay):** Wave 2 `ch1 static` GPU `-38,01%` (`11,48→7,12 ms`, `FX 53,18→59,89`), `ch1 orbit` `-17,51%` (`FX 54,26→56,79`); overlay’siz tekrar gerekli.
- **T3 açık ([`partial-summary.json`](kanit/RC/lab/soakA575_intelFull/partial-summary.json)):** `soakA575_intelFull` `34,92 dk` noktasında harici `Kernel-Power 41` ile kesildi; kullanıcı tekrar istemedi.
- **A1 / A4 açık:** `5` inatçı replik eski dosyada; insan dinlemesi yapılmadı.
- **Dağıtım / insan kapıları:** EXE’ler imzasız (App Control / SmartScreen); `T7`, `V3` DPI, `V6` gamepad, `G4/G5`, `N5/N7`, `C1/C2/C6` açık.

## Alınan tasarım kararları (`K32–K34`, [KARARLAR.md](KARARLAR.md))
| Madde | Karar | Gerekçe |
|---|---|---|
| `G6` · `ch5_politik_yukselis` / `ch5_yalniz_kurt` | Seçenek A (Ch5 korunuyor) | Klasik V3 kuralı korundu (`GUI=41/42`, `CLI=40/42`) |
| `G2` · `balanced_visible >= %70` | V7c korunuyor | M3 `%100` tek rotaya çöktü; `G4/G5` insan verisi beklenecek |

## Sonraki sürüm
- İnsan testleri (`G4/G5`, `N5/N7`, `A4`), overlay’siz `T1`, Authenticode kod imzalama ve `VatanFxApplication` modülerleştirme. [Ayrıntılı devir](DURUM.md) · [Açık konular](../YAPILACAKLAR.md).
