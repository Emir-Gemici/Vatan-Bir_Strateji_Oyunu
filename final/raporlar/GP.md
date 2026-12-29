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

## Ek deney • a575ceb (29 Aralık 2026 · HDR açık · 0 overlay · 3×60 s)

[Ham özet](../kanit/RC/review29/t1-a575ceb.json) · Yerel `a575ceb` (`20261229T063939Z`), boşta, **4 overlay kapalı**, HDR açık, `nvlddmkm=0`. Her koşulda 15 sn ısınma ve 3 × 60 sn ortanca (`a575_rtx_ultra_on` 3. denemesi `10,004 s`’de uygulama içi `88 °C` termal kesiciyle temiz durdu, `n=2`). `a575_rtx_high_off` 2 saatlik pencereyi korumak için atlandı.

| Koşu / Profil · bölüm | VSync | n | GL | FX | FX p95 | FX alt %1 | GPU (ms) | WM | Sıcaklık (°C) |
|---|---|---:|---:|---:|---:|---:|---:|---|---:|
| Intel HIGH · ch1 sabit | açık | 3 | 56,88 | 53,18 | 32,68 | 20,50 | 11,48 | 122/127/138 | — |
| Intel HIGH · ch1 hareketli | açık | 3 | 58,13 | 54,26 | 32,54 | 21,98 | 10,02 | 149/100/156 | — |
| Intel HIGH · ch5 sabit | açık | 3 | 59,99 | 59,89 | 30,13 | 30,70 | 7,53 | 0/0/0 | — |
| Intel HIGH · ch5 hareketli | açık | 3 | 59,99 | 59,49 | 30,52 | 27,11 | 7,82 | 16/23/124 | — |
| Intel HIGH · ch1 sabit | kapalı | 3 | 59,61 | 58,83 | 31,36 | 29,81 | 8,45 | 161/3/23 | — |
| Intel HIGH · ch1 hareketli | kapalı | 3 | 59,99 | 59,94 | 17,35 | 30,76 | 8,06 | 0/0/0 | — |
| Intel HIGH · ch5 sabit | kapalı | 3 | 59,99 | 59,93 | 17,31 | 30,86 | 7,50 | 0/0/0 | — |
| Intel HIGH · ch5 hareketli | kapalı | 3 | 59,99 | 59,96 | 17,35 | 30,71 | 7,52 | 0/0/0 | — |
| RTX CINEMATIC · ch1 sabit | açık | 3 | 60,01 | 59,66 | 29,91 | 30,74 | 2,28 | 0/0/0 | 53–54 |
| RTX ULTRA · ch1 sabit (`fpsLimit=0`) | açık | 2 | 377,67 | 82,83 | 17,00 | 54,01 | 2,64 | 40/87/(12) | 85–88 |

- **KALDI T1** · Intel `HIGH` VSync açık `ch1` koşularında `FX 53,18–54,26`, VSync kapalı `ch1 static`’te `FX 58,83` ile 60 FPS altında; `RTX CINEMATIC` 60 Hz kilitli (`FX 59,66`, `53–54 °C`). `RTX ULTRA` sınırsız FPS’te `88 °C` termal kesici beklenen şekilde çalıştı (`exit=0`, `GO_BENCH_SAVED`, `nvlddmkm=0`).

## Ek dayanıklılık kayıtları • 46710f7 & a575ceb

- **[`soak46710f7_rtxClean_noOv`](../kanit/RC/lab/soak46710f7_rtxClean_noOv/audit.json)** (1 sa RTX 5080 `621.47`, **0 overlay**, alt `java.exe` PID `19160`, `CommercialClean` `46710f7`): **`3.600,339 s`**, `exit=0`, `nvlddmkm=0`, `display=0`, `whea=0`, `appErr=0`, `24/24` geri yükleme/ses, `gl=212`, maks `61,06 °C`, `private 1.590,45→1.071,48 MiB`, `workingSet 911,20→780,09`, `committed 832→288`, `direct 23,44→12,15`, `dedicated 154,27→163,85` (2–25. örnek platosu `163,34–166,48`, dar D2 bandı `0,008`). Not: `08:05:53–08:07:10` arasında iki kısa `4957ab2` CPU derlemesi çakıştı; boşta performans ölçümü sayılmaz.
- **[`soakA575_intelFull`](../kanit/RC/lab/soakA575_intelFull/partial-summary.json)** (Intel `Full` `a575ceb`, `1280×720`): **`34,92 dk` (`2.095,13 s`)**, **`11` döngü**, **`11/11` bayt-özdeş geri yükleme**, `gl=212`, **`0` uygulama hatası**, `dedicated=0,26 MiB`, `ws=935,7 MiB`, `private=957,8 MiB`, `NMT Total 506.224→509.235 KB` (`5→10`, `Code` dışı `-0,12 MiB`). `10:55:07`’de harici yük sırasında RTX sıcaklığı `44→82 °C` sıçrayınca sistem **`Kernel-Power 41 (Bugcheck=0)`** ile kesildi (minidump yok, `nvlddmkm=0`, `resources.txt` sonunda `44` NUL bayt; açılışta Intel DTT `10111`, 3 Intel IPF sağlayıcı `Degraded`, Kasım’dan beri 16 `KP41`). Kullanıcı 1 saat tekrarı istemedi; **T3 KALDI** olarak korunuyor.

