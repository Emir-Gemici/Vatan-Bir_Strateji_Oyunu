🇹🇷 **Türkçe** | [🇬🇧 English](README.en.md)

# VATAN: Tarihsel Strateji Simülasyonu (`v7.0.0-M4`)

> **"Tarihi sadece okumayın, kararları siz verin."**

**Windows x64 için v7.0.0-M4 indir (Ön-Sürüm)** · [Full — Sesli (184,82 MiB)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.0.0-M4/VATAN-v7.0.0-M4-Full-c81889c-20261228T140807Z-Windows-x64.exe) · [CommercialClean — MP3=0 (64,40 MiB)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.0.0-M4/VATAN-v7.0.0-M4-CommercialClean-9c1294a-20261228T132002Z-Windows-x64.exe) · [Demo — Bölüm 1 (55,08 MiB)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.0.0-M4/VATAN-v7.0.0-M4-Demo-9c1294a-20261228T132002Z-Windows-x64.exe) · [SHA-256](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.0.0-M4/SHA256SUMS-v7.0.0-M4.txt)

**Yerel Windows adayları (yerel commit, pushlanmadı)** · **`235d5ac`** · `20261229T022919Z` (`origin/main`: `4957ab2`, yeşil CI [`52419245020`](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/actions/runs/52419245020) — Windows `162150664458` & Ubuntu `162150664173`)

Ana tema 84 saniye sürüyor. Oyunun ürettiği 63 parça (`Demo`: 11) arasında 42 puan raporu, üç erken bitiş ve Ch3’ün 60. turundaki iki karar için ayrı müzikler var. `Full` sürümünde 304 klasik sahne, 195 senaryo olayı ve 47 kapanış için 546 Türkçe sentetik konuşma kaydı bulunuyor (`546/546` `4957ab2` ile bayt-özdeş; `4957ab2` ile hatalı okunan 57 kayıt yenilendi, 20 çözülmemiş kayıt onay beklediği için korundu; medyan `−16,4 LUFS`, en yüksek tepe `−1,4 dBTP`, `47/47` kapanış kuyruğu tamam). On bir eski müzik ve efekt kaydının hiçbiri üç pakette de yok. `CommercialClean` ve `Demo` müzik içerir, MP3 ve LGPL-2.1 içermez.

- `CommercialClean` (`67.595.776` B, `MP3=0`, `LGPL=0`, `324+5` atlama) · SHA-256 `bbbf2a004abd3b3aafe98bfd8bf1774b1093681b7f29e4d83123e490dc7926cd`
- `Demo` (`57.790.464` B, yalnız Ch1, `MP3=0`, `LGPL=0`, `324+5` atlama, `Pamukoğlu` taraması `0`) · SHA-256 `d83a366bc78effbe9821d352fa6137dc16685c2bbe6c0c40fc71085dc757d0d6`
- `Full` (`150.892.544` B, `546` MP3, `329/329` TR/EN) · SHA-256 `66b3ca87c37f6424e7e5a08824a27c6dc3acf062469cac63bfff5abca7bbd6a8`

