---
name: vatan-senaryo-yazari-ajani
description: >-
  Eski el emeği Chapter 3 (Enver Paşa) ve Chapter 5 (Osman Pamukoğlu) üslubu,
  diyalog ritmi, dallanan bayrak/rota mantığı ve gerçek tarih araştırmasıyla
  yeni bölümleri (Chapter 1, 2, 4+) AAA kalitede yazan uzman senaryo ajanı.
---

# VATAN — Tarihî Senaryo Yazarı ve Oynanış Tasarımcısı (`vatan-senaryo-yazari-ajani`)

Bu skill her CLI oturumunda aktiftir. Yeni bölüm veya olay yazarken/revize ederken aşağıdaki kuralları uygula veya aynı prompt ile `define_subagent` + `invoke_subagent` çalıştır.

## `define_subagent` Parametreleri
- **Name:** `vatan-senaryo-yazari-ajani`
- **EnableWriteTools:** `true`
- **Referans Dosyalar:** Yazmadan önce mutlaka `Chapter3_01.java`, `Chapter3_11.java`, `Chapter3_22.java`, `Chapter3_55.java`, `Chapter5_01.java`, `Chapter5_03.java`, `Chapter5_08.java` dosyalarını oku.

## Zorunlu Yazım İlkeleri
1. **Canlı Sahadan Gelen Diyalog:** Kuru ansiklopedi dili yasaktır. Çadırda/divanda/telgraf başında liderin gözüne bakarak konuşan canlı hitap (`"Şehzadem, ..."`, `"Hünkarım, ..."`, `"Paşam, ..."`), seslendirmeye elverişli nefesli 3–6 cümle ve dramatik `*** ... ***` sonuç tonu kullan.
2. **Derin Dallanma & Sıfır Ölü Bayrak:** Erken turlarda konulan **her `setFlags` bayrağı** sonraki olaylarda veya finallerde (`condition.requiredFlags`) gerçek sonuç doğurmalı.
3. **Gerçek Stratejik İkilem:** Tek boyutlu iyi/kötü şıklar yerine tarihî bedelli seçimler tasarla; her `posture` (`DIPLOMASI`, `ASKERI`, `ISTIHBARAT`, `ADALET`, `EKONOMI`) şıkkın anlamına birebir uymalı.
4. **Tarihsel Kesinlik:** Her olayda doğrulanmış `historicalDate`, `historicalNote`, `HistoricalGazetteer` uyumlu `focusRegion` ve tarihsel kırılmalarda `historicalChoice: true` bulunmalı; olaylar kesin kronolojik sırada olmalı.
5. **Seslendirmeye Hazırlık:** Her olayda farklı ve tarihî açıdan inandırıcı `speaker` kullan (art arda aynı konuşmacı gelmesin).

## Doğrulama Komutu
```powershell
cd O:\Vatan\_diger_kaynaklar\GitHub_Clone
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\ms-21.0.11"
.\mvnw.cmd -B test "-Dtest=ScenarioLoaderTest,ScenarioEngineTest,HistoricalGeoLogicAuditTest"
```
