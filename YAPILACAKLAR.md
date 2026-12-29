# VATAN — Yapılacaklar Listesi

## [KRİTİK / P0] `nvlddmkm` / `nvoglv64.dll` Çökmesi ve Tam Ekran Siyah Ekran (28–29 Aralık 2026)

### Kanıtlı Bulgu
- **Olaylar (28 Aralık 2026, toplam `29` `nvlddmkm` ID `153`/`14` hatası):**
  - `21:05` (`9`), `21:06` (`7`), `21:07` (`7`) — toplam `23` hata.
  - `23:45:47–23:45:51` (`6` hata, ID `153` ×5 + ID `14` ×1) → `23:46:55` `Application Error`:
    - Uygulama: `VATAN.exe` (`7.0.0.0`, `soakE2ea1h`, `CommercialClean` `e2ea32a`, `20261228T203631Z`, `478,94 s`, döngü `3/24`, **`41,53 °C`** — ısınma değil).
    - Modül: `nvoglv64.dll` (`32.0.16.2147` / RTX 5080 Laptop sürücü **`621.47`**), kod: **`0xc0000409`**.
    - Sürücü mesajı: `NVIDIA OpenGL Driver: Unable to recover from a kernel exception. Error code: 3 (subcode 2) (pid=25104 tid=19512)`.
    - Kanıt klasörü: `final/kanit/RC/lab/soakE2ea1h/`.
- **Siyah ekran mekanizması:** `nvlddmkm` sıfırlanınca **`NVIDIA GeForce Overlay DT`** (`CEF-OSC-WIDGET`, `1706×1067`, `WS_EX_TOPMOST | WS_EX_TOOLWINDOW`) saydamlığını kaybedip tüm masaüstünü siyah örtüyor (görev çubuğu, Başlat, Alt-Tab önizlemesi ve NVIDIA sayaçları görünmeye devam ediyor). `Stop-Process -Name 'NVIDIA Overlay' -Force` ile anında düzeldi.
- **Aktif 4’lü overlay/hook ortamı (29 Aralık doğrulaması):** `NVIDIA Overlay` (`nvspcap64.dll 11.0.9.603`, `23:56:24`’te yeniden başladı), `RTSS / MSIAfterburner`, `IntelGraphicsSoftware.Overlay` ve `OBS` (`graphics-hook64.dll 1.8.7.0`).
- **Makine/sürücü kanıtı (yalnız VATAN değil):**
  - Son 7 günde **32** `nvlddmkm` olayı: `24 Ara 13:42:20` (`ID 14 PF FLR` + `LiveKernelEvent 141`), `28 Ara 21:05:08–21:07:50` (`23` hata, `ID 14 PF FLR`, `soakScore28` 20:07’de bitmişti), `28 Ara 23:45:47` (`soakE2ea1h`). Ayrıca `15 Ara 23:13/23:31` `ForzaHorizon5.exe` çöküşleri ve `WATCHDOG` (`1a8/1b8`).
  - `621.47` (`32.0.16.2147`, 28 Kasım 2026) RTX 50 serisi sürücü dalında bilinen siyah ekran / overlay / `PF FLR` kararsızlıkları bulunuyor.

