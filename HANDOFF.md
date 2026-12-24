# VATAN `v6.0.0 — Definitive Edition` — Sıfır Bağlamlı Geliştirici Devir Belgesi (`HANDOFF.md`)

> Bu belge, projeyi hiç tanımayan bir geliştiricinin veya AI ajanın **sıfır bağlamla** güvenli ve eksiksiz şekilde devam edebilmesi için hazırlanmıştır.

---

## 1. Depo, Dallar ve Dokunulmaz Kırmızı Çizgiler

- **Gerçek Git Deposu:** `O:\Vatan\_diger_kaynaklar\GitHub_Clone`
- **Aktif Geliştirme Dalı:** **`v6-definitive`** (yerel, henüz `push` / `merge` / `tag` yapılmadı!)
- **Korunan / Dokunulmaz Dallar & Etiketler:**
  - `orijinal-v3` (`b9b9fe5609671a2201d80b189338a0b78a78c91b`) + `v3.0-orijinal` etiketi — AI öncesi orijinal el emeği `Beta V3.0`.
  - `main` (`6b7a89eabb1fb821c8011e48b14c4abf2889de43`) — kararlı `v4.8.0`.
  - `v5-cinematic` (`7d16411...`) — kararlı `v5.2.0 — Director's Cut`.
  - `O:\Vatan\out\artifacts\Vatan_jar\VatanBetaV3.0.exe` (SHA-256: `A5A1AB940C147058ADDE86A1AA4A4C21E1BD5BB1B5FD49B033D84F1752681AC0`).
  - `O:\Vatan\Exeler\` altındaki tüm eski sürüm EXE arşivleri korunmalıdır.
- **Dokunulmaz Eski Kaynak Dosyalar:** `Chapter3_01.java`..`Chapter3_65.java`, `Chapter3StatHesapla.java`, `IndikatorlerCh3.java`, `Chapter5_01.java`..`Chapter5_17.java`, `Chapter5StatHesapla.java`, `IndikatorlerCh5.java`.
- **Git'e Eklenmeyen Dosyalar:** `.exe`, `.jar`, `.sha256`, `target/`, `build/`, `tools/.geo_cache/`.
- **Kayıt Defteri Kuralı:** Kullanıcı onayı olmadan Windows Registry (`UserGpuPreferences`) değiştirilmez.

---

## 2. Ortam, Derleme, Test ve Paketleme Komutları (Windows PowerShell 5.1)

```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\ms-21.0.11"
Set-Location "O:\Vatan\_diger_kaynaklar\GitHub_Clone"

# 1. Çift yerel ayarlı JUnit 5 doğrulama (176/176)
.\mvnw.cmd -B test "-DargLine=-Dfile.encoding=UTF-8 -Duser.language=en -Duser.country=US"
.\mvnw.cmd -B test "-DargLine=-Dfile.encoding=UTF-8 -Duser.language=tr -Duser.country=TR"

# 2. Windows x64 tek EXE paketleme (PE32+ .vgpu yamalı VATAN.exe + VATAN-PowerSave.exe + SHA-256)
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\package-windows.ps1 `
  -OutDir "$PWD\target\windows-v600" `
  -ExeName "VATAN-v6.0.0-Definitive-Windows-x64.exe"

