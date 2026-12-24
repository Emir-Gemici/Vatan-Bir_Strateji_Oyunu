[🇹🇷 Türkçe](README.md) | 🇬🇧 **English**

# VATAN: Historical Strategy Simulation (`v5.0.0 — Cinematic Experience`)

> **"Don't just read history — make the decisions yourself."**

**VATAN** is a historical strategy simulation covering defining turning points of Turkish history. Its **original `Beta V3.0` release was hand-crafted in Java without any AI and earned 5 stars**; it remains preserved byte-for-byte in `orijinal-v3`, tag `v3.0-orijinal`, and `VatanBetaV3.0.exe`. The stable **`v4.8.0`** release on `main` is also untouched. **`v5.0.0`** (on branch `v5-cinematic`) elevates the game with painterly oil art direction, 5-era 3D architecture, character trust & delayed echoes, a 3-round diplomatic negotiation mini-game, flowchart checkpoint replay, and a **9-axis Realism Quality Gate**.

---

## Screenshots

| Hero Main Menu (5 Chapters) | Chapter 1 Cinematic Intro (Ken Burns) |
|---|---|
| ![Main Menu](docs/screenshots/menu.png) | ![Ch1 Intro](docs/screenshots/ch1_intro.png) |

| Chapter 1: Şehzade Mustafa (1080p) | Diplomatic Negotiation Mini-Game |
|---|---|
| ![Chapter 1](docs/screenshots/ch1_warroom.png) | ![Negotiation](docs/screenshots/negotiation.png) |

| Chapter 3: Enver Paşa (3D Campaign Regiment & 12 Stats) | Chapter 5: Hakkari SRTM Mountains (Modern Outpost) |
|---|---|
| ![Chapter 3](docs/screenshots/ch3_warroom.png) | ![Chapter 5](docs/screenshots/ch5_hakkari.png) |

| Decision Flowchart & Checkpoint Replay | Historical Archive (25-Entry Codex) |
|---|---|
| ![Decision Flowchart](docs/screenshots/flowchart.png) | ![Historical Archive Codex](docs/screenshots/codex.png) |

| 3D Historical Atlas (WGS84 & Haversine Travel Time) | — |
|---|---|
| ![3D Historical Atlas](docs/screenshots/atlas3d.png) | |

---

## Original `v3.0` vs `v5.0.0` (`v5-cinematic`)

| Feature | Original `Beta V3.0` (`orijinal-v3`) | Current `v5.0.0` (`v5-cinematic`) |
|---|---|---|
| Origin | 100% hand-crafted (pre-AI) | Original core preserved + `v5.0` cinematic layer |
| Playable Chapters | 2 / 5 (Ch3, Ch5) | **5 / 5** (Ch1–Ch5 — **127 events**) |
| Visuals & Art | ANSI-colored terminal | **15/15 standalone original oil illustrations** (key art, 5 chapter banners, **9 portraits**) + dark bronze UI + JavaFX 21 3D + `--cli` |
| 3D Map & Architecture | Text-based region scores | **NASA SRTM / GEBCO DEM + Natural Earth 1:50m/1:10m**, DEM bump-map relief, **5-era 3D architecture & era-aware legend**, refined atmospheric motes, Haversine distance & period travel time |
| Narrative & Causality | Linear text flow | **Character trust (`-100..+100`)** + read-only Ch3/Ch5 parity, `DialogueVariant`, `DelayedConsequence`, **`CausalityEntry`**, **25-entry cited `HistoricalCodex`** |
| Gameplay & UX | Number keys only | **3-round portrait Diplomatic Negotiation** (real trust & Command Point stakes), opportunity-cost commands, `WASD`/Arrows, `R`/`F`, `F3`, `F10`, live **TR/EN**, `--demo` |
| Branching & Replay | None | Interactive **Decision Flowchart + Node Inspector + Checkpoint Replay** (`checkpoints/`) |
| Audio & Mixer | Ch3 & Ch5 | Ch3/Ch5 + **45 Turkish voiceovers** + **Music/Voice/SFX mixer** + **royalty-free procedural `OriginalAmbientAudio`** (`--clean-audio` streamer mode) |
| Save / Load | None | **Atomic JSON Save/Load** (`slot1`–`slot3`, `autosave`, background `saveExecutor`) + history log |
| Realism & Agents | None | **4 persistent studio agents** + **9-Axis Realism Quality Gate** ([REALISM_AUDIT.md](docs/REALISM_AUDIT.md)) |
| Automated Tests & CI | None | **100 JUnit 5 tests** (`en_US` + `tr-TR` locale matrix; 0 failures) + real **`1366×768`**, **`1920×1080`**, **`1.5×` High-DPI** verification |
| Distribution | External link | **Fat JAR + self-contained Windows x64 EXE** (bundled Java 21 + BOM-free SHA-256) |

---

