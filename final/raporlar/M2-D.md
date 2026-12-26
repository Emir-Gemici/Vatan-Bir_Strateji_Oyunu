# VATAN v7 — GÖREV M2-D Raporu (Yayın Profilinde Geliştirici & Hile Erişimi Kilidi — `G8`)

- **Dal / Taban:** `v7 @ 7d42436` (yerel commit; push/etiket/yayın yok).
- **Kırmızı çizgiler:** Ch3/Ch5 olay sınıfları, JSON senaryo/i18n verileri, ses, `pom.xml`, `.gitignore`, Codex `final/` ana belgeleri ve `%USERPROFILE%\.vatan` **dokunulmadı**.
- **Kota & doğrulama notu:** Gemini kotası `%7` olduğundan soğuk swarm doğrulayıcısı (bağımsız `verifier`) token tasarrufu için **2. hesap / Codex dönüşüne bırakıldı** (`G8` nihai kabulü bağımsız denetim bekliyor).

## Değişen Dosyalar (6 dosya)

| Dosya | Fark / Satır | Rol |
|---|---|---|
| [DevAccessPolicy.java](../../src/main/java/com/vatan/core/DevAccessPolicy.java) | Yeni (`73` satır) | Saf JDK merkezi yayın-profili kapısı (`commercial.clean`, `-Dvatan.release=true`, `--release`). Yayın profilinde `--dev` gelse dahi `devMode`, CLI `"Osman"` ve otomatik sonda bayraklarını kapatır. |
| [Vatan.java](../../src/main/java/com/vatan/main/Vatan.java) | `+3 / -2` | `main(args)` içinde `DevAccessPolicy.registerCliArgs(args)` çağrısı; Ch3 (`L338`) ve Ch5 (`L467`) `"Osman"` girişleri `isCliCheatAllowed()` ile kilitlendi. |
| [ScenarioEngine.java](../../src/main/java/com/vatan/engine/ScenarioEngine.java) | `+1 / -1` | Ch1/Ch2/Ch4 CLI `"Osman"` girişi `isCliCheatAllowed()` ile kilitlendi (`L75`). |
| [VatanFxApplication.java](../../src/main/java/com/vatan/ui/fx/VatanFxApplication.java) | `+25 / -16` | `rawArgs` kaydı; `devMode` ve `--auto-mode`/`--auto-start`/`--perf-probe*`/`--soak*`/`--gpu-probe-out`/`--screenshot`/`--screen-probe`/`--auto-close-ms` kapılandı; `activeCheatAction` ve 3 `show*CheatModal` girişine savunma amaçlı `if (!devMode \|\| isReleaseProfile()) return;` eklendi. |
| [M2DReleaseAccessGuardTest.java](../../src/test/java/com/vatan/audit/M2DReleaseAccessGuardTest.java) | Yeni (`147` satır) | 16 durumlu politika matrisi, `--release`/`-Dvatan.release=true` override, canlı `ScenarioEngine` `"Osman"` bloklama testi ve korumasız giriş noktası kaynak bekçisi. |

## Doğrulama Sonuçları (JDK 21, yalıtılmış `-Duser.home=$env:TEMP\m2d_mvn_home`)

| Koşu | Sonuç | Kanıt |
|---|---|---|
| TR hedefli (`tr-TR`, 5 sınıf) | **`26/26 PASS`** (`M2D 4/4`, `M2C 5/5`, `M2B 7/7`, `M2A 6/6`, `Commercial 4/4`) | [mvn_tr_targeted.txt](../kanit/M2/D/mvn_tr_targeted.txt) |
| EN hedefli (`en-US`, 5 sınıf) | **`26/26 PASS`** (`0` hata / atlama) | [mvn_en_targeted.txt](../kanit/M2/D/mvn_en_targeted.txt) |
| `-Pcommercial-clean clean test` | **`8/8 PASS`** (`CommercialBuildAuditTest 4/4`, `M2DReleaseAccessGuardTest 4/4`) | [mvn_commercial_clean_targeted.txt](../kanit/M2/D/mvn_commercial_clean_targeted.txt) |
| İzolasyon (`%USERPROFILE%\.vatan`) | **`126/126`, `0` fark**, `STRAY_PROCS=0` | — |

## Açık Kalanlar

- **Bağımsız doğrulama (`@m2-final-verifier`):** **`PASS`** — [verifier_m2_def.md](../kanit/M2/F/verifier_m2_def.md), [isolation_check_m2f.json](../kanit/M2/F/isolation_check_m2f.json) (`0` korumasız giriş; canlı CLI/GUI `--release --dev` negatif kontrolü `PASS`, `%USERPROFILE%\.vatan` `126/126` `0` fark).
- **Not:** `F3` canlı telemetri göstergesi (oyuncu ayarları/GPU doğrulaması) bilinçli olarak geliştirici hile kapısı kapsamı dışındadır; gerekirse M8 mağaza paketinde ayrıca karara bağlanır.
