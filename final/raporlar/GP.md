# GP • Kare süreleri ve kaynak kullanımı

**DÜZELT · 28 Aralık 2026** · İlk görüntü `8e96d0c`, VSync açık ölçüm ve dayanıklılık `b996fd3`. Yeni sinematik `14a5e03` için ek ölçüm ayrı. Sürüm 7.0.0-M4, Türkçe. [Tüm ölçümler](../kanit/GP/results-b996fd3.html) · [Tekrarlar](../kanit/GP/trials-b996fd3.csv) · [Hesap](../kanit/GP/compare_b99.py).

## Aynı profil ve cihazı hedefleyen karşılaştırma

- Windows, prizde, Performance, ana ekran 2560×1600 240 Hz. Intel Graphics 32.0.101.8860 için VATAN-PowerSave.exe, RTX 5080 Laptop 621.47 için VATAN.exe. [Ölçüm dizininde](../kanit/GP/bench/) her grup için `.args.txt` başlatıcı, özetler ve tam komutu, `.temp.txt` RTX sıcaklığını içerir. Önce ve sonra altışar güç ve ekran kaydı. Sürücü ve güç ayarları değişmedi.
- O ve b996fd3 için 30’ar deneme. Her senaryoda 15 sn ısınma, 3 × 60 sn ve ortanca. Gerçek çizici her tekrarın talebiyle eşleşti. HIGH 1920×1080, CINEMATIC ve ULTRA 2560×1600. Ölçek 1,0. Sırasıyla MSAA 2/4/4, gölge 2048/4096/2048, HDR kapalı. ULTRA sınırsız, diğerleri 60. Başlatıcıya `-Dprism.vsync=true` verildi. Testin kendi GL ayarındaki VSync alanı kapalıdır.
- O kaydında JavaFX eşleme bayrağı, gölge, iç ölçek ve kamera yolunun tüm değerleri eksik. **DOĞRULANMADI** · Bire bir koşul eşitliği. İlk dört sayı aynı eski sayaçla çizim FPS ve son 360 aralığın p95 değerleri. O’da JavaFX aktarım sayacı yok. Son beş sayı b996fd3’ün tam süreli ölçümü. GL çizilen kare, FX JavaFX piksel tamponu güncellemesidir. Ekrandaki son fiziksel kare ayrıca ölçülmedi.
- Kare süreleri ms. FX alt %1 en yavaş yüzde birlik aralığın ortalama süresinden. p99, 50 ms üstü takılmalar, çizim çağrısı, üçgen, Java belleği, CPU ve GPU süreleri CSV’de. Termal kesme 88 °C. En yüksek dış RTX örneği 87,34 °C, ULTRA’da. Intel sıcaklığı bu sayaçta yok.

| Profil · bölüm | O | Yeni | O p95 | Yeni p95 | GL | GL p95 | FX | FX p95 | FX alt %1 |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| Intel HIGH · 1 sabit | 60,00 | 56,19 | 33,32 | 27,06 | 56,15 | 25,86 | 42,76 | 33,65 | 22,39 |
| Intel HIGH · 1 hareketli | 60,00 | 56,26 | 31,10 | 30,59 | 56,24 | 26,51 | 42,88 | 33,61 | 18,74 |
| Intel HIGH · 5 sabit | 56,71 | 56,44 | 34,27 | 30,22 | 56,42 | 26,51 | 43,37 | 33,39 | 22,15 |
| Intel HIGH · 5 hareketli | 59,04 | 54,97 | 32,35 | 22,63 | 54,94 | 28,36 | 42,51 | 33,38 | 18,50 |
| RTX CINEMATIC · 1 sabit | 60,01 | 60,02 | 17,31 | 16,91 | 60,00 | 16,92 | 43,10 | 34,34 | 28,33 |
| RTX HIGH · 1 sabit | 60,02 | 60,02 | 16,99 | 16,87 | 60,01 | 16,89 | 46,49 | 32,82 | 29,80 |
| RTX HIGH · 1 hareketli | 60,02 | 60,02 | 16,91 | 16,90 | 59,99 | 16,90 | 45,06 | 32,84 | 29,98 |
| RTX HIGH · 5 sabit | 60,02 | 60,02 | 16,93 | 16,92 | 60,01 | 16,90 | 48,09 | 32,60 | 30,10 |
| RTX HIGH · 5 hareketli | 60,02 | 60,02 | 16,90 | 16,89 | 59,99 | 16,89 | 48,60 | 32,45 | 30,09 |
| RTX ULTRA · 1 sabit | 547,72 | 453,61 | 11,51 | 2,73 | 453,60 | 2,73 | 117,62 | 33,40 | 27,70 |