## Verified Test & Steady-State Performance (`v5.0.0`)

### JUnit 5 Suite (Verified under both `en_US` and `tr-TR` locales)
- **Result:** **`100 / 100`** tests **PASSED** (`0` failures, `0` errors, `0` skipped).
- **New v5 Suites:** `HistoricalCodexAndAudioTest` (7), `RealismAndConsistencyAuditTest` (7), `RelationshipAndConsequenceTest` (5), `DiplomaticNegotiationTest` (4), `UiI18nAndAudioMixerTest` (2), `FlowchartCheckpointTest` (1), `AssetIntegrityV5Test` (2).

### Real 3D War Room Benchmarks (`--perf-probe`, after 1.5 s JIT Warmup)
**Environment:** Windows 11 • JDK `21.0.11` • JavaFX `21.0.5` • **`com.sun.prism.d3d.D3DPipeline`** (hardware-accelerated Direct3D).

| Chapter | Quality | Vertices | Triangles | FPS | Avg Frame (ms) | p95 Frame (ms) | Terrain Build (ms) | JVM Heap (MB) | CPU (ms / 2.4s) |
|---|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Ch1 | `LOW` *(30 FPS cap)* | 2,928 | 5,640 | 31.41 | 32.00 | 33.14 | 0.06 *(cached)* | 81.94 | 1,281 |
| Ch1 | `MEDIUM` *(4× fewer tris)* | 6,461 | 12,600 | **62.82** | **16.11** | **16.88** | 0.05 *(cached)* | 83.29 | 1,234 |
| Ch1 | `HIGH` | 25,200 | 49,762 | **62.72** | **16.01** | 17.12 | **0.06** *(cached)* | **79.83** | 1,015 |
| Ch5 | `HIGH` | 17,600 | 34,662 | **62.76** | **16.22** | **16.96** | 39.67 *(first load)* | **86.56** | **656** |

- **Peak OS Working Set (RSS):** **`701.91 MB`** (including 15 standalone oil illustrations, 25-entry Codex, `OriginalAmbientAudio`, bump maps & 5-era 3D architecture).
- **Zero-Alloc Gains:** Converting `TerrainMeshBuilder.buildBumpMap` to `pw.setArgb(...)` and pre-allocating buffers in `WarMap3DView.updateFloatingLabels()` cut `Ch1 HIGH` heap from `171.28 MB` → **`79.83 MB` (-53%)**.

---

## Build, Run & Self-Contained Windows EXE

```powershell
# Run JUnit 5 tests and build executable fat JAR (JDK 21 LTS required)
.\mvnw.cmd -B clean verify

# Launch 3D War Room
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.0.0.jar

# Launch demo showcase mode (Ch1 unlocked)
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.0.0.jar --demo

# Launch classic terminal mode
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-5.0.0.jar --cli

# Build & hash-verify self-contained Windows x64 single EXE + BOM-free .sha256 (no Java needed by end users)
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\package-windows.ps1
```

### Important Disclosures
- **Unsigned Executable:** The Windows EXE is currently **unsigned** (no EV/OV code-signing certificate), so SmartScreen may show an "Unknown publisher" warning. Verify SHA-256 before running.
- **Legacy `v3.0` Audio Licensing:** Root MP3 files inherited from `v3.0` lack commercial license documentation in-repo and must be cleared/replaced prior to commercial Steam release ([ASSET_LICENSES.md](docs/ASSET_LICENSES.md)).

---

## Documentation
- [REALISM_AUDIT.md](docs/REALISM_AUDIT.md) — 5-chapter historical realism audit, references & 9-axis gate
- [V5_AUDIT_BASELINE.md](docs/V5_AUDIT_BASELINE.md) — `v4.8.0` baseline audit
- [ENGINE_ANALYSIS.md](docs/ENGINE_ANALYSIS.md) — JavaFX 21 vs jMonkeyEngine / LWJGL analysis
- [ASSET_LICENSES.md](docs/ASSET_LICENSES.md) — Art & audio license registry
- [STEAM_STORE_PAGE.md](docs/store/STEAM_STORE_PAGE.md) & [STEAM_TECHNICAL_ROADMAP.md](docs/store/STEAM_TECHNICAL_ROADMAP.md) — Steam release prep

---

## Preserved Memorial Branches

| Ref | Commit | Status |
|---|---|---|
| `orijinal-v3` | `b9b9fe5609671a2201d80b189338a0b78a78c91b` | Untouched pre-AI **Beta V3.0** |
| `v3.0-orijinal` | `b9b9fe5609671a2201d80b189338a0b78a78c91b` | Untouched memorial tag |
| `main` (`v4.8.0`) | `6b7a89eabb1fb821c8011e48b14c4abf2889de43` | Stable `v4.8.0` baseline (untouched pending approval) |
| `v5-cinematic` | local feature branch | **`v5.0.0 — Cinematic Experience`** |
