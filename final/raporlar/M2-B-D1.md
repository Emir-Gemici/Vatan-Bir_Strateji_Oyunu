# M2-B-D1 Raporu — Ch5 `POLİTİK YÜKSELİŞ` & `YALNIZ KURT` Kanıtı (`ef3ac5584efd9c11`)

- **Dal / Taban:** `main @ 84f80d6` (temiz `git archive HEAD` + yalnız yeni test dosyası; `src/main/**`, Ch3/Ch5, ses, M4 dosyaları, `pom.xml`, Codex ana belgeleri ve `%USERPROFILE%\.vatan` **dokunulmadı**).
- **Yeni dosya:** [M2BCh5GuiReachabilityTest.java](../../src/test/java/com/vatan/audit/M2BCh5GuiReachabilityTest.java) (`503` satır, `<=1500`; `0` `@Disabled`/`assume*`, `0` test kancası, `0` stat/RNG enjeksiyonu).

## 1. Kapsam ve 42 Son Sayımı
- **CLI / çekirdek `Vatan.chapter5Oynat`:** **`40/42`** (`ch5_politik_yukselis` ve `ch5_yalniz_kurt` ulaşılamaz).
- **3D GUI üretim kuralları (`runChapter5Fx` + `CommandActionEngine.applyToCh5`):** **`41/42`** — yeni doğrulanmış kanıt yalnızca **Ch5 #39 `ch5_politik_yukselis`** içindir.
- **Gerçek etkileşimli JavaFX tıklama turu:** **`DOĞRULANMADI`** (ürüne test kancası eklenmeden çalıştırılmadı).
- **Ch5 #41 `ch5_yalniz_kurt`:** Hem CLI hem 3D GUI'de **`MATHEMATICALLY_UNREACHABLE`**.

## 2. Ch5 #39 `ch5_politik_yukselis` — Üretim Kuralı İspatı
- **EP kuralları (`HEAD @ 84f80d6` satır no'ları):** `startChapter` (`VatanFxApplication.java:2137`) `BALANCED`/`HARDCORE`=1, `STORY`=2 EP ile başlar; `runChapter5Fx:2678` `i=3,6,9,12,15`'te `min(2, cp+1)` verir (+5 EP → taban **6** veya **7** EP). İsteğe bağlı müzakere `TRIUMPH` (`L4588`, +1 EP, tavan 2) ve dönem görevi (`L4852`, +1 EP, tavan 3) Ch5'te `IndikatorlerCh5` statlarını değiştirmez ve tanıkta **kullanılmamıştır**. `setAtlanacakSoruIndex` hiçbir `Chapter5_01..17` sınıfında çağrılmaz. `CommandActionEngine.applyToCh5`: `MOBILIZE` (`tsk+2, kurmay+1`), `COUNTER_INTELLIGENCE` (`pkk-2, ankara+1`).
- **Aynı 17 şık dizisi (Hat 1, iç RNG=0):** `[1,1,1,2,1,1,2,1,1,3,1,1,1,1,1,2,1]`.
  - **CLI (0 emir):** `pkk=6, halk=20, moral=19, ankara=17, kurmay=14, tsk=12, bolge=30` → **`TARİHSEL GERÇEKLİK`**.
  - **3D GUI `BALANCED` 6 EP (`i=0: CI`, `i=3,6,9,12,15: MOBILIZE`):** `pkk=4, halk=20, moral=19, ankara=18, kurmay=19, tsk=20, bolge=30` → **`POLİTİK YÜKSELİŞ`** (`bolge=30<35` değişmez olduğundan `EFSANEVİ ZAFER` önünü kesemez).
  - **3D GUI `BALANCED` 5 EP (`i=15` boş, `1` EP artar):** `ankara=18, kurmay=18, bolge=30` → **`POLİTİK YÜKSELİŞ`**.
  - **Asgari 3 EP tanığı (Hat 1, kırılgan):** `[2,1,1,1,1,1,1,1,1,3,1,1,2,1,1,2,1]` + `3×CI` → olaysız `POLİTİK YÜKSELİŞ`, `tsk=6` olaylara duyarlı.
- **Gerçek `Chapter5Events` + `RastgeleOlaySecici` stokastik tekrar (`5.000` koşu/tohum):**
  - 6 EP tanık: `seed=20261226` **`5000/5000` (%100)**, `seed=20280909` **`5000/5000` (%100)**.
  - 5 EP tanık: `seed=20261226` **`5000/5000` (%100)**, `seed=20280909` **`5000/5000` (%100)**.
  - 3 EP asgari tanık: `seed=20261226` **`1850/5000` (%37,0)**, `seed=20280909` **`1788/5000` (%35,76)**.
- **Kanıt izleri:** [ch5_politik_yukselis_witness_trace.csv](../kanit/M2/B-D1/ch5_politik_yukselis_witness_trace.csv) · [ch5_gui_vs_cli_proof.json](../kanit/M2/B-D1/ch5_gui_vs_cli_proof.json).

## 3. Ch5 #41 `ch5_yalniz_kurt` — Resmî Alt Sınır İspatı
- **Koşul:** `kurmayDestegi <= 8 && ankaraDestegi <= 8` (`Chapter5StatHesapla:58`).
- **Değişmezler:** `Chapter5_01.baslangic` `kurmay=15`. `Chapter5Events` (0..4) `ΔK=0, ΔA=0, ΔB=0`. `CommandActionEngine.applyToCh5` tüm 4 eylemde `ΔK>=0, ΔA>=0`. Müzakere ve dönem görevi Ch5 statlarına yazmaz.
- **20.928 yaprak yol üzerinde mutlak minimumlar:** Hat 1 `min K=10`, Hat 2 `min K=11`, Hat 3 `min K=10` (`apo` RNG'sinden bağımsız: `[3,1,3,2,1,1,1,1,3,1,2,2,1,1,1,1,1]` → `A=4<=8` T17 `+4/+4` bonusunu kapatır, `K=10`). Küresel alt sınır **`kurmayDestegi >= 10`** (gereken `<= 8`'in 2 puan üstü).
- **Maskelenme kontrolü:** Hat 1 `[3,1,1,2,1,1,1,3,2,2,1,2,1,1,2,1,1]` `A=8<=8, K=12` ile doğrudan `TARİHSEL GERÇEKLİK`'e gider; tek engel `kurmay>=10`'dur.

## 4. Temiz Kopya Doğrulama (JDK `21.0.11`, izole `-Duser.home`)
- TR (`tr-TR`, `clean test` sonrası): **`244/244 PASS`** — [mvn_clean_tr.txt](../kanit/M2/B-D1/mvn_clean_tr.txt).
- EN (`en-US`): **`244/244 PASS`** — [mvn_clean_en.txt](../kanit/M2/B-D1/mvn_clean_en.txt).
- Kişisel veri taraması (`*.json`, `*.csv`): **`0` eşleşme**. Canlı `mvn` kanıt koşusu: `PROOF_EXIT=0`.
- **Bağımsız doğrulama (`m2bd1-verifier`):** **`PASS`** — üretim kodu, `0` Ch3/Ch5 diff, `0` PII, `244/244` TR/EN kanıtları ve izole `m2bd1_clean` `M2BCh5GuiReachabilityTest` (`2/2`) doğrulandı (`HEAD @ 84f80d6` satır no'larına hizalandı; test içindeki yorum satır no notu `L2727`→`L2734` kozmetiktir).
