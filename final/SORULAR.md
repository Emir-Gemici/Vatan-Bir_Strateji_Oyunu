# VATAN • Osman’ın kararları

M1 tasarım oturumu için “devam” yeterli. Bu yanıt uygulama, lisans, ücret veya yayın izni vermez.

### Klasik bölümlerde hangi sürüm referans alınmalı?

[M0 incelemesi](kanit/M0/ch3_ch5_diff_classification.md) `a78f65c` ile `f9daba3` arasında 13 dosyada önceki değişiklikler buldu. Bunlar arasında Ch3 tur 2 kuralı, Ch3 son hesaplaması ve Ch5 tur 17 de var. M0 bunları değiştirmedi.

Önerim, **mevcut davranışı dondurmak** ve M2’de karşılaştırma için `f9daba3` kaydını kullanmak. Eski sürümle tam eşdeğerlik istenirse hangi referansın kullanılacağını Osman seçer. Bir farkın saptanması eski sürüme dönme veya hikâyeyi değiştirme yetkisi vermez. Karar beklerken bu dosyalara dokunulmaz.

## M1’de karara hazırlanacaklar

| Konu | Hazırlanacak seçenek ve kanıt | Ne zaman onay gerekir? |
|---|---|---|
| GDD ve yol haritası | İlk on dakika, kararın bedeli, sanat yönü, korunacak ve sadeleşecek sistemler, cihaz hedefi, son sınıfları, dengeli politika ve insan testi. | M2’den önce GDD’nin açık onayı gerekir. Herhangi bir içeriğin kaldırılması ayrıca sorulur. |
| Ses ve müzik | Klasik kayıtlar, yeni TTS kayıtları ve müzikler ayrı listelenir. Her varlığın sahibi, ticari kullanım ve dönüştürme kapsamı ile yazılı izin durumu gösterilir. | Belirsiz varlığın kullanımı, değiştirilmesi, çıkarılması, yeni kayıt veya harcama öncesinde. Belgeler Git’e veya köprüye gönderilmez. |
| Ch5 ve gerçek kişi | İsim, görüntü, ses, kurgu ve tanıtım kullanımı incelenecek. Osman’ın değerlendirmesi ve gerekiyorsa uzman görüşü beklenecek. | İçerik kararı veya yayından önce. Varsayılan, mevcut içeriği korumak. |
| Ch3/5 eşdeğerliği | Eski farklar, İngilizce sunum ve olası rota hataları ayrı değerlendirilir. Aynı kararı ve etkiyi koruyan sunum önerileri hazırlanır. | Hikâye, şık, stat, rota veya insan sesi değişmeden önce. |
| İnsan doğrulaması | En az beş dış oyuncu, bağımsız tarihçi ve dil editörü için görev ve anonim ölçüm formu hazırlanır. | Kişilere erişim, davet, veri toplama veya bütçe öncesinde. |
| Dağıtım | Tam sürüm, demo, sürüm kimliği, SHA-256, bilinen kusurlar, mağaza hesabı, imza ve bildirimler birlikte sunulur. | Push, etiket, ücretli işlem, Release, Steam, itch.io ve Drive için ilgili işlemden önce ayrı karar. |

Açık kalan bir izin, o karara bağlı eylemleri bekletir. Diğer ölçüm ve tasarım işleri kendi aşamalarında sürdürülebilir.
