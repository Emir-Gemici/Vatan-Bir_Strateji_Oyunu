# GÖREV GQ1 — Erişim, 336+17 Matris ve Ch5 GUI Tanık Raporu

- **Durum:** `KISMİ / KOŞULLU` (`ch1-onboarding-preview` 720p kırpma + 90 EN sızıntı satırı açık; Ch5 düzeltmesi ve 720p %125 EN şık sarması doğrulandı).
- **Kapsam:** Köprü `a2187ccac08a1d4b` • **Ölçülen SHA:** `aae86bc` (`main`, ebeveyn `6762776`, `origin/main=f2d8e3f`, push **YOK**).
- **Diff & Koruma:** `6762776..aae86bc`: `3 files, +365/-10` (limit `≤1500`); `CH3_CH5_DIFF_LINES=0`; V7c/denge/stat değişikliği yok; `%USERPROFILE%\.vatan` izole edildi.
- **Bağımsız Doğrulayıcı:** `3658ce3c-9398-4eec-980b-56389eaad527` (`research`, `flash`) — **`CONDITIONAL PASS`** (sayısal uyumsuzluk yok; `special_17` notu ve açık kusurlar aşağıda kayıtlı).

## 1. Düzeltilen Kusurlar (`aae86bc`)
- **EN `720p %125` yatay `...` şık kesilmesi (KAPANDI):** `VatanFxApplication` içinde dar/büyütülmüş pencerelerde (`<=1440` veya `fontSizeOffset>0` veya relief) rozetler sarılı tam metnin üstüne taşındı (`minHeight=USE_PREF_SIZE`, `hCard minHeight=34`). Görsel kanıt: `final/kanit/GQ1/screens/A_ch1_t12_en_720p_125_hud.png` (3/3 EN şık eksiksiz, sıfır `...`), `A_ch1_t12_tr_720p_125_hud.png`, `A_ch1_t01_en_720p_125_hud.png`.
- **TR başlık düzeltmesi (KAPANDI):** `"3D Harekat Odası"` / `"HAREKAT ODASI"` → `"Harekât Odası"` / `"HAREKÂT ODASI"`.
- **İzole koşucu & test:** `VatanProfileGuard` `--gq1-matrix-out`, `--gq1-special17-out`, `--gq1-ch5-gui-witness` argümanlarını tanır; `GQ1AccessAndWitnessTest` 3 regresyon testi ekler.

## 2. 28 Yüzey × 12 Pencere = 336 Matris (`final/kanit/GQ1/matrix_336.{csv,json}`)
- **Özet:** `total=336`, `entered=336`, `surfaceMatched=336`, `errors=0`, `lastLineInViewport=true: 332/336`.
- **Açık kırpma (`clippedRows=4`, hepsi `ch1-onboarding-preview` @ `1280x720`):**
  - `en_1280x720_100` (`clipped=10`), `en_1280x720_125` (`clipped=11`), `tr_1280x720_100` (`clipped=10`), `tr_1280x720_125` (`clipped=11`).
- **Açık EN dil sızıntısı (`leakRows=90` = 15 yüzey × 6 EN yapılandırma):**
  - `ch2, ch3, ch5, archive, flowchart, quiz, negotiation, cinematic, demo-ending, advisor, tutorial, ch3-random-preview, ch3-ux-expanded, ch5-random-preview, ending-preview`.
  - Not: `ScreenSurfaceProbe.scanEnglishLeaks` Türkçe özel ad/tarihî metin ile gerçek arayüz sızıntısını birlikte sayar; sonraki turda ayrıştırılmalıdır.

