# VATAN — Dijital İkiz, Görsel Ölçek ve Simülasyon Varsayımları (`v7.8`)

Bu belge, VATAN'ın 3B harekât haritasındaki **gerçek uydu verisi (DEM/WGS84)**, **görsel ölçek / dikey abartı** ve **fizik / simülasyon varsayımlarını** birbirinden açıkça ayırarak raporlar.

---

## 1. Gerçek Arazi Verisi (NASA SRTM / GEBCO + WGS84)

| Harita Profili | Kaynak Dosya | Izgara | Kapsam (WGS84) | Referans Noktaları |
|---|---|---|---|---|
| `OTTOMAN_GRAND` (`ch1`–`ch4`) | `src/main/resources/geo/ottoman_dem.bin.gz` | `180 × 140` | `11.0°D–51.0°D`, `13.0°K–47.0°K` | `HistoricalGazetteer` (26 yer) |
| `HAKKARI_MOUNTAINS` (`ch5`) | `src/main/resources/geo/hakkari_dem.bin.gz` | `160 × 110` | `42.0°D–44.9°D`, `36.75°K–38.05°K` | `HistoricalGazetteer` (9 yer) |

- **Bilinçli Çözünürlük ve Modern DEM Sınırları:**
  - `180×140` (~22–28 km/hücre) ve `160×110` (~1.3–1.6 km/hücre) düşük-orta çözünürlüklü ızgaralarda keskin zirveler ve dar vadiler yumuşatılır.
  - `BUG-1` ölçümündeki gerçek Gazetteer vs DEM sapmaları: `Cilo` `4135 m` vs `3557 m` (`-578 m`), `Ikiyaka` `3450 m` vs `2466 m` (`-984 m`), `KuzeyIrak` `1280 m` vs `706 m` (`-574 m`), `Balkaya` `2487 m` vs `2126 m` (`-361 m`), `Balkanlar` `560 m` vs `936 m` (`+376 m`), `Amasya` `411 m` vs `777 m` (`+366 m`), `Van` `1727 m` vs `2082 m` (`+355 m`).
  - `Selanik` ve `Batum` gibi kıyı merkezleri kaba ızgara hücre sınırında deniz etiketli düşebildiğinden sahne yerleşiminde `snapToNearestLand` ile en yakın geçerli kara hücresine kenetlenir; **`HistoricalGazetteer` WGS84 koordinatları ve rakım kayıtları değiştirilmez.**
  - SRTM/GEBCO modern veri kümesidir: 16.–20. yüzyıl öncesi baraj gölleri ve modern şehirleşme izleri tarihî harita dokularıyla görsel olarak yumuşatılmış olsa da tam tarihî paleo-topoğrafya değildir.
- **Mesafe Hesabı:** `HistoricalGazetteer.distanceKm(...)`, WGS84 koordinatları üzerinde büyük daire (**Haversine**, `R = 6371.0 km`) mesafesini hesaplar.

---

## 2. Görsel Ölçek ve Dikey Abartı (Tasarım Tercihleri)

Gerçek 1:1 ölçekte Osmanlı ölçeğindeki bir haritada dağlar ve şehirler kâğıt kadar düz görüneceği için okunabilirlik amacıyla bilinçli görsel ölçekleme uygulanır:

- **Dünya Alanı:** `MAP_W = 140.0`, `MAP_D = 88.0` dünya birimi (`EraWorldBuilder`).
- **Doğrusal Olmayan Yükseklik Eğrisi:**
  - `OTTOMAN_GRAND`: `hNorm = max(0.035, min(1.0, pow(max(0, m) / normDiv, 0.78)))`, sahne Y = `pow(hNorm, 0.90) * 6.6` (`MAX_H_OTTOMAN`).
  - `HAKKARI_MOUNTAINS`: `hNorm = clamp((m - 750.0) / 3450.0, 0.0, 1.0)`, sahne Y = `pow(hNorm, 0.90) * 11.8` (`MAX_H_HAKKARI`).
