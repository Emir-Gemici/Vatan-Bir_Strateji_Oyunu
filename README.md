# VATAN: Tarihsel Strateji Simülasyonu (`v4.7`)

> **"Tarihi sadece okumayın, kararları siz verin."**

**VATAN**, Türk tarihinin kırılma noktalarını konu alan, kararlarınızla Osmanlı İmparatorluğu'nun ve Türkiye Cumhuriyeti'nin kaderine yön verdiğiniz strateji tabanlı tarihsel simülasyon oyunudur. **v4.x** hattıyla birlikte proje:

- **5/5 oynanabilir bölüm** (Chapter 1–5 eksiksiz aktif, toplam **127 olay**),
- ***Detroit: Become Human* Kalibresinde Anlatı Deneyimi (`v4.7`):** etkileşimli **Karar Akış Şeması (Flowchart)** ve kalıcı **`% Keşif`** takibi, kilitli/açılan özel yol göstergeleri (`🔒 KİLİTLİ` / `🔓 ÖZEL YOL`), sol üst anlık ilişki/bayrak/rota dalga bildirimleri, dönem/rol bazlı **konuşmacı portre madalyonu** ve opsiyonel **25 sn Kriz Zamanlayıcısı**,
- **45 karakter bazlı duygusal Türkçe MP3 seslendirme** (Chapter 1, 2, 4 — `tools/generate_chapter_voices.py`, benzersiz kast & dönem akustiği, `Tekrar` dinleme butonu),
- **Gerçek dünya dijital ikiz 3D haritalar** (NASA SRTM/GEBCO uydu DEM + Natural Earth 1:50m kıyı/göl + 1:10m nehir + doğrulanmış WGS84/rakım + Payitaht / Sancak Konağı / Askerî Karargâh / Cephe Kalesi 3D ayrımı),
- **Orijinal v3.0 tam parametre paritesi** (Chapter 3 tüm 12 stat + 10 bölge, Chapter 5 tüm 7 stat + 9 Hakkari bölgesi, tam kapsamlı `Osman` Kader/OHAL konsolları),
- **Kalıcı 3 Ajanlı AAA Stüdyo Altyapısı** (`AGENTS.md`, `.agents/skills/`, `.agents/hooks.json` — oturum kapansa veya kota sıfırlansa bile her CLI açılışında otomatik yüklenir),
- **JavaFX 21 donanım hızlandırmalı 3D Harekat Odası** (Divan istişaresi, 3D harita harekât emirleri, 3D Tarihî Atlas, 25 soruluk Tarihî Bilgi Sınavı, 12 kalıcı Nişan/Madalya),
- Klasik **Jansi renkli terminal modu (`--cli`)**,
- **JSON tabanlı Kaydet / Yükle (Save/Load)** ve **Vekayiname (karar geçmişi)**,
- **Veri odaklı JSON senaryo motoru (`ScenarioEngine`)**,
- **JUnit 5 otomatik test & denetim paketi (`HistoricalGeoLogicAuditTest`)** ve **GitHub Actions CI/Release** dağıtım altyapısı

ile modern, sürdürülebilir bir Java 21 LTS mimarisine taşındı.

---

## Oynanabilir Bölümler (5/5 Aktif)

| Bölüm | Tarihsel Figür | Dönem | Altyapı | İçerik |
|---|---|---|---|---|
| **Chapter 1** | **Şehzade Mustafa** | 1541–1553 | JSON `ScenarioEngine` | 15 olay • 4 dallanan son • Amasya/Manisa/Estergon/Aköyük |
| **Chapter 2** | **Sultan II. Abdülhamid** | 1876–1908 | JSON `ScenarioEngine` | 15 olay • 4 dallanan son • Yıldız/Mısır/Hicaz/Bağdat |
| **Chapter 3** | **Enver Paşa** | 1912–1922 | Klasik + 3D Köprü | 65 olay • 6 rota (`TARIHSEL`, `TURAN`, `CUMHURIYET`, `SERIAT`, `KOMUNIST`, `PARCALANMA`) |
| **Chapter 4** | **Kazım Karabekir** | 1919–1921 | JSON `ScenarioEngine` | 15 olay • 4 dallanan son • Erzurum/Sivas/Kars/Batum |
| **Chapter 5** | **Osman Pamukoğlu** | 1993–1995 | Klasik + 3D Köprü | 17 olay • 7 son • Gerçek SRTM Hakkari–Cilo–İkiyaka dağları |

---

## 3D Harekat Odası ve Klasik Terminal Modu