### VATAN içinde uygulanan korumalar (29 Aralık 2026)
- **GLSL UB / NaN temizliği:** `LivingWorldShaders.WATER_FS` içindeki negatif tabanlı `pow(across - spread, 2.0)` → `dd * dd`; `PBR_FS`/`WATER_FS`/`SEARCHLIGHT_FS` Fresnel/rim `pow(max(0.0, ...))`; `toCam`, `V+L` ve `toL` sıfır vektör korumaları; `PostProcessHdrPass` (`BRIGHT_EXTRACT_FS`, `COMPOSITE_FS`) içinde `isnan`/`isinf` temizliği.
- **Texture unit durumu & resize güvenliği:** `LwjglOffscreenRenderer` (`rebuildRenderTargets`, `uploadEraResources` ve 4 doku yardımcısı), `PostProcessHdrPass.ensureTargets` ve `PlanarReflectionPass.ensureSize` başında `glActiveTexture(GL_TEXTURE0)`; resize/MSAA değişiminde `glFinish()` ile uçuş hâlindeki PBO/FBO okumalarının tamamlanması; `copyPbo` `mapped == null` unbind; `glFenceSync == 0` kontrolü.
- **Sürücü sürümü bazlı shader cache anahtarı:** `loadedRendererHint = actualRenderer + "|" + actualGlVersion` (eski sürücü `.bin` program ikilileri artık yüklenmez).
- **NVML GL thread ayrıştırması:** `NvmlTelemetryBridge.poll()` artık `vatan-gl-renderer` üzerinde değil ayrı `vatan-nvml-telemetry` daemon thread’inde (`1 s`, `-Dvatan.nvml.disable=true` ile kapatılabilir) çalışıyor.
- **Bağlam kaybı fallback’i ve tanılama:** `GL_ARB_robustness` (`glGetGraphicsResetStatusARB`) + kısıtlı `glGetError()` logu (`-Dvatan.gl.debug=true` ile ayrıntılı); GL döngüsü durursa `WarMap3DView` otomatik olarak `JavaFX 3D`’ye düşüyor (donmuş siyah/son kare kalmıyor).
- **Overlay/hook tespiti ve uyarı:** `Vatan.detectActiveOverlays()` + `Vatan.logOverlayWarningIfPresent(...)` (`RTSS`, `MSIAfterburner`, `NVIDIA Overlay`, `IntelGraphicsSoftware.Overlay`, `OBS`); `prism.dirtyopts` davranışı korundu.
- **Test sonucu:** `GlStabilityHardeningTest` (+4) dahil varsayılan ve `tr-TR` locale’de **`321/321`** yeşil.

### Yerel doğrulama

- `3f5a550` · Intel üzerinde GL çalışanı uygulama içinden kontrollü durduruldu. [Önceki boş arazi](final/kanit/RC/review29/glOld5R29/after.png), [düzeltilen Ch5](final/kanit/RC/review29/glFix5R29/after.png) ve [Ch3](final/kanit/RC/review29/glFix3R29/after.png). Geçiş sırasında arazi, ışık, seçim ve odak geri geliyor. Yerel sürücü hatasıyla tüm sürecin kapanması hâlâ mümkün.
- `6e15037` · Ch3 ve Ch5 için İngilizce harita etiketleri ve bölge bilgisi düzeltildi. `47d9330` ile ses kapatıldığında tekrar dinleme de devre dışı.
- `4957ab2` (`origin/main`, CI [`52419245020`](final/kanit/RC/review29/ci-4957ab2.json) yeşil): `57` hatalı okuma yenilendi ([`verified-4957ab2/`](final/kanit/RC/voice28/verified-4957ab2/audio-summary.json): medyan `-16,4 LUFS`, tepe `-1,4 dBTP`, `47/47` kapanış; `57` klip `-17,4 LUFS`, `20` belirsiz replik korundu).
- **`235d5ac` (Wave 2, yerel, `329/329` `tr-TR`/`en-US`, `Clean`/`Demo` `324+5`):** `Vatan.detectActiveOverlays()` Windows’ta `tasklist /FO CSV /NH` ile genişletildi — canlıda **4 overlay** (`RTSS`, `MSIAfterburner`, `NVIDIA Overlay`, `IntelGraphicsSoftware.Overlay`) tespit edildi. `OriginalAmbientAudio.stop()` kilit dışı `join(500)` ile güncellendi; `LwjglOffscreenRenderer.rebuildRenderTargets()` `glFinish()` sonrası reset kontrolü ve MSAA `targetRegistry` koruması aldı. `ChapterOneImage.java:312-319` Demo’da EN+TR `Pamukoğlu` kredi sızıntısını kapattı. [`cli_235d5ac/`](final/kanit/RC/cli_235d5ac/summary.json) 4/4, `V2/V5/V7` `8/8`.
- **D2 kök analizi (`#262`):** `intelFull29` ve `intelGain29` ikinci yarılarında doğrusal `rest` sızıntısı yok; dar `D2` bandını aşan sıçramalar JIT `Code` (`+7,3–8,1 MiB/sa`), `Arena Chunk` (`+24 MiB`) ve `idleF5Intel29` tekil `+7,47 MiB` native adımından kaynaklanıyor.
- **Wave 4 (`46710f7`, `329/329` `tr-TR`/`en-US`, `Clean`/`Demo` `324+5`):** Özgün `scripts/licenses/LGPL-2.1.txt` `Full` içine eklendi (`244` dosya, `14` lisans; `Clean`/`Demo` `243`/`13`, `0` MP3/`0` LGPL; `196`/`162`/`187` sayımı uzlaştırıldı). `pass3` `15/20` klip yenilendi (`yedek-4957ab2/`, `72/77` çözüldü, `5` kaldı; `verified-46710f7`: `546/546`, `-16,4 LUFS`, `-1,4 dBTP`, `47/47` kapanış). Ölü HDR kapısı açıldı (`-Dvatan.hdr.disable=true`), `AnimationTimer` VSync tüketimi eklendi (`Intel HIGH FX 42,76→59,59`, `RTX CINEMATIC FX 43,10→59,39`, `RTX ULTRA FX 72,14`, `fx95 17,22 ms`), Ch5 çadır eteği (`skirtLow=-0,85`), `Janissary Commander`, `Mustafa Kemal`, `OriginalAmbientAudio.start()` join ve `KARARLAR.md` `K32–K34` tamamlandı.
- **Item 2 (`run_soak_childpid.ps1` hazır, yükseltilmiş overlay engeli):** `O:\Vatan\_qa27\run_soak_childpid.ps1` alt `java.exe` PID çözümlemesini doğruladı (`4/4` öz-test). `IntelGraphicsSoftware.Overlay` kapatıldı; yükseltilmiş `MSIAfterburner`/`RTSS`/`RTSSHooksLoader64` ve NVIDIA App’ten yeniden başlayan `NVIDIA Overlay` nedeniyle overlay’siz **RTX 1 saatlik soak** kullanıcı overlay kapatma sonrası çalıştırılacak (`621.47` değiştirilmedi).

