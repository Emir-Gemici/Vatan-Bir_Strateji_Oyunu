# VATAN • Değişiklikler

**30 Aralık 2026 · `v7.8` · `bbdd58b` · `20261229T211800Z` *(GitHub Release `Latest` + Google Drive + `main`)* **

[GitHub Release `v7.8`](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v7.8) · [Google Drive Arşivi](https://drive.google.com/drive/folders/1yPTsyQvVgUtgkVHdCqD-K2_JYv02He7o) · [Toplu SHA-256](https://drive.google.com/file/d/1eekJjd-6otvufTIGR4dZaF7hB1i6Aj9T/view?usp=drivesdk) · [Dijital İkiz Raporu](final/raporlar/DIGITAL_TWIN.md)

- **Ana tema müziği düzeltmesi (`OriginalAmbientAudio`, `VatanFxApplication`):** 84 saniyelik özgün ana tema (`MenuTheme.build()`, `"menu"` / `VATAN-Ana-Tema.mp3`) açılışta GL/UI kurulumundan önce başlatılır (soğuk JVM izole ses probunda **`2.470 ms`**), kazanç **`0,28→0,56`** (`+6,02 dB`, varsayılan `0,72`'de `0,4032`), menüye dönüşte `startFromLead("menu")` ve `22050 Hz` mono→stereo yedek eklendi. Emekli edilen `secim.mp3` ve 10 eski MP3 kesinlikle geri eklenmemiştir (`retired=0`).
- **Üçüncü taraf oyun atıflarının tamamen temizlenmesi:** Kod, arayüz (`"Rastgele (Çoklu Liste)"` / `"Shuffle (Playlist)"`), CSS, yorumlar, belgeler ve `v7.0.0-M4` sürüm notlarından tüm yetkisiz üçüncü taraf oyun adları kaldırıldı (`0` kalan eşleşme, negatif test doğrulaması hariç).
- **Intel `HIGH` kare zamanlaması (`twin23`, `1920×1080`, `fpsLimit=60`, `2×30 s`):** `phaseAlignedDeadlineNs` (periyot eşleşmesi `≤0,35 ms`, `±1,5 ms` ölü bant, `+0,20/-0,12 ms` asimetrik sınır) + çöl temizliği sonrası `OTTOMAN_GRAND` `0,65×` orman bütçesi (`780`, `ch5` `1.200`). `vsync=false` **`8/8 FPS_CAPPED_OK`**, `GL 60,03`, `stale 68→0`, `maxStall 2,20→0,01–0,03 ms`, `ch1 fxP95 31,67/30,88→17,46/17,22 ms`, `tris 297.644→213.254` (`-28,4%`); `vsync=true` `8/8 GL 60,03`, `low1 26,17–58,45→57,76–59,02`, `over50Ms 3→0`.
- **Dijital ikiz ve `BUG1-01..10` düzeltmeleri:** `StoryLocalization.classicClimateDate` + `57` `ch3` / `6` `ch5` dispatch tarihi (`ch3/` ve `ch5/` Java farkı `0` satır), `isAridDesert` çöl maskesi (`sahara=0`, `arabia=0`, `south30=0`, `ch4` `minSpruceLat=37,11°K`), `BUG1-03`/`09` oturum/mevsim sıfırlama, `snapToNearestLand`, `groundedY`, `findCoastalPierPlacement`, deniz üstü yol engeli (`quadsOverWaterCell=0`), `findValleyBridgeSite`, istasyon bazlı Amasya Yeşilırmak kanalı (`buriedUnderDem=0/72`), `ch2` telgraf direği, İstanbul fener ışığı eşlemesi, `HIGHLANDS`/`ch4` yaz atmosferi, `RegionFocusDetector` ve `en_ch5.json` çift anahtar temizliği (`ConvertFrom-Json: PASS`).
- **Doğrulama:** `Full` (`tr-TR`, `en-US`) **`364/364`** (`0` hata, `0` atlama), `NON_WIN_COUNT=0`, `retired=0`, Intel `HIGH` görsel PNG'ler (`menu`, `tr1`, `tr4`, `tr5`) doğrulandı.

- `CommercialClean` (`66.509.824` B, `63,43 MiB`, `243` dosya, `MP3=0`, `LGPL=0`, `NON_WIN_COUNT=0`) · SHA-256 `50a830a9dbbfc5105d623fff8e8599c4e4023a851001351c57bde502b22de715` · [Google Drive](https://drive.google.com/file/d/1W4pf22alzLGa6lpztVwZMd9htYADYEZ7/view?usp=drivesdk)
- `Demo` (`57.700.352` B, `55,03 MiB`, `243` dosya, yalnız Ch1, `129` ortak birim, `264` sınıf tarandı, `MP3=0`, `LGPL=0`, `NON_WIN_COUNT=0`) · SHA-256 `6b147f70b293eaad030382c2abadd4bb2d6a2d637e021f134fd517e272669ea7` · [Google Drive](https://drive.google.com/file/d/1nXaLKVkm3I6twyRGxdwfRocVcCDEYmPh/view?usp=drivesdk)
- `Full` (`149.980.672` B, `143,03 MiB`, `244` dosya, `546` MP3, `retired=0`, `NON_WIN_COUNT=0`, `364/364` TR/EN) · SHA-256 `43ae21ef3cd203f41475552e0017389719a39781eb050b743c65b6aa99451ab0` · [Google Drive](https://drive.google.com/file/d/11FHy2U0F0UhRen2AJ0-qTDGQxwdRScM-/view?usp=drivesdk)

**29 Aralık 2026 · `v7.7` · `0c9739b` · `20261229T161638Z` *(arşiv GitHub Release + Google Drive)* **

[GitHub Release `v7.7`](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v7.7) · [Google Drive Arşivi](https://drive.google.com/drive/folders/1yPTsyQvVgUtgkVHdCqD-K2_JYv02He7o) · [Toplu SHA-256](https://drive.google.com/file/d/1mDiUnaWsN1MIjYHaXp5ZBYNJPiW0Lewh/view?usp=drivesdk)

- **`TerrainIndices` (LOD dikiş kapatma & paylaşılan indeks tamponları):** Uzak arazi LOD sınırlarındaki siyah üçgen yarıkları kenar yelpazesiyle kapatıldı (`16→4` ortak indeks tamponu, GPU indeks bayt `-74%`, heap `-97%`, yükleme süresi `-91–95%`).
- **`OPT-2` Ch5 projektör kesimi (`geomMiss=1→0`):** `SEARCHLIGHT_RAY_STEPS` `32→24` ve `0.02 < clear < 0.65` aralığında 4-çapraz anti-diyagonal (`0.50`) + R8 tepe (`0.40`) düzeltmesi (`9/9` kulede CPU & R8 `0/1809` merkez, `0/21708` yan kaçırma, `reappeared=0`, taps/kare `-7.8%`, pows/kare `-21%`).
- **Bellek ve sahne verimliliği:** `Historical3DAssetBuilder` ilkel `Attribute` depolaması (`-44%` heap, `-61–84%` inşa süresi, bit-özdeş CRC); `WarMap3DView` gizli `subScene` parçacık yazım atlaması (`4800→0`).
- **GLSL sıralı `smoothstep`, `ReadingPane` ve paketleme uyumu:** `AtmosphericSkyPass`, `LivingWorldShaders` ve `PostProcessHdrPass` ters `smoothstep` UB düzeltmeleri; `ChapterOneImage.java` sıralı `smoothstep` Demo projeksiyonu; `ReadingPane` (`Sayfa X / Y` / `Page X / Y`, `Devamını oku ›` / `Read on ›`, araç ipucu & erişilebilirlik); `.github/workflows/release.yml` manuel `workflow_dispatch:`.
- **Doğrulama:** `Full` (`tr-TR`, `en-US`) **`359/359`** (`0` atlama), `CommercialClean`/`Demo` **`354+5`**, `CH3_CH5_DIFF_LINES=0`, `NON_WIN_COUNT=0`. `O:\Vatan\VATAN-Sesli-28\VATAN-Sesli-x64.exe` `102a9c6` olarak korundu.

- `CommercialClean` (`66.498.560` B, `63,42 MiB`, `243` dosya, `13` lisans, `MP3=0`, `LGPL=0`, `nonWinNativeCount=0`, `354+5`) · SHA-256 `65d1c6bef979c8d6b076b57722839b25fed9eb772337abb65df805d9c07383a2` · [Google Drive](https://drive.google.com/file/d/1nNzHrte-YPxsiWGWOxlc28HiY6Rx14-e/view?usp=drivesdk)
- `Demo` (`57.694.720` B, `55,02 MiB`, `243` dosya, `13` lisans, yalnız Ch1, `129` ortak birim, `264` sınıf tarandı, `MP3=0`, `LGPL=0`, `nonWinNativeCount=0`, `354+5`) · SHA-256 `14398bd48724dceba9440894bce11d049c303ce5fbe258900bba087b2bd60067` · [Google Drive](https://drive.google.com/file/d/1Hl5clgC-6fdvyYJtTzRNMOtOKcQPU6O1/view?usp=drivesdk)
- `Full` (`149.969.920` B, `143,02 MiB`, `244` dosya, `14` lisans incl. `LGPL-2.1.txt`, `546` MP3 `46710f7` ile bayt-özdeş, `nonWinNativeCount=0`, `359/359` TR/EN) · SHA-256 `ca2b77355ca287aaf10a1969fbca7a4d16df79aceab02d3f891feeb697030f71` · [Google Drive](https://drive.google.com/file/d/1Elt7iHztk-A3th7qWhOeRR6zlRApB4Jg/view?usp=drivesdk)

**29 Aralık 2026 · `v7.0.0-M4` · `102a9c6` · `20261229T131232Z` *(GitHub Release + Google Drive + `main`)* **

[GitHub Release `v7.0.0-M4`](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v7.0.0-M4) · [Google Drive Arşivi](https://drive.google.com/drive/folders/1yPTsyQvVgUtgkVHdCqD-K2_JYv02He7o) · [Toplu SHA-256](https://drive.google.com/file/d/1yDAfBysuFOjsITApxa_lHFSvKMvilOL9/view?usp=drivesdk)

- **`WindowsLauncher.cs` TR/EN & eski runtime temizliği:** CLI `--lang` / `profile.json` / Windows UI kültürüne göre tam TR/EN ilerleme ve hata mesajları; 10 dk'dan eski sürümlenmiş ve legacy GUID runtime klasörlerinin güvenli budanması (`PruneStaleRuntimeFolders`).
- **`-Pwindows-x64` yabancı native temizliği:** `pom.xml` ve `package-windows.ps1` ile Linux/macOS/ARM64/x86 yabancı ikilileri Windows x64 JAR'larından temizlendi (`nonWinNativeCount=0`; Full/Clean `~1,14 MB` küçüldü).
- **`VatanFxApplication.java` sıfır deprecation uyarısı:** `Locale.forLanguageTag("tr-TR")` güncellemesi; `ResourceIntegrityTest` `geo/` PNG/GZIP başlık doğrulaması ve `M4NarrativeAndLocalizationAcceptanceTest` launcher/`windows-x64` kontrolleri eklendi.
- **Wave 2 + Çoklu BGM + Kar + Ch5 Projektör (`b5579b5..22acbd0` dahil):** Intel `HIGH` `ch1 static` GPU `-38,01%`, **80 cue** çoklu BGM rotasyonu (`Demo` `16`/`6`), zirve/çatı/mevsim kar senkronizasyonu ve Ch5 gözetleme kuleleri + 32 adımlı sabit-ızgara tekdüze LOD0 projektör kesimi (`reappeared=0/1809`).
- **Doğrulama:** `Full` (`tr-TR`, `en-US`) **`355/355`**, `CommercialClean`/`Demo` **`350+5`**, `cli_102a9c6` `4/4`, `playlist-device` (`0` açık hat), `v_probes_102a9c6` `4/4` + `demo1`, `map29_102a9c6` `6/6` (`Intel(R) Graphics`, görsel onaylı). `O:\Vatan\VATAN-Sesli-28\VATAN-Sesli-x64.exe` `102a9c6` ile güncellendi.

- `CommercialClean` (`66.491.904` B, `243` dosya, `13` lisans, `MP3=0`, `LGPL=0`, `80`/`47` cue, `nonWinNativeCount=0`, `350+5`) · SHA-256 `651093674eef9af144e3f84eb4d10c539db6eac97329c9dd37b10ed587c0a6f7` · [Google Drive](https://drive.google.com/file/d/15WAeIhOX62ZAODx8cQW8KhtqH0VsRYuw/view?usp=drivesdk)
- `Demo` (`57.689.600` B, `243` dosya, `13` lisans, yalnız Ch1, `260` sınıf, `0` `Pamukoğlu`, `16`/`6` cue, `MP3=0`, `LGPL=0`, `nonWinNativeCount=0`, `350+5`) · SHA-256 `cc6a87d95ed97d6922f6a93486785adc82ee57fb4541718b12ecab4bc00f9b0c` · [Google Drive](https://drive.google.com/file/d/1_VIvwpnWmx5jFpxIqoCK3JVCwU08yzF6/view?usp=drivesdk)
- `Full` (`149.962.752` B, `244` dosya, `14` lisans incl. `LGPL-2.1.txt`, `546` MP3 `46710f7` ile bayt-özdeş, `lgpl=190/162/187`, `80`/`47` cue, `nonWinNativeCount=0`, `355/355` TR/EN) · SHA-256 `22e830596e4b9214f543b456ef607d7cfc98da379615ca37fa00f4599ed8928e` · [Google Drive](https://drive.google.com/file/d/1_7KmbXdaLz_URpDfxHuNkbex7WY8r5VE/view?usp=drivesdk)

**29 Aralık 2026 · Arşiv · `22acbd0` · `20261229T111926Z`**

Wave 2 Intel `HIGH` GPU optimizasyonları (`ch1 static` GPU `-38,01%`, `11,48→7,12 ms`, `FX 53,18→59,89`), **80** cue çoklu arka plan müziği rotasyonu (`b5579b5`), `Demo` Bölüm 1 çalma listesi izolasyonu (`f47aaf6`), zirve/çatı/mevsim kar senkronizasyonu (`8627b0f`), Ch5 Hakkâri gözetleme kulelerinin yerel zemine oturtulması ve **32 adımlı sabit-ızgara tekdüze (monotonic) LOD0 projektör kesimi** (`0e0dbf2` + `22acbd0`: `beam-check.csv` `9/9` kule `+1,85..+2,21`, `reappears=0`; Codex `BeamCheck.java` `reappeared=0/1809`) tamamlandı. `Full` (`tr-TR`, `en-US`) **`354/354`**, `CommercialClean`/`Demo` **`349+5`**. `cli_22acbd0` `4/4`, `playlist-device` (`0` açık hat), `v_probes_22acbd0` `4/4` + `demo1` (`60,20 FPS`), `map29_22acbd0` `6/6` (`Intel(R) Graphics`, görsel onaylı) geçti. `T1` (6 aktif overlay, `ch1 orbit` `FX 56,79`) ve `T3` açık.

- `CommercialClean` (`67.628.544` B, `243` dosya, `13` lisans, `MP3=0`, `LGPL=0`, `80`/`47` cue, `349+5`) · SHA-256 `c90a4ce90b530a92b532f063eaff31e5c96eb02d6cc251b8a6df3b7ea5153eb6`
- `Demo` (`57.808.384` B, `243` dosya, `13` lisans, yalnız Ch1, `260` sınıf, `0` `Pamukoğlu`, `16`/`6` cue, `MP3=0`, `LGPL=0`, `349+5`) · SHA-256 `35eb3471a77e79521bf0a39f08fec6eb50370f168a15995c1475c9d1c8bb2654`
- `Full` (`151.099.392` B, `244` dosya, `14` lisans incl. `LGPL-2.1.txt`, `546` MP3 `46710f7` ile bayt-özdeş, `lgpl=190/162/187`, `80`/`47` cue, `354/354` TR/EN) · SHA-256 `4848476c95fc81dc97afdaefaab4d24862c267b3495b046f26bcb34a8163f250`

**29 Aralık 2026 · Yerel aday `a575ceb` · `20261229T063939Z` *(arşiv)***

Kar örtüsü soğuk tarih ve yüksek kesimlerle sınırlandı (`ce11be7`); ağaç tepeleri yerel kar örtüsüne göre gölgelendi ve `Demo` için gölgelendirici `uEraId` projeksiyonu eklendi (`a575ceb`). `Full` (`tr-TR`, `en-US`) **`334/334`**, `CommercialClean`/`Demo` **`329+5`**. `cli_a575ceb` `4/4`, canlı GUI `5/5` (`glErr=0`), `map29_a575ceb` `6/6` (`glErr=0`) geçti. `T1` (`3×60 s`, 0 overlay, HDR açık, `nvlddmkm=0`) [`t1-a575ceb.json`](final/kanit/RC/review29/t1-a575ceb.json) içinde (`RTX CINEMATIC` `FX 59,66`; `RTX ULTRA` `3.` deneme `88 °C` kesiciyle durdu; `T1` açık). `soak46710f7_rtxClean_noOv` (1 sa RTX, 0 overlay) `3.600,339 s` / `nvlddmkm=0` / maks `61,06 °C` geçti; `soakA575_intelFull` `34,92 dk` (`11` döngü, `0` uygulama hatası) noktasında harici `Kernel-Power 41` ile kesildi (kullanıcı tekrarı istemedi; `T3` açık).

- `CommercialClean` (`67.600.896` B, `243` dosya, `13` lisans, `MP3=0`, `LGPL=0`, `329+5`) · SHA-256 `cc10d3cc68db9ee70c45acaa016929166ec35f211767626487d7524c33f30b88`
- `Demo` (`57.794.048` B, `243` dosya, `13` lisans, yalnız Ch1, `258` sınıf, `0` `Pamukoğlu`, `MP3=0`, `LGPL=0`, `329+5`) · SHA-256 `6b8884c56aa18f8f99b380136b76263be29eec6818b70393895dd657ada06e71`
- `Full` (`151.072.256` B, `244` dosya, `14` lisans, `546` MP3 `46710f7` ile bayt-özdeş, `334/334` TR/EN) · SHA-256 `93e532b4e68f2bf0bd65c4f00e036cf0247de7c6eab4fc5ffb9d3fcd747fcaf2`

**29 Aralık 2026 · `46710f7` · `20261229T042040Z` *(son yayımlı ön sürüm)***

Kapanışlar dahil 546 Türkçe kayıt denetlendi. Onaylanan 72 yeni okuma kullanıldı. Beş belirsiz kayıtta eski ses korundu. HDR, kare sunumu, Ch5 çadırları, İngilizce yer adları ve ses geçişleri güncellendi. `Full` paketine `LGPL-2.1.txt` eklendi. [Ön sürüm](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v7.0.0-M4) · [Drive arşivi](https://drive.google.com/drive/folders/1yPTsyQvVgUtgkVHdCqD-K2_JYv02He7o) · [Windows ve Ubuntu testleri](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/actions/runs/52449956263)

**İmza planı** · Bu ön sürüm imzasız. Yetkili imza sağlandığında Windows başlatıcıları paketlemeden önce, dış EXE’ler paketlemeden sonra imzalanır. İmzalar, yeni SHA-256 özetleri ve hedef cihazda çalıştırma ayrıca doğrulanır. Sistem güvenlik ilkesi değiştirilmez.

- `CommercialClean` (`67.597.312` B, `243` dosya, `13` lisans, `MP3=0`, `LGPL=0`, `324+5`) · SHA-256 `0271b65dc5ccd1a72a9e4bca359518a724e108e2eefb391ed5ce885dcf06f113`
- `Demo` (`57.791.488` B, `243` dosya, `13` lisans, yalnız Ch1, `0` `Pamukoğlu`, `MP3=0`, `LGPL=0`, `324+5`) · SHA-256 `822757359c3b558a2fea1d10b0e69d6b1dc332251ecebdbd53cbada3ba466a1f`
- `Full` (`151.068.160` B, `244` dosya, `14` lisans, `546` MP3, `329/329` TR/EN) · SHA-256 `c324e3585c93026cd39a5a36c72649333aaa0d90b6a557564cf2950fe12d59a2`

## Arşiv · `235d5ac` · `20261229T022919Z` (`origin/main`: `9eddb04`)

- **Wave 2 düzeltmeleri (`235d5ac`):** `Vatan.detectActiveOverlays()` Windows `tasklist` ile 4 aktif katmanı (`RTSS`, `MSIAfterburner`, `NVIDIA Overlay`, `IntelGraphicsSoftware.Overlay`) tespit ediyor; `OriginalAmbientAudio.stop()` kilit dışı `join(500)` kullanıyor; `LwjglOffscreenRenderer.rebuildRenderTargets()` `glFinish` sonrası sıfırlama denetimi ve MSAA bütünlük-sonrası kayıt yapıyor; `GlStabilityHardeningTest` genişletildi. `VatanFxApplication` dosya/hazırlanmış-cephe/müzakere/hata/Ch3-erken-son EN metinleri, `ModalOverlayController.creditsContent(true)` EN yapımı, `ChapterOneImage.java:312-319` `Demo` TR+EN kredi kesiti temizliği, `en_overlays.json` (`Sarikamis` 2-döngü düzeltmesi, `Kars` 40 yıl Rus idaresi, `Talabani`), `ClassicRandomEventFormatter` (`FACİA`), `ClassicTerminal` (`englishDisplayTerm`, `tr-TR` büyük harf `HAKİMİYETİ`), `HistoricalGazetteer` (Amasya `1541–1549`), 13 gecikmiş yankı EN `"speaker"` ve `Wave2I18nFixesTest` eklendi. `docs/store/STEAM_STORE_PAGE.md` C2 ihlali (mağaza metnindeki kişi adı) temizlendi, `docs/ASSET_LICENSES.md` `13/13` lisans satırına çıkarıldı, `THIRD_PARTY_NOTICES.txt` ve `scripts/package-windows.ps1` `Full` LGPL-2.1 uyarısıyla güncellendi.
- **Ses ve müzik (`546/546` `4957ab2` ile bayt-özdeş):** `63` özgün parça (`Demo`: 11). `4957ab2` ile hatalı okunan `57` kayıt (`18` klasik + `39` senaryo) yenilendi, `20` çözülmemiş kayıt onay beklediği için korundu. `11` eski müzik/efekt üç pakette de `0`. Medyan `−16,4 LUFS` (57 yenilemede `−17,4 LUFS`, 1,0 LU fark), en yüksek tepe `−1,4 dBTP`, `47/47` kapanış kuyruğu tamam. İnsan dinlemesi henüz yapılmadı.
- **Doğrulama:** `Full` (`tr-TR`) ve `en-US` ayrı ayrı **`329/329`** (`0` atlama); `CommercialClean` ve `Demo` **`324` geçti + `5` koşullu MP3 atlaması**. `CLI 4/4` (`cli_235d5ac/`), `Demo` `Pamukoğlu` taraması `0`, `creditsContent(true)` ve `V2/V5/V7` `8/8` (`out-235d5ac/`) geçti. **`soak235d5ac_intelFull` (1 saat Intel `Full`, 4 overlay açık):** `3.600,338 s`, `exit=0`, `nvlddmkm=0`, `appErr=0`, `24/24` dönüş/ses, `gl=205`, `committed 816→288 MiB`, `direct 24,73→12,04 MiB`, ikinci yarı `Code +4,79 MiB` (watcher başlatıcı stub `33864`’ü izlediği için OS bellek/GPU sayacı eksik; `T3` açık).
- **Paketler (`final/kanit/RC/packages/235d5ac/`):**
  - `CommercialClean` (`67.595.776` B, `MP3=0`, `LGPL=0`, `243` dosya, `13` lisans) · SHA-256 `bbbf2a004abd3b3aafe98bfd8bf1774b1093681b7f29e4d83123e490dc7926cd`
  - `Demo` (`57.790.464` B, yalnız Ch1, `MP3=0`, `LGPL=0`, `243` dosya, `13` lisans) · SHA-256 `d83a366bc78effbe9821d352fa6137dc16685c2bbe6c0c40fc71085dc757d0d6`
  - `Full` (`150.892.544` B, `546` MP3, `243` dosya, `13` lisans) · SHA-256 `66b3ca87c37f6424e7e5a08824a27c6dc3acf062469cac63bfff5abca7bbd6a8`
- **Kalan dış / sürüm sınırları:** İmzasız başlatıcılar; `Full` dış dağıtımında özgün `scripts/licenses/LGPL-2.1.txt` eksik (`196` toplam / `162` `.class` girdi, belgelerdeki eski `187` notu uzlaştırılmalıdır); katmansız RTX 1 saatlik soak açık (`e2ea32a` `478,94 s`'te `nvoglv64.dll` `0xc0000409` ile çöktü); aktif `O:\Vatan\VATAN-Sesli-28\VATAN-Sesli-x64.exe` hâlâ `f5d13ef`; C2 kuralı gereği Ch5 kişi adı/benzerliği/sesi tanıtımda kullanılmaz.

## Arşiv · Önceki yerel Windows adayları · `f5d13ef` · `20261228T223440Z`

Ana tema 84 saniye sürüyor. Oyunun ürettiği 63 parça arasında 42 puan raporu, üç erken bitiş ve Ch3’ün 60. turundaki iki karar için ayrı müzikler var. `Full` sürümünde 304 klasik sahne, 195 senaryo olayı ve 47 kapanış için 546 Türkçe konuşma kaydı bulunuyor. Ch3 ve Ch5’te 302 kayıt TTS ile yeniden okundu. Ch3’ün 56. ve 65. turlarındaki eksik iki kayıt tamamlandı. On bir eski müzik ve efekt kaydının hiçbiri pakette yok. `CommercialClean` ve `Demo` müzik içerir, MP3 içermez.

- `CommercialClean` · SHA-256 `ffd3144ee09b8a5c0e3580049ca726c332d280fe2b1b08f6050e24d4e2cfe97a`
- `Demo` · SHA-256 `d8c23214998b4f1fb048e80e45f15df4c91741a424f24255cc52f10a5c3aa9aa`
- `Full` · SHA-256 `a1c03afa4a9e70bcfd0eb4102b68e7f88a7eb8d64fad149cc9f1dd45725a9e88`

18 kapanışın ve bir sahnenin sesini 1,5 dB kıstık. 546 kaydın tümü −1 dBTP tepe sınırını karşılıyor. Java gömülü, başlatıcılar imzasız. NVIDIA OpenGL sürücüsü önceki `e2ea32a` temiz paketinin dayanıklılık denemesinde çöktü. [Kanıt ve açık konular](YAPILACAKLAR.md). Mevcut ön sürüm bağlantıları daha önceki dosyalara aittir.

## 7.0.0-M4 · Yerel Windows x64 denemesi · 28 Aralık 2026

Kaynak `9c1294a` (`CommercialClean` / `Demo`, yapı `20261228T132002Z`) ve `c64c902` (`Full`, yapı `20261228T144410Z` — `Canakkale` sözlük düzeltmesi dahil; Drive ve Release dosya adı `VATAN-v7.0.0-M4-Full-c81889c-20261228T140807Z-Windows-x64.exe` olarak yerinde güncellendi, iç `BUILD.json` gerçek `c64c902` kaydını taşır). Üç paket de Google Drive arşivinde ve GitHub Releases `v7.0.0-M4` ön-sürümündedir.

- [GitHub Releases (`v7.0.0-M4` ön-sürüm)](https://github.com/Emir-Gemici/Vatan-Bir_Strateji_Oyunu/releases/tag/v7.0.0-M4) · [Google Drive Arşivi](https://drive.google.com/drive/folders/1yPTsyQvVgUtgkVHdCqD-K2_JYv02He7o) · [Toplu SHA-256](https://drive.google.com/file/d/1yDAfBysuFOjsITApxa_lHFSvKMvilOL9/view?usp=sharing)

- Sinematik ekranda fare ve sayı tuşları aynı seçim özetini açıyor. Kararı onaylamadan önce gösterilen tahminî güven puanı kaldırıldı. Esc kararı göndermeden haritaya dönüyor. Uzun konuşmalar sayfalanıyor. Dört Ch1 sahnesi ve portrelerin ruh hâli etiketleri İngilizceye çevrildi.

- Amasya fermanında konuşanı ve açılabilen vadi resmini aynı karara bağladık. Haritadan son karar ve kayda geçen gösterge değişimleri açılabiliyor.
- 720p’de Türkçe ve İngilizce uzun seçimlerin yerleşimini düzelttik. Geçmişteki kararları, rota özetlerini ve kapanış metinlerini genişlettik. Ch3 ve Ch5 klasik metinlerine sunum katmanında İngilizce karşılık eklendi.
- 18 senaryo sonunun her biri kişisel sonucu kendi kimliğinden alıyor. Demoda gerçek tarihle karşılaştırma, belirleyici iki karar, geçmişe dönüş ve yeniden oynama aynı ekranda.
- GPU okuma kuyruğu dolduğunda çizim iş parçacığı aktarım için yer açılmasını bekliyor. Oyuncunun VSync seçimi yeniden başlatıldığında uygulanıyor.
- Kurulum arşivine gömülü Java, yapı kimliği ve bağımlılık lisanslarını ekledik. Demo yalnız Ch1 içerir ve ayrı kayıt dizini kullanır. Hak incelemesi süren ses kayıtları iki paketten de çıkarıldı.
- JDK 21 ile temiz arşivde TR ve EN ayrı ayrı 312 test geçti. Ticari profilde 307 test geçti. MP3 ve karıştırıcıya bağlı 5 test koşullu olarak atlandı.
- Windows paketleme betiği isteğe bağlı `-SigningThumbprint` ile iki iç başlatıcıyı ve dış EXE’yi imzalar ve doğrular. Sertifika yoksa istenen imzalı derleme durur. Bu aday imzasızdır. Dış dosya çalışabilirse iç başlatıcı hatasında dosya adını ve Windows kodunu gösterir.

### Dosya doğrulama

- `VATAN-v7.0.0-M4-CommercialClean-9c1294a-20261228T132002Z-Windows-x64.exe`
- `VATAN-v7.0.0-M4-Demo-9c1294a-20261228T132002Z-Windows-x64.exe`

- `CommercialClean` (`64,40 MiB`, `MP3=0`, `LGPL=0`, imzasız) · SHA-256 `f114f78498a60bfb1ea5c68608acbb250ba0481b9ebee8d29430e7bb686da0d8` · [Google Drive (EXE)](https://drive.google.com/file/d/1q3uj2WX8oarbC04T2W68rjDiW3xDrcqq/view?usp=sharing)
- `Demo` (`55,08 MiB`, `MP3=0`, `LGPL=0`, imzasız) · SHA-256 `6e51d1aa03edee5eb6bfcaa3a9c07c795476a7e63a0a96254e40e0557908d97f` · [Google Drive (EXE)](https://drive.google.com/file/d/1JBhWndhd1pWXiN4ZkDkRd6ss6jWgKxYw/view?usp=sharing)
- `Full` (`c64c902` · `20261228T144410Z`, `184,82 MiB`, `312/312` test, `243` çıkarılan dosya, `508` MP3, `187` LGPL sınıf girdisi, imzasız) · SHA-256 `03dbb90c47cc0806aee0d33d2e55a1a586746ee22b1b059f7152edbee7c59762` · [Google Drive (EXE)](https://drive.google.com/file/d/1DtEg9T7N8lzbi53za2Utu6IUkVbW3IMx/view?usp=sharing) (dosya adı korundu; önceki `c81889c` özeti `6b5ad39eb5e713b78fdd3820664c52f653a9233e17c34e76309a64281d6ba999` yerine güncellendi; dosya bazlı ses yeniden dağıtım doğrulaması yapılmadı.)

`Canakkale` İngilizce sözlük düzeltmesi (`en_overlays.json` + `ClassicTerminal.java` + regresyon testi) `c64c902` ile `main` dalına ve yeniden üretilen `Full` EXE'ye eklendi; `CommercialClean`/`Demo` paketleri `9c1294a` sürümünde kaldı.

Üç dosya da imzasız. Dağıtım kararı çıkarsa yetkili yayın sorumlusu önce içerik ve kullanım izinlerini doğrular. Onaylı sertifika ve zaman damgasıyla imzalanan son dosyaların imzası temiz Windows’ta doğrulanır. İmza dosya baytlarını değiştireceği için özetler yeniden üretilip ayrıca karşılaştırılır. [Denetim](final/raporlar/RC.md) ve [açık kararlar](final/SORULAR.md) bu hazırlıktan ayrı izlenir.
