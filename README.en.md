[🇹🇷 Türkçe](README.md) | 🇬🇧 **English**

# VATAN · Historical Strategy Simulation (`v7.0.0-M4`)

> **"Don't just read history — make the decisions yourself."**

**Download v7.0.0-M4 for Windows x64 (Pre-release)** · [Full — With Audio (184.82 MiB)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.0.0-M4/VATAN-v7.0.0-M4-Full-c81889c-20261228T140807Z-Windows-x64.exe) · [CommercialClean — MP3=0 (64.40 MiB)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.0.0-M4/VATAN-v7.0.0-M4-CommercialClean-9c1294a-20261228T132002Z-Windows-x64.exe) · [Demo — Chapter 1 (55.08 MiB)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.0.0-M4/VATAN-v7.0.0-M4-Demo-9c1294a-20261228T132002Z-Windows-x64.exe) · [SHA-256](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.0.0-M4/SHA256SUMS-v7.0.0-M4.txt)

**Local Windows builds (local commit, not pushed yet)** · **`235d5ac`** · `20261229T022919Z` (`origin/main`: `4957ab2`, green CI [`52419245020`](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/actions/runs/52419245020) — Windows `162150664458` & Ubuntu `162150664173`)

The game renders 63 original cues (`Demo`: 11), including an 84-second menu theme and 47 scores for ending scenes. `Full` has 546 Turkish synthetic voice recordings covering 304 classic scenes, 195 scenario events, and 47 closing narrations (`546/546` byte-identical to `4957ab2`; `4957ab2` replaced 57 faulty readings and kept 20 unresolved clips pending approval; median `−16.4 LUFS`, max true peak `−1.4 dBTP`, `47/47` closing tails complete). All builds exclude the eleven retired music and effects recordings. `CommercialClean` and `Demo` play the score without MP3 or LGPL-2.1 libraries.

- `CommercialClean` (`67,595,776` B, `MP3=0`, `LGPL=0`, `324+5` skipped) · SHA-256 `bbbf2a004abd3b3aafe98bfd8bf1774b1093681b7f29e4d83123e490dc7926cd`
- `Demo` (`57,790,464` B, Chapter 1 only, `MP3=0`, `LGPL=0`, `324+5` skipped, `Pamukoğlu` hits = `0`) · SHA-256 `d83a366bc78effbe9821d352fa6137dc16685c2bbe6c0c40fc71085dc757d0d6`
- `Full` (`150,892,544` B, `546` MP3s, `329/329` TR/EN) · SHA-256 `66b3ca87c37f6424e7e5a08824a27c6dc3acf062469cac63bfff5abca7bbd6a8`

Wave 2 fixes (`Vatan.detectActiveOverlays` Windows `tasklist` detecting all 4 active overlays, `OriginalAmbientAudio.stop()` lock-free `join(500)`, `LwjglOffscreenRenderer` MSAA/`glFinish` hardening, TR/EN & `Demo` credit stripping, C2/license docs) are included; `CLI 4/4` (`cli_235d5ac/`), `V2/V5/V7` (`8/8`), and `creditsContent(true)` passed. **`soak235d5ac_intelFull` (1-hour Intel iGPU `Full`, 4 overlays active) finished cleanly:** `3,600.338 s`, `exit=0`, `nvlddmkm=0`, `appErr=0`, `24/24` restores/audio toggles, `gl=205`, `committed 816→288 MiB`, `direct 24.73→12.04 MiB` (watcher polled launcher stub `33864` instead of child `java.exe` `36952`, so OS memory/GPU counters are unmeasured; `T3` remains open). The unsigned executables include Java. The NVIDIA OpenGL driver crashed during the previous `e2ea32a` CommercialClean test (`478.94 s`, `0xc0000409`); an overlay-free 1-hour RTX soak remains open. Before external `Full` distribution, the authentic GNU `LGPL-2.1.txt` must be added and the stale `187`-class note reconciled (`196` total / `162` `.class` entries). Active `O:\Vatan\VATAN-Sesli-28\VATAN-Sesli-x64.exe` is still `f5d13ef`. Human listening and external rights review remain open. [Evidence and open issues](YAPILACAKLAR.md) · [Changes](CHANGELOG.md). The `f5d13ef`, `9c1294a`/`c64c902`, and `v6.0.0` blocks below are preserved as historical archives / older pre-release links.

*Earlier local archive:* `f5d13ef` · `20261228T223440Z` — `CommercialClean` `ffd3144ee09b8a5c0e3580049ca726c332d280fe2b1b08f6050e24d4e2cfe97a`, `Demo` `d8c23214998b4f1fb048e80e45f15df4c91741a424f24255cc52f10a5c3aa9aa`, `Full` `a1c03afa4a9e70bcfd0eb4102b68e7f88a7eb8d64fad149cc9f1dd45725a9e88`.

