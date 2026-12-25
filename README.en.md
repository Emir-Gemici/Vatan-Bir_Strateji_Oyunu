[🇹🇷 Türkçe](README.md) | 🇬🇧 **English**

# VATAN: Historical Strategy Simulation (`v6.0.0 — Definitive Edition`)

> **"Don't just read history — make the decisions yourself."**

**VATAN** is a historical strategy simulation exploring defining turning points of Turkish history where your choices reshape events, character psychology, and interconnected world dynamics. Its **original `Beta V3.0` release was hand-crafted in Java without any AI and earned 5 stars**; it remains preserved byte-for-byte in branch **`orijinal-v3`**, tag **`v3.0-orijinal`**, and `VatanBetaV3.0.exe`. The repository intentionally keeps only two branches: **`main`** (always the latest release) and **`orijinal-v3`**.

---

## Downloads (Windows x64 — No Java Installation Required)

- **GitHub Releases (Latest `v6.0.0` — Commercial-Clean & Demo, 7 Assets):** [v6.0.0 Release](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v6.0.0) · [All Releases](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases)
- **Google Drive Archive (`v3.0` – `v6.0.0-RC Definitive`):** [VATAN Drive Folder](https://drive.google.com/drive/folders/1yPTsyQvVgUtgkVHdCqD-K2_JYv02He7o) · [`SHA256SUMS-v6.0.0-RC.txt`](https://drive.google.com/file/d/16MavBb5A4g8KyK2XM7XMp1kFWXMY1iAV/view?usp=sharing)

| Version | Type | Size | GitHub Releases | Google Drive | SHA-256 (First 8) |
|---|---|---:|---|---|---|
| **`v6.0.0-RC Definitive`** *(Latest)* | Full heritage build (`hangisi`/`geldikGidiyoruz` removed + 5 chapters + LWJGL 3D) | `160.7 MB` | — *(Drive only)* | [Drive](https://drive.google.com/drive/folders/1yPTsyQvVgUtgkVHdCqD-K2_JYv02He7o) | `212405ce` |
| **`v6.0.0-RC CommercialClean`** | Closed-beta candidate (`MP3=0`, `LGPL=0`) | `60.9 MB` | [Download (`v6.0.0`)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v6.0.0) | — | `d7da652c` |
| **`v6.0.0-RC Demo`** | Free Chapter 1 Demo (`MP3=0`, `LGPL=0`) | `60.9 MB` | [Download (`v6.0.0`)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v6.0.0) | — | `0d85fcba` |
| `v5.2.0 Director's Cut` | JavaFX 3D + Scene Director | `211.7 MB` | — | [Drive](https://drive.google.com/file/d/11MfJbYt_SYV54o0pLqSDrNbcIV3cnAyA/view?usp=sharing) | `4a3e6d66` |
| `v4.8.0 3D` | JavaFX 3D stable release | `210.7 MB` | [Download (`v4.8.0`)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v4.8.0) | [Drive](https://drive.google.com/file/d/1-tuBWontVc6_1SAXZDr4D1QJy-ZY7Mfc/view?usp=sharing) | `eae0c089` |
| `Beta V3.0` *(Original pre-AI)* | Hand-crafted ANSI terminal build (`orijinal-v3`) | `154.4 MB` | — | [Drive](https://drive.google.com/file/d/12SRjKAN3Olch9SBLG1yLFT0rWKcQoQzY/view?usp=sharing) | `a5a1ab94` |

> **Code Signing / SmartScreen Notice:** Executables are **unsigned (no EV/OV Authenticode certificate)**; Windows SmartScreen may show an "Unknown publisher" warning. Please verify hashes with `SHA256SUMS.txt` before running.

---

## Highlights (`v6.0.0 — Definitive Edition`)

- **PE32+ `.vgpu` Dual-Host GPU Routing:** `VATAN.exe` → **RTX 5080**, `VATAN-PowerSave.exe` → **Intel iGPU** (verified Java-free across all 3 RC EXEs).
- **Primary LWJGL 3.3.4 / OpenGL 3.3 Core 3D Engine:** Soft billboard particles, grounded 6-era architecture, 3-tier root-seated pine forests, 12-tap Poisson PCF shadows, ACES coastal-foam water, North-up SRTM alignment (**0 sea trees**), and safe JavaFX 3D fallback.
- **Natural Ch3 & Ch5 Broadcast Audio Remaster + Mixer Fix:** All 302 original human voiceovers balanced without any TTS replacement (`35.00 LU → 2.72 LU`, median `-17.42 LUFS`, `TP max -1.02 dBTP`, `0` clipping), 13 stereo BGM/SFX tracks narrowed to `0.34 LU` (`-18.44 LUFS`); fixed `MuzikKutusu` voice-channel/looping bug and added `0.30×` music ducking. Raw originals remain preserved on `orijinal-v3`.
- **6 Graphics Tiers (`POTATO` → `CINEMATIC`)**, **20 Deep Character Profiles with Fail-Closed Epistemic Bounds**, **5-Chapter Scene Director**, **9-Axis World Dynamics**, **Full 5-Chapter English Localization (`en_ch1`–`en_ch5`)**, **10 Route-Aware Ch3 Field Dispatches**, **Stat-Aware Turn-2 Rule**, **TR/EN Route-Aware Council**, **5-Tab `F10` Settings**, GLFW gamepad, and **`201 / 201` dual-locale (`default` + `tr-TR`) JUnit 5 tests** (`-Pcommercial-clean`: `201` total / `5` skipped MP3 tests, `0` failures).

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

## Release Comparison: `v3.0` → `v4.8.0` → `v5.2.0` → `v6.0.0`

| Feature | `Beta V3.0` (`orijinal-v3`) | `v4.8.0` | `v5.2.0` | Current `v6.0.0` (`main`) |
|---|---|---|---|---|
| Chapters / Events | 2 / 5 (Ch3, Ch5) | 5 / 5 (127 events) | 5 / 5 (127 events) | **5 / 5 (127 events)** — legacy Ch3/Ch5 untouched |
| Primary 3D Renderer | ANSI terminal | JavaFX 3D | JavaFX 3D (+prototype) | **LWJGL 3.3.4 / OpenGL 3.3 Core** + JavaFX 3D fallback |
| Discrete GPU Routing | None | None | None | **PE32+ `.vgpu` Dual-Host (`VATAN.exe` → RTX 5080, `PowerSave` → Intel)** |
| Ch3/Ch5 Audio Quality | Raw (`35 LU` spread, 274 clip) | Raw | Raw | **Remastered (`2.72 LU`, `0` clip, `0.30×` ducking)** |
| Graphics Profiles | None | 3 | 3 | **6 (`POTATO` → `CINEMATIC`)**, MSAA, 4K shadows, 3,600 trees |
| Automated Tests | 0 | 72 | 152 | **`201 / 201` (`default` + `tr-TR`, `0` failures)** |

---

## Real RTX 5080 Benchmark Summary (`2560×1600`, 3-Repeat Median, Driver `621.47`)

| Backend | Scene / Tier | Median FPS | Avg (ms) | DC / Tris | VRAM (MiB) | Temp |
|---|---|---:|---:|---:|---:|---:|
| **LWJGL OpenGL 3.3** | `ch1` `ULTRA` (uncapped) | **`140.03`** (`133.72–144.33`) | `7.15` | `38 / 158,396` | `682 / 16,303` | `58 °C` |
| **LWJGL OpenGL 3.3** | `ch5` `ULTRA` (uncapped) | **`135.74`** (`134.27–138.83`) | `7.11` | `39 / 143,686` | `682 / 16,303` | `59 °C` |
| **LWJGL OpenGL 3.3** | `ch1` `CINEMATIC` (VSync 60, 4K shadow) | **`60.36`** (locked 60) | `16.67` | `38 / 156,108` | `731 / 16,303` | `53 °C` |
| **LWJGL OpenGL 3.3** | `ch1` `ULTRA` (`1920×1080`) | **`144.31`** (locked 144) | `6.94` | `39 / 161,546` | `648 / 16,303` | `59 °C` |
| JavaFX-3D (Prism) | `ch1` `ULTRA` (`2560×1600`) | `76.24` | `13.15` | `1 / 49,762` | N/A | N/A |
| **30-Min Soak Test** | 5-ch / tier / Save-Load (`60 FPS` cap) | **`59.95`** (`p99 16.92–17.35 ms`) | — | `gpuHandles=137` flat | `547.9` avg | `50.6 °C` |

Reports: [FINAL_RELEASE_AUDIT.md](FINAL_RELEASE_AUDIT.md) · [PERFORMANCE_FINAL.md](PERFORMANCE_FINAL.md) · [GPU_VERIFICATION_FINAL.md](GPU_VERIFICATION_FINAL.md) · [VISUAL_QA_FINAL.md](VISUAL_QA_FINAL.md) · [STORY_AUDIT_FINAL.md](STORY_AUDIT_FINAL.md) · [COMMERCIAL_READINESS.md](COMMERCIAL_READINESS.md) · [KNOWN_ISSUES.md](KNOWN_ISSUES.md) · [HANDOFF.md](HANDOFF.md)

---

## Build, Test & Packaging (Windows PowerShell 5.1, JDK 21 LTS)

```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\ms-21.0.11"

# Dual-locale automated tests (default and tr-TR — 201/201)
.\mvnw.cmd -B clean test "-Dfile.encoding=UTF-8"
.\mvnw.cmd -B test "-Dfile.encoding=UTF-8" "-Duser.language=tr" "-Duser.country=TR"

# Self-contained Windows x64 single EXE (pass an absolute -OutDir!)
.\scripts\package-windows.ps1 -OutDir "$PWD\target\rc-definitive" -ExeName "VATAN-v6.0.0-Definitive-RC-Windows-x64.exe"

# Commercial-clean / Demo packages (MP3=0, LGPL=0)
.\scripts\package-windows.ps1 -CommercialClean -OutDir "$PWD\target\rc-commercial" -ExeName "VATAN-v6.0.0-CommercialClean-RC-Windows-x64.exe"
.\scripts\package-windows.ps1 -DemoBuild -OutDir "$PWD\target\rc-demo" -ExeName "VATAN-v6.0.0-Demo-RC-Windows-x64.exe"
```

---

## Honest Disclosures
- Executables are **unsigned** (requires an EV/OV Authenticode certificate).
- **`-Pcommercial-clean` and `-DemoBuild`** strip all legacy `.mp3`/`voice/**` assets and LGPL-2.1 MP3 libraries (`mp3spi`/`jlayer`/`tritonus-share`) (`MP3=0`, `LGPL=0`).
- External human closed-beta testing, native Steamworks SDK linking, physical **4K** monitor testing, and live **Linux/AMD** GPU validation have **not** been executed yet (see [KNOWN_ISSUES.md](KNOWN_ISSUES.md)).
