[🇹🇷 Türkçe](README.md) | 🇬🇧 **English**

# VATAN: Historical Strategy Simulation (`v5.2.0 — Director's Cut`)

> **"Don't just read history — make the decisions yourself."**

**VATAN** is a historical strategy simulation covering defining turning points of Turkish history where your choices reshape events, character psychology, and interconnected world systems. Its **original `Beta V3.0` release was hand-crafted in Java without any AI and earned 5 stars**; it remains preserved byte-for-byte in `orijinal-v3`, tag `v3.0-orijinal`, and `VatanBetaV3.0.exe`. Stable **`v4.8.0`** (`main`), **`v5.0.0`** (`8037ab1`), and **`v5.1.0`** (`47f703b`) remain untouched. **`v5.2.0 — Director's Cut`** (branch `v5-cinematic`) introduces a multi-beat **Scene Director**, 16-profile **Character Psychology with epistemic bounds**, a **6-act Dramatic Arc**, an **8-axis World Dynamics engine**, **3 mechanical Difficulty Modes**, a polished **Ch1 First-30-Min Commercial Demo**, **full literary English story packs (Ch1/2/4)**, an isolated **LWJGL 3.3.4 / OpenGL 3.3 Core** Amasya benchmark prototype, and **`152 / 152`** dual-locale automated tests.

---

## Screenshots (`v5.2.0 — Director's Cut`)

| Multi-Beat Scene Director (Ch1 Opening • 1/3) | Post-Decision Reaction & Epistemic Note |
|---|---|
| ![Scene Director Ch1](docs/screenshots/director_ch1_opening.png) | ![Post-Decision Reaction](docs/screenshots/director_ch1_reaction.png) |

| Chapter 1 Free Demo Showcase (Epilogue) | English Localization (`--lang=en`) |
|---|---|
| ![Ch1 Demo Epilogue](docs/screenshots/demo_epilogue_ch1.png) | ![EN Menu v5.2.0](docs/screenshots/menu_en_v52.png) |

| JavaFX 21 3D Amasya (`D3DPipeline`) | LWJGL 3.3.4 / OpenGL 3.3 Core Prototype (`1,200` Trees) |
|---|---|
| ![JavaFX 21 Amasya](docs/screenshots/prototype_javafx_amasya.png) | ![LWJGL 3 Amasya](docs/screenshots/prototype_lwjgl_amasya.png) |

| Display & Resolution Settings (`16:10 / 16:9 / 21:9`) | Chapter 5: Hakkari SRTM Mountains (Radome & Helipad) |
|---|---|
| ![Display Settings](docs/screenshots/settings_display.png) | ![Chapter 5](docs/screenshots/ch5_hakkari.png) |

| Decision Flowchart (Zoom / Checkpoint Replay) | 3D Historical Atlas (WGS84, Forests & Haversine Travel) |
|---|---|
| ![Decision Flowchart](docs/screenshots/flowchart.png) | ![3D Historical Atlas](docs/screenshots/atlas3d.png) |

---

## Original `v3.0` vs `v5.1.0` vs `v5.2.0` (`v5-cinematic`)

