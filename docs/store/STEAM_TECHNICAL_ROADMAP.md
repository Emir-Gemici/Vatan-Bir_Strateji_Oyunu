# VATAN — Steam Teknik Yol Haritası, Rakip Analizi ve Ticari Hazırlık

## 1. Hedef Oyuncu Kitlesi
- **Birincil Kitle:** *Suzerain*, *Crusader Kings III*, *Bannerlord*, *Frostpunk* ve *Yes, Your Grace* seven, tarihî karar ağırlığı ve duygusal anlatı arayan 18–45 yaş arası strateji/interaktif kurgu oyuncuları.
- **İkincil Kitle:** Türk/Osmanlı tarihine ilgi duyan öğrenciler, öğretmenler, tarih içerik üreticileri ve yayıncılar (yüksek *Twitch/YouTube* karar tartışması potansiyeli).

## 2. Rakip Ürün Karşılaştırması
| Oyun | Güçlü Yönü | VATAN'ın Özgün Farklılaşması |
|---|---|---|
| *Suzerain* | Derin politik diyalog & devlet yönetimi | Gerçek uydu DEM 3D harekat masası, 5 farklı yüzyıl ve gerçek vs alternatif tarih karşılaştırması. |
| *Crusader Kings III* | Karakter ilişkileri & sandbox derinlik | Daha odaklanmış, el işçiliği sinematik bölümler ve 2–3 saatte tamamlanabilir yoğun hikâyeler. |
| *Detroit: Become Human* | Dallanan akış şeması & duygusal karar | Tarihî gerçeklik + WGS84/SRTM atlas + stratejik kaynak/emir katmanı. |

## 3. Steam'e Geçiş İçin Teknik Gereksinimler
1. **Steamworks SDK (`steamworks4j`):** `SteamAPI.init()`, **Steam Cloud** (`~/.vatan/saves` ve `profile.json`), **Steam Achievements** (`Achievement.java` enum değerlerinin birebir eşlenmesi) ve **Steam Input** (gamepad XInput → `WASD`, `1–9`, `Enter`, `Esc` eşlemesi).
2. **Ses ve Müzik Lisans Temizliği (Bloker):** `docs/ASSET_LICENSES.md` uyarınca orijinal `v3.0` kök MP3 dosyaları (`secim.mp3`, `music3*.mp3`, `music5.mp3` vb.) ticari çıkış öncesi yazılı lisanslanmalı veya telifsiz özgün bestelerle değiştirilmelidir.
3. **Kod İmzalama (EV/OV Sertifika):** SmartScreen uyarısını kaldırmak için Windows dağıtımında EV/OV kod imzası (veya SteamPipe dağıtımı) uygulanmalıdır.
4. **İngilizce Tam Senaryo Yerelleştirmesi:** `v5.0` UI kromu (`UiI18n`) TR/EN destekler; uluslararası Steam satışı için 127 olayın İngilizce edebi çevirisi ayrı bir yerelleştirme paketi olarak hazırlanmalıdır.
5. **Önerilen Fiyatlandırma & Demo:** Ücretsiz **`VATAN: Prologue`** demosu (`--demo`, Ch1 tam oynanabilir) + tam oyun için Türkiye'ye uyarlanmış yerel fiyat ve uluslararası **$9.99–$12.99** indie bandı.
