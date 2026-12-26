# VATAN • Uygulama yol haritası

**M1 önerisi · Beklenen karar** — [GDD](GDD.md) onayı ve M2 başlangıcı. [Sorular](SORULAR.md) · [41 kabul maddesi](KABUL.md) · [Çalışma kuralları](PROGRAM.md) · [Durum](DURUM.md)

İlk hedef, kayıttan dönen oyuncunun aynı seçimi yaptığında aynı sonucu almasını sağlamak. Bu güvence olmadan seçenekleri karıştırmak eski bir kaydın anlamını değiştirebilir. Denge bundan sonra ayarlanır. Metinler kararlara, sesler onaylı metinlere, görsel ve teknik ölçümler aynı oyun durumuna bağlanır.

**Sorumluluk.** Aşağıdaki işlerin planı AGY Neon’a, uygulaması AGY Helium’a aittir. İlgili uzmanlar [E3](PROGRAM.md) kapsamında AGY ile çalışır. İşi yapmamış bir doğrulayıcı en riskli iddiayı çürütmeyi dener. Başka bir yeni ajan kod ve rapor görmeden oyuncu turu yapar. Codex kapsamı belirler, kanıtı denetler ve kararı kaydeder. Osman’ın gerekli olduğu işler sonda listelenir.

## M2 • Değişiklikten önce aynı kararı yeniden üret

**Ön koşul** — Osman’ın açık GDD onayı ve başlama talimatı. Ürün karşılaştırması `f9daba3` ile başlar. Korunan içerik ve kayıtların özgünleri sabit kalır.

1. Ayrı bir test profilinde Ch1’in 44. turunda karar öncesi kayıt oluştur. Görünen sıralama, dil, koşullar, seçilen şık, ertelenen etki ve sonuç kimliğini kaydet. Yeniden aç, dili değiştir, aynı seçime 47. turda geri dön. Eski sürüm kayıtlarının anonim kopyalarında ekrandaki eski sıra ile şık kimliği arasındaki eşlemeyi doğrula. Tohumu, aracı, kayıt biçimini ve özeti sakla.
2. Gerçek motorla son kimliklerini, görünür karar bilgisini ve benzersiz yolları ölç. Ch3’ün erken bitişleri ile Ch5’in rastgele turda görülmeyen üç sonucunu ayrıca ara. Ch2’de meclis, Kıbrıs, Mürzsteg ve af kararları için doğru ve yanlış hatırlama örneklerini ayrı kaydet. Yapay olarak son koşulu kuran birim testi baştan oynanmış bir yolun kanıtı sayılmaz.
3. Açılan ekranın doğru ekran olduğunu ve son satırının göründüğünü denetle. TR/EN ile işletim sistemi dilini çaprazla. Yayın profilinde komut, kısayol ve menü girişlerini sına. Eski kusurları örnekleriyle kaydet. Bir düzeltmenin ardından örneği zorunlu regresyon testine al.
4. Önce kayıt, pencere kapanışı ve görev iptali testlerini çalıştır. Sonra `VatanFxApplication` içinden ilk küçük sorumluluğu ayır. Aday olarak tek pencerenin açılış, odak ve geri dönüşü yeterli. Her adımda iki dilde önceki davranış, kaynak kapanışı, boş hata yakalama ve CI raporu kontrol edilir. Fark çıkarsa başka sorumluluğa geçilmez.

**Çıkış kanıtı** — Yüklenebilir örnek kayıtlar, olay ve şık izleri, gerçek ekran kimlikleri, dil hatası listesi, ayrım öncesi/sonrası karşılaştırma, TR/EN ve ticari profil testleri. Otomatik derleme çalışmadıysa eksik işaretle, CI çalıştırmak için onaysız push yapma. G3, G6, G8, N2, V3, T4–T6.

## M3 • Karar ve bedel

**Ön koşul** — M2 sıra, kayıt ve motor testleri. Önce Ch1/2/4’te kararlı kimlik ve kayıt tohumuyla sıralamayı uygula. Ardından Ch1’de mektup kararıyla risk → sonuç → geçmiş bağını dene. Göstergeler görünmeden dengeli oyuncu yüzdesi kabul edilmez.

- Ch2’de [dört karar zincirini](GDD.md) M2’deki karşı örneklerle düzelt. Af ve sertlik seçeneklerinin etkilerini ayrıştırmadan sayısal dengeyi değiştirme. Aynı görünen sonuca götüren kararların ilerideki bedelini incele.
- Her ayarlamada tek etki grubunu değiştir. Önceki koşuyu aynı tohumlarda, kabulü ayrılmış tohumlarda yap. Ch1 ve Ch4’ün dağılımı da ayrı görülmeli. Korunan bölümlere sayısal hedef uygulama.
- İlk on dakikada oyuncunun karardan önce nerede duraksadığını gözle. Okuma hızını ve isteğe bağlı yardımı koru. İlk olayda ve finalde oyuncudan beklenen açıklamaları karşılaştır.

