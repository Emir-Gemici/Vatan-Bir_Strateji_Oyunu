[🇹🇷 Türkçe](README.md) | 🇬🇧 **English**

# VATAN: Historical Strategy Simulation (`v6.0.0 — Definitive Edition`)

> **"Don't just read history — make the decisions yourself."**

**VATAN** is a historical strategy simulation exploring defining turning points of Turkish history where your choices reshape events, character psychology, and interconnected world dynamics. Its **original `Beta V3.0` release was hand-crafted in Java without any AI and earned 5 stars**; it remains preserved byte-for-byte in branch `orijinal-v3`, tag `v3.0-orijinal`, and `VatanBetaV3.0.exe`. Stable **`v4.8.0`** (`main`) and **`v5.2.0`** (`v5-cinematic`, `7d16411`) remain untouched.

**`v6.0.0 — Definitive Edition`** (branch `v6-definitive`) delivers:
- **PE32+ `.vgpu` Dual-Host GPU Routing** (`VATAN.exe` → **RTX 5080**, `VATAN-PowerSave.exe` → **Intel iGPU**),
- **Primary LWJGL 3.3.4 / OpenGL 3.3 Core 3D Engine** (`2560×1600 ULTRA`: **`109.46 FPS`**, 60 s soak **`109.20 FPS`**, safe JavaFX 3D fallback),
- **6 Graphics Quality Tiers** (`POTATO`, `LOW`, `MEDIUM`, `HIGH`, `ULTRA`, `CINEMATIC`),
- **20 Deep Character Profiles with Fail-Closed Epistemic Bounds**, **5-Chapter Scene Director**, **9-Axis World Dynamics**,
- **Full 5-Chapter English Localization** (`en_ch1`–`en_ch5`),
- **5-Tab `F10` Settings**, rebindable keys, 5 colorblind palettes, GLFW gamepad bridge,
- and **`176 / 176` dual-locale (`en_US` + `tr-TR`) JUnit 5 tests**.

---

## Screenshots (`v6.0.0 — Definitive Edition`, PE-Patched RTX 5080)

| Main Menu (`2560×1600`, 16:10) | English UI & Badges (`--lang=en`) |
|---|---|
| ![Main Menu 2560x1600](docs/screenshots/v6_menu_2560x1600.png) | ![English Menu](docs/screenshots/v6_menu_en_clean.png) |

| LWJGL Ch1: Amasya & Payitaht (`ULTRA`, RTX 5080) | LWJGL Ch4: Erzurum / Kars Winter (`ULTRA`, RTX 5080) |
|---|---|
| ![LWJGL Ch1 Amasya](docs/screenshots/v6_lwjgl_ch1_amasya_rtx5080.png) | ![LWJGL Ch4 Erzurum](docs/screenshots/v6_lwjgl_ch4_erzurum_snow.png) |

| LWJGL Ch5: Hakkari Mountains (`ULTRA`, RTX 5080) | Ch3 English War Room (`--lang=en`) |
|---|---|
| ![LWJGL Ch5 Hakkari](docs/screenshots/v6_lwjgl_ch5_hakkari_night.png) | ![Ch3 EN War Room](docs/screenshots/v6_ch3_en_warroom.png) |

| 5-Tab Settings (`Display & Live RTX 5080 Proof`) | Cinematic Scene Director (Ch1 Opening) |
|---|---|
| ![Settings Display & GPU](docs/screenshots/v6_settings_gpu_graphics.png) | ![Scene Director Ch1](docs/screenshots/v6_director_cinematic.png) |

---

## Release Comparison: `v3.0` → `v4.8.0` → `v5.2.0` → `v6.0.0`

