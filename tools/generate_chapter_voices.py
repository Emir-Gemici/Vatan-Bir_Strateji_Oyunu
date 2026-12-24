#!/usr/bin/env python3
"""
VATAN — Chapter 1, 2, 4 Sinematik Seslendirme & Mastering Üreticisi.

Özellikler:
  - 45 olayın her biri için özgün karakter ses profili (4 doğrulanmış sinirsel ses:
    tr-TR-AhmetNeural, tr-TR-EmelNeural, en-AU-WilliamMultilingualNeural,
    az-AZ-BabekNeural + fiziksel ses yolu/formant ölçeklemesi asetrate+atempo +
    karakter EQ/kompresör + dönem akustiği erken yansımaları).
  - Duyguya özel prosodi (rate, pitch, volume, doğal duraklar).
  - Doğal Türkçe okunuş ön işleme (II. -> İkinci, 15. -> On Beşinci, TBMM -> ...,
    tarihî/askerî şapkalı ünlü normalizasyonu az-AZ için, tarih okunuşları).
  - İki geçişli EBU R128 loudness normalize (-16.0 LUFS, TP -1.5 dBTP).
  - Java MP3SPI / JLayer %100 uyumlu CBR 64k MP3, 44100 Hz, mono, ID3 etiketsiz
    (-write_xing 0 -id3v2_version 0).
  - Senaryo JSON dosyalarında YALNIZ "audio" alanını günceller; diğer tüm
    alanlara dokunmaz.

Kullanım:
  python tools/generate_chapter_voices.py
  python tools/generate_chapter_voices.py --only ch4_04_gurbuz_cocuklar,ch4_05_rawlinson_baski
  python tools/generate_chapter_voices.py --skip-existing
  python tools/generate_chapter_voices.py --dry-run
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
from dataclasses import dataclass
from pathlib import Path
from typing import Dict, List, Optional

import edge_tts

REPO_ROOT = Path(__file__).resolve().parent.parent
SCENARIO_DIR = REPO_ROOT / "src" / "main" / "resources" / "scenarios"
VOICE_ROOT = REPO_ROOT / "src" / "main" / "resources" / "voice"

FFMPEG = Path(os.environ.get("FFMPEG_PATH", r"C:\ffmpeg\bin\ffmpeg.exe"))
FFPROBE = Path(os.environ.get("FFPROBE_PATH", r"C:\ffmpeg\bin\ffprobe.exe"))

CHAPTER_FILES = {
    "ch1": SCENARIO_DIR / "chapter1_mustafa.json",
    "ch2": SCENARIO_DIR / "chapter2_abdulhamid.json",
    "ch4": SCENARIO_DIR / "chapter4_karabekir.json",
}

# Dönem ve mekân erken yansımaları (abartılı yankı olmadan ince akustik derinlik)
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


# 45 benzersiz karakter kast ve mastering profili
CAST_PROFILES: Dict[str, VoiceProfile] = {
    # ══════════════════════════════════════════════════════════════
    # CHAPTER 1: ŞEHZADE MUSTAFA (1541–1553)
    # ══════════════════════════════════════════════════════════════
    "ch1_01_amasya_nakil": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="AGIR_HUZUN",
        archetype="Yaşlı, tok göğüslü, şefkatli ve vakur Lala",
        rate="-8%", pitch="-6Hz", volume="+0%", scale=0.895,
        eq="highpass=f=65,bass=g=4.0:f=135,equalizer=f=900:t=q:w=1.5:g=-1.5,lowpass=f=7300",
        comp="acompressor=threshold=-20dB:ratio=2.4:attack=15:release=180",
        acoustics="palace_stone",
    ),
    "ch1_02_yeniceri_mektup": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="GIZLI_GERILIM",
        archetype="Yakın mikrofon, kısık ve gergin Ocak Çorbacısı",
        rate="+2%", pitch="-1Hz", volume="-1%", scale=0.965,
        eq="highpass=f=90,equalizer=f=240:t=q:w=1.4:g=1.5,equalizer=f=2400:t=q:w=1.2:g=2.2,lowpass=f=6800",
        comp="acompressor=threshold=-24dB:ratio=3.6:attack=6:release=110",
        acoustics="close_dry",
    ),
    "ch1_02b_estergon_seferi": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="ZAFER_COSKU",
        archetype="Genç, parlak ve coşkulu Rumeli Çavuşu",
        rate="+8%", pitch="+6Hz", volume="+3%", scale=1.075,
        eq="highpass=f=100,equalizer=f=3200:t=q:w=1.2:g=2.6,treble=g=1.8:f=5200",
        comp="acompressor=threshold=-19dB:ratio=2.8:attack=7:release=120",
        acoustics="palace_stone",
    ),
    "ch1_03_rustem_pasa": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="GIZLI_GERILIM",
        archetype="Temkinli, soğukkanlı, orta-pes Kethüda Bey",
        rate="-3%", pitch="-3Hz", volume="+0%", scale=0.928,
        eq="highpass=f=75,equalizer=f=180:t=q:w=1.3:g=2.5,equalizer=f=1500:t=q:w=1.4:g=1.2,lowpass=f=7600",
        comp="acompressor=threshold=-21dB:ratio=2.8:attack=10:release=140",
        acoustics="palace_salon",
    ),
    "ch1_04_amasya_kitlik": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="SEFKAT_SICAKLIK",
        archetype="Bilge, yumuşak ve adaletli yaşlı Amasya Kadısı",
        rate="-6%", pitch="-5Hz", volume="-1%", scale=0.910,
        eq="highpass=f=70,bass=g=3.2:f=150,equalizer=f=600:t=q:w=1.6:g=1.0,equalizer=f=3400:t=q:w=1.4:g=-1.2,lowpass=f=7100",
        comp="acompressor=threshold=-20dB:ratio=2.2:attack=18:release=200",
        acoustics="palace_salon",
    ),
    "ch1_04b_sivas_karsilama": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="DIPLOMATIK_VAKAR",
        archetype="Ölçülü, titiz, net diksiyonlu Ordugâh Defterdarı",
        rate="+1%", pitch="+2Hz", volume="+0%", scale=1.032,
        eq="highpass=f=95,equalizer=f=1800:t=q:w=1.3:g=1.8,equalizer=f=3600:t=q:w=1.4:g=1.2,lowpass=f=8200",
        comp="acompressor=threshold=-20dB:ratio=2.4:attack=10:release=130",
        acoustics="tent_canvas",
    ),
    "ch1_05_venedik_balyosu": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="DIPLOMATIK_VAKAR",
        archetype="Kültürlü, kadifemsi, nazik tenor Baş Tercüman",
        rate="-1%", pitch="+4Hz", volume="+0%", scale=1.052,
        eq="highpass=f=90,equalizer=f=320:t=q:w=1.5:g=1.2,equalizer=f=2600:t=q:w=1.2:g=1.6,treble=g=1.2:f=6000",
        comp="acompressor=threshold=-21dB:ratio=2.3:attack=12:release=150",
        acoustics="palace_salon",
    ),
    "ch1_06_sahte_muhur": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="GIZLI_GERILIM",
        archetype="Nefesi kesilen, tedirgin, genç Sır Kâtibi",
        rate="+6%", pitch="+5Hz", volume="+1%", scale=1.068,
        eq="highpass=f=110,bass=g=-2.0:f=120,equalizer=f=2600:t=q:w=1.1:g=2.8,lowpass=f=7900",
        comp="acompressor=threshold=-23dB:ratio=3.5:attack=5:release=95",
        acoustics="close_dry",
    ),
    "ch1_07_akdeniz_donanma": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="ZAFER_COSKU",
        archetype="Gür, güneş yanığı, yiğit Levent Reisi",
        rate="+4%", pitch="-4Hz", volume="+3%", scale=0.902,
        eq="highpass=f=70,bass=g=3.6:f=155,equalizer=f=1450:t=q:w=1.2:g=2.2,equalizer=f=3100:t=q:w=1.3:g=1.5",
        comp="acompressor=threshold=-18dB:ratio=3.1:attack=7:release=120",
        acoustics="harbor_deck",
    ),
    "ch1_07b_vakiflar_denge": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="DIPLOMATIK_VAKAR",
        archetype="Sakin, aydınlık ve dengeli Hassa Mimarı",
        rate="-4%", pitch="+1Hz", volume="+0%", scale=0.990,
        eq="highpass=f=80,equalizer=f=260:t=q:w=1.5:g=1.8,equalizer=f=2200:t=q:w=1.4:g=1.0,treble=g=1.0:f=5600",
        comp="acompressor=threshold=-20dB:ratio=2.2:attack=16:release=170",
        acoustics="palace_hall",
    ),
    "ch1_08_taslicali_yahya": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="AGIR_HUZUN",
        archetype="Şairane, kadife tonlu Taşlıcalı Yahya Bey",
        rate="-7%", pitch="-2Hz", volume="-1%", scale=0.948,
        eq="highpass=f=68,bass=g=3.0:f=145,equalizer=f=3600:t=q:w=1.4:g=-1.3,treble=g=1.4:f=6200,lowpass=f=8400",
        comp="acompressor=threshold=-21dB:ratio=2.1:attack=18:release=210",
        acoustics="palace_salon",
    ),
    "ch1_09_cihangir_uyari": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="AGIR_HUZUN",
        archetype="Kederli, hüzünlü ve sadık genç ulak",
        rate="-6%", pitch="+3Hz", volume="-1%", scale=1.058,
        eq="highpass=f=95,equalizer=f=380:t=q:w=1.5:g=1.2,equalizer=f=2900:t=q:w=1.4:g=-0.8,lowpass=f=7600",
        comp="acompressor=threshold=-22dB:ratio=2.3:attack=15:release=180",
        acoustics="close_dry",
    ),
    "ch1_10_nahcivan_yol_ayrimi": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="CEPHE_ACILIYET",
        archetype="Sert, keskin, heybetli Kapıkulu Sipahi Ağası",
        rate="+6%", pitch="-3Hz", volume="+3%", scale=0.918,
        eq="highpass=f=72,bass=g=3.2:f=150,equalizer=f=2900:t=q:w=1.1:g=2.8,treble=g=1.2:f=5000",
        comp="acompressor=threshold=-18dB:ratio=3.2:attack=6:release=110",
        acoustics="field_open",
    ),
    "ch1_11_eregli_istisare": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="GIZLI_GERILIM",
        archetype="İçten, kaygılı, sırdaş Baş Nedim",
        rate="-5%", pitch="+1Hz", volume="-1%", scale=1.018,
        eq="highpass=f=88,equalizer=f=210:t=q:w=1.4:g=1.6,equalizer=f=2300:t=q:w=1.3:g=1.4,lowpass=f=7200",
        comp="acompressor=threshold=-23dB:ratio=2.9:attack=10:release=140",
        acoustics="tent_canvas",
    ),
    "ch1_12_akoyuk_final": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="TARIHI_ANLATICI",
        archetype="Derin, trajik, vakur 1553 vakanüvis anlatıcısı",
        rate="-7%", pitch="-6Hz", volume="+0%", scale=0.892,
        eq="highpass=f=58,bass=g=4.4:f=125,equalizer=f=220:t=q:w=1.3:g=1.8,treble=g=1.4:f=5800,lowpass=f=8600",
        comp="acompressor=threshold=-20dB:ratio=2.4:attack=16:release=210",
        acoustics="akoyuk_dawn",
    ),

    # ══════════════════════════════════════════════════════════════
    # CHAPTER 2: II. ABDÜLHAMİD (1876–1908)
    # ══════════════════════════════════════════════════════════════
    "ch2_01_culus_kanun": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="DIPLOMATIK_VAKAR",
        archetype="Kararlı, reformcu devlet adamı Sadrazam Midhat Paşa",
        rate="+1%", pitch="-3Hz", volume="+1%", scale=0.922,
        eq="highpass=f=72,bass=g=3.2:f=145,equalizer=f=2100:t=q:w=1.3:g=1.8,lowpass=f=8000",
        comp="acompressor=threshold=-20dB:ratio=2.6:attack=10:release=140",
        acoustics="yildiz_wood",
    ),
    "ch2_02_93_harbi": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="CEPHE_ACILIYET",
        archetype="Acil, gür, cephe komutanı Serasker Paşa",
        rate="+8%", pitch="-4Hz", volume="+3%", scale=0.900,
        eq="highpass=f=70,bass=g=3.5:f=140,equalizer=f=2800:t=q:w=1.1:g=3.0,treble=g=1.0:f=5200",
        comp="acompressor=threshold=-18dB:ratio=3.4:attack=5:release=100",
        acoustics="telegraph_room",
    ),
    "ch2_03_berlin_kibris": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="AGIR_HUZUN",
        archetype="Yorgun, ağırbaşlı, yaşlı Hariciye Nazırı Safvet Paşa",
        rate="-7%", pitch="-6Hz", volume="-1%", scale=0.892,
        eq="highpass=f=65,bass=g=3.8:f=138,equalizer=f=950:t=q:w=1.5:g=-1.2,lowpass=f=7100",
        comp="acompressor=threshold=-21dB:ratio=2.3:attack=16:release=190",
        acoustics="yildiz_wood",
    ),
    "ch2_04_duyun_umumiye": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="GIZLI_GERILIM",
        archetype="Kuru, gergin, hesapçı Maliye Nazırı",
        rate="-3%", pitch="+1Hz", volume="+0%", scale=1.012,
        eq="highpass=f=92,bass=g=-1.5:f=120,equalizer=f=1900:t=q:w=1.3:g=2.0,lowpass=f=7600",
        comp="acompressor=threshold=-22dB:ratio=2.9:attack=8:release=130",
        acoustics="yildiz_wood",
    ),
    "ch2_04b_misir_krizi": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="CEPHE_ACILIYET",
        archetype="Telaşlı, parlak, hızlı İskenderiye Şehbenderi",
        rate="+7%", pitch="+5Hz", volume="+2%", scale=1.068,
        eq="highpass=f=105,equalizer=f=2700:t=q:w=1.2:g=2.4,treble=g=1.6:f=5400",
        comp="acompressor=threshold=-19dB:ratio=3.0:attack=6:release=110",
        acoustics="telegraph_room",
    ),
    "ch2_05_maarif_telgraf": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="ZAFER_COSKU",
        archetype="Umutlu, sıcak, vizyoner Maarif Nazırı",
        rate="+2%", pitch="+1Hz", volume="+1%", scale=0.985,
        eq="highpass=f=78,equalizer=f=280:t=q:w=1.4:g=1.6,equalizer=f=2500:t=q:w=1.3:g=1.5,treble=g=1.4:f=5800",
        comp="acompressor=threshold=-20dB:ratio=2.4:attack=12:release=150",
        acoustics="yildiz_wood",
    ),
    "ch2_05b_ertugrul_darulaceze": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="AGIR_HUZUN",
        archetype="Kederli, vakarlı, merhametli Bahriye Nazırı",
        rate="-8%", pitch="-5Hz", volume="-1%", scale=0.912,
        eq="highpass=f=66,bass=g=3.6:f=142,equalizer=f=3200:t=q:w=1.4:g=-1.4,lowpass=f=7000",
        comp="acompressor=threshold=-21dB:ratio=2.2:attack=18:release=210",
        acoustics="yildiz_night",
    ),
    "ch2_06b_hamidiye_alaylari": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="OTORITE_BASKI",
        archetype="Sert, kaya gibi, Kafkas sınırındaki 4. Ordu Komutanı",
        rate="+3%", pitch="-5Hz", volume="+2%", scale=0.896,
        eq="highpass=f=68,bass=g=3.8:f=148,equalizer=f=1500:t=q:w=1.3:g=2.2,equalizer=f=2900:t=q:w=1.2:g=1.8",
        comp="acompressor=threshold=-18dB:ratio=3.1:attack=7:release=115",
        acoustics="hq_timber",
    ),
    "ch2_08_domeke_zaferi": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="ZAFER_COSKU",
        archetype="Gururlu, muzaffer, enerjik Müşir Edhem Paşa",
        rate="+7%", pitch="-1Hz", volume="+3%", scale=0.942,
        eq="highpass=f=74,bass=g=2.6:f=160,equalizer=f=2700:t=q:w=1.1:g=2.6,treble=g=1.6:f=5400",
        comp="acompressor=threshold=-18dB:ratio=2.9:attack=6:release=115",
        acoustics="field_open",
    ),
    "ch2_06_bagdat_demiryolu": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="DIPLOMATIK_VAKAR",
        archetype="Zarif, genç, diplomatik Yıldız Mabeyn Kâtibi",
        rate="+2%", pitch="+4Hz", volume="+0%", scale=1.048,
        eq="highpass=f=94,equalizer=f=2400:t=q:w=1.3:g=1.7,treble=g=1.5:f=5800",
        comp="acompressor=threshold=-20dB:ratio=2.4:attack=10:release=140",
        acoustics="yildiz_wood",
    ),
    "ch2_09_hicaz_demiryolu": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="ZAFER_COSKU",
        archetype="Heyecanlı, azimli, parlak Hicaz Hattı Başmühendisi",
        rate="+4%", pitch="+3Hz", volume="+2%", scale=1.024,
        eq="highpass=f=88,equalizer=f=320:t=q:w=1.4:g=1.2,equalizer=f=2800:t=q:w=1.2:g=2.2,treble=g=1.4:f=5600",
        comp="acompressor=threshold=-19dB:ratio=2.7:attack=8:release=130",
        acoustics="hq_timber",
    ),
    "ch2_07_filistin_herzl": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="DIPLOMATIK_VAKAR",
        archetype="Ağırbaşlı, sükûnetli, vakur Başkâtip Tahsin Paşa",
        rate="-5%", pitch="-2Hz", volume="+0%", scale=0.952,
        eq="highpass=f=72,bass=g=2.8:f=150,equalizer=f=1800:t=q:w=1.5:g=1.2,lowpass=f=7800",
        comp="acompressor=threshold=-21dB:ratio=2.3:attack=14:release=170",
        acoustics="yildiz_wood",
    ),
    "ch2_10_yildiz_suikasti_selanik": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="GIZLI_GERILIM",
        archetype="Kuru, soğuk, yakın mikrofon Hafiye Başı",
        rate="+1%", pitch="-2Hz", volume="-1%", scale=0.962,
        eq="highpass=f=95,bass=g=-2.2:f=110,equalizer=f=2500:t=q:w=1.1:g=2.6,lowpass=f=6700",
        comp="acompressor=threshold=-24dB:ratio=3.8:attack=5:release=100",
        acoustics="close_dry",
    ),
    "ch2_11_reval_gorusmesi": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="CEPHE_ACILIYET",
        archetype="Tiz, hızlı, nefes nefese Hariciye Müsteşarı",
        rate="+8%", pitch="+6Hz", volume="+2%", scale=1.078,
        eq="highpass=f=108,equalizer=f=2900:t=q:w=1.2:g=2.6,treble=g=1.5:f=5400",
        comp="acompressor=threshold=-19dB:ratio=3.2:attack=5:release=95",
        acoustics="telegraph_room",
    ),
    "ch2_12_yildiz_gecesi": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="TARIHI_ANLATICI",
        archetype="Derin, düşünceli, gece nöbeti tarih anlatıcısı",
        rate="-7%", pitch="-6Hz", volume="+0%", scale=0.892,
        eq="highpass=f=58,bass=g=4.2:f=128,equalizer=f=240:t=q:w=1.3:g=1.6,treble=g=1.2:f=5600,lowpass=f=8400",
        comp="acompressor=threshold=-20dB:ratio=2.4:attack=16:release=210",
        acoustics="yildiz_night",
    ),

    # ══════════════════════════════════════════════════════════════
    # CHAPTER 4: KAZIM KARABEKİR (1919–1921)
    # ══════════════════════════════════════════════════════════════
    "ch4_01_kolordu_dagitma": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="CEPHE_ACILIYET",
        archetype="Çelik iradeli, tok, disiplinli Kurmay Albay",
        rate="+4%", pitch="-3Hz", volume="+2%", scale=0.922,
        eq="highpass=f=72,bass=g=3.0:f=150,equalizer=f=2600:t=q:w=1.2:g=2.4",
        comp="acompressor=threshold=-19dB:ratio=3.0:attack=7:release=115",
        acoustics="hq_timber",
    ),
    "ch4_02_emrinizdeyiz_pasam": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="GIZLI_GERILIM",
        archetype="Genç, heyecanlı, tarihî anı yaşayan Yaver Bey",
        rate="+6%", pitch="+6Hz", volume="+2%", scale=1.080,
        eq="highpass=f=102,equalizer=f=2800:t=q:w=1.2:g=2.5,treble=g=1.6:f=5200",
        comp="acompressor=threshold=-19dB:ratio=2.8:attack=6:release=110",
        acoustics="hq_timber",
    ),
    "ch4_03_erzurum_kongresi": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="DIPLOMATIK_VAKAR",
        archetype="Ağırbaşlı, vatanperver, sıcak Erzurum Delegesi",
        rate="-3%", pitch="-2Hz", volume="+1%", scale=0.942,
        eq="highpass=f=74,bass=g=2.8:f=155,equalizer=f=1600:t=q:w=1.4:g=1.4,lowpass=f=7900",
        comp="acompressor=threshold=-20dB:ratio=2.4:attack=12:release=160",
        acoustics="classroom_warm",
    ),
    "ch4_03b_sivas_destegi": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="CEPHE_ACILIYET",
        archetype="Süratli, keskin, genç Telgraf Başkâtibi",
        rate="+9%", pitch="+5Hz", volume="+2%", scale=1.062,
        eq="highpass=f=105,equalizer=f=3000:t=q:w=1.2:g=2.5,lowpass=f=8200",
        comp="acompressor=threshold=-19dB:ratio=3.2:attack=5:release=95",
        acoustics="telegraph_room",
    ),
    "ch4_04_gurbuz_cocuklar": VoiceProfile(
        voice="tr-TR-EmelNeural",
        emotion="SEFKAT_SICAKLIK",
        archetype="Sıcak, şefkatli, içten kadın Yetimhane Başöğretmeni",
        rate="-6%", pitch="+0Hz", volume="+0%", scale=1.000,
        eq="highpass=f=85,equalizer=f=280:t=q:w=1.4:g=1.8,equalizer=f=3600:t=q:w=1.5:g=-0.8,treble=g=1.2:f=6500",
        comp="acompressor=threshold=-21dB:ratio=2.1:attack=16:release=190",
        acoustics="classroom_warm",
    ),
    "ch4_05_rawlinson_baski": VoiceProfile(
        voice="en-AU-WilliamMultilingualNeural",
        emotion="OTORITE_BASKI",
        archetype="Hafif İngiliz aksanlı, soğuk ve otoriter Yarbay Alfred Rawlinson",
        rate="-2%", pitch="-2Hz", volume="+2%", scale=0.962,
        eq="highpass=f=82,bass=g=1.8:f=150,equalizer=f=2500:t=q:w=1.2:g=2.2,lowpass=f=8200",
        comp="acompressor=threshold=-19dB:ratio=2.9:attack=8:release=120",
        acoustics="hq_timber",
    ),
    "ch4_06_tbmm_dogu_cephesi": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="ZAFER_COSKU",
        archetype="Müjdeli, gür, canlı Meclis Özel Ulağı",
        rate="+6%", pitch="+4Hz", volume="+2%", scale=1.042,
        eq="highpass=f=92,equalizer=f=2900:t=q:w=1.2:g=2.2,treble=g=1.4:f=5400",
        comp="acompressor=threshold=-19dB:ratio=2.7:attack=7:release=120",
        acoustics="hq_timber",
    ),
    "ch4_07_sevr_tasnak": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="CEPHE_ACILIYET",
        archetype="Sert, cephe dumanı içindeki Sınır Karakol Komutanı",
        rate="+8%", pitch="-3Hz", volume="+3%", scale=0.912,
        eq="highpass=f=76,bass=g=2.8:f=155,equalizer=f=2800:t=q:w=1.1:g=2.8",
        comp="acompressor=threshold=-18dB:ratio=3.3:attack=5:release=100",
        acoustics="field_open",
    ),
    "ch4_08_sarikamis_harekati": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="AGIR_HUZUN",
        archetype="Kaya gibi, vakur ve duygulanan Tümen Komutanı",
        rate="-2%", pitch="-5Hz", volume="+1%", scale=0.896,
        eq="highpass=f=66,bass=g=3.6:f=138,equalizer=f=1800:t=q:w=1.4:g=1.2,lowpass=f=7600",
        comp="acompressor=threshold=-20dB:ratio=2.6:attack=12:release=160",
        acoustics="field_open",
    ),
    "ch4_09_kars_kalesi": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="ZAFER_COSKU",
        archetype="Coşkulu, genç, zafer müjdecisi Kale Öncü Yüzbaşısı",
        rate="+7%", pitch="+3Hz", volume="+3%", scale=1.012,
        eq="highpass=f=88,equalizer=f=2800:t=q:w=1.2:g=2.4,treble=g=1.6:f=5400",
        comp="acompressor=threshold=-18dB:ratio=2.8:attack=6:release=115",
        acoustics="field_open",
    ),
    "ch4_09b_igdir_nahcivan": VoiceProfile(
        voice="az-AZ-BabekNeural",
        emotion="ZAFER_COSKU",
        archetype="Doğu/Kafkas Türkî tınılı, yiğit Süvari Alay Komutanı",
        rate="+3%", pitch="-1Hz", volume="+2%", scale=0.980,
        eq="highpass=f=78,bass=g=2.4:f=150,equalizer=f=2400:t=q:w=1.3:g=1.8,treble=g=1.2:f=5600",
        comp="acompressor=threshold=-19dB:ratio=2.7:attack=8:release=125",
        acoustics="field_open",
    ),
    "ch4_10_gumru_yol_ayrimi": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="DIPLOMATIK_VAKAR",
        archetype="Dengeli, olgun, müzakereci Ateşkes Heyeti Başkanı",
        rate="-4%", pitch="-2Hz", volume="+0%", scale=0.955,
        eq="highpass=f=74,bass=g=2.6:f=150,equalizer=f=1900:t=q:w=1.4:g=1.2,lowpass=f=8000",
        comp="acompressor=threshold=-20dB:ratio=2.3:attack=13:release=160",
        acoustics="treaty_room",
    ),
    "ch4_11b_moskova_batum": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="DIPLOMATIK_VAKAR",
        archetype="Keskin, analitik, diplomatik Moskova Heyeti Kâtibi",
        rate="+2%", pitch="+3Hz", volume="+0%", scale=1.052,
        eq="highpass=f=96,equalizer=f=2300:t=q:w=1.3:g=1.8,lowpass=f=8200",
        comp="acompressor=threshold=-21dB:ratio=2.5:attack=10:release=135",
        acoustics="treaty_room",
    ),
    "ch4_11_batiya_sevkiyat": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="CEPHE_ACILIYET",
        archetype="Canlı, pratik, enerjik Trabzon Lojistik Subayı",
        rate="+7%", pitch="+0Hz", volume="+2%", scale=0.974,
        eq="highpass=f=82,bass=g=2.0:f=160,equalizer=f=2700:t=q:w=1.2:g=2.4",
        comp="acompressor=threshold=-19dB:ratio=3.0:attack=6:release=110",
        acoustics="harbor_deck",
    ),
    "ch4_12_kars_antlasmasi_final": VoiceProfile(
        voice="tr-TR-AhmetNeural",
        emotion="TARIHI_ANLATICI",
        archetype="Gururlu, görkemli, vakur 1921 İstiklal vakanüvisi",
        rate="-6%", pitch="-5Hz", volume="+1%", scale=0.896,
        eq="highpass=f=58,bass=g=4.0:f=128,equalizer=f=220:t=q:w=1.3:g=1.5,treble=g=1.5:f=5800,lowpass=f=8800",
        comp="acompressor=threshold=-20dB:ratio=2.4:attack=15:release=200",
        acoustics="treaty_room",
    ),
}


def preprocess_turkish(text: str, profile: VoiceProfile) -> str:
    """Türkçe tarihî metni sinirsel TTS için doğal okunuşa hazırlar."""
    t = text.strip()

    # Özel tarih ve sayı okunuşları
    replacements = [
        (r"\b6 Ekim 1553\.", "Altı Ekim bin beş yüz elli üç."),
        (r"\b23 Temmuz 1908\.", "Yirmi üç Temmuz bin dokuz yüz sekiz."),
        (r"\b13 Ekim 1921\.", "On üç Ekim bin dokuz yüz yirmi bir."),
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
        (r"\b4\.\s+Ordu", "Dördüncü Ordu"),
        (r"\b1\.\s+", "Birinci "),
    ]
    for pattern, repl in replacements:
        t = re.sub(pattern, repl, t)

    # İç tek tırnakları (alıntı başlangıcı/bitişi) yumuşat; kesme işaretlerini koru
    t = re.sub(r"(^|[\s:(])'([^']+)'", r"\1\2", t)
    t = t.replace(";", "; ")
    t = re.sub(r"\s+", " ", t).strip()

    # az-AZ-BabekNeural şapkalı ünlüleri kısa/yutarak okuyabildiği için sadeleştir
    if profile.voice.startswith("az-AZ"):
        t = (
            t.replace("î", "i")
            .replace("Î", "İ")
            .replace("â", "a")
            .replace("Â", "A")
            .replace("û", "u")
            .replace("Û", "U")
        )

    # Duyguya uygun dramatik es vurgusu (çok ölçülü, kesintili olmayacak şekilde)
    if profile.emotion == "AGIR_HUZUN":
        t = t.replace(": ", "... ")
    elif profile.emotion == "GIZLI_GERILIM":
        t = t.replace("; ", "... ")

    return t


def probe_sample_rate(path: Path) -> int:
    r = subprocess.run(
        [
            str(FFPROBE),
            "-v", "error",
            "-select_streams", "a:0",
            "-show_entries", "stream=sample_rate",
            "-of", "default=noprint_wrappers=1:nokey=1",
            str(path),
        ],
        capture_output=True,
        text=True,
        check=True,
    )
    return int(r.stdout.strip())


def build_dsp_chain(input_sr: int, profile: VoiceProfile) -> str:
    """Ses yolu/formant ölçeklemesi + EQ + kompresör + dönem akustiği."""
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
    """İki geçişli EBU R128 loudness (-16 LUFS, -1.5 dBTP), CBR 64k 44.1kHz mono, ID3'süz."""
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

    # 2. Geçiş: Mastering + Java MP3SPI / JLayer uyumlu CBR 64k MP3, ID3 etiketsiz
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


