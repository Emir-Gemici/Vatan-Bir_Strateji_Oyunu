# VATAN • v7 geliştirme ve kabul programı

**26 Aralık 2026 · M0 kabul edildi. GDD onaylandı. M2 ve M3 sonuçlarını koruyarak grafik ve kalite çalışmasına geçildi.** [Durum](DURUM.md) · [GDD](GDD.md) · [Uygulama sırası](YOL_HARITASI.md) · [Kabul ölçütleri](KABUL.md) · [Kararlar](KARARLAR.md) · [Açık sorular](SORULAR.md) · [M0](raporlar/M0.md) · [M1](raporlar/M1.md)

**Öncelik.** En büyük oyuncu riski, oyuncunun ne seçtiğini ve bunun sonucunu anlayamaması. EN’de Türkçe kalan ilk şıklar, 720p’de kesilen kararlar ve finalin statlarla ilişkisinin zayıf algılanması bu riski öne çıkarıyor. En büyük satış riski ses ve gerçek kişi haklarının belirsizliği. M1’de bu iki konu birlikte ele alınır.

## E1. Oyuncuya verilen söz

VATAN, beş ayrı dönemde kamu gücünü kullanan bir karakterin kararlarını ve sonuçlarını yaşatan, Türkçe ve İngilizce bir anlatı-strateji oyunudur. Hedef, Windows’ta Steam ve itch.io için satılabilir bir tam sürüm ve aynı kaliteyi gösteren bir Ch1 demosudur. Referanslar Suzerain, Reigns ve Yes, Your Grace. Kıyas soruları kararın okunabilirliği, bedelin anlaşılması ve ikinci denemede farklı bir gerekçe kurulabilmesidir. Sahne, karakter, metin veya görsel kopyalanmaz.

**Önerilen temel döngü.** Oyuncu önce kimden hangi talebin geldiğini anlar. Harita ve divandan gerek duyduğu bağlamı alır. Bir bedeli göze alarak karar verir. Yakın sonucu görür, ileride dönen bir etkide eski kararını tanır. Finalde başka bir yol denemek için somut bir sebep bulur.

**İnsan testi.** Osman’ın çalışmasında hedef dili İngilizce olan, projeyi önceden bilmeyen en az beş dış oyuncu aynı adayla ve yardım almadan oynar. M1 için üç ölçüt öneriyorum. Başlayanların en az %80’i ilk 10 dakikada bir kararı ve bedelini kendi sözleriyle açıklayabilmeli. Süre sınırı olmadan en az %80’i bir bölümü bitirmeli. En az %40’ı farklı bir sona ulaşmak için kendiliğinden yeniden başlamalı. Üç oranın da paydası oyuna başlayan herkes. İlk karar süresi, terk edilen adım, yardım ihtiyacı ve değiştirilen karar sayılır. Yönlendirmeyle yeniden başlatma ayrı işaretlenir. Gerçek satın alma ve geri dönüş ancak Osman’ın onaylı yayınından sonra ölçülür.

## E2. Kanıtlı başlangıç

[Depo](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu) · `O:\Vatan\_diger_kaynaklar\GitHub_Clone` · ilk ölçüm sırasında yerel `v7` · ölçüm `f9daba35f5a81d082dff3f25540e8d042e2f8f55`. [M0 sonuçları](raporlar/M0.md) ve [iddia tablosu](kanit/M0/e2_12_claims.md). Kanıt bağlantıları yerel çalışma kopyasında açılır. `a78f65c` iddiaları, eski `denetim/` raporları ve `63128f5` ölçümleri bu sürümün kabul kanıtı değildir.

JDK 21, JavaFX 21.0.5, LWJGL 3.3.4 ve Maven Wrapper. **277 olay** var. Şehzade Mustafa, II. Abdülhamid ve Kâzım Karabekir bölümleri 65’er JSON olayı içeriyor. Enver Paşa ve Osman Pamukoğlu bölümlerinde sırasıyla 65 ve 17 klasik olay var. Türkçe menüdeki 127 ve CLI’daki 15 sayıları eskimiş. Bölüm tarihleri ve olay sayısı aynı tanımdan gelmeli.

