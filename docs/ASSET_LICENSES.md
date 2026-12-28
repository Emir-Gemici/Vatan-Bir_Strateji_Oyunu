# VATAN · Yerel adayların varlık ve hak kaydı

Bu kayıt, paketlerin içerdiği dosyaları ve henüz doğrulanmamış izinleri ayırır. `CommercialClean` bir derleme profilidir. Yayıma uygunluk kararı ayrıdır. E3 ve E4 kapsamında her iki paket de yerel deneme içindir.

## Görsel, veri ve ses kökeni

| Kaynak | Depo kaydı | Kullanım ve kalan inceleme |
|---|---|---|
| `art/vatan_keyart.jpg`, `art/chapters/*.jpg`, `art/portraits/*.jpg` | V5 üretimi, `3c327d9`, Ch3 bandı `8037ab1` | 1 ana görsel, 5 bölüm bandı, 9 temsili portre. Ön üretimli yapay zekâ desteği kayıtlı. Demo yalnızca ana görsel, ilk bant ve ilk bölüme uygun altı portreyi alır. Kaynak sözleşme, marka ve gerçek kişi incelemesi açık. |
| `art/ch1_b/lala_cafer_portrait.png`, `art/ch1_b/amasya_valley_vignette.png` | VATAN projesi, 2026, `a2dfbac`, OpenAI image_gen | Kullanıcı, sahip olduğu haklar ölçüsünde iki çalışmanın [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/legalcode.en) ile projeye eklenmesini kabul etti. Atıf “Lala Cafer Paşa” ve “Amasya Vadisi”, VATAN projesi, 2026. PNG türevleri yeniden boyutlandırılmıştır. Kaynak ve türev özetleri [bildirim §9](../src/main/resources/META-INF/THIRD_PARTY_NOTICES.txt) içinde. Dış yayın ayrıca onaya bağlı. |
| `geo/*.bin.gz`, `geo/*.png` | `64800af`, `dbc17c1` ve [üretim betiği](../tools/bake_digital_twin_maps.py) | [Mapzen Terrarium](https://registry.opendata.aws/terrain-tiles/) üzerinden yükselti, proje kaydında NASA SRTM ve GEBCO. [Natural Earth](https://www.naturalearthdata.com/) 1:50m ve 1:10m vektörleri. İşlenmiş modern topoğrafya. Katman bazında haklar ve dönem sınırları yayımdan önce incelenecek. |
| `MenuTheme`, `VatanScore*`, `OriginalAmbientAudio`, `UiSoundEffects` | VATAN için 28 Aralık 2026’da AGY ile bestelenen ve Java ile sentezlenen enstrümantal müzik ve efektler. Harici kayıt veya melodi kaynağı kullanılmadı. | Menü, beş bölüm, yedi rota parçası, 42 rapor sonu, üç erken bitiş, 60. tur için iki ayrı bitiş ve üç efekt. Oyun yerel PCM üretir. |
| `voice/`, `Chapter3_*`, `Chapter5_*` | 195 mevcut TTS ve 28 Aralık 2026’da Microsoft Ahmet ve Emel ile `edge-tts` üzerinden üretilen Türkçe seslendirmeler. FFmpeg ile işlenen 304 klasik sahne ve 47 kapanış. Eski insan sesleri örnek veya klon olarak kullanılmadı. | [İzin kapsamı](../final/SORULAR.md). `Full` 546 MP3 içerir. 11 eski müzik ve efekt ile eski 302 konuşma kaydı yeni paketlerde yok. Temiz profiller MP3 içermez. Kullanıcı TTS iznini bildirdi. Dış dağıtım hakları bağımsız olarak doğrulanmadı. |
| `docs/store/` içindeki kapsüller | Ana görselin önceki türevleri | Windows girdisine dahil edilmez. Mağaza beyanı ve yayın izni açık. |

## Paketle birlikte verilen metinler

`scripts/licenses/` içindeki belgeler Windows görüntüsünde `licenses/` dizinine kopyalanır. Yerel `BUILD.json` bu kopyaların dosya özetlerini taşır. Tablodaki özetler kaynak Git blob kimlikleridir. Satır sonları ve satır sonu boşlukları depoya uyarlanmıştır.

| Metin ve alınan kaynak | Kaynak Git nesnesi |
|---|---|
| [LWJGL-BSD-3-Clause.txt](https://github.com/LWJGL/lwjgl3/blob/3.3.4/LICENSE.md) | `a17ad0af9bd1978feb0b8d18be49b8c5ea4c1b26` |
| [GLFW-zlib.txt](https://github.com/glfw/glfw/blob/3.4/LICENSE.md) | `7494a3f689caf46e268f7ac0b28a07f5416f8c65` |
| [OpenJFX-GPL-2-with-classpath.txt](https://github.com/openjdk/jfx21u/blob/21.0.5+1/LICENSE) | `8b400c7ab81b7b18baff3f81d597f5e511883134` |
| [OpenJFX-ASSEMBLY-EXCEPTION.txt](https://github.com/openjdk/jfx21u/blob/21.0.5+1/ASSEMBLY_EXCEPTION) | `065b8d90239f30b7de3eba350f6446a932d4d131` |
| [OpenJFX-ADDITIONAL-LICENSE-INFO.txt](https://github.com/openjdk/jfx21u/blob/21.0.5+1/ADDITIONAL_LICENSE_INFO) | `ff700cd09f6ea0cc497f68169fd5c210bdaa7c2b` |
| [Apache-2.0.txt](https://github.com/fusesource/jansi/blob/jansi-2.4.1/license.txt) | `d645695673349e3947e8e5ae42332d0ac3164cd7` |
| [OpenJFX-Mesa.txt](https://github.com/openjdk/jfx21u/blob/21.0.5+1/modules/javafx.graphics/src/main/legal/mesa3d.md) | `cdaa1acb2930bff36dce3622b207ed8d9dc40290` |
| [OpenJFX-JPEG.txt](https://github.com/openjdk/jfx21u/blob/21.0.5+1/modules/javafx.graphics/src/main/legal/jpeg_fx.md) | `87b2c8466772be1ed12244a09dce8d57e3c44354` |
| [CC-BY-4.0.txt](https://github.com/spdx/license-list-data/blob/main/text/CC-BY-4.0.txt) | `13ca539f377dc705af32b8d2ce89262298ea2f06` |

- OpenJFX 21.0.5+1 sürümü, temel bileşenler ve kontroller, grafik ve yerel JavaFX kitaplıklarıyla kullanılır. Microsoft Build of OpenJDK 21.0.11 kaynaklı çalışma ortamının modül bildirimleri `runtime/legal/` altındadır. Kaynak kodunu sağlama yükümlülükleri ile Microsoft C/C++ çalışma zamanı bileşenlerinin yeniden dağıtımı yayın incelemesinde kalır.
- LWJGL 3.3.4, GLFW, OpenGL ve Vulkan bağlayıcılarını içerir. GLFW Windows ikilisinin iç sürümü 3.5.0. 3.4 ve güncel ana dal lisans metinleri aynı. Vulkan başlıkları için Khronos Group, Apache-2.0.
- Jansi 2.4.1 ve Jackson 2.18.2 Apache-2.0 metnini paylaşır. `Jackson-*.txt` dosyaları bu sürümün `jackson-core` ve `jackson-databind` JAR’larındaki `META-INF/NOTICE`, `FastDoubleParser-NOTICE`, `thirdparty-LICENSE` girdilerinden alınmıştır. Annotations ve databind bildirimi aynı özete sahiptir. Böylece birleştirilmiş JAR’da aynı adlı bildirimlerin gölgelenmesine karşı iki özgün içerik de saklanır.
- MP3SPI, JLayer ve Tritonus-Share yalnızca eski sesleri koruyan geliştirme derlemesindedir. Temiz profil bunları dışlar. Yayın öncesinde yerel ikililer ve üçüncü taraf hakları ayrıca teyit edilir.

## Yapay zekâ beyan taslağı

Oyundaki ana çizim, bölüm görselleri, temsili portreler ve Amasya sahnesinin iki çiziminde ön üretim sırasında yapay zekâ araçlarından yararlandık. Oyun bu görselleri çalışırken üretmez. Portre ve manzara çizimleri sanatsal yorumdur. Temiz paketlerde yapay seslendirme dosyası bulunmaz. Senaryo, çeviri ve yazılım üretiminde yapay zekâ destekli düzenleme ve denetim kullanıldı. Nihai beyan için hak sahibi, editör ve tarihçi değerlendirmesi bekleniyor.
