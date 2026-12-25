#!/usr/bin/env python3
"""
VATAN — Chapter 1, 2, 4 (65-olaylı sahneleme) Sinematik Seslendirme & Mastering Üreticisi.

Yalnızca `denetim/staging/` altında çalışır; `src/` ve `tools/` dizinlerine DOKUNMAZ!
- Her bölümde `src/main/resources/voice/chX/` içinde zaten bulunan 15 MP3 dosyasını atlar.
- 150 yeni olayın (ch1: 50, ch2: 50, ch4: 50) her birine karakter, cinsiyet, köken,
  yaş ve duyguya göre özgün ses profili uygular:
    * `tr-TR-AhmetNeural` (Osmanlı/Türk erkek karakterler — geniş formant/EQ/akustik ayrımı)
    * `tr-TR-EmelNeural` (kadın karakterler: Eski Saray Kethüda Hatun, Dilşad Hatun)
    * `en-AU-WilliamMultilingualNeural` (yabancı/diplomatik elçi ve tercümanlar:
      Kostaki Musurus Paşa, Aleksandr Karatodori Paşa, Agop Efendi)
    * `az-AZ-BabekNeural` (Doğu/Kafkas/Safevî şahsiyetleri:
      Safevî Elçisi Ferruhzad Bey, Cihangiroğlu İbrahim Bey, Oltu Şûra Reisi Yusuf Ziya Bey vb.)
- İki geçişli EBU R128 loudness (-16.0 LUFS, TP -1.5 dBTP, LRA 9).
- Java MP3SPI / JLayer %100 uyumlu CBR 64k MP3, 44100 Hz, mono, ID3 etiketsiz
  (-write_xing 0 -id3v2_version 0 -map_metadata -1).
- Çıktı: `denetim/staging/voice/chX/<basename>.mp3`
"""

from __future__ import annotations

import argparse
import asyncio
import json
import os
import re
import subprocess
import sys
import tempfile
import time
from dataclasses import dataclass
from pathlib import Path
from typing import Dict, List, Optional, Tuple

import edge_tts

REPO_ROOT = Path(r"O:\Vatan\_diger_kaynaklar\GitHub_Clone")
STAGING_ROOT = REPO_ROOT / "denetim" / "staging"
EXISTING_RES_ROOT = REPO_ROOT / "src" / "main" / "resources"
OUT_VOICE_ROOT = STAGING_ROOT / "voice"

FFMPEG = Path(os.environ.get("FFMPEG_PATH", r"C:\ffmpeg\bin\ffmpeg.exe"))
FFPROBE = Path(os.environ.get("FFPROBE_PATH", r"C:\ffmpeg\bin\ffprobe.exe"))

CHAPTER_FILES = {
    "ch1": STAGING_ROOT / "ch1" / "chapter1_mustafa.json",
    "ch2": STAGING_ROOT / "ch2" / "chapter2_abdulhamid.json",
    "ch4": STAGING_ROOT / "ch4" / "chapter4_karabekir.json",
}

ACOUSTICS = {
    "palace_stone": "aecho=0.80:0.86:24|48:0.065|0.038",
    "palace_salon": "aecho=0.80:0.86:22|44:0.060|0.034",
    "palace_hall": "aecho=0.80:0.87:28|58:0.075|0.042",
    "yildiz_wood": "aecho=0.80:0.85:16|34:0.050|0.028",
    "yildiz_night": "aecho=0.80:0.86:22|46:0.065|0.034",
    "telegraph_room": "aecho=0.80:0.84:12|24:0.038|0.020",
    "close_dry": "aecho=0.80:0.82:9|18:0.022|0.012",
    "tent_canvas": "aecho=0.80:0.83:11|22:0.030|0.015",
    "hq_timber": "aecho=0.80:0.85:18|38:0.052|0.028",
    "classroom_warm": "aecho=0.80:0.86:20|40:0.055|0.030",
    "field_open": "aecho=0.80:0.84:32|64:0.048|0.022",
    "harbor_deck": "aecho=0.80:0.84:30|58:0.050|0.024",
    "akoyuk_dawn": "aecho=0.80:0.86:34|70:0.062|0.028",
    "treaty_room": "aecho=0.80:0.85:18|36:0.048|0.025",
}


@dataclass(frozen=True)
class VoiceProfile:
    voice: str
    emotion: str
    archetype: str
    rate: str
    pitch: str
    volume: str
    scale: float
    eq: str
    comp: str
    acoustics: str


def _vp(
    voice: str,
    emotion: str,
    archetype: str,
    rate: str,
    pitch: str,
    volume: str,
    scale: float,
    eq: str,
    comp: str,
    acoustics: str,
) -> VoiceProfile:
    return VoiceProfile(voice, emotion, archetype, rate, pitch, volume, scale, eq, comp, acoustics)


# EQ & Compressor paleti — karakter tını ayrımı için
EQ_DEEP = "highpass=f=60,bass=g=4.0:f=130,equalizer=f=900:t=q:w=1.5:g=-1.5,lowpass=f=7400"
EQ_ELDER = "highpass=f=66,bass=g=3.6:f=140,equalizer=f=3200:t=q:w=1.4:g=-1.4,lowpass=f=7100"
EQ_COMMANDER = "highpass=f=72,bass=g=3.0:f=150,equalizer=f=2700:t=q:w=1.2:g=2.4,treble=g=1.2:f=5200"
EQ_FIERCE = "highpass=f=74,bass=g=3.2:f=155,equalizer=f=2900:t=q:w=1.1:g=2.8,treble=g=1.4:f=5000"
EQ_WARM = "highpass=f=78,equalizer=f=260:t=q:w=1.4:g=1.8,equalizer=f=2200:t=q:w=1.4:g=1.0,treble=g=1.2:f=5800"
EQ_DIPLOMAT = "highpass=f=88,equalizer=f=300:t=q:w=1.5:g=1.2,equalizer=f=2300:t=q:w=1.3:g=1.6,lowpass=f=8200"
EQ_CLERIC = "highpass=f=68,bass=g=3.2:f=145,equalizer=f=620:t=q:w=1.5:g=1.2,equalizer=f=3400:t=q:w=1.4:g=-1.2,lowpass=f=7300"
EQ_WHISPER = "highpass=f=95,bass=g=-1.8:f=115,equalizer=f=2500:t=q:w=1.1:g=2.5,lowpass=f=6900"
EQ_YOUNG = "highpass=f=102,equalizer=f=2800:t=q:w=1.2:g=2.4,treble=g=1.6:f=5400"
EQ_COURIER = "highpass=f=106,equalizer=f=2950:t=q:w=1.2:g=2.6,lowpass=f=8200"
EQ_SEA = "highpass=f=70,bass=g=3.5:f=152,equalizer=f=1450:t=q:w=1.2:g=2.1,equalizer=f=3100:t=q:w=1.3:g=1.5"
EQ_FEMALE_MATRON = "highpass=f=86,equalizer=f=290:t=q:w=1.4:g=1.6,equalizer=f=3400:t=q:w=1.5:g=-0.9,treble=g=1.2:f=6400"
EQ_FEMALE_LOYAL = "highpass=f=96,equalizer=f=340:t=q:w=1.5:g=1.2,equalizer=f=2800:t=q:w=1.3:g=1.0,treble=g=1.5:f=6800"
EQ_NARRATOR = "highpass=f=56,bass=g=4.3:f=125,equalizer=f=220:t=q:w=1.3:g=1.7,treble=g=1.4:f=5800,lowpass=f=8700"
EQ_SCHOLAR = "highpass=f=84,equalizer=f=1850:t=q:w=1.3:g=1.7,equalizer=f=3600:t=q:w=1.4:g=1.0,lowpass=f=8100"

COMP_SOFT = "acompressor=threshold=-21dB:ratio=2.2:attack=16:release=190"
COMP_BAL = "acompressor=threshold=-20dB:ratio=2.5:attack=11:release=150"
COMP_FIRM = "acompressor=threshold=-19dB:ratio=3.0:attack=7:release=115"
COMP_URGENT = "acompressor=threshold=-18dB:ratio=3.3:attack=5:release=100"
COMP_TENSE = "acompressor=threshold=-23dB:ratio=3.6:attack=6:release=105"

AHMET = "tr-TR-AhmetNeural"
EMEL = "tr-TR-EmelNeural"
WILLIAM = "en-AU-WilliamMultilingualNeural"
BABEK = "az-AZ-BabekNeural"