| Feature | `Beta V3.0` (`orijinal-v3`) | `v4.8.0` (`main`) | `v5.2.0` (`v5-cinematic`) | Current `v6.0.0` (`v6-definitive`) |
|---|---|---|---|---|
| Chapters / Events | 2 / 5 (Ch3, Ch5) | 5 / 5 (127 events) | 5 / 5 (127 events) | **5 / 5 (127 events)** — legacy Ch3/Ch5 untouched |
| Primary 3D Renderer | ANSI terminal | JavaFX 3D | JavaFX 3D (+isolated prototype) | **LWJGL 3.3.4 / OpenGL 3.3 Core** + JavaFX 3D safe fallback |
| Discrete GPU Routing | None | None (iGPU fallback) | None (iGPU fallback) | **PE32+ `.vgpu` Dual-Host (`VATAN.exe` → RTX 5080, `VATAN-PowerSave.exe` → Intel)** |
| Graphics Profiles | None | 3 (`LOW`/`MED`/`HIGH`) | 3 (`LOW`/`MED`/`HIGH`) | **6 (`POTATO` → `CINEMATIC`)**, MSAA, 4096² shadows, 3,600 trees |
| Character Psychology | Static | Simple trust | 16 profiles | **20 profiles**, autonomy pushback, fail-closed epistemic bounds |
| World Simulation | Basic stats | Basic + Save/Load | 8 axes | **9 axes** (`socialTensionRatio` + abstraction disclosure) |
| English Story | TR only | TR only | Ch1/2/4 | **All 5 Chapters** (`en_ch1`–`en_ch5` + TR/EN menu pills) |
| Accessibility & Input | Keyboard | Keyboard + Mouse | Resolution filters | **5-tab `F10`**, 10 rebindable keys, 5 colorblind palettes, GLFW gamepad |
| Automated Tests | 0 | 72 | 152 | **`176 / 176` (`en_US` + `tr-TR`)** |

---

## Real RTX 5080 Benchmark Summary (`2560×1600`, Same Process, Driver `621.47`)

| Backend | Scene / Tier | Avg FPS | 1% Low | Avg (ms) | Tris | Trees | GPU % | VRAM (MiB) | Power (W) |
|---|---|---:|---:|---:|---:|---:|---:|---:|---:|
| **LWJGL OpenGL 3.3** | `ch1` `ULTRA` (uncapped) | **109.46** | **92.14** | **9.15** | **126,232** | **3,600** | 44 | 682 / 16,303 | 60.70 |
| **LWJGL OpenGL 3.3** | `ch5` `ULTRA` (uncapped) | **106.21** | **90.06** | **9.10** | **118,270** | **3,600** | 41 | 682 / 16,303 | 58.46 |
| **LWJGL OpenGL 3.3** | `ch1` `CINEMATIC` (VSync 60, 4K shadow) | **57.77** | 52.85 | 17.42 | 123,944 | 3,600 | 26 | 731 / 16,303 | 35.95 |
| JavaFX-3D (Prism) | `ch1` `ULTRA` | 73.71 | 59.13 | 13.65 | 49,762 | 2,400 | N/A | N/A | N/A |
| JavaFX-3D (Prism) | `ch5` `ULTRA` | 70.43 | 59.26 | 14.25 | 34,662 | 2,400 | N/A | N/A | N/A |
| **60 s Soak Test** | `ch1` `ULTRA` (`LWJGL`) | **109.20** | **92.39** | **9.15** | Heap `476.5→270.9 MB` | — | 44 | 1,074 | 59.92 |

Technical documentation:
- [PERFORMANCE_BENCHMARK_V6.md](docs/PERFORMANCE_BENCHMARK_V6.md)
- [GRAPHICS_ENGINE_V6.md](docs/GRAPHICS_ENGINE_V6.md)
- [GPU_ROUTING_VERIFICATION_V6.md](docs/GPU_ROUTING_VERIFICATION_V6.md)
- [REALISM_AUDIT.md](docs/REALISM_AUDIT.md)
- [PLAYTEST_PROTOCOL.md](docs/PLAYTEST_PROTOCOL.md)
- [HANDOFF.md](HANDOFF.md) *(zero-context developer handoff guide)*

---

## Build, Test & Packaging (Windows PowerShell 5.1, JDK 21 LTS)

```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\ms-21.0.11"

# Dual-locale automated tests (en_US and tr-TR)
.\mvnw.cmd -B test "-DargLine=-Dfile.encoding=UTF-8 -Duser.language=en -Duser.country=US"
.\mvnw.cmd -B test "-DargLine=-Dfile.encoding=UTF-8 -Duser.language=tr -Duser.country=TR"

# Self-contained Windows x64 single EXE (PE32+ .vgpu patched + VATAN-PowerSave.exe + SHA-256)
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\package-windows.ps1 -ExeName "VATAN-v6.0.0-Definitive-Windows-x64.exe"

# Commercial-clean build (MP3=0, THIRD_PARTY_NOTICES.txt, commercial.clean=true)
.\mvnw.cmd -B -Pcommercial-clean clean package -DskipTests
```

---

## Honest Disclosures
- The Windows EXE is **unsigned** (requires an EV/OV code signing certificate).
- The **`-Pcommercial-clean`** profile strips all legacy `v3.0` `.mp3` and `voice/**` assets (`MP3_COUNT=0`).
- External human closed-beta testing, native Steamworks SDK linking, physical **4K** monitor testing, and live **Linux** GPU validation have **not** been executed yet (see [HANDOFF.md](HANDOFF.md)).
