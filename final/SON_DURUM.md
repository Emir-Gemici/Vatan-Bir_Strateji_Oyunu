# VATAN • 29 Aralık 2026 • main adayı 22acbd0 (Release/Drive: 46710f7)

**Yerel test için hazır. Dağıtım kararı DÜZELT.** [41 kabul maddesi](raporlar/KAPILAR.md) içinde 15 geçti, 6 kaldı, 20 doğrulanmadı.
- **Son yayımlı ön sürüm (GitHub Release/Drive):** `46710f7` (`20261229T042040Z`, [CI `52449956263`](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/actions/runs/52449956263) yeşil, `O:\Vatan\VATAN-Sesli-28\VATAN-Sesli-x64.exe` = `46710f7`).
- **Güncel `main` adayı (`origin/main` pushlandı; Release/Drive henüz güncellenmedi):** `22acbd0` (`b5579b5..22acbd0`, `20261229T111926Z`).

## Geçen kontroller
- [`22acbd0` 3 paket](kanit/RC/packages/22acbd0/SHA256SUMS.txt) (imzasız): `Full` `4848476c...` (`151.099.392` B, `244` dosya, `14` lisans incl. `LGPL-2.1.txt`, `546` MP3 `46710f7` ile bayt-özdeş, `80`/`47` cue, `lgpl=190/162/187`), `CommercialClean` `c90a4ce9...` (`67.628.544` B, `243` dosya, `13` lisans, `MP3=0`, `LGPL=0`, `80`/`47` cue), `Demo` `35eb3471...` (`57.808.384` B, yalnız Ch1, `260` sınıf, `0` `Pamukoğlu`, `16`/`6` cue, yansıma: `PBR_INST_VS`/`PARTICLE_VS` `uEraId=false`).
- Testler ([`test-suites.json`](kanit/RC/packages/22acbd0/test-suites.json)): `Full` (`tr-TR`, `en-US`) **`354/354`**; `Clean`/`Demo` **`349+5`** atlama.
- Ch5 projektör, kar, müzik ve işlev: [`beam-check.csv`](kanit/RC/packages/22acbd0/beam-check.csv) `9/9` kule zeminin üstünde (`+1,85..+2,21`), `reappears=0`; [`beamcheck-codex.csv`](kanit/RC/packages/22acbd0/beamcheck-codex.csv) `reappeared=0/1809` (`maxRecovery<=0,000041`, `geomMiss=1`); [`snow-cells.csv`](kanit/RC/packages/22acbd0/snow-cells.csv) `southernNonZero=0, seaNonZero=0`; [`playlist-device-full.csv`](kanit/RC/packages/22acbd0/playlist-device-full.csv)/[`demo.csv`](kanit/RC/packages/22acbd0/playlist-device-demo.csv) `0` açık hat; [`cli_22acbd0`](kanit/RC/cli_22acbd0/summary.json) **`4/4`**; [`v_probes_22acbd0`](kanit/RC/review29/v_probes_22acbd0/) `4/4` Full + `demo1` (`60,20 FPS`); [`map29_22acbd0`](kanit/RC/review29/map29_22acbd0/summary.json) **`6/6`** (`Intel(R) Graphics`, görsel onaylı).
- [`soak46710f7_rtxClean_noOv`](kanit/RC/lab/soak46710f7_rtxClean_noOv/audit.json) (1 sa RTX `621.47`, 0 overlay): **`3.600,339 s`**, `exit=0`, `nvlddmkm=0`, `24/24`, `gl=212`, maks `61,06 °C`.

## Kalanlar ve sınırlar
- **T1 açık ([`t1-opt-intel.json`](kanit/RC/review29/t1-opt-intel.json), HDR açık, 6 aktif overlay):** Wave 2 `ch1 static` GPU `-38,01%` (`11,48→7,12 ms`, `FX 53,18→59,89`), `ch1 orbit` `-17,51%` (`FX 54,26→56,79`); VSync kapalı `ch1 static` `FX 59,89` (`fx95 17,28 ms`). 60 FPS altı koşular nedeniyle açık; overlay’siz tekrar gerekli.
- **T3 açık ([`partial-summary.json`](kanit/RC/lab/soakA575_intelFull/partial-summary.json)):** `soakA575_intelFull` `34,92 dk` (`11/11`, `0` uygulama hatası, `dedicated=0,26 MiB`) noktasında harici `Kernel-Power 41` ile kesildi; kullanıcı tekrar istemedi.
- **A1 / A4 açık:** `5` inatçı replik eski dosyada; insan dinlemesi yapılmadı.
- **Dağıtım / insan kapıları:** EXE’ler imzasız; App Control, `T7`, `V3` DPI, `V6` gamepad, `G4/G5`, `N5/N7`, `C1/C2/C6` açık.

## Alınan tasarım kararları (`K32–K34`, [KARARLAR.md](KARARLAR.md))
| Madde | Karar | Gerekçe |
|---|---|---|
| `G6` · `ch5_politik_yukselis` / `ch5_yalniz_kurt` | Seçenek A (Ch5 korunuyor) | Klasik V3 kuralı korundu (`GUI=41/42`, `CLI=40/42`) |
| `G2` · `balanced_visible >= %70` | V7c korunuyor | M3 `%100` tek rotaya çöktü; `G4/G5` insan verisi beklenecek |

## Sonraki sürüm
- Kullanıcı onayıyla `22acbd0` paketlerinin Release/Drive yüklemesi; overlay’siz `T1` doğrulaması, kod imzalama ve insan/dış oyuncu testleri. [Ayrıntılı devir](DURUM.md) · [Açık konular](../YAPILACAKLAR.md).
