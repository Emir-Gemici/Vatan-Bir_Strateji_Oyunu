# GÖREV GQ2 — Son Erişim, 336+17 Doğrulama, Ch5 Final ve Save/Load Raporu

- **Durum:** `GEÇTİ (KOŞULLU — dış/donanım ve kalan EN ayrıştırma notları aşağıda)` • **Köprü:** `1bc688b45458bbb7`.
- **Ölçülen SHA (`GQ2_MEASURED_SHA`):** `12f7289` (`main`, zincir `7f445ca → d3469b4 → 976cc01 → 12f7289`, `origin/main=f2d8e3f`, push **YOK**).
- **Diff & Koruma:** `7f445ca..12f7289`: `7 files, +591/-84` (limit `≤1500`); `CH3_CH5_DIFF_LINES=0`; `%USERPROFILE%\.vatan` izole; V7c/denge/stat değişikliği `0`.
- **Bağımsız Doğrulayıcı:** `ea88ceff-6738-4448-97e2-38dd0d878b3f` (`research`, `flash`) — **`CONDITIONAL PASS`** (sayısal/görsel uyum tam; L21 `"16/17 satır"` düzeltildi).

## 1. Düzeltilen Kusurlar (`d3469b4` / `976cc01` / `12f7289`)
- **720p `ch1-onboarding-preview` kırpma (`4→0`):** `onboardingHintRow`, `titleMetaBox` dışına (`hud.setCenter` tıklanabilir katman, `0 px` alt panel büyümesi) taşındı; `startGq1MatrixProbe` içinde `secondaryStatsExpanded`/`frontStripExpanded` sıfırlandı.
- **Üst toast örtüşmesi (KAPANDI):** `toastLayer` üst boşluğu `24 px` → `hudTopBar` yüksekliği `+10 px` (min `128 px`). Görsel kanıt: `final/kanit/GQ2/screens/toast_hud_clearance.png` (araç çubuğu/stat/bülten açık).
- **EN arayüz sızıntıları (`90→66`):** `negotiation`, `command`, `advisor`, `quiz`, `archive`, `demo-ending`, `ending-preview`, `ch3-random-preview`, nişan toast'ları ve `DramaticArcEngine`/`SceneDirectorEngine` etiketleri `UiI18n` ile yerelleştirildi.
- **Release & Demo launch guard (`GQ2AccessAndGuardTest` + `M2DReleaseAccessGuardTest`):** `demoMode` aktifken tüm `--gq1-*`, `--gq2-*`, probe/bench ve `--dev` erişimi kapalı (`M2D` literal uyumu korundu; `Vatan.main` profil izolasyon kontrolü eklendi).

