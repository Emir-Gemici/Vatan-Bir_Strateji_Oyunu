# VATAN • 29 Aralık 2026 • Yerel aday 235d5ac

**Yerel test için hazır. Dağıtım kararı DÜZELT.** [41 kabul maddesi](raporlar/KAPILAR.md) içinde 12 geçti, 6 kaldı, 23 doğrulanmadı. `origin/main` `4957ab2` (CI yeşil), `235d5ac` yerel commit (push/yayın yok).
- `O:\Vatan\VATAN-Sesli-28\VATAN-Sesli-x64.exe` hâlâ `f5d13ef` (`235d5ac` ile güncellenmedi).

## Geçen kontroller
- [`235d5ac` 3 paket](kanit/RC/packages/235d5ac/SHA256SUMS.txt) (`20261229T022919Z`, imzasız): `Full` `66b3ca87...`, `CommercialClean` `bbbf2a00...`, `Demo` `d83a366b...`. Her birinde `243` dosya, `13` lisans, `11` eski kayıt `0`; temiz/demo `MP3=0`, `LGPL=0`; Demo yalnız Ch1 (TR+EN `Pamukoğlu` sızıntısı kapatıldı).
- Testler (`test-suites.json`): `Full` (`tr-TR`, `en-US`) **`329/329`**; `Clean`/`Demo` **`324+5`**. `4957ab2` [Windows+Ubuntu CI `52419245020`](kanit/RC/review29/ci-4957ab2.json) yeşil.
- Ses ([`verified-4957ab2`](kanit/RC/voice28/verified-4957ab2/audio-summary.json), `235d5ac` ile `546/546` bayt-eşit): `57` hatalı okuma yenilendi, medyan `-16,4 LUFS`, tepe `-1,4 dBTP`, **`47/47` kapanış**. [A6 `21/21` ve A5 `4/4`](kanit/RC/review29/verify-4957ab2/device-all.csv) geçti.
- Terminal/GUI: [`cli_235d5ac`](kanit/RC/cli_235d5ac/summary.json) 4/4 ters yerelle geçti (`0` ham anahtar). Canlı 4 overlay (`RTSS`, `MSIAfterburner`, `NVIDIA Overlay`, `IntelGraphicsSoftware.Overlay`) tespit edildi. `V2/V5/V7` probu `235d5ac` temiz JAR’da `8/8` (`0` çakışma, `V5` sayfalama, `F10→ESC`). Wave 2’de 13 yankı EN `speaker`, `creditsContent(true)`, Amasya `1541–1549` ve C2 (`STEAM_STORE_PAGE.md`) düzeltildi.

## Kalanlar ve sınırlar
- **T3 açık:** [`soak235d5ac_intelFull`](kanit/RC/lab/soak235d5ac_intelFull/audit.json) (Intel `Full`, 4 aktif overlay açık) **`3.600,338 s`**, `exit=0`, `nvlddmkm=0`, `appErr=0`, `24/24` dönüş/ses, `gl=205`, `jvmThreads=23/25`, `committed 816→288 MiB`, `direct 24,73→12,04`, `Code +4,79 MiB` (ikinci yarı); ancak watcher alt `java.exe` (`36952`) yerine başlatıcı stub’ını (`33864`) ölçtüğü için OS özel bellek/WS/handle/GPU ve overlay’siz **RTX** 1 saatlik soak açık. Önceki Intel koşularında `D2` sıçramaları JIT `Code` (`+7,3–8,1 MiB/sa`) ve `Arena Chunk` ile açıklandı.
- **T1 açık:** VSync açıkken `43,10 FPS` beat ve `review29_intel_high_off` eşzamanlı yük etkisi; boşta yeniden ölçüm gerekiyor.
- **A1 / A4 açık:** `20` belirsiz replik (`14 FAIL + 6 WARN`) eski dosyada kaldı; `57` yeniden okuma tek ses (`tr-TR-AhmetNeural`) ve `-17,4 LUFS` (`1,0 LU` alçak). **İnsan dinlemesi yapılmadı.**
- **Lisans/yayın:** `Full` `licenses/` içinde `LGPL-2.1.txt` eksik; belgelerde `187` yazarken JAR taraması `196` girdi (`162` `.class`) buldu. EXE’ler imzasız; App Control, `T7` temiz Windows, `V3` fiziksel DPI, `V4` çadır eteği, `V6` gamepad, `G4/G5` oyuncu testi, `N5/N7` editör/tarihçi ve `C6` mağaza açık.

## Yalnız senin karar verebileceğin konular
| Madde | Seçenek A (Mevcut kuralı koru) | Seçenek B (Kural/eşik/maliyet adayı) | Not / Gereken kanıt |
|---|---|---|---|
| `G6` · `ch5_politik_yukselis` (`A>=18 && K>=18`) | Ch5 ve EP aynı (`CLI=40/42`, `GUI=41/42`); `KALDI` | CLI’a 5–6 EP eşdeğeri veya koşul `<=16` | Ch5/CLI değişimi onayı + yeniden doğrulama |
| `G6` · `ch5_yalniz_kurt` (`K<=8 && A<=8`) | Ch5 aynı (`min K=10`, ulaşılamaz); `KALDI` | Eşik gevşetme (`K<=10` tek başına yetmez) veya `ΔK<=-2` / başlangıç `K<=13` | 20.928 yaprak DP + canlı tanık |
| `G2` · `balanced_visible >= %70` | V7c + `%70` (`%68,96 / %62,70 / %69,38`); `KALDI` | G2 hedefini insan testiyle güncelle veya M3’e dön | M3 `%100` tek rotaya çöktü; yeni tohum şart |

- Ayrıca: `20` belirsiz replikte 3. deneme, sürücü/overlay kapatma, dış dağıtım, imza ve hedef cihaz ilke denetimi senin kararındadır.

## Sonraki sürüm
- `LwjglOffscreenRenderer.java:976-977` ölü HDR kapısı (`ensureTargets`, V1:A onayı öncesi açma), `AnimationTimer` VSync tüketimi ve `fpsLimit==0` PBO okuma sınırlaması (`T1`).
- Ch5 çadır eteği (`Historical3DAssetBuilder.java:861-865`, `V4`), `CharacterPsychologyEngine` `"Janissary Çorbacı"` bağ anahtarı, `BitisEkrani.java:86` `"Mustafa Kamal"` editör kontrolü.
- `Vatan.java` `tasklist` CP857 küçük notu ve `OriginalAmbientAudio.start()` `join` hijyeni. [Ayrıntılı devir](DURUM.md) · [Açık konular](../YAPILACAKLAR.md).
