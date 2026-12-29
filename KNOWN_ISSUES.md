# VATAN `v7.7` — Bilinen Sorunlar ve İnsan/Sistem Sınırları (`KNOWN_ISSUES.md`)

Güncel yayımlı sürüm **`v7.7` (`0c9739b`, `20261229T161638Z`)** GitHub Release (`Latest`), Google Drive ve `origin/main` üzerinde yayımlanmıştır (`v7.0.0-M4`–`v3.0-orijinal` korunmaktadır). Aşağıda dürüstçe açık kalan `v7.8` hata/optimizasyon backlog'u, insan, donanım ve dağıtım sınırları listelenir:

1. **İmzasız Windows EXE'ler:** `Full`, `CommercialClean` ve `Demo` paketleri Authenticode kod imzasına sahip değildir; ilk çalıştırmada Windows SmartScreen veya Uygulama Denetimi (`Windows 4551` / `CodeIntegrity/Operational 3077`) uyarısı çıkabilir. İndirdikten sonra `SHA256SUMS-v7.7.txt` doğrulaması önerilir; imza planı [CHANGELOG.md](CHANGELOG.md) içindedir.
2. **Aktif Overlay / Sürücü ve `KP41` Makine Bulguları (`P0`, `T1`, `T3`):**
   - `e2ea32a` `soakE2ea1h` (478,94 s) koşusunda 4 overlay ve RTX `621.47` altında `nvoglv64.dll` `0xc0000409` hatası görüldü; `NVIDIA Overlay` `nvlddmkm` sıfırlaması sonrası siyah ekran üretebilir.
   - `46710f7` `soak46710f7_rtxClean_noOv` (0 overlay, RTX `621.47`) 1 sa (`3.600,339 s`) `nvlddmkm=0` ile geçti; `a575ceb` `soakA575_intelFull` ise `34,92 dk` (`11/11` geri yükleme, `0` uygulama hatası, `dedicated=0,26 MiB`) noktasında harici `Kernel-Power 41 (Bugcheck=0)` ile kesildi (kullanıcı 1 sa tekrarı istemedi; `T3` açık).
   - `T1`: Wave 2 optimizasyonları Intel `HIGH` `ch1 static` GPU süresini `-38,01%` (`11,48→7,12 ms`) düşürse de 6 aktif overlay açıkken `ch1 orbit` (`FX 56,79` VSync açık) 60 FPS altında kaldığından `T1` açık tutulur ([GP.md](final/raporlar/GP.md)).
3. **Klasik Bölüm Kuralları & `BeamCheck` Notu:**
   - `Chapter 3` ve `Chapter 5` orijinal `v3.0` hikâye/stat sınıfları (`CH3_CH5_DIFF_LINES=0`) korunur; `G6` (`GUI=41/42`, `CLI=40/42`) ve `G2` V7c dengesi (`%68,96 / %62,70 / %69,38`) `K32–K34` ile korunmuştur.
   - Ch5 projektör `BeamCheck` (`9×201×105`): `v7.7` (`OPT-2`, 24 adım + 4-çapraz anti-diyagonal `0.50` / R8 tepe `0.40` düzeltmesi) ile **`9/9` kulede `geomMiss=0/1809` merkez, `0/21708` yan kaçırma ve `reappeared=0`** sağlandı (önceki `102a9c6` Kule 6 `geomMiss=1` kapatıldı).
4. **`BUG-1` Salt Okunur Denetim Bulguları (`v7.8` Backlog):**
   - Çekirdek Kuzey Afrika/Sahra kar maskesi **TEMİZ** (`minSnowLat=34.53°N`, `winterCells=0`, `highCells=0`), ancak önceden var olan **10 hata** (`BUG1-01`..`BUG1-10`: `1 KRİTİK`, `4 YÜKSEK`, `4 ORTA`, `1 DÜŞÜK`) `v7.8` için [YAPILACAKLAR.md](YAPILACAKLAR.md) içine kaydedildi ([BUG1_REPORT.md](final/kanit/RC/review29/bug-agy18/BUG1_REPORT.md)).
5. **Ses ve Lisans Sınırları:**
   - `Full` içinde `546` Türkçe sentetik konuşma bulunur (`46710f7` ile bayt-özdeş); `5` inatçı telaffuz kaydında (`ch4_03`, `ch1_m64`, `ch4_e34`, `2/Chapter3_52`, `4/Chapter3_57`) önceki dosya korundu (`A1`/`A4` açık).
   - `Full` dış dağıtımı için `LGPL-2.1.txt` eklendi (`14` lisans, `lgpl=190/162/187`); yeniden bağlama yükümlülüğü ve ticari konuşma çözücüsü kararı açık (`A2`). `CommercialClean` ve `Demo` `MP3=0`, `LGPL=0` içerir.
6. **İnsan ve Harici Ortam Kapıları:**
   - İnsan dinleme onayı (`A4`), 5 dış oyuncu beta verisi (`G4`/`G5`), bağımsız tarihçi + TR/EN editör incelemesi (`N5`/`N7`), fiziksel 2 işletim sistemi dili (`N2`), fiziksel Windows DPI (`V3`), fiziksel gamepad (`V6`), temiz çevrimdışı standart Windows x64 hesabı (`T7`), Linux/AMD/Intel Arc GPU testi, Steamworks native SDK ve dış hukuk/mağaza incelemesi (`C1`/`C2`/`C6`).
7. **Mimari Not (`v7.8+`):**
   - `VatanFxApplication.java` (~8k satır) `ChapterOneImage.java` AST projeksiyon kurallarına bağlı olduğundan tam modülerleştirilmesi ayrı bir sürüm çalışması olarak bırakılmıştır. (Daha önce listelenen `geo/*.png` gömülü yazı notu 5 dokunun incelenmesiyle kapatıldı; `WindowsLauncher.cs` TR/EN + eski runtime temizliği ve `-Pwindows-x64` yabancı native temizliği `102a9c6` ile çözüldü.)
