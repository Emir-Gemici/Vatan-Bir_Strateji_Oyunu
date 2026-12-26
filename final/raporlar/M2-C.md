# VATAN v7 — GÖREV M2-C Raporu (Ekran Kimliği, Son Satır, OS×Dil, Sızıntı & Kusur Regresyonu)

- **Dal / Taban:** `v7 @ 993c3d1` (yerel; commit/push yapılmadı)
- **Kapsam:** Salt okunur tanılama sondası + OS×uygulama dili çaprazlama + UTF-8 CLI + V3 17 erişilemeyen durum envanteri + statik kusur taraması
- **Kırmızı çizgiler:** Oyun mantığı, düzen, görsel, denge, senaryo/i18n JSON, ses, Ch3/Ch5, `pom.xml`, `.gitignore` ve Codex kontrol dosyaları değiştirilmedi.

## Teslimatlar (5 dosya)

| Dosya | Satır / Fark | Rol |
|---|---|---|
| [ReadingPane.java](../../src/main/java/com/vatan/ui/fx/ReadingPane.java) | `+20 / -0` | Paket-içi salt okunur getter'lar (`getPageCount`, `getCurrentPage`, `getCurrentPageText`, `getDisplayedBodyText`, `getPagesSnapshot`, `isBodyWithinAreaBounds`) |
| [ScreenSurfaceProbe.java](../../src/main/java/com/vatan/ui/fx/ScreenSurfaceProbe.java) | `484` | Gerçek sahne grafiği kimliği, `ReadingPane` son satır/metin korunumu, dış çerçeve taşma ve EN Türkçe-sızıntı taraması (sıfır PII JSON) |
| [VatanFxApplication.java](../../src/main/java/com/vatan/ui/fx/VatanFxApplication.java) | `+19 / -1` | `--screen-probe=<path>` salt okunur tetikleyicisi (`skipIntroFlag` + daemon `vatan-screen-probe`) |
| [M2CScreenAndLocaleRunner.java](../../src/test/java/com/vatan/audit/M2CScreenAndLocaleRunner.java) | `437` | 10 canlı JDK 21 GUI + 4 UTF-8 CLI + 17 V3 yüzey + statik tarama koşucusu |
| [M2CScreenAndLocaleSafetyNetTest.java](../../src/test/java/com/vatan/audit/M2CScreenAndLocaleSafetyNetTest.java) | `214` | Hızlı başlıksız JUnit 5 (4× OS×dil saf mantık, sonda karşı örnekleri, sıfır çıplak case guard, 17 yüzey dürüstlüğü, non-bug-freezing kusur testi) |

## Canlı Ölçüm Özeti

- **Koşucu:** [runner_run.txt](../kanit/M2/C/runner_run.txt) (`162.437 ms`, `EXIT: 0`) — ham veri: [m2c_screen_locale_matrix.json](../kanit/M2/C/m2c_screen_locale_matrix.json)
- **GUI (10 izole JDK 21 süreci):** Tümü `exit=0`, `SCREEN_PROBE_SAVED` doğrulandı, `clips=0`:
  - `menu` 4/4 `(tr-TR|en-US)×(tr|en)` @ `1280x720`: `detected=menu`, TR `leaks=0`, EN `leaks=3`.
  - `ch1` `(tr-TR,tr)` & `(en-US,en)` @ `720p` + `(en-US,en)` @ `1080p`: `detected=hud_ch1`, `readingPane` son satır görünür ve metin korundu; TR `leaks=0`, EN `leaks=3` (`3D Harekat Odası`, `Divan Influence`, `İshak Efendi`).
  - `medals` `(en-US,en)` @ `720p`: `detected=modal:nişan_madalyalar_0_17`, **`leaks=38`** (modal neredeyse tamamen Türkçe).
  - `ch3-ux-expanded` `(tr-TR,tr)` @ `720p`: `detected=hud_ch3`, `leaks=0`, `clips=0`.
  - `settings` `(tr-TR,en)` @ `720p`: `detected=modal:settings_vatan_tarihsel_strateji_simülasyonu_v6_`, `leaks=4`.
  - Negatif karşı örnekler: `menu_vs_atlas` ve `ch1_en_vs_tr` beklendiği gibi hata üretti.
