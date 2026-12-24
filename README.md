🇹🇷 **Türkçe** | [🇬🇧 English](README.en.md)

# VATAN: Tarihsel Strateji Simülasyonu (`v6.0.0 — Definitive Edition`)

> **"Tarihi sadece okumayın, kararları siz verin."**

**VATAN**, Türk tarihinin kırılma noktalarını konu alan, kararlarınızla olayların seyrine, karakter psikolojisine ve dünya dengelerine yön verdiğiniz tarihsel strateji simülasyonudur. **Orijinal `Beta V3.0` sürümü hiç yapay zekâ kullanılmadan el emeğiyle Java'da yazılmış ve 5 yıldız almıştır**; tek bir byte değiştirilmeden `orijinal-v3` dalı, `v3.0-orijinal` etiketi ve `VatanBetaV3.0.exe` arşivinde anı olarak korunmaktadır. Kararlı **`v4.8.0`** (`main` dalı) ve **`v5.2.0`** (`v5-cinematic` dalı, `7d16411`) de dokunulmadan saklanmıştır.

**`v6.0.0 — Definitive Edition`** (`v6-definitive` dalı) ile oyun:
- **PE32+ `.vgpu` Çift-Ana Bilgisayar GPU Yönlendirmesi** (`VATAN.exe` → **RTX 5080**, `VATAN-PowerSave.exe` → **Intel iGPU**),
- **Birincil LWJGL 3.3.4 / OpenGL 3.3 Core PBR Benzeri 3D Motor** (`2560×1600 ULTRA`: **`109,46 FPS`**, 60s soak **`109,20 FPS`**, güvenli JavaFX 3D fallback),
- **6 Kademeli Grafik Profili** (`POTATO`, `LOW`, `MEDIUM`, `HIGH`, `ULTRA`, `CINEMATIC`),
- **20 Derin Karakter Profili + Fail-Closed Epistemik Bilgi Sınırları**, **5 Bölümde Sahne Yönetmeni**, **9 Eksenli Dinamik Dünya**,
- **Tam 5 Bölüm İngilizce Yerelleştirme** (`en_ch1`, `en_ch2`, `en_ch3`, `en_ch4`, `en_ch5`),
- **5 Sekmeli `F10` Ayarlar**, yeniden atanabilir tuşlar, 5 renk körlüğü paleti, GLFW gamepad köprüsü,
- ve **`176 / 176` çift yerel ayarlı (`en_US` + `tr-TR`) JUnit 5 testi** ile olgunlaştırılmıştır.

---

## Ekran Görüntüleri (`v6.0.0 — Definitive Edition`, PE-Yamalı RTX 5080)

| Ana Menü (`2560×1600`, 16:10) | İngilizce Arayüz & Rozetler (`--lang=en`) |
|---|---|
| ![Ana Menü 2560x1600](docs/screenshots/v6_menu_2560x1600.png) | ![İngilizce Menü](docs/screenshots/v6_menu_en_clean.png) |

| LWJGL Ch1: Amasya & Payitaht (`ULTRA`, RTX 5080) | LWJGL Ch4: Erzurum / Kars Kış (`ULTRA`, RTX 5080) |
|---|---|
| ![LWJGL Ch1 Amasya](docs/screenshots/v6_lwjgl_ch1_amasya_rtx5080.png) | ![LWJGL Ch4 Erzurum](docs/screenshots/v6_lwjgl_ch4_erzurum_snow.png) |

| LWJGL Ch5: Hakkari Dağları (`ULTRA`, RTX 5080) | Ch3 İngilizce Harekat Odası (`--lang=en`) |
|---|---|
| ![LWJGL Ch5 Hakkari](docs/screenshots/v6_lwjgl_ch5_hakkari_night.png) | ![Ch3 EN Harekat](docs/screenshots/v6_ch3_en_warroom.png) |

| 5 Sekmeli Ayarlar (`Ekran & Canlı RTX 5080 Kanıtı`) | Sinematik Sahne Yönetmeni (Ch1 Açılış) |
|---|---|
| ![Ayarlar Ekran ve GPU](docs/screenshots/v6_settings_gpu_graphics.png) | ![Sahne Yönetmeni Ch1](docs/screenshots/v6_director_cinematic.png) |

---

## Sürüm Karşılaştırması: `v3.0` → `v4.8.0` → `v5.2.0` → `v6.0.0`

