# VATAN 5.0 — Varlık Envanteri ve Lisans Kayıt Defteri

Ticari dağıtım (Steam / itch.io / GitHub Releases) şeffaflığı için projedeki tüm veri, görsel, ses ve kod bağımlılıklarının kaynak ve lisans durumu aşağıdadır.

| Kategori | Varlık / Yol | Kaynak | Lisans / Durum | Ticari Kullanım Notu |
|---|---|---|---|---|
| **Arazi / DEM** | `src/main/resources/geo/*.bin` | NASA SRTM / GEBCO / Natural Earth 1:50m & 1:10m | Kamu Malı (Public Domain) | ✅ Güvenli (atıf önerilir). |
| **V5 Özgün Görseller** | `src/main/resources/art/vatan_keyart.jpg`, `docs/store/steam_capsule_main.png`, `art/chapters/ch1_banner.jpg`, `ch2_banner.jpg`, `ch3_banner.jpg`, `ch4_banner.jpg`, `ch5_banner.jpg`, `art/portraits/portrait_*.jpg` (9 özgün portre: `ottoman_statesman`, `ottoman_poet`, `janissary_officer`, `yildiz_statesman`, `ottoman_general`, `east_commander`, `anatolian_civilian`, `western_envoy`, `commando_officer`) | Stüdyo içi özgün üretim (`v5-cinematic`) | Proje içi özgün varlık (**15/15 müstakil illüstrasyon**) | ✅ Tamamı bağımsız, metinsiz, logosuz ve telif çakışmasızdır. Steam mağaza sayfasında yapay zekâ destekli görsel beyanı yapılmalıdır. |
| **Telifsiz Prosedürel Atmosfer** | `OriginalAmbientAudio.java` | Saf Java 16-bit 44.1 kHz PCM sentezi | %100 özgün kod | ✅ Harici örnek yoktur; YouTube/Twitch/Steam için güvenlidir (`--clean-audio` veya F10 Ayarlar). |
| **Yeni Bölüm Seslendirmeleri** | `src/main/resources/voice/ch1/*.mp3`, `ch2/*.mp3`, `ch4/*.mp3` (45 klip) | `tools/generate_chapter_voices.py` (`edge-tts` + `ffmpeg` mastering) | Üretilmiş seslendirme | ⚠️ **Kontrol gerekli:** Ticari Steam satışı öncesi `edge-tts` kullanım şartları değerlendirilmeli veya profesyonel insan seslendirmesiyle değiştirilmelidir. |
| **Arayüz Ses Efektleri** | `UiSoundEffects.java` | Matematiksel prosedürel PCM sentezi | %100 özgün kod | ✅ Güvenli. |
| **Orijinal `v3.0` Müzik & Sesleri** | `src/main/resources/*.mp3` (`secim.mp3`, `music3*.mp3`, `music5.mp3`, `geldikGidiyoruz.mp3`, `catisma.mp3`, `yenilgi.mp3`, `Chapter3_*.mp3`, `Chapter5_*.mp3`) | Orijinal `Beta V3.0` (`orijinal-v3`) mirası | **BELİRSİZ / DOĞRULANMADI** | ⛔ **KRİTİK TİCARİ UYARI:** Bu dosyaların telif/lisans belgeleri depoda mevcut değildir. **Steam veya herhangi bir ticari sürüm öncesinde** her parça için yazılı lisans kanıtı alınmalı veya lisanslı/telifsiz özgün bestelerle değiştirilmelidir. |
| **Java Bağımlılıkları** | JavaFX `21.0.5` (GPLv2+Classpath), Jackson `2.18.2` (Apache-2.0), Jansi `2.4.1` (Apache-2.0), MP3SPI/JLayer/Tritonus (LGPL-2.1) | Maven Central | Açık kaynak | ✅ LGPL/Apache/GPL+CP şartları (lisans metinleri dağıtıma eklenmelidir). |

> **Önemli İlke:** Lisansı belirsiz hiçbir ses/müzik varlığı ticari olarak temizlenmiş gibi gösterilmez.