- **CLI (4 izole UTF-8 süreci):** `cli_trTR_tr`, `cli_trTR_en`, `cli_enUS_tr`, `cli_enUS_en` — dördü de `BitisEkrani.EmegiGecenlerBitis()` yavaş çıkışı nedeniyle 20 sn zaman aşımına uğradı (`exit=-1`) ve Windows Jansi `AnsiConsole.systemInstall()` çıktısında `\uFFFD` gözlendi. `--lang=en` kullanan iki süreçte de Türkçe `"15 Olay"` doğrulandı (`N2` kusuru aktif).
- **Statik denetim:** Çıplak `.toLowerCase()`/`.toUpperCase()` = **`0`**. Yerelsiz `String.format("...")` = **`1`** (`ScenarioEngine.java:279`). `VatanFxApplication.java` içinde `setTitle(... + " — 3D Harekat Odası")` 2 noktada sabit Türkçe (`L236`, `L3664`) — koşucudaki `setTitle\\([^)]*` regex'i `bannerTitle()` parantezinde durduğu için `hardcodedStageTitleHits` boş döndü; canlı JSON kanıtında 6/6 EN GUI koşusunda doğrulandı.
- **V3 erişilemeyen 17 yüzey ([screen_inventory.json](../kanit/M0/screen_inventory.json)):** 16 kod yüzeyi `VatanFxApplication.java` içinde doğrulandı + 1 host DPI satırı; tamamı dürüstçe **`DOĞRULANMADI`**.

## Kataloglanan Kusurlar (Düzeltilmedi — M4/M5)

Tam liste: [m2c_defect_catalog.md](../kanit/M2/C/m2c_defect_catalog.md) ve [m2c_defect_catalog.json](../kanit/M2/C/m2c_defect_catalog.json) (`9` kayıt).
- **Yüksek (`N2`):** `Vatan.java:113-195` CLI `--lang=en` yok sayıyor (`"15 Olay"`, `"BÖLÜM SEÇİMİ"`).
- **Orta (`N1/N2`):** EN modda `stage.setTitle` sabit Türkçe (`"3D Harekat Odası"`), `medals` modalı (`38` sızıntı), `settings` (`4` sızıntı), `menu`/`ch1` (`3` sızıntı).
- **Düşük (`T`):** `ScenarioEngine.java:279` yerelsiz `String.format`.
- **Ek gözlem (CLI):** Jansi/Windows konsol kod sayfası `\uFFFD` bozulması ve `EmegiGecenlerBitis()` >20 sn kapanış süresi.

## Doğrulama Sonuçları

| Koşu | Sonuç | Kanıt |
|---|---|---|
| Hedefli TR (6 test sınıfı) | `31/31` yeşil (`EXIT=0`) | [mvn_tr_targeted.txt](../kanit/M2/C/mvn_tr_targeted.txt) |
| Hedefli EN (6 test sınıfı) | `31/31` yeşil (`EXIT=0`) | [mvn_en_targeted.txt](../kanit/M2/C/mvn_en_targeted.txt) |
| `-Dvatan.m4.strictLocale=true` | Beklendiği gibi kırmızı (`EXIT=1`) | [mvn_strict_locale.txt](../kanit/M2/C/mvn_strict_locale.txt) |
| Tam JDK 21 paketi | `225/226` yeşil (`1` mevcut dalgalanma: `StoryIntegrityTest:169` ch2 `tarihsel_hal`) | [mvn_full_jdk21.txt](../kanit/M2/C/mvn_full_jdk21.txt) |
| PII ve kapsam | `PII_PATH_HITS=0`, `PII_USER_HITS=0`, `src/main/` yalnız 2 minimal diff + 1 yeni dosya | — |

## Kabul Etkisi ([KABUL.md](../KABUL.md))

- **N2 / N1 / V3:** Kanıt tabanı ve otomatik regresyon ağı hazır; `N1/N2` aktif kusurlar nedeniyle `K`, `V3` (17 yüzey) `D` (`DOĞRULANMADI`) kalır.

- **Sonda sınırları (M4/M5 için açık):** `clips=0` yalnız dış sahne çerçevesi taşmasını ölçer (`ScrollPane` içi/ellipsis kırpılmasını görmez); `ReadingPane` `isBodyWithinAreaBounds()` sıkıştırılmış `layoutBounds` ölçer ve `\R` böler; `matchesRequestedSurface` modal adlarını kaba eşler; EN beyaz listesinde `Kazım`/`İkiyaka`/`İshak` eksiktir ve `"Divan"` yanlış pozitif verir (gerçek sızıntı: `stageTitle`, `medals` `35+/38`, `settings` `2/4`, `atlas` `6/6`).

## Bağımsız Doğrulayıcı

- **`@m2c-verifier`:** **`CONDITIONAL_PASS`** — [verifier_m2c.md](../kanit/M2/C/verifier_m2c.md), [isolation_check_m2c.json](../kanit/M2/C/isolation_check_m2c.json) (canlı `atlas` negatif kontrolü `PASS`, CLI `12s` teyit, TR/EN `31/31 PASS`, `strictLocale=true EXIT=1`, `17/17` V3 `DOĞRULANMADI`, `%USERPROFILE%\.vatan` `126/126` `0` fark, `STRAY_PROCS=0`).
