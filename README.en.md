[🇹🇷 Türkçe](README.md) | 🇬🇧 **English**

# VATAN: Historical Strategy Simulation (`v4.7`)

> **"Don't just read history — make the decisions yourself."**

**VATAN** is a historical strategy simulation covering turning points of Turkish history. Its **original `Beta V3.0` release was hand-crafted in Java without any AI and earned 5 stars**; it remains preserved byte-for-byte in the `orijinal-v3` memorial branch and `v3.0-orijinal` tag. The **`v4.x`** line builds on top of that original heritage with Java 21 LTS, a hardware-accelerated JavaFX 21 3D War Room, a data-driven JSON scenario engine, automated tests, and real-world satellite DEM digital twin maps.

---

## Screenshots

| Main Menu (3D War Room) | Chapter 1: Şehzade Mustafa (1080p) |
|---|---|
| ![Main Menu](docs/screenshots/menu.png) | ![Chapter 1](docs/screenshots/ch1_warroom.png) |

| Chapter 3: Enver Paşa (12 Stats + 10 Regions) | Chapter 5: Hakkari SRTM Mountains |
|---|---|
| ![Chapter 3](docs/screenshots/ch3_warroom.png) | ![Chapter 5](docs/screenshots/ch5_hakkari.png) |

| Decision Flowchart | 3D Historical Atlas (WGS84 & Elevation) |
|---|---|
| ![Decision Flowchart](docs/screenshots/flowchart.png) | ![3D Historical Atlas](docs/screenshots/atlas3d.png) |

---

## Original `v3.0` vs Current `v4.7`

| Feature | Original `Beta V3.0` (`orijinal-v3`) | Current `v4.7` (`v4`) |
|---|---|---|
| Origin | 100% hand-crafted (pre-AI) | Original core preserved + modernized |
| Playable Chapters | 2 / 5 (Ch3, Ch5) | **5 / 5** (Ch1–Ch5 — **127 events**) |
| Interface | ANSI-colored terminal | **JavaFX 21 3D War Room** + `--cli` mode |
| Map | Text-based region scores | **NASA SRTM / GEBCO DEM + Natural Earth 1:50m/1:10m** |
| Branching Flowchart & Discovery | None | Interactive **Decision Flowchart** + persistent `%` discovery |
| Voiceovers | Ch3 & Ch5 | Ch3/Ch5 + **45 Turkish voiceovers** (Ch1/Ch2/Ch4) |
| Save / Load | None | **JSON Save/Load** (`slot1`–`slot3`, `autosave`) + history log |
| Graphics Quality Tiers | None | **Low / Medium / High** (persisted in profile) |
| Adding New Chapters | Duplicate `.java` classes | Data-driven **JSON `ScenarioEngine`** |
| Automated Tests & CI | None | **71 JUnit 5 tests** + Linux/Windows GitHub Actions |
| Distribution | External link | **GitHub Releases** (Fat JAR + single Windows EXE + SHA-256) |

---

## Playable Chapters (5/5 Active)

| Chapter | Historical Figure | Period | Engine | Content |
|---|---|---|---|---|
| **Chapter 1** | **Şehzade Mustafa** | 1541–1553 | JSON `ScenarioEngine` | 15 events • 4 endings • Amasya, Manisa, Estergon, Aköyük |
| **Chapter 2** | **Sultan II. Abdülhamid** | 1876–1908 | JSON `ScenarioEngine` | 15 events • 4 endings • Yıldız, Egypt, Hejaz, Baghdad |
| **Chapter 3** | **Enver Paşa** | 1912–1922 | Original + 3D Bridge | 65 events • 6 routes |
| **Chapter 4** | **Kazım Karabekir** | 1919–1921 | JSON `ScenarioEngine` | 15 events • 4 endings • Erzurum, Sivas, Kars, Batum |
| **Chapter 5** | **Osman Pamukoğlu** | 1993–1995 | Original + 3D Bridge | 17 events • 7 endings • Real SRTM Hakkari–Cilo–İkiyaka |

---

## Software Architecture

