# VATAN • Karar günlüğü

## M0 • 26 Aralık 2026

Ölçüm sürümü `f9daba3`. Kaynaklar [AGY raporu](raporlar/M0.md) ve [program](PROGRAM.md). Kararlar ölçüm ve plan kapsamındadır. Oyun içeriği ile ticari haklarda değişiklik yapılmadı.

| Kimlik | Karar | Gerekçe ve doğrulama |
|---|---|---|
| K01 | Programı yerel `v7` üzerinde tut. | Programa özel E2 talimatı dalı güncel `main` üzerinden açtırıyor. Paylaşılan `main` ve anı referansları korunuyor. Dışarıya aktarım ayrıca Osman’ın kararı. |
| K02 | Eski 127 olay ve 45 yeni ses varsayımını kaldır. | Sayılar artık 277 ve 195. CLI, menü, bildirim ve doküman aynı içerik envanterinden doğrulansın. Sürümü belirsiz ekranlar ölçüme karıştırılmasın. |
| K03 | En büyük oyuncu riskini ilk kararda anlaşılan bedel ve sonuç tutarlılığı olarak ele al. | İngilizce ilk olayda Türkçe şıklar bulunuyor. Kör turda görülen stat ve son kopukluğu araştırma hipotezi. M1’de bir seçimden finale izlenebilir örnek, M2’de regresyon, M3’te Ch1/2/4 etkileri. Klasik bölümlerde yetki sınırı korunur. |
| K04 | M3’te önce kayıt ve sıra, sonra Ch2 dengesi. | Ch2’de 3.951/10.000 iyi son, %35 sınırının üzerinde. Ch1 ve Ch4’ü eski oranlar nedeniyle yeniden dengeleme. Şık pozisyonu, strateji ve şans ayrı değişkenlerdir. Her son için örnek rota gerekiyor. |
| K05 | Geliştirici erişimini ve dil sızıntısını M2’den itibaren sınamaya al. | Düğmeyi gizlemek CLI yolunu kapatmıyor. İşletim sistemi dili, oyun dili ve profil ayrı eksenler. İlk karar, ayarlar, danışman ve final için olumsuz test gerekli. |
| K06 | İzin envanterini M1’e çek, ses işlemeyi M6’da tut. | En büyük satış riski belirsiz kullanım hakları. Sıfır MP3 ile sessiz bir paket geçmemeli. İzin kaydı, beklenen oynatım ve paket taraması ayrı kapılar. Ses farkını ölçerken gruplar arası açıklığı ve ortak hedeften sapmayı ayır. |
| K07 | Motoru koru. Önce tek sahnede sunum ve kare maliyetini birlikte dene. | Intel’de 59,58 ortalama ile 24,34 düşük %1 farklı oyun deneyimleri anlatıyor. Ch5’te zemine oturma ve Ch3’te kıyı sorunlarını sabit kamerayla tekrar üret. Maliyet doğrulanmadan daha yoğun model veya yeni sistem ekleme. |
| K08 | JavaFX sınıfını yalnız davranış testleriyle ve küçük sorumluluklarla ayır. | 6.514 satır tek başına hata kanıtı değil. Önce kullanıcıya yansıyan hata yolları, yutulan istisnalar, dil, kayıt ve giriş davranışı. Satır sayısını azaltmak için toplu yeniden yazım yapılmaz. |
| K09 | M0’ın ölçüm kabulünü M9’un ürün kabulünden ayır. | Kör ajan ile dış oyuncu, PNG ile etkileşim, test keşfi ile çalıştırma, bağımlılık taraması ile hak incelemesi farklı kanıtlar. Eksikleri tek puanla örtme. |
| K10 | M0 sonunda dur. | Orkestrasyon §2–3 her taşı yeni oturuma ve “devam” mesajına bağlıyor. M1 taslağının onayı, M2’den önce ayrıca alınacak. |

### Codex kontrol kaydı

