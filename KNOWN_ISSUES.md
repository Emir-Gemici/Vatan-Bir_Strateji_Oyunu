# VATAN `v6.0.0-RC` — Bilinen Sorunlar ve Dürüst Sınırlar (`KNOWN_ISSUES.md`)

1. **İmzasız Windows EXE'ler:** `Definitive-RC`, `CommercialClean-RC` ve `Demo-RC` dosyaları EV/OV Authenticode kod imzasına sahip değildir; ilk çalıştırmada Windows SmartScreen uyarısı gösterebilir. Önce `SHA256SUMS.txt` doğrulaması önerilir.
2. **Eski `geo/` Dokularına Gömülü Türkçe Harita Yazıları:** `src/main/resources/geo/hakkari_ch5_1993.png` ve `ottoman_ch3_1914.png` dokularının üzerinde coğrafi Türkçe adlar (`KATO DAĞI`, `AKDENİZ`, vb.) doğrudan pişirilmiştir; İngilizce modda bu alt doku yazıları Türkçe kalır ve 3D arazide eğrilebilir.
3. **Klasik Bölüm Seçenek Metinleri (EN Mod):** `Chapter 3` ve `Chapter 5` orijinal `v3.0` hikâye ve mekanik sınıflarına (`0` satır değişiklik) saygı gereği başlık/konuşmacı/brifing ve HUD tamamen İngilizceye çevrilmiştir; seçim düğmelerinin metinleri orijinal Türkçe `v3.0` metninden gelir (geliştirici notu sızıntısı kaldırılmıştır).
4. **Demo-RC Fiziksel Varlık Ayrımı:** `Demo-RC` çalışma zamanında `Ch2–Ch5` girişlerini kilitler (`menu`, `startChapter`, `Save/Load`, `DecisionFlowchartView`), fakat kaynak varlıklar hâlâ aynı JAR içinde yer alır.
5. **Harici Doğrulama Eksikleri:**
   - Gerçek dış insan oyuncularla **kapalı beta testi** yapılmamıştır.
   - Fiziksel **4K (3840×2160)** monitör üzerinde doğrudan ölçüm yapılmamıştır (yalnızca pencere boyutu simülasyonu; `%100` ölçekte 4K HUD kompakt görünür, Ayarlar → `%150`/`%200` ölçek önerilir).
   - Fiziksel **%200 OS DPI** testi yapılmamıştır (`scene.snapshot` mantıksal pencere boyutunu yakalar).
   - Canlı **Linux GPU (`PRIME`/`DRI_PRIME`)**, **AMD hibrit** ve **Intel Arc** donanımlarında test yapılmamıştır.
   - Gerçek **Steamworks native SDK** (`SteamUserStats` / `SteamRemoteStorage`) bağlı değildir.
6. **Ölçülen Tekil Benchmark Kare Sıçraması:** `ch1 ULTRA 2560×1600` (`R1`/`R2`) ve `ch5 ULTRA` (`R2`/`R3`) koşularının ilk 3 saniyelik örnekleme penceresinde tekil ~`20–28,5 ms` GC/zamanlayıcı sıçraması gözlemlenmiştir; `R3` `ch1 ULTRA` (`129,88 FPS` 1% low) ve `R1` `ch5 ULTRA` (`133,16 FPS` 1% low) tamamen pürüzsüzdür.
7. **Küçük Teknik Borç (`v6.0.1+`):**
   - `VatanFxApplication.java` (~5.5k satır) henüz yalnız `VatanCliProbeRunner.java` ayrıştırılmasıyla küçültülmüştür; tam modülerleştirme (`SettingsDialogController`, `CinematicDirectorView`) sonraki sürüme bırakılmıştır.
   - `WindowsLauncher.cs` ilerleme penceresi metinleri Türkçedir ve `%LOCALAPPDATA%\VATAN\` altındaki eski MVID klasörlerini otomatik budamaz.
   - `pom.xml` tek fat JAR içinde birden çok platform native'i (`win`/`linux`/`mac`) taşır; platform-bazlı paketleme EXE boyutunu küçültecektir.
