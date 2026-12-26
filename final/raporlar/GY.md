# GÖREV GY — E7 M5 İkinci ve Son Görsel/Performans Düzeltme Raporu

- **Dal / Push:** `main` (yalnızca yerel commitler; **push yapılmadı**, `origin/main` = `f2d8e3f`).
- **Ölçülen SHA (`GY_MEASURED_SHA`):** `26af80f` (`215c4e4..26af80f`, net src farkı: **`12 dosya, +688 / -233`**, `≤ 1500`).
- **Korunan Miras:** **`CH3_CH5_DIFF_LINES=0`**; `80a1f5a` onaylı V7c/denge/eşik değerlerine **dokunulmadı (`0`)**.
- **Commit Zinciri:** `4a5c1c9` (sertleştirilmiş `VatanProfileGuard` + junction testi) → `fdae26c` (`ScrollPane`suz B folyosu + A Ch1–5 HUD + T12 portre + `--gy-input-probe`) → `490dd42` (CPU 2× RGBA8 Chamfer kıyı SDF/AO/tarama + ahşap hatıl/saçaklı evler + çok loblu ağaçlar + 12-yön gemi açıklığı + Ch4 koyu etiket) → `26af80f` (4-PBO asenkron `glFenceSync` + kilitsiz FX aktarımı + gerçek `fxPresented*` telemetrisi).

## 1. Profil İzolasyonu & Güvenlik (`4a5c1c9`)
- `VatanProfileGuard.resolveCanonicalPath` (en uzun var olan üst dizinden `toRealPath()` ile NTFS junction/symlink çözümleme), varsayılan `user.home/.vatan` engeli, çocuk JVM `VATAN_REQUIRE_ISOLATED_PROFILE` env kalıtımı ve `pom.xml` Surefire `<systemPropertyVariables>` aktif.
- `ProfileIsolationGuardTest` (canlı geçici `mklink /J` testi dahil): **5/5 PASS**; gerçek `%USERPROFILE%\.vatan` **hiç okunmadı/yazılmadı**.

