# VATAN v7 — GÖREV M2-F Raporu (Yerel CI, Ticari Profil ve M2 Kapanış — `T4`)

- **Dal / Taban:** `v7 @ 64086c7` (yerel commit; **push, etiket, yayın yok**).
- **Kırmızı çizgiler:** Ch3/Ch5, JSON senaryo/i18n, ses, `Releases\`, `Exeler\`, `v6_visual_rc2_wt`, Codex `final/` ana belgeleri ve `%USERPROFILE%\.vatan` **dokunulmadı**.

## 1. M2-F Değişiklikleri (2 dosya)
- [pom.xml](../../pom.xml) (`+2 / -1`): `<argLine></argLine>` eklendi ve Surefire `<argLine>${argLine} -Dfile.encoding=UTF-8</argLine>` yapıldı (`@{argLine}` POM özelliğini boş çözdüğü için doğrulayıcı tarafından yakalanıp düzeltildi). Böylece `.github/workflows/ci.yml` içindeki `-DargLine=-Duser.language=... -Duser.country=...` bayrakları artık çatallı JVM'e gerçekten iletilir.
- [M2FCiLocaleArgLineTest.java](../../src/test/java/com/vatan/audit/M2FCiLocaleArgLineTest.java) (`65` satır, `3` test): UTF-8 & `${argLine}` yerel ayar iletimi (`-Dvatan.expectedLocale=...`), `pom.xml` yapılandırması ve **tüm yeni M2 kaynak dosyalarının `<=1500` satır** sınırı.

## 2. Yerel CI Aynası Sonuçları (`ci.yml` paritesi, JDK 21, yalıtılmış `-Duser.home`)

| Koşu | Sonuç | Kanıt |
|---|---|---|
| EN tam CI (`-DargLine=... en-US`) | **`236/237`** (`0` err/skip; tek hata önceden var olan `StoryIntegrityTest:169` `ch2 tarihsel_hal` `IdentityHashMap` flake'i) | [mvn_ci_en_full.txt](../kanit/M2/F/mvn_ci_en_full.txt) |
| TR tam CI (`-DargLine=... tr-TR`) | **`237/237 PASS`** (`0` fail/err/skip, `EXIT=0`) | [mvn_ci_tr_full.txt](../kanit/M2/F/mvn_ci_tr_full.txt) |
| Negatif `${argLine}` kanıtı (`tr-TR` vs `en-US`) | **`EXIT=1`** (`expected: <en-US> but was: <tr-TR>`) | [mvn_argline_negative_proof.txt](../kanit/M2/F/mvn_argline_negative_proof.txt) |
| `-Pcommercial-clean clean test package` | **`232` çalıştı + `5` atlandı = `237`** (`0` fail/err, `EXIT=0`) | [mvn_ci_commercial_clean.txt](../kanit/M2/F/mvn_ci_commercial_clean.txt) |
| Commercial-clean JAR taraması (`33.665.329 B`, `7f495a5df2e2...`) | **`MP3=0`, `LGPL=0`, `commercial.clean=true`, `THIRD_PARTY_NOTICES=true`** | [commercial_clean_jar_audit.json](../kanit/M2/F/commercial_clean_jar_audit.json) |
| `WindowsLauncher.cs` (`.NET csc.exe x64`) | **`EXIT=0`** | [launcher_csc_check.txt](../kanit/M2/F/launcher_csc_check.txt) |
| İzolasyon (`%USERPROFILE%\.vatan`) | **`126/126`, `0` fark**, `STRAY_PROCS=0` | — |

*(Not: Standart geliştirme `target/classes` kaynakları `test-compile` ile geri yüklendi. Uzak GitHub Actions CI koşusu push gerektirdiğinden **`DOĞRULANMADI`**.)*

## 3. M2 Toplu Özet (`A → F`)

| Aşama | Commit | Kapsam |
|---|---|---|
| M2-A / D1 | `1eaf9a0` / `8e3428f` | `ChoiceIdentity`, `SaveManager` üst sınırları, genel `saves/` dışlaması ([M2-A.md](M2-A.md)) |
| M2-B | `993c3d1` | 10k karar ölçüm aracı, 42 son yolu (40 yasal, 2 CLI ulaşılamaz), Ch2 4 hatırlama çifti ([M2-B.md](M2-B.md)) |
| M2-C | `7d42436` | `ScreenSurfaceProbe`, OS×dil matrisi, 17 V3 `DOĞRULANMADI`, EN/CLI sızıntı kataloğu ([M2-C.md](M2-C.md)) |
| M2-D | `93efb20` | `DevAccessPolicy` (`G8` yayın profili hile/probe kilidi) ([M2-D.md](M2-D.md)) |
| M2-E | `64086c7` | `ModalOverlayController` ayrımı, tekil kapanış, `activeChoiceFuture` iptali, `6` sessiz `catch` ([M2-E.md](M2-E.md)) |
| M2-F | `<bu commit>` | Surefire `${argLine}` CI düzeltmesi, TR/commercial-clean/`csc` yeşil (`EN 236/237` mevcut flake) |

## 4. Bağımsız Birleşik Doğrulama (`M2-D + M2-E + M2-F`)
- **`@m2-final-verifier`:** **`CONDITIONAL_PASS`** (`M2-D: PASS`, `M2-E: PASS`, `M2-F: CONDITIONAL_PASS`; Fix Cycle 1 sonrası `0` engel) — [verifier_m2_def.md](../kanit/M2/F/verifier_m2_def.md), [isolation_check_m2f.json](../kanit/M2/F/isolation_check_m2f.json). (`${argLine}` pozitif TR/EN/default `EXIT=0`, negatif `EXIT=1`, `%USERPROFILE%\.vatan` `126/126` `0` fark, `STRAY_PROCS=0`; tek koşul: mevcut `StoryIntegrityTest:169` flake ve push onayı bekleyen uzak CI.)
- **M3'e bırakılan açık kalemler:** `balanced_visible` görünür şık sinyalleri (%100 eksik), Ch2 4 bayrak çelişkisi, EN sızıntıları & CLI `--lang=en`, `StoryIntegrityTest:100` `IdentityHashMap` dalgalanması, uzak CI koşusu (Osman push onayı).
