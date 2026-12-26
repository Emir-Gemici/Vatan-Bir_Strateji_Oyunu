# VATAN • M1 kabul ölçütleri ve son envanteri

[GDD](GDD.md) · [Yol haritası](YOL_HARITASI.md) · [Program E4–E6](PROGRAM.md) · [M1 ölçümü](raporlar/M1.md)

Bu belge, denemeden önce hangi sonucu nasıl sayacağımızı sabitler. Yüzdeler ürün hedefidir. M1 bir satış veya kalite sertifikası vermez.

## 1. Hangi sonları sayıyoruz?

Ch1, Ch2 ve Ch4 için motorun son kimliği kullanılır. Ch3’te rota ve sonuç başlığı birlikte, Ch5’te aşağıdaki test kimlikleri kullanılır. Klasik bölümlerdeki sınıflar yalnız raporlama içindir. Dağılım hedefleri Ch1, Ch2 ve Ch4’e aittir. Ara son `NEUTRAL`, iyi son `GOOD`, kötü son `BAD` olarak kaydedilir. Bu sınıflar tarihî veya ahlaki hüküm taşımaz.

| Bölüm | İyi | Ara | Kötü | Toplam |
|---|---|---|---|---:|
| 1 | `altin_cag`, `islahat_sultani` | `yeniceri_ihtilali`, `akoyuk_sehzadesi` | `kanli_saltanat`, `sonmus_ocak` | 6 |
| 2 | `mesruti_sultan`, `ittihad_uzlasisi`, `ulu_hakan_denge` | `demir_yildiz_devri`, `tarihsel_hal` | `erken_cokus` | 6 |
| 3 | 6 başlık | 5 başlık | 6 başlık | 17 |
| 4 | `batida_zafer_koprusu`, `yetimlerin_safagi`, `sark_fatihi` | `kafkas_dengesi`, `yorulan_zafer` | `sarsilan_cephe` | 6 |
| 5 | `ch5_efsanevi_zafer`, `ch5_politik_yukselis` | `ch5_yalniz_kurt`, `ch5_tarihsel_gerceklik` | `ch5_askeri_hezimet`, `ch5_halk_isyani`, `ch5_terorun_yukselisi` | 7 |
| **Toplam** | **16** | **13** | **13** | **42** |

| Ch3 rotası | İyi | Ara | Kötü |
|---|---|---|---|
| Tarihsel | Doğu’nun Ebedî Kılıcı | Hüzünlü Destan | Unutulan Komutan |
| Turan | İkinci Mete Han Dönemi | Kanlı Taht | Kumdan Kale |
| Komünist | Kızıl Elma’dan Kızıl Yıldız’a | Demir Perde | Sibirya Sürgünü |
| Cumhuriyet | Muasır Medeniyetler Seviyesi | Bürokratik Cumhuriyet | Yarım Kalan Devrim |
| Şeriat | Nizam-ı Alem | Yalnız Kale | Taassup ve Çöküş |
| Parçalanma / Manda | Yaşasın Tam Bağımsız Türkiye! | — | Sevr’in Gölgesi |

**Sayım kuralı.** Erken bitiş turu bir olay niteliğidir. Aynı sonun farklı tur önekleri yeni son sayılmaz. Ch3’te 20 ham gösterim, 17 sonuç türü ve erken bitiş dalları ayrı raporlanır. Ch5’te örneklemde görülmemiş üç sonuç için doğrudan rota aranır. Efsanevi Zafer, Politik Yükseliş ve Yalnız Kurt, bir yol gösterilene kadar doğrulanmamıştır. Tam adlar ve kod konumları [yerel envanterde](kanit/M1/ending_inventory.md).

## 2. Bir karar ne zaman adil sayılır?

**Önce kimlik, sonra sıra.** Kayıt, sürümünü, oyun tohumunu, olay kimliğini ve seçilen kalıcı şık kimliğini taşır. Aynı kayıt, dil ve arayüz değişiminde aynı görünür sırayı ve aynı etkiyi verir. Kayıt başına sabit bir tam sıra üretip yalnız geçerli kimlikleri göster. Kilitli seçeneğin açılması diğerlerinin göreli sırasını bozmasın. Eski kayıtta yalnız sıra bilgisi varsa o sürümün doğrulanmış eşlemesini kullan. Emin olunmayan eşlemeyi tahmin etme. Kopyayı koru ve anlaşılır uyarı ver. CLI ve GUI aynı kayıt üzerinde karşılaştırılır.

