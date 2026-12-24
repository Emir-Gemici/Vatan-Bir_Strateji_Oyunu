# VATAN `v6.0.0 — Definitive Edition` GPU Yönlendirme Doğrulama Raporu

## 1. Çözülen Kök Sorun

`v5.2.0` ve öncesi sürümlerde, **NVIDIA Optimus** hibrit sistemde (Intel Core Ultra 9 275HX + **RTX 5080 Laptop GPU**), dış başlatıcı hangi dili kullanırsa kullansın gerçek JVM/OpenGL/D3D render sürecini barındıran `jpackage` yerel çalıştırıcısı (`VATAN.exe`) üzerinde yüksek performans GPU export sembolleri bulunmadığından Windows sürücüleri oyunu varsayılan olarak **Intel(R) Graphics** entegre GPU'suna yönlendiriyordu.

**Temel ilke:** Kullanıcı onayı olmadan Windows Kayıt Defteri (`UserGpuPreferences`) veya sürücü ayarlarına **dokunulmamıştır**.

---

## 2. Uygulanan Çift-Ana Bilgisayar (Dual-Host) PE32+ Yönlendirme Mimarisi

1. **`PeGpuExportPatcher` (`com.vatan.gpu.PeGpuExportPatcher`):**
   - `jpackage` tarafından üretilen birincil `VATAN.exe` PE32+ dosyasına 7. bölüm olarak `.vgpu` ekler ve şu iki dışa aktarımı yazar:
     - `NvOptimusEnablement = 1` (NVIDIA Optimus / Advanced Optimus)
     - `AmdPowerXpressRequestHighPerformance = 1` (AMD PowerXpress / hibrit grafik)
   - Tüm ofsetler `long` taşma kontrolü, `rawSize`-sınırlı `rvaToOffset`, `optSize >= 120`, Authenticode koruma kontrolü, `ordBase`/`numFuncs` sınırı ve 2'nin kuvveti `alignUp` ile güvence altındadır.
2. **Yamasız `VATAN-PowerSave.exe` + Eşleşen `.cfg`:**
   - Güç tasarrufu / manuel iGPU seçimi için yamasız bir kopya olan `VATAN-PowerSave.exe` korunur.
   - Gerçek testte yakalanan hata düzeltildi: `jpackage` yapılandırmayı çalıştırıcı adıyla aradığından (`app\VATAN-PowerSave.cfg`), `scripts/package-windows.ps1` artık `VATAN.cfg` dosyasını `VATAN-PowerSave.cfg` olarak kopyalamaktadır.
3. **`WindowsLauncher.cs` Yönlendirme Sırası:**
   1. CLI `--gpu-mode=POWER_SAVING|AUTO_DGPU|HIGH_PERFORMANCE`
   2. `~/.vatan/profile.json` içindeki `gpuPreference` (`AUTO_DGPU` / `HIGH_PERFORMANCE` / `POWER_SAVING` / `MANUAL`)
   3. Varsayılan: `VATAN.exe` (harici GPU öncelikli)
4. **Çalıştırma Sonrası Doğrulama (`package-windows.ps1`):**
   - Gerçek Windows çekirdek çağrıları (`LoadLibraryExW` + `GetProcAddress`) ile her paketlemede şu iki satır zorunlu doğrulanır:
     - `GPU_EXPORTS_OK VATAN.exe NvOptimusEnablement=1 AmdPowerXpressRequestHighPerformance=1 jvmLauncherGetAPI=OK`
     - `POWERSAVE_OK VATAN-PowerSave.exe unpatched`

---

## 3. Gerçek Donanım Doğrulama Sonuçları (ROG Strix G18 — RTX 5080)

### 3.1. Vulkan Blackwell GPU Keşfi (`GpuDiscoveryService`)
- RTX 5080 Blackwell sürücüsündeki `64 KB` stack taşması `Configuration.STACK_SIZE.set(512)` + heap struct + `1 MB MemoryStack` ile çözüldü.
- Canlı keşif çıktısı:
  - Adaptör 1: `Intel(R) Graphics` (Entegre)
  - Adaptör 2: **`NVIDIA GeForce RTX 5080 Laptop GPU`** (Harici, `16.003 MiB` Vulkan / `16.303 MiB` NVML)
