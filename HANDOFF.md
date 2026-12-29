# VATAN — Zero-Context Geliştirici Devir Kılavuzu (`HANDOFF.md`)

## 29 Aralık 2026 · Yayımlı `v7.0.0-M4` (`102a9c6` — GitHub Release + Google Drive + `origin/main`)

- **`main` (`origin/main`):** **`102a9c6`** (`20261229T131232Z`) + bu belge commit'i. **`orijinal-v3`:** `b9b9fe5` (dokunulmaz).
- **Yayımlı Paketler (`final/kanit/RC/packages/102a9c6/`, GitHub Release `v7.0.0-M4` + Google Drive + `VATAN-Sesli-x64.exe`, `11` eski MP3 = `0`, `nonWinNativeCount=0`, imzasız):**
  - `CommercialClean` (`66.491.904` B, `243` dosya, `13` lisans, `MP3=0`, `LGPL=0`, `80`/`47` cue, `350+5`) · SHA-256 `651093674eef9af144e3f84eb4d10c539db6eac97329c9dd37b10ed587c0a6f7` · [Drive](https://drive.google.com/file/d/15WAeIhOX62ZAODx8cQW8KhtqH0VsRYuw/view?usp=drivesdk)
  - `Demo` (`57.689.600` B, `243` dosya, `13` lisans, yalnız Ch1, `260` sınıf, `0` `Pamukoğlu`, `16`/`6` cue, yansıma: `uEraId=false`, `MP3=0`, `LGPL=0`, `350+5`) · SHA-256 `cc6a87d95ed97d6922f6a93486785adc82ee57fb4541718b12ecab4bc00f9b0c` · [Drive](https://drive.google.com/file/d/1_VIvwpnWmx5jFpxIqoCK3JVCwU08yzF6/view?usp=drivesdk)
  - `Full` (`149.962.752` B, `244` dosya, `14` lisans incl. `LGPL-2.1.txt`, `546` MP3 `46710f7` ile bayt-özdeş, `lgpl=190/162/187`, `80`/`47` cue, `355/355` TR/EN) · SHA-256 `22e830596e4b9214f543b456ef607d7cfc98da379615ca37fa00f4599ed8928e` · [Drive](https://drive.google.com/file/d/1_7KmbXdaLz_URpDfxHuNkbex7WY8r5VE/view?usp=drivesdk)
- **Doğrulama:** `test-suites.json` `355/355` TR/EN (`350+5` Clean/Demo), `0` deprecation uyarısı, `beam-check.csv` `9/9` (`reappears=0`), `beamcheck-codex.csv` `reappeared=0/1809` (`geomMiss=1`), `snow-cells.csv` temiz, `playlist-device-{full,demo}.csv` `0` açık hat, `cli_102a9c6` `4/4`, `v_probes_102a9c6` `4/4` + `demo1`, `map29_102a9c6` `6/6` görsel onaylı. `ch3`/`ch5` (`0` diff), `%USERPROFILE%\.vatan` (`200` dosya, `623C91BC...F41BF0`), `yedek-*` korundu.

## Arşiv · `22acbd0` (`20261229T111926Z`)

- **`main` (`origin/main` pushlandı):** `22acbd0` (`b5579b5` → `f47aaf6` → `8627b0f` → `0e0dbf2` → `22acbd0`, `BUILD_ID=20261229T111926Z`) + bu belge commit'i. **`orijinal-v3`:** `b9b9fe5` (dokunulmaz). **GitHub Release `v7.0.0-M4` & Google Drive** onay alınana kadar `46710f7` (`20261229T042040Z`) üzerinde kalır.
- **Paketler (`final/kanit/RC/packages/22acbd0/`, `11` eski MP3 = `0`, imzasız):**
  - `CommercialClean` (`67.628.544` B, `243` dosya, `13` lisans, `MP3=0`, `LGPL=0`, `80`/`47` cue, `349+5`) · SHA-256 `c90a4ce90b530a92b532f063eaff31e5c96eb02d6cc251b8a6df3b7ea5153eb6`
  - `Demo` (`57.808.384` B, `243` dosya, `13` lisans, yalnız Ch1, `260` sınıf, `0` `Pamukoğlu`, `16`/`6` cue, yansıma: `PBR_INST_VS`/`PARTICLE_VS` `uEraId=false`, `MP3=0`, `LGPL=0`, `349+5`) · SHA-256 `35eb3471a77e79521bf0a39f08fec6eb50370f168a15995c1475c9d1c8bb2654`
  - `Full` (`151.099.392` B, `244` dosya, `14` lisans incl. `LGPL-2.1.txt`, `546` MP3 `46710f7` ile bayt-özdeş, `lgpl=190/162/187`, `80`/`47` cue, `354/354` TR/EN) · SHA-256 `4848476c95fc81dc97afdaefaab4d24862c267b3495b046f26bcb34a8163f250`
- **Doğrulama:** `beam-check.csv` `9/9` kule zeminin üstünde (`+1,845..+2,205`), `reappears=0`; Codex `beamcheck-codex.csv` `reappeared=0/1809` (`maxRecovery<=0,000041`, Kule 6 `geomMiss=1` — 44/48 adımda da aynı); `snow-cells.csv` `southernNonZero=0, seaNonZero=0`; `playlist-device-{full,demo}.csv` `0` açık hat; `cli_22acbd0` `4/4` (`en3=66, en5=18, tr3=66, tr5=18`, `err=false`); `v_probes_22acbd0` `4/4` + `demo1` (`60,20 FPS`, `Intel(R) Graphics`); `map29_22acbd0` `6/6` görsel onaylı. `T1` (`t1-opt-intel.json`, 6 overlay) `ch1 static` GPU `-38,01%`, ama `T1` ve `T3` açık.
- **Temizlik & koruma:** `8,32 GiB` geçici derleme/ev silindi (`C:` `451,28 GB`, `O:` `355,99 GB` boş); `packages/{46710f7,a575ceb,8627b0f,22acbd0}`, `O:\Vatan\VATAN-Sesli-28\`, `ch3`/`ch5` (`0` diff) ve `%USERPROFILE%\.vatan` (`200` dosya, `profile.json` `623C91BC...F41BF0`) dokunulmadı.

## 29 Aralık 2026 · Yerel aday `a575ceb` *(arşiv)*

- **`main` (yerel):** `a575ceb` (`ce11be7` + `a575ceb`, `20261229T063939Z`). **`origin/main`:** `31c9aaa` (`46710f7` belgeleri, [CI `52449956263`](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/actions/runs/52449956263) yeşil). **`orijinal-v3`:** `b9b9fe5` (dokunulmaz). Push, etiket, Release ve Drive güncellemesi yapılmadı.
- **Yerel paketler (`final/kanit/RC/packages/a575ceb/`, `11` eski MP3 = `0`, imzasız):**
  - `CommercialClean` (`67.600.896` B, `243` dosya, `13` lisans, `MP3=0`, `LGPL=0`, `329+5`) · SHA-256 `cc10d3cc68db9ee70c45acaa016929166ec35f211767626487d7524c33f30b88`
  - `Demo` (`57.794.048` B, `243` dosya, `13` lisans, yalnız Ch1, `258` sınıf, `0` `Pamukoğlu`, `PBR_INST_VS`/`PARTICLE_VS` `uEraId=false`, `MP3=0`, `LGPL=0`, `329+5`) · SHA-256 `6b8884c56aa18f8f99b380136b76263be29eec6818b70393895dd657ada06e71`
  - `Full` (`151.072.256` B, `244` dosya, `14` lisans incl. `LGPL-2.1.txt`, `546` MP3 `46710f7` ile bayt-özdeş, `lgpl=196/162/187`, `334/334` TR/EN) · SHA-256 `93e532b4e68f2bf0bd65c4f00e036cf0247de7c6eab4fc5ffb9d3fcd747fcaf2`
- **Doğrulama:** `cli_a575ceb` `4/4`; `v_probes_a575ceb` `5/5` (`glErr=0`); `map29_a575ceb` `6/6` (`glErr=0`, görsel doğrulandı); [`t1-a575ceb.json`](final/kanit/RC/review29/t1-a575ceb.json) (`3×60 s`, 0 overlay, HDR açık, `nvlddmkm=0`: `Intel HIGH` VSync açık `ch1 53,18/54,26` `ch5 59,89/59,49`, VSync kapalı `ch1 58,83/59,94` `ch5 59,93/59,96`, `RTX CINEMATIC FX 59,66` `53–54 °C`, `RTX ULTRA n=2 GL 377,67 / FX 82,83`, 3. deneme `88 °C` kesiciyle durdu, `rtx_high_off` atlandı). `T1` açık.
- **Dayanıklılık & PC adli bulgusu:** [`soak46710f7_rtxClean_noOv`](final/kanit/RC/lab/soak46710f7_rtxClean_noOv/audit.json) (1 sa RTX `621.47`, 0 overlay): `3.600,339 s`, `exit=0`, `nvlddmkm=0`, `24/24`, `gl=212`, maks `61,06 °C`, `dedicated 154,27→163,85 MiB` (iki kısa `4957ab2` CPU derlemesi çakıştı). [`soakA575_intelFull`](final/kanit/RC/lab/soakA575_intelFull/partial-summary.json) (Intel `Full`): `34,92 dk` (`11` döngü, `11/11`, `gl=212`, `0` uygulama hatası, `dedicated=0,26 MiB`) noktasında **`10:55:07` `Kernel-Power 41 (Bugcheck=0)`** ile kesildi (`resources.txt` sonunda `44` NUL bayt, harici yük sırasında RTX `44→82 °C`, açılışta Intel DTT `10111`, 3 Intel IPF sağlayıcı + `PawnIO` `Degraded`, Kasım’dan beri 16 `KP41`). Kullanıcı 1 sa tekrarı istemedi; `T3` açık. `%USERPROFILE%\.vatan` (`200` dosya, `profile.json` `623C91BC...F41BF0`) dokunulmadı.

## 29 Aralık 2026 · Önce bu kayıt (`46710f7` — Wave 4)

- Ürün `46710f7` (`20261229T042040Z`), belge güncellemesi `31c9aaa`. [Windows ve Ubuntu](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/actions/runs/52449956263) geçti. [GitHub ön sürümü](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v7.0.0-M4) ve [Drive arşivi](https://drive.google.com/drive/folders/1yPTsyQvVgUtgkVHdCqD-K2_JYv02He7o) aynı üç dosya adını, boyutu ve özeti listeliyor.
- **Paketler (`final/kanit/RC/packages/46710f7/`, `11` eski MP3 = `0`):**
  - `CommercialClean` (`67.597.312` B, `243` dosya, `13` lisans, `MP3=0`, `LGPL=0`, `324+5`) · SHA-256 `0271b65dc5ccd1a72a9e4bca359518a724e108e2eefb391ed5ce885dcf06f113`
  - `Demo` (`57.791.488` B, `243` dosya, `13` lisans, yalnız Ch1, `0` `Pamukoğlu`, `MP3=0`, `LGPL=0`, `324+5`) · SHA-256 `822757359c3b558a2fea1d10b0e69d6b1dc332251ecebdbd53cbada3ba466a1f`
  - `Full` (`151.068.160` B, `244` dosya, `14` lisans incl. `LGPL-2.1.txt`, `546` MP3, `329/329` TR/EN) · SHA-256 `c324e3585c93026cd39a5a36c72649333aaa0d90b6a557564cf2950fe12d59a2`
- **Doğrulama:** `verified-46710f7/`: `pass3` `15/20` (`72/77` çözüldü, `5` kaldı), `546/546` PCM, `-16,4 LUFS` / `-1,4 dBTP`, **`47/47` kapanış**. Wave 4 perf (`20 s`, aktif overlay): `Intel HIGH FX 42,76→59,59` (`gpu 8,29 ms`, `wm=0`), `RTX CINEMATIC FX 43,10→59,39`, `RTX ULTRA GL 340,29 / FX 72,14 / fx95 17,22 ms`. `K32–K34` tasarım kararları `final/KARARLAR.md` içinde.
- `O:\Vatan\VATAN-Sesli-28\VATAN-Sesli-x64.exe` ve `index.html` aynı 546 kaydı kullanıyor. [Karşılaştırmada](final/kanit/RC/review29/ses-karsilastir.html) 72 değişiklik ve ayrı tutulan beş deneme var. `yedek-f5d13ef` ile `yedek-4957ab2` saklanır. İlk yedekte 546, ikincide 20 kayıt var. Yeni ses üretimi başlatma.
- EXE’ler imzasız. [İmza planını](CHANGELOG.md) ve [son ölçümleri](final/SON_DURUM.md) incele. Windows ilkelerini, sürücüyü ve ekran katmanlarını değiştirme. Eski test arşivleri gerektiğinde kayıtlı Git sürümünden yeniden üretilir.

### Arşiv · `235d5ac` (`origin/main`: `9eddb04`)

- **`main` (yerel):** **`235d5ac`** (`235d5aca1b2a0bc1964082f207be73910db311dd`), `BUILD_ID=20261229T022919Z` (Wave 2 düzeltmeleri + `ChapterOneImage.java:312-319` Demo kredi temizliği). Push/etiket/release/Drive yapılmadı.
- **`origin/main`:** **`4957ab2`** — yeşil CI [`52419245020`](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/actions/runs/52419245020) (Windows `162150664458` & Ubuntu `162150664173`). `57` hatalı ses kaydı (`18` klasik + `39` senaryo) `4957ab2`'de yenilendi, `20` çözülmemiş kayıt onay beklediği için korundu.
- **Paketler (`final/kanit/RC/packages/235d5ac/`, `243` dosya, `13` lisans, `11` eski MP3 = `0`):**
  - `CommercialClean` (`67.595.776` B, `MP3=0`, `LGPL=0`, `324+5` atlama) · SHA-256 `bbbf2a004abd3b3aafe98bfd8bf1774b1093681b7f29e4d83123e490dc7926cd`
  - `Demo` (`57.790.464` B, yalnız Ch1, `MP3=0`, `LGPL=0`, `324+5` atlama, `Pamukoğlu` = `0`) · SHA-256 `d83a366bc78effbe9821d352fa6137dc16685c2bbe6c0c40fc71085dc757d0d6`
  - `Full` (`150.892.544` B, `546` MP3 `4957ab2` ile bayt-özdeş, `329/329` TR/EN, `63` parça) · SHA-256 `66b3ca87c37f6424e7e5a08824a27c6dc3acf062469cac63bfff5abca7bbd6a8`
- **Doğrulama özeti (`235d5ac`):** `Full` (`tr-TR`/`en-US`) `329/329`, `Clean`/`Demo` `324+5` atlama; `CLI 4/4` (`cli_235d5ac/`), `creditsContent(true)`, `OriginalAmbientAudio` (`openAfter=0`), canlı 4 katman tespiti ve `V2/V5/V7` `8/8` (`out-235d5ac/`) geçti. **`verified-4957ab2/`:** `546/546` çözme, medyan `−16,4 LUFS` (57 yenilemede `−17,4 LUFS`), en yüksek tepe `−1,4 dBTP`, `47/47` kapanış kuyruğu (insan dinlemesi açık).
- **Süren ve açık işler:** **`soak235d5ac_intelFull` (1 saat Intel `Full`, 4 overlay açık) tamamlandı:** `3.600,338 s`, `exit=0`, `nvlddmkm=0`, `appErr=0`, `24/24` dönüş/ses, `gl=205`, `committed 816→288 MiB`, `direct 24,73→12,04 MiB`, ikinci yarı `Code +4,79 MiB` (watcher `java.exe` `36952` yerine başlatıcı stub `33864`’ü izlediği için OS bellek/GPU sayacı yeniden ölçülmeli; `T3` açık). Katmansız RTX 1 saatlik soak açık (`e2ea32a` `478,94 s`'te `nvoglv64.dll` `0xc0000409` ile çöktü). `Full` dış dağıtımı için özgün `scripts/licenses/LGPL-2.1.txt` eksik (`196` toplam / `162` `.class` girdi; eski `187` notu uzlaştırılmalı). C2: Ch5 kişi adı/alternatif tarih oyun içinde korunur; mağaza/tanıtımda adı, benzerliği ve sesi kullanılmaz (`final/SORULAR.md`). Aktif `O:\Vatan\VATAN-Sesli-28\VATAN-Sesli-x64.exe` hâlâ `f5d13ef` (üzerine yazılmadı).

### Arşiv · `f5d13ef` · `20261228T223440Z`

Ana tema 84 saniye sürüyor. Oyunun ürettiği 63 parça arasında 42 puan raporu, üç erken bitiş ve Ch3’ün 60. turundaki iki karar için ayrı müzikler var. `Full` sürümünde 304 klasik sahne, 195 senaryo olayı ve 47 kapanış için 546 Türkçe konuşma kaydı bulunuyor. Ch3 ve Ch5’te 302 kayıt TTS ile yeniden okundu. Ch3’ün 56. ve 65. turlarındaki eksik iki kayıt tamamlandı. On bir eski müzik ve efekt kaydının hiçbiri pakette yok. `CommercialClean` ve `Demo` müzik içerir, MP3 içermez.

- `CommercialClean` · SHA-256 `ffd3144ee09b8a5c0e3580049ca726c332d280fe2b1b08f6050e24d4e2cfe97a`
- `Demo` · SHA-256 `d8c23214998b4f1fb048e80e45f15df4c91741a424f24255cc52f10a5c3aa9aa`
- `Full` · SHA-256 `a1c03afa4a9e70bcfd0eb4102b68e7f88a7eb8d64fad149cc9f1dd45725a9e88`

18 kapanışın ve bir sahnenin sesini 1,5 dB kıstık. 546 kaydın tümü −1 dBTP tepe sınırını karşılıyor. Java gömülü, başlatıcılar imzasız. NVIDIA OpenGL sürücüsü önceki `e2ea32a` temiz paketinin dayanıklılık denemesinde çöktü. [Kanıt ve açık konular](YAPILACAKLAR.md). Mevcut ön sürüm bağlantıları daha önceki dosyalara aittir.

[Üç SHA-256](final/kanit/RC/packages/f5d13ef/SHA256SUMS.txt) ve [EXE denetimleri](final/kanit/RC/voice28/verified-f5d13ef/checked.json) yerel kanıt klasöründe. AGY önceki EXE’deki 546 kaydı ve bu adayda seviyesi değişen [19 dosyanın süresini](final/kanit/RC/voice28/verified-f5d13ef/gain-audit.json) bağımsız doğruladı. Dinlemek için `O:\Vatan\VATAN-Sesli-28\index.html`, oynamak için aynı klasörde `VATAN-Sesli-x64.exe`. Bu sürümde ayrı yürütülen GPU değişiklikleri yok. EXE’ler Git dışında tutuluyor. Dış yükleme veya yayın yapılmadı.

- Yerel [tam oyun](windows/VATAN-v7.0.0-M4-CommercialClean-9c1294a-20261228T132002Z-Windows-x64.exe) ve [SHA-256](windows/VATAN-v7.0.0-M4-CommercialClean-9c1294a-20261228T132002Z-Windows-x64.exe.sha256) kaynak `9c1294a` ile üretildi. İki iç başlatıcı ve dış EXE imzasız. Arkadaşın cihazında ilke engelinin kalktığı doğrulanmadı. Cihaz yöneticisi CodeIntegrity/Operational 3077 olayındaki dosya ve ilkeyi kontrol etmeli. Güvenlik ayarını değiştirme. İzinli imza sertifikası sağlandığında temiz kaynakta `scripts/package-windows.ps1 -CommercialClean -SigningThumbprint <parmak-izi>` kullan, son imzadan sonra yeni özeti doğrula.

- 28 Aralık’ta `agy-start` ile Helium xhigh bağlandı. Codex tek yazar. AGY salt okunur incelemede imza sırasını ve tam EXE özetini doğruladı. Tam oyun ile SHA-256 dosyası `aa88285` yerel commit’inde. Demo ve diğer ikili çıktılar Git dışında. Push ve yayın yok.

Güncel bitirme görevi için [Osman’ın kararları](final/SORULAR.md) önceki izinlerin önüne geçer. Bu görevde push ve yayın yok. Ayar değişimi gerektiğinde Osman’a kısa gerekçeyle haber ver.

- Model seçimi · Ayarı Osman değiştirir. Geçiş gerektiğinde hangi ayarı neden önerdiğini o anda söyle. Salt metin, rutin düzeltme, derleme ve testler için High, yeni plan, tıkanma, karmaşık neden analizi veya çelişkili ölçümler için Astra 6.3 Max iste. Zor kısım bittiğinde High’a dönüşü de bildir.
- AGY seçimi · Codex koordine ederken tek yoğun görev için önce Helium xhigh öner. Birbirinden bağımsız birçok iş ve ek koordinasyon ihtiyacı doğarsa Neon xhigh yönetiminde Helium high öner. Seçimi otomatik değiştirme. AGY bağlantısı, kota, tek yazarlık ve açık görev izinlerini denetle. Alt ajan kısıtını kendiliğinden kaldırma.
- İletişim · Osman’dan işlem istediğinde **SENİN YAPMAN GEREKEN** başlığını kullan. Yanıttan bağımsız işe devam et. 15 dakika yanıt gelmezse mevcut yetkiler içinde kaldığın yerden ilerle. Sessizlik yeni izin vermez.

Etkin dal `main`. [Güncel durum](final/DURUM.md), [sınırlar](final/PROGRAM.md), [yerel denetim](final/raporlar/RC.md) ve [değişiklikler](CHANGELOG.md) aşağıdaki eski devirden önceliklidir. GQ2 ve önceki işleri tekrarlama. GL görevini otomatik yeniden gönderme.

Ürün `9c1294a` · `7.0.0-M4` · `20261228T132002Z`. İki pakette de MP3 yok. [Doğrulama](final/kanit/RC/packages/9c1294a/independent-audit.json) ve [imza planı](CHANGELOG.md). Dış EXE hariç [87 ayrı dosyadan](final/kanit/RC/packages/9c1294a/native-signatures.csv) 41’i imzasız. [JAR içindeki 59 Windows dosyasından](final/kanit/RC/packages/9c1294a/jar-native.json) 12’sinde PE sertifika tablosu boş. Diğerlerinin güven zinciri bu taramada doğrulanmadı. Betik yalnız üç başlatıcıyı imzalar. Zaman damgası ve üçüncü taraf bileşenlerin yayıncı güveni dağıtımdan önce ayrıca doğrulanmalı.

- `CommercialClean` · SHA-256 `f114f78498a60bfb1ea5c68608acbb250ba0481b9ebee8d29430e7bb686da0d8`
- `Demo` · SHA-256 `6e51d1aa03edee5eb6bfcaa3a9c07c795476a7e63a0a96254e40e0557908d97f`

Testler yalnız boş, bağımsız kullanıcı kökü ve etkin profil koruması ile çalışır. GO sırasında gerçek profil ve üç kontrol noktası etkilendi. Kullanıcının dizinine okuma veya geri yükleme için dönme. [Kayıt](final/raporlar/GO.md). Eski talimatlarla sürüm üretme, dal açma veya yayımlama.

## Önceki devir · 25 Aralık

Bu belge, projeyi ve aktif denetim/düzeltme sürecini hiçbir önceki konuşma bağlamı olmadan devralan hesabın/geliştiricinin tek bakışta kaldığı yerden devam edebilmesi için hazırlanmıştır.

- **Güncelleme:** 25 Aralık 2026 (Living 3D + 277 Olay + 195/195 Ses — `98b1df6`)
- **Gerçek Git Deposu:** `O:\Vatan\_diger_kaynaklar\GitHub_Clone` (üst `O:\Vatan\src\` salt okunurdur)

---

## 1. Dallar, Commitler ve Kırmızı Çizgiler
- **KALICI 2-DAL KURALI (26 Aralık 2026 — ASLA İHLAL ETME):** Yerel ve `origin` depoda **Yalnızca 2 dal bulunur:**
  - **`main`** — aktif geliştirme dalı ve en güncel sürüm hattı (**`v7`, `v6`, `v5`, `feature/*` vb. hiçbir yeni dal açılmaz/pushlanmaz**; tüm çalışmalar doğrudan `main` üzerinde yürütülür).
  - **`orijinal-v3`** (`b9b9fe5609671a2201d80b189338a0b78a78c91b`) + **`v3.0-orijinal`** etiketi — dokunulmaz AI öncesi Beta V3.0 anı dalı.
- **Yayın & Arşiv Kuralı:** Tüm önemli sürümlerde (`v3.0-orijinal`, `v4.8.0`, `v5.2.0`, `v6.0.0`, `v7.0.0-M4`...) GitHub Releases açıklamaları hem **GitHub Releases** dosyalarını hem **Google Drive** arşiv bağlantısını (`https://drive.google.com/drive/folders/1yPTsyQvVgUtgkVHdCqD-K2_JYv02He7o`) içerir.
- **Dokunulmaz Referanslar (Asla değiştirme/silme/force-push yapma):**
  - `orijinal-v3` dalı ve `v3.0-orijinal` etiketi
  - `O:\Vatan\Exeler\` altındaki arşivlenmiş EXE'ler ve `VatanBetaV3.0.exe`
  - `src/main/java/com/vatan/chapters/ch3/` ve `ch5/` orijinal olay/stat sınıfları (`CH3_CH5_DIFF_LINES=0`)
  - Kullanıcı onayı olmadan `push`, yeni dal/etiket, GitHub Release veya Drive güncellemesi yapma.
- **Git Durumu (`origin/main` Wave 1 + Ch3 Cila ile `1e7ea1e` sonrası güncellendi):**
  1. **`23ae926`** — `fix(ui)`: gerçek `StageStyle.UNDECORATED` çerçevesiz tam ekran, içeriğe oturan kompakt modallar (`DisplayPreset.clampModalSize`), koyu bronz kontroller ve `ESC`/`F11` düzeltmeleri (`186/186` test).
  2. **`83c6a6a`** — `fix(audio,ui)`: `MuzikKutusu.oynatInternal` `durdur()` self-cancellation düzeltmesi, ducking + unmute BGM resume, modal boyutlandırma (`188/188` test).
  3. **`2ccaa76`** — `fix(ui)`: dikey toast/pulse/intro sütun sınırı, Ch3/Ch5 "Ani Gelişmeler" modal kartı (`ClassicRandomEventFormatter`, `192/192` test).
  4. **`88db531`** — `fix(content,audio,balance)`: `hangisi.mp3`/`geldikGidiyoruz.mp3` kaldırıldı, Ch3/Ch5 metin temizliği ve final denge düzeltmeleri, Ch1/Ch2 rota müzik düzeltmesi.
  5. **`78b3349`** — `fix(build,ci,docs)`: `-Pcommercial-clean` paketlemede test zorunluluğu, release workflow ve lisans/mağaza dokümanları.
  6. **`fda1b9b`** — `fix(ux,i18n,a11y)`: 50/50 bitiş modalı (`GridPane`, sıfır `"SENİN Y..."` kırpılması), deterministik şık karıştırma (`ChoiceOrderer`), EN ticker/HUD, renk körü & ses UX iyileştirmeleri.
  7. **`1e7ea1e`** — `feat(ch3,advisor)`: `Chapter3_02` stat tabanlı Tur-2 kuralı (`padisah <= 8 && subay <= 8`), `Chapter3Events` 5→10 rota duyarlı saha telgrafı, `Chapter3_01` (`Trablusgarp'ı`), `Chapter3_19` (`şu an` + Nisan 1915 sevk/iskân ifadesi), `en_ch3.json` `ch3_12` (`14 November 1914`), `AdvisorCouncil` TR/EN + Ch3/Ch5 rota duyarlı tavsiyeler (`201/201`).
  8. **`e89e9a7`** — `feat(ux)`: 60/30/10 HUD sadeleştirmesi, Miller Ch3 `6+çekmece`, opak brifing, `124px` portre, bağlamsal Tur 1–3 ipucu, `>=44px` seçimler, EN `ReadingPane`/`DisplayPreset`.
  9. **`dbc17c1`, `1ba8af8`** — `feat(visual,i18n)`: yazısız kabartma `geo/*.png`, 7 yan modal/motor + `FlowchartModel` tam TR/EN (`0` sızıntı), `NAR-05`/`NAR-09`.
  10. **`a53417d`, `0036b7e`** — `feat(3d)`: Yaşayan 3D Dünya (`AtmosphericSkyPass`, `Historical3DAssetBuilder`, `LivingWorldSceneBuilder`, `LivingWorldShaders`), safir batimetrik su, Ch5 modern karakol/helipad/radar/projektör, GL sefer yayı, `LivingWorld3DBuilderTest`.
  11. **`98b1df6`** — `feat(content,audio,ux)`: 65 olaylı Ch1/Ch2/Ch4 (**277 toplam olay**: `65+65+65+65+17`), 150 yeni sinirsel seslendirme (**195/195 MP3**, `28,83 MB`, `-16,3 LUFS`), `mapView.setBottomOverlayInset(...)`, EN `eraLabel`/`route` düzeltmesi (**208/208** `default` + `tr-TR`; `-Pcommercial-clean`: `208` / `5` atlanan MP3 testi, `0` hata).
- **Untracked dosyalar:** `denetim/` (aktif Aşama 1 bağımsız denetim çıktıları — commit'leme) ve `docs/screenshots/rc/rc_*_fix.png` (8 adet modal/borderless doğrulama görüntüsü).

---

## 2. Yerel RC EXE Paketleri ve Yayımlı Bağlantılar (`98b1df6`)
- **Klasör:** `O:\Vatan\Releases\v6.0.0-RC\` (`SHA256SUMS.txt` UTF-8 no BOM ile güncellendi):
  - `VATAN-v6.0.0-Definitive-RC-Windows-x64.exe` (`191.535.616` B / `182,7 MB`, SHA-256 `d9f7e6e0...`, `BAD_MP3=0`, `NEW_CH_VOICE=195/195`) → **yalnız Google Drive**
  - `VATAN-v6.0.0-CommercialClean-RC-Windows-x64.exe` (`65.268.736` B / `62,2 MB`, SHA-256 `108963be...`, `MP3=0 LGPL=0`) → **GitHub Release `v6.0.0`**
  - `VATAN-v6.0.0-Demo-RC-Windows-x64.exe` (`65.268.736` B / `62,2 MB`, SHA-256 `970c9d03...`, `MP3=0 LGPL=0`) → **GitHub Release `v6.0.0`**
  - `vatan-6.0.0-commercial-clean.jar` (`33.633.004` B / `32,1 MB`, SHA-256 `8e0c0138...`, `MP3=0 LGPL=0`) → **GitHub Release `v6.0.0`**
  - `vatan-6.0.0-demo.jar` (`33.633.004` B / `32,1 MB`, SHA-256 `9319c2de...`, `MP3=0 LGPL=0`) → **GitHub Release `v6.0.0`**
- **Canlı RTX 5080 Ölçümü (`VATAN.exe`, `OpenGL 3.3.0 NVIDIA 621.47`):** `ch1 ULTRA 2560×1600`: **`144,28 FPS`** (`1% Low 122,84`, `380.864 tris`, `689 MiB`, `59 °C`); `ch5 ULTRA 2560×1600`: **`138,56 FPS`** (`1% Low 119,28`, `186.667 tris`, `689 MiB`, `60 °C`); `ch1 CINEMATIC`: `60,37 FPS` kilitli.
- **Kanal Ayrımı:**
  - **GitHub Release `v6.0.0` (Public):** Yalnız ticari temiz & demo çıktıları (`CommercialClean-RC`, `Demo-RC`, 2 temiz JAR, `SHA256SUMS.txt`, `THIRD_PARTY_NOTICES.txt`, `KNOWN_ISSUES.md`). Eski miras MP3 içeren `Definitive-RC` public GitHub Release'den kaldırıldı.
  - **Google Drive arşivi (`v3.0` – `v6.0.0-RC Definitive`):** `https://drive.google.com/drive/folders/1yPTsyQvVgUtgkVHdCqD-K2_JYv02He7o` (`Definitive-RC` + `SHA256SUMS-v6.0.0-RC.txt`).

---

## 3. Ortam, Test ve Güvenli Yeniden Paketleme (Windows PowerShell 5.1)
```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\ms-21.0.11"
$repo = "O:\Vatan\_diger_kaynaklar\GitHub_Clone"
Set-Location $repo

# Çift yerel ayar test paketi (beklenen: 192/192)
.\mvnw.cmd -B test
.\mvnw.cmd -B test "-DargLine=-Duser.language=tr -Duser.country=TR"
```

### Temiz Staging Üzerinden 3 RC EXE Paketleme (Mutlak `-OutDir` Kullan!)
> `scripts/package-windows.ps1` mutlak `-OutDir` bekler. Aktif başka bir süreç `target\vatan-6.0.0.jar` kullanıyorsa `git archive HEAD` ile geçici staging klasörüne çıkarıp oradan paketle:

```powershell
$stage = "$env:TEMP\vatan_pkg_stage"
if (Test-Path $stage) { Remove-Item -Recurse -Force $stage }
New-Item -ItemType Directory -Path $stage | Out-Null
git -C $repo archive HEAD | tar -xf - -C $stage
# 1) Definitive RC (tam miras)
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "$stage\scripts\package-windows.ps1" -OutDir "$stage\target\rc-definitive" -ExeName VATAN-v6.0.0-Definitive-RC-Windows-x64.exe
# 2) CommercialClean RC (MP3_COUNT=0, LGPL_COUNT=0)
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "$stage\scripts\package-windows.ps1" -CommercialClean -OutDir "$stage\target\rc-commercial" -ExeName VATAN-v6.0.0-CommercialClean-RC-Windows-x64.exe
# 3) Demo RC (MP3_COUNT=0, LGPL_COUNT=0, --demo --clean-audio)
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "$stage\scripts\package-windows.ps1" -DemoBuild -OutDir "$stage\target\rc-demo" -ExeName VATAN-v6.0.0-Demo-RC-Windows-x64.exe
```

### `2ccaa76` İçin Hazır Ekran Görüntüsü Doğrulama Bayrakları
Paketlemeden sonra çıkarılmış `VATAN.exe` ile:
- `--skip-intro --clean-audio --window-size=1920x1080 --auto-mode=settings-toast --screenshot=<path>\rc_toast_fix.png --auto-close-ms=5000`
- `--skip-intro --clean-audio --window-size=1920x1080 --auto-mode=ch3-random-preview --screenshot=<path>\rc_ch3_random_event_fix.png --auto-close-ms=6500`
- `--skip-intro --clean-audio --window-size=1920x1080 --auto-mode=ch5-random-preview --screenshot=<path>\rc_ch5_random_event_fix.png --auto-close-ms=6500`

*(Not: Mevcut çalışan `VATAN.exe` süreçlerini topluca öldürme; yalnızca kendi başlattığın PID'i timeout durumunda kapat.)*

---

## 4. Aktif `/teamwork` Aşama 1 Bağımsız Denetim Durumu (`denetim/`)
Önce `denetim/DURUM.md` dosyasını oku. Ürün koduna dokunmadan yürütülen Aşama 1 denetiminde şu ham raporlar **zaten disktedir** (sıfırdan tekrar yazma):
- `denetim/ham/anlati_tarih.md` (42 KB)
- `denetim/ham/oyun_tasarimi.md` (30 KB)
- `denetim/ham/yayin_guvenlik_magaza.md` (32 KB)
- `denetim/ham/yazilim_mimarisi.md` (26 KB)
- `denetim/ham/yerellestirme.md` (29 KB)
- `denetim/komut_ciktilari/`: `mvn_tr_package.txt`, `mvn_en_test.txt`, `cli_playthroughs.txt`

**Kalan Aşama 1 adımları:**
1. `denetim/ham/ses.md` ve `denetim/ham/test_qa.md` dosyalarını kontrol et / eksikse tamamla (not: önceki oturumdaki `83c6a6a` ve `2ccaa76` değişiklikleri `cli_playthroughs.txt` çalıştırılırken `main` dalına eklendi; raporda test edilen commit'i net yaz).
2. GUI ekran görüntülerini alıp `denetim/ham/arayuz_gorsel.md` incelemesini tamamla.
3. Tüm Kritik/Yüksek bulguları bağımsız karşı denetçiyle `denetim/ham/karsi_denetci.md` altında çürütmeye çalış.
4. `AGENTS.md` dışındaki eski raporlarla (`FINAL_RELEASE_AUDIT.md`, `KNOWN_ISSUES.md`, vb.) ayrışılan noktaları ve `O:\Vatan\AGY_VATAN_genel_denetim_prompt.md` içindeki 13 doğrulama maddesini kontrol et.
5. `denetim/00_ozet.md`, `01_bulgular.md`, `02_yol_haritasi.md`, `03_puanlar.md`, `04_sorular.md` raporlarını üret ve Aşama 2 için kullanıcı onayı bekle.

---

## 5. Kullanıcının Açık Geri Bildirimleri (25 Aralık 2026) — Yeni Hesap İçin Öncelik Sırası
1. **`2ccaa76` Paketleme & Görsel Doğrulama (Hemen):** 3 RC EXE'yi `2ccaa76`+ üzerinden yeniden paketle, `SHA256SUMS.txt` güncelle, `rc_toast_fix.png` / `rc_ch3_random_event_fix.png` / `rc_ch5_random_event_fix.png` görüntülerini inceleyip doğrula. (Ch3/Ch5 `"Yeni Olay! / *** BIR KARISIKLILIK ***"` ve dikey toast sütunu `2ccaa76` ile kaynak kodda düzeltildi; kullanıcı ekranında hâlâ `83c6a6a` veya daha eski EXE çalışıyordu.)
2. **Aşama 1 Denetimini Tamamla:** `denetim/DURUM.md` üzerinden eksik ham raporları ve `00_ozet.md`–`04_sorular.md` çıktılarını bitir.
3. **Grafik / Sanat Yönetimi Gerçeği (Dürüst Değerlendirme!):** Kullanıcı canlı oynanışta açıkça *"oyunun grafikleri rezalet, Detroit'in çeyreği bile değil"* dedi. Mevcut prosedürel düşük poligon arazi, basit ağaç/yapı modelleri ve küçük 2D portre dairesi AAA / Detroit: Become Human / Bannerlord düzeyinde değildir. Puanları şişirme; Aşama 1 sonunda gerçekçi bir mimari/sanat kararı sun:
   - **Seçenek A:** Gerçek PBR 3D motora geçiş (Godot 4 / Unreal / Unity) — yüksek efor, gerçek yeni nesil grafik tavanı.
   - **Seçenek B:** Tam ekran illüstratif/sinematik 2.5D sanat yönetimi (yüksek çözünürlüklü dönem sahneleri, katmanlı paralaks, büyük ifadeli karakter portreleri, rafine 2D/harita masası) — daha hızlı, özgün ve kaliteli görünüm.
4. **Push / Release:** Kullanıcı onayladığında yerel `main` commitlerini (`23ae926`, `83c6a6a`, `2ccaa76`, `HANDOFF.md`) `origin/main`'e push et ve GitHub Release `v6.0.0` + Google Drive dosyalarını güncelle.

---

## 6. Görsel Doğrulanmış Mevcut Ekran Görüntüleri (`docs/screenshots/rc/`)
- `rc_save_modal_fix.png`, `rc_load_modal_fix.png`, `rc_dispatch_modal_fix.png`, `rc_borderless_fix.png` (`23ae926`)
- `rc_tutorial_fix.png`, `rc_history_modal_fix.png`, `rc_settings_modal_fix.png`, `rc_advisor_modal_fix.png` (`83c6a6a`)
