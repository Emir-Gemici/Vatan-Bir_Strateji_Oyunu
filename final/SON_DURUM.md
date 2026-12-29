# VATAN • 29 Aralık 2026 • Yerel aday f5d13ef

**Yerel test için hazır. Dağıtım kararı DÜZELT.** [41 kabul maddesi](raporlar/KAPILAR.md) içinde 12 geçti, 6 kaldı, 23 doğrulanmadı. [Görsel kanıtlar](kanit/index.html).

## Geçen kontroller

- Sesli Windows x64 oyunu `O:\Vatan\VATAN-Sesli-28\VATAN-Sesli-x64.exe`. Java gömülü. Aynı dizindeki `index.html` ile kayıtlar ayrı ayrı dinlenebilir.
- [Üç EXE ve SHA-256](kanit/RC/packages/f5d13ef/SHA256SUMS.txt) aynı kaynaktan üretildi. [Paket başına 243 dosya ve 13 lisans](kanit/RC/packages/f5d13ef/score-audit.json) doğrulandı. Demo yalnız Ch1. Ticari temiz oyun ve demoda müzik var, MP3 yok.
- [Sesli paket](kanit/RC/voice28/verified-f5d13ef/checked.json) eski 302 konuşmanın yerine Türkçe TTS kullanıyor. İki eksik replik tamamlandı. 195 önceki kayıt korundu. On bir eski müzik ve efekt tüm adaylardan çıkarıldı.
- [63 özgün parça](kanit/RC/voice28/score/index.csv) ana tema, 5 bölüm, 7 rota, 47 kapanış ve 3 efekti kapsıyor. 47 kapanışın 42’si sonuç raporu, üçü erken bitiş, ikisi Ch3’ün 60. turundaki kararlara ait.
- [546 farklı kayıt](kanit/RC/voice28/verified-f5d13ef/voice-decode.csv) çözüldü. [Bölüm medyanları](kanit/RC/voice28/verified-f5d13ef/audio-summary.json) −16,4 LUFS, en yüksek tepe −1,4 dBTP. [47 kapanışın tamamında](kanit/RC/voice28/verified-f5d13ef/tails.csv) anlatım son kareye ulaştı, menü müziği geri döndü.
- [JDK 21 testleri](kanit/RC/voice28/verified-f5d13ef/test-suites.json) yalıtılmış profillerde TR, EN ve sesli paket için ayrı ayrı 317/317 geçti. İki temiz paketin her birinde 312 geçti, 5 koşullu MP3 testi atlandı. [Ch3 ve Ch5](kanit/RC/cli_gainFinal29/summary.json) iki dilde terminalden tamamlandı.
- [Intel Full](kanit/RC/lab/intelGain29/audit.json) 1280×720 güç tasarrufunda 3.600,353 saniye çalıştı. Sıfır çökme, 24/24 kayıt dönüşü, 24/24 ses geçişi ve 25 karşılaştırmada 205 sabit GL kaynağı.

## Kalanlar ve sınırlar

- T3 açık. [Menü ölçümünde](kanit/RC/lab/intelGain29/paired-nmt.csv) özel bellek, çalışma kümesi ve kullanılan Java yığını D2 sınırını sırasıyla 7, 24 ve 5 ardışık dönüşte aştı. Kalıcı sızıntı kanıtlanmadı. T1 kare süresi hedefleri açık.
- Önceki temiz adayda [RTX OpenGL sürücüsü çöktü](../YAPILACAKLAR.md). Yeni aday RTX’te denenmedi. Ayrı GPU çalışması bu paketlere girmedi. Sürücü veya sistem ayarı değiştirilmedi.
- A1 ve A4 açık. İki temel TTS sesi kullanıldı. Seslendirme Türkçe. Yalnız örnek kayıtlar dinlendi, bütün dallar oynanmadı. Tüm sonları ayrı ses testiyle sınamak oyun içinde her sona erişilebildiğini göstermez.
- G2 ve G6 açık. Mevcut koşullarda 42 sonuçtan arayüzde 41, terminalde 40 tanesi erişilebilir görünüyor. Özgün Ch3 ve Ch5 akışına ve dengeye dokunulmadı.
- T4 için son başarılı [Windows ve Ubuntu CI](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/actions/runs/52365212754) e2ea32a kaynağına ait. Bu çalışmada push ve yayın yapılmadı.
- EXE’ler imzasız. Arkadaşın cihazındaki Uygulama Denetimi engelinin kalktığı doğrulanmadı. Temiz Windows, fiziksel DPI, oyun kumandası, hoparlör ve kulaklık karşılaştırması ile bağımsız oyuncu ve editör incelemeleri açık.

## Yalnız senin karar verebileceğin konular

- [Yalnız Kurt ve Politik Yükseliş](raporlar/M2-B-D1.md) koşullarında veya dengede değişiklik için ayrı onay gerekiyor. Mevcut karar korundu.
- Dış dağıtım, yetkili imza ve hedef cihazdaki ilke incelemesi ayrı. Uygulama Denetimi için engellenen dosyayı cihaz yöneticisi doğrulamalı.

## Sonraki sürüm

- Ayrı GPU düzeltmelerini değerlendirmek, aynı bellek sınırlarıyla karşılaştırmak ve fiziksel cihaz testlerini kapatmak. [Ayrıntılı devir](DURUM.md).
