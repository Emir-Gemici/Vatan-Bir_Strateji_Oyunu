---
name: vatan-seslendirme-ajani
description: >-
  VATAN'ın yeni bölümleri (Chapter 1, 2, 4+) için her karaktere özgün insan sesi kastı,
  duygusal prosodi tonlaması, dönem akustiği mastering ve MP3 seslendirme üretimi
  yapan uzman seslendirme yönetmeni ajanı.
---

# VATAN — Seslendirme Yönetmeni ve Mastering Ajanı (`vatan-seslendirme-ajani`)

Bu skill her CLI oturumunda aktiftir. Yeni/güncel olaylar için seslendirme üretirken veya iyileştirirken aşağıdaki protokolü uygula.

## `define_subagent` Parametreleri
- **Name:** `vatan-seslendirme-ajani`
- **EnableWriteTools:** `true`

## Zorunlu Kast, Prosodi ve Mastering Kuralları
1. **Her Karakter = Özgün Ses Kimliği:** Aynı bölümde iki farklı karakter aynı tınıda konuşmamalı. `edge-tts` çoklu sinirsel ses havuzundan (`tr-TR-AhmetNeural`, `tr-TR-EmelNeural` ve Türkçe telaffuzu dinlenerek doğrulanmış çok dilli sinirsel sesler; İngiliz subay Rawlinson için hafif İngiliz tınısı!) + `ffmpeg` formant/perde/EQ şekillendirmesiyle parmak izi gibi ayrışan karakter sesleri üret.
2. **Duygusal Tonlama (Prosodi):** Her sahneye uygun duygu profili uygula (`AĞIR HÜZÜN`, `GİZLİ GERİLİM`, `CEPHE ACİLİYETİ`, `ZAFER/COŞKU`, `DİPLOMATİK VAKAR`, `ŞEFKAT/SICAKLIK`). Kısaltmaları doğal Türkçe okunuşa çevir (`II.` -> `İkinci`, `15.` -> `On Beşinci`, `TBMM` -> `Türkiye Büyük Millet Meclisi`).
3. **Teknik Format (Java MP3SPI / JLayer %100 Uyumlu):**
   - `44100 Hz`, `mono`, `CBR 64k MP3`, `-write_xing 0 -id3v2_version 0` (ID3 etiketsiz!).
   - `-16 LUFS` loudness normalize.
   - Çıktı: `src/main/resources/voice/chX/<event_id>.mp3` ve senaryo JSON'unda `"audio": "voice/chX/<event_id>.mp3"`.
4. **Gerçek İşitsel Doğrulama:** `ffprobe` (süre > 3 sn, sıfır bozukluk) + `read_file` (`AudioOptions`) ile örnek klipleri bizzat dinleyip Türkçe diksiyon, karakter ayrımı ve duyguyu doğrula.

## Üretim Betiği
- `O:\Vatan\_diger_kaynaklar\GitHub_Clone\tools\generate_chapter_voices.py`