| Feature | Original `Beta V3.0` (`orijinal-v3`) | `v5.1.0` (`47f703b`) | Current `v5.2.0 — Director's Cut` (`v5-cinematic`) |
|---|---|---|---|
| Playable Chapters | 2 / 5 (Ch3, Ch5) | 5 / 5 (127 events) | **5 / 5 (127 events)** — Ch3 (66 entries: 65 events + stat) & Ch5 (18 entries: 17 events + stat) untouched |
| Cinematic & Scene Director | ANSI terminal | Single-screen dialogue (`C`) | **Multi-beat `SceneDirectorEngine`** (handcrafted 3-beat Ch1 opening + 3 critical decisions), dual-speaker framing, camera pan/zoom, **post-decision reaction beat** |
| Character Psychology | Static text | 4 relationship meters | **`CharacterPsychologyEngine` (16 deep profiles)**, strict fail-closed **`canCharacterKnow` epistemic bounds**, 6 mood states, **Character Dossier** modal |
| Dramatic Arc & World | Linear | 5-ch narrative overlay | **6-act `DramaticArcEngine`**, bonding interludes, **8-axis `WorldDynamicsEngine`** (hard treasury/supply constraint, cross-domain spillover, consistency validator) |
| Difficulty & First-30-Min Demo | Fixed | Single balance | **3 mechanical `DifficultyMode` tiers** (`Story` / `Balanced` / `Hardcore Strategy` — hidden posture hints, strict treasury/diplomacy), **Ch1 `--demo` showcase epilogue** |
| Language & Commercial Prep | TR only | TR + UI EN + `-Pcommercial-clean` | **Full literary EN story packs** (`en_ch1.json`, `en_ch2.json`, `en_ch4.json`, `en_overlays.json` + Ch3/Ch5 classic heritage note), **`THIRD_PARTY_NOTICES.txt`**, `MP3_COUNT=0`, `SteamPlatformBridge` real-vs-prep matrix |
| 3D Engine Evaluation | Text | JavaFX 21 3D | JavaFX 21 3D + isolated **LWJGL 3.3.4 / OpenGL 3.3 Core** Amasya benchmark (`152.60 FPS`, `2048²` 3×3 PCF shadows, `1,200` instanced trees) — [ENGINE_BENCHMARK_V52.md](docs/ENGINE_BENCHMARK_V52.md) |
| Testing & Closed Beta | None | 120 tests | **`152 / 152` JUnit 5 tests** (`en_US` + `tr-TR`), **`LocalPlaytestMetrics`** (opt-in, offline, zero-PII, atomic write), 9-criteria [PLAYTEST_PROTOCOL.md](docs/PLAYTEST_PROTOCOL.md) |
| Peak Memory (OS RSS) | — | 669.49 MB / 695.23 MB | **`667.70 MB`** (default) / **`675.86 MB`** (`--clean-audio`) |

---

## Verified Test & Steady-State Performance (`v5.2.0`)

### JUnit 5 Suite (Both `en_US` and `tr-TR` Locales)
- **Result:** **`152 / 152`** tests **PASSED** (`0` failures, `0` errors, `0` skipped) on both **`en_US`** and **`tr-TR`**.
- **New `v5.2` Suites (+32 tests):** `SceneDirectorTest` (7), `CharacterPsychologyTest` (4), `WorldDynamicsAndDifficultyTest` (9), `StoryLocalizationAuditTest` (6), `SaveBackwardCompatibilityV52Test` (6).
- **`-Pcommercial-clean` Check:** `MP3_COUNT=0`, `META-INF/THIRD_PARTY_NOTICES.txt` present, `commercial.clean=true`, `build.version=5.2.0`.

### Real 3D War Room Benchmarks (`--perf-probe`, after 1.5 s JIT Warmup)
**Environment:** Windows 11 • JDK `21.0.11` • JavaFX `21.0.5` • **`com.sun.prism.d3d.D3DPipeline`** (`RTX 5080` kept idle by Windows Optimus: `0 MiB` VRAM).

| Profile | Chapter | Quality | FPS | Avg Frame (ms) | p95 Frame (ms) | Terrain Build (ms) | JVM Heap (MB) | CPU (ms / 2.4s) |
|---|---|---|---:|---:|---:|---:|---:|---:|
| Default *(RSS: **667.70 MB**)* | Ch1 | `LOW` *(30 FPS)* | 31.06 | 32.24 | 38.52 | 0.13 *(cached)* | 74.31 | 1,437 |
| Default | Ch1 | `MEDIUM` | **62.43** | 16.20 | 17.34 | 0.08 *(cached)* | 83.33 | **828** |
| Default | Ch1 | `HIGH` | **62.34** | **16.11** | 17.18 | **0.05** *(cached)* | **75.37** | 1,046 |
| Default | Ch5 | `HIGH` | 61.97 | 16.55 | **16.95** | 55.75 *(first load)* | 89.72 | **625** |
| `--clean-audio` *(RSS: **675.86 MB**)* | Ch1 | `LOW` *(30 FPS)* | 31.56 | 32.21 | 36.65 | 0.08 *(cached)* | 76.52 | 1,109 |
| `--clean-audio` | Ch1 | `MEDIUM` | **62.87** | **16.00** | 17.00 | 0.11 *(cached)* | 85.49 | **843** |
| `--clean-audio` | Ch1 | `HIGH` | **62.87** | **16.00** | **16.94** | **0.06** *(cached)* | **79.26** | 1,296 |
| `--clean-audio` | Ch5 | `HIGH` | 62.06 | 16.55 | 17.05 | 60.04 *(first load)* | 84.66 | 812 |