**Dengeli oyuncu deneyi.** M0’daki `balanced_simple` oyuncunun göremediği ham etki değerlerini okuyordu. Önerilen `balanced_visible` aşağıdaki sıra ile yalnız görünür bilgi kullanır. Bu deney oyuncuya gösterilen işaretlerin işe yarayıp yaramadığını sınar. İnsan davranışı için dış oyuncu testi gerekir.

1. Karar öncesinde normal görünümde okunabilen gösterge aralığını ve yönünü al. Sağlık oranı, yüksek değeri yararlı bir gösterge için `(değer − alt) / (üst − alt)`, risk göstergesinde bunun tersidir. Değerleri 0–1 aralığında tut. Aralık ve yön ekranda yoksa değişkeni kullanma.
2. Şık üzerinde yazıyla görünen birincil yarar ile birincil riski al. İkisinin de hangi göstergeyle ilgili olduğu açık olmalı. Her birinin ağırlığı `1 − sağlık oranı`. Şık puanı `yarar ağırlığı − risk ağırlığı`. Görünmeyen taraf sıfır. Her iki taraf da bilinmiyorsa sonuç nötr puan alır, veri eksikliği ayrıca sayılır. Gizli etkiyi sıfır sanma.
3. Hesabı göstermek için alt sınırların sıfır olduğu varsayımsal bir örnekte hazine 6/30, iç huzursuzluk 4/20 olsun. İç huzursuzluğun düşük olması iyidir. Hazineyi toparlamaya yardım eden ve iç huzursuzluğu artırma riski taşıyan bir şıkkın puanı 0,80 − 0,20 = 0,60 olur.
4. En yüksek puanlı geçerli şıkkı seç. Eşitlikte, sıra ve oyun rastgeleliğinden bağımsız bir tohum dizisiyle eşit olasılık kullan. Tohum, şık kimliği ve puan bileşenleri kaydedilir. Gizli bayraklar, ham değişim miktarları, tarihî şık etiketi, gelecek olay, henüz gerçekleşmeyen sonuç ve final koşulları deneye giremez. Karar öncesi görünür yüzey ile test girdisi aynı olmalıdır.
5. İki farklı gizli duruma aynı ekranı verince aynı eşitlik tohumuyla aynı şık seçilmelidir. Görünür işaretler yoksa veya tüm kararlar tek bir yola sıkışıyorsa başarı **doğrulanmadı**. M2, bugünkü görünür veri kapsamını raporlar. M3’te işaretler geldikten sonra kabul koşusu yapılır.

**Örnekleme.** Ch1, Ch2 ve Ch4’ün her birinde rastgele ve dengeli politika ayrı ayrı en az 10.000 başlangıçla denenir. Ayarlama tohumları ile nihai doğrulama tohumları çakışmaz. Sonuçların paydası başlayan bütün oyunlardır. Her son kimliği, benzersiz seçim dizisi sayısı, en baskın yolun payı, işaretsiz karar oranı ve eşitlik sayısı raporlanır. Her zaman ilk, her zaman son ve tarihî seçenek ayrı kıyaslardır. Birden fazla tarihî seçenek açık olduğunda kararlı kimlik sırası kullanılır, hiçbiri yoksa tur ayrıca işaretlenir. Bir yolu yalnız (olay kimliği, seçilen şık kimliği) dizisiyle tanımla. Şık sırasını veya yalnız kayıt tohumunu değiştirmek yeni yol sayılmaz.

**Çeşitlilik önerisi.** Dengeli politikada bir yolun payı `p` ise etkili yol sayısı `1 / Σp²` olarak raporlanır. Aynı yolun 10.000 tekrarı 1, eşit sıklıkta yüz yol 100 verir. Kabul için bölüm başına en az 100 etkili yol öneriyorum. Böylece örneklemden geri koyarak seçilen iki koşunun aynı karar dizisini taşıma olasılığı en fazla %1 olur. Bu bir çeşitlilik kontrolüdür. İnsan davranışına ilişkin güven düzeyi vermez. Eşik sağlanmazsa başarı oranını yalnız gözlem olarak yaz. Çeşitlilik uğruna zayıf şıkları seçime ekleme.

