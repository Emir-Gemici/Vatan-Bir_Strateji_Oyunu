# Yerel kabul denetimi • 29 Aralık 2026

**DÜZELT** · [KABUL](../KABUL.md) esas alındı. Önceki sürüm `14a5e03`, `f5d13ef`, `4957ab2` ([CI `52419245020`](../kanit/RC/review29/ci-4957ab2.json)) ve `235d5ac`. Güncel aday **`46710f7`** ([`20261229T042040Z`](../kanit/RC/packages/46710f7/SHA256SUMS.txt)). `K32–K34` ile `G2`/`G6` tasarım kararları kaydedildi. İkinci bağımsız denetçi ve kör oyun kabulü yok. Puan verilmedi.
[Kararlar](GL.md) · [Akıcılık ve dayanıklılık](GP.md) · [Dağıtım](RC.md) · [Ölçülen veriler](../kanit/index.html) · [Kaynak kontrolü](../kanit/evidence-b996fd3.json)

| Kimlik | Sonuç | Gözlem ve yeniden kontrol |
|---|---|---|
| G1 | GEÇTİ | [GQ](GQ.md) rastgele seçimde üç bölümde de iyi ≤%35 ve kötü ≥%15. Bölüm başına 10.000 koşu. |
| G2 | KALDI | Bağımsız tohumda görünür bilgiyle %68,96 / %62,70 / %69,38. Tasarım kararı olmadan %70 eşiği veya denge değişmez. |
| G3 | GEÇTİ | [M2-A](M2-A.md) ve [M3](M3.md) eski şema, seçim kimliği ve tohum. Dil çiftleri ve tekrar yükleme [GL](GL.md) içinde. |
| G4 | DOĞRULANMADI | [Form](../OYUNCU_TESTI.md) hazır. Beş dış oyuncunun en az dördünden karar ve bedeli bekleniyor. |
| G5 | DOĞRULANMADI | Aynı grupta en az dört yardımsız tamamlama ve iki kendiliğinden yeniden deneme. |
| G6 | KALDI | 42 tanımdan GUI kurallarıyla 41, CLI ile 40. Yalnız Kurt sınırı ve Politik Yükseliş için [ayrı karar](M2-B-D1.md). |
| G7 | GEÇTİ | [G4](G4.md) T44→47→60→65. T47 etkisi kaydı açınca yinelenmedi. [Geçmiş](GL.md) gerçekleşen farkları gösterdi. |
| G8 | GEÇTİ | [M2-D](M2-D.md) ve [RC](RC.md) dağıtım kilitleri. Klasik olay, puan ve son kaynakları değişmedi. |
| N1 | DOĞRULANMADI | [`cli_235d5ac`](../kanit/RC/cli_235d5ac/summary.json) ve [`cli_4957ab2`](../kanit/RC/cli_4957ab2/summary.json) Ch3/Ch5 4/4 (`0` ham anahtar); `235d5ac` Wave 2’de dosya kartı, hazırlıklı cephe, müzakere, `Uyarı`, Ch3 erken son ve `creditsContent(true)` EN’e çevrildi, `Sarikamis` 2-döngüsü/Amasya/FACİA düzeltildi. `BitisEkrani` ve `Janissary Çorbacı` bağ anahtarı ile tüm GUI yolları açık. |
| N2 | DOĞRULANMADI | Ters JVM diliyle 4 oturum ([`cli_235d5ac`](../kanit/RC/cli_235d5ac/summary.json)) Ch3 ve Ch5’te TR/EN tamamlandı (`en3=65, en5=18, tr3=60, tr5=18`, `exit=0`). İki fiziksel Windows yerelinde arayüz eşliği açık. |
| N3 | DOĞRULANMADI | Ch1/2/4’te 195 olay, 18 son, 493 seçenek ve `235d5ac` ile **13/13 gecikmiş yankı EN `speaker`** alanı dolu (`translateEchoSpeakerForced`). Ch3/5’te 82 olay ve 588 seçim anahtarı var; EN alternatif metinlerin Ch3’te 198/202, Ch5’te 41/41 kaydında tarih yok (kopyalanmıyor). Tüm dallarda görsel ve anlamsal eşlik açık. |
| N4 | DOĞRULANMADI | Tek katalogda 277 olay ve 42 son tanımı. `HistoricalGazetteer` Amasya çelişkisi `1541–1549` olarak düzeltildi; `Kars` EN’e 40 yıl Rus idaresi eklendi. Her tarihî iddianın ve olay düzeyi kurgu etiketinin kaynak kontrolü açık. |
| N5 | DOĞRULANMADI | Sözlük, unvan (`BitisEkrani.java:86` `"Mustafa Kamal"`) ve yazım için iki dilde editör incelemesi bekleniyor. |
| N6 | DOĞRULANMADI | 18 JSON son kimliği iki dilde geçti; Ch3/Ch5 24 rapor anahtarı eşleşiyor (terslik yok). Her klasik son ve göstergesi bu adayda tek tek sınanmadı (`CH3 CUMHURIYET` `"Ebedi Cumhurbaşkanı"` notu N7 editörüne bırakıldı). |
| N7 | DOĞRULANMADI | Bağımsız tarihçi ile TR ve EN editörlerinin sonuçları gerekli. |
| V1 | GEÇTİ | [O/A/B](../kanit/index.html) aynı Amasya olayı, tohum 20261226, tur 12, TR, 1920×1080, kamera 1,0, Intel HIGH. Osman 28 Aralık’ta A yönünü onayladı. B yerel kıyas. |
| V2 | DOĞRULANMADI | `235d5ac` `im-clean` canlı probu (`8/8` Tur 1, 720p/1080p) `0` `ButtonBase` çakışması; önceki `336/336` (`14a5e03`) yüzey eşleşti. Tüm turlarda örtüşme ve görsel kontrast insan kontrolü açık. |
| V3 | DOĞRULANMADI | [17 ek durum](../kanit/GQ2/special_17.json) içinde 13 etkileşim, üç kilit denemesi (`14a5e03`). `235d5ac` üzerinde tekrar ve fiziksel Windows DPI açık. |
| V4 | DOĞRULANMADI | [GY](GY.md) kıyı, Kıbrıs, kar, pist ve beş bölüm. [Ch5 arazi ölçümü](../kanit/RC/fob28.txt) dokuz çadırda 0,030–0,786 farkı doğruladı (`Historical3DAssetBuilder.java:861-865` eteksiz); düzeltme V1:A kilidi nedeniyle sonraki sürümde. |
| V5 | DOĞRULANMADI | `235d5ac` Tur 1 probunda `ch3_tr` (4p), `ch4_tr` (2p), `ch5_tr` (4p) ve 720p/1080p `PgUp/PgDn` `fails=0`. İki ölçekte tüm turlar ve okuma konforu açık. |
| V6 | DOĞRULANMADI | Klavye ve fareyle otomatik tam oynama var. Fiziksel gamepad ile kaydetme, yükleme ve bitirme açık. |
| V7 | DOĞRULANMADI | `235d5ac` probu `8/8` `TAB` ve `F10→ESC` odak dönüşünü doğruladı (`focusAfter=Button`); aktif kriz sayacı Tur 1’de yok (birim testli). Menü içi modallar ve elle odak/ekran okuyucu kontrolü açık. |
| A1 | KALDI | [`46710f7` Full](../kanit/RC/packages/46710f7/SHA256SUMS.txt) `546` Türkçe TTS (`pass3`: `15/20` yenilendi, `5` kaldı, `11` eski `0`) ve özgün **`LGPL-2.1.txt`** içerir (`14` lisans). `Clean`/`Demo` MP3 ve `LGPL-2.1.txt` içermez (`13` lisans). Dış dağıtım hak onayı açık. |
| A2 | DOĞRULANMADI | `Clean`/`Demo` taramalarında MP3 ve LGPL `0`. `Full` `soundlibs` (`196` girdi / `162` `.class`, `^(javazoom|org/tritonus)/`=187) özgün `LGPL-2.1.txt` ile paketlendi; dış dağıtımda yeniden bağlama yükümlülüğü ve ticari konuşma çözücüsü açık. |
| A3 | GEÇTİ | [`verified-46710f7`](../kanit/RC/voice28/verified-46710f7/audio-summary.json): Türkçe, 5 bölüm medyanı `-16,4 LUFS` (`0,0` fark), tepe `-1,4 dBTP` (`pass3` `15` klip `-16,5..-16,3 LUFS`, `<= -1,5 dBTP`). EN seslendirme yok. |
| A4 | KALDI | [`verified-46710f7`](../kanit/RC/voice28/verified-46710f7/tails.csv): `546/546` PCM (`11.393,99 s`) ve **`47/47`** son kare/menü dönüşü (`OriginalAmbientAudio.start()` dahil). `5` inatçı replik eski dosyada; `3/Chapter5_15` dahil insan dinlemesi ve tüm dallar açık. |
| A5 | DOĞRULANMADI | [`verify-4957ab2`](../kanit/RC/review29/verify-4957ab2/) `4/4` canlı prob (master mute, `voiceSlider=0` ile replay devre dışı, temiz ses, EN gizleme) geçti. Tüm arayüz durumlarında tekrar kontrol açık. |
| A6 | DOĞRULANMADI | `63` parça; [`device-all.csv`](../kanit/RC/review29/verify-4957ab2/device-all.csv) `21/21` (`0` açık hat, sessizde çıkış `0`). Hoparlör ve kulaklık karşılaştırması açık. |
| T1 | KALDI | `46710f7` `AnimationTimer` + HDR ON: `Intel HIGH` `FX 42,76→59,59` (`gpu 8,29 ms`, `wm=0`), `RTX CINEMATIC` `FX 43,10→59,39` (`gpu 2,30 ms`), `RTX ULTRA` `GL 340,29`, `FX 72,14`, `fx95 17,22 ms` (`20 s`, aktif overlay). Boşta `3×60 s` overlay’siz doğrulama açık. |
| T2 | GEÇTİ | Tam EXE ilk girdi yanıtı 10/10 <8 sn. En yavaşı 4.228 ms. İlk çıkarma ayrı. |
| T3 | KALDI | `#262` D2 kök analizi `intelFull29`/`intelGain29` ikinci yarılarında doğrusal `rest` sızıntısı göstermedi (`Code` JIT `+7,3–8,1 MiB/sa`). [`soak235d5ac_intelFull`](../kanit/RC/lab/soak235d5ac_intelFull/audit.json) **`3.600,338 s`**, `exit=0`, `nvlddmkm=0`, `appErr=0`, `24/24` dönüş/ses, `gl=205`, `committed 816→288`, `direct 24,73→12,04` — fakat watcher `java.exe` (`36952`) yerine başlatıcı stub’ını (`33864`) ölçtüğü için OS bellek/GPU sayacı eksik; overlay’siz RTX 1h soak açık. |
| T4 | GEÇTİ | `4957ab2` [CI `52419245020`](../kanit/RC/review29/ci-4957ab2.json) yeşil (`9eddb04` pushlandı). `46710f7` [`test-suites.json`](../kanit/RC/packages/46710f7/test-suites.json) `Full` `tr-TR`/`en-US` **`329/329`**, `Clean`/`Demo` **`324+5`** (yeni `46710f7` push sonrası CI izlenecek). |
| T5 | GEÇTİ | [Şema kopyaları](M2-A.md) ve `4957ab2` bağımsız `31/31` + negatif kontrol. Bilinmeyen kimlik tahmin edilmedi; gerçek `.vatan` (`200` dosya) dokunulmadı. |
| T6 | GEÇTİ | [M2-E](M2-E.md) pencere denetimi, odak iadesi ve hata yolları. `235d5ac` `M2EJavaFxLifecycleAndModalEquivalenceTest` güçlendirildi ve `329/329` içinde geçti. |
| T7 | DOĞRULANMADI | Java PATH dışında ve gömülü ortamla çalıştı. Ayrı temiz, çevrimdışı Windows x64 standart hesabı gerekli. |
| C1 | DOĞRULANMADI | [Varlık kaydı](../../docs/ASSET_LICENSES.md) `13/13` lisansla güncellendi (`235d5ac`). `LGPL-2.1.txt`, eski sanat, coğrafi veri ve dağıtım haklarının tamamı onaylanmadı. |
| C2 | DOĞRULANMADI | `STEAM_STORE_PAGE.md:8` `Osman Pamukoğlu` sızıntısı `235d5ac`’ta temizlendi (`0` eşleşme). Ch5 oyun içi koruma sürer; dış inceleme açık. |
| C3 | GEÇTİ | [`235d5ac` Demo](../kanit/RC/packages/235d5ac/deep-audit.json) yalnız Ch1 (`demoViolations=0`, `pamuko_classes=[]`, `Voice Cast`+`Seslendirme` ayıklandı). |
| C4 | GEÇTİ | `46710f7`: `Clean`/`Demo` `13` lisans (`LGPL-2.1.txt` yok), `Full` **`14` lisans** (`LGPL-2.1.txt` dahil, `196`/`162`/`187` sayımı uzlaştırıldı), güncel AI beyanı ve `THIRD_PARTY_NOTICES.txt`. |
| C5 | DOĞRULANMADI | `46710f7` [`SHA256SUMS.txt`](../kanit/RC/packages/46710f7/SHA256SUMS.txt) doğrulandı (önceki `235d5ac`/`f5d13ef` arşivli). EXE’ler imzasız; App Control engeli doğrulanmadı. |
| C6 | DOĞRULANMADI | On tam GUI oyunu ve iki demo oynandı. Mağaza metni, fragman ve dağıtım kararı açık. |