Wave 2 düzeltmeleri (`Vatan.detectActiveOverlays` Windows `tasklist` ile 4 aktif katman tespiti, `OriginalAmbientAudio.stop()` kilit dışı `join(500)`, `LwjglOffscreenRenderer` MSAA/`glFinish` koruması, TR/EN yerelleştirme ve `Demo` kredi temizliği, C2/lisans belgeleri) bu adaydadır; `CLI 4/4` (`cli_235d5ac/`), `V2/V5/V7` (`8/8`) ve `creditsContent(true)` geçti. **`soak235d5ac_intelFull` (1 saatlik Intel iGPU `Full`, 4 aktif overlay açık) tamamlandı:** `3.600,338 s`, `exit=0`, `nvlddmkm=0`, `appErr=0`, `24/24` dönüş/ses, `gl=205`, `committed 816→288 MiB`, `direct 24,73→12,04 MiB` (watcher alt `java.exe` `36952` yerine başlatıcı stub `33864`’ü izlediği için OS bellek/GPU sayacı eksik; `T3` açık). Java gömülü, başlatıcılar imzasız. NVIDIA OpenGL sürücüsü önceki `e2ea32a` temiz paketinin dayanıklılık denemesinde çöktü (`478,94 s`, `0xc0000409`); katmansız RTX 1 saatlik tekrar testi açık. `Full` dış dağıtımı öncesi özgün `LGPL-2.1.txt` eklenmeli ve eski `187` sınıf sayısı notu (`196` toplam / `162` `.class` girdi) güncellenmelidir. Aktif `O:\Vatan\VATAN-Sesli-28\VATAN-Sesli-x64.exe` hâlâ `f5d13ef` sürümüdür. İnsan dinlemesi ve dış dağıtım incelemesi açık. [Kanıt ve açık konular](YAPILACAKLAR.md) · [Değişiklikler](CHANGELOG.md). Aşağıdaki `f5d13ef`, `9c1294a`/`c64c902` ve `v6.0.0` satırları geçmiş arşiv / önceki ön-sürüm kayıtlarıdır.

*Önceki yerel aday (arşiv):* `f5d13ef` · `20261228T223440Z` — `CommercialClean` `ffd3144ee09b8a5c0e3580049ca726c332d280fe2b1b08f6050e24d4e2cfe97a`, `Demo` `d8c23214998b4f1fb048e80e45f15df4c91741a424f24255cc52f10a5c3aa9aa`, `Full` `a1c03afa4a9e70bcfd0eb4102b68e7f88a7eb8d64fad149cc9f1dd45725a9e88`.

*Önceki GitHub ön-sürüm bağlantıları (arşiv):* **28 Aralık 2026 · Ön-sürüm** &nbsp; `9c1294a` (`CommercialClean` / `Demo`) · `c64c902` (`Full`, `Canakkale` düzeltmeli; yapı `20261228T144410Z`)

Üç imzasız paket gömülü Java çalışma zamanını içerir. `CommercialClean` beş bölümü, `Demo` yalnız ilk bölümü içerir (`MP3=0`, `LGPL=0`). `Full` beş bölümü ve `508` MP3 + `LGPL-2.1` bileşenlerini içerir (dosya adı korundu, iç `BUILD.json` kaynağı `c64c902`; dosya bazlı ses yeniden dağıtım doğrulaması yapılmadı). Ayrıntılar: [CHANGELOG.md](CHANGELOG.md). Kararlı `Latest` sürüm [v6.0.0](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v6.0.0) olarak korunur.

- `CommercialClean` · SHA-256 `f114f78498a60bfb1ea5c68608acbb250ba0481b9ebee8d29430e7bb686da0d8`
- `Demo` · SHA-256 `6e51d1aa03edee5eb6bfcaa3a9c07c795476a7e63a0a96254e40e0557908d97f`
- `Full` · SHA-256 `03dbb90c47cc0806aee0d33d2e55a1a586746ee22b1b059f7152edbee7c59762`

**VATAN**, Türk tarihinin kırılma noktalarını konu alan, kararlarınızla olayların seyrine, karakter psikolojisine ve dünya dengelerine yön verdiğiniz tarihsel strateji simülasyonudur. **Orijinal `Beta V3.0` sürümü hiç yapay zekâ kullanılmadan el emeğiyle Java'da yazılmış ve 5 yıldız almıştır**; tek bir byte değiştirilmeden **`orijinal-v3`** dalı, **`v3.0-orijinal`** etiketi ve `VATAN-v3.0-orijinal-BetaV3.0.exe` arşivinde anı olarak korunmaktadır. Depoda (yerel ve `origin`) **kalıcı 2-dal kuralı** geçerlidir: yalnızca **`main`** (en güncel sürüm) ve **`orijinal-v3`** dalları tutulur.

---

## İndirme Bağlantıları (Windows x64 — Java Kurulumu Gerekmez)