## Ek deney • Wave 2 Intel HIGH (29 Aralık 2026 · HDR açık · 6 aktif overlay · 3×60 s)

[Ham özet](../kanit/RC/review29/t1-opt-intel.json) · Wave 2 Intel `HIGH` GPU optimizasyonları + 80 cue çoklu BGM rotasyonu (`b5579b5` temeli; yayımlı `102a9c6` içinde yer alır). Her koşul `1920×1080`, `fpsLimit=60`, `Intel(R) Graphics` (`32.0.101.8860`), `3×60 s` ortanca (`HDR=true`, `thermalAborted=false`). **Uyarı:** Yeniden başlatma sonrasında 6 overlay (`RTSS`, `MSIAfterburner`, `NVIDIA Overlay`, `IntelGraphicsSoftware.Overlay`, `PresentMonService/PresentMon_x64`, `AsusOSD`) aktifti; kapatılmadı ve RTX koşusu yapılmadı.

| Profil · bölüm | VSync | GL | FX | FX p95 | FX alt %1 | GPU (ms) | ΔGPU vs `a575` | ΔFX vs `a575` | WM |
|---|---|---:|---:|---:|---:|---:|---:|---:|---|
| Intel HIGH · ch1 sabit | açık | 59,99 | 59,89 | 30,06 | 29,33 | 7,12 | `-4,36 ms (-38,01%)` | `+6,71` | 4/6/4 |
| Intel HIGH · ch1 hareketli | açık | 58,98 | 56,79 | 31,93 | 22,41 | 8,27 | `-1,76 ms (-17,51%)` | `+2,54` | 60/101/141 |
| Intel HIGH · ch5 sabit | açık | 60,01 | 59,86 | 29,98 | 29,96 | 7,52 | `-0,01 ms (-0,10%)` | `-0,03` | 9/3/3 |
| Intel HIGH · ch5 hareketli | açık | 59,99 | 59,07 | 30,84 | 26,00 | 8,00 | `+0,18 ms (+2,27%)` | `-0,42` | 40/55/46 |
| Intel HIGH · ch1 sabit | kapalı | 59,99 | 59,89 | 17,28 | 30,61 | 7,11 | `-1,34 ms (-15,84%)` | `+1,07` | 0/2/0 |
| Intel HIGH · ch1 hareketli | kapalı | 59,64 | 59,28 | 31,09 | 29,03 | 7,40 | `-0,66 ms (-8,17%)` | `-0,67` | 8/1/63 |
| Intel HIGH · ch5 sabit | kapalı | 60,00 | 59,96 | 17,27 | 30,82 | 7,61 | `+0,11 ms (+1,47%)` | `+0,04` | 0/0/0 |
| Intel HIGH · ch5 hareketli | kapalı | 59,99 | 59,78 | 17,35 | 30,66 | 7,65 | `+0,13 ms (+1,71%)` | `-0,19` | 0/0/0 |

- **KALDI T1** · Wave 2 `ch1 static` GPU süresini VSync açıkta `%38,01` (`11,48→7,12 ms`, `FX +6,71`), `ch1 orbit` GPU süresini `%17,51` (`10,02→8,27 ms`, `FX +2,54`) ve VSync kapalı `ch1 static` `fx95`’i `-14,08 ms` (`31,36→17,28 ms`) iyileştirdi; ancak 6 overlay aktifken tüm tekrarların `FX` ortalaması hâlâ 60,00’ın altındadır (`ch1 orbit` VSync açık `56,79`, 3. tur `fxOver50=11`). Overlay’siz tekrar ölçümü bekliyor.

