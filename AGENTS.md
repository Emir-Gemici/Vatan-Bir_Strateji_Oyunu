# VATAN — Kalıcı 3 Ajanlı AAA Stüdyo Kuralları

Bu proje açıldığında (yeni CLI oturumu, yeniden başlatma veya kota sıfırlaması sonrasında) **VATAN: Tarihsel Strateji Simülasyonu** geliştirme hattı aşağıda tanımlanan kalıcı kurallar ve 3 uzman ajanla çalışır.

## Zorunlu Dal, Ortam ve Kırmızı Çizgiler
- **Dokunulmaz Anı Dalları:** `orijinal-v3`, `v3.0-orijinal`, `main` (`b9b9fe5609671a2201d80b189338a0b78a78c91b`) ve `origin/master` (`e74def636773279a18eef31e0892c3fa15a5711f`) **asla** değiştirilmez, silinmez, rebase veya force-push yapılmaz.
- **Çalışma Deposu ve Dal:** Gerçek Git deposu `O:\Vatan\_diger_kaynaklar\GitHub_Clone` altındadır; tüm geliştirmeler **`v4`** dalında yürütülür. `O:\Vatan\src\` salt okunur referanstır.
- **Java / Maven Ortamı (Windows PowerShell 5.1):**
  - `$env:JAVA_HOME = "$env:USERPROFILE\.jdks\ms-21.0.11"` (JDK 21 LTS).
  - Maven Wrapper: `.\mvnw.cmd -B clean test package`.
  - PowerShell 5.1'de `&&`/`||` yerine `;` kullan ve `-D` parametrelerini tırnakla (`"-Dfile.encoding=UTF-8"`).
- **Kırmızı Çizgiler:** Büyük ikili çıktılar (`.jar`, `.exe`, `target/`, `build/`, `tools/.geo_cache/`) Git'e eklenmez. Chapter 3 (65 olay) ve Chapter 5 (17 olay) orijinal hikâye akışı ve stat dengesi korunur.

## Kalıcı 3 Uzman Ajan (Otomatik İş Akışı)
İlgili bir göreve başlarken mutlaka aşağıdaki Workspace Skill dosyasını oku (`read_file`), gerekirse aynı sistem promptuyla `define_subagent` + `invoke_subagent` çağır:

1. **Tarih, Coğrafya, Mantık & Orijinal Parametre Denetçisi (`vatan-denetci-ajan`)**
   - Skill: [SKILL.md](.agents/skills/vatan-denetci-ajan/SKILL.md)
   - Ne zaman: Her tarihî metin, WGS84 koordinat/rakım, `PlaceRole`, harita üretimi, `posture`/`historicalChoice`, sınav sorusu, danışman divanı, `IndikatorlerCh3`/`IndikatorlerCh5`, Save/Load, hile konsolu veya oyun mantığı değişikliğinden sonra.
2. **Tarihî Senaryo Yazarı (`vatan-senaryo-yazari-ajani`)**
   - Skill: [SKILL.md](.agents/skills/vatan-senaryo-yazari-ajani/SKILL.md)
   - Ne zaman: Yeni bölüm (`chapter1_mustafa.json`, `chapter2_abdulhamid.json`, `chapter4_karabekir.json` veya gelecekteki bölümler) yazılırken/genişletilirken eski Chapter 3 & Chapter 5 üslubu, bayrak/rota dallanması ve tarihî doğruluk için.
3. **Seslendirme Yönetmeni & Mastering Ajanı (`vatan-seslendirme-ajani`)**
   - Skill: [SKILL.md](.agents/skills/vatan-seslendirme-ajani/SKILL.md)
   - Ne zaman: Yeni olaylara karakter bazlı benzersiz ses kastı, duygusal prosodi ve dönem akustikli MP3 seslendirme (`src/main/resources/voice/chX/*.mp3`) üretilirken veya güncellenirken.

## Bitiş Doğrulama Standardı
Hiçbir iş `.\mvnw.cmd -B test` (özellikle `HistoricalGeoLogicAuditTest`, `DigitalTwinGeoTest`, `ScenarioEngineTest`, `ScenarioLoaderTest`, `ResourceIntegrityTest`) yeşil olmadan tamamlanmış sayılmaz.
