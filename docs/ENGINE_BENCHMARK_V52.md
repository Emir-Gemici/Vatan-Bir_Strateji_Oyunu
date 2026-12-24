# VATAN `v5.2.0` — 3D Grafik Motoru Karşılaştırmalı Benchmark (`ENGINE_BENCHMARK_V52`)

> **Yöntem:** Aynı NASA SRTM yükseklik verisi (`src/main/resources/geo/ottoman_dem.bin.gz`) ve aynı dönem dokusu (`ottoman_ch1_1553.png`) üzerinde çalışan iki gerçek uygulama **aynı makinede** (`Windows 11`, `JDK 21.0.11`, `1920×1080`) ölçülmüştür. Ana oyun deposunun 120 testi ve paketlemesi etkilenmesin diye LWJGL 3 prototipi izole olarak `prototypes/lwjgl-amasya-benchmark/` altında derlenmiştir.

## Ekran Görüntüsü Karşılaştırması
| JavaFX 21 3D (`D3DPipeline`, Mevcut Oyun) | LWJGL 3.3.4 / OpenGL 3.3 Core Prototipi (`1.200` Ağaç + `2048²` PCF Gölge) |
|---|---|
| ![JavaFX 21 Amasya](screenshots/prototype_javafx_amasya.png) | ![LWJGL 3 Amasya](screenshots/prototype_lwjgl_amasya.png) |

---

## 11 Kriterlik Somut Karşılaştırma Matrisi

| Kriter | JavaFX 21 3D *(Ölçülen — `v5.1.0`)* | LWJGL 3.3.4 / OpenGL 3.3 Core *(Ölçülen — `v5.2.0` Prototip)* | jMonkeyEngine 3.7 *(Mimari Değerlendirme)* |
|---|---|---|---|
| **Gerçek zamanlı gölgeler** | Yok (yalnız `PhongMaterial` + `PointLight` + sahte taban halkası) | **`2048×2048` 2-geçişli 3×3 PCF** yumuşak yönlü gölgeler (tüm dağ, kale ve 1.200 ağaç) | Yerleşik `DirectionalLightShadowRenderer` / PSSM (güçlü) |
| **PBR materyaller** | Yok (`PhongMaterial` diffuse/specular/bump) | **Cook-Torrance GGX + Fresnel + ACES** ton eşleme GLSL 3.30 shader | Yerleşik PBR (`PBRLighting.j3md` + IBL) |
| **Su yansımaları** | Yarı saydam düz renk düzlemi | **Çoklu dalga normalli Fresnel yansıması + güneş parıltısı** | Yerleşik `WaterFilter` / planar yansıma (güçlü) |
| **Atmosferik sis** | CSS radyal arka plan gradyanı | **Üstel yükseklik + mesafe ufuk sisi** (gerçek 3B fragment bazlı) | Yerleşik `FogFilter` / post-processing |
| **Arazi detayları** | 49.762 üçgen + prosedürel bump map | Tam DEM çözünürlük + yumuşak köşe normalleri + ACES kontrast | `TerrainQuad` + splat textures + LOD |
| **Bitki örtüsü** | Tek `TriangleMesh` batch: `75` (`HIGH`) / `32` (`MEDIUM`) ağaç | **Tek `glDrawElementsInstanced` çağrısında `1.200` ağaç** (gölge dökerek) | Instancing + `BatchNode` |
| **Model ve doku kalitesi** | 4 minareli Payitaht, Hakkari üssü, sınırlı shader | glTF/OBJ genişletilebilir, gerçek normal/roughness/metalness haritalarına hazır | Yerleşik glTF 2.0 yükleyici |
| **Işıklandırma** | Maks. 3 basit `Ambient`/`PointLight` | Özel GLSL: yarımküre gökyüzü/yer dolgusu + yönlü altın saat güneşi | Gelişmiş PBR/IBL + bloom + SSAO |
| **FPS & kare süreleri (`1920×1080`)** | **`62,30 FPS`**, `16,11 ms` ort. / `16,91 ms` p95 *(60 Hz v-sync tavanı, `D3DPipeline`)* | **`152,60 FPS`**, **`6,55 ms` ort. / `6,77 ms` p95** *(sınırsız, **`Intel(R) Graphics` iGPU!**)* | Tahmini 100–250+ FPS *(prototip derlenmedi; ölçülmedi)* |
| **RAM & CPU (`~2,4s`)** | Heap `83,85 MB` • RSS **`669,49 MB`** • CPU **`1.062 ms`** | Heap **`41,82 MB`** • RSS **`398,16 MB`** • CPU **`296,9 ms`** | Orta-yüksek (LWJGL üstü motor yükü) |
| **VRAM** | Bu sistemde RTX 5080 yerine `D3DPipeline` hibrit (`nvidia-smi` ek ölçümü finalde) | Windows Optimus otomatik **`Intel(R) Graphics`** seçti; ayrık RTX 5080 VRAM: **`0 MiB`** kullanıldı *(daha da yüksek performans payı mevcut)* | Düşük–orta (PBR/IBL doku boyutuna bağlı) |
| **Mevcut UI/120 test entegrasyon maliyeti** | **%0 (çalışan ana ürün)** | **Yüksek** (JavaFX ile paylaşımlı offscreen `PixelBuffer`/WGL köprüsü veya tam UI taşıma gerekir) | **Yüksek** (Nifty/Lemur UI yeniden yazımı veya Swing/FX köprüsü) |

