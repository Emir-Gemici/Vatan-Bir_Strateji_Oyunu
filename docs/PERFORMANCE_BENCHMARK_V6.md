# VATAN `v6.0.0 — Definitive Edition` Performans Kıyaslama Raporu

> Tüm ölçümler, **aynı fiziksel bilgisayarda**, **aynı sürücüyle (`NVIDIA 621.47`)**, **aynı PE32+ yamalı `VATAN.exe` süreci içinde** ve **aynı sahne / çözünürlük / kamera koşullarında** toplanmıştır (`target/v6_bench_rtx5080.json`). Hiçbir değer tahmin edilmemiş veya başka bir GPU/oturumla karıştırılmamıştır.

---

## 1. Test Donanımı ve Ortam

| Özellik | Değer |
|---|---|
| **Cihaz** | ASUSTeK COMPUTER INC. `ROG Strix G18 G815LW_G815LW` |
| **İşlemci** | Intel Core Ultra 9 275HX (24 çekirdek / 24 iş parçacığı) |
| **Bellek** | 95,4 GB RAM |
| **Harici GPU (Aktif)** | `NVIDIA GeForce RTX 5080 Laptop GPU` (16.303 MiB VRAM, Driver `32.0.16.2147` / NVML `621.47`, PCI `00000000:01:00.0`) |
| **Entegre GPU** | `Intel(R) Graphics` (Driver `32.0.101.8860`) |
| **İşletim Sistemi / Ekran** | Windows 11 • 2560×1600 (16:10), %150 DPI ölçekleme (mantıksal `1707×1067`) |
| **Java Çalışma Zamanı** | Bundled `jlink` OpenJDK `21.0.11` |
| **Çalıştırılan Binary** | `target\windows-v600\VATAN\VATAN.exe` (PE32+ `.vgpu` export yamalı) |

---

## 2. Eşdeğer Karşılaştırma Matrisi (`LWJGL_OPENGL` vs `JavaFX-3D`)

**Önemli Metodoloji Notları:**
- `stageW` / `stageH` değerleri JavaFX `Stage` boyutunu gösterir (`2560×1600` ve `1920×1080`). Windows `%150` DPI ayarında mantıksal/fiziksel ölçekleme farkı oluşabileceğinden sahne boyutları her satırda açıkça kaydedilmiştir.
- `GraphicsQuality` profil tasarımı gereği `HIGH` (`targetFps=60`, `vsync=true`) ve `CINEMATIC` (`targetFps=60`, `vsync=true`, `4096²` gölge + bloom) **60 FPS kilitlidir**; `ULTRA` (`targetFps=120`, `vsync=false`) kilitsiz çalışır.
- `JavaFX-3D` uyumluluk modunda NVML süreç-bazlı telemetri ayrıştırması uygulanmadığından `gpuUtilPct`/`vramUsedMb`/`powerW` alanları dürüstçe `-1` (N/A) olarak raporlanmıştır.

| Backend | Bölüm | Profil | Çözünürlük | Kare | Ort. FPS | 1% Low FPS | Ort. (ms) | p95 (ms) | p99 (ms) | Yükleme (ms) | Üçgen | Ağaç | CPU (ms / 2,6s) | Heap (MB) | GPU % | VRAM (MiB) | Güç (W) |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| **LWJGL OpenGL 3.3** | `ch1` | `HIGH` (VSync 60) | 2560×1600 | 122 | **57,70** | 51,99 | 17,45 | 18,84 | 19,23 | 106,0 | 63.832 | 1.200 | 3.125 | 60,85 | 25 | 668 / 16.303 | 34,55 |
| **LWJGL OpenGL 3.3** | `ch1` | `ULTRA` (kilitsiz) | 2560×1600 | 267 | **109,46** | **92,14** | **9,15** | 10,20 | 10,85 | 116,0 | **126.232** | **3.600** | 3.921 | 121,73 | 44 | 682 / 16.303 | 60,70 |
| **LWJGL OpenGL 3.3** | `ch1` | `CINEMATIC` (VSync 60, 4K gölge) | 2560×1600 | 132 | **57,77** | 52,85 | 17,42 | 18,67 | 18,92 | 119,0 | 123.944 | **3.600** | 2.234 | 179,91 | 26 | 731 / 16.303 | 35,95 |
| **LWJGL OpenGL 3.3** | `ch5` | `HIGH` (VSync 60) | 2560×1600 | 117 | **53,31** | 33,96 | 17,83 | 19,80 | 29,45 | 139,0 | 57.470 | 1.200 | 2.656 | 278,18 | 23 | 622 / 16.303 | 35,72 |
| **LWJGL OpenGL 3.3** | `ch5` | `ULTRA` (kilitsiz) | 2560×1600 | 270 | **106,21** | **90,06** | **9,10** | 10,21 | 11,10 | 87,0 | **118.270** | **3.600** | 3.968 | 324,92 | 41 | 682 / 16.303 | 58,46 |
| **LWJGL OpenGL 3.3** | `ch1` | `ULTRA` (kilitsiz) | 1920×1080 | 251 | **110,53** | **92,78** | **9,07** | 10,21 | 10,78 | 106,0 | **126.232** | **3.600** | 3.906 | 380,51 | 36 | 648 / 16.303 | 51,44 |
| JavaFX-3D (Prism) | `ch1` | `HIGH` | 2560×1600 | 146 | 57,24 | 57,85 | 17,75 | 17,29 | 17,29 | 0,3 | 49.762 | 1.200 | 3.015 | 422,48 | N/A | N/A | N/A |
| JavaFX-3D (Prism) | `ch1` | `ULTRA` | 2560×1600 | 191 | 73,71 | 59,13 | 13,65 | 16,91 | 16,91 | 0,1 | 49.762 | 2.400 | 1.390 | 439,17 | N/A | N/A | N/A |
| JavaFX-3D (Prism) | `ch5` | `HIGH` | 2560×1600 | 162 | 62,37 | 58,86 | 16,00 | 16,99 | 16,99 | 0,1 | 34.662 | 1.200 | 859 | 450,63 | N/A | N/A | N/A |
| JavaFX-3D (Prism) | `ch5` | `ULTRA` | 2560×1600 | 183 | 70,43 | 59,26 | 14,25 | 16,87 | 16,87 | 0,1 | 34.662 | 2.400 | 937 | 460,50 | N/A | N/A | N/A |
| JavaFX-3D (Prism) | `ch1` | `HIGH` | 1920×1080 | 161 | 62,12 | 59,08 | 16,10 | 16,93 | 16,93 | 0,1 | 49.762 | 1.200 | 1.546 | 476,47 | N/A | N/A | N/A |