**Geçiş.** Rastgele iyi ≤ %35, kötü ≥ %15. Bağımsız rastgele oranların %95 Wilson aralığı eşiği keserse önceden ayrılmış ikinci örneklemi dahil et ve birleşik sonucu raporla. Belirsizlik sürüyorsa geçti sayma. Dengeli iyi ≥ %70. Tüm politikalarda takılma, kararsız son ve hata sayısı sıfır. Her sonuç için mekanik olarak geçerli en az bir yol ve her koşul için sınır örnekleri gerekir. Değişikliklerden sonra aynı sınıflandırma kullanılır. Başarı sağlamak için sonlar yeniden etiketlenemez.

## 3. Gözlem ve kabul protokolü

**İnsan testi.** Osman’ın onayladığı aynı adayda, İngilizce oynayan ve projeyi tanımayan en az beş dış oyuncu. Oyuncu başladığı anda paydaya girer. Önce yardım verilmez. İlk on dakikanın sonunda “Ne yaptın, karşılığında neyi göze aldın?” sorulur. Gözlemci gerçek kararla eşleştirir. Oyuncuya bir son, yeniden deneme hedefi veya doğru cevap söylenmez. Süre sınırı olmadan bitiriş ve kendiliğinden ikinci başlangıç kaydedilir. İkinci başlangıçta önceki tercihi değiştirme niyeti sonradan sorulur. Beş kişide sırasıyla en az 4 açıklama, 4 bitiriş ve 2 bağımsız yeniden deneme gerekir. Yardımlı giriş, terk noktası ve süre anonim yazılır. Ajan turu bu sayılara katılmaz.

**Ekranlar.** Önce [M0 envanterini](kanit/M0/screen_inventory.json) aynı kayıtla üret. Açılabilen 28 ekran × iki dil × üç boyut × iki metin ölçeği = 336 temel hücre. 1280×720, 1920×1080 ve 2560×1600 çözünürlüklerini %100 ve %125 yazıyla ayrı dene. Kalan 17 etkileşim veya koşula ayrı kimlik ver. Fiziksel Windows ölçeğini uygulama içi metin ölçeğinden ayır. Her koşuda görünmesi gereken başlığı, dil ve pencereyi, metnin son satırını, odak sırasını ve düğmelere ulaşılabildiğini sınamak gerekir. Görüntü dosyasının oluşması tek başına geçiş sağlamaz.

**Ses ve kişi hakları.** İnceleme [yerel envanter](kanit/M1/audio_rights_inventory.md) üzerinden yapılır. Kanıt belgeleri yalnız Osman’da kalır. Proje kaydı onay durumu ve belge referansı içerir. Tablodaki öneriler kullanım izni değildir.

| Kaynak | Bugünkü kapsam | Dağıtımdan önce |
|---|---|---|
| Klasik insan sesleri | Ch3’te 256, Ch5’te 46 MP3. | Kaynak kişi, ticari kullanım ve dönüştürme hakları doğrulanır. Kaynağa müdahale yok. |
| Müzik ve efekt | 11 klasik dosya. Ayrıca çalışma anında üretilen ambiyans ve arayüz sesi var. | Kayıt hakları ve kaynak belgeleri ayrı. Prosedürel sesin duyulduğu canlı sınanır. |
| Yeni sentezlenmiş replikler | Ch1/2/4’te 65’er, toplam 195. Belgelerdeki 45 güncel değil. | `edge-tts` ile üretim yöntemi, sesin kullanım koşulları, ticari kapsam ve beyan kararı kaydedilir. |
| Ch5 gerçek kişi | Ad, portre veya benzerlik, ses, alternatif tarih kurgusu, mağaza ve tanıtım malzemesi. | Osman beş başlıkta ayrı karar verir. İzin eksikse ticari aday bekler. İsim, anlatı veya varlık otomatik değiştirilmez. |
| Yeni varlık ve kütüphaneler | OGG Vorbis ve `lwjgl-stb` yalnız deneme adayı. | Kaynak, açık lisans, sürüm, yerel kütüphane, bildirim, ticari kapsam ve gerekiyorsa yapay zekâ beyanı kayda girer. |

