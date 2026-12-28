# VATAN • Oyun tasarım belgesi

**M1 · Osman’ın onayladığı tasarım** · 26 Aralık 2026 · Windows x64 · TR / EN
[Uygulama sırası](YOL_HARITASI.md) · [Sonlar ve ölçütler](KABUL.md) · [Kararlar](SORULAR.md) · [M1 bulguları](raporlar/M1.md)

**Oyuncu, yıllar önce verdiği bir kararı karşısındaki kişi hatırlattığında tanımalı.** Bir mektubu saklamak, bir meclisi açmak ya da bir birliği başka bir cepheye göndermek, bugünkü sorunu çözerken yarın kime güvenilebileceğini değiştirir. Finalde oyuncu neden buraya geldiğini ve ikinci denemede hangi kararı değiştirmek istediğini söyleyebilmeli.

| Onaylanan tercih | Oyuncu ne görecek? | Sınır |
|---|---|---|
| Önce karar ve bedel | Kısa bir talep, karşıt çıkarlar, seçilen yolun gerekçeli sonucu ve daha sonra geri dönen bir iz. | Gizli puanlar ve son koşulları korunur. |
| Tek sanat yönü | Kabartma harita üzerinde sınırlı sayıda işaret, döneme özgü büyük portreler ve önemli anlarda resimli sahneler. | Mevcut JavaFX ve LWJGL korunur. Yaygınlaştırma tek sahne denemesinin sonucuna bağlıdır. |
| Beş bölüm, bir tam demo bölümü | Tam sürümde 277 olay ve 42 son türü hedeflenir. Demo, Şehzade Mustafa’nın 65 olayını ve altı sonunu kapsar. | Erişilebilir sonlar M2–M3’te sınanır. Ch3 ve Ch5’in içerik ve denge kuralları dondurulur. |

**Bu metinde** “bugün” ölçülen `f9daba3` sürümünü anlatır. Onaylanan diğer tasarım kararları gelecek çalışmaların hedefleridir. Uygulama ve dış oyuncu doğrulaması ayrıca izlenir.

## 1. Oyuncu ve ilk oturum

Birincil oyuncu, Osmanlı veya Türkiye tarihi bilmeden de siyasi ve kişisel ikilemlerin içine girmek isteyen anlatı-strateji oyuncusudur. Tarihi bilen oyuncu ise gerçek akış ile kendi yolunu karşılaştırmak için geri gelir. İkisinin de ilk sahnede bir ders kitabına veya dış rehbere ihtiyacı olmamalı. Uzun bir bölümü yarıda bırakıp daha sonra aynı kararın başına dönebilirler.

| Geçen süre | Oyuncunun sorusu | Tasarlanan yanıt |
|---|---|---|
| 0–1 dk | Kimin yerine karar veriyorum? | Bölüm kartında kişi, görev, dönem ve bir cümlelik ikilem. Olay sayısı ve dönem, bölüm içi başlıkla aynı kaynaktan gelir. |
| 1–3 dk | Benden ne isteniyor? | Konuşan kişi, ilgili yer ve talep birlikte görünür. İlk karar gelmeden arka arkaya öğretici pencereler açılmaz. Oyuncu gerekirse danışmana bakar. |
| 3–7 dk | Kimi korur, kimi karşıma alırım? | Her seçenekte eylem ve en önemli risk sözcüklerle belirtilir. Kaynak ve ilişki işaretlerine klavyeyle de erişilir. Tarihî seçenek ilk sıraya veya tek bir renge bağlanmaz. |
| 7–10 dk | Seçimim neyi değiştirdi? | Sonuç, neden ve değişen en önemli iki değer birlikte okunur. Ayrıntı Vekayiname’de kalır. Gerçekten bekleyen bir etki varsa kayıt işaretlenir. İlk on dakikaya yetişsin diye olay sırası veya süreler değişmez. |

Bu süreler gözlem noktalarıdır. Okuyucu hızını kendi seçer. Varsayılan oyunda yanıt süresi yoktur. Süreli modu açan oyuncu için de metin okuma, yardım, arşiv ve açık pencere sırasında sayaç durur. Devam edilince önceki odağa dönülür.

## 2. Bir kararın izini sürmek

### Bugünkü oyundan doğrulanmış örnek

Ch1’in iki tam koşusunda fitne 0/20, padişah güveni ve halk sevgisi 30/30, Yeniçeri desteği 1/30. İki koşuda da baba ile oğul yüzleşiyor. Sonuçlar farklı. [Gerçek motor kaydı](kanit/M1/decision_trace_evidence.md) bunun nereden geldiğini gösteriyor.