```mermaid
flowchart TD
    UI["VatanFxApplication (JavaFX 21 3D)<br/>ReadingPane • DecisionFlowchartView • Atlas"]
    CLI["CliGameUI (--cli / Jansi)"]
    BRIDGE["GameUI Abstraction Layer"]
    ENGINE["ScenarioEngine (Ch1, Ch2, Ch4 JSON)"]
    CLASSIC["Original Chapters (Ch3: 65 events, Ch5: 17 events)"]
    MAP["WarMap3DView • GraphicsQuality<br/>DigitalTwinTerrainLoader (Cached) • TerrainMeshBuilder"]
    GEO["HistoricalGazetteer (WGS84 / PlaceRole)<br/>WarMapLayout (Locale-Independent) • RegionFocusDetector"]
    GAMEPLAY["FlowchartModel • AdvisorCouncil<br/>CommandActionEngine • HistoricalQuizBank"]
    PERSIST["SaveManager (JSON) • ProfileManager<br/>MuzikKutusu (MP3SPI / Async + Leak-Free)"]

    UI --> BRIDGE
    CLI --> BRIDGE
    BRIDGE --> ENGINE
    BRIDGE --> CLASSIC
    UI --> MAP
    MAP --> GEO
    ENGINE --> GAMEPLAY
    CLASSIC --> GAMEPLAY
    ENGINE --> PERSIST
    CLASSIC --> PERSIST
    UI --> PERSIST
```

---

## Verified Test & Performance Results

### JUnit 5 Suite (Verified under `en_US`, `Locale.ROOT`, and `tr-TR`)
- **Result:** `71 / 71` tests **PASSED** (`0` failures, `0` errors, `0` skipped).
- **Coverage:** Historical/geo/logic audit (`HistoricalGeoLogicAuditTest`), real DEM & WGS84 checks (`DigitalTwinGeoTest`), Turkish `İ/ı` cross-locale regressions (`WarMapLayoutTest`), full reachability of all 12 JSON endings & conditional choices + Ch3/Ch5 playthroughs (`StoryIntegrityTest`), flowchart & discovery math (`FlowchartModelTest`), Save/Load integrity (`SaveManagerTest`), terrain downsampling (`TerrainMeshBuilderTest`), and MP3 resource integrity (`ResourceIntegrityTest`, 360 audio assets).

### Real 3D War Room Benchmarks (`--perf-probe`)
**Environment:** Windows 11 • JDK `21.0.11` • JavaFX `21.0.5` • **`com.sun.prism.d3d.D3DPipeline`** (hardware-accelerated Direct3D).

| Chapter | Quality | Vertices | Triangles | FPS | Avg Frame (ms) | p95 Frame (ms) | Terrain Build (ms) | JVM Heap (MB) |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| Ch1 | `LOW` *(cold JIT)* | 2,928 | 5,640 | 18.06 | 58.59 | 72.58 | 0.44 | 101.31 |
| Ch1 | `MEDIUM` *(45 FPS cap)* | 6,461 | 12,600 | 34.34 | 29.27 | 32.86 | 0.08 *(cached)* | 111.90 |
| Ch1 | `HIGH` | 25,200 | 49,762 | **62.77** | **16.11** | **16.81** | **0.07** *(cached)* | 114.91 |
| Ch5 | `HIGH` | 17,600 | 34,662 | **62.44** | **16.33** | **16.90** | 40.95 *(first load)* | 118.51 |

- **Peak OS Working Set (RSS):** `703.23 MB` (includes Direct3D driver, JavaFX runtime, embedded textures, and audio engine).
- **Note:** `LOW` ran during the initial 2.4 s cold JVM/JIT warmup window; `MEDIUM` (target 45 FPS) quantized to ~34 FPS on a 60 Hz VSync clock.

---

## Build, Run & Self-Contained Windows EXE

```powershell
# Run JUnit 5 tests and build executable fat JAR (JDK 21 LTS required)
.\mvnw.cmd -B clean test package

# Launch 3D War Room
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-4.7.0.jar

# Launch classic terminal mode
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-4.7.0.jar --cli

# Build & hash-verify self-contained Windows x64 single EXE + .sha256 (no Java needed by end users)
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\package-windows.ps1
```

### SHA-256 & Code Signing Notice
- `scripts/package-windows.ps1` bundles a `jlink` Java 21 runtime into **`VATAN-3D-Windows-x64.exe`**, extracts the archive into a verification directory, checks every file's SHA-256 hash, and emits **`VATAN-3D-Windows-x64.exe.sha256`**.
- **Unsigned Executable:** The binary is currently **unsigned** (no EV/OV code-signing certificate), so Windows SmartScreen may show an "Unknown publisher" warning. Verify the SHA-256 checksum before launching.
- **Saves:** Save files and profile discovery data live under `~/.vatan/`.

---

## Preserved Memorial Branches

| Ref | Commit | Status |
|---|---|---|
| `orijinal-v3` | `b9b9fe5609671a2201d80b189338a0b78a78c91b` | Untouched pre-AI **Beta V3.0** |
| `v3.0-orijinal` | `b9b9fe5609671a2201d80b189338a0b78a78c91b` | Untouched memorial tag |
| `origin/master` | `e74def636773279a18eef31e0892c3fa15a5711f` | Untouched original history |