**Önerilen diyalog seviyesi.** Her onaylı ses dili için EBU R128 bütünleşik replik ölçümlerinin bölüm medyanı −17 LUFS, tolerans ±1 LU. Gerçek tepe düzeyi en fazla −1 dBTP. En yüksek ve en düşük bölüm medyanları arasındaki farkı da raporla. Klasik kaynaklar değişmez. Yalnız izinli dağıtım türevleri değerlendirilir. M0’daki −16,4 / −17,3 / −18,2 değerleri üç gruptur. Ch5 medyanı önerilen alt sınırın 0,2 LU altında. Ch1/2/4 her biri ayrı yeniden ölçülmeli. Ambiyansa aynı ses hedefi uygulanmaz. MP3 yokluğu, çalışan ve izinli konuşmayı kanıtlamaz.

## 4. Cihaz bütçesi

M0’ın ölçüm cihazları birer doğrulama hedefidir. Mağaza için asgari sistem gereksinimi henüz belirlenmedi. GPU kimliği her çalıştırmada gerçek çizim bağdaştırıcısıyla doğrulanır.

| Durum | Ölçüm | Kabul kararı |
|---|---|---|
| Tümleşik | Intel Graphics, 32.0.101.8860. Ch1 ULTRA 1080p ortalama 59,58 FPS, p95 38,7 ms, en düşük %1 değeri 24,34 FPS. | 60’a yuvarlama yok. Aynı kamera ve kaliteyle önce/sonra, sonra oyuncuya sunulan ayarda gerçek sunum süreleri. |
| Haricî | RTX 5080 Laptop, 621.47. Aynı Ch1 ölçümünde 144,29 FPS ve en düşük %1 değeri 112,3 FPS. | İkinci kontrol cihazı. Başka ayar veya farklı başlatıcı ile alınmış kareler ayrı raporlanır. |
| Her iki cihaz | Ch1 ve Ch5, 1920×1080, ısınma sonrası sabit ve hareketli kamerada ayrı ayrı 3 × 60 sn. Güç, sürücü, VSync, kare sınırı, yenileme ve yöntem kayıtlı. | Intel’de her koşuda ortalama en az 60 FPS. Ek tasarım hedefi p95 ≤25 ms ve en düşük %1 ≥30 FPS. Takılma adetleri ayrıca verilir. M0 tek başına kabul sağlamaz. |
| Açılış | Normal başlatmada süreç başlangıcından menünün ilk girdiyi işlemesine kadar süre. | Her cihazda beş koşunun her biri 8 sn altında. Soğuk açılış ve ilk çıkarma ayrıca ölçülür. Sabit 1,6 sn bekleme çıkarılarak geçiş verilmez. |
| 2 saatlik dayanıklılık | Isınmadan sonra aynı duruma beş dakikada bir geri dön. Menü, bölüm, harita, kayıt ve ses döngülerinde çökme, kilitlenme, kaynak artışı ve kapanmayan kaynakları izle. | Çökme ve kilitlenme sıfır. Karşılaştırılabilir koşullarda art arda üç dönüşte bandın üzerinde kalıcı artış varsa geçmez. Profil çıkar ve düzeltme sonrasında iki saati tekrarla. |

### Ana menüde ölçülen başlangıç

**M1-D2 • İki cihazda aynı ölçüm.** Ürün `f9daba3`, JAR özeti `983b13b0…`, Türkçe ana menü, 1920×1080, ayrı test profilleri ve `--clean-audio`. Çizim aygıtı her koşuda `GL_RENDERER` ile doğrulandı. En az 60 saniye ısınmanın ardından Java’nın ayırdığı yığın ve bellek toplama sayaçları beşer saniye aralıklı üç örnekte aynı kaldığında ölçüm başlatıldı. Yalnız oyunun kendi işlemi izlendi. Her iki cihazda 63 örnek alındı. İlk ve son zaman damgaları arası RTX’te 310,014 sn, Intel’de 310,013 sn. [Karşılaştırma](kanit/M1/d2/idle_d2_comparison.md) · [RTX verisi](kanit/M1/d2/idle_d2_rtx5080.csv) · [Intel verisi](kanit/M1/d2/idle_d2_intel.csv) · [Çapraz kontrol](kanit/M1/d2/verifier_m1d2.md)

