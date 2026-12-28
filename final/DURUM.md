# VATAN • 29 Aralık 2026 • main

**Yerel karar DÜZELT** · [O/A/B, bölüm kareleri, oynama ve adaylar](kanit/index.html) · [41 kabul maddesi](raporlar/KAPILAR.md) · [Program](PROGRAM.md) · [Kararlar](KARARLAR.md) · [Açık kararlar](SORULAR.md)
Son yerel aday `e2ea32a` (`20261228T203631Z`) · `CI 52365212754` (`windows-latest` + `ubuntu-latest`) **yeşil**. `G2/G6` tasarım kararı, `A1/A4` dış hak/insan dinleme, `T1` donanım FPS ve `T3` OpenGL sürücü çökmesi açık (`KALDI`).

## Tamamlananlar

- 29 Aralık · Son ölçümde yedi tepe aşımı bulundu. Ch3 ve Ch5’te 18 kapanışın ve bir konuşmanın [ses seviyesi](kanit/RC/voice28/gain-adjusted/index.json) yeniden kodlama yapılmadan 1,5 dB düşürüldü. Düzeltilen dosyalar −17,9 ile −16,6 LUFS arasında, tepe en çok −2,2 dBTP. Önceki ses manifestleri kendi kanıt dizininde tutuldu.

- 29 Aralık · `e2ea32a` [TR/EN derlemeleri](kanit/RC/voice28/verified-e2ea32a/test-suites.json) ve [aynı kaynakta Windows/Ubuntu CI](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/actions/runs/52365212754) doğrulandı. 317/317. AGY ile son [üç EXE](kanit/RC/voice28/verified-e2ea32a/checked.json) ayrı incelendi. Son sesli EXE’nin içinden çıkan oyun [546 farklı kaydı](kanit/RC/voice28/verified-e2ea32a/voice-decode.csv) çözdü ve [47 son](kanit/RC/voice28/verified-e2ea32a/playback.log) müzikle birlikte başladı. O:\Vatan\VATAN-Sesli-28\index.html sayfasının [667 ses yolu](kanit/RC/voice28/verified-e2ea32a/player-handlers.json) ve seçimleri tarayıcı benzetimiyle denetlendi. Fiziksel dinleme kabulü açık.