| Bölüm | Rastgele iyi / ara / kötü | İyi oranı için %95 aralık | M0 yorumu |
|---|---|---|---|
| Ch1 | %12,96 / %64,13 / %22,91 | %12,32–13,63 | İki rastgele dağılım eşiğini geçiyor. Ara sonların baskınlığı oyuncu testi konusu. |
| Ch2 | %39,51 / %23,11 / %37,38 | %38,56–40,47 | İyi son hedefi 4,51 yüzde puan aşılıyor. Önce hangi kararların her koşulda kazandırdığını bul. |
| Ch4 | %30,23 / %34,72 / %35,05 | %29,34–31,14 | Eski %96,6 iyi son gözlemi güncel değil. |

[Simülasyon](kanit/M0/simulation_summary.csv) toplam 183.000 başlangıç içeriyor. Tabloda bölüm başına 10.000 rastgele koşu var. Aralıklar ilk ölçümün rastgele koşuları için Wilson yöntemiyle hesaplandı, oyuncu davranışını tahmin etmiyor. İlk ölçüm yardımcısı arşivlenmemiş. [Tekrar ölçümünde](kanit/M0/repro_package.md) Ch2 oranı %38,84 ile yine sınırın üstünde. Simülasyonda iyi, ara ve kötü sınıfları motorun GOOD, NEUTRAL ve BAD değerlerini izliyor.

**Karar yolları.** `balanced_simple` anlık stat değişimlerine erişiyor. Aynı deterministik yolun 10.000 kez yinelenmesi, oyuncu bilgisinden hareketle %100 başarı elde edileceğini göstermiyor. Ch3’te beklenen 17 son türü görüldü. Erken bitişlerin tur numaralarıyla birlikte 20 farklı başlık üretildi. İç rastgelelik sabitlenmediğinden iki çalıştırmada erken son sayıları 337 ve 336 oldu. Ch5’te 2.000 rastgele koşuda yedi sondan dördü görüldü. M2’de kalan üçü için yönlendirilmiş rota aranacak. Daha önceki iki commit’te [13 klasik dosya değişmiş](kanit/M0/ch3_ch5_diff_classification.md). Bu programda onlar için değişiklik izni yok.

| Taslak maddesi | Ölçümün değiştirdiği karar |
|---|---|
| 1–2 • Karar | Tarihî seçimin ilk sırada olduğu ham olay sayısı 87/195, arayüzdeki sabit karışımda 89/195 olarak raporlandı. Bir olayda iki tarihî işaret var. M2’de ilk görünen şıkkın tarihî olup olmadığı doğrudan sayılmalı. Aynı bölüm ve olay her kayıt için aynı sırayı üretiyor. CLI farklı. M2’de seçim kimliğini ve eski kayıtlarla uyumluluğu güvenceye al, sırayı M3’te değiştir. |
| 3–4 • Giriş ve dil | Grafik arayüzde geliştirici bayrağı var, CLI’da konsol yolu açık. Haber şeridinde çeviri çağrıları mevcut. [Ch3](kanit/M0/screens/ch3_en_1080p.png) ve [Ch5](kanit/M0/screens/ch5_en_1080p.png) İngilizce ilk kararda görünen tüm şıklar Türkçe. Tüm bölüme yüzde genellenmez. |
| 5–7 • Ses | Ticari JAR’da MP3/OGG/WAV yok. Belirli MP3 kütüphanelerinin bulunmaması bütün lisansları doğrulamıyor. Prosedürel ses yolu var, gerçek çıkış ayrıca sınanmalı. Belgelerde 45 görünen yeni kayıt sayısı 195. Klasik kayıtların izinleri belirsiz. 508 MP3’ün ölçümünde Ch1/2/4 birlikte −16,4, Ch3 −17,3, Ch5 −18,2 LUFS. Diyalog gruplarının en yüksek ve en düşük medyanları arasında 1,8 LU fark var. Ortak hedef tanımlanmadan bu fark tek başına ±1 LU ihlalini kanıtlamıyor. |
| 8–9 • Güvence | TR ve EN varsayılan profillerinde ayrı ayrı 208/208. Ticari profilde 203 çalıştı, 5 MP3 ve oynatıcı testi atlandı. JaCoCo ve TestFX bulunmaması tüm arayüz kontrollerinin yokluğunu kanıtlamaz. JavaFX ana sınıfında 6.514 satır ve 12 boş veya yalnız yorum içeren catch bloğu var. Ürün genelinde 57. |
| 10 • Görsel | Menü ve harita arasındaki görsel fark, kıyı ve gemi kesişmeleri, eğime oturmayan pistler ve dar etiket alanları ilk sahne prototipinde ölçülecek. Alt paneldeki boşluk ve işaretlerin anlaşılırlığı ayrıca incelenecek. |
| 11–12 • İzlenebilirlik | Belgelerde test ve olay sayıları çatışıyor. Her iddia SHA ve profil alacak. Yerel Git nesneleri yaklaşık 403 MiB. Bu değer indirilen oyun boyutunu göstermez. RC ve yeni ticari JAR arasında sınıf farkı raporlanmadı, iki JSON dosyasının satır sonları değişmiş. Geçmiş yeniden yazılmayacak. |

