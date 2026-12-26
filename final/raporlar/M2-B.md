# M2-B Raporu — Karar Yüzeyi, 42 Son Yolları ve Ch2 Anı Denetimi (`afb06ba4ac1c7843`)

- **Dal / Taban:** `v7 @ 8e3428f` (yalnız test kapsamı; `src/main/**`, JSON/i18n, ses, Ch3/Ch5, `pom.xml`, `.gitignore` ve `%USERPROFILE%\.vatan` **dokunulmadı**).
- **Yeni kaynaklar (`src/test/java/com/vatan/audit/` — tümü `<=1500` satır):**
  [M2BVisibleSignalPolicy.java](../../src/test/java/com/vatan/audit/M2BVisibleSignalPolicy.java) (`370`), [M2BJsonChapterSampler.java](../../src/test/java/com/vatan/audit/M2BJsonChapterSampler.java) (`566`), [M2BEndingPathFinder.java](../../src/test/java/com/vatan/audit/M2BEndingPathFinder.java) (`1492`), [M2BCh2RecallAudit.java](../../src/test/java/com/vatan/audit/M2BCh2RecallAudit.java) (`315`), [M2BMeasurementRunner.java](../../src/test/java/com/vatan/audit/M2BMeasurementRunner.java) (`194`), [M2BDecisionAndEndingRegressionTest.java](../../src/test/java/com/vatan/audit/M2BDecisionAndEndingRegressionTest.java) (`291`).

## 1. Ch1 / Ch2 / Ch4 — 10.000 Başlangıç, Politika & Sinyal Denetimi
Ham çıktı: [m2b_metrics.json](../kanit/M2/B/m2b_metrics.json) · koşu kaydı: [runner_run.txt](../kanit/M2/B/runner_run.txt) (`11.37s`, `seed=20261226`, `exit=0`). Tüm politikalarda `invalidActions=undefinedEndings=softlocks=0`, TR/EN paritesi `25/25` özdeş.

| Bölüm | `random` (İ / A / K, %95 Wilson) | `balanced_visible` (İ / A / K, etkili yol) | `historical_only` (İ / A / K) | Eksik sinyal |
|---|---|---|---|---|
| `ch1` | `13.38 [12.73–14.06]` / `63.79` / `22.83 [22.02–23.66]` | `13.23` / `63.83` / `22.94` (`10000`, `DOĞRULANMADI`) | `0` / `100` / `0` (`multi=10000`, `noHist=0`) | `196/196` (**%100**) |
| `ch2` | `39.04 [38.09–40.00]` / `23.37` / `37.59 [36.65–38.54]` | `39.00` / `23.20` / `37.80` (`10000`, `DOĞRULANMADI`) | `100` / `0` / `0` | `153/153` (**%100**) |
| `ch4` | `30.65 [29.75–31.56]` / `34.39` / `34.96 [34.03–35.90]` | `29.72` / `35.73` / `34.55` (`10000`, `DOĞRULANMADI`) | `100` / `0` / `0` | `144/144` (**%100**) |

- **Görünür yüzey:** Mevcut GUI (`VatanFxApplication:227,2332-2352,2742-2748,3257-3267`) gösterge değeri/alt(0)/üst/yön rengini ile şık `posture`/`conditionHint` bilgisini gösterir; ancak `primaryBenefitStatId`/`primaryRiskStatId` **%0** (`missingSignalRate=%100` → **`DOĞRULANMADI`**). CLI `ScenarioEngine.durumYazdir` açık alt sınır metni basmaz.
- **`balanced_visible` yalıtımı:** SplitMix64 bağımsız eşitlik kırıcı; gizli bayrak/rota farkı yüzeyde sızmaz; `KABUL §2` Adım 3 örneği `0.60`.

## 2. GUI İlk Görünür Tarihî Şık — Statik Olay vs Dinamik Karşılaşma
| Bölüm | Statik: ham slot-0 | Karıştırılmış tüm slot-0 | İlk açık GUI slot-0 | Dinamik karşılaşma (`650k` tur) | Kilitli slot-0 kaydırması |
|---|---:|---:|---:|---|---|
| `ch1` | `24/65` (%36.92) | `18/65` (%27.69) | `20/65` (%30.77) | `185860/642500` (**%28.93** hist, %28.59 tüm) | `5860` (**%0.91** hist) |
| `ch2` | `37/65` (%56.92) | `37/65` (%56.92) | `39/65` (%60.00) | `375639/650000` (**%57.79**) | `5639` (**%0.87** hist) |
| `ch4` | `26/65` (%40.00) | `35/65` (%53.85) | `34/65` (%52.31) | `344994/639994` (**%53.91** hist, %53.08 tüm) | `0` (%0.00) |

## 3. 42 Kanonik Son Erişim ve İspat Envanteri
Detay: [m2b_endings_42.md](../kanit/M2/B/m2b_endings_42.md) · [m2b_endings_42.json](../kanit/M2/B/m2b_endings_42.json). Toplam **`42`**: **`40` `VERIFIED_LEGAL_PATH`**, **`2` `MATHEMATICALLY_UNREACHABLE`**, **`0` `DOĞRULANMADI`**.