## 2. 28 Yüzey × 12 Pencere = 336 Matris (`final/kanit/GQ2/matrix_336.{csv,json}`, SHA `12f7289`)
- **Sonuç:** `total=336`, `entered=336`, `surfaceMatched=336`, `errors=0`, `lastLineInViewport=336/336`, **`clipped=0/336`**, `nextPageSafe=336`, `readingPaneAllPreserved=336`, `langMatch=336`, `focusOwners={'Button': 336}`.
- **Görsel kanıt:** `final/kanit/GQ2/screens/ch1_onboarding_{tr,en}_720p_125.png` (720p %125'te 3/3 şık ve son satır tam görünür; önceki adımdan sönen toast şerit altında).
- **EN sızıntı ayrıştırması (`final/kanit/GQ2/en_leak_triage.{json,md}`):** `66` satır, `39` benzersiz örnek — `PROPER_NOUN_OR_HISTORICAL_PLACE: 19`, `PRESERVED_CH3_CH5_ORIGINAL: 9`, `HISTORIAN_CITATION: 2`, `REVIEW_NEEDED: 9` (kalan `cinematic`/`ch5-random-preview`/`ending-preview` veri metinleri dürüstçe işaretlendi).

## 3. Özel 17 Koşul, Launch Guard, 21:9/4K ve Gamepad (`d3469b4` yakalamaları)
- **`final/kanit/GQ2/special_17.json`:** `13 PASS`, `3 PASS_GUARDED` (`showScenarioCheatModal`, `showCh3CheatModal`, `showCh5CheatModal`: `F12` ile `devMode=false`, `modalOpened=false`, `releaseBlocked=true`), `1 DOĞRULANMADI` (`physical-os-dpi-100-125-200`). `16/17` otomasyon satırında `inputMethod`, `beforeState`, `afterState`, `closeVerified=true` (satır 17 `DOĞRULANMADI` yalnız `id`/`status`/`reason` içerir).
- **`final/kanit/GQ2/ultrawide_4k.json` (`SIMULATED_WINDOW_SIZE`):** `2560x1080` ve `3840x2160` (`en`): `surfaceMatched=true`, `vis=9/reach=9`, `lastLineInViewport=true`, `clippedNodes=[]`, `languageLeaks=[]`.
- **Gamepad:** `GQ2AccessAndGuardTest` yalnızca `SYNTHETIC_ONLY` (`start/stop` ve enum); fiziksel gamepad donanımı **`DOĞRULANMADI`**.

## 4. Ch5 Canlı GUI Final Tanığı ve Save/Load Yansıması (`d3469b4` yakalamaları)
- **`final/kanit/GQ2/ch5_gui_6ep_witness.json` + `screens/ch5_gui_6ep_politik_yukselis.png`:** Canlı 3D GUI `BALANCED`, `6 EP`, `[1,1,1,2,1,1,2,1,1,3,1,1,1,1,1,2,1]` → **`endingId="ch5_politik_yukselis"`**, `endingModalVisible=true`, `reachedPolitikYukselis=true` (`TSK=20/20, Moral=20/20, PKK=6/20, Halk=20/20, Ankara=18/25, Kurmay=19/25, Hakimiyet=30/50`). `GUI=41/42`, `CLI=40/42`; `ch5_yalniz_kurt` (`kurmay>=10`) ulaşılamaz. *Not: `toastLayer`/`pulseStack` z-sırası nedeniyle final modalı üstünde görünüyor.*
- **`final/kanit/GQ2/saveload/saveload_reflection.json` + 7 PNG:** `ch1`, `ch2`, `ch4` × `{tr, en}` (`6/6` `saveLoaded=true`, `turnBeforeSave=1 → turnAfterLoad=2`, `reflected=true`); `ch3` (`turnBefore=1 → turnAfter=2`, `advanced=true`).

## 5. Temiz Arşiv JDK 21 Testleri (`git archive 12f7289`)
| Komut | Toplam | Fail | Err | Skip | Log |
|---|---:|---:|---:|---:|---|
| `en-US` | 276 | 0 | 0 | 0 | `final/kanit/GQ2/mvn_clean_en.txt` |
| `tr-TR` | 276 | 0 | 0 | 0 | `final/kanit/GQ2/mvn_clean_tr.txt` |
| `clean verify` | 276 | 0 | 0 | 0 | `final/kanit/GQ2/mvn_clean_verify.txt` |
| `-Pcommercial-clean` | 276 | 0 | 0 | 5 | `final/kanit/GQ2/mvn_clean_cc.txt` |

## 6. Açık Kalan Maddeler
- Fiziksel OS DPI ölçeklendirmesi (`%100/%125/%200`) ve fiziksel gamepad donanımı (`DOĞRULANMADI`).
- `toastLayer` / `pulseStack` katmanlarının `modalLayer` üstünde çizilmesi (final modal görünümünde).
- `en_leak_triage.md` içindeki `9` `REVIEW_NEEDED` veri metni ve korunan Ch3/Ch5 klasik EN metinleri.
- `special_17`, `Ch5` witness, `saveload_reflection`, `ultrawide_4k` `d3469b4` yakalamalarıdır (`12f7289` ile fark yalnız `976cc01` + `12f7289` probe/label/guard literal düzenlemeleridir).
- Sıradaki görev: paketleme (bu görevde paketleme yapılmadı).