async def synth_raw(text: str, profile: VoiceProfile, raw_mp3: Path, retries: int = 3) -> None:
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
            await asyncio.wait_for(comm.save(str(raw_mp3)), timeout=45)
            if raw_mp3.exists() and raw_mp3.stat().st_size > 1000:
                return
            raise RuntimeError("Boş veya çok küçük ham ses dosyası üretildi.")
        except Exception as exc:
            last_err = exc
            if attempt < retries:
                await asyncio.sleep(1.5 * attempt)
    raise RuntimeError(f"TTS başarısız ({profile.voice}): {last_err}")


async def process_event(
    sem: asyncio.Semaphore,
    tmp_dir: Path,
    ch_id: str,
    event: dict,
    skip_existing: bool,
    dry_run: bool,
) -> tuple[str, str, str]:
    ev_id = event["id"]
    profile = CAST_PROFILES[ev_id]
    rel_audio = f"voice/{ch_id}/{ev_id}.mp3"
    out_mp3 = REPO_ROOT / "src" / "main" / "resources" / rel_audio
    spoken = preprocess_turkish(event["text"], profile)

    if dry_run:
        return (ev_id, "DRY", f"{profile.voice} | {profile.emotion} | {spoken[:65]}...")
    if skip_existing and out_mp3.exists() and out_mp3.stat().st_size > 4000:
        return (ev_id, "SKIP", rel_audio)

    async with sem:
        raw_mp3 = tmp_dir / f"{ev_id}_raw.mp3"
        await synth_raw(spoken, profile, raw_mp3)
        await asyncio.to_thread(master_mp3, raw_mp3, out_mp3, profile)
        size_kb = out_mp3.stat().st_size / 1024.0
        return (
            ev_id,
            "OK",
            f"{rel_audio} ({size_kb:.1f} KB) [{profile.voice} | {profile.emotion} | scale={profile.scale:.3f}]",
        )


