[🇹🇷 Türkçe](README.md) | 🇬🇧 **English**

# VATAN · Historical Strategy Simulation (`v7.8`)

> **"Don't just read history — make the decisions yourself."**

**VATAN v7.8 · Windows x64 release** · [Full · Turkish voices (143.03 MiB)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.8/VATAN-v7.8-Full-bbdd58b-20261229T211800Z-Windows-x64.exe) · [Full · No voice-over (63.43 MiB)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.8/VATAN-v7.8-CommercialClean-bbdd58b-20261229T211800Z-Windows-x64.exe) · [Demo · Chapter 1 (55.03 MiB)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.8/VATAN-v7.8-Demo-bbdd58b-20261229T211800Z-Windows-x64.exe) · [SHA-256](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.8/SHA256SUMS-v7.8.txt)

**Game build** `bbdd58b` · `20261229T211800Z` · All three executables bundle Java 21 (`-Pwindows-x64`, `0` foreign natives), include TR/EN `WindowsLauncher` with stale runtime pruning, and are unsigned. [Signing plan](CHANGELOG.md).

`Full` includes all five chapters, 546 Turkish voice recordings (`0` retired MP3s), and **80** original music/effect cues (47 distinct ending scores + multi-track BGM rotation). `CommercialClean` contains all five chapters. `Demo` contains only Chapter 1 (`16`/`6` cues). Both omit MP3 files and LGPL components.

- `CommercialClean` · SHA-256 `50a830a9dbbfc5105d623fff8e8599c4e4023a851001351c57bde502b22de715`
- `Demo` · SHA-256 `6b147f70b293eaad030382c2abadd4bb2d6a2d637e021f134fd517e272669ea7`
- `Full` · SHA-256 `43ae21ef3cd203f41475552e0017389719a39781eb050b743c65b6aa99451ab0`

This release fixes VATAN's original 84-second main theme (`2.47s` cold FX startup, `+6.02 dB` gain, `startFromLead("menu")`, mono→stereo fallback), removes all unauthorized third-party game references, optimizes Intel `HIGH` frame pacing (`vsync=false` `8/8 FPS_CAPPED_OK`, `stale=0`, `ch1 fxP95 31.7→17.2 ms`, `tris -28.4%`; `vsync=true` `low1 57.76–59.02`, `over50Ms=0`), and resolves `BUG1-01..10` digital-twin defects ([DIGITAL_TWIN.md](final/raporlar/DIGITAL_TWIN.md)). [Changes](CHANGELOG.md) · [Known issues](KNOWN_ISSUES.md) · [Test status](final/SON_DURUM.md)

[Earlier build checksums and release history](CHANGELOG.md)

**VATAN** is a historical strategy simulation exploring defining turning points of Turkish history where your choices reshape events, character psychology, and interconnected world dynamics. Its **original `Beta V3.0` release was hand-crafted in Java without any AI and earned 5 stars**; it remains preserved byte-for-byte in branch **`orijinal-v3`**, tag **`v3.0-orijinal`**, and `VatanBetaV3.0.exe`. The repository intentionally keeps only two branches: **`main`** (always the latest release) and **`orijinal-v3`**.

---

## Downloads (Windows x64 — No Java Installation Required)

