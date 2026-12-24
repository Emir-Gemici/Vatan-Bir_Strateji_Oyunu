# VATAN — 3D Grafik Motoru Değerlendirmesi ve Yol Haritası

## 1. Mevcut Altyapı: JavaFX 21 3D (`com.sun.prism.d3d.D3DPipeline`)
**Ölçülen gerçek performans (`v4.8.0`, Windows 11, JDK `21.0.11`, JavaFX `21.0.5`):**
- `Ch1 LOW` (5.640 üçgen): `31,47 FPS` (30 cap), `132,92 MB` heap
- `Ch1 MEDIUM` (12.600 üçgen): `62,44 FPS`, `16,11 ms` ort., `115,24 MB` heap
- `Ch1 HIGH` (49.762 üçgen): **`62,75 FPS`**, `16,00 ms` ort., `16,90 ms` p95, `781 ms` CPU, **`0,04 ms`** önbellekli arazi
- `Ch5 HIGH` (34.662 üçgen): `62,13 FPS`, `16,44 ms` ort., `46,37 ms` ilk yükleme
- Tepe OS RSS: **`678,14 MB`**

---

## 2. Motor Karşılaştırması

| Kriter | JavaFX 21 3D *(Mevcut)* | jMonkeyEngine 3.7 | LWJGL 3 (Özel OpenGL/Vulkan) |
|---|---|---|---|
| **Mevcut 127 olay / UI uyumu** | **%100 yerel** (tek kod tabanı) | UI yeniden yazımı gerekir (Nifty/Lemur) | Tüm UI sıfırdan yazılır (ImGui/Skija) |
| **Geliştirme Riski (v5.0)** | **Düşük** — 72 test & EXE korunur | Yüksek (haftalarca regresyon riski) | Çok yüksek (tam yeniden yazım) |
| **Tipografi & Anlatı Paneli** | **Çok güçlü** (CSS, Unicode TR, `ReadingPane`, `Flowchart`) | Zayıf-Orta (özel bitmap font işçiliği) | Özel metin motoru gerekir |
| **Işık / Gölgelendirme / PBR** | Sınırlı (`PhongMaterial` + `bumpMap` + `PointLight`, gerçek gölge haritası & custom GLSL yok) | **Güçlü** (PBR, gölge haritası, post-processing, sis) | **Maksimum** (her türlü shader & ışık) |
| **Paketleme (Tek Windows EXE)** | **Doğrulanmış** (`jlink` + `jpackage` + `csc`) | Orta (ek native DLL'ler) | Orta (platform başına native seti) |

---

## 3. Mimari Karar (`v5.0`)
**Çalışan, test edilmiş ve 62 FPS veren projeyi gerekçesiz baştan yazmıyoruz.** `v5.0` için **JavaFX 21** üzerinde kalarak görsel sıçramayı en yüksek verimle sağlıyoruz:
1. Gerçek DEM gradyanlarından üretilen prosedürel **`bumpMap`** (sıfır ek üçgen maliyetiyle keskin dağ kabartıları).
2. Döneme duyarlı **atmosferik gökyüzü/sis gradyanı** ve sinematik kenar vinyeti.
3. Oyuncak silindirler yerine **taş/bronz dokulu kaleler**, zemin temas gölgeleri ve sadeleşmiş altın zemin halkaları.
4. **Özgün yağlıboya *key art*, 5 bölüm afişi ve 9 tarihsel karakter portresi** — anlatısal atmosferde en büyük algılanan kalite artışı.

## 4. Gelecek `v6.0` Kademeli Geçiş Yolu (Gerekirse)
Eğer ticari çıkış öncesi tam **PBR materyaller, gerçek dinamik gölge haritaları, hacimsel sis veya iskelet animasyonlu 3D karakter sahneleri** zorunlu hâle gelirse:
1. Oyun çekirdeği (`com.vatan.engine`, `gameplay`, `save`, `profile`, `chapters`) zaten **`GameUI` arayüzüyle UI'dan ayrılmış durumdadır**.
2. Bu aşamada jMonkeyEngine 3 (veya Godot/C# köprüsü) yalnızca bir `RenderBackend` olarak `GameUI`'a bağlanabilir; 127 olay, senaryolar, sesler ve testler aynen korunur.