| Kaynak | RTX 5080 Laptop, en düşük–en yüksek | Intel Graphics, en düşük–en yüksek |
|---|---:|---:|
| Süreç özel belleği, MiB | 1.622,051–1.646,852 | 1.528,754–1.533,277 |
| Fiziksel çalışma kümesi, MiB | 740,957–982,156 | 767,859–773,609 |
| Kullanılan Java yığını, MiB | 51,126–499,040 | 93,832 |
| Ayrılan Java yığını, MiB | 816 | 816 |
| GPU ayrılmış bellek, MiB | 213,582–213,590 | 0–0,258 |
| GPU paylaşılan bellek, MiB | 84,555–92,410 | 139,941–365,887 |
| İş parçacığı | 132–136 | 93–96 |
| Tanıtıcı | 1.368–1.384 | 1.014–1.022 |

**Ölçümün yorumu.** RTX’te süreç özel belleği 20. saniyede zirve yaptı. 60–310. saniyeler arasında 1.627,238–1.628,672 MiB aralığına döndü. Sonlara doğru genç nesil bellek toplandığında Java yığını kullanımı 499,040’tan 51,126 MiB’a geriledi. Fiziksel çalışma kümesi yaklaşık 982 MiB’da kaldı. Bu üç gösterge ayrı okunur. Tek geçişten sızıntı veya uzun süreli kararlılık sonucu çıkarılamaz.

**İlk ölçüm neden tekrarlandı?** [D1 kaydında](kanit/M1/idle_baseline_m1.md) 30 saniye ısınma sonrası cihaz başına 61 örnek vardı. Intel’de Java’nın ayırdığı yığın 10. ve 15. saniyeler arasında 96’dan 832 MiB’a çıktı. Kalan karşılaştırılabilir pencere 280 saniyeydi. Bu büyümeyi normal dalgalanma saymamak için D2’de ısınma ve yerleşme kontrolü uzatıldı. D1 ve D2, [aynı ürünün](raporlar/M1.md) ölçümleridir. Oynama kısayolundaki [ayrı RC2 paketini](raporlar/V6.md) doğrulamazlar.

**M7 ile karşılaştırma.** Yukarıdaki D2 aralıklarını sabit referans olarak tut. Adayın ısınmış ilk menü dönüşünü başlangıç kabul et. Aynı menüde, benzer JVM evresinde beş dakikada bir her kaynağın başlangıca göre artışını kendi aralık genişliğiyle karşılaştır. Örneğin süreç özel belleği için genişlik RTX’te 24,801 MiB, Intel’de 4,523 MiB. Ardışık üç dönüşte aşılan aralığı araştır ve test geçişini beklet. Sıfır genişlikte tek geçici artışı hata sayma. Eşiğin altında düzenli büyümeyi, özellikle Java’nın bellek toplamasından sonra yaşayan nesneleri, açık kalan ses kaynaklarını ve iş parçacıklarını ayrıca incele. Kullanılan sürüm veya ayarlar değiştiğinde yeni bir boşta kontrolü ekle ve eski ölçümü sakla.

**Sınırlar.** GPU değerleri Windows’un süreç sayaçlarından alındı. NVIDIA işlem sorgusu grafik sürecini göstermedi. Ses kapalıydı ve açık ses kaynakları dışarıdan sayılamadı. Bu iki ölçüm **DOĞRULANMADI**. M7’de ses açıkken ve gerçek oynanışta iki saatlik kontrol gereklidir.

## 5. Sabit kontrol listesi

G oynanışı, N anlatıyı, V görsel tasarım ve etkileşimi, A sesi, T teknik yeterliliği ve C ticari hazırlığı gösterir. Her satırda bütün koşullar sağlanınca ağırlığın tamamı kazanılır. Sonuç sütununda **G** geçti, **K** kaldı, **D** doğrulanmadı anlamındadır. Son sütun `f9daba3` başlangıcına ilişkindir. Taş sütunu ilk kabul veya tekrar ölçüm zamanıdır. M9 bütün maddeleri son adayda yeniden denetler.

Kanıt başlangıçta [M0 raporu](raporlar/M0.md), [M1 raporu](raporlar/M1.md) ve [madde bazlı yerel izlerdir](kanit/M1/scoring_rubrics_e6.md). Her yeni karar satır kimliğini, adayı, koşulu, bekleneni, gözleneni ve yerel kanıt yolunu taşır. Bir karşı örnek ilgili maddeyi düşürür. Kanıt yokluğu başarı veya başarısızlık sayılmaz.