- İlk gönderim `49d195cb071873cd`. AGY ölçümleri ve kör turu teslim etti. Codex toplam koşu ve Ch2 rastgele dağılımını, Intel LWJGL 1080p satırını ve Ch3/Ch5’in EN ilk karelerini kontrol etti.
- **DÜZELT 1/2** · `889819b40fc85e8e`. İlk 21 görüntü tüm ekran kapsamını kanıtlamıyordu. Örneklemde çıkmayan son, erişilemeyen son olarak etiketlenmişti. Ölçüm yöntemleri, kullanılan yardımcılar, bağımsız denetim kaydı ve karşılaştırılabilir paket ayrımı istendi.
- **DÜZELT 2/2** · `1614d2e1025b6a66`. Codex sayımında 96 farklı, doğru boyutlu kare vardı. 28 yüzeyin 18’i yalnız 1080p’deydi. Eksik 72 hücre, Ch2 yüzdelik farkı, Ch3 başlık sayımı, ses referansı ve deney sınırları için son tur istendi.
- **KABUL · M0**. Son turda Codex 28 ekranın her birinde iki dil × üç çözünürlük bulunduğunu, 168 benzersiz PNG’nin boyutlarını ve rapordaki 26 yerel bağlantıyı doğruladı. M0 raporu 40 satır. 17 ek yüzey veya koşul otomasyona kapalı. [Bağımsız doğrulama](kanit/M0/verifier_report.md) ve [ölçüm tarifleri](kanit/M0/repro_package.md) yerel kanıt dizininde.
- **Kabulün kapsamı.** İngilizce ilk seçimler, 720p’de kesilmiş lejant, Intel kare süreleri ve Ch2 dağılımı bulgu olarak kalıyor. İlk koşucunun yerine arşivlenen tekrarda Ch2 iyi son %38,84. Her iki ölçüm de eşiğin üstünde. Eski sınıfların rastgeleliği ve değişmiş 13 dosya nedeniyle önceki sürüme tam eşdeğerlik iddia edilmiyor. Bu aşamada ürün kodu değişmedi.
- **Açık işler.** M1’de hak ve referans kararlarını hazırla. M2’de erişilemeyen yüzeylerin testi, görünür bilgiye dayalı politika, tekrarlanabilir profil ve Ch5 örnek rotaları. M5’te klavye, gamepad ve fiziksel ölçek. M6’da duyulabilir ses. M7’de açılış, Intel GPU belleği, Ch5 1080p ve bir saatlik çalışma. M8’de temiz Windows ve imza. M9’da onaylı adayın dış doğrulaması.

## M1 • 26 Aralık 2026

Osman’ın “devam” mesajıyla tasarım çalışması açıldı. Ölçülen ürün hâlâ `f9daba3`. [AGY incelemesi](raporlar/M1.md) taslağı ve bulguları, [GDD](GDD.md) ile [kabul tablosu](KABUL.md) Codex’in son önerisini gösterir. Tasarım onayı bekleniyor.

