# VATAN — Kalıcı 4 Ajanlı AAA Stüdyo Kuralları

Bu proje açıldığında (yeni CLI oturumu, yeniden başlatma veya kota sıfırlaması sonrasında) **VATAN: Tarihsel Strateji Simülasyonu** geliştirme hattı aşağıda tanımlanan kalıcı kurallar ve 4 uzman ajanla çalışır.

## Zorunlu Dal, Ortam ve Kırmızı Çizgiler
- **Aktif ve Korunan Dallar:** Kullanıcı onayıyla 24 Aralık 2026'da depoda yalnızca **`main`** (varsayılan ve aktif geliştirme dalı; `v4.8.0` hattına yalnızca **fast-forward** ile taşındı, force-push yapılmaz) ve **`orijinal-v3`** (dokunulmaz AI öncesi anı dalı + `v3.0-orijinal` etiketi, `b9b9fe5609671a2201d80b189338a0b78a78c91b`) bırakıldı. Eski `origin/master` commit'i (`e74def636773279a18eef31e0892c3fa15a5711f`) `orijinal-v3` geçmişinde (`4dcbd20` merge'i ile) kalıcı olarak korunduğu için ayrı `v4` ve `master` dal referansları temizlendi. **`orijinal-v3` ve `v3.0-orijinal` asla değiştirilmez, silinmez, rebase veya force-push yapılmaz.**
- **Çalışma Deposu ve Dal:** Gerçek Git deposu `O:\Vatan\_diger_kaynaklar\GitHub_Clone` altındadır; tüm geliştirmeler **`main`** dalında yürütülür. `O:\Vatan\src\` salt okunur referanstır.
- **Java / Maven Ortamı (Windows PowerShell 5.1):**
  - `$env:JAVA_HOME = "$env:USERPROFILE\.jdks\ms-21.0.11"` (JDK 21 LTS).
  - Maven Wrapper: `.\mvnw.cmd -B clean test package`.
  - PowerShell 5.1'de `&&`/`||` yerine `;` kullan ve `-D` parametrelerini tırnakla (`"-Dfile.encoding=UTF-8"`).
- **Kırmızı Çizgiler:** Büyük ikili çıktılar (`.jar`, `.exe`, `target/`, `build/`, `tools/.geo_cache/`) Git'e eklenmez. Chapter 3 (65 olay) ve Chapter 5 (17 olay) orijinal hikâye akışı ve stat dengesi korunur.

## Kalıcı 4 Uzman Ajan (Otomatik İş Akışı)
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
4. **Yazılım Mimarisi, Performans & Güvenlik Denetçisi (`vatan-yazilim-denetcisi`)**
   - Skill: [SKILL.md](.agents/skills/vatan-yazilim-denetcisi/SKILL.md)
   - Ne zaman: Her Java/JavaFX/C#/CI değişikliğinden sonra iş parçacığı güvenliği, bellek/kaynak sızıntısı, GPU optimizasyonu, `Locale.ROOT` uyumu, Save/Load güvenliği ve paketleme bütünlüğü için.

## Bitiş Doğrulama Standardı
Hiçbir iş `.\mvnw.cmd -B test` (özellikle `HistoricalGeoLogicAuditTest`, `DigitalTwinGeoTest`, `ScenarioEngineTest`, `ScenarioLoaderTest`, `ResourceIntegrityTest`) yeşil olmadan tamamlanmış sayılmaz.

## AGY devir notu — 24 Aralık 2026

- 3D oyun bu deponun `main` dalında. Üst dizindeki eski IntelliJ projesini açma. `FlowchartModel` ve `VatanFxApplication.trackBranch` birlikte çalışıyor. Ch3 dış politika seçimi 11, rota sonucu 22, son ayrım 55. turda. 2, 23 ve 64. turlardaki erken sonlar ayrı, Parçalanma 60. turda biter. Ch5 üçüncü kararını ve yedi finali izler. Eski profillerin kaydetmediği kararlar ancak kayıtlı oyun geçmişinden geri alınabilir.
- Olay ve seçenekler yan yana. `ReadingPane` uzun metni ölçerek sayfalıyor. Page Up/Down ve ekrandaki düğmeler kullanılabilir. Şema açılınca kriz süresi durur. Olay sınıfları ve statlar değişmedi.
- JDK 21 ile 63 test geçti. Windows x64 için `powershell.exe -NoProfile -File .\scripts\package-windows.ps1` testleri ve paketlemeyi çalıştırır, EXE içeriğini çıkarıp dosya özetlerini karşılaştırır. `target/windows-*/VATAN-3D-Windows-x64.exe` tek başına paylaşılır. İlk çalıştırmada %LOCALAPPDATA% altında VATAN klasörüne açılır. Kayıtlar kullanıcı dizinindeki `.vatan` altında kalır. Üretilen dosyaları Git’e ekleme.
- Ch3 ilk ekranı ve akış şeması kontrol edildi. Temiz Windows kurulumunda ve yüksek DPI ayarında ayrıca kontrol et. Paket imzasızdır.
- Codex commit `64b9d8d` ve bu devir notu AGY tarafından `v4` ve varsayılan `main` dalına gönderildi. EXE (`VATAN-3D-Windows-x64.exe`) Git'e eklenmez; `O:\Vatan\VATAN-3D-Windows-x64.exe` yerelde durur ve GitHub Releases ile dağıtılır.