Oyun varsayılan olarak **JavaFX 21 3D Harekat Odası** arayüzüyle açılır (*Suzerain*, *Crusader Kings III*, *Victoria 3* ve *Frostpunk* esintili):

- **3D Kabartma Harita:** Anadolu, Balkanlar, Kafkasya, Levant, Akdeniz ve Chapter 5 için sarp Hakkari dağ vadileri (`Cilo`, `İkiyaka`, `Balkaya`, `Kato`, `Gabar`).
- **Etkileşimli Kamera:** Sol sürükle döndür, sağ sürükle kaydır, fare tekerleği yakınlaştır, çift tık / **Kamera Sıfırla** ile sıfırla; olay değişimlerinde odak bölgeye yumuşak uçuş.
- **Canlı 3D İşaretçiler & Parçacıklar:** Hakimiyet puanına göre renk/yükseklik değiştiren 3D kale burçları ve sancaklar, sefer yayları, 5 döneme özel ışık ve parçacık efektleri (altın toz, kıvılcım, kar).
- **Klavye Kısayolları:** `1`–`4` karar seçimi, `Enter` devam.
- **Klasik Terminal Modu:** Orijinal renkli terminal deneyimini sevenler için `--cli` parametresi (veya `scripts/vatan-cli.bat`) her zaman aktiftir.

---

## Özellikler

- **Güvenli Girdi Sistemi (`InputHandler`):** Sayı dışı veya aralık dışı tuşlamalarda oyun çökmez, uyarı verip yeniden sorar.
- **JSON Kaydet / Yükle (`SaveManager`):** `~/.vatan/saves/` altında `slot1`, `slot2`, `slot3`, `autosave` yuvaları; tüm statlar, bölgeler, rota ve karar geçmişiyle tam devam.
- **Vekayiname (Karar Geçmişi):** Her turda alınan kararlar otomatik kaydedilir ve hem oyun içinde hem finalde özetlenir.
- **Tekrarsız Rastgele Olaylar (`RastgeleOlaySecici`):** Ch3 ve Ch5 rastgele olayları üst üste aynı şekilde tekrarlanmaz.
- **Kader Konsolu (`Osman`):** Hem 3D arayüzde **Osman** butonuyla hem `--cli` modunda `Osman` yazarak stat/bölge/soru atlama kontrolü.
- **MP3 Müzik & Seslendirme:** `MuzikKutusu` + JLayer/MP3SPI/Tritonus; eski bölümlerin 315 ses dosyası + yeni bölümlerin **45 özgün duygusal Türkçe seslendirmesi** (toplam 360 ses dosyası) fat JAR içinde gömülüdür ve tek tıkla açılıp kapatılabilir.
- **Kalıcı 3 Uzman Ajan (`AGENTS.md` + `.agents/`):** `vatan-denetci-ajan` (tarih/coğrafya/mantık/parametre denetimi), `vatan-senaryo-yazari-ajani` (Ch3/Ch5 stili & gerçek tarih senaryoları), `vatan-seslendirme-ajani` (karakter bazlı kast, duygusal prosodi ve mastering). Her CLI oturumunda otomatik aktiftir.

---

## Yeni Bölüm Ekleme (JSON Senaryo Motoru)

Yeni bir bölüm eklemek için Java sınıfı kopyalamaya gerek yoktur. `src/main/resources/scenarios/` altına aşağıdaki şemaya uyan bir JSON dosyası ekleyip `ScenarioRegistry`'ye kaydetmek yeterlidir:

```json
{
  "id": "chX",
  "chapterNumber": 6,
  "title": "Chapter 6: Örnek Bölüm",
  "themeId": "OTTOMAN_GOLDEN",
  "initialRoute": "TARIHSEL",
  "stats": [{ "id": "ordu", "label": "Ordu", "initial": 15, "min": 0, "max": 30, "inverted": false }],
  "initialRegions": { "Istanbul": 20 },
  "events": [{
    "id": "ev_01",
    "title": "Olay Başlığı",
    "speaker": "Konuşmacı",
    "focusRegion": "Istanbul",
    "text": "Tarihî anlatım metni...",
    "choices": [{
      "text": "Seçenek metni",
      "resultTitle": "Sonuç",
      "resultText": "Sonuç açıklaması...",
      "statChanges": { "ordu": 2 },
      "regionChanges": { "Istanbul": 2 },
      "setFlags": ["ornek_bayrak"]
    }]
  }],
  "endings": [{ "id": "son_1", "title": "Bölüm Sonu", "rank": "Sıfat", "tone": "GOOD", "text": "..." }]
}
```