| Kimlik | Karar | Neden ve izlenecek sonuç |
|---|---|---|
| K11 | İlk on dakikada bir bedeli anlatabilmeyi önceliklendir. | Ch2’de itidal seçeneği ile iç huzursuzluk artışı arasında bağ sonradan kurulabildi. Ch1’de aynı fitne ve güven değerleriyle iki farklı son görüldü. Karardan önce risk, sonrasında gerekçe, finalde gerçekleşmiş kararlar gösterilecek. |
| K12 | Ch2’de kararları ayırt etmeden sayı değişikliği yapma. | Meclis, Kıbrıs, Mürzsteg ve af örneklerinde genel bir durum belirli bir kararı temsil ediyor. M2’de karşı denemeler, M3’te şık etkileri ve anılar, M4’te çeviri ve dil kontrolü. Rastgele iyi sonuç %38,84 ile hedefin üzerinde. |
| K13 | Son sayısını 42 tür olarak dondur. | Ch3’te 20 ham adın 17 türe inmesi erken tur eklerinden kaynaklanıyor. İkinci tur özel kayıp koşulu normal başlangıçtan gelmiyor. Ch5’te görülmeyen üç yolu aramadan erişilebilirlik kabul edilmeyecek. Klasik içerik korunuyor. |
| K14 | Gizli değer kullanan dengeli stratejiyi kabul ölçümünden ayır. | Görünür risk ve yarar için aynı puan kuralı, eşitlik için bağımsız tohum ve yol çeşitliliği için 100 etkili yol önerildi. Oyuncunun karar öncesi göremediği hiçbir etki deneye giremez. G1 ve G2’de programın oranları korundu. |
| K15 | Sanat yönü olarak kabartma masa ve resimli portreyi öner. | Mevcut menü ile oyun içini yakınlaştırmak, kişiyi ve yeri birlikte okutmak amaçlanıyor. Intel’de 59,58 FPS başlangıç ölçümü yeni görsel bütçesinin sınırlı olduğunu gösterdi. Tek sahne karşılaştırması geçmeden yaygınlaştırma yok. |
| K16 | Ses biçimi, duyulabilirlik ve hakları ayrı değerlendir. | 256 + 46 insan sesi ile 11 müzik ve efekt toplam 313 klasik dosya. 195 sentezlenmiş sesle toplam 508. Müzik ve efektler 313’e tekrar eklenmez. −17 LUFS hedefi onaya bağlı. Kaynağı dönüştürmek kullanım izni sağlamaz. |
| K17 | Altı alanın 41 maddesini ayrı izle. | İlk taslak T4’ü yerel teste dayanarak geçirdi. CI sonucu eksik olduğundan son karar doğrulanmadı. 18 maddede karşı örnek var, 23’ü eksik kanıtlı. M1’de puan yayımlanmıyor. |
| K18 | M1’de boşta kaynak ölçümü iste. | M7’de sürekli büyüme ile normal dalgalanmayı ayırabilmek için iki bağdaştırıcıya ait zaman serisi gerekli. İlk taslağın ölçümü M7’ye bırakması programla uyuşmuyordu. D1’de Intel’in 96→832 MiB JVM geçişinden sonra 280 saniye kaldı. D2’de iki cihazda en az 60 saniye ısınma ve yerleşme kontrolüyle 63’er örnek alındı. [D2 aralıkları](KABUL.md) kabul edildi. M7’deki bir saatlik deney açık. |
| K19 | [Yol haritasında](YOL_HARITASI.md) M2’yi GDD onayına bağla. | Kapsamı onaylamak klasik bölümlere müdahale, hak, maliyet veya dağıtım kararı vermez. M2 ayrıca başlatılana kadar yalnız tasarım ve kanıtlar geçerli. |

## Ek kullanıcı işi • v6.0 sürüm düzeni • 26 Aralık 2026