[GPU ölçümü](kanit/M0/gpu_benchmarks.csv) Ch1 ULTRA, LWJGL, 1920×1080, üç tekrar. RTX 5080 Laptop ortalama 144,3 FPS, en düşük %1 değeri 112,3. Intel Graphics ortalama 59,58 FPS, en düşük %1 değeri 24,34 ve p95 kare süresi 38,7 ms. Ortalama 60’a yuvarlanmaz. Brüt açılış göstergeleri sırasıyla 5,09 ve 4,19 saniye. Ölçüm 1.600 ms sabit bekleme içeriyor. Süreyi çıkarmak gerçek girişe hazır olma anını ölçmez. Ch5 için 1600p ölçümü 1080p yerine kullanılamaz.

**Ekran ve oyuncu kanıtı.** [Ekran raporu](kanit/M0/visual_matrix_audit.md) otomasyona açık 28 yüzey × iki dil × üç boyutta 168 kare içeriyor. 720p’de seçenekler ve [Ch3 harita açıklaması](kanit/M0/screens/ch3_ux_expanded_en_720p.png), 1600p’de atlas kenarları kesiliyor. İlk 21 kare RTX, sonraki 147 kare Intel üzerinde alındı. Farklı GPU ve profildeki kareleri birebir görsel kıyasa sokma. Otomatik erişilemeyen 17 yüzey veya koşul [envanterde](kanit/M0/screen_inventory.json) ayrı duruyor. [Soğuk oyuncu](kanit/M0/cold_player_session.md) CLI ve dört görüntüyle sınırlı. Fareyle tam arayüz turu, dış oyuncu ve yayın kabulü hâlâ açık.

## E3. Yetki ve değişiklik sınırları