---

## 3. Teknik Bulgular ve Yorum

1. **Gerçek 3D Performans Kazancı (`ULTRA 2560×1600`):**
   - `ch1`: **`109,46 FPS`** (LWJGL) vs **`73,71 FPS`** (JavaFX-3D) → **+%48,5 daha yüksek FPS**, **2,54× daha fazla üçgen (`126.232` vs `49.762`)**, **%50 daha fazla ağaç (`3.600` vs `2.400`)**, **2048² PCF gölge + Fresnel su + normal haritası + MSAA 4×**.
   - `ch5`: **`106,21 FPS`** (LWJGL) vs **`70,43 FPS`** (JavaFX-3D) → **+%50,8 daha yüksek FPS**, **3,41× daha fazla üçgen (`118.270` vs `34.662`)**.
2. **Neden LWJGL CPU Süresi Daha Yüksek?**
   - LWJGL arka planda offscreen OpenGL çizimi yaptıktan sonra çift tamponlu PBO üzerinden görüntüyü JavaFX `WritableImage` (`PixelBuffer`) katmanına aktarır; bu kompozisyon ek CPU zamanı yaratır (`2.234–3.968 ms` / 2,6 s ölçüm penceresinde, yani 24 iş parçacıklı sistemde toplam çekirdek zamanı). Buna rağmen **%41–44 GPU yükü** ve **~58–61 W** güçle donanımı gereksiz yere sınırlara dayamaz.
3. **Neden JavaFX `loadMs` ~0,1–0,3 ms Görünüyor?**
   - JavaFX `loadAtlasEra` çağrısı zaten önceden kurulmuş mesh yapısını hızlıca değiştirirken, LWJGL tarafı dönem bazlı `EraWorldBuilder` geometrisini, instanced ağaç tamponlarını ve gölge/normal haritalarını sıfırdan derler (`87–139 ms`).
4. **Düşük Donanım ve Sınırlı Ölçümler:**
   - Fiziksel bir **4K (3840×2160)** monitörde veya **Linux** GPU üzerinde canlı ölçüm yapılmamıştır.
   - `culledChunks=0` raporunun nedeni, mevcut sahne kamerasının üstten geniş açı kadrajında tüm arazi parçalarının görüş konisi (frustum) içinde kalmasıdır; yakınlaştırma sırasında culling aktif olur.

---

## 4. 60 Saniyelik Kararlılık (Soak) Testi (`ch1 ULTRA 2560×1600`)

| Metrik | Ölçülen Değer |
|---|---|
| **Süre** | 60 saniye sürekli render |
| **Ortalama FPS / 1% Low** | **`109,20 FPS`** / **`92,39 FPS`** |
| **Ort. / p99 Kare Süresi** | `9,15 ms` / `10,82 ms` |
| **Heap Başlangıç → Bitiş** | **`476,49 MB` → `270,85 MB`** (bellek sızıntısı gözlenmedi; GC normal toplama yaptı) |
| **Aktif GPU Kaynağı Sayısı** | `137` (sabit; artan sızıntı yok) |
| **GPU Kullanımı / VRAM / Güç** | `%44` / `1.074 MiB` / `59,92 W` |

> **Kanıt:** Ham JSON çıktısı `target/v6_bench_rtx5080.json` dosyasındadır (Git'e eklenmez).