def update_scenario_json(json_path: Path, ch_id: str) -> int:
    """Yalnız her olayın 'audio' alanını günceller; diğer tüm alanlar ve sıra korunur."""
    raw = json_path.read_text(encoding="utf-8")
    data = json.loads(raw)
    changed = 0
    new_events = []
    for ev in data["events"]:
        ev_id = ev["id"]
        target_audio = f"voice/{ch_id}/{ev_id}.mp3"
        if ev.get("audio") == target_audio:
            new_events.append(ev)
            continue
        reordered = {}
        inserted = False
        for k, v in ev.items():
            reordered[k] = v
            if k == "speaker" and "audio" not in ev:
                reordered["audio"] = target_audio
                inserted = True
        if not inserted:
            reordered["audio"] = target_audio
        new_events.append(reordered)
        changed += 1

    if changed > 0:
        data["events"] = new_events
        trailing_nl = "\n" if raw.endswith("\n") else ""
        json_path.write_text(
            json.dumps(data, ensure_ascii=False, indent=2) + trailing_nl,
            encoding="utf-8",
        )
    return changed


async def main_async(args: argparse.Namespace) -> int:
    if not FFMPEG.exists() or not FFPROBE.exists():
        print(f"HATA: ffmpeg/ffprobe bulunamadı: {FFMPEG} / {FFPROBE}", file=sys.stderr)
        return 1

    only_set = {x.strip() for x in args.only.split(",") if x.strip()} if args.only else None
    sem = asyncio.Semaphore(args.concurrency)
    tasks = []

    with tempfile.TemporaryDirectory(prefix="vatan_voices_") as tmp:
        tmp_dir = Path(tmp)
        for ch_id, json_path in CHAPTER_FILES.items():
            data = json.loads(json_path.read_text(encoding="utf-8"))
            for ev in data["events"]:
                ev_id = ev["id"]
                if ev_id not in CAST_PROFILES:
                    print(f"HATA: Kast profili eksik: {ev_id}", file=sys.stderr)
                    return 2
                if only_set and ev_id not in only_set:
                    continue
                tasks.append(
                    process_event(sem, tmp_dir, ch_id, ev, args.skip_existing, args.dry_run)
                )

        if not tasks:
            print("İşlenecek olay bulunamadı.")
            return 0

        results = await asyncio.gather(*tasks)
        for ev_id, status, info in results:
            print(f"[{status:4s}] {ev_id:32s} -> {info}")

    if not args.dry_run and not args.no_json_update:
        for ch_id, json_path in CHAPTER_FILES.items():
            updated = update_scenario_json(json_path, ch_id)
            print(f"[JSON] {json_path.name}: {updated} olay 'audio' alanı güncellendi.")

    return 0


def parse_args() -> argparse.Namespace:
    p = argparse.ArgumentParser(description="VATAN ch1/ch2/ch4 seslendirme üreticisi")
    p.add_argument("--only", help="Virgülle ayrılmış olay kimlikleri")
    p.add_argument("--skip-existing", action="store_true", help="Mevcut dosyaları atla")
    p.add_argument("--no-json-update", action="store_true", help="JSON dosyalarına dokunma")
    p.add_argument("--dry-run", action="store_true", help="Ses üretmeden planı yazdır")
    p.add_argument("--concurrency", type=int, default=4, help="Eşzamanlı TTS isteği (varsayılan: 4)")
    return p.parse_args()


if __name__ == "__main__":
    raise SystemExit(asyncio.run(main_async(parse_args())))
