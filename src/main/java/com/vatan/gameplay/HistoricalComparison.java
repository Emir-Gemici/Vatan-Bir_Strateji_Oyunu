package com.vatan.gameplay;

import com.vatan.ui.UiI18n;
import java.util.Locale;

/**
 * "Gerçek Tarihte Ne Oldu?" vs "Senin Yazdığın Tarih" karşılaştırma yardımcısı.
 */
public final class HistoricalComparison {
    private HistoricalComparison() {
    }

    public static String realHistoryFor(String chapterId, String fallback) {
        if (fallback != null && !fallback.isBlank()) {
            return fallback;
        }
        if (chapterId == null) {
            return "Türk tarihinin kritik bir dönüm noktasında alınan kararlar bugünkü coğrafyamızı şekillendirdi.";
        }
        return switch (chapterId.toLowerCase(Locale.ROOT)) {
            case "ch1" -> "Gerçek Tarihte (1553): Şehzade Mustafa, 6 Ekim 1553'te Konya Ereğlisi yakınlarındaki Aköyük Ovası'nda Otağ-ı Hümayun'da hayatını kaybetti ve Bursa Muradiye Külliyesi'ne defnedildi. Taşlıcalı Yahya Bey'in mersiyesi tüm imparatorluğu sarstı.";
            case "ch2" -> "Gerçek Tarihte (1876–1909): Sultan II. Abdülhamid 1908'e dek 32 yıl (toplam ~33 yıllık saltanatında) denge siyaseti izleyerek imparatorluğu büyük bir dünya savaşından uzak tuttu; Hicaz Demiryolu, eğitim ve telgraf ağlarını kurdu. 23 Temmuz 1908'de Kanun-ı Esasi yeniden ilan edildi.";
            case "ch3" -> "Gerçek Tarihte (1912–1922): Balkan Harbi ve I. Dünya Savaşı sonrası yurttan ayrılan Enver Paşa, Orta Asya'da Basmacı hareketine katıldı ve 4 Ağustos 1922'de Tacikistan'daki Çegan Tepesi'nde şehit düştü.";
            case "ch4" -> "Gerçek Tarihte (1919–1921): Kazım Karabekir Paşa 15. Kolordu'yu dağıtmayıp Erzurum Kongresi'ni korudu, binlerce yetime sahip çıktı, Sarıkamış ve Kars'ı kurtardı; Gümrü ve Kars antlaşmalarıyla doğu sınırını güvenceye alıp Batı Cephesi'ne büyük destek gönderdi.";
            case "ch5" -> "Gerçek Tarihte (1993–1995): Tuğgeneral (Emekli Tümgeneral) Osman Pamukoğlu komutasında Hakkari Dağ ve Komando Tugayı, Cilo, İkiyaka ve Balkaya dağlarında yüksek rakımlı gece ve kış operasyonlarıyla bölgede uzun yıllar süren terör baskısını kırdı.";
            default -> "Tarihî kararlarınız alternatif bir seyir oluşturdu.";
        };
    }

    public static String alignmentLabel(int historicalCount, int totalCount) {
        if (totalCount <= 0) {
            return UiI18n.t("Tarihî Uyum: —", "Historical alignment: —");
        }
        int pct = (int) Math.round(100.0 * historicalCount / totalCount);
        if (UiI18n.isEnglish()) {
            String path = pct >= 75 ? "Following history" : pct >= 45 ? "Balanced path" : "Bold alternate history";
            return "Historical alignment: " + pct + "% (" + path + ")";
        }
        if (pct >= 75) return "Tarihî Uyum: %" + pct + " (Tarihin İzinde)";
        if (pct >= 45) return "Tarihî Uyum: %" + pct + " (Dengeli Yol)";
        return "Tarihî Uyum: %" + pct + " (Cesur Alternatif Tarih!)";
    }
}