- **Ch1/Ch2/Ch4 (18/18):** Tamamı Tur 1'den canlı `ScenarioEngine` üzerinde yasal dizilerle doğrulandı (`1/1`).
- **Ch3 (17/17 kanonik vs 20 ham M0 anahtarı):** `20 = 15` erken olmayan + `5 ERKEN_TUR_XX:` öneki. Tüm 17 kanonik son (`6` rota skor etiketi yakalanarak gerçek `score` ile) ve 4 erişilebilir erken bitiş (`T23` `39/40`, `T60[1]` `29/40`, `T60[2]` `40/40`, `T64` `40/40`) şişirme olmadan (`hits` gerçek değeriyle) canlı `Vatan.java` döngüsünde doğrulandı (`ch3Trials=40`). **`Chapter3_02:47` (Tur 2):** `padisahDestegi=20+2=22 (>8)`, `subayDestegi=9 (>8)`, en kötü `T1→T2` olayı `Δpadisah=0` → normalde **`MATHEMATICALLY_UNREACHABLE`** (`i=1<5`, `Vatan.java:385`).
- **Ch5 (7 son — geçiş tablosu canlı doğrulaması `true`, 20.928 yaprak yol):**
  - M0'da görülmeyen 3 son: **`ch5_efsanevi_zafer`** olay yokken kapalı (`tsk<=12<14`, `halk<=11<12`), Track 2 + `Chapter5Events` ile **canlı doğrulandı (`10/5000`)**. **`ch5_politik_yukselis`** (`ankara>=18 && kurmay>=18`): **CLI/çekirdek `Vatan.java`'da `MATHEMATICALLY_UNREACHABLE`** (`maxMin(A,K)=16`, `maxK|A>=18=14`; *kapsam notu:* 3D GUI `VatanFxApplication.runChapter5Fx:2607-2631` + `CommandActionEngine.applyToCh5` `6` Emir Puanı verdiğinden 3D GUI'de erişilebilir). **`ch5_yalniz_kurt`** (`kurmay<=8 && ankara<=8`): **CLI/çekirdek VE 3D GUI'de `MATHEMATICALLY_UNREACHABLE`** (`min kurmay=10`).
  - Diğer 4 son canlı doğrulandı: `ch5_askeri_hezimet` (`1736/2000`, olay gerekmiyor), `ch5_halk_isyani` (`638/2000`, olay gerekmiyor), `ch5_terorun_yukselisi` (`515/5000`), `ch5_tarihsel_gerceklik` (`1985/2000`, olay gerekmiyor).

## 4. Ch2 Dört Anı Çelişkisi Denetimi
Ham kanıt: [m2b_ch2_recall_audit.json](../kanit/M2/B/m2b_ch2_recall_audit.json). Hata dondurma yapılmadı; katı sıfır-hata kontrolü `-Dvatan.m3.strictRecall=true` arkasına alındı.

- `pair1_t4_t8_to_t18` (`guclu_meclis`, `FLAG_CONFLATION`): **`DEFECT_PRESENT`** (`T4[2],T8[1]` → `T18#2` açık & yanlış metin).
- `pair2_t21_t22_to_t43` (`berlin_dengesi`, `FLAG_CONFLATION`): **`DEFECT_PRESENT`** (`T21[1],T22[1]` → `T43` Kıbrıs metni).
- `pair3_t50_t51_to_t57` (`rumeli_gerilimi`, `UNCONDITIONAL_FLAG_CONFLATION`): **`DEFECT_PRESENT`** (`T50[1/2],T51[2]` → `T57#1` açık & Mürzsteg metni).
- `pair4_t53_t54_to_t60_t62` (`suikast_sertlik`, `DIRECT_FLAG_ASSIGNMENT_BUG`): **`DEFECT_PRESENT`** (`T53[2],T54[1]` → `T60#1` açık & T60/T62 sert baskı metni).

## 5. Test Doğrulama & Bilinen Önceki Flake
- **TR hedefli** (`tr-TR`, `M2B+M2A+ChoiceOrdererAndTicker`): **`15/15 PASS`** — [mvn_tr_targeted.txt](../kanit/M2/B/mvn_tr_targeted.txt).
- **EN hedefli** (`en-US`, `M2B+M2A+ChoiceOrdererAndTicker`): **`15/15 PASS`** — [mvn_en_targeted.txt](../kanit/M2/B/mvn_en_targeted.txt).
- **Katı recall duman testi** (`-Dvatan.m3.strictRecall=true`): beklenen **`exit=1`** (4 `DEFECT_PRESENT` listelendi).
- **Tam JDK 21 paketi** ([mvn_full_jdk21.txt](../kanit/M2/B/mvn_full_jdk21.txt)): **`220/221`** — M2-B **`7/7 PASS`**; tek hata `StoryIntegrityTest.java:100` `IdentityHashMap` budama sırasına bağlı önceden var olan flake (`ch2 tarihsel_hal`, [kanıt](../kanit/M2/B/story_integrity_flake_proof.txt): `M2B`'siz önek `126→1 FAIL`, ayrı JVM `-DreuseForks=false` `13→1 FAIL`, `StoryIntegrityTest` tekil `6/6` ×6 PASS).
- **Kişisel veri taraması:** `final/kanit/M2/B/*.json` içinde **`0`** eşleşme. `git diff --name-only` yalnız önceden kirli Codex dosyalarını gösterir.
- **Bağımsız doğrulama (`@m2b-verifier`):** **`PASS`** (Fix Cycle 1/2 sonrası) — [verifier_m2b.md](../kanit/M2/B/verifier_m2b.md), [isolation_check_m2b.json](../kanit/M2/B/isolation_check_m2b.json) (`CH3_SCORE_RE` 6/6, `MATH_MAX_1_HITS=0`, `CH5_STALE_COUNT=0`, bağımsız Python DP `20.928` yaprak, `seed=20261226` bit-özdeş & `99999999` duyarlı, TR/EN `15/15 PASS`, `%USERPROFILE%\.vatan` `126/126` `0` fark, `STRAY_PROCS=0`).
