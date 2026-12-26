# GÖREV GX — E7 M5 1. Düzeltme & Performans/Görsel Kapanış Raporu

- **Dal / Push:** `main` (yalnızca yerel commitler; **push yapılmadı**, `origin/main` = `f2d8e3f`).
- **Ölçülen SHA (`MEASURED_SHA`):** `9733bbf` (`80a1f5a..9733bbf`, net src farkı: `19 dosya, +799 / -348`, `≤ 1500`).
- **Orijinal Miras Koruması:** `CH3_CH5_DIFF_LINES=0`; `80a1f5a` sonrası denge/eşik değişikliği **yok** (`0`).
- **Commit Zinciri:** `80a1f5a` (Option 1/3A/V7c baseline) → `16b1b08` (izolasyon + EN/TR i18n + A-default/B-dev) → `254f49c` (zebra/kıyı/clay su/çift köprü) → `9bd6480` (sol-1/3 B + akıllı RTSS + 3-PBO) → `c928c29` (720p B rozet/metin düzeni) → `6b214cf` (Surefire `argLine` + `systemPropertyVariables`) → `9733bbf` (`fbm`/4-tap PCF + ardışık gölge/yansıma).

## 1. Profil İzolasyonu & Gerçek `.vatan` Notu
- `VatanProfileGuard` + `ProfileManager`/`SaveManager` + `pom.xml` `<systemPropertyVariables>` + `VatanFxApplication` CLI probe koruması devrede (`ProfileIsolationGuardTest` 3/3 PASS).
- Tüm test, temiz `git archive`, ekran görüntüsü ve benchmark koşuları geçici izole klasörde çalıştı; gerçek `%USERPROFILE%\.vatan` **hiç okunmadı/yazılmadı**.
- **Dürüst not:** Önceki `%TEMP%\m1_vatan_pre.json … m2ef_vatan_pre.json` kayıtları tam dosya yedeği değil, yalnızca metadata/hash envanteridir.

## 2. Denge (`80a1f5a`, Dokunulmadı — `KABUL G2 ≥ 70%`)
- Kaynak: `final/kanit/M3/balance_cap_v7c_proof.txt` (`3×10.000`, `REACH=6/6`, `CH3/CH5` değişmedi):
  - **Ch1:** `BV G=68.87–69.30%` (`maxGood=65.65–66.12%`, `RND G=12.71–13.49%`, `B=22.88–24.23%`, `HIST=100% akoyuk_sehzadesi`)
  - **Ch2:** `BV G=61.13–61.83%` (`maxGood=37.88–39.00%`, `RND G=16.55–17.41%`, `B=55.34–56.02%`, `HIST=100% ulu_hakan_denge`)
  - **Ch4:** `BV G=69.43–70.84%` (`maxGood=37.24–38.22%`, `RND G=28.68–29.46%`, `B=38.12–39.18%`, `HIST=100% sark_fatihi`)
- **Dürüst okuma:** 3-tohum ortalamaları: Ch1 **`69.09%`** (`<70%`), Ch2 **`61.58%`** (`<70%`), Ch4 **`70.06%`** (`≥70%`, 2/3 tohum `<70%`); kullanıcı talimatı gereği `80a1f5a` sonrası denge ayarı yapılmadı.

## 3. Yerelleştirme, Sunum Modu & 3D/UX Düzeltmeleri
- **EN/TR i18n:** EN sonuç ekranında `"Etki:"` ve Türkçe pulse toast sızıntıları düzeltildi (`B_ch1_t12_en_1080p_outcome.png`: `"Impact: ..."` + EN toastlar, 0 TR sızıntı). TR `"Chapter X"` başlıkları `"Bölüm X"` yapıldı.
- **Mod Kapısı:** `CLASSIC_3D_A` varsayılan; `RELIEF_TABLE_B` yalnızca Ch1 yerel geliştirici karşılaştırmasına kilitli (`!release && !demoMode`).
- **3D Sahne (`254f49c`):** `PBR_FS` zebra şeridi kaldırıldı, `WATER_FS` kalın beyaz kıyı halesi ve `uNeutralClay` eklendi, çift Amasya köprüsü atlandı, gemi kıyı mesafesi artırıldı, Harşena kalesi/ağaçlar geliştirildi, `wantedArcKey` FBO yıkım hatası giderildi.
- **Sol-1/3 B Folyosu (`9bd6480` + `c928c29`):** Koyu ceviz/parşömen folyo, kırpılmamış portre, kabartma mühür, Amasya plakası, etiket sadeleştirme, 720p rozetlerin metin üstüne dizilmesi.
- **Bilinen küçük notlar:** `720p`/`720p_125`’te `[3]` seçeneği kaydırma altında; `1080p` B’de alt iki küçük düğmenin üst kenarı kırpılıyor; `1080p` post geçişinde pulse toast kısa süre sol portre üstüne biner. Elle fiziksel fare/klavye oturumu yapılmadı (`interactive_smoke.txt`).