**K20 · Bir etkin yerel oyun kısayolu.** [İncelemede](raporlar/V6.md) dört klasörde 11 farklı EXE aynı Windows sürümünü gösteriyordu. Tek etkin klasör `O:\Vatan\Releases\v6.0.0-RC2-final` olarak bırakıldı. `Releases\VATAN - Oyna.lnk` sesli Definitive paketini açar. CommercialClean MP3 kayıtlarını içermez. Demo ilk bölümle sınırlıdır. Eski üç klasör `Releases\Arsiv\6.0.0\` altında. 33 dosyanın tamamı özetleriyle korundu. [Taşıma ve geri alma](kanit/V6/v6_duzen_rapor.md).

**K21 · Kaynak sürüm ve dağıtım ayrımı.** Yerel RC2-final, birleştirilmemiş `v6-visual-rc2` dalındaki `06c29b6` ürününden geliyor. M0 ve M1 ölçümleri ise `f9daba3` içindir. Ölçüm, hak ve test sonuçları bu iki ürün arasında taşınmaz. [GitHub ile Drive karşılaştırması](kanit/V6/dis_kaynaklar.md) aynı adlı farklı paketleri ve Drive’da güncel Definitive ile uyuşmayan eski doğrulama listesini belgeliyor. Hiçbir dış yayına veya kişisel kurulum önbelleğine müdahale edilmedi.

**K22 · Yeniden çoğalmayı önle.** Sonraki derlemeler çalışma alanında ve Git dışında kalır. `Releases` kökünde aynı sürümün tek etkin dizini ve bir oynama kısayolu bulunur. Bir aday ancak kaynak commit’i, profil, kanal ve SHA-256 listesi birlikte doğrulandıktan sonra etkin olabilir. Aynı adla farklı baytları üst üste yazma. Yeni denemeyi `final-final` ya da zaman damgalı ikinci bir etkin klasör açarak çözme. Eski sürümleri ve ilgili özetleri arşivde birlikte koru. Kısayol ile tüm profillerin sürümünü birlikte doğrula. Windows sürüm bilgisi, oyun başlığı ve kurulum önbelleğinin ürün kimliğine bağlanması paketleme çalışmasına kaydedildi.

## M2 • 26 Aralık 2026

**K23 · Başlangıç.** Osman “GDD’yi onaylıyorum, M2’ye başla” dedi. Kararın temeli `b90254b` içindeki [tasarım](GDD.md), [kabul ölçütleri](KABUL.md) ve [yol haritası](YOL_HARITASI.md). Önce kaydın ve kararın anlamını koruyan testler, ardından gerçek motor ve ekran ölçümleri, yayın profili, küçük bir JavaFX ayrımı ve CI kontrolleri. M3’teki sıra değişimi, senaryo ve denge düzenlemeleri bekliyor.

## Grafik ve kalite ek görevi • 26 Aralık 2026

**K24 · Çalışma hattı.** Başlangıçtaki `v7` geçmişi `main` içinde. Güncel kök `AGENTS.md` ve son grafik talimatı gereği yeni dal, birleştirme, push, etiket ve yayın yok. `f9daba3` ortak taban, `06c29b6` ayrı RC2 grafik kaynağı. Sadece yararlı eksik farklar incelenecek. Eski EXE kaynak olarak kullanılmayacak.

**K25 · Görsel izin kaydı.** Osman “Hak sahibi olduğum ölçüde CC BY 4.0 ile projeye ekle. Dış yayını ayrıca onaylayacağım.” dedi. Yalnızca bu oturumdaki Lala Cafer Paşa ve Amasya Vadisi resimleri için geçerlidir. [Kaynaklar ve üretim istemleri](kanit/G0/art/KAYNAK.md) ile [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) kapsamı birlikte izlenir. Birinci bölümde temsili sanat olarak kullanılacak. Başka görsel, müzik, kişi veya dağıtım onayı yoktur.

**K26 · Yeniden üretim.** [GitHub Actions 18](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/actions/runs/51961850536) `af7b952` üzerinde Windows ve Linux’ta Git dışında kalan bir ekran envanteri bekliyordu. [Düzeltme](raporlar/M2-C-D1.md) `84f80d6` ile envanteri test sınıf yoluna aldı. M0 kanıtının kendisi Git dışında kaldı. Kullanıcının ek talimatı bu hatanın yeniden yapılmasını gerektirmiyor. Yeni uzak koşu ayrı değerlendirilecek.

## Yerel kabul ve devir • 27 Aralık 2026

**K27 · Öncelik.** Önceden onaylanan Seçenek 1, 3A ve V7c `80a1f5a` ile kayda girdi. [Önceki dağılım](kanit/M3/balance_cap_v7c_proof.txt) ile [ayrı tohumlu sınama](raporlar/GQ.md) farklı deneylerdir. G2 eşiği her bölümde en az %70 kalıyor. Üçünde de son sınama bu eşiğin altında. Otomatik seçim insan deneyimini ölçmüyor. Korunan bölüm kuralı veya son etiketi değiştirilmedi.

**K28 · Sanat.** [Gerçek O, A ve B kareleri](kanit/index.html) ve [GY](raporlar/GY.md) temelinde A varsayılan. B, Ch1 geliştirme karşılaştırmasında kalır. Intel bütçesi karşılanmadı. Oyuncu tercihi ölçülmedi. Amasya resmine erişim, haritadaki gerçekleşmiş karar ve kayda dönen etki A içinde de kullanılabilir.

**K29 · Köprü ve yazma yetkisi.** AGY kotası tükendiğinde son kullanıcı talimatıyla Codex tek başına devraldı. Yeni bir kullanıcı emrine kadar AGY’ye görev açma. 27 Aralık’taki iki gönderim izni K24’teki push sınırını yalnız mevcut `main` dalının normal ileri gönderimi için güncelledi. Başka dal, etiket, birleştirme, geçmiş değişikliği, dış paylaşım, ücret ve sürüm yayını için yetki verilmedi.

**K30 · Önceki aday.** Ürün `b996fd3`, sürüm `7.0.0-M4`, yapı kimliği `20261227T181937Z`. Aynı kaynaktan yerel tam temiz ve Ch1 demo, [tek bildirim dosyası](kanit/RC/packages/b996fd3/SHA256SUMS.txt). Yeni rapor işlemleri paket kimliğini değiştirmez. İki çıktı da imzasız. Çalışma kopyası üzerindeki otomasyon dış oyuncu, editör, tarihçi veya temiz kurulum kabulü sağlamaz. `1b5e7d8` okuma kuyruğu sorununu giderdi. İngilizce finalde yanlış kişisel son görülünce `b996fd3` ile iki paket de yenilendi.

**K31 · Güncel yerel aday.** Sinematik şık tıklamasında gerçekleşmemiş güven puanı gösterilmesi ve klavye ile fare yollarının ayrılması üzerine `14a5e03` uygulandı. Aynı 7.0.0-M4 sürümünde tek güncel yapı `20261228T005744Z` ve [özetleri](kanit/RC/packages/14a5e03/SHA256SUMS.txt). Yeni onay adımı görünür seçim sinyallerini kullanıyor. Karar kuralları aynı. K30’un uzun testleri kendi kaynak kimliğiyle korunuyor. Yayın kararı verilmedi.

## Madde 3 Tasarım Kararı • 29 Aralık 2026

Kullanıcının “3 karar senin” onayı ve `AGENTS.md` klasik bölüm koruma kuralı uyarınca `G2` ve `G6` açık tasarım maddeleri karara bağlandı (kod/denge değişikliği yok):

| Kimlik | Karar | Gerekçe ve sınır |
|---|---|---|
| K32 | `G6` · `ch5_politik_yukselis` (`A>=18 && K>=18`) → **Seçenek A** (mevcut Ch5 ve EP kurallarını koru) | Klasik Ch5 sınıfları dokunulmaz (`GUI=41/42`, `CLI=40/42`). `CLI` eşitsizliği şeffaf biçimde açık/kayıtlı bırakılır. |
| K33 | `G6` · `ch5_yalniz_kurt` (`K<=8 && A<=8`) → **Seçenek A** (mevcut Ch5’i koru) | 20.928 yaprak yolda `min kurmayDestegi = 10`; bilinen V3 sınırlaması olarak kayıtlıdır, Ch5 koşuluna dokunulmaz. |
| K34 | `G2` · `balanced_visible >= %70` → **V7c dengesini koru** | `GQ` tohum `20290417`: Ch1 `%68,96`, Ch2 `%62,70`, Ch4 `%69,38` (`effPaths`: `1659 / 519 / 298`). M3 `%100` tek rotaya çöktüğü için geri dönülmez; yalnız dış oyuncu testi (`G4/G5`) geri bildirimi gelirse yeniden açılır. |
