# VATAN • 29 Aralık 2026 • Yayımlı v7.7 (0c9739b)

**Yayımlandı (`origin/main`, GitHub Release `v7.7` `Latest`, Google Drive). `v7.8` backlog + insan/sistem kapıları açık.** [41 kabul maddesi](raporlar/KAPILAR.md): önceki M4 durumu 15 geçti, 6 kaldı, 20 doğrulanmadı.
- **Yayımlı sürüm:** **`0c9739b`** · `20261229T161638Z` · [GitHub Release](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v7.7) · [Google Drive](https://drive.google.com/drive/folders/1yPTsyQvVgUtgkVHdCqD-K2_JYv02He7o) · *(Yerel `O:\Vatan\VATAN-Sesli-28\VATAN-Sesli-x64.exe` `102a9c6` olarak korundu.)*

## Geçen kontroller (`0c9739b`)
- [`0c9739b` 3 paket](kanit/RC/packages/0c9739b/SHA256SUMS-v7.7.txt) (imzasız, `-Pwindows-x64` yabancı native **`0`**, `WindowsLauncher` TR/EN + eski runtime budama): `Full` `ca2b7735…` (`149.969.920` B, `244` dosya, `14` lisans incl. `LGPL-2.1.txt`, `546` MP3), `CommercialClean` `65d1c6be…` (`66.498.560` B, `243` dosya, `13` lisans, `MP3=0`, `LGPL=0`), `Demo` `14398bd4…` (`57.694.720` B, yalnız Ch1, `129` ortak birim, `264` sınıf tarandı, `MP3=0`, `LGPL=0`).
- Testler (`0c9739b`): `Full` (`tr-TR`, `en-US`) **`359/359`** (`0` atlama); `Clean`/`Demo` **`354+5`**; `CH3_CH5_DIFF_LINES=0`.
- `v7.7` teknik kazanımlar: `TerrainIndices` LOD dikiş kapatma (`16→4`, `-74%` GPU indeks bayt, `-97%` heap, `-91–95%` yükleme), `OPT-2` Ch5 projektör ([`opt2_beam_audit.json`](kanit/RC/review29/opt-agy18/opt2_beam_audit.json): `9/9` kule `0/1809` merkez, `0/21708` yan, `reappeared=0`), `Historical3DAssetBuilder` ilkel depolama (`-44%` heap), gizli `subScene` atlaması (`4800→0`), sıralı `smoothstep`, `ReadingPane` iyileştirmesi, `release.yml` `workflow_dispatch:`.
- Önceki doğrulamalar (`102a9c6` / `46710f7`): [`soak46710f7_rtxClean_noOv`](kanit/RC/lab/soak46710f7_rtxClean_noOv/audit.json) (`3.600,339 s`, `nvlddmkm=0`); `OPT-1` Intel `HIGH` tabanı ([`summary.json`](kanit/RC/review29/opt-agy18/summary.json)).

## Kalan `v7.8` backlog / insan / sistem sınırları
- **`BUG-1` ([BUG1_REPORT.md](kanit/RC/review29/bug-agy18/BUG1_REPORT.md)):** Kuzey Afrika/Sahra kar maskesi **TEMİZ**; `10` mevcut bulgu (`1 KRİTİK`, `4 YÜKSEK`, `4 ORTA`, `1 DÜŞÜK`) `v7.8`'e kaydedildi. **`OPT-1`:** PBO derinliği (`2–3`) + slack-window fence beklemesi önerildi.
- **T1 / T3 / A1 / A4 / dağıtım:** `15` aktif overlay (`T1` açık), `soakA575_intelFull` `KP41` (`T3` açık), `5` korunmuş Türkçe klip + insan dinlemesi (`A1`/`A4`), imzasız EXE (`Windows 4551`/`3077`), `T7`, `V3`, `V6`, `G4/G5`, `N2/N5/N7`, `C1/C2/C6`.

## Tasarım kararları (`K32–K34`, [KARARLAR.md](KARARLAR.md))
| Madde | Karar | Gerekçe |
|---|---|---|
| `G6` · `ch5_politik_yukselis` / `ch5_yalniz_kurt` | Seçenek A (Ch5 korunuyor) | Klasik V3 kuralı korundu (`GUI=41/42`, `CLI=40/42`) |
| `G2` · `balanced_visible >= %70` | V7c korunuyor | M3 `%100` tek rotaya çöktü; `G4/G5` insan verisi beklenecek |

## Sonraki sürüm (`v7.8`)
- `BUG1-01`..`BUG1-10`, `OPT-1` PBO yaması, insan testleri (`G4/G5`, `N5/N7`, `A4`), overlay'siz `T1`, Authenticode imza. [Ayrıntılı devir](DURUM.md) · [Açık konular](../YAPILACAKLAR.md).