# 150 YENİ OLAY — Karakter Bazlı Benzersiz Ses Kastı
# Tekrar eden karakterler aynı temel ses + formant ölçeğini korur (süreklilik).
CAST_PROFILES: Dict[str, VoiceProfile] = {
    # ══════════════════════════════════════════════════════════════
    # CHAPTER 1: ŞEHZADE MUSTAFA — 50 YENİ OLAY
    # ══════════════════════════════════════════════════════════════
    "ch1_m01_saruhan_berati": _vp(AHMET, "DIPLOMATIK_VAKAR", "Bilge Saruhan Kadısı İshak Efendi", "-5%", "-4Hz", "+0%", 0.916, EQ_CLERIC, COMP_SOFT, "palace_stone"),
    "ch1_m02_barbaros_daveti": _vp(AHMET, "ZAFER_COSKU", "Gür ve heybetli Barbaros Hayreddin", "+2%", "-6Hz", "+3%", 0.888, EQ_SEA, COMP_FIRM, "harbor_deck"),
    "ch1_m03_akdeniz_tersane": _vp(AHMET, "DIPLOMATIK_VAKAR", "Tecrübeli Tersane Kethüdası Sinan Reis", "+0%", "-2Hz", "+1%", 0.946, EQ_SEA, COMP_BAL, "harbor_deck"),
    "ch1_m04_irakeyn_menzili": _vp(AHMET, "DIPLOMATIK_VAKAR", "Titiz Anadolu Defterdarı İskender Ağa", "+1%", "+2Hz", "+0%", 1.028, EQ_SCHOLAR, COMP_BAL, "palace_salon"),
    "ch1_m05_ibrahim_pasa_idami": _vp(AHMET, "GIZLI_GERILIM", "Kısık sesli, sarsılmış Kapıağası Gazanfer Ağa", "-4%", "-2Hz", "-1%", 0.958, EQ_WHISPER, COMP_TENSE, "close_dry"),
    "ch1_m06_korfu_seferi": _vp(AHMET, "CEPHE_ACILIYET", "Kararlı Teke Sancakbeyi Ferhad Bey", "+5%", "-3Hz", "+2%", 0.930, EQ_COMMANDER, COMP_FIRM, "field_open"),
    "ch1_m07_manisa_vakif_has": _vp(AHMET, "SEFKAT_SICAKLIK", "Sıcak, kanaatkâr Mütevelli Hacı Bayram Efendi", "-6%", "-5Hz", "-1%", 0.904, EQ_CLERIC, COMP_SOFT, "palace_salon"),
    "ch1_m08_bogdan_preveze": _vp(AHMET, "ZAFER_COSKU", "Coşkulu Rumeli Sipahi Ağası Bali Bey", "+7%", "+2Hz", "+3%", 1.044, EQ_FIERCE, COMP_FIRM, "field_open"),
    "ch1_m09_hurrem_yukselisi": _vp(EMEL, "GIZLI_GERILIM", "Tecrübeli, temkinli Eski Saray Kethüda Hatun", "-5%", "-3Hz", "+0%", 0.962, EQ_FEMALE_MATRON, COMP_SOFT, "palace_salon"),
    "ch1_m10_korsan_gaza": _vp(AHMET, "CEPHE_ACILIYET", "Atik İzmir Liman Reisi Piri Çavuş", "+6%", "+1Hz", "+2%", 0.988, EQ_SEA, COMP_FIRM, "harbor_deck"),
    "ch1_m11_buda_hazirligi": _vp(AHMET, "GIZLI_GERILIM", "Nefes nefese Ulakbaşı Mehmed Çavuş", "+7%", "+5Hz", "+1%", 1.066, EQ_COURIER, COMP_URGENT, "close_dry"),
    "ch1_m13_yesilirmak_divani": _vp(AHMET, "SEFKAT_SICAKLIK", "Vakur Amasya Müftüsü Şemseddin Efendi", "-5%", "-4Hz", "+0%", 0.912, EQ_CLERIC, COMP_SOFT, "palace_hall"),
    "ch1_m14_trabzon_ticaret": _vp(AHMET, "DIPLOMATIK_VAKAR", "Zarif Trabzon Gümrük Emini Hüseyin Çelebi", "+2%", "+4Hz", "+0%", 1.050, EQ_SCHOLAR, COMP_BAL, "harbor_deck"),
    "ch1_m17_kizilirmak_eskiya": _vp(AHMET, "OTORITE_BASKI", "Sert Bozok Subaşısı Kara Turgut", "+4%", "-5Hz", "+2%", 0.896, EQ_FIERCE, COMP_FIRM, "tent_canvas"),
    "ch1_m18_sehzade_mehmed": _vp(AHMET, "AGIR_HUZUN", "Kederli, ağırbaşlı Hekimbaşı Musa Efendi", "-8%", "-5Hz", "-1%", 0.920, EQ_ELDER, COMP_SOFT, "palace_salon"),
    "ch1_m19_canik_tahrir": _vp(AHMET, "DIPLOMATIK_VAKAR", "Düzenli Tahrir Emini Kasım Bey", "+0%", "+3Hz", "+0%", 1.036, EQ_SCHOLAR, COMP_BAL, "tent_canvas"),
    "ch1_m21_erzurum_serhad": _vp(BABEK, "CEPHE_ACILIYET", "Doğu serhadlısı Erzurum Beylerbeyi İskender Paşa", "+4%", "-2Hz", "+2%", 0.948, EQ_COMMANDER, COMP_FIRM, "field_open"),
    "ch1_m23_van_kalesi_haber": _vp(BABEK, "CEPHE_ACILIYET", "Sert Van Dizdarı Behram Ağa", "+6%", "+1Hz", "+2%", 0.992, EQ_FIERCE, COMP_URGENT, "field_open"),
    "ch1_m24_mahidevran_nasihat": _vp(EMEL, "SEFKAT_SICAKLIK", "Sadık, şefkatli cariye Dilşad Hatun", "-4%", "+2Hz", "+0%", 1.028, EQ_FEMALE_LOYAL, COMP_SOFT, "close_dry"),
    "ch1_m25_elkas_mirza_soku": _vp(AHMET, "CEPHE_ACILIYET", "Resmi ve aceleci Divan Çavuşbaşısı Süleyman Ağa", "+5%", "-1Hz", "+2%", 0.968, EQ_COMMANDER, COMP_FIRM, "palace_hall"),
    "ch1_m27_suriye_kis_ikmal": _vp(AHMET, "DIPLOMATIK_VAKAR", "Çalışkan Halep Menzil Emini Davud Çelebi", "+2%", "+2Hz", "+0%", 1.022, EQ_WARM, COMP_BAL, "tent_canvas"),
    "ch1_m28_konya_nakil_fermani": _vp(AHMET, "AGIR_HUZUN", "Üzgün, sadık Müsahip Haydar Bey", "-4%", "+1Hz", "+0%", 0.998, EQ_WARM, COMP_SOFT, "palace_salon"),
    "ch1_m29_lala_cafer_vedasi": _vp(AHMET, "AGIR_HUZUN", "Yaşlı, vedalaşan Lala Cafer Paşa", "-9%", "-6Hz", "-1%", 0.890, EQ_ELDER, COMP_SOFT, "palace_stone"),
    "ch1_m31_bosnali_ahmed_gelisi": _vp(AHMET, "OTORITE_BASKI", "Tok, tecrübeli yeni lala Bosnalı Ahmed Paşa", "-2%", "-4Hz", "+1%", 0.924, EQ_COMMANDER, COMP_BAL, "palace_salon"),
    "ch1_m32_karaman_bakiyesi": _vp(AHMET, "GIZLI_GERILIM", "Temkinli Karaman Sancakbeyi Ali Bey", "+1%", "-1Hz", "+0%", 0.964, EQ_DIPLOMAT, COMP_BAL, "tent_canvas"),
    "ch1_m33_mevlana_dergahi": _vp(AHMET, "SEFKAT_SICAKLIK", "Huzurlu, derunî Konya Mevlevi Şeyhi", "-8%", "-4Hz", "-1%", 0.908, EQ_CLERIC, COMP_SOFT, "palace_hall"),
    "ch1_m34_toros_isyan_kivilcimi": _vp(AHMET, "OTORITE_BASKI", "Yanık sesli, mert Silifke Yörük Başı Karacaoğlu", "+3%", "-3Hz", "+2%", 0.938, EQ_SEA, COMP_FIRM, "field_open"),
    "ch1_m35_istanbul_jurnalleri": _vp(AHMET, "GIZLI_GERILIM", "Soğuk, hesapçı Haseki Çavuşu İlyas Ağa", "+1%", "+0Hz", "+0%", 1.008, EQ_WHISPER, COMP_TENSE, "close_dry"),
    "ch1_m36_lonca_ve_esnaf": _vp(AHMET, "SEFKAT_SICAKLIK", "Olgun, tok Ahi Babası Şerafeddin Usta", "-4%", "-3Hz", "+0%", 0.934, EQ_WARM, COMP_BAL, "palace_salon"),
    "ch1_m38_suriye_kervani": _vp(BABEK, "DIPLOMATIK_VAKAR", "Gezgin Şam Kervanbaşı Yakub Ağa", "-2%", "+0Hz", "+0%", 0.978, EQ_WARM, COMP_BAL, "tent_canvas"),
    "ch1_m39_selim_bayezid_rekabeti": _vp(AHMET, "DIPLOMATIK_VAKAR", "Analitik Kütahya Müderrisi Feyzullah Efendi", "-3%", "+2Hz", "+0%", 1.032, EQ_SCHOLAR, COMP_SOFT, "palace_salon"),
    "ch1_m40_kapikulu_konya_ugultusu": _vp(AHMET, "ZAFER_COSKU", "Gür, sadakat dolu Silahdar Bölükbaşısı Mustafa Ağa", "+5%", "-3Hz", "+3%", 0.918, EQ_FIERCE, COMP_FIRM, "field_open"),
    "ch1_m41_erzurum_bozgun_haberi": _vp(AHMET, "CEPHE_ACILIYET", "Yıpranmış, telaşlı Erzurum Kalesi Topçubaşısı", "+8%", "-2Hz", "+3%", 0.942, EQ_FIERCE, COMP_URGENT, "field_open"),
    "ch1_m43_rustem_anadolu_seferi": _vp(AHMET, "GIZLI_GERILIM", "Sert, kaygılı Yeniçeri Sekbanbaşısı", "+2%", "-5Hz", "+1%", 0.900, EQ_COMMANDER, COMP_FIRM, "tent_canvas"),
    "ch1_m45_konya_kadi_sahitligi": _vp(AHMET, "DIPLOMATIK_VAKAR", "Ağırbaşlı Konya Kadısı Mevlana Muhyiddin", "-6%", "-5Hz", "+0%", 0.906, EQ_CLERIC, COMP_SOFT, "palace_stone"),
    "ch1_m46_payitaht_saray_fisiltisi": _vp(AHMET, "GIZLI_GERILIM", "Tedirgin Defterdar Emini Feridun Çelebi", "+3%", "+4Hz", "-1%", 1.058, EQ_WHISPER, COMP_TENSE, "close_dry"),
    "ch1_m47_bayezid_gizli_mektubu": _vp(AHMET, "GIZLI_GERILIM", "Kısık, içten Ankara Tımarlısı Hasan Bey", "-2%", "+2Hz", "-1%", 1.016, EQ_WARM, COMP_TENSE, "close_dry"),
    "ch1_m49_sancak_beyleri_istisare": _vp(AHMET, "DIPLOMATIK_VAKAR", "Dengeli Aksaray Sancakbeyi Yusuf Bey", "-1%", "-1Hz", "+0%", 0.972, EQ_DIPLOMAT, COMP_BAL, "tent_canvas"),
    "ch1_m50_levent_donanma_ulagi": _vp(AHMET, "ZAFER_COSKU", "Atılgan Alanya Kadırga Kaptanı Kemal Reis", "+5%", "+1Hz", "+2%", 0.996, EQ_SEA, COMP_FIRM, "harbor_deck"),
    "ch1_m51_islahat_taslagi": _vp(AHMET, "DIPLOMATIK_VAKAR", "Genç, idealist Nişancı Kâtibi Abdullah Çelebi", "+2%", "+5Hz", "+0%", 1.064, EQ_SCHOLAR, COMP_BAL, "palace_salon"),
    "ch1_m53_rustem_donusu_ferman": _vp(AHMET, "OTORITE_BASKI", "Soğuk, resmî Kapıcıbaşı Sinan Ağa", "+1%", "-3Hz", "+1%", 0.926, EQ_COMMANDER, COMP_FIRM, "palace_stone"),
    "ch1_m55_gece_cadir_yemini": _vp(AHMET, "GIZLI_GERILIM", "Alçak sesli, kararlı Solakbaşı Hızır Ağa", "-1%", "-2Hz", "+1%", 0.952, EQ_WHISPER, COMP_FIRM, "tent_canvas"),
    "ch1_m56_boluculer_casus_avi": _vp(AHMET, "CEPHE_ACILIYET", "Keskin Teftiş Çavuşu İbrahim Bey", "+6%", "+1Hz", "+2%", 0.986, EQ_COMMANDER, COMP_URGENT, "tent_canvas"),
    "ch1_m57_eregli_su_basi": _vp(AHMET, "DIPLOMATIK_VAKAR", "Yorgun, dikkatli Menzilbaşı Derviş Ağa", "-3%", "-2Hz", "+0%", 0.944, EQ_WARM, COMP_BAL, "akoyuk_dawn"),
    "ch1_m58_bosnali_ahmed_son_soz": _vp(AHMET, "AGIR_HUZUN", "Kederli son uyarıyla Bosnalı Ahmed Paşa", "-6%", "-4Hz", "+0%", 0.924, EQ_COMMANDER, COMP_SOFT, "tent_canvas"),
    "ch1_m59_ulema_ve_ocak_tartismasi": _vp(AHMET, "OTORITE_BASKI", "Vakur Kazasker Vekili Abdülkerim Efendi", "-3%", "-3Hz", "+1%", 0.936, EQ_CLERIC, COMP_BAL, "tent_canvas"),
    "ch1_m62_halep_ve_cihangir": _vp(AHMET, "AGIR_HUZUN", "Ağır hüzünlü Halep Kadısı Hüsameddin Efendi", "-9%", "-6Hz", "-1%", 0.894, EQ_ELDER, COMP_SOFT, "palace_stone"),
    "ch1_m63_bursa_ve_anadolu": _vp(AHMET, "AGIR_HUZUN", "Hüzünlü, bilge Bursa Muradiye Türbedarı", "-8%", "-5Hz", "-1%", 0.902, EQ_CLERIC, COMP_SOFT, "palace_hall"),
    "ch1_m64_amasya_barisi_1555": _vp(BABEK, "DIPLOMATIK_VAKAR", "Zarif, İran/Kafkas tınılı Safevî Elçisi Ferruhzad Bey", "-2%", "+1Hz", "+0%", 0.996, EQ_DIPLOMAT, COMP_BAL, "treaty_room"),
    "ch1_m65_tarihin_terazisi": _vp(AHMET, "TARIHI_ANLATICI", "Görkemli Vakayiname Kâtibi Celalzade", "-7%", "-6Hz", "+0%", 0.888, EQ_NARRATOR, COMP_SOFT, "akoyuk_dawn"),

    # ══════════════════════════════════════════════════════════════
    # CHAPTER 2: II. ABDÜLHAMİD — 50 YENİ OLAY
    # ══════════════════════════════════════════════════════════════
    "ch2_01a_eyup_culus": _vp(AHMET, "DIPLOMATIK_VAKAR", "Heybetli, dualı Şeyhülislam Hasan Hayrullah Efendi", "-6%", "-5Hz", "+1%", 0.898, EQ_CLERIC, COMP_SOFT, "palace_hall"),
    "ch2_01b_tersane_hazirlik": _vp(AHMET, "DIPLOMATIK_VAKAR", "Yorgun Hariciye Nazırı Safvet Paşa (mevcut tınıyla uyumlu)", "-6%", "-6Hz", "-1%", 0.892, EQ_ELDER, COMP_SOFT, "yildiz_wood"),
    "ch2_01c_ciragan_nobeti": _vp(AHMET, "OTORITE_BASKI", "Sert, disiplinli Serasker Redif Paşa", "+2%", "-4Hz", "+2%", 0.916, EQ_COMMANDER, COMP_FIRM, "yildiz_wood"),
    "ch2_01d_tersane_reddi": _vp(AHMET, "OTORITE_BASKI", "Kararlı Bahriye Nazırı Rauf Paşa", "+1%", "-3Hz", "+1%", 0.934, EQ_SEA, COMP_BAL, "yildiz_wood"),
    "ch2_01e_midhat_surgunu": _vp(AHMET, "GIZLI_GERILIM", "Hesapçı Başkâtip Küçük Mehmed Said Paşa", "-1%", "+1Hz", "+0%", 1.008, EQ_DIPLOMAT, COMP_TENSE, "close_dry"),
    "ch2_01f_karadag_baskisi": _vp(AHMET, "DIPLOMATIK_VAKAR", "Ölçülü Sadrazam İbrahim Edhem Paşa", "-3%", "-2Hz", "+0%", 0.946, EQ_DIPLOMAT, COMP_BAL, "yildiz_wood"),
    "ch2_01g_meclis_acilisi": _vp(AHMET, "DIPLOMATIK_VAKAR", "Tok, otoriter Meclis Reisi Ahmed Vefik Paşa", "-2%", "-5Hz", "+1%", 0.904, EQ_COMMANDER, COMP_BAL, "palace_hall"),
    "ch2_01h_londra_protokolu": _vp(WILLIAM, "DIPLOMATIK_VAKAR", "Avrupa diplomatı Londra Sefiri Kostaki Musurus Paşa", "-2%", "-1Hz", "+0%", 0.985, EQ_DIPLOMAT, COMP_BAL, "treaty_room"),
    "ch2_01i_yildiza_tasinma": _vp(AHMET, "GIZLI_GERILIM", "Sadık, kaygılı Yaver-i Ekrem Namık Paşa", "-3%", "-4Hz", "+0%", 0.912, EQ_ELDER, COMP_SOFT, "yildiz_night"),
    "ch2_01j_rusya_savas_ilani": _vp(AHMET, "CEPHE_ACILIYET", "Acil, gür Serasker Redif Paşa (93 Harbi)", "+7%", "-4Hz", "+3%", 0.916, EQ_COMMANDER, COMP_URGENT, "telegraph_room"),
    "ch2_01k_kafkas_ilk_hat": _vp(AHMET, "CEPHE_ACILIYET", "Vakur cephe komutanı Gazi Ahmed Muhtar Paşa", "+4%", "-3Hz", "+2%", 0.928, EQ_COMMANDER, COMP_FIRM, "field_open"),
    "ch2_02b_sipka_gecidi": _vp(AHMET, "CEPHE_ACILIYET", "Ateşli, kararlı Süleyman Hüsnü Paşa", "+6%", "-1Hz", "+3%", 0.958, EQ_FIERCE, COMP_URGENT, "field_open"),
    "ch2_02c_erzurum_aziziye": _vp(AHMET, "ZAFER_COSKU", "Duygulu, coşkulu Erzurum Valisi İsmail Hakkı Paşa", "+5%", "+0Hz", "+2%", 0.976, EQ_WARM, COMP_FIRM, "field_open"),
    "ch2_02d_plevne_yarma": _vp(AHMET, "AGIR_HUZUN", "Ağır, kederli Erkân-ı Harbiye Reisi Mahmud Paşa", "-7%", "-4Hz", "-1%", 0.920, EQ_ELDER, COMP_SOFT, "telegraph_room"),
    "ch2_02e_yesilkoy_esigi": _vp(AHMET, "AGIR_HUZUN", "Tükenmiş Edirne Valisi Cemil Paşa", "-6%", "+0Hz", "-1%", 0.986, EQ_WARM, COMP_SOFT, "telegraph_room"),
    "ch2_02f_meclis_tatili": _vp(AHMET, "OTORITE_BASKI", "Keskin, kesin Sadrazam Ahmed Vefik Paşa", "+0%", "-5Hz", "+1%", 0.904, EQ_COMMANDER, COMP_FIRM, "yildiz_wood"),
    "ch2_02g_ayastefanos": _vp(WILLIAM, "AGIR_HUZUN", "Yorgun diplomat Hariciye Müsteşarı Aleksandr Karatodori Paşa", "-5%", "-3Hz", "+0%", 0.945, EQ_DIPLOMAT, COMP_SOFT, "treaty_room"),
    "ch2_02h_ciragan_vakasi": _vp(AHMET, "CEPHE_ACILIYET", "Sert Zaptiye Nazırı Hafız Mehmed Paşa", "+6%", "-2Hz", "+2%", 0.940, EQ_FIERCE, COMP_URGENT, "yildiz_night"),
    "ch2_03b_berlin_kongresi": _vp(WILLIAM, "DIPLOMATIK_VAKAR", "Başmurahhas Aleksandr Karatodori Paşa (Berlin)", "-3%", "-3Hz", "+0%", 0.945, EQ_DIPLOMAT, COMP_BAL, "treaty_room"),
    "ch2_03c_muhacir_iskani": _vp(AHMET, "SEFKAT_SICAKLIK", "Şefkatli Muhacirin Komisyonu Reisi Yusuf Ziya Paşa", "-4%", "+1Hz", "+0%", 1.012, EQ_WARM, COMP_SOFT, "yildiz_wood"),
    "ch2_03d_kaime_krizi": _vp(AHMET, "DIPLOMATIK_VAKAR", "Ağırbaşlı Sadrazam Tunuslu Hayreddin Paşa", "-3%", "-3Hz", "+0%", 0.930, EQ_DIPLOMAT, COMP_BAL, "yildiz_wood"),
    "ch2_03e_tunus_isgali": _vp(AHMET, "GIZLI_GERILIM", "Kaygılı Trablusgarp Valisi Ahmed Rasim Paşa", "+1%", "+2Hz", "+0%", 1.024, EQ_SCHOLAR, COMP_BAL, "telegraph_room"),
    "ch2_04c_goltz_heyeti": _vp(AHMET, "DIPLOMATIK_VAKAR", "Modernist Tophane Müşiri Mustafa Zeki Paşa", "+2%", "+0Hz", "+1%", 0.980, EQ_COMMANDER, COMP_BAL, "hq_timber"),
    "ch2_04d_taif_olayi": _vp(AHMET, "GIZLI_GERILIM", "Alçak, ağır Hicaz Valisi Osman Nuri Paşa", "-4%", "-2Hz", "-1%", 0.948, EQ_WHISPER, COMP_TENSE, "telegraph_room"),
    "ch2_04e_dogu_rumeli": _vp(AHMET, "CEPHE_ACILIYET", "Gergin Başkâtip Ahmed Süreyya Paşa", "+4%", "+2Hz", "+1%", 1.032, EQ_DIPLOMAT, COMP_FIRM, "yildiz_wood"),
    "ch2_04f_misir_komiseri": _vp(AHMET, "DIPLOMATIK_VAKAR", "Temkinli, olgun Sadrazam Kâmil Paşa", "-4%", "-4Hz", "+0%", 0.908, EQ_ELDER, COMP_SOFT, "yildiz_wood"),
    "ch2_04g_yildiz_arsivi": _vp(AHMET, "GIZLI_GERILIM", "Kısık, titiz Mâbeyn İkinci Kâtibi Ragıb Bey", "+0%", "+4Hz", "-1%", 1.052, EQ_SCHOLAR, COMP_TENSE, "close_dry"),
    "ch2_05c_selanik_hatti": _vp(AHMET, "ZAFER_COSKU", "Umutlu Nafıa Nazırı Mahmud Celaleddin Paşa", "+3%", "+2Hz", "+1%", 1.018, EQ_WARM, COMP_BAL, "yildiz_wood"),
    "ch2_05d_sureyya_vedasi": _vp(AHMET, "AGIR_HUZUN", "Vakarlı Şeyhülislam Cemaleddin Efendi", "-7%", "-5Hz", "-1%", 0.900, EQ_CLERIC, COMP_SOFT, "yildiz_night"),
    "ch2_05e_dogu_bunalimi": _vp(AHMET, "OTORITE_BASKI", "Ağır, kararlı Sadrazam Halil Rıfat Paşa", "-2%", "-4Hz", "+1%", 0.914, EQ_ELDER, COMP_BAL, "yildiz_wood"),
    "ch2_05f_darulaceze_acilisi": _vp(AHMET, "SEFKAT_SICAKLIK", "Başkâtip Tahsin Paşa (mevcut tınıyla uyumlu)", "-5%", "-2Hz", "+0%", 0.952, EQ_WARM, COMP_SOFT, "yildiz_wood"),
    "ch2_05g_osmanli_bankasi": _vp(AHMET, "CEPHE_ACILIYET", "Keskin Zaptiye Nazırı Nazım Paşa", "+7%", "-1Hz", "+2%", 0.962, EQ_FIERCE, COMP_URGENT, "telegraph_room"),
    "ch2_06a_girit_krizi": _vp(AHMET, "CEPHE_ACILIYET", "Sert Girit Kumandanı Şakir Paşa", "+6%", "-3Hz", "+2%", 0.922, EQ_COMMANDER, COMP_FIRM, "harbor_deck"),
    "ch2_06c_teselya_barisi": _vp(AHMET, "DIPLOMATIK_VAKAR", "Sakin Hariciye Nazırı Ahmed Tevfik Paşa", "-3%", "+0Hz", "+0%", 0.992, EQ_DIPLOMAT, COMP_SOFT, "treaty_room"),
    "ch2_06e_osman_pasa_son_sohbet": _vp(AHMET, "AGIR_HUZUN", "Plevne kahramanı yaşlı Müşir Gazi Osman Paşa", "-7%", "-6Hz", "+0%", 0.888, EQ_ELDER, COMP_SOFT, "yildiz_night"),
    "ch2_06f_gazi_osman_vefati": _vp(AHMET, "AGIR_HUZUN", "Kederli Serasker Mehmed Rıza Paşa", "-8%", "-4Hz", "-1%", 0.918, EQ_ELDER, COMP_SOFT, "yildiz_night"),
    "ch2_06g_bagdat_imtiyaz": _vp(AHMET, "DIPLOMATIK_VAKAR", "Müteşebbis Ticaret ve Nafıa Nazırı Zihni Paşa", "+1%", "+3Hz", "+0%", 1.036, EQ_SCHOLAR, COMP_BAL, "yildiz_wood"),
    "ch2_06h_ilinden_isyani": _vp(AHMET, "CEPHE_ACILIYET", "Telaşlı Manastır Mutasarrıfı Ali Rıza Paşa", "+7%", "+3Hz", "+2%", 1.044, EQ_COURIER, COMP_URGENT, "telegraph_room"),
    "ch2_06i_murzsteg_reform": _vp(AHMET, "DIPLOMATIK_VAKAR", "Zeki, dengeli Rumeli Müfettişi Hüseyin Hilmi Paşa", "-1%", "+1Hz", "+0%", 1.004, EQ_DIPLOMAT, COMP_BAL, "treaty_room"),
    "ch2_06j_yemen_isyani": _vp(AHMET, "CEPHE_ACILIYET", "Yorgun, sert Yemen Kumandanı Ahmed Feyzi Paşa", "+4%", "-5Hz", "+2%", 0.896, EQ_COMMANDER, COMP_FIRM, "field_open"),
    "ch2_06k_suikast_sorusturma": _vp(AHMET, "GIZLI_GERILIM", "Kuru, hukukçu Adliye Nazırı Abdurrahman Nureddin Paşa", "-2%", "-1Hz", "+0%", 0.966, EQ_SCHOLAR, COMP_BAL, "yildiz_wood"),
    "ch2_06l_akabe_krizi": _vp(AHMET, "OTORITE_BASKI", "Kaygılı ama vakur Sadrazam Avlonyalı Ferid Paşa", "+0%", "-2Hz", "+1%", 0.950, EQ_DIPLOMAT, COMP_BAL, "yildiz_wood"),
    "ch2_06m_erzurum_vergi": _vp(AHMET, "CEPHE_ACILIYET", "Gergin Erzurum Defterdarı Cemal Bey", "+6%", "+4Hz", "+1%", 1.056, EQ_COURIER, COMP_FIRM, "telegraph_room"),
    "ch2_06n_selanik_ittihat": _vp(AHMET, "GIZLI_GERILIM", "Kararlı 3. Ordu Erkânı Miralay Sadık Bey", "+2%", "-2Hz", "+1%", 0.954, EQ_WHISPER, COMP_TENSE, "close_dry"),
    "ch2_11b_niyazi_enver_dag": _vp(AHMET, "CEPHE_ACILIYET", "Acil Manastır Kumandanı Osman Hidayet Paşa", "+8%", "+1Hz", "+2%", 0.996, EQ_COMMANDER, COMP_URGENT, "telegraph_room"),
    "ch2_11c_semsi_pasa_suikasti": _vp(AHMET, "CEPHE_ACILIYET", "Şoke olmuş, genç Müşir Şemsi Paşa Yaveri", "+9%", "+5Hz", "+2%", 1.072, EQ_YOUNG, COMP_URGENT, "telegraph_room"),
    "ch2_11d_medine_ve_rumeli": _vp(AHMET, "GIZLI_GERILIM", "Ağır, ciddî Müşir İbrahim Paşa", "-1%", "-3Hz", "+1%", 0.932, EQ_COMMANDER, COMP_FIRM, "yildiz_wood"),
    "ch2_12b_bosna_bulgar": _vp(AHMET, "AGIR_HUZUN", "Yorgun Sadrazam Kâmil Paşa (1908)", "-5%", "-4Hz", "+0%", 0.908, EQ_ELDER, COMP_SOFT, "yildiz_wood"),
    "ch2_12c_meclis_acilisi_1908": _vp(AHMET, "DIPLOMATIK_VAKAR", "Hitabetli Mebusan Reisi Ahmed Rıza Bey", "+1%", "+2Hz", "+1%", 1.028, EQ_DIPLOMAT, COMP_BAL, "palace_hall"),
    "ch2_12d_otuzbir_mart_esigi": _vp(AHMET, "TARIHI_ANLATICI", "Kederli tanık Mâbeyn Başkâtibi Ali Cevad Bey", "-6%", "-4Hz", "+0%", 0.902, EQ_NARRATOR, COMP_SOFT, "yildiz_night"),

    # ══════════════════════════════════════════════════════════════
    # CHAPTER 4: KAZIM KARABEKİR — 50 YENİ OLAY
    # ══════════════════════════════════════════════════════════════
    "ch4_e01_erzincan_1918": _vp(AHMET, "ZAFER_COSKU", "Atılgan Öncü Süvari Binbaşısı Nazım Bey", "+6%", "+2Hz", "+2%", 1.022, EQ_FIERCE, COMP_FIRM, "field_open"),
    "ch4_e02_erzurum_1918": _vp(AHMET, "ZAFER_COSKU", "Yiğit Yarbay Veysel Bey", "+5%", "-2Hz", "+2%", 0.946, EQ_COMMANDER, COMP_FIRM, "field_open"),
    "ch4_e03_sarikamis_1918": _vp(AHMET, "SEFKAT_SICAKLIK", "Duygulanan Topçu Yüzbaşı Hulusi Bey", "-2%", "+1Hz", "+1%", 0.996, EQ_WARM, COMP_BAL, "field_open"),
    "ch4_e04_kars_1918": _vp(AHMET, "ZAFER_COSKU", "Gür 3. Kafkas Tümeni Komutanı Albay Rüştü Bey", "+4%", "-3Hz", "+2%", 0.922, EQ_COMMANDER, COMP_FIRM, "field_open"),
    "ch4_e05_gumru_1918": _vp(AHMET, "DIPLOMATIK_VAKAR", "Analitik Kurmay Binbaşı Muhittin Bey", "+1%", "+2Hz", "+0%", 1.018, EQ_SCHOLAR, COMP_BAL, "hq_timber"),
    "ch4_e06_mondros_mutarekesi": _vp(AHMET, "AGIR_HUZUN", "Üzgün, genç Şifre Zabiti Kemal Efendi", "-4%", "+4Hz", "-1%", 1.058, EQ_COURIER, COMP_SOFT, "telegraph_room"),
    "ch4_e07_cenubi_garbi_kafkas": _vp(BABEK, "OTORITE_BASKI", "Karslı önder Cihangiroğlu İbrahim Bey", "+2%", "-2Hz", "+2%", 0.962, EQ_COMMANDER, COMP_FIRM, "hq_timber"),
    "ch4_e08_tekirdag_istanbul": _vp(AHMET, "DIPLOMATIK_VAKAR", "Temkinli Harbiye Nezareti Müsteşarı", "-3%", "-3Hz", "+0%", 0.930, EQ_DIPLOMAT, COMP_BAL, "palace_salon"),
    "ch4_e09_sisli_gorusmesi": _vp(AHMET, "GIZLI_GERILIM", "Kararlı, sakin Miralay İsmet Bey", "-1%", "+1Hz", "+0%", 0.994, EQ_DIPLOMAT, COMP_BAL, "close_dry"),
    "ch4_e10_trabzon_yolculugu": _vp(AHMET, "SEFKAT_SICAKLIK", "Yiğit Trabzonlu Barutçuzade Faik Bey", "+2%", "-1Hz", "+1%", 0.972, EQ_WARM, COMP_BAL, "harbor_deck"),
    "ch4_e12_izmir_ve_depo": _vp(AHMET, "CEPHE_ACILIYET", "Öfkeli, kararlı Tortum Depo Müdürü Binbaşı Hakkı Bey", "+5%", "-3Hz", "+2%", 0.928, EQ_COMMANDER, COMP_FIRM, "hq_timber"),
    "ch4_e13_amasya_tamimi": _vp(AHMET, "CEPHE_ACILIYET", "Heyecanlı Amasya Ulağı Arif Çavuş", "+7%", "+5Hz", "+2%", 1.064, EQ_COURIER, COMP_URGENT, "hq_timber"),
    "ch4_e14_ilica_karsilama": _vp(AHMET, "DIPLOMATIK_VAKAR", "Vakur Erzurum Vali Vekili Münir Bey", "-1%", "-1Hz", "+1%", 0.964, EQ_DIPLOMAT, COMP_BAL, "field_open"),
    "ch4_e16_kongre_hazirlik": _vp(AHMET, "DIPLOMATIK_VAKAR", "Aydın, pratik Cevat Dursunoğlu", "+2%", "+3Hz", "+0%", 1.036, EQ_SCHOLAR, COMP_BAL, "classroom_warm"),
    "ch4_e18_manda_tartismasi": _vp(AHMET, "OTORITE_BASKI", "Tok, inançlı Sürmeneli Hacı İlyas Efendi", "-2%", "-5Hz", "+2%", 0.902, EQ_CLERIC, COMP_FIRM, "classroom_warm"),
    "ch4_e19_kars_sura_sonrasi": _vp(AHMET, "CEPHE_ACILIYET", "Keskin Oltu Sınır Zabiti Yüzbaşı İhsan Bey", "+6%", "+1Hz", "+2%", 0.990, EQ_COMMANDER, COMP_FIRM, "field_open"),
    "ch4_e22_amasya_gorusmeleri": _vp(AHMET, "DIPLOMATIK_VAKAR", "Genç, net Heyet-i Temsiliye Kâtibi Hayati Bey", "+3%", "+4Hz", "+0%", 1.052, EQ_SCHOLAR, COMP_BAL, "telegraph_room"),
    "ch4_e23_muzik_tiyatro": _vp(AHMET, "SEFKAT_SICAKLIK", "Aydınlık, neşeli Müzik Muallimi Teğmen Şükrü Bey", "+1%", "+3Hz", "+0%", 1.040, EQ_WARM, COMP_SOFT, "classroom_warm"),
    "ch4_e24_tifus_salgini": _vp(AHMET, "AGIR_HUZUN", "Yorgun, şefkatli Dr. İbrahim Tali Bey", "-5%", "-2Hz", "+0%", 0.952, EQ_WARM, COMP_SOFT, "hq_timber"),
    "ch4_e25_iase_odun_krizi": _vp(AHMET, "AGIR_HUZUN", "Kaygılı, yaşlı İaşe Nazırı Muavini Hacı Dursun Ağa", "-4%", "-5Hz", "+0%", 0.906, EQ_ELDER, COMP_BAL, "hq_timber"),
    "ch4_e27_misak_i_milli": _vp(AHMET, "ZAFER_COSKU", "Coşkulu, gür Erzurum Mebusu Hüseyin Avni Bey", "+4%", "-1Hz", "+2%", 0.958, EQ_FIERCE, COMP_FIRM, "classroom_warm"),
    "ch4_e28_istanbul_isgali": _vp(AHMET, "CEPHE_ACILIYET", "Sarsılmış, hızlı Şifre Zabiti Haydar Efendi", "+9%", "+5Hz", "+2%", 1.070, EQ_COURIER, COMP_URGENT, "telegraph_room"),
    "ch4_e29_tbmm_acilisi": _vp(AHMET, "ZAFER_COSKU", "Müjdeli Ankara Özel Kuryesi Rıfat Bey", "+7%", "+3Hz", "+2%", 1.044, EQ_YOUNG, COMP_FIRM, "hq_timber"),
    "ch4_e30_harput_ayrilik_kriz": _vp(AHMET, "SEFKAT_SICAKLIK", "Bilge, yatıştırıcı Erzurum Müftüsü Solakzade Sadık Efendi", "-7%", "-5Hz", "+0%", 0.896, EQ_CLERIC, COMP_SOFT, "classroom_warm"),
    "ch4_e31_dogu_yetki_tartisma": _vp(AHMET, "DIPLOMATIK_VAKAR", "Kibar ama kararlı Yaver Muzaffer Bey", "+2%", "+4Hz", "+0%", 1.048, EQ_DIPLOMAT, COMP_BAL, "hq_timber"),
    "ch4_e33_oltu_sura": _vp(BABEK, "DIPLOMATIK_VAKAR", "Kafkas/Oltu önderi Yusuf Ziya Bey", "-1%", "+0Hz", "+1%", 0.986, EQ_COMMANDER, COMP_BAL, "hq_timber"),
    "ch4_e34_penek_catismasi": _vp(AHMET, "CEPHE_ACILIYET", "Sıcak çatışmadan Teğmen Salih Bey", "+8%", "+2Hz", "+3%", 1.026, EQ_FIERCE, COMP_URGENT, "field_open"),
    "ch4_e35_moskova_ilk_heyet": _vp(AHMET, "DIPLOMATIK_VAKAR", "Diplomatik Yusuf Kemal Bey", "+0%", "+0Hz", "+0%", 0.982, EQ_DIPLOMAT, COMP_BAL, "treaty_room"),
    "ch4_e36_nahcivan_altin_hatti": _vp(BABEK, "ZAFER_COSKU", "Doğu hattı Halil Paşa'nın Ulak Subayı", "+4%", "+2Hz", "+2%", 1.018, EQ_FIERCE, COMP_FIRM, "field_open"),
    "ch4_e38_rustu_halit_hazirlik": _vp(AHMET, "OTORITE_BASKI", "Atılgan, sert Albay (Deli) Halit Bey", "+6%", "-4Hz", "+3%", 0.908, EQ_FIERCE, COMP_FIRM, "hq_timber"),
    "ch4_e39_sihhiye_ve_carik": _vp(AHMET, "AGIR_HUZUN", "Pratik ama dertli Binbaşı Fuat Bey", "-2%", "-1Hz", "+0%", 0.968, EQ_WARM, COMP_BAL, "tent_canvas"),
    "ch4_e40_tbmm_taarruz_emri": _vp(AHMET, "ZAFER_COSKU", "Titrek sevinçli Ankara Şifre Memuru Şevket Efendi", "+6%", "+4Hz", "+2%", 1.056, EQ_COURIER, COMP_FIRM, "telegraph_room"),
    "ch4_e41_sarikamis_gece": _vp(AHMET, "GIZLI_GERILIM", "Gergin, ayazda Yarbay Osman Nuri Bey", "+2%", "-3Hz", "+1%", 0.934, EQ_COMMANDER, COMP_FIRM, "field_open"),
    "ch4_e43_selim_merdenik": _vp(AHMET, "CEPHE_ACILIYET", "Çevik Yüzbaşı Şakir Bey", "+6%", "+2Hz", "+2%", 1.014, EQ_COMMANDER, COMP_URGENT, "field_open"),
    "ch4_e44_kagizman_tuzluca": _vp(BABEK, "ZAFER_COSKU", "Gür Aşiret Süvari Reisi Halit Ağa", "+3%", "-3Hz", "+2%", 0.942, EQ_FIERCE, COMP_FIRM, "field_open"),
    "ch4_e45_kars_yaklasma": _vp(AHMET, "GIZLI_GERILIM", "Dikkatli İstihkâm Yüzbaşısı Nurettin Bey", "+1%", "+0Hz", "+1%", 0.978, EQ_COMMANDER, COMP_BAL, "field_open"),
    "ch4_e46_esir_ve_sivil_disiplin": _vp(AHMET, "DIPLOMATIK_VAKAR", "İlkeli Süvari Binbaşısı Emin Bey", "+0%", "-2Hz", "+1%", 0.948, EQ_COMMANDER, COMP_BAL, "hq_timber"),
    "ch4_e48_kars_ganimet_sayim": _vp(AHMET, "ZAFER_COSKU", "Memnun Sayım Reisi Yarbay Remzi Bey", "+2%", "+1Hz", "+1%", 1.006, EQ_SCHOLAR, COMP_BAL, "hq_timber"),
    "ch4_e49_arpacay_gumru_yuruyus": _vp(AHMET, "ZAFER_COSKU", "Kararlı Öncü Alay Komutanı Yarbay Kazım Bey", "+5%", "-2Hz", "+2%", 0.938, EQ_COMMANDER, COMP_FIRM, "field_open"),
    "ch4_e51_hatisyan_masasi": _vp(WILLIAM, "DIPLOMATIK_VAKAR", "Diplomatik Ermeni Heyeti Tercümanı Agop Efendi", "-2%", "+1Hz", "+0%", 1.015, EQ_DIPLOMAT, COMP_BAL, "treaty_room"),
    "ch4_e52_sivas_ankara_onayi": _vp(AHMET, "CEPHE_ACILIYET", "Hızlı TBMM Hariciye Kâtibi Celal Bey", "+6%", "+3Hz", "+1%", 1.042, EQ_SCHOLAR, COMP_URGENT, "telegraph_room"),
    "ch4_e54_gumru_sonrasi_kis": _vp(AHMET, "AGIR_HUZUN", "Merhametli Tabip Yüzbaşı Asım Bey", "-5%", "-1Hz", "+0%", 0.974, EQ_WARM, COMP_SOFT, "hq_timber"),
    "ch4_e55_birinci_inonu_trabzon": _vp(AHMET, "ZAFER_COSKU", "Canlı Trabzon İskele Kumandanı Yüzbaşı İzzet Bey", "+6%", "+1Hz", "+2%", 0.992, EQ_SEA, COMP_FIRM, "harbor_deck"),
    "ch4_e56_ardahan_artvin_batum": _vp(AHMET, "OTORITE_BASKI", "Ateşli Deli Halit Bey (aynı ikonik tını)", "+6%", "-4Hz", "+3%", 0.908, EQ_FIERCE, COMP_FIRM, "field_open"),
    "ch4_e58_ikinci_inonu_ve_kafkas": _vp(BABEK, "ZAFER_COSKU", "Kafkasya Ataşesi Teğmen Cemal Bey", "+3%", "+3Hz", "+1%", 1.032, EQ_DIPLOMAT, COMP_BAL, "treaty_room"),
    "ch4_e60_sakarya_yankisi": _vp(AHMET, "ZAFER_COSKU", "Gözleri parlayan Batı Cephesi Ulağı Çavuş Bekir", "+7%", "+4Hz", "+3%", 1.054, EQ_YOUNG, COMP_FIRM, "hq_timber"),
    "ch4_e62_varlik_ve_demiryolu": _vp(AHMET, "SEFKAT_SICAKLIK", "Aydın, emekçi Erzurum Matbaa Ustası Sabri Efendi", "-2%", "-3Hz", "+0%", 0.936, EQ_WARM, COMP_SOFT, "classroom_warm"),
    "ch4_e63_buyuk_taarruz_izmir": _vp(AHMET, "ZAFER_COSKU", "Coşkudan taşan İzmir Telgrafçısı Necati Efendi", "+8%", "+5Hz", "+3%", 1.068, EQ_YOUNG, COMP_FIRM, "telegraph_room"),
    "ch4_e64_cocuklar_ve_terhis": _vp(AHMET, "SEFKAT_SICAKLIK", "Genç, umutlu Mezun Öğrenci Mustafa", "+1%", "+7Hz", "+0%", 1.084, EQ_YOUNG, COMP_SOFT, "classroom_warm"),
    "ch4_e65_cumhuriyet_safagi_final": _vp(AHMET, "TARIHI_ANLATICI", "Görkemli Cumhuriyet şafağı anlatıcısı", "-6%", "-5Hz", "+1%", 0.892, EQ_NARRATOR, COMP_SOFT, "akoyuk_dawn"),
}


