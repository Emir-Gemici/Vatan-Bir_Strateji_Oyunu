🇹🇷 **Türkçe** | [🇬🇧 English](README.en.md)

# VATAN: Tarihsel Strateji Simülasyonu (`v7.8`)

> **"Tarihi sadece okumayın, kararları siz verin."**

**VATAN v7.8 · Windows x64 sürümü** · [Tam oyun · Türkçe sesli (143,03 MiB)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.8/VATAN-v7.8-Full-bbdd58b-20261229T211800Z-Windows-x64.exe) · [Tam oyun · Seslendirmesiz (63,43 MiB)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.8/VATAN-v7.8-CommercialClean-bbdd58b-20261229T211800Z-Windows-x64.exe) · [Demo · Bölüm 1 (55,03 MiB)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.8/VATAN-v7.8-Demo-bbdd58b-20261229T211800Z-Windows-x64.exe) · [SHA-256](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.8/SHA256SUMS-v7.8.txt)

**Oyun sürümü** `bbdd58b` · `20261229T211800Z` · Üç EXE de Java 21 içerir (`-Pwindows-x64`, yabancı native `0`), `WindowsLauncher` TR/EN + eski runtime temizliğine sahiptir ve imzasızdır. [İmza planı](CHANGELOG.md).

`Full` beş bölüm, 546 Türkçe sentetik konuşma (`0` eski emekli MP3) ve **80** özgün müzik/efekt (`47` kapanış + çoklu arka plan müziği rotasyonu) içerir. `CommercialClean` beş bölümü, `Demo` yalnız ilk bölümü (`16`/`6` cue) içerir. İkisinde de müzik var, MP3 ve LGPL bileşenleri yok.

- `CommercialClean` · SHA-256 `50a830a9dbbfc5105d623fff8e8599c4e4023a851001351c57bde502b22de715`
- `Demo` · SHA-256 `6b147f70b293eaad030382c2abadd4bb2d6a2d637e021f134fd517e272669ea7`
- `Full` · SHA-256 `43ae21ef3cd203f41475552e0017389719a39781eb050b743c65b6aa99451ab0`

Bu sürümde 84 saniyelik özgün ana tema müziği erken açılış + `+6,02 dB` kazanç + menüye dönüşte `startFromLead("menu")` ve mono→stereo yedek, üçüncü taraf oyun atıflarının tamamen temizlenmesi, `twin23` Intel `HIGH` PBO kare zamanlaması (`vsync=false` `8/8 FPS_CAPPED_OK`, `stale=0`, `ch1 fxP95 31,7→17,2 ms`, `tris -28,4%`; `vsync=true` `low1 57,76–59,02`, `over50Ms=0`) ve `BUG1-01..10` dijital ikiz düzeltmeleri yer alır ([DIGITAL_TWIN.md](final/raporlar/DIGITAL_TWIN.md)). [Değişiklikler](CHANGELOG.md) · [Bilinen sorunlar](KNOWN_ISSUES.md) · [Kabul durumu](final/SON_DURUM.md)

[Önceki yapıların özetleri ve sürüm geçmişi](CHANGELOG.md)

**VATAN**, Türk tarihinin kırılma noktalarını konu alan, kararlarınızla olayların seyrine, karakter psikolojisine ve dünya dengelerine yön verdiğiniz tarihsel strateji simülasyonudur. **Orijinal `Beta V3.0` sürümü hiç yapay zekâ kullanılmadan el emeğiyle Java'da yazılmış ve 5 yıldız almıştır**; tek bir byte değiştirilmeden **`orijinal-v3`** dalı, **`v3.0-orijinal`** etiketi ve `VATAN-v3.0-orijinal-BetaV3.0.exe` arşivinde anı olarak korunmaktadır. Depoda (yerel ve `origin`) **kalıcı 2-dal kuralı** geçerlidir: yalnızca **`main`** (en güncel sürüm) ve **`orijinal-v3`** dalları tutulur.

---

## İndirme Bağlantıları (Windows x64 — Java Kurulumu Gerekmez)

