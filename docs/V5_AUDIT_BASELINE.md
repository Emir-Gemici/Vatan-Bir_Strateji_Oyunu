# VATAN 5.0 — Aşama 1: Mevcut `v4.8.0` Görsel, UX, Anlatı ve Oynanış Denetimi

**Denetim Tarihi:** 24 Aralık 2026  
**Referans Dal / Sürüm:** `main` (`6b7a89e`, `v4.8.0`) → yeni geliştirme dalı `v5-cinematic`  
**Ölçülen Temel:** 5 bölüm (127 olay), 72/72 JUnit 5 testi, Windows 11 / JDK `21.0.11` / JavaFX `21.0.5` / `D3DPipeline` (`Ch1 HIGH`: `62,75 FPS`, `781 ms` CPU, `678,14 MB` tepe RSS).

---

## 1. Gerçek Ekran Görüntüsü Bazlı Görsel & UX Bulguları

İncelenen dosyalar: `docs/screenshots/menu.png`, `ch1_warroom.png`, `ch3_warroom.png`, `ch5_hakkari.png`, `flowchart.png`, `atlas3d.png`.

| Alan | Mevcut `v4.8.0` Durumu (Somut Bulgu) | `v5.0` Hedef İyileştirme |
|---|---|---|
| **Ana Menü (`menu.png`)** | Mühendislik rozeti (`GERÇEK DEM & NATURAL EARTH 1:10m`), görselsiz düz kahverengi bölüm kartları, tek satırda 10 adet küçük düğme, "Kaldığın Yerden Devam Et" birincil çağrısı yok. | Özgün yağlıboya *key art*, 5 resimli bölüm kartı (`ch1_banner.jpg`–`ch5_banner.jpg`), sade alt çubuk (6 düğme + TR/EN), kayıtlı oyun varsa tek tıkla Devam Et. |
| **3D Harita & Atmosfer (`ch1_warroom.png`, `ch3_warroom.png`, `ch5_hakkari.png`)** | Harita arkasında tamamen düz siyah boşluk var. Kale ve üsler parlak neon yeşil/sarı silindirlerden oluşuyor ("oyuncak" görünümü). Odak ışını aşırı kalın/katı sarı bir sütun gibi etiketleri örtüyor. Dağlarda `bumpMap` olmadığından ışık-gölge kabartısı yumuşak kalıyor. | Döneme duyarlı atmosferik gökyüzü/sis gradyanı + sinematik kenar vinyeti, gerçek DEM gradyanından üretilen prosedürel `bumpMap`, taş/bronz dokulu kaleler + zemin temas gölgesi + zarif çift altın zemin halesi. |
| **3D Tarihî Atlas (`atlas3d.png`)** | Doğu Anadolu'da `Erzurum`, `Sarıkamış`, `Kars`, `Batum`, `Kafkas` ve `Trabzon` etiketleri üst üste biniyor ve okunamıyor. | Ekran uzayı etiket çakışma önleme (dikey kademeleme) ile temiz okunabilirlik. |
| **Oyun İçi Üst Çubuk (`ch1_warroom.png`, `ch3_warroom.png`)** | Üst barda 13 küçük buton yığılı; oyuncu için gürültülü. | 6 net kontrol (`Emir`, `Divan`, `Akış`, `Kaydet`, `Karargâh ▾`, `Ses`). Yardımcı araçlar `Karargâh ▾` çekmecesinde. |
| **Karakter Portreleri (`CharacterPortraitCanvas.java`)** | 40px civarı geometrik daire/dikdörtgen vektör çizimi; duygusal bağ kurmak için yetersiz. | 9 özgün yağlıboya tarihsel karakter portresi (`84×84` altın çerçeveli, gerilim halesi ve aktif konuşma nabzıyla). |
| **Eski Terminal Kalıntıları (`ch5_hakkari.png`)** | Ch5 metinlerinde `"Cevap 1 için 1'e, Cevap 2 için 2'ye, Cevap 3 için 3 tuşuna basınz"` gibi ham konsol satırları görünüyor. | Orijinal Ch3/Ch5 `.java` sınıflarına **dokunmadan** `VatanFxApplication.onEvent` görüntü katmanında temizleme. |
| **Bölüm Açılışları & Eğitim** | Bölüm seçilince doğrudan karar ekranına atlıyor; sinematik açılış ve doğal ilk kullanım rehberi yok. | Atlanabilir tam ekran sinematik bölüm açılış kartı (Ken Burns zoom + kamera inişi) ve 3 adımlı ilk oyun rehberi. |

---

## 2. Anlatı, Karar Sistemi ve Oynanış Denetimi

| Sistem | Mevcut `v4.8.0` | `v5.0` Hedef |
|---|---|---|
| **Karakter İlişkileri & Hafıza** | Yalnız soyut stat ve bayraklar var; karakterler önceki kararlarınızı adıyla hatırlamıyor. | `ScenarioState` içinde `relationships (-100..+100)`, `memoryLog` (*"✦ X bunu hatırlayacak."* bildirimi), `dialogueVariants` ve `DelayedConsequence` (*"Geçmişin Yankısı"*). |
| **Etkileşimli Oynanış** | Metin seçimi + 4 tek tıklı Emir + Divan tavsiyesi. | 5 döneme uyarlanmış 3 turlu **Diplomatik Müzakere** mini oyunu (`Koz` vs `Gerilim` dengesi). |
| **Akış Şeması (`flowchart.png`)** | Sadece okuma/inceleme yapılabiliyor; önceki karardan geri dönülemiyor. | Kritik dallanma noktalarında otomatik **Checkpoint kaydı** ve Düğüm İnceleyici'den **"Bu Karardan Yeniden Oyna"**. |
| **Ses & Erişilebilirlik** | Tek aç/kapa anahtarı, metin hızı/yazı boyutu/altyazı/TR-EN yok. | Bağımsız **Müzik / Seslendirme / SFX** kaydırıcıları, 400 ms fade geçişi, metin hızı, yazı boyutu, altyazı, azaltılmış hareket, canlı TR/EN. |
| **Ticari Hazırlık** | Steam mağaza metni, kapak, `--demo` modu ve tanı/geri bildirim raporu yok. | `--demo` modu (Ch1 tam oynanabilir), Steam mağaza kiti, teknik yol haritası, yeni başarımlar, `FeedbackReporter`. |
