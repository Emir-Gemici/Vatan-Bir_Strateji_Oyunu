# VATAN `v5.1.0` — İnsan Oyun Testi Protokolü (`PLAYTEST_PROTOCOL`)

> [!IMPORTANT]
> **Dürüstlük Beyanı:** Otomatik JUnit 5 testleri teknik kararlılığı, ulaşılabilirliği ve veri bütünlüğünü doğrular; **ancak oyunun eğlenceli, duygusal veya sürükleyici olduğunu kanıtlamaz.** Bu belge henüz yapılmamış harici insan oyun testi sürecini standartlaştırmak için hazırlanmıştır.

---

## 1. Test Hedefi ve Katılımcı Profili
- **Hedef:** 6–10 bağımsız oyuncu (tarih sever strateji oyuncuları, interaktif kurgu severler ve ilk kez oynayanlar).
- **Kapsam:** Beş bölüm (`ch1`–`ch5`), Tam Ekran Sinematik Diyalog (`C`), 3D Harekat Masası, Diplomatik Müzakere, Akış Şeması yakınlaştırma ve `16:10` / `16:9` / `21:9` ekran modları.

## 2. Oturum Akışı
1. **İlk İzlenim (0–3 dk):** Ana menü, dil geçişi (`TR/EN`), `F10` Ayarlar (çözünürlük, grafik kalitesi, temiz ses modu).
2. **Örnek Bölüm (15–30 dk):** `Chapter 1: Şehzade Mustafa` baştan sona oynanır. En az 1 kez **Sinematik Diyalog (`C`)**, 1 kez **Divan**, 1 kez **Emir (harita hazırlığı)** ve 1 kez **Müzakere** kullanılır.
3. **Klasik Eşlik Testi:** `Chapter 3: Enver Paşa` (ilk 15 tur) veya `Chapter 5: Osman Pamukoğlu` (tamamı) `extendedStoryMode` açık/kapalı karşılaştırılarak oynanır.
4. **Rapor Alma:** `F10 → Tanı / Geri Bildirim Raporu Kaydet` düğmesiyle `~/.vatan/feedback/vatan-feedback-*.txt` oluşturulur. `v5.1.0` itibarıyla bu rapor **tur başına okuma/karar süresini (`turnDurationsSec`)** de içerir.

## 3. Değerlendirme Formu (1–5 Ölçeği)
| Soru | Ölçüt | Hedef |
|---|---|---|
| Açılış atmosferi ve ilk karar beni hikâyeye çekti mi? | 1–5 | ≥ 4,2 |
| Karakter portreleri ve duygu geçişleri canlı hissettirdi mi? | 1–5 | ≥ 4,0 |
| Kararların ağırlığını ve önceki kararların yankısını hissettim mi? | 1–5 | ≥ 4,3 |
| Diplomatik müzakere tekrar edici olmadan eğlenceli miydi? | 1–5 | ≥ 4,0 |
| Metin okuma hızı, yazı boyutu ve 16:10 / 16:9 düzen rahat mıydı? | 1–5 | ≥ 4,4 |
| Hangi turda ilgim düştü / sıkıldım? | Tur no + kısa not | — |
| Beklenmedik hata, donma veya kafa karıştırıcı arayüz oldu mu? | Ekran + not | 0 kritik |

## 4. Ritim & İlgi Kaybı Ölçümü
`FeedbackReporter` çıktısındaki `Tur Bazlı Ritim Özeti`:
- **`> 120 sn` süren turlar:** Aşırı uzun metin veya kafa karıştırıcı seçenek adayı olarak işaretlenir.
- **`< 5 sn` süren turlar:** Oyuncunun okumadan geçtiği (tempo düşüşü / tekrar) aday olarak işaretlenir.
- **Hedef ritim:** Her 5–10 dakikada yeni bir etkileşim (yankı, harita hazırlığı, divan, müzakere veya kritik karar).