| Tur | A yolunda olan | Oyuncunun anlayacağı bağ |
|---|---|---|
| 12 → 15 | Nakil emrine uyunca Yeniçeri desteği 16’dan 15’e düşüyor. Üç tur sonra padişah güveni ve halk sevgisi birer puan artıyor. | Bir tarafın desteğini kaybetmek başka birinin güvenini kazanabiliyor. |
| 15 → 19 → 26 | Mektubu yakma kararı Yeniçeri desteği ve saray nüfuzundan birer puan götürüyor. Dört tur sonra güven artıyor, fitne azalıyor. Sivas’ta yeni bir seçenek açılıyor. | Yeni seçeneğin yanında, açılmasını sağlayan mektup kararına geri dönüş var. |
| 44 → 47 | Sahte mühür tertibini açığa çıkarma girişimi Yeniçeri desteğini 10’dan 9’a indiriyor. Üç tur sonra güven artıyor, fitne azalıyor. | Açığa çıkan sahtecilik ileride kullanılabilecek bir delil olarak kayda geçiyor. |
| 54 → 60 → 65 | Sadakat yolu seçiliyor. Delil yüzleşmede kullanılabiliyor ve diğer koşullar da sağlanınca Altın Çağ sonu geliyor. | Sonuçta izlenen yol, delil ve yüzleşme birlikte açıklanıyor. |

**Karşı deneme C.** Yüzleşme başka bir tanık üzerinden gerçekleşiyor. Sahteciliği kanıtlama koşulu eksik kaldığından Aköyük sonu geliyor. Saray nüfuzu A’da 29, C’de 27. Altın Çağ koşulu bu iki saray nüfuzu değerini birbirinden ayırmıyor. Oyuncuya “fitne galip geldi” demek tek başına bu farkı anlatmıyor.

### Önerilen sunum metni

| An | Türkçe | English |
|---|---|---|
| Karar öncesi | Tertibi ortaya çıkar. Ocaktaki desteğini riske atarsın. | Expose the plot. You risk losing the Janissaries’ support. |
| Karardan sonra | Hafiyelerin tertibi ortaya çıkardı. Ocakta sana duyulan güven azaldı. **Yeniçeri desteği 10 → 9.** | Your agents exposed the plot. The Janissaries trust you less. **Janissary support 10 → 9.** |
| Etki geri döndüğünde | Sahte mühür soruşturmasının haberi saraya ulaştı. **44. turdaki kararı gör.** | Word of the forged seal has reached the court. **Review your decision on turn 44.** |
| C yolunun sonunda | Babanla yüzleştin. Fakat mektubun sahte olduğunu kanıtlayamadın. | You confronted your father, but you could not prove the letter was forged. |

Bu örnekler yalnız tasarım metnidir. Oyundaki her sonuç cümlesi o koşuda oluşmuş verilere dayanır. Henüz keşfedilmemiş yolların metinleri ve kesin kazanma şartları gizli kalır. Finalde iki belirleyici karar, varsa karşılanamayan koşulun hikâyedeki anlamı ve ayrı bir “Gerçek tarihte” bölümü yer alır. “Başka bir yol dene” yeni kayıt açar, önceki kaydı korur.

## 3. Beş bölümde beş ayrı gerilim

| Bölüm | Oyuncunun yönettiği gerilim | Öne çıkan geri bildirim | Olay / son |
|---|---|---|---|
| Şehzade Mustafa | Padişaha bağlılık ile Ocak desteğini aynı anda tutmak | Kimin tanıklığına güvenilebildiği ve hangi delilin korunduğu | 65 / 6 |
| II. Abdülhamid | Hazine, dış denge ve içerideki huzur arasında seçim yapmak | Bir devlet kararının yıllar sonra nasıl hatırlandığı | 65 / 6 |
| Enver Paşa | Dış politika tercihini cephelerin taşıyabileceği yükle bağdaştırmak | 11, 22 ve 55. turlardaki ayrımlar, cephe ve erken bitiş nedeni | 65 / 17 |
| Kâzım Karabekir | Doğu’daki ihtiyaçlar ile diğer cephelere yardım arasında öncelik vermek | Hangi bölgeye neyin gönderildiği ve kimin beklediği | 65 / 6 |
| Osman Pamukoğlu | Bir harekâtın başarısını kuvvet, bölge ve halk desteğiyle birlikte değerlendirmek | Üçüncü kararın sonraki etkisi ve sonuçta hangi hedeflerin gerçekleştiği | 17 / 7 |