*Earlier GitHub pre-release links (archive):* **Pre-release · 28 December 2026** &nbsp; `9c1294a` (`CommercialClean` / `Demo`) · `c64c902` (`Full`, includes `Canakkale` fix; build `20261228T144410Z`)

All three unsigned Windows builds bundle Java. `CommercialClean` includes all five chapters and `Demo` includes Chapter 1 (`MP3=0`, `LGPL=0`). `Full` includes all five chapters plus `508` MP3s and `LGPL-2.1` libraries (existing filename kept; internal `BUILD.json` records `c64c902`; file-by-file audio redistribution audit pending). See [build notes](CHANGELOG.md). [v6.0.0](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v6.0.0) remains marked `Latest`.

- `CommercialClean` · SHA-256 `f114f78498a60bfb1ea5c68608acbb250ba0481b9ebee8d29430e7bb686da0d8`
- `Demo` · SHA-256 `6e51d1aa03edee5eb6bfcaa3a9c07c795476a7e63a0a96254e40e0557908d97f`
- `Full` · SHA-256 `03dbb90c47cc0806aee0d33d2e55a1a586746ee22b1b059f7152edbee7c59762`

**VATAN** is a historical strategy simulation exploring defining turning points of Turkish history where your choices reshape events, character psychology, and interconnected world dynamics. Its **original `Beta V3.0` release was hand-crafted in Java without any AI and earned 5 stars**; it remains preserved byte-for-byte in branch **`orijinal-v3`**, tag **`v3.0-orijinal`**, and `VatanBetaV3.0.exe`. The repository intentionally keeps only two branches: **`main`** (always the latest release) and **`orijinal-v3`**.

---

## Downloads (Windows x64 — No Java Installation Required)

