# VATAN `v6.0.0 — Definitive Edition` Grafik Motoru Teknik Analizi

Bu belge, `v5.2.0` içinde prototip olarak doğan LWJGL 3.3.4 hattının `v6.0.0` sürümünde nasıl birincil üretim 3D grafik motoruna dönüştürüldüğünü ve güvenli JavaFX 3D uyumluluk modunun nasıl korunduğunu özetler.

---

## 1. Soyutlanmış Renderer Mimarisi (`com.vatan.graphics`)

Oyun mantığı (`ScenarioEngine`, `CharacterPsychologyEngine`, `WorldDynamicsEngine`), Save/Load sistemi ve JavaFX HUD katmanı grafik motorundan tamamen bağımsızdır.

```text
WarMap3DView (JavaFX Node + Etkileşim/Pin Tıklama)
   └── MapRendererBackend (arayüz)
         ├── LwjglOffscreenRenderer  [Birincil: OpenGL 3.3 Core, GLFW gizli pencere]
         │     ├── EraWorldBuilder         (5 dönem için özgü mimari, arazi, gemiler, dağ fenerleri)
         │     ├── FrustumCuller           (Görüş konisi dışındaki chunk'ları eler)
         │     ├── GpuResourceRegistry     (5 ayrı yaşam döngüsü havuzu, try/finally güvenli temizlik)
         │     └── ShaderProgramCache      (GL41 binary program cache + sürüm/sürücü anahtarı)
         └── JavaFx3DCompatRenderer   [Güvenli fallback: JavaFX Prism D3D/ES2]
```

**Seçim politikası (`RendererBackendType`):**
- `AUTO`: Önce `LWJGL_OPENGL` başlatılır; sürücü/bağlam hatası olursa otomatik ve sessizce `JAVAFX_COMPAT` moduna düşer (`fallbackReason` F3 telemetrisinde gösterilir).
- `LWJGL_OPENGL` / `JAVAFX_COMPAT`: Kullanıcı tarafından `F10 → Ekran & GPU` veya `--renderer=lwjgl|javafx` ile zorlanabilir.

---

## 2. LWJGL OpenGL 3.3 Core Hattı

- **Gerçek Zamanlı Gölgeler:** `512²`–`4096²` derinlik haritası + 3×3 PCF yumuşak gölgeleme (`GraphicsQuality` profiline göre ölçeklenir).
- **Malzeme ve Yüzey Detayı:** Prosedürel normal haritaları (`0,62` kontrast), roughness/metalness yaklaşımı, yükseklik ve eğime bağlı kaya/kar/bozkır/orman karışımı.
- **Atmosfer ve Su:** Döneme göre değişen gün ışığı yönü, sis/atmosferik perspektif, Fresnel yansımalı altın/mavi dalgalı su yüzeyi; `ch4` Doğu Anadolu kar fırtınası ve `ch5` Hakkari gece karakol/fener atmosferi.
- **Instanced Rendering:** `0` (`POTATO`) ile `3.600` (`ULTRA`/`CINEMATIC`) arası ağaç/bitki örtüsü tek draw-call instancing ile çizilir.
- **Donanım MSAA:** `glRenderbufferStorageMultisample` + `glBlitFramebuffer` (eksik FBO durumunda güvenli cleanup).
- **Sıfır Per-Frame Çöp Tahsisi & Yarışsız Kompozisyon:**
  - Çift tamponlu PBO okuma + **değişmez `FrameTarget` kaydı** sayesinde `D3DTexture.update` sırasında oluşan tampon pozisyonu yarışı ortadan kaldırıldı.
  - `RGB8`/`R8` doku yüklemelerinde `GL_UNPACK_ALIGNMENT = 1` zorlanarak satır kayması (stride skew) engellendi.
  - `glUnmapBuffer` çağrıları `try/finally` bloğuna alındı.
