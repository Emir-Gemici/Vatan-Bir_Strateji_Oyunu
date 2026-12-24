# VATAN `v6.0.0 — Definitive Edition` — Kapalı Beta İnsan Oyun Testi Protokolü (`PLAYTEST_PROTOCOL`)

> [!IMPORTANT]
> **Dürüstlük Beyanı:** Otomatik JUnit 5 testleri teknik kararlılığı, ulaşılabilirliği, bilgi sınırı mantığını ve veri bütünlüğünü doğrular; **ancak oyunun eğlenceli, duygusal veya ticari olarak başarılı olduğunu kanıtlamaz.** Bu sürümde dış kullanıcılarla gerçek bir kapalı beta henüz yürütülmemiştir; aşağıdaki protokol ve `LocalPlaytestMetrics` altyapısı bu testi ölçülmüş biçimde yürütmeye hazırdır.

---

## 1. Test Grubu ve Kapsam
- **Hedef:** 10–15 bağımsız test oyuncusu (strateji/CRPG severler, interaktif kurgu severler, tarih öğrencileri ve ilk kez oynayanlar).
- **Kapsam:** `Chapter 1` İlk 30 Dakika Demosu (`--demo`), Sahne Yönetmeni (`C`), 3 zorluk modu (`Hikâye` / `Dengeli` / `Zorlu Strateji`), TR/EN canlı dil geçişi ve `16:10` / `16:9` / `21:9` ekran modları.

## 2. 9 Zorunlu Kapalı Beta Ölçütü
| # | Ölçüt | Ölçüm Yöntemi | Hedef |
|---|---|---|---|
| 1 | **İlk 30 dakikayı tamamlama oranı** | `LocalPlaytestMetrics.completedFirst30Min` | ≥ %75 |
| 2 | **Oyuna devam etme isteği (Ch2–Ch5)** | Anket (1–5) | ≥ 4,2 / 5 |
| 3 | **Tekrar oynama isteği** | Anket + `replayCount` | ≥ %50 |
| 4 | **Hikâyeyi anlama düzeyi** | Anket + kritik karar özeti | ≥ 4,3 / 5 |
| 5 | **Karakterlere duygusal bağ** | Anket (`Lala`, `Yahya Bey`, `Cihangir`) | ≥ 4,1 / 5 |
| 6 | **Kararların anlamlı bulunması** | Anket (kısa/uzun vadeli sonuç algısı) | ≥ 4,3 / 5 |
| 7 | **Grafik memnuniyeti** | Anket (3D harita, portre, sinematik mod) | ≥ 4,0 / 5 |
| 8 | **Arayüz kullanılabilirliği** | Anket (16:10/16:9 okuma, `C`, `F10`, şema) | ≥ 4,4 / 5 |
| 9 | **Oyunu satın alma isteği** | Anket ($9.99–$12.99 bandı) | ≥ %40 |

## 3. İsteğe Bağlı Yerel & Kişisel-Verisiz Telemetri (`LocalPlaytestMetrics`)
- **Varsayılan:** Kapalıdır (`localMetricsOptIn = false`, `F10 → Ayarlar` üzerinden kullanıcı onayıyla açılır).
- **Gizlilik:** `%100` yerel (`~/.vatan/playtest/`), **sıfır ağ çağrısı**, kullanıcı adı/IP/makine adı/dosya yolu asla yazılmaz.
- **Kayıtlı Alanlar:** Sürüm, UTC zaman, bölüm, zorluk, demo bayrağı, ilk 30 dk tamamlama, oynanan tur, sinematik açılış sayısı, tekrar sayısı, ulaşılan final ve `turnDurationsSec`.

## 4. Ritim & İlgi Kaybı Analizi
- **`> 120 sn` süren turlar:** Yoğun/uzun metin veya kafa karıştırıcı seçenek adayı.
- **`< 5 sn` süren turlar:** Okumadan geçme (tempo düşüşü) adayı.
- **Raporlama:** `F10 → Tanı / Geri Bildirim Raporu Kaydet` (`~/.vatan/feedback/`).
