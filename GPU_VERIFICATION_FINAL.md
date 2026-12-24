# VATAN `v6.0.0-RC` — GPU Yönlendirme Doğrulama Raporu (`GPU_VERIFICATION_FINAL.md`)

**Kaynak Dal / Commit:** `v6-definitive` (`63128f5`)
**Test Donanımı:** ASUS ROG Strix G18 G815LW • Intel Core Ultra 9 275HX • **NVIDIA GeForce RTX 5080 Laptop GPU** (`16303 MiB`, Sürücü `621.47` / Windows `32.0.16.2147`) + **Intel(R) Graphics** (`OpenGL 3.3.0 - Build 32.0.101.8860`) • 95,4 GB RAM • Windows 11 • `2560×1600` (16:10, %150 DPI).
**Doğrulama Yöntemi:** Tüm sonuçlar gerçek **OpenGL 3.3 Core** render context (`glGetString(GL_VENDOR/GL_RENDERER/GL_VERSION)`) + **NVML** telemetrisi üzerinden kaydedilmiştir; yalnızca adaptör listesiyle başarı sayılmamıştır.

---

## 1. Native PE `.vgpu` Export Doğrulaması (`scripts/package-windows.ps1` + `LoadLibraryExW`)
Her 3 RC paketinde de birincil `VATAN.exe` `NvOptimusEnablement=1` ve `AmdPowerXpressRequestHighPerformance=1` export'larını taşırken, güç tasarrufu barındırıcısı `VATAN-PowerSave.exe` kasıtlı olarak yamasız bırakılmıştır (`POWERSAVE_OK`):

| Paket | `VATAN.exe` Exports | `VATAN-PowerSave.exe` | Çıkarma Bütünlüğü |
|---|---|---|---|
| `VATAN-v6.0.0-Definitive-RC-Windows-x64.exe` | `NvOptimusEnablement=1`, `AmdPowerXpressRequestHighPerformance=1`, `jvmLauncherGetAPI=OK` | `unpatched` (`POWERSAVE_OK`) | Doğrulandı |
| `VATAN-v6.0.0-CommercialClean-RC-Windows-x64.exe` | `NvOptimusEnablement=1`, `AmdPowerXpressRequestHighPerformance=1`, `jvmLauncherGetAPI=OK` | `unpatched` (`POWERSAVE_OK`) | Doğrulandı (`MP3=0`, `LGPL=0`) |
| `VATAN-v6.0.0-Demo-RC-Windows-x64.exe` | `NvOptimusEnablement=1`, `AmdPowerXpressRequestHighPerformance=1`, `jvmLauncherGetAPI=OK` | `unpatched` (`POWERSAVE_OK`) | Doğrulandı (`MP3=0`, `LGPL=0`) |

---

## 2. Gerçek Paketlenmiş EXE & Uygulama İçi GPU Doğrulama Matrisi (`63128f5`)
Java'sız ortam simülasyonu (`JAVA_HOME=""`, `PATH="C:\Windows\system32;C:\Windows"`) ile gerçek tek-EXE'lerden ve çıkarılmış ikiliden alınan **canlı OpenGL bağlam** kayıtları:

