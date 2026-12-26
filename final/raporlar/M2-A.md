# M2-A Raporu — Kayıt Güvenliği & Seçenek Kimliği (`d1935506276028eb`)

- **Dal / Taban:** Çalışma dalı **`v7`** · üst commit **`b90254b`** · ürün tabanı **`f9daba3`** (yerel M2-A commit'i `.gitignore:29` `/saves/` düzeltmesi sonrası oluşturuldu).
- **Kırmızı Çizgiler:** Ch3/Ch5, JSON senaryo/i18n verileri, oyun dengesi, M3 karıştırma sırası, ses, `Releases\`, `denetim/`, `docs/screenshots/rc/` ve Codex `final/` ana belgelerine dokunulmadı.
- **Yalıtım:** Gerçek `%USERPROFILE%\.vatan` dosyaları okunmadı/kopyalanmadı/değiştirilmedi (`-Duser.home=$env:TEMP\m2a_mvn_home`, `@TempDir`, ön-fotoğraf `$env:TEMP\m2a_vatan_pre.json`).

## 1. Düzeltme Öncesi Kök Neden (`f9daba3`)
- [before_fix_error_proof.txt](../kanit/M2/A/before_fix_error_proof.txt): `KararKaydi` yalnız görünür `secilenSik` ve metin tutuyordu; GUI (`ChoiceOrderer`: T26 `[3,2,1]`, T60 `[2,4,3,6,1,5]`) ile CLI (`[1,2,3]`, `[1..6]`) sapması ve koşullu kilit açılışında indeks kayması vardı.
- `SaveManager.yukle()` negatif `currentQuestionIndex` ve bilinen bölümlerde eksik `scenarioState`/`ch3State`/`ch5State` kabul ediyordu.

## 2. Değişen Dosyalar
- **Yeni kaynak:** [ChoiceIdentity.java](../../src/main/java/com/vatan/engine/ChoiceIdentity.java) (`208` satır) — kanonik `eventId#raw1Based`, GUI/CLI slot ayrımı, TR/EN eşleme, `secilenSik` tahmini **yasak** `resolveLegacyChoiceId`.
- **Güncellenen kaynaklar:** [KararKaydi.java](../../src/main/java/com/vatan/core/KararKaydi.java) (opsiyonel `eventId`/`choiceId` + 7-arg kurucu; 0/5-arg korundu), [SaveManager.java](../../src/main/java/com/vatan/save/SaveManager.java) (yalnız `yukle()` doğrulandı; `loadCheckpoint()` korundu), [VatanFxApplication.java](../../src/main/java/com/vatan/ui/fx/VatanFxApplication.java), [ScenarioEngine.java](../../src/main/java/com/vatan/engine/ScenarioEngine.java).
- **Test / Fixture:** [M2ASaveChoiceIdentitySafetyNetTest.java](../../src/test/java/com/vatan/save/M2ASaveChoiceIdentitySafetyNetTest.java) (`476` satır), [LongRunStabilityAndLeakTest.java](../../src/test/java/com/vatan/stability/LongRunStabilityAndLeakTest.java) (yalnız geçerli `ScenarioState` fixture eklendi; assertion değişmedi), `src/test/resources/fixtures/saves/m2a/` altında **4 anonim Git-şema fixture'ı**.

## 3. Anonim Git-Şema Fixture'ları (`src/test/resources/fixtures/saves/m2a/`)
Gerçek oyuncu kaydından kopyalanmadı; Git commit şemalarından anonim üretildi:
- `legacy_v4_1_9422b92_ch3.json` (`9422b92`, `1672 B`, `ba70f02b…f244c`) — yüklendi, değişmedi.
- `legacy_v4_2_56231cd_ch1_pre_t44.json` (`56231cd`, `1372 B`, `a4322d3f…4dabf`) — T15→`#2`, `altin_cag`'a ilerledi.
- `legacy_v4_8_956f374_ch1_slot_only_unknown.json` (`956f374`, `1586 B`, `d8db99c7…1417`) — yalnız `secilenSik` → `Optional.empty()` (sıfır tahmin).
- `legacy_v5_0_1dd2aec_ch1_pending_echo.json` (`1dd2aec`, `2610 B`, `b2f5b3a2…7c3f`) — T47 yankısı tek kez tetiklendi, yeniden yazılıp yüklendi.

## 4. Test & Güvenlik Ağı Sonuçları (JDK 21, yalıtılmış `-Duser.home`)
- **Tam paket:** `212/212` (`0` fail/err/skip, `EXIT=0`) — [mvn_full_test_jdk21.txt](../kanit/M2/A/mvn_full_test_jdk21.txt).
- **Hedefli TR (`tr-TR`):** `14/14` (`0` fail/err/skip, `EXIT=0`) — [mvn_tr_targeted.txt](../kanit/M2/A/mvn_tr_targeted.txt).
- **Hedefli EN (`en-US`):** `14/14` (`0` fail/err/skip, `EXIT=0`) — [mvn_en_targeted.txt](../kanit/M2/A/mvn_en_targeted.txt).
- **Ana yol:** Ch1 T1→T44→K/Y→TR→EN→`ch1_06_sahte_muhur#3`→yankı beklerken K/Y→EN→TR→T47 `ch1_echo_muhur` tam `1` kez→`altin_cag` (kesintisiz kontrolle stat/bölge/ilişki/bayrak/anı/seçim-ID özdeş).
- **Karşı yol:** Aynı T44 öncesi K/Y→`ch1_06_sahte_muhur#1`→`sahte_mektup_bozuldu` yok, T47 yankı `0`, T60 `#2` kilitli→`akoyuk_sehzadesi` (kontrol koşusuyla özdeş).
- **Bozuk/eksik kayıt:** 8 senaryoda `Optional.empty()` ve diskteki baytlar/SHA-256 özdeş.

## 5. Kanıt, Açık Boşluklar & Bağımsız Doğrulama
- Detaylı kanıt: [m2a_evidence.md](../kanit/M2/A/m2a_evidence.md).
- Açık boşluk: Canlı JavaFX tıklama E2E'si, kayıt şema sürümleme ve UI reddetme mesajları M2-B'ye bırakıldı.
- Bağımsız doğrulama (`@m2a-verifier`): **`CONDITIONAL PASS`** — [verifier_m2a.md](../kanit/M2/A/verifier_m2a.md), [isolation_check_m2a.json](../kanit/M2/A/isolation_check_m2a.json). `17/17` negatif harness (TR/EN), `13/13` bozuk kayıt bayt-korumalı, `%USERPROFILE%\.vatan` `0` fark (`126/126` dosya, `8/8` dizin), `STRAY_PROCS=0`.
- Commit öncesi koşul kapatıldı: `.gitignore:29` `saves/` → `/saves/` yapıldı; D1'de ise yalnız 4 onaylı fixture beyaz listeli `saves/` yapısına geçirildi.

## 6. Düzeltme 1/2 — M2-A-D1 (`2baecc96a16b0c03`, `v7 @ 1eaf9a0`)
- **`.gitignore` ([.gitignore](../../.gitignore), satır 29–37):** `saves/` + yalnız onaylı 4 `m2a` fixture'ına dar `!` beyaz listesi. Doğrulama ([d1_gitignore_check.txt](../kanit/M2/A/d1_gitignore_check.txt)): `saves/slot1.json`, `any/saves/slot.json`, `.../saves/stray.json`, `.../saves/m2a/foreign.json` **IGNORED**; 4 onaylı fixture **NOT_IGNORED** (`plainExit=1`, diskte mevcut).
- **`SaveManager.isValidSaveData` ([SaveManager.java](../../src/main/java/com/vatan/save/SaveManager.java)):** `ch1`/`ch2`/`ch4` → `scenarioState != null && 0..65`; `ch3` → `ch3State != null && 0..65`; `ch5` → `ch5State != null && 0..17`; bilinmeyen `chapterId` → **`false`** (dosya diskte değiştirilmez/silinmez). `loadCheckpoint()` sözleşmesi korundu.
- **Testler ([M2ASaveChoiceIdentitySafetyNetTest.java](../../src/test/java/com/vatan/save/M2ASaveChoiceIdentitySafetyNetTest.java), `6/6`):** Geçerli son sınırları (`ch1:65`, `ch3:65`, `ch5:17`), sınır dışı (`ch1:66/9999`, `ch2:66`, `ch4:66`, `ch3:66`, `ch5:18/999`) ve bilinmeyen bölümler (`ch99`, `unknown`) disk baytı/SHA-256 korunumu ve `slotlariListele()` dışlamasıyla doğrulandı.
- **JDK 21 koşumları (yalıtılmış `-Duser.home`):** Tam **`214/214`** ([d1_mvn_full_jdk21.txt](../kanit/M2/A/d1_mvn_full_jdk21.txt)), TR **`16/16`** ([d1_mvn_tr_targeted.txt](../kanit/M2/A/d1_mvn_tr_targeted.txt)), EN **`16/16`** ([d1_mvn_en_targeted.txt](../kanit/M2/A/d1_mvn_en_targeted.txt)) — tümünde `0` fail/err/skip.
- **Kanıt & doğrulama:** [d1_evidence.md](../kanit/M2/A/d1_evidence.md). Bağımsız D1 doğrulama (`@m2ad1-verifier`): **`PASS`** — [verifier_m2a_d1.md](../kanit/M2/A/verifier_m2a_d1.md), [isolation_check_m2a_d1.json](../kanit/M2/A/isolation_check_m2a_d1.json) (`.gitignore` `12/12 PASS`, sınırlar doğrulandı, bağımsız JDK 21 tam **`214/214`**, TR **`16/16`**, EN **`16/16`**, `%USERPROFILE%\.vatan` `0` fark `126/126`, `STRAY_PROCS=0`).
