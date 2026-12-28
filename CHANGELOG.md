# VATAN • Değişiklikler

## 7.0.0-M4 · Yerel Windows x64 denemesi · 28 Aralık 2026

Kaynak `9c1294a`, yapı `20261228T132002Z`. Bu iki adayın GitHub Release veya Drive yayını yapılmadı.

- Sinematik ekranda fare ve sayı tuşları aynı seçim özetini açıyor. Kararı onaylamadan önce gösterilen tahminî güven puanı kaldırıldı. Esc kararı göndermeden haritaya dönüyor. Uzun konuşmalar sayfalanıyor. Dört Ch1 sahnesi ve portrelerin ruh hâli etiketleri İngilizceye çevrildi.

- Amasya fermanında konuşanı ve açılabilen vadi resmini aynı karara bağladık. Haritadan son karar ve kayda geçen gösterge değişimleri açılabiliyor.
- 720p’de Türkçe ve İngilizce uzun seçimlerin yerleşimini düzelttik. Geçmişteki kararları, rota özetlerini ve kapanış metinlerini genişlettik. Ch3 ve Ch5 klasik metinlerine sunum katmanında İngilizce karşılık eklendi.
- 18 senaryo sonunun her biri kişisel sonucu kendi kimliğinden alıyor. Demoda gerçek tarihle karşılaştırma, belirleyici iki karar, geçmişe dönüş ve yeniden oynama aynı ekranda.
- GPU okuma kuyruğu dolduğunda çizim iş parçacığı aktarım için yer açılmasını bekliyor. Oyuncunun VSync seçimi yeniden başlatıldığında uygulanıyor.
- Kurulum arşivine gömülü Java, yapı kimliği ve bağımlılık lisanslarını ekledik. Demo yalnız Ch1 içerir ve ayrı kayıt dizini kullanır. Hak incelemesi süren ses kayıtları iki paketten de çıkarıldı.
- JDK 21 ile temiz arşivde TR ve EN ayrı ayrı 312 test geçti. Ticari profilde 307 test geçti. MP3 ve karıştırıcıya bağlı 5 test koşullu olarak atlandı.
- Windows paketleme betiği isteğe bağlı `-SigningThumbprint` ile iki iç başlatıcıyı ve dış EXE’yi imzalar ve doğrular. Sertifika yoksa istenen imzalı derleme durur. Bu aday imzasızdır. Dış dosya çalışabilirse iç başlatıcı hatasında dosya adını ve Windows kodunu gösterir.

### Dosya doğrulama

- `VATAN-v7.0.0-M4-CommercialClean-9c1294a-20261228T132002Z-Windows-x64.exe`
- `VATAN-v7.0.0-M4-Demo-9c1294a-20261228T132002Z-Windows-x64.exe`

- `CommercialClean` · SHA-256 `f114f78498a60bfb1ea5c68608acbb250ba0481b9ebee8d29430e7bb686da0d8`
- `Demo` · SHA-256 `6e51d1aa03edee5eb6bfcaa3a9c07c795476a7e63a0a96254e40e0557908d97f`

Her iki dosya da imzasız. Dağıtım kararı çıkarsa yetkili yayın sorumlusu önce içerik ve kullanım izinlerini doğrular. Onaylı sertifika ve zaman damgasıyla imzalanan son dosyaların imzası temiz Windows’ta doğrulanır. İmza dosya baytlarını değiştireceği için özetler yeniden üretilip ayrıca karşılaştırılır. [Denetim](final/raporlar/RC.md) ve [açık kararlar](final/SORULAR.md) bu hazırlıktan ayrı izlenir.