def preprocess_turkish(text: str, profile: VoiceProfile) -> str:
    """Türkçe tarihî metni sinirsel TTS için doğal okunuşa hazırlar."""
    t = text.strip()

    replacements = [
        (r"\b6 Ekim 1553\.", "Altı Ekim bin beş yüz elli üç."),
        (r"\b23 Temmuz 1908\.", "Yirmi üç Temmuz bin dokuz yüz sekiz."),
        (r"\b13 Ekim 1921\.", "On üç Ekim bin dokuz yüz yirmi bir."),
        (r"\b15 Mart\b", "On beş Mart"),
        (r"\b31 Mart\b", "Otuz Bir Mart"),
        (r"\b26 Ağustos'ta\b", "Yirmi altı Ağustos'ta"),
        (r"\b26 Ağustos\b", "Yirmi altı Ağustos"),
        (r"\b9 Eylül'de\b", "Dokuz Eylül'de"),
        (r"\b9 Eylül\b", "Dokuz Eylül"),
        (r"\bYıl 1554\.", "Yıl bin beş yüz elli dört."),
        (r"\byıl 1556\.", "yıl bin beş yüz elli altı."),
        (r"\bEkim 1923\.", "Ekim bin dokuz yüz yirmi üç."),
        (r"\b1918'in\b", "Bin dokuz yüz on sekizin"),
        (r"\b113\.\s+madde\b", "yüz on üçüncü madde"),
        (r"\b32 yıldır\b", "otuz iki yıldır"),
        (r"\bTBMM'nin\b", "Türkiye Büyük Millet Meclisi'nin"),
        (r"\bTBMM'ye\b", "Türkiye Büyük Millet Meclisi'ne"),
        (r"\bTBMM'de\b", "Türkiye Büyük Millet Meclisi'nde"),
        (r"\bTBMM\b", "Türkiye Büyük Millet Meclisi"),
        (r"\bIV\.\s+", "Dördüncü "),
        (r"\bIII\.\s+", "Üçüncü "),
        (r"\bII\.\s+", "İkinci "),
        (r"\bI\.\s+", "Birinci "),
        (r"\b15\.\s+Kolordu", "On Beşinci Kolordu"),
        (r"\b14\.\s+Kolordu", "On Dördüncü Kolordu"),
        (r"\b12\.\s+Tümen", "On İkinci Tümen"),
        (r"\b9\.\s+Kafkas", "Dokuzuncu Kafkas"),
        (r"\b4\.\s+Ordu", "Dördüncü Ordu"),
        (r"\b3\.\s+Kafkas", "Üçüncü Kafkas"),
        (r"\b3\.\s+Ordu", "Üçüncü Ordu"),
        (r"\b1\.\s+", "Birinci "),
    ]
    for pattern, repl in replacements:
        t = re.sub(pattern, repl, t)

    # İç tek tırnakları (alıntı) yumuşat; kesme işaretlerini koru
    t = re.sub(r"(^|[\s:(])'([^']+)'", r"\1\2", t)
    t = t.replace(";", "; ")
    t = re.sub(r"\s+", " ", t).strip()

    # az-AZ-BabekNeural şapkalı ünlüleri sadeleştirildiğinde daha doğal Türkçe okur
    if profile.voice.startswith("az-AZ"):
        t = (
            t.replace("î", "i").replace("Î", "İ")
             .replace("â", "a").replace("Â", "A")
             .replace("û", "u").replace("Û", "U")
        )

    if profile.emotion == "AGIR_HUZUN":
        t = t.replace(": ", "... ")
    elif profile.emotion == "GIZLI_GERILIM":
        t = t.replace("; ", "... ")

    return t