## 4. Özellik Grubu ms Taraması (`final/kanit/GX/feature_groups.csv`, `9733bbf`, Intel `1920×1080 HIGH orbit`, `1×20s`)
| Mask | Kapalı Grup | FPS | 1% Low | Avg ms | p95 ms | p99 ms | DC |
|---:|---|---:|---:|---:|---:|---:|---:|
| 15 | `all_on` (`GB` orbit `49.37`) | **59.57** | 20.82 | 16.85 | 46.22 | 48.04 | 106 |
| 14 | `no_micro_detail` | 60.05 | 22.64 | 16.67 | 42.03 | 44.17 | 106 |
| 13 | `no_shadow_pass` | 59.97 | 22.91 | 16.67 | 42.35 | 43.64 | 100 |
| 11 | `no_water_fx` | 59.79 | 21.25 | 16.67 | 44.46 | 47.06 | 82 |
| 7 | `no_hdr_bloom` | 59.88 | 20.99 | 16.72 | 44.84 | 47.65 | 100 |
- **Etki:** `9733bbf` (`fbm` 4→3 oktav, `fbm2`, `abs(N.y)>0.72` fast-path, 4-tap PCF, ardışık gölge/yansıma) kaydedilmiş `GB` `orbit` (`49.37 FPS`) değerine göre **+20.7%**; ayrıca `6b214cf` oturum içi ön ölçüm (üstüne yazıldığı için ayrı JSON yok) `43.30 FPS` idi. Tüm maskelerde `p95 ≈ 42–46 ms` kaldığından kuyruk gecikmesi shader değil offscreen geri okuma/FX birleştirme kaynaklıdır.

## 5. Eşleştirilmiş Benchmark (`final/kanit/GX/bench/gx_bench_summary.csv`, `9733bbf`, kapsam: `lwjgl_offscreen_render_loop`, PresentMon: `DOĞRULANMADI`)
| Senaryo | GPU | Çözünürlük | Deneme | Medyan FPS | 1% Low | Avg ms | p95 ms | Maks °C |
|---|---|---|---:|---:|---:|---:|---:|---:|
| Intel `ch1 static` | `Intel(R) Graphics` | `1920×1080 HIGH` | `3×60s` | **59.58** | 21.06 | 16.67 | 46.21 | -1 |
| Intel `ch1 orbit` | `Intel(R) Graphics` | `1920×1080 HIGH` | `3×60s` | **59.79** | 21.10 | 16.71 | 46.01 | -1 |
| Intel `ch1 orbit` RTSS ON | `Intel(R) Graphics` | `1920×1080 HIGH` | `1×60s` | **59.67** | 21.42 | 16.67 | 45.09 | -1 |
| RTX `ch1 static` / `orbit` | `RTX 5080` (`matched=true`) | `1920×1080 HIGH` | `1×60s` | **60.02 / 60.02** | 57.07 / 56.33 | 16.67 | 17.04 / 17.10 | 51 / 50 |
| RTX `ch1 static` | `RTX 5080` (`matched=true`) | `2560×1600 HIGH` | `1×30s` | **60.03** | 55.26 | 16.67 | 17.45 | 51 |
- **RTSS:** `package-windows.ps1` koşulsuz `-Dprism.dirtyopts=false` kaldırıldı; aynı ikilide RTSS ON (`59.67`) vs OFF (`59.79`) farkı ihmal edilebilir (`-0.12 FPS`).
- **RTX 5080:** Geçici `.vgpu` yamalı kopya (`target\windows-d9339da5\runtime` kopyası, orijinal ve `JAVA_HOME` dokunulmadı) ile doğrulandı (`PATCHED=true`).
- **Hedef okuma:** Ortalama `~60 FPS` karşılandı; Intel iGPU `1% low ≥ 30` / `p95 ≤ 25 ms` hedefleri karşılanamadı (`21.10` / `46.01 ms`), dürüstçe raporlandı.

## 6. Temiz `git archive 9733bbf` Doğrulaması & Ekran Görüntüleri
- `mvn_clean_en.txt` (`en-US`): **267/267 PASS** (`BUILD SUCCESS`) • `mvn_clean_tr.txt` (`tr-TR`): **267/267 PASS** (`BUILD SUCCESS`) • `mvn_clean_cc.txt` (`-Pcommercial-clean clean test package`): **267/267, 0 hata, 5 beklenen ses atlaması** (`BUILD SUCCESS`).
- `final/kanit/GX/screens/`: **36 JSON**, `SHA_9733bbf=36`, **`LOCAL=0`**; `A_ch1_t12_tr_1080p_nohud.png`, `B_ch1_t12_tr_1080p_hud.png`, `B_ch1_t12_en_1080p_outcome.png` gözle incelendi (regresyon yok).

## 7. Bağımsız Denetçi Kararı
- **Denetçi:** `research` (`GX Skeptical Verifier`, `1aca99ec-683e-42d6-8ae2-8a3f2ccc85da`, `Model: flash`) → **`CONDITIONAL PASS`** (kod, git, Maven 267/267, 36 JSON `9733bbf`/`LOCAL=0`, benchmark CSV/JSON ve TR/EN ekran görüntüleri doğrulandı; 3 rapor notu — Ch4 `70.06%`, `6b214cf` JSON yokluğu, `1080p` alt düğme kırpılması — bu dosyada düzeltildi).