- 26 Aralık 2026 tarihli güncel kök `AGENTS.md` uyarınca etkin dal `main`. Programın başlangıcındaki yerel `v7` çalışması `main` geçmişinde. Yeni bir dal açma. Her çalışmada önce `final/DURUM.md`, sonra ilgili rapor ve `git status` kontrol edilir. Başka bir çalışmanın değişiklikleri taşınmaz, sıfırlanmaz veya işleme alınmaz. `orijinal-v3`, `v3.0-orijinal`, eski EXE’ler, `O:\Vatan\Exeler\` ve kökteki referans `src\` dokunulmaz.
- Ch3 ve Ch5’in eski Java sınıfları, 65 + 17 olayın akışı, seçenekleri, sonuçları, sayısal dengesi ve insan kayıtları korunur. Sunumu yalnız bu katmanların dışından değiştir. Eski bir kullanıcı kaydını doğrudan çalıştırma. Anonim kopya veya test verisi kullan. Kaynak sesleri değiştirme.
- Motor ve programlama dili sabit. Baştan yazım yok. Osman onaylamadan yeni bölüm, büyük sistem, içerik veya dosya silme, geçmişi yeniden yazma, ücretli hizmet, push, etiket, mağaza, GitHub Release ve Drive güncellemesi yok. Force-push yok. Yerel derleme çıktıları, büyük ikililer ve `final/kanit/` Git dışında kalır.
- Her yeni kütüphane ve varlık için açık lisans, sürüm, kaynak, hak sahibi, kullanım kapsamı ve gerekli bildirimler kaydedilir. Yapay zekâ kullanımı varlık bazında beyan hazırlığına girer. Belirsiz hakları, seslendirenlerin izinlerini, Ch5’teki gerçek kişi kararını ve hukuki değerlendirmeyi Osman’a ilet. Dönüştürme izin sağlamaz. Onaysız ticari dağıtım yok.
- Testi silme, gevşetme veya atlayarak başarı bildirme. Aynı test hatasında üç farklı yaklaşım sonuçsuzsa kanıtı ve seçenekleri Osman’a sun. Belirsizliği `DOĞRULANMADI` olarak kaydet. İnceleme eksiği varsa ilgili kapı açık kalır, bağımsız çalışma sürer.
- Codex mimari, öncelik, görev metni, son kontrol ve karardan sorumlu. AGY planlayıcısı Neon, yürütücüsü Helium. Depo incelemesi, çalışma, görüntü, kod, test, paket ve yerel commit AGY’de. Dört uzman kuralı ilgili AGY görevlerinde geçerli. AGY’ye yalnız gerekli proje bilgisi verilir. Kullanıcı konuşması, sır ve kişisel veri aktarılmaz. Bir rolün veya modelin çalıştığı doğrulanmadıysa raporda belirt. Codex ürün kodu yazmaz, alt ajan açmaz, yalnız sınırlı kanıt kontrolü yapar.
- Her taş ayrı oturum. Codex görevi köprüden gönderir, kimliği saklar ve beklemeli okumayı kullanır. Görev iletisinde hedef, program maddesi, kapsam ve kapsam dışı alan, kabul ölçütü, kanıt, durma koşulu ve rapor yolu bulunur. Tam rapor ve kanıtları köprüye taşıma. En çok 10 satır yanıt, 60 satır rapor. Bir görev için en çok iki düzeltme turu, ardından Osman’a sor. Taş sonunda en çok 10 satır özet, sonraki taş için “devam”. M1 sonunda ayrıca açık GDD onayı gerekir.

## E4. Oyunun bitiş ölçütleri

Aşağıdakiler hedef ve sınama tarifidir. M1’de Osman’ın onayına gidecek tasarım kararları ilgili maddelerde belirtilmiştir. Ölçülen başlangıç değerleri E2’dedir. Klasik bölümler ve ses izinleri için [açık kararları](SORULAR.md) kontrol et.

### 1. Oyuncu kararı ve tekrar oynama

- Ch1, Ch2 ve Ch4 ayrı ölçülür. Seçeneğin kimliği ekrandaki sıra numarasından bağımsızdır. Yeni kayıt üretirken tohum ve kararlı kimlik dizisi saklanır. Yükleme, dil değişimi ve koşula bağlı seçenekler aynı kararı aynı etkiye bağlar. Aynı kayıtta ileri geri açılınca görünür sıra korunur. Farklı tohumların sırası ve tarihî şıkkın konumu raporlanır. Eski kayıt için uyum testi gerekir.
- M1’de son kimlikleri iyi, ara, kötü olarak **koşudan önce** sınıflandırılır. Sınama, gerçek oyun motorunu ve geçerli seçenekleri kullanır. Bölüm başına rastgele politika ve farklı kayıt tohumlarıyla oynanan dengeli politika için ayrı ayrı en az 10.000 başlangıç, sabit tohum listesi, ayrı doğrulama tohumları, benzersiz yol sayısı, son başına adet ve oran kaydedilir. Sadece bağımsız rastgele denemelerde %95 Wilson aralığı kullanılır. Deterministik tek bir yolun tekrarı tek örnek sayılır. Payda tüm başlangıçlardır. Hata, takılma ve tanımsız son ayrıca sayılır ve her biri sıfır olmalıdır.
- Geçerli şıklardan eşit olasılıklı rastgele seçimde iyi son ≤ %35 ve kötü son ≥ %15. Yalnız oyuncuya açık bilgiyi kullanan basit dengeli politikada iyi son ≥ %70. Başarı oranı için M1’de stratejinin kullanacağı gözlenebilir durumları ve eşitlik bozma yöntemini tanımla. Yeterli çeşitlilik yoksa yüzdeyi kanıtlanmış sayma. Önceden tanımlı politika gelecek olayı, gizli puanı veya son etiketini okuyamaz. Hep ilk, hep son ve tarihî seçim politikaları da kıyaslanır. Eşik çevresinde belirsizlik varsa yeni tohumlarla örnek büyütülür. Eşik veya sınıf değişikliği ancak gerekçeli GDD onayıyla yapılır.
- Her final için başlangıçtan tekrarlanabilen bir seçim dizisi, her koşullu dal için en az bir sınır testi. Rastgele örneklemde bir sonun görülmemesi erişilemezlik kanıtı sayılmaz. Ch3 ve Ch5 için yalnız mevcut sonuç ve akışa eşdeğerlik aranır. Denetimde hile kullanılmaz.
- Seçim anında oyuncu neyi riske attığını, seçimden sonra hangi değer veya ilişkinin neden değiştiğini okuyabilmeli. Gecikmeli etki varsa sonraki olay ilgili karara bağlanmalı. Hikâyenin gizli sayısal sonucu önceden açıklanmaz.

### 2. Anlatı ve dil

Beş bölümde olay, seçim, sonuç ve tarihî not kimlikleri iki dilde karşılaştırılır. Tarihî iddialarda kaynak, kurmaca veya alternatif tarihte açık işaret gerekir. Ad ve unvan sözlüğü, tarih ve sayı biçimleri, diyalog ve son metinleri denetlenir. Uygulama dili ile işletim sistemi yerel ayarı ayrı değişkendir. EN görünümünde Türkçe arayüz sızıntısı sıfır olmalı. Onaylı özel adlar ve özgün alıntılar gerekçeli istisna listesinde kalır. Otomatik taramayı bağımsız TR ve EN okuması tamamlar.

### 3. Arayüz ve erişilebilirlik

- Tek sanat yönü M1’de seçilir. Aynı kayıt, kamera, tema ve çözünürlükle öncesi ve sonrası karşılaştırılır. Beş bölümde harita odağı, aktif bölge, karar metni, seçenek ve sonucunun okunurluğu denetlenir.
- Zorunlu matris 1280×720, 1920×1080, 2560×1600 × TR/EN. Ana menü, bölüm seçimi, ilk karar, en uzun metin ve seçenekler, modal, kayıt/yükleme, sonuç, akış ve final ile mevcut diğer erişilebilir yüzeyler envantere girer. Her kareye beklenen ekran kimliği ve fiilî piksel boyutu eklenir. Yanlış ekran, taşma, kesilmiş metin, erişilemeyen düğme ve odak kaybı sıfır olmalı.
- En az %100 ve %125 metin ölçeğinde, klavye ile ve gamepad ile ayrı ayrı yardım almadan bölüm başlatma, okuma, seçim, kayıt, yükleme ve bitirme sınanır. Yalnız renkle verilen durum kalmaz. Görünür odak, geri dönüş ve okuma esnasında sayaç davranışı kontrol edilir. Yayın profilinde geliştirici işlevi arayüzden, kısayoldan, argümandan veya gizli girişten erişilemez.

### 4. Ses ve dağıtım

İçerik izinleri ve paket biçimi ayrı koşullardır. Ticari tam oyun ve Ch1 demosu için gerekli müzik ve seslendirme listesi olumlu taraftan denetlenir. Her kimlik izin kaydına ve çalışan bir ses dosyasına bağlanır. İzinli kaynakların özgünleri korunur. İzin ve bağımlılık incelemesinden sonra OGG Vorbis ile `lwjgl-stb` adayı paket boyutu, yerel kitaplıklar ve oynatım açısından sınanır. Onaylı her ses dili için replik başına EBU R128 bütünleşik LUFS ölçülür. Bölüm medyanlarının her biri M1’de önceden seçilmiş hedeften en fazla 1 LU sapar. En yüksek ve en düşük bölüm medyanı arasındaki fark da raporlanır. Eksik kayıt, sessizlik, kırpılma ve müziğin konuşmayı bastırması ayrıca sınanır.

Ticari tam oyun ve demoda dağıtılan arşivler iç içe açılır. MP3 sayısı 0, LGPL bileşeni 0, kaynağı belirsiz varlık 0 ve üçüncü taraf bildirimleri tam olmalı. Her bağımlılık ve yerel bileşen için sürüm ve lisans beyanı paketle eşleştirilir. Yalnız dosya adlarını taramak yeterli değildir. Mevcut paketler onaysız kaldırılmaz ya da değiştirilmez.

### 5. Teknik sağlamlık

- Destek tabanı M1’de gerçek cihaz modeliyle belirlenir. İki fiziksel GPU’da aynı kayıt ve kaliteyle 1920×1080 ölçülür. Sürücü, etkin bağdaştırıcı, güç modu, yenileme, VSync ve ölçüm aracı kaydedilir. Isınmadan sonra üç kez 60 saniye sabit ve hareketli harita ölçülür. Tümleşik GPU için 1080p’de her koşunun ortalaması en az 60 FPS olmalı. Gerçek sunum süreleri, ortanca, p95, en düşük %1 ve takılmalar ayrı raporlanır. JavaFX sayaçları tek başına sunulan kareyi kanıtlamaz.
- Açılış, süreç başlangıcından ilk girişe yanıt veren ana menüye kadar ölçülür. En az beş normal başlatmada her ölçüm 8 saniyenin altında olmalı. İlk çıkarma ve soğuk açılış süreleri ayrıca görünür kalır. Ekran görüntüsü bekleme süresini açılış sayma.
- İki saatlik tekrarlı oyunda bölüm ve menü geçişleri, kayıt/yükleme, ses ve harita döngüleri izlenir. Isınma sonrası eşdeğer duraklarda yaşayan yığın, süreç belleği, GPU belleği, iş parçacığı, tanıtıcı ve açık ses kaynakları kaydedilir. Çökme, kilitlenme, sürekli artan canlı nesne veya kapanmayan kaynak olmamalı. Aynı oyun durumuna beş dakikada bir dönülür. M1’de her cihaz için boşta ölçülen dalgalanma aralığı sabitlenir. Ardışık üç dönüşte aralığın üzerinde kalıcı büyüme varsa profilleme ve yeniden ölçüm gerekir. Tanılama günlüğünde sır veya kişisel veri bulunmamalı.
- JDK 21, Windows PowerShell 5.1 ve Maven Wrapper ile TR/EN test, paket ve CI yeşil olmalı. Bilinen eski kayıtların kopyaları özgünlerini bozmadan açılır, tekrar kaydetme ve bir sonraki karar eşdeğerliği kontrol edilir. Yeni yazılan kaynak dosyaları en çok 1.500 satır. Büyük mevcut sınıfı azaltırken sorumluluk ve davranış testleri birlikte taşınır.

### 6. Satışa hazırlık

Java kurulmamış temiz Windows x64 üzerinde hedef paket standart kullanıcıyla çevrimdışı başlar, ilk kararı ve kaydı tamamlar, yeniden açıp yükler. Demo yalnız Ch1 kapsamındadır. Tam sürümden demo geçişinde kayıt kaybı olmaz. Kanıtlar paket SHA-256’sına bağlanır. Tek güncel README, HANDOFF, CHANGELOG, mağaza metni, gerçek oynanış görüntüleri, fragman senaryosu ve bildirimler yayımdan önce gözden geçirilir. GDD, lisans, insan testi, imza, hesap, fiyat, push ve yayın Osman’ın kararlarıdır.

**Sürüm kimliği.** [v6.0 yerel düzeni](raporlar/V6.md) korunur. Derleme çıktıları çalışma alanında kalır. Aynı sürüm için genel görünümde bir etkin dizin ve bir oynama kısayolu tutulur. Dosya adı, Windows sürüm bilgisi, oyun başlığı ve doğrulama listesi sürüm, kanal, profil ve kaynak commit’i ile eşlenir. Aynı kimliğe sahip farklı özetler sessizce birleştirilmez. Yayın ve arşiv için ayrı dosya listeleri doğrulanır. Her iki kanalın listesi kendi dosyalarıyla tutarlı olmalıdır.

## E5. Sıra ve teslimler

Her satır ayrı oturumdur. Tümünde E3 ve E6 geçerli. Bir sonraki taşta yalnız onaylı kapsam ele alınır. Kimlik, teknik kanıt ve karar aynı belge ailesinde tutulur.

| Taş | Çalışma | Çıkış ölçütü |
|---|---|---|
| M0 • Başlangıç | E2 iddiaları, mevcut denetim, kod haritası, iki yerel ayar, paket profilleri, ekranlar, iki GPU, açılış ve dağılım. | Yeniden üretilebilir rapor, bağımsız kontroller, her eksik için somut engel ve doğrulama noktası. Üründe değişiklik yok. |
| M1 • Tasarım | AGY, GDD ve yol haritasını taslaklar. Codex son biçimi verir. Hedef oyuncu, ilk 10 dakika, karar döngüsü, sistemlerin kalması/sadeleşmesi, sanat yönü, ses kapsamı ve bütçeler karşılaştırılır. | Bölüm başına son tablosu, temel oyuncu politikası, erişilebilirlik ve donanım profili, haklar listesi, sorumlu ve kabul ölçütlü iş sırası. Osman’ın GDD onayı olmadan M2 yok. |
| M2 • Güvenlik ağı | Önce görünür ekran kimliği ve ölçüm düzeneği, gerçek motor simülasyonu, eski kayıt, dil ve görev iptali testleri. Ardından JavaFX sınıfından tek sorumluluğu küçük adımlarla ayır. | Her çıkarım öncesi ve sonrası eşdeğerlik kanıtı. TR/EN CI, yayın profili geliştirici erişim testi, yeni kaynak boyutu denetimi. Bilinen kusur envanteri küçülür, yeni regresyon yok. |
| M3 • Oynanış | Ch1/2/4’te kimlik ve sıra, sonra denge, bedel, ilk karar ve öğretim. | E4.1 dağılımları ve ulaşılabilir sonlar. Eski kayıttaki seçim kimliği korunur. Ch3/5 içerik ve stat farkı sıfır. |
| M4 • Anlatı | Kararları sabitledikten sonra kaynaklar, kurmaca ayrımı, TR düzeltme, EN dil ve sızıntı kontrolü. | E4.2 envanteri, kayıtlı istisnalar, dil testleri. Korunan bölümler için onaysız içerik müdahalesi yok. |
| M5 • Sanat ve arayüz | Önce tek temsilî sahnede harita, HUD, portre, odak ve okuma prototipi. Aynı kamerada görsel ve kare maliyeti kontrolünden sonra diğer ekranlara yay. | E4.3 matrisi, büyütülmüş yazı, klavye ve gamepad kanıtı. Motor değişikliği yok. |
| M6 • Ses | M1’de başlatılmış izin kararları ve M4’te sabitlenen metinlerle, izinli örnek üzerinde biçim, kazanç, müzik ve konuşma geçişi. Ardından bölüm matrisi. | E4.4’te olumlu oynatma ve olumsuz paket taraması birlikte yeşil. Eksik izinli içerik varsa açık kalır. |
| M7 • Performans | M0 ile aynı koşullarda darboğaz ölç, tek değişkenle iyileştir ve yeniden ölç. | E4.5 iki GPU, açılış, bir saat, çökme günlüğü, eski kayıt ve kaynak döngüleri. |
| M8 • Yayına hazırlık | Tam ticari sürüm ve Ch1 demosunu yalıt. Bildirimleri, mağaza varlıklarını, imza planını ve belgeleri hazırla. | E4.6 temiz kurulum, profil ve hak kanıtları. Adaylar yerel kalır. |
| M9 • Son doğrulama | Yeni ajanlar her bölümü her dilde baştan sona oynar. Aynı adayda başarısız adımları düzelt ve etkilenen matrisi tekrarla. | En az on tam oynama kaydı, demo kontrolü, E4 karar tablosu ve aday SHA-256 değerleri. Osman yayın izni vermeden dağıtım yok. |

Fiziksel GPU, temiz Windows, insan testi, editör ve hak sahipleri dış bağımlılıktır. M1’de sorumlu ve beklenen kanıt belirlenir. M7–M9’a kadar ertelenip son anda aranmaz. Erken ölçüm yapılabilir, yalnız son adayın kanıtı son kabule sayılır.

## E6. Kanıt, bağımsız kabul ve puanlama

**Kanıt sözleşmesi.** Her teslimin `final/raporlar/<id>.md` raporu ölçüm SHA’sını, profil ve eser özetini, veri sürümünü, yerel ayarı, yöntemi, komutu, bekleneni, gözleneni ve kalan riski içerir. Ayrıntı `final/kanit/<id>/` altında. Ölçüm SHA’sı ile rapor commit’i ayrı yazılır. Önceki SHA’nın çıktısı geçmiş karşılaştırmasıdır. Özel profil, kişisel bilgi veya erişim anahtarı kanıta girmez. Yeni sonuç eski ölçümü silmez.

**İki ayrı kontrol.** Her taş sonunda işi yapmayan AGY doğrulayıcısı en riskli iddiayı çürütmeyi dener ve başarısız örneği de kaydeder. Diğer yeni ajan yalnız açılabilir paket ve oyuncu hedefi alır. Kod, plan ve raporları okumadan oynar. Sürüm, dil, süre, ilk takılma, yanlış anlaşılan bedel, yardım ve yeniden oynama gerekçesini ayrı kaydeder. Otomatik tıklama gerçek oyuncu testi yerine geçmez. M1’de kullanılabilir sürüm üzerinde varsayımlar sınanır.

**Karar.** Codex rapor, küçük farklar ve seçili görseller üzerinden en riskli bir veya iki iddiayı tek hedefli komutla kontrol eder. Sonuçlar `GEÇTİ`, `KALDI` veya `DOĞRULANMADI`. Ölçümün doğru olması, ölçülen özelliğin hedefi sağladığı anlamına gelmez. Görev kararı `KABUL`, `DÜZELT` veya `OSMAN’A SOR`. Durumda açık kalan her maddeye sorumlu ve yeniden kontrol noktası eklenir. Hiçbir puan başarısız kabul maddesini kapatamaz.

**Kalite ölçeği.** Oynanış, anlatı ve dil, görsel ve etkileşim, ses, teknik ve ticari hazırlık ayrı değerlendirilir. M1’de her alan için sabit ağırlıklı, tek tek sınanabilir bir kontrol listesi yayımlanır. Her alan içinde ağırlıkların toplamı 100’dür. Madde ancak geçince tam ağırlığını alır. Ölçülmeyeni paydadan çıkarma. Tam kanıt yoksa puan yerine doğrulanan madde sayısı, toplam ve eksikler gösterilir. Her puan kanıt kimliğine bağlanır. 30 prototip, 50 ham, 70 sağlam bağımsız oyun, 85 ticari emsallerle yarışır. Alan puanı, kanıtlı ağırlık toplamı ile geçerli tavanın küçüğüdür. Tek bir ortalama yayımlanmaz.

| Alan | Kanıt yoksa tavan |
|---|---|
| Oynanış | Dış oyuncu testi yoksa 60 |
| Anlatı | Dış editör yoksa 75 |
| Görsel | Aynı koşullu yan yana karşılaştırma yoksa 85 |
| Ticari | İzni belirsiz varlık dağıtılıyorsa 40 ve yayın bloke |
| Teknik | Temiz Windows kurulumu doğrulanmadıysa 85 |

**Çalıştırma notu.** AGY, PowerShell 5.1’de gerçek depo kökünde `$env:JAVA_HOME = "$env:USERPROFILE\.jdks\ms-21.0.11"` ayarını kullanır. Normal test `.\mvnw.cmd -B test`, temiz paket `.\mvnw.cmd -B clean test package`, ticari profil `-Pcommercial-clean`. Temiz paket için yalıtılmış çalışma alanı kullan. TR/EN JVM parametrelerini tırnakla. Test ve kullanıcı verilerini ayır. `--auto-start`, `--auto-mode`, `--lang`, `--window-size`, `--screenshot` ve `--auto-close-ms` değerleri ile kullanılan JAR özeti her koşuda saklanır. Başlangıç komutları [tekrar kılavuzunda](kanit/M0/repro_package.md).

## E7. Ek grafik ve kalite çalışması

26 Aralık 2026’da Osman `VATAN_Grafik_ve_Kalite_Codex_AGY.txt` görevini ekledi. Belgedeki §1–8 tam uygulanır. Bu çalışma için belirtilen M4 ve M5 görevleri, doğrulama, performans ve uygun yerel adaylar birlikte yetkilidir. Dış işlemler ayrı onay gerektirir. Eski devir belgelerindeki yayın ve dal talimatları yeni sınırları aşamaz. Kodun, varlığın ve kanıtın sahibi her görevde belirlenir. Görsel karşılaştırmalar yalnız çalışan oyundan gelir.

| Sıra | Mümkün olan en erken teslim | Karar |
|---|---|---|
| G0 | Kesintisiz devir, temiz kaynakta CI girdileri, M4 genel ve dil kimlikleri | Yerel ölçüm ile GitHub Actions sonucu ayrı. Önceki sonuçlar korunur. |
| O | Sabit kayıtla aynı sahnede düzenlenmemiş kamera, görüntü ve performans | O çekiminden önce RC2 kodu, sanat veya malzeme uygulanmaz. |
| A | Mevcut 3B motorla temas, yüzey, su, siluet, atmosfer, okunurluk ve geçiş düzeltmeleri | Her aktarımın görünür sonucu ve maliyeti ölçülür. |
| B | Ch1 fermanı, konuşan portresi, Amasya odağı, kararın belgede ve dünyada geri dönüşü | Aynı karşılaştırma, gerçek girdi, 720p ve Intel bütçesi karşılanırsa yaygınlaştır. Aksi halde A ana sürüm, B ayrı yerel kıyas. |
| Denetim | İki dil ve ekran ölçeği, beş bölüm, giriş türleri, performans ve dayanıklılık | Gerçek cihaz, simülasyon ve erişilemeyen koşullar ayrı görünür. |
| Aday | Aynı kaynaktan yalıtılmış temiz tam sürüm ve yalnız ilk bölüm demosu, hak ve dosya taraması | Yerel deneme ile dağıtım onayı ayrıdır. Hiçbir dış yayın veya sürüm yükseltme yapılmaz. |

Önce Ch1 O/A/B, ardından bölümler ve ayrıntılar tek dizinde bağlanır. Her kare için kaynak commit’i, yapılandırma, GPU, piksel boyutu ve ilgili kayıt, her ölçüm için cihaz, başlatıcı ve tekrarlı ham veri saklanır. Kodda tek bir yazar kullanılır. AGY’nin diğer inceleme ve denetim görevleri ayrı kopyalarda yürür.