| Özellik | `Beta V3.0` (`orijinal-v3`) | `v4.8.0` (`main`) | `v5.2.0` (`v5-cinematic`) | Güncel `v6.0.0` (`v6-definitive`) |
|---|---|---|---|---|
| Bölüm / Olay | 2 / 5 (Ch3, Ch5) | 5 / 5 (127 olay) | 5 / 5 (127 olay) | **5 / 5 (127 olay)** — Ch3/Ch5 klasik sınıfları dokunulmadı |
| Birincil 3D Motor | ANSI terminal | JavaFX 3D | JavaFX 3D (+izole prototip) | **LWJGL 3.3.4 / OpenGL 3.3 Core** + JavaFX 3D güvenli fallback |
| Harici GPU Yönlendirme | Yok | Yok (iGPU'ya düşüyordu) | Yok (iGPU'ya düşüyordu) | **PE32+ `.vgpu` Dual-Host (`VATAN.exe` → RTX 5080, `VATAN-PowerSave.exe` → Intel)** |
| Grafik Profilleri | Yok | 3 (`LOW`/`MED`/`HIGH`) | 3 (`LOW`/`MED`/`HIGH`) | **6 (`POTATO` → `CINEMATIC`)**, MSAA, 4096² gölge, 3.600 ağaç |
| Karakter Psikolojisi | Sabit | Basit güven | 16 profil | **20 profil**, özerklik itirazı, fail-closed bilgi sınırları |
| Dünya Simülasyonu | Temel statlar | Temel + Save/Load | 8 eksen | **9 eksen** (`socialTensionRatio` + şeffaflık notu) |
| İngilizce Hikâye | Yalnız TR | Yalnız TR | Ch1/2/4 | **Tam 5 Bölüm** (`en_ch1`–`en_ch5` + TR/EN rozetler) |
| Erişilebilirlik & Kontroller | Klavye | Klavye + Fare | Çözünürlük filtreleri | **5 sekmeli `F10`**, 10 atanabilir tuş, 5 renk körlüğü paleti, GLFW gamepad |
| Otomatik Testler | 0 | 72 | 152 | **`176 / 176` (`en_US` + `tr-TR`)** |

---

## Gerçek RTX 5080 Benchmark Özeti (`2560×1600`, Aynı Süreç, Sürücü `621.47`)

| Backend | Sahne / Profil | Ort. FPS | 1% Low | Ort. (ms) | Üçgen | Ağaç | GPU % | VRAM (MiB) | Güç (W) |
|---|---|---:|---:|---:|---:|---:|---:|---:|---:|
| **LWJGL OpenGL 3.3** | `ch1` `ULTRA` (kilitsiz) | **109,46** | **92,14** | **9,15** | **126.232** | **3.600** | 44 | 682 / 16.303 | 60,70 |
| **LWJGL OpenGL 3.3** | `ch5` `ULTRA` (kilitsiz) | **106,21** | **90,06** | **9,10** | **118.270** | **3.600** | 41 | 682 / 16.303 | 58,46 |
| **LWJGL OpenGL 3.3** | `ch1` `CINEMATIC` (VSync 60, 4K gölge) | **57,77** | 52,85 | 17,42 | 123.944 | 3.600 | 26 | 731 / 16.303 | 35,95 |
| JavaFX-3D (Prism) | `ch1` `ULTRA` | 73,71 | 59,13 | 13,65 | 49.762 | 2.400 | N/A | N/A | N/A |
| JavaFX-3D (Prism) | `ch5` `ULTRA` | 70,43 | 59,26 | 14,25 | 34.662 | 2.400 | N/A | N/A | N/A |
| **60 sn Soak Testi** | `ch1` `ULTRA` (`LWJGL`) | **109,20** | **92,39** | **9,15** | Heap `476,5→270,9 MB` | — | 44 | 1.074 | 59,92 |

Ayrıntılı raporlar:
- [PERFORMANCE_BENCHMARK_V6.md](docs/PERFORMANCE_BENCHMARK_V6.md)
- [GRAPHICS_ENGINE_V6.md](docs/GRAPHICS_ENGINE_V6.md)
- [GPU_ROUTING_VERIFICATION_V6.md](docs/GPU_ROUTING_VERIFICATION_V6.md)
- [REALISM_AUDIT.md](docs/REALISM_AUDIT.md)
- [PLAYTEST_PROTOCOL.md](docs/PLAYTEST_PROTOCOL.md)
- [HANDOFF.md](HANDOFF.md) *(sıfır bağlamlı geliştirici devir kılavuzu)*

---

## Kurulum, Derleme ve Paketleme (Windows PowerShell 5.1, JDK 21 LTS)

```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\ms-21.0.11"

# Çift yerel ayarlı testler (en_US ve tr-TR)
.\mvnw.cmd -B test "-DargLine=-Dfile.encoding=UTF-8 -Duser.language=en -Duser.country=US"
.\mvnw.cmd -B test "-DargLine=-Dfile.encoding=UTF-8 -Duser.language=tr -Duser.country=TR"

# Bağımsız Windows x64 tek EXE (PE32+ .vgpu yamalı + VATAN-PowerSave.exe + SHA-256)
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\package-windows.ps1 -ExeName "VATAN-v6.0.0-Definitive-Windows-x64.exe"

# Ticari temiz paket (MP3=0, THIRD_PARTY_NOTICES.txt, commercial.clean=true)
.\mvnw.cmd -B -Pcommercial-clean clean package -DskipTests
```

---

## Dürüst Yayın ve Lisans Sınırları
- **EXE kod imzasızdır** (EV/OV sertifikası gerektirir).
- **Ticari temiz paket (`-Pcommercial-clean`)** eski `v3.0` `.mp3` ve `voice/**` dosyalarını tamamen çıkarır (`MP3_COUNT=0`).
- **Doğrulanmamış dış koşullar:** Harici insan kapalı beta testi, canlı Steamworks native SDK bağlantısı, fiziksel **4K** monitör ve canlı **Linux** GPU koşusu henüz yapılmamıştır ([HANDOFF.md](HANDOFF.md)).
