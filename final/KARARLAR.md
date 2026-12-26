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
- **Açık işler.** M1’de hak ve referans kararlarını hazırla. M2’de erişilemeyen yüzeylerin testi, görünür bilgiye dayalı politika, tekrarlanabilir profil ve Ch5 örnek rotaları. M5’te klavye, gamepad ve fiziksel ölçek. M6’da duyulabilir ses. M7’de açılış, Intel GPU belleği, Ch5 1080p ve iki saatlik çalışma. M8’de temiz Windows ve imza. M9’da onaylı adayın dış doğrulaması.