**Her bölümde aynı soru farklı bir risk taşır.** Ch1’de bir şahidin kaybı ile Ch5’te bir bölgenin denetimi aynı tür puan kazancı gibi sunulmaz. Ch3 ve Ch5’te yalnız mevcut kuralın ürettiği sonucu dış arayüz açıklar. Orijinal sınıflara, oynanışa, insan seslerine ve sayı dengesine müdahale yoktur.

### II. Abdülhamid için öncelik

Kör oyuncu, Ch2’yi Türkçe komut satırında 65 tur oynadı. Yıldız–Selânik Mutabakatı sonunda **Uzlaşının Hükümdarı** unvanını aldı. İlk turda itidal seçince iç huzursuzluğun bir puan artmasını beklemiyordu. Açıklama, görevlilerin beklemeye geçtiğini sonradan anlattı. Bunu ilk şıktaki risk metnine taşıyabiliriz. Örneğin “Saray giderlerini kıs. Beklemek zorunda kalan memurlar huzursuzlanabilir.” Bu cümle bir tasarım önerisi. [Tek ajan gözlemi](kanit/M1/cold_player_m1.md) dış oyuncuların başarı oranını ölçmüyor.

Hatırlanan kararlar ilgi çekti, ancak geçmişten söz eden bazı cümleler oyuncunun izlediği yolla çelişti. [Dört örneğin incelemesi](kanit/M1/ch2_narrative_contradiction_audit.md) aynı gelişmeyi anlatan genel bir işaretin tek bir kararın kanıtı gibi kullanıldığını gösteriyor.

| Karar dizisi | Bugünkü sorun | Kabul için karşı deneme |
|---|---|---|
| 4 → 8 → 18 | Sınırlı meclisi seçip daha sonra açık kürsüyü kabul etmek, 1876’da meclise geniş yetki vermiş gibi anılabiliyor. | 8. turu sabit tut. 4. tur değiştiğinde yalnız o yıla ait anı ve haklar değişmeli. |
| 21 → 22 → 43 | Kıbrıs Sözleşmesi reddedilse de Berlin barışı aynı işareti bırakıyor. Oyuncuya Kıbrıs yoluyla kurduğu denge hatırlatılıyor. | Berlin tercihi aynı kalsın. Sözleşmeyi reddeden oyuncuya imza atfı gelmemeli. |
| 50 → 51 → 57 | Rumeli’deki gerilim, yabancı denetimin kabul edildiğini varsayan bir cümleyi açabiliyor. | Gerilim her iki koşuda sürsün. Yalnız kabul yolunda yabancı denetimden söz edilsin. |
| 53 → 54 → 60 ve 62 | Sükûnet ve Jorris’i affetme seçimleri sert baskı uygulanmış gibi hatırlanabiliyor. Bu yanlışlık 60. turdaki açık seçenekleri de etkiliyor. | Sıkı tahkikat ile affı dört birleşimde dene. 53. turda gerçekten alınmış bir sertlik kararı da kaybolmamalı. |

Kararın ilerideki etkisi doğrulanabiliyorsa doğrudan o karara bağlanır. Eski bir kayıttan yalnız genel durum çıkarılabiliyorsa anlatı o durumla sınırlı kalır. Oyuncunun yapmadığı bir seçimi varsaymayız.

M1’de incelenen 10.000 rastgele Ch2 oyununun 3.884’ü iyi son verdi. İttihat uzlaşması rotasındaki oyunların %74,93’ü, meşrutiyet reformundakilerin %68,76’sı iyi sonla bitti. Demir Yumruk rotasında iyi son gözlenmedi. Bu oranlar oyuncu tercihlerini göstermez. Rastgele seçimlerle bazı değerler çok kolay tavana ulaşıyor. Önce birbiriyle çelişen karar hatıralarını düzeltip yeniden ölçmek, sonra gerçekten bedelsiz kalan ödülleri tek tek sınamak gerekiyor. Tüm bölümleri zorlaştırmak ya da kötü son sayısını yapay bir zarla artırmak kapsam dışında.

## 4. Oyuncu neyi, ne zaman görüyor?