- **GitHub Releases (`v7.0.0-M4` Pre-release & `v6.0.0` Latest):** [v7.0.0-M4 Release](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v7.0.0-M4) · [v6.0.0 Release](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v6.0.0) · [All Releases](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases)
- **Google Drive Archive (`v3.0` – `v7.0.0-M4`):** [VATAN Drive Folder](https://drive.google.com/drive/folders/1yPTsyQvVgUtgkVHdCqD-K2_JYv02He7o) · [`SHA256SUMS-v7.0.0-M4.txt`](https://drive.google.com/file/d/1yDAfBysuFOjsITApxa_lHFSvKMvilOL9/view?usp=sharing)

| Version | Type | Size | GitHub Releases | Google Drive | SHA-256 (First 8) |
|---|---|---:|---|---|---|
| **`v7.0.0-M4 Full`** *(unsigned)* | `c64c902` (`Canakkale` fix; filename kept) · 5 chapters + `508` MP3s + `LGPL-2.1` | `184.82 MiB` | [EXE](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.0.0-M4/VATAN-v7.0.0-M4-Full-c81889c-20261228T140807Z-Windows-x64.exe) | [EXE](https://drive.google.com/file/d/1DtEg9T7N8lzbi53za2Utu6IUkVbW3IMx/view?usp=sharing) · [SHA-256](https://drive.google.com/file/d/1yDAfBysuFOjsITApxa_lHFSvKMvilOL9/view?usp=sharing) | `03dbb90c` |
| **`v7.0.0-M4 CommercialClean`** *(unsigned)* | `9c1294a` · 5 chapters (`MP3=0`, `LGPL=0`) | `64.40 MiB` | [EXE](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.0.0-M4/VATAN-v7.0.0-M4-CommercialClean-9c1294a-20261228T132002Z-Windows-x64.exe) | [EXE](https://drive.google.com/file/d/1q3uj2WX8oarbC04T2W68rjDiW3xDrcqq/view?usp=sharing) · [SHA-256](https://drive.google.com/file/d/1yDAfBysuFOjsITApxa_lHFSvKMvilOL9/view?usp=sharing) | `f114f784` |
| **`v7.0.0-M4 Demo`** *(unsigned)* | `9c1294a` · Chapter 1 Demo (`MP3=0`, `LGPL=0`) | `55.08 MiB` | [EXE](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.0.0-M4/VATAN-v7.0.0-M4-Demo-9c1294a-20261228T132002Z-Windows-x64.exe) | [EXE](https://drive.google.com/file/d/1JBhWndhd1pWXiN4ZkDkRd6ss6jWgKxYw/view?usp=sharing) · [SHA-256](https://drive.google.com/file/d/1yDAfBysuFOjsITApxa_lHFSvKMvilOL9/view?usp=sharing) | `6e51d1aa` |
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
- **6 Graphics Tiers (`POTATO` → `CINEMATIC`)**, **Living 3D World** (camera-ray sky dome, seamless horizon skirt, domed Istanbul/4 minarets, walled towns, kadırga/ironclad fleets, waving banners, modern Ch5 Hakkari karakols/helipads/radar/searchlights, sapphire bathymetric water, `geo/*.png` relief — note: `hakkari_ch5_1993.png` and `ottoman_ch3_1914.png` still contain baked Turkish labels, see [KNOWN_ISSUES.md](KNOWN_ISSUES.md)), **277 Events** (`Ch1:65 + Ch2:65 + Ch3:65 + Ch4:65 + Ch5:17`), **`Full` 546 Turkish synthetic voices** (`195` scenario + `304` classic + `47` closing; `CommercialClean`/`Demo` `MP3=0`), **63 original cues**, **60/30/10 HUD UX** (Miller `6+drawer` Ch3, `124px` portrait, contextual Turn 1–3 tip), **full TR/EN localization**, and **`235d5ac` `329/329` (`tr-TR`/`en-US`, `CommercialClean`/`Demo` `324+5` skipped) JUnit 5 tests** (historical `v6.0.0` baseline was `208/208`).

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

## Release Comparison: `v3.0` → `v4.8.0` → `v5.2.0` → `v6.0.0` → `v7.0.0-M4`

| Feature | `Beta V3.0` (`orijinal-v3`) | `v4.8.0` | `v5.2.0` | `v6.0.0` | Current `v7.0.0-M4` (`main`) |
|---|---|---|---|---|---|
| Chapters / Events | 2 / 5 (Ch3, Ch5) | 5 / 5 (127 events) | 5 / 5 (127 events) | 5 / 5 (277 events) | **5 / 5 (277 events: 65+65+65+65+17)** — `Full`: `546` TTS, `63` cues |
| Primary 3D Renderer | ANSI terminal | JavaFX 3D | JavaFX 3D (+prototype) | LWJGL 3.3.4 / OpenGL 3.3 | **LWJGL 3.3.4 / OpenGL 3.3 Core** + JavaFX 3D fallback |
| Discrete GPU Routing | None | None | None | PE32+ `.vgpu` Dual-Host | **PE32+ `.vgpu` Dual-Host (`VATAN.exe` → RTX 5080, `PowerSave` → Intel)** |
| Ch3/Ch5 Audio Quality | Raw (`35 LU` spread, 274 clip) | Raw | Raw | Remastered | **Remastered (`2.72 LU`, `0` clip, `0.30×` ducking)** |
| Graphics Profiles | None | 3 | 3 | 6 | **6 (`POTATO` → `CINEMATIC`)**, MSAA, 4K shadows, 3,600 trees |
| Automated Tests | 0 | 72 | 152 | 208 | **`329 / 329` (`235d5ac` TR/EN; Clean/Demo `324+5` skipped; `origin/main` `4957ab2` CI green)** |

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

# Dual-locale automated tests (default and tr-TR — 235d5ac: 329/329)
.\mvnw.cmd -B clean test "-Dfile.encoding=UTF-8"
.\mvnw.cmd -B test "-Dfile.encoding=UTF-8" "-Duser.language=tr" "-Duser.country=TR"

# Self-contained Windows x64 single EXE (pass an absolute -OutDir!)
.\scripts\package-windows.ps1 -Channel M4 -OutDir "$PWD\target\m4-full"

# Commercial-clean / Demo packages (MP3=0, LGPL=0)
.\scripts\package-windows.ps1 -CommercialClean -Channel M4 -OutDir "$PWD\target\m4-commercial"
.\scripts\package-windows.ps1 -DemoBuild -Channel M4 -OutDir "$PWD\target\m4-demo"
```

---

## Honest Disclosures
- Executables are **unsigned** (requires an EV/OV Authenticode certificate).
- **`-Pcommercial-clean` and `-DemoBuild`** strip all legacy `.mp3`/`voice/**` assets and LGPL-2.1 MP3 libraries (`mp3spi`/`jlayer`/`tritonus-share`) (`MP3=0`, `LGPL=0`). **`Full`** includes those three libraries (`196` total / `162` `.class` entries; reconcile the older `187` doc count) and requires adding the authentic `scripts/licenses/LGPL-2.1.txt` before external distribution.
- **C2 (Chapter 5 real-person rule):** Chapter 5 real name and alternate history are preserved in-game (portrait accepted locally only); name, likeness, and voice are excluded from store/marketing copy ([SORULAR.md](final/SORULAR.md), [ASSET_LICENSES.md](docs/ASSET_LICENSES.md)).
- External human closed-beta testing, human listening on all 546 clips, native Steamworks SDK linking, physical **4K** monitor testing, live **Linux/AMD** GPU validation, overlay-free 1-hour RTX soak, and the in-progress `soak235d5ac_intelFull` run are **not** complete yet (see [KNOWN_ISSUES.md](KNOWN_ISSUES.md), [YAPILACAKLAR.md](YAPILACAKLAR.md)).
