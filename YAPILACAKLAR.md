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
- **Item 2 (`soak46710f7_rtxClean_noOv`, 1 sa RTX 5080 `621.47`, **0 overlay**, alt `java.exe` PID `19160`):** **`3.600,339 s`**, `exit=0`, `nvlddmkm=0`, `display=0`, `whea=0`, `appErr=0`, `24/24` geri yükleme/ses, `gl=212`, maks `61,06 °C`, `dedicated 154,27→163,85 MiB` (plato `163,34–166,48`), `private 1.590,45→1.071,48 MiB`, `committed 832→288`, `direct 23,44→12,15` ([kanıt](final/kanit/RC/lab/soak46710f7_rtxClean_noOv/audit.json); not: `08:05:53–08:07:10` iki kısa `4957ab2` CPU derlemesi çakıştı).
- **Yerel aday `a575ceb` (`20261229T063939Z`, yayımlanmadı · push yok):** 3 paket (`Full` `93e532b4...`, `Clean` `cc10d3cc...`, `Demo` `6b8884c5...`), `Full` (`tr-TR`/`en-US`) **`334/334`**, `Clean`/`Demo` **`329+5`**, [`cli_a575ceb`](final/kanit/RC/cli_a575ceb/summary.json) `4/4`, [`v_probes_a575ceb`](final/kanit/RC/review29/v_probes_a575ceb/) `5/5`, [`map29_a575ceb`](final/kanit/RC/review29/map29_a575ceb/summary.json) `6/6` (`glErr=0`), [`t1-a575ceb.json`](final/kanit/RC/review29/t1-a575ceb.json) (`3×60 s`, 0 overlay, `nvlddmkm=0`; `RTX ULTRA` `3.` deneme `88 °C` kesiciyle temiz durdu).
- **`soakA575_intelFull` (Intel `Full` `a575ceb`, kısmi):** **`34,92 dk` (`2.095,13 s`, `11` döngü, `11/11` geri yükleme, `gl=212`, `0` uygulama hatası, `dedicated=0,26 MiB`)** noktasında harici yük sırasında **`Kernel-Power 41 (Bugcheck=0)`** ile kesildi (`resources.txt` sonunda `44` NUL bayt, RTX `44→82 °C`, açılışta Intel DTT `10111`, 3 IPF sağlayıcı + `PawnIO` `Degraded`, Kasım’dan beri 16 `KP41`; [`partial-summary.json`](final/kanit/RC/lab/soakA575_intelFull/partial-summary.json)). Kullanıcı 1 saat tekrarı istemedi; `T3` açık.

### Kalan Dış / Doğrulama Adımları
1. **Kullanıcı onayı gereken sistem tarafı:** `NVIDIA Overlay`’in NVIDIA App’ten kalıcı kapatılması; sürücü `621.47` yerine kararlı WHQL sürücüye dönüş (ör. `617.42` temiz kurulum / DDU). Sistem ayarı/sürücü otomatik değiştirilmez.
2. **Yeni EXE + ayrıştırılmış `T3` 1 saatlik soak (`soak235d5ac_intelFull` sonrası):**
   - `NVIDIA Overlay`, `IntelGraphicsSoftware.Overlay`, `OBS` ve `RTSS` kapalıyken RTX `soak=24,150` (1 saat) koş → çökme kesiliyor mu?
   - Sadece `RTSS` açıkken (`Application detection level: Low` ve `None`) tekrar dene.
3. **Kabul kriteri:** **`soak=24,150`** koşusunun `audit_one_hour.py` + `rotation_audit.py` + `longnmt1h.py` ile **`nvlddmkm=0`, `exit.txt=0`, `measurement1h=True`** vermesi (`T3`).

## Diğer Açık Maddeler (Kayıtlı)
- `G2` / `G6`: `K32–K34` ([KARARLAR.md](final/KARARLAR.md)) ile mevcut davranış korundu; `G4/G5` dış oyuncu verisi bekleniyor.
- `A1` / `A4`: `5` inatçı replik (`ch4_03`, `ch1_m64`, `ch4_e34`, `2/Chapter3_52`, `4/Chapter3_57`) eski dosyada korundu; insan dinleme incelemesi ve dış dağıtım hak doğrulaması açık (`LGPL-2.1.txt` `46710f7` ve `a575ceb` `Full` paketlerine eklendi).
- `T1`: Intel `HIGH` VSync açık `ch1` (`FX 53,18/54,26`) ve VSync kapalı `ch1 static` (`FX 58,83`) 60 FPS altında (`final/raporlar/GP.md`); `a575_rtx_high_off` atlandı.
- Sonraki sürüm teknik hijyeni: Dik Ch5 sırtlarında çadır zemin düzleştirme (`V4`), `AdvisorCouncil`/`en_ch1` kalan `"Janissary Çorbacı"` adları, `Vatan.java` `tasklist` `CP857` hijyeni; sistem tarafında ASUS Intel DTT/IPF sürücü güncellemesi.
- Kod imzalama: Geniş dağıtım öncesi Authenticode sertifikası (SmartScreen / App Control).
- Yayın komutları (`a575ceb` için yalnız kullanıcı onayıyla): `git push origin main`, `rclone copy ... drive:Vatan/`, `gh release upload v7.0.0-M4 ... --clobber`.
