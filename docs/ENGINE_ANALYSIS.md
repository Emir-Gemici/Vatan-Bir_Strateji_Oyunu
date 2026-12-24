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

## 3. Mimari Karar (`v5.0` → `v5.1`)
**Çalışan, test edilmiş ve 62 FPS veren projeyi gerekçesiz baştan yazmıyoruz.** `v5.1` ile **JavaFX 21** üzerinde hem görsel devrim hem ölçülü CPU düşüşü sağlandı:
1. **Tek çizim çağrılı toplu `TriangleMesh` ormanlar (`75` HIGH / `32` MEDIUM / `0` LOW) & tarihî yollar** ve **mesafe LOD kırpması** (`camDistance.getZ() > -1180`).
2. **Obsidiyen & ceviz kaide**, yarı saydam derin deniz düzlemi, **4 minareli Payitaht**, **Hakkari radom + helipad üssü**, ve **tüylü arazi eteği** (`Math.pow(h, 0.90)`).
3. **`v5.0` vs `v5.1-a` ölçülen `--perf-probe` (`D3DPipeline`, Win 11, JDK `21.0.11`):**
   - `Ch1 MEDIUM`: `1234 ms` CPU → **`453 ms`** (`--clean-audio`, **-%63**)
   - `Ch1 HIGH`: `1015 ms` CPU → **`890 ms`** (`--clean-audio`) / **`953 ms`** (varsayılan), `62,72 FPS`, `16,00 ms` ort., `16,79 ms` p95, `74,75 MB` heap
   - `Ch5 HIGH`: `62,12 FPS`, **`609 ms`** CPU (varsayılan) / **`625 ms`** (`--clean-audio`)
4. **8 saniyelik önceden üretilmiş döngüsel PCM tamponu** (`OriginalAmbientAudio`) ve `crisisLight.setLightOn(c >= 0.35)` ile gereksiz çerçeve başı yükler kaldırıldı.

## 4. Gelecek `v6.0` Kademeli Geçiş Yolu (Gerekirse)
Eğer ticari çıkış öncesi tam **PBR materyaller, gerçek dinamik gölge haritaları, hacimsel sis veya iskelet animasyonlu 3D karakter sahneleri** zorunlu hâle gelirse:
1. Oyun çekirdeği (`com.vatan.engine`, `gameplay`, `save`, `profile`, `chapters`) zaten **`GameUI` arayüzüyle UI'dan ayrılmış durumdadır**.
2. Bu aşamada jMonkeyEngine 3 (veya Godot/C# köprüsü) yalnızca bir `RenderBackend` olarak `GameUI`'a bağlanabilir; 127 olay, senaryolar, sesler ve testler aynen korunur.