def probe_sample_rate(path: Path) -> int:
    r = subprocess.run(
        [
            str(FFPROBE), "-v", "error",
            "-select_streams", "a:0",
            "-show_entries", "stream=sample_rate",
            "-of", "default=noprint_wrappers=1:nokey=1",
            str(path),
        ],
        capture_output=True, text=True, check=True,
    )
    return int(r.stdout.strip())


def build_dsp_chain(input_sr: int, profile: VoiceProfile) -> str:
    scale = profile.scale
    parts: List[str] = []
    if abs(scale - 1.0) > 1e-4:
        atempo = 1.0 / scale
        parts.append(f"asetrate={input_sr}*{scale:.4f}")
        parts.append("aresample=44100")
        parts.append(f"atempo={atempo:.4f}")
    else:
        parts.append("aresample=44100")
    if profile.eq:
        parts.append(profile.eq)
    if profile.comp:
        parts.append(profile.comp)
    ac = ACOUSTICS.get(profile.acoustics)
    if ac:
        parts.append(ac)
    return ",".join(parts)


def master_mp3(raw_mp3: Path, out_mp3: Path, profile: VoiceProfile) -> None:
    out_mp3.parent.mkdir(parents=True, exist_ok=True)
    input_sr = probe_sample_rate(raw_mp3)
    dsp = build_dsp_chain(input_sr, profile)

    # 1. Geçiş: EBU R128 ölçümü
    measure_cmd = [
        str(FFMPEG), "-y", "-hide_banner",
        "-i", str(raw_mp3),
        "-af", f"{dsp},loudnorm=I=-16:TP=-1.5:LRA=9:print_format=json",
        "-f", "null", "-",
    ]
    r1 = subprocess.run(measure_cmd, capture_output=True, text=True, check=True)
    m = re.search(r"\{\s*\"input_i\".*?\}", r1.stderr, re.DOTALL)

    if m:
        stats = json.loads(m.group(0))
        ln = (
            f"loudnorm=I=-16:TP=-1.5:LRA=9:"
            f"measured_I={stats['input_i']}:"
            f"measured_TP={stats['input_tp']}:"
            f"measured_LRA={stats['input_lra']}:"
            f"measured_thresh={stats['input_thresh']}:"
            f"offset={stats['target_offset']}:"
            f"linear=true"
        )
    else:
        ln = "loudnorm=I=-16:TP=-1.5:LRA=9"

    # 2. Geçiş: CBR 64k 44100 Hz mono ID3-free MP3 (Java MP3SPI / JLayer %100 uyumlu)
    encode_cmd = [
        str(FFMPEG), "-y", "-hide_banner", "-loglevel", "error",
        "-i", str(raw_mp3),
        "-af", f"{dsp},{ln}",
        "-ar", "44100",
        "-ac", "1",
        "-c:a", "libmp3lame",
        "-b:a", "64k",
        "-write_xing", "0",
        "-id3v2_version", "0",
        "-map_metadata", "-1",
        str(out_mp3),
    ]
    subprocess.run(encode_cmd, check=True)