`ScenarioLoader`, tüm zorunlu alanları, stat aralıklarını ve ending/stat/region referanslarını yükleme anında doğrular.

---

## Kurulum, Derleme ve Çalıştırma

**Gereksinim:** Java 21 LTS veya üzeri (projeye gömülü Maven Wrapper sayesinde ayrıca Maven kurmanız gerekmez).

```bash
# Tüm JUnit 5 testlerini çalıştır
./mvnw clean test        # Windows: .\mvnw.cmd clean test

# Tek komutla çalıştırılabilir çapraz platform fat JAR üret
./mvnw clean package     # Windows: .\mvnw.cmd clean package

# 3D Harekat Odası (varsayılan masaüstü modu)
java -Dfile.encoding=UTF-8 --enable-native-access=ALL-UNNAMED -jar target/vatan-4.7.0.jar

# Klasik renkli terminal modu
java -Dfile.encoding=UTF-8 --enable-native-access=ALL-UNNAMED -jar target/vatan-4.7.0.jar --cli
```

Dağıtım paketleri (`vatan-<sürüm>.jar`, `vatan.bat`, `vatan-cli.bat`, `vatan.sh`, `Vatan-<sürüm>-windows-x64.zip` ve `SHA256SUMS.txt`) MediaFire yerine **GitHub Actions + GitHub Releases** üzerinden otomatik üretilir.

---

## Orijinal AI Öncesi Sürüm (Anı Dalı)

Hiç yapay zekâ kullanılmadan el emeğiyle yazılmış ve 5 yıldız almış orijinal **Beta V3.0** sürümü tek byte değiştirilmeden korunmuştur:

- **Anı Dalı:** `orijinal-v3`
- **Anı Etiketi:** `v3.0-orijinal`
- **Korunan Eski Dal:** `master`

Bu dallara ve etikete asla commit atılmaz veya değiştirilmez; tüm modern geliştirmeler `v4` hattında yürütülür.

---

## Sürüm Geçmişi

- **`v3.0-orijinal` (`orijinal-v3`)**: Orijinal el emeği **Beta V3.0** (Ch3 & Ch5 oynanabilir).
- **`v4.0`**: Standart Maven yapısı + `./mvnw`, güvenli `InputHandler`, `GameUI` köprüsü, `music3Komunist.mp3` düzeltmesi, 82 olay sınıfı refactoring, genişletilmiş `BitisEkrani`, JUnit 5 test paketi.
- **`v4.1`**: Jackson JSON Kaydet/Yükle (`SaveManager`), Ana/Oyun İçi Menü, Vekayiname karar geçmişi ve tekrarsız `RastgeleOlaySecici`.
- **`v4.2`**: Veri odaklı JSON `ScenarioEngine` + **Chapter 1 (Şehzade Mustafa)**, **Chapter 2 (II. Abdülhamid)** ve **Chapter 4 (Kazım Karabekir)** — 5/5 bölüm aktif.
- **`v4.3`**: JavaFX 21 donanım hızlandırmalı **3D Harekat Odası**, 3D kabartma harita, etkileşimli kamera, 5 dönem teması, canlı 3D işaretçiler ve `--cli` uyumluluğu.
- **`v4.4`**: GitHub Actions CI/Release workflow'ları (JAR + Windows portable `jpackage`), başlatıcı betikler ve güncel dokümantasyon.
- **`v4.5`**: **Gerçek Uydu DEM (NASA SRTM/GEBCO) + Natural Earth 1:50m** dijital ikiz 3D haritaları, WGS84 `HistoricalGazetteer`, döneme özel 5 kartografya dokusu, kubbeli başkent sarayları & donanma silüetleri, `HeraldryCanvas` hanedan armaları, **Tarihî Arşiv (Codex)** ve saf PCM `UiSoundEffects`.
- **`v4.6`**: Natural Earth **1:10m gerçek nehirler** + kaligrafik kartografya etiketleri, mat 3D kabartma ışıklandırması, **15'er olaylık genişletilmiş Ch1/Ch2/Ch4** (toplam **127 olay**), **Divan / Kurmay İstişaresi**, **3D Harita Stratejik Harekât Emirleri** (`Emir Puanı` & kale tahkimatı), **Serbest 3D Tarihî Atlas**, **25 soruluk Tarihî Bilgi Sınavı**, **12 Nişan & Madalya**, canlı telgraf şeridi ve **Gerçek Tarihte Ne Oldu vs Senin Tarihin** final karşılaştırması.

---

*İyi Oyunlar!*