## Ek deney • `v7.8` `twin23` Intel HIGH (30 Aralık 2026 · `bbdd58b` vs `0c9739b` · 1920×1080 · `fpsLimit=60` · `2×30 s`)

[Taban `vsync=false`](../kanit/RC/review29/twin23/base_off/report.json) · [Sonrası `vsync=false`](../kanit/RC/review29/twin23/post_off/report.json) · [Taban `vsync=true`](../kanit/RC/review29/twin23/base_on/report.json) · [Sonrası `vsync=true`](../kanit/RC/review29/twin23/post_on/report.json) · **Not:** Ölçüm sırasında kullanıcı katmanları (`RTSS`, `MSIAfterburner`, `NVIDIA Overlay`, `IntelGraphicsSoftware.Overlay`) aktifti; kapatılmadı ve RTX koşusu yapılmadı.

| Koşul | VSync | `v7.7` GL / FX | `v7.8` GL / FX | `v7.7 → v7.8` FX p95 (ms) | `stale` | `maxStall` (ms) | `tris` |
|---|---|---:|---:|---:|---:|---:|---:|
| `ch1 static` (t1/t2) | kapalı | 59,59/59,71 · 58,59/59,38 | **60,03/60,03 · 59,80/60,00** | 31,67/30,88 → **17,46/17,22** | 14/3 → **0/0** | 2,19/2,20 → **0,01/0,03** | 297.644 → **213.254** |
| `ch1 orbit` (t1/t2) | kapalı | 59,20/59,22 · 58,66/58,01 | **60,03/60,03 · 60,03/59,93** | 31,30/31,83 → **17,41/17,34** | 6/16 → **0/0** | 2,15/2,17 → **0,02/0,01** | 295.400 → **213.254** |
| `ch5 static` (t1/t2) | kapalı | 58,50/60,03 · 56,90/59,83 | **60,03/60,03 · 59,96/59,90** | 31,92/17,30 → **17,26/17,22** | 29/0 → **0/0** | 2,18/0,02 → **0,01/0,03** | 249.216 → 249.180 |
| `ch5 orbit` (t1/t2) | kapalı | 60,03/60,03 · 59,96/59,93 | **60,03/60,03 · 59,96/60,00** | 17,21/17,11 → **17,32/17,25** | 0/0 → **0/0** | 0,02/0,01 → **0,02/0,01** | 250.698 → 250.662 |
| `ch1 static` (t1/t2) | açık | 60,03/59,74 · 59,90/59,57 | **60,03/60,03** · 59,59/59,59 | 30,02/30,88 → 30,35/30,42 | 2/4 → **1/0** | 0,04/2,10 → **0,06/0,01** | 297.644 → **213.254** |
| `ch1 orbit` (t1/t2) | açık | 60,03/60,03 · 58,86/58,93 | **60,03/60,03** · 58,99/58,68 | 30,85/30,86 → 31,05/31,03 | 34/30 → 29/40 | 0,06/0,01 → **0,01/0,01** | 297.644 → **213.254** |
| `ch5 static` (t1/t2) | açık | 60,03/58,37 · 59,96/55,63 | **60,03/60,03 · 60,00/59,96** | 30,15/32,07 → 30,25/30,24 | 2/48 → **0/0** | 0,01/2,12 → **0,01/0,01** | 249.216 → 249.180 |
| `ch5 orbit` (t1/t2) | açık | 60,03/60,03 · 59,46/59,76 | **60,03/60,03** · 59,66/59,53 | 29,98/30,11 → 30,01/30,42 | 14/9 → 11/13 | 0,12/0,02 → **0,01/0,01** | 250.698 → 250.662 |

- **Özet:** `vsync=false` altında `8/8 FPS_CAPPED_OK`, `stale=0`, `over50Ms=0`; `vsync=true` altında `8/8 GL 60,03`, `low1 57,76–59,02` (`base_on`: `26,17–58,45`), `over50Ms 3→0`. Katmansız `T1` hâlâ açıktır. (İlk denemede bloke edici `glClientWaitSync(slackNs)` `ch1` GPU'yu `12,5 ms`'ye çıkardığı için geri alındı: [`post_off_attempt1`](../kanit/RC/review29/twin23/post_off_attempt1/report.json).)