| Kimlik | Ağırlık | Taş | Geçmek için gereken kanıt | M1 |
|---|---:|---|---|:---:|
| G1 | 15 | M3 | Ch1/2/4 ayrı ayrı rastgele iyi ≤ %35 ve kötü ≥ %15. Bölüm başına en az 10.000 başlangıç, hata ve takılma yok. | K |
| G2 | 15 | M3 | Üç bölümde ayrı ayrı görünür bilgiyle iyi ≥ %70. Yeterli yol çeşitliliği ve gizli bilgiye erişmeme deneyi. | D |
| G3 | 15 | M2–3 | Kalıcı şık kimliği, tohumlu sıra, dil değişimi ve eski kayıtla aynı sonuca ulaşma. | K |
| G4 | 15 | M9 | En az beş dış oyuncunun en az %80’i ilk on dakikada bir kararı ve bedelini açıklar. | D |
| G5 | 10 | M9 | Aynı grupta yardımsız bitiriş ≥ %80 ve kendiliğinden yeniden deneme ≥ %40. | D |
| G6 | 10 | M2–3 | 42 son türünün her birine baştan geçerli bir yol, dallarda sınır testleri ve erken bitişlerin ayrı dökümü. | D |
| G7 | 10 | M3–4 | Seçimden önce risk, sonra gerekçeli değişim. Gecikmeli sonuç doğru karara döner. | K |
| G8 | 10 | M2 | Ch3/5 davranışı korunur. Yayın profillerinde menü, kısayol, CLI ve gizli yollarla geliştirici aracına erişilemez. | K |
| N1 | 20 | M4 | İki yönde de onaylı istisnalar dışında yabancı arayüz, karar ve sonuç metni yok. | K |
| N2 | 15 | M2–4 | İşletim sistemi ile uygulama dili çapraz sınanır. GUI ve UTF-8 CLI aynı dili kullanır. | K |
| N3 | 15 | M4 | Beş bölümde olay, şık, sonuç ve tarih notu kimlikleri TR ve EN’de bire bir eşleşir. | D |
| N4 | 15 | M4 | Tarihî iddiaların kaynağı, kurgunun işareti, menü ve oyundaki tarih ile olay sayılarının tutarlılığı. | K |
| N5 | 10 | M4 | İsim, unvan, sayı ve tarih sözlüğü ile iki dilin yazım incelemesinde açık hata yok. | K |
| N6 | 10 | M4 | Son cümleleri gerçekleşen kararlara ve gösterge değerlerine uyuyor. Karşı örnekler de sınanmış. | K |
| N7 | 15 | M4–9 | Bağımsız TR ve EN editörleriyle tarihçi incelemesi, düzeltmelerin sonucu ve onay kaydı. | D |
| V1 | 20 | M5 | Aynı kayıt, kamera, boyut, kalite ve GPU’da yan yana görüntüyle onaylı sanat yönü. | D |
| V2 | 20 | M5 | Zorunlu altı dil ve çözünürlük birleşimindeki tüm yüzeylerde kesilme, örtüşme ve taşma sıfır. | K |
| V3 | 15 | M2–5 | Otomatik çekime girmeyen 17 durumun her birinde doğru ekrana ulaşma ve girdiye yanıt kanıtı. | D |
| V4 | 15 | M5 | Beş bölümde doğru harita odağı, okunur etiket, tutarlı alt panel, kıyı, gemi ve pist yerleşimi. | K |
| V5 | 10 | M5 | %100 ve %125 yazıyla sayfalama ve tüm bölüm akışı. Kayıp metin veya erişilemeyen düğme yok. | D |
| V6 | 10 | M5 | Klavye ve gamepad ayrı ayrı tek başına başlatma, okuma, seçim, kayıt, yükleme ve finali tamamlar. | D |
| V7 | 10 | M5 | Renkten bağımsız durum, görünür odak, geri dönüş ve okurken duraklayan sayaç. | D |
| A1 | 20 | M6 | Tam sürüm ve demodaki her gerekli konuşma ve müzik kimliği izinli ve çalınabilir dosyaya bağlı. | K |
| A2 | 20 | M6–8 | Her iki dağıtımın iç içe arşiv ve yerel bağımlılık taramasında MP3 ve LGPL sıfır. Onaylı çözücü çalışıyor. | D |
| A3 | 15 | M6 | Her dil ve bölümde diyalog medyanı −17 ±1 LUFS, gerçek tepe düzeyi en fazla −1 dBTP. | D |
| A4 | 15 | M6 | Canlı çıkışta konuşma ve müzik geçişi duyuluyor. Eksik replik, beklenmeyen sessizlik veya kırpılma yok. | D |
| A5 | 15 | M6 | Tekrar dinleme, susturma ve temiz ses kipinin göstergesi gerçek oynatma durumuyla aynı. | K |
| A6 | 15 | M6 | Üretilen ambiyans ve arayüz sesi gerçek çıkışta sınanmış ve envanterde yer alıyor. | D |
| T1 | 20 | M7 | İki GPU ve Ch1/5 için 1080p kare süreleri. Intel’de her ölçüm en az 60 FPS. | K |
| T2 | 15 | M7 | Her cihazda beş normal açılışın her birinde girişe yanıt 8 saniyenin altında. | D |
| T3 | 15 | M7 | İki saatte sıfır çökme ve kilitlenme. Kalıcı kaynak büyümesi yok. Tanılama kaydı kişisel veriden arındırılmış. | D |
| T4 | 15 | M2–9 | JDK 21 ile TR/EN, ticari profil, test, paket ve aynı sürümün CI sonucu yeşil. Her yeni kaynak ≤1.500 satır. | D |
| T5 | 10 | M2–7 | Eski kayıt kopyasını aç, kaydet, tekrar yükle. Özgün değişmemiş ve sonraki karar eşdeğer. | D |
| T6 | 10 | M2 | Kullanıcıyı etkileyen sessiz hatalar ele alınmış. JavaFX sorumlulukları eşdeğerlik testiyle ayrılmış. | K |
| T7 | 15 | M8 | Java kurulmayan temiz Windows x64’te standart kullanıcı çevrimdışı başlatır, seçer, kaydeder, yeniden açar. | D |
| C1 | 25 | M6–8 | Dağıtılan bütün varlıkların kaynağı, hakları ve kullanım kapsamı belgeli. Belirsiz varlık yok. | K |
| C2 | 15 | M1–8 | Ch5 gerçek kişi için beş kullanım alanında Osman’ın kayıtlı kararı ve gerekli inceleme. | D |
| C3 | 15 | M8 | Demo yalnız Ch1 içeriği taşır. Tam oyunla dosya, arşiv ve kayıt yalıtımı sınanmış. | D |
| C4 | 15 | M8 | Üçüncü taraf bildirimleri, sürüm ve lisans dökümü, güncel varlık sayıları ve yapay zekâ beyanı. | K |
| C5 | 15 | M8 | İmza planı ve aday SHA-256 değerleri güncel README, HANDOFF ve CHANGELOG ile eşleşiyor. | K |
| C6 | 15 | M8–9 | Mağaza metni, oyundan alınmış görüntüler, fragman senaryosu, on tam oynama ve ayrı yayın kararı. | D |

**M1 başlangıç sonucu.** 41 birleşik kabul maddesinin 18’inde en az bir karşı örnek var. 23 madde için kanıt eksik. Tamamı kanıtlanmış birleşik madde yok. Yerel 208 testin geçmesi değerli bir alt sonuç. T4 maddesi için aynı sürümün CI kaydı bulunmadığından sonuç D. Bu sayım oyun için sıfır puan anlamına gelmez.

Her alan 100 ağırlık taşır. Eksik kanıt varken puan yayımlanmaz. Geçen maddelerin ağırlıkları toplanır ve [E6](PROGRAM.md) tavanı uygulanır. Dış oyuncu yoksa oynanış 60, dış editör yoksa anlatı 75, aynı koşullarda görsel kıyas yoksa görsel 85, temiz Windows kanıtı yoksa teknik 85 ile sınırlı. İzni belirsiz varlık dağıtılıyorsa ticari hazırlık en fazla 40 ve yayın kapalı. Sesin olumlu oynatma koşulu ayrıca zorunlu. Alanlar ortalanmaz, puan bir yayın engelini kaldırmaz.