- `e2ea32a` yeniden üretim (`20261228T203631Z`) · [SHA-256](kanit/RC/packages/e2ea32a/SHA256SUMS.txt) · `Full` (`c6be148ece99`, `546` MP3, `317/317`), `CommercialClean` (`05402d9a4ba0`, `0` MP3, `312` + `5` koşullu atlama), `Demo` (`5135b31dd9cd`, `0` MP3, `256` sınıf, `312` + `5` koşullu atlama). Üç pakette de `11` eski kayıt = `0` (`check_dub_images.py` geçti, `243` dosya, `13` lisans). `windows/*.exe` git takibinden çıkarıldı (diskte korundu, `.gitignore`'a eklendi).
- 1 saatlik soak (`soakE2ea1h`, `CommercialClean` `e2ea32a`, `soak=24,150`) · **KALDI**: `478,94 s` (~`8` dk, döngü `3/24`, `41,53 °C`) noktasında `nvoglv64.dll` (`32.0.16.2147`) `NVIDIA OpenGL Driver Error code: 3 (subcode 2)` (`0xc0000409`) ile sonlandı (`exit.txt` oluşmadı). Döngü `1–3` (`visit/decision/restore`), `anchor0..2` (`gl=205`, `RTX 5080`, `59–60 FPS`) tutarlıydı; `audit_one_hour.py` çalıştırılamadı. Kanıt: [soakE2ea1h](kanit/RC/lab/soakE2ea1h/).
- 28 Aralık ses yenilemesi · 302 eski kayıt yeniden okundu. Ch3 56 ve 65. turda eksik iki konuşma eklendi. 304 klasik sahne, korunan 195 TTS ve [47 kapanış](kanit/RC/voice28/finals.csv) toplam 546 ayrı kayıt. [313 değişim ve 49 ekleme](kanit/RC/voice28/changes.csv). AGY ve Codex, 60. turun iki ayrı sonunu müzik, anlatım ve puan raporunda ayırdı. Bölüm sınıfları değişmedi. İlk tam çözme 546/546, [ses başlatma](kanit/RC/voice28/playerTest28.log) 47/47. `33d0194` varsayılan ve `tr-TR` test `317/317`.

- Son paketler `63b6a8b` · [üç SHA-256](kanit/RC/packages/63b6a8b/SHA256SUMS.txt), [paket içerikleri](kanit/RC/packages/63b6a8b/score-audit.json), [TR/EN](kanit/RC/cli_scoreFinal28/summary.json), [Ch3 erken bitişleri](kanit/RC/early-score-final28.txt). 315/315 TR ve EN. Sesli oyunda 497 MP3 kaldı. Demo ve temiz tam oyun sıfır MP3. Dış dağıtım ve cihaz güveni ayrıca değerlendirilmeli.

- Ses geçişi · AGY’nin Ch3 erken bitiş bulguları düzeltildi. 2. turda çift müzik kaldırıldı. Teslim ve kapanışta haber metni rota müziğini başlatmaz. Terminal menüsü finali beklerken oyuncu girişi açık kalır. [6 kontrol](kanit/RC/early-score-28.txt), yalıtılmış Maven TR 315/315.

- CI · [Release Windows işi](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/actions/runs/52314537071/job/161793794194) `target` temizlenince ilk paketi kaybediyordu. `release.yml` artık her iki EXE’yi ayrı `RUNNER_TEMP` dizinlerine yazıyor. YAML yapısı, iki gerçek EXE’nin taşınmadan kopyalanması ve SHA-256 eşliği yerelde doğrulandı. Uzak yayın çalıştırılmadı.

- 6 · [Önceki müzik adayları](kanit/RC/packages/4a1cadf/SHA256SUMS.txt) · [üçlü denetim](kanit/RC/packages/4a1cadf/score-audit.json) · [61 parça](kanit/RC/music28/index.html). `Full` 497 konuşma, `CommercialClean` ve `Demo` sıfır MP3. Üçünde de 11 eski kayıt dışarıda ve 243 dosya eşleşti. [Sesli başlatma](kanit/RC/lab/fullScore28/run.txt), [demo](kanit/RC/lab/demoScore28/run.txt) ve [TR/EN](kanit/RC/cli_score28/summary.json). T3 ayrı yalıtılmış `soakScore28` koşusunda. Sonuç alınmadan tamamlandı sayılmaz.

- Ek ses kapsamı · AGY ile yazılan 61 özgün PCM parçası. 84 saniyelik ana tema, 5 bölüm, 7 rota, 42 final, 3 erken bitiş ve 3 efekt. 11 eski dosya standart paketten de çıkarıldı. JDK 21 yerel test 315/315. Eski `soakFinal28` oturumu 13. geri yüklemeden sonra kesildi, iki saatlik geçiş sayılmadı. Yeni ürün için ayrı ölçüm gerekiyor.

- 6 · `c64c902` kaynaklı `20261228T143905Z` [tam ve demo](kanit/RC/packages/c64c902/SHA256SUMS.txt). Her birinde 243 dosya ve 13 lisans, MP3 ve LGPL sıfır. Java 21 TR ve EN 312/312, iki ticari derlemede 307 + 5 koşullu atlama. Ch3 İngilizce [80 durum satırı](kanit/RC/cli_candidate28B/en3.txt) düzeldi. Windows ve Ubuntu [CI](kanit/RC/ci-c64c902.json) geçti. Tek EXE istisnası `aa88285` için kullanıldı. [508 sesin dökümü](kanit/RC/packages/c64c902/audio-source-index.csv) eski Full ile yerel girdileri eşler. İki rota aynı Ch5 sesini kullanıyor.

- 5 · Helium xhigh ile N3 karşılaştırması. [Denetim betiği](kanit/RC/compareCandidateCatalogs28.py) sekiz dosyayı tam oyun JAR’ıyla karşılaştırdı. 493 konumsal seçim ve 588 klasik seçim anahtarı var. 239 alternatif metinde tarih yok. `StoryLocalization.classicDate` boş dönerse tarih rozeti gizleniyor. Dallar arasında tarih kopyalanmadı.

- 6 · Kaynak `9c1294a`, yapı `20261228T132002Z`. [Tam oyun](../windows/VATAN-v7.0.0-M4-CommercialClean-9c1294a-20261228T132002Z-Windows-x64.exe), [iki paketin özeti](kanit/RC/packages/9c1294a/SHA256SUMS.txt), [içerik denetimi](kanit/RC/packages/9c1294a/independent-audit.json). TR ve EN 312/312. Ticari profillerin her birinde 307 geçti, 5 koşullu atlama. İkisi de 243 dosya, MP3 ve LGPL sıfır. [Tam oyun](kanit/RC/lab/miniNmt28/run.txt) beş bölümle, [demo](kanit/RC/lab/demoWin28/run.txt) tek bölümle açıldı. Ch2 kayıt geri yüklendi. [TR/EN CLI](kanit/RC/cli_candidate28/summary.json) 4/4. Uygulama Denetimi hedef cihazda henüz doğrulanmadı. İki saatlik ölçüm dizini `kanit/RC/lab/soakFinal28`.

- 5 · Amasya O/A/B koşulları eşleşti, A onaylandı. Ch1/2/4 iki dilde 195 olay kimliği eşleşti. Ch5 çadır köşeleri için yükseklik farkı ölçüldü. Windows başlatıcılarında isteğe bağlı üçlü imza ve hata tanısı eklendi. Yalıtılmış 312 test geçti, bulunamayan sertifika paketlemeyi durdurdu. Bu makinede geçerli özel anahtarlı imza sertifikası yok.

- 4 · [T1](raporlar/T1-28.md) iki kısa pil denemesi. Intel FX 45,53 → 40,08. RTX FX 82,07 → 86,73. İkisi de ürüne alınmadı. Önceki priz karşılaştırmasında bütçe karşılanmıyor.

- 3 · N1/N2. [1.431 satır](kanit/GL/literal28.json) için İngilizce karşılık var. [İki yönlü terminal koşusu](kanit/RC/cli_finN2Prod/summary.json) Ch3 ve Ch5 TR/EN, ters JVM yereliyle 4/4. [Tarama](kanit/RC/locale28.py) kaynak eşleşmesi ve kayıp ses uyarısı bulmadı. İngilizce doğrulama 312/312, ticari TR 307 ve önceden koşullu 5 atlama. İlk denemedeki Enter ve bölge hatası düzeltildi. Ch3/5 dosya farkı sıfır. Tüm GUI yolları ve iki fiziksel Windows yereli doğrulanmadı. AGY ile son adayda 76 İngilizce durum satırında `Canakkale` sözlük farkı doğrulandı. İki deneme sınırı doldu. Odaklı durum yazıcısı normal İngilizce yolda çağrılmıyor.

- 2 · [T3 kısa tanı](raporlar/T3-28.md) tamamlandı. Geçici tamponlar azaldı, toplam özel bellekte kazanç doğrulanmadı. Eşikler korunuyor. Son adayda bir saatlik tekrar bekleniyor.

- 1 · CI 52222068498, iş 161490099237. Ubuntu testindeki `cmd.exe` çağrısı yalnız Windows’ta çalışır. Diğer sistemlerde sembolik bağ aynı gerçek ve eksik alt yol denetimlerinden geçer. Windows JDK 21 yalıtılmış temiz EN verify ve TR test ayrı ayrı 310/310. WSL erişimi yok. Linux ve uzak CI sonucu açık.

- [M2-A](raporlar/M2-A.md), [M2-B](raporlar/M2-B-D1.md), [M2-C](raporlar/M2-C-D1.md), [M2-D](raporlar/M2-D.md), [M2-E](raporlar/M2-E.md), [M2-F](raporlar/M2-F.md) ve [M3](raporlar/M3.md) önceki kanıtlarıyla saklanıyor. Seçenek 1, 3A ve V7c geçerli. M0’ın 28+17 kimliği denetlenen kaynak girdisine taşındı. [Kanıt kontrolü](kanit/evidence-14a5e03.json).
- [G4](raporlar/G4.md) T44, T47, T60 ve T65 iki yol, Ch2 dört hatırlama. [GY](raporlar/GY.md) A seçildi, B yalnız yerel kıyas. Temsili iki çizim hak sahibi olunan ölçüde CC BY 4.0. [Kaynak kaydı](../docs/ASSET_LICENSES.md).
- [GL](raporlar/GL.md) son kimliği, geçmişe dönen harita, gerçekleşmiş göstergeler ve sinematik seçim onayı. 336/336 ekran eşleşti. 24/24 ayrı sinematik girişinde doğru kart ve geri dönüş. [GQ2](raporlar/GQ2.md) ek durumları kendi sürümüne ait.
- [RC](raporlar/RC.md) tam ve Ch1 demo aynı kaynak. [SHA-256](kanit/RC/packages/14a5e03/SHA256SUMS.txt). JDK 21 temiz TR/EN 310/310, iki ticari profilde ayrı ayrı 305 geçti ve beş MP3 testi atlandı. GUI 12/12, CLI 12/12, ilk seçim, T2 geri yükleme ve demo kopyası geçti. 10/10 normal açılış <8 sn.
- [GP](raporlar/GP.md) aynı 3B motorla VSync açık ve kapalı deneyleri. İki saatlik test `b996fd3` kaynağında. 24 kayıt ve ses hattı denemesi başarılı. Bu ölçüm son EXE’ye ait değil.

## GL kalan maddeler

- Codex · [28 Aralık kararları](SORULAR.md) geçerli. Başka bir çalışmada gönderilen `c64c902` kaynaklı [CI](kanit/RC/ci-c64c902.json) sonucu Ubuntu ve Windows’ta yeşil. Bu görevde push, yayın ve silme yapılmaz.
- Grafik ve JVM denetimi · Intel HIGH 60 eşiği ve RTX ULTRA %10 bütçesi karşılanmadı. T3 süreç özel belleği, ayrılan yığın ve GPU belleği sınırları aşıldı. Yerel bellek kaynağını ayrı profille, yeni adayda bir saati ölç. Eski gözlemleri silme.
- Tasarım · [GQ](raporlar/GQ.md) bağımsız tohumla dengeli politika Ch1/2/4 %68,96 / %62,70 / %69,38. Seçenekler için yeni karar olmadan dengeyi değiştirme. Yalnız Kurt için kurmay en az 10, koşul ≤8. GUI 41/42 ve CLI 40/42 kural yolu. Klasik koşul, olay veya puan değişikliği için Osman kararı gerekiyor.
- Dil ve erişim · Klasik terminalde Türkçe kalan yanıtlar, iki fiziksel Windows yereli, odak sırası, DPI, gamepad ve temiz Windows standart hesabı açık. TR/EN editörleri ve tarihçi onayı bekleniyor. [Oyuncu formu](OYUNCU_TESTI.md) hazır. Dış oyuncularla temas kurulmadı.
- Haklar · İki eski EXE imzasız ve MP3 içermiyor. Ses kategorileri ve Ch5 tercihleri kaydedildi. Dosya eşlemesi, gerçek çıkış ve dış dağıtım ayrı doğrulanır.
- Koruma · [GO](raporlar/GO.md) gerçek `.vatan/profile.json` ve üç kontrol noktasını değiştirdi. Geri alınmadı. Sonraki testler yalıtıldı. Gerçek profile erişme. Ch3/5 özgün sınıfları ve v3 aynı. Eski insan sesleri Git geçmişinde kalır. Yeni karşılıklar yalnız sesli sürüme girer. Önceden var olan ayrı RC2 çalışma ağacına dokunma.
- AGY · Kullanıcı `agy-start` ile Helium xhigh bağlantısını kurdu. İmza sırası ve tam oyun SHA-256 değeri bağımsız kontrolde doğrulandı. `aa88285` yerel commit’i yalnız tam oyun ikilisini ve özetini içerir, demo Git dışında. Push ve yayın yok.
