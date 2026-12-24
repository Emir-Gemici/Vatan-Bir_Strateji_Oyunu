[🇹🇷 Türkçe](README.md) | 🇬🇧 **English**

# VATAN: Historical Strategy Simulation (`v4.8`)

> **"Don't just read history — make the decisions yourself."**

**VATAN** is a historical strategy simulation covering turning points of Turkish history. Its **original `Beta V3.0` release was hand-crafted in Java without any AI and earned 5 stars**; it remains preserved byte-for-byte in the `orijinal-v3` memorial branch, the `v3.0-orijinal` tag, and the original `VatanBetaV3.0.exe`. The **`v4.8`** line builds on that heritage with Java 21 LTS, a hardware-accelerated JavaFX 21 3D War Room, *Bannerlord × Detroit: Become Human*-inspired strategic and narrative depth, a data-driven JSON scenario engine, automated tests, and real-world satellite DEM digital twin maps.

---

## Screenshots

| Main Menu (3D War Room) | Chapter 1: Şehzade Mustafa (1080p) |
|---|---|
| ![Main Menu](docs/screenshots/menu.png) | ![Chapter 1](docs/screenshots/ch1_warroom.png) |

| Chapter 3: Enver Paşa (3D Campaign Regiment & 12 Stats) | Chapter 5: Hakkari SRTM Mountains |
|---|---|
| ![Chapter 3](docs/screenshots/ch3_warroom.png) | ![Chapter 5](docs/screenshots/ch5_hakkari.png) |

| Decision Flowchart & Node Inspector | 3D Historical Atlas (WGS84 & Elevation) |
|---|---|
| ![Decision Flowchart](docs/screenshots/flowchart.png) | ![3D Historical Atlas](docs/screenshots/atlas3d.png) |

---

## Original `v3.0` vs Current `v4.8`

| Feature | Original `Beta V3.0` (`orijinal-v3`) | Current `v4.8` (`main`) |
|---|---|---|
| Origin | 100% hand-crafted (pre-AI) | Original core preserved + modernized |
| Playable Chapters | 2 / 5 (Ch3, Ch5) | **5 / 5** (Ch1–Ch5 — **127 events**) |
| Interface | ANSI-colored terminal | **JavaFX 21 3D War Room** + `--cli` mode |
| Map | Text-based region scores | **NASA SRTM / GEBCO DEM + Natural Earth 1:50m/1:10m** + 3D marching regiment & siege rings |
| Branching Flowchart & Discovery | None | Interactive **Decision Flowchart + Node Inspector** + persistent `%` discovery |
| Controls & Settings | Number keys only | `WASD`/Arrows camera, `R`/`F`, `F3` telemetry, `F10` Settings, target front selector |
| Voiceovers | Ch3 & Ch5 | Ch3/Ch5 + **45 Turkish voiceovers** (Ch1/Ch2/Ch4) + single daemon SFX executor |
| Save / Load | None | **Atomic JSON Save/Load** (`slot1`–`slot3`, `autosave`) + history log |
| Graphics Quality Tiers | None | **Low / Medium / High** (persisted + material/mesh/texture caching) |
| Persistent Specialist Agents | None | **4 permanent studio agents** (history/geo, scenario, voiceover, software auditor) |
| Automated Tests & CI | None | **72 JUnit 5 tests** (`en_US` + `tr-TR` + Linux/Windows GitHub Actions matrix) |
| Distribution | External link | **GitHub Releases** (Fat JAR + single Windows EXE + BOM-free SHA-256) |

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
    UI["VatanFxApplication (JavaFX 21 3D)<br/>ReadingPane • DecisionFlowchartView • Atlas • Settings (F10) • Telemetry (F3)"]
    CLI["CliGameUI (--cli / Jansi)"]
    BRIDGE["GameUI Abstraction Layer (CAS resetIfActive)"]
    ENGINE["ScenarioEngine (Ch1, Ch2, Ch4 JSON)"]
    CLASSIC["Original Chapters (Ch3: 65 events, Ch5: 17 events)"]
    MAP["WarMap3DView • GraphicsQuality • MaterialPool<br/>DigitalTwinTerrainLoader (Cached) • TerrainMeshBuilder"]
    GEO["HistoricalGazetteer (WGS84 / PlaceRole)<br/>WarMapLayout (Locale-Independent) • RegionFocusDetector"]
    GAMEPLAY["FlowchartModel (describeNode) • AdvisorCouncil<br/>CommandActionEngine • HistoricalQuizBank"]
    PERSIST["SaveManager (Atomic JSON) • ProfileManager (Thread-Safe)<br/>MuzikKutusu (Single Executor) • UiSoundEffects (Single Executor)"]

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

