# Yerel kabul denetimi • 29 Aralık 2026

**DÜZELT** · [KABUL](../KABUL.md) esas alındı. Önceki sürüm 7.0.0-M4 `14a5e03`, yapı `20261228T005744Z`. 28 Aralık ek denetimi `9c1294a`, `c64c902` ve `63b6a8b` ürünlerine aittir. 29 Aralık ses ve paket denetimi `e2ea32a` kaynağının `20261228T203631Z` yapısını kapsar. Başka kaynaklardaki ölçümler kendi raporlarında tarihlidir. İkinci bağımsız denetçi ve kör oyun kabulü bu adayda yok. Puan verilmedi.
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
| N1 | DOĞRULANMADI | `9c1294a` Ch3 EN durumunda ham `Canakkale` 76 kez görüldü. `c64c902` ayrı çalışmada düzeltti. [Son aday](../kanit/RC/cli_candidate28B/en3.txt) 80/80 `Gallipoli (Canakkale)`, sıfır ham anahtar. [CLI](../kanit/RC/cli_candidate28B/summary.json) 4/4. Tüm GUI yolları açık. |
| N2 | DOĞRULANMADI | Adayda UTF-8 CLI ve ters JVM dili Ch3/5 TR/EN çalıştı. İki gerçek Windows yerelinde GUI ve CLI eşliği açık. |
| N3 | DOĞRULANMADI | [Aday katalogları](../kanit/RC/packages/c64c902/catalog-pairs.json) ve AGY kaynak karşılaştırması. Ch1/2/4’te 195 olay, 18 son ve sırasıyla eşlenen 493 seçenek ile sonuç alanları dolu. 13 gecikmiş sonuçta İngilizce konuşan alanı yok. Ch3/5’te 82 olay ve 588 seçim anahtarı var. Tarih notu bölüm düzeyinde. İngilizce alternatif metinlerin Ch3’te 198/202, Ch5’te 41/41 kaydında tarih yok. Başka rotanın tarihi alınmıyor. Bütün dallarda görsel doğrulama ve anlamsal eşlik açık. |
| N4 | DOĞRULANMADI | Tek katalogda 277 olay ve 42 son tanımı. Tarih ve kurgu ayrımı görünüyor. Her tarihî iddianın kaynak kontrolü bitmedi. |
| N5 | DOĞRULANMADI | Sözlük, unvan ve yazım için iki dilde editör incelemesi bekleniyor. |
| N6 | DOĞRULANMADI | 18 son kimliği iki dilde geçti. Kanlı Saltanat karşı örneği düzeltildi. Her klasik son ve göstergesi bu adayda tek tek sınanmadı. |
| N7 | DOĞRULANMADI | Bağımsız tarihçi ile TR ve EN editörlerinin sonuçları gerekli. |
| V1 | GEÇTİ | [O/A/B](../kanit/index.html) aynı Amasya olayı, tohum 20261226, tur 12, TR, 1920×1080, kamera 1,0, Intel HIGH. Osman 28 Aralık’ta A yönünü onayladı. B yerel kıyas. |
| V2 | DOĞRULANMADI | [336/336](../kanit/GL/r3/audit.json) yüzey eşleşti. Dış sınır ihlali yok. Katmanların örtüşmesi her durumda ayrı denetlenmedi. |
| V3 | DOĞRULANMADI | [17 ek durum](../kanit/GQ2/special_17.json) içinde 13 etkileşim, üç kilit denemesi. Fiziksel Windows DPI açık. |
| V4 | DOĞRULANMADI | [GY](GY.md) kıyı, Kıbrıs, kar, pist ve beş bölüm. [Ch5 arazi ölçümü](../kanit/RC/fob28.txt) üç kampta dokuz çadırın tabanı ile en alçak köşe arasındaki farkı 0,030–0,786 dünya birimi olarak doğruladı. Görsel düzeltme sonraki sürümde. |
| V5 | DOĞRULANMADI | 720p uzun seçim düzeltildi. İki ölçekte her turdaki odak ve sayfa geçişlerinin tamamı denenmedi. |
| V6 | DOĞRULANMADI | Klavye ve fareyle otomatik tam oynama var. Fiziksel gamepad ile kaydetme, yükleme ve bitirme açık. |
| V7 | DOĞRULANMADI | Risk simgeleri, odak iadesi ve duraklama kısmen sınandı. Her ekranda klavye odağı ve sayaç için elle kontrol gerekli. |
| A1 | KALDI | [Paket içerikleri](../kanit/RC/voice28/verified-e2ea32a/checked.json) · `Full` 546 konuşma, 11 eski müzik ve efekt yok. Temiz dağıtımlarda ve demoda konuşma yok. Kullanıcının yerel TTS izni kayıtlı, dış dağıtım incelemesi açık. |
| A2 | DOĞRULANMADI | İki taramada MP3 ve LGPL sıfır. Dağıtım için onaylı konuşma çözücüsüyle oynatma açık. |
| A3 | DOĞRULANMADI | İzinli konuşmalarla dil ve bölüm başına LUFS ve dBTP ölçümü gerekli. |
| A4 | KALDI | [546 ayrı PCM kaydı](../kanit/RC/voice28/verified-e2ea32a/voice-decode.csv) ve [47 kapanışın çıkış kontrolü](../kanit/RC/voice28/verified-e2ea32a/playback.log). Hepsinde konuşma ve müzik ilerledi. Aynı sahne isteği tekrara yol açmadı. Tüm replikler oyunda dinlenmedi ve tüm dallar oynanmadı. |
| A5 | DOĞRULANMADI | 24 sessize alma ve geri açma ses hattında doğrulandı. Konuşma tekrarı açık. |
| A6 | DOĞRULANMADI | [63 parça](../kanit/RC/voice28/score/index.csv) · 47 farklı bitiş, ana tema, beş bölüm, yedi rota ve üç efekt. Örnekler dinlendi. Hoparlör ve kulaklık karşılaştırması açık. |
| T1 | KALDI | [GP](GP.md) eşleme açıkken Intel’de 12/12 tekrar 60 FPS altında. Yeni kaynakta VSync kapalıyken 10/12 FX ortalaması 60 altında. |
| T2 | GEÇTİ | Tam EXE ilk girdi yanıtı 10/10 <8 sn. En yavaşı 4.228 ms. İlk çıkarma ayrı. |
| T3 | KALDI | [Temiz adayın RTX denemesi](../kanit/RC/lab/soakE2ea1h/run.txt) üçüncü döngüde kesildi. [NVIDIA OpenGL hata kaydı](../../YAPILACAKLAR.md). [Önceki bellek sınırı aşımı](../kanit/RC/lab/soakB/samples.csv) ayrı sürüme aittir. |
| T4 | GEÇTİ | `e2ea32a` için [JDK 21 testleri](../kanit/RC/voice28/verified-e2ea32a/test-suites.json) · TR ve EN ayrı ayrı 317/317, sesli ürün 317/317. Temiz paketlerin her birinde 312 geçti ve beş koşullu MP3 testi atlandı. [Windows ve Ubuntu CI](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/actions/runs/52365212754) başarılı. `5d74c49` sonrasında eklenen en uzun Java kaynağı 862 satır. |
| T5 | GEÇTİ | [Şema kopyaları](M2-A.md) ve [RC aktarımı](RC.md). Bilinmeyen kimlik tahmin edilmedi. Gerçek profile yeniden erişilmedi. |
| T6 | GEÇTİ | [M2-E](M2-E.md) pencere denetimi, odak iadesi ve hata yolları. Eşdeğerlik testleri temiz kaynakta geçti. |
| T7 | DOĞRULANMADI | Java PATH dışında ve gömülü ortamla çalıştı. Ayrı temiz, çevrimdışı Windows x64 standart hesabı gerekli. |
| C1 | DOĞRULANMADI | [Varlık kaydı](../../docs/ASSET_LICENSES.md) var. Eski sanat, coğrafi veri ve dağıtım haklarının tamamı onaylanmadı. |
| C2 | DOĞRULANMADI | [Kararlar](../SORULAR.md) Ch5 için kayda geçti. Gerçek ad ve alternatif tarih korunur. Yerel portre kabul edildi. Kişi adı, sesi ve benzerliği tanıtımda kullanılmaz. Dış inceleme açık. |
| C3 | GEÇTİ | [Arşiv ve kayıt denetimi](RC.md) Ch1 demo ayrımı ve tam sürüme aktarım. |
| C4 | GEÇTİ | İki pakette lisans metinleri, sürüm ve bildirimler, varlık sayıları ve [yapay zekâ beyan taslağı](../../docs/ASSET_LICENSES.md). |
| C5 | GEÇTİ | `e2ea32a` için [üç özet](../kanit/RC/packages/e2ea32a/SHA256SUMS.txt) TR ve EN README, HANDOFF ve CHANGELOG ile eşleşiyor. EXE’ler imzasız. Hedef cihazdaki Uygulama Denetimi açık. |
| C6 | DOĞRULANMADI | On tam GUI oyunu ve iki demo oynandı. Mağaza metni, fragman ve dağıtım kararı açık. |