| Senaryo / Probe | Mod | İstenen Adaptör | Gerçek `GL_RENDERER` | Grafik API / Sürücü | Eşleşme | VRAM | Güç / Sıcaklık |
|---|---|---|---|---|---|---|---|
| `definitive_rc_javafree` (tek EXE, Ch1) | `AUTO_DGPU` | RTX 5080 Laptop GPU | **`NVIDIA GeForce RTX 5080 Laptop GPU/PCIe/SSE2`** | `OpenGL 3.3.0 NVIDIA 621.47` | **`True`** | `462 / 16303 MiB` | `36,04 W` / `49 °C` |
| `commercial_rc_javafree` (tek EXE, Ch1) | `AUTO_DGPU` | RTX 5080 Laptop GPU | **`NVIDIA GeForce RTX 5080 Laptop GPU/PCIe/SSE2`** | `OpenGL 3.3.0 NVIDIA 621.47` | **`True`** | `462 / 16303 MiB` | `34,82 W` / `49 °C` |
| `demo_rc_javafree` (tek EXE, Ch1) | `AUTO_DGPU` | RTX 5080 Laptop GPU | **`NVIDIA GeForce RTX 5080 Laptop GPU/PCIe/SSE2`** | `OpenGL 3.3.0 NVIDIA 621.47` | **`True`** | `462 / 16303 MiB` | `34,54 W` / `50 °C` |
| `ext_ch3_final` (Ch3 1914) | `AUTO_DGPU` | RTX 5080 Laptop GPU | **`NVIDIA GeForce RTX 5080 Laptop GPU/PCIe/SSE2`** | `OpenGL 3.3.0 NVIDIA 621.47` | **`True`** | `458 / 16303 MiB` | `34,53 W` / `50 °C` |
| `ext_ch5_final` (Ch5 Hakkâri) | `AUTO_DGPU` | RTX 5080 Laptop GPU | **`NVIDIA GeForce RTX 5080 Laptop GPU/PCIe/SSE2`** | `OpenGL 3.3.0 NVIDIA 621.47` | **`True`** | `457 / 16303 MiB` | `34,50 W` / `50 °C` |
| `ext_director_final` (Sinematik Diyalog) | `AUTO_DGPU` | RTX 5080 Laptop GPU | **`NVIDIA GeForce RTX 5080 Laptop GPU/PCIe/SSE2`** | `OpenGL 3.3.0 NVIDIA 621.47` | **`True`** | `462 / 16303 MiB` | `32,77 W` / `51 °C` |
| `ext_cinematic_final` (`CINEMATIC`, 4K gölge) | `AUTO_DGPU` | RTX 5080 Laptop GPU | **`NVIDIA GeForce RTX 5080 Laptop GPU/PCIe/SSE2`** | `OpenGL 3.3.0 NVIDIA 621.47` | **`True`** | `546 / 16303 MiB` | `38,45 W` / `51 °C` |
| `ext_powersave_final` (`--gpu-mode=POWER_SAVING`) | `POWER_SAVING` | `Intel(R) Graphics` | **`Intel(R) Graphics`** | `OpenGL 3.3.0 - Build 32.0.101.8860` | **`True`** | N/A (`-1`) | N/A (`-1`) |

> **Süreç Notu:** `WindowsLauncher.cs`, `--gpu-mode=POWER_SAVING` verildiğinde veya `~/.vatan/profile.json` içinde `gpuPreference: "POWER_SAVING"` kayıtlı olduğunda doğrudan yamasız `VATAN-PowerSave.exe`'yi başlatır; varsayılan `AUTO_DGPU` / `HIGH_PERFORMANCE` modunda `.vgpu` yamalı `VATAN.exe` çalıştırılır. Testlerin tamamı gerçek render bağlamını açan alt süreçte doğrulanmıştır.

---

## 3. Dürüst Kapsam Sınırları
- **Doğrulanan:** NVIDIA Optimus (`RTX 5080 Laptop GPU` + `Intel(R) Graphics`), `AUTO_DGPU`, `POWER_SAVING`, Java-free 3 RC EXE ve 4 uygulama içi mod.
- **Bu makinede fiziksel olarak test EDİLEMEYEN:** AMD hibrit grafik (`AmdPowerXpressRequestHighPerformance`), Intel Arc harici GPU, çoklu dGPU manuel pinleme (`OpenGL 3.3` tek adaptör sınırı nedeniyle arayüzde uyarı notuyla açıklanır) ve canlı Linux `PRIME`/`DRI_PRIME` oturumu.
- **F11 Tam Ekran & Ayar Değişimi / Yeniden Başlatma:** Uygulama içi kalite geçişleri (`HIGH`→`ULTRA`→`CINEMATIC`) benchmark koşusunda ve soak testinde aynı RTX 5080 context üzerinde stabil kaldı. `WindowsLauncher.cs` profil tercihini her açılışta okur.
- **Sistem Ayarı Değişikliği:** Windows Kayıt Defteri, BIOS, sürücü veya güç/uyku planlarında hiçbir kalıcı değişiklik **yapılmamıştır**.