- **GitHub Releases (`v7.8` Latest & prior releases):** [v7.8 Release](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v7.8) · [v7.7 Release](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v7.7) · [v7.0.0-M4 Release](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v7.0.0-M4) · [v6.0.0 Release](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v6.0.0) · [All Releases](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases)
- [Drive archive (18 files)](https://drive.google.com/drive/folders/1yPTsyQvVgUtgkVHdCqD-K2_JYv02He7o) · [Checksums · GitHub](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.8/SHA256SUMS-v7.8.txt) · [Checksums · Drive](https://drive.google.com/file/d/1eekJjd-6otvufTIGR4dZaF7hB1i6Aj9T/view?usp=drivesdk)

| Version | Type | Size | GitHub Releases | Google Drive | SHA-256 (First 8) |
|---|---|---:|---|---|---|
| **`v7.8 Full`** *(latest, unsigned)* | Five chapters · 546 Turkish recordings · 80 cues · LGPL-2.1 | 143.03 MiB | [EXE](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.8/VATAN-v7.8-Full-bbdd58b-20261229T211800Z-Windows-x64.exe) | [EXE](https://drive.google.com/file/d/11FHy2U0F0UhRen2AJ0-qTDGQxwdRScM-/view?usp=drivesdk) | `43ae21ef` |
| **`v7.8 CommercialClean`** *(latest, unsigned)* | Five chapters · 80 cues · No MP3 files | 63.43 MiB | [EXE](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.8/VATAN-v7.8-CommercialClean-bbdd58b-20261229T211800Z-Windows-x64.exe) | [EXE](https://drive.google.com/file/d/1W4pf22alzLGa6lpztVwZMd9htYADYEZ7/view?usp=drivesdk) | `50a830a9` |
| **`v7.8 Demo`** *(latest, unsigned)* | Chapter 1 only · 16 cues · No MP3 files | 55.03 MiB | [EXE](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.8/VATAN-v7.8-Demo-bbdd58b-20261229T211800Z-Windows-x64.exe) | [EXE](https://drive.google.com/file/d/1nXaLKVkm3I6twyRGxdwfRocVcCDEYmPh/view?usp=drivesdk) | `6b147f70` |
| `v7.7 Full` *(unsigned)* | Five chapters · 546 Turkish recordings · 80 cues · LGPL-2.1 | 143.02 MiB | [EXE](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.7/VATAN-v7.7-Full-0c9739b-20261229T161638Z-Windows-x64.exe) | [EXE](https://drive.google.com/file/d/1Elt7iHztk-A3th7qWhOeRR6zlRApB4Jg/view?usp=drivesdk) | `ca2b7735` |
| `v7.7 CommercialClean` *(unsigned)* | Five chapters · 80 cues · No MP3 files | 63.42 MiB | [EXE](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.7/VATAN-v7.7-CommercialClean-0c9739b-20261229T161638Z-Windows-x64.exe) | [EXE](https://drive.google.com/file/d/1nNzHrte-YPxsiWGWOxlc28HiY6Rx14-e/view?usp=drivesdk) | `65d1c6be` |
| `v7.7 Demo` *(unsigned)* | Chapter 1 only · 16 cues · No MP3 files | 55.02 MiB | [EXE](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.7/VATAN-v7.7-Demo-0c9739b-20261229T161638Z-Windows-x64.exe) | [EXE](https://drive.google.com/file/d/1Hl5clgC-6fdvyYJtTzRNMOtOKcQPU6O1/view?usp=drivesdk) | `14398bd4` |
| `v7.0.0-M4 Full` *(unsigned)* | Five chapters · 546 Turkish recordings · 80 cues · LGPL-2.1 | 143.02 MiB | [EXE](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.0.0-M4/VATAN-v7.0.0-M4-Full-102a9c6-20261229T131232Z-Windows-x64.exe) | [EXE](https://drive.google.com/file/d/1_7KmbXdaLz_URpDfxHuNkbex7WY8r5VE/view?usp=drivesdk) | `22e83059` |
| `v7.0.0-M4 CommercialClean` *(unsigned)* | Five chapters · 80 cues · No MP3 files | 63.41 MiB | [EXE](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.0.0-M4/VATAN-v7.0.0-M4-CommercialClean-102a9c6-20261229T131232Z-Windows-x64.exe) | [EXE](https://drive.google.com/file/d/15WAeIhOX62ZAODx8cQW8KhtqH0VsRYuw/view?usp=drivesdk) | `65109367` |
| `v7.0.0-M4 Demo` *(unsigned)* | Chapter 1 only · 16 cues · No MP3 files | 55.02 MiB | [EXE](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.0.0-M4/VATAN-v7.0.0-M4-Demo-102a9c6-20261229T131232Z-Windows-x64.exe) | [EXE](https://drive.google.com/file/d/1_VIvwpnWmx5jFpxIqoCK3JVCwU08yzF6/view?usp=drivesdk) | `cc6a87d9` |
| **`v6.0.0-RC Definitive`** *(archive)* | Living 3D + **277 events** + **195/195 new voices** + 5 chapters | `182.7 MB` | — *(Drive only)* | [Drive](https://drive.google.com/file/d/1ZNN_kDN4gNd8c1nnJiuA8v1nCnbuTKGF/view?usp=sharing) | `d9f7e6e0` |
| **`v6.0.0-RC CommercialClean`** | Living 3D + 277-event closed beta (`MP3=0`, `LGPL=0`) | `62.2 MiB` | [Full game EXE](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v6.0.0/VATAN-v6.0.0-CommercialClean-RC-Windows-x64.exe) | [Drive (60.9 MiB)](https://drive.google.com/file/d/1gL0-VionN5C_6_m6lJ6wiyyvqRSSKK_h/view?usp=sharing) | `108963be` / `28ee4d84` |
| **`v6.0.0-RC Demo`** | Free 65-event Chapter 1 Demo (`MP3=0`, `LGPL=0`) | `62.2 MiB` | [Demo EXE](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v6.0.0/VATAN-v6.0.0-Demo-RC-Windows-x64.exe) | — | `970c9d03` |
| `v5.2.0 Director's Cut` | JavaFX 3D + Scene Director (`7d16411`) | `211.7 MB` | [Download (`v5.2.0`)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v5.2.0) | [Drive](https://drive.google.com/file/d/11MfJbYt_SYV54o0pLqSDrNbcIV3cnAyA/view?usp=sharing) | `4a3e6d66` |
| `v4.8.0 3D` | JavaFX 3D stable release | `210.7 MB` | [Download (`v4.8.0`)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v4.8.0) | [Drive](https://drive.google.com/file/d/1-tuBWontVc6_1SAXZDr4D1QJy-ZY7Mfc/view?usp=sharing) | `eae0c089` |
| `Beta V3.0` *(Original pre-AI)* | Hand-crafted ANSI terminal build (`orijinal-v3`) | `154.4 MB` | [Download (`v3.0-orijinal`)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v3.0-orijinal) | [Drive](https://drive.google.com/file/d/12SRjKAN3Olch9SBLG1yLFT0rWKcQoQzY/view?usp=sharing) | `a5a1ab94` |

> **Windows App Control** may block this unsigned package or a file inside it. SHA-256 checks file integrity. It does not establish publisher trust. A device administrator can check Event Viewer → Applications and Services Logs → Microsoft → Windows → CodeIntegrity → Operational for event 3077 at the time of the block. Keep protections enabled.

---

## Highlights (Historical `v6.0.0` Baseline — Archive Summary)

- **PE32+ `.vgpu` Dual-Host GPU Routing:** `VATAN.exe` → **RTX 5080**, `VATAN-PowerSave.exe` → **Intel iGPU** (verified Java-free across all 3 RC EXEs).
- **Primary LWJGL 3.3.4 / OpenGL 3.3 Core 3D Engine:** Soft billboard particles, grounded 6-era architecture, 3-tier root-seated pine forests, 12-tap Poisson PCF shadows, ACES coastal-foam water, North-up SRTM alignment (**0 sea trees**), and safe JavaFX 3D fallback.
- **Chapter 3 and 5 voices.** The current local build uses newly synthesized Turkish dialogue. The earlier human recordings remain in Git history.
- **6 Graphics Tiers (`POTATO` → `CINEMATIC`)**, **Living 3D World** (camera-ray sky dome, seamless horizon skirt, domed Istanbul/4 minarets, walled towns, kadırga/ironclad fleets, waving banners, modern Ch5 Hakkari karakols/helipads/radar/monotonic searchlights, sapphire bathymetric water, `geo/*.png` digital-twin relief), **277 Events** (`Ch1:65 + Ch2:65 + Ch3:65 + Ch4:65 + Ch5:17`), **`Full` 546 Turkish synthetic voices** (`195` scenario + `304` classic + `47` closing; `CommercialClean`/`Demo` `MP3=0`), **80 original cues** (multi-track BGM rotation), **60/30/10 HUD UX** (Miller `6+drawer` Ch3, `124px` portrait, contextual Turn 1–3 tip), **full TR/EN localization**, and **`v7.8` (`bbdd58b`) `364/364` (`tr-TR`/`en-US`, `0` skipped) JUnit 5 tests** (see [KNOWN_ISSUES.md](KNOWN_ISSUES.md)).

---

## Screenshots (`v6.0.0-RC`, North-Up SRTM & RTX 5080)

| 3D Historical Atlas (`1920×1080`) | Ch1: Amasya & Payitaht (`2560×1600`, 16:10) |
|---|---|
| ![3D Historical Atlas](docs/screenshots/rc/rc_atlas_1920x1080.png) | ![Ch1 Amasya](docs/screenshots/rc/rc_ch1_amasya_2560x1600.png) |

| Ch4: Erzurum / Kars Winter (`1920×1080`) | Ch5: Hakkari Mountains Night (`1920×1080`) |
|---|---|
| ![Ch4 Erzurum Winter](docs/screenshots/rc/rc_ch4_erzurum_snow_1920x1080.png) | ![Ch5 Hakkari Night](docs/screenshots/rc/rc_ch5_hakkari_night_1920x1080.png) |

| Ch3 English War Room (`--lang=en`) | 5-Tab Settings (`Display & Live RTX 5080`) |
|---|---|
| ![Ch3 EN War Room](docs/screenshots/rc/rc_ch3_en_warroom_1920x1080.png) | ![Settings](docs/screenshots/rc/rc_settings_2560x1600.png) |

---

## Release Comparison: `v3.0` → `v4.8.0` → `v5.2.0` → `v6.0.0` → `v7.0.0-M4` → `v7.7`

| Feature | `Beta V3.0` (`orijinal-v3`) | `v4.8.0` | `v5.2.0` | `v6.0.0` | `v7.0.0-M4` | Current `v7.7` (`main`) |
|---|---|---|---|---|---|---|
| Chapters / Events | 2 / 5 (Ch3, Ch5) | 5 / 5 (127 events) | 5 / 5 (127 events) | 5 / 5 (277 events) | 5 / 5 (277 events) | **5 / 5 (277 events: 65+65+65+65+17)** — `Full`: `546` TTS, `80` cues |
| Primary 3D Renderer | ANSI terminal | JavaFX 3D | JavaFX 3D (+prototype) | LWJGL 3.3.4 / OpenGL 3.3 | LWJGL 3.3.4 / OpenGL 3.3 | **LWJGL 3.3.4 / OpenGL 3.3 Core** (`TerrainIndices`, `OPT-2` `0/1809`) |
| Discrete GPU Routing | None | None | None | PE32+ `.vgpu` Dual-Host | PE32+ `.vgpu` Dual-Host | **PE32+ `.vgpu` Dual-Host (`VATAN.exe` → RTX 5080, `PowerSave` → Intel)** |
| Ch3/Ch5 Audio Quality | Raw (`35 LU` spread, 274 clip) | Raw | Raw | Remastered | Remastered | **Remastered (`2.72 LU`, `0` clip, `0.30×` ducking)** |
| Graphics Profiles | None | 3 | 3 | 6 | 6 | **6 (`POTATO` → `CINEMATIC`)**, MSAA, 4K shadows, 3,600 trees |
| Automated Tests | 0 | 72 | 152 | 208 | 355 / 355 | **`359 / 359` (`0c9739b`, `Clean`/`Demo` `354+5`)** |

---

## Real RTX 5080 Benchmark Summary (`98b1df6` Living 3D, `2560×1600`, Driver `621.47`)

| Backend | Scene / Tier | FPS (`1% Low`) | Avg (ms) | DC / Tris | VRAM (MiB) | Temp |
|---|---|---:|---:|---:|---:|---:|
| **LWJGL OpenGL 3.3** | `ch1` `ULTRA` (`2560×1600`) | **`144.28`** (`122.84`) | `6.95` | `111 / 380,864` | `689 / 16,303` | `59 °C` |
| **LWJGL OpenGL 3.3** | `ch5` `ULTRA` (`2560×1600`) | **`138.56`** (`119.28`) | `6.95` | `60 / 186,667` | `689 / 16,303` | `60 °C` |
| **LWJGL OpenGL 3.3** | `ch1` `CINEMATIC` (VSync 60) | **`60.37`** (`55.12`) | `16.67` | `110 / 377,714` | `737 / 16,303` | `54 °C` |
| **LWJGL OpenGL 3.3** | `ch1` `ULTRA` (`1920×1080`) | **`143.71`** (`119.63`) | `6.97` | `110 / 380,002` | `651 / 16,303` | `60 °C` |
| JavaFX-3D (Prism) | `ch1` `ULTRA` (`2560×1600`) | `76.29` (`58.89`) | `13.15` | `1 / 49,762` | N/A | N/A |

Reports: [FINAL_RELEASE_AUDIT.md](FINAL_RELEASE_AUDIT.md) · [PERFORMANCE_FINAL.md](PERFORMANCE_FINAL.md) · [GPU_VERIFICATION_FINAL.md](GPU_VERIFICATION_FINAL.md) · [VISUAL_QA_FINAL.md](VISUAL_QA_FINAL.md) · [STORY_AUDIT_FINAL.md](STORY_AUDIT_FINAL.md) · [COMMERCIAL_READINESS.md](COMMERCIAL_READINESS.md) · [KNOWN_ISSUES.md](KNOWN_ISSUES.md) · [HANDOFF.md](HANDOFF.md)

---

## Build, Test & Packaging (Windows PowerShell 5.1, JDK 21 LTS)

```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\ms-21.0.11"

# Dual-locale automated tests (v7.7 / 0c9739b: 359/359)
.\mvnw.cmd -B clean test "-Dfile.encoding=UTF-8"
.\mvnw.cmd -B test "-Dfile.encoding=UTF-8" "-Duser.language=tr" "-Duser.country=TR"

# Self-contained Windows x64 single EXE (pass an absolute -OutDir!)
.\scripts\package-windows.ps1 -Channel Release -OutDir "$PWD\target\v77-full"

# Commercial-clean / Demo packages (MP3=0, LGPL=0)
.\scripts\package-windows.ps1 -CommercialClean -Channel Release -OutDir "$PWD\target\v77-commercial"
.\scripts\package-windows.ps1 -DemoBuild -Channel Release -OutDir "$PWD\target\v77-demo"
```

---

## Honest Disclosures
- Executables are **unsigned** (requires an EV/OV Authenticode certificate).
- **`-Pcommercial-clean` and `-DemoBuild`** strip all legacy `.mp3`/`voice/**` assets and LGPL-2.1 MP3 libraries (`mp3spi`/`jlayer`/`tritonus-share`) (`MP3=0`, `LGPL=0`). **`Full`** includes those three libraries (`196` total / `162` `.class` / `187` subset entries) along with the authentic **`LGPL-2.1.txt`** (`244` files, `14` licenses).
- **C2 (Chapter 5 real-person rule):** Chapter 5 real name and alternate history are preserved in-game (portrait accepted locally only); name, likeness, and voice are excluded from store/marketing copy ([SORULAR.md](final/SORULAR.md), [ASSET_LICENSES.md](docs/ASSET_LICENSES.md)).
- **Published release status:** `v7.7` (`0c9739b`, `20261229T161638Z`) is published on GitHub Releases (`Latest`), Google Drive, and `origin/main` (`359/359` TR/EN tests, `354+5` Clean/Demo; prior `v7.0.0-M4`–`v3.0-orijinal` preserved). Remaining `v7.8` backlog (`BUG1-01`..`BUG1-10`, `OPT-1` PBO slack-drain) and external human/system checks are listed in [KNOWN_ISSUES.md](KNOWN_ISSUES.md) and [YAPILACAKLAR.md](YAPILACAKLAR.md).
- External human closed-beta testing, human listening on all 546 clips, native Steamworks SDK linking, physical **4K** monitor testing, live **Linux/AMD** GPU validation, overlay-free `T1`, and `T3` (`soakA575_intelFull` stopped by external `Kernel-Power 41` at `34.92 min`) remain open (see [KNOWN_ISSUES.md](KNOWN_ISSUES.md), [YAPILACAKLAR.md](YAPILACAKLAR.md)).