# 3. Ticari temiz JAR (MP3_COUNT=0, META-INF/THIRD_PARTY_NOTICES.txt, commercial.clean=true)
.\mvnw.cmd -B -Pcommercial-clean package -DskipTests
```

> **Windows PowerShell 5.1 Notu:** `&&`/`||` yerine `;` kullanın; `-D` parametrelerini tırnaklayın; `Set-Content -Encoding UTF8` BOM yazdığı için `[IO.File]::WriteAllText(..., New-Object Text.UTF8Encoding($false))` tercih edin.

---

## 3. Anahtar Mimari Modüller (`v6.0.0`)

| Paket / Dosya | Görev |
|---|---|
| `com.vatan.gpu.*` | `GpuDiscoveryService` (Blackwell 512 KB stack fix + Vulkan keşfi), `NvmlTelemetryBridge` (`synchronized poll()` + `memASCIISafe`), `PeGpuExportPatcher` (PE32+ 7. bölüm `.vgpu` export yaması), `ActiveGpuContextReport`, `GpuPreference`, `GpuAdapterInfo` |
| `com.vatan.graphics.*` | `MapRendererBackend`, `LwjglOffscreenRenderer` (OpenGL 3.3 Core, MSAA, 3×3 PCF gölge, çift tamponlu PBO + değişmez `FrameTarget`, `GL_UNPACK_ALIGNMENT=1`), `EraWorldBuilder` (5 dönem mimari + gemi projeksiyonu), `FrustumCuller`, `GpuResourceRegistry` (`LinkedHashSet` + `try/finally`), `ShaderProgramCache` |
| `com.vatan.ui.model.*` | `GraphicsQuality` (6 profil: `POTATO`..`CINEMATIC`), `GraphicsSettings` (donanım önerisi, çözünürlük/gölge/MSAA/VSync), `ColorblindMode` (5 palet), `KeyBindings` (10 atanabilir eylem) |
| `com.vatan.ui.fx.*` | `VatanFxApplication` (5 sekmeli `F10` Ayarlar, F3 canlı GPU/NVML telemetri, `--perf-probe-v6`, `--soak-60s`, `--gpu-probe-out`, `--demo`, `--clean-audio`), `WarMap3DView` (LWJGL birincil + JavaFX 3D fallback), `GamepadBridge` (GLFW senkron) |
| `com.vatan.gameplay.*` | `CharacterPsychologyEngine` (20 profil + özerklik itirazı + fail-closed `canCharacterKnow`), `SceneDirectorEngine` (5 bölüm 3 vuruşlu sinematik), `WorldDynamicsEngine` (9 eksen + `socialTensionRatio`), `EndingEpilogueCatalog`, `EraDispatchChallengeEngine` |
| `com.vatan.platform.SteamPlatformBridge` | `synchronized` yansımalı Steamworks kancaları + dürüst `"Stats/Cloud unbound"` durumu |
| `src/main/resources/i18n/` | `en_ch1.json`, `en_ch2.json`, `en_ch3.json` (65 olay + 9 son), `en_ch4.json`, `en_ch5.json` (17 olay + 7 son), `en_overlays.json` |
| `scripts/package-windows.ps1` + `WindowsLauncher.cs` | Dual-host (`VATAN.exe` + yamasız `VATAN-PowerSave.exe` + eşleşen `VATAN-PowerSave.cfg`), `LoadLibraryExW`/`GetProcAddress` doğrulaması, zip-bomb korumalı çıkarıcı |
| `scripts/vatan.sh` + `scripts/package-linux.sh` | Linux `PRIME` / `DRI_PRIME` yönlendirme betiği ve paketleyici |

---

## 4. `v6-definitive` Commit Zinciri (`7d16411` Üzeri)

- `073a5e4` — `feat(v6-p1-p2)`: v6.0.0 sürüm, LWJGL 3.3.4, `com.vatan.gpu`, PE32+ `.vgpu` yama, 6 grafik profili, `com.vatan.graphics`
- `9fef0b1` — `feat(v6-p3)`: 20 karakter psikoloji profili, özerklik itirazı, 5 bölüm SceneDirector, Karakter Dosyası
- `944e891` — `fix(v6-p1-p2)`: Blackwell RTX 5080 Vulkan stack fix, NVML NUL trim, MSAA ve çift tampon PBO yarış düzeltmesi
- `3aee8b5` — `feat(v6-p4)`: `EndingEpilogueCatalog`, `EraDispatchChallengeEngine`, 9 eksen `WorldDynamicsEngine`, tam `en_ch3`/`en_ch5`
- `0709a37` — `feat(v6-p5)`: `KeyBindings`, `ColorblindMode`, `GamepadBridge`, 5 sekmeli `F10` Ayarlar
- `6eb51b3` — `feat(v6-p6)`: `SteamPlatformBridge`, `THIRD_PARTY_NOTICES.txt`, Linux paketleme ve CI güncellemeleri
- `4cf0fed` — `feat(v6-p7)`: İkili uzman denetçi düzeltmeleri (`VATAN-PowerSave.cfg` dâhil), `LongRunStabilityAndLeakTest`, RTX 5080 kıyaslamaları, 4 teknik rapor ve 8 doğrulanmış ekran görüntüsü
- *(son commit)* — `feat(v6-p8)`: `README.md`, `README.en.md`, `HANDOFF.md`

---

## 5. Doğrulanmış Çıktılar

- **Arşivlenmiş Windows EXE:** `O:\Vatan\Exeler\VATAN-v6.0.0-Definitive-Windows-x64.exe` (`220,3 MB`, SHA-256: `7daee3232204db58c9bbb7f2b0b61dab062d7392a8eeac8f2f7e5427ed22018c`)
- **Ek Dağıtım Klasörleri (yerel `target/`):** `target/dist-commercial-clean/` (`MP3_COUNT=0`), `target/dist-demo/` (ücretsiz Ch1 demo)
- **Canlı GPU Kanıtları:**
  - `VATAN.exe` (`AUTO_DGPU`): **`NVIDIA GeForce RTX 5080 Laptop GPU/PCIe/SSE2`**, `OpenGL 3.3.0 NVIDIA 621.47`
  - `VATAN-PowerSave.exe` (`POWER_SAVING`): **`Intel(R) Graphics`**, `OpenGL 3.3.0 - Build 32.0.101.8860`
- **RTX 5080 Performans:** `2560×1600 ULTRA` → `ch1` **`109,46 FPS`** (60 sn soak **`109,20 FPS`**, heap `476,49 → 270,85 MB`), `ch5` **`106,21 FPS`**.
- **Raporlar:** [PERFORMANCE_BENCHMARK_V6.md](docs/PERFORMANCE_BENCHMARK_V6.md), [GRAPHICS_ENGINE_V6.md](docs/GRAPHICS_ENGINE_V6.md), [GPU_ROUTING_VERIFICATION_V6.md](docs/GPU_ROUTING_VERIFICATION_V6.md), [REALISM_AUDIT.md](docs/REALISM_AUDIT.md), [PLAYTEST_PROTOCOL.md](docs/PLAYTEST_PROTOCOL.md).

---

## 6. Bilinen Açık Konular & Bir Sonraki Adımlar (`v6.0.1+`)

1. **Görsel Cila:** `GL_POINTS` parçacıklarının (kar/kıvılcım) yumuşak dairesel shader'a geçirilmesi; `ch3` geniş açı kadrajında `"Suriye • 25/25"` etiketine sağ kenar boşluğu verilmesi.
2. **Mikro Optimizasyon:** `glGetUniformLocation` önbelleklemesi ve `ShaderProgramCache` `.bin`/`.fmt` dosyalarının tek kapsayıcıda birleştirilmesi.
3. **Ticari/Hukuki Ön Koşullar:** EV/OV kod imzalama sertifikası, eski `v3.0` `.mp3`/`edge-tts` seslerinin ticari paketten hariç tutulmasının (`-Pcommercial-clean`) hukuki takibi, Steamworks native SDK kurulumu (mevcut `SteamPlatformBridge` sahte entegrasyon yapmaz).
4. **Dış Doğrulamalar:** Gerçek insan kapalı beta testi (`docs/PLAYTEST_PROTOCOL.md`), canlı Linux GPU (`PRIME`/`DRI_PRIME`) testi, AMD hibrit/Intel Arc fiziksel donanım testi ve fiziksel 4K monitör doğrulaması.
5. **Yayın:** Kullanıcı onayı olmadan `push`, `main` merge, Git etiketi veya GitHub Release yapmayın.
