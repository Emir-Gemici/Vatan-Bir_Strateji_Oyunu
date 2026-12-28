# VATAN • Değişiklikler

**Yerel Windows adayları** · `e2ea32a` · `20261228T203631Z`

Ana tema 84 saniye sürüyor. Oyunun ürettiği 63 parça arasında 42 puan raporu, üç erken bitiş ve Ch3’ün 60. turundaki iki karar için ayrı müzikler var. `Full` sürümünde 304 klasik sahne, 195 senaryo olayı ve 47 kapanış için 546 Türkçe konuşma kaydı bulunuyor. Ch3 ve Ch5’te 302 kayıt TTS ile yeniden okundu. Ch3’ün 56. ve 65. turlarındaki eksik iki kayıt tamamlandı. On bir eski müzik ve efekt kaydının hiçbiri pakette yok. `CommercialClean` ve `Demo` müzik içerir, MP3 içermez.

- `CommercialClean` · SHA-256 `05402d9a4ba0bc4e052dad01dad4da04aaa867390a15505c36ac483b2e4b2039`
- `Demo` · SHA-256 `5135b31dd9cd5c624a9baf9294f2691f1ecfc6427b213d23eae7b9d28d0406c9`
- `Full` · SHA-256 `c6be148ece99aa51e2b55df211ea6e9f54459d581c526672764fc538aaf2ca4c`

Java gömülü, başlatıcılar imzasız. NVIDIA OpenGL sürücüsü temiz paketin dayanıklılık denemesinde çöktü. [Kanıt ve açık konular](YAPILACAKLAR.md). Mevcut ön sürüm bağlantıları daha önceki dosyalara aittir.

## 7.0.0-M4 · Yerel Windows x64 denemesi · 28 Aralık 2026

Kaynak `9c1294a` (`CommercialClean` / `Demo`, yapı `20261228T132002Z`) ve `c64c902` (`Full`, yapı `20261228T144410Z` — `Canakkale` sözlük düzeltmesi dahil; Drive ve Release dosya adı `VATAN-v7.0.0-M4-Full-c81889c-20261228T140807Z-Windows-x64.exe` olarak yerinde güncellendi, iç `BUILD.json` gerçek `c64c902` kaydını taşır). Üç paket de Google Drive arşivinde ve GitHub Releases `v7.0.0-M4` ön-sürümündedir.

- [GitHub Releases (`v7.0.0-M4` ön-sürüm)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v7.0.0-M4) · [Google Drive Arşivi](https://drive.google.com/drive/folders/1yPTsyQvVgUtgkVHdCqD-K2_JYv02He7o) · [Toplu SHA-256](https://drive.google.com/file/d/1yDAfBysuFOjsITApxa_lHFSvKMvilOL9/view?usp=sharing)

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

- `CommercialClean` (`64,40 MiB`, `MP3=0`, `LGPL=0`, imzasız) · SHA-256 `f114f78498a60bfb1ea5c68608acbb250ba0481b9ebee8d29430e7bb686da0d8` · [Google Drive (EXE)](https://drive.google.com/file/d/1q3uj2WX8oarbC04T2W68rjDiW3xDrcqq/view?usp=sharing)
- `Demo` (`55,08 MiB`, `MP3=0`, `LGPL=0`, imzasız) · SHA-256 `6e51d1aa03edee5eb6bfcaa3a9c07c795476a7e63a0a96254e40e0557908d97f` · [Google Drive (EXE)](https://drive.google.com/file/d/1JBhWndhd1pWXiN4ZkDkRd6ss6jWgKxYw/view?usp=sharing)
- `Full` (`c64c902` · `20261228T144410Z`, `184,82 MiB`, `312/312` test, `243` çıkarılan dosya, `508` MP3, `187` LGPL sınıf girdisi, imzasız) · SHA-256 `03dbb90c47cc0806aee0d33d2e55a1a586746ee22b1b059f7152edbee7c59762` · [Google Drive (EXE)](https://drive.google.com/file/d/1DtEg9T7N8lzbi53za2Utu6IUkVbW3IMx/view?usp=sharing) (dosya adı korundu; önceki `c81889c` özeti `6b5ad39eb5e713b78fdd3820664c52f653a9233e17c34e76309a64281d6ba999` yerine güncellendi; dosya bazlı ses yeniden dağıtım doğrulaması yapılmadı.)

`Canakkale` İngilizce sözlük düzeltmesi (`en_overlays.json` + `ClassicTerminal.java` + regresyon testi) `c64c902` ile `main` dalına ve yeniden üretilen `Full` EXE'ye eklendi; `CommercialClean`/`Demo` paketleri `9c1294a` sürümünde kaldı.

Üç dosya da imzasız. Dağıtım kararı çıkarsa yetkili yayın sorumlusu önce içerik ve kullanım izinlerini doğrular. Onaylı sertifika ve zaman damgasıyla imzalanan son dosyaların imzası temiz Windows’ta doğrulanır. İmza dosya baytlarını değiştireceği için özetler yeniden üretilip ayrıca karşılaştırılır. [Denetim](final/raporlar/RC.md) ve [açık kararlar](final/SORULAR.md) bu hazırlıktan ayrı izlenir.