- **KALDI** · Intel 12 koşuda 60 FPS altında. RTX CINEMATIC’te motor 60’a ulaştı ancak FX 43,10. ULTRA’nın eski sayaçtaki ortanca farkı −%17,18. %10 sınırı için geçiş yok. `1b5e7d8` ile tüm okuma tamponları doluyken yeni çizimden önce yer açılması bekleniyor. [Uygulama](../../src/main/java/com/vatan/graphics/LwjglOffscreenRenderer.java). Daha çok GL karesi tek başına akıcılık kanıtı sayılmadı.
- VSync kapalı b996fd3 tek deneme, Ch1 HIGH sabit. Intel FX 60,0123 ve RTX FX 60,0053. Ayar değiştirilirse oyun içinde yeniden başlatmak gerekiyor. Kullanıcı profiline dokunulmadı.

## Ek deney • 14a5e03

[27 tekrar](../kanit/GP/results-14a5e03.html) · [Ham veriler](../kanit/GP/trials-14a5e03.csv). 15 sn ısınma ve koşul başına üç ayrı 60 sn. Aynı cihazlar ve başlatıcı türlerinde `-Dprism.vsync=false`, 60 sınırı ve 1,0 ölçek. Altı güç örneği prizde, Performance ve 240 Hz. Grafik motoru değişmedi. İki kaynak arasındaki dört dosya sinematik arayüz, İngilizce metinler ve testlere ait. VSync etkisini tek başına ayıran karşılaştırma önceki kaynakta tek tekrarla sınırlı.

| Profil · bölüm | GL | GL p95 | FX | FX p95 | FX alt %1 | En düşük FX tekrarı |
|---|---:|---:|---:|---:|---:|---:|
| Intel HIGH · 1 sabit | 59,9946 | 16,9122 | 59,9946 | 16,9425 | 57,5981 | 59,9941 |
| Intel HIGH · 1 hareketli | 59,9950 | 16,8600 | 59,9923 | 16,9064 | 57,3422 | 59,9760 |
| Intel HIGH · 5 sabit | 59,9945 | 16,8668 | 59,9945 | 16,9401 | 57,7585 | 59,9913 |
| Intel HIGH · 5 hareketli | 59,9945 | 16,8486 | 59,9947 | 16,8962 | 58,1920 | 59,9923 |
| RTX CINEMATIC · 1 sabit | 59,9938 | 16,9201 | 60,0078 | 17,1128 | 55,1780 | 59,9938 |
| RTX HIGH · 1 sabit | 60,0105 | 16,8803 | 60,0105 | 16,9362 | 56,0855 | 60,0082 |
| RTX HIGH · 1 hareketli | 59,9929 | 16,8586 | 59,9929 | 16,9036 | 56,4777 | 59,9915 |
| RTX HIGH · 5 sabit | 59,9946 | 16,8609 | 59,9946 | 16,9227 | 56,4941 | 59,9931 |
| RTX HIGH · 5 hareketli | 59,9938 | 16,8433 | 59,9938 | 16,8840 | 56,1626 | 59,9921 |