## 2. B Kaydırmasız Folyo, A HUD (Ch1–5) & Gerçek Girdi Probları (`fdae26c`)
- **B (yalnız Ch1 yerel karşılaştırma):** Tüm `ScrollPane`ler kaldırıldı (`BorderPane` sabit üst/orta/alt çubuk). Tekil konuşan adı, gerçekçi katmanlı balmumu mühür, geniş Amasya plakası (`yükseklik <840px`'te gizli), sabit alt çubuk (`Önceki Belge`, `Tekrar Dinle`, CC BY atfı), pulse toast'lar B folyosunun sağına ötelendi.
- **A (Ch1–5 ana oyun):** Dev siyah alt boşluk sıkıştırıldı, dönem kenar renkleri eklendi (`Ch1` bronz, `Ch2` kehribar, `Ch3` kızıl-toprak, `Ch4` buz-çelik, `Ch5` gece-zümrüt), üst bar ikincil düğmeleri sakinleştirildi (`toolbar-btn-muted`), stat ve risk rozetleri büyütüldü; onaylı Lala Cafer portresi **yalnız** Ch1 T12'de A'ya eklendi.
- **Gerçek JavaFX `KeyEvent`/`MouseEvent` probu (`final/kanit/GY/real_input_probe.txt`):** `A 1080p`, `B 1080p` ve `B 720p` koşularının tamamında `B_SCROLLPANES=0`, `VISIBLE_CHOICES=3`, `KEY_PAGING_FIRED=true`, `CHOICE2_MOUSE_OR_KEY_FIRED=true`, `POST_TURN=13`, `OUTCOME_VISIBLE=true`; B'de `B_ARCHIVE_BTN_OPENED_MODAL=true`, `MODAL_ESC_CLOSED=true`, `B_REPLAY_VISIBLE=true`, `B_OUTCOME_VISIBLE=true`.
- **Dürüst görsel gözlem:** `B_ch1_t12_tr_720p_hud.png` ve `B_ch1_t12_tr_720p_125_hud.png` karelerinde **3 kararın tamamı + sayfalama + alt çubuk kırpılmadan görünüyor** (`1080p` alt düğme kırpılması kapatıldı).

## 3. 3B Sanat Sıçraması & Dönem Ayrımları (`490dd42`)
- **CPU ön hesaplı 2× RGBA8 harita (kare başı 0 ek GPU maliyeti):** `R`=düzgün DEM yüksekliği, `G`=topolojik Chamfer SDF kıyı maskesi (`0`=derin deniz, `0.5`=kıyı, `1`=kara), `B`=vadi/oyuk lokal AO, `A`=oyma dağ eşyükselti/eğim taraması. `WATER_FS` üstel sığ-derin geçişiyle kalın beyaz hale/kırıklı duvar giderildi.
- **Mimari/Bitki/Deniz:** Evlere gömülü taş kaide, ahşap `hatıl`, karanlık pencere bandı ve saçak eklendi; ağaçlar çok loblu ve daha derin köklü; 12-yön `3.4` birim gemi kıyı açıklığı; Ch4 kar üzerinde yüksek kontrastlı koyu etiketler (`A_ch4_snow_near.png`); Ch5 helipad kaidesi derinleştirildi.
- **Dürüst küçük kusur notu:** `A_ch5_helipad_near.png` karesinde Cilo / Uludoruk sırt kenarında iki küçük zeytin rengi çadır dik yamaca yaslı görünüyor.

## 4. Eşleştirilmiş A/B Performans & Gerçek FX-Sunum (`26af80f`, `final/kanit/GY/bench/gy_bench_summary.csv`)
| Senaryo | Mod / GPU | Offscreen FPS | 1% Low | p95 / p99 ms | FX Sunulan FPS | FX p95 / p99 | Stale | Avg rb / Stall |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| Intel `1080p HIGH static` (`3×60s`) | `A` / `Intel(R) Graphics` | **60.02** | **58.18** | 16.99 / 17.19 | 59.18 | 17.10 / 17.52 | 50 | 0.75 / 0.03 ms |
| Intel `1080p HIGH orbit` (`3×60s`) | `A` / `Intel(R) Graphics` | **60.02** | **57.50** | 17.11 / 17.39 | 59.50 | 19.25 / 22.79 | 26 | 0.77 / 0.03 ms |
| Intel `1080p HIGH static` (`3×60s`) | `B` / `Intel(R) Graphics` | **60.02** | **57.81** | 17.04 / 17.30 | 59.71 | 17.26 / 17.66 | 18 | 0.73 / 0.28 ms |
| Intel `1080p HIGH orbit` (`3×60s`) | `B` / `Intel(R) Graphics` | **60.02** | **57.63** | 17.07 / 17.35 | 58.01 | 21.45 / 29.33 | 115 | 0.76 / 0.05 ms |
| RTX `1080p HIGH static` (`1×60s`) | `A` / `RTX 5080` (`matched`) | **60.02** | 57.86 | 17.06 / 17.28 | **60.02** | 17.37 / 17.97 | 0 | 0.79 / 0.08 ms |
| RTX `1080p HIGH orbit` (`1×60s`) | `A` / `RTX 5080` (`matched`) | **60.01** | 55.57 | 17.16 / 18.00 | **60.01** | 17.61 / 18.92 | 0 | 0.80 / 0.07 ms |
| RTX `1080p HIGH static` (`1×60s`) | `B` / `RTX 5080` (`matched`) | **60.01** | 56.63 | 17.09 / 17.66 | **60.01** | 17.60 / 18.23 | 0 | 0.75 / 0.07 ms |
| RTX `1080p HIGH orbit` (`1×60s`) | `B` / `RTX 5080` (`matched`) | **60.02** | 57.53 | 17.08 / 17.38 | **60.02** | 17.67 / 19.42 | 0 | 0.75 / 0.07 ms |
| RTX `1600p HIGH static` (`1×30s`) | `A` / `RTX 5080` (`matched`) | **60.03** | 54.52 | 17.37 / 18.34 | **60.03** | 17.70 / 19.00 | 0 | 1.61 / 0.05 ms |
- **Kapsam:** `lwjgl_offscreen_render_loop` (PresentMon `DOĞRULANMADI`); tüm denemelerde `diagnosis=FPS_CAPPED_OK`, RTX `50–53 °C`, `thermalAborted=false`.
- **GX→GY kazanç (Intel `orbit`):** `1% low` **`21.10 → 57.50 (+172.5%)`**, `p95` **`46.01 → 17.11 ms (−62.8%)`**.
- **Dürüst karar:** Offscreen GL tüm Intel eşiklerini (`≥60`, `1% low≥30`, `p95≤25 ms`) **GEÇTİ**; ancak gerçek FX-sunulan `B/A` Intel koşuları bloklamayan `glFenceSync` atlamaları (`18–115` stale) nedeniyle `58.01–59.71 FPS` olduğundan **`B` şimdilik yerel Ch1 karşılaştırmasında kalır** (yaygınlaştırılmadı).

## 5. Temiz `git archive 26af80f`, Ch1–5 Döngü & Ekran Kanıtı
- `mvn_clean_en.txt` (`en-US`): **270/270 PASS** • `mvn_clean_tr.txt` (`tr-TR`): **270/270 PASS** • `mvn_clean_cc.txt` (`-Pcommercial-clean`): **270/270 (0 hata, 5 beklenen ses atlaması) PASS**.
- `final/kanit/GY/screens/`: **33 JSON**, `SHA_26af80f=33`, **`LOCAL=0`**; `B_ch1_t12_tr_1080p_hud`, `720p_hud`, `720p_125_hud`, `A_ch1_t12_tr_1080p_hud`, `nohud`, `A_ch3_cyprus_near`, `A_ch4_snow_near`, `A_ch5_helipad_near` gözle incelendi.
- `final/kanit/GY/ch1_5_loop_evidence.txt`: `--auto-start=ch1..ch5` (`ec=0`) açılışta 2.6 sn içinde `Hazırlanıyor...` (`preTurn=-1`) durumundaydı; gerçek seçim→tepki→sonraki tur kanıtı `real_input_probe.txt` (`Ch1 T12→T13`), kayıt/yükleme eşdeğerliği ise `mvn_clean_{en,tr,cc}.txt` (`SaveManagerTest` + `M2A`, `270/270`) ile doğrulandı.

## 6. Bağımsız Denetçi Kararı
- **Denetçi:** `research` (`GY Skeptical Verifier`, `6bcc2cbf-7fbd-484b-b5a5-fbc3e5b4f974`, `Model: flash`) → **`CONDITIONAL PASS`** (git, 270/270 Maven, 33 JSON `26af80f`/`LOCAL=0`, `real_input_probe.txt`, `ScrollPane=0`, 4 ana PNG ve Intel/RTX verileri doğrulandı; RTX 1080p satır bölünmesi ve `yükseklik <840px` ifadesi bu dosyada düzeltildi).