**Çıkış kanıtı** — [Politika ve son tablosu](KABUL.md), her sonuç için geçerli yol, eski kayıt karşılaştırması, şık sırası, bedel ve yankı görüntüleri. Erişilemeyen korumalı yol bulunursa kanıtla Osman’a götür. G1–G3, G6–G8. G4–G5 dış aday testini bekler.

## M4 • Anlatı ve yerelleştirme

**Ön koşul** — M3 karar kimlikleri ve sonuç mantığı. Bölüm sayısı, dönem ve yer adını menüden finale tek kaynağa bağla. Beş bölümde olay, seçim, geçmiş, akış şeması, altyazı ve sonuç eşleşmelerini çıkar. Her tarihî iddiaya kaynak, alternatif gelişmeye işaret ekle. Çeviri istisnasına gerekçe ve yüzey kimliği ver. Ham rota kodlarını, karışık dili ve yanlış kararı anan cümleleri örneklerle sına.

**Çıkış kanıtı** — Ters dil denemeleri, eşleşmeyen kimlik sayısı, iki dilde örnekli terim listesi, kaynak dökümü ve editör ile tarihçi değerlendirmesi. Ch3/5’te kontrol öncelikle sunum katmanında. İçerik gerektiren düzeltme onay bekler. G7, N1–N7.

## M5 • Bir sahneyle sanat yönünü seç

**Ön koşul** — M4 metin boyu ve M2 ölçüm düzeneği. Ch1 açılışını [GDD’deki A ve B seçenekleriyle](GDD.md) gerçekleştir. Aynı kayıt, kamera, ayar, dil, çözünürlük ve GPU’yu koru. Yeni oyuncu konuşanı, talebi, odağı ve riski bulabiliyor mu? 720p’de en uzun şık okunuyor mu? Intel’de 1080p maliyeti ne oldu? Bir ölçüt düşerse sahneyi düzeltip aynı deneyi yinele. Başarılı olursa Ch3 kıyısı ve Ch5 yamaçlarıyla sürdür.

**Çıkış kanıtı** — Yan yana karşılaştırma ve kare zamanları, 336 temel deneme ile kalan 17 durum, tüm ekranlarda odak, fiziksel ölçek, klavye ve gamepad kayıtları. V1–V7, T1 için ön ölçüm.

## M6 • Duyulabilir ve izinli ses

**Ön koşul** — M4 onaylı metinler, belgeli kullanım hakkı ve bağımlılık incelemesi. Tek bir izinli örnekte kodlama, oynatma ve ölçümü doğrula. Sonra izin kapsamındaki dosyalara uygula. Özgün insan kayıtları korunur. Hak bekleyen içeriği değiştirme, çıkarma, dönüştürme veya dağıtma. Bağımsız oynatıcı testleri izinli örnekle sürebilir.

**Çıkış kanıtı** — Bölüm ve dil bazında seviye ölçümleri, ses kimliği ve dosya eşlemeleri, konuşma sırasında müziğin alçalması, tekrar, durdurma, prosedürel çıkış ve iç içe paket taraması. Dosyasız bir pakette olumsuz tarama tek başına yeterli olmaz. A1–A6, C1, C4.

## M7 • Performans ve dayanıklılık

**Ön koşul** — M5 görsel sahneleri, M6 ses döngüsü ve M1 cihaz ölçümü. Aynı ayarda önce darboğazı ölç, bir etkeni değiştir ve tekrar ölç. Ch1 ve Ch5 için iki GPU’da 1080p, normal başlatmada ilk girdinin işlenmesi ve iki saat boyunca aynı menüye dönüşleri izle. Birikme varsa kaynağı bul, etkilenen döngüyü ve tam süreyi yeniden dene. Eski kayıtları ve kişisel veri içermeyen çökme günlüğünü doğrula.

**Çıkış kanıtı** — [Cihaz bütçesi](KABUL.md) ile aynı birimlerde zaman serisi, kare süresi, soğuk ve normal başlatma, bellek ve açık kaynak sayıları. Eksik cihaz veya ses kanıtı ilgili maddeyi açık tutar. T1–T5.

## M8 • Yerel yayın adayları

**Ön koşul** — İçerik hakları ve M7 sonuçları. Tam sürüm ve yalnız Ch1 demosunu ayrı kur. Gömülü çalışma ortamı, çevrimdışı kurulum, temiz Windows x64, standart kullanıcıyla ilk seçim, kayıt ve tekrar yükleme sınanır. Her iki kurulum sıralaması ve demo kaydının tam sürüme kopyası denenir. Son arşivde geliştirici erişimi, dil, ses, üçüncü taraf lisansları ve demo dışı içeriği tekrar denetle.