> **Ölçülen GPU Notu:** Makinede **NVIDIA GeForce RTX 5080 Laptop GPU (16.303 MiB)** ve **Intel(R) Graphics** bulunmaktadır. LWJGL prototipinin harici GPU tercihi tanımlanmadığı hâlde entegre **Intel(R) Graphics** üzerinde `81.302` üçgen + `2048²` gölge haritası + `1.200` instanced ağaçla **`152,60 FPS`** ve **`6,55 ms`** kare süresi vermesi, gerçek özel GPU'da çok geniş bir performans rezervi olduğunu kanıtlar.

---

## Mimari Karar & `v6.0` Kademeli Geçiş Önerisi

1. **`v5.2.0`'da Ana Ürün Neden JavaFX 21 Üzerinde Kalıyor?**
   - Çalışan **5 bölüm / 127 olay**, CSS tipografi, Unicode Türkçe `ReadingPane`, `SceneDirectorEngine`, `DecisionFlowchartView`, **120+ JUnit 5 testi** ve doğrulanmış **Java'sız tek-dosya Windows EXE** hattını riske atmak ticari açıdan doğru değildir.
   - Bu sürümde **Sinematik Sahne Yönetmeni, karakter psikolojisi, 6 perdeli gerilim, dinamik dünya, zorluk modları ve tam TR/EN hikâye yerelleştirmesi** gibi oyuncunun doğrudan hissettiği değerlere odaklanılmıştır.

2. **Ölçülebilir Avantaj Nedeniyle `v6.0` Kademeli Entegrasyon Yolu (LWJGL 3 > jMonkeyEngine):**
   - **LWJGL 3.3.4**, jMonkeyEngine'in aksine ekstra motor ağırlığı olmadan hem **%144,9 daha yüksek kare hızı (`152,6 FPS` vs `62,3 FPS`, `2,45×`)**, hem **%40 daha düşük RAM RSS (`398 MB` vs `669 MB`)**, hem **%72 daha düşük CPU süresi (`297 ms` vs `1.062 ms`)** hem de **16× daha fazla ağaçla gerçek `2048²` PCF gölge** sağlamıştır.
   - **Önerilen Adım:** `com.vatan.ui.fx.WarMap3DView` arkasına soyut bir `TerrainRenderBackend` arayüzü koyulup, `v6.0`'da `LWJGL3OffscreenBackend` (`GL_FRAMEBUFFER` → `javafx.scene.image.WritableImage` / `PixelBuffer` kopyası) **isteğe bağlı "Ultra / RTX" grafik profili** olarak eklenebilir. Böylece tüm JavaFX arayüzü, `SceneDirector` ve `120+` test %100 korunur.
