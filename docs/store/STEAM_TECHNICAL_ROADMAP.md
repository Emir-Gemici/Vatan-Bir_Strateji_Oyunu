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
6. **İngilizce Yerelleştirme (`v5.2.0`):** Arayüz kromu + **Chapter 1, 2 ve 4 (45 olay / 12 final)** tamamen İngilizceye çevrilmiştir. Klasik **Ch3/Ch5 (82 olay)** için uluslararası tam sürümde miras kodu koruyan ayrı bir çeviri katmanı planlanmaktadır.
## 4. `SteamPlatformBridge` — Gerçek Entegrasyon vs Hazırlık Matrisi (`v5.2.0`)
| Özellik | Durum | Açıklama |
|---|---|---|
| Çevrimdışı güvenli başlatma / kapanış | **Gerçek** | `initialize()` / `shutdown()` çökmeden `"Offline"` yedek moda düşer. |
| Başarım kimlik eşlemesi (`ACH_*`) | **Hazırlık** | Tüm `Achievement` değerleri `ACH_*` kimliklerine eşlenir; yerel bellekte izlenir. |
| Native `SteamUserStats.setAchievement()` | **Hazırlık (SDK Yok)** | `steamworks4j` ve `steam_appid.txt` projeye henüz bağlanmadı (`return false`). |
| Steam Cloud (`RemoteStorage`) | **Hazırlık (SDK Yok)** | `syncCloudSave()` sözleşme metodu hazır; yerel `~/.vatan/saves` çalışıyor. |
| Steam Input / Gamepad | **Hazırlık** | Klavye (`1–9`, `WASD`, `Space`, `C`, `F11`, `Esc`) tam çalışıyor; XInput katmanı sonraki sürümde. |
| `THIRD_PARTY_NOTICES.txt` | **Gerçek** | Hem standart hem `-Pcommercial-clean` JAR içinde paketlenir. |

## 5. Yerelleştirme Kapsamı (`v5.2.0`)
- **Tam İngilizce (`en`):** Arayüz kromu + **Chapter 1 (15 olay / 4 son), Chapter 2 (15 olay / 4 son), Chapter 4 (15 olay / 4 son)** + `en_overlays.json` özetleri.
- **Klasik Bölüm Notu (`Ch3` / `Ch5`):** Kırmızı çizgi gereği orijinal el emeği `Beta V3.0` Java sınıfları değiştirilmediğinden, İngilizce modda Ch3/Ch5 HUD/harita/stat/müzakere/epilog çerçevesi İngilizcedir ve klasik olay metni dürüstçe `"Original hand-crafted Turkish chronicle (v3.0 heritage)"` notuyla gösterilir.