**Sürüm kontrolü.** [v6.0 bulgularından](raporlar/V6.md) hareketle üç örneği sına. Aynı paket iki kez açıldığında ikinci bir kurulum dizini oluşmamalı. Profil veya içerik değiştiğinde farklı ikili dosyalar ayırt edilmeli, eski kurulum bozulmamalı. Eski bir doğrulama listesi farklı içerikle eşleştirilirse aday reddedilmeli. Aktif dizin, sürüm metni ve tek oynama kısayolu aynı paketi göstermeli.

**Çıkış kanıtı** — Paket özetlerine bağlı kurulum kaydı, bildirimler, imza planı, gerçek görüntüler, mağaza metni, fragman senaryosu ve tutarlı README, HANDOFF, CHANGELOG. Adaylar yerelde kalır. T7, C1–C6, G8, A1–A2.

## M9 • Aynı aday üzerinde son karar

**Ön koşul** — M8 aday kimlikleri. Yeni ajanlar beş bölümün her birini TR ve EN’de baştan sona oynar. En az on tam oynama ve ayrıca Ch1 demo kontrolü. Osman’ın onayladığı insan testi aynı adayda ayrıca yürütülür. Her kusur sürüm, dil, karar kimliği ve tekrar adımlarına bağlanır. Paket değiştiğinde yeni özet al, etkilenen kontrolleri yinele ve hangi kanıtın hangi sürüme ait olduğunu göster.

**Çıkış kanıtı** — Son aday SHA-256 değerleri, E4 ile 41 maddeyi eşleyen karar tablosu, dış oyuncu ve editör kanıtı, çözülemeyen kusurlar ve yayın önerisi. Her eksiği ve etkisini kayda geçir. Push, etiket ve dağıtım için ayrı Osman kararı şart.

## Bir kontrol başarısız olursa

Aşağıdaki dönüşler yalnız ilgili çalışmayla sınırlıdır. Başkasının değişikliği geri alınmaz. Dosya silme, kayıt üzerine yazma ve Git geçmişini yeniden düzenleme yoktur.

| Taş | Güvenli dönüş |
|---|---|
| M2 | Davranış farkı veren ayrımı durdur. Son eşdeğer örnekle değişikliği daralt. Eski kayıtların kopyasıyla doğrula. |
| M3 | Son değiştirilen etki grubunu ayrı ölç. Sabit kimlik sırasıyla eski ve yeni sonucu karşılaştır. Sınırı tutturmak için son etiketini değiştirme. |
| M4 | Uyuşmayan çeviriyi olay kimliğine bağla. Son denetlenmiş metni referans al. Kaynak veya klasik içerik kararı gerektiren kısmı beklet. |
| M5 | Tek sahne denemesi başarısızsa A görüntüsünü koru. B’yi diğer bölümlere taşıma. |
| M6 | Başarısız türevi dağıtıma alma. İzinli özgün örnekle tekrarla. İzin belirsizse dağıtımı durdur. |
| M7 | Sorun yaratan iyileştirmeyi ayır. Önceki ayar ve aynı sahneyle ölçümü tekrarla. |
| M8 | Kusurlu paketi aday olarak işaretleme. Son sağlam yerel paketi sakla, düzeltme sonrası yeni bir özetle temiz kurulumu yinele. |
| M9 | Yayın önerisini beklet. Kusuru ilgili taşın ölçütüyle yeniden aç. Yeni adayda etkilenen kanıtları yenile. |

## Dış bağımlılıklar

| En geç ihtiyaç | Sorumlu | Hazırlanacak veri | Eksik kalırsa |
|---|---|---|---|
| M2 öncesi | Osman | GDD kararı ve M2 başlangıcı | Uygulama başlamaz. |
| M4 ve M9 | Osman | TR ve EN editörleri ile tarihçi incelemesi | İç denetim sürer, dış kabul bekler. |
| M5 ve M7 | AGY, fiziksel erişim gerekirse Osman | İki GPU, gerçek gamepad, ekran ölçeği ve ses çıkışı | Eksik cihaz sonucu doğrulanmaz. |
| M6 ve M8 | Osman | İzin belgelerine referans ve Ch5’te beş kullanım kararı | Bağlı içerik bekler. Ticari aday onaylanmaz. |
| M8 | AGY ve Osman | Java’sız temiz Windows, hesap ve imza kararı | Kurulum kanıtı ve ilgili dağıtım bekler. |
| M9 | Osman | Beş veya daha fazla dış oyuncu ile anonim gözlem, yayın kararı | Oynanış tavanı geçerli kalır. Dağıtım yapılmaz. |

Her taşın raporu en çok 60 satır, durum özeti en çok 30 satır. Kanıtlar yalnız yerel `final/kanit/` altında. Bir taşın sonunda sonraki taş, Osman’ın yeni oturumdaki talimatını bekler.
