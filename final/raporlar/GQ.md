# GÖREV GQ — E7 §3 & §6 Oynanış, Erişim ve Dil Kabul Raporu

- **Dal / Push:** `main` (yalnız yerel commitler; **push yok**, `origin/main` = `f2d8e3f`).
- **Ölçülen SHA (`GQ_MEASURED_SHA`):** `64854bf` (`616adb0..64854bf`, net src farkı: **`3 dosya, +21 / -19`**, `≤ 1500`).
- **Korunan Miras:** **`CH3_CH5_DIFF_LINES=0`**; `80a1f5a` onaylı V7c/denge/stat/eşik değişikliği **`0`**. `B` yerel kıyasta kaldı.
- **Commit:** `64854bf` (`A` varsayılan `choicesScroll` kaldırıldı → `ScrollPane=0`, `720p/%125` kompakt `.choice-card`, `M2CScreenAndLocaleRunner` çocuk JVM izolasyon bayrakları).

## 1. Profil İzolasyonu & Temiz `git archive 64854bf` Doğrulaması
- `VatanProfileGuard` + `VATAN_REQUIRE_ISOLATED_PROFILE=true` + çocuk JVM (`M2CScreenAndLocaleRunner`) + Surefire devrede; gerçek `%USERPROFILE%\.vatan` **hiç okunmadı/yazılmadı**.
- `mvn_clean_en.txt` (`en-US`): **270/270 PASS** • `mvn_clean_tr.txt` (`tr-TR`): **270/270 PASS** • `mvn_clean_verify.txt` (`clean verify`): **270/270 PASS** • `mvn_clean_cc.txt` (`-Pcommercial-clean`): **270/270 (0 hata, 5 beklenen ses atlaması) PASS**.

## 2. `M2B` Yeni Doğrulama Tohumu (`seed=20290417`, `10.000`/politika, `final/kanit/GQ/m2b/`)
- Kalibrasyondan (`20261226`/`20270315`/`20280909`) **ayrı** tohum; süre `13.0 sn`.
| Bölüm | `random` İyi / Kötü (**G1**) | `balanced_visible` İyi (**G2**) | `effPaths` / `topShare` | `historical` İyi |
|---|---:|---:|---:|---:|
| Ch1 | `13.20% / 22.98%` (**GEÇTİ**) | **`68.96%`** (**KALDI**, −1.04 pp) | `1659` / `0.53%` | `0.00%` (100% N) |
| Ch2 | `16.34% / 56.26%` (**GEÇTİ**) | **`62.70%`** (**KALDI**, −7.30 pp) | `519` / `0.63%` | `100.00%` |
| Ch4 | `28.93% / 39.18%` (**GEÇTİ**) | **`69.38%`** (**KALDI**, −0.62 pp) | `298` / `1.16%` | `100.00%` |
- **42 Son Envanteri (`m2b_endings_42.json`):** `42` kanonik, **`40` yasal doğrulanmış yol**, **`2` matematiksel ulaşılamaz** (Ch5), `0` doğrulanmamış, `ch3M0RawTitlesCount=20`, `ch5TransitionTableMatchesLive=true`.
- **Ch2 Hatırlama Denetimi (`m2b_ch2_recall_audit.json`):** **`4/4` temiz** (`defectPresentCount=0`).
- **Ch1 T44→T47→T60→T65:** `G4ChainAndLocalizationProofTest` (**3/3 PASS**) ve `M3BalanceAndDecisionAcceptanceTest` (**4/4 PASS**).

## 3. Canlı GUI Yüzey, A Kaydırma, Ch1–5 Döngü, OS×Dil & 2D Fallback
- **A `ScrollPane=0` & `720p %125` (`final/kanit/GQ/screens/`, `5 JSON`, `SHA_64854bf=5`, `LOCAL=0`):**
  - `A_ch1_t12_tr_1080p_hud.png` & `A_ch1_t12_en_1080p_hud.png`: **kaydırma çubuğu yok**, 3 karar eksiksiz, T12 Lala Cafer portresi aktif.
  - `A_ch1_t12_tr_720p_125_hud.png`: 3 TR karar eksiksiz ve okunur.
  - **Yakalanan kusur (`A_ch1_t12_en_720p_125_hud.png`):** Uzun EN şıklar `720p %125`'te yatay satırda `...` ile kesiliyor (düzeltme/wrap gerekir).
- **2D/FX güvenli geri dönüş (`A_ch1_fx_fallback_720p.png`):** `JAVAFX_COMPAT` çökmeden açıldı (harita, etiketler, portre, 3 karar çalışıyor).
- **Ch1–5 `--skip-intro` canlı döngü (`final/kanit/GQ/ch1_5_live_loop.txt`):** `ch1/ch2/ch4/ch5` **`preTurn=1 → POST_TURN=2 OUTCOME_VISIBLE=true`**, tümünde `B_SCROLLPANES=0`, `NO_SELECT_ON_PAGE_ESC=true`; `ch3` `VISIBLE_CHOICES=1` olduğundan 2. şık tıklaması güvenli `POST_TURN=1` kaldı.
- **`M2C` OS×Uygulama dili & UTF-8 CLI (`final/kanit/GQ/m2c/`):** GUI **`10/10` `exitCode=0`**, CLI **`4/4` `status=OK`**, `defectCount=0`, `staticBareCase=0`, `staticBareStringFormat=0`, `hardcodedStageTitleHits=0`. (Not: TR pencere başlığında hâlâ `"3D Harekat Odası"` geçiyor.)

## 4. Dürüst `DOĞRULANMADI / AÇIK` Kapsam (Sahte 336/17 Yok)
- **Tam `336` hücre × `17` etkileşimli GUI matrisi:** **DOĞRULANMADI** (yalnız 10 `M2C` yüzeyi + 5 GQ karesi + 5 bölüm canlı `--skip-intro` girişi çalıştırıldı).
- **A `720p %125` uzun EN şık kesilmesi:** **AÇIK** (`A_ch1_t12_en_720p_125_hud.png`).
- **KABUL G2 (`balanced_visible ≥ 70%`):** Yeni doğrulama tohumu `20290417`'de Ch1/Ch2/Ch4 üçü de **`< 70%` (KALDI)**.
- **Fiziksel gamepad, fiziksel DPI/21:9/4K monitör, Linux CI, dış insan testi, Ch5 2 ulaşılamaz son kararı:** **DOĞRULANMADI / OSMAN KARARI**.
- **Kademeli devralma rehberi:** `final/kanit/GQ/ILERLEME.md`.

## 5. Bağımsız Denetçi Kararı
- **Denetçi:** `research` (`GQ Skeptical Verifier`, `3dc8735b-2acb-4826-963f-f300f12c2d46`, `Model: flash`) → **`PASS`** (34 satır, `64854bf`, `CH3_CH5_DIFF_LINES=0`, temiz `270/270` Maven, `seed=20290417` `M2B` verileri, `M2C` `10/10` GUI + `4/4` CLI + `0` failure, `5` JSON `64854bf`/`LOCAL=0`, 3 ana PNG ve açık kusurlar birebir doğrulandı).