- **KALDI** · Intel HIGH 12 tekrarın 10’unda FX ortalaması 60 altında. FX 59,9760–60,0112. p95 en çok 16,9801 ms, alt %1 en az 54,2398. RTX CINEMATIC’te FX ortancası 60,0078, en düşük 59,9938. 27 tekrarda 50 ms üstü FX aralığı yok. Fiziksel sunum ve yırtılma **DOĞRULANMADI**. Oyunda Ayarlar → Grafik → VSync seçimi yeniden açılışta uygulanır. Varsayılan değiştirilmedi.


## İki saatlik deneme

- [Örnekler](../kanit/RC/lab/soakB/samples.csv) · [Sonuç](../kanit/RC/lab/soakB/audit.json) · [Bölüm karşılaştırması](../kanit/RC/lab/soakB/resources-by-chapter.json). CommercialClean `b996fd3`, JRE 21, RTX, 1280×720, TR. [SoakCheck](../kanit/RC/lab/SoakCheck.java) ile `soak=24,300`, sonra `python RC/audit_soak.py soakB` ve `python RC/rotation_audit.py soakB`. İlk menüde 375 sn, son 310 sn içinde 63 boşta örnek. Dört bölümde ısınma sonrası sabit başlangıç. Sıcaklık en çok 47,47 °C.
- **GEÇTİ** · 24 × 5 dakika, ilk ve son Ch1 T1 örneği arası 7.199,982 sn. Aralıklar 299,975–300,019 sn. Sistem saati 2,15 sn geri kaydı. Süre için Java monotonik sayacı ve Windows Stopwatch kullanıldı. Her iki saat kaydedildi. En uzak kaynak örneği 2,41 sn. Ana testte zorla çöp toplama yok.
- Çökme, donma, yakalanmamış hata yok. Ch2–5 altışar kez seçildi, kaydedildi ve yüklendi. 24/24 T2 karar kaydı ve GL durumu bire bir aynı. 24/24 kapatma ve açmada ses hattı beklenen durumda. Menü ve sabit sahne örneklerinin 50’sinde de hat aktif. 25/25 aynı sahne, motorun izlediği GL nesnesi 205.
- **KALDI T3** · [D2](../KABUL.md) eşiğini en az üç dönüş üst üste aşanlar süreç özel belleği 969,02→1.115,67 MiB, JVM ayrılan yığın 208→240, ayrılmış GPU 137,29→163,55, paylaşılan GPU 63,91→74,30. Boşta aralık genişlikleri sırasıyla 4,09 / 0 / 4,13 / 14,24 MiB. Eski D2 bazının çözünürlüğü ve sürümü farklı. Eşikler değiştirilmedi.
- Dört bölümlük altı grubun özel bellek ortancaları 1.043,15 / 1.065,70 / 1.068,68 / 1.076,66 / 1.079,95 / 1.100,00 MiB. Her bölümün altıncı örneği ilkinden yüksek. 142 toplama sonrası menüde 21 Java iş parçacığı, 1.480→1.394 Windows tanıtıcısı ve 31,62→11,65 MiB doğrudan tampon. GPU ayrılmış belleği son beş grupta yaklaşık 169 MiB. Bu veriler tek başına sızıntının kaynağını göstermiyor.
- **DOĞRULANMADI** · Artışın nedeni. [Ayrı 16 çevrim](../kanit/RC/lab/liveB2/run.txt) b996fd3, RTX, aynı 720p ortamı. Dört bölümde bir çöp toplama isteği sonrasında önceki seçimlerin 32 düğmesinden hiçbiri zayıf başvuruda kalmadı. Kullanılan Java yığını 54,41 / 55,44 / 55,64 / 55,79 MiB. Sınıf dağılımı ve yerel bellek ayrıntısı için yönetim yöntemi çağrılamadı. İlk kısa deneme bu nedenle kesildi. İkinci denemede sayaçlar ve zayıf başvurular kullanıldı. Bu ek ölçüm T3 sonucunu değiştirmiyor.