| İşlev | Tasarım kararı |
|---|---|
| Ana olay | Önce konuşan kişi ve istek. Harita ilgili yere odaklanır. Birden fazla yer varsa anlatının odağı belirtilir. Yer kesinleşmemişse tahmini konumu kesin bir nokta gibi gösterme. |
| Seçenek | Eylem önce gelir. Varsayılan görünümde risk ve yön, kısa metinle ve şekille anlatılır. Simgeyi anlamayan oyuncu da seçebilir. Kilitliyse bir cümlelik sebep verilir. |
| Sonuç ve Vekayiname | Oyuncu ne yaptı, şimdi ne değişti, eski hangi karar geri döndü? Ayrıntılar tek geçmişte. Kullanıcı pencereyi kapatsa bile son rapora geri dönebilir. Bildirimler kararın üstünü örtmez. |
| Akış şeması | Oynanan yol belirgin çizgi ve simge taşır. Önceden görülen ve bilinmeyen yollar ayrı görünür. Bilinmeyen sonun adı saklanır. Seçili düğümden ilgili geçmiş kaydına dönülür. |
| Danışman, kişi dosyası ve emir | Oyuncu isterse açar. Danışman bir çıkarı temsil eder. Emir’in yanında kalan hak, eylem maliyeti ve ne zaman yenileneceği görünür. Uygulanamayan emir hak tüketmez. |
| Müzakere ve telgraf | Yalnız ilgili olayda belirir. Oyuncunun seçimine bağlanır. Arka arkaya açılan ekranlar tek geri dönüş yolunu korur. |
| Atlas, arşiv, sınav, madalyalar | Menüden “Ekstralar” altında da erişilir. Hikâyenin önüne zorunlu adım olarak konmaz. İlk ekranda tüm kontrolleri göstermeye gerek yoktur. |
| Kayıt, dil ve yeniden oynama | Kayıt, aynı olay ve aynı açık seçeneklerle geri gelir. Sırayı değiştiren şey yeni oyun tohumudur. Dil veya cihaz değişimi sırayı, seçimin kimliğini ve sonucu değiştirmez. |
| Grafik ve geliştirici araçları | Hızlı ayarlarda üç anlaşılır tercih önerilir. Mevcut ayrıntılar gelişmiş ayarlarda kalır. Tam sürüm ve demo dağıtımında geliştirici komutları, gizli girişler ve hile menüsü kapalıdır. |

Hiçbir sistem veya dosya silinmez. Şıkların ekranda aldığı sıra, hangi eylemin seçildiğini belirleyen kalıcı kimliğin yerini tutmaz.

## 5. Sanat yönü ve oynama biçimi

**Öneri B • Kabartma harita masası.** Mevcut 3B arazi ve kamera korunur. Ana menüdeki resim dili portrelere ve önemli sahnelere taşınır. Kararda geniş kadrajlı bir portre, masada belirgin tek bir odak ve haritaya oturan az sayıda işaret kullanılır. Yakın planda okunmayacak gemi ve binaların yerine tutarlı ölçekte harita simgeleri denenir. Birlik ve yer adlarında kontrast sabit kalır. Bu yaklaşımın cihaz maliyeti henüz ölçülmedi.

| Seçenek | Sağladığı yarar | Bedel ve sınama |
|---|---|---|
| A · Mevcut 3B görünümü düzelt | Yerleşim hataları en az varlık çalışmasıyla düzeltilebilir. | Menü ile oyun içi kalite farkını kapatmayabilir. B’nin okunurluk ve performans kıyası için temel. |
| **B · Kabartma masa ve resimli sahneler** | Kararı, konuşanı ve yeri aynı sahnede bağlar. Dönemleri renk, malzeme ve sembolle ayırır. | Portre, ışık, doku ve yerleşim çalışması gerektirir. Görsel üstünlüğü ve kare maliyeti prototiple ölçülür. |
| C · Ayrıntılı gerçekçi 3B | Yakın kamera ve fiziksel malzeme hissini güçlendirebilir. | Model, animasyon, lisans ve GPU maliyeti belirsiz. Mevcut kapsam içinde önerilmiyor. |

**Sahnedeki öncelik sırası.** İlk bakışta konuşan kişi ve talep, ardından kararlar ve taşıdıkları riskler okunmalı. Parşömen zemin üzerinde koyu mürekkep metin, mat bronz çizgiler ve yalnız etkin öğede aydınlık kenar kullanılacak. Simgeler temsil ettikleri kişi ya da kurumla eşleşir ve sonuç değişse de aynı kalır. Adı verilen bölge haritada tek bir işaretle vurgulanır. Aynı anda hem portre hem harita hareket etmez. Hareket azaltma açıkken geçiş doğrudan son kareye gider.