- **Sembolik Mimari ve Yol Ölçeği:** Başkent ve kale silüetleri (~`hw = 1.95..3.45` dünya birimi) stratejik okunabilirlik için abartılı sembol ölçeğindedir; gerçek şehir ayak izleri değildir.
- **Kıyı/Arazi Oturtma Kuralları (`v7.8`):**
  - Bayrak, duman, kamp ateşi/fener ve `ch2` telgraf direkleri `isLand` doğrulamasından geçip `groundedY(...)` ile yerel DEM yüzeyine oturtulur.
  - Kıyı iskeleleri (`findCoastalPierPlacement`) yalnızca alçak kara-deniz geçişinde (`-120 m < elev < 220 m`, iç taraf kara, dış taraf su) üretilir.
  - `OTTOMAN_GRAND` kara yolları uç noktalar ve orta nokta `isLand` değilse çizilmez (Boğaz/deniz üstünden yol/köprü geçmez).
  - `ch2–ch4` Amasya ve `ch5` Hakkâri taş köprüleri sabit ofset yerine çevredeki en düşük eğimli vadi noktasına (`findValleyBridgeSite`) oturtulur.
  - `ch1` Amasya Yeşilırmak kanalı sabit düzlem yerine istasyon bazlı `riverYs[i]` yüksekliğiyle DEM tabanının üzerinde süzülür (`0` gömülü nehir köşesi).
  - İstanbul fener ışığı kule konumuyla (`ISTANBUL_LIGHTHOUSE_OFFSET_X = 4.05`, `Z = 2.0`) tek sabitten eşlenir.

---

## 3. Fizik ve Simülasyon Varsayımları

Oyun bir askerî/tarihî strateji simülasyonudur; tam katı-cisim/CFD fizik motoru değildir:

- **Projektör Görüş Hattı (LOS) Işın Yürüyüşü (`ch5`):** `LivingWorldSceneBuilder` ve `SEARCHLIGHT_FS` (`R8` yükseklik dokusu), `SEARCHLIGHT_LENGTH = 10.5`, `SEARCHLIGHT_RAY_STEPS = 24` sabit-ızgara tekdüze kesimle ilk sırt engelinde ışığı söndürür (kırınım/atmosferik saçılma yok).
- **Mevsim ve Kar Maskesi (`MapSnow`):** CPU ve GLSL özdeş eşikler kullanır (`OTTOMAN_GRAND` `nz ∈ [-0.38, -0.25]`, yani ~`36.46°K→34.25°K` enlem sönümü; `WINTER` yükseklik eşiği `0.13`, `HIGHLANDS` `0.32`; `HAKKARI_MOUNTAINS` `0.20`/`0.34`). Kar maskesi yalnız görseldir, olay veya dengeyi değiştirmez.
- **Kurak Çöl Biyom Maskesi (`v7.8`, `isAridDesert`):** Orman dağılımı Sahra/Libya/Mısır (`lon < 34.8, lat < 31.8`), Arabistan/Hicaz (`lon >= 34.8, lat < 30.2`) ve iç Suriye/Irak çöl bozkırını (`lon ∈ [37.2, 45.8], lat ∈ [30.2, 34.5], h < 0.24`) dışlar; `ch4` `SNOW_SPRUCE` yalnızca doğu yaylalarda (`lat >= 37.1°K`, `nx > 0.20`) görünür. Gerçek botanik/yağış haritasının basitleştirilmiş bir yaklaşımıdır.
- **Su, Rüzgâr ve Parçacık Hareketi:** Dalga, bayrak kumaşı, duman, kar/yağmur ve gemi izleri prosedürel sinüs/gürültü kinematiğidir (Navier-Stokes akışkan çözücü değildir).
- **Dönemsel İntikal Süreleri (`HistoricalGazetteer.formatPeriodTravelTime`):** Haversine mesafesini sabit dönem ortalamalarına böler (`ch1`: `65 km/gün`, `ch2`: `280 km/gün`, `ch3`: `140 km/gün`, `ch4`: `35 km/gün`, `ch5`: `110 km/saat`); yol eğimi, hava ve lojistik tıkanıklığını ayrı simüle etmez.
