# RC • Yerel Windows x64 aday denetimi

**DÜZELT · 28 Aralık 2026** · Kaynak `14a5e037dcfc585b62327ccfe357997347ee2d61`, veri 7.0.0-M4, yapı `20261228T005744Z`. Bu rapor ölçümden sonra yazıldı. Önceki `89513d1`, `1b5e7d8` ve `b996fd3` çıktıları yalnız karşılaştırma için saklandı. [Dizin](../kanit/index.html#package) · [SHA-256](../kanit/RC/packages/14a5e03/SHA256SUMS.txt)

## Kaynaktan paketlemeye

- **GEÇTİ** · Dört ayrı `git archive 14a5e03` kopyası, JDK 21.0.11, PowerShell, Maven Wrapper çevrimdışı önbellek. Özel kanıt klasörü yok. [Komutlar, sürüm, atlamalar ve test özetleri](../kanit/RC/build-14a5e03/summary.json).
- EN-US `mvnw.cmd -o -B clean verify` ve TR-TR `mvnw.cmd -o -B clean test package` ayrı JVM dil ayarlarıyla 310/310. Coğrafya, özgün değerler, senaryo yükleyici, motor ve kaynak testleri dahil. [EN](../kanit/RC/build-14a5e03/vDEn.txt) · [TR](../kanit/RC/build-14a5e03/vDTr.txt).
- `scripts/package-windows.ps1 -Offline` aynı GitSha ve BuildId ile [CommercialClean](../kanit/RC/build-14a5e03/vDC.txt) ve [DemoBuild](../kanit/RC/build-14a5e03/vDD.txt) için ayrı çalıştı. Her birinde 305 test geçti, 0 hata. Paketlerin içermediği MP3’lerle ilgili üç dosya testi ve iki oynatma testi atlandı.
- **DOĞRULANMADI** · [Aynı betiklerin önceki denetiminde](../kanit/RC/build-b996fd3/syntax.txt) C# derleyicisi başarılı. Windows Git Bash sinyal kanalı oluşturamadığı için `bash -n` başlayamadı. Linux betikleri son yeşil [Actions 19](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/actions/runs/51984013438) kaynağı `f2d8e3f` ile aynı. `14a5e03` için bu sonucu taşımıyoruz.

| Profil | Bayt | Windows EXE ve SHA-256 |
|---|---:|---|
| CommercialClean · beş bölüm | 67.460.608 | [VATAN-v7.0.0-M4-CommercialClean-14a5e03-20261228T005744Z-Windows-x64.exe](../kanit/RC/packages/14a5e03/VATAN-v7.0.0-M4-CommercialClean-14a5e03-20261228T005744Z-Windows-x64.exe) · `2a23d340daa2e7a7d62e7cefbac06af6c619ac985f10074d867fe8afcd7750fe` |
| Demo · yalnız Ch1 | 57.754.112 | [VATAN-v7.0.0-M4-Demo-14a5e03-20261228T005744Z-Windows-x64.exe](../kanit/RC/packages/14a5e03/VATAN-v7.0.0-M4-Demo-14a5e03-20261228T005744Z-Windows-x64.exe) · `8b211f071bcd0b97fdbbfd7134c531b6d3978e5f61d83c89e233d73a0e50411a` |

## İçerik ve ayrım

- **GEÇTİ** · [Paketleyiciden ayrı tarama](../kanit/RC/check_images.py) EXE içindeki ZIP’i buldu, CRC, dosya boyutu ve SHA-256 karşılaştırdı. Her iki arşivde 243 dosya çıkarılmış kopyayla eşleşti. Ürün sürümü ve profil aynı kaynağa bağlı. [Bağımlılıklar, bildirimler ve iki JAR’ın listesi](../kanit/RC/packages/14a5e03/independent-audit.json).
- Tam JAR’da 11.324 girdi ve 350 oyun sınıfı, demoda 11.178 girdi ve 246 oyun sınıfı. Demo sınıf ve veri taramasında yabancı bölüm kimliği, özel içerik veya geliştirici aracı eşleşmedi. Ortak 13 ad alanı raporda `sharedPackages` altında. Tam pakette konsol ve iki denetim sınıfı mevcut. Erişim kontrolleri fiziksel sınıf taramasından ayrı.
- [VerifyWindowsImage](../../scripts/VerifyWindowsImage.java) iki JAR’da dağıtım kilidini sınar. Demo Ch1 senaryosunu, sözlüğü ve soru bankasını açar. Diğer bölüme doğrudan erişim ve ona ait kayıt ile kontrol noktası reddedilir. Kaynak kopyası korunur.
- **GEÇTİ** · [Gerçek paket denemeleri](../kanit/RC/guards-14a5e03.json) doğrudan Ch5, akış şeması ve geliştirici parametreleriyle başladı. Menüden tam Ch1/3/5 ve demo Ch1 açıldı. Karargâhta konsol görünmedi. F12 sonrasında sahne verileri değişmedi, ilk yasal seçim T2’ye ilerledi. Demo, kopyalanan Ch5 dosyasını listelemedi, iki SHA-256 aynı kaldı.
- **KALDI** · 13 lisans metni ve üçüncü taraf bildirimleri mevcut. MP3 ve LGPL eşleşmesi sıfır. İki paket de konuşma kayıtları olmadan oluşturuldu. Üretilen ambiyans hattı, insan sesi, müzik geçişi veya kulakla kabul yerine geçmez. [Varlık ve hak kaydı](../../docs/ASSET_LICENSES.md). İmza yok. İzin gerektiren kişi ve ses kullanımı ile dış dağıtım açık.

## Çalışan paket

- **GEÇTİ** · [Başlatıcı oturumları](../kanit/RC/native-14a5e03.json). Aynı Windows makinesinde PATH yalnız sistem dizinlerini içerdi. JAVA_HOME boştu. Gömülü Java kullanıldı. Denetim için derlenen [olay gözlemcisi](../kanit/RC/lab/ReleaseCheck.java) test sürecine ayrıca yüklendi. EXE ve JAR içerikleri değiştirilmedi. Hesaplar yerine her koşuda geçici test profili kullanıldı.
- İlk çıkarma dahil ilk girdi yanıtı Intel tam 5.956 ms ve demo 6.232 ms. Beş normal tam oyun açılışı Intel 2.819 / 2.788 / 3.104 / 3.994 / 2.761 ms ve RTX 3.217 / 3.311 / 4.228 / 3.418 / 3.580 ms. EXE başlangıcından ilk otomatik girdinin gözlenen etkisine kadar. Her biri 8 saniyenin altında.
- Tam oyun ve demo ilk seçimden sonra kaydedilip yeniden başlatıldı. T2’de sahne durumu geri geldi. Demo kaydının kopyası tam oyunda aynı Ch1 değeri ve geçmişle açıldı. Tam motora özgü iki alan kendi başlangıç değerinde. [Doğrulayıcı](../kanit/RC/check_native_d.py).
- **GEÇTİ** · 1280×720 GUI, Intel TR klavye ve RTX EN fare olaylarıyla beşer bölüm ve birer demo. [12/12](../kanit/index.html#results) finale, geçmişe ve tekrar kapanışa ulaştı. Demo yeniden oynandığında seçim kimlikleri boştu. [Tam CLI](../kanit/RC/cli_vDC/summary.json) ve [Demo CLI](../kanit/RC/cli_vDD/summary.json) ters JVM yereliyle 12/12 menüye döndü ve normal kapandı. Ch3’te CLI Türkçede 65. tur Turan, İngilizcede 60. tur Parçalanma yoluydu. GUI’de de Türkçe 65, İngilizce 60. turda bitti. Aynı tuş sırası aynı karar dizisini garanti etmiyor.
- **DOĞRULANMADI** · Java hiç kurulmamış ayrı bir Windows x64 standart hesabı, fiziksel denetleyici, bağımsız ikinci ajan ve dış kullanıcılar. [Tarafsız oyuncu formu](../OYUNCU_TESTI.md). Bir sonraki dış deneme için ayrıca onay gerekir.