### Isolated LWJGL 3.3.4 / OpenGL 3.3 Core Prototype (`prototypes/lwjgl-amasya-benchmark/`)
- Running on the same NASA SRTM DEM (`ottoman_dem.bin.gz`) and `ottoman_ch1_1553.png` texture on **integrated `Intel(R) Graphics` iGPU** (`RTX 5080` idle at `0 MiB`): **`152.60 FPS`**, **`6.55 ms` avg / `6.77 ms` p95**, **`296.9 ms` CPU**, **`41.82 MB` heap**, **`398.16 MB` Peak RSS**, `81,302` triangles, `2048×2048` 3×3 PCF shadow map, and **`1,200` instanced pine trees** in 1 draw call. See [ENGINE_BENCHMARK_V52.md](docs/ENGINE_BENCHMARK_V52.md).

---

## Build, Run & Self-Contained Windows EXE

```powershell
# Run JUnit 5 tests and build executable fat JAR (JDK 21 LTS required)
.\mvnw.cmd -B clean verify

# Build commercial-clean JAR (0 MP3 entries, THIRD_PARTY_NOTICES.txt, commercial.clean=true)
.\mvnw.cmd -B -Pcommercial-clean -DskipTests clean package

# Launch 3D War Room (default / EN / Ch1 demo / 2560x1600 16:10 / terminal)
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.2.0.jar
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.2.0.jar --lang=en --clean-audio
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.2.0.jar --demo
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.2.0.jar --window-size=2560x1600 --clean-audio
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.2.0.jar --cli

# Build & hash-verify self-contained Windows x64 single EXE + BOM-free .sha256
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\package-windows.ps1 -ExeName "VATAN-v5.2.0-DirectorsCut-Windows-x64.exe"
```

### Honest Technical, Legal & Visual Disclosures
- **Unsigned Executable:** The Windows EXE is **unsigned** (no EV/OV certificate); SmartScreen may show an "Unknown publisher" warning. Verify SHA-256 before launching.
- **Legacy `v3.0` Audio & `edge-tts` Disclosure:** Legacy MP3 files inherited from `v3.0` and Ch1/2/4 `edge-tts` voiceovers require independent commercial licensing clearance (`META-INF/THIRD_PARTY_NOTICES.txt`). Use **`-Pcommercial-clean`** for zero-MP3 builds ([ASSET_LICENSES.md](docs/ASSET_LICENSES.md)).
- **Minor EN Menu Badge Note:** On `menu_en_v52.png`, the chapter card badge pills (`"15 Olay • 4 Son"` / `"Keşif: %15"`) remain Turkish; all Ch1/2/4 story events and endings are fully localized in English. Ch3/Ch5 remain classic Turkish heritage narratives with an explicit EN disclosure note.
- **Unverified Items:** External human closed-beta playtesting ([PLAYTEST_PROTOCOL.md](docs/PLAYTEST_PROTOCOL.md)), live Linux GPU rendering, and native physical 4K monitor validation have not yet been performed. Windows Optimus also left the discrete RTX 5080 idle (`0 MiB` VRAM).

---

## Documentation
- [ENGINE_BENCHMARK_V52.md](docs/ENGINE_BENCHMARK_V52.md) — 11-criteria JavaFX 21 vs LWJGL 3.3.4 / jMonkeyEngine benchmark & `v6.0` path
- [REALISM_AUDIT.md](docs/REALISM_AUDIT.md) — 5-chapter historical realism audit, references & 9-axis gate
- [PLAYTEST_PROTOCOL.md](docs/PLAYTEST_PROTOCOL.md) — 9-criteria closed-beta protocol & zero-PII `LocalPlaytestMetrics`
- [ASSET_LICENSES.md](docs/ASSET_LICENSES.md) — Art & audio license registry, `edge-tts` note & `-Pcommercial-clean`
- [STEAM_STORE_PAGE.md](docs/store/STEAM_STORE_PAGE.md) & [STEAM_TECHNICAL_ROADMAP.md](docs/store/STEAM_TECHNICAL_ROADMAP.md) — Steam release prep, `SteamPlatformBridge` real-vs-prep matrix & exact capsules

---

## Preserved Memorial Branches

| Ref | Commit | Status |
|---|---|---|
| `orijinal-v3` | `b9b9fe5609671a2201d80b189338a0b78a78c91b` | Untouched pre-AI **Beta V3.0** |
| `v3.0-orijinal` | `b9b9fe5609671a2201d80b189338a0b78a78c91b` | Untouched memorial tag |
| `main` (`v4.8.0`) | `6b7a89eabb1fb821c8011e48b14c4abf2889de43` | Stable `v4.8.0` baseline (untouched pending approval) |
| `v5-cinematic` | local feature branch | **`v5.2.0 — Director's Cut`** |