## Verified Test & Steady-State Performance Results (`v4.8.0`)

### JUnit 5 Suite (Verified under both `en_US` and `tr-TR` locales)
- **Result:** `72 / 72` tests **PASSED** (`0` failures, `0` errors, `0` skipped).
- **Coverage:** Historical/geo/logic audit (`HistoricalGeoLogicAuditTest`), real DEM & WGS84 checks (`DigitalTwinGeoTest`), Turkish `İ/ı` cross-locale regressions (`WarMapLayoutTest`), full reachability of all 12 JSON endings & conditional choices + Ch3/Ch5 playthroughs (`StoryIntegrityTest`), flowchart node inspector & discovery math (`FlowchartModelTest`), Save/Load integrity (`SaveManagerTest`), terrain downsampling (`TerrainMeshBuilderTest`), and MP3 resource integrity (`ResourceIntegrityTest`, 360 audio assets).

### Real 3D War Room Benchmarks (`--perf-probe`, after 1.5 s JIT Warmup)
**Environment:** Windows 11 • JDK `21.0.11` • JavaFX `21.0.5` • **`com.sun.prism.d3d.D3DPipeline`** (hardware-accelerated Direct3D).

| Chapter | Quality | Vertices | Triangles | FPS | Avg Frame (ms) | p95 Frame (ms) | Terrain Build (ms) | JVM Heap (MB) | CPU (ms / 2.4s) |
|---|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Ch1 | `LOW` *(30 FPS cap)* | 2,928 | 5,640 | 31.47 | 31.99 | 35.17 | 0.19 *(cached)* | 132.92 | 1,437 |
| Ch1 | `MEDIUM` *(4× fewer tris)* | 6,461 | 12,600 | **62.44** | **16.11** | 17.94 | 0.07 *(cached)* | 115.24 | 1,218 |
| Ch1 | `HIGH` | 25,200 | 49,762 | **62.75** | **16.00** | **16.90** | **0.04** *(cached)* | **111.44** | **781** |
| Ch5 | `HIGH` | 17,600 | 34,662 | **62.13** | **16.44** | 17.45 | 46.37 *(first load)* | 117.37 | 1,000 |

- **Peak OS Working Set (RSS):** **`678.14 MB`** (`v4.7`: `703.23 MB` → **`-25.09 MB`**).
- **`v4.7` → `v4.8` CPU Reduction (`Ch1 HIGH`):** `1,312 ms` → **`781 ms`** (**~40% lower CPU** via pooled `PhongMaterial` instances, shared `particleMaterial`, and setup-time rotation axes).

---

## Build, Run & Self-Contained Windows EXE

```powershell
# Run JUnit 5 tests and build executable fat JAR (JDK 21 LTS required)
.\mvnw.cmd -B clean test package

# Launch 3D War Room
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-4.8.0.jar

# Launch classic terminal mode
java "-Dfile.encoding=UTF-8" --enable-native-access=ALL-UNNAMED -jar target/vatan-4.8.0.jar --cli

# Build & hash-verify self-contained Windows x64 single EXE + BOM-free .sha256 (no Java needed by end users)
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\package-windows.ps1
```

### SHA-256, Local Archive & Code Signing Notice
- `scripts/package-windows.ps1` bundles a `jlink` Java 21 runtime (including `jdk.management`) into **`VATAN-3D-Windows-x64.exe`**, extracts the archive into a verification directory, verifies every file's SHA-256 hash, and emits a BOM-free **`.sha256`** checksum file.
- Local versioned executables (`v3.0-orijinal` + `v4.0`–`v4.8.0`) are archived outside Git in **`O:\Vatan\Exeler\`**; the original `VatanBetaV3.0.exe` stays untouched in place.
- **Unsigned Executable:** The binary is currently **unsigned** (no EV/OV code-signing certificate), so Windows SmartScreen may show an "Unknown publisher" warning. Verify the SHA-256 checksum before launching.

---

## Preserved Memorial Branches

| Ref | Commit | Status |
|---|---|---|
| `orijinal-v3` | `b9b9fe5609671a2201d80b189338a0b78a78c91b` | Untouched pre-AI **Beta V3.0** |
| `v3.0-orijinal` | `b9b9fe5609671a2201d80b189338a0b78a78c91b` | Untouched memorial tag |
| Legacy `master` commit | `e74def636773279a18eef31e0892c3fa15a5711f` | Preserved inside `orijinal-v3` history (merge `4dcbd20`; separate branch ref removed) |