- **Döneme Özgü 3D Dünya (`EraWorldBuilder`):**
  - `ch1` (1541–1553): 4 minareli Payitaht, Amasya kalesi/konakları, klasik Osmanlı ahşap/kadırga siluetleri.
  - `ch2` (1876–1908): Yıldız Sarayı / geç Osmanlı taş mimarisi, buharlı/zırhlı gemiler.
  - `ch3` (1912–1922): Balkan/Cihan Harbi tabya-siper mevzileri, buharlı/zırhlı donanma.
  - `ch4` (1919–1921): Yalnızca Doğu Anadolu merkezlerinde karla kaplı siyah bazalt Erzurum/Kars tabyaları.
  - `ch5` (1993–1995): Hakkari alpine beton karakollar, helipad ve gece görüş fenerleri.
  - Denetçi düzeltmesi: Deniz koordinatlarına (`"Akdeniz"`) yanlışlıkla kale dikilmesi engellendi, gemi projeksiyonları doğrudan `DigitalTwinTerrainLoader` koordinatlarına bağlandı, geçersiz yol anahtarları filtrelendi.

---

## 3. Altı Grafik Profili (`GraphicsQuality`)

| Profil | Arazi Stride | Gölge Haritası | Ağaç | Parçacık | MSAA | Render Ölçeği | Hedef FPS | VSync |
|---|---:|---:|---:|---:|---:|---:|---:|---|
| `POTATO` | 4 | 0 | 0 | 0 | 0× | %70 | 30 | Açık |
| `LOW` | 3 | 512² | 250 | 120 | 0× | %85 | 30 | Açık |
| `MEDIUM` | 2 | 1.024² | 600 | 300 | 2× | %100 | 60 | Açık |
| `HIGH` *(varsayılan)* | 1 | 2.048² | 1.200 | 600 | 2× | %100 | 60 | Açık |
| `ULTRA` | 1 | 2.048² | 2.400 *(×1,5)* | 1.200 | 4× | %100 | 120 | Kapalı |
| `CINEMATIC` | 1 | 4.096² | 3.200 *(×2,0)* | 2.000 | 4× | %100 | 60 | Açık *(Bloom)* |

---

## 4. Kaynak Yönetimi ve Bilinen Küçük İyileştirme Fırsatları

- **`GpuResourceRegistry`:** `LinkedHashSet` sırasıyla ve `try/finally` sarmalıyla VAO/VBO/FBO/doku/shader sızıntılarını önler; 60 saniyelik soak testinde `activeGpuResources = 137` sabit kaldı.
- **`GamepadBridge` Uyumu:** GLFW ortak başlatma/kapatma yaşam döngüsü `GamepadBridge.setGlfwActive(true/false)` ile senkronize edildi.
- **Dürüst Kalan Mikro İyileştirmeler:**
  1. `glGetUniformLocation` ID'lerinin sahne başında önbelleğe alınması CPU süresini birkaç yüz mikrosaniye daha azaltabilir (şimdilik `RTX 5080` üzerinde ~109 FPS ile darboğaz oluşturmadığından ertelenmiştir).
  2. `ShaderProgramCache` `.bin` ve `.fmt` dosyalarının tek atomik kapsayıcıda birleştirilmesi disk dosya sayısını yarıya indirebilir.
  3. **Görsel İnceleme Notu (Dürüst Bildirim):** `GL_POINTS` parçacıkları (`ch1`/`ch3` kıvılcım, `ch4`/`ch5` kar) mevcut shader'da dairesel alfa düşüşü yerine kare nokta olarak çizilmektedir; ayrıca `ch3` geniş açı kadrajında `"Suriye • 25/25"` etiketi sağ kenardaki hâkimiyet panelinin arkasına kısmen temas etmektedir. Sonraki sanat cilası yamasında (`v6.0.1`) yumuşak yuvarlak parçacık ve dinamik etiket kenar payı eklenmesi önerilir.
  4. **Sınır Notu:** LWJGL hattı şu an OpenGL 3.3 Core kullanır; gerçek Vulkan çizim hattı (RTX ray tracing / DLSS vb.) bu sürümün kapsamında değildir (Vulkan yalnızca GPU keşfinde `GpuDiscoveryService` tarafından kullanılır).