async def synth_raw(text: str, profile: VoiceProfile, raw_mp3: Path, retries: int = 5) -> None:
    last_err: Optional[Exception] = None
    for attempt in range(1, retries + 1):
        try:
            comm = edge_tts.Communicate(
                text=text,
                voice=profile.voice,
                rate=profile.rate,
                pitch=profile.pitch,
                volume=profile.volume,
            )
            await asyncio.wait_for(comm.save(str(raw_mp3)), timeout=60)
            if raw_mp3.exists() and raw_mp3.stat().st_size > 1000:
                return
            raise RuntimeError("Boş veya çok küçük ham ses dosyası üretildi.")
        except Exception as exc:
            last_err = exc
            if attempt < retries:
                backoff = min(2.0 * (1.8 ** (attempt - 1)), 15.0)
                await asyncio.sleep(backoff)
    raise RuntimeError(f"TTS başarısız ({profile.voice}): {last_err}")


async def process_event(
    tts_sem: asyncio.Semaphore,
    ff_sem: asyncio.Semaphore,
    tmp_dir: Path,
    ch_id: str,
    event: dict,
    skip_existing: bool,
    dry_run: bool,
) -> Tuple[str, str, str]:
    ev_id = event["id"]
    rel_audio = event["audio"]
    existing_mp3 = EXISTING_RES_ROOT / rel_audio
    if existing_mp3.exists() and existing_mp3.stat().st_size > 4000:
        return (ev_id, "EXST", rel_audio)

    if ev_id not in CAST_PROFILES:
        raise KeyError(f"Kast profili eksik: {ev_id}")

    profile = CAST_PROFILES[ev_id]
    out_mp3 = STAGING_ROOT / rel_audio
    spoken = preprocess_turkish(event["text"], profile)

    if dry_run:
        return (ev_id, "DRY", f"{profile.voice} | {profile.emotion} | scale={profile.scale:.3f} | {spoken[:60]}...")
    if skip_existing and out_mp3.exists() and out_mp3.stat().st_size > 8000:
        return (ev_id, "SKIP", rel_audio)

    raw_mp3 = tmp_dir / f"{ev_id}_raw.mp3"
    async with tts_sem:
        await synth_raw(spoken, profile, raw_mp3)
    async with ff_sem:
        await asyncio.to_thread(master_mp3, raw_mp3, out_mp3, profile)
    try:
        raw_mp3.unlink(missing_ok=True)
    except OSError:
        pass
    size_kb = out_mp3.stat().st_size / 1024.0
    return (
        ev_id,
        "OK",
        f"{rel_audio} ({size_kb:.1f} KB) [{profile.voice} | {profile.emotion} | scale={profile.scale:.3f}]",
    )


