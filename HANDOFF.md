# VATAN `v6.0.0-RC` — Zero-Context Geliştirici Devir Kılavuzu (`HANDOFF.md`)

Bu belge, projeyi hiçbir önceki konuşma bağlamı olmadan devralan geliştiricinin tek bakışta devam edebilmesi için hazırlanmıştır.

---

## 1. Depo, Dallar ve Kırmızı Çizgiler
- **Gerçek Git Deposu:** `O:\Vatan\_diger_kaynaklar\GitHub_Clone` (üst `O:\Vatan\src\` salt okunurdur).
- **Aktif Çalışma Dalı:** **`v6-definitive`** (yerel; push, merge veya etiket **yapılmadı**).
- **Final Kod Commit:** `63128f5` (üstünde yalnız final rapor/görsel commit'i bulunur).
- **Yerel Güvenlik Yedeği:** `backup/v6-pre-overnight` → `f65f197270e47c0dbb527ca6b95d55e3b24da4f4`.
- **Dokunulmaz Referanslar (Asla değiştirme/silme/force-push yapma):**
  - `orijinal-v3` (`b9b9fe5609671a2201d80b189338a0b78a78c91b`) + `v3.0-orijinal` etiketi
  - `main` (`6b7a89eabb1fb821c8011e48b14c4abf2889de43`, `v4.8.0`)
  - `v5-cinematic` (`7d1641133e22640ac9e073d1f21ecb8c77be74e6`, `v5.2.0`)
  - `O:\Vatan\out\artifacts\Vatan_jar\VatanBetaV3.0.exe` (`A5A1AB940C147058ADDE86A1AA4A4C21E1BD5BB1B5FD49B033D84F1752681AC0`)
  - `O:\Vatan\Exeler\` altındaki **15 arşivlenmiş EXE**
  - `src/main/java/com/vatan/chapters/ch3/` ve `ch5/` orijinal olay/stat sınıfları (`0` satır fark)

## 2. Ortam ve Tek Komut Doğrulama (Windows PowerShell 5.1)
```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\ms-21.0.11"
Set-Location "O:\Vatan\_diger_kaynaklar\GitHub_Clone"

# Çift yerel ayar test paketi (beklenen: 183/183)
.\mvnw.cmd -B test "-Duser.language=en" "-Duser.country=US"
.\mvnw.cmd -B test "-Duser.language=tr" "-Duser.country=TR"
```

## 3. Paketleme Komutları (Mutlak `-OutDir` Kullan!)
> **Önemli Not:** `scripts/package-windows.ps1` içindeki çıkarma özeti kontrolü (`Substring("$dest\VATAN".Length)`) mutlak `-OutDir` yolu bekler.

```powershell
$repo = "O:\Vatan\_diger_kaynaklar\GitHub_Clone"
# 1) Tam miras (Definitive RC)
.\scripts\package-windows.ps1 -OutDir "$repo\target\rc-definitive" -ExeName VATAN-v6.0.0-Definitive-RC-Windows-x64.exe
# 2) Ticari temiz (MP3=0, LGPL=0)
.\scripts\package-windows.ps1 -CommercialClean -OutDir "$repo\target\rc-commercial" -ExeName VATAN-v6.0.0-CommercialClean-RC-Windows-x64.exe
# 3) Ücretsiz Chapter 1 Demo (MP3=0, LGPL=0, --demo --clean-audio)
.\scripts\package-windows.ps1 -DemoBuild -OutDir "$repo\target\rc-demo" -ExeName VATAN-v6.0.0-Demo-RC-Windows-x64.exe
```

## 4. Bu Geceki Önemli Mimari / Davranış Değişiklikleri
- **`EraWorldBuilder.worldZFromNz` / `nzFromWorldZ` + `WarMap3DView.syncGlCamera` (`63128f5`):** LWJGL kuzey-yukarı SRTM ızgarası (`North = -Z`) ile birebir hizalandı; 1 hücrelik kıyı/kara orman koruması ve regresyon testi eklendi.
- **`LwjglOffscreenRenderer.java` (`1a8001b`):** Uniform önbellek, billboard parçacıklar, 12-tap Poisson PCF, `mn.b` normal map, ACES/kıyı köpüklü su, `glBlendFuncSeparate`, GPU Y-flip + `MemoryUtil.memCopy` PBO, hibrit sleep+spin frame pacer.
- **`VatanCliProbeRunner.java` (`1a8001b`):** GPU/perf/30-dk soak mantığı `VatanFxApplication`'dan ayrıştırıldı (`>= 88°C` NVML termal kesici dahil).
- **`GamepadBridge.java` (`1a8001b`):** GLFW arka plan thread yarışı giderildi (`pollOnGlThread()`).
- **`pom.xml` (`9ccb679`):** `-Pcommercial-clean` profili `com.googlecode.soundlibs:*` (`mp3spi`/`jlayer`/`tritonus-share` LGPL-2.1) bağımlılıklarını dışlar.

## 5. Öne Çıkan CLI Tanı Bayrakları
- `--gpu-mode=AUTO_DGPU|POWER_SAVING` • `--gpu-probe-out=<path.json>`
- `--perf-probe-v6=<path.json>` • `--soak-minutes=30 --fps-limit=60 --soak-out=<path.json>`
- `--window-size=WxH` • `--lang=en|tr` • `--auto-mode=atlas|director|flowchart|negotiation|settings` • `--auto-start=ch1..ch5`
- `--screenshot=<path.png> --auto-close-ms=6500` *(otomatik kapanış için `--auto-close-ms` zorunludur)*

## 6. Açık Sonraki İşler (`v6.0.1+` / Yayın Öncesi)
1. `scripts/package-windows.ps1`: göreli `-OutDir` verilirse `[IO.Path]::GetFullPath($OutDir)` ile normalize et.
2. `WindowsLauncher.cs`: `%LOCALAPPDATA%\VATAN\` eski MVID klasörlerini budama ve EN/TR ilerleme metni.
3. `ottoman_ch3_1914.png` ve `hakkari_ch5_1993.png`: pişirilmiş Türkçe yazısız alt doku varyantı.
4. `VatanFxApplication.java` modülerleştirme (`SettingsDialogController`, `CinematicDirectorView`).
5. Kod imzalama (Authenticode), native `steamworks4j`, dış insan kapalı beta, fiziksel 4K/Linux/AMD testleri ve Demo JAR'dan Ch2–Ch5 varlıklarının fiziksel ayrılması.
6. Ayrıntılı ölçümler için: [FINAL_RELEASE_AUDIT.md](FINAL_RELEASE_AUDIT.md), [PERFORMANCE_FINAL.md](PERFORMANCE_FINAL.md), [GPU_VERIFICATION_FINAL.md](GPU_VERIFICATION_FINAL.md), [VISUAL_QA_FINAL.md](VISUAL_QA_FINAL.md), [STORY_AUDIT_FINAL.md](STORY_AUDIT_FINAL.md), [COMMERCIAL_READINESS.md](COMMERCIAL_READINESS.md), [KNOWN_ISSUES.md](KNOWN_ISSUES.md).
