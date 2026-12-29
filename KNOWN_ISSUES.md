# VATAN `v7.0.0-M4` — Bilinen Sorunlar ve Dürüst Sınırlar (`KNOWN_ISSUES.md`)

1. **İmzasız Windows EXE'ler:** `Full`, `CommercialClean` ve `Demo` paketleri (`46710f7` yayımlı ön sürüm ve `22acbd0` `main` yerel aday) Authenticode kod imzasına sahip değildir; ilk çalıştırmada Windows SmartScreen veya Uygulama Denetimi (`CodeIntegrity/Operational` 3077) uyarısı gösterebilir. Önce `SHA256SUMS.txt` doğrulaması önerilir; imza planı [CHANGELOG.md](CHANGELOG.md) içindedir.
2. **Eski `geo/` Dokularına Gömülü Türkçe Harita Yazıları:** `src/main/resources/geo/hakkari_ch5_1993.png` ve `ottoman_ch3_1914.png` dokularının üzerinde coğrafi Türkçe adlar doğrudan pişirilmiştir; İngilizce modda bu alt doku yazıları Türkçe kalır.
3. **Klasik Bölüm Seçenekleri ve `Ch5` Teknik Sınırları (`K32–K34`):** `Chapter 3` ve `Chapter 5` orijinal `v3.0` hikâye/stat sınıfları (`CH3_CH5_DIFF_LINES=0`) korunur; `G6` (`ch5_politik_yukselis` ve `ch5_yalniz_kurt`) için `GUI=41/42`, `CLI=40/42` bilinen sınırdır. `G2` V7c dengesi (`%68,96 / %62,70 / %69,38`) korunur.
4. **Aktif Overlay / Sürücü ve `KP41` Sistem Bulguları (`P0`, `T1`, `T3` açık):**
   - `e2ea32a` `soakE2ea1h` (478,94 s) koşusunda 4 overlay ve RTX sürücü `621.47` altında `nvoglv64.dll` `0xc0000409` hatası görüldü; `NVIDIA Overlay` `nvlddmkm` sıfırlaması sonrası siyah ekran üretebiliyor.
   - `46710f7` `soak46710f7_rtxClean_noOv` (0 overlay, RTX `621.47`) 1 sa (`3.600,339 s`) `nvlddmkm=0` ile geçti; `a575ceb` `soakA575_intelFull` ise `34,92 dk` (`11/11` geri yükleme, `0` uygulama hatası, `dedicated=0,26 MiB`) noktasında harici `Kernel-Power 41 (Bugcheck=0)` ile kesildi (kullanıcı 1 sa tekrarı istemedi; `T3` açık).
   - `T1`: Wave 2 optimizasyonları Intel `HIGH` `ch1 static` GPU süresini `-38,01%` (`11,48→7,12 ms`) düşürse de 6 aktif overlay açıkken `ch1 orbit` (`FX 56,79` VSync açık) ve `ch1 static` (`FX 59,89`) 60 FPS altında kaldığından `T1` açık tutulur ([GP.md](final/raporlar/GP.md)).
   - Ch5 projektör `BeamCheck` (`9×201×105`): `22acbd0` 32 adımlı sabit-ızgara LOD0 hesabıyla `reappeared=0/1809` (`maxRecovery<=0,000041`) elde edildi; yalnız Kule 6'da tekil üçgen-köşegeni kaynaklı `geomMiss=1` (44/48 adımda da aynı) kayıtlıdır.
5. **Ses, Yerelleştirme ve Lisans Sınırları:**
   - `Full` içinde `546` Türkçe sentetik konuşma bulunur; `5` inatçı telaffuz kaydında (`ch4_03`, `ch1_m64`, `ch4_e34`, `2/Chapter3_52`, `4/Chapter3_57`) önceki dosya korundu (`A1`/`A4` açık).
   - `Full` dış dağıtımı için `LGPL-2.1.txt` eklendi (`14` lisans); yeniden bağlama yükümlülüğü ve ticari konuşma çözücüsü kararı açık (`A2`). `CommercialClean` ve `Demo` `MP3=0`, `LGPL=0` içerir.
   - `CommercialClean`/`Demo` dışındaki 650+ MB `Full` yerel/dağıtım dışında insan dinleme onayı henüz yapılmadı.
6. **Harici / İnsan Doğrulama Eksikleri:**
   - Dış oyuncu kapalı beta verisi (`G4`/`G5`), bağımsız tarihçi + TR/EN editör incelemesi (`N5`/`N7`), fiziksel 2 işletim sistemi dili (`N2`), fiziksel Windows DPI (`V3`), fiziksel gamepad (`V6`), temiz çevrimdışı standart Windows x64 hesabı (`T7`), Linux/AMD/Intel Arc GPU testi ve Steamworks native SDK entegrasyonu açık.
   - `C2`: `STEAM_STORE_PAGE.md` kişi adı sızıntısı temizlendi; Ch5 oyun içi koruma sürer, dış hukuk/mağaza incelemesi açık (`C1`/`C6`).
7. **Kalan Küçük Teknik Borç:**
   - `VatanFxApplication.java` (~8k satır) tam modülerleştirilmesi (`SettingsDialogController`, `CinematicDirectorView`).
   - `WindowsLauncher.cs` ilerleme penceresi metinlerinin Türkçeden yerelleştirilmesi ve `%LOCALAPPDATA%\VATAN\` altındaki eski MVID klasörlerinin otomatik budanması.
   - `pom.xml` tek JAR içinde birden çok platform native'i (`win`/`linux`/`mac`) taşır; platform-bazlı paketleme EXE boyutunu küçültür.