async def main_async(args: argparse.Namespace) -> int:
    t0 = time.time()
    if not FFMPEG.exists() or not FFPROBE.exists():
        print(f"HATA: ffmpeg/ffprobe bulunamadı: {FFMPEG} / {FFPROBE}", file=sys.stderr)
        return 1

    only_set = {x.strip() for x in args.only.split(",") if x.strip()} if args.only else None
    tts_sem = asyncio.Semaphore(args.concurrency)
    ff_sem = asyncio.Semaphore(max(2, min(args.ff_concurrency, 6)))
    tasks = []

    with tempfile.TemporaryDirectory(prefix="vatan_65_voices_") as tmp:
        tmp_dir = Path(tmp)
        for ch_id, json_path in CHAPTER_FILES.items():
            data = json.loads(json_path.read_text(encoding="utf-8"))
            for ev in data["events"]:
                ev_id = ev["id"]
                if only_set and ev_id not in only_set:
                    continue
                rel_audio = ev.get("audio", "")
                if not rel_audio:
                    print(f"HATA: audio alanı boş: {ev_id}", file=sys.stderr)
                    return 2
                # Mevcut olmayan her olayın CAST_PROFILES içinde olması zorunlu
                if not (EXISTING_RES_ROOT / rel_audio).exists() and ev_id not in CAST_PROFILES:
                    print(f"HATA: Kast profili eksik: {ev_id}", file=sys.stderr)
                    return 2
                tasks.append(
                    process_event(tts_sem, ff_sem, tmp_dir, ch_id, ev, args.skip_existing, args.dry_run)
                )

        if not tasks:
            print("İşlenecek olay bulunamadı.")
            return 0

        results = []
        done = 0
        total = len(tasks)
        failures = []
        for coro in asyncio.as_completed(tasks):
            try:
                res = await coro
                results.append(res)
                done += 1
                ev_id, status, info = res
                if status == "OK" or status == "DRY" or done % 25 == 0 or done == total:
                    print(f"[{done:3d}/{total}] [{status:4s}] {ev_id:34s} -> {info}", flush=True)
            except Exception as exc:
                done += 1
                failures.append(str(exc))
                print(f"[{done:3d}/{total}] [FAIL] {exc}", file=sys.stderr, flush=True)

    counts: Dict[str, int] = {}
    for _, status, _ in results:
        counts[status] = counts.get(status, 0) + 1
    elapsed = time.time() - t0
    print(f"\nÖZET ({elapsed:.1f}s): {counts}, FAIL={len(failures)}")
    if failures:
        return 3
    return 0


def parse_args() -> argparse.Namespace:
    p = argparse.ArgumentParser(description="VATAN 65-olaylı sahneleme seslendirme üreticisi")
    p.add_argument("--only", help="Virgülle ayrılmış olay kimlikleri")
    p.add_argument("--skip-existing", action="store_true", help="Staging içinde mevcut MP3'leri atla")
    p.add_argument("--dry-run", action="store_true", help="Ses üretmeden planı yazdır")
    p.add_argument("--concurrency", type=int, default=5, help="Eşzamanlı TTS isteği (varsayılan: 5)")
    p.add_argument("--ff-concurrency", type=int, default=4, help="Eşzamanlı ffmpeg mastering işlemi (varsayılan: 4)")
    return p.parse_args()


if __name__ == "__main__":
    raise SystemExit(asyncio.run(main_async(parse_args())))