Ch1’de mühür ve mektup, Ch2’de saray telgrafı, Ch3’te cephe krokisi, Ch4’te sevkiyat belgesi, Ch5’te saha raporu dönem ayrımını taşır. Dönem dokusu okuma alanının dışına yerleşir. Tarihî nesne ve kişi tasvirleri kaynak ve izin incelemesine bağlıdır.

**M5’te tek deneme sahnesi.** Ch1’in ilk kararında aynı kayıt, kamera, dil ve donanımda A ile B karşılaştırılır. Konuşan kişi, talep, odak bölgesi ve risk bir bakışta bulunabilmeli. 720p’de seçenekler kesilmemeli. 1080p Intel ölçümü [cihaz bütçesini](KABUL.md) karşılamalı. Bu koşullar sağlanmadan diğer bölümlere yayılmaz. Geçerse Ch3 kıyı yerleşimi ve Ch5 yamaç/pist teması ayrıca doğrulanır. Aksi durumda önceki görünüm korunur.

### 720p’de bir kararı okuyabilmek

- Normal genişlikte metin ve şıklar yan yana. Dar alanda veya büyütülmüş yazıda gereksiz harita süsleri ve ikincil göstergeler çekilir. Konuşan, hedef ve seçili şık kaybolmaz. Genişletilmiş lejant gerektiğinde ayrı görünümde açılır.
- Paragraf uzunsa sayfa sayısı ve geri/ileri görünür. Bir şık bütünüyle sığmıyorsa ayrı seçim sayfasında tam metin ve bağlama dönüş verilir. İç içe kaydırma, üç noktayla kesilmiş eylem ve pencere altında kalan düğme kabul edilmez.
- Fareyle okunabilir kart seçimi, klavyede oklar/Tab ve sayı ile odak, Enter ile onay, Esc ile geri, Page Up/Down ile sayfa. Gamepad’de yön tuşları veya sol çubuk, onay/geri ve omuz düğmeleri aynı işleri yapar. Odak geçişi karar vermez. Düğme adı kullanılan cihaza uygun gösterilir.
- %100 ve %125 metin ölçeği, fiziksel ekran ölçeğinden ayrı sınanır. Bilgi yalnız renge veya fare üzerine gelmeye bağlanmaz. Hareket azaltıldığında olay atlanmaz. Ekran okuyucu ve ek cihaz desteği ölçülmeden vaat edilmez.

## 6. Dil, ses ve sürümler

TR ve EN’de aynı seçim aynı sonuca götürür. Kişi adı ve onaylı özgün alıntılar gerekçeli listeden geçer. Tarihî notun kaynağı ve alternatif kurgunun sınırı görünürdür. Oyuncu ekranına ham rota kodu düşmez. Metin, seçim, harita, emir, final ve klavye yardımı birlikte çevrilir. Klasik bölümlerin çevirisi eşdeğer sunum olarak incelenir. İçerik değişikliği gerekiyorsa Osman’ın kararı beklenir.

**Ses önceliği konuşmada.** Konuşma başlayınca arka plan alçalır. Tekrar dinleme ve susturma açık durum gösterir. Olay değiştiğinde eski replik sürmez. Duyulamayan her bilgiye yazıyla erişilebilir. Türkçe ses ile iki dilde metin ilk öneridir. İngilizce dublaj vaadi yoktur. Kayıt ve müzik izinleri çözülmeden ticari ses kapsamı kesinleşmez.

**Demo.** Ch1 baştan sona, aynı karar ve erişilebilirlik kalitesinde oynanır. Diğer bölümlerin içerikleri demo paketine alınmaz. Tam sürüm demo kaydını kopya üzerinden açabilir. Demo tam sürüm kayıtlarının üzerine yazamaz. Demo bitişinde yeniden deneme, geçmiş ve ana menü açıkça görünür. Ücret, mağaza ve yayın kararı bu belgenin dışındadır.

**Onay kapsamı.** Osman 26 Aralık 2026’da GDD’yi onayladı ve M2’yi başlattı. [Bekleyen bağımsız kararlar](SORULAR.md) ayrıca izlenir. M1 onayı kendi başına lisans, gerçek kişi kullanımı, içerik değişikliği, ücret, push veya yayın izni vermez.