### Kalan Dış / Doğrulama Adımları
1. **Kullanıcı onayı gereken sistem tarafı:** `NVIDIA Overlay`’in NVIDIA App’ten kalıcı kapatılması; sürücü `621.47` yerine kararlı WHQL sürücüye dönüş (ör. `617.42` temiz kurulum / DDU). Sistem ayarı/sürücü otomatik değiştirilmez.
2. **Yeni EXE + ayrıştırılmış `T3` 1 saatlik soak (`soak235d5ac_intelFull` sonrası):**
   - `NVIDIA Overlay`, `IntelGraphicsSoftware.Overlay`, `OBS` ve `RTSS` kapalıyken RTX `soak=24,150` (1 saat) koş → çökme kesiliyor mu?
   - Sadece `RTSS` açıkken (`Application detection level: Low` ve `None`) tekrar dene.
3. **Kabul kriteri:** **`soak=24,150`** koşusunun `audit_one_hour.py` + `rotation_audit.py` + `longnmt1h.py` ile **`nvlddmkm=0`, `exit.txt=0`, `measurement1h=True`** vermesi (`T3`).

## Diğer Açık Maddeler (Kayıtlı)
- `G2` / `G6`: Osman tasarım kararı bekleniyor (denge/eşik değiştirilmeyecek).
- `A1` / `A4`: `LGPL-2.1.txt` (`Full` için eksik; JAR `196` girdi / `162` `.class` sayım notu), `20` belirsiz replik (`14 FAIL + 6 WARN`), insan dinleme incelemesi ve dış dağıtım hak doğrulaması.
- `T1`: Intel HIGH 60 FPS donanım bütçesi (`final/raporlar/GP.md`); `#264` `review29_intel_high_off` eşzamanlı yükle çakıştığı için boşta tekrar ölçüm, `AnimationTimer` VSync tüketimi ve `fpsLimit==0` PBO okuma sınırlaması.
- Sonraki sürüm teknik hijyeni: `LwjglOffscreenRenderer.java:976-977` ölü HDR kapısı (`ensureTargets`, V1:A onayı öncesi açma), Ch5 çadır eteği (`Historical3DAssetBuilder.java:861-865`, `V4`), `CharacterPsychologyEngine` `"Janissary Çorbacı"` bağ anahtarı, `BitisEkrani.java:86` `"Mustafa Kamal"` editör kontrolü, `Vatan.java` `tasklist` CP857 notu, `OriginalAmbientAudio.start()` `join` hijyeni.
- Kod imzalama: Geniş dağıtım öncesi Authenticode sertifikası (SmartScreen / App Control).
- Yayın komutları (`T3` kapandıktan sonra kullanıcı onayıyla): `git push origin main`, `rclone copy ... drive:Vatan/`, `gh release upload v7.0.0-M4 ... --clobber`.
