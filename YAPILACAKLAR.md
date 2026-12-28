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
- **Aktif 3’lü overlay ortamı:** `NVIDIA Overlay` + `RTSS / MSIAfterburner` + `IntelGraphicsSoftware.Overlay`.

### Kalıcı Düzeltme ve Doğrulama Adımları
1. **Ayrıştırılmış yeniden üretim (kök neden tespiti):**
   - `NVIDIA Overlay`, `IntelGraphicsSoftware.Overlay` ve `RTSS` kapalıyken `soak=24,150` (1 saat) koş → çökme kesiliyor mu?
   - Sadece `RTSS` açıkken (`Application detection level: Low` ve `None`) tekrar dene.
   - Sürücü `621.47` (`32.0.16.2147`) yerine güncel / bir önceki WHQL sürücüyle karşılaştır.
2. **VATAN OpenGL / LWJGL kodu denetimi (`vatan-yazilim-denetcisi`):**
   - `soakE2ea1h` döngü `3/24` sonrası (`home` / `Ch4` → `menu` geçişi) `glDelete*`, `VBO`/`VAO`/`FBO`/`Texture` yaşam döngüsü, `glfwMakeContextCurrent` ve thread-sahipliği denetimi.
   - `WarMap3DView` / `Lwjgl` arka planında `glGetError()` + bağlam kaybı / sürücü istisnasında temiz JavaFX 3D fallback.
   - `RTSS` hook algılandığında (`Vatan.java` `configureOverlayCompatibilityProperties` / `--rtss-compat`) güvenli OpenGL bayrağı ve kullanıcı uyarısı.
3. **Kabul kriteri:** `e2ea32a` (veya düzeltilmiş yeni commit) üzerinde **`soak=24,150`** koşusunun `audit_one_hour.py` + `rotation_audit.py` + `longnmt1h.py` ile **`nvlddmkm=0`, `exit.txt=0`, `measurement1h=True`** vermesi (`T3`).

## Diğer Açık Maddeler (Kayıtlı)
- `G2` / `G6`: Osman tasarım kararı bekleniyor (denge/eşik değiştirilmeyecek).
- `A1` / `A4`: Dış dağıtım hak doğrulaması ve insan dinleme incelemesi.
- `T1`: Intel HIGH 60 FPS donanım bütçesi (`final/raporlar/GP.md`).
- Kod imzalama: Geniş dağıtım öncesi Authenticode sertifikası (SmartScreen / App Control).
- Kozmetik kast notu: `6/Chapter3_64.mp3` (Stalin telgrafı) `Emel` → `Ahmet` (isteğe bağlı).
- Yayın komutları (`T3` kapandıktan sonra kullanıcı onayıyla): `git push origin main`, `rclone copy ... drive:Vatan/`, `gh release upload v7.0.0-M4 ... --clobber`.
