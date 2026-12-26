# VATAN — GÖREV M2-C-D1 Raporu (Temiz Checkout / CI Ekran Envanteri Düzeltmesi)

- **Kaynak / Dal:** `main @ af7b952` (yerel commit; **push, etiket, dal, stash/reset yok**).
- **Tetikleyen CI Hatası:** GitHub Actions koşu `51961850536` (`160656675217`, `160656675503`) — `M2CScreenAndLocaleSafetyNetTest.v3SeventeenUnreachableSurfacesMappedHonestyCheck:174` **`FileNotFound final\kanit\M0\screen_inventory.json`** (`241` test, `1` hata).
- **Kapsam sınırı:** Eldeki commit'lenmemiş M4 dosyalarına ve Codex `final/` ana belgelerine **dokunulmadı**; `final/kanit/` Git dışı kalır.

## 1. Uygulanan Değişiklik (3 dosya)
- [v3_screen_inventory.json](../../src/test/resources/fixtures/screens/v3_screen_inventory.json): Elle gözden geçirilmiş, **sıfır PII / sıfır yerel yol** içeren sabit classpath envanteri (`28` erişilebilir + `17` `DOĞRULANMADI` yüzey: `16` kod sembolü + `1` `host_env`).
- [M2CScreenAndLocaleSafetyNetTest.java](../../src/test/java/com/vatan/audit/M2CScreenAndLocaleSafetyNetTest.java): `final/kanit/M0/screen_inventory.json` yerine classpath `/fixtures/screens/v3_screen_inventory.json` okur (eksikte **koşulsuz `AssertionError`**, atlama yok). Yeni olumsuz kontrol testi `v3InventoryRejectsMissingTamperedOrUnknownEntries()` eksik kaynak, eksik satır (`16!=17`), değiştirilmiş durum (`PASS`) ve olmayan sembolü reddeder.
- [M2CScreenAndLocaleRunner.java](../../src/test/java/com/vatan/audit/M2CScreenAndLocaleRunner.java): `auditUnreachable17()` aynı classpath envanterini okur ve `expectedSymbol` doğrulamasını kaynakta çalıştırır.

## 2. Tarama ve Temiz Kopya (`git archive af7b952`, `final/kanit` YOK) Sonuçları
- **Tüm kaynak taraması:** `src/main` ve `src/test` içinde başka hiçbir test/çalışma zamanı `final/kanit` okuma bağımlılığı bulunmadı (`M2BMeasurementRunner` / `M2CScreenAndLocaleRunner` yalnız varsayılan çıktı yolu olarak yazar; `M2BCh2RecallAudit` yalnız Javadoc yorumu).
- **Düzeltme öncesi (temiz arşiv):** `BEFORE_EXIT=1` — `FileNotFound final\kanit\M0\screen_inventory.json` ([before_fix_clean_archive.txt](../kanit/M2/C-D1/before_fix_clean_archive.txt)).
- **Düzeltme sonrası (yalnız 3 M2-C-D1 dosyası, `final/kanit` YOK, sıfır M4 dosyası):**

| Koşu | Sonuç | Kanıt |
|---|---|---|
| EN tam (`clean test`, `en-US`) | **`242/242 PASS`** (`0` fail/err/skip, `EXIT=0`) | [after_fix_en_full.txt](../kanit/M2/C-D1/after_fix_en_full.txt) |
| TR tam (`clean test`, `tr-TR`) | **`242/242 PASS`** (`0` fail/err/skip, `EXIT=0`) | [after_fix_tr_full.txt](../kanit/M2/C-D1/after_fix_tr_full.txt) |
| `-Pcommercial-clean clean test package` | **`242` (`5` skip, `0` fail/err, `EXIT=0`)**, `MP3=0`, `LGPL=0`, `NOTICES=1`, `commercial.clean=true` | [after_fix_commercial_clean.txt](../kanit/M2/C-D1/after_fix_commercial_clean.txt), [jar_audit.txt](../kanit/M2/C-D1/jar_audit.txt) |

- **Linux CI:** Yerelde çalıştırılmadı (**`DOĞRULANMADI`** — push sonrası GitHub Actions Linux ile doğrulanır).

## 3. Bağımsız Doğrulama (`@m2cd1-verifier` — `CONDITIONAL_PASS` → 3 bulgu giderildi)
- İzole olumsuz kontroller: sembol bozulması (`ghostSymbol_negative_check`) **`EXIT=1`**, envanter silinmesi **`EXIT=1`**, `0` PII, `%USERPROFILE%\.vatan` **`126/126` (`0` fark)**, `STRAY_PROCS=0`.
- Düzeltme 1/2: `M2CScreenAndLocaleRunner.java:389` `location -> null` çıktısı `kind:expectedSymbol` olarak düzeltildi (kullanılmayan `File` importu kaldırıldı), `settings-tab-3-audio` çapası `UiI18n.t("Ses", "Audio")` ile tekilleştirildi, `jar_audit.txt` eklendi. Temiz kopya tekrar testi: **`6/6 PASS` (`EXIT=0`)**, `MP3=0 LGPL=0 NOTICES=1` ([fix1_m2c_test.txt](../kanit/M2/C-D1/fix1_m2c_test.txt)).
