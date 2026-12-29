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
1. **Steamworks SDK (`steamworks4j`):** `v5.1` ile `PlatformBridge` ve çevrimdışı-güvenli `SteamPlatformBridge` soyutlama katmanı eklendi. Native `steamworks4j` + `steam_appid.txt` eklendiğinde `ACH_*` başarım kimlikleri ve Steam Cloud senkronizasyonu doğrudan bağlanabilir.
2. **Ses ve Müzik Lisans Temizliği (`-Pcommercial-clean`):** `v5.1` ile **`mvn -Pcommercial-clean package`** profili eklendi; tüm doğrulanmamış `.mp3` ve `voice/**` dosyalarını otomatik çıkarıp yalnızca telifsiz `OriginalAmbientAudio` + `UiSoundEffects` sentez motorlarını bırakır. CI iş akışı bu pakette `0` MP3 bulunduğunu doğrular.
3. **Mağaza Kapsülleri:** `docs/store/capsules/` altında tam Steam piksel ölçülerinde `460×215`, `616×353`, `231×87` ve metinsiz `1920×620` kütüphane görseli hazırdır.
4. **Ekran & Çözünürlük Desteği:** `v5.1` ile **16:10 (`2560×1600`, `1920×1200` vb.), 16:9, 21:9**, Tam Ekran / Çerçevesiz / Pencereli ve `F11` geçişi eklendi.
5. **Kod İmzalama (EV/OV Sertifika):** SmartScreen uyarısını kaldırmak için Windows dağıtımında EV/OV kod imzası (veya SteamPipe dağıtımı) uygulanmalıdır.
6. **İngilizce Yerelleştirme (`v5.2.0` → `v7.0.0-M4`):** Arayüz kromu + **Chapter 1, 2 ve 4 (195 olay / 18 final)** İngilizceye çevrilmiştir. Klasik **Ch3/Ch5 (82 olay)** için orijinal sınıfları koruyan sunum katmanı İngilizce desteği eklenmiştir (bkz. §5).
## 4. `SteamPlatformBridge` — Gerçek Entegrasyon vs Hazırlık Matrisi (`v6.0.0`)
| Özellik | Durum | Açıklama |
|---|---|---|
| Çevrimdışı güvenli başlatma / kapanış | **Gerçek** | `initialize()` / `shutdown()` çökmeden `"Offline"` yedek moda düşer; `getStatusDetail()` gerçek nedeni bildirir. |
| Başarım kimlik eşlemesi (`ACH_*`) | **Hazırlık** | Tüm `Achievement` değerleri `ACH_*` kimliklerine eşlenir; yerel bellekte izlenir. |
| `SteamUserStats.setAchievement()` / `storeStats()` | **Hazırlık (Reflection Hook, SDK Yok)** | `steamworks4j` + `steam_appid.txt` mevcutsa yansımayla çağrılır; SDK yoksa sahte başarı döndürmez (`return false`). |
| Steam Cloud (`SteamRemoteStorage.fileWrite`) | **Hazırlık (Reflection Hook, SDK Yok)** | Path-traversal korumalı yerel `~/.vatan/saves` okuma/gönderme kancası hazır; SDK yoksa no-op. |
| Gamepad (`GamepadBridge` — GLFW) | **Gerçek (Kod)** | Xbox / DualSense / Steam Input uyumlu GLFW yoklayıcısı (fiziksel kol bağlı değilken sessiz no-op). |
| `THIRD_PARTY_NOTICES.txt` | **Gerçek** | Hem standart hem `-Pcommercial-clean` JAR içinde paketlenir. |

## 5. Yerelleştirme Kapsamı (`v6.0.0`)
- **Tam 5 Bölüm İngilizce (`en`):** Arayüz kromu + **Ch1 (65), Ch2 (65), Ch3 (65), Ch4 (65), Ch5 (17) = 277 olayın tamamı** + tüm bölüm sonları + benzersiz kişisel/toplumsal epiloglar + dönem özel görevleri (`EraDispatchChallengeEngine`).
- **Klasik Bölüm Koruma Notu (`Ch3` / `Ch5`):** Kırmızı çizgi gereği orijinal `Beta V3.0` Java sınıfları (`Chapter3_*.java` / `Chapter5_*.java`) tek byte değiştirilmediğinden, İngilizce modda olay başlık/konuşmacı/tarih/özet/epilog İngilizce sunulurken ham `Cevap N:` mekanik seçenek dizeleri özgün hâliyle korunur.
