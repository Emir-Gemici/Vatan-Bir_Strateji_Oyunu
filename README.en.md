[🇹🇷 Türkçe](README.md) | 🇬🇧 **English**

# VATAN: Historical Strategy Simulation (`v5.1.0 — Professional Game Experience`)

> **"Don't just read history — make the decisions yourself."**

**VATAN** is a historical strategy simulation covering defining turning points of Turkish history. Its **original `Beta V3.0` release was hand-crafted in Java without any AI and earned 5 stars**; it remains preserved byte-for-byte in `orijinal-v3`, tag `v3.0-orijinal`, and `VatanBetaV3.0.exe`. The stable **`v4.8.0`** release on `main` and **`v5.0.0`** (`8037ab1`) remain intact. **`v5.1.0`** (on branch `v5-cinematic`) elevates the game with batched 3D forests & historical roads, an obsidian-walnut plinth, living mood-reactive portraits, full-screen **Cinematic Dialogue (`C`)**, **`16:10` (`2560×1600`, `1920×1200`) / `16:9` / `21:9` display settings**, 5-chapter narrative parity, adaptive personality-driven negotiation, and a CI-verified **`-Pcommercial-clean`** zero-MP3 audio profile.

---

## Screenshots (`v5.1.0`)

| Main Menu (`2560×1600` • `16:10`) | Full-Screen Cinematic Dialogue (`C`) |
|---|---|
| ![Main Menu 2560x1600](docs/screenshots/menu_2560x1600.png) | ![Cinematic Dialogue](docs/screenshots/cinematic_ch1.png) |

| Chapter 1: Şehzade Mustafa (3D Forests, Roads & 4-Minaret Capital) | Diplomatic Negotiation (4 Stances & Personalities) |
|---|---|
| ![Chapter 1](docs/screenshots/ch1_warroom.png) | ![Negotiation](docs/screenshots/negotiation.png) |

| Chapter 3: Enver Paşa (3D Campaign Regiment & 12 Stats) | Chapter 5: Hakkari SRTM Mountains (Radome & Helipad Outpost) |
|---|---|
| ![Chapter 3](docs/screenshots/ch3_warroom.png) | ![Chapter 5](docs/screenshots/ch5_hakkari.png) |

| Decision Flowchart (Zoom / Checkpoint Replay) | Display & Resolution Settings (`16:10 / 16:9 / 21:9`) |
|---|---|
| ![Decision Flowchart](docs/screenshots/flowchart.png) | ![Display Settings](docs/screenshots/settings_display.png) |

| 3D Historical Atlas (WGS84, Forests & Haversine Travel Time) | — |
|---|---|
| ![3D Historical Atlas](docs/screenshots/atlas3d.png) | |

---

## Original `v3.0` vs `v5.0.0` vs `v5.1.0` (`v5-cinematic`)

| Feature | Original `Beta V3.0` (`orijinal-v3`) | `v5.0.0` (`8037ab1`) | Current `v5.1.0` (`v5-cinematic`) |
|---|---|---|---|
| Playable Chapters | 2 / 5 (Ch3, Ch5) | 5 / 5 (127 events) | **5 / 5 (127 events)** — Ch3/Ch5 stat math untouched |
| 3D Map & Architecture | Text-based | 5-era architecture, bump map | **Obsidian & walnut plinth**, **batched `TriangleMesh` forests (`75`/`32`/`0`) & historical roads/rail**, **4-minaret Payitaht**, **Hakkari radome+helipad**, feathered terrain skirt, distance LOD |
| Portraits & Dialogue | ANSI terminal | Circular portraits | **Living `Mood`-reactive framed portraits (`184×232`)**, era-scaled patina, **Full-Screen Cinematic Dialogue (`C`/`1–9`/`M`/`ESC`)**, natural punctuation beats |
| Display & Aspect Ratios | Terminal | 16:9 oriented | **`16:10` (`2560×1600`, `1920×1200`, etc.), `16:9`, `21:9`**, Fullscreen / Borderless / Windowed, **`F11`**, UI scale, zero clipping/letterboxing |
| Story Parity & Negotiation | Linear | Ch1/2/4 trust & 3 stances | **Read-only Ch3/Ch5 `ClassicNarrativeOverlay` (`extendedStoryMode`)**, **5-personality adaptive anti-spam negotiation**, 4th **`CONCESSION_OFFER`** + resource cost, **3D map prepared-front bonus** |
| Commercial Prep & Steam | None | Royalty-free ambient | **`-Pcommercial-clean` (`0` MP3s, CI-verified)**, **`PlatformBridge` / `SteamPlatformBridge`**, exact-size Steam store capsules (`460×215`, `616×353`, `231×87`, `1920×620`) |
| Testing & Playtest | None | 100 tests | **120 / 120 JUnit 5 tests** (`en_US` + `tr-TR`), **`FullPlaythroughAuditTest`**, `FeedbackReporter` per-turn pacing telemetry & [PLAYTEST_PROTOCOL.md](docs/PLAYTEST_PROTOCOL.md) |
| Peak Memory (OS RSS) | — | 701.91 MB | **`669.49 MB`** (default) / **`695.23 MB`** (`--clean-audio`) |

---

## Verified Test & Steady-State Performance (`v5.1.0`)

### JUnit 5 Suite (Both `en_US` and `tr-TR` Locales)
- **Result:** **`120 / 120`** tests **PASSED** (`0` failures, `0` errors, `0` skipped) on both `en_US` and `tr-TR`.
- **New `v5.1` Suites:** `DisplayPresetTest` (4), `FullPlaythroughAuditTest` (5), `ClassicNarrativeOverlayTest` (3), `CommercialBuildAuditTest` (4), expanded `DiplomaticNegotiationTest` (8).