- [GitHub Releases](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases)
- [Google Drive sürüm arşivi](https://drive.google.com/drive/folders/1yPTsyQvVgUtgkVHdCqD-K2_JYv02He7o)

| Sürüm | Tür | GitHub Releases | Google Drive | Not |
|---|---|---|---|---|
| `v7.0.0-M4` (`Full`) | `c64c902` (`20261228T144410Z`, `Canakkale` düzeltmeli; dosya adı korundu) · 5 bölüm + `508` MP3 + `LGPL-2.1` (imzasız) | [Release (`v7.0.0-M4`)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v7.0.0-M4) · [EXE](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.0.0-M4/VATAN-v7.0.0-M4-Full-c81889c-20261228T140807Z-Windows-x64.exe) | [EXE (184,82 MiB)](https://drive.google.com/file/d/1DtEg9T7N8lzbi53za2Utu6IUkVbW3IMx/view?usp=sharing) · [SHA-256](https://drive.google.com/file/d/1yDAfBysuFOjsITApxa_lHFSvKMvilOL9/view?usp=sharing) | `312/312` test, `243` dosya, `03dbb90c` |
| `v7.0.0-M4` (`Clean`/`Demo`) | `9c1294a` · `CommercialClean` (`64,40 MiB`) ve `Demo` (`55,08 MiB`), `MP3=0`, `LGPL=0`, imzasız | [Clean EXE](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.0.0-M4/VATAN-v7.0.0-M4-CommercialClean-9c1294a-20261228T132002Z-Windows-x64.exe) · [Demo EXE](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/download/v7.0.0-M4/VATAN-v7.0.0-M4-Demo-9c1294a-20261228T132002Z-Windows-x64.exe) | [Clean EXE](https://drive.google.com/file/d/1q3uj2WX8oarbC04T2W68rjDiW3xDrcqq/view?usp=sharing) · [Demo EXE](https://drive.google.com/file/d/1JBhWndhd1pWXiN4ZkDkRd6ss6jWgKxYw/view?usp=sharing) · [SHA-256](https://drive.google.com/file/d/1yDAfBysuFOjsITApxa_lHFSvKMvilOL9/view?usp=sharing) | TR ve EN ayrı ayrı `312/312` test geçti. |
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
- **6 Grafik Profili (`POTATO` → `CINEMATIC`)**, **Yaşayan 3D Dünya** (ters-VP atmosferik gökyüzü, ufuk eteği, kubbeli İstanbul/4 minare, surlu şehirler, kadırga/zırhlı filolar, dalgalanan sancaklar, modern Ch5 Hakkâri karakol/helipad/radar/projektör, safir batimetrik su, `geo/*.png` kabartma — not: `hakkari_ch5_1993.png` ve `ottoman_ch3_1914.png` içinde gömülü Türkçe etiketler hâlâ mevcuttur, bkz. [KNOWN_ISSUES.md](KNOWN_ISSUES.md)), **277 Olay** (`Ch1:65 + Ch2:65 + Ch3:65 + Ch4:65 + Ch5:17`), **`Full` 546 Türkçe sentetik seslendirme** (`195` senaryo + `304` klasik + `47` kapanış; `CommercialClean`/`Demo` `MP3=0`), **63 özgün müzik/efekt**, **60/30/10 HUD UX** (Miller `6+çekmece` Ch3, `124px` portre, bağlamsal Tur 1–3 ipucu), **Tam TR/EN yerelleştirme** ve **`235d5ac` için `329/329` (`tr-TR`/`en-US`, `CommercialClean`/`Demo` `324+5` atlama) JUnit 5 testi** (eski `v6.0.0` döneminde `208/208` idi).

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

## Sürüm Karşılaştırması: `v3.0` → `v4.8.0` → `v5.2.0` → `v6.0.0` → `v7.0.0-M4`

| Özellik | `Beta V3.0` (`orijinal-v3`) | `v4.8.0` | `v5.2.0` | `v6.0.0` | Güncel `v7.0.0-M4` (`main`) |
|---|---|---|---|---|---|
| Bölüm / Olay | 2 / 5 (Ch3, Ch5) | 5 / 5 (127 olay) | 5 / 5 (127 olay) | 5 / 5 (277 olay) | **5 / 5 (277 olay: 65+65+65+65+17)** — `Full`: `546` TTS, `63` parça |
| Birincil 3D Motor | ANSI terminal | JavaFX 3D | JavaFX 3D (+prototip) | LWJGL 3.3.4 / OpenGL 3.3 | **LWJGL 3.3.4 / OpenGL 3.3 Core** + JavaFX 3D fallback |
| Harici GPU Yönlendirme | Yok | Yok | Yok | PE32+ `.vgpu` Dual-Host | **PE32+ `.vgpu` Dual-Host (`VATAN.exe` → RTX 5080, `PowerSave` → Intel)** |
| Ch3/Ch5 Ses Kalitesi | Ham (`35 LU` fark, 274 clip) | Ham | Ham | Remaster | **Remaster (`2,72 LU`, `0` clip, `0,30×` ducking)** |
| Grafik Profilleri | Yok | 3 | 3 | 6 | **6 (`POTATO` → `CINEMATIC`)**, MSAA, 4K gölge, 3.600 ağaç |
| Otomatik Testler | 0 | 72 | 152 | 208 | **`329 / 329` (`235d5ac` TR/EN; temiz/demo `324+5` atlama; `origin/main` `4957ab2` CI yeşil)** |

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

# Çift yerel ayarlı testler (default ve tr-TR — 235d5ac: 329/329)
.\mvnw.cmd -B clean test "-Dfile.encoding=UTF-8"
.\mvnw.cmd -B test "-Dfile.encoding=UTF-8" "-Duser.language=tr" "-Duser.country=TR"

# Bağımsız Windows x64 tek EXE (otomatik kanal, profil, Git SHA ve deterministik açılım klasörü damgalar)
.\scripts\package-windows.ps1 -Channel M4 -OutDir "$PWD\target\m4-full"

# Ticari temiz / Demo paket (MP3=0, LGPL=0)
.\scripts\package-windows.ps1 -CommercialClean -Channel M4 -OutDir "$PWD\target\m4-commercial"
.\scripts\package-windows.ps1 -DemoBuild -Channel M4 -OutDir "$PWD\target\m4-demo"
```

---

## Dürüst Yayın ve Lisans Sınırları
- **EXE dosyaları kod imzasızdır** (EV/OV Authenticode sertifikası gerektirir).
- **`-Pcommercial-clean` ve `-DemoBuild`** eski `.mp3`/`voice/**` dosyalarını ve LGPL-2.1 MP3 kütüphanelerini (`mp3spi`/`jlayer`/`tritonus-share`) tamamen çıkarır (`MP3=0`, `LGPL=0`). **`Full`** sürümünde bu üç kütüphane (`196` toplam / `162` `.class` girdi; belgelerdeki eski `187` notu uzlaştırılmalıdır) yer alır ve dış dağıtımdan önce `scripts/licenses/LGPL-2.1.txt` eklenmelidir.
- **C2 (Bölüm 5 gerçek kişi kuralı):** Oyun içinde Chapter 5 gerçek adı ve alternatif tarih korunur (portre yalnızca yerel adayda kabul edildi); kişinin adı, benzerliği ve sesi mağaza/tanıtım metinlerinde kullanılmaz ([SORULAR.md](final/SORULAR.md), [ASSET_LICENSES.md](docs/ASSET_LICENSES.md)).
- **Henüz yapılmayan dış doğrulamalar:** Harici insan kapalı beta, 546 ses için insan dinlemesi, canlı Steamworks native SDK, fiziksel 4K monitör, canlı Linux/AMD GPU, katmansız RTX 1 saatlik soak ve sürmekte olan `soak235d5ac_intelFull` sonucu ([KNOWN_ISSUES.md](KNOWN_ISSUES.md), [YAPILACAKLAR.md](YAPILACAKLAR.md)).
