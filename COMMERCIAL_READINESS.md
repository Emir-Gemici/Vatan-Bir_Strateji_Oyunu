# VATAN `v6.0.0-RC` — Ticari Hazırlık ve Lisans Denetimi (`COMMERCIAL_READINESS.md`)

> **Dürüst Özet:** `MP3_COUNT=0` ve `LGPL_COUNT=0` teknik temizliği tamamlanmıştır; ancak **kod imzalama sertifikası**, **canlı Steamworks SDK**, **AI içerik mağaza beyanı / hukuk incelemesi** ve **harici insan kapalı beta testi** tamamlanmadan halka açık ticari satışa geçilmemelidir.

---

## 1. Paket Ayrımı ve Lisans Temizliği
| Çıktı | Boyut | `.mp3` / `voice/` | LGPL-2.1 MP3 (`javazoom`/`tritonus`) | Demo Kilidi | Amaç |
|---|---:|---:|---:|---|---|
| `VATAN-v6.0.0-Definitive-RC-Windows-x64.exe` | `231,064,576 B` (`220,4 MB`) | Mevcut | Mevcut | Kapalı | Tam arşiv / kişisel kullanım |
| **`VATAN-v6.0.0-CommercialClean-RC-Windows-x64.exe`** + `vatan-6.0.0-commercial-clean.jar` (`32,213,449 B`) | `63,851,008 B` (`60,9 MB`) | **`0`** | **`0`** *(pom.xml ile çıkarıldı)* | Kapalı | Ticari temiz & kapalı beta adayı |
| **`VATAN-v6.0.0-Demo-RC-Windows-x64.exe`** + `vatan-6.0.0-demo.jar` (`32,213,449 B`) | `63,851,008 B` (`60,9 MB`) | **`0`** | **`0`** *(otomatik zorlandı)* | `--demo` + `startChapter` + `Flowchart` kilidi | Ücretsiz Chapter 1 demo adayı |

- **Final Kaynak Commit:** `v6-definitive` `63128f5` (Java-free `RTX 5080` seçimi her 3 tek-EXE'de doğrulandı).
- **SHA-256 Özetleri (`O:\Vatan\Releases\v6.0.0-RC\SHA256SUMS.txt`):**
  - `Definitive-RC`: `7ceeb42bf6e6b80b3fe81c6d54b9c71a937f106fd2a1eaf4a326707d9c607ce2`
  - `CommercialClean-RC`: `e646cffa34c35d1b3e614b8a60e5d55a98b7d993dba16dff4a93565359945a93`
  - `Demo-RC`: `d343d9c87eaedebc0f9e872f6cb8049aa61412fa0b8c719488008528b942a24d`
  - `vatan-6.0.0-commercial-clean.jar`: `5620eae680617cd72df415b3c9f2abcc29e19688ce25c69f8e34058a9233fd2f`
  - `vatan-6.0.0-demo.jar`: `2e7f31b43b4ae042b1f1293b295721dfe3147f2c713b8d506e8361b9076b30ee`

- **`pom.xml` (`-Pcommercial-clean`):** `maven-shade-plugin` `<artifactSet><excludes>com.googlecode.soundlibs:*</excludes>` ile `mp3spi`, `jlayer`, `tritonus-share` tamamen çıkarılmıştır.
- **Üçüncü Taraf Bildirimleri:** `src/main/resources/META-INF/THIRD_PARTY_NOTICES.txt` güncellenmiş ve `scripts/package-windows.ps1` tarafından hem `VATAN/` içine hem dağıtım köküne kopyalanmaktadır.
- **Ses Politikası:** Ticari temiz ve demo paketlerinde yalnızca `%100` özgün prosedürel Java PCM sentezli **`OriginalAmbientAudio.java`** ve **`UiSoundEffects.java`** çalışır (voice ducking + sessiz uyku doğrulandı).

## 2. Dürüst Yayın Ön Koşulları (Eksik / İnsan Kararı Gerektirenler)
1. **Kod İmzalama (EV/OV Authenticode):** Üretilen tüm RC EXE'ler **imzasızdır** (Windows SmartScreen uyarısı verir).
2. **Demo Paket Kaynak Ayrımı:** `Demo-RC` şu an `startChapter()`, menü kartı, kayıt yükleme ve `DecisionFlowchartView` katmanlarında kilitlidir; ancak ticari Steam demo öncesi Ch2–Ch5 veri/varlıklarının ayrı Maven profiliyle JAR'dan fiziksel olarak da çıkarılması önerilir.
3. **Tam Lisans Metin Ekleri:** `META-INF/THIRD_PARTY_NOTICES.txt` telif/URL bilgilerini içerir; tam Apache-2.0 / BSD-3-Clause / GPLv2+CPE / zlib metin dosyalarının (`META-INF/licenses/`) eklenmesi hukuki en iyi uygulamadır.
4. **Steamworks SDK:** `SteamPlatformBridge.java` dürüst yansımalı kancalara sahiptir; native `steamworks4j` / `SteamUserStats` / `SteamRemoteStorage` / `runCallbacks()` canlı bağlantısı yoktur (`"Stats/Cloud unbound"`).
5. **Steam AI İçerik Beyanı & Hukuk:** `src/main/resources/art/**` ve `docs/store/capsules/**` görselleri için Steam mağaza sayfasında Valve AI beyanı girilmeli; marka/ad (`VATAN`) ve sistem fontları kontrol edilmelidir.
6. **Kapalı Beta Kiti:** `O:\Vatan\Releases\v6.0.0-RC\ClosedBeta_Kit\CLOSED_BETA_GUIDE_TR.md` ve [docs/PLAYTEST_PROTOCOL.md](docs/PLAYTEST_PROTOCOL.md) hazırlandı; **henüz gerçek harici insan testi yapılmadı.**
