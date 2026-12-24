# VATAN `v6.0.0-RC` — Nihai Yayın Adayı Denetim Raporu (`FINAL_RELEASE_AUDIT.md`)

> ## Teslimat Kararı: **`KOŞULLU OLARAK KAPALI BETAYA HAZIR`**
> Teknik kararlılık, RTX 5080 yönlendirmesi, 3B görsel/coğrafi doğruluk, 30 dakikalık kararlılık, çift yerel ayar testleri (`183/183`) ve LGPL/MP3 ticari temizlik kapıları **yeşildir**. Ancak **imzasız Windows EXE'ler**, **harici insan kapalı beta testi eksikliği**, **canlı Steamworks SDK eksikliği**, **fiziksel 4K / Linux / AMD test eksikliği** ve **2 eski `geo/` dokusunda gömülü Türkçe harita yazıları** nedeniyle durum **"koşullu"** olarak sınıflandırılmıştır; genel ticari satışa açılmadan önce aşağıdaki insan adımları tamamlanmalıdır.

---

## 1. Kapsam ve Kırmızı Çizgi Özeti
- **Kaynak Dal / Kod Commit:** `v6-definitive` (`63128f5`) • Yedek dal: `backup/v6-pre-overnight` (`f65f197`)
- **Dokunulmaz Referanslar:** `orijinal-v3`, `v3.0-orijinal`, `main` (`v4.8.0`), `v5-cinematic` (`v5.2.0`), `VatanBetaV3.0.exe`, `O:\Vatan\Exeler\` altındaki 15 eski EXE ve `Chapter3_*.java`/`Chapter5_*.java` dosyaları korunmuştur.
- **Harici İşlem:** Push, `main` merge, yeni Git etiketi, Registry/BIOS/sürücü/uyku değişikliği veya dış yayın **yapılmamıştır**.

## 2. 9 Zorunlu Teslim Belgesi
1. [FINAL_RELEASE_AUDIT.md](FINAL_RELEASE_AUDIT.md) — Nihai karar ve özet
2. [OVERNIGHT_PROGRESS.md](OVERNIGHT_PROGRESS.md) — FAZ 0–15 ilerleme ve commit kaydı
3. [PERFORMANCE_FINAL.md](PERFORMANCE_FINAL.md) — 3 tekrarlı RTX 5080 benchmark + 30 dk soak + 3× soğuk yeniden başlatma
4. [GPU_VERIFICATION_FINAL.md](GPU_VERIFICATION_FINAL.md) — Java'sız 3 RC EXE + uygulama içi + `POWER_SAVING` Intel iGPU doğrulaması
5. [VISUAL_QA_FINAL.md](VISUAL_QA_FINAL.md) — Z-ekseni/deniz-ağacı düzeltmesi, 8 çözünürlük & simüle DPI matrisi
6. [STORY_AUDIT_FINAL.md](STORY_AUDIT_FINAL.md) — 127 olay, 4 kritik EN/TR eşliği, 84 otomatik oynanış testi
7. [COMMERCIAL_READINESS.md](COMMERCIAL_READINESS.md) — `MP3=0`, `LGPL=0`, SHA-256, Steam & hukuk ön koşulları
8. [KNOWN_ISSUES.md](KNOWN_ISSUES.md) — Açık bilinen sorunlar ve dürüst sınırlar
9. [HANDOFF.md](HANDOFF.md) — Sıfır bağlamlı geliştirici devir kılavuzu

## 3. Paketlenmiş Çıktılar (`O:\Vatan\Releases\v6.0.0-RC\`)
| Paket | Boyut | İçerik / Kısıt |
|---|---:|---|
| `VATAN-v6.0.0-Definitive-RC-Windows-x64.exe` | `231.064.576 B` | Tam miras arşiv sürümü (seslendirme + 5 bölüm) |
| `VATAN-v6.0.0-CommercialClean-RC-Windows-x64.exe` + `vatan-6.0.0-commercial-clean.jar` | `63.851.008 B` / `32.213.449 B` | `MP3=0`, `LGPL=0`, özgün prosedürel ses — **kapalı beta adayı** |
| `VATAN-v6.0.0-Demo-RC-Windows-x64.exe` + `vatan-6.0.0-demo.jar` | `63.851.008 B` / `32.213.449 B` | `MP3=0`, `LGPL=0`, `--demo --clean-audio` — **Chapter 1 demo adayı** |

## 4. İnsan Tarafından Yapılması Gereken Son Kontroller
1. **Kapalı Beta:** `ClosedBeta_Kit\CLOSED_BETA_GUIDE_TR.md` ile gerçek dış oyuncularla oynanış/eğlence testi.
2. **Kod İmzalama:** Steam/genel dağıtım öncesi EV/OV Authenticode sertifikası ile EXE imzalama.
3. **Fiziksel Çoklu Donanım:** Gerçek 4K monitör (`%150`/`%200` DPI), temiz Windows 11 VM, Linux `PRIME`/`DRI_PRIME` ve AMD hibrit testi.
4. **Steamworks & Hukuk:** Native `steamworks4j`, AI içerik mağaza beyanı, tam lisans metin dosyaları (`META-INF/licenses/`), Ch2–Ch5'in demo JAR'dan fiziksel ayrılması ve İngilizce editör incelemesi.
5. **Eski Harita Dokuları:** `ottoman_ch3_1914.png` ve `hakkari_ch5_1993.png` üzerindeki gömülü Türkçe metinlerin dilsiz doku katmanına taşınması.
