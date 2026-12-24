# VATAN: Tarihsel Strateji Simülasyonu (`v4.5`)

> **"Tarihi sadece okumayın, kararları siz verin."**

**VATAN**, Türk tarihinin kırılma noktalarını konu alan, kararlarınızla Osmanlı İmparatorluğu'nun ve Türkiye Cumhuriyeti'nin kaderine yön verdiğiniz strateji tabanlı tarihsel simülasyon oyunudur. **v4.x** hattıyla birlikte proje:

- **5/5 oynanabilir bölüm** (Chapter 1–5 eksiksiz aktif),
- **JavaFX 21 donanım hızlandırmalı 3D Harekat Odası** (etkileşimli 3D kabartma harita, kale/sancak işaretçileri, sefer yayları, dönem temaları ve atmosfer parçacıkları),
- Klasik **Jansi renkli terminal modu (`--cli`)**,
- **JSON tabanlı Kaydet / Yükle (Save/Load)** ve **Vekayiname (karar geçmişi)**,
- **Veri odaklı JSON senaryo motoru (`ScenarioEngine`)**,
- **JUnit 5 otomatik test paketi** ve **GitHub Actions CI/Release** dağıtım altyapısı

ile modern, sürdürülebilir bir Java 21 LTS mimarisine taşındı.

---

## Oynanabilir Bölümler (5/5 Aktif)

| Bölüm | Tarihsel Figür | Dönem | Altyapı | İçerik |
|---|---|---|---|---|
| **Chapter 1** | **Şehzade Mustafa** | 1541–1553 | JSON `ScenarioEngine` | 12 olay • 4 dallanan son • Amasya/Manisa/Konya/Akdeniz |
| **Chapter 2** | **Sultan II. Abdülhamid** | 1876–1908 | JSON `ScenarioEngine` | 12 olay • 4 dallanan son • Yıldız/Balkanlar/Hicaz/Bağdat |
| **Chapter 3** | **Enver Paşa** | 1912–1922 | Klasik + 3D Köprü | 65 olay • 6 rota (`TARIHSEL`, `TURAN`, `CUMHURIYET`, `SERIAT`, `KOMUNIST`, `PARCALANMA`) |
| **Chapter 4** | **Kazım Karabekir** | 1919–1921 | JSON `ScenarioEngine` | 12 olay • 4 dallanan son • Erzurum/Sarıkamış/Kars/Trabzon |
| **Chapter 5** | **Osman Pamukoğlu** | 1993–1995 | Klasik + 3D Köprü | 17 olay • 7 son • Hakkari Dağ ve Komando Tugayı |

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
- **MP3 Müzik & Seslendirme:** `MuzikKutusu` + JLayer/MP3SPI/Tritonus; tüm 315 ses dosyası fat JAR içinde gömülüdür ve tek tıkla açılıp kapatılabilir.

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
java -Dfile.encoding=UTF-8 --enable-native-access=ALL-UNNAMED -jar target/vatan-4.5.0.jar

# Klasik renkli terminal modu
java -Dfile.encoding=UTF-8 --enable-native-access=ALL-UNNAMED -jar target/vatan-4.5.0.jar --cli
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

---

*İyi Oyunlar!*