## 3. Özel 17 Koşul (`final/kanit/GQ1/special_17.json`)
- **13 PASS:** `showDemoLockedModal`, `showDispatchContinueModal`, `showCommandModal`, `showCreditsModal`, `showCharacterDossierModal`, `settings-tab-2..5`, `show-intro-splash`, `tutorial-steps-1-plus`, `showRegionIntel-non-default`, `natural-post-choice-gui-outcomes-endings` *(not: bu satır `ch5_gui_6ep_witness.json` dosyasına atıfta bulunur; o JSON `showEndingModal` öncesi `Devam Et (Enter)` anında alındığından tam modal metni değil görsel Tur 17/17 kanıtı mevcuttur)*.
- **3 CHECK (`devMode=false` koruması beklendiği gibi aktif):** `showScenarioCheatModal`, `showCh3CheatModal`, `showCh5CheatModal` (`devCheatGuarded=false`).
- **1 DOĞRULANMADI:** `physical-os-dpi-100-125-200` (konak işletim sistemi fiziksel DPI ayarı otomasyon penceresinde değiştirilemedi).

## 4. GQ Düzeltmesi — Ch5 Erişilebilirliği (`GUI=41/42`, `CLI=40/42`)
- **GQ düzeltmesi:** Önceki `GQ.md` ifadesindeki *"2 matematiksel ulaşılamaz"* yargısı **yalnızca CLI (`0 EP`, `40/42`)** için doğrudur; genel ifade **düzeltilmiştir**.
- **Canlı 3D GUI tanığı (`BALANCED`, `6 EP`):** `i=0: COUNTER_INTELLIGENCE`, `i=3,6,9,12,15: MOBILIZE`, seçimler `[1,1,1,2,1,1,2,1,1,3,1,1,1,1,1,2,1]` (`ch5_gui_6ep_witness.json`).
- **Görsel kanıt (`screens/ch5_gui_6ep_politik_yukselis.png`):** Tur `17/17` (`TSK=19/20, Moral=20/20, PKK=8/20, Halk=20/20, Ankara=18/25, Kurmay=19/25, Hakimiyet=30/50`) ve bitiş metni *"Operasyonel başarınızdan ziyade Ankara ile kurduğunuz güçlü ilişkiler meyvesini verdi. Genelkurmay ve Hükümet sizi bir kahraman olarak görüyor."* ekranda doğrulandı.
- **Dürüst sınırlama:** `ch5_gui_6ep_witness.json` dosyasında `reachedPolitikYukselis=false` ve `modalTextSample=""` kaldı; çünkü kayıt `showEndingModal`'dan **1 tık önceki** `"Bölüm Sonu Değerlendirmesi"` (`Devam Et (Enter)`) ekranında alındı. Aynı görüntüde geçici üst bildirim (`Arşiv Belgesi Açıldı`) üst araç çubuğu düğmelerini kısmen örtüyor.
- **`ch5_yalniz_kurt`:** `kurmay>=10` eşiği nedeniyle orijinal Ch5 koduna dokunulmadan hem CLI hem GUI'de `MATHEMATICALLY_UNREACHABLE`.

## 5. Temiz Arşiv JDK 21 Testleri (`git archive aae86bc`)
| Komut | Toplam | Fail | Err | Skip | Log |
|---|---:|---:|---:|---:|---|
| `en-US` | 273 | 0 | 0 | 0 | `final/kanit/GQ1/mvn_clean_en.txt` |
| `tr-TR` | 273 | 0 | 0 | 0 | `final/kanit/GQ1/mvn_clean_tr.txt` |
| `clean verify` | 273 | 0 | 0 | 0 | `final/kanit/GQ1/mvn_clean_verify.txt` |
| `-Pcommercial-clean` | 273 | 0 | 0 | 5 | `final/kanit/GQ1/mvn_clean_cc.txt` |

## 6. Kanıtlar ve Açık İşler
- Kanıt dizini: `final/kanit/GQ1/` (`matrix_336.{csv,json}`, `special_17.json`, `ch5_gui_6ep_witness.json`, `mvn_clean_*.txt`, `screens/*.png`, `ILERLEME.md`).
- Açık işler: (1) `ch1-onboarding-preview` 720p kırpma (`4` satır), (2) `90` EN sızıntı satırının gerçek hata vs özel ad ayrıştırması, (3) `ch5_gui_6ep_witness` koşucusunun `Devam Et (Enter)` sonrası `showEndingModal` yakalaması, (4) toast-üst çubuk örtüşmesi, (5) fiziksel OS DPI `%100/%125/%200`.