### Real 3D War Room Benchmarks (`--perf-probe`, after 1.5 s JIT Warmup)
**Environment:** Windows 11 • JDK `21.0.11` • JavaFX `21.0.5` • **`com.sun.prism.d3d.D3DPipeline`** (hardware-accelerated Direct3D; **batched 3D forests & historical roads active**).

| Profile | Chapter | Quality | Triangles | FPS | Avg Frame (ms) | p95 Frame (ms) | Terrain Build (ms) | JVM Heap (MB) | CPU (ms / 2.4s) |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| Default *(RSS: **669.49 MB**)* | Ch1 | `LOW` *(30 FPS)* | 5,640 | 31.44 | 31.99 | 35.97 | 0.07 *(cached)* | 75.26 | 1,187 |
| Default | Ch1 | `MEDIUM` | 12,600 | **62.34** | **16.11** | 16.97 | 0.09 *(cached)* | 87.47 | **953** |
| Default | Ch1 | `HIGH` | 49,762 | **62.30** | **16.11** | 16.91 | **0.06** *(cached)* | **83.85** | 1,062 |
| Default | Ch5 | `HIGH` | 34,662 | **62.54** | **16.44** | **16.88** | 62.64 *(first load)* | 100.00 | **765** |
| `--clean-audio` *(RSS: **695.23 MB**)* | Ch1 | `LOW` *(30 FPS)* | 5,640 | 31.10 | 32.21 | 36.33 | 0.07 *(cached)* | 80.57 | 1,046 |
| `--clean-audio` | Ch1 | `MEDIUM` | 12,600 | **62.36** | **16.10** | 17.21 | 0.11 *(cached)* | 79.37 | **921** |
| `--clean-audio` | Ch1 | `HIGH` | 49,762 | **62.77** | **16.00** | **16.87** | **0.07** *(cached)* | **75.14** | 1,203 |
| `--clean-audio` | Ch5 | `HIGH` | 34,662 | **62.28** | **16.44** | 18.49 | 51.29 *(first load)* | **78.33** | **890** |

*Note: An interim `v5.1-a` probe (`Ch1 HIGH` `--clean-audio`: `890 ms`, `Ch1 MEDIUM`: `453 ms`) ran while `updatePins()` inadvertently hid props/roads; the final table above reflects real measurements with all batched 3D forests and historical roads restored.*

---

## Build, Run & Self-Contained Windows EXE

```powershell
# Run JUnit 5 tests and build executable fat JAR (JDK 21 LTS required)
.\mvnw.cmd -B clean verify

# Build commercial-clean JAR (0 MP3 entries, commercial.clean=true, procedural ambient only)
.\mvnw.cmd -B -Pcommercial-clean -DskipTests clean package

# Launch 3D War Room (default / 2560x1600 16:10 / demo / terminal)
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.1.0.jar
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.1.0.jar --window-size=2560x1600 --clean-audio
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.1.0.jar --demo
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.1.0.jar --cli

# Build & hash-verify self-contained Windows x64 single EXE + BOM-free .sha256 (no Java needed by end users)
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\package-windows.ps1 -ExeName "VATAN-v5.1.0-Professional-Windows-x64.exe"
```

### Important Disclosures
- **Unsigned Executable:** The Windows EXE is currently **unsigned** (no EV/OV code-signing certificate), so SmartScreen may display an "Unknown publisher" warning. Verify SHA-256 before running.
- **Legacy `v3.0` Audio Licensing:** Legacy MP3 files inherited from `v3.0` remain only in the default profile and lack commercial license documentation in-repo. Use **`-Pcommercial-clean`** for commercially clean audio builds ([ASSET_LICENSES.md](docs/ASSET_LICENSES.md)).
- **Unverified Items:** External human playtesting ([PLAYTEST_PROTOCOL.md](docs/PLAYTEST_PROTOCOL.md)), live Linux GPU rendering, and native physical 4K monitor validation have not yet been performed.

---

## Documentation
- [REALISM_AUDIT.md](docs/REALISM_AUDIT.md) — 5-chapter historical realism audit, references & 9-axis gate
- [PLAYTEST_PROTOCOL.md](docs/PLAYTEST_PROTOCOL.md) — Structured human playtest & pacing protocol
- [ENGINE_ANALYSIS.md](docs/ENGINE_ANALYSIS.md) — JavaFX 21 vs jMonkeyEngine / LWJGL analysis
- [ASSET_LICENSES.md](docs/ASSET_LICENSES.md) — Art & audio license registry and `-Pcommercial-clean`
- [STEAM_STORE_PAGE.md](docs/store/STEAM_STORE_PAGE.md) & [STEAM_TECHNICAL_ROADMAP.md](docs/store/STEAM_TECHNICAL_ROADMAP.md) — Steam release prep & exact capsules (`docs/store/capsules/`)

---

## Preserved Memorial Branches

| Ref | Commit | Status |
|---|---|---|
| `orijinal-v3` | `b9b9fe5609671a2201d80b189338a0b78a78c91b` | Untouched pre-AI **Beta V3.0** |
| `v3.0-orijinal` | `b9b9fe5609671a2201d80b189338a0b78a78c91b` | Untouched memorial tag |
| `main` (`v4.8.0`) | `6b7a89eabb1fb821c8011e48b14c4abf2889de43` | Stable `v4.8.0` baseline (untouched pending approval) |
| `v5-cinematic` | local feature branch | **`v5.1.0 — Professional Game Experience`** |