- `AUTO_DGPU` tercihi doğrudan **RTX 5080** adaptörünü seçti.

### 3.2. Canlı Render Context Kanıtı — `VATAN.exe` (Harici GPU, Arşivlenmiş Tek EXE, Java'sız)
Test koşulları: `JAVA_HOME=""`, `PATH="C:\Windows\System32;C:\Windows"`, `O:\Vatan\Exeler\VATAN-v6.0.0-Definitive-Windows-x64.exe`

```json
{
  "rendererBackend": "LWJGL-OpenGL3.3",
  "actualVendor": "NVIDIA Corporation",
  "actualRenderer": "NVIDIA GeForce RTX 5080 Laptop GPU/PCIe/SSE2",
  "graphicsApi": "OpenGL 3.3.0 NVIDIA 621.47",
  "driverVersion": "621.47",
  "requestedAdapterName": "NVIDIA GeForce RTX 5080 Laptop GPU",
  "requestedPreference": "AUTO_DGPU",
  "actualMatchesRequested": true,
  "fallbackReason": "",
  "gpuUtilPct": 29,
  "vramUsedMb": 645,
  "vramTotalMb": 16303,
  "powerWatts": 49.03,
  "selectionMethod": "PE .vgpu export + GLFW 3.3 Core"
}
```

### 3.3. Canlı Render Context Kanıtı — `VATAN-PowerSave.exe` (Güç Tasarrufu / iGPU)
Test koşulları: `--renderer=lwjgl --gpu-mode=POWER_SAVING`

```json
{
  "rendererBackend": "LWJGL-OpenGL3.3",
  "actualVendor": "Intel",
  "actualRenderer": "Intel(R) Graphics",
  "graphicsApi": "OpenGL 3.3.0 - Build 32.0.101.8860",
  "driverVersion": "3.3.0 - Build 32.0.101.8860",
  "requestedAdapterName": "Intel(R) Graphics",
  "requestedPreference": "POWER_SAVING",
  "actualMatchesRequested": true,
  "fallbackReason": "",
  "gpuUtilPct": -1,
  "vramUsedMb": -1,
  "vramTotalMb": -1,
  "powerWatts": -1.00,
  "selectionMethod": "PE .vgpu export + GLFW 3.3 Core"
}
```

### 3.4. NVML Canlı Telemetri (`NvmlTelemetryBridge`)
- `synchronized poll()` ile eşzamanlı çağrılarda olası yerel `SIGSEGV` riski kapatıldı.
- Sonlanan NUL karakterleri `memASCIISafe` ile temizlendi (`driverVersion=621.47`, `vramTotalMb=16303`, canlı güç ve kullanım watt/yüzde değerleri F3 ekranında görünür).

---

## 4. Platform Kapsamı ve Dürüst Sınırlar

| Platform / Mekanizma | Durum |
|---|---|
| **Windows NVIDIA Optimus / Advanced Optimus** | **Canlı RTX 5080 üzerinde doğrulandı (`AUTO_DGPU` → RTX 5080, `POWER_SAVING` → Intel)** |
| **Windows AMD Hibrit Grafik** | `AmdPowerXpressRequestHighPerformance=1` PE export doğrulandı; AMD fiziksel donanımında canlı test yapılmadı |
| **Linux (`scripts/vatan.sh`)** | `PRIME render offload` (`__NV_PRIME_RENDER_OFFLOAD=1`, `__GLX_VENDOR_LIBRARY_NAME=nvidia`) ve `DRI_PRIME=1` betiği `LC_ALL=C tr` ile güvenli hale getirildi; bu Windows makinede canlı Linux GPU testi yapılmadı |
| **Intel Harici (Arc) / Çoklu dGPU** | Keşif ve manuel seçim altyapısı hazır; fiziksel Arc/çift dGPU sisteminde canlı test yapılmadı |
| **F3 Telemetri Şeffaflığı** | `actualRenderer`, üretici, API, sürücü, NVML GPU %/VRAM/W, istenen-gerçek eşleşme ve `fallbackReason` canlı gösterilir |