- [GitHub Releases](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases) · [v7.8 Release](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v7.8)
- [Google Drive sürüm arşivi (18 dosya)](https://drive.google.com/drive/folders/1yPTsyQvVgUtgkVHdCqD-K2_JYv02He7o) · [Özetler · GitHub](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.8/SHA256SUMS-v7.8.txt) · [Özetler · Drive](https://drive.google.com/file/d/1eekJjd-6otvufTIGR4dZaF7hB1i6Aj9T/view?usp=drivesdk)

| Sürüm | Tür | GitHub Releases | Google Drive | Not |
|---|---|---|---|---|
| **`v7.8 Full`** | Beş bölüm · 546 Türkçe ses · 80 cue · LGPL-2.1 | [EXE · 143,03 MiB](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.8/VATAN-v7.8-Full-bbdd58b-20261229T211800Z-Windows-x64.exe) | [EXE](https://drive.google.com/file/d/11FHy2U0F0UhRen2AJ0-qTDGQxwdRScM-/view?usp=drivesdk) | Güncel · İmzasız · `43ae21ef…` |
| **`v7.8 CommercialClean`** | Beş bölüm · 80 cue · MP3 yok | [EXE · 63,43 MiB](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.8/VATAN-v7.8-CommercialClean-bbdd58b-20261229T211800Z-Windows-x64.exe) | [EXE](https://drive.google.com/file/d/1W4pf22alzLGa6lpztVwZMd9htYADYEZ7/view?usp=drivesdk) | Güncel · İmzasız · `50a830a9…` |
| **`v7.8 Demo`** | Yalnız Bölüm 1 · 16 cue · MP3 yok | [EXE · 55,03 MiB](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.8/VATAN-v7.8-Demo-bbdd58b-20261229T211800Z-Windows-x64.exe) | [EXE](https://drive.google.com/file/d/1nXaLKVkm3I6twyRGxdwfRocVcCDEYmPh/view?usp=drivesdk) | Güncel · İmzasız · `6b147f70…` |
| `v7.7 Full` | Beş bölüm · 546 Türkçe ses · 80 cue · LGPL-2.1 | [EXE · 143,02 MiB](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.7/VATAN-v7.7-Full-0c9739b-20261229T161638Z-Windows-x64.exe) | [EXE](https://drive.google.com/file/d/1Elt7iHztk-A3th7qWhOeRR6zlRApB4Jg/view?usp=drivesdk) | Önceki sürüm · `ca2b7735…` |
| `v7.7 CommercialClean` | Beş bölüm · 80 cue · MP3 yok | [EXE · 63,42 MiB](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.7/VATAN-v7.7-CommercialClean-0c9739b-20261229T161638Z-Windows-x64.exe) | [EXE](https://drive.google.com/file/d/1nNzHrte-YPxsiWGWOxlc28HiY6Rx14-e/view?usp=drivesdk) | Önceki sürüm · `65d1c6be…` |
| `v7.7 Demo` | Yalnız Bölüm 1 · 16 cue · MP3 yok | [EXE · 55,02 MiB](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.7/VATAN-v7.7-Demo-0c9739b-20261229T161638Z-Windows-x64.exe) | [EXE](https://drive.google.com/file/d/1Hl5clgC-6fdvyYJtTzRNMOtOKcQPU6O1/view?usp=drivesdk) | Önceki sürüm · `14398bd4…` |
| `v7.0.0-M4 Full` | Beş bölüm · 546 Türkçe ses · 80 cue · LGPL-2.1 | [EXE · 143,02 MiB](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.0.0-M4/VATAN-v7.0.0-M4-Full-102a9c6-20261229T131232Z-Windows-x64.exe) | [EXE](https://drive.google.com/file/d/1_7KmbXdaLz_URpDfxHuNkbex7WY8r5VE/view?usp=drivesdk) | Önceki sürüm · `22e83059…` |
| `v7.0.0-M4 CommercialClean` | Beş bölüm · 80 cue · MP3 yok | [EXE · 63,41 MiB](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.0.0-M4/VATAN-v7.0.0-M4-CommercialClean-102a9c6-20261229T131232Z-Windows-x64.exe) | [EXE](https://drive.google.com/file/d/15WAeIhOX62ZAODx8cQW8KhtqH0VsRYuw/view?usp=drivesdk) | Önceki sürüm · `65109367…` |
| `v7.0.0-M4 Demo` | Yalnız Bölüm 1 · 16 cue · MP3 yok | [EXE · 55,02 MiB](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.0.0-M4/VATAN-v7.0.0-M4-Demo-102a9c6-20261229T131232Z-Windows-x64.exe) | [EXE](https://drive.google.com/file/d/1_VIvwpnWmx5jFpxIqoCK3JVCwU08yzF6/view?usp=drivesdk) | Önceki sürüm · `cc6a87d9…` |
| `v6.0.0` (`RC` / `RC2-final`) | Yaşayan 3D + 277 olay (`MP3=0` public / `Definitive` yerel) | [Tam oyun EXE](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v6.0.0/VATAN-v6.0.0-CommercialClean-RC-Windows-x64.exe) · [Demo EXE](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v6.0.0/VATAN-v6.0.0-Demo-RC-Windows-x64.exe) | [Drive Arşivi](https://drive.google.com/drive/folders/1yPTsyQvVgUtgkVHdCqD-K2_JYv02He7o) | Önceki sürüm (`RC2-final` yerelde arşivli) |
| `v5.2.0 Director's Cut` | JavaFX 3D + Sahne Yönetmeni | [İndir (`v5.2.0`)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v5.2.0) | [Drive Arşivi](https://drive.google.com/drive/folders/1yPTsyQvVgUtgkVHdCqD-K2_JYv02He7o) | `211,7 MB`, `4a3e6d66` |
| `v4.8.0 3D` | JavaFX 3D kararlı sürüm | [İndir (`v4.8.0`)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v4.8.0) | [Drive Arşivi](https://drive.google.com/drive/folders/1yPTsyQvVgUtgkVHdCqD-K2_JYv02He7o) | `210,7 MB`, `eae0c089` |
| `v3.0-orijinal` *(AI öncesi)* | El emeği ANSI terminal sürümü (`orijinal-v3`) | [İndir (`v3.0-orijinal`)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v3.0-orijinal) | [Drive Arşivi](https://drive.google.com/drive/folders/1yPTsyQvVgUtgkVHdCqD-K2_JYv02He7o) | `154,4 MB`, `a5a1ab94` |

> **Windows Uygulama Denetimi** bu imzasız paketi veya içindeki bir dosyayı engelleyebilir. SHA-256 dosya bütünlüğünü doğrular. Yayıncıya güven sağlamaz. Engelleme durumunda cihaz yöneticisi Olay Görüntüleyicisi → Uygulama ve Hizmet Günlükleri → Microsoft → Windows → CodeIntegrity → Operational içinde aynı saatteki 3077 kaydından dosyayı ve ilkeyi denetleyebilir. Güvenlik ayarlarını açık bırakın.

---

## Öne Çıkan Özellikler (Önceki `v6.0.0` Temeli — Arşiv Özeti)

- **PE32+ `.vgpu` Çift-Ana Bilgisayar GPU Yönlendirmesi:** `VATAN.exe` → **RTX 5080**, `VATAN-PowerSave.exe` → **Intel iGPU** (Java'sız 3 RC EXE'nin tamamında doğrulandı).
- **Birincil LWJGL 3.3.4 / OpenGL 3.3 Core 3D Motor:** Billboard parçacıklar, temel etekli 6 dönem mimarisi, 3 katmanlı köklü çamlar, 12 noktalı Poisson PCF gölge, ACES kıyı köpüklü su, kuzey-yukarı SRTM hizalaması (**0 deniz ağacı**) ve güvenli JavaFX 3D fallback.
- **Ch3 ve Ch5 konuşmaları.** Güncel yerel sürümde Türkçe replikler yeniden seslendirildi. Önceki insan kayıtları Git geçmişinde korundu.
- **6 Grafik Profili (`POTATO` → `CINEMATIC`)**, **Yaşayan 3D Dünya** (ters-VP atmosferik gökyüzü, ufuk eteği, kubbeli İstanbul/4 minare, surlu şehirler, kadırga/zırhlı filolar, dalgalanan sancaklar, modern Ch5 Hakkâri karakol/helipad/radar/monoton projektör, safir batimetrik su, `geo/*.png` dijital ikiz kabartma), **277 Olay** (`Ch1:65 + Ch2:65 + Ch3:65 + Ch4:65 + Ch5:17`), **`Full` 546 Türkçe sentetik seslendirme** (`195` senaryo + `304` klasik + `47` kapanış; `CommercialClean`/`Demo` `MP3=0`), **80 özgün müzik/efekt** (çoklu arka plan müziği rotasyonu), **60/30/10 HUD UX** (Miller `6+çekmece` Ch3, `124px` portre, bağlamsal Tur 1–3 ipucu), **Tam TR/EN yerelleştirme** ve **`v7.8` (`bbdd58b`) için `364/364` (`tr-TR`/`en-US`, `0` atlama) JUnit 5 testi** (bkz. [KNOWN_ISSUES.md](KNOWN_ISSUES.md)).

---

## Ekran Görüntüleri (`v6.0.0-RC`, Kuzey-Yukarı SRTM & RTX 5080)

| 3B Tarihî Atlas (`1920×1080`) | Ch1: Amasya & Payitaht (`2560×1600`, 16:10) |
|---|---|
| ![3B Tarihî Atlas](docs/screenshots/rc/rc_atlas_1920x1080.png) | ![Ch1 Amasya](docs/screenshots/rc/rc_ch1_amasya_2560x1600.png) |

| Ch4: Erzurum / Kars Kış (`1920×1080`) | Ch5: Hakkâri Dağları Gece (`1920×1080`) |
|---|---|
| ![Ch4 Erzurum Kış](docs/screenshots/rc/rc_ch4_erzurum_snow_1920x1080.png) | ![Ch5 Hakkâri Gece](docs/screenshots/rc/rc_ch5_hakkari_night_1920x1080.png) |

| Ch3 İngilizce Harekat Odası (`--lang=en`) | 5 Sekmeli Ayarlar (`Ekran & Canlı RTX 5080`) |
|---|---|
| ![Ch3 EN Harekat](docs/screenshots/rc/rc_ch3_en_warroom_1920x1080.png) | ![Ayarlar](docs/screenshots/rc/rc_settings_2560x1600.png) |

---

## Sürüm Karşılaştırması: `v3.0` → `v4.8.0` → `v5.2.0` → `v6.0.0` → `v7.0.0-M4` → `v7.7`

| Özellik | `Beta V3.0` (`orijinal-v3`) | `v4.8.0` | `v5.2.0` | `v6.0.0` | `v7.0.0-M4` | Güncel `v7.7` (`main`) |
|---|---|---|---|---|---|---|
| Bölüm / Olay | 2 / 5 (Ch3, Ch5) | 5 / 5 (127 olay) | 5 / 5 (127 olay) | 5 / 5 (277 olay) | 5 / 5 (277 olay) | **5 / 5 (277 olay: 65+65+65+65+17)** — `Full`: `546` TTS, `80` cue |
| Birincil 3D Motor | ANSI terminal | JavaFX 3D | JavaFX 3D (+prototip) | LWJGL 3.3.4 / OpenGL 3.3 | LWJGL 3.3.4 / OpenGL 3.3 | **LWJGL 3.3.4 / OpenGL 3.3 Core** (`TerrainIndices`, `OPT-2` `0/1809`) |
| Harici GPU Yönlendirme | Yok | Yok | Yok | PE32+ `.vgpu` Dual-Host | PE32+ `.vgpu` Dual-Host | **PE32+ `.vgpu` Dual-Host (`VATAN.exe` → RTX 5080, `PowerSave` → Intel)** |
| Ch3/Ch5 Ses Kalitesi | Ham (`35 LU` fark, 274 clip) | Ham | Ham | Remaster | Remaster | **Remaster (`2,72 LU`, `0` clip, `0,30×` ducking)** |
| Grafik Profilleri | Yok | 3 | 3 | 6 | 6 | **6 (`POTATO` → `CINEMATIC`)**, MSAA, 4K gölge, 3.600 ağaç |
| Otomatik Testler | 0 | 72 | 152 | 208 | 355 / 355 | **`359 / 359` (`0c9739b`, `Clean`/`Demo` `354+5`)** |

---

## Gerçek RTX 5080 Benchmark Özeti (`98b1df6` Yaşayan 3D, `2560×1600`, Sürücü `621.47`)

| Backend | Sahne / Profil | FPS (`1% Low`) | Ort. (ms) | DC / Üçgen | VRAM (MiB) | Sıcaklık |
|---|---|---:|---:|---:|---:|---:|
| **LWJGL OpenGL 3.3** | `ch1` `ULTRA` (`2560×1600`) | **`144,28`** (`122,84`) | `6,95` | `111 / 380.864` | `689 / 16.303` | `59 °C` |
| **LWJGL OpenGL 3.3** | `ch5` `ULTRA` (`2560×1600`) | **`138,56`** (`119,28`) | `6,95` | `60 / 186.667` | `689 / 16.303` | `60 °C` |
| **LWJGL OpenGL 3.3** | `ch1` `CINEMATIC` (VSync 60) | **`60,37`** (`55,12`) | `16,67` | `110 / 377.714` | `737 / 16.303` | `54 °C` |
| **LWJGL OpenGL 3.3** | `ch1` `ULTRA` (`1920×1080`) | **`143,71`** (`119,63`) | `6,97` | `110 / 380.002` | `651 / 16.303` | `60 °C` |
| JavaFX-3D (Prism) | `ch1` `ULTRA` (`2560×1600`) | `76,29` (`58,89`) | `13,15` | `1 / 49.762` | N/A | N/A |

Raporlar: [FINAL_RELEASE_AUDIT.md](FINAL_RELEASE_AUDIT.md) · [PERFORMANCE_FINAL.md](PERFORMANCE_FINAL.md) · [GPU_VERIFICATION_FINAL.md](GPU_VERIFICATION_FINAL.md) · [VISUAL_QA_FINAL.md](VISUAL_QA_FINAL.md) · [STORY_AUDIT_FINAL.md](STORY_AUDIT_FINAL.md) · [COMMERCIAL_READINESS.md](COMMERCIAL_READINESS.md) · [KNOWN_ISSUES.md](KNOWN_ISSUES.md) · [HANDOFF.md](HANDOFF.md)

---

## Kurulum, Derleme ve Paketleme (Windows PowerShell 5.1, JDK 21 LTS)

```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\ms-21.0.11"

# Çift yerel ayarlı testler (v7.7 / 0c9739b: 359/359)
.\mvnw.cmd -B clean test "-Dfile.encoding=UTF-8"
.\mvnw.cmd -B test "-Dfile.encoding=UTF-8" "-Duser.language=tr" "-Duser.country=TR"

# Bağımsız Windows x64 tek EXE (otomatik kanal, profil, Git SHA ve deterministik açılım klasörü damgalar)
.\scripts\package-windows.ps1 -Channel Release -OutDir "$PWD\target\v77-full"

# Ticari temiz / Demo paket (MP3=0, LGPL=0)
.\scripts\package-windows.ps1 -CommercialClean -Channel Release -OutDir "$PWD\target\v77-commercial"
.\scripts\package-windows.ps1 -DemoBuild -Channel Release -OutDir "$PWD\target\v77-demo"
```

---

## Dürüst Yayın ve Lisans Sınırları
- **EXE dosyaları kod imzasızdır** (EV/OV Authenticode sertifikası gerektirir).
- **`-Pcommercial-clean` ve `-DemoBuild`** eski `.mp3`/`voice/**` dosyalarını ve LGPL-2.1 MP3 kütüphanelerini (`mp3spi`/`jlayer`/`tritonus-share`) tamamen çıkarır (`MP3=0`, `LGPL=0`). **`Full`** sürümünde bu üç kütüphane (`196` girdi / `162` `.class` / `187` alt küme) ile özgün **`LGPL-2.1.txt`** yer alır (`244` dosya, `14` lisans).
- **C2 (Bölüm 5 gerçek kişi kuralı):** Oyun içinde Chapter 5 gerçek adı ve alternatif tarih korunur (portre yalnızca yerel adayda kabul edildi); kişinin adı, benzerliği ve sesi mağaza/tanıtım metinlerinde kullanılmaz ([SORULAR.md](final/SORULAR.md), [ASSET_LICENSES.md](docs/ASSET_LICENSES.md)).
- **Henüz yapılmayan dış doğrulamalar ve `v7.8` backlog:** Harici insan kapalı beta, 546 ses için insan dinlemesi, canlı Steamworks native SDK, fiziksel 4K monitör, canlı Linux/AMD GPU, kod imzalama ve `BUG-1` salt okunur denetiminde kayıtlı 10 mevcut bulgu (`soak46710f7_rtxClean_noOv` 1 sa RTX `nvlddmkm=0` geçti; güncel yayımlı sürüm `v7.7` / `0c9739b` — bkz. [KNOWN_ISSUES.md](KNOWN_ISSUES.md), [YAPILACAKLAR.md](YAPILACAKLAR.md)).
