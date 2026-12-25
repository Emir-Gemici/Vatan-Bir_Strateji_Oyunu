# VATAN — Zero-Context Geliştirici Devir Kılavuzu (`HANDOFF.md`)

Bu belge, projeyi ve aktif denetim/düzeltme sürecini hiçbir önceki konuşma bağlamı olmadan devralan hesabın/geliştiricinin tek bakışta kaldığı yerden devam edebilmesi için hazırlanmıştır.

- **Güncelleme:** 25 Aralık 2026 (Wave 1 + Chapter 3 Cila — `1e7ea1e`)
- **Gerçek Git Deposu:** `O:\Vatan\_diger_kaynaklar\GitHub_Clone` (üst `O:\Vatan\src\` salt okunurdur)

---

## 1. Dallar, Commitler ve Kırmızı Çizgiler
- **Yalnızca 2 dal mevcuttur (yerelde ve `origin`'de):**
  - **`main`** — aktif geliştirme dalı ve en güncel sürüm hattı.
  - **`orijinal-v3`** (`b9b9fe5609671a2201d80b189338a0b78a78c91b`) + **`v3.0-orijinal`** etiketi — dokunulmaz AI öncesi Beta V3.0 anı dalı.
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
  7. **`1e7ea1e`** — `feat(ch3,advisor)`: `Chapter3_02` stat tabanlı Tur-2 kuralı (`padisah <= 8 && subay <= 8`), `Chapter3Events` 5→10 rota duyarlı saha telgrafı, `Chapter3_01` (`Trablusgarp'ı`), `Chapter3_19` (`şu an` + Nisan 1915 sevk/iskân ifadesi), `en_ch3.json` `ch3_12` (`14 November 1914`), `AdvisorCouncil` TR/EN + Ch3/Ch5 rota duyarlı tavsiyeler (`201/201` `default` + `tr-TR`; `-Pcommercial-clean`: `201` toplam / `5` atlanan MP3 testi, `0` hata).
- **Untracked dosyalar:** `denetim/` (aktif Aşama 1 bağımsız denetim çıktıları — commit'leme) ve `docs/screenshots/rc/rc_*_fix.png` (8 adet modal/borderless doğrulama görüntüsü).

---

## 2. Yerel RC EXE Paketleri ve Yayımlı Bağlantılar (`1e7ea1e`)
- **Klasör:** `O:\Vatan\Releases\v6.0.0-RC\` (`SHA256SUMS.txt` UTF-8 no BOM ile güncellendi):
  - `VATAN-v6.0.0-Definitive-RC-Windows-x64.exe` (`168.534.016` B / `160,7 MB`, SHA-256 `212405ce...`, `DEFINITIVE_BAD_MP3_COUNT=0`) → **yalnız Google Drive**
  - `VATAN-v6.0.0-CommercialClean-RC-Windows-x64.exe` (`63.880.704` B / `60,9 MB`, SHA-256 `d7da652c...`, `MP3=0 LGPL=0`) → **GitHub Release `v6.0.0`**
  - `VATAN-v6.0.0-Demo-RC-Windows-x64.exe` (`63.880.704` B / `60,9 MB`, SHA-256 `0d85fcba...`, `MP3=0 LGPL=0`) → **GitHub Release `v6.0.0`**
  - `vatan-6.0.0-commercial-clean.jar` (`32.243.844` B / `30,8 MB`, SHA-256 `af9c576a...`, `MP3=0 LGPL=0`) → **GitHub Release `v6.0.0`**
  - `vatan-6.0.0-demo.jar` (`32.243.844` B / `30,8 MB`, SHA-256 `c0934fa4...`, `MP3=0 LGPL=0`) → **GitHub Release `v6.0.0`**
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
